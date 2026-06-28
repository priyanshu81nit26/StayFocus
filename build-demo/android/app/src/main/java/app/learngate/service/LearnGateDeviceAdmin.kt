package app.learngate.service

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast

class LearnGateDeviceAdmin : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Log.d("LearnGateAdmin", "Device admin enabled - anti-uninstall active")
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Log.d("LearnGateAdmin", "Device admin disabled - protection removed")
        Toast.makeText(context, "LearnGate protection has been disabled", Toast.LENGTH_LONG).show()
    }

    override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
        return "Disabling LearnGate protection will allow your child to uninstall the app. Are you sure?"
    }
}
