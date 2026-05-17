package com.sahyadri.samrakshaneapp.ui.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.sahyadri.samrakshaneapp.core.i18n.LocalAppStrings
import com.sahyadri.samrakshaneapp.core.model.ProfileCrop
import com.sahyadri.samrakshaneapp.core.model.UiLanguage
import com.sahyadri.samrakshaneapp.core.model.UserRole

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    onLogout: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var editing by rememberSaveable { mutableStateOf(false) }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        viewModel.selectPhoto(it?.toString())
        if (it != null) editing = true
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ProfileForestBackground(darkMode = darkMode)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ProfileHeroCard(
                imageUri = state.selectedPhotoUri ?: state.user?.photoUrl,
                crop = state.crop,
                adjusting = state.selectedPhotoUri != null,
                name = state.name.ifBlank { "Forest Sentinel" },
                email = state.email.ifBlank { "sentinel@sahyadri.local" },
                role = strings.role(state.user?.role ?: UserRole.CITIZEN),
                editing = editing,
                onEdit = { editing = !editing },
                onPhoto = { photoPicker.launch("image/*") }
            )

            AnimatedVisibility(visible = editing || state.selectedPhotoUri != null) {
                GlassPanel {
                    Text("Editable profile details", color = Color.White, fontWeight = FontWeight.Bold)
                    ForestTextField(
                        value = state.name,
                        onValueChange = viewModel::updateName,
                        label = strings.displayName,
                        icon = Icons.Outlined.AccountCircle,
                        keyboardType = KeyboardType.Text
                    )
                    ForestTextField(
                        value = state.email,
                        onValueChange = viewModel::updateEmail,
                        label = "Email",
                        icon = Icons.Outlined.Email,
                        keyboardType = KeyboardType.Email
                    )
                    if (state.selectedPhotoUri != null) {
                        CropSlider(
                            label = strings.zoom,
                            value = state.crop.zoom,
                            range = 1f..3f,
                            onChange = { viewModel.updateCrop(state.crop.copy(zoom = it)) }
                        )
                        CropSlider(
                            label = strings.horizontal,
                            value = state.crop.offsetX,
                            range = -180f..180f,
                            onChange = { viewModel.updateCrop(state.crop.copy(offsetX = it)) }
                        )
                        CropSlider(
                            label = strings.vertical,
                            value = state.crop.offsetY,
                            range = -180f..180f,
                            onChange = { viewModel.updateCrop(state.crop.copy(offsetY = it)) }
                        )
                        OutlinedButton(
                            onClick = { viewModel.applyPhotoCrop(context) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFB9FFD1))
                        ) {
                            Icon(Icons.Outlined.Tune, contentDescription = null)
                            Text(strings.applyCrop, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                    Button(
                        onClick = {
                            viewModel.saveProfile()
                            editing = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF14A05A))
                    ) {
                        Icon(Icons.Outlined.Save, contentDescription = null)
                        Text(strings.save, modifier = Modifier.padding(start = 8.dp), fontWeight = FontWeight.Bold)
                    }
                }
            }

            GlassPanel {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader(Icons.Outlined.Settings, "Settings")
                    Text(
                        text = if (state.autoSync) "SYNC ON" else "SYNC OFF",
                        color = if (state.autoSync) Color(0xFFB9FFD1) else Color(0xFFFFC2B8),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                SettingSwitchRow(
                    icon = Icons.Outlined.Sync,
                    title = strings.autoSync,
                    subtitle = "Upload cached reports when signal returns",
                    checked = state.autoSync,
                    onCheckedChange = viewModel::updateAutoSync
                )
                SettingSwitchRow(
                    icon = if (darkMode) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                    title = if (darkMode) "Dark Mode" else "Light Mode",
                    subtitle = "Switch the full app theme instantly",
                    checked = darkMode,
                    onCheckedChange = onDarkModeChange
                )
                LanguageDropdown(
                    language = state.language,
                    onLanguage = viewModel::updateLanguage
                )
                Button(
                    onClick = viewModel::saveProfile,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0E7C49))
                ) {
                    Icon(Icons.Outlined.Save, contentDescription = null)
                    Text("Apply settings", modifier = Modifier.padding(start = 8.dp))
                }
            }

            GlassPanel {
                SectionHeader(Icons.Outlined.Star, strings.feedback)
                RatingRow(rating = state.rating, onRating = viewModel::updateRating)
                ForestTextField(
                    value = state.feedbackContent,
                    onValueChange = viewModel::updateFeedback,
                    label = strings.yourMessage,
                    icon = Icons.Outlined.Edit,
                    keyboardType = KeyboardType.Text,
                    singleLine = false
                )
                OutlinedButton(
                    onClick = viewModel::submitFeedback,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE4FFEB))
                ) {
                    Text(strings.submitFeedback)
                }
            }

            GlassPanel {
                SectionHeader(Icons.Outlined.Settings, "Account")
                state.message?.let { Text(it, color = Color(0xFFB9FFD1)) }
                state.error?.let { Text(it, color = Color(0xFFFFC2B8)) }
                Button(
                    onClick = {
                        viewModel.signOut(context)
                        onLogout()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7A2E24))
                ) {
                    Icon(Icons.Outlined.Logout, contentDescription = null)
                    Text(strings.signOut, modifier = Modifier.padding(start = 8.dp), fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
private fun ProfileForestBackground(darkMode: Boolean) {
    val infinite = rememberInfiniteTransition(label = "profileForest")
    val pulse by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200), RepeatMode.Reverse),
        label = "profilePulse"
    )
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(13000), RepeatMode.Restart),
        label = "profileDrift"
    )

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .background(if (darkMode) Color(0xFF020806) else Color(0xFFEAF5E7))
    ) {
        val top = if (darkMode) Color(0xFF020806) else Color(0xFFD8F2DA)
        val mid = if (darkMode) Color(0xFF072619) else Color(0xFF85B98F)
        val bottom = if (darkMode) Color(0xFF010303) else Color(0xFF153D25)
        drawRect(Brush.verticalGradient(listOf(top, mid, bottom)))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xAA35FF9E).copy(alpha = 0.28f + pulse * 0.18f), Color.Transparent),
                center = Offset(size.width * 0.74f, size.height * 0.18f),
                radius = size.width * 0.9f
            ),
            radius = size.width * 0.9f,
            center = Offset(size.width * 0.74f, size.height * 0.18f)
        )
        repeat(8) { index ->
            drawPineTree(
                base = Offset(size.width * (index / 7f), size.height),
                height = size.height * (0.32f + (index % 4) * 0.055f),
                color = if (darkMode) Color(0xFF03100B) else Color(0xFF0B2D19).copy(alpha = 0.72f)
            )
        }
        repeat(5) { index ->
            drawOval(
                color = Color.White.copy(alpha = if (darkMode) 0.05f else 0.16f),
                topLeft = Offset(-size.width * 0.18f + index * size.width * 0.26f + drift * 46f, size.height * (0.12f + index * 0.11f)),
                size = Size(size.width * 0.68f, size.height * 0.07f)
            )
        }
        repeat(34) { index ->
            val seed = index * 41
            val x = ((seed % 100) / 100f) * size.width
            val y = ((seed * 17 % 100) / 100f) * size.height
            drawCircle(
                color = Color(0xFFB9FFD1).copy(alpha = 0.18f + ((pulse + index * 0.03f) % 1f) * 0.38f),
                radius = 1.6f + index % 3,
                center = Offset(x + kotlin.math.sin((drift + index) * 6.28f) * 14f, y)
            )
        }
    }
}

