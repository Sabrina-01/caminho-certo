package br.univali.caminhocerto.domain

// Os tipos de ícone que existem no cartão.
enum class TipoIcone { GIRO, VIRAR }

// Um ponto do labirinto. A "face" diz de que lado da carta ele está ("A" ou "B").
data class No(val id: String, val x: Int, val y: Int, val face: String = "A")

// Uma passagem entre dois nós. Se tiver "seta", é uma porta:
// a seta está desenhada na carta e a porta só abre quando ela aponta para CIMA na tela.
data class Passagem(val de: String, val para: String, val seta: Direcao? = null)

// Um ícone num nó. GIRO gira a carta um quarto de volta ao chegar.
// VIRAR passa para o nó "destino", que fica na outra face, na mesma posição.
data class Icone(val no: String, val tipo: TipoIcone, val destino: String? = null)

// A saída. Se "sequencia" não for vazia, ela só vale quando as últimas rotações da carta
// forem exatamente essa sequência (por exemplo, 90 e depois 180).
data class Saida(val no: String, val sequencia: List<Int> = emptyList())

// Um labirinto é um grafo: nós, passagens, ícones e uma saída.
// A tela desenha esse grafo; a regra do jogo percorre esse grafo.
data class Labirinto(
    val id: String,
    val nome: String,
    val nivel: Int,
    val nivelNome: String,
    val ordem: Int,
    val novaMecanica: String?,
    val mecanicas: List<String>,
    val dica: String,
    val inicio: String,
    val saida: Saida,
    val nos: List<No>,
    val passagens: List<Passagem>,
    val icones: List<Icone>
) {
    private val nosPorId: Map<String, No> by lazy { nos.associateBy { it.id } }

    private val vizinhos: Map<String, Map<Direcao, Pair<String, Passagem>>> by lazy {
        val mapa = mutableMapOf<String, MutableMap<Direcao, Pair<String, Passagem>>>()
        for (p in passagens) {
            val a = nosPorId[p.de] ?: continue
            val b = nosPorId[p.para] ?: continue
            val direcao = direcaoEntre(a, b) ?: continue
            mapa.getOrPut(a.id) { mutableMapOf() }[direcao] = p.para to p
            mapa.getOrPut(b.id) { mutableMapOf() }[direcao.oposta()] = p.de to p
        }
        mapa
    }

    fun no(id: String): No = nosPorId.getValue(id)

    fun iconeEm(noId: String): Icone? = icones.firstOrNull { it.no == noId }

    // Para onde se vai saindo de um nó numa direção DO CARTÃO (não da tela).
    fun vizinho(noId: String, direcao: Direcao): Pair<String, Passagem>? = vizinhos[noId]?.get(direcao)
}

// Em que direção fica o nó "b" visto do nó "a". Só existem passagens retas.
fun direcaoEntre(a: No, b: No): Direcao? =
    Direcao.entries.firstOrNull { it.dx == Integer.signum(b.x - a.x) && it.dy == Integer.signum(b.y - a.y) }
