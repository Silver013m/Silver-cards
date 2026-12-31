package com.silver.cards.games.hokm

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.silver.cards.core.PlayingCard
import com.silver.cards.core.Suit

private val TableNight = Color(0xFF07130F)
private val TableGreen = Color(0xFF123D31)
private val TableSilver = Color(0xFFE2E7ED)
private val TableGold = Color(0xFFD4AF37)

@Composable
fun HokmTableScreen(onExit: () -> Unit) {
    val roundState = remember { mutableStateOf<HokmRound?>(null) }
    val notice = remember { mutableStateOf("خال حکم را انتخاب کن") }
    val revision = remember { mutableIntStateOf(0) }
    revision.intValue

    fun runAiTurns(round: HokmRound) {
        var safety = 0
        while (!round.isFinished && round.currentPlayerIndex != 0 && safety < 4) {
            val player = round.currentPlayerIndex
            val card = HokmAi.chooseCard(round.hands[player], round.tableCards, round.trump, player)
            val result = round.playCard(player, card)
            if (result != null) notice.value = "دست ${result.trickNumber}: بازیکن ${result.winnerIndex + 1} برنده شد"
            safety++
        }
    }

    val round = roundState.value
    Column(
        modifier = Modifier.fillMaxSize().background(TableNight).padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("SILVER CARDS  •  HOKM", color = TableGold, fontSize = 18.sp, fontWeight = FontWeight.Black)
            Text(if (round == null) "انتخاب حکم" else "تیم شما ${round.teamTricks[0]}  -  ${round.teamTricks[1]} حریف", color = TableSilver)
            Button(onClick = onExit, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF343B43))) { Text("خروج") }
        }
        Spacer(Modifier.height(8.dp))
        if (round == null) {
            Text("خال حکم را انتخاب کن", color = TableSilver, fontSize = 20.sp)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Suit.entries.forEach { suit ->
                    Button(
                        onClick = {
                            roundState.value = HokmRound.start(hakemIndex = 0, trump = suit)
                            notice.value = "حکم ${suit.labelFa} است؛ نوبت شماست"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TableGreen)
                    ) {
                        Text("${suit.symbol} ${suit.labelFa}", color = if (suit == Suit.HEARTS || suit == Suit.DIAMONDS) Color(0xFFFF7777) else TableSilver)
                    }
                }
            }
        } else {
            Text("حریف بالا: ${round.hands[2].size} کارت     حریف چپ: ${round.hands[1].size} کارت     حریف راست: ${round.hands[3].size} کارت", color = TableSilver, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(0.82f)
                    .background(TableGreen, RoundedCornerShape(28.dp))
                    .border(2.dp, TableGold.copy(alpha = 0.65f), RoundedCornerShape(28.dp)).padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("حکم: ${round.trump.symbol}     دست ${minOf(round.tricksPlayed + 1, 13)} از ۱۳", color = TableGold)
                    val visibleTrick = if (round.tableCards.isNotEmpty()) round.tableCards else round.lastTrick
                    if (visibleTrick.isNotEmpty()) {
                        Text(if (round.tableCards.isNotEmpty()) "دست در حال بازی" else "آخرین دست", color = TableSilver.copy(alpha = 0.8f), fontSize = 11.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            visibleTrick.forEach { played -> CardFace(played.card, "بازیکن ${played.playerIndex + 1}") }
                        }
                    } else {
                        Text("میز بازی", color = TableSilver.copy(alpha = 0.7f))
                    }
                    Text(notice.value, color = TableSilver, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            if (round.isFinished) {
                Text(if (round.teamTricks[0] > round.teamTricks[1]) "پیروزی تیم شما!" else "این دور را حریف برد", color = TableGold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Button(onClick = { roundState.value = null; notice.value = "خال حکم را انتخاب کن" }) { Text("بازی دوباره") }
            } else {
                Text(if (round.currentPlayerIndex == 0) "نوبت شماست؛ یک کارت انتخاب کن" else "در حال بازی حریفان…", color = TableGold, fontSize = 14.sp)
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    round.hands[0].sortedWith(compareBy<PlayingCard> { it.suit.ordinal }.thenBy { it.rank.value }).forEach { card ->
                        val legal = round.currentPlayerIndex == 0 && card in round.legalCardsForCurrentPlayer()
                        Button(
                            onClick = {
                                if (legal) {
                                    val result = round.playCard(0, card)
                                    if (result != null) notice.value = "دست ${result.trickNumber}: بازیکن ${result.winnerIndex + 1} برنده شد"
                                    runAiTurns(round)
                                    revision.intValue++
                                }
                            },
                            enabled = legal,
                            modifier = Modifier.padding(horizontal = 2.dp).height(66.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFF2F3F5),
                                contentColor = if (card.isRed) Color(0xFFB52D3B) else Color(0xFF20252B),
                                disabledContainerColor = Color(0xFF777D84),
                                disabledContentColor = Color(0xFF444A50)
                            ),
                            contentPadding = PaddingValues(horizontal = 5.dp, vertical = 2.dp)
                        ) { Text(card.shortLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}

@Composable
private fun CardFace(card: PlayingCard, owner: String) {
    Column(
        modifier = Modifier.background(Color(0xFFF2F3F5), RoundedCornerShape(8.dp)).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(card.shortLabel, color = if (card.isRed) Color(0xFFB52D3B) else Color(0xFF20252B), fontWeight = FontWeight.Bold)
        Text(owner, color = Color(0xFF555D66), fontSize = 9.sp)
    }
}
