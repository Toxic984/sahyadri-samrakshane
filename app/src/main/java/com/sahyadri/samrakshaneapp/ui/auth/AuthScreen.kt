package com.sahyadri.samrakshaneapp.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sahyadri.samrakshaneapp.R
import com.sahyadri.samrakshaneapp.core.i18n.LocalAppStrings
import com.sahyadri.samrakshaneapp.core.model.UserRole

@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    onAuthenticated: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(state.authenticated) {
        if (state.authenticated) onAuthenticated()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CinematicForestBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 22.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppMark()
            Spacer(Modifier.height(22.dp))
            LoginGlassCard(
                state = state,
                onRole = viewModel::selectRole,
                onEmail = viewModel::updateEmail,
                onPassword = viewModel::updatePassword,
                onLogin = viewModel::login,
                onRegister = viewModel::register,
                onForgot = viewModel::forgotPassword,
                onGoogleSignIn = { viewModel.signInWithGoogle(context) }
            )
        }
    }
}

@Composable
private fun CinematicForestBackground() {
    val infinite = rememberInfiniteTransition(label = "forest")
    val shimmer by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5800), RepeatMode.Reverse),
        label = "shimmer"
    )
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(12000), RepeatMode.Restart),
        label = "drift"
    )

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF020806))
    ) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF020806),
                    Color(0xFF062116),
                    Color(0xFF0A1510),
                    Color(0xFF010303)
                )
            )
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x8835FF9E), Color.Transparent),
                center = Offset(size.width * 0.58f, size.height * (0.22f + shimmer * 0.03f)),
                radius = size.width * 0.8f
            ),
            radius = size.width * 0.8f,
            center = Offset(size.width * 0.58f, size.height * (0.22f + shimmer * 0.03f))
        )

        repeat(9) { index ->
            val x = size.width * (index / 8f)
            val treeHeight = size.height * (0.42f + (index % 3) * 0.06f)
            drawPineTree(
                base = Offset(x, size.height),
                height = treeHeight,
                color = Color(0xFF03100B).copy(alpha = 0.95f)
            )
        }

        repeat(7) { index ->
            val x = size.width * ((index + 0.35f) / 7f)
            val treeHeight = size.height * (0.32f + (index % 2) * 0.05f)
            drawPineTree(
                base = Offset(x, size.height * 0.98f),
                height = treeHeight,
                color = Color(0xFF08251A).copy(alpha = 0.82f)
            )
        }

        repeat(5) { index ->
            drawOval(
                color = Color.White.copy(alpha = 0.045f),
                topLeft = Offset(
                    x = -size.width * 0.16f + index * size.width * 0.24f + drift * 36f,
                    y = size.height * (0.18f + index * 0.12f)
                ),
                size = Size(size.width * 0.72f, size.height * 0.08f)
            )
        }

        repeat(32) { index ->
            val seed = index * 37
            val x = ((seed % 100) / 100f) * size.width
            val baseY = ((seed * 13 % 100) / 100f) * size.height
            val pulse = ((shimmer + index * 0.071f) % 1f)
            drawCircle(
                color = Color(0xFFB9FFD1).copy(alpha = 0.18f + pulse * 0.55f),
                radius = 1.6f + (index % 4),
                center = Offset(
                    x = x + kotlin.math.sin((drift + index) * 6.28f) * 18f,
                    y = baseY + kotlin.math.cos((drift + index) * 6.28f) * 12f
                )
            )
        }

        repeat(9) { index ->
            val progress = (drift + index * 0.14f) % 1f
            drawOval(
                color = Color(0xFF7BCB7B).copy(alpha = 0.18f),
                topLeft = Offset(
                    x = size.width * progress,
                    y = size.height * (0.08f + (index % 6) * 0.13f)
                ),
                size = Size(13f, 7f)
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPineTree(
    base: Offset,
    height: Float,
    color: Color
) {
    val width = height * 0.36f
    val path = Path().apply {
        moveTo(base.x, base.y - height)
        lineTo(base.x - width * 0.45f, base.y - height * 0.62f)
        lineTo(base.x - width * 0.28f, base.y - height * 0.62f)
        lineTo(base.x - width * 0.62f, base.y - height * 0.33f)
        lineTo(base.x - width * 0.34f, base.y - height * 0.33f)
        lineTo(base.x - width * 0.82f, base.y)
        lineTo(base.x + width * 0.82f, base.y)
        lineTo(base.x + width * 0.34f, base.y - height * 0.33f)
        lineTo(base.x + width * 0.62f, base.y - height * 0.33f)
        lineTo(base.x + width * 0.28f, base.y - height * 0.62f)
        lineTo(base.x + width * 0.45f, base.y - height * 0.62f)
        close()
    }
    drawPath(path, color)
}

@Composable
private fun AppMark() {
    val strings = LocalAppStrings.current
    val infinite = rememberInfiniteTransition(label = "mark")
    val glow by infinite.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "markGlow"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(74.dp)
                .shadow(
                    elevation = (18 * glow).dp,
                    shape = CircleShape,
                    ambientColor = Color(0xFF00E676),
                    spotColor = Color(0xFF00E676)
                )
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Color(0xFFB7FFD0), Color(0xFF2E7D32), Color(0xFF06140E))
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.42f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.VerifiedUser,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = strings.appName,
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Forest Sentinel Access",
            color = Color(0xFFCBECD4),
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun LoginGlassCard(
    state: AuthUiState,
    onRole: (UserRole) -> Unit,
    onEmail: (String) -> Unit,
    onPassword: (String) -> Unit,
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onForgot: () -> Unit,
    onGoogleSignIn: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(28.dp, RoundedCornerShape(32.dp), ambientColor = Color(0x6629FF8A))
            .clip(RoundedCornerShape(32.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .blur(0.15.dp)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.48f), Color(0xFF29FF8A).copy(alpha = 0.22f))
                ),
                shape = RoundedCornerShape(32.dp)
            )
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(15.dp)) {
            Text(
                text = "Login Portal",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Select your access role to continue",
                color = Color(0xFFC8D9CF),
                style = MaterialTheme.typography.bodyMedium
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                RoleOption(
                    title = "Citizen",
                    subtitle = "Report alerts",
                    icon = Icons.Outlined.Person,
                    selected = state.role == UserRole.CITIZEN,
                    modifier = Modifier.weight(1f)
                ) { onRole(UserRole.CITIZEN) }
                RoleOption(
                    title = "Officer",
                    subtitle = "Verify response",
                    icon = Icons.Outlined.VerifiedUser,
                    selected = state.role == UserRole.OFFICER,
                    modifier = Modifier.weight(1f)
                ) { onRole(UserRole.OFFICER) }
            }

            ForestTextField(
                value = state.email,
                onValueChange = onEmail,
                label = "Email",
                icon = Icons.Outlined.Email,
                keyboardType = KeyboardType.Email
            )
            ForestTextField(
                value = state.password,
                onValueChange = onPassword,
                label = "Password",
                icon = Icons.Outlined.Lock,
                keyboardType = KeyboardType.Password,
                isPassword = true
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onForgot, enabled = !state.loading && !state.googleLoading) {
                    Text("Forgot Password?", color = Color(0xFFB9FFD1))
                }
            }

            Button(
                onClick = onLogin,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .shadow(18.dp, RoundedCornerShape(18.dp), ambientColor = Color(0xFF00E676)),
                shape = RoundedCornerShape(18.dp),
                enabled = !state.loading && !state.googleLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF14A05A),
                    contentColor = Color.White
                )
            ) {
                if (state.loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Text("Login", fontWeight = FontWeight.Bold)
                }
            }

            AuthDivider()

            GoogleSignInButton(
                loading = state.googleLoading,
                enabled = !state.loading && !state.googleLoading,
                onClick = onGoogleSignIn
            )

            TextButton(
                onClick = onRegister,
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.loading && !state.googleLoading
            ) {
                Text("Create Account / Register", color = Color(0xFFE4FFEB))
            }

            AuthStatusMessage(message = state.message, isError = false)
            AuthStatusMessage(message = state.error, isError = true)
        }
    }
}

