package com.bharatvoice.ai.data.repository

import com.bharatvoice.ai.domain.model.Contact
import com.bharatvoice.ai.domain.model.SimulatedMessage
import com.bharatvoice.ai.domain.repository.MessageRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

/**
 * Local simulation repository for WhatsApp messaging.
 * Never transmits real WhatsApp messages or external network requests.
 */
class MockMessageRepository(
    private val simulatedDelayMillis: Long = 350L
) : MessageRepository {

    private val _sentMessages = MutableStateFlow<List<SimulatedMessage>>(emptyList())
    override val sentMessages: StateFlow<List<SimulatedMessage>> = _sentMessages.asStateFlow()

    override suspend fun sendSimulatedMessage(recipient: Contact, body: String): SimulatedMessage {
        if (simulatedDelayMillis > 0L) {
            delay(simulatedDelayMillis)
        }
        val simulated = SimulatedMessage(
            id = "sim_${UUID.randomUUID().toString().take(8)}",
            recipient = recipient,
            body = body.trim(),
            timestampMillis = System.currentTimeMillis(),
            isSimulated = true
        )
        _sentMessages.update { current -> listOf(simulated) + current }
        return simulated
    }
}
