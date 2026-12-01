package android.ai.assignmentproject.presentation.posts

import android.ai.assignmentproject.domain.usecase.GetPostsUseCase
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostsViewModel @Inject constructor(
    private val getPostsUseCase: GetPostsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<PostsState>(PostsState.Loading)
    val state: StateFlow<PostsState> = _state.asStateFlow()

    init {
        onIntent(PostsIntent.LoadPosts)
    }

    fun onIntent(intent: PostsIntent) {
        when (intent) {
            PostsIntent.LoadPosts,
            PostsIntent.Retry -> loadPosts()
        }
    }

    private fun loadPosts() {
        viewModelScope.launch {
            _state.update { PostsState.Loading }
            getPostsUseCase().fold(
                onSuccess = { posts ->
                    _state.update { PostsState.Success(posts) }
                },
                onFailure = { error ->
                    _state.update { PostsState.Error(error.message ?: "Unknown error") }
                }
            )
        }
    }
}
