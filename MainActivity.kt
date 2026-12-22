package com.example.win11mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WinDesktop() }
    }
}

private val palette = listOf(
    Color(0xFF0078D4), Color(0xFF8A4FFF), Color(0xFFE74856),
    Color(0xFF16A765), Color(0xFFFF8C00), Color(0xFF008C95), Color(0xFFFF69B4)
)

@Composable
fun WinDesktop() {
    var accent by remember { mutableStateOf(palette[0]) }
    var startOpen by remember { mutableStateOf(false) }
    var settingsOpen by remember { mutableStateOf(false) }
    var activeApp by remember { mutableStateOf("") }
    var dark by remember { mutableStateOf(true) }
    val bg = if (dark) Color(0xFF101827) else Color(0xFFE9F1FA)
    val panel = if (dark) Color(0xF0222D3D) else Color(0xF2FFFFFF)
    val fg = if (dark) Color.White else Color(0xFF172033)

    Box(Modifier.fillMaxSize().background(bg)) {
        // Desktop wallpaper
        Box(Modifier.fillMaxSize().background(
            androidx.compose.ui.graphics.Brush.radialGradient(listOf(accent.copy(alpha=.48f), bg), center = Offset(650f, 420f), radius = 950f)
        ))
        Column(Modifier.align(Alignment.TopStart).padding(20.dp), verticalArrangement = Arrangement.spacedBy(22.dp)) {
            DesktopIcon("This PC", Icons.Default.Computer) { activeApp = "This PC" }
            DesktopIcon("Files", Icons.Default.Folder) { activeApp = "File Explorer" }
            DesktopIcon("Settings", Icons.Default.Settings) { settingsOpen = true }
        }

        if (activeApp.isNotEmpty()) {
            var minimized by remember(activeApp) { mutableStateOf(false) }
            if (!minimized) AppWindow(activeApp, accent, panel, fg, onClose = { activeApp = "" }, onMinimize = { minimized = true }, onMaximize = {})
            if (minimized) Button(onClick = { minimized = false }, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 64.dp), colors = ButtonDefaults.buttonColors(containerColor = accent)) { Text(activeApp) }
        }

        if (settingsOpen) SettingsWindow(accent, dark, panel, fg, onAccent = { accent = it }, onDark = { dark = it }, onClose = { settingsOpen = false })

        if (startOpen) {
            Column(Modifier.align(Alignment.BottomCenter).padding(bottom = 76.dp).widthIn(max = 360.dp).fillMaxWidth(.92f)
                .clip(RoundedCornerShape(22.dp)).background(panel).border(1.dp, Color.White.copy(alpha=.12f), RoundedCornerShape(22.dp)).padding(18.dp)) {
                Text("Pesquisar aplicativos", color = fg, modifier = Modifier.fillMaxWidth().background(if (dark) Color(0xFF344154) else Color(0xFFE7EDF5), RoundedCornerShape(12.dp)).padding(12.dp))
                Spacer(Modifier.height(16.dp)); Text("Fixados", color = fg, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    StartApp("Files", Icons.Default.Folder) { activeApp = "File Explorer"; startOpen = false }
                    StartApp("Settings", Icons.Default.Settings) { settingsOpen = true; startOpen = false }
                    StartApp("Browser", Icons.Default.Language) { activeApp = "Browser"; startOpen = false }
                }
                Spacer(Modifier.height(16.dp)); Text("Recomendados", color = fg.copy(alpha=.7f), fontSize = 12.sp)
                Text("Nenhum item recente", color = fg.copy(alpha=.8f), modifier = Modifier.padding(top=8.dp))
            }
        }

        // Windows-like centered taskbar
        Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(58.dp).background(panel).padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { startOpen = !startOpen }) { Icon(Icons.Default.Window, null, tint = accent, modifier = Modifier.size(27.dp)) }
                IconButton(onClick = { activeApp = "Search"; startOpen = false }) { Icon(Icons.Default.Search, null, tint = fg) }
                IconButton(onClick = { activeApp = "File Explorer"; startOpen = false }) { Icon(Icons.Default.Folder, null, tint = fg) }
                IconButton(onClick = { settingsOpen = true; startOpen = false }) { Icon(Icons.Default.Settings, null, tint = fg) }
            }
        }
        Text("20:26\n22/12/2026", color = fg.copy(alpha=.8f), fontSize = 10.sp, lineHeight = 12.sp, modifier = Modifier.align(Alignment.BottomEnd).padding(end = 12.dp, bottom = 16.dp))
    }
}

@Composable fun DesktopIcon(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, click: () -> Unit) {
    Column(Modifier.width(76.dp).clickable { click() }.padding(5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(34.dp)); Text(label, color = Color.White, fontSize = 11.sp)
    }
}

