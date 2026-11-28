package br.univali.caminhocerto.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.univali.caminhocerto.data.CaminhoDatabase
import br.univali.caminhocerto.data.LabirintoAssets
import br.univali.caminhocerto.data.ProgressoRepository
import br.univali.caminhocerto.domain.Dica
import br.univali.caminhocerto.domain.Direcao
import br.univali.caminhocerto.domain.EstadoJogo
import br.univali.caminhocerto.domain.Labirinto
import br.univali.caminhocerto.domain.gerarDica
import br.univali.caminhocerto.domain.iniciar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import br.univali.caminhocerto.domain.desfazer as aplicarDesfazer
import br.univali.caminhocerto.domain.mover as aplicarMovimento

// TODO o estado que a tela precisa, num único objeto imutável (R4).
data class UiState(
    val labirintos: List<Labirinto> = emptyList(),
    val concluidos: Set<String> = emptySet(),
    val jogo: EstadoJogo? = null,
    val dicasUsadas: Int = 0,
    val dica: Dica? = null,
    val carregando: Boolean = true,
    val erro: String? = null
)

// O ViewModel só recebe eventos da tela, chama as funções puras do domínio e publica o novo estado.
// Nenhuma regra do jogo mora aqui nem nos @Composable.
class JogoViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = ProgressoRepository(CaminhoDatabase.obter(application).progressoDao())

    private val _estado = MutableStateFlow(UiState())
    val estado: StateFlow<UiState> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val lista = withContext(Dispatchers.IO) { LabirintoAssets.carregar(application) }
                _estado.update {
                    it.copy(labirintos = lista.sortedWith(compareBy({ l -> l.nivel }, { l -> l.ordem })), carregando = false)
                }
            } catch (e: Exception) {
                _estado.update { it.copy(carregando = false, erro = e.message ?: "Erro ao ler os labirintos.") }
            }
        }
        viewModelScope.launch {
            repositorio.concluidos.collect { conjunto -> _estado.update { it.copy(concluidos = conjunto) } }
        }
    }

    fun abrir(labirintoId: String) {
        val labirinto = _estado.value.labirintos.firstOrNull { it.id == labirintoId } ?: return
        _estado.update { it.copy(jogo = iniciar(labirinto), dicasUsadas = 0, dica = null) }
    }

    fun andar(direcao: Direcao) {
        val antes = _estado.value.jogo ?: return
        val depois = aplicarMovimento(antes, direcao)
        _estado.update { it.copy(jogo = depois, dica = null) }
        if (depois.venceu && !antes.venceu) {
            viewModelScope.launch { repositorio.marcarConcluido(depois.labirinto.id) }
        }
    }

    fun desfazer() {
        val atual = _estado.value.jogo ?: return
        _estado.update { it.copy(jogo = aplicarDesfazer(atual), dica = null) }
    }

    fun recomecar() {
        val atual = _estado.value.jogo ?: return
        _estado.update { it.copy(jogo = iniciar(atual.labirinto), dica = null, dicasUsadas = 0) }
    }

    // Dica progressiva: cada toque libera o nível seguinte (1, 2, 3) e nunca a solução inteira.
    fun pedirDica() {
        val atual = _estado.value
        val jogo = atual.jogo ?: return
        if (jogo.venceu) return
        val nivel = minOf(atual.dicasUsadas + 1, 3)
        _estado.update { it.copy(dica = gerarDica(jogo, nivel), dicasUsadas = nivel) }
    }

    fun sair() {
        _estado.update { it.copy(jogo = null, dica = null, dicasUsadas = 0) }
    }

    // Zerar progresso (R6).
    fun zerarProgresso() {
        viewModelScope.launch { repositorio.zerar() }
    }
}