private fun DrawScope.drawPineTree(base: Offset, height: Float, color: Color) {
    val width = height * 0.34f
    val path = Path().apply {
        moveTo(base.x, base.y - height)
        lineTo(base.x - width * 0.42f, base.y - height * 0.62f)
        lineTo(base.x - width * 0.25f, base.y - height * 0.62f)
        lineTo(base.x - width * 0.62f, base.y - height * 0.3f)
        lineTo(base.x - width * 0.34f, base.y - height * 0.3f)
        lineTo(base.x - width * 0.8f, base.y)
        lineTo(base.x + width * 0.8f, base.y)
        lineTo(base.x + width * 0.34f, base.y - height * 0.3f)
        lineTo(base.x + width * 0.62f, base.y - height * 0.3f)
        lineTo(base.x + width * 0.25f, base.y - height * 0.62f)
        lineTo(base.x + width * 0.42f, base.y - height * 0.62f)
        close()
    }
    drawPath(path, color)
}

@Composable
private fun ProfileHeroCard(
    imageUri: String?,
    crop: ProfileCrop,
    adjusting: Boolean,
    name: String,
    email: String,
    role: String,
    editing: Boolean,
    onEdit: () -> Unit,
    onPhoto: () -> Unit
) {
    GlassPanel {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProfileImage(imageUri = imageUri, crop = crop, adjusting = adjusting, onPhoto = onPhoto)
            Text(name, color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Text(email, color = Color(0xFFC8D9CF), style = MaterialTheme.typography.bodyMedium)
            Text(role.uppercase(), color = Color(0xFFB9FFD1), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Button(
                onClick = onEdit,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (editing) Color(0xFF6E8E3A) else Color(0xFF14A05A)
                )
            ) {
                Icon(Icons.Outlined.Edit, contentDescription = null)
                Text(if (editing) "Close editor" else "Edit Profile", modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}

@Composable
private fun GlassPanel(content: @Composable ColumnScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(24.dp, RoundedCornerShape(30.dp), ambientColor = Color(0x6629FF8A), spotColor = Color(0x5529FF8A))
            .clip(RoundedCornerShape(30.dp))
            .background(Color(0xFF07130D).copy(alpha = 0.72f))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.32f), Color(0xFF29FF8A).copy(alpha = 0.16f))
                ),
                shape = RoundedCornerShape(30.dp)
            )
            .padding(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp), content = content)
    }
}

