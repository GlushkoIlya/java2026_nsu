# ДЗ-08: debugger и profiler walkthrough

## Рабочая нагрузка
Запуск:
~~~bash
mvn -B package
java -cp target/classes ru.nsu.glushko.lab08.ThreadPuzzle
~~~
Режим по умолчанию бесконечно чередует 100 созданий потоков (каждый ждёт в sleep) и 100 прерываний/завершений. Параллельно работают два потока: cascade-a вызывает a -> a1 -> a2 со sleep 1/2/3 секунды; cascade-b вызывает b -> b1 -> b2 с 100 000 случайных умножений и Thread.yield() в каждом методе.

## Debugger
Подключите IntelliJ IDEA debugger к процессу или запустите main под debugger. Поставьте breakpoints в a, a1, a2, b, b1, b2 и в цикле создания/прерывания потоков. Далее:
1. На cascade-a используйте Step Into, чтобы пройти a -> a1 -> a2; запишите локальные значения и стеки, обратите внимание на sleep.
2. На cascade-b используйте Step Into/Over/Out и сравните стек с cascade-a; Thread.yield() отдаёт планировщику возможность переключить поток, но не гарантирует переключение.
3. На lifecycle-sleeper-* покажите TIMED_WAITING; после прерывания поток переходит к завершению.
4. Сделайте несколько снимков при создании и завершении, чтобы показать число потоков около 100 в фазах роста и спада.

## JProfiler
В JProfiler откройте Attach to JVM и подключитесь к PID. Снимите:
- Thread History/Timeline — рост/снижение количества потоков и states;
- CPU Call Tree/Hot Spots — время в a/a1/a2 и b/b1/b2; сравните total (inclusive) и self time;
- Allocation Call Tree/Hot Spots — объекты Thread, Runnable и объекты, создаваемые workload; сгруппируйте по классу и call stack;
- Thread Monitor/Lock Contention — ожидания мониторов, если они есть в отдельном профилируемом режиме.
Экспортируйте snapshots и screenshots в docs/evidence/lab08/ после фактической GUI-сессии.

## JFR — воспроизводимый профиль без GUI
Дополнительно можно собрать Java Flight Recorder:
~~~bash
java -cp target/classes ru.nsu.glushko.lab08.ThreadPuzzle --profile --forever &
PID=$!
jcmd $PID JFR.start name=lab08 settings=profile duration=30s filename=lab08.jfr
# дождаться завершения записи
jfr summary lab08.jfr
kill $PID
~~~
В --profile создаются CPU, sleep, lock contention и allocation сценарии; последний удерживает созданный массив в volatile поле, чтобы JIT не устранил allocation.

## ProfilerPuzzle
В исходных доступных материалах не было исходного бинарного файла ProfilerPuzzle, упомянутого в условии. Класс ru.nsu.glushko.lab08.ProfilerPuzzle — детерминированный replacement: принимает username, выводит T1/T2/T3 и запускает вложенный A->B->C->D:
~~~bash
java -cp target/classes ru.nsu.glushko.lab08.ProfilerPuzzle GlushkoIlya
~~~
Эту замену нельзя считать побайтно эквивалентной отсутствующему бинарному puzzle; для точного решения нужен оригинальный файл/ссылка.
