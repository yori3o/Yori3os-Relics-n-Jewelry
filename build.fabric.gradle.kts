plugins {
    // This plugin applies the correct loom variant based on the Minecraft version
    id("dev.kikugie.loom-back-compat")
}

// DO NOT set group = ...!
version = "${property("mod.version")}+${sc.current.version}"
base.archivesName = "${property("mod.id") as String}-fabric"

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    sc.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    sc.current.parsed >= "1.18" -> JavaVersion.VERSION_17
    sc.current.parsed >= "1.17" -> JavaVersion.VERSION_16
    else -> JavaVersion.VERSION_1_8
}

// This can be used for publishing on Modrinth and Curseforge
val compatibleVersions: List<String> = sc.properties.rawOrNull("mod", "mc_releases")
    ?.asList().orEmpty().map { it.toString() }

repositories {
    maven("https://maven.ladysnake.org/releases")
    maven("https://maven.terraformersmc.com/releases")
    maven("https://maven.quiltmc.org/repository/release")
    /**
     * Restricts dependency search of the given [groups] to the [maven URL][url],
     * improving the setup speed.
     */
    fun strictMaven(url: String, alias: String, vararg groups: String) = exclusiveContent {
        forRepository { maven(url) { name = alias } }
        filter { groups.forEach(::includeGroup) }
    }
    strictMaven("https://www.cursemaven.com", "CurseForge", "curse.maven")
    strictMaven("https://api.modrinth.com/maven", "Modrinth", "maven.modrinth")
}

dependencies {
    /**
     * Fetches only the required Fabric API modules to not waste time downloading all of them for each version.
     * @see <a href="https://github.com/FabricMC/fabric">List of Fabric API modules</a>
     */
    fun fapi(vararg modules: String) {
        for (it in modules) modImplementation(fabricApi.module(it, sc.properties["deps.fabric_api"]))
    }

    minecraft("com.mojang:minecraft:${sc.current.version}")
    // Applies Mojang Mappings on obfuscated versions
    loomx.applyMojangMappings()

    // Use `mod{dependency type}` even on 26.1+ - loom-back-compat converts them
    modImplementation("net.fabricmc:fabric-loader:${property("deps.fabric_loader")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${property("deps.fabric_api")}")
    modImplementation("maven.modrinth:yacl:${property("deps.yacl")}")
    modCompileOnly("maven.modrinth:modmenu:${property("deps.modmenu")}")
    modImplementation("maven.modrinth:${if (sc.current.parsed >= "26.1") "trinkets-updated" else "trinkets"}:${property("deps.trinkets")}")
    modCompileOnly("maven.modrinth:geckolib:${property("deps.geckolib")}")
    if (providers.gradleProperty("relics.withGecko").orNull == "true") modLocalRuntime("maven.modrinth:geckolib:${property("deps.geckolib")}")
    if (sc.current.parsed < "26.1") {
        modImplementation("org.ladysnake.cardinal-components-api:cardinal-components-base:6.1.0")
        modImplementation("org.ladysnake.cardinal-components-api:cardinal-components-entity:6.1.0")
        runtimeOnly("org.quiltmc.parsers:gson:0.2.1")
        runtimeOnly("com.twelvemonkeys.imageio:imageio-webp:3.12.0")
    }
}

loom {
    if (sc.current.parsed < "26.1") {
        mixin {
            useLegacyMixinAp = true
            defaultRefmapName = "yo_relics.refmap.json"
        }
    }
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json") // Useful for interface injection


    decompilerOptions.named("vineflower") {
        options.put("mark-corresponding-synthetics", "1") // Adds names to lambdas - useful for mixins
    }

    runConfigs.all {
        preferGradleTask = true
        generateRunConfig = true
        runDirectory = rootProject.file("run/${project.name}") // Shares the run directory between versions
        jvmArguments.add("-Dmixin.debug.export=true") // Exports transformed classes for debugging
    }
}

sourceSets.main.get().resources.srcDir(rootProject.file(
    if (sc.current.parsed >= "26.1") "src/modern/resources" else "src/legacy/resources"
))

sourceSets.main.get().resources.srcDir(rootProject.file(
    if (sc.current.parsed >= "26.1") "src/fabric/modern/resources" else "src/fabric/legacy/resources"
))

java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava

    toolchain {
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

tasks {
    withType<JavaCompile>().configureEach { options.encoding = "UTF-8" }
    processResources {
        filteringCharset = "UTF-8"
        fun MutableMap<String, String>.register(key: String, value: String) {
            inputs.property(key, value)
            set(key, value)
        }

        val modern = sc.current.parsed >= "26.1"
        val javaVersion = requiredJava.majorVersion
        val props = buildMap {
            register("id", sc.properties["mod.id"])
            register("name", sc.properties["mod.name"])
            register("version", sc.properties["mod.version"])
            register("minecraft", sc.properties["mod.mc_compat"])
        }

        filesMatching("fabric.mod.json") { expand(props + mapOf("java_version" to javaVersion, "trinkets_id" to if (modern) "trinkets_updated" else "trinkets")) }

        val clientMixins = if (!modern) "\"PlayerClientMixin\", \"MouseHandlerMixin\", \"SpellParticleAccess\", \"SpellClientLevelMixin\", \"KeyMappingMixin\"" else "\"PlayerClientMixin\", \"MouseHandlerMixin\", \"SpellParticleAccess\", \"SpellClientLevelMixin\""
        val mixinJava = "JAVA_${requiredJava.majorVersion}"
        filesMatching("*.mixins.json") { expand("java" to mixinJava, "client_mixins" to clientMixins, "refmap" to if (!modern) "\"refmap\": \"yo_relics.refmap.json\"," else "") }

        exclude("META-INF/neoforge.mods.toml")
    }

    // Includes the license file in the built mod
    withType<Jar> {
        includeEmptyDirs = false
        val name = project.property("mod.id")
        inputs.property("mod_id", name)
        from("../../LICENSE") { rename { "$it-$name" } }
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        description = "Builds mod jars and copies results to `build/libs/{mod version}/`"

        inputs.property("version", project.property("mod.version"))
        // loomx.mod(Sources)Jar returns the jar task for the applied loom variant
        from(loomx.modJar.flatMap { it.archiveFile }, loomx.modSourcesJar.flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.file("libs/${project.property("mod.version")}"))
    }
}

// Bundle the matching release without putting client classes on the server classpath.
tasks.processResources {
    from(rootProject.file("libs/yo_telemetry/${project.name}"))
}
