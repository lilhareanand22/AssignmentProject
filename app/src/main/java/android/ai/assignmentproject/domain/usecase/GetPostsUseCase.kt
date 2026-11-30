package android.ai.assignmentproject.domain.usecase


import android.ai.assignmentproject.domain.model.Post
import android.ai.assignmentproject.domain.repository.PostRepository
import javax.inject.Inject

class GetPostsUseCase @Inject constructor(
    private val repository: PostRepository
) {
    suspend operator fun invoke(): Result<List<Post>> = repository.getPosts()
}
