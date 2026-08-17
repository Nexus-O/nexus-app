package com.meozofcw.nexuscarmesin

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.Instant
import java.util.UUID

@Serializable
data class CharacterRow(
    val id: String,
    val nome: String,
    val classe: String = "",
    val raca: String = "",
    val nivel: Int = 1,
    val descricao: String = "",
    val avatar: String = "avatarMago",
    val sistema: String = "purgatum",
    val atributos: JsonObject,
    @SerialName("foto_url") val fotoUrl: String? = null,
    @SerialName("campaign_id") val campaignId: String? = null,
)

@Serializable
data class NewCharacter(
    @SerialName("user_id") val userId: String,
    val nome: String,
    val classe: String,
    val raca: String,
    val nivel: Int,
    val descricao: String,
    val avatar: String,
    val sistema: String,
    val atributos: JsonObject,
)

@Serializable
data class CampaignRow(
    val id: String,
    @SerialName("owner_id") val ownerId: String,
    val name: String,
    val description: String = "",
    val system: String,
    @SerialName("logo_url") val logoUrl: String? = null,
    @SerialName("invite_code") val inviteCode: String? = null,
)

@Serializable
data class NewCampaign(
    val id: String,
    @SerialName("owner_id") val ownerId: String,
    val name: String,
    val description: String,
    val system: String,
    @SerialName("invite_code") val inviteCode: String,
)

@Serializable
data class NewCampaignMember(
    @SerialName("campaign_id") val campaignId: String,
    @SerialName("user_id") val userId: String,
    val role: String,
)

@Serializable
data class CampaignSessionRow(
    val id: String,
    @SerialName("campaign_id") val campaignId: String,
    val status: String,
    @SerialName("room_key") val roomKey: String,
    val layout: JsonObject = JsonObject(emptyMap()),
)

@Serializable
data class SessionParticipantUpsert(
    @SerialName("session_id") val sessionId: String,
    @SerialName("user_id") val userId: String,
    @SerialName("character_id") val characterId: String,
    @SerialName("stream_id") val streamId: String,
    @SerialName("left_at") val leftAt: String? = null,
)

@Serializable
data class StageMemberRow(
    @SerialName("user_id") val userId: String,
    @SerialName("stream_id") val streamId: String,
    val nome: String? = null,
    @SerialName("foto_url") val fotoUrl: String? = null,
    val avatar: String? = null,
    val vida: String = "—",
    val sanidade: String = "—",
    @SerialName("joined_at") val joinedAt: Long = Long.MAX_VALUE,
    @SerialName("camera_hidden") val cameraHidden: Boolean = false,
    @SerialName("microphone_muted") val microphoneMuted: Boolean = false,
)

@Serializable
data class SessionCharacterSheetRow(
    val id: String,
    @SerialName("user_id") val userId: String,
    val nome: String,
    val classe: String = "",
    val raca: String = "",
    val nivel: Int = 1,
    val descricao: String = "",
    val avatar: String = "avatarMago",
    val sistema: String,
    val atributos: JsonObject,
    @SerialName("foto_url") val fotoUrl: String? = null,
    @SerialName("vida_atual") val vidaAtual: Int = 10,
    @SerialName("vida_base") val vidaBase: Int = 10,
    @SerialName("sanidade_atual") val sanidadeAtual: Int = 10,
    @SerialName("sanidade_base") val sanidadeBase: Int = 10,
    @SerialName("caller_is_master") val callerIsMaster: Boolean = false,
)

@Serializable
data class SessionVitalsRow(
    @SerialName("vida_atual") val vidaAtual: Int,
    @SerialName("vida_base") val vidaBase: Int,
    @SerialName("sanidade_atual") val sanidadeAtual: Int,
    @SerialName("sanidade_base") val sanidadeBase: Int,
)

@Serializable
data class SessionMusicState(
    val provider: String,
    val url: String,
    val playing: Boolean = false,
    val position: Double = 0.0,
    @SerialName("updated_at") val updatedAt: Long = 0L,
    val volume: Int = 70,
)

object GameRepository {
    private val client get() = NexusSupabase.client

    private fun userId(): String = requireNotNull(client.auth.currentUserOrNull()?.id) {
        "Sessão expirada. Entre novamente."
    }

    suspend fun characters(): List<CharacterRow> = client.from("characters")
        .select(Columns.raw("id,nome,classe,raca,nivel,descricao,avatar,sistema,atributos,foto_url,campaign_id"))
        .decodeList()

    suspend fun createCharacter(character: NewCharacter) {
        client.from("characters").insert(character)
    }

    suspend fun linkCharacter(characterId: String, campaignId: String) {
        client.from("characters").update({ set("campaign_id", campaignId) }) {
            filter { eq("id", characterId) }
        }
    }

