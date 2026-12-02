package br.univali.caminhocerto.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.foundation.border
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.univali.caminhocerto.domain.Direcao
import br.univali.caminhocerto.domain.TipoAviso
import br.univali.caminhocerto.domain.descreverRastro
import br.univali.caminhocerto.domain.labirintoLiberado

@Composable
fun JogoScreen(
    estado: UiState,
    onAndar: (Direcao) -> Unit,
    onDesfazer: () -> Unit,
    onRecomecar: () -> Unit,
    onDica: () -> Unit,
    onProximo: (String) -> Unit,
    onSair: () -> Unit
) {
    val jogo = estado.jogo
    // Se o processo foi recriado e não há jogo, volta ao menu.
    LaunchedEffect(jogo == null) { if (jogo == null) onSair() }
    if (jogo == null) return
    BackHandler { onSair() }

    val labirinto = jogo.labirinto
    val concluidosComEste = estado.concluidos + if (jogo.venceu) setOf(labirinto.id) else emptySet()
    val proximo = estado.labirintos
        .dropWhile { it.id != labirinto.id }.drop(1)
        .firstOrNull { labirintoLiberado(it, estado.labirintos, concluidosComEste) && it.id !in concluidosComEste }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cores.Fundo)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Capítulo ${labirinto.nivel} · ${labirinto.nivelNome}", fontSize = 13.sp, color = Cores.Texto)
        Text(labirinto.nome, fontFamily = FontFamily.Serif, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Cores.Texto)

        MapaLabirinto(estado = jogo, dica = estado.dica)

        Text(
            "Carta em ${jogo.rotacao}° · lado ${jogo.face} · ${jogo.passos.size} movimentos. " +
                "O triângulo fixo marca o \"para cima\" da tela.",
            fontSize = 13.sp, color = Cores.Texto
        )

        // aviso: bloqueio, giro, virada, vitória
        val aviso = jogo.aviso
        if (aviso != null) {
            val cor = when (aviso.tipo) {
                TipoAviso.BLOQUEIO -> Cores.Bloqueio
                TipoAviso.VITORIA -> Cores.Vitoria
                TipoAviso.INFO -> Cores.Info
            }
            Box(Modifier.fillMaxWidth().background(cor, RoundedCornerShape(2.dp)).padding(12.dp)) {
                Text(aviso.texto, color = Cores.Texto, fontSize = 15.sp)
            }
        }

        val dica = estado.dica
        if (dica != null) {
            Box(Modifier.fillMaxWidth().background(Color(0xFFFBE3F0), RoundedCornerShape(10.dp)).padding(12.dp)) {
                Text("Dica ${dica.nivel} de 3: ${dica.texto}", color = Cores.Texto, fontSize = 15.sp)
            }
        }

        if (jogo.venceu) {
            Text("Labirinto concluído!", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Cores.Jogador)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (proximo != null) Button(onClick = { onProximo(proximo.id) }) { Text("Próximo labirinto") }
                OutlinedButton(onClick = onSair) { Text("Voltar ao menu") }
            }
        } else {
            Direcional(onAndar)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = onDesfazer, enabled = jogo.anteriores.isNotEmpty()) { Text("Desfazer") }
            OutlinedButton(onClick = onRecomecar) { Text("Reiniciar") }
            OutlinedButton(onClick = onDica, enabled = !jogo.venceu) { Text("Dica") }
        }
        if (!jogo.venceu) OutlinedButton(onClick = onSair) { Text("Voltar ao menu") }

        // Rastro (R3c): para cada passo, o que era o "para cima" da tela no cartão.
        if (jogo.passos.isNotEmpty()) {
            Text("Rastro", fontFamily = FontFamily.Serif, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Cores.Texto)
            for (linha in descreverRastro(jogo.passos).asReversed()) {
                Text(linha, fontSize = 13.sp, color = Cores.Texto)
            }
        }
    }
}

// Os botões são direções da TELA. O que cada um faz no cartão depende do giro atual.
@Composable
private fun Direcional(onAndar: (Direcao) -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Button(onClick = { onAndar(Direcao.CIMA) }, shape = RoundedCornerShape(4.dp), modifier = Modifier.size(width = 72.dp, height = 56.dp)) { Text("↑", fontSize = 24.sp) }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(onClick = { onAndar(Direcao.ESQUERDA) }, shape = RoundedCornerShape(4.dp), modifier = Modifier.size(width = 72.dp, height = 56.dp)) { Text("←", fontSize = 24.sp) }
            Button(onClick = { onAndar(Direcao.DIREITA) }, shape = RoundedCornerShape(4.dp), modifier = Modifier.size(width = 72.dp, height = 56.dp)) { Text("→", fontSize = 24.sp) }
        }
        Button(onClick = { onAndar(Direcao.BAIXO) }, shape = RoundedCornerShape(4.dp), modifier = Modifier.size(width = 72.dp, height = 56.dp)) { Text("↓", fontSize = 24.sp) }
    }
}
