package com.silver.cards

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.foundation.layout.Arrangement
import androidx.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.silver.cards.games.hokm.HokmTableScreen

private val Night = Color(0xFF090B0E)
private val Panel = Color(0xFF171B20)
private val Silver = Color(0xFFD8DEE7)
private val Gold = Color(0xFFD4AF37)
private val Muted = Color(0xFF929BA7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        setContent { SilverCardsApp() }
    }
}

@Composable
private fun SilverCardsApp() {
    val selectedGame = remember { mutableStateOf<String?>(null) }
    val selectedMode = remember { mutableStateOf<String?>(null) }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Night) {
            if (selectedGame.value == "حکم" && selectedMode.value == "تک‌نفره با هوش مصنوعی") {
                HokmTableScreen {
                    selectedGame.value = null
                    selectedMode.value = null
                }
            } else {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF171B21), Night)))
                    .padding(horizontal = 28.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(0.9f), verticalArrangement = Arrangement.Center) {
                    Text("SILVER", color = Silver, fontSize = 34.sp, fontWeight = FontWeight.Black, letterSpacing = 5.sp)
                    Text("CARDS", color = Gold, fontSize = 34.sp, fontWeight = FontWeight.Light, letterSpacing = 8.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("THE ART OF THE GAME", color = Muted, fontSize = 11.sp, letterSpacing = 3.sp)
                    Spacer(Modifier.height(24.dp))
                    Text("مجموعه بازی‌های کارتی", color = Silver, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("یک میز، شش بازی، رقابت بی‌پایان", color = Muted, fontSize = 12.sp)
                }
                Spacer(Modifier.width(24.dp))
                Column(
                    modifier = Modifier.weight(1.5f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (selectedGame.value == null) {
                        Text("یک بازی انتخاب کن", color = Silver, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            GameTile("حکم", "HOKM", Modifier.weight(1f)) { selectedGame.value = "حکم" }
                            GameTile("چهاربرگ", "PASUR", Modifier.weight(1f)) { selectedGame.value = "چهاربرگ" }
                            GameTile("شلم", "SHELEM", Modifier.weight(1f)) { selectedGame.value = "شلم" }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            GameTile("پوکر تگزاس", "TEXAS HOLD'EM", Modifier.weight(1f)) { selectedGame.value = "پوکر تگزاس" }
                            GameTile("بلک‌جک", "BLACKJACK", Modifier.weight(1f)) { selectedGame.value = "بلک‌جک" }
                            GameTile("رامی", "RUMMY", Modifier.weight(1f)) { selectedGame.value = "رامی" }
                        }
                    } else if (selectedMode.value == null) {
                        Text("بازی انتخاب‌شده: ${selectedGame.value}", color = Gold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("روش بازی را انتخاب کن", color = Silver, fontSize = 18.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            ModeTile(
                                title = "تک‌نفره",
                                subtitle = "رقابت با هوش مصنوعی",
                                modifier = Modifier.weight(1f)
                            ) { selectedMode.value = "تک‌نفره با هوش مصنوعی" }
                            ModeTile(
                                title = "چندنفره آنلاین",
                                subtitle = "اتاق خصوصی و دعوت دوستان",
                                modifier = Modifier.weight(1f)
                            ) { selectedMode.value = "چندنفره آنلاین خصوصی" }
                        }
                        Text("بخش اجرای مسابقه در مرحله بعد تکمیل می‌شود.", color = Muted, fontSize = 11.sp)
                        SmallAction("بازگشت به فهرست بازی‌ها") {
                            selectedGame.value = null
                            selectedMode.value = null
                        }
                    } else {
                        Text("آماده‌سازی مسابقه", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(selectedGame.value ?: "", color = Silver, fontSize = 18.sp)
                        Text(selectedMode.value ?: "", color = Silver, fontSize = 15.sp)
                        Text(
                            if (selectedMode.value?.startsWith("تک‌نفره") == true)
                                "میز بازی و حریفان هوشمند در مرحله بعد اضافه می‌شوند."
                            else
                                "ساخت اتاق خصوصی، کد دعوت و اتصال دوستان در مرحله آنلاین اضافه می‌شود.",
                            color = Muted,
                            fontSize = 12.sp
                        )
                        SmallAction("انتخاب روش دیگر") { selectedMode.value = null }
                        SmallAction("انتخاب بازی دیگر") {
                            selectedGame.value = null
                            selectedMode.value = null
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun GameTile(title: String, subtitle: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(104.dp).border(1.dp, Color(0xFF59616C), RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Panel, contentColor = Silver),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(subtitle, fontSize = 9.sp, color = Gold, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun ModeTile(title: String, subtitle: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(126.dp).border(1.dp, Gold.copy(alpha = 0.65f), RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Panel, contentColor = Silver)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(subtitle, fontSize = 11.sp, color = Gold)
        }
    }
}

@Composable
private fun SmallAction(title: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF252B33), contentColor = Silver),
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(title, fontSize = 12.sp)
    }
}
