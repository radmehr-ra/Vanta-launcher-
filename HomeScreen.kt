@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package app.vanta.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.vanta.launcher.LauncherViewModel
import app.vanta.launcher.data.AppEntry
import app.vanta.launcher.data.LauncherSettings
import java.util.Locale

private val Ink = Color(0xFF07100F)
private val SurfaceDark = Color(0xFF101B19)
private val Teal = Color(0xFF25B7A5)

@Composable
fun HomeScreen(vm: LauncherViewModel) {
    val apps by vm.apps.collectAsState()
    val s by vm.settings.collectAsState()
    var drawer by remember { mutableStateOf(false) }
    var settings by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf(false) }
    val accent = remember(s.accentHex) { runCatching { Color(android.graphics.Color.parseColor(s.accentHex)) }.getOrDefault(Teal) }
    val visibleApps = apps.filter { it.packageName !in s.hiddenPackages }
    val dock = remember(apps, s.dockComponents, s.dockCount) {
        val selected = if (s.dockComponents.isEmpty()) apps.take(s.dockCount) else apps.filter { it.key in s.dockComponents }
        selected.take(s.dockCount)
    }
    val pageSize = (s.columns * s.rows).coerceAtLeast(1)
    val pageState = rememberPagerState(pageCount = { s.pageCount })
    BackHandler(drawer || settings || search) {
        when { settings -> settings = false; drawer -> drawer = false; else -> search = false }
    }
    Box(Modifier.fillMaxSize().background(Ink)) {
        Column(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 18.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("VANTA", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Black, letterSpacing = 4.sp)
                    Text("PERSONAL SPACE", color = accent.copy(alpha = .8f), fontSize = 9.sp, letterSpacing = 2.sp)
                }
                Surface(color = SurfaceDark, shape = CircleShape, onClick = { search = true }) {
                    Text("⌕", Modifier.padding(horizontal = 15.dp, vertical = 7.dp), color = Color.White, fontSize = 22.sp)
                }
                Spacer(Modifier.width(8.dp))
                Surface(color = SurfaceDark, shape = CircleShape, onClick = { settings = true }) {
                    Text("⚙", Modifier.padding(horizontal = 13.dp, vertical = 10.dp), color = Color.White, fontSize = 17.sp)
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                HorizontalPager(state = pageState, modifier = Modifier.fillMaxSize(), key = { it }, pageSpacing = 18.dp) { page ->
                    val pageApps = visibleApps.drop(page * pageSize).take(pageSize)
                    LazyVerticalGrid(columns = GridCells.Fixed(s.columns), modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 20.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(pageApps, key = { it.key }) { app ->
                            AppTile(app, s, onClick = { vm.launch(app) }, onDock = { vm.toggleDock(app) },
                                onHide = { vm.toggleHidden(app) }, onInfo = { vm.appInfo(app) })
                        }
                    }
                }
                Column(Modifier.align(Alignment.BottomCenter).padding(bottom = 3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        repeat(s.pageCount) { index ->
                            Box(Modifier.size(if (pageState.currentPage == index) 17.dp else 5.dp, 5.dp).clip(CircleShape)
                                .background(if (pageState.currentPage == index) accent else Color.White.copy(alpha=.28f)))
                        }
                    }
                    Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        TextButton(onClick = { vm.update { it.copy(pageCount = (it.pageCount - 1).coerceAtLeast(1)) } }) { Text("− PAGE", color = Color.Gray, fontSize = 10.sp) }
                        TextButton(onClick = { drawer = true }) { Text("ALL APPS", color = accent, fontSize = 10.sp, letterSpacing = 1.5.sp) }
                        TextButton(onClick = { vm.update { it.copy(pageCount = (it.pageCount + 1).coerceAtMost(12)) } }) { Text("+ PAGE", color = Color.Gray, fontSize = 10.sp) }
                    }
                }
            }
            if (s.dockVisible) {
                Surface(color = Color.White.copy(alpha = .07f), shape = RoundedCornerShape(28.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                    Row(Modifier.fillMaxWidth().height(76.dp).padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        dock.forEach { app ->
                            Image(app.icon.asImageBitmap(), app.label, Modifier.size((s.iconSizeDp * .78f).dp)
                                .clip(RoundedCornerShape(17.dp)).combinedClickable(onClick = { vm.launch(app) }, onLongClick = { vm.toggleDock(app) }))
                        }
                        if (dock.isEmpty()) Text("Pin apps from the drawer", color = Color.LightGray, fontSize = 10.sp)
                    }
                }
            }
        }
        if (drawer) AppDrawer(visibleApps, s, accent, { drawer = false }, { vm.launch(it); drawer = false }, vm::toggleDock, vm::toggleHidden, vm::appInfo)
        if (settings) SettingsDialog(s, accent, vm::update, vm::reset) { settings = false }
        if (search) SearchDialog(visibleApps, accent, { search = false }) { vm.launch(it); search = false }
    }
}

