package com.bonasoms.injector

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF090A10)
private val Panel = Color(0xFF151722)
private val Purple = Color(0xFF9B6BFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = Ink, surface = Panel, primary = Purple,
                onBackground = Color.White, onSurface = Color.White
            )) {
                BONAHome(
                    onOverlay = {
                        if (!Settings.canDrawOverlays(this)) {
                            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:$packageName")))
                        } else {
                            startService(Intent(this, OverlayService::class.java))
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun BONAHome(onOverlay: () -> Unit) {
    val languages = listOf("C", "C++", "C#", "CS", "Lua", "Luau", "Java", "Python")
    var language by remember { mutableStateOf("Luau") }
    var code by remember { mutableStateOf("-- Welcome to BONA Injector\n-- Write and organize your code here.\n\nprint(\"Hello, BONA!\")") }
    var console by remember { mutableStateOf("BONA workspace ready.\nNo code has been executed.") }

    Column(Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState()).padding(18.dp)) {
        Text("BONA", color = Purple, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Text("INJECTOR", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        Text("MULTI-LANGUAGE DEVELOPER WORKSPACE", color = Color.LightGray, fontSize = 10.sp)
        Spacer(Modifier.height(20.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("FLOATING OVERLAY", fontWeight = FontWeight.Bold)
                Text("Show a movable BONA control over other apps. Overlay permission is controlled by Android.",
                    color = Color.LightGray, fontSize = 12.sp)
                Spacer(Modifier.height(12.dp))
                Button(onClick = onOverlay, modifier = Modifier.fillMaxWidth()) {
                    Text("Enable floating icon")
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("LANGUAGE", color = Purple, fontWeight = FontWeight.Bold)
        var expanded by remember { mutableStateOf(false) }
        Box {
            OutlinedButton(onClick = { expanded = true }) { Text(language + "  ▾") }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                languages.forEach { item ->
                    DropdownMenuItem(text = { Text(item) }, onClick = { language = item; expanded = false })
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text("EDITOR  ·  $language", color = Purple, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = code, onValueChange = { code = it },
            modifier = Modifier.fillMaxWidth().height(300.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Panel, unfocusedContainerColor = Panel,
                focusedTextColor = Color.White, unfocusedTextColor = Color.White
            ),
            placeholder = { Text("Write your code…") }
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { console = "Saved in the current editor session." }, modifier = Modifier.weight(1f)) {
                Text("Save note")
            }
            OutlinedButton(onClick = { code = "" }, modifier = Modifier.weight(1f)) {
                Text("Clear")
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("CONSOLE", color = Purple, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth()) {
            Text(console, Modifier.padding(14.dp), color = Color(0xFFB9F6CA), fontSize = 12.sp)
        }
        Spacer(Modifier.height(24.dp))
        Text("Editor and overlay only. Execution inside other apps or games is not supported.",
            color = Color.Gray, fontSize = 11.sp)
    }
}
