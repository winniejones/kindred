#!/usr/bin/env python3
"""Run Kindred scenarios against the compiled game. See ../SKILL.md."""
import argparse
import os
import re
import subprocess
import sys
import time
from concurrent.futures import ThreadPoolExecutor

SCENARIOS = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "scenarios")
PROBE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "KindredProbe.java")
INIT = """allprojects { project ->
    if (project.path == ':game') {
        project.afterEvaluate {
            project.tasks.register('probeClasspath') {
                dependsOn project.tasks.named('classes')
                def path = project.sourceSets.main.runtimeClasspath
                inputs.files(path)
                doLast { println 'PROBE_CLASSPATH=' + path.asPath }
            }
        }
    }
}
"""
LOGBACK = """<configuration>
  <appender name="FILE" class="ch.qos.logback.core.FileAppender">
    <file>${probe.log}</file><append>false</append>
    <encoder><pattern>%-5level %logger{0} - %msg%n%ex{3}</pattern></encoder>
  </appender>
  <root level="INFO"><appender-ref ref="FILE"/></root>
</configuration>
"""


def project_root():
    path = os.getcwd()
    while not os.path.isfile(os.path.join(path, "settings.gradle")):
        parent = os.path.dirname(path)
        if parent == path:
            sys.exit("ERROR run this inside a Kindred checkout; no settings.gradle found")
        path = parent
    return path


def java_bin(root):
    with open(os.path.join(root, "gradle.properties"), encoding="utf-8") as f:
        home = re.search(r"^org\.gradle\.java\.home=(.+)$", f.read(), re.M)
    return os.path.join(home[1].strip(), "bin") + os.sep if home else ""


def classpath(root, work):
    init = os.path.join(work, "classpath.init.gradle")
    with open(init, "w", encoding="utf-8") as f:
        f.write(INIT)
    build = subprocess.run(["./gradlew", "-q", "--init-script", init, ":game:probeClasspath"],
                           cwd=root, capture_output=True, text=True)
    found = re.search(r"^PROBE_CLASSPATH=(.+)$", build.stdout, re.M)
    if build.returncode or not found:
        print(build.stdout + build.stderr)
        print("ERROR the game does not compile, nothing was verified")
        sys.exit(2)
    return found[1]


def compile_probe(javac, path, work):
    classes = os.path.join(work, "probe-classes")
    build = subprocess.run([javac, "-proc:none", "-nowarn", "-cp", path, "-d", classes, PROBE],
                           capture_output=True, text=True)
    if build.returncode:
        print(build.stdout + build.stderr)
        print("ERROR KindredProbe.java does not match the game code; update the probe, nothing was verified")
        sys.exit(2)
    return classes


def run(command, root, out, mode, extra, headless=True):
    os.makedirs(out)
    config = os.path.join(out, "logback.xml")
    with open(config, "w", encoding="utf-8") as f:
        f.write(LOGBACK)
    started = [*command[:1], f"-Djava.awt.headless={str(headless).lower()}", f"-Dlogback.configurationFile={config}",
               f"-Dprobe.log={os.path.join(out, 'game.log')}", *command[1:], "KindredProbe", mode, out, *extra]
    try:
        result = subprocess.run(started, cwd=root, capture_output=True, text=True, timeout=300)
    except subprocess.TimeoutExpired:
        return 2, "ERROR stopped after 300 s"
    return result.returncode, (result.stdout + result.stderr).strip()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("target", nargs="*", help="scenario names or files, 'all', 'list' or 'window'")
    parser.add_argument("-c", "--commands", help="commands separated by ';' instead of a scenario")
    parser.add_argument("--seed", type=int, default=1)
    parser.add_argument("--seconds", type=int, default=3, help="how long 'window' measures")
    args = parser.parse_args()

    names = sorted(f[:-4] for f in os.listdir(SCENARIOS) if f.endswith(".txt"))
    if args.target == ["list"] or not (args.target or args.commands):
        for name in names:
            with open(os.path.join(SCENARIOS, name + ".txt"), encoding="utf-8") as f:
                print(f"{name:20} {f.readline().lstrip('# ').strip()}")
        return 0

    root = project_root()
    work = os.path.join(root, "build", "playtest", time.strftime("%Y%m%d-%H%M%S") + f"-{os.getpid()}")
    os.makedirs(work)
    java = java_bin(root)
    path = classpath(root, work)
    command = [java + "java", "-cp", compile_probe(java + "javac", path, work) + os.pathsep + path]

    if args.target == ["window"]:
        code, output = run(command, root, os.path.join(work, "window"), "window", [str(args.seconds)], headless=False)
        print(output)
        return code if code in (0, 1) else 2

    if args.commands:
        script = os.path.join(work, "commands.txt")
        with open(script, "w", encoding="utf-8") as f:
            f.write("\n".join(part.strip() for part in args.commands.split(";")))
        jobs = [("commands", script)]
    else:
        targets = names if args.target == ["all"] else args.target
        jobs = [(os.path.splitext(os.path.basename(t))[0],
                 t if os.path.isfile(t) else os.path.join(SCENARIOS, t + ".txt")) for t in targets]

    for name, script in jobs:
        if not os.path.isfile(script):
            print(f"ERROR no scenario {name}; run 'probe.py list'")
            return 2
    with ThreadPoolExecutor(max_workers=max(1, min(4, (os.cpu_count() or 2) // 2))) as pool:
        results = list(pool.map(lambda job: run(command, root, os.path.join(work, job[0]), "run",
                                                [os.path.abspath(job[1]), str(args.seed)]), jobs))
    worst, summary = 0, []
    for (name, _), (code, output) in zip(jobs, results):
        code = code if code in (0, 1) else 2
        worst = max(worst, code)
        if len(jobs) == 1 or code:
            print(f"== {name}\n{output}")
        summary.append(f"{['PASS', 'FAIL', 'ERROR'][code]:5} {name}")
    if len(jobs) > 1:
        print("== Summary\n" + "\n".join(summary) + f"\nout={work}")
    return worst


if __name__ == "__main__":
    sys.exit(main())
