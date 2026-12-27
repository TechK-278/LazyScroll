# Keep AccessibilityService & TileService entry points referenced from AndroidManifest.xml
-keep public class com.lazyscroll.app.service.ScrollAccessibilityService { *; }
-keep public class com.lazyscroll.app.service.LazyScrollTileService { *; }

# Room entities / DAOs
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Preserve Compose & Coroutines metadata
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
