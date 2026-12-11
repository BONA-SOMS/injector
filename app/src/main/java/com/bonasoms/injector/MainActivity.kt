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
import org.luaj.vm2.Globals
import org.luaj.vm2.LuaValue
import org.luaj.vm2.Varargs
import org.luaj.vm2.lib.VarArgFunction
import org.luaj.vm2.lib.jse.JsePlatform
import java.util.concurrent.Executors

private val Ink = Color(0xFF090A10)
private val Panel = Color(0xFF151722)
private val Purple = Color(0xFF9B6BFF)

class MainActivity : ComponentActivity() {
    private val executor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("bona_workspace", MODE_PRIVATE)
        val savedCode = prefs.getString("source_lua", DEFAULT_CODE) ?: DEFAULT_CODE

        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = Ink, surface = Panel, primary = Purple,
                onBackground = Color.White, onSurface = Color.White
            )) {
                BONAHome(
                    initialCode = savedCode,
                    onOverlay = {
                        if (!Settings.canDrawOverlays(this)) {
                            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:$packageName")))
                        } else {
                            startService(Intent(this, OverlayService::class.java))
                        }
                    },
                    onSave = { source -> prefs.edit().putString("source_lua", source).apply() },
                    onRun = { language, source, complete ->
                        if (language != "Lua") {
                            complete("NOT EXECUTED\n\n$language currently has editor support only. Select Lua to run code in the bundled LuaJ runtime. Luau is not the same as standard Lua.")
                        } else {
                            executor.execute {
                                val result = runLuaSafely(source)
                                runOnUiThread { complete(result) }
                            }
                        }
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }

    private fun runLuaSafely(source: String): String {
        if (source.length > 64_000) return "Error: script is larger than the 64 KB safety limit."
        return try {
            val output = StringBuilder()
            val globals: Globals = JsePlatform.standardGlobals()
            listOf("io", "os", "package", "debug", "luajava", "dofile", "loadfile", "require")
                .forEach { globals.set(it, LuaValue.NIL) }

            globals.set("print", object : VarArgFunction() {
                override fun invoke(args: Varargs): Varargs {
                    val line = (1..args.narg()).joinToString("\t") { args.arg(it).tojstring() }
                    synchronized(output) {
                        if (output.length < 32_000) output.append(line).append('\n')
                    }
                    return LuaValue.NONE
                }
            })

            globals.load(source, "BONA Lua script").call()
            val text = synchronized(output) { output.toString() }
            if (text.isBlank()) "Execution completed successfully. (No output)" else "Lua execution completed.\n\n$text"
        } catch (error: Throwable) {
            "Lua error:\n" + (error.message ?: error.javaClass.simpleName)
        }
    }

    companion object {
        private const val DEFAULT_CODE = "-- BONA Lua workspace\nprint(\"Hello from BONA!\")\n"
    }
}

@Composable
private fun BONAHome(
    initialCode: String,
    onOverlay: () -> Unit,
    onSave: (String) -> Unit,
    onRun: (String, String, (String) -> Unit) -> Unit
) {
    val languages = listOf("C", "C++", "C#", "CS", "Lua", "Luau", "Java", "Python")
    var language by remember { mutableStateOf("Lua") }
    var code by remember { mutableStateOf(initialCode) }
    var console by remember { mutableStateOf("BONA runtime ready. Select Lua and press RUN.") }
    var expanded by remember { mutableStateOf(false) }
    var running by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState()).padding(18.dp)) {
        Text("BONA", color = Purple, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Text("INJECTOR", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        Text("MOBILE SCRIPT WORKSPACE", color = Color.LightGray, fontSize = 10.sp)
        Spacer(Modifier.height(18.dp))

        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("FLOATING OVERLAY", fontWeight = FontWeight.Bold)
                Text("Display a movable BONA bubble over other apps. This is an Android overlay, not an in-game injector.",
                    color = Color.LightGray, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Button(onClick = onOverlay, modifier = Modifier.fillMaxWidth()) {
                    Text("Enable floating icon")
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("LANGUAGE", color = Purple, fontWeight = FontWeight.Bold)
        Box {
            OutlinedButton(onClick = { expanded = true }) { Text("$language  ▾") }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                languages.forEach { item ->
                    DropdownMenuItem(text = { Text(item) }, onClick = {
                        language = item
                        expanded = false
                        console = if (item == "Lua") "LuaJ runtime ready. Press RUN to execute locally."
                        else "$item editor mode selected. This language runtime/compiler is not bundled yet; code will not be falsely marked as executed."
                    })
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Text("EDITOR · $language", color = Purple, fontWeight = FontWeight.Bold)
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
            OutlinedButton(onClick = {
                onSave(code)
                console = "Saved locally on this device."
            }, modifier = Modifier.weight(1f)) { Text("Save script") }
            OutlinedButton(onClick = { code = "" }, modifier = Modifier.weight(1f)) { Text("Clear") }
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                running = true
                console = "Running $language…"
                onRun(language, code) { result ->
                    console = result
                    running = false
                }
            },
            enabled = !running,
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (running) "RUNNING…" else "▶  RUN") }

        Spacer(Modifier.height(18.dp))
        Text("OUTPUT CONSOLE", color = Purple, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth()) {
            Text(console, Modifier.padding(14.dp), color = Color(0xFFB9F6CA), fontSize = 12.sp)
        }
        Spacer(Modifier.height(20.dp))
        Text("Lua runs locally through LuaJ. Luau, C, C++, C#, CS, Java and Python are editor-only until their own runtimes are integrated. No code is injected into another app or game.",
            color = Color.Gray, fontSize = 11.sp)
    }
}
