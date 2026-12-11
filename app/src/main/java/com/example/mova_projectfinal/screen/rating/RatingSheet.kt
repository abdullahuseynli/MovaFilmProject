package com.example.mova_projectfinal.screen.rating

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mova_projectfinal.ui.theme.MovaRed
import com.example.mova_projectfinal.ui.theme.MovaSurface
import com.example.mova_projectfinal.ui.theme.MovaTextSecondary
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

private val TrackColor = Color(0xFF35383F)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RatingSheet(
    state: RatingContract.State,
    onIntent: (RatingContract.Intent) -> Unit
) {
    if (!state.isSheetVisible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = { onIntent(RatingContract.Intent.Dismissed) },
        sheetState = sheetState,
        containerColor = MovaSurface,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Give Rating",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = TrackColor)
            Spacer(Modifier.height(16.dp))

            SummaryBlock(state)

            Spacer(Modifier.height(8.dp))
            Text(
                text = "Ratings from Mova users",
                color = MovaTextSecondary,
                fontSize = 11.sp
            )

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = TrackColor)
            Spacer(Modifier.height(20.dp))

            StarPicker(
                selected = state.selectedStars,
                onSelect = { onIntent(RatingContract.Intent.StarSelected(it)) }
            )

            Spacer(Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            onIntent(RatingContract.Intent.Dismissed)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = TrackColor)
                ) {
                    Text("Cancel", color = Color.White, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { onIntent(RatingContract.Intent.SubmitClicked) },
                    enabled = state.canSubmit,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MovaRed,
                        disabledContainerColor = MovaRed.copy(alpha = 0.4f)
                    )
                ) {
                    if (state.isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = if (state.summary.myRating != null) "Update" else "Submit",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryBlock(state: RatingContract.State) {
    val summary = state.summary

    if (state.error != null) {
        Text(
            text = state.error,
            color = MovaTextSecondary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        return
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(0.45f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = if (summary.totalCount == 0) "–"
                    else String.format(Locale.US, "%.1f", summary.scoreOutOfTen),
                    color = Color.White,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "/10",
                    color = MovaTextSecondary,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(start = 2.dp, bottom = 8.dp)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                val filled = summary.average.roundToInt()
                (1..5).forEach { index ->
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = if (index <= filled) MovaRed else TrackColor,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = when (summary.totalCount) {
                    0 -> "No ratings yet"
                    1 -> "(1 user)"
                    else -> "(${summary.totalCount} users)"
                },
                color = MovaTextSecondary,
                fontSize = 11.sp
            )
        }
        Column(
            modifier = Modifier.weight(0.55f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            (5 downTo 1).forEach { star ->
                val count = summary.distribution[star] ?: 0
                val fraction = if (summary.totalCount == 0) 0f
                else count.toFloat() / summary.totalCount

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = star.toString(),
                        color = MovaTextSecondary,
                        fontSize = 11.sp,
                        modifier = Modifier.width(12.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(TrackColor)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fraction)
                                .background(MovaRed)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StarPicker(
    selected: Int,
    onSelect: (Int) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        (1..5).forEach { index ->
            Icon(
                imageVector = if (index <= selected) Icons.Default.Star else Icons.Default.StarBorder,
                contentDescription = "$index star",
                tint = MovaRed,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable { onSelect(index) }
            )
        }
    }
}