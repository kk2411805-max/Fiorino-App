-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

-keepclassmembers class * {
    @androidx.car.app.annotations.RequiresCarApi <fields>;
    @androidx.car.app.annotations.RequiresCarApi <methods>;
}

-keep public class com.kadir.fiorinocockpit.car.FiorinoCarAppService
-keep public class com.kadir.fiorinocockpit.car.FiorinoCarSession
-keep public class com.kadir.fiorinocockpit.car.FiorinoMainScreen
