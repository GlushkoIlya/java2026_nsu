# Статус реализации ДЗ-01—ДЗ-09

Ветка реализации содержит кодовые части заданий, воспроизводимые скрипты демонстрации и GitHub Actions проверки. Проверка Actions доказывает сборку/тесты на Linux и Java 17, но не заменяет демонстрацию GUI-инструментов и анализ результатов человеком.

## Реализовано в исходниках
- ДЗ-01: бесконечный сбор heap max/total/free/used, CSV, объекты с массивами/строками, скрипт построения SVG-графика.
- ДЗ-02: singleton, Bean с примитивами/массивами/ArrayList/ссылками, собственный Bean и singleton у каждого sleeper thread, OOM mode и команды jmap/jstack/jcmd/jconsole.
- ДЗ-03: JNI headers/build, Java Bean, вызов Java-метода из C, изменение Java-поля, String length, native allocations/struct lifecycle, контролируемая Java exception chain, отдельные native crash и native OOM demos.
- ДЗ-04: Java и JNI-C matrix multiplication, случайные значения с фиксированным seed, 128/1024, correctness check, warm-up/repeats/median, скрипт для -O0/-O2/-O3.
- ДЗ-05: методы для строки/объекта/поля, Value, ручная сортировка, main, javap CI artifact и ручная инструкция Recaf.
- ДЗ-06: пять ProGuard конфигураций и пять отдельных JAR на Maven verify.
- ДЗ-07: Javassist agent с premain/agentmain, @Trace-only wrapper, args/timing, retry до трёх попыток; CI запускает оба способа подключения.
- ДЗ-08: циклический 100-step thread start / 100-step interrupt pattern, cascades a/b, JFR profiler workload, ProfilerPuzzle substitute.
- ДЗ-09: Gson 2.11.0 source submodule pinned to upstream commit, Gson source root compiled by Maven, JUnit integration tests, PMD/SpotBugs/JaCoCo scope includes ru.nsu.glushko and com.google.gson.

## CI и артефакты
Workflow .github/workflows/ci.yml:
- компилирует Java и JNI;
- запускает JUnit, PMD, SpotBugs, JaCoCo и все пять ProGuard executions;
- выполняет javap;
- запускает smoke tests premain и agentmain, включая retry;
- создаёт CSV/SVG для heap metrics;
- выполняет native crash в дочерней JVM;
- создаёт heap dump после контролируемого Java OOM.
Artifacts включают отчёты анализаторов, пять ProGuard JAR, агентные логи, bytecode listing, memory CSV/SVG, OOM heap dump и JVM fatal-error log для native crash demo.

## GUI-демонстрации
1. Открыть heap dump в MAT/VisualVM/IntelliJ, thread dump и jconsole — порядок команд в docs/lab02-diagnostics.md.
2. Recaf: изменить и экспортировать bytecode; сохранить скриншоты/экспорт в docs/evidence/recaf/ по docs/recaf-lab05.md.
3. JProfiler GUI: breakpoint walkthrough, profiler thread/allocations/total-time screenshots по labs/lab08/README.md.
4. Для JNI native crash/symbolization использовать disposable JVM и gdb; CI выполняет именно отдельный crash process.

## Ограничения
- CI проверяет Linux x86_64, Java 17. На macOS/Windows native build требует отдельных адаптаций toolchain.
- Полный 1024x1024 benchmark с тремя optimization levels запускается скриптом вручную и может быть длительным; CI проверяет JNI-корректность, но не принудительно выполняет самый тяжёлый benchmark.
- В исходных материалах в чате не было бинарного файла ProfilerPuzzle, упомянутого в условии ДЗ-08. Репозиторий содержит deterministic replacement и способ передать username; значения из неизвестного исходного бинарного puzzle нельзя подтвердить.
- Recaf/JProfiler/MAT/jconsole интерактивные GUI-сессии не генерируются автоматически. Их нужно выполнить и приложить реальное доказательство.
