package net.tecnoquia.android.examtrainer.data.remote.dto

import kotlinx.serialization.Serializable

/** Respuesta de `/exams/facets`: años, y dentro de cada año sus organismos y tipos. */
@Serializable
data class ExamFacetsDto(
    val years: List<YearFacetDto> = emptyList(),
)

@Serializable
data class YearFacetDto(
    val year: Int,
    val organisms: List<OrganismFacetDto> = emptyList(),
)

@Serializable
data class OrganismFacetDto(
    val organism: String,
    val type: List<String> = emptyList(),
)

/** Examen del listado: la ficha sin preguntas. */
@Serializable
data class ExamSummaryDto(
    val id: Int,
    val year: Int,
    val scale: String,
    val organism: String,
    val type: String,
    val questionCount: Int,
    val status: String? = null,
)

/** Página de resultados de `/exams`. `total` cuenta todos los resultados, no solo la página. */
@Serializable
data class ExamSummaryPageDto(
    val exam: List<ExamSummaryDto> = emptyList(),
    val page: Int = 1,
    val pageSize: Int = 0,
    val total: Int = 0,
)
