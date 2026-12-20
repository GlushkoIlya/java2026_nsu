# Лабораторная 05. Байткод JVM

## Что реализовано
BytecodeDemo содержит String.length, вызов метода объекта, изменение его поля, класс Value с полем value, ручную insertion sort, заполнение списка псевдослучайными объектами и печать сортированного результата.

## Байткод
~~~bash
mvn -B package
javap -classpath target/classes -c -v ru.nsu.glushko.lab05.BytecodeDemo
~~~
CI выполняет ту же команду и сохраняет target/lab05-bytecode.txt в artifact lab-reports. В выводе найдите constant pool, getfield/putfield, вызовы методов, if*, goto, циклы и атрибуты Code/StackMapTable.

## Recaf
Практический GUI-проход со сменой тела метода, экспортом и проверкой результата описан в docs/recaf-lab05.md. Экспортированный класс нужно запускать отдельно от исходного JAR. Сохраните скриншоты в docs/evidence/recaf/.

## Теория
Байт-код исполняется JVM и не привязан к CPU. Вызов метода использует frame с local variables и operand stack. javap дизассемблирует class-файл, но не восстанавливает точный исходный Java-код.
