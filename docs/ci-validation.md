# CI validation

The workflow is pinned to the implementation branch and checks out the Gson 2.11.0 submodule recursively.

1. Validate the Gson source corpus and upstream test tree.
2. Run mvn clean, then build JNI headers/shared libraries.
3. Run mvn verify: compile project + Gson sources, execute JUnit tests, package agent, run five ProGuard scenarios, PMD, SpotBugs and JaCoCo.
4. Run javap -c -v against the lab05 demo.
5. Smoke-test both premain (-javaagent) and agentmain (Attach API), asserting arguments, elapsed time and retry output.
6. Generate a four-series memory CSV/SVG, smoke-test profiler load, run isolated native crash child process, and generate a bounded Java heap dump after OOM.
7. Upload reports and demonstration outputs to artifact lab-reports.

Native integration tests require target/native libraries built before Maven verify. Surefire receives -Djava.library.path=target/native. The native crash step is executed in a disposable child JVM; the main workflow process remains alive.