@Composable
private fun AuthDivider() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(Color.White.copy(alpha = 0.14f))
        )
        Text(
            text = "or",
            color = Color(0xFFC8D9CF),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(Color.White.copy(alpha = 0.14f))
        )
    }
}

@Composable
private fun GoogleSignInButton(
    loading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val hovered by interactionSource.collectIsHoveredAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.97f
            hovered -> 1.015f
            else -> 1f
        },
        label = "googleScale"
    )
    val glow by animateFloatAsState(
        targetValue = when {
            pressed -> 8f
            hovered -> 24f
            else -> 14f
        },
        label = "googleGlow"
    )

    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = glow.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = Color(0xFFB9FFD1),
                spotColor = Color(0xFF29FF8A)
            )
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.72f), Color(0xFF7CFFB2).copy(alpha = 0.34f))
                ),
                RoundedCornerShape(18.dp)
            ),
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White.copy(alpha = 0.94f),
            contentColor = Color(0xFF12301F),
            disabledContainerColor = Color.White.copy(alpha = 0.34f),
            disabledContentColor = Color(0xFF12301F).copy(alpha = 0.52f)
        )
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.dp,
                color = Color(0xFF14A05A)
            )
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_google_g),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Text("Continue with Google", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AuthStatusMessage(message: String?, isError: Boolean) {
    AnimatedVisibility(visible = message != null) {
        val accent = if (isError) Color(0xFFFFC2B8) else Color(0xFFB9FFD1)
        val background = if (isError) Color(0xFF33140F) else Color(0xFF0A2618)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(background.copy(alpha = 0.72f))
                .border(1.dp, accent.copy(alpha = 0.36f), RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = message.orEmpty(),
                color = accent,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun RoleOption(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) Color(0xFF7CFFB2) else Color.White.copy(alpha = 0.18f),
        label = "roleBorder"
    )
    val background = if (selected) {
        Brush.linearGradient(listOf(Color(0x6635FF9E), Color(0x332E7D32)))
    } else {
        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.03f)))
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(background)
            .border(1.dp, borderColor, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) Color(0xFFB9FFD1) else Color(0xFFC8D9CF),
            modifier = Modifier.size(28.dp)
        )
        Text(title, color = Color.White, fontWeight = FontWeight.Bold)
        Text(
            subtitle,
            color = Color(0xFFC8D9CF),
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ForestTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardType: KeyboardType,
    isPassword: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        leadingIcon = {
            Icon(icon, contentDescription = null, tint = Color(0xFFB9FFD1))
        },
        singleLine = true,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedLabelColor = Color(0xFFB9FFD1),
            unfocusedLabelColor = Color(0xFFC8D9CF),
            cursorColor = Color(0xFFB9FFD1),
            focusedBorderColor = Color(0xFF7CFFB2),
            unfocusedBorderColor = Color.White.copy(alpha = 0.24f),
            focusedContainerColor = Color.Black.copy(alpha = 0.22f),
            unfocusedContainerColor = Color.Black.copy(alpha = 0.16f)
        ),
        shape = RoundedCornerShape(18.dp)
    )
}
