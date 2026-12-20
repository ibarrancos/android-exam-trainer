package net.tecnoquia.android.examtrainer.domain.model

/** Año con los organismos que tienen exámenes ese año. */
data class YearFacet(
    val year: Int,
    val organisms: List<String>,
)

/** Ficha de un examen en el listado (sin preguntas). */
data class ExamSummary(
    val id: Int,
    val year: Int,
    val scale: String,
    val organism: String,
    val type: String,
    val questionCount: Int,
)
