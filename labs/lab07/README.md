# Лабораторная 07. Java Agent и инструментирование байткода

## Что реализовано
Сборка создаёт self-contained *-agent.jar с Javassist и manifest Premain-Class/Agent-Class. TracingAgent поддерживает premain и agentmain. Transformer меняет только методы с @Trace: переносит тело исходного метода в implementation method и устанавливает wrapper.

Wrapper пишет ENTER/EXIT, аргументы и elapsed nanoseconds, повторяет вызов до трёх раз при Throwable и затем пробрасывает исходное исключение. CI проверяет как стартовое подключение -javaagent, так и динамический Attach API (agentmain).

## Запуск
~~~bash
mvn -B package
java -javaagent:target/java2026-labs-1.0-SNAPSHOT-agent.jar \
  -cp target/java2026-labs-1.0-SNAPSHOT-agent.jar ru.nsu.glushko.lab07.AgentDemo
java --add-modules jdk.attach -Djdk.attach.allowAttachSelf=true \
  -cp target/java2026-labs-1.0-SNAPSHOT-agent.jar \
  ru.nsu.glushko.lab07.AgentAttachDemo target/java2026-labs-1.0-SNAPSHOT-agent.jar
~~~

## Теория и ограничения
premain вызывается при старте с -javaagent; agentmain — при динамической загрузке через Attach API. ClassFileTransformer получает байты class-файла, Javassist анализирует аннотации и генерирует wrapper. Retry увеличивает число попыток и может повторно выполнить побочные эффекты, поэтому подходит не всем операциям.
