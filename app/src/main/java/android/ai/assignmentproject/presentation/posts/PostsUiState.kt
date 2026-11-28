package android.ai.assignmentproject.presentation.posts

import android.ai.assignmentproject.domain.model.Post

sealed interface PostsUiState {
    data object Loading : PostsUiState
    data class Success(val posts: List<Post>) : PostsUiState
    data class Error(val message: String) : PostsUiState
}
