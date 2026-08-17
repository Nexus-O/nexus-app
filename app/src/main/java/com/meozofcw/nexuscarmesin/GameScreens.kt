package com.meozofcw.nexuscarmesin

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import android.webkit.ConsoleMessage
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import io.github.jan.supabase.realtime.currentPresences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import java.net.URL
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
        Modifier
            .fillMaxSize()
            .background(Brush.radialGradient(listOf(Color(0xFF350707), Night), radius = 1200f))
            .systemBarsPadding()
    ) {
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp)) {
            NexusBrandHeader()
            Spacer(Modifier.height(12.dp))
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
private fun NexusBrandHeader() {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(62.dp)
                .background(Brush.radialGradient(listOf(Color(0x553F0000), Color.Transparent)), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.logo),
                contentDescription = "Logo Nexus Carmesin",
                modifier = Modifier.fillMaxSize().clip(CircleShape),
                contentScale = ContentScale.Crop,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("N E X U S", color = Parchment, fontFamily = FontFamily.Serif, fontSize = 18.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
            Text("C A R M E S I N", color = Parchment.copy(alpha = .88f), fontFamily = FontFamily.Serif, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(Modifier.height(3.dp))
            Text("ÁREA DO AVENTUREIRO", color = Crimson, fontSize = 8.sp, letterSpacing = 3.sp)
        }
    }
    Spacer(Modifier.height(8.dp))
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Brush.horizontalGradient(listOf(Color.Transparent, Wine, Crimson.copy(alpha = .65f), Wine, Color.Transparent)))
    )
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
            SessionInsideCampaign(enteredSession!!, linked, campaign.ownerId) { enteredSession = null }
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
private fun SessionInsideCampaign(session: CampaignSessionRow, character: CharacterRow, masterUserId: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()
    var streamId by remember(session.id) { mutableStateOf<String?>(null) }
    var selectedTab by remember(session.id) { mutableStateOf(SessionTab.TABLE) }
    var joining by remember(session.id) { mutableStateOf(false) }
    var error by remember(session.id) { mutableStateOf<String?>(null) }
    var cameraHidden by remember(session.id) { mutableStateOf(false) }
    var microphoneMuted by remember(session.id) { mutableStateOf(false) }
    var cameraEnabled by remember(session.id) { mutableStateOf(false) }
    var publisher by remember(session.id) { mutableStateOf<WebView?>(null) }
    var stageChannel by remember(session.id) { mutableStateOf<RealtimeChannel?>(null) }
    var roster by remember(session.id) { mutableStateOf<List<StageMemberRow>>(emptyList()) }
    var sheet by remember(session.id) { mutableStateOf<SessionCharacterSheetRow?>(null) }
    var activeSession by remember(session.id) { mutableStateOf(session) }
    var tableFullscreen by remember(session.id) { mutableStateOf(false) }
    var sheetFullscreen by remember(session.id) { mutableStateOf(false) }
    val sheetScroll = rememberScrollState()
    val joinedAt = remember(session.id) { System.currentTimeMillis() }
    val currentUserId = remember { GameRepository.currentUserId() }

    DisposableEffect(activity) {
        val previousOrientation = activity?.requestedOrientation
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        onDispose {
            if (previousOrientation != null) activity.requestedOrientation = previousOrientation
        }
    }

    fun enter(withCamera: Boolean) {
        scope.launch {
            joining = true
            error = null
            runCatching { GameRepository.joinSession(session.id, character.id) }
                .onSuccess {
                    streamId = it
                    cameraEnabled = withCamera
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
                cameraEnabled = true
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
                cameraEnabled = true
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
            var persisted = emptyList<StageMemberRow>()
            var pollIndex = 0
            while (true) {
                val present = runCatching { channel.currentPresences<StageMemberRow>() }.getOrDefault(emptyList())
                    .filter { it.streamId.isNotBlank() }
                    .distinctBy { it.userId }
                if (pollIndex % 3 == 0) {
                    runCatching { GameRepository.stageRoster(session.id) }.onSuccess { persisted = it }
                }
                val merged = LinkedHashMap<String, StageMemberRow>()
                persisted.forEach { merged[it.userId] = it }
                present.forEach { merged[it.userId] = it }
                if (merged.isNotEmpty()) {
                    roster = merged.values.sortedWith(compareBy<StageMemberRow> { it.joinedAt }.thenBy { it.userId })
                }
                pollIndex += 1
                delay(1_000)
            }
        } finally {
            withContext(NonCancellable) {
                runCatching { channel.untrack() }
                runCatching { channel.unsubscribe() }
                runCatching { GameRepository.leaveSession(session.id) }
            }
            stageChannel = null
        }
    }

    LaunchedEffect(session.id) {
        while (true) {
            runCatching { GameRepository.session(session.id) }.onSuccess { activeSession = it }
            delay(2_000)
        }
    }

    LaunchedEffect(sheetFullscreen) {
        if (sheetFullscreen) sheetScroll.scrollTo(0)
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
            .onFailure {
                Log.w("NexusSession", "Usando a ficha local porque a função de sessão não está disponível.", it)
                sheet = character.toSessionSheet()
            }
    }

    val visibleRoster = remember(roster, streamId, sheet, cameraHidden, microphoneMuted) {
        val activeStream = streamId
        if (activeStream == null) roster else {
            val sessionStats = character.atributos["_session"] as? kotlinx.serialization.json.JsonObject
            val vidaAtual = sheet?.vidaAtual ?: sessionStats?.get("vida_atual")?.jsonPrimitive?.intOrNull ?: 10
            val vidaBase = sheet?.vidaBase ?: sessionStats?.get("vida_base")?.jsonPrimitive?.intOrNull ?: 10
            val sanidadeAtual = sheet?.sanidadeAtual ?: sessionStats?.get("sanidade_atual")?.jsonPrimitive?.intOrNull ?: 10
            val sanidadeBase = sheet?.sanidadeBase ?: sessionStats?.get("sanidade_base")?.jsonPrimitive?.intOrNull ?: 10
            val local = StageMemberRow(
                userId = currentUserId,
                streamId = activeStream,
                nome = character.nome,
                fotoUrl = character.fotoUrl,
                avatar = character.avatar,
                vida = "$vidaAtual/$vidaBase",
                sanidade = "$sanidadeAtual/$sanidadeBase",
                joinedAt = joinedAt,
                cameraHidden = cameraHidden,
                microphoneMuted = microphoneMuted,
            )
            (roster.filterNot { it.userId == currentUserId } + local)
                .sortedWith(compareBy<StageMemberRow> { it.joinedAt }.thenBy { it.userId })
        }
    }

    if (tableFullscreen) {
        Dialog(
            onDismissRequest = { tableFullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
        ) {
            BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black)) {
                val stageModifier = if (maxWidth > maxHeight * (16f / 9f)) {
                    Modifier.width(maxHeight * (16f / 9f)).height(maxHeight)
                } else {
                    Modifier.width(maxWidth).height(maxWidth * (9f / 16f))
                }
                SessionStage(
                    session = activeSession,
                    roster = visibleRoster,
                    masterUserId = masterUserId,
                    modifier = stageModifier.align(Alignment.Center),
                    useDefaultSize = false,
                )
                Button(
                    onClick = { tableFullscreen = false },
                    modifier = Modifier.align(Alignment.TopEnd).padding(12.dp).zIndex(20f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xDD5A0909)),
                    border = BorderStroke(1.dp, Crimson),
                    shape = RoundedCornerShape(2.dp),
                ) { Text("FECHAR ✕", color = Parchment, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }

    if (sheetFullscreen) {
        Dialog(
            onDismissRequest = { sheetFullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
        ) {
            Box(Modifier.fillMaxSize().background(Night)) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(sheetScroll)
                        .padding(horizontal = 18.dp, vertical = 66.dp),
                ) {
                    SessionSheet(activeSession, character, sheet) { saved ->
                        sheet = sheet?.copy(
                            vidaAtual = saved.vidaAtual,
                            vidaBase = saved.vidaBase,
                            sanidadeAtual = saved.sanidadeAtual,
                            sanidadeBase = saved.sanidadeBase,
                        )
                    }
                    Spacer(Modifier.height(40.dp))
                }
                Button(
                    onClick = { sheetFullscreen = false },
                    modifier = Modifier.align(Alignment.TopEnd).padding(12.dp).zIndex(20f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xDD5A0909)),
                    border = BorderStroke(1.dp, Crimson),
                    shape = RoundedCornerShape(2.dp),
                ) { Text("FECHAR FICHA ✕", color = Parchment, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }

    CardBlock {
        Text("SESSÃO DA CAMPANHA", color = Crimson, fontSize = 10.sp, letterSpacing = 2.sp)
        Text("Sala ${activeSession.roomKey.take(8)}", color = Parchment, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 25.sp)
        Text(if (activeSession.status == "live") "AO VIVO" else "SALA EM ${activeSession.status.uppercase()}", color = if (activeSession.status == "live") Crimson else Gold, fontSize = 11.sp)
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
                SubTab("FICHA", selectedTab == SessionTab.SHEET, Modifier.weight(1f)) {
                    selectedTab = SessionTab.SHEET
                    sheetFullscreen = true
                }
            }
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth()) {
                if (cameraEnabled) {
                    SessionWebView(
                        url = cameraPublisherUrl(requireNotNull(streamId)),
                        publisher = true,
                        modifier = if (selectedTab == SessionTab.CAMERA) {
                            Modifier.fillMaxWidth().height(300.dp).background(Color.Black).border(1.dp, Wine)
                        } else {
                            Modifier
                                .align(Alignment.BottomEnd)
                                .size(1.dp)
                                .alpha(0.01f)
                        },
                        onCreated = { publisher = it },
                        onLoaded = {
                            it.evaluateJavascript("window.postMessage({camera:${!cameraHidden}}, 'https://vdo.ninja')", null)
                            it.evaluateJavascript("window.postMessage({mic:${!microphoneMuted}}, 'https://vdo.ninja')", null)
                        },
                    )
                }
                when (selectedTab) {
                    SessionTab.CAMERA -> {
                        if (!cameraEnabled) {
                            Column {
                                EmptyBlock("Você entrou sem câmera. Use o botão abaixo para ativar a transmissão.")
                                Spacer(Modifier.height(8.dp))
                                SecondaryButton("ATIVAR CÂMERA") { requestCameraEntry() }
                            }
                        }
                    }
                    SessionTab.TABLE -> Column(Modifier.fillMaxWidth().background(Surface).zIndex(1f)) {
                        SessionStage(activeSession, visibleRoster, masterUserId)
                        Spacer(Modifier.height(8.dp))
                        SecondaryButton("ABRIR MESA EM TELA CHEIA") { tableFullscreen = true }
                    }
                    SessionTab.SHEET -> Column(Modifier.fillMaxWidth().background(Surface).padding(10.dp).zIndex(1f)) {
                        Text("FICHA DO SEU PERSONAGEM", color = Crimson, fontSize = 10.sp, letterSpacing = 2.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(character.nome, color = Parchment, fontFamily = FontFamily.Serif, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("A ficha completa abre em tela cheia para não ficar comprimida pela mesa.", color = MutedRose, fontFamily = FontFamily.Serif)
                        Spacer(Modifier.height(10.dp))
                        SecondaryButton("ABRIR FICHA COMPLETA") { sheetFullscreen = true }
                    }
                }
            }
            if (selectedTab == SessionTab.CAMERA && cameraEnabled) {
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
            Spacer(Modifier.height(16.dp))
            SessionMusicPanel(
                session = activeSession,
                isMaster = currentUserId == masterUserId,
                onUpdate = { nextMusic ->
                    val nextLayout = activeSession.layout.withMusic(nextMusic)
                    activeSession = GameRepository.updateSessionLayout(activeSession.id, nextLayout)
                },
            )
        }
        Spacer(Modifier.height(16.dp))
        SecondaryButton("← VOLTAR À CAMPANHA", onBack)
    }
}

@Composable
private fun SessionStage(
    session: CampaignSessionRow,
    roster: List<StageMemberRow>,
    masterUserId: String,
    modifier: Modifier = Modifier,
    useDefaultSize: Boolean = true,
) {
    val tabletopStream = session.layout["tabletop_stream_id"]?.jsonPrimitive?.contentOrNull
    val stageModifier = if (useDefaultSize) modifier.fillMaxWidth().aspectRatio(16f / 9f) else modifier
    BoxWithConstraints(stageModifier.background(Color(0xFF020605)).border(1.dp, Wine)) {
        Image(
            painter = painterResource(R.drawable.grade),
            contentDescription = "Moldura da mesa",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds,
        )
        if (tabletopStream != null) {
            SessionWebView(
                url = tabletopViewerUrl(tabletopStream),
                publisher = false,
                modifier = Modifier
                    .offset(x = maxWidth * 0.22f, y = maxHeight * 0.012f)
                    .width(maxWidth * 0.77f)
                    .height(maxHeight * 0.74f),
            )
        } else {
            Text(
                "Aguardando transmissão do mestre",
                color = MutedRose,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .offset(x = maxWidth * 0.30f, y = maxHeight * 0.32f)
                    .width(maxWidth * 0.58f),
            )
        }

        val slots = listOf(
            floatArrayOf(0.007f, 0.014f, 0.204f, 0.231f),
            floatArrayOf(0.007f, 0.263f, 0.204f, 0.231f),
            floatArrayOf(0.007f, 0.513f, 0.204f, 0.231f),
            floatArrayOf(0.007f, 0.769f, 0.204f, 0.218f),
            floatArrayOf(0.218f, 0.769f, 0.196f, 0.218f),
            floatArrayOf(0.427f, 0.769f, 0.196f, 0.218f),
            floatArrayOf(0.636f, 0.769f, 0.196f, 0.218f),
        )
        roster.take(slots.size).forEachIndexed { index, member ->
            val slot = slots[index]
            key(member.userId) {
                Box(
                    Modifier
                        .offset(x = maxWidth * slot[0], y = maxHeight * slot[1])
                        .width(maxWidth * slot[2])
                        .height(maxHeight * slot[3])
                        .background(Color(0xFF020605)),
                ) {
                    if (!member.cameraHidden) {
                        SessionWebView(
                            url = viewerUrl(member.streamId),
                            publisher = false,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    if (member.userId != masterUserId) {
                        StageCharacterPortrait(member)
                    } else if (member.cameraHidden) {
                        Text(
                            "MESTRE",
                            color = MutedRose,
                            fontFamily = FontFamily.Serif,
                            fontSize = 7.sp,
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }
                    if (member.microphoneMuted) {
                        Text(
                            "MUDO",
                            color = Color(0xFFFFDEDE),
                            fontSize = 4.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(2.dp)
                                .background(Color(0xDD250000))
                                .border(1.dp, Color(0xFFD25555))
                                .padding(horizontal = 2.dp, vertical = 1.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StageCharacterPortrait(member: StageMemberRow) {
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(
                if (member.cameraHidden) Brush.radialGradient(listOf(Color(0xFF26312F), Color(0xFF020605)))
                else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent, Color(0xD9000000))),
            ),
    ) {
        val portraitSize = minOf(maxWidth, maxHeight) * 0.38f
        Box(
            Modifier
                .offset(x = maxWidth * 0.05f, y = maxHeight * 0.56f)
                .size(portraitSize)
                .clip(CircleShape)
                .background(Color(0xFF231112))
                .border(1.dp, Color(0xFFCDC6B5), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            RemotePortrait(member.fotoUrl, member.nome ?: "Jogador")
        }
        Column(
            Modifier
                .offset(x = maxWidth * 0.28f, y = maxHeight * 0.54f)
                .width(maxWidth * 0.68f),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                member.nome ?: "Jogador",
                color = Color.White,
                fontFamily = FontFamily.Serif,
                fontSize = 5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            StageStat("PV", member.vida, Color(0xFFD41920), Color(0xFF281012))
            StageStat("SAN", member.sanidade, Color(0xFF2362DF), Color(0xFF0C1737))
        }
    }
}

@Composable
private fun RemotePortrait(url: String?, name: String) {
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = url) {
        value = if (url.isNullOrBlank()) null else withContext(Dispatchers.IO) {
            runCatching { URL(url).openStream().use { BitmapFactory.decodeStream(it)?.asImageBitmap() } }.getOrNull()
        }
    }
    if (bitmap != null) {
        Image(bitmap = bitmap!!, contentDescription = "Retrato de $name", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    } else {
        Text(name.take(1).uppercase(), color = Crimson, fontFamily = FontFamily.Serif, fontSize = 10.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun StageStat(label: String, value: String, color: Color, background: Color) {
    val parts = value.split("/").mapNotNull { it.trim().toFloatOrNull() }
    val percent = if (parts.size == 2 && parts[1] > 0f) (parts[0] / parts[1]).coerceIn(0f, 1f) else 0f
    Box(Modifier.fillMaxWidth().height(6.dp).background(background).border(1.dp, Color(0xFF171B1A))) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(percent).background(color))
        Text("$label $value", color = Color.White, fontSize = 4.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
    }
}

private enum class SheetSection(val label: String) {
    ATTRIBUTES("ATRIBUTOS"), SKILLS("PERÍCIAS"), ROLLS("ROLAGENS"), INVENTORY("INVENTÁRIO"), DESCRIPTION("DESCRIÇÃO")
}

private data class SheetRoll(val label: String, val dice: String, val rolls: List<Int>, val modifier: Int, val total: Int)

@Composable
private fun SessionSheet(
    session: CampaignSessionRow,
    character: CharacterRow,
    sheet: SessionCharacterSheetRow?,
    onSaved: (SessionVitalsRow) -> Unit,
) {
    if (sheet == null) {
        LoadingBlock("ABRINDO SUA FICHA")
        return
    }
    var vidaAtual by remember(sheet.id, sheet.vidaAtual) { mutableIntStateOf(sheet.vidaAtual) }
    var vidaBase by remember(sheet.id, sheet.vidaBase) { mutableIntStateOf(sheet.vidaBase) }
    var sanidadeAtual by remember(sheet.id, sheet.sanidadeAtual) { mutableIntStateOf(sheet.sanidadeAtual) }
    var sanidadeBase by remember(sheet.id, sheet.sanidadeBase) { mutableIntStateOf(sheet.sanidadeBase) }
    var section by remember(sheet.id) { mutableStateOf(SheetSection.ATTRIBUTES) }
    var die by remember(sheet.id) { mutableIntStateOf(20) }
    var diceCount by remember(sheet.id) { mutableIntStateOf(1) }
    var modifier by remember(sheet.id) { mutableIntStateOf(0) }
    var rollHistory by remember(sheet.id) { mutableStateOf<List<SheetRoll>>(emptyList()) }
    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val deprac = sheet.atributos["deprac"] as? kotlinx.serialization.json.JsonObject
    val skills = deprac?.get("skills") as? kotlinx.serialization.json.JsonObject
    val equipment = deprac?.get("equipment") as? kotlinx.serialization.json.JsonArray

    fun roll(label: String, sides: Int, count: Int = 1, bonus: Int = 0) {
        val safeSides = sides.coerceAtLeast(2)
        val safeCount = count.coerceIn(1, 10)
        val results = List(safeCount) { kotlin.random.Random.nextInt(1, safeSides + 1) }
        rollHistory = (listOf(SheetRoll(label, "${safeCount}d$safeSides", results, bonus, results.sum() + bonus)) + rollHistory).take(8)
    }

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(74.dp).clip(CircleShape).background(Color(0xFF231112)).border(2.dp, Crimson, CircleShape),
            contentAlignment = Alignment.Center,
        ) { RemotePortrait(sheet.fotoUrl, sheet.nome) }
        Column(Modifier.weight(1f)) {
            Text("FICHA DO SEU PERSONAGEM · ${systemLabel(sheet.sistema).uppercase()}", color = Crimson, fontSize = 9.sp, letterSpacing = 1.sp)
            Text(sheet.nome, color = Parchment, fontFamily = FontFamily.Serif, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("${sheet.classe.ifBlank { "Sem classe" }} · ${sheet.raca.ifBlank { "Sem origem/raça" }} · Nível ${sheet.nivel}", color = MutedRose, fontSize = 12.sp)
        }
        rollHistory.firstOrNull()?.let { last ->
            Column(Modifier.border(1.dp, Gold).padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("ÚLTIMA ROLAGEM", color = Gold, fontSize = 7.sp)
                Text(last.total.toString(), color = Parchment, fontFamily = FontFamily.Serif, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(last.label, color = MutedRose, fontSize = 8.sp, maxLines = 1)
            }
        }
    }
    Spacer(Modifier.height(14.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        VitalControl(
            "VIDA", vidaAtual, vidaBase, Color(0xFFB73232), Modifier.weight(1f),
            onCurrent = { vidaAtual = (vidaAtual + it).coerceIn(0, vidaBase) },
            onBase = { vidaBase = (vidaBase + it).coerceAtLeast(1); vidaAtual = vidaAtual.coerceAtMost(vidaBase) },
        )
        VitalControl(
            "SANIDADE", sanidadeAtual, sanidadeBase, Color(0xFF6B5FC7), Modifier.weight(1f),
            onCurrent = { sanidadeAtual = (sanidadeAtual + it).coerceIn(0, sanidadeBase) },
            onBase = { sanidadeBase = (sanidadeBase + it).coerceAtLeast(1); sanidadeAtual = sanidadeAtual.coerceAtMost(sanidadeBase) },
        )
    }
    Spacer(Modifier.height(10.dp))
    PrimaryAction("SALVAR RECURSOS NO PALCO", saving) {
        scope.launch {
            saving = true
            message = null
            runCatching {
                try {
                    GameRepository.updateSessionVitals(session.id, sheet.id, vidaAtual, vidaBase, sanidadeAtual, sanidadeBase)
                } catch (rpcError: Throwable) {
                    Log.w("NexusSession", "Salvando recursos diretamente no personagem.", rpcError)
                    GameRepository.updateLegacySessionVitals(character.id, character.atributos, vidaAtual, vidaBase, sanidadeAtual, sanidadeBase)
                    SessionVitalsRow(vidaAtual, vidaBase, sanidadeAtual, sanidadeBase)
                }
            }.onSuccess {
                vidaAtual = it.vidaAtual; vidaBase = it.vidaBase
                sanidadeAtual = it.sanidadeAtual; sanidadeBase = it.sanidadeBase
                onSaved(it)
                message = "Ficha atualizada. O portrait receberá os novos valores."
            }.onFailure { message = it.message ?: "Não foi possível salvar a ficha." }
            saving = false
        }
    }
    if (message != null) { Spacer(Modifier.height(8.dp)); Notice(message!!) }
    Spacer(Modifier.height(14.dp))
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        SheetSection.entries.forEach { item ->
            Button(
                onClick = { section = item },
                colors = ButtonDefaults.buttonColors(containerColor = if (section == item) Crimson else SurfaceRaised),
                border = BorderStroke(1.dp, if (section == item) Crimson else Wine),
                shape = RoundedCornerShape(2.dp),
            ) { Text(item.label, fontSize = 9.sp) }
        }
    }
    Spacer(Modifier.height(10.dp))
    when (section) {
        SheetSection.ATTRIBUTES -> {
            val entries = if (deprac != null) {
                listOf(
                    "Agência" to deprac["agency"], "Codinome" to deprac["codename"], "Número do agente" to deprac["agentNumber"],
                    "Idade" to deprac["age"], "Talento psíquico" to deprac["psychicTalent"], "Talento observado" to deprac["observedTalent"],
                    "Formação" to deprac["formation"], "Talento dominante" to deprac["dominantTalent"], "Condição" to deprac["condition"],
                    "Exposição psíquica" to deprac["psychicExposure"], "Ghost-touch" to deprac["ghostTouchIncidents"],
                ).mapNotNull { (label, value) -> value?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }?.let { label to it } }
            } else {
                sheet.atributos.mapNotNull { (key, value) ->
                    if (key == "_session" || value !is kotlinx.serialization.json.JsonPrimitive) null else key to value.content
                }
            }
            if (entries.isEmpty()) EmptyBlock("Nenhum atributo compatível registrado nesta ficha.") else entries.forEach { (label, value) ->
                val bonus = value.toIntOrNull()
                CardBlock(if (bonus != null) Modifier.clickable { roll(label, 20, bonus = bonus) } else Modifier) {
                    Text(label.uppercase(), color = Crimson, fontSize = 8.sp, letterSpacing = 1.sp)
                    Text(value, color = Parchment, fontFamily = FontFamily.Serif, fontSize = 17.sp)
                    if (bonus != null) Text("TOQUE PARA ROLAR D20 ${if (bonus >= 0) "+" else ""}$bonus", color = MutedRose, fontSize = 8.sp)
                }
                Spacer(Modifier.height(6.dp))
            }
        }
        SheetSection.SKILLS -> {
            if (skills == null || skills.isEmpty()) EmptyBlock("Este sistema ainda não possui perícias separadas.") else skills.forEach { (name, value) ->
                val sides = value.jsonPrimitive.intOrNull ?: 4
                CardBlock(Modifier.clickable { roll(name, sides) }) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(name, color = Parchment, fontFamily = FontFamily.Serif, modifier = Modifier.weight(1f))
                        Text("d$sides", color = Gold, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(5.dp))
            }
        }
        SheetSection.ROLLS -> {
            CardBlock {
                Text("CONSOLE DE DADOS", color = Crimson, fontSize = 9.sp, letterSpacing = 2.sp)
                Spacer(Modifier.height(8.dp))
                ChoiceScroller(listOf("d4", "d6", "d8", "d10", "d12", "d20"), "d$die") { die = it.drop(1).toInt() }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("QUANTIDADE", color = MutedRose, fontSize = 9.sp)
                    SessionControl("−", Modifier.width(40.dp)) { diceCount = (diceCount - 1).coerceAtLeast(1) }
                    Text(diceCount.toString(), color = Parchment, fontSize = 17.sp)
                    SessionControl("+", Modifier.width(40.dp)) { diceCount = (diceCount + 1).coerceAtMost(10) }
                    Spacer(Modifier.weight(1f))
                    Text("MOD.", color = MutedRose, fontSize = 9.sp)
                    SessionControl("−", Modifier.width(40.dp)) { modifier -= 1 }
                    Text(modifier.toString(), color = Parchment, fontSize = 17.sp)
                    SessionControl("+", Modifier.width(40.dp)) { modifier += 1 }
                }
                Spacer(Modifier.height(8.dp))
                PrimaryAction("ROLAR ${diceCount}d$die ${if (modifier > 0) "+$modifier" else if (modifier < 0) modifier else ""}", false) { roll("Rolagem livre", die, diceCount, modifier) }
            }
            Spacer(Modifier.height(8.dp))
            if (rollHistory.isEmpty()) EmptyBlock("As rolagens feitas nesta ficha aparecerão aqui.") else rollHistory.forEach { result ->
                CardBlock {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(result.label, color = Parchment, fontWeight = FontWeight.Bold)
                            Text("${result.dice}${if (result.modifier != 0) " ${if (result.modifier > 0) "+" else ""}${result.modifier}" else ""} · ${result.rolls.joinToString()}", color = MutedRose, fontSize = 10.sp)
                        }
                        Text(result.total.toString(), color = Gold, fontFamily = FontFamily.Serif, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(5.dp))
            }
        }
        SheetSection.INVENTORY -> {
            val items = equipment?.mapNotNull { it as? kotlinx.serialization.json.JsonObject }.orEmpty()
                .filter { it["name"]?.jsonPrimitive?.contentOrNull?.isNotBlank() == true }
            if (items.isEmpty()) EmptyBlock("Este sistema ainda não possui inventário estruturado.") else items.forEach { item ->
                CardBlock {
                    Text(item["name"]?.jsonPrimitive?.contentOrNull ?: "Item", color = Parchment, fontFamily = FontFamily.Serif, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(item["notes"]?.jsonPrimitive?.contentOrNull?.ifBlank { "Sem observações" } ?: "Sem observações", color = MutedRose)
                    Text("${item["quantity"]?.jsonPrimitive?.contentOrNull ?: "1"} un. · ${item["slots"]?.jsonPrimitive?.contentOrNull ?: "0"} espaços", color = Gold, fontSize = 10.sp)
                }
                Spacer(Modifier.height(6.dp))
            }
        }
        SheetSection.DESCRIPTION -> CardBlock {
            Text("HISTÓRICO E DESCRIÇÃO", color = Crimson, fontSize = 9.sp, letterSpacing = 2.sp)
            Spacer(Modifier.height(8.dp))
            Text(sheet.descricao.ifBlank { "Nenhuma descrição registrada." }, color = Parchment, fontFamily = FontFamily.Serif, fontSize = 15.sp)
        }
    }
}

@Composable
private fun VitalControl(
    label: String,
    current: Int,
    maximum: Int,
    color: Color,
    modifier: Modifier = Modifier,
    onCurrent: (Int) -> Unit,
    onBase: (Int) -> Unit,
) {
    Column(modifier.border(1.dp, color).padding(10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("$current / $maximum", color = Parchment, fontFamily = FontFamily.Serif, fontSize = 18.sp)
        }
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth().height(6.dp).background(Color(0xFF180808))) {
            Box(Modifier.fillMaxHeight().fillMaxWidth(if (maximum > 0) current.toFloat() / maximum else 0f).background(color))
        }
        Spacer(Modifier.height(7.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
            SessionControl("−", Modifier.weight(1f)) { onCurrent(-1) }
            SessionControl("+", Modifier.weight(1f)) { onCurrent(1) }
            Text("BASE", color = MutedRose, fontSize = 8.sp)
            SessionControl("−", Modifier.weight(1f)) { onBase(-1) }
            SessionControl("+", Modifier.weight(1f)) { onBase(1) }
        }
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
private fun SessionMusicPanel(
    session: CampaignSessionRow,
    isMaster: Boolean,
    onUpdate: suspend (SessionMusicState?) -> Unit,
) {
    val music = remember(session.layout) { session.layout.musicState() }
    var draftUrl by remember(music?.url) { mutableStateOf(music?.url.orEmpty()) }
    var enabled by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var clock by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(music?.playing, music?.updatedAt) {
        while (music?.playing == true) {
            delay(1_000)
            clock += 1
        }
    }
    fun commit(next: SessionMusicState?) {
        scope.launch {
            saving = true
            message = null
            runCatching { onUpdate(next) }
                .onFailure { message = it.message ?: "Não foi possível sincronizar a trilha." }
            saving = false
        }
    }
    val currentPosition = music?.syncedPosition() ?: 0.0
    clock.hashCode()

    CardBlock {
        Text("TRILHA SINCRONIZADA", color = Crimson, fontSize = 9.sp, letterSpacing = 2.sp)
        Text(
            when {
                music == null -> "Nenhuma trilha selecionada"
                music.provider == "youtube" -> "Trilha do YouTube"
                else -> "Áudio direto"
            },
            color = Parchment,
            fontFamily = FontFamily.Serif,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
        )
        if (music != null) {
            Text("${if (music.playing) "TOCANDO" else "PAUSADA"} · ${formatMusicTime(currentPosition)} · volume ${music.volume}%", color = if (music.playing) Gold else MutedRose, fontSize = 10.sp)
        }
        if (isMaster) {
            Spacer(Modifier.height(10.dp))
            GameField("Link do YouTube ou áudio .mp3/.ogg", draftUrl) { draftUrl = it }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val value = draftUrl.trim()
                        when {
                            value.isBlank() -> message = "Cole o link de uma trilha."
                            !value.startsWith("http://") && !value.startsWith("https://") -> message = "O link da trilha não é válido."
                            value.contains("open.spotify.com", ignoreCase = true) -> message = "Spotify ainda não está habilitado. Use YouTube ou áudio direto."
                            else -> commit(SessionMusicState(if (youtubeVideoId(value) != null) "youtube" else "audio", value, false, 0.0, System.currentTimeMillis(), music?.volume ?: 70))
                        }
                    },
                    enabled = !saving,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Crimson),
                    shape = RoundedCornerShape(2.dp),
                ) { Text("CARREGAR", fontSize = 9.sp) }
                if (music != null) Button(
                    onClick = { commit(null) },
                    enabled = !saving,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceRaised),
                    border = BorderStroke(1.dp, Crimson),
                    shape = RoundedCornerShape(2.dp),
                ) { Text("LIMPAR", color = Parchment, fontSize = 9.sp) }
            }
        }
        if (message != null) { Spacer(Modifier.height(8.dp)); Notice(message!!) }
        if (music == null) {
            Spacer(Modifier.height(8.dp))
            Text(if (isMaster) "Cole uma trilha para sincronizar com todos." else "Aguardando o mestre escolher uma trilha.", color = MutedRose, fontFamily = FontFamily.Serif)
            return@CardBlock
        }
        MusicPlayback(music, enabled)
        Spacer(Modifier.height(10.dp))
        if (isMaster) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SessionControl("−10s", Modifier.weight(1f)) { commit(music.copy(position = (currentPosition - 10).coerceAtLeast(0.0), updatedAt = System.currentTimeMillis())) }
                Button(
                    onClick = {
                        enabled = true
                        commit(music.copy(playing = !music.playing, position = currentPosition, updatedAt = System.currentTimeMillis()))
                    },
                    enabled = !saving,
                    modifier = Modifier.weight(2f).height(40.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Crimson),
                    shape = RoundedCornerShape(2.dp),
                ) { Text(if (music.playing) "PAUSAR PARA TODOS" else "TOCAR PARA TODOS", fontSize = 9.sp) }
                SessionControl("+10s", Modifier.weight(1f)) { commit(music.copy(position = currentPosition + 10, updatedAt = System.currentTimeMillis())) }
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("VOLUME DE TODOS", color = MutedRose, fontSize = 9.sp, modifier = Modifier.weight(1f))
                SessionControl("−", Modifier.width(44.dp)) { commit(music.copy(volume = (music.volume - 5).coerceAtLeast(0), position = currentPosition, updatedAt = System.currentTimeMillis())) }
                Text("${music.volume}%", color = Parchment, fontWeight = FontWeight.Bold)
                SessionControl("+", Modifier.width(44.dp)) { commit(music.copy(volume = (music.volume + 5).coerceAtMost(100), position = currentPosition, updatedAt = System.currentTimeMillis())) }
            }
        } else {
            Button(
                onClick = { enabled = !enabled },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Crimson),
                shape = RoundedCornerShape(2.dp),
            ) { Text(if (enabled) "DESATIVAR MÚSICA" else "ATIVAR MÚSICA", fontSize = 10.sp) }
        }
    }
}

@Composable
private fun MusicPlayback(music: SessionMusicState, enabled: Boolean) {
    if (music.provider == "youtube") {
        val videoId = youtubeVideoId(music.url) ?: return
        val startPosition = remember(music.url, music.playing, music.position, music.updatedAt) {
            music.syncedPosition().toInt()
        }
        if (enabled) Box(Modifier.fillMaxWidth().height(1.dp)) {
            SessionWebView(
                url = "https://www.youtube.com/embed/${Uri.encode(videoId)}?autoplay=${if (music.playing) 1 else 0}&start=$startPosition&controls=0&disablekb=1&playsinline=1&rel=0&enablejsapi=1",
                publisher = false,
                modifier = Modifier.requiredSize(220.dp, 124.dp).offset(x = (-300).dp).alpha(0.01f),
                requestHeaders = mapOf("Referer" to "https://nexuscarmesin.app/"),
                onLoaded = { view ->
                    val command = if (music.playing) "playVideo" else "pauseVideo"
                    view.evaluateJavascript(
                        "window.postMessage(JSON.stringify({event:'command',func:'setVolume',args:[${music.volume}]}),'*');" +
                            "window.postMessage(JSON.stringify({event:'command',func:'$command',args:[]}),'*');",
                        null,
                    )
                },
            )
        }
    } else {
        var prepared by remember(music.url) { mutableStateOf(false) }
        val player = remember(music.url) {
            MediaPlayer().apply {
                setDataSource(music.url)
                setOnPreparedListener { prepared = true }
                setOnErrorListener { _, _, _ -> prepared = false; true }
                prepareAsync()
            }
        }
        DisposableEffect(player) { onDispose { runCatching { player.stop() }; player.release() } }
        LaunchedEffect(prepared, enabled, music.playing, music.position, music.updatedAt, music.volume) {
            if (!prepared) return@LaunchedEffect
            val volume = music.volume.coerceIn(0, 100) / 100f
            player.setVolume(volume, volume)
            val target = (music.syncedPosition() * 1_000).toLong().coerceAtLeast(0L)
            if (kotlin.math.abs(player.currentPosition - target) > 1_250) player.seekTo(target, MediaPlayer.SEEK_CLOSEST)
            if (enabled && music.playing) runCatching { player.start() } else if (player.isPlaying) player.pause()
        }
    }
}

@Composable
private fun SessionWebView(
    url: String,
    publisher: Boolean,
    modifier: Modifier = Modifier.fillMaxWidth().height(300.dp).background(Color.Black).border(1.dp, Wine),
    requestHeaders: Map<String, String> = emptyMap(),
    onCreated: (WebView) -> Unit = {},
    onLoaded: (WebView) -> Unit = {},
) {
    var webView by remember(url) { mutableStateOf<WebView?>(null) }
    var loadError by remember(url) { mutableStateOf<String?>(null) }
    DisposableEffect(url) {
        onDispose {
            webView?.stopLoading()
            webView?.destroy()
            webView = null
        }
    }
    Box(modifier) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                webViewClient = object : WebViewClient() {
                    override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                        if (request.isForMainFrame) loadError = error.description?.toString() ?: "Falha ao carregar transmissão."
                    }

                    override fun onPageFinished(view: WebView, url: String?) {
                        loadError = null
                        if (!publisher) view.evaluateJavascript(
                            "document.documentElement.style.background='transparent';document.body.style.background='transparent';",
                            null,
                        )
                        onLoaded(view)
                    }
                }
                webChromeClient = object : WebChromeClient() {
                    override fun onConsoleMessage(consoleMessage: ConsoleMessage): Boolean {
                        Log.d("NexusVdoConsole", "${consoleMessage.messageLevel()}: ${consoleMessage.message()}")
                        return true
                    }

                    override fun onPermissionRequest(request: PermissionRequest) {
                        if (!publisher) return request.deny()
                        val allowed = request.resources.filter {
                            it == PermissionRequest.RESOURCE_VIDEO_CAPTURE || it == PermissionRequest.RESOURCE_AUDIO_CAPTURE
                        }.toTypedArray()
                        if (allowed.isEmpty()) request.deny() else request.grant(allowed)
                    }
                }
                loadUrl(url, requestHeaders)
                webView = this
                onCreated(this)
            }
            },
            update = { if (it.url != url) it.loadUrl(url, requestHeaders) },
        )
        if (loadError != null) {
            Text(
                loadError!!,
                color = Parchment,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxSize().background(Color(0xDD080101)).padding(18.dp),
            )
        }
    }
}

private fun cameraPublisherUrl(streamId: String) = "https://vdo.ninja/?push=${Uri.encode(streamId)}&webcam&facing=front&mobile&autostart&showpreview&fullscreen&cleanoutput&hidemenu&nocontrols&nofileshare&nohangupbutton&autohide&darkmode"

private fun viewerUrl(streamId: String) = "https://vdo.ninja/?view=${Uri.encode(streamId)}&cleanviewer&nocontrols&autoplay&transparent"

private fun tabletopViewerUrl(streamId: String) = "${viewerUrl(streamId)}&sharperscreen&screensharebitrate=6000"

private fun kotlinx.serialization.json.JsonObject.musicState(): SessionMusicState? {
    val music = this["music"] as? kotlinx.serialization.json.JsonObject ?: return null
    val provider = music["provider"]?.jsonPrimitive?.contentOrNull ?: return null
    val url = music["url"]?.jsonPrimitive?.contentOrNull ?: return null
    return SessionMusicState(
        provider = provider,
        url = url,
        playing = music["playing"]?.jsonPrimitive?.contentOrNull?.toBooleanStrictOrNull() ?: false,
        position = music["position"]?.jsonPrimitive?.contentOrNull?.toDoubleOrNull() ?: 0.0,
        updatedAt = music["updated_at"]?.jsonPrimitive?.contentOrNull?.toLongOrNull() ?: 0L,
        volume = music["volume"]?.jsonPrimitive?.intOrNull ?: 70,
    )
}

private fun kotlinx.serialization.json.JsonObject.withMusic(music: SessionMusicState?): kotlinx.serialization.json.JsonObject = buildJsonObject {
    this@withMusic.forEach { (key, value) -> if (key != "music") put(key, value) }
    if (music != null) put("music", buildJsonObject {
        put("provider", music.provider)
        put("url", music.url)
        put("playing", music.playing)
        put("position", music.position)
        put("updated_at", music.updatedAt)
        put("volume", music.volume)
    })
}

private fun SessionMusicState.syncedPosition(): Double = (position + if (playing) (System.currentTimeMillis() - updatedAt).coerceAtLeast(0L) / 1_000.0 else 0.0).coerceAtLeast(0.0)

private fun formatMusicTime(seconds: Double): String {
    val safe = seconds.toInt().coerceAtLeast(0)
    return "${safe / 60}:${(safe % 60).toString().padStart(2, '0')}"
}

private fun youtubeVideoId(value: String): String? {
    val uri = runCatching { Uri.parse(value) }.getOrNull() ?: return null
    val host = uri.host?.lowercase() ?: return null
    if (host == "youtu.be") return uri.pathSegments.firstOrNull()?.takeIf { it.isNotBlank() }
    if (host.endsWith("youtube.com")) {
        if (uri.path == "/watch") return uri.getQueryParameter("v")
        val parts = uri.pathSegments
        if (parts.size >= 2 && parts[0] in listOf("embed", "shorts", "live")) return parts[1]
    }
    return null
}

private fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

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

private fun CharacterRow.toSessionSheet(): SessionCharacterSheetRow {
    val sessionStats = atributos["_session"] as? kotlinx.serialization.json.JsonObject
    val vidaAtual = sessionStats?.get("vida_atual")?.jsonPrimitive?.intOrNull ?: 10
    val vidaBase = sessionStats?.get("vida_base")?.jsonPrimitive?.intOrNull ?: vidaAtual.coerceAtLeast(1)
    val sanidadeAtual = sessionStats?.get("sanidade_atual")?.jsonPrimitive?.intOrNull ?: 10
    val sanidadeBase = sessionStats?.get("sanidade_base")?.jsonPrimitive?.intOrNull ?: sanidadeAtual.coerceAtLeast(1)
    return SessionCharacterSheetRow(
        id = id,
        userId = GameRepository.currentUserId(),
        nome = nome,
        classe = classe,
        raca = raca,
        nivel = nivel,
        descricao = descricao,
        avatar = avatar,
        sistema = sistema,
        atributos = atributos,
        fotoUrl = fotoUrl,
        vidaAtual = vidaAtual.coerceIn(0, vidaBase),
        vidaBase = vidaBase,
        sanidadeAtual = sanidadeAtual.coerceIn(0, sanidadeBase),
        sanidadeBase = sanidadeBase,
    )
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
