package br.univali.caminhocerto.domain

// ---------------------------------------------------------------------------------------------
// A REGRA DO JOGO. Nada aqui conhece Compose, Android ou ViewModel: são funções puras,
// que recebem um estado e devolvem um estado novo. Por isso dá para testar em segundos.
// ---------------------------------------------------------------------------------------------

fun iniciar(labirinto: Labirinto): EstadoJogo =
    EstadoJogo(labirinto = labirinto, posicao = Posicao(no = labirinto.inicio))

// O jogador aperta uma direção NA TELA. Como a carta pode estar girada, primeiro descobrimos
// que direção isso é no cartão, depois olhamos a passagem, a porta e o ícone do nó de chegada.
fun mover(estado: EstadoJogo, direcaoNaTela: Direcao): EstadoJogo {
    if (estado.venceu) return estado

    val labirinto = estado.labirinto
    val posicao = estado.posicao
    val direcaoNoCartao = direcaoNaTela.girar(-posicao.giros)

    val destino = labirinto.vizinho(posicao.no, direcaoNoCartao)
        ?: return estado.copy(aviso = Aviso(TipoAviso.INFO, "Não há passagem nessa direção."))
    val (proximoNo, passagem) = destino

    // Porta: abre só se a seta, depois de girada com a carta, apontar para cima.
    val seta = passagem.seta
    if (seta != null) {
        val setaNaTela = seta.girar(posicao.giros)
        if (setaNaTela != Direcao.CIMA) {
            val texto = "Porta bloqueada: ela só abre quando a seta aponta para cima. " +
                "Agora a seta aponta ${setaNaTela.rotulo}."
            return estado.copy(aviso = Aviso(TipoAviso.BLOQUEIO, texto))
        }
    }

    // A passagem está livre: o jogador chega ao nó e o ícone (se houver) age.
    var novaPosicao = posicao.copy(no = proximoNo)
    var evento: Evento? = null
    var aviso: Aviso? = null
    val icone = labirinto.iconeEm(proximoNo)
    if (icone != null) {
        when (icone.tipo) {
            TipoIcone.GIRO -> {
                val giros = posicao.giros + 1
                val graus = giros.mod(4) * 90
                novaPosicao = novaPosicao.copy(giros = giros, rotacoes = posicao.rotacoes + graus)
                evento = Evento.GIROU
                aviso = Aviso(TipoAviso.INFO, "A carta girou um quarto de volta e agora está em $graus°.")
            }
            TipoIcone.VIRAR -> {
                novaPosicao = novaPosicao.copy(no = icone.destino ?: proximoNo)
                evento = Evento.VIROU
                aviso = Aviso(TipoAviso.INFO, "Você virou a carta e passou para o outro lado.")
            }
        }
    }

    val passo = Passo(movimento = direcaoNaTela, giros = posicao.giros, evento = evento)
    val novo = estado.copy(
        posicao = novaPosicao,
        passos = estado.passos + passo,
        anteriores = estado.anteriores + posicao,
        aviso = aviso
    )

    // Saída: só vale se a sequência de rotações exigida (quando existir) tiver sido cumprida.
    if (novaPosicao.no == labirinto.saida.no) {
        val sequencia = labirinto.saida.sequencia
        return if (sequenciaCumprida(novaPosicao.rotacoes, sequencia)) {
            novo.copy(venceu = true, aviso = Aviso(TipoAviso.VITORIA, "Você chegou à saída!"))
        } else {
            val feito = novaPosicao.rotacoes.takeLast(sequencia.size).joinToString(" → ") { "$it°" }
            val exigido = sequencia.joinToString(" → ") { "$it°" }
            novo.copy(
                aviso = Aviso(
                    TipoAviso.BLOQUEIO,
                    "A saída só vale depois da sequência de rotações $exigido. Até aqui: $feito."
                )
            )
        }
    }
    return novo
}

// A saída vale se as ÚLTIMAS rotações da carta forem iguais à sequência exigida.
fun sequenciaCumprida(rotacoes: List<Int>, sequencia: List<Int>): Boolean =
    sequencia.isEmpty() || rotacoes.takeLast(sequencia.size) == sequencia

// Desfazer volta uma "foto" na pilha. É barato de propósito: errar não pode custar caro.
fun desfazer(estado: EstadoJogo): EstadoJogo {
    if (estado.anteriores.isEmpty()) {
        return estado.copy(aviso = Aviso(TipoAviso.INFO, "Não há movimento para desfazer."))
    }
    return estado.copy(
        posicao = estado.anteriores.last(),
        anteriores = estado.anteriores.dropLast(1),
        passos = estado.passos.dropLast(1),
        venceu = false,
        aviso = Aviso(TipoAviso.INFO, "Último movimento desfeito.")
    )
}

// Texto do rastro: para cada passo, qual lado do cartão era o "para cima" da tela.
fun descreverRastro(passos: List<Passo>): List<String> =
    passos.mapIndexed { i, p ->
        val extra = when (p.evento) {
            Evento.GIROU -> " Chegou num giro."
            Evento.VIROU -> " Chegou numa virada."
            null -> ""
        }
        "${i + 1}. Foi ${p.movimento.rotulo}. Carta em ${p.graus}°: " +
            "o \"para cima\" da tela era o lado ${p.ladoParaCima.lado} da carta.$extra"
    }
