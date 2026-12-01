package android.ai.assignmentproject.presentation.posts

import android.ai.assignmentproject.domain.model.Post

sealed interface PostsState {
    data object Loading : PostsState
    data class Success(val posts: List<Post>) : PostsState
    data class Error(val message: String) : PostsState
}

sealed interface PostsIntent {
    data object LoadPosts : PostsIntent
    data object Retry : PostsIntent
}
