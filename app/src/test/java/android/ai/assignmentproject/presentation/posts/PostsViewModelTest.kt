package android.ai.assignmentproject.presentation.posts

import android.ai.assignmentproject.MainDispatcherRule
import android.ai.assignmentproject.domain.model.Post
import android.ai.assignmentproject.domain.repository.PostRepository
import android.ai.assignmentproject.domain.usecase.GetPostsUseCase
import junit.framework.TestCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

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

        assertEquals(PostsUiState.Success(posts), viewModel.uiState.value)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `shows Unknow error when exception message is null`() = runTest(mainDispatcherRule.testDispatcher){
        val repository = FakePostRepository(Result.failure((RuntimeException())))
        val viewModel = PostsViewModel(GetPostsUseCase(repository))
        advanceUntilIdle()
        TestCase.assertEquals(PostsUiState.Error("Unknown error"), viewModel.uiState.value)
    }


}
