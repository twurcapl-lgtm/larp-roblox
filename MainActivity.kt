// Kotlin, Android 12+, Jetpack Compose; target: LarpRoblox standalone LR$ demo app.
package com.larproblox.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ShopItem(val id: String, val name: String, val category: String, val price: Int, val emoji: String, val description: String)

private val shopItems = listOf(
    ShopItem("hoodie", "Neon Hoodie", "Ubrania", 120, "🧥", "Bluza w neonowym stylu"),
    ShopItem("cap", "Street Cap", "Ubrania", 75, "🧢", "Czapka do miejskiego outfitu"),
    ShopItem("shadow", "Shadow Skin", "Skiny", 250, "🥷", "Ciemny skin z efektem cienia"),
    ShopItem("pixel", "Pixel Hero", "Skiny", 180, "🤖", "Awatar w stylu retro"),
    ShopItem("wings", "Sky Wings", "Akcesoria", 300, "🪽", "Skrzydła do twojego zestawu"),
    ShopItem("headphones", "Pro Headphones", "Akcesoria", 140, "🎧", "Duże słuchawki"),
    ShopItem("avatar_ice", "Ice Avatar", "Awatary", 420, "❄️", "Zimowy zestaw awatara"),
    ShopItem("avatar_fire", "Fire Avatar", "Awatary", 420, "🔥", "Ognisty zestaw awatara")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LarpRobloxApp() }
    }
}

