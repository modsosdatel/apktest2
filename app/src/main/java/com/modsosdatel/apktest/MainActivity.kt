package com.modsosdatel.apktest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private data class Player(val name: String, val points: Int = 0)
private val prompts = listOf(
    "Изобрази известного персонажа, чтобы остальные угадали.",
    "Расскажи самый смешной случай, который с тобой произошёл.",
    "Придумай группе новое название за 10 секунд.",
    "Покажи свою лучшую победную позу.",
    "Назови три вещи на букву «К» за пять секунд.",
    "Пусть группа выберет тебе смешное прозвище на один раунд.",
    "Изобрази робота, который впервые увидел кота.",
    "Придумай рекламу обычной ложки, будто это супер-гаджет.",
    "Скажи скороговорку три раза подряд.",
    "Изобрази эмоцию, а остальные пусть её угадают."
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Color(0xFFB9A0FF),
                secondary = Color(0xFF70E1C1),
                background = Color(0xFF101018),
                surface = Color(0xFF1C1B27)
            )) { PartyApp() }
        }
    }
}

@Composable
private fun PartyApp() {
    val players = remember { mutableStateListOf<Player>() }
    var name by remember { mutableStateOf("") }
    var currentPrompt by remember { mutableStateOf("Добавьте игроков и нажмите «Новая карточка»!") }
    var round by remember { mutableIntStateOf(0) }
    var notice by remember { mutableStateOf("Очки — игровые баллы. Никаких ставок или денег.") }

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF101018)) {
        Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("PARTY NIGHT", color = Color(0xFFB9A0FF), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("Вечер начинается 👾", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Text("Мини-игра для компании", color = Color(0xFFB8B6C8), fontSize = 15.sp)

            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF242235))) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("КАРТОЧКА РАУНДА", color = Color(0xFF70E1C1), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(currentPrompt, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    Button(onClick = {
                        currentPrompt = prompts[Random.nextInt(prompts.size)]
                        round += 1
                        notice = "Раунд $round — ваша очередь!"
                    }, modifier = Modifier.fillMaxWidth()) { Text("🎲  Новая карточка") }
                }
            }

            Text("ИГРОКИ  ·  ${players.size}", color = Color.White, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, modifier = Modifier.weight(1f), singleLine = true, label = { Text("Имя игрока") })
                Button(onClick = {
                    val clean = name.trim()
                    if (clean.isNotEmpty() && players.none { it.name.equals(clean, true) }) {
                        players.add(Player(clean))
                        name = ""
                        notice = "Игрок добавлен!"
                    } else if (clean.isNotEmpty()) notice = "Такое имя уже есть."
                }) { Text("Добавить") }
            }

            if (players.isEmpty()) {
                Text("Пока никого нет. Добавьте участников выше.", color = Color(0xFFB8B6C8))
                Spacer(Modifier.weight(1f))
            } else {
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    itemsIndexed(players) { index, player ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B27))) {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("${index + 1}.  ${player.name}", color = Color.White, modifier = Modifier.weight(1f))
                                Text("${player.points} очк.", color = Color(0xFF70E1C1), fontWeight = FontWeight.Bold)
                                TextButton(onClick = {
                                    players[index] = player.copy(points = player.points + 1)
                                    notice = "${player.name} получает 1 балл!"
                                }) { Text("+1") }
                                TextButton(onClick = { players.removeAt(index) }) { Text("✕") }
                            }
                        }
                    }
                }
                Button(onClick = {
                    players.indices.forEach { players[it] = players[it].copy(points = 0) }
                    round = 0
                    currentPrompt = "Счёт сброшен. Начинайте новый раунд!"
                    notice = "Новая игра началась."
                }, modifier = Modifier.fillMaxWidth()) { Text("Сбросить игру") }
            }
            Text(notice, color = Color(0xFFB8B6C8), fontSize = 12.sp)
        }
    }
}
