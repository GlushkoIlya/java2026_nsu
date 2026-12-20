# Руководство и интерпретация

## ДЗ-01
MemoryProbe пишет max/total/free/used в CSV. used=total-free; total — committed heap, max — JVM limit, это не RSS. Рост total ступенчатый, free падает при аллокациях и восстанавливается после GC. Shallow size включает заголовок объекта (обычно 12/16 байт), поля, padding; ссылка обычно 4/8 байт; массив добавляет длину и выравнивание. Значения зависят от JVM/архитектуры/флагов.

## ДЗ-02
Запуск OOME: `java -Xmx64m -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=heap.hprof ... HeapAndThreadsDemo --oom`. Команды: `jcmd PID GC.heap_dump heap.hprof`, `jstack PID > threads.txt`, `jcmd PID VM.command_line`, `jcmd PID GC.class_histogram`. HPROF начинается с JAVA PROFILE; thread dump — текстовые заголовки потоков, состояния и stack traces. Shallow size — сам объект; retained size — объекты, которые станут недостижимыми при удалении данного объекта/доминируемой группы. JConsole вкладки Overview/Memory/Threads/Classes/VM/MBeans.

## ДЗ-03
`native/build.sh` использует javac -h и gcc. malloc в C обычно вне Java heap, поэтому Runtime.freeMemory не отражает 1 KiB native malloc. Crash/OOME в native коде опасен и выключен по умолчанию; gdb/lldb + -g -O0 нужны для native backtrace.

## ДЗ-04
MatrixBenchmark сравнивает одинаковые входы, проверяет результат и выполняет warmup. `C_OPT=-O0 native/build.sh` или `C_OPT=-O3 native/build.sh`. Повторить несколько раз и сравнить медианы; JIT и CPU влияют на результат.

## ДЗ-05
`javap -c -v -classpath target/classes ru.nsu.glushko.lab05.BytecodeDemo` показывает constant pool, invoke*, getfield/putfield, переходы if и циклы. Recaf можно использовать для просмотра/правки копии class-файла, после чего проверить запуск.

## ДЗ-06
ProGuard запускается профилем `mvn -Pproguard proguard:proguard`. Конфигурации примеров в proguard/: no-op, shrink/obfuscate, keep class, keep method name, keep signature.

## ДЗ-07
Manifest содержит Premain-Class/Agent-Class. premain запускается при старте с -javaagent; agentmain требует Attach API/права attach. Трансформер Javassist обрабатывает только @Trace, логирует аргументы и время, retry до трех попыток. Для attach используйте VirtualMachine.attach(pid), loadAgent(path).

## ДЗ-08
ThreadPuzzle создает/останавливает 100 спящих потоков и содержит a/a1/a2 и b/b1/b2. Поставьте breakpoint в a2/b2; исследуйте frames/variables и thread timeline. Для allocation профилирования используйте VisualVM/JProfiler. Внешний ProfilerPuzzle из исходного задания не приложен — T1/T2/T3 нельзя вычислить без него.

## ДЗ-09
PMD — правила исходного кода; SpotBugs — вероятные дефекты байткода; JaCoCo — покрытие. `mvn verify` генерирует отчеты в target/site; JaCoCo include ограничивает анализ пакетом ru/nsu/glushko/**.
