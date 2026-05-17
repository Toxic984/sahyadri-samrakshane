package com.sahyadri.samrakshaneapp.ui.tracking

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sahyadri.samrakshaneapp.core.i18n.LocalAppStrings
import com.sahyadri.samrakshaneapp.core.model.AlertStatus
import com.sahyadri.samrakshaneapp.core.model.UserRole
import com.sahyadri.samrakshaneapp.core.model.formatShortTime
import com.sahyadri.samrakshaneapp.ui.components.EmptyState
import com.sahyadri.samrakshaneapp.ui.components.SectionTitle
import com.sahyadri.samrakshaneapp.ui.components.SentinelCard
import com.sahyadri.samrakshaneapp.ui.components.StatusBadge
import com.sahyadri.samrakshaneapp.ui.components.SyncPill

@Composable
fun TrackingScreen(
    viewModel: TrackingViewModel,
    role: UserRole,
    onBack: () -> Unit
) {
    val report by viewModel.report.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = null)
            }
            SectionTitle(strings.tracking)
        }

        val current = report
        if (current == null) {
            EmptyState(strings.noAlerts)
            return@Column
        }

        SentinelCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = strings.type(current.type),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = current.timestamp.formatShortTime(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(current.status)
            }
            Text(current.notes.ifBlank { current.userName })
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.GpsFixed, contentDescription = null)
                Text("${current.latitude}, ${current.longitude}")
            }
            SyncPill(current.offline)
        }

        SentinelCard {
            Text(strings.timeline, fontWeight = FontWeight.Bold)
            Timeline(status = current.status)
        }

        if (role == UserRole.OFFICER) {
            SentinelCard {
                Text(strings.officerMode, fontWeight = FontWeight.Bold)
                AlertStatus.entries.forEach { status ->
                    val selected = current.status == status
                    if (selected) {
                        Button(
                            onClick = { viewModel.updateStatus(status) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(strings.status(status)) }
                    } else {
                        OutlinedButton(
                            onClick = { viewModel.updateStatus(status) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(strings.status(status)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Timeline(status: AlertStatus) {
    val strings = LocalAppStrings.current
    val steps = AlertStatus.entries
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        steps.forEachIndexed { index, step ->
            val reached = step.ordinal <= status.ordinal
            val color by animateColorAsState(
                targetValue = if (reached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                label = "timeline"
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(color),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${index + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (reached) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = strings.status(step),
                    fontWeight = if (reached) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}
