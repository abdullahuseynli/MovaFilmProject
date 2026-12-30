package com.example.mova_projectfinal.screen.profile

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mova_projectfinal.R
import com.example.mova_projectfinal.domain.model.PlanType
import com.example.mova_projectfinal.screen.components.InitialsAvatar
import com.example.mova_projectfinal.ui.theme.MovaBackground
import com.example.mova_projectfinal.ui.theme.MovaRed
import com.example.mova_projectfinal.ui.theme.MovaSurface
import com.example.mova_projectfinal.ui.theme.MovaTextSecondary

private data class MenuRow(
    val item: ProfileContract.MenuItem,
    val icon: ImageVector,
    val label: String,
    val trailing: String? = null
)

private val topRows = listOf(
    MenuRow(ProfileContract.MenuItem.EDIT_PROFILE, Icons.Outlined.Person, "Edit Profile"),
    MenuRow(ProfileContract.MenuItem.NOTIFICATION, Icons.Outlined.Notifications, "Notification"),
    MenuRow(ProfileContract.MenuItem.DOWNLOAD, Icons.Outlined.Download, "Download"),
    MenuRow(ProfileContract.MenuItem.SECURITY, Icons.Outlined.Shield, "Security"),
    MenuRow(ProfileContract.MenuItem.LANGUAGE, Icons.Outlined.Language, "Language", "English (US)")
)

private val bottomRows = listOf(
    MenuRow(ProfileContract.MenuItem.HELP_CENTER, Icons.Outlined.Info, "Help Center"),
    MenuRow(ProfileContract.MenuItem.PRIVACY_POLICY, Icons.Outlined.PrivacyTip, "Privacy Policy")
)

@Composable
fun ProfileScreen(
    onNavigateToEditProfile: () -> Unit,
    onNavigateToDownloadSettings: () -> Unit,
    onNavigateToSubscription: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                ProfileContract.Effect.NavigateToEditProfile -> onNavigateToEditProfile()
                ProfileContract.Effect.NavigateToDownloadSettings -> onNavigateToDownloadSettings()
                ProfileContract.Effect.NavigateToSubscription -> onNavigateToSubscription()
                ProfileContract.Effect.LoggedOut -> onLoggedOut()
                is ProfileContract.Effect.ShowMessage ->
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MovaBackground)
            .statusBarsPadding()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.mova_logo),
                contentDescription = null,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = "Profile",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))

            Box(modifier = Modifier.size(96.dp)) {
                InitialsAvatar(
                    name = state.displayName,
                    modifier = Modifier.fillMaxSize(),
                    fontSize = 40.sp
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(MovaRed)
                        .clickable {
                            viewModel.onIntent(
                                ProfileContract.Intent.MenuClicked(ProfileContract.MenuItem.EDIT_PROFILE)
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit profile",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = state.displayName,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            if (state.email.isNotEmpty()) {
                Text(
                    text = state.email,
                    color = MovaTextSecondary,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(20.dp))
            PremiumBanner(
                activePlan = state.activePlan,
                onClick = { viewModel.onIntent(ProfileContract.Intent.JoinPremiumClicked) }
            )

            Spacer(Modifier.height(12.dp))

            topRows.forEach { row ->
                MenuRowItem(
                    icon = row.icon,
                    label = row.label,
                    trailing = row.trailing,
                    onClick = { viewModel.onIntent(ProfileContract.Intent.MenuClicked(row.item)) }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.DarkMode,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(16.dp))
                Text(
                    text = "Dark Mode",
                    color = Color.White,
                    fontSize = 15.sp,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = true,
                    onCheckedChange = { viewModel.onIntent(ProfileContract.Intent.DarkModeToggled) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = MovaRed
                    )
                )
            }

            bottomRows.forEach { row ->
                MenuRowItem(
                    icon = row.icon,
                    label = row.label,
                    trailing = row.trailing,
                    onClick = { viewModel.onIntent(ProfileContract.Intent.MenuClicked(row.item)) }
                )
            }

            // Logout
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { viewModel.onIntent(ProfileContract.Intent.LogoutClicked) }
                    .padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = null,
                    tint = MovaRed,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(16.dp))
                Text(
                    text = "Logout",
                    color = MovaRed,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (state.showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.onIntent(ProfileContract.Intent.LogoutDismissed) },
            containerColor = MovaSurface,
            title = {
                Text("Logout", color = Color.White, fontWeight = FontWeight.Bold)
            },
            text = {
                Text("Are you sure you want to log out?", color = MovaTextSecondary)
            },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.onIntent(ProfileContract.Intent.LogoutConfirmed) }
                ) {
                    Text("Logout", color = MovaRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.onIntent(ProfileContract.Intent.LogoutDismissed) }
                ) {
                    Text("Cancel", color = Color.White)
                }
            }
        )
    }
}

@Composable
private fun PremiumBanner(
    activePlan: PlanType?,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.horizontalGradient(listOf(Color(0xFF3A1218), MovaSurface))
            )
            .border(1.dp, MovaRed, shape)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(MovaRed.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.WorkspacePremium,
                contentDescription = null,
                tint = MovaRed,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (activePlan == null) "Join Premium!" else "Premium Member",
                color = MovaRed,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (activePlan == null) {
                    "Enjoy watching Full-HD movies, without restrictions and without ads"
                } else {
                    "You're on the ${activePlan.label} plan. Tap to manage"
                },
                color = MovaTextSecondary,
                fontSize = 12.sp
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MovaTextSecondary
        )
    }
}
@Composable
private fun MenuRowItem(
    icon: ImageVector,
    label: String,
    trailing: String?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(16.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 15.sp,
            modifier = Modifier.weight(1f)
        )
        if (trailing != null) {
            Text(text = trailing, color = MovaTextSecondary, fontSize = 12.sp)
            Spacer(Modifier.width(4.dp))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MovaTextSecondary
        )
    }
}