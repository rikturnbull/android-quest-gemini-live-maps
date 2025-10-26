package uk.co.controlz.live.events

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

import uk.co.controlz.live.gemini.data.FunctionResponse

interface GeminiLiveEvent

data class FunctionCallEvent(val id: String?, val name: String, val arguments: Map<String, Any>) : GeminiLiveEvent
data class ClientResponseEvent(val text: String) : GeminiLiveEvent
data class FunctionResponseEvent(val response: FunctionResponse) : GeminiLiveEvent
data class SwipeForwardEvent(val isActive: Boolean): GeminiLiveEvent
data class SwipeBackEvent(val isActive: Boolean): GeminiLiveEvent


object EventManager {
    private val _events = MutableSharedFlow<GeminiLiveEvent>()

    val events = _events.asSharedFlow()

    fun publish(event: GeminiLiveEvent) {
        CoroutineScope(Dispatchers.Default).launch {
            _events.emit(event)
        }
    }

    inline fun <reified T : GeminiLiveEvent> subscribeTo(): kotlinx.coroutines.flow.Flow<T> {
        return events.filter { it is T }.map { it as T }
    }
}
