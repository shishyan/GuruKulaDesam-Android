# Keep kotlinx.serialization serializers & data classes
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class org.gurukuladesam.app.data.model.**$$serializer { *; }
-keepclassmembers class org.gurukuladesam.app.data.model.** {
    *** Companion;
}
-keepclasseswithmembers class org.gurukuladesam.app.data.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# WebView JS bridge safety
-keepattributes JavascriptInterface
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
