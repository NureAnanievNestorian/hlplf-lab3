package com.nestorian87.hlplf_lab3.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import com.nestorian87.hlplf_lab3.data.model.Session

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlogTopBar(
    session: Session,
    onLogout: () -> Unit,
    onNewArticle: () -> Unit
) {
    TopAppBar(
        title = {
            androidx.compose.foundation.layout.Column {
                Text("Блог", fontWeight = FontWeight.SemiBold)
                Text(
                    text = "Вітаємо, ${session.username}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        actions = {
            TextButton(onClick = onNewArticle) {
                Text("Новий пост")
            }
            TextButton(onClick = onLogout) {
                Text("Вийти")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
        )
    )
}
