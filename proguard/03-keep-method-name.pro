# Members can be optimized/removed, but run(...) names are not obfuscated.
-keepclassmembernames class * {
    *** run(...);
}
-dontwarn
