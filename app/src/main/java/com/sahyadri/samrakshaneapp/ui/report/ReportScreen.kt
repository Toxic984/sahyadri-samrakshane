package com.sahyadri.samrakshaneapp.ui.report

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sahyadri.samrakshaneapp.core.i18n.LocalAppStrings
import com.sahyadri.samrakshaneapp.core.model.AlertType
import com.sahyadri.samrakshaneapp.data.local.UserEntity
import com.sahyadri.samrakshaneapp.ui.components.SelectableChip
import com.sahyadri.samrakshaneapp.ui.components.SectionTitle
import com.sahyadri.samrakshaneapp.ui.components.SentinelCard

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportScreen(
    viewModel: ReportViewModel,
    user: UserEntity?,
    capturedPhotoUri: String?,
    onOpenCamera: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { viewModel.refreshLocation() }

    LaunchedEffect(capturedPhotoUri) {
        if (!capturedPhotoUri.isNullOrBlank()) viewModel.setPhoto(capturedPhotoUri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionTitle(strings.newReport, strings.offlineIndicator)

        SentinelCard {
            Text(strings.incidentType, fontWeight = FontWeight.Bold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AlertType.entries.forEach { type ->
                    SelectableChip(
                        label = strings.type(type),
                        selected = state.selectedType == type
                    ) { viewModel.selectType(type) }
                }
            }
        }

        SentinelCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.gpsLock, fontWeight = FontWeight.Bold)
                OutlinedButton(
                    onClick = {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },
                    enabled = !state.locating
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null)
                    Text(strings.refreshGps, modifier = Modifier.padding(start = 6.dp))
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Outlined.GpsFixed, contentDescription = null)
                    Column {
                        Text(
                            text = state.location?.coordinateText ?: strings.gpsWaiting,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        state.location?.let {
                            Text(
                                text = "± ${it.accuracyMeters.toInt()} m",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                    if (state.locating) CircularProgressIndicator(modifier = Modifier.height(22.dp))
                }
            }
        }

        SentinelCard {
            Text(strings.evidencePhoto, fontWeight = FontWeight.Bold)
            Button(onClick = onOpenCamera, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.AddAPhoto, contentDescription = null)
                Text(
                    text = if (state.photoUri == null) strings.capturePhoto else strings.retake,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            if (state.photoUri != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = null)
                    Text(
                        text = strings.evidencePhoto,
                        modifier = Modifier.padding(start = 8.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        OutlinedTextField(
            value = state.notes,
            onValueChange = viewModel::updateNotes,
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp),
            label = { Text(strings.notes) },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
        )

        Button(
            onClick = { viewModel.submit(user) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.submitting
        ) {
            Text(strings.submitReport)
        }

        state.message?.let {
            Text(it, color = MaterialTheme.colorScheme.primary)
        }
        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }
    }
}
