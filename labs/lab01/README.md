# Лабораторная 01. Память JVM и размеры объектов

## Что реализовано
MemoryProbe по умолчанию работает бесконечно: выделяет объекты с массивами и строками, удерживает скользящее окно и пишет CSV с четырьмя метриками: max, total, free и used heap. Остановка — Ctrl+C. Для короткого прогона есть --samples=N.

## Теория
- Heap хранит объекты и массивы; Java stack хранит кадры вызовов потоков.
- Runtime.maxMemory() — верхняя граница heap; totalMemory() — committed heap; freeMemory() — свободное место внутри committed heap.
- used = total - free — оценка занятого committed heap, не число живых объектов.
- Heap не равен RSS процесса: Metaspace, code cache, thread stacks, JNI malloc и другие native allocations находятся вне Java heap.
- Shallow size — объект, его поля и padding, без объектов за ссылками. Retained size — объём, который станет недостижимым при удалении доминатора.

## Запуск и график
~~~bash
mvn -B package
java -Xms32m -Xmx256m -cp target/classes ru.nsu.glushko.lab01.MemoryProbe --output=memory.csv --delay-ms=100
# остановить Ctrl+C
python -m pip install matplotlib
python scripts/plot_memory.py memory.csv --output=memory-usage.png
~~~
Для ограниченного теста: java -cp target/classes ru.nsu.glushko.lab01.MemoryProbe --samples=100 --delay-ms=20.

На графике покажите четыре ряда. Max обычно постоянен; total меняется ступенчато при расширении heap; free реагирует на аллокации/GC; used — разность total и free. GC может давать резкие скачки. System.gc() не гарантирует немедленную сборку.

## Оценка размера объектов
Универсальной константы нет: учитываются заголовок, поля, ссылки (в том числе compressed oops), выравнивание и padding. Массив дополнительно содержит заголовок и длину; примитивные элементы занимают размер типа, а элементы ссылочного массива — размер ссылки. Для проверки конкретной JVM используйте JOL (org.openjdk.jol) либо MAT shallow size, меняя по одному полю в Payload; результат зависит от версии JVM, архитектуры и флагов.

## Вопросы к защите
**Почему total не равно used?** В total входит свободная часть уже committed heap.
**Почему Runtime не показывает native malloc?** Runtime описывает Java heap, а malloc выделяет память процесса вне heap.
**Можно ли посчитать retained size сложением полей?** Нет, нужно учитывать граф достижимости и dominators.
