# ДЗ-03: native crash и символизация JNI

Безопасные JNI-примеры запускаются командой:
~~~bash
bash native/build.sh
java -Djava.library.path=target/native -cp target/classes ru.nsu.glushko.lab03.NativeDemo
~~~

Для контролируемого native crash используется отдельный процесс:
~~~bash
bash scripts/run_native_crash.sh
~~~
Не запускайте этот пример в JVM с несохранённой работой. После завершения изучите hs_err_pid*.log: разделы Problematic frame, Native frames и Java frames. Библиотека собирается с debug symbols (-g) и сохранёнными frame pointers.

Linux postmortem:
~~~bash
gdb "$(readlink -f "$(command -v java)")" core
(gdb) bt
(gdb) thread apply all bt
~~~
Если core не создан, можно открыть hs_err_pid*.log и использовать адрес/смещение проблемного кадра:
~~~bash
addr2line -Cfipe target/native/liblab03.so <relative-address>
nm -anC target/native/liblab03.so | grep crashLevel
~~~
Native call chain имеет noinline уровни crashLevelOne -> crashLevelTwo -> crashLevelThree; в gdb сопоставьте кадры с native/lab03.c. На CI проверяется изолированное завершение дочерней JVM; разбор core/gdb выполняется на Linux desktop/runner с разрешёнными core dumps.
