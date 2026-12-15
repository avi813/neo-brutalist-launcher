# Keep Compose and DataStore classes intact under R8
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keep class com.monolith.launcher.data.model.** { *; }
