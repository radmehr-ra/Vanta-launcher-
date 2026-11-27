package app.vanta.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import app.vanta.launcher.ui.HomeScreen

class MainActivity : ComponentActivity() {
    private val vm: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Color(0xFF25B7A5),
                secondary = Color(0xFF75D6C9),
                background = Color(0xFF07100F),
                surface = Color(0xFF101B19)
            )) { HomeScreen(vm) }
        }
    }

    override fun onResume() { super.onResume(); vm.refresh() }
}
