package android.ai.assignmentproject.data.repository

import android.ai.assignmentproject.data.remote.api.PostsApiService
import android.ai.assignmentproject.domain.model.Post
import android.ai.assignmentproject.domain.repository.PostRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class PostRepositoryImpl @Inject constructor(
    private val apiService: PostsApiService
) : PostRepository {

    override suspend fun getPosts(): Result<List<Post>> = try {
        val posts = apiService.getPosts().map { it.toDomain() }
        Result.success(posts)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