@Composable
fun LarpRobloxApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("larp_data", 0) }
    var balance by remember { mutableIntStateOf(prefs.getInt("balance", 500)) }
    var owned by remember { mutableStateOf(prefs.getStringSet("owned", emptySet())?.toSet() ?: emptySet()) }
    var claimedDay by remember { mutableStateOf(prefs.getString("claimed_day", "") ?: "") }
    var selectedTab by remember { mutableStateOf("Start") }
    var category by remember { mutableStateOf("Wszystko") }
    var nickname by remember { mutableStateOf(prefs.getString("nickname", "Player") ?: "Player") }
    var notice by remember { mutableStateOf("") }
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val canClaim = claimedDay != today
    val bg = Color(0xFF0B1020)
    val panel = Color(0xFF171F35)
    val accent = Color(0xFF8B5CF6)

    fun saveBalance(value: Int) { balance = value; prefs.edit().putInt("balance", value).apply() }
    fun saveOwned(value: Set<String>) { owned = value; prefs.edit().putStringSet("owned", value).apply() }

    MaterialTheme(colorScheme = darkColorScheme(primary = accent, background = bg, surface = panel)) {
        Scaffold(containerColor = bg, bottomBar = {
            NavigationBar(containerColor = Color(0xFF11182A), contentColor = Color.White) {
                val tabs = listOf("Start" to Icons.Default.Home, "Sklep" to Icons.Default.Store, "Nagrody" to Icons.Default.CardGiftcard, "Ekwipunek" to Icons.Default.Inventory2, "Profil" to Icons.Default.Person)
                tabs.forEach { (name, icon) ->
                    NavigationBarItem(selected = selectedTab == name, onClick = { selectedTab = name }, icon = { Icon(icon, null) }, label = { Text(name, fontSize = 10.sp) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Color.White, indicatorColor = accent, unselectedIconColor = Color.LightGray, selectedTextColor = Color.White, unselectedTextColor = Color.LightGray))
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                when (selectedTab) {
                    "Start" -> {
                        LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            item { Header(balance) }
                            item {
                                Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF6D42D8), Color(0xFF1E9BCB))), RoundedCornerShape(24.dp)).padding(20.dp)) {
                                    Column {
                                        Text("TWOJA PRZYGODA ZACZYNA SIĘ TUTAJ", color = Color.White.copy(alpha = .8f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        Text("Zbieraj. Kupuj. Kolekcjonuj.", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                                        Spacer(Modifier.height(8.dp))
                                        Text("Odbieraj darmowe LR$ i rozwijaj swój ekwipunek.", color = Color.White)
                                        Spacer(Modifier.height(14.dp))
                                        Button(onClick = { selectedTab = "Nagrody" }, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF43218C))) { Text("Odbierz nagrodę") }
                                    }
                                }
                            }
                            item { SectionTitle("Polecane przedmioty", "NOWOŚCI") }
                            items(shopItems.take(4)) { item -> ShopItemCard(item, owned.contains(item.id), balance, panel, onBuy = {
                                if (owned.contains(item.id)) notice = "Ten przedmiot jest już w ekwipunku."
                                else if (balance < item.price) notice = "Za mało LR$. Zbierz więcej nagród."
                                else { saveBalance(balance - item.price); saveOwned(owned + item.id); notice = "Kupiono: ${item.name}!" }
                            }) }
                        }
                    }
                    "Sklep" -> {
                        Column(Modifier.fillMaxSize().padding(18.dp)) {
                            Header(balance)
                            Text("Sklep", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Wszystko", "Ubrania", "Skiny", "Akcesoria", "Awatary").forEach { c ->
                                    FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c, fontSize = 11.sp) })
                                }
                            }
                            LazyColumn(contentPadding = PaddingValues(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(shopItems.filter { category == "Wszystko" || it.category == category }) { item ->
                                    ShopItemCard(item, owned.contains(item.id), balance, panel, onBuy = {
                                        if (owned.contains(item.id)) notice = "Ten przedmiot jest już w ekwipunku."
                                        else if (balance < item.price) notice = "Za mało LR$. Zbierz więcej nagród."
                                        else { saveBalance(balance - item.price); saveOwned(owned + item.id); notice = "Kupiono: ${item.name}!" }
                                    })
                                }
                            }
                        }
                    }
                    "Nagrody" -> {
                        Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Header(balance)
                            Text("Darmowe nagrody", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
                            RewardCard("Nagroda dzienna", "Odbierz 100 LR$ każdego dnia.", "🎁", panel, if (canClaim) "Odbierz 100 LR$" else "Odebrano dzisiaj", !canClaim) {
                                if (canClaim) { saveBalance(balance + 100); claimedDay = today; prefs.edit().putString("claimed_day", today).apply(); notice = "Dodano 100 LR$ do portfela!" }
                            }
                            RewardCard("Bonus na start", "W aplikacji masz już 500 LR$ na pierwsze zakupy.", "✨", panel, "Bonus przyznany", true) {}
                            Text("Nagrody są wirtualną walutą tej aplikacji i nie są oficjalnymi Robux.", color = Color.LightGray, fontSize = 12.sp)
                        }
                    }
                    "Ekwipunek" -> {
                        Column(Modifier.fillMaxSize().padding(18.dp)) {
                            Header(balance)
                            Text("Twój ekwipunek", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
                            if (owned.isEmpty()) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Nie masz jeszcze przedmiotów.\nOdwiedź sklep!", color = Color.LightGray) }
                            else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(vertical = 12.dp)) {
                                items(shopItems.filter { owned.contains(it.id) }) { item ->
                                    Row(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(18.dp)).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(item.emoji, fontSize = 32.sp); Spacer(Modifier.width(14.dp)); Column { Text(item.name, color = Color.White, fontWeight = FontWeight.Bold); Text(item.category, color = Color.LightGray, fontSize = 12.sp) }; Spacer(Modifier.weight(1f)); Text("POSIADANE", color = Color(0xFF6EE7B7), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Header(balance)
                            Text("Profil gracza", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
                            Box(Modifier.size(86.dp).background(accent, CircleShape), contentAlignment = Alignment.Center) { Text("😎", fontSize = 42.sp) }
                            Text("Nick w aplikacji", color = Color.LightGray)
                            OutlinedTextField(value = nickname, onValueChange = { nickname = it; prefs.edit().putString("nickname", it).apply() }, singleLine = true, label = { Text("Nick") })
                            Text("Posiadane przedmioty: ${owned.size}", color = Color.White)
                            Text("LarpRoblox to niezależna aplikacja fanowska. Nie jest powiązana z Roblox Corporation i nie dodaje waluty do kont Roblox.", color = Color.LightGray, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        if (notice.isNotBlank()) AlertDialog(onDismissRequest = { notice = "" }, confirmButton = { TextButton(onClick = { notice = "" }) { Text("OK") } }, text = { Text(notice) }, containerColor = panel, textContentColor = Color.White)
    }
}

@Composable
fun Header(balance: Int) {
    Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).background(Brush.linearGradient(listOf(Color(0xFF9B72FF), Color(0xFF28C7D9))), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) { Text("L", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black) }
        Spacer(Modifier.width(10.dp)); Column(Modifier.weight(1f)) { Text("LarpRoblox", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp); Text("WIRTUALNY ŚWIAT", color = Color.LightGray, fontSize = 9.sp, letterSpacing = 1.sp) }
        Row(Modifier.background(Color(0xFF252345), RoundedCornerShape(20.dp)).padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) { Text("💎", fontSize = 14.sp); Spacer(Modifier.width(5.dp)); Text("${balance} LR\$", color = Color(0xFFE7D9FF), fontWeight = FontWeight.Bold) }
    }
}

@Composable
fun SectionTitle(title: String, tag: String) { Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text(title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.weight(1f)); Text(tag, color = Color(0xFFB79AFF), fontSize = 10.sp, fontWeight = FontWeight.Bold) } }

@Composable
fun ShopItemCard(item: ShopItem, owned: Boolean, balance: Int, panel: Color, onBuy: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(18.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(58.dp).background(Color(0xFF252D49), RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) { Text(item.emoji, fontSize = 30.sp) }
        Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text(item.name, color = Color.White, fontWeight = FontWeight.Bold); Text(item.description, color = Color.LightGray, fontSize = 11.sp); Text("${item.price} LR\$", color = Color(0xFFC4B5FD), fontWeight = FontWeight.Bold, fontSize = 12.sp) }
        Button(onClick = onBuy, enabled = !owned && balance >= item.price, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) { Text(if (owned) "Masz" else "Kup", fontSize = 12.sp) }
    }
}

@Composable
fun RewardCard(title: String, description: String, emoji: String, panel: Color, button: String, disabled: Boolean, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(20.dp)).padding(18.dp)) {
        Text(emoji, fontSize = 34.sp); Spacer(Modifier.height(8.dp)); Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp); Text(description, color = Color.LightGray, fontSize = 13.sp); Spacer(Modifier.height(14.dp)); Button(onClick = onClick, enabled = !disabled, modifier = Modifier.fillMaxWidth()) { Text(button) }
    }
}
