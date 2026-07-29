# Room
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Hilt
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper
-keepclassmembers class * {
    @javax.inject.Inject <init>(...);
}

# Coroutines
-keepclassmembers class kotlinx.coroutines.** {
    internal volatile <fields>;
}

# Keep DataStore & Room Entities
-keep class com.rapihhp.app.core.database.entity.** { *; }
-keep class com.rapihhp.app.core.model.** { *; }
