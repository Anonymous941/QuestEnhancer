package org.codeberg.anonymous950.questenhancer

import android.content.Context
import android.os.IBinder
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XSharedPreferences
import de.robv.android.xposed.XposedHelpers


object VrUsbHooks {
    private val preferences = XSharedPreferences(BuildConfig.APPLICATION_ID, "xposed_preferences")

    fun install(cl: ClassLoader) {
        val serviceManager = XposedHelpers.findClass(
            "android.os.ServiceManager", cl
        )
        val iUsbManagerStub = XposedHelpers.findClass(
            "android.hardware.usb.IUsbManager\$Stub", cl
        )
        XposedHelpers.findAndHookMethod(
            "com.oculus.os.vrusb.MtpReceiver",
            cl,
            "showVrUiDialog",
            Context::class.java,
            object : XC_MethodHook() {
                override fun beforeHookedMethod(param: MethodHookParam) {
                    preferences.reload()
                    if (preferences.getBoolean("always_allow_mtp", false)) {
                        val usbBinder = XposedHelpers.callStaticMethod(
                            serviceManager, "getService", "usb"
                        ) as IBinder?
                        val usbManager = XposedHelpers.callStaticMethod(
                            iUsbManagerStub, "asInterface", usbBinder
                        )

                        XposedHelpers.callMethod(usbManager, "setCurrentFunction", "mtp", true)

                        param.result = null
                    }
                }
            })
    }
}