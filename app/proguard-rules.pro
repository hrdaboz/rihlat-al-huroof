# Keep Room database entities and DAOs
-keep class com.rihlat.huroof.core.data.local.** { *; }
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.**
