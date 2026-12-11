package com.example.mova_projectfinal.screen.explore

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mova_projectfinal.screen.components.CategoryChip
import com.example.mova_projectfinal.screen.components.ErrorMessage
import com.example.mova_projectfinal.screen.components.MovaTextField
import com.example.mova_projectfinal.screen.components.MovaTopBar
import com.example.mova_projectfinal.screen.components.MovieCard
import com.example.mova_projectfinal.ui.theme.MovaBackground
import com.example.mova_projectfinal.ui.theme.MovaRed
import com.example.mova_projectfinal.ui.theme.MovaSurface
import com.example.mova_projectfinal.ui.theme.MovaTextSecondary

@Composable
fun ExploreScreen(
    onNavigateToDetails: (Int) -> Unit,
    viewModel: ExploreViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ExploreContract.Effect.NavigateToDetails -> onNavigateToDetails(effect.movieId)
                is ExploreContract.Effect.ShowMessage ->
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
        MovaTopBar(
            title = "Explore",
            onNotificationsClick = {
                viewModel.onIntent(ExploreContract.Intent.NotificationsClicked)
            }
        )

        // Axtarış sahəsi + filtr düyməsi
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MovaTextField(
                value = state.query,
                onValueChange = { viewModel.onIntent(ExploreContract.Intent.QueryChanged(it)) },
                placeholder = "Search",
                leadingIcon = Icons.Default.Search,
                imeAction = ImeAction.Done,
                modifier = Modifier.weight(1f)
            )

            Box(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MovaSurface)
                    .clickable { viewModel.onIntent(ExploreContract.Intent.FilterClicked) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "Filter",
                    tint = MovaRed
                )
            }
        }

        // Janr çipləri
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                CategoryChip(
                    text = "All Categories",
                    selected = state.selectedGenreId == null,
                    onClick = { viewModel.onIntent(ExploreContract.Intent.GenreSelected(null)) }
                )
            }
            items(state.genres, key = { it.id }) { genre ->
                CategoryChip(
                    text = genre.name,
                    selected = state.selectedGenreId == genre.id,
                    onClick = {
                        viewModel.onIntent(ExploreContract.Intent.GenreSelected(genre.id))
                    }
                )
            }
        }

        // Nəticələr
        when {
            state.error != null -> ErrorMessage(
                message = state.error.orEmpty(),
                onRetry = { viewModel.onIntent(ExploreContract.Intent.Retry) }
            )

            // Siyahı artıq varsa, yazarkən spinner göstərmirik (yanıb-sönmə olmasın)
            state.isLoading && state.movies.isEmpty() -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MovaRed)
            }

            state.movies.isEmpty() -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No movies found", color = MovaTextSecondary, fontSize = 14.sp)
            }

            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(state.movies, key = { it.id }) { movie ->
                    MovieCard(
                        movie = movie,
                        onClick = {
                            viewModel.onIntent(ExploreContract.Intent.MovieClicked(movie.id))
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}