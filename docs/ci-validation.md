# CI validation

The workflow executes the following sequence on pushes to implementation branches:

1. `mvn -B clean` — remove stale build outputs.
2. `bash native/build.sh` — generate JNI headers and build Linux shared libraries.
3. `mvn -B verify` — compile, run JUnit tests, package the Java agent, run static analysis and ProGuard.
4. Launch `AgentDemo` with the shaded `-javaagent` JAR and assert ENTER/EXIT trace output.

Native integration tests require the libraries produced in step 2. Surefire receives `-Djava.library.path=target/native` in its forked JVM.

Artifacts include JaCoCo/static-analysis reports, the ProGuard output JAR and the Java-agent smoke-test log.
