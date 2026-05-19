package com.nestorian87.hlplf_lab3.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nestorian87.hlplf_lab3.data.model.Article
import com.nestorian87.hlplf_lab3.data.model.Category
import com.nestorian87.hlplf_lab3.data.model.Session
import com.nestorian87.hlplf_lab3.ui.components.ArticleCard
import com.nestorian87.hlplf_lab3.ui.components.EmptyState
import com.nestorian87.hlplf_lab3.ui.components.SearchSection

@Composable
fun HomeScreen(
    session: Session,
    categories: List<Category>,
    articles: List<Article>,
    selectedCategoryId: Int?,
    searchQuery: String,
    loading: Boolean,
    message: String?,
    onSearchChange: (String) -> Unit,
    onCategoryChange: (Int?) -> Unit,
    onRefresh: () -> Unit,
    onOpenArticle: (Int) -> Unit,
    onEditArticle: (Article) -> Unit,
    onDeleteArticle: (Article) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SearchSection(
            searchQuery = searchQuery,
            categories = categories,
            selectedCategoryId = selectedCategoryId,
            onSearchChange = onSearchChange,
            onCategoryChange = onCategoryChange,
            onRefresh = onRefresh
        )

        message?.let {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                tonalElevation = 2.dp,
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = it,
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        if (loading) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        if (!loading && articles.isEmpty()) {
            EmptyState(
                title = "Статті не знайдено",
                text = "Спробуйте інший пошук або категорію."
            )
        } else if (!loading) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(articles, key = { it.id }) { article ->
                    ArticleCard(
                        article = article,
                        currentUsername = session.username,
                        currentRole = session.role,
                        onOpen = { onOpenArticle(article.id) },
                        onEdit = { onEditArticle(article) },
                        onDelete = { onDeleteArticle(article) }
                    )
                }
            }
        }
    }
}
