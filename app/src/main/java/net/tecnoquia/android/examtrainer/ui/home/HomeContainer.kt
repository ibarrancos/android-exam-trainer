package net.tecnoquia.android.examtrainer.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.tecnoquia.android.examtrainer.ui.auth.SessionViewModel

@Composable
fun HomeContainer(
    onSelectExam: () -> Unit,
    onLogin: () -> Unit,
    viewModel: SessionViewModel = hiltViewModel(),
) {
    val session by viewModel.state.collectAsStateWithLifecycle()
    HomeScreen(session = session, onSelectExam = onSelectExam, onLogin = onLogin)
}
