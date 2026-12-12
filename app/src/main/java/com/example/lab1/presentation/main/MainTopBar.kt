package com.example.lab1.presentation.main

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.R
import com.example.lab1.presentation.theme.SafeBoxTheme

/** The title and the scrollable tab row (six tabs do not fit the width of a phone). */
@Composable
fun MainTopBar(selectedTab: MainTab, onTabSelected: (MainTab) -> Unit, modifier: Modifier = Modifier) {
    Column(
        // statusBarsPadding() to prevent cutout/camera overlap
        modifier = modifier.statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(vertical = 12.dp)
        )
        PrimaryScrollableTabRow(selectedTabIndex = selectedTab.ordinal, edgePadding = 0.dp) {
            MainTab.entries.forEach { tab ->
                Tab(
                    selected = tab == selectedTab,
                    onClick = { onTabSelected(tab) },
                    text = { Text(stringResource(tab.titleRes), maxLines = 1, softWrap = false) }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MainTopBarPreview() {
    SafeBoxTheme { MainTopBar(selectedTab = MainTab.DASHBOARD, onTabSelected = {}) }
}
