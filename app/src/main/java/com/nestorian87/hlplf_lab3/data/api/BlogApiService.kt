package com.nestorian87.hlplf_lab3.data.api

import com.nestorian87.hlplf_lab3.data.model.Article
import com.nestorian87.hlplf_lab3.data.model.ArticleDetailResponse
import com.nestorian87.hlplf_lab3.data.model.ArticleRequest
import com.nestorian87.hlplf_lab3.data.model.AuthRequest
import com.nestorian87.hlplf_lab3.data.model.AuthResponse
import com.nestorian87.hlplf_lab3.data.model.Category
import com.nestorian87.hlplf_lab3.data.model.Comment
import com.nestorian87.hlplf_lab3.data.model.CommentRequest
import com.nestorian87.hlplf_lab3.data.model.DeleteResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface BlogApiService {
    @POST("auth/register")
    suspend fun register(@Body request: AuthRequest): Response<AuthResponse>

    @POST("auth/login")
    suspend fun login(@Body request: AuthRequest): Response<AuthResponse>

    @GET("categories")
    suspend fun getCategories(): Response<List<Category>>

    @GET("articles")
    suspend fun getArticles(
        @Query("search") search: String?,
        @Query("categoryId") categoryId: Int?
    ): Response<List<Article>>

    @GET("articles/{id}")
    suspend fun getArticle(@Path("id") id: Int): Response<ArticleDetailResponse>

    @POST("articles")
    suspend fun createArticle(
        @Header("Authorization") authorization: String,
        @Body request: ArticleRequest
    ): Response<Article>

    @PUT("articles/{id}")
    suspend fun updateArticle(
        @Header("Authorization") authorization: String,
        @Path("id") id: Int,
        @Body request: ArticleRequest
    ): Response<Article>

    @DELETE("articles/{id}")
    suspend fun deleteArticle(
        @Header("Authorization") authorization: String,
        @Path("id") id: Int
    ): Response<DeleteResponse>

    @POST("articles/{articleId}/comments")
    suspend fun createComment(
        @Header("Authorization") authorization: String,
        @Path("articleId") articleId: Int,
        @Body request: CommentRequest
    ): Response<Comment>
}

