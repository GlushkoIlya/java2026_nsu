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

## Полезные материалы
- [Диагностика ДЗ-02](docs/lab02-diagnostics.md)
- [Ручной Recaf walkthrough](docs/recaf-lab05.md)
- [Статус и границы автоматической проверки](docs/implementation-status.md)
- [Полный benchmark 128x128/1024x1024 при -O0/-O2/-O3](scripts/run_matrix_benchmarks.sh)
- [Построение графика памяти](scripts/plot_memory.py)

Ветка с реализацией: implementation/labs-01-09. Проверки и отчёты публикуются в GitHub Actions artifacts.
