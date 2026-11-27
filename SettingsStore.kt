package app.vanta.launcher.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.vantaDataStore by preferencesDataStore(name = "vanta_settings")

data class LauncherSettings(
    val columns: Int = 4, val rows: Int = 5, val iconSizeDp: Int = 54,
    val showLabels: Boolean = true, val labelSizeSp: Int = 11,
    val pageCount: Int = 3, val dockCount: Int = 5, val dockVisible: Boolean = true,
    val drawerColumns: Int = 4, val accentHex: String = "#25B7A5",
    val backgroundDim: Int = 8, val animationScale: Float = 1f,
    val dockComponents: Set<String> = emptySet(),
    val hiddenPackages: Set<String> = emptySet(),
    val favoriteComponents: Set<String> = emptySet(),
)

class SettingsStore(private val context: Context) {
    private object K {
        val columns = intPreferencesKey("columns"); val rows = intPreferencesKey("rows")
        val iconSize = intPreferencesKey("icon_size_dp"); val labels = booleanPreferencesKey("show_labels")
        val labelSize = intPreferencesKey("label_size_sp"); val pageCount = intPreferencesKey("page_count")
        val dockCount = intPreferencesKey("dock_count"); val dockVisible = booleanPreferencesKey("dock_visible")
        val drawerColumns = intPreferencesKey("drawer_columns"); val accentHex = stringPreferencesKey("accent_hex")
        val backgroundDim = intPreferencesKey("background_dim"); val animationScale = floatPreferencesKey("animation_scale")
        val dockComponents = stringSetPreferencesKey("dock_components")
        val hiddenPackages = stringSetPreferencesKey("hidden_packages")
        val favoriteComponents = stringSetPreferencesKey("favorite_components")
    }
    val flow: Flow<LauncherSettings> = context.vantaDataStore.data.map { p ->
        LauncherSettings(
            columns=p[K.columns]?:4, rows=p[K.rows]?:5, iconSizeDp=p[K.iconSize]?:54,
            showLabels=p[K.labels]?:true, labelSizeSp=p[K.labelSize]?:11,
            pageCount=p[K.pageCount]?:3, dockCount=p[K.dockCount]?:5,
            dockVisible=p[K.dockVisible]?:true, drawerColumns=p[K.drawerColumns]?:4,
            accentHex=p[K.accentHex]?:"#25B7A5", backgroundDim=p[K.backgroundDim]?:8,
            animationScale=p[K.animationScale]?:1f, dockComponents=p[K.dockComponents]?:emptySet(),
            hiddenPackages=p[K.hiddenPackages]?:emptySet(), favoriteComponents=p[K.favoriteComponents]?:emptySet()
        )
    }
    suspend fun update(transform: (LauncherSettings) -> LauncherSettings) {
        context.vantaDataStore.edit { p ->
            val old = LauncherSettings(
                p[K.columns]?:4,p[K.rows]?:5,p[K.iconSize]?:54,p[K.labels]?:true,p[K.labelSize]?:11,
                p[K.pageCount]?:3,p[K.dockCount]?:5,p[K.dockVisible]?:true,p[K.drawerColumns]?:4,
                p[K.accentHex]?:"#25B7A5",p[K.backgroundDim]?:8,p[K.animationScale]?:1f,
                p[K.dockComponents]?:emptySet(),p[K.hiddenPackages]?:emptySet(),p[K.favoriteComponents]?:emptySet()
            )
            val s=transform(old)
            p[K.columns]=s.columns.coerceIn(3,8); p[K.rows]=s.rows.coerceIn(3,10)
            p[K.iconSize]=s.iconSizeDp.coerceIn(28,104); p[K.labels]=s.showLabels
            p[K.labelSize]=s.labelSizeSp.coerceIn(8,20); p[K.pageCount]=s.pageCount.coerceIn(1,12)
            p[K.dockCount]=s.dockCount.coerceIn(2,8); p[K.dockVisible]=s.dockVisible
            p[K.drawerColumns]=s.drawerColumns.coerceIn(3,8); p[K.accentHex]=s.accentHex
            p[K.backgroundDim]=s.backgroundDim.coerceIn(0,40); p[K.animationScale]=s.animationScale.coerceIn(0f,2f)
            p[K.dockComponents]=s.dockComponents; p[K.hiddenPackages]=s.hiddenPackages
            p[K.favoriteComponents]=s.favoriteComponents
        }
    }
    suspend fun reset() { context.vantaDataStore.edit { it.clear() } }
}
