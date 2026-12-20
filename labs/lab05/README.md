# Лабораторная 05. Байткод JVM

## Цель
Научиться связывать Java-код с инструкциями JVM и понимать устройство class-файла.

## Теория

Компилятор javac преобразует исходный Java-код в bytecode в .class. JVM интерпретирует байткод и/или компилирует горячие участки JIT-компилятором в машинный код. Байткод не привязан к конкретному CPU.

### Структура class-файла
- magic number CAFEBABE и версия;
- constant pool;
- access flags, имя класса и superclass;
- интерфейсы, поля и методы;
- атрибуты, включая Code, LineNumberTable, StackMapTable.

### Стековая модель
У каждого вызова метода есть frame с local variables и operand stack. Инструкции обычно извлекают значения из operand stack и помещают результат обратно.

### Частые инструкции
- getfield/putfield — чтение/запись поля объекта;
- getstatic/putstatic — статические поля;
- invokevirtual — виртуальный вызов;
- invokestatic — static method;
- invokespecial — конструкторы, private/super вызовы;
- new — создание объекта;
- if* и goto — ветвления и переходы.

Constant pool содержит строки, имена, дескрипторы и символические ссылки, используемые инструкциями.

## Что показать
~~~bash
javap -c -v -classpath target/classes \
  ru.nsu.glushko.lab05.BytecodeDemo
~~~
Найдите в выводе constant pool, Code attribute, вызов метода, чтение поля и условный переход. Сопоставьте их с исходником.

## Что нужно уметь объяснить
- Что такое bytecode и чем он отличается от native machine code.
- Как устроен constant pool.
- Что такое frame, local variables и operand stack.
- Разницу invokevirtual, invokestatic и invokespecial.
- Роль JIT и verifier.

## Вопросы на защите

**Что такое bytecode?** Платформенно-независимые инструкции виртуальной машины Java.

**Что делает JIT?** Компилирует часто исполняемые bytecode участки в машинный код и оптимизирует их.

**Что такое constant pool?** Таблица констант и символических ссылок class-файла.

**Чем invokevirtual отличается от invokestatic?** Первый выбирает реализацию по фактическому типу объекта; второй вызывает статический метод.

**Зачем StackMapTable?** Помогает verifier проверять типы и корректность переходов в байткоде.

**Почему javap не показывает исходный Java?** Он дизассемблирует bytecode; исходные конструкции и имена локальных переменных могли быть потеряны.
