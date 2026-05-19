package com.nestorian87.hlplf_lab3.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import com.nestorian87.hlplf_lab3.data.model.Article
import com.nestorian87.hlplf_lab3.data.model.ArticleDetail
import com.nestorian87.hlplf_lab3.data.model.AuthResult
import com.nestorian87.hlplf_lab3.data.model.Category
import com.nestorian87.hlplf_lab3.data.model.Session
import com.nestorian87.hlplf_lab3.data.SessionStore
import com.nestorian87.hlplf_lab3.data.repository.BlogRepository
import com.nestorian87.hlplf_lab3.ui.components.BlogTopBar
import com.nestorian87.hlplf_lab3.ui.screens.ArticleDetailScreen
import com.nestorian87.hlplf_lab3.ui.screens.ArticleEditorDialog
import com.nestorian87.hlplf_lab3.ui.screens.AuthScreen
import com.nestorian87.hlplf_lab3.ui.screens.DeleteConfirmDialog
import com.nestorian87.hlplf_lab3.ui.screens.HomeScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun BlogApp() {
    val context = LocalContext.current
    val repository = remember { BlogRepository() }
    val sessionStore = remember { SessionStore(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var session by remember { mutableStateOf<Session?>(null) }
    var categories by remember { mutableStateOf<List<Category>>(emptyList()) }
    var articles by remember { mutableStateOf<List<Article>>(emptyList()) }
    var detail by remember { mutableStateOf<ArticleDetail?>(null) }
    var selectedArticleId by rememberSaveable { mutableStateOf<Int?>(null) }
    var selectedCategoryId by rememberSaveable { mutableStateOf<Int?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var isDetailLoading by remember { mutableStateOf(false) }
    var screenMessage by remember { mutableStateOf<String?>(null) }
    var isLogin by remember { mutableStateOf(true) }
    var showEditor by remember { mutableStateOf(false) }
    var editorTarget by remember { mutableStateOf<Article?>(null) }
    var pendingDelete by remember { mutableStateOf<Article?>(null) }
    var commentDraft by rememberSaveable { mutableStateOf("") }
    var authUsername by rememberSaveable { mutableStateOf("") }
    var authPassword by rememberSaveable { mutableStateOf("") }
    var authConfirmPassword by rememberSaveable { mutableStateOf("") }
    var authBusy by remember { mutableStateOf(false) }

    suspend fun refreshArticles() {
        isLoading = true
        screenMessage = null
        try {
            articles = repository.getArticles(
                search = searchQuery.takeIf { it.isNotBlank() },
                categoryId = selectedCategoryId
            )
        } catch (error: Exception) {
            screenMessage = error.message ?: "Не вдалося завантажити статті"
        } finally {
            isLoading = false
        }
    }

    suspend fun refreshCategories() {
        try {
            categories = repository.getCategories()
        } catch (error: Exception) {
            screenMessage = error.message ?: "Не вдалося завантажити категорії"
        }
    }

    suspend fun refreshDetail(articleId: Int) {
        isDetailLoading = true
        detail = null
        try {
            detail = repository.getArticle(articleId)
            commentDraft = ""
        } catch (error: Exception) {
            screenMessage = error.message ?: "Не вдалося відкрити статтю"
            selectedArticleId = null
        } finally {
            isDetailLoading = false
        }
    }

    LaunchedEffect(Unit) {
        session = sessionStore.getSession()
    }

    LaunchedEffect(session) {
        if (session != null) {
            refreshCategories()
            refreshArticles()
        } else {
            categories = emptyList()
            articles = emptyList()
            detail = null
            selectedArticleId = null
        }
    }

    LaunchedEffect(searchQuery, selectedCategoryId, session) {
        if (session != null) {
            delay(250)
            refreshArticles()
        }
    }

    LaunchedEffect(selectedArticleId) {
        val id = selectedArticleId ?: return@LaunchedEffect
        refreshDetail(id)
    }

    val canManageSelectedArticle = session != null && detail != null &&
        (session!!.role == "admin" || session!!.username == detail!!.article.authorName)

    val handleBack = {
        when {
            showEditor -> {
                showEditor = false
                editorTarget = null
            }
            pendingDelete != null -> {
                pendingDelete = null
            }
            selectedArticleId != null -> {
                selectedArticleId = null
                detail = null
            }
        }
    }

    BackHandler(
        enabled = session == null && (
            authUsername.isNotBlank() ||
                authPassword.isNotBlank() ||
                authConfirmPassword.isNotBlank() ||
                !isLogin
            )
    ) {
        when {
            authConfirmPassword.isNotBlank() -> authConfirmPassword = ""
            authPassword.isNotBlank() -> authPassword = ""
            authUsername.isNotBlank() -> authUsername = ""
            !isLogin -> isLogin = true
        }
    }

    BackHandler(enabled = showEditor || pendingDelete != null || selectedArticleId != null) {
        handleBack()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (session != null) {
                BlogTopBar(
                    session = session!!,
                    onLogout = {
                        sessionStore.clear()
                        session = null
                    },
                    onNewArticle = {
                        editorTarget = null
                        showEditor = true
                    }
                )
            }
        }
    ) { innerPadding ->
        val background = Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                MaterialTheme.colorScheme.background,
                MaterialTheme.colorScheme.surface
            )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(background)
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            if (session == null) {
                AuthScreen(
                    isLogin = isLogin,
                    username = authUsername,
                    password = authPassword,
                    confirmPassword = authConfirmPassword,
                    busy = authBusy,
                    onUsernameChange = { authUsername = it },
                    onPasswordChange = { authPassword = it },
                    onConfirmPasswordChange = { authConfirmPassword = it },
                    onToggleMode = { isLogin = !isLogin },
                    onSubmit = {
                        if (authUsername.isBlank() || authPassword.isBlank()) {
                            scope.launch { snackbarHostState.showSnackbar("Заповніть логін і пароль") }
                        } else if (!isLogin && authPassword != authConfirmPassword) {
                            scope.launch { snackbarHostState.showSnackbar("Паролі не збігаються") }
                        } else {
                            authBusy = true
                            scope.launch {
                                var errorText: String? = null
                                try {
                                    val result = if (isLogin) {
                                        repository.login(authUsername.trim(), authPassword)
                                    } else {
                                        repository.register(authUsername.trim(), authPassword)
                                    }
                                    val nextSession = result.toSession()
                                    sessionStore.save(nextSession)
                                    session = nextSession
                                    authPassword = ""
                                    authConfirmPassword = ""
                                } catch (error: Exception) {
                                    errorText = error.message ?: "Помилка авторизації"
                                } finally {
                                    authBusy = false
                                }
                                if (errorText != null) {
                                    snackbarHostState.showSnackbar(errorText!!)
                                }
                            }
                        }
                    }
                )
            } else if (selectedArticleId == null) {
                HomeScreen(
                    session = session!!,
                    categories = categories,
                    articles = articles,
                    selectedCategoryId = selectedCategoryId,
                    searchQuery = searchQuery,
                    loading = isLoading,
                    message = screenMessage,
                    onSearchChange = { searchQuery = it },
                    onCategoryChange = { selectedCategoryId = it },
                    onRefresh = { scope.launch { refreshArticles() } },
                    onOpenArticle = { selectedArticleId = it },
                    onEditArticle = {
                        editorTarget = it
                        showEditor = true
                    },
                    onDeleteArticle = { pendingDelete = it }
                )
            } else {
                ArticleDetailScreen(
                    session = session!!,
                    detail = detail,
                    loading = isDetailLoading,
                    canManageArticle = canManageSelectedArticle,
                    commentDraft = commentDraft,
                    onBack = handleBack,
                    onEdit = {
                        editorTarget = detail?.article
                        showEditor = true
                    },
                    onDelete = { pendingDelete = detail?.article },
                    onCommentChange = { commentDraft = it },
                    onCommentSend = {
                        val currentSession = session
                        val article = detail?.article
                        if (currentSession != null && article != null) {
                            val text = commentDraft.trim()
                            if (text.isBlank()) {
                                scope.launch { snackbarHostState.showSnackbar("Текст коментаря обов'язковий") }
                            } else {
                                scope.launch {
                                    try {
                                        repository.createComment(currentSession.token, article.id, text)
                                        detail = repository.getArticle(article.id)
                                        commentDraft = ""
                                    } catch (error: Exception) {
                                        snackbarHostState.showSnackbar(error.message ?: "Не вдалося додати коментар")
                                    }
                                }
                            }
                        }
                    }
                )
            }
        }
    }

    if (showEditor) {
        ArticleEditorDialog(
            article = editorTarget,
            categories = categories,
            onDismiss = {
                showEditor = false
                editorTarget = null
            },
            onSave = { title, content, categoryId ->
                val currentSession = session
                if (currentSession != null) {
                    scope.launch {
                        try {
                            if (editorTarget == null) {
                                repository.createArticle(currentSession.token, title, content, categoryId)
                            } else {
                                repository.updateArticle(
                                    token = currentSession.token,
                                    articleId = editorTarget!!.id,
                                    title = title,
                                    content = content,
                                    categoryId = categoryId
                                )
                            }
                            showEditor = false
                            editorTarget = null
                            refreshArticles()
                            selectedArticleId?.let { refreshDetail(it) }
                        } catch (error: Exception) {
                            snackbarHostState.showSnackbar(error.message ?: "Не вдалося зберегти статтю")
                        }
                    }
                }
            }
        )
    }

    pendingDelete?.let { article ->
        DeleteConfirmDialog(
            title = "Видалити статтю?",
            text = "Після видалення пост буде втрачено назавжди.",
            onDismiss = { pendingDelete = null },
            onConfirm = {
                val currentSession = session
                if (currentSession != null) {
                    scope.launch {
                        try {
                            repository.deleteArticle(currentSession.token, article.id)
                            pendingDelete = null
                            if (selectedArticleId == article.id) {
                                selectedArticleId = null
                                detail = null
                            }
                            refreshArticles()
                        } catch (error: Exception) {
                            snackbarHostState.showSnackbar(error.message ?: "Не вдалося видалити статтю")
                        }
                    }
                }
            }
        )
    }
}

private fun AuthResult.toSession(): Session = Session(
    token = token,
    username = username,
    role = role
)
