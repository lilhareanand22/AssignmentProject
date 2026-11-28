package android.ai.assignmentproject.presentation.posts

import android.ai.assignmentproject.domain.usecase.GetPostsUseCase
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostsViewModel @Inject constructor(
    private val getPostsUseCase: GetPostsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<PostsUiState>(PostsUiState.Loading)
    val uiState: StateFlow<PostsUiState> = _uiState.asStateFlow()

    init {
        loadPosts()
    }

    fun loadPosts() {
        viewModelScope.launch {
            _uiState.value = PostsUiState.Loading
            getPostsUseCase().fold(
                onSuccess = { posts ->
                    _uiState.value = PostsUiState.Success(posts)
                },
                onFailure = { error ->
                    _uiState.value = PostsUiState.Error(
                        message = error.message ?: "Unknown error"
                    )
                }
            )
        }
    }
}
