package com.meozofcw.nexuscarmesin

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.meozofcw.nexuscarmesin.ui.theme.Crimson
import com.meozofcw.nexuscarmesin.ui.theme.CrimsonLight
import com.meozofcw.nexuscarmesin.ui.theme.Gold
import com.meozofcw.nexuscarmesin.ui.theme.MutedRose
import com.meozofcw.nexuscarmesin.ui.theme.NexusCarmesinTheme
import com.meozofcw.nexuscarmesin.ui.theme.Night
import com.meozofcw.nexuscarmesin.ui.theme.Parchment
import com.meozofcw.nexuscarmesin.ui.theme.Surface
import com.meozofcw.nexuscarmesin.ui.theme.SurfaceRaised
import com.meozofcw.nexuscarmesin.ui.theme.Wine
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.handleDeeplinks
import io.github.jan.supabase.auth.providers.Discord
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.Google
import kotlinx.coroutines.launch

private enum class Screen { LOGIN, HOME, CHARACTER, CAMPAIGN }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch { NexusSupabase.client.handleDeeplinks(intent) }
        setContent { NexusCarmesinTheme { NexusApp() } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        lifecycleScope.launch { NexusSupabase.client.handleDeeplinks(intent) }
    }
}

@Composable
private fun NexusApp() {
    var screen by remember { mutableStateOf(Screen.LOGIN) }
    LaunchedEffect(Unit) {
        if (NexusSupabase.client.auth.currentSessionOrNull() != null) screen = Screen.HOME
    }
    when (screen) {
        Screen.LOGIN -> LoginScreen(onLogin = { screen = Screen.HOME })
        Screen.HOME -> MainTabsScreen()
        Screen.CHARACTER -> FormScreen("CRIAR PERSONAGEM", "Dê forma ao seu próximo protagonista.", "Nome do personagem", "Criar personagem") { screen = Screen.HOME }
        Screen.CAMPAIGN -> FormScreen("ENTRAR NA CAMPANHA", "Use o código enviado pelo mestre.", "Código de convite", "Entrar na campanha") { screen = Screen.HOME }
    }
}

