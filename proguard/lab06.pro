# Preserve the lab's executable entry point and reflection/annotation metadata.
-keep public class ru.nsu.glushko.lab06.KeepExamples {
    public static void main(java.lang.String[]);
}
-keep public class ru.nsu.glushko.lab06.KeepExamples$Preserved {
    public java.lang.String run();
}
-keep @interface ru.nsu.glushko.lab07.Trace
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-dontwarn
