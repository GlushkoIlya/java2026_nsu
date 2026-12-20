# CI validation

The workflow checks out the pinned Gson 2.11.0 Git submodule recursively. The validation script confirms the corpus size and upstream test tree before compiling.

## Pipeline
1. Validate Gson source corpus (main source files/lines and test Java files).
2. Run Maven clean; generate JNI headers and Linux shared libraries.
3. Run Maven verify: compile application and Gson source roots, run JUnit, package the Javassist agent, execute all five ProGuard scenarios, PMD, SpotBugs and JaCoCo.
4. Verify all ProGuard output JARs and corpus dimensions.
5. Run javap -c -v for the bytecode laboratory.
6. Smoke-test premain and dynamic agentmain attach, asserting trace args, elapsed nanoseconds and retry attempts.
7. Run controlled native SIGSEGV in a child JVM and require a HotSpot fatal error report.
8. Generate max/total/free/used heap CSV and SVG.
9. Capture a live heap dump, jstack dump, jcmd thread print and class histogram.
10. Capture a short JFR profile of CPU/sleep/monitor/allocation workloads.
11. Execute the full Java/C matrix benchmark at 128x128 and 1024x1024 for C -O0, -O2 and -O3; verify every output element and save medians.
12. Run a bounded Java heap OOM process and require an HPROF file.
13. Upload reports and all available demonstration evidence as artifact lab-reports.

Native integration tests require target/native libraries before Maven verify. Surefire receives -Djava.library.path=target/native. The fatal native crash is isolated in a child process, leaving the main workflow alive. The deliberate native malloc exhaustion is not run in CI; it is documented for a memory-limited container only.
