package com.example.mova_projectfinal.screen.moviedetails

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.mova_projectfinal.core.util.DateUtils
import com.example.mova_projectfinal.domain.model.MovieDetails
import com.example.mova_projectfinal.domain.model.Person
import com.example.mova_projectfinal.screen.comments.CommentInputBar
import com.example.mova_projectfinal.screen.comments.CommentsContract
import com.example.mova_projectfinal.screen.comments.CommentsViewModel
import com.example.mova_projectfinal.screen.comments.commentsSection
import com.example.mova_projectfinal.screen.components.CategoryChip
import com.example.mova_projectfinal.screen.components.ErrorMessage
import com.example.mova_projectfinal.screen.components.MovieCard
import com.example.mova_projectfinal.screen.components.MovieListItem
import com.example.mova_projectfinal.screen.rating.RatingContract
import com.example.mova_projectfinal.screen.rating.RatingSheet
import com.example.mova_projectfinal.screen.rating.RatingViewModel
import com.example.mova_projectfinal.ui.theme.MovaBackground
import com.example.mova_projectfinal.ui.theme.MovaRed
import com.example.mova_projectfinal.ui.theme.MovaSurface
import com.example.mova_projectfinal.ui.theme.MovaTextSecondary
import java.util.Locale

@Composable
fun MovieDetailsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToMovie: (Int) -> Unit,
    viewModel: MovieDetailsViewModel = hiltViewModel(),
    commentsViewModel: CommentsViewModel = hiltViewModel(),
    ratingViewModel: RatingViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val commentsState by commentsViewModel.state.collectAsStateWithLifecycle()
    val ratingState by ratingViewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                MovieDetailsContract.Effect.NavigateBack -> onNavigateBack()
                is MovieDetailsContract.Effect.NavigateToMovie -> onNavigateToMovie(effect.movieId)
                is MovieDetailsContract.Effect.OpenUrl -> openUrl(context, effect.url)
                is MovieDetailsContract.Effect.Share -> shareText(context, effect.text)
                is MovieDetailsContract.Effect.ShowMessage ->
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(Unit) {
        commentsViewModel.effect.collect { effect ->
            when (effect) {
                is CommentsContract.Effect.ShowMessage ->
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(Unit) {
        ratingViewModel.effect.collect { effect ->
            when (effect) {
                is RatingContract.Effect.ShowMessage ->
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val details = state.details

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MovaBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {

        Row(
            modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.onIntent(MovieDetailsContract.Intent.BackClicked) }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Text(
                text = "Movie Details",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { viewModel.onIntent(MovieDetailsContract.Intent.ShareClicked) }) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share",
                    tint = Color.White
                )
            }
        }

        when {
            state.isLoading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MovaRed)
            }

            details == null -> ErrorMessage(
                message = state.error ?: "Something went wrong. Please try again",
                onRetry = { viewModel.onIntent(MovieDetailsContract.Intent.Retry) }
            )

            else -> {
                DetailsContent(
                    details = details,
                    state = state,
                    commentsState = commentsState,
                    ratingState = ratingState,
                    onIntent = viewModel::onIntent,
                    onCommentsIntent = commentsViewModel::onIntent,
                    onRatingIntent = ratingViewModel::onIntent,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
                if (state.selectedTab == MovieDetailsContract.DetailsTab.COMMENTS) {
                    CommentInputBar(
                        state = commentsState,
                        onIntent = commentsViewModel::onIntent
                    )
                }
            }
        }
    }
    RatingSheet(
        state = ratingState,
        onIntent = ratingViewModel::onIntent
    )
}

@Composable
private fun DetailsContent(
    details: MovieDetails,
    state: MovieDetailsContract.State,
    commentsState: CommentsContract.State,
    ratingState: RatingContract.State,
    onIntent: (MovieDetailsContract.Intent) -> Unit,
    onCommentsIntent: (CommentsContract.Intent) -> Unit,
    onRatingIntent: (RatingContract.Intent) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            AsyncImage(
                model = details.backdropUrl,
                contentDescription = details.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(MovaSurface),
                contentScale = ContentScale.Crop
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = details.title,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { onIntent(MovieDetailsContract.Intent.BookmarkClicked) }) {
                    Icon(
                        imageVector = if (state.isInMyList) Icons.Default.Bookmark
                        else Icons.Default.BookmarkBorder,
                        contentDescription = if (state.isInMyList) "Remove from My List"
                        else "Add to My List",
                        tint = if (state.isInMyList) MovaRed else Color.White
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = MovaRed,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = String.format(Locale.US, "%.1f", details.rating),
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                if (details.year.isNotEmpty()) {
                    Text(text = "• ${details.year}", color = MovaTextSecondary, fontSize = 12.sp)
                }
                details.runtimeMinutes?.let { MetaChip(formatRuntime(it)) }
                if (details.country.isNotEmpty()) MetaChip(details.country)

                RateChip(
                    text = ratingState.summary.myRating?.let { "You rated $it/5" } ?: "Rate",
                    onClick = { onRatingIntent(RatingContract.Intent.OpenSheet) }
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { onIntent(MovieDetailsContract.Intent.PlayClicked) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MovaRed)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Play", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { onIntent(MovieDetailsContract.Intent.DownloadClicked) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF35383F))
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Download", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }


        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                if (details.genres.isNotEmpty()) {
                    Text(
                        text = "Genre: ${details.genres.joinToString(", ") { it.name }}",
                        color = MovaTextSecondary,
                        fontSize = 12.sp
                    )
                }
                if (details.overview.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = details.overview,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp,
                        maxLines = if (state.isOverviewExpanded) Int.MAX_VALUE else 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (details.overview.length > 140) {
                        Text(
                            text = if (state.isOverviewExpanded) "View Less" else "View More",
                            color = MovaRed,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .clickable { onIntent(MovieDetailsContract.Intent.ToggleOverview) }
                        )
                    }
                }
            }
        }

        val people = listOfNotNull(details.director) + details.cast
        if (people.isNotEmpty()) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    items(people, key = { "${it.role}-${it.id}" }) { person ->
                        PersonItem(person)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }

        // Tab-lar
        item {
            DetailsTabs(
                selected = state.selectedTab,
                onSelected = { onIntent(MovieDetailsContract.Intent.TabSelected(it)) }
            )
        }

        when (state.selectedTab) {
            MovieDetailsContract.DetailsTab.TRAILERS -> {
                if (details.trailers.isEmpty()) {
                    item { EmptyText("No trailers available") }
                } else {
                    items(details.trailers, key = { "trailer-${it.key}" }) { trailer ->
                        MovieListItem(
                            title = trailer.name,
                            subtitle = "",
                            dateText = DateUtils.format(trailer.date),
                            badgeText = trailer.type,
                            badgeHighlighted = trailer.type == "Trailer",
                            imageUrl = trailer.thumbnailUrl,
                            onClick = {
                                onIntent(MovieDetailsContract.Intent.TrailerClicked(trailer.watchUrl))
                            },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            MovieDetailsContract.DetailsTab.MORE_LIKE_THIS -> {
                val similar = state.visibleSimilar

                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            CategoryChip(
                                text = "All",
                                selected = state.similarGenreId == null,
                                onClick = {
                                    onIntent(MovieDetailsContract.Intent.SimilarGenreSelected(null))
                                }
                            )
                        }
                        items(state.similarChips, key = { it.id }) { genre ->
                            CategoryChip(
                                text = genre.name,
                                selected = state.similarGenreId == genre.id,
                                onClick = {
                                    onIntent(
                                        MovieDetailsContract.Intent.SimilarGenreSelected(genre.id)
                                    )
                                }
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "${similar.size} Films • Sorted by Rating",
                        color = MovaTextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }

                if (similar.isEmpty()) {
                    item { EmptyText("No similar movies found") }
                } else {
                    items(similar.chunked(2), key = { "similar-${it.first().id}" }) { rowMovies ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            rowMovies.forEach { movie ->
                                MovieCard(
                                    movie = movie,
                                    onClick = {
                                        onIntent(
                                            MovieDetailsContract.Intent.SimilarMovieClicked(movie.id)
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowMovies.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            MovieDetailsContract.DetailsTab.COMMENTS -> commentsSection(
                state = commentsState,
                onIntent = onCommentsIntent
            )
        }
    }
}

@Composable
private fun DetailsTabs(
    selected: MovieDetailsContract.DetailsTab,
    onSelected: (MovieDetailsContract.DetailsTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        MovieDetailsContract.DetailsTab.entries.forEach { tab ->
            val isSelected = tab == selected
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelected(tab) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = tab.label,
                    color = if (isSelected) MovaRed else MovaTextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(if (isSelected) MovaRed else Color(0xFF35383F))
                )
            }
        }
    }
}

@Composable
private fun PersonItem(person: Person) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MovaSurface),
            contentAlignment = Alignment.Center
        ) {
            if (person.photoUrl != null) {
                AsyncImage(
                    model = person.photoUrl,
                    contentDescription = person.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MovaTextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = person.name,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(text = person.role, color = MovaTextSecondary, fontSize = 11.sp)
        }
    }
}

@Composable
private fun MetaChip(text: String) {
    val shape = RoundedCornerShape(6.dp)
    Text(
        text = text,
        color = Color.White,
        fontSize = 11.sp,
        modifier = Modifier
            .background(MovaSurface, shape)
            .border(1.dp, Color(0xFF35383F), shape)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@Composable
private fun RateChip(
    text: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    Text(
        text = text,
        color = MovaRed,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(shape)
            .border(1.dp, MovaRed, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@Composable
private fun EmptyText(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = MovaTextSecondary, fontSize = 14.sp)
    }
}

private fun formatRuntime(minutes: Int): String {
    val hours = minutes / 60
    val mins = minutes % 60
    return if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
}

private fun openUrl(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No app found to open the link", Toast.LENGTH_SHORT).show()
    }
}

private fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, null))
}