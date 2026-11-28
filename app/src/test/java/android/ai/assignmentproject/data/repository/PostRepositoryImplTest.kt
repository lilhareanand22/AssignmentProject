package android.ai.assignmentproject.data.repository

import android.ai.assignmentproject.data.remote.api.PostsApiService
import android.ai.assignmentproject.data.remote.dto.PostDto
import android.ai.assignmentproject.domain.model.Post
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

class PostRepositoryImplTest {

    private lateinit var apiService: PostsApiService
    private lateinit var repository: PostRepositoryImpl

    @Before
    fun setUp() {
        apiService = mockk()
        repository = PostRepositoryImpl(apiService)
    }

    @Test
    fun `getPosts returns success with mapped domain posts when api succeeds`() = runTest {
        val dtos = listOf(
            PostDto(id = 1, userId = 1, title = "Title 1", body = "Body 1"),
            PostDto(id = 2, userId = 1, title = "Title 2", body = "Body 2")
        )
        val expected = listOf(
            Post(id = 1, userId = 1, title = "Title 1", body = "Body 1"),
            Post(id = 2, userId = 1, title = "Title 2", body = "Body 2")
        )
        coEvery { apiService.getPosts() } returns dtos

        val result = repository.getPosts()

        assertTrue(result.isSuccess)
        assertEquals(expected, result.getOrNull())
        coVerify(exactly = 1) { apiService.getPosts() }
    }

    @Test
    fun `getPosts returns failure when api throws exception`() = runTest {
        val exception = IOException("Network failure")
        coEvery { apiService.getPosts() } throws exception

        val result = repository.getPosts()

        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
        coVerify(exactly = 1) { apiService.getPosts() }
    }

    @Test(expected = CancellationException::class)
    fun `getPosts rethrows CancellationException`() = runTest {
        coEvery { apiService.getPosts() } throws CancellationException("Cancelled")

        repository.getPosts()
    }
}