@Composable
private fun AppTile(app: AppEntry, s: LauncherSettings, onClick: () -> Unit, onDock: () -> Unit, onHide: () -> Unit, onInfo: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Box {
            Image(app.icon.asImageBitmap(), app.label, Modifier.size(s.iconSizeDp.dp).clip(RoundedCornerShape(20.dp))
                .combinedClickable(onClick = onClick, onLongClick = { menu = true }))
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(text = { Text("Add / remove from Dock") }, onClick = { onDock(); menu = false })
                DropdownMenuItem(text = { Text("Hide application") }, onClick = { onHide(); menu = false })
                DropdownMenuItem(text = { Text("App info") }, onClick = { onInfo(); menu = false })
            }
        }
        if (s.showLabels) Text(app.label, color = Color.White.copy(alpha = .9f), fontSize = s.labelSizeSp.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 5.dp))
    }
}

@Composable
private fun AppDrawer(apps: List<AppEntry>, settings: LauncherSettings, accent: Color, onDismiss: () -> Unit,
                      onLaunch: (AppEntry) -> Unit, onDock: (AppEntry) -> Unit, onHide: (AppEntry) -> Unit, onInfo: (AppEntry) -> Unit) {
    var q by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(false) }
    val filtered = remember(apps, q) { apps.filter { it.label.lowercase(Locale.getDefault()).contains(q.trim().lowercase(Locale.getDefault())) } }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = Ink) {
            Column(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 20.dp)) {
                Row(Modifier.fillMaxWidth().padding(vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("APPLICATIONS", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Text("${filtered.size} INSTALLED", color = accent, fontSize = 9.sp, letterSpacing = 1.5.sp)
                    }
                    TextButton(onClick = onDismiss) { Text("CLOSE", color = Color.White) }
                }
                SearchField(q, { q = it }, accent, "Search apps")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { mode = !mode }) { Text(if (mode) "GRID VIEW" else "LIST VIEW", color = accent, fontSize = 10.sp) }
                }
                if (!mode) LazyVerticalGrid(columns = GridCells.Fixed(settings.drawerColumns), contentPadding = PaddingValues(bottom = 30.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filtered, key = { it.key }) { app -> AppTile(app, settings, { onLaunch(app) }, { onDock(app) }, { onHide(app) }, { onInfo(app) }) }
                } else LazyColumn {
                    items(filtered.size, key = { filtered[it].key }) { i ->
                        val app = filtered[i]
                        Row(Modifier.fillMaxWidth().combinedClickable(onClick = { onLaunch(app) }, onLongClick = { onDock(app) }).padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Image(app.icon.asImageBitmap(), app.label, Modifier.size(42.dp))
                            Text(app.label, Modifier.weight(1f).padding(start = 14.dp), color = Color.White)
                            TextButton(onClick = { onDock(app) }) { Text("DOCK", color = accent) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchDialog(apps: List<AppEntry>, accent: Color, onDismiss: () -> Unit, onLaunch: (AppEntry) -> Unit) {
    var q by remember { mutableStateOf("") }
    val results = remember(apps, q) { if (q.isBlank()) emptyList() else apps.filter { it.label.contains(q, ignoreCase = true) }.take(12) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = Ink.copy(alpha = .98f)) {
            Column(Modifier.fillMaxSize().systemBarsPadding().padding(22.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("VANTA SEARCH", Modifier.weight(1f), color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    TextButton(onClick = onDismiss) { Text("CLOSE", color = accent) }
                }
                Spacer(Modifier.height(18.dp)); SearchField(q, { q = it }, accent, "Search installed apps"); Spacer(Modifier.height(16.dp))
                results.forEach { app ->
                    Row(Modifier.fillMaxWidth().combinedClickable(onClick = { onLaunch(app) }, onLongClick = {}), verticalAlignment = Alignment.CenterVertically) {
                        Image(app.icon.asImageBitmap(), app.label, Modifier.size(42.dp)); Text(app.label, Modifier.padding(start = 14.dp), color = Color.White)
                    }; Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun SearchField(value: String, onValue: (String) -> Unit, accent: Color, hint: String) {
    Surface(color = SurfaceDark, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("⌕", color = accent, fontSize = 22.sp); Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f)) {
                if (value.isEmpty()) Text(hint, color = Color.Gray, fontSize = 14.sp)
                BasicTextField(value, onValue, singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 15.sp), modifier = Modifier.fillMaxWidth())
            }
            if (value.isNotEmpty()) TextButton(onClick = { onValue("") }) { Text("CLEAR", color = accent, fontSize = 9.sp) }
        }
    }
}

@Composable
private fun SettingsDialog(s: LauncherSettings, accent: Color, update: ((LauncherSettings) -> LauncherSettings) -> Unit, reset: () -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = Ink) {
            Column(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 22.dp)) {
                Row(Modifier.fillMaxWidth().padding(vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("CUSTOMIZATION", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Text("CONTROL EVERY DETAIL", color = accent, fontSize = 9.sp, letterSpacing = 1.5.sp)
                    }
                    TextButton(onClick = onDismiss) { Text("DONE", color = Color.White) }
                }
                LazyColumn(contentPadding = PaddingValues(bottom = 40.dp)) {
                    item { SectionTitle("HOME SCREEN", accent) }
                    item { SettingSlider("Columns", s.columns, 3, 8, accent) { v -> update { it.copy(columns = v) } } }
                    item { SettingSlider("Rows", s.rows, 3, 10, accent) { v -> update { it.copy(rows = v) } } }
                    item { SettingSlider("Home pages", s.pageCount, 1, 12, accent) { v -> update { it.copy(pageCount = v) } } }
                    item { SettingSlider("Icon size · dp", s.iconSizeDp, 28, 104, accent) { v -> update { it.copy(iconSizeDp = v) } } }
                    item { SettingSlider("Label size · sp", s.labelSizeSp, 8, 20, accent) { v -> update { it.copy(labelSizeSp = v) } } }
                    item { SettingSwitch("Show app labels", s.showLabels, accent) { v -> update { it.copy(showLabels = v) } } }
                    item { SectionTitle("DOCK", accent) }
                    item { SettingSlider("Dock icon count", s.dockCount, 2, 8, accent) { v -> update { it.copy(dockCount = v) } } }
                    item { SettingSwitch("Show dock", s.dockVisible, accent) { v -> update { it.copy(dockVisible = v) } } }
                    item { SectionTitle("APP DRAWER", accent) }
                    item { SettingSlider("Drawer columns", s.drawerColumns, 3, 8, accent) { v -> update { it.copy(drawerColumns = v) } } }
                    item { SectionTitle("APPEARANCE", accent) }
                    item {
                        Text("Accent color", color = Color.White, modifier = Modifier.padding(top = 8.dp))
                        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            listOf("#25B7A5", "#8B72FF", "#E0A85B", "#E66D91", "#6F9BDF", "#E5E5E5").forEach { hex ->
                                val c = Color(android.graphics.Color.parseColor(hex))
                                Box(Modifier.size(34.dp).clip(CircleShape).background(c).combinedClickable(onClick = { update { it.copy(accentHex = hex) } }, onLongClick = {}))
                            }
                        }
                    }
                    item { SettingSlider("Background dim", s.backgroundDim, 0, 40, accent) { v -> update { it.copy(backgroundDim = v) } } }
                    item { SettingSlider("Animation scale · ×100", (s.animationScale * 100).toInt(), 0, 200, accent) { v -> update { it.copy(animationScale = v / 100f) } } }
                    item { Spacer(Modifier.height(18.dp)); OutlinedButton(onClick = reset, modifier = Modifier.fillMaxWidth()) { Text("RESET ALL SETTINGS") } }
                }
            }
        }
    }
}

@Composable private fun SectionTitle(title: String, accent: Color) {
    Text(title, Modifier.fillMaxWidth().padding(top = 22.dp, bottom = 8.dp), color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
}
@Composable private fun SettingSlider(title: String, value: Int, min: Int, max: Int, accent: Color, onValue: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { Text(title, Modifier.weight(1f), color = Color.White, fontSize = 13.sp); Text(value.toString(), color = accent, fontSize = 12.sp) }
        Slider(value.toFloat(), { onValue(it.toInt()) }, valueRange = min.toFloat()..max.toFloat(), colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent))
    }
}
@Composable private fun SettingSwitch(title: String, checked: Boolean, accent: Color, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), color = Color.White, fontSize = 13.sp)
        Switch(checked, onChecked, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = accent))
    }
}
