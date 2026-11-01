"""Load each development server, stop NeoForge after startup, and preserve logs.
Fabric without an accepted eula.txt is checked through mod initialization only.
No EULA is accepted by this script. Only fresh loopback test servers are configured.
"""
from pathlib import Path
import argparse, hashlib, json, subprocess, time, os, signal
ROOT = Path(__file__).resolve().parents[1]
parser = argparse.ArgumentParser()
parser.add_argument("targets", nargs="*")
parser.add_argument("--gecko", action="store_true")
args = parser.parse_args()
targets = args.targets or [f"{version}-{loader}" for version in ("1.21.1", "26.1", "26.2", "26.3") for loader in ("fabric", "neoforge")]
logs = ROOT / "build/smoke"
logs.mkdir(parents=True, exist_ok=True)
results = []
source_hash = hashlib.sha256()
source_files = sorted(p for p in (ROOT / "src").rglob("*") if p.is_file())
source_files += sorted(p for p in ROOT.iterdir() if p.is_file() and p.suffix in {".kts", ".toml", ".properties"})
for source in source_files:
    source_hash.update(source.relative_to(ROOT).as_posix().encode("utf-8"))
    source_hash.update(b"\0" + source.read_bytes() + b"\0")
fingerprint = source_hash.hexdigest()
for target in targets:
    assert target in [f"{v}-{l}" for v in ("1.21.1", "26.1", "26.2", "26.3") for l in ("fabric", "neoforge")]
    run = ROOT / "run/smoke" / target
    run.mkdir(parents=True, exist_ok=True)
    properties = run / "server.properties"
    # A separate world and loopback listener keep this a local development test.
    properties.write_text('server-ip=127.0.0.1\nserver-port=0\nonline-mode=false\nlevel-name=smoke-flat\nlevel-type=minecraft:flat\ngenerator-settings={"layers":[{"block":"minecraft:bedrock","height":1},{"block":"minecraft:dirt","height":2},{"block":"minecraft:grass_block","height":1}],"biome":"minecraft:plains"}\ngenerate-structures=false\nview-distance=2\nsimulation-distance=2\nmax-players=1\n', encoding="utf-8")
    suffix = "-gecko" if args.gecko else ""
    log = logs / f"{target}{suffix}.log"
    command = ([str(ROOT / "gradlew.bat")] if os.name == "nt" else ["bash", str(ROOT / "gradlew")]) + [ f":{target}:runServer", "--console=plain", "--no-configuration-cache", "-I", str(ROOT / "tools/smoke.init.gradle")]
    command.append(f"-Prelics.smokeDir={run}")
    if args.gecko: command.append("-Prelics.withGecko=true")
    print(f"START {target}{suffix}", flush=True)
    started = time.monotonic()
    stopped = False
    timed_out = False
    with log.open("wb") as output:
        process = subprocess.Popen(command, cwd=ROOT, stdin=subprocess.PIPE, stdout=output, stderr=subprocess.STDOUT, start_new_session=os.name != "nt")
        while process.poll() is None:
            time.sleep(1)
            text = log.read_text(encoding="utf-8", errors="replace")
            if "Done (" in text and not stopped:
                try:
                    process.stdin.write(b"stop\n")
                    process.stdin.flush()
                    stopped = True
                except BrokenPipeError:
                    break
            if time.monotonic() - started > 240:
                timed_out = True
                if os.name == "nt": subprocess.run(["taskkill", "/PID", str(process.pid), "/T", "/F"], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
                else: os.killpg(process.pid, signal.SIGTERM)
                break
        process.wait(timeout=30)
        process.stdin.close()
    text = log.read_text(encoding="utf-8", errors="replace")
    bad = timed_out or process.returncode != 0 or any(word in text for word in ("Failed to start the minecraft server", "Parsing error", "Mixin apply failed", "ModLoadingException", "Loading errors", "Failed to create mod instance", "BUILD FAILED", "Could not resolve", "Encountered an unexpected exception", "Failed to load datapacks"))
    stage = "world started and stopped" if stopped else "initialized; EULA required" if "agree to the EULA" in text else "failed"
    ok = not bad and stage != "failed"
    results.append(dict(target=target, gecko=args.gecko, ok=ok, stage=stage, exit_code=process.returncode, timed_out=timed_out, source_sha256=fingerprint, log=str(log.relative_to(ROOT))))
    print(f"{'PASS' if ok else 'FAIL'} {target}{suffix}: {stage}", flush=True)
result_file = logs / ("results-gecko.json" if args.gecko else "results.json")
if args.targets and result_file.exists():
    previous = {row["target"]: row for row in json.loads(result_file.read_text(encoding="utf-8"))}
    previous.update({row["target"]: row for row in results})
    results = list(previous.values())
result_file.write_text(json.dumps(results, indent=2) + "\n", encoding="utf-8")
raise SystemExit(0 if all(r["ok"] for r in results) else 1)