@Composable
private fun ProfileImage(
    imageUri: String?,
    crop: ProfileCrop,
    adjusting: Boolean,
    onPhoto: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "avatar")
    val glow by infinite.animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "avatarGlow"
    )
    Box(contentAlignment = Alignment.BottomEnd) {
        Box(
            modifier = Modifier
                .size(118.dp)
                .shadow((18 * glow).dp, CircleShape, ambientColor = Color(0xFF00E676), spotColor = Color(0xFF00E676))
                .clip(CircleShape)
                .background(Color(0xFF123B27))
                .border(2.dp, Color(0xFFB9FFD1).copy(alpha = 0.8f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (imageUri == null) {
                Icon(
                    Icons.Outlined.AccountCircle,
                    contentDescription = null,
                    modifier = Modifier.size(82.dp),
                    tint = Color(0xFFB9FFD1)
                )
            } else {
                AsyncImage(
                    model = imageUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            if (adjusting) {
                                scaleX = crop.zoom
                                scaleY = crop.zoom
                                translationX = crop.offsetX
                                translationY = crop.offsetY
                            }
                        }
                )
            }
        }
        IconButton(
            onClick = onPhoto,
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Color(0xFF14A05A))
                .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape)
        ) {
            Icon(Icons.Outlined.PhotoCamera, contentDescription = "Change photo", tint = Color.White)
        }
    }
}

@Composable
private fun SectionHeader(icon: ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, contentDescription = null, tint = Color(0xFFB9FFD1))
        Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val glow by animateColorAsState(
        targetValue = if (checked) Color(0xFFB9FFD1) else Color(0xFFFFC2B8),
        label = "settingGlow"
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = glow)
            Column {
                Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Color(0xFFC8D9CF), style = MaterialTheme.typography.bodySmall)
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun LanguageDropdown(language: UiLanguage, onLanguage: (UiLanguage) -> Unit) {
    val strings = LocalAppStrings.current
    var expanded by rememberSaveable { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Language, contentDescription = null, tint = Color(0xFFB9FFD1))
            Column {
                Text(strings.language, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text("English, Kannada, Hindi", color = Color(0xFFC8D9CF), style = MaterialTheme.typography.bodySmall)
            }
        }
        Box {
            OutlinedButton(onClick = { expanded = true }) {
                Text(strings.languageName(language))
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                UiLanguage.entries.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(strings.languageName(item)) },
                        onClick = {
                            onLanguage(item)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ForestTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardType: KeyboardType,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = Color(0xFFB9FFD1)) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            capitalization = if (keyboardType == KeyboardType.Text) KeyboardCapitalization.Sentences else KeyboardCapitalization.None
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedLabelColor = Color(0xFFB9FFD1),
            unfocusedLabelColor = Color(0xFFC8D9CF),
            cursorColor = Color(0xFFB9FFD1),
            focusedBorderColor = Color(0xFF7CFFB2),
            unfocusedBorderColor = Color.White.copy(alpha = 0.24f),
            focusedContainerColor = Color.Black.copy(alpha = 0.2f),
            unfocusedContainerColor = Color.Black.copy(alpha = 0.14f)
        ),
        shape = RoundedCornerShape(18.dp)
    )
}

@Composable
private fun CropSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column {
        Text(label, color = Color(0xFFE4FFEB), style = MaterialTheme.typography.labelLarge)
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}

@Composable
private fun RatingRow(rating: Int, onRating: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        (1..5).forEach { index ->
            IconButton(onClick = { onRating(index) }) {
                Icon(
                    imageVector = if (index <= rating) Icons.Filled.Star else Icons.Outlined.Star,
                    contentDescription = null,
                    tint = Color(0xFFD8C36A)
                )
            }
        }
    }
}
