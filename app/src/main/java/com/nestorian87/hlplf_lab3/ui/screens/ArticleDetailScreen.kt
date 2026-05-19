package com.nestorian87.hlplf_lab3.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nestorian87.hlplf_lab3.data.model.ArticleDetail
import com.nestorian87.hlplf_lab3.data.model.Session
import com.nestorian87.hlplf_lab3.ui.components.CommentCard
import com.nestorian87.hlplf_lab3.ui.components.EmptyState

@Composable
fun ArticleDetailScreen(
    session: Session,
    detail: ArticleDetail?,
    loading: Boolean,
    canManageArticle: Boolean,
    commentDraft: String,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onCommentChange: (String) -> Unit,
    onCommentSend: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (loading || detail == null) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return
        }
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = { }, label = { Text(detail.article.categoryName) })
                    AssistChip(onClick = { }, label = { Text(detail.article.authorName) })
                }
                Text(
                    text = detail.article.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(detail.article.content)
                Text(
                    text = "Створено: ${detail.article.createdAt}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (canManageArticle) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onEdit) { Text("Редагувати") }
                        TextButton(onClick = onDelete) { Text("Видалити") }
                    }
                }
            }
        }

        Text(
            text = "Коментарі (${detail.comments.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        if (detail.comments.isEmpty()) {
            EmptyState(
                title = "Поки без коментарів",
                text = "Будьте першим, хто залишить коментар до цієї статті."
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f, fill = true),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(detail.comments, key = { it.id }) { comment ->
                    CommentCard(comment)
                }
            }
        }

        if (session.username.isNotBlank()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = commentDraft,
                    onValueChange = onCommentChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Додати коментар") }
                )
                Button(
                    onClick = onCommentSend,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Надіслати")
                }
            }
        }
    }
}
