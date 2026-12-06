package com.zaman.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val Night = Color(0xFF080D18)
private val Panel = Color(0xFF121B2B)
private val Gold = Color(0xFFE7B85C)
private val Muted = Color(0xFF9AA8BB)
private val White = Color(0xFFF7F4ED)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 13, 24)
        window.navigationBarColor = android.graphics.Color.rgb(8, 13, 24)
        setContent { ZamanApp() }
    }
}

private data class Destination(val title: String, val subtitle: String, val icon: ImageVector)
private val destinations = listOf(
    Destination("Canlı TV", "Televizyon kanalları", Icons.Default.Tv),
    Destination("Radyo", "Canlı radyo yayınları", Icons.Default.Radio),
    Destination("Filmler", "Film arşivi", Icons.Default.Movie),
    Destination("Diziler", "Dizi ve bölümler", Icons.Default.VideoLibrary),
    Destination("Kur'an-ı Kerim", "Sureler ve mealler", Icons.Default.MenuBook),
    Destination("Dualar", "Günlük dua ve tesbihat", Icons.Default.Favorite),
    Destination("Namaz Vakitleri", "Şehrine göre vakitler", Icons.Default.Mosque),
    Destination("Hava Durumu", "Günlük ve 5 günlük tahmin", Icons.Default.Cloud),
    Destination("Ayarlar", "Kişisel tercihler", Icons.Default.Settings)
)

@Composable
private fun ZamanApp() {
    var selected by remember { mutableStateOf("Ana Sayfa") }
    var showExit by remember { mutableStateOf(false) }
    BackHandler(enabled = selected != "Ana Sayfa" || !showExit) {
        if (selected != "Ana Sayfa") selected = "Ana Sayfa" else showExit = true
    }
    if (showExit) {
        AlertDialog(
            onDismissRequest = { showExit = false },
            title = { Text("Zaman'dan çıkılsın mı?") },
            text = { Text("Uygulamadan çıkmak istiyor musunuz?") },
            confirmButton = { TextButton(onClick = { showExit = false }) { Text("Hayır") } },
            dismissButton = { TextButton(onClick = { showExit = false }) { Text("İptal") } },
            containerColor = Panel,
            titleContentColor = White,
            textContentColor = Muted
        )
    }
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Night, surface = Panel, primary = Gold,
            onPrimary = Night, onBackground = White, onSurface = White
        )
    ) {
        Row(Modifier.fillMaxSize().background(Night)) {
            NavigationRail(
                containerColor = Color(0xFF0B1220),
                contentColor = White,
                header = {
                    Box(Modifier.padding(vertical = 22.dp).size(52.dp).clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(Gold, Color(0xFF9C6B25)))),
                        contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Schedule, null, tint = Night, modifier = Modifier.size(28.dp))
                    }
                }
            ) {
                listOf("Ana Sayfa" to Icons.Default.Home, "TV" to Icons.Default.Tv,
                    "Radyo" to Icons.Default.Radio, "Vakitler" to Icons.Default.Mosque,
                    "Ayarlar" to Icons.Default.Settings).forEach { (name, icon) ->
                    NavigationRailItem(
                        selected = selected == name,
                        onClick = { selected = name },
                        icon = { Icon(icon, contentDescription = name) },
                        label = { Text(name, fontSize = 10.sp) },
                        alwaysShowLabel = true,
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = Gold, selectedTextColor = Gold,
                            indicatorColor = Color(0xFF2B2A27), unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
            Box(Modifier.weight(1f).fillMaxHeight()) {
                when (selected) {
                    "TV" -> DetailScreen("Canlı TV", "Kanal listeniz burada görüntülenecek.", Icons.Default.Tv)
                    "Radyo" -> DetailScreen("Radyo", "Radyo istasyonlarınızı burada dinleyebilirsiniz.", Icons.Default.Radio)
                    "Vakitler" -> PrayerScreen()
                    "Ayarlar" -> DetailScreen("Ayarlar", "Şehir, tema, bildirim ve oynatıcı tercihleri.", Icons.Default.Settings)
                    "Ana Sayfa" -> HomeScreen(onSelect = { selected = it })
                    else -> DetailScreen(selected, "Bu bölümün içerikleri yapılandırıldığında burada gösterilecektir.", Icons.Default.Apps)
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(onSelect: (String) -> Unit) {
    val now = remember { LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) }
    val date = remember { LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy")) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 30.dp, vertical = 24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("ZAMAN", color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                Text("Hayatın ritmi, tek ekranda.", color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text(date, color = Muted, fontSize = 13.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(now, color = Gold, fontSize = 32.sp, fontWeight = FontWeight.Light)
                Text("ADIYAMAN • TÜRKİYE", color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
            }
        }
        Spacer(Modifier.height(24.dp))
        Box(Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF27364B), Color(0xFF111A29), Color(0xFF49351D))))
            .padding(24.dp)) {
            Column(Modifier.align(Alignment.CenterStart)) {
                Text("GÜNÜNÜZ HAYIRLI OLSUN", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Spacer(Modifier.height(8.dp))
                Text("İzle. Dinle. Hatırla.", color = White, fontSize = 29.sp, fontWeight = FontWeight.Bold)
                Text("Televizyon, radyo ve günlük yaşam bilgileri.", color = Color(0xFFD5D9E0), fontSize = 13.sp)
                Spacer(Modifier.height(14.dp))
                Button(onClick = { onSelect("Canlı TV") }, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Night)) {
                    Icon(Icons.Default.PlayArrow, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Keşfet")
                }
            }
            Icon(Icons.Default.AutoAwesome, null, tint = Gold.copy(alpha = .22f), modifier = Modifier.align(Alignment.CenterEnd).size(120.dp))
        }
        Spacer(Modifier.height(24.dp))
        SectionTitle("Keşfet", "Tüm hizmetler")
        Spacer(Modifier.height(12.dp))
        val rows = destinations.chunked(3)
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { item ->
                    FeatureCard(item, Modifier.weight(1f)) { onSelect(
                        when(item.title) {
                            "Namaz Vakitleri" -> "Vakitler"
                            else -> item.title
                        }
                    ) }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
            Spacer(Modifier.height(12.dp))
        }
        Spacer(Modifier.height(8.dp))
        SectionTitle("Günün hatırlatması", "Ayet ve hadis")
        Spacer(Modifier.height(10.dp))
        Surface(color = Panel, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoStories, null, tint = Gold, modifier = Modifier.size(30.dp))
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("Güzel söz, güzel hatırlayış.", color = White, fontWeight = FontWeight.SemiBold)
                    Text("Günlük içerik servisi bağlandığında doğrulanmış kaynaklarla gösterilecektir.", color = Muted, fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(22.dp))
        Text("Zaman • Sürüm 1.0.0", color = Color(0xFF657187), fontSize = 11.sp)
    }
}

