package android.ai.assignmentproject.domain.repository

import android.ai.assignmentproject.domain.model.Post

interface PostRepository {
    suspend fun getPosts(): Result<List<Post>>
}
