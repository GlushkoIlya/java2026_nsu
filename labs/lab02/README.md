# Лабораторная 02. Heap dump и thread dump

## Цель
Научиться создавать и анализировать heap dump и thread dump, находить GC roots, удерживающие ссылки и состояния потоков.

## Теория
Heap dump — снимок объектов Java heap. В анализаторе памяти полезно смотреть dominator tree, retained heap, incoming/outgoing references и пути от GC roots. Retained size показывает память, которая может стать недостижимой при удалении объекта-доминатора; shallow size — только размер самого объекта.

Thread dump — снимок потоков и их стеков. Состояния RUNNABLE, BLOCKED, WAITING и TIMED_WAITING помогают понять, исполняется ли поток, ждёт монитор или ожидает событие.

## Практика
HeapAndThreadsDemo создаёт связанный цикл объектов, удерживаемый static GC root, и несколько потоков ожидания. По умолчанию программа остаётся работать для подключения анализатора. Аргумент --seconds=N ограничивает время. Аргумент --oom намеренно вызывает OutOfMemoryError — используйте его только в отдельном процессе с небольшим -Xmx.

## Команды
~~~bash
java -Xms64m -Xmx256m -cp target/classes ru.nsu.glushko.lab02.HeapAndThreadsDemo
jcmd <pid> GC.heap_dump heap.hprof
jcmd <pid> Thread.print
jcmd <pid> GC.class_histogram
~~~

## Вопросы на защите
**Что такое GC root?** Корень достижимости, например ссылка из static-поля, активного stack frame или JNI global reference.

**Shallow vs retained size?** Shallow — размер одного объекта; retained — объём, который перестал бы быть достижимым при удалении выбранного объекта.

**Почему цикл объектов не обязательно утечка?** GC собирает циклы, если они недостижимы от GC roots.

**Что искать при deadlock?** Циклическое ожидание мониторов; jcmd Thread.print обычно показывает блокировки и deadlock report.
