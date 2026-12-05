package app.dualprofile

import android.app.Activity
import android.app.AlertDialog
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dpm = getSystemService(DevicePolicyManager::class.java)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }
        val status = TextView(this).apply { textSize = 18f }
        val button = Button(this)
        val deleteButton = Button(this).apply { text = "ลบโปรไฟล์นี้" }
        layout.addView(status)
        layout.addView(button)
        setContentView(layout)

        if (dpm.isProfileOwnerApp(packageName)) {
            // กำลังรันอยู่ใน Work Profile แล้ว
            status.text = "อยู่ใน Work Profile แล้ว\nเปิด Play Store ในโปรไฟล์นี้ แล้วติดตั้ง Claude"
            button.text = "เปิด Play Store"
            button.setOnClickListener {
                packageManager.getLaunchIntentForPackage("com.android.vending")
                    ?.let(::startActivity)
                    ?: Toast.makeText(this, "ไม่พบ Play Store ในโปรไฟล์", Toast.LENGTH_LONG).show()
            }
            layout.addView(deleteButton)
            deleteButton.setOnClickListener { confirmDelete(dpm) }
        } else {
            status.text = "ยังไม่ได้สร้าง Work Profile\nกดปุ่มเพื่อสร้างพื้นที่แยกสำหรับ Claude บัญชีที่ 2"
            button.text = "สร้าง Work Profile"
            button.setOnClickListener { startProvisioning() }
        }
    }

    private fun startProvisioning() {
        val intent = Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE).putExtra(
            DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME,
            ComponentName(this, AdminReceiver::class.java)
        )
        if (intent.resolveActivity(packageManager) == null) {
            Toast.makeText(this, "เครื่องนี้ไม่รองรับ Work Profile", Toast.LENGTH_LONG).show()
            return
        }
        startActivityForResult(intent, 1)
    }

    /** ลบ Work Profile ทั้งก้อน (Claude ตัวที่ 2 และข้อมูลในโปรไฟล์จะหายหมด) */
    private fun confirmDelete(dpm: DevicePolicyManager) {
        AlertDialog.Builder(this)
            .setTitle("ลบโปรไฟล์?")
            .setMessage("แอปและข้อมูลทั้งหมดในโปรไฟล์นี้จะถูกลบถาวร (Claude บัญชีหลักไม่กระทบ)")
            .setPositiveButton("ลบ") { _, _ -> dpm.wipeData(0) }
            .setNegativeButton("ยกเลิก", null)
            .show()
    }
}
