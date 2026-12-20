# Статус реализации лабораторных

Сборка: Java 17, Maven, GitHub Actions.

## Автоматические проверки
- Компиляция Java.
- Сборка JNI на Linux.
- JUnit для JNI, матричного умножения, bytecode helpers и статического анализа.
- Упаковка Java Agent с Javassist и smoke-test запуска с -javaagent.
- ProGuard обработка JAR в Maven verify.
- Отчёты JaCoCo, PMD и SpotBugs.

## Реализация
- lab01: мониторинг heap через Runtime и CSV; не заменяет анализ native memory и retained size.
- lab02: rooted object graph и потоки ожидания; heap/thread dump снимаются отдельно командами JDK.
- lab03: JNI string length в UTF-16 code units, изменение поля объекта, выделение/освобождение native memory и native struct.
- lab04: Java/C умножение матриц, прогрев, медиана и проверка каждого элемента результата.
- lab05: примеры Java-конструкций для исследования через javap; тестируются вспомогательные методы.
- lab06: ProGuard запускается в Maven verify и создаёт отдельный JAR.
- lab07: агент трассирует методы с @Trace и пишет ENTER/EXIT, в том числе при исключении; smoke-test выполняется в CI.
- lab08: workload-сценарии CPU, sleep, monitor contention и allocations.
- lab09: PMD, SpotBugs, JaCoCo и JUnit; тестируются null/blank/overflow/locale cases.

## Ограничения
1. Исходные методички и точные формулировки заданий не приложены. Соответствие неизвестным требованиям преподавателя подтвердить нельзя.
2. Теория разложена по каталогам labs/lab01–lab09; исходники остаются в стандартных Maven-папках src/main/java и src/test/java.
3. Профилирование и анализ dump — интерактивные эксперименты. CI проверяет сборку и тесты, но не может подтвердить выводы, сделанные в GUI-профайлере.
