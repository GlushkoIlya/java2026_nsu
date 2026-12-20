# CI validation

The workflow checks out the pinned Gson 2.11.0 Git submodule recursively. The validation script confirms the corpus size and upstream test tree before compiling.

## Pipeline
1. Validate Gson source corpus (main source files/lines and upstream test Java files).
2. Run Maven clean; generate JNI headers and Linux shared libraries.
3. Run Maven verify: compile application and Gson source roots, run JUnit, package the Javassist agent, execute all five ProGuard scenarios, PMD, SpotBugs and JaCoCo.
4. Verify all ProGuard output JARs and corpus dimensions.
5. Run javap -c -v for the bytecode laboratory.
6. Run JOL object-layout experiment and save shallow layouts and reachable graph footprint.
7. Smoke-test premain and dynamic agentmain attach, asserting trace args, elapsed nanoseconds and retry output.
8. Run controlled native SIGSEGV in a child JVM and require a HotSpot fatal error report.
9. Generate max/total/free/used heap CSV and SVG.
10. Capture a live heap dump, jstack dump, jcmd thread print and class histogram.
11. Capture a short JFR profile of CPU/sleep/monitor/allocation workloads.
12. Execute the full Java/C matrix benchmark at 128x128 and 1024x1024 for C -O0, -O2 and -O3; verify every output element and save medians.
13. Run a bounded Java heap OOM process and require an HPROF file.
14. Upload reports and all available demonstration evidence as artifact lab-reports.

Native integration tests require target/native libraries before Maven verify. Surefire receives -Djava.library.path=target/native. The fatal native crash is isolated in a child JVM, leaving the main workflow alive. The deliberate native malloc exhaustion is not run in CI; it is documented for a memory-limited container only.
