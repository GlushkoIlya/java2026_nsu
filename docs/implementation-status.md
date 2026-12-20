# Статус реализации ДЗ-01—ДЗ-09

Ветка содержит реализации заданий, воспроизводимые скрипты и автоматическую проверку GitHub Actions. Последняя проверяемая конфигурация workflow выполняет Linux x86_64 / Java 17 build, тесты и demonstration captures. GUI-шаги перечислены отдельно; для них нельзя подменять реальную демонстрацию текстовым описанием.

## Реализовано в исходниках
- ДЗ-01: непрерывный sampler max/total/free/used, скользящий набор объектов с массивами и строками, CSV, SVG-график, JOL measurements empty/primitive/reference/array objects and reachable graph footprint, алгоритм оценки shallow/retained size.
- ДЗ-02: singleton, Bean с полями/массивами/ArrayList/self-link, worker-created Bean и singleton в каждом спящем потоке, кольцо ссылок, OOM thread и команды jmap/jstack/jcmd/jconsole.
- ДЗ-03: JNI headers/build, Java Bean, вызов Java-метода из C, изменение Java-поля, UTF-16 string length, malloc/free 1 KiB, native struct lifecycle, native exception chain, отдельные native crash и native OOM entry points.
- ДЗ-04: Java Matrix и C struct, случайные входы (фиксированный seed для воспроизводимости), 128/1024, корректность каждого элемента, warm-up/median/repeats, C flags -O0/-O2/-O3.
- ДЗ-05: string/object/field methods, Value class, ручная insertion sort, random main, javap output; Recaf GUI walkthrough.
- ДЗ-06: пять независимых ProGuard конфигураций и пять артефактов JAR на Maven verify.
- ДЗ-07: Javassist transformer для @Trace, premain/agentmain, args, elapsedNs, retry до трёх попыток; оба варианта проверяются CI.
- ДЗ-08: цикл 100 созданий / 100 прерываний потоков, cascades a/b, JFR workload, детерминированная замена ProfilerPuzzle.
- ДЗ-09: Gson 2.11.0 submodule, закреплённый upstream SHA; 82 main-source Java files, 18,488 строк, 119 upstream test files; собственные JUnit integration tests; PMD/SpotBugs/JaCoCo включают приложение и Gson.

## CI и артефакты
Workflow .github/workflows/ci.yml выполняет:
1. Проверку исходников и тестовых исходников Gson.
2. Maven clean, генерацию JNI headers и сборку shared libraries.
3. JUnit, package, пять запусков ProGuard, PMD, SpotBugs, JaCoCo.
4. javap -c -v.
5. Smoke tests агента через premain и динамический agentmain, включая args/retry/timing.
6. Изолированный native SIGSEGV процесс с JVM fatal error report.
7. Четыре heap-метрики CSV/SVG.
8. Живые heap dump и thread dumps через jmap, jstack и jcmd.
9. Java Flight Recorder профиль для multi-thread workload.
10. Полный Java/C benchmark размеров 128 и 1024 с gcc -O0, -O2, -O3.
11. Отдельный ограниченный Java OOM-процесс и HPROF heap dump.

CI artifact lab-reports включает analyzer reports, ProGuard JARs, agent logs, javap/JOL listings, heap CSV/SVG, live heap dump, thread dumps, JFR recording/summary, matrix benchmark measurements, OOM HPROF и native JVM error log.

## Требует фактической GUI-демонстрации
1. MAT/VisualVM/IntelliJ: открыть heap dump, исследовать Histogram, Dominator Tree, Path to GC Roots и shallow/retained size; протокол docs/lab02-diagnostics.md.
2. jconsole: показать Overview, Memory, Threads, Classes, VM Summary и MBeans; протокол docs/lab02-diagnostics.md.
3. Recaf: открыть class/JAR, декомпилировать, изменить BytecodeDemo.stringLength, экспортировать и запустить, сохранить скриншоты/артефакт в docs/evidence/recaf/; протокол docs/recaf-lab05.md.
4. JProfiler/IDE debugger: показать thread history, CPU hot spots, allocation call tree, Step Into/Over/Out по cascades; сохранить screenshots/snapshots в docs/evidence/lab08/; протокол docs/lab08-profiler-walkthrough.md.
5. Для native crash на desktop: разбирать hs_err_pid*.log и core через gdb/addr2line, если core dumps разрешены.

## Ограничения и достоверность
- Последний CI выполняется на Linux x86_64 и Java 17; другие ОС требуют собственного JNI toolchain.
- Отчёты SpotBugs показывают несколько pattern warnings в upstream Gson (LinkedTreeMap serialization proxy, cursor сохранение JsonReader.pos); они документированы, не скрыты. PMD/SpotBugs могут выдавать false positives.
- В доступных пользовательских материалах не было оригинального ProfilerPuzzle binary. Репозиторий содержит детерминированный учебный substitute, который не следует выдавать за побайтно идентичную программу.
- Recaf, JProfiler, jconsole и GUI-разбор MAT являются интерактивными действиями. Считать их выполненными можно только после создания и коммита настоящих скриншотов/экспортированных файлов.
- Native OOM demonstration entry point существует, но не запускается в CI: он намеренно исчерпывает process memory. Выполнять только в disposable VM/container с лимитом памяти.
