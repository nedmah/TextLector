# Native code reads config fields and calls Kotlin back by name: keep these packages as is
-keep class com.k2fsa.sherpa.onnx.** { *; }
-keep class com.googlecode.tesseract.android.** { *; }

# Optional codecs of PdfBox-Android and Apache Commons Compress that the app doesn't ship
-dontwarn com.gemalto.jp2.**
-dontwarn org.tukaani.xz.**
-dontwarn com.github.luben.zstd.**
-dontwarn org.brotli.dec.**
-dontwarn org.objectweb.asm.**

# JVM-only references in Ktor / logging
-dontwarn java.lang.management.**
-dontwarn org.slf4j.**

# Readable stack traces in Crashlytics (deobfuscated with the uploaded mapping)
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# RuStore SDK: its Unity wrappers state minification is unsupported; keep it as is to be safe (rustore flavor)
-keep class ru.rustore.sdk.** { *; }
-dontwarn ru.rustore.sdk.**

# Don't let R8 remove "unused" members of our code. ParagraphSpeakerImpl.scope looks unused, but it is what keeps
# the settings collector alive: without it the collector is garbage collected and voice changes are ignored.
-keep class com.nedmah.textlector.** { *; }
-dontobfuscate

# Play-review-ktx
-dontwarn com.google.android.gms.common.annotation.NoNullnessRewrite
