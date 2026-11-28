package android.ai.assignmentproject.presentation.posts

import android.ai.assignmentproject.MainDispatcherRule
import android.ai.assignmentproject.domain.model.Post
import android.ai.assignmentproject.domain.repository.PostRepository
import android.ai.assignmentproject.domain.usecase.GetPostsUseCase
import app.cash.turbine.test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PostsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    private class FakePostRepository(
        private val results: ArrayDeque<Result<List<Post>>>
    ) : PostRepository {
        var callCount = 0
            private set

        override suspend fun getPosts(): Result<List<Post>> {
            callCount++
            return results.removeFirst()
        }
    }

    @Test
    fun `init loads posts and emits Loading then Success`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val posts = listOf(Post(id = 1, userId = 1, title = "Title", body = "Body"))
            val repository = FakePostRepository(ArrayDeque(listOf(Result.success(posts))))
            val viewModel = PostsViewModel(GetPostsUseCase(repository))

            viewModel.uiState.test {
                assertEquals(PostsUiState.Loading, awaitItem())
                advanceUntilIdle()
                assertEquals(PostsUiState.Success(posts), awaitItem())
            }
            assertEquals(1, repository.callCount)
        }

    @Test
    fun `init emits Error with fallback message when exception message is null`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakePostRepository(
                ArrayDeque(listOf(Result.failure(RuntimeException())))
            )
            val viewModel = PostsViewModel(GetPostsUseCase(repository))

            viewModel.uiState.test {
                assertEquals(PostsUiState.Loading, awaitItem())
                advanceUntilIdle()
                assertEquals(PostsUiState.Error("Unknown error"), awaitItem())
            }
            assertEquals(1, repository.callCount)
        }

    @Test
    fun `loadPosts retry transitions from Error to Loading to Success`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val posts = listOf(Post(id = 1, userId = 1, title = "Recovered", body = "Body"))
            val repository = FakePostRepository(
                ArrayDeque(
                    listOf(
                        Result.failure(RuntimeException("Initial error")),
                        Result.success(posts)
                    )
                )
            )
            val viewModel = PostsViewModel(GetPostsUseCase(repository))

            viewModel.uiState.test {
                assertEquals(PostsUiState.Loading, awaitItem())
                advanceUntilIdle()
                assertEquals(PostsUiState.Error("Initial error"), awaitItem())

                viewModel.loadPosts()
                advanceUntilIdle()
                assertEquals(PostsUiState.Loading, awaitItem())
                assertEquals(PostsUiState.Success(posts), awaitItem())
            }
            assertEquals(2, repository.callCount)
        }
}
