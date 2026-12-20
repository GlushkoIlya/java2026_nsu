# Лабораторная 02. Heap dump и thread dump

## Что реализовано
HeapAndThreadsDemo создаёт singleton, десять Bean с примитивами, строками, массивами, ArrayList, self-ссылкой и циклическими ссылками. Каждый спящий поток удерживает ссылку на singleton и собственный Bean. Аргумент --oom включает вредный поток аллокации массивов.

## Запуск
~~~bash
mvn -B package
java -Xms64m -Xmx256m -cp target/classes ru.nsu.glushko.lab02.HeapAndThreadsDemo
~~~
После вывода PID в другом терминале:
~~~bash
jmap -dump:live,format=b,file=heap.hprof <pid>
jstack -l <pid> > threads.txt
jcmd <pid> VM.version
jcmd <pid> GC.class_histogram
jcmd <pid> Thread.print
jconsole <pid>
~~~
Дополнительная последовательность и разбор MAT — в docs/lab02-diagnostics.md.

## OOM и heap dump
Запускайте только в отдельном процессе:
~~~bash
mkdir -p target/oom
java -Xms16m -Xmx64m -XX:+HeapDumpOnOutOfMemoryError \
  -XX:HeapDumpPath=target/oom/heap-after-oom.hprof \
  -cp target/classes ru.nsu.glushko.lab02.HeapAndThreadsDemo --oom
~~~
Ожидаемое завершение — OutOfMemoryError и HPROF файл. В MAT найдите byte[], dominator tree, пути от GC Roots и удерживающий список. В thread dump найдите heap-sleeper-* в TIMED_WAITING.

## Теория
Shallow size включает сам объект; retained size — всё, что станет недостижимым при удалении доминатора. Цикл ссылок не является утечкой, если на него нет пути от GC Roots. jmap/jcmd снимают heap dump, jstack/jcmd Thread.print — thread dump, jconsole показывает live-мониторинг JVM.
