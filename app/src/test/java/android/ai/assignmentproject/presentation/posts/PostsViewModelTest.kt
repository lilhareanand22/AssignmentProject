package android.ai.assignmentproject.presentation.posts

import android.ai.assignmentproject.MainDispatcherRule
import android.ai.assignmentproject.domain.model.Post
import android.ai.assignmentproject.domain.repository.PostRepository
import android.ai.assignmentproject.domain.usecase.GetPostsUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class PostsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class FakePostRepository(var result: Result<List<Post>>) : PostRepository {
        override suspend fun getPosts() = result
    }

    @Test
    fun `loads posts successfully on init`() = runTest(mainDispatcherRule.testDispatcher) {
        val posts = listOf(Post(1, 1, "Title", "Body"))
        val repository = FakePostRepository(Result.success(posts))
        val viewModel = PostsViewModel(GetPostsUseCase(repository))

        advanceUntilIdle()

        assertEquals(PostsState.Success(posts), viewModel.state.value)
    }

    @Test
    fun `shows Unknown error when exception message is null`() = runTest(mainDispatcherRule.testDispatcher) {
        val repository = FakePostRepository(Result.failure(RuntimeException()))
        val viewModel = PostsViewModel(GetPostsUseCase(repository))

        advanceUntilIdle()

        assertEquals(PostsState.Error("Unknown error"), viewModel.state.value)
    }

    @Test
    fun `Retry intent reloads posts after failure`() = runTest(mainDispatcherRule.testDispatcher) {
        val posts = listOf(Post(1, 1, "Recovered", "Body"))
        val repository = FakePostRepository(Result.failure(IOException("Timeout")))
        val viewModel = PostsViewModel(GetPostsUseCase(repository))
        advanceUntilIdle()

        repository.result = Result.success(posts)
        viewModel.onIntent(PostsIntent.Retry)
        advanceUntilIdle()

        assertEquals(PostsState.Success(posts), viewModel.state.value)
    }
}
