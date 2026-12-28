plugins {
    id("net.neoforged.moddev") version "2.0.147"
    id("neoforge-mutex")
}

version = "${property("mod.version")}+${sc.current.version}"
base.archivesName = "${property("mod.id") as String}-neoforge"

val requiredJava = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    sc.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    sc.current.parsed >= "1.18" -> JavaVersion.VERSION_17
    sc.current.parsed >= "1.17" -> JavaVersion.VERSION_16
    else -> JavaVersion.VERSION_1_8
}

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
    implementation("maven.modrinth:yacl:${property("deps.yacl")}")
    implementation("maven.modrinth:${if (sc.current.parsed >= "26.1") "trinkets-updated" else "curios"}:${property("deps.trinkets")}")
    if (sc.current.parsed >= "26.1") compileOnly("maven.modrinth:curios:${property("deps.curios")}")
    compileOnly("maven.modrinth:geckolib:${property("deps.geckolib")}")
    if (providers.gradleProperty("relics.withGecko").orNull == "true") runtimeOnly("maven.modrinth:geckolib:${property("deps.geckolib")}")
}

neoForge {
    version = property("deps.neo_loader") as String

    mods {
        register("yo_relics") {
            sourceSet(sourceSets.main.get())
        }
    }

    runs {
        register("client") {
            gameDirectory = rootProject.file("run/${project.name}")
            client()
        }

        register("server") {
            gameDirectory = rootProject.file("run/${project.name}")
            server()
            programArgument("--nogui")
        }
    }
}

sourceSets.main.get().resources.srcDir(rootProject.file(
    if (sc.current.parsed >= "26.1") "src/modern/resources" else "src/legacy/resources"
))

sourceSets.main.get().resources.srcDir(rootProject.file(
    if (sc.current.parsed >= "26.1") "src/neoforge/modern/resources" else "src/neoforge/legacy/resources"
))

if (sc.current.parsed >= "26.1") {
    sourceSets.main.get().resources.srcDir(rootProject.file("src/neoforge/legacy/resources"))
}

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
        filesMatching("data/yo_relics/curios/slots/feet.json") {
            expand("feet_icon" to if (modern) "curios:slot/empty_feet_slot" else "minecraft:item/empty_armor_slot_boots")
        }
        val javaVersion = requiredJava.majorVersion
        val props = buildMap {
            register("id", sc.properties["mod.id"])
            register("name", sc.properties["mod.name"])
            register("version", sc.properties["mod.version"])
            register("minecraft", sc.properties["mod.mc_compat"])
            register("neo_loader", sc.properties.getOrNull<String>("deps.neo_min") ?: sc.properties["deps.neo_loader"])
        }

        filesMatching("META-INF/neoforge.mods.toml") { expand(props + mapOf("accessory_dependency" to if (modern) "optional" else "required")) }

        val clientMixins = "\"PlayerClientMixin\", \"MouseHandlerMixin\", \"SpellParticleAccess\", \"SpellClientLevelMixin\""
        val mixinJava = "JAVA_${requiredJava.majorVersion}"
        filesMatching("*.mixins.json") { expand("java" to mixinJava, "client_mixins" to clientMixins, "refmap" to "") }

        exclude("fabric.mod.json", "*.ct", "*.classtweaker")
    }

    named("createMinecraftArtifacts") {
        dependsOn("stonecutterGenerate")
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
        from(jar.flatMap { it.archiveFile }, named<Jar>("sourcesJar").flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.file("libs/${project.property("mod.version")}"))
    }
}

// Bundle the matching release without putting client classes on the server classpath.
tasks.processResources {
    from(rootProject.file("libs/yo_telemetry/${project.name}"))
    from(rootProject.file("libs/yo_telemetry/metadata"))
}
