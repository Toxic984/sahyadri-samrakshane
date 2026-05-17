package com.sahyadri.samrakshaneapp.ui.sync

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sahyadri.samrakshaneapp.core.i18n.LocalAppStrings
import com.sahyadri.samrakshaneapp.data.local.ReportEntity
import com.sahyadri.samrakshaneapp.ui.components.EmptyState
import com.sahyadri.samrakshaneapp.ui.components.SectionTitle
import com.sahyadri.samrakshaneapp.ui.components.SentinelCard
import com.sahyadri.samrakshaneapp.ui.components.StatusBadge
import com.sahyadri.samrakshaneapp.ui.components.SyncPill

@Composable
fun SyncScreen(viewModel: SyncViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionTitle(strings.sync, strings.offlineIndicator)
            Button(onClick = viewModel::syncNow, enabled = !state.syncing) {
                Icon(Icons.Outlined.Sync, contentDescription = null)
                Text(strings.retry, modifier = Modifier.padding(start = 8.dp))
            }
        }

        state.message?.let {
            Text(it, color = MaterialTheme.colorScheme.primary)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = strings.pendingQueue,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            if (state.pending.isEmpty()) {
                item { EmptyState(strings.allSynced) }
            } else {
                items(state.pending, key = { it.id }) { report ->
                    SyncRow(report = report, showRetry = true) { viewModel.retry(report) }
                }
            }
            item {
                Text(
                    text = strings.syncedReports,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
            items(state.synced.take(10), key = { it.id }) { report ->
                SyncRow(report = report, showRetry = false, onRetry = {})
            }
        }
    }
}

@Composable
private fun SyncRow(report: ReportEntity, showRetry: Boolean, onRetry: () -> Unit) {
    val strings = LocalAppStrings.current
    SentinelCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(strings.type(report.type), fontWeight = FontWeight.Bold)
                StatusBadge(report.status)
                SyncPill(report.offline)
            }
            if (showRetry) {
                OutlinedButton(onClick = onRetry) {
                    Text(strings.retry)
                }
            }
        }
    }
}
