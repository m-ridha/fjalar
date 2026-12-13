# Fjalar release R8 rules.

# Preserve line numbers so release stack traces stay readable with the archived mapping.txt.
-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# AndroidFusedLocationAdapter reads this static field reflectively via Class.getField("isServiceRunning").
# The service class name itself is kept through its manifest declaration.
-keepclassmembers class com.muhammadridha.fjalar.FjalarLocationService {
    public static volatile boolean isServiceRunning;
}

# Strip non-error logging from release builds. Log.e is intentionally retained.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
}
