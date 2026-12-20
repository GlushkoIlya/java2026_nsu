# A true no-op: keep every class/member and disable all transformations.
# The Maven ProGuard plugin also emits a seeds file, which requires at least one -keep rule.
-dontshrink
-dontoptimize
-dontobfuscate
-keep class ** {
    *;
}
-dontwarn
