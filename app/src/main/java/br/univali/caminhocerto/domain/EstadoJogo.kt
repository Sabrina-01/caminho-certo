package br.univali.caminhocerto.domain

enum class Evento { GIROU, VIROU }

enum class TipoAviso { INFO, BLOQUEIO, VITORIA }

data class Aviso(val tipo: TipoAviso, val texto: String)

// Onde o jogador está e como a carta está. É uma "foto" que dá para guardar e restaurar (desfazer).
// giros conta quartos de volta no sentido horário; rotacoes guarda, em graus, cada orientação
// pela qual a carta já passou (começa em 0).
data class Posicao(
    val no: String,
    val giros: Int = 0,
    val rotacoes: List<Int> = listOf(0)
)

// Um movimento já feito. Serve para o rastro: "para cima" na tela era qual lado do cartão?
data class Passo(
    val movimento: Direcao,   // direção na tela em que o jogador andou
    val giros: Int,           // giros da carta NO MOMENTO do movimento (antes de chegar)
    val evento: Evento?       // o que o ícone do nó de chegada fez, se houver
) {
    val ladoParaCima: Direcao get() = Direcao.CIMA.girar(-giros)
    val graus: Int get() = (giros.mod(4)) * 90
}

// TODO o estado do jogo fica aqui, num objeto imutável. A tela só desenha isto.
data class EstadoJogo(
    val labirinto: Labirinto,
    val posicao: Posicao,
    val passos: List<Passo> = emptyList(),
    val anteriores: List<Posicao> = emptyList(),
    val aviso: Aviso? = null,
    val venceu: Boolean = false
) {
    val rotacao: Int get() = posicao.giros.mod(4) * 90
    val face: String get() = labirinto.no(posicao.no).face
}
