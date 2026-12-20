# Protect the exact method signature and its name.
-keepclassmembers class * {
    public java.lang.String run();
}
-dontwarn
