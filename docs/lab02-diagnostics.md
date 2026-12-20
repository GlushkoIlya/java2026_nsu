# ДЗ-02: протокол диагностики

Сборка и запуск:

~~~bash
mvn -B package
java -Xms64m -Xmx256m -cp target/classes ru.nsu.glushko.lab02.HeapAndThreadsDemo
~~~

В другом терминале найдите PID из вывода и снимите дампы:

~~~bash
jmap -dump:live,format=b,file=heap.hprof <pid>
jstack -l <pid> > threads.txt
jcmd <pid> VM.version
jcmd <pid> GC.class_histogram
jcmd <pid> Thread.print
jconsole <pid>
~~~

Откройте heap.hprof в Eclipse MAT / VisualVM / IntelliJ. Покажите GC Roots, цепочку Bean.next, self-ссылки, массивы, ArrayList и shallow/retained heap в Dominator Tree. В threads.txt найдите heap-sleeper-* и их TIMED_WAITING.

Отдельный OOM-сценарий (только в отдельном процессе с ограниченной памятью):

~~~bash
mkdir -p target/oom
java -Xms16m -Xmx64m -XX:+HeapDumpOnOutOfMemoryError \
  -XX:HeapDumpPath=target/oom/heap-after-oom.hprof \
  -cp target/classes ru.nsu.glushko.lab02.HeapAndThreadsDemo --oom
~~~

Не запускайте OOM-сценарий в IDE или в процессе с важной работой: это намеренно исчерпывает heap. После завершения проверьте, что создан HPROF dump, и найдите доминантные массивы byte[] в MAT.
