package android.ai.assignmentproject.domain.usecase

import android.ai.assignmentproject.domain.model.Post
import android.ai.assignmentproject.domain.repository.PostRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class GetPostsUseCaseTest {

    private class FakePostRepository(private val result: Result<List<Post>>) : PostRepository {
        override suspend fun getPosts() = result
    }

    @Test
    fun `invoke returns posts when repository succeeds`() = runTest {
        val posts = listOf(Post(1, 1, "Title", "Body"))
        val useCase = GetPostsUseCase(FakePostRepository(Result.success(posts)))

        val result = useCase()

        assertEquals(Result.success(posts), result)
    }

    @Test
    fun `invoke returns failure when repository fails`() = runTest {
        val error = IOException("Network error")
        val useCase = GetPostsUseCase(FakePostRepository(Result.failure(error)))

        val result = useCase()

        assertEquals(Result.failure<List<Post>>(error), result)
    }
}
