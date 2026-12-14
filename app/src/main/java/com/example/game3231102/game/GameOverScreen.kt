
package com.example.game3231102.game

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GameOverScreen(
    finalScore: Int,
    onRestart: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE6000000)),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            Text(
                text = "GAME OVER",
                color = Color.Red,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "¡Partida terminada!",
                color = Color.White,
                fontSize = 20.sp
            )

            Text(
                text = "Puntuación final: $finalScore",
                color = Color.Yellow,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Button(
                onClick = onRestart,
                modifier = Modifier.padding(top = 12.dp)
            ) {
                Text(
                    text = "NUEVA PARTIDA",
                    fontSize = 16.sp
                )
            }
        }
    }
}
