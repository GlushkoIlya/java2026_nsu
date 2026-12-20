# CI final-check checklist

A successful latest implementation workflow should show:
- JUnit tests passing;
- Gson source/test corpus validation (at least 1000 main-source lines, 10+ source and test files);
- all five ProGuard output JARs present;
- PMD, SpotBugs and JaCoCo reports generated;
- javap output and JOL object-layout output generated;
- premain trace shows ENTER/EXIT, args, elapsedNs, retry attempts 1/2 and successful third attempt;
- agentmain smoke test dynamically attaches and instruments an annotated method;
- native child JVM emits SIGSEGV / HotSpot fatal error report;
- memory.csv and memory-usage.svg generated with four heap series;
- live heap dump, jstack, jcmd Thread.print and class histogram generated;
- JFR recording and summary generated;
- Java/C matrix benchmark has rows for 128/1024 at -O0/-O2/-O3 with median timings and element-by-element correctness checks;
- bounded Java OOM child creates heap-after-oom.hprof;
- artifacts uploaded as lab-reports.

Interactive Recaf and JProfiler screenshots, MAT analysis of the dumps, and a manual jconsole walkthrough still require a person at a GUI desktop. Do not mark those GUI steps complete until evidence is committed under docs/evidence/.
