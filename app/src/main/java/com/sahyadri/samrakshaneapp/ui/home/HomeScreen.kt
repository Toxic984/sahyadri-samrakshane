package com.sahyadri.samrakshaneapp.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddLocationAlt
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sahyadri.samrakshaneapp.core.i18n.LocalAppStrings
import com.sahyadri.samrakshaneapp.ui.components.AlertCard
import com.sahyadri.samrakshaneapp.ui.components.EmptyState
import com.sahyadri.samrakshaneapp.ui.components.SectionTitle

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenReport: () -> Unit,
    onOpenTracking: (String) -> Unit
) {
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionTitle(strings.recentAlerts, strings.tagline)

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (reports.isEmpty()) {
                item { EmptyState(strings.noAlerts) }
            } else {
                items(reports, key = { it.id }) { report ->
                    AlertCard(report = report) { onOpenTracking(report.id) }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onOpenReport,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(Icons.Outlined.AddLocationAlt, contentDescription = null)
            Text(
                text = strings.newReport,
                modifier = Modifier.padding(start = 8.dp),
                fontWeight = FontWeight.Bold
            )
        }
    }
}