@Composable
private fun AppBackground(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().background(
            Brush.radialGradient(listOf(Color(0xFF3A0808), Night), radius = 1200f)
        ).systemBarsPadding().padding(24.dp)
    ) { content() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoginScreen(onLogin: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    fun signInWithPassword() {
        if (email.isBlank() || password.isBlank()) {
            message = "Informe seu e-mail e sua senha."
            return
        }
        scope.launch {
            loading = true
            message = null
            try {
                NexusSupabase.client.auth.signInWith(Email) {
                    this.email = email.trim()
                    this.password = password
                }
                onLogin()
            } catch (error: Exception) {
                message = "Não foi possível entrar: ${error.message ?: "verifique seus dados"}"
            } finally {
                loading = false
            }
        }
    }
    fun socialLogin(provider: String) {
        scope.launch {
            loading = true
            message = null
            try {
                when (provider) {
                    "google" -> NexusSupabase.client.auth.signInWith(Google)
                    else -> NexusSupabase.client.auth.signInWith(Discord)
                }
            } catch (error: Exception) {
                message = "Não foi possível abrir o login: ${error.message ?: "tente novamente"}"
                loading = false
            }
        }
    }
    AppBackground {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BrandMark()
            Spacer(Modifier.height(40.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Surface.copy(alpha = .96f)),
                shape = RoundedCornerShape(4.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Wine)
            ) {
                Column(Modifier.padding(24.dp)) {
                    Eyebrow("ACESSO DO AVENTUREIRO")
                    Spacer(Modifier.height(8.dp))
                    Text("Entrar no Nexus", color = Parchment, fontFamily = FontFamily.Serif, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                    Text("Sua mesa aguarda do outro lado.", color = MutedRose, fontFamily = FontFamily.Serif, fontSize = 16.sp)
                    Spacer(Modifier.height(26.dp))
                    NexusField(email, { email = it }, "E-mail")
                    Spacer(Modifier.height(12.dp))
                    NexusField(password, { password = it }, "Senha")
                    if (message != null) {
                        Spacer(Modifier.height(12.dp))
                        Text(message!!, color = CrimsonLight, fontFamily = FontFamily.Serif, fontSize = 14.sp)
                    }
                    Spacer(Modifier.height(22.dp))
                    PrimaryButton("ENTRAR", ::signInWithPassword, loading)
                    Spacer(Modifier.height(14.dp))
                    Text("ou continue com", color = MutedRose, fontSize = 12.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    Spacer(Modifier.height(10.dp))
                    SocialButton("G", "Continuar com Google", Color(0xFF4285F4), loading) { socialLogin("google") }
                    Spacer(Modifier.height(10.dp))
                    SocialButton("◈", "Continuar com Discord", Color(0xFF5865F2), loading) { socialLogin("discord") }
                    Spacer(Modifier.height(16.dp))
                    Text("Ainda não tem uma conta? Use Google ou Discord para começar.", color = Crimson, fontSize = 13.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(onNavigate: (Screen) -> Unit) {
    AppBackground {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = "Logo Nexus Carmesin",
                    modifier = Modifier.size(56.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop,
                )
                Spacer(Modifier.width(12.dp))
                Column { Text("N E X U S", color = Parchment, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, letterSpacing = 2.sp); Text("C A R M E S I N", color = Crimson, fontSize = 10.sp, letterSpacing = 2.sp) }
            }
            Spacer(Modifier.height(52.dp))
            Eyebrow("PAINEL DO AVENTUREIRO")
            Spacer(Modifier.height(8.dp))
            Text("Para onde vamos?", color = Parchment, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 32.sp)
            Text("Escolha seu próximo passo dentro do Nexus.", color = MutedRose, fontFamily = FontFamily.Serif, fontSize = 17.sp)
            Spacer(Modifier.height(30.dp))
            ActionCard("✦", "Criar personagem", "Prepare sua ficha para uma nova história.", Crimson) { onNavigate(Screen.CHARACTER) }
            Spacer(Modifier.height(14.dp))
            ActionCard("⌘", "Entrar na campanha", "Use o convite do mestre para se juntar ao grupo.", Gold) { onNavigate(Screen.CAMPAIGN) }
        }
    }
}

@Composable
private fun FormScreen(title: String, description: String, fieldLabel: String, action: String, onBack: () -> Unit) {
    var value by remember { mutableStateOf("") }
    AppBackground {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.Center) {
            Text("← VOLTAR", color = MutedRose, fontSize = 12.sp, letterSpacing = 1.sp, modifier = Modifier.clickable(onClick = onBack))
            Spacer(Modifier.height(32.dp))
            Eyebrow("NEXUS CARMESIN")
            Spacer(Modifier.height(8.dp))
            Text(title, color = Parchment, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 29.sp)
            Spacer(Modifier.height(8.dp))
            Text(description, color = MutedRose, fontFamily = FontFamily.Serif, fontSize = 17.sp)
            Spacer(Modifier.height(30.dp))
            Card(colors = CardDefaults.cardColors(containerColor = SurfaceRaised), border = androidx.compose.foundation.BorderStroke(1.dp, Wine), shape = RoundedCornerShape(4.dp)) {
                Column(Modifier.padding(22.dp)) {
                    NexusField(value, { value = it }, fieldLabel)
                    Spacer(Modifier.height(20.dp))
                    PrimaryButton(action, onBack)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NexusField(value: String, onValueChange: (String) -> Unit, label: String) {
    OutlinedTextField(value = value, onValueChange = onValueChange, label = { Text(label) }, modifier = Modifier.fillMaxWidth(), singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Crimson, unfocusedBorderColor = Wine, focusedLabelColor = Crimson, unfocusedLabelColor = MutedRose, focusedTextColor = Parchment, unfocusedTextColor = Parchment, cursorColor = Crimson))
}

@Composable
private fun ActionCard(symbol: String, title: String, subtitle: String, accent: Color, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = Surface.copy(alpha = .94f)), shape = RoundedCornerShape(4.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Wine)) {
        Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).border(1.dp, accent, RoundedCornerShape(2.dp)), contentAlignment = Alignment.Center) { Text(symbol, color = accent, fontSize = 23.sp) }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) { Text(title.uppercase(), color = Parchment, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 18.sp); Spacer(Modifier.height(3.dp)); Text(subtitle, color = MutedRose, fontFamily = FontFamily.Serif, fontSize = 15.sp) }
            Text("›", color = accent, fontSize = 30.sp)
        }
    }
}

@Composable
private fun BrandMark() {
    Image(
        painter = painterResource(R.drawable.logo),
        contentDescription = "Logo Nexus Carmesin",
        modifier = Modifier.size(118.dp).clip(CircleShape),
        contentScale = ContentScale.Crop,
    )
    Spacer(Modifier.height(10.dp))
    Text("N E X U S", color = Parchment, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Black, letterSpacing = 6.sp, fontSize = 21.sp)
    Text("C A R M E S I N", color = Parchment.copy(alpha = .88f), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, letterSpacing = 4.sp, fontSize = 12.sp)
    Spacer(Modifier.height(5.dp))
    Text("CONVERGÊNCIA", color = Crimson, letterSpacing = 5.sp, fontSize = 10.sp)
}

@Composable
private fun Eyebrow(text: String) = Text(text, color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)

@Composable
private fun PrimaryButton(text: String, onClick: () -> Unit, loading: Boolean = false) = Button(onClick = onClick, enabled = !loading, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(2.dp), colors = ButtonDefaults.buttonColors(containerColor = Crimson, contentColor = Parchment)) { if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Parchment, strokeWidth = 2.dp) else Text(text, fontWeight = FontWeight.Bold, letterSpacing = 2.sp) }

@Composable
private fun SocialButton(symbol: String, text: String, color: Color, loading: Boolean, onClick: () -> Unit) = Button(onClick = onClick, enabled = !loading, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(2.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Parchment), border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = .75f))) { Text(symbol, color = color, fontWeight = FontWeight.Black, fontSize = 18.sp); Spacer(Modifier.width(10.dp)); Text(text, fontWeight = FontWeight.SemiBold) }

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun NexusPreview() { NexusCarmesinTheme { NexusApp() } }
