package net.tecnoquia.android.examtrainer.data.repository

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import net.tecnoquia.android.examtrainer.data.local.dao.StatisticsDao
import net.tecnoquia.android.examtrainer.domain.StatisticsRepository
import net.tecnoquia.android.examtrainer.domain.model.Statistics

/** Nº máximo de temas que se devuelven, para que el gráfico sea legible. */
private const val TOP_TOPICS = 5

class StatisticsRepositoryImpl @Inject constructor(
    private val dao: StatisticsDao,
) : StatisticsRepository {

    override fun observeStatistics(): Flow<Statistics> = combine(
        dao.observeSummary(),
        dao.observeAttempts(),
        dao.observeTopicsWithMostErrors(TOP_TOPICS),
    ) { summary, attempts, topics ->
        Statistics(
            summary = summary.toDomain(),
            attempts = attempts.map { it.toDomain() },
            topicsWithMostErrors = topics.map { it.toDomain() },
        )
    }
}
