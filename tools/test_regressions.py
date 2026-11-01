"""Run pure Java regression checks with the installed JDK; no game launch needed."""
from pathlib import Path
import subprocess
root = Path(__file__).resolve().parents[1]
out = root / "build/regression"
out.mkdir(parents=True, exist_ok=True)
source = root / "src/main/java/com/yori3o/yo_relics/common/util"
subprocess.run(["javac", "-encoding", "UTF-8", "-d", str(out), str(source / "XpUtil.java"), str(source / "AbilityRules.java"), str(source / "SelectionModel.java"), str(source / "SpellLightRules.java"), str(source / "EquipSoundState.java"), str(root / "tools/regression/RegressionTests.java")], check=True)
subprocess.run(["java", "-cp", str(out), "RegressionTests"], check=True)
