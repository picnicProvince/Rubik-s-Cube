package com.example.rubikscube.ui.screens.timer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rubikscube.ui.theme.GreenAccent
import com.example.rubikscube.ui.theme.TextSecondary
import com.example.rubikscube.ui.theme.YellowAccent

@Composable
fun TimerScreen(vm: TimerViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TimerTopBar(
            isConnected = state.isConnected,
            onConnectClick = { /* TODO: подключение к кубику */ },
            onSettingsClick = { /* TODO: настройки */ }
        )

        Spacer(Modifier.weight(1f))

        Text(
            text = formatTime(state.elapsedMs),
            fontSize = 72.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = if (state.phase == TimerPhase.INSPECTION) YellowAccent else Color.White
        )

        if (state.phase == TimerPhase.INSPECTION) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Инспекция: ${state.inspectionLeft} сек",
                color = YellowAccent,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = state.scramble,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = FontFamily.Monospace,
            color = TextSecondary
        )

        Spacer(Modifier.weight(1f))

        MainTimerButton(phase = state.phase, onClick = vm::onMainButton)

        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = vm::newScramble) { Text("Новый скрамбл") }
            OutlinedButton(onClick = vm::reset) { Text("Сброс") }
        }

        if (state.lastSolves.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.lastSolves.forEach { ms ->
                    AssistChip(
                        onClick = { },
                        label = { Text(formatTime(ms), fontFamily = FontFamily.Monospace) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TimerTopBar(
    isConnected: Boolean,
    onConnectClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Тренировка", style = MaterialTheme.typography.titleLarge)
        Row {
            IconButton(onClick = onConnectClick) {
                Icon(
                    Icons.Outlined.Bluetooth,
                    contentDescription = "Соединение",
                    tint = if (isConnected) GreenAccent else TextSecondary
                )
            }
            IconButton(onClick = onSettingsClick) {
                Icon(Icons.Outlined.Settings, contentDescription = "Настройки")
            }
        }
    }
}

@Composable
private fun MainTimerButton(phase: TimerPhase, onClick: () -> Unit) {
    val label = when (phase) {
        TimerPhase.IDLE -> "СТАРТ"
        TimerPhase.INSPECTION -> "СТАРТ"
        TimerPhase.RUNNING -> "СТОП"
        TimerPhase.STOPPED -> "СБРОС"
    }
    Button(
        onClick = onClick,
        modifier = Modifier.size(120.dp),
        shape = CircleShape
    ) {
        Text(label, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

private fun formatTime(ms: Long): String {
    val totalSec = ms / 1000
    val min = totalSec / 60
    val sec = totalSec % 60
    val centis = (ms % 1000) / 10
    return if (min > 0) "%d:%02d.%02d".format(min, sec, centis)
    else "%d.%02d".format(sec, centis)
}