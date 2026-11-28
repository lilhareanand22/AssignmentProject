package android.ai.assignmentproject.data.remote.dto

import android.ai.assignmentproject.domain.model.Post

data class PostDto(
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String
) {
    fun toDomain(): Post = Post(
        id = id,
        userId = userId,
        title = title,
        body = body
    )
}
