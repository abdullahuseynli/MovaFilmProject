package com.example.mova_projectfinal.screen.comments

import com.example.mova_projectfinal.domain.model.Comment

class CommentsContract {

    enum class Sort(val label: String) {
        TOP("Top"),
        NEWEST("Newest")
    }

    data class State(
        val comments: List<Comment> = emptyList(),
        val isLoading: Boolean = true,
        val error: String? = null,
        val input: String = "",
        val isSending: Boolean = false,
        val sort: Sort = Sort.TOP,
        val myUserId: String = ""
    ) {
        val sortedComments: List<Comment>
            get() = when (sort) {
                Sort.TOP -> comments.sortedWith(
                    compareByDescending<Comment> { it.likeCount }
                        .thenByDescending { it.createdAtMillis }
                )
                Sort.NEWEST -> comments.sortedByDescending { it.createdAtMillis }
            }

        val canSend: Boolean
            get() = input.isNotBlank() && !isSending
    }

    sealed interface Intent {
        data class InputChanged(val value: String) : Intent
        data object SendClicked : Intent
        data class LikeClicked(val comment: Comment) : Intent
        data class DeleteClicked(val commentId: String) : Intent
        data object SortToggled : Intent
        data object Retry : Intent
    }

    sealed interface Effect {
        data class ShowMessage(val message: String) : Effect
    }
}