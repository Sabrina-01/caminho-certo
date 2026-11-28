package br.univali.caminhocerto.domain

// Eixo de ampliação: dicas progressivas. Três níveis, sempre nesta ordem, e nunca a resposta inteira:
//   1) nomeia a condição que o labirinto ensina;
//   2) mostra QUAL trecho olhar;
//   3) mostra o PRÓXIMO passo.
data class Dica(
    val nivel: Int,
    val texto: String,
    val no: String? = null,                         // nó a destacar no mapa
    val passagem: Pair<String, String>? = null      // passagem a destacar no mapa
)

fun gerarDica(estado: EstadoJogo, nivel: Int): Dica {
    val labirinto = estado.labirinto
    if (nivel <= 1) return Dica(1, labirinto.dica)

    val caminho = resolver(estado)
        ?: return Dica(nivel, "Daqui não há como chegar à saída. Desfaça alguns movimentos.")
    if (caminho.isEmpty()) return Dica(nivel, "Você já está na saída.")

    // Percorre a solução e olha o que acontece no primeiro passo.
    if (nivel == 2) {
        var atual = estado
        for (direcao in caminho) {
            val (proximo, passagem) = labirinto.vizinho(atual.posicao.no, direcao.girar(-atual.posicao.giros))
                ?: break
            val importante = passagem.seta != null || labirinto.iconeEm(proximo) != null ||
                proximo == labirinto.saida.no
            if (importante) {
                val destaque = if (passagem.seta != null) passagem.de to passagem.para else null
                return Dica(2, "Olhe com atenção para este ponto do mapa.", no = proximo, passagem = destaque)
            }
            atual = mover(atual, direcao)
        }
        return Dica(2, "Olhe com atenção para este ponto do mapa.", no = labirinto.saida.no)
    }

    val primeiro = caminho.first()
    val (proximo, _) = labirinto.vizinho(estado.posicao.no, primeiro.girar(-estado.posicao.giros))
        ?: return Dica(3, "O próximo passo é ir ${primeiro.rotulo}.")
    return Dica(3, "O próximo passo é ir ${primeiro.rotulo}.", no = proximo)
}
