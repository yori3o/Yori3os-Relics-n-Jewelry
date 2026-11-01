"""Test production drop-rule dispatch through Curios 9.5.1, without starting a world."""
from pathlib import Path
import os
import subprocess

root = Path(__file__).resolve().parents[1]
out = root / "build/curios-regression"
reports = root / "build/verification"
out.mkdir(parents=True, exist_ok=True)
reports.mkdir(parents=True, exist_ok=True)
gradle = ["cmd", "/d", "/c", str(root / "gradlew.bat")] if os.name == "nt" else ["bash", str(root / "gradlew")]
with (reports / "curios-drop-classpath.log").open("wb") as log:
    subprocess.run(gradle + [":1.21.1-neoforge:exportCuriosRegressionClasspath", "-I",
                            "tools/curios-regression.init.gradle", "--no-configuration-cache", "--console=plain"],
                   cwd=root, stdout=log, stderr=subprocess.STDOUT, check=True)

classpath = (reports / "curios-classpath.txt").read_text().replace("\\", "/")

def quoted(value):
    return '"' + str(value).replace("\\", "/") + '"'

(out / "javac.args").write_text(
    "-encoding\nUTF-8\n--release\n21\n-cp\n" + quoted(classpath) + "\n-d\n" + quoted(out) + "\n"
    + quoted(root / "tools/regression/CuriosDropRegression.java") + "\n", encoding="utf-8")
with (out / "compile.log").open("wb") as log:
    subprocess.run(["javac", "@" + str(out / "javac.args")], cwd=root,
                   stdout=log, stderr=subprocess.STDOUT, check=True)
(out / "java.args").write_text(
    "-cp\n" + quoted(str(out) + os.pathsep + classpath) + "\nCuriosDropRegression\n", encoding="utf-8")
with (reports / "curios-drop-regression.log").open("wb") as log:
    subprocess.run(["java", "@" + str(out / "java.args")], cwd=root,
                   stdout=log, stderr=subprocess.STDOUT, check=True)
print((reports / "curios-drop-regression.log").read_text())
