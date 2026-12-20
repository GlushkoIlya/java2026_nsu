# CI final-check checklist

The expected successful workflow run on the implementation commit must show:
- 10+ JUnit tests passing;
- Gson source and test counts validated (>1000 main-source lines, >=10 Java files in both source/test trees);
- all five ProGuard output JARs present;
- PMD, SpotBugs and JaCoCo reports generated;
- javap output generated;
- premain trace shows ENTER/EXIT, args, elapsedNs and retry attempts 1/2 before successful third attempt;
- agentmain smoke test dynamically attaches and instruments an annotated method;
- memory.csv and memory-usage.svg generated;
- the bounded OOM child creates heap-after-oom.hprof;
- the isolated native crash child exits abnormally and emits JVM fatal error diagnostics.

Interactive Recaf and JProfiler screenshots, MAT analysis of the dumps, and a manual jconsole walkthrough still require a person at a GUI desktop. Do not mark those GUI steps complete until evidence is committed under docs/evidence/.
