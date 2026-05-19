package com.nestorian87.hlplf_lab3.data.repository

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.nestorian87.hlplf_lab3.data.api.BlogApiService
import com.nestorian87.hlplf_lab3.data.model.Article
import com.nestorian87.hlplf_lab3.data.model.ArticleDetail
import com.nestorian87.hlplf_lab3.data.model.ArticleRequest
import com.nestorian87.hlplf_lab3.data.model.AuthRequest
import com.nestorian87.hlplf_lab3.data.model.AuthResult
import com.nestorian87.hlplf_lab3.data.model.AuthResponse
import com.nestorian87.hlplf_lab3.data.model.ApiErrorResponse
import com.nestorian87.hlplf_lab3.data.model.Category
import com.nestorian87.hlplf_lab3.data.model.Comment
import com.nestorian87.hlplf_lab3.data.model.CommentRequest
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Response
import retrofit2.Retrofit

class BlogRepository(
    private val baseUrl: String = DEFAULT_BASE_URL,
    private val api: BlogApiService = createApi(baseUrl)
) {
    suspend fun register(username: String, password: String): AuthResult =
        api.register(AuthRequest(username, password)).unwrapAuth()

    suspend fun login(username: String, password: String): AuthResult =
        api.login(AuthRequest(username, password)).unwrapAuth()

    suspend fun getCategories(): List<Category> =
        api.getCategories().unwrapBody()

    suspend fun getArticles(search: String?, categoryId: Int?): List<Article> =
        api.getArticles(search?.takeIf { it.isNotBlank() }, categoryId).unwrapBody()

    suspend fun getArticle(id: Int): ArticleDetail {
        val response = api.getArticle(id).unwrapBody()
        return ArticleDetail(
            article = Article(
                id = response.id,
                title = response.title,
                content = response.content,
                categoryId = response.categoryId,
                categoryName = response.categoryName,
                authorId = response.authorId,
                authorName = response.authorName,
                createdAt = response.createdAt
            ),
            comments = response.comments
        )
    }

    suspend fun createArticle(
        token: String,
        title: String,
        content: String,
        categoryId: Int
    ): Article = api.createArticle(
        authorization = bearer(token),
        request = ArticleRequest(title = title, content = content, categoryId = categoryId)
    ).unwrapBody()

    suspend fun updateArticle(
        token: String,
        articleId: Int,
        title: String,
        content: String,
        categoryId: Int
    ): Article = api.updateArticle(
        authorization = bearer(token),
        id = articleId,
        request = ArticleRequest(title = title, content = content, categoryId = categoryId)
    ).unwrapBody()

    suspend fun deleteArticle(token: String, articleId: Int) {
        api.deleteArticle(bearer(token), articleId).unwrapBody()
    }

    suspend fun createComment(
        token: String,
        articleId: Int,
        text: String
    ): Comment = api.createComment(
        authorization = bearer(token),
        articleId = articleId,
        request = CommentRequest(text = text)
    ).unwrapBody()

    private fun bearer(token: String): String = "Bearer $token"

    private fun AuthResponse.toResult(): AuthResult = AuthResult(
        token = token,
        username = username,
        role = role
    )

    private fun <T> Response<T>.unwrapBody(): T {
        if (isSuccessful) {
            return body() ?: throw ApiException("Порожня відповідь сервера")
        }
        throw ApiException(parseError(errorBody()?.string()))
    }

    private fun Response<AuthResponse>.unwrapAuth(): AuthResult = unwrapBody().toResult()

    private fun parseError(body: String?): String {
        if (body.isNullOrBlank()) {
            return "Помилка запиту"
        }
        return try {
            json.decodeFromString<ApiErrorResponse>(body).error.ifBlank { "Помилка запиту" }
        } catch (_: Exception) {
            body
        }
    }

    class ApiException(message: String) : Exception(message)

    companion object {
        private const val DEFAULT_BASE_URL = "http://10.0.2.2:3001/api/"

        @OptIn(ExperimentalSerializationApi::class)
        private val json = Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        }

        @OptIn(ExperimentalSerializationApi::class)
        private fun createApi(baseUrl: String): BlogApiService {
            val contentType = "application/json".toMediaType()
            return Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(json.asConverterFactory(contentType))
                .build()
                .create(BlogApiService::class.java)
        }
    }
}
