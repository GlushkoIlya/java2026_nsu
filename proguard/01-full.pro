# Shrink and obfuscate everything except the executable entry point.
-keep public class ru.nsu.glushko.lab06.KeepExamples {
    public static void main(java.lang.String[]);
}
-keepattributes SourceFile,LineNumberTable
-dontwarn
