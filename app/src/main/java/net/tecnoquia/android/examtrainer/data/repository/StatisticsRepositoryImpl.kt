package net.tecnoquia.android.examtrainer.data.repository

import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import net.tecnoquia.android.examtrainer.data.local.dao.StatisticsDao
import net.tecnoquia.android.examtrainer.domain.SessionRepository
import net.tecnoquia.android.examtrainer.domain.StatisticsRepository
import net.tecnoquia.android.examtrainer.domain.model.Statistics

/** Nº máximo de temas que se devuelven, para que el gráfico sea legible. */
private const val TOP_TOPICS = 5

class StatisticsRepositoryImpl @Inject constructor(
    private val dao: StatisticsDao,
    private val sessions: SessionRepository,
) : StatisticsRepository {

    /**
     * Las estadísticas son las del usuario de la sesión; sin sesión, las de invitado. Al iniciar
     * o cerrar sesión se cambia de consulta (`flatMapLatest`); `distinctUntilChanged` evita
     * repetirla si la sesión se renueva para el mismo usuario.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeStatistics(): Flow<Statistics> = sessions.session
        .map { it?.username }
        .distinctUntilChanged()
        .flatMapLatest { userId ->
            combine(
                dao.observeSummary(userId),
                dao.observeAttempts(userId),
                dao.observeTopicsWithMostErrors(userId, TOP_TOPICS),
            ) { summary, attempts, topics ->
                Statistics(
                    summary = summary.toDomain(),
                    attempts = attempts.map { it.toDomain() },
                    topicsWithMostErrors = topics.map { it.toDomain() },
                )
            }
        }
}
