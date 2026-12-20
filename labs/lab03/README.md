# Лабораторная 03. JNI и native memory

## Что реализовано
Bean содержит примитивные типы, String, ссылку на Bean, массивы примитивов и объектов. JNI-примеры реализуют String.length в UTF-16 code units, вызов Java-метода из C, изменение поля объекта, выделение/освобождение 1 KiB и native struct, управляемую Java-ошибку через цепочку native-функций, native crash call chain и отдельный native OOM-режим.

## Сборка и безопасная демонстрация
~~~bash
bash native/build.sh
java -Djava.library.path=target/native -cp target/classes ru.nsu.glushko.lab03.NativeDemo
~~~
javac -h генерирует JNI headers в target/generated-sources/jni. Native build содержит debug symbols (-g) и frame pointers; Linux stack traces можно сопоставлять с исходниками через addr2line и gdb.

## Native crash и OOM
Crash демонстрация завершает только отдельный Java процесс:
~~~bash
bash scripts/run_native_crash.sh
~~~
После падения изучите hs_err_pid*.log и core dump в gdb; для символизации адресов используйте addr2line на liblab03.so. Не запускайте в IDE-процессе с несохранённой работой. NativeOomDemo намеренно удерживает native allocations и должен запускаться только в disposable container/VM с жёстким лимитом памяти.

NativeDemo печатает Runtime метрики до и после malloc(1 KiB). Runtime.xxxMemory() измеряет Java heap и не обязан отражать native allocation.

Отдельный native OOM entry point запускайте только внутри disposable контейнера с жёстким лимитом памяти. Например, если target/native и target/classes собраны на Linux:
~~~bash
docker run --rm --memory=128m --memory-swap=128m \
  -v "$PWD:/work" -w /work eclipse-temurin:17-jdk \
  bash -lc 'java -Djava.library.path=target/native -cp target/classes ru.nsu.glushko.lab03.NativeOomDemo'
~~~
Контейнер/VM может аварийно завершить процесс или быть убит OOM killer; не выполняйте этот эксперимент на хостовом процессе без лимита.

## Теория
JNIEnv* — таблица JNI API текущего потока. Local references живут в рамках вызова, длительные ссылки требуют GlobalRef. Native memory не освобождается Java GC автоматически: соответствующий free обязателен. Некорректные указатели могут завершить весь процесс JVM.
