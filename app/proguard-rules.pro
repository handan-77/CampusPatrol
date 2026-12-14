# 高德地图 SDK 混淆保留
-keep class com.amap.api.** { *; }
-keep class com.autonavi.** { *; }
# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
