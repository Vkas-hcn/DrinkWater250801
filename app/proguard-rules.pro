-keep class com.sym.path.etic.drinkwater.WaterRecord { *; }
-keep class com.sym.path.etic.drinkwater.DailyStats { *; }
-keep class com.sym.path.etic.drinkwater.WaterOption { *; }


-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

