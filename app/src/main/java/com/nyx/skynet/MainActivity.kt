package com.nyx.skynet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

private val Bg = Color(0xFF07070A)
private val BgUser = Color(0xFF2A1E4A)
private val BgAi = Color(0xFF14141C)
private val Accent = Color(0xFF00E0A0)
private val TextHi = Color(0xFFEDEDF2)
private val TextLo = Color(0xFF8A8A9A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { ChatScreen() } }
    }
}

@Composable
private fun ChatScreen(vm: ChatViewModel = viewModel()) {
    Column(Modifier.fillMaxSize().background(Bg).padding(12.dp)) {

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("SKYNET", color = Accent, fontWeight = FontWeight.Bold, fontSize = 18.sp, letterSpacing = 3.sp)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { vm.refreshModels() }) {
                Text("refresh", color = TextLo, fontSize = 11.sp)
            }
        }

        Text(vm.status, color = TextLo, fontSize = 11.sp)
        Spacer(Modifier.height(6.dp))

        if (vm.models.isNotEmpty()) {
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                vm.models.take(3).forEach { m ->
                    val sel = m == vm.model
                    TextButton(
                        onClick = { vm.model = m },
                        modifier = Modifier.padding(end = 6.dp),
                        colors = ButtonDefaults.textButtonColors(
                            containerColor = if (sel) Accent.copy(alpha = 0.2f) else Color.Transparent
                        )
                    ) {
                        Text(m, color = if (sel) Accent else TextLo, fontSize = 11.sp)
                    }
                }
            }
        }

        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            reverseLayout = true
        ) {
            items(vm.messages.reversed()) { msg ->
                val isUser = msg.role == "user"
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Text(
                        msg.content,
                        modifier = Modifier
                            .background(if (isUser) BgUser else BgAi, RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        color = TextHi,
                        fontSize = 13.sp
                    )
                }
            }
            if (vm.loading) {
                item {
                    Text("...", color = Accent, modifier = Modifier.padding(8.dp))
                }
            }
        }

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = vm.input,
                onValueChange = { vm.input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("mensagem", color = TextLo) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextHi,
                    unfocusedTextColor = TextHi,
                    focusedBorderColor = Accent,
                    unfocusedBorderColor = TextLo.copy(alpha = 0.4f)
                )
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = { vm.send() },
                enabled = !vm.loading,
                colors = ButtonDefaults.buttonColors(containerColor = Accent)
            ) {
                Text("→", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}
