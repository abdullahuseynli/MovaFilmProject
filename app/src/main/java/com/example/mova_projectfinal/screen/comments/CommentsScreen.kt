package com.example.mova_projectfinal.screen.comments

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mova_projectfinal.core.util.DateUtils
import com.example.mova_projectfinal.domain.model.Comment
import com.example.mova_projectfinal.ui.theme.MovaBackground
import com.example.mova_projectfinal.ui.theme.MovaRed
import com.example.mova_projectfinal.ui.theme.MovaSurface
import com.example.mova_projectfinal.ui.theme.MovaTextSecondary

private val avatarColors = listOf(
    Color(0xFF6C5CE7),
    Color(0xFF00A8A8),
    Color(0xFFE17055),
    Color(0xFF0984E3),
    Color(0xFFB33771)
)
fun LazyListScope.commentsSection(
    state: CommentsContract.State,
    onIntent: (CommentsContract.Intent) -> Unit
) {
    when {
        state.isLoading -> item(key = "comments-loading") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MovaRed)
            }
        }

        state.error != null -> item(key = "comments-error") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = state.error.orEmpty(),
                    color = MovaTextSecondary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Retry",
                    color = MovaRed,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .clickable { onIntent(CommentsContract.Intent.Retry) }
                )
            }
        }

        state.comments.isEmpty() -> item(key = "comments-empty") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No comments yet. Be the first to write one!",
                    color = MovaTextSecondary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        else -> {
            item(key = "comments-header") {
                CommentsHeader(
                    count = state.comments.size,
                    sort = state.sort,
                    onToggleSort = { onIntent(CommentsContract.Intent.SortToggled) }
                )
            }
            items(state.sortedComments, key = { "comment-${it.id}" }) { comment ->
                CommentItem(
                    comment = comment,
                    isMine = comment.userId == state.myUserId,
                    onLike = { onIntent(CommentsContract.Intent.LikeClicked(comment)) },
                    onDelete = { onIntent(CommentsContract.Intent.DeleteClicked(comment.id)) }
                )
            }
        }
    }
}

@Composable
private fun CommentsHeader(
    count: Int,
    sort: CommentsContract.Sort,
    onToggleSort: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (count == 1) "1 Comment" else "$count Comments",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onToggleSort)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.SwapVert,
                contentDescription = null,
                tint = MovaTextSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(text = sort.label, color = MovaTextSecondary, fontSize = 13.sp)
        }
    }
}

@Composable
private fun CommentItem(
    comment: Comment,
    isMine: Boolean,
    onLike: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .background(MovaSurface, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(name = comment.userName)
            Spacer(Modifier.width(12.dp))
            Text(
                text = comment.userName,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )

            if (isMine) {
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreHoriz,
                            contentDescription = "More",
                            tint = Color.White
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = MovaBackground
                    ) {
                        DropdownMenuItem(
                            text = { Text("Delete", color = MovaRed) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.size(10.dp))

        Text(
            text = comment.text,
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 13.sp
        )

        Spacer(Modifier.size(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onLike)
                    .padding(end = 8.dp, top = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (comment.isLikedByMe) Icons.Default.Favorite
                    else Icons.Default.FavoriteBorder,
                    contentDescription = "Like",
                    tint = if (comment.isLikedByMe) MovaRed else Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = comment.likeCount.toString(),
                    color = MovaTextSecondary,
                    fontSize = 12.sp
                )
            }
            Spacer(Modifier.width(16.dp))
            Text(
                text = DateUtils.timeAgo(comment.createdAtMillis),
                color = MovaTextSecondary,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun Avatar(name: String) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(avatarColors[name.hashCode().mod(avatarColors.size)]),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name.firstOrNull()?.uppercase() ?: "?",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun CommentInputBar(
    state: CommentsContract.State,
    onIntent: (CommentsContract.Intent) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MovaBackground)
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextField(
            value = state.input,
            onValueChange = { onIntent(CommentsContract.Intent.InputChanged(it)) },
            modifier = Modifier.weight(1f),
            placeholder = { Text("Add comment...", color = MovaTextSecondary, fontSize = 14.sp) },
            maxLines = 3,
            shape = RoundedCornerShape(24.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MovaSurface,
                unfocusedContainerColor = MovaSurface,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = MovaRed
            )
        )

        Spacer(Modifier.width(12.dp))

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(if (state.canSend || state.isSending) MovaRed else MovaRed.copy(alpha = 0.4f))
                .clickable(enabled = state.canSend) {
                    onIntent(CommentsContract.Intent.SendClicked)
                },
            contentAlignment = Alignment.Center
        ) {
            if (state.isSending) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}