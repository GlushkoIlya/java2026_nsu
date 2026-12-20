# Java 2026 — лабораторные 01–09

Java 17. Сборка: mvn -B clean verify. JNI на Linux/macOS: bash native/build.sh.
Gson 2.11.0 source is included as a pinned Git submodule for ДЗ-09.

## Лабораторные и теория
Откройте каталог labs, затем выберите нужную работу. Каждая папка содержит условия, теорию, команды запуска и материалы для защиты.

- [Лабораторная 01](labs/lab01/README.md) — память JVM и график heap.
- [Лабораторная 02](labs/lab02/README.md) — heap/thread dumps.
- [Лабораторная 03](labs/lab03/README.md) — JNI и native memory.
- [Лабораторная 04](labs/lab04/README.md) — Java/C matrix benchmark.
- [Лабораторная 05](labs/lab05/README.md) — bytecode и Recaf.
- [Лабораторная 06](labs/lab06/README.md) — пять сценариев ProGuard.
- [Лабораторная 07](labs/lab07/README.md) — Java Agent, retry, premain/agentmain.
- [Лабораторная 08](labs/lab08/README.md) — многопоточность, debugger и profiler.
- [Лабораторная 09](labs/lab09/README.md) — Gson + PMD/SpotBugs/JaCoCo.

## Практические протоколы и артефакты
- [Heap/thread dump, MAT и jconsole](docs/lab02-diagnostics.md)
- [Native crash, gdb и addr2line](docs/lab03-native-debugging.md)
- [Recaf: декомпиляция и правка class-файла](docs/recaf-lab05.md)
- [JProfiler/JFR и debugger walkthrough](docs/lab08-profiler-walkthrough.md)
- [PMD, SpotBugs и JaCoCo reports](docs/lab09-analysis.md)
- [Статус реализации и ограничения](docs/implementation-status.md)
- [Benchmark 128x128/1024x1024 при -O0/-O2/-O3](scripts/run_matrix_benchmarks.sh)
- [График четырёх heap-метрик](scripts/plot_memory.py)

Ветка с реализацией: implementation/labs-01-09. Проверки и демонстрационные материалы публикуются в GitHub Actions artifact lab-reports.
