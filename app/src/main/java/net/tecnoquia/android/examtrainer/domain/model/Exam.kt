package net.tecnoquia.android.examtrainer.domain.model

data class Topic(
    val id: Int,
    val text: String,
)

data class Answer(
    val id: Int,
    val text: String,
    val isCorrect: Boolean,
)

data class Question(
    val id: Int,
    val text: String,
    val answers: List<Answer>,
    val topics: List<Topic>,
)

data class Exam(
    val id: Int,
    val year: Int,
    val scale: String,
    val organism: String,
    val type: String?,
    val questions: List<Question>,
)
