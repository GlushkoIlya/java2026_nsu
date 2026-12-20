# Лабораторная 08. Профилирование многопоточного приложения

## Что реализовано
Режим по умолчанию:
- бесконечный цикл с шагом 100 ms;
- первые 100 шагов создают 100 потоков, каждый остаётся в sleep;
- следующие 100 шагов по одному прерывают и завершают созданные потоки; цикл повторяется;
- параллельно работают два потока, раз в цикл вызывающие каскады a -> a1 -> a2 (sleep 1/2/3 sec) и b -> b1 -> b2 (по 100 000 случайных умножений и Thread.yield()).

Запуск и остановка Ctrl+C:
~~~bash
mvn -B package
java -cp target/classes ru.nsu.glushko.lab08.ThreadPuzzle
~~~

## Отладка и JProfiler/JFR
Поставьте breakpoint в a, a1, a2, b, b1, b2; остановите процесс, переключитесь между cascade-a, cascade-b и lifecycle-sleeper-*; исследуйте stack/local variables и выполните Step Into/Over/Out. В JProfiler/JFR покажите число потоков, allocations и inclusive/total time каждого метода в каскаде. Для JFR:
~~~bash
jcmd <pid> JFR.start name=lab08 settings=profile duration=60s filename=lab08.jfr
~~~

Подробный сценарий по breakpoints, JProfiler Thread History/CPU/Allocation Call Trees и JFR export — в docs/lab08-profiler-walkthrough.md. CI сохраняет короткую JFR-запись из режима --profile; для полного GUI анализа подключитесь к бесконечному основному режиму.

## ProfilerPuzzle
В репозитории есть воспроизводимый ProfilerPuzzle, принимающий username:
~~~bash
java -cp target/classes ru.nsu.glushko.lab08.ProfilerPuzzle GlushkoIlya
~~~
Он печатает свои параметры T1/T2/T3 и выполняет вложенные ожидания A->B->C->D; решайте задачу по inclusive/total times. Важно: первоначально распространявшийся отдельный файл ProfilerPuzzle в доступных материалах репозитория отсутствовал, поэтому это детерминированная замена, а не побайтная копия того бинарного файла.
