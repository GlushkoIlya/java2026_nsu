# Лабораторная 06. Shrinking, obfuscation и ProGuard

## Что реализовано
Пять независимых конфигураций ProGuard запускаются на исходном JAR во время mvn verify; создаются отдельные JAR:
- *-proguard-no-op.jar — отключены shrinking/optimization/obfuscation.
- *-proguard-full.jar — shrink + optimize + obfuscate, сохранён только main entry point.
- *-proguard-keep-classes.jar — сохранены выбранные классы по имени.
- *-proguard-keep-method-name.jar — защищены имена методов run(...).
- *-proguard-keep-signature.jar — защищена сигнатура public String run().

Проверяйте содержимое через jar tf и javap -classpath ... -p. CI проверяет наличие всех пяти JAR; сами артефакты прикладываются к запуску Actions.

## Теория
Shrinking удаляет недостижимые элементы; optimization перестраивает код; obfuscation переименовывает классы/поля/методы. -keep защищает выбранные элементы, -keepclassmembers действует при сохранении класса, -keepattributes удерживает метаданные. Reflection, сериализация и JNI часто требуют keep rules.