    suspend fun campaigns(): List<CampaignRow> = client.from("campaigns")
        .select(Columns.raw("id,owner_id,name,description,system,logo_url,invite_code"))
        .decodeList()

    suspend fun createCampaign(name: String, description: String, system: String) {
        val id = UUID.randomUUID().toString()
        val owner = userId()
        client.from("campaigns").insert(
            NewCampaign(id, owner, name.trim(), description.trim(), system, inviteCode())
        )
        client.from("campaign_members").insert(NewCampaignMember(id, owner, "master"))
    }

    suspend fun joinCampaign(code: String): String = client.postgrest
        .rpc("join_campaign_by_code", buildJsonObject { put("code", code.trim().uppercase()) })
        .decodeAs()

    suspend fun sessions(campaignId: String): List<CampaignSessionRow> = client.from("campaign_sessions")
        .select(Columns.raw("id,campaign_id,status,room_key,layout")) {
            filter { eq("campaign_id", campaignId) }
        }
        .decodeList<CampaignSessionRow>()
        .filter { it.status != "closed" }

    suspend fun session(sessionId: String): CampaignSessionRow = client.from("campaign_sessions")
        .select(Columns.raw("id,campaign_id,status,room_key,layout")) {
            filter { eq("id", sessionId) }
        }
        .decodeList<CampaignSessionRow>()
        .first()

    suspend fun updateSessionLayout(sessionId: String, layout: JsonObject): CampaignSessionRow {
        client.from("campaign_sessions").update({ set("layout", layout) }) {
            filter { eq("id", sessionId) }
        }
        return session(sessionId)
    }

    suspend fun joinSession(sessionId: String, characterId: String): String {
        val streamId = streamId()
        client.from("campaign_session_participants").upsert(
            SessionParticipantUpsert(sessionId, userId(), characterId, streamId),
        ) { onConflict = "session_id,user_id" }
        return streamId
    }

    suspend fun leaveSession(sessionId: String) {
        client.from("campaign_session_participants").update({ set("left_at", Instant.now().toString()) }) {
            filter {
                eq("session_id", sessionId)
                eq("user_id", userId())
            }
        }
    }

    suspend fun stageRoster(sessionId: String): List<StageMemberRow> = client.postgrest
        .rpc("session_stage_roster", buildJsonObject { put("target_session_id", sessionId) })
        .decodeList()

    suspend fun sessionSheet(sessionId: String, characterId: String): SessionCharacterSheetRow = client.postgrest
        .rpc("session_character_sheet", buildJsonObject {
            put("target_session_id", sessionId)
            put("target_character_id", characterId)
        })
        .decodeList<SessionCharacterSheetRow>()
        .firstOrNull() ?: error("Esta ficha não está disponível na sessão.")

    suspend fun updateSessionVitals(
        sessionId: String,
        characterId: String,
        vidaAtual: Int,
        vidaBase: Int,
        sanidadeAtual: Int,
        sanidadeBase: Int,
    ): SessionVitalsRow = client.postgrest.rpc("update_session_character_vitals", buildJsonObject {
        put("target_session_id", sessionId)
        put("target_character_id", characterId)
        put("next_vida_atual", vidaAtual)
        put("next_vida_base", vidaBase)
        put("next_sanidade_atual", sanidadeAtual)
        put("next_sanidade_base", sanidadeBase)
    }).decodeList<SessionVitalsRow>().first()

    suspend fun updateLegacySessionVitals(
        characterId: String,
        attributes: JsonObject,
        vidaAtual: Int,
        vidaBase: Int,
        sanidadeAtual: Int,
        sanidadeBase: Int,
    ) {
        val nextAttributes = buildJsonObject {
            val deprac = attributes["deprac"] as? JsonObject
            attributes.forEach { (key, value) -> if (key != "_session" && (key != "deprac" || deprac == null)) put(key, value) }
            if (deprac != null) put("deprac", buildJsonObject {
                deprac.forEach { (key, value) -> if (key != "vitality" && key != "stress") put(key, value) }
                put("vitality", "$vidaAtual/$vidaBase")
                put("stress", "$sanidadeAtual/$sanidadeBase")
            })
            put("_session", buildJsonObject {
                put("vida_atual", vidaAtual)
                put("vida_base", vidaBase)
                put("sanidade_atual", sanidadeAtual)
                put("sanidade_base", sanidadeBase)
            })
        }
        client.from("characters").update({ set("atributos", nextAttributes) }) {
            filter {
                eq("id", characterId)
                eq("user_id", userId())
            }
        }
    }

    fun currentUserId(): String = userId()

    private fun inviteCode(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return buildString { repeat(8) { append(alphabet.random()) } }
    }

    private fun streamId(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return "cam" + buildString { repeat(18) { append(alphabet.random()) } }
    }
}
