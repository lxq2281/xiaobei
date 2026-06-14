# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao interface *

# MPAndroidChart
-keep class com.github.mikephil.charting.** { *; }

# Navigation safe args
-keep class com.sky.account.**Args { *; }
