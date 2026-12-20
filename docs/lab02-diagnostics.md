# ДЗ-02: протокол heap/thread dump и jconsole

## Живая программа
Соберите проект и запустите приложение:
~~~bash
mvn -B package
java -Xms64m -Xmx256m -cp target/classes ru.nsu.glushko.lab02.HeapAndThreadsDemo
~~~
В консоли появится PID. У приложения 10 потоков heap-sleeper, у каждого собственная Bean и ссылка на Singleton; Beans образуют кольцо через next и содержат self-ссылку.

## Снять heap dump, thread dump и команды jcmd
В другом терминале:
~~~bash
jmap -dump:live,format=b,file=heap.hprof <pid>
jstack -l <pid> > threads.txt
jcmd <pid> VM.version
jcmd <pid> GC.class_histogram > histogram.txt
jcmd <pid> Thread.print > threads-jcmd.txt
~~~
HPROF — бинарный формат. Начальные байты/строку формата можно посмотреть командой file heap.hprof или strings heap.hprof | head; обычный thread dump — текстовый файл с секциями потоков, stack frames и состояниями java.lang.Thread.State.

## Разбор heap dump
Откройте heap.hprof в Eclipse MAT, VisualVM или IntelliJ Profiler:
1. В Histogram найдите HeapAndThreadsDemo$Bean, byte[], Object[] и ArrayList.
2. В Dominator Tree выберите ROOTS/list и просмотрите Shallow Heap и Retained Heap.
3. В Path to GC Roots найдите путь от static ROOTS к Bean; откройте ссылки self, next, массивы и коллекцию.
4. Покажите циклический граф Bean.next. Цикл сам по себе не является утечкой: GC собирает недостижимые циклы, но здесь граф удерживается static GC root.
5. Сравните shallow size одного Bean и retained size графа, который он доминирует.

## Разбор thread dump и jconsole
В threads.txt и threads-jcmd.txt найдите heap-sleeper-*; ожидаемое состояние — TIMED_WAITING (sleep). Укажите stack frame Thread.sleep. В jconsole подключитесь к локальному PID:
- Overview: графики heap, threads, classes и CPU load.
- Memory: Heap/Non-Heap, memory pools, used/committed/max, запуск GC.
- Threads: список/состояния потоков, stack trace, обнаружение deadlock.
- Classes: загруженные классы и динамика загрузки.
- VM Summary: версия JVM, аргументы запуска, classpath, параметры heap.
- MBeans: управляемые компоненты JVM и их атрибуты/операции.
Сохраните скриншоты Overview, Memory и Threads после реального подключения.

## OOM и автоматический heap dump
Запускайте только отдельным процессом:
~~~bash
mkdir -p target/oom
java -Xms16m -Xmx64m -XX:+HeapDumpOnOutOfMemoryError \
  -XX:HeapDumpPath=target/oom/heap-after-oom.hprof \
  -cp target/classes ru.nsu.glushko.lab02.HeapAndThreadsDemo --oom
~~~
Флаг --oom запускает отдельный oom-allocator thread, удерживающий byte[]. Ожидается OutOfMemoryError и HPROF dump. Откройте этот dump и покажите доминирующие byte[] и удерживающий список. Не запускайте в основной IDE/JVM: это намеренное исчерпание памяти.
