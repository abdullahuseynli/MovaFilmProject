package com.example.mova_projectfinal.screen.subscription

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mova_projectfinal.domain.model.PremiumPlan
import com.example.mova_projectfinal.screen.components.MovaTopBar
import com.example.mova_projectfinal.screen.components.PrimaryButton
import com.example.mova_projectfinal.ui.theme.MovaBackground
import com.example.mova_projectfinal.ui.theme.MovaRed
import com.example.mova_projectfinal.ui.theme.MovaSurface
import com.example.mova_projectfinal.ui.theme.MovaTextSecondary
import java.util.Locale

private val DividerColor = Color(0xFF35383F)

@Composable
fun SubscriptionScreen(
    onNavigateBack: () -> Unit,
    viewModel: SubscriptionViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                SubscriptionContract.Effect.NavigateBack -> onNavigateBack()
                is SubscriptionContract.Effect.ShowMessage ->
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MovaBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        IconButton(
            onClick = { viewModel.onIntent(SubscriptionContract.Intent.BackClicked) },
            modifier = Modifier.padding(start = 8.dp, top = 8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Subscribe to Premium",
                color = MovaRed,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Enjoy watching Full-HD movies, without restrictions and without ads",
                color = MovaTextSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))

            state.plans.forEach { plan ->
                PlanCard(
                    plan = plan,
                    selected = state.selected == plan.type,
                    isActive = state.activePlan == plan.type,
                    savingsPercent = state.savingsPercent(plan),
                    onClick = {
                        viewModel.onIntent(SubscriptionContract.Intent.PlanSelected(plan.type))
                    }
                )
                Spacer(Modifier.height(16.dp))
            }

            if (state.activePlan != null) {
                TextButton(
                    onClick = {
                        viewModel.onIntent(SubscriptionContract.Intent.CancelSubscriptionClicked)
                    }
                ) {
                    Text("Cancel subscription", color = MovaTextSecondary, fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(8.dp))
        }

        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PrimaryButton(
                text = state.buttonText,
                isLoading = state.isProcessing,
                enabled = state.canContinue,
                onClick = { viewModel.onIntent(SubscriptionContract.Intent.ContinueClicked) }
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Demo only: no real payment is made",
                color = MovaTextSecondary,
                fontSize = 11.sp
            )
        }
    }

    if (state.showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.onIntent(SubscriptionContract.Intent.SuccessDismissed) },
            containerColor = MovaSurface,
            title = {
                Text("You're Premium!", color = Color.White, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "Your ${state.selected.label} plan is active.\n\n" +
                            "This is a demo: no real payment was made.",
                    color = MovaTextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.onIntent(SubscriptionContract.Intent.SuccessDismissed) }
                ) {
                    Text("OK", color = MovaRed, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (state.showCancelDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.onIntent(SubscriptionContract.Intent.CancelDismissed) },
            containerColor = MovaSurface,
            title = {
                Text("Cancel Subscription", color = Color.White, fontWeight = FontWeight.Bold)
            },
            text = {
                Text("Are you sure you want to cancel your Premium plan?", color = MovaTextSecondary)
            },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.onIntent(SubscriptionContract.Intent.CancelConfirmed) }
                ) {
                    Text("Cancel plan", color = MovaRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.onIntent(SubscriptionContract.Intent.CancelDismissed) }
                ) {
                    Text("Keep plan", color = Color.White)
                }
            }
        )
    }
}

@Composable
private fun PlanCard(
    plan: PremiumPlan,
    selected: Boolean,
    isActive: Boolean,
    savingsPercent: Int?,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) Color(0xFF2A1519) else MovaSurface)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MovaRed else DividerColor,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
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

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = formatPrice(plan.priceCents),
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = " /${plan.periodLabel}",
                    color = MovaTextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = DividerColor)
            Spacer(Modifier.height(12.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                plan.features.forEach { feature ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = MovaRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(text = feature, color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }

        if (savingsPercent != null) {
            Text(
                text = "Save $savingsPercent%",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .background(MovaRed, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }

        if (isActive) {
            Text(
                text = "Current",
                color = MovaRed,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .border(1.dp, MovaRed, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}

private fun formatPrice(cents: Int): String =
    String.format(Locale.US, "\$%.2f", cents / 100.0)