@Composable
private fun SectionTitle(title: String, action: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.weight(1f))
        Text(action, color = Gold, fontSize = 11.sp)
    }
}

@Composable
private fun FeatureCard(item: Destination, modifier: Modifier = Modifier, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Surface(
        modifier = modifier.height(112.dp).onFocusChanged { focused = it.isFocused }.focusable().clickable { onClick() },
        color = if (focused) Color(0xFF2B2A27) else Panel,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(if (focused) 1.5.dp else 1.dp, if (focused) Gold else Color(0xFF263247))
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(item.icon, null, tint = Gold, modifier = Modifier.size(25.dp))
            Column {
                Text(item.title, color = White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(item.subtitle, color = Muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun DetailScreen(title: String, description: String, icon: ImageVector) {
    Column(Modifier.fillMaxSize().padding(36.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = Gold, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(18.dp))
        Text(title, color = White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(description, color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(18.dp))
        Text("İçerik sağlayıcısı ve yayın kaynakları tanımlandığında etkinleştirilecektir.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun PrayerScreen() {
    val names = listOf("İmsak", "Güneş", "Öğle", "İkindi", "Akşam", "Yatsı")
    Column(Modifier.fillMaxSize().padding(30.dp)) {
        Text("Namaz Vakitleri", color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("Adıyaman • Türkiye", color = Gold, fontSize = 14.sp)
        Spacer(Modifier.height(22.dp))
        Surface(color = Panel, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text("Vakit bilgileri", color = White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Güvenilir vakit servisi bağlantısı henüz yapılandırılmadı. Yanlış vakit göstermemek için saatler tahmin edilmez.", color = Muted, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(18.dp))
        names.forEach { name ->
            Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, null, tint = Gold, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(12.dp))
                Text(name, color = White, modifier = Modifier.weight(1f))
                Text("--:--", color = Muted, fontWeight = FontWeight.SemiBold)
            }
            HorizontalDivider(color = Color(0xFF263247))
        }
    }
}
