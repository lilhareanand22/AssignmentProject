package android.ai.assignmentproject.data.remote.api

import android.ai.assignmentproject.data.remote.dto.PostDto
import retrofit2.http.GET

interface PostsApiService {
    @GET("posts")
    suspend fun getPosts(): List<PostDto>
}
