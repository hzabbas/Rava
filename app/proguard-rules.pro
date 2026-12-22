# Keep Media3 service and session classes referenced from the manifest.
-keep class androidx.media3.session.** { *; }
-keep class androidx.media3.exoplayer.** { *; }

# Room generated implementations are looked up reflectively.
-keep class * extends androidx.room.RoomDatabase { <init>(); }
