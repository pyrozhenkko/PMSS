package com.example.lab1.presentation.ble.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab1.presentation.theme.SafeBoxTheme
import com.example.lab1.presentation.theme.extraColors

/** Terminal: monospace font and auto-scroll to the last line. */
@Composable
fun BleTerminal(lines: List<String>, modifier: Modifier = Modifier) {
    val listState = rememberLazyListState()
    LaunchedEffect(lines.size) {
        if (lines.isNotEmpty()) listState.animateScrollToItem(lines.lastIndex)
    }
    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.extraColors.terminalBackground)
            .padding(8.dp)
    ) {
        items(lines) { line ->
            Text(
                text = line,
                color = MaterialTheme.extraColors.terminalText,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 200)
@Composable
private fun BleTerminalPreview() {
    SafeBoxTheme {
        BleTerminal(lines = listOf("12:00:01.120  SCAN: searching for devices...", "12:00:03.200  FOUND: SafeBox-Lock-14"))
    }
}
