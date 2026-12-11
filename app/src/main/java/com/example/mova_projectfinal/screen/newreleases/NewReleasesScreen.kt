package com.example.mova_projectfinal.screen.newreleases

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mova_projectfinal.core.util.DateUtils
import com.example.mova_projectfinal.screen.components.CategoryChip
import com.example.mova_projectfinal.screen.components.ErrorMessage
import com.example.mova_projectfinal.screen.components.MovieListItem
import com.example.mova_projectfinal.ui.theme.MovaBackground
import com.example.mova_projectfinal.ui.theme.MovaRed
import com.example.mova_projectfinal.ui.theme.MovaTextSecondary

@Composable
fun NewReleasesScreen(
    onNavigateBack: () -> Unit,
    onNavigateToDetails: (Int) -> Unit,
    viewModel: NewReleasesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                NewReleasesContract.Effect.NavigateBack -> onNavigateBack()
                is NewReleasesContract.Effect.NavigateToDetails -> onNavigateToDetails(effect.movieId)
                is NewReleasesContract.Effect.ShowMessage ->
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
        // Üst panel
        Row(
            modifier = Modifier.padding(start = 8.dp, end = 16.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.onIntent(NewReleasesContract.Intent.BackClicked) }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Text(
                text = "New Releases",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Filtr çipləri
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(NewReleasesContract.Filter.entries, key = { it.name }) { filter ->
                CategoryChip(
                    text = filter.label,
                    selected = state.filter == filter,
                    onClick = {
                        viewModel.onIntent(NewReleasesContract.Intent.FilterSelected(filter))
                    }
                )
            }
        }

        val movies = state.visibleMovies

        when {
            state.isLoading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MovaRed)
            }

            state.error != null -> ErrorMessage(
                message = state.error.orEmpty(),
                onRetry = { viewModel.onIntent(NewReleasesContract.Intent.Retry) }
            )

            movies.isEmpty() -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No movies found", color = MovaTextSecondary, fontSize = 14.sp)
            }

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                items(movies, key = { it.id }) { movie ->
                    val isRecent = DateUtils.isRecent(movie.releaseDate)

                    MovieListItem(
                        title = movie.title,
                        subtitle = movie.genreIds
                            .mapNotNull { state.genreNames[it] }
                            .take(2)
                            .joinToString(", "),
                        dateText = DateUtils.format(movie.releaseDate),
                        badgeText = if (isRecent) "New Release" else "Now Playing",
                        badgeHighlighted = isRecent,
                        imageUrl = movie.backdropUrl ?: movie.posterUrl,
                        onClick = {
                            viewModel.onIntent(NewReleasesContract.Intent.MovieClicked(movie.id))
                        }
                    )
                }
            }
        }
    }
}