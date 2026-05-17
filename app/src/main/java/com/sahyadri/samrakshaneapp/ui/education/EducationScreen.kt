package com.sahyadri.samrakshaneapp.ui.education

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sahyadri.samrakshaneapp.core.i18n.LocalAppStrings
import com.sahyadri.samrakshaneapp.core.model.UiLanguage
import com.sahyadri.samrakshaneapp.ui.components.SectionTitle
import com.sahyadri.samrakshaneapp.ui.components.SentinelCard

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EducationScreen(
    viewModel: EducationViewModel,
    language: UiLanguage
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current
    val tips = listOf(
        Tip(strings.water, "Keep soap, plastic, and food waste away from streams.", Icons.Outlined.WaterDrop),
        Tip(strings.fire, "Avoid campfires in dry leaf litter and report smoke early.", Icons.Outlined.LocalFireDepartment),
        Tip(strings.flora, "Do not uproot endemic plants or carve bark for trail marks.", Icons.Outlined.Park),
        Tip(strings.wildlife, "Observe from a distance and never feed animals.", Icons.Outlined.Pets)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionTitle(strings.ecoEducation, strings.askVana)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tips.forEach { tip ->
                TipCard(tip)
            }
        }

        SentinelCard(modifier = Modifier.weight(1f)) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.messages, key = { it.id }) { message ->
                    ChatBubble(text = message.text, fromUser = message.fromUser)
                }
                if (state.loading) {
                    item { ChatBubble(text = "...", fromUser = false) }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = state.input,
                    onValueChange = viewModel::updateInput,
                    modifier = Modifier.weight(1f),
                    label = { Text(strings.vanaPlaceholder) },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                )
                Button(onClick = { viewModel.ask(language) }) {
                    Icon(Icons.Outlined.Send, contentDescription = null)
                }
            }
        }
    }
}

private data class Tip(val title: String, val body: String, val icon: ImageVector)

@Composable
private fun TipCard(tip: Tip) {
    SentinelCard(modifier = Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(tip.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column {
                Text(tip.title, fontWeight = FontWeight.Bold)
                Text(
                    tip.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ChatBubble(text: String, fromUser: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (fromUser) Arrangement.End else Arrangement.Start
    ) {
        Text(
            text = text,
            modifier = Modifier
                .fillMaxWidth(0.82f)
                .background(
                    color = if (fromUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(12.dp),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
