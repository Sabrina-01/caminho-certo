package br.univali.caminhocerto.domain

// Eixo de ampliação: dicas progressivas. Três níveis, sempre nesta ordem, e nunca a resposta inteira:
//   1) nomeia a condição que o labirinto ensina;
//   2) mostra QUAL trecho olhar;
//   3) mostra o PRÓXIMO passo.
// Por que em níveis? Cada nível dá só um pouco mais de ajuda. Assim o jogador ainda pensa e
// descobre a regra sozinho, que é a proposta do jogo (aprender jogando, sem tutorial).
// A dica não mexe no estado do jogo: só devolve um texto e, se for o caso, o que destacar no mapa.
data class Dica(
    val nivel: Int,
    val texto: String,
    val no: String? = null,                         // nó a destacar no mapa
    val passagem: Pair<String, String>? = null      // passagem a destacar no mapa
)

fun gerarDica(estado: EstadoJogo, nivel: Int): Dica {
    val labirinto = estado.labirinto
    // Nível 1 não precisa do solver: o texto vem pronto do JSON ("dica" do labirinto), escrito
    // por quem montou o labirinto para nomear a mecânica que ele ensina.
    if (nivel <= 1) return Dica(1, labirinto.dica)

    // Níveis 2 e 3 resolvem a partir do estado ATUAL, e não do início: assim a dica vale para onde
    // o jogador está agora, com a carta girada do jeito que está.
    val caminho = resolver(estado)
        ?: return Dica(nivel, "Daqui não há como chegar à saída. Desfaça alguns movimentos.")
    if (caminho.isEmpty()) return Dica(nivel, "Você já está na saída.")

    // Percorre a solução e olha o que acontece no primeiro passo.
    // Mais precisamente: procura o PRIMEIRO ponto "importante" do caminho (porta, ícone ou saída).
    // Destacar esse ponto mostra onde está o desafio sem dizer quais botões apertar.
    if (nivel == 2) {
        var atual = estado
        for (direcao in caminho) {
            // "direcao" é um botão da tela. Para achar a passagem é preciso traduzir para o cartão
            // com a mesma conta de mover(): girar(-giros) com os giros do estado simulado.
            val (proximo, passagem) = labirinto.vizinho(atual.posicao.no, direcao.girar(-atual.posicao.giros))
                ?: break
            val importante = passagem.seta != null || labirinto.iconeEm(proximo) != null ||
                proximo == labirinto.saida.no
            if (importante) {
                // Se o ponto importante é uma porta, destaca também a passagem (a barra da porta),
                // porque é ela que o jogador precisa observar.
                val destaque = if (passagem.seta != null) passagem.de to passagem.para else null
                return Dica(2, "Olhe com atenção para este ponto do mapa.", no = proximo, passagem = destaque)
            }
            // Ainda não chegou em nada importante: simula o passo com mover() para que os giros
            // de "atual" fiquem certos na próxima volta do laço.
            atual = mover(atual, direcao)
        }
        // Segurança: se nada importante apareceu no caminho, a saída é o ponto a olhar.
        return Dica(2, "Olhe com atenção para este ponto do mapa.", no = labirinto.saida.no)
    }

    // Nível 3: só o PRIMEIRO botão do caminho, nunca o caminho inteiro. O texto usa o rótulo da
    // direção na tela ("para a direita"...), que é o botão que o jogador vai apertar.
    val primeiro = caminho.first()
    // O nó de chegada é destacado no mapa; para achá-lo, de novo traduzimos tela -> cartão.
    val (proximo, _) = labirinto.vizinho(estado.posicao.no, primeiro.girar(-estado.posicao.giros))
        ?: return Dica(3, "O próximo passo é ir ${primeiro.rotulo}.")
    return Dica(3, "O próximo passo é ir ${primeiro.rotulo}.", no = proximo)
}
