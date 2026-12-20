# ДЗ-09: как читать отчёты PMD, SpotBugs и JaCoCo

## Область анализа
Maven добавляет каталог Gson 2.11.0 как compile source root. В отчёте/CI перед анализом подтверждается наличие 82 исходных Java-файлов и около 18.5 тыс. строк кода; в upstream test tree — 119 Java test files. Отдельные интеграционные JUnit tests в проекте действительно вызывают Gson и проверяют основные сценарии.

## PMD
Откройте target/site/pmd.html. Таблица группирует findings по rule, severity, классу и строке. Для каждого предупреждения:
1. Прочитайте название правила и текст объяснения.
2. Откройте указанный исходник и проверьте контекст.
3. Определите, является ли это дефектом, стилевым замечанием или допустимым исключением.
4. Не отключайте rule без объяснения; при исправлении повторите mvn verify.

PMD работает с исходниками и правилами, а не исполняет код. Нулевое число PMD violations не доказывает отсутствие ошибок времени выполнения.

## SpotBugs
Откройте target/site/spotbugs.html или XML. SpotBugs анализирует скомпилированный bytecode и даёт pattern id, priority, class/method/line и описание пути проблемы.

Для текущей версии Gson 2.11.0 известны характерные findings:
- SE_BAD_FIELD в LinkedTreeMap для полей root/header и других ссылок. Класс объявлен Serializable, но использует writeReplace() для сериализации через LinkedHashMap и readObject() запрещает прямую десериализацию. Поэтому предупреждение о несерилизуемых полях надо проверять вместе с этим proxy serialization path; это pattern-level warning, а не подтверждённый дефект обычной работы Gson.
- SA_FIELD_SELF_ASSIGNMENT на JsonReader.pos. Перед вызовом fillBuffer() код копирует локальную позицию p в поле pos, чтобы сохранить прогресс чтения; это намеренное сохранение cursor, необходимое при дозагрузке буфера.
- В предыдущем анализе SpotBugs также обнаруживал RV_ABSOLUTE_VALUE_OF_HASHCODE в нашем ProfilerPuzzle; оно устранено заменой Math.abs(hashCode) на Integer.toUnsignedLong.

SpotBugs настроен с effort=Max, threshold=High и failOnError=false: предупреждения высокого приоритета остаются в отчёте, но не блокируют сборку. Это сделано намеренно для демонстрации анализа сторонней библиотеки, а не для сокрытия findings.

## JaCoCo
Откройте target/site/jacoco/index.html. Для области ru/nsu/glushko/** и com/google/gson/** доступны:
- instruction coverage — доля байткод-инструкций;
- line coverage — доля исполняемых строк;
- branch coverage — доля ветвей if/switch;
- method/class coverage — методы и классы, затронутые тестами.
Красный/жёлтый/зелёный цвет показывает непокрытые/частично покрытые/покрытые участки. Смотрите не только процент всего пакета, но и конкретный класс/метод. 100% line coverage не гарантирует корректность assertions и всех граничных значений.

## Где настройки
В pom.xml:
- build-helper-maven-plugin включает upstream Gson sources;
- maven-pmd-plugin задаёт анализ исходников и failOnViolation;
- spotbugs-maven-plugin задаёт effort/threshold/failOnError;
- jacoco-maven-plugin задаёт prepare-agent, report phase и includes пакетов.
Отчёты входят в CI artifact lab-reports.
