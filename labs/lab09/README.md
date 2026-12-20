# Лабораторная 09. Статический анализ и покрытие тестами

## Анализируемая программа
В качестве реального проекта используется библиотека Google Gson 2.11.0, подключённая как Git submodule по фиксированному commit SHA 828a97be0f8d58108b140b77df8dc76b657f4a87. Её исходники находятся в vendor/gson/gson/src/main/java, тесты upstream — в vendor/gson/gson/src/test/java; корневой проект компилирует исходники Gson как отдельный source root. В собственных JUnit tests проверяется сериализация/десериализация, JSON tree, generic collections, arrays и malformed input.

## Интеграция анализаторов
mvn -B clean verify запускает:
- PMD: анализ Java sources, включая добавленный source root Gson; отчёт target/site/pmd.html/XML.
- SpotBugs: анализ собранных классов, включая Gson; отчёт target/site/spotbugs.html/XML.
- JaCoCo: отчёт по классам ru/nsu/glushko/** и com/google/gson/** в target/site/jacoco/index.html.

Конфигурация находится в pom.xml: PMD failOnViolation, SpotBugs effort/threshold/failOnError, JaCoCo includes задают строгость и область анализа. Отчёты являются подсказками, не доказательством отсутствия дефектов. Различайте line/branch coverage и проверяйте, что тесты не просто исполняют строки, а содержат assertions. Разбор конкретных предупреждений Gson и навигация по HTML-отчётам — в docs/lab09-analysis.md.

CI валидирует объём исходников Gson (не менее 1000 строк, 10 файлов) и наличие его upstream test sources, затем прикладывает отчёты. Source corpus фиксирован submodule SHA; для обновления используйте отдельный review commit.
