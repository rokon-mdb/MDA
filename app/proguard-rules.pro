# ========== PROJECT SPECIFIC PROGUARD RULES ==========

# ========== HILT/DAGGER RULES ==========
-keep class dagger.hilt.** { *; }
-keep @dagger.hilt.android.AndroidEntryPoint class * { *; }
-keep @dagger.hilt.InstallIn class * { *; }
-keepclassmembers class * {
    @javax.inject.Inject <init>(...);
}
-keep class * extends androidx.lifecycle.ViewModel { *; }

# ========== DATA MODEL PROTECTION ==========

# Keep ALL data models and their members
-keep class app.movie_discovery_app.data.model.** { *; }

# Keep nested classes inside models
-keep class app.movie_discovery_app.data.model.**$* { *; }

# Keep Room entities
-keep @androidx.room.Entity class * { *; }
-keep class * extends androidx.room.RoomDatabase { *; }

# Keep Room entity classes
-keep class app.movie_discovery_app.data.local.entity.** { *; }

# ========== MOSHI SERIALIZATION ==========

# Keep Moshi annotated classes
-keep @com.squareup.moshi.JsonClass class * { *; }

# Keep Moshi field names
-keepnames class app.movie_discovery_app.data.model.** {
    @com.squareup.moshi.Json <fields>;
}

# ========== RETROFIT ==========

# Keep Retrofit continuations
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation

# Keep Retrofit response types
-keep,allowobfuscation,allowshrinking class retrofit2.Response

# ========== NAVIGATION COMPONENT ==========

# Keep Navigation component
-keep class androidx.navigation.* { *; }

# Keep Safe Args generated classes
-keep class **$Args { *; }
-keep class **$Directions { *; }

# ========== ANDROID/KOTLIN ESSENTIALS ==========

# Keep parcelable implementations
-keep class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

# Keep annotations
-keepattributes *Annotation*

# Keep signature for generic types
-keepattributes Signature

# ========== LOG REMOVAL (OPTIONAL) ==========
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** i(...);
    public static *** w(...);
    public static *** e(...);
    public static *** v(...);
}