# RentOne ProGuard rules

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Billing
-keep class com.android.billingclient.** { *; }

# Domain models (DataStore / serialization by name)
-keep class com.rentone.app.domain.model.** { *; }

# Credentials / Google Sign-In
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn com.google.android.gms.**

# Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
