# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in /Users/.../Android/sdk/tools/proguard/proguard-android.txt

# Apache POI
-keep class org.apache.poi.** { *; }
-dontwarn org.apache.poi.**
-dontwarn org.apache.xmlbeans.**
-dontwarn org.openxmlformats.**

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *