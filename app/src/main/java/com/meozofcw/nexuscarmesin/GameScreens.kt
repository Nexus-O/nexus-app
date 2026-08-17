package com.meozofcw.nexuscarmesin

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.meozofcw.nexuscarmesin.ui.theme.Crimson
import com.meozofcw.nexuscarmesin.ui.theme.Gold
import com.meozofcw.nexuscarmesin.ui.theme.MutedRose
import com.meozofcw.nexuscarmesin.ui.theme.Night
import com.meozofcw.nexuscarmesin.ui.theme.Parchment
import com.meozofcw.nexuscarmesin.ui.theme.Surface
import com.meozofcw.nexuscarmesin.ui.theme.SurfaceRaised
import com.meozofcw.nexuscarmesin.ui.theme.Wine
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.realtime.channel
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

private val systems = listOf(
    "purgatum" to "Purgatum",
    "deprac" to "DEPRAC",
    "ordem" to "Ordem Paranormal",
    "dnd" to "D&D 5e",
    "outro" to "Outro",
)

private val attributesBySystem = mapOf(
    "purgatum" to listOf("Força", "Agilidade", "Vitalidade", "Corrupção"),
    "ordem" to listOf("Força", "Agilidade", "Intelecto", "Presença"),
    "dnd" to listOf("STR", "DEX", "CON", "INT", "WIS", "CHA"),
    "outro" to listOf("Atributo 1", "Atributo 2"),
)

private val classes = listOf("Guerreiro", "Mago", "Ladino", "Clérigo", "Paladino", "Bárbaro", "Druida", "Arqueiro", "Necromante", "Bardo")
private val races = listOf("Humano", "Elfo", "Anão", "Halfling", "Meio-Elfo", "Tiefling", "Draconato", "Gnomo", "Orc", "Aasimar")
private val depracSkills = listOf(
    "Investigação", "Observação", "Percepção", "Rastreamento", "Arrombamento", "Pesquisa",
    "Ocultismo", "Visitantes", "Relíquias", "Contenção", "Combate", "Esgrima", "Pontaria",
    "Furtividade", "Atletismo", "Reflexos", "Resistência", "Primeiros Socorros", "Tecnologia",
    "Mecânica", "Persuasão", "Enganação", "Intimidação", "Empatia", "Liderança", "História",
)

private data class EquipmentDraft(val name: String = "", val quantity: String = "1", val slots: String = "0", val notes: String = "")

private data class CharacterDraft(
    val system: String = "purgatum",
    val name: String = "",
    val characterClass: String = classes.first(),
    val race: String = races.first(),
    val level: String = "1",
    val description: String = "",
    val life: String = "10",
    val sanity: String = "10",
    val attributes: Map<String, String> = emptyMap(),
    val agency: String = "",
    val codename: String = "",
    val agentNumber: String = "",
    val age: String = "",
    val registrationDate: String = "",
    val psychicTalent: String = "",
    val observedTalent: String = "",
    val formation: String = "formed",
    val dominantTalent: String = "",
    val vitality: String = "",
    val condition: String = "",
    val stress: String = "",
    val psychicExposure: String = "",
    val ghostTouchIncidents: String = "",
    val skills: Map<String, Int> = depracSkills.associateWith { 4 },
    val equipment: List<EquipmentDraft> = listOf(
        EquipmentDraft("Rapieira", "1", "2"),
        EquipmentDraft("Lanterna", "1", "1"),
        EquipmentDraft("Kit de sal", "1", "1"),
    ),
)

private enum class MainTab { CHARACTERS, CAMPAIGNS }

@Composable
fun MainTabsScreen() {
    var tab by remember { mutableStateOf(MainTab.CHARACTERS) }
    Column(
        Modifier.fillMaxSize().background(
            Brush.radialGradient(listOf(Color(0xFF350707), Night), radius = 1200f)
        )
    ) {
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp)) {
            Text("NEXUS CARMESIN", color = Parchment, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
            Text("ÁREA DO AVENTUREIRO", color = Crimson, fontSize = 9.sp, letterSpacing = 3.sp)
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth()) {
                MainTabButton("PERSONAGENS", tab == MainTab.CHARACTERS, Modifier.weight(1f)) { tab = MainTab.CHARACTERS }
                Spacer(Modifier.width(8.dp))
                MainTabButton("CAMPANHAS", tab == MainTab.CAMPAIGNS, Modifier.weight(1f)) { tab = MainTab.CAMPAIGNS }
            }
            Spacer(Modifier.height(14.dp))
        }
        when (tab) {
            MainTab.CHARACTERS -> CharactersArea()
            MainTab.CAMPAIGNS -> CampaignsArea()
        }
    }
}

@Composable
private fun MainTabButton(text: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(2.dp),
        colors = ButtonDefaults.buttonColors(containerColor = if (selected) Crimson else SurfaceRaised),
        border = BorderStroke(1.dp, if (selected) Crimson else Wine),
    ) { Text(text, fontSize = 11.sp, letterSpacing = 1.sp) }
}

@Composable
private fun CharactersArea() {
    var createMode by remember { mutableStateOf(false) }
    var refresh by remember { mutableIntStateOf(0) }
    var characters by remember { mutableStateOf<List<CharacterRow>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(refresh) {
        loading = true
        runCatching { GameRepository.characters() }
            .onSuccess { characters = it }
            .onFailure { message = it.message ?: "Não foi possível carregar seus personagens." }
        loading = false
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)) {
        SectionHeading("PERSONAGENS", "Suas fichas ficam reunidas aqui.")
        Row(Modifier.fillMaxWidth()) {
            SubTab("MEUS PERSONAGENS", !createMode, Modifier.weight(1f)) { createMode = false }
            Spacer(Modifier.width(8.dp))
            SubTab("CRIAR", createMode, Modifier.weight(1f)) { createMode = true }
        }
        Spacer(Modifier.height(18.dp))
        if (message != null) Notice(message!!)
        if (createMode) {
            CharacterCreationForm {
                refresh += 1
                createMode = false
                message = "Personagem criado com sucesso."
            }
        } else if (loading) {
            LoadingBlock("CARREGANDO PERSONAGENS")
        } else if (characters.isEmpty()) {
            EmptyBlock("Nenhum personagem criado ainda.")
        } else {
            characters.forEach { CharacterCard(it); Spacer(Modifier.height(12.dp)) }
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun CharacterCreationForm(onCreated: () -> Unit) {
    var draft by remember { mutableStateOf(CharacterDraft()) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column {
        FormSection("01 // SISTEMA")
        ChoiceScroller(systems.map { it.second }, systems.first { it.first == draft.system }.second) { label ->
            draft = draft.copy(system = systems.first { it.second == label }.first, attributes = emptyMap())
        }
        Spacer(Modifier.height(18.dp))
        FormSection("02 // IDENTIDADE")
        GameField("Nome do personagem", draft.name) { draft = draft.copy(name = it) }

        if (draft.system == "deprac") {
            GameField("Agência / Afiliação", draft.agency) { draft = draft.copy(agency = it) }
            GameField("Codinome", draft.codename) { draft = draft.copy(codename = it) }
            GameField("Número do agente", draft.agentNumber) { draft = draft.copy(agentNumber = it) }
            GameField("Idade", draft.age) { draft = draft.copy(age = it) }
            GameField("Data de registro", draft.registrationDate) { draft = draft.copy(registrationDate = it) }
            FormSection("03 // TALENTO PSÍQUICO")
            ChoiceScroller(listOf("Nenhum", "Visão", "Audição", "Tato"), draft.psychicTalent.ifBlank { "Nenhum" }) {
                draft = draft.copy(psychicTalent = if (it == "Nenhum") "" else it)
            }
            GameField("Talento observado", draft.observedTalent) { draft = draft.copy(observedTalent = it) }
            FormSection("04 // ESTADO OPERACIONAL")
            GameField("Vitalidade", draft.vitality) { draft = draft.copy(vitality = it) }
            GameField("Condição atual", draft.condition) { draft = draft.copy(condition = it) }
            GameField("Estresse / Sanidade", draft.stress) { draft = draft.copy(stress = it) }
            GameField("Exposição psíquica", draft.psychicExposure) { draft = draft.copy(psychicExposure = it) }
            GameField("Incidentes de ghost-touch", draft.ghostTouchIncidents) { draft = draft.copy(ghostTouchIncidents = it) }
            FormSection("05 // COMPETÊNCIAS E TREINAMENTO")
            ChoiceScroller(listOf("Agente formado", "Incompleto / Prodígio"), if (draft.formation == "formed") "Agente formado" else "Incompleto / Prodígio") {
                draft = draft.copy(formation = if (it == "Agente formado") "formed" else "incomplete")
            }
            if (draft.formation == "incomplete") {
                ChoiceScroller(listOf("Visão", "Audição", "Tato"), draft.dominantTalent.ifBlank { "Visão" }) { draft = draft.copy(dominantTalent = it) }
            }
            Spacer(Modifier.height(8.dp))
            depracSkills.forEach { skill ->
                SkillDiceRow(skill, draft.skills[skill] ?: 4) { die -> draft = draft.copy(skills = draft.skills + (skill to die)) }
            }
            FormSection("06 // EQUIPAMENTO AUTORIZADO")
            draft.equipment.forEachIndexed { index, item ->
                CardBlock {
                    GameField("Item", item.name) { value -> draft = draft.copy(equipment = draft.equipment.replace(index, item.copy(name = value))) }
                    GameField("Quantidade", item.quantity) { value -> draft = draft.copy(equipment = draft.equipment.replace(index, item.copy(quantity = value))) }
                    GameField("Espaços", item.slots) { value -> draft = draft.copy(equipment = draft.equipment.replace(index, item.copy(slots = value))) }
                    GameField("Condição / observações", item.notes) { value -> draft = draft.copy(equipment = draft.equipment.replace(index, item.copy(notes = value))) }
                }
                Spacer(Modifier.height(8.dp))
            }
            SecondaryButton("+ ADICIONAR ITEM") { draft = draft.copy(equipment = draft.equipment + EquipmentDraft()) }
        } else {
            Text("CLASSE", color = MutedRose, fontSize = 10.sp, letterSpacing = 1.sp)
            ChoiceScroller(classes, draft.characterClass) { draft = draft.copy(characterClass = it) }
            Spacer(Modifier.height(10.dp))
            Text("RAÇA", color = MutedRose, fontSize = 10.sp, letterSpacing = 1.sp)
            ChoiceScroller(races, draft.race) { draft = draft.copy(race = it) }
            GameField("Nível", draft.level) { draft = draft.copy(level = it) }
            FormSection("03 // ATRIBUTOS")
            attributesBySystem[draft.system].orEmpty().forEach { attribute ->
                GameField(attribute, draft.attributes[attribute].orEmpty()) { value -> draft = draft.copy(attributes = draft.attributes + (attribute to value)) }
            }
        }

        FormSection("07 // RECURSOS E HISTÓRIA")
        GameField("Vida base", draft.life) { draft = draft.copy(life = it) }
        GameField("Sanidade base", draft.sanity) { draft = draft.copy(sanity = it) }
        GameField("História / Descrição", draft.description, minLines = 4) { draft = draft.copy(description = it) }
        if (error != null) Notice(error!!)
        Spacer(Modifier.height(12.dp))
        PrimaryAction("FORJAR PERSONAGEM", saving) {
            if (draft.name.isBlank()) {
                error = "Informe o nome do personagem."
            } else scope.launch {
                saving = true
                error = null
                runCatching {
                    GameRepository.createCharacter(
                        NewCharacter(
                            userId = GameRepository.currentUserId(),
                            nome = draft.name.trim(),
                            classe = if (draft.system == "deprac") draft.agency else draft.characterClass,
                            raca = if (draft.system == "deprac") "Agente" else draft.race,
                            nivel = draft.level.toIntOrNull()?.coerceIn(1, 99) ?: 1,
                            descricao = draft.description.trim(),
                            avatar = "avatarMago",
                            sistema = draft.system,
                            atributos = draft.toAttributes(),
                        )
                    )
                }.onSuccess { onCreated() }.onFailure { error = it.message ?: "Não foi possível criar o personagem." }
                saving = false
            }
        }
    }
}

@Composable
private fun CampaignsArea() {
    var mode by remember { mutableStateOf("list") }
    var selected by remember { mutableStateOf<CampaignRow?>(null) }
    var campaigns by remember { mutableStateOf<List<CampaignRow>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var refresh by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(refresh) {
        loading = true
        runCatching { GameRepository.campaigns() }
            .onSuccess { campaigns = it }
            .onFailure { message = it.message ?: "Não foi possível carregar as campanhas." }
        loading = false
    }

    if (selected != null) {
        CampaignDetail(selected!!, onBack = { selected = null }, onChanged = { refresh += 1 })
        return
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)) {
        SectionHeading("CAMPANHAS", "Crie uma mesa ou entre usando um convite.")
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            SubTab("MINHAS", mode == "list", Modifier.width(110.dp)) { mode = "list" }
            Spacer(Modifier.width(8.dp))
            SubTab("CRIAR", mode == "create", Modifier.width(100.dp)) { mode = "create" }
            Spacer(Modifier.width(8.dp))
            SubTab("ENTRAR", mode == "join", Modifier.width(100.dp)) { mode = "join" }
        }
        Spacer(Modifier.height(18.dp))
        if (message != null) Notice(message!!)
        when (mode) {
            "create" -> CreateCampaignForm {
                message = "Campanha criada com sucesso."
                refresh += 1
                mode = "list"
            }
            "join" -> JoinCampaignForm { campaignId ->
                refresh += 1
                val campaign = runCatching { GameRepository.campaigns().firstOrNull { it.id == campaignId } }.getOrNull()
                if (campaign != null) selected = campaign else mode = "list"
            }
            else -> if (loading) LoadingBlock("CARREGANDO CAMPANHAS") else if (campaigns.isEmpty()) EmptyBlock("Nenhuma campanha por aqui ainda.") else campaigns.forEach { campaign ->
                CampaignCard(campaign) { selected = campaign }
                Spacer(Modifier.height(12.dp))
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun CreateCampaignForm(onCreated: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var system by remember { mutableStateOf("purgatum") }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    FormSection("NOVA MESA")
    GameField("Nome da campanha", name) { name = it }
    Text("SISTEMA", color = MutedRose, fontSize = 10.sp, letterSpacing = 1.sp)
    ChoiceScroller(systems.map { it.second }, systems.first { it.first == system }.second) { label -> system = systems.first { it.second == label }.first }
    GameField("Descrição", description, minLines = 4) { description = it }
    if (error != null) Notice(error!!)
    PrimaryAction("CRIAR E GERAR CONVITE", saving) {
        if (name.isBlank()) error = "Dê um nome para a campanha." else scope.launch {
            saving = true
            runCatching { GameRepository.createCampaign(name, description, system) }
                .onSuccess { onCreated() }
                .onFailure { error = it.message ?: "Não foi possível criar a campanha." }
            saving = false
        }
    }
}

@Composable
private fun JoinCampaignForm(onJoined: suspend (String) -> Unit) {
    var code by remember { mutableStateOf("") }
    var joining by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    FormSection("ENTRAR POR CÓDIGO")
    Text("Depois de entrar, escolha um personagem compatível e acesse as sessões dentro da campanha.", color = MutedRose, fontFamily = FontFamily.Serif)
    GameField("Código de convite", code) { code = it.uppercase().take(8) }
    if (error != null) Notice(error!!)
    PrimaryAction("ENTRAR NA CAMPANHA", joining) {
        if (code.isBlank()) error = "Informe o código da campanha." else scope.launch {
            joining = true
            runCatching { GameRepository.joinCampaign(code) }
                .onSuccess { onJoined(it) }
                .onFailure { error = it.message ?: "Código inválido ou campanha indisponível." }
            joining = false
        }
    }
}

@Composable
private fun CampaignDetail(campaign: CampaignRow, onBack: () -> Unit, onChanged: () -> Unit) {
    var sessions by remember { mutableStateOf<List<CampaignSessionRow>>(emptyList()) }
    var characters by remember { mutableStateOf<List<CharacterRow>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var enteredSession by remember { mutableStateOf<CampaignSessionRow?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var refresh by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(campaign.id, refresh) {
        loading = true
        runCatching {
            sessions = GameRepository.sessions(campaign.id)
            characters = GameRepository.characters().filter { it.sistema == campaign.system }
        }.onFailure { message = it.message ?: "Não foi possível abrir a campanha." }
        loading = false
    }

    val linked = characters.firstOrNull { it.campaignId == campaign.id }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)) {
        Text("← TODAS AS CAMPANHAS", color = MutedRose, fontSize = 11.sp, modifier = Modifier.clickable(onClick = onBack))
        Spacer(Modifier.height(22.dp))
        Text(systemLabel(campaign.system).uppercase(), color = Gold, fontSize = 10.sp, letterSpacing = 2.sp)
        Text(campaign.name, color = Parchment, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 29.sp)
        Text(campaign.description.ifBlank { "Sem descrição registrada." }, color = MutedRose, fontFamily = FontFamily.Serif)
        Spacer(Modifier.height(18.dp))
        if (enteredSession != null && linked != null) {
            SessionInsideCampaign(enteredSession!!, linked) { enteredSession = null }
            return@Column
        }
        if (message != null) Notice(message!!)
        FormSection("PERSONAGEM DA CAMPANHA")
        if (linked != null) {
            CharacterCard(linked)
        } else if (characters.isEmpty()) {
            EmptyBlock("Você não possui personagem compatível com ${systemLabel(campaign.system)}.")
        } else {
            Text("Escolha uma ficha para esta mesa:", color = MutedRose, fontFamily = FontFamily.Serif)
            Spacer(Modifier.height(8.dp))
            characters.forEach { character ->
                CardBlock(Modifier.clickable {
                    scope.launch {
                        runCatching { GameRepository.linkCharacter(character.id, campaign.id) }
                            .onSuccess { message = "${character.nome} foi vinculado à campanha."; refresh += 1; onChanged() }
                            .onFailure { message = it.message }
                    }
                }) { Text(character.nome, color = Parchment, fontWeight = FontWeight.Bold); Text("Usar este personagem", color = Crimson, fontSize = 12.sp) }
                Spacer(Modifier.height(8.dp))
            }
        }
        FormSection("SESSÕES DA CAMPANHA")
        if (loading) LoadingBlock("CARREGANDO SESSÕES") else if (sessions.isEmpty()) EmptyBlock("Nenhuma sessão aberta nesta campanha.") else sessions.forEach { session ->
            CardBlock {
                Text(if (session.status == "live") "SESSÃO AO VIVO" else "SESSÃO EM ${session.status.uppercase()}", color = if (session.status == "live") Crimson else Gold, fontSize = 11.sp, letterSpacing = 1.sp)
                Text("Sala ${session.roomKey.take(8)}", color = Parchment, fontFamily = FontFamily.Serif, fontSize = 19.sp)
                Spacer(Modifier.height(10.dp))
                SecondaryButton("ENTRAR NA SESSÃO") {
                    if (linked == null) message = "Vincule um personagem antes de entrar na sessão."
                    else enteredSession = session
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(32.dp))
    }
}

private enum class SessionTab { CAMERA, TABLE, SHEET }

@Composable
private fun SessionInsideCampaign(session: CampaignSessionRow, character: CharacterRow, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var streamId by remember(session.id) { mutableStateOf<String?>(null) }
    var selectedTab by remember(session.id) { mutableStateOf(SessionTab.TABLE) }
    var joining by remember(session.id) { mutableStateOf(false) }
    var error by remember(session.id) { mutableStateOf<String?>(null) }
    var cameraHidden by remember(session.id) { mutableStateOf(false) }
    var microphoneMuted by remember(session.id) { mutableStateOf(false) }
    var publisher by remember(session.id) { mutableStateOf<WebView?>(null) }
    var stageChannel by remember(session.id) { mutableStateOf<RealtimeChannel?>(null) }
    var roster by remember(session.id) { mutableStateOf<List<StageMemberRow>>(emptyList()) }
    var sheet by remember(session.id) { mutableStateOf<SessionCharacterSheetRow?>(null) }
    val joinedAt = remember(session.id) { System.currentTimeMillis() }

    fun enter(withCamera: Boolean) {
        scope.launch {
            joining = true
            error = null
            runCatching { GameRepository.joinSession(session.id, character.id) }
                .onSuccess {
                    streamId = it
                    cameraHidden = !withCamera
                    microphoneMuted = !withCamera
                    selectedTab = if (withCamera) SessionTab.CAMERA else SessionTab.TABLE
                }
                .onFailure { error = it.message ?: "Não foi possível entrar na sessão." }
            joining = false
        }
    }

    val cameraPermissions = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        if (result[Manifest.permission.CAMERA] == true && result[Manifest.permission.RECORD_AUDIO] == true) {
            if (streamId == null) enter(true) else {
                cameraHidden = false
                microphoneMuted = false
                selectedTab = SessionTab.CAMERA
            }
        }
        else error = "Câmera ou microfone não foram autorizados. Você ainda pode entrar sem câmera."
    }

    fun requestCameraEntry() {
        val cameraGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        val microphoneGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (cameraGranted && microphoneGranted) {
            if (streamId == null) enter(true) else {
                cameraHidden = false
                microphoneMuted = false
                selectedTab = SessionTab.CAMERA
            }
        }
        else cameraPermissions.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
    }

    LaunchedEffect(streamId) {
        val activeStream = streamId ?: return@LaunchedEffect
        val channel = NexusSupabase.client.channel("campaign-stage-${session.id}") {
            presence { key = GameRepository.currentUserId() }
        }
        stageChannel = channel
        try {
            channel.subscribe(blockUntilSubscribed = true)
            channel.track(stagePresence(character, sheet, activeStream, cameraHidden, microphoneMuted, joinedAt))
            awaitCancellation()
        } finally {
            withContext(NonCancellable) {
                runCatching { channel.untrack() }
                runCatching { channel.unsubscribe() }
                runCatching { GameRepository.leaveSession(session.id) }
            }
            stageChannel = null
        }
    }

    LaunchedEffect(stageChannel, sheet, cameraHidden, microphoneMuted) {
        val activeChannel = stageChannel ?: return@LaunchedEffect
        val activeStream = streamId ?: return@LaunchedEffect
        runCatching { activeChannel.track(stagePresence(character, sheet, activeStream, cameraHidden, microphoneMuted, joinedAt)) }
    }

    LaunchedEffect(streamId) {
        if (streamId == null) return@LaunchedEffect
        runCatching { GameRepository.sessionSheet(session.id, character.id) }
            .onSuccess { sheet = it }
            .onFailure { error = it.message ?: "Não foi possível abrir a ficha da sessão." }
        while (true) {
            runCatching { GameRepository.stageRoster(session.id) }.onSuccess { roster = it }
            delay(3_000)
        }
    }

    CardBlock {
        Text("SESSÃO DA CAMPANHA", color = Crimson, fontSize = 10.sp, letterSpacing = 2.sp)
        Text("Sala ${session.roomKey.take(8)}", color = Parchment, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 25.sp)
        Text(if (session.status == "live") "AO VIVO" else "SALA EM ${session.status.uppercase()}", color = if (session.status == "live") Crimson else Gold, fontSize = 11.sp)
        if (streamId == null) {
            Spacer(Modifier.height(12.dp))
            Text("Entre com a câmera do celular ou acompanhe somente a mesa. Sua ficha será vinculada automaticamente.", color = MutedRose, fontFamily = FontFamily.Serif)
            Spacer(Modifier.height(14.dp))
            PrimaryAction("ENTRAR COM CÂMERA E MICROFONE", joining, ::requestCameraEntry)
            Spacer(Modifier.height(8.dp))
            SecondaryButton("ENTRAR SEM CÂMERA") { enter(false) }
        }
        if (error != null) {
            Spacer(Modifier.height(12.dp))
            Notice(error!!)
        }
        if (streamId != null) {
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SubTab("CÂMERA", selectedTab == SessionTab.CAMERA, Modifier.weight(1f)) { selectedTab = SessionTab.CAMERA }
                SubTab("MESA", selectedTab == SessionTab.TABLE, Modifier.weight(1f)) { selectedTab = SessionTab.TABLE }
                SubTab("FICHA", selectedTab == SessionTab.SHEET, Modifier.weight(1f)) { selectedTab = SessionTab.SHEET }
            }
            Spacer(Modifier.height(12.dp))
            when (selectedTab) {
                SessionTab.CAMERA -> {
                    if (cameraHidden && publisher == null) {
                        EmptyBlock("Você entrou sem câmera. Use o botão abaixo para ativar a transmissão.")
                        Spacer(Modifier.height(8.dp))
                        SecondaryButton("ATIVAR CÂMERA") { requestCameraEntry() }
                    } else {
                        SessionWebView(
                            url = cameraPublisherUrl(requireNotNull(streamId)),
                            publisher = true,
                            onCreated = { publisher = it },
                            onLoaded = {
                                it.evaluateJavascript("window.postMessage({camera:${!cameraHidden}}, 'https://vdo.ninja')", null)
                                it.evaluateJavascript("window.postMessage({mic:${!microphoneMuted}}, 'https://vdo.ninja')", null)
                            },
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SessionControl(if (cameraHidden) "MOSTRAR CÂMERA" else "OCULTAR CÂMERA", Modifier.weight(1f)) {
                                cameraHidden = !cameraHidden
                                publisher?.evaluateJavascript("window.postMessage({camera:${!cameraHidden}}, 'https://vdo.ninja')", null)
                            }
                            SessionControl(if (microphoneMuted) "ATIVAR MICROFONE" else "MUTAR MICROFONE", Modifier.weight(1f)) {
                                microphoneMuted = !microphoneMuted
                                publisher?.evaluateJavascript("window.postMessage({mic:${!microphoneMuted}}, 'https://vdo.ninja')", null)
                            }
                        }
                    }
                }
                SessionTab.TABLE -> SessionStage(session, roster)
                SessionTab.SHEET -> SessionSheet(session, sheet) { saved -> sheet = sheet?.copy(
                    vidaAtual = saved.vidaAtual,
                    vidaBase = saved.vidaBase,
                    sanidadeAtual = saved.sanidadeAtual,
                    sanidadeBase = saved.sanidadeBase,
                ) }
            }
        }
        Spacer(Modifier.height(16.dp))
        SecondaryButton("← VOLTAR À CAMPANHA", onBack)
    }
}

@Composable
private fun SessionStage(session: CampaignSessionRow, roster: List<StageMemberRow>) {
    val tabletopStream = session.layout["tabletop_stream_id"]?.jsonPrimitive?.contentOrNull
    var selectedStream by remember(session.id, tabletopStream, roster) { mutableStateOf(tabletopStream ?: roster.firstOrNull()?.streamId) }
    if (selectedStream == null) {
        EmptyBlock("A transmissão da mesa ainda não foi conectada pelo mestre.")
        return
    }
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (tabletopStream != null) SessionControl("MESA", Modifier.width(92.dp)) { selectedStream = tabletopStream }
        roster.forEach { member ->
            SessionControl((member.nome ?: "JOGADOR").uppercase().take(16), Modifier.width(118.dp)) { selectedStream = member.streamId }
        }
    }
    Spacer(Modifier.height(8.dp))
    SessionWebView(viewerUrl(requireNotNull(selectedStream)), publisher = false)
}

@Composable
private fun SessionSheet(
    session: CampaignSessionRow,
    sheet: SessionCharacterSheetRow?,
    onSaved: (SessionVitalsRow) -> Unit,
) {
    if (sheet == null) {
        LoadingBlock("ABRINDO FICHA")
        return
    }
    var vidaAtual by remember(sheet.id, sheet.vidaAtual) { mutableIntStateOf(sheet.vidaAtual) }
    var sanidadeAtual by remember(sheet.id, sheet.sanidadeAtual) { mutableIntStateOf(sheet.sanidadeAtual) }
    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Text(sheet.nome, color = Parchment, fontFamily = FontFamily.Serif, fontSize = 23.sp, fontWeight = FontWeight.Bold)
    Text("${sheet.classe.ifBlank { "Sem classe" }} · ${sheet.raca.ifBlank { "Sem raça" }} · Nível ${sheet.nivel}", color = MutedRose, fontSize = 12.sp)
    Spacer(Modifier.height(14.dp))
    VitalControl("VIDA", vidaAtual, sheet.vidaBase, Color(0xFFB73232), onChange = { vidaAtual = (vidaAtual + it).coerceIn(0, sheet.vidaBase) })
    Spacer(Modifier.height(10.dp))
    VitalControl("SANIDADE", sanidadeAtual, sheet.sanidadeBase, Color(0xFF6B5FC7), onChange = { sanidadeAtual = (sanidadeAtual + it).coerceIn(0, sheet.sanidadeBase) })
    if (sheet.descricao.isNotBlank()) {
        Spacer(Modifier.height(12.dp))
        Text(sheet.descricao, color = MutedRose, fontFamily = FontFamily.Serif)
    }
    if (message != null) {
        Spacer(Modifier.height(10.dp))
        Notice(message!!)
    }
    Spacer(Modifier.height(12.dp))
    PrimaryAction("SALVAR VIDA E SANIDADE", saving) {
        scope.launch {
            saving = true
            message = null
            runCatching {
                GameRepository.updateSessionVitals(
                    session.id,
                    sheet.id,
                    vidaAtual,
                    sheet.vidaBase,
                    sanidadeAtual,
                    sheet.sanidadeBase,
                )
            }.onSuccess {
                vidaAtual = it.vidaAtual
                sanidadeAtual = it.sanidadeAtual
                onSaved(it)
                message = "Ficha atualizada na sessão."
            }.onFailure { message = it.message ?: "Não foi possível salvar a ficha." }
            saving = false
        }
    }
}

@Composable
private fun VitalControl(label: String, current: Int, maximum: Int, color: Color, onChange: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().border(1.dp, color).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(label, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        SessionControl("−", Modifier.width(42.dp)) { onChange(-1) }
        Text("$current / $maximum", color = Parchment, fontFamily = FontFamily.Serif, fontSize = 18.sp)
        SessionControl("+", Modifier.width(42.dp)) { onChange(1) }
    }
}

@Composable
private fun SessionControl(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(2.dp),
        colors = ButtonDefaults.buttonColors(containerColor = SurfaceRaised),
        border = BorderStroke(1.dp, Wine),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp),
    ) { Text(text, color = Parchment, fontSize = 9.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) }
}

@Composable
private fun SessionWebView(
    url: String,
    publisher: Boolean,
    onCreated: (WebView) -> Unit = {},
    onLoaded: (WebView) -> Unit = {},
) {
    var webView by remember(url) { mutableStateOf<WebView?>(null) }
    DisposableEffect(url) {
        onDispose {
            webView?.stopLoading()
            webView?.destroy()
            webView = null
        }
    }
    AndroidView(
        modifier = Modifier.fillMaxWidth().height(300.dp).background(Color.Black).border(1.dp, Wine),
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView, url: String?) {
                        onLoaded(view)
                    }
                }
                webChromeClient = object : WebChromeClient() {
                    override fun onPermissionRequest(request: PermissionRequest) {
                        if (!publisher) return request.deny()
                        val allowed = request.resources.filter {
                            it == PermissionRequest.RESOURCE_VIDEO_CAPTURE || it == PermissionRequest.RESOURCE_AUDIO_CAPTURE
                        }.toTypedArray()
                        if (allowed.isEmpty()) request.deny() else request.grant(allowed)
                    }
                }
                loadUrl(url)
                webView = this
                onCreated(this)
            }
        },
        update = { if (it.url != url) it.loadUrl(url) },
    )
}

private fun cameraPublisherUrl(streamId: String) = "https://vdo.ninja/?push=${Uri.encode(streamId)}&webcam&autostart&cleanoutput&hidemenu&nocontrols&nofileshare&nohangupbutton&autohide&darkmode"

private fun viewerUrl(streamId: String) = "https://vdo.ninja/?view=${Uri.encode(streamId)}&cleanviewer&nocontrols&autoplay&transparent"

private fun stagePresence(
    character: CharacterRow,
    sheet: SessionCharacterSheetRow?,
    streamId: String,
    cameraHidden: Boolean,
    microphoneMuted: Boolean,
    joinedAt: Long,
) = buildJsonObject {
    val sessionStats = character.atributos["_session"] as? kotlinx.serialization.json.JsonObject
    val vidaAtual = sheet?.vidaAtual ?: sessionStats?.get("vida_atual")?.jsonPrimitive?.intOrNull ?: 10
    val vidaBase = sheet?.vidaBase ?: sessionStats?.get("vida_base")?.jsonPrimitive?.intOrNull ?: 10
    val sanidadeAtual = sheet?.sanidadeAtual ?: sessionStats?.get("sanidade_atual")?.jsonPrimitive?.intOrNull ?: 10
    val sanidadeBase = sheet?.sanidadeBase ?: sessionStats?.get("sanidade_base")?.jsonPrimitive?.intOrNull ?: 10
    put("user_id", GameRepository.currentUserId())
    put("stream_id", streamId)
    put("nome", character.nome)
    put("avatar", character.avatar)
    character.fotoUrl?.let { put("foto_url", it) }
    put("vida", "$vidaAtual/$vidaBase")
    put("sanidade", "$sanidadeAtual/$sanidadeBase")
    put("joined_at", joinedAt)
    put("camera_hidden", cameraHidden)
    put("microphone_muted", microphoneMuted)
}

@Composable
private fun CharacterCard(character: CharacterRow) {
    CardBlock {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(50.dp).border(1.dp, Crimson, RoundedCornerShape(2.dp)), contentAlignment = Alignment.Center) {
                Text(character.nome.take(1).uppercase(), color = Crimson, fontFamily = FontFamily.Serif, fontSize = 23.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(character.nome, color = Parchment, fontFamily = FontFamily.Serif, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("${systemLabel(character.sistema)} · ${character.classe.ifBlank { "Sem classe" }} · Nível ${character.nivel}", color = MutedRose, fontSize = 12.sp)
                if (character.campaignId != null) Text("Vinculado a uma campanha", color = Gold, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun CampaignCard(campaign: CampaignRow, onOpen: () -> Unit) {
    CardBlock(Modifier.clickable(onClick = onOpen)) {
        Text(systemLabel(campaign.system).uppercase(), color = Gold, fontSize = 10.sp, letterSpacing = 2.sp)
        Text(campaign.name, color = Parchment, fontFamily = FontFamily.Serif, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(campaign.description.ifBlank { "Sem descrição registrada." }, color = MutedRose, fontFamily = FontFamily.Serif)
        if (campaign.inviteCode != null) Text("Convite: ${campaign.inviteCode}", color = Crimson, fontSize = 12.sp, letterSpacing = 1.sp)
        Spacer(Modifier.height(8.dp))
        Text("ABRIR CAMPANHA →", color = Parchment, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

private fun CharacterDraft.toAttributes() = buildJsonObject {
    if (system == "deprac") {
        put("deprac", buildJsonObject {
            put("agency", agency); put("codename", codename); put("agentNumber", agentNumber)
            put("age", age); put("registrationDate", registrationDate); put("psychicTalent", psychicTalent)
            put("observedTalent", observedTalent); put("formation", formation); put("dominantTalent", dominantTalent)
            put("vitality", vitality.ifBlank { "$life/$life" }); put("condition", condition)
            put("stress", stress.ifBlank { "$sanity/$sanity" }); put("psychicExposure", psychicExposure)
            put("ghostTouchIncidents", ghostTouchIncidents)
            put("skills", buildJsonObject { skills.forEach { (skill, die) -> put(skill, die) } })
            put("equipment", buildJsonArray { equipment.forEach { item -> add(buildJsonObject { put("name", item.name); put("quantity", item.quantity); put("slots", item.slots.toIntOrNull() ?: 0); put("notes", item.notes) }) } })
        })
    } else attributes.forEach { (name, value) -> put(name, value.toIntOrNull() ?: 0) }
    put("_session", buildJsonObject {
        put("vida_atual", life.toIntOrNull() ?: 10); put("vida_base", life.toIntOrNull() ?: 10)
        put("sanidade_atual", sanity.toIntOrNull() ?: 10); put("sanidade_base", sanity.toIntOrNull() ?: 10)
    })
}

private fun List<EquipmentDraft>.replace(index: Int, value: EquipmentDraft) = mapIndexed { itemIndex, item -> if (itemIndex == index) value else item }
private fun systemLabel(value: String) = systems.firstOrNull { it.first == value }?.second ?: value

@Composable private fun SectionHeading(title: String, subtitle: String) { Text(title, color = Parchment, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 28.sp); Text(subtitle, color = MutedRose, fontFamily = FontFamily.Serif); Spacer(Modifier.height(18.dp)) }
@Composable private fun FormSection(title: String) { Spacer(Modifier.height(18.dp)); Text(title, color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp); Spacer(Modifier.height(10.dp)) }
@Composable private fun SubTab(text: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) { Button(onClick = onClick, modifier = modifier.height(40.dp), shape = RoundedCornerShape(2.dp), colors = ButtonDefaults.buttonColors(containerColor = if (selected) Wine else Color.Transparent), border = BorderStroke(1.dp, if (selected) Crimson else Wine)) { Text(text, fontSize = 10.sp) } }

@Composable
private fun ChoiceScroller(options: List<String>, selected: String, onSelected: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
        options.forEach { option ->
            Button(onClick = { onSelected(option) }, shape = RoundedCornerShape(2.dp), colors = ButtonDefaults.buttonColors(containerColor = if (option == selected) Crimson else SurfaceRaised), border = BorderStroke(1.dp, if (option == selected) Crimson else Wine), modifier = Modifier.padding(end = 7.dp)) { Text(option, fontSize = 11.sp) }
        }
    }
}

@Composable
private fun SkillDiceRow(skill: String, selected: Int, onSelected: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(skill, color = Parchment, fontSize = 13.sp, modifier = Modifier.weight(1f))
        listOf(4, 6, 8, 10).forEach { die -> Text("d$die", color = if (die == selected) Parchment else MutedRose, fontSize = 11.sp, modifier = Modifier.padding(3.dp).border(1.dp, if (die == selected) Crimson else Wine).clickable { onSelected(die) }.padding(6.dp)) }
    }
}

@Composable
private fun GameField(label: String, value: String, minLines: Int = 1, onValueChange: (String) -> Unit) {
    OutlinedTextField(value = value, onValueChange = onValueChange, label = { Text(label) }, modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp), minLines = minLines, maxLines = if (minLines > 1) 7 else 1, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Crimson, unfocusedBorderColor = Wine, focusedLabelColor = Crimson, unfocusedLabelColor = MutedRose, focusedTextColor = Parchment, unfocusedTextColor = Parchment, cursorColor = Crimson))
}

@Composable
private fun CardBlock(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier.fillMaxWidth(), shape = RoundedCornerShape(3.dp), colors = CardDefaults.cardColors(containerColor = Surface.copy(alpha = .96f)), border = BorderStroke(1.dp, Wine)) { Column(Modifier.padding(16.dp), content = content) }
}

@Composable private fun PrimaryAction(text: String, loading: Boolean, onClick: () -> Unit) { Button(onClick = onClick, enabled = !loading, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(2.dp), colors = ButtonDefaults.buttonColors(containerColor = Crimson)) { if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Parchment, strokeWidth = 2.dp) else Text(text, fontWeight = FontWeight.Bold, letterSpacing = 1.sp) } }
@Composable private fun SecondaryButton(text: String, onClick: () -> Unit) { Button(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(2.dp), colors = ButtonDefaults.buttonColors(containerColor = SurfaceRaised), border = BorderStroke(1.dp, Crimson)) { Text(text, color = Parchment, fontSize = 11.sp, fontWeight = FontWeight.Bold) } }
@Composable private fun Notice(text: String) { Text(text, color = Parchment, modifier = Modifier.fillMaxWidth().background(Color(0x443F0909)).border(1.dp, Wine).padding(12.dp), fontFamily = FontFamily.Serif) }
@Composable private fun EmptyBlock(text: String) { Text(text, color = MutedRose, modifier = Modifier.fillMaxWidth().border(1.dp, Wine).padding(28.dp), textAlign = TextAlign.Center, fontFamily = FontFamily.Serif) }
@Composable private fun LoadingBlock(text: String) { Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) { CircularProgressIndicator(color = Crimson); Spacer(Modifier.height(10.dp)); Text(text, color = MutedRose, fontSize = 10.sp, letterSpacing = 2.sp) } }
