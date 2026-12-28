"""Verify all ten distributable jars, loader boundaries, resources and class versions."""
from pathlib import Path
import hashlib, json, struct, tomllib
from zipfile import ZipFile
ROOT = Path(__file__).resolve().parents[1]
CONFIG = tomllib.loads((ROOT / "stonecutter.properties.toml").read_text(encoding="utf-8"))
VERSION = CONFIG["mod"]["version"]
ITEMS = {p.stem for p in (ROOT / "src/main/resources/assets/yo_relics/models/item").glob("*.json")}
def unique_object(pairs):
    result = {}
    for key, value in pairs:
        assert key not in result, f"Duplicate JSON key: {key}"
        result[key] = value
    return result
results = []
for mc in ("1.21.1", "26.1", "26.2", "26.3", "26.4"):
    for loader in ("fabric", "neoforge"):
        game = {"26.4": "26.4.1", "26.1": "26.1.2"}.get(mc, mc)
        jar = ROOT / f"build/libs/{VERSION}/yo_relics-{loader}-{VERSION}+{game}.jar"
        assert jar.is_file(), f"Missing {jar}"
        sources = jar.with_name(jar.stem + "-sources.jar")
        assert sources.is_file(), f"Missing {sources}"
        with ZipFile(sources) as source_archive:
            source_names = source_archive.namelist()
            assert any(name.endswith("common/spell/SpellId.java") for name in source_names)
            assert not any(name.endswith("/FireSpellbook.java") or "/tests/" in name for name in source_names)
        with ZipFile(jar) as archive:
            names = set(archive.namelist())
            assert len(names) == len(archive.namelist()), f"Duplicate ZIP members: {jar.name}"
            resources = {name: json.loads(archive.read(name), object_pairs_hook=unique_object) for name in names if name.endswith(".json")}
            mixins = resources["yo_relics.mixins.json"]
            assert "MouseHandlerMixin" in mixins["client"]
            for cls in ["common/spell/SpellId", "common/spell/Spells", "common/server/AbilityActions", "common/config/GameRules$Snapshot", "common/client/SpellMenu", "common/network/ActionResultPayload"]:
                assert "com/yori3o/yo_relics/" + cls + ".class" in names, cls
            assert not any("yo_relics_regression" in name or "/tests/" in name for name in names)
            slot = "data/yo_relics/curios/slots/spellbook.json" if mc == "1.21.1" and loader == "neoforge" else "data/trinkets/slots/other/spellbook.json"
            assert resources[slot].get("size", resources[slot].get("amount")) == 2, slot
            for lang in ["ru_ru", "en_us"]:
                translations = resources[f"assets/yo_relics/lang/{lang}.json"]
                assert all(key in translations for key in ["spell.yo_relics.fire", "tooltip.yo_relics.spell_selection", "yacl3.config.yo_relics:server_config.category.server"])
            java = 21 if mc == "1.21.1" else 25
            assert mixins["compatibilityLevel"] == f"JAVA_{java}"
            for name in mixins["mixins"] + mixins["client"]:
                assert mixins["package"].replace(".", "/") + "/" + name + ".class" in names
            classes = [name for name in names if name.startswith("com/yori3o/yo_relics/") and name.endswith(".class")]
            for name in classes:
                assert struct.unpack(">H", archive.read(name)[6:8])[0] == java + 44, name
            other = "neoforge" if loader == "fabric" else "fabric"
            assert not any(name.startswith(f"com/yori3o/yo_relics/{other}/") for name in names)
            assert not any("com/example/" in name or "assets/template/" in name or "RegressionTests" in name for name in names)
            assert any(name.startswith("LICENSE") for name in names)
            for item in ITEMS:
                assert f"assets/yo_relics/models/item/{item}.json" in names
                assert (f"assets/yo_relics/items/{item}.json" in names) == (mc != "1.21.1")
            recipes = {name: data for name, data in resources.items() if name.startswith("data/yo_relics/recipe/")}
            assert len(recipes) == 14, len(recipes)
            if mc == "1.21.1":
                for name, recipe in recipes.items():
                    assert all(isinstance(value, dict) for value in recipe.get("key", {}).values()), name
                    for key in ("base", "addition", "template"):
                        if key in recipe: assert isinstance(recipe[key], dict), name
                assert recipes["data/yo_relics/recipe/nature_spellbook.json"]["key"]["D"] == {"item": "minecraft:flowering_azalea"}
            if loader == "fabric":
                metadata = resources["fabric.mod.json"]
                assert metadata["id"] == "yo_relics" and metadata["version"] == VERSION
                assert metadata["depends"]["fabricloader"] == "*"
                assert metadata["depends"]["fabric-api"] == "*"
                assert metadata["depends"]["minecraft"] == CONFIG[loader][mc]["mod"]["mc_compat"]
                assert ("trinkets" if mc == "1.21.1" else "trinkets_updated") in metadata["depends"]
                assert "META-INF/neoforge.mods.toml" not in names
                for entries in metadata["entrypoints"].values():
                    for name in entries: assert name.replace(".", "/") + ".class" in names
                if mc == "1.21.1":
                    assert resources["yo_relics.refmap.json"]["mappings"]
                    assert "KeyMappingMixin" in mixins["client"]
                assert "data/trinkets/entities/yo_relics.json" in names
            else:
                metadata = tomllib.loads(archive.read("META-INF/neoforge.mods.toml").decode())
                assert metadata["mods"][0]["modId"] == "yo_relics"
                assert metadata["mods"][0]["version"] == VERSION
                dependencies = {row["modId"]: row for row in metadata["dependencies"]["yo_relics"]}
                assert dependencies["minecraft"]["versionRange"] == CONFIG[loader][mc]["mod"]["mc_compat"]
                deps = CONFIG[loader][mc]["deps"]
                minimum = deps.get("neo_min", deps["neo_loader"])
                assert dependencies["neoforge"]["versionRange"] == f'[{minimum},)'
                assert "curios" in dependencies
                if mc != "1.21.1":
                    assert "trinkets_updated" in dependencies
                    assert "data/yo_relics/curios/entities/player.json" in names
                assert "fabric.mod.json" not in names
                if mc == "1.21.1":
                    assert "data/yo_relics/curios/entities/player.json" in names
                    assert "data/trinkets/entities/yo_relics.json" not in names
                else: assert "data/trinkets/entities/yo_relics.json" in names
            if loader == "neoforge":
                base = "data/yo_relics/curios/"
                tags = "data/curios/tags/item/"
                slots = resources[base + "entities/player.json"]["slots"]
                assert slots.count("feet") == 1
                for old in ("aglet", "shoes"):
                    assert old not in slots
                    # 26.x needs the old type to deserialize existing saves. Never equip it.
                    legacy_type = base + "slots/" + old + ".json"
                    assert (legacy_type in names) == (mc != "1.21.1")
                    assert tags + old + ".json" not in names
                feet = resources[base + "slots/feet.json"]
                assert feet["size"] == 2
                assert feet["icon"] == ("minecraft:item/empty_armor_slot_boots" if mc == "1.21.1"
                                        else "curios:slot/empty_feet_slot")
                assert set(resources[tags + "feet.json"]["values"]) == {
                    "yo_relics:golden_aglet", "yo_relics:amethyst_aglet", "yo_relics:water_walking_boots"}
                for slot in slots:
                    icon = resources[base + "slots/" + slot + ".json"]["icon"]
                    if icon.startswith("yo_relics:"):
                        assert "assets/yo_relics/textures/" + icon.split(":")[1] + ".png" in names
            if mc == "1.21.1":
                slot_prefix = "data/trinkets/slots/" if loader == "fabric" else "data/yo_relics/curios/slots/"
                for path, slot in resources.items():
                    if not path.startswith(slot_prefix): continue
                    icon = slot.get("icon", "")
                    if not icon.startswith("yo_relics:"): continue
                    texture = "assets/yo_relics/textures/" + icon.split(":", 1)[1] + ".png"
                    assert texture in names, f"{path}: missing legacy slot texture {texture}"
                    assert archive.read(texture).startswith(b"\x89PNG\r\n\x1a\n"), texture
        results.append(dict(target=f"{mc}-{loader}", file=jar.name, sha256=hashlib.sha256(jar.read_bytes()).hexdigest(), classes=len(classes), json_resources=len(resources)))
        print(f"PASS {mc}-{loader}: {len(classes)} classes, {len(recipes)} recipes, {len(ITEMS)} item models")
output = ROOT / "build/verification/artifacts.json"
output.parent.mkdir(parents=True, exist_ok=True)
output.write_text(json.dumps(results, indent=2) + "\n", encoding="utf-8")
