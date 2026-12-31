package com.silver.cards

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
    val selected = remember { mutableStateOf<String?>(null) }
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Night) {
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
                Column(modifier = Modifier.weight(1.5f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        GameTile("حکم", "HOKM", Modifier.weight(1f)) { selected.value = "حکم" }
                        GameTile("چهاربرگ", "PASUR", Modifier.weight(1f)) { selected.value = "چهاربرگ" }
                        GameTile("شلم", "SHELEM", Modifier.weight(1f)) { selected.value = "شلم" }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        GameTile("پوکر تگزاس", "TEXAS HOLD'EM", Modifier.weight(1f)) { selected.value = "پوکر تگزاس" }
                        GameTile("بلک‌جک", "BLACKJACK", Modifier.weight(1f)) { selected.value = "بلک‌جک" }
                        GameTile("رامی", "RUMMY", Modifier.weight(1f)) { selected.value = "رامی" }
                    }
                    selected.value?.let {
                        Text("انتخاب شده: $it  •  بخش قوانین و شروع بازی در مرحله بعد اضافه می‌شود.", color = Gold, fontSize = 12.sp)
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
        modifier = modifier.height(112.dp).border(1.dp, Color(0xFF59616C), RoundedCornerShape(14.dp)),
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
