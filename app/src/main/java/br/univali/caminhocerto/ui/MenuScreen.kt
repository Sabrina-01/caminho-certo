package br.univali.caminhocerto.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.univali.caminhocerto.domain.Labirinto
import br.univali.caminhocerto.domain.labirintoLiberado
import br.univali.caminhocerto.domain.motivoBloqueio

@Composable
fun MenuScreen(estado: UiState, onAbrir: (String) -> Unit, onZerar: () -> Unit) {
    var confirmar by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(Cores.Fundo).padding(16.dp)) {
        Text("Caminho Certo", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Cores.Texto)
        Text(
            "Atravesse a carta até a saída. Cada labirinto ensina uma regra nova.",
            fontSize = 14.sp, color = Cores.Texto, modifier = Modifier.padding(bottom = 8.dp)
        )

        when {
            estado.carregando -> Text("Carregando labirintos...")
            estado.erro != null -> Text("Erro: ${estado.erro}", color = Cores.Porta)
            else -> {
                val niveis = estado.labirintos.groupBy { it.nivel }
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for ((nivel, grupo) in niveis) {
                        item(key = "nivel-$nivel") {
                            val feitos = grupo.count { it.id in estado.concluidos }
                            Text(
                                "Nível $nivel · ${grupo.first().nivelNome}  ($feitos/${grupo.size})",
                                fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Cores.Texto,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                        items(grupo, key = { it.id }) { l ->
                            CartaoLabirinto(l, estado, onAbrir)
                        }
                    }
                }
                OutlinedButton(onClick = { confirmar = true }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Text("Zerar progresso")
                }
            }
        }
    }

    if (confirmar) {
        AlertDialog(
            onDismissRequest = { confirmar = false },
            title = { Text("Zerar progresso?") },
            text = { Text("Todos os labirintos concluídos voltam a ficar como novos.") },
            confirmButton = { TextButton(onClick = { onZerar(); confirmar = false }) { Text("Zerar") } },
            dismissButton = { TextButton(onClick = { confirmar = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun CartaoLabirinto(l: Labirinto, estado: UiState, onAbrir: (String) -> Unit) {
    val liberado = labirintoLiberado(l, estado.labirintos, estado.concluidos)
    val feito = l.id in estado.concluidos
    val situacao = when {
        feito -> "Concluído"
        liberado -> "Disponível"
        else -> "Trancado · " + (motivoBloqueio(l, estado.labirintos, estado.concluidos) ?: "")
    }
    val fundo = if (liberado) androidx.compose.ui.graphics.Color.White else Cores.Info
    Box(
        Modifier
            .fillMaxWidth()
            .background(fundo, RoundedCornerShape(12.dp))
            .clickable(enabled = liberado) { onAbrir(l.id) }
            .padding(14.dp)
    ) {
        Column {
            Text("${l.ordem}. ${l.nome}", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Cores.Texto)
            if (l.novaMecanica != null) Text("Novidade: ${l.novaMecanica}", fontSize = 13.sp, color = Cores.Texto)
            Text(situacao, fontSize = 13.sp, color = if (feito) Cores.Jogador else Cores.Texto)
        }
    }
}
