# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep enum names/values used by remote JSON parsing (LiveSecretsFeedParser) and SharedPreferences persistence
-keep enum com.example.catgames.** { *; }
-keepclassmembers enum com.example.catgames.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
    <fields>;
}
