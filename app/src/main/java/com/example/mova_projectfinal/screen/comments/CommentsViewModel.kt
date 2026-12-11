package com.example.mova_projectfinal.screen.comments

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.domain.usecase.DeleteCommentUseCase
import com.example.mova_projectfinal.domain.usecase.GetCurrentUserUseCase
import com.example.mova_projectfinal.domain.usecase.ObserveCommentsUseCase
import com.example.mova_projectfinal.domain.usecase.PostCommentUseCase
import com.example.mova_projectfinal.domain.usecase.ToggleCommentLikeUseCase
import com.example.mova_projectfinal.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CommentsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getCurrentUser: GetCurrentUserUseCase,
    private val observeComments: ObserveCommentsUseCase,
    private val postComment: PostCommentUseCase,
    private val toggleLike: ToggleCommentLikeUseCase,
    private val deleteComment: DeleteCommentUseCase
) : ViewModel() {

    private val movieId = savedStateHandle.toRoute<Screen.MovieDetails>().movieId

    private val _state = MutableStateFlow(
        CommentsContract.State(myUserId = getCurrentUser()?.id.orEmpty())
    )
    val state = _state.asStateFlow()

    private val _effect = Channel<CommentsContract.Effect>()
    val effect = _effect.receiveAsFlow()

    private var observeJob: Job? = null

    init {
        observe()
    }

    fun onIntent(intent: CommentsContract.Intent) {
        when (intent) {
            is CommentsContract.Intent.InputChanged ->
                _state.update { it.copy(input = intent.value.take(500)) }

            CommentsContract.Intent.SendClicked -> send()

            is CommentsContract.Intent.LikeClicked -> viewModelScope.launch {
                val result = toggleLike(movieId, intent.comment)
                if (result is Resource.Error) showMessage(result.message)
            }

            is CommentsContract.Intent.DeleteClicked -> viewModelScope.launch {
                val result = deleteComment(movieId, intent.commentId)
                if (result is Resource.Error) showMessage(result.message)
            }

            CommentsContract.Intent.SortToggled -> _state.update {
                it.copy(
                    sort = if (it.sort == CommentsContract.Sort.TOP) {
                        CommentsContract.Sort.NEWEST
                    } else {
                        CommentsContract.Sort.TOP
                    }
                )
            }

            CommentsContract.Intent.Retry -> observe()
        }
    }

    private fun observe() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            observeComments(movieId).collect { result ->
                when (result) {
                    is Resource.Success -> _state.update {
                        it.copy(isLoading = false, error = null, comments = result.data)
                    }
                    is Resource.Error -> _state.update {
                        it.copy(isLoading = false, error = result.message)
                    }
                }
            }
        }
    }

    private fun send() {
        val current = _state.value
        if (!current.canSend) return

        viewModelScope.launch {
            _state.update { it.copy(isSending = true) }

            when (val result = postComment(movieId, current.input)) {
                is Resource.Success ->
                    _state.update { it.copy(isSending = false, input = "") }
                is Resource.Error -> {
                    _state.update { it.copy(isSending = false) }
                    showMessage(result.message)
                }
            }
        }
    }

    private fun showMessage(message: String) {
        viewModelScope.launch { _effect.send(CommentsContract.Effect.ShowMessage(message)) }
    }
}