@Composable fun StartApp(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, click: () -> Unit) {
    Column(Modifier.width(82.dp).clickable { click() }.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = Color(0xFF65B7FF), modifier = Modifier.size(28.dp)); Text(label, color = Color.White, fontSize = 11.sp)
    }
}

@Composable fun BoxScope.AppWindow(title: String, accent: Color, panel: Color, fg: Color, onClose: () -> Unit, onMinimize: () -> Unit, onMaximize: () -> Unit) {
    var offset by remember { mutableStateOf(Offset.Zero) }
    var maximized by remember { mutableStateOf(false) }
    val width = if (maximized) 1f else .88f
    Column(Modifier.align(Alignment.Center).fillMaxWidth(width).heightIn(min = 260.dp, max = if (maximized) 650.dp else 460.dp)
        .offset { androidx.compose.ui.unit.IntOffset(offset.x.toInt(), offset.y.toInt()) }
        .clip(RoundedCornerShape(16.dp)).background(panel).border(1.dp, Color.White.copy(alpha=.18f), RoundedCornerShape(16.dp))) {
        Row(Modifier.fillMaxWidth().background(accent.copy(alpha=.9f)).pointerInput(Unit) { detectDragGestures { change, drag -> change.consume(); offset += drag } }.padding(start=14.dp), verticalAlignment=Alignment.CenterVertically) {
            Text(title, color=Color.White, modifier=Modifier.weight(1f), fontWeight=FontWeight.SemiBold)
            IconButton(onClick=onMinimize) { Icon(Icons.Default.Remove, null, tint=Color.White) }
            IconButton(onClick={ maximized = !maximized; onMaximize() }) { Icon(Icons.Default.CheckBoxOutlineBlank, null, tint=Color.White) }
            IconButton(onClick=onClose) { Icon(Icons.Default.Close, null, tint=Color.White) }
        }
        when (title) {
            "File Explorer", "This PC" -> {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment=Alignment.CenterVertically) { Icon(Icons.Default.ArrowBack, null, tint=fg); Spacer(Modifier.width(12.dp)); Text("Home  >  This PC", color=fg) }
                listOf("Downloads", "Documents", "Pictures", "Music", "Videos", "Internal storage").forEach { name ->
                    Row(Modifier.fillMaxWidth().clickable { }.padding(horizontal=18.dp, vertical=10.dp), verticalAlignment=Alignment.CenterVertically) { Icon(Icons.Default.Folder, null, tint=accent); Spacer(Modifier.width(12.dp)); Text(name, color=fg) }
                }
                Text("Demonstração visual: os itens acima não abrem pastas reais ainda.", color=fg.copy(alpha=.6f), fontSize=10.sp, modifier=Modifier.padding(12.dp))
            }
            else -> Column(Modifier.fillMaxSize().padding(22.dp), verticalArrangement=Arrangement.Center, horizontalAlignment=Alignment.CenterHorizontally) { Icon(Icons.Default.Apps, null, tint=accent, modifier=Modifier.size(42.dp)); Text(title, color=fg, fontSize=20.sp); Text("Janela de demonstração", color=fg.copy(alpha=.65f)) }
        }
    }
}

@Composable fun BoxScope.SettingsWindow(accent: Color, dark: Boolean, panel: Color, fg: Color, onAccent: (Color)->Unit, onDark:(Boolean)->Unit, onClose:()->Unit) {
    Column(Modifier.fillMaxWidth(.9f).align(Alignment.Center).clip(RoundedCornerShape(18.dp)).background(panel).border(1.dp, Color.White.copy(alpha=.15f), RoundedCornerShape(18.dp)).padding(18.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) { Text("Personalização", color=fg, fontSize=20.sp, fontWeight=FontWeight.Bold, modifier=Modifier.weight(1f)); IconButton(onClick=onClose) { Icon(Icons.Default.Close, null, tint=fg) } }
        Text("Cor de destaque", color=fg, modifier=Modifier.padding(top=10.dp, bottom=12.dp))
        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) { palette.forEach { c -> Box(Modifier.size(34.dp).clip(RoundedCornerShape(50)).background(c).border(if (c==accent) 3.dp else 0.dp, fg, RoundedCornerShape(50)).clickable { onAccent(c) }) } }
        Spacer(Modifier.height(18.dp)); Text("Modo de aparência", color=fg)
        Row(verticalAlignment=Alignment.CenterVertically) { Text("Escuro", color=fg); Spacer(Modifier.weight(1f)); Switch(checked=dark, onCheckedChange=onDark) }
        Text("Azul do Windows 11 selecionado por padrão.", color=fg.copy(alpha=.65f), fontSize=11.sp)
    }
}
