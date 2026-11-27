package app.vanta.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.os.Process
import android.os.UserHandle
import androidx.core.graphics.drawable.toBitmap
import java.util.Locale

data class AppEntry(
    val label: String, val packageName: String, val component: ComponentName,
    val user: UserHandle, val icon: Bitmap
) { val key: String get() = component.flattenToString() + "#" + user.hashCode() }

class AppRepository(private val context: Context) {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    fun loadApps(iconPx: Int = 192): List<AppEntry> {
        val profiles = runCatching { launcherApps.profiles }.getOrDefault(listOf(Process.myUserHandle()))
        return profiles.flatMap { profile ->
            runCatching { launcherApps.getActivityList(null, profile) }.getOrDefault(emptyList()).mapNotNull { info ->
                if (info.componentName.packageName == context.packageName) return@mapNotNull null
                runCatching {
                    AppEntry(info.label.toString(), info.componentName.packageName, info.componentName,
                        info.user, info.getBadgedIcon(0).toBitmap(iconPx, iconPx))
                }.getOrNull()
            }
        }.distinctBy { it.key + it.user.hashCode() }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
    }
    fun launch(app: AppEntry) {
        runCatching { launcherApps.startMainActivity(app.component, app.user, null, null) }
    }
    fun appInfo(packageName: String) {
        runCatching {
            context.startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                android.net.Uri.parse("package:$packageName")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}
