package uk.co.controlz.live.gemini.data

/**
 * PrebuiltVoiceConfig - configuration for prebuilt voice
 */
data class PrebuiltVoiceConfig(
    val voiceName: String
)

/**
 * VoiceConfig - voice configuration settings
 */
data class VoiceConfig(
    val prebuiltVoiceConfig: PrebuiltVoiceConfig
)

/**
 * SpeechConfig - speech configuration settings
 */
data class SpeechConfig(
    val voiceConfig: VoiceConfig
)

/**
 * GenerationConfig - generation configuration for the Gemini model
 * Based on the official API documentation
 */
data class GenerationConfig(
    val candidateCount: Int,
    val maxOutputTokens: Int,
    val temperature: Double,
    val topP: Double,
    val responseModalities: List<String>,
    val speechConfig: SpeechConfig
)

/**
 * Content - represents content with parts (used for system instruction)
 * Based on the official "Content" type from API documentation
 */
data class SystemContent(
    val parts: List<Part>
)

/**
 * Schema - defines the format of input/output data
 * Represents a select subset of an OpenAPI 3.0 schema object
 * More fields may be added in the future as needed
 */
data class Schema(
    val type: String? = null,
    val format: String? = null,
    val title: String? = null,
    val description: String? = null,
    val nullable: Boolean? = null,
    val default: Any? = null,
    val items: Schema? = null,
    val minItems: Long? = null,
    val maxItems: Long? = null,
    val enum: List<String>? = null,
    val properties: Map<String, Schema>? = null,
    val propertyOrdering: List<String>? = null,
    val required: List<String>? = null,
    val minProperties: Long? = null,
    val maxProperties: Long? = null,
    val minimum: Double? = null,
    val maximum: Double? = null,
    val minLength: Long? = null,
    val maxLength: Long? = null,
    val pattern: String? = null,
    val example: Any? = null,
    val anyOf: List<Schema>? = null,
    val additionalProperties: Any? = null,
    val ref: String? = null,
    val defs: Map<String, Schema>? = null
)

/**
 * FunctionDeclaration - structured representation of a function declaration
 * Based on OpenAPI 3.0 specification
 */
data class FunctionDeclaration(
    val name: String,
    val description: String? = null,
    val parameters: Schema? = null
)

/**
 * Tool - enables the system to interact with external systems
 * A Tool is a piece of code that enables the system to interact with external systems
 * to perform an action, or set of actions, outside of knowledge and scope of the model
 */
data class Tool(
    val functionDeclarations: List<FunctionDeclaration>? = null
)

/**
 * BidiGenerateContentSetup - session configuration to be sent in the first message
 */
data class BidiGenerateContentSetup(
    val model: String,
    val generationConfig: GenerationConfig,
    val systemInstruction: SystemContent,
    val tools: List<Tool>? = null
)

/**
 * BidiGenerateContentClientMessage - main client message for Gemini session
 * Can contain either setup configuration or client content (for tool responses)
 */
data class BidiGenerateContentClientMessage(
    val clientContent: BidiGenerateContentClientContent? = null,
    val setup: BidiGenerateContentSetup? = null,
    val toolResponse: BidiGenerateContentToolResponse? = null
)

/**
 * BidiGenerateContentClientContent - content sent from client (e.g., tool responses)
 */
data class BidiGenerateContentClientContent(
    val turns: List<Content>? = null,
    val turnComplete: Boolean? = null
)

/**
 * BidiGenerateContentRealtimeInput for video streaming
 */
data class BidiGenerateContentRealtimeInputVideo(
    val video: VideoData
)

/**
 * Client message for streaming video frames
 */
data class BidiGenerateContentClientMessageVideo(
    val realtimeInput: BidiGenerateContentRealtimeInputVideo
)

/**
 * BidiGenerateContentRealtimeInput for audio streaming
 */
data class BidiGenerateContentRealtimeInputAudio(
    val audio: AudioData
)

/**
 * Client message for streaming audio data
 */
data class BidiGenerateContentClientMessageAudio(
    val realtimeInput: BidiGenerateContentRealtimeInputAudio
)