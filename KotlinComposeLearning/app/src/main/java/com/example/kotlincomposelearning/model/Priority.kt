package com.example.kotlincomposelearning.model

import androidx.compose.ui.graphics.Color
import com.example.kotlincomposelearning.ui.theme.RADIO_BUTTON_GREEN_DISABLED
import com.example.kotlincomposelearning.ui.theme.RADIO_BUTTON_GREEN_ENABLED
import com.example.kotlincomposelearning.ui.theme.RADIO_BUTTON_RED_DISABLED
import com.example.kotlincomposelearning.ui.theme.RADIO_BUTTON_RED_ENABLED
import com.example.kotlincomposelearning.ui.theme.RADIO_BUTTON_YELLOW_DISABLED
import com.example.kotlincomposelearning.ui.theme.RADIO_BUTTON_YELLOW_ENABLED

/**
 * Prioridade de uma tarefa.
 *
 * ANTES havia dois mapeamentos diferentes (Constants salvava baixa=1, média=2, alta=3,
 * mas o TaskItem lia baixa=0, média=1, alta=2), então uma tarefa "baixa" aparecia
 * como "média". Agora existe UMA fonte da verdade: este enum.
 *
 * @param value valor salvo no Firestore (campo "priority")
 */
enum class Priority(
    val value: Int,
    val label: String,
    val color: Color,
    val disabledColor: Color
) {
    LOW(0, "Baixa", RADIO_BUTTON_GREEN_ENABLED, RADIO_BUTTON_GREEN_DISABLED),
    MEDIUM(1, "Média", RADIO_BUTTON_YELLOW_ENABLED, RADIO_BUTTON_YELLOW_DISABLED),
    HIGH(2, "Alta", RADIO_BUTTON_RED_ENABLED, RADIO_BUTTON_RED_DISABLED),
    NONE(-1, "Sem prioridade", Color.LightGray, Color.LightGray);

    companion object {
        /** Converte o número salvo no banco de volta para o enum. */
        fun fromValue(value: Int?): Priority = entries.firstOrNull { it.value == value } ?: NONE

        /** Opções exibidas no formulário (sem o NONE). */
        val selectable: List<Priority> = listOf(LOW, MEDIUM, HIGH)
    }
}
