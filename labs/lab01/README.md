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
python scripts/plot_memory.py memory.csv --output=memory-usage.svg
~~~
Для ограниченного теста: java -cp target/classes ru.nsu.glushko.lab01.MemoryProbe --samples=100 --delay-ms=20.

На графике покажите четыре ряда. Max обычно постоянен; total меняется ступенчато при расширении heap; free реагирует на аллокации/GC; used — разность total и free. GC может давать резкие скачки. System.gc() не гарантирует немедленную сборку.

## Эмпирический эксперимент JOL
В проект добавлен ObjectLayoutExperiment. Он печатает VM details, shallow layout пустого объекта, набора примитивных полей, одного reference field и объекта с массивами/String; затем выводит footprint/printable для достижимого графа.
~~~bash
mvn -B package
java -cp "target/classes:$HOME/.m2/repository/org/openjdk/jol/jol-core/0.17/jol-core-0.17.jar" \
  ru.nsu.glushko.lab01.ObjectLayoutExperiment
~~~
CI сохраняет этот вывод в target/lab01-object-layout.txt. Сравните изменения instanceSize и layout offsets; значения относятся только к текущим JDK/архитектуре/флагам.

## Алгоритм оценки размера объекта
Для shallow size на конкретной JVM:
1. Определите размер заголовка объекта (mark word + class pointer; учитывайте compressed class pointers).
2. Для каждого поля добавьте размер примитива либо размер ссылки (compressed oops или обычный pointer).
3. Добавьте padding до выравнивания объекта, заданного JVM.
4. Для каждого массива отдельно прибавьте array header и поле длины, затем умножьте длину на размер элемента и выровняйте итог.
5. Для retained size обходите граф достижимости от объекта, учитывая общие ссылки только один раз и циклы через identity set; фактический retained size требует dominator tree, а не простого сложения shallow sizes.

Размеры заголовка, ссылки, выравнивание и compressed oops зависят от JVM, архитектуры и флагов. Проведите серию запусков, добавляя к Payload по одному полю каждого примитивного типа, одну ссылку, массив и строку. Сравните изменение shallow size в MAT/JOL с теоретическим расчётом. Для проверки конкретной JVM используйте JOL (org.openjdk.jol) либо MAT; не считайте строку только по длине символов, так как String содержит заголовок, ссылки и backing storage.

## Вопросы к защите
**Почему total не равно used?** В total входит свободная часть уже committed heap.
**Почему Runtime не показывает native malloc?** Runtime описывает Java heap, а malloc выделяет память процесса вне heap.
**Можно ли посчитать retained size сложением полей?** Нет, нужно учитывать граф достижимости и dominators.
