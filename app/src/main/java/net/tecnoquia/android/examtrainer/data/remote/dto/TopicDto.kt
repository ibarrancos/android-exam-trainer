package net.tecnoquia.android.examtrainer.data.remote.dto

import kotlinx.serialization.Serializable

/** Tema tal y como lo envía el backend: `{"id":1,"text":"redes"}`. */
@Serializable
data class TopicDto(
    val id: Int,
    val text: String,
)

/** `/topics` devuelve la lista envuelta en un objeto: `{"topic":[...]}`. */
@Serializable
data class TopicsResponseDto(
    val topic: List<TopicDto> = emptyList(),
)
