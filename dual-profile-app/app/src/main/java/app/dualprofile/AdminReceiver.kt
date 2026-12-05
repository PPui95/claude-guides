package app.dualprofile

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.Context
import android.content.Intent

class AdminReceiver : DeviceAdminReceiver() {

    override fun onProfileProvisioningComplete(context: Context, intent: Intent) {
        val dpm = context.getSystemService(DevicePolicyManager::class.java)
        val admin = getComponentName(context)

        dpm.setProfileName(admin, "Claude 2")

        // เปิด Play Store และบริการ Google ในโปรไฟล์ เพื่อติดตั้ง Claude ได้
        listOf("com.android.vending", "com.google.android.gms", "com.google.android.gsf")
            .forEach { runCatching { dpm.enableSystemApp(admin, it) } }

        dpm.setProfileEnabled(admin)

        context.startActivity(
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}
