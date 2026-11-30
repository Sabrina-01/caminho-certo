package br.univali.caminhocerto.domain

// ---------------------------------------------------------------------------------------------
// A REGRA DO JOGO. Nada aqui conhece Compose, Android ou ViewModel: são funções puras,
// que recebem um estado e devolvem um estado novo. Por isso dá para testar em segundos.
//
// Por que funções puras e estado imutável?
//  - O mesmo estado e o mesmo botão sempre dão o mesmo resultado: os testes ficam simples.
//  - O solver (Solver.kt) e as dicas (Dicas.kt) podem chamar mover() à vontade para "simular"
//    jogadas, sem estragar o estado do jogo de verdade.
//  - Desfazer vira só guardar o estado anterior, porque nada é alterado no lugar.
// ---------------------------------------------------------------------------------------------

// O jogo começa no nó "inicio", com a carta sem giro (giros = 0, rotacoes = [0]).
// Os valores padrão de Posicao já representam "carta na orientação original".
fun iniciar(labirinto: Labirinto): EstadoJogo =
    EstadoJogo(labirinto = labirinto, posicao = Posicao(no = labirinto.inicio))

// O jogador aperta uma direção NA TELA. Como a carta pode estar girada, primeiro descobrimos
// que direção isso é no cartão, depois olhamos a passagem, a porta e o ícone do nó de chegada.
fun mover(estado: EstadoJogo, direcaoNaTela: Direcao): EstadoJogo {
    // Depois da vitória nenhum botão muda nada. Devolver o mesmo estado (sem passo novo) também
    // faz o solver tratar o estado vencido como "parado".
    if (estado.venceu) return estado

    val labirinto = estado.labirinto
    val posicao = estado.posicao
    // Por que girar(-giros)? A carta foi girada "giros" quartos de volta no sentido horário.
    // Um lado d do cartão aparece na tela como d.girar(giros). Para fazer o caminho inverso
    // (da tela para o cartão) desfazemos o giro: girar(-giros), no sentido anti-horário.
    // Exemplo: carta em 90°. O lado de CIMA do cartão está apontando para a DIREITA da tela.
    // Então o botão → (DIREITA) significa "subir no cartão": DIREITA.girar(-1) == CIMA.
    // As passagens do labirinto estão guardadas em direções DO CARTÃO, por isso a tradução vem antes.
    val direcaoNoCartao = direcaoNaTela.girar(-posicao.giros)

    // Sem passagem nessa direção: o jogador fica onde está. Só o aviso muda; não há passo novo nem
    // "foto" para desfazer, porque nada aconteceu de fato.
    val destino = labirinto.vizinho(posicao.no, direcaoNoCartao)
        ?: return estado.copy(aviso = Aviso(TipoAviso.INFO, "Não há passagem nessa direção."))
    val (proximoNo, passagem) = destino

    // Porta: abre só se a seta, depois de girada com a carta, apontar para cima.
    // Aqui o sentido é o contrário do de cima: a seta está IMPRESSA no cartão, e queremos saber para
    // onde ela aponta NA TELA. Por isso girar(+giros): a seta gira junto com a carta.
    // Comparamos com CIMA porque a regra do jogo fala do "para cima" da tela (o triângulo laranja
    // no topo do mapa), e não do "para cima" do cartão. Na conta: abre quando (seta + giros) mod 4 == 0.
    // Exemplo do teste: seta ESQUERDA, carta em 0° -> aponta para a esquerda (fechada);
    // depois de um giro, ESQUERDA.girar(1) == CIMA -> abre.
    val seta = passagem.seta
    if (seta != null) {
        val setaNaTela = seta.girar(posicao.giros)
        if (setaNaTela != Direcao.CIMA) {
            // A mensagem diz a condição E para onde a seta aponta agora, nos termos da tela,
            // para o jogador entender o que precisa mudar (girar a carta) sem ler um tutorial.
            val texto = "Porta bloqueada: ela só abre quando a seta aponta para cima. " +
                "Agora a seta aponta ${setaNaTela.rotulo}."
            // Bloqueio não gasta passo: a posição, os passos e a pilha de desfazer ficam iguais.
            return estado.copy(aviso = Aviso(TipoAviso.BLOQUEIO, texto))
        }
    }

    // A passagem está livre: o jogador chega ao nó e o ícone (se houver) age.
    // O ícone age AO CHEGAR no nó, por isso olhamos o ícone de proximoNo, e não o do nó atual.
    var novaPosicao = posicao.copy(no = proximoNo)
    var evento: Evento? = null
    var aviso: Aviso? = null
    val icone = labirinto.iconeEm(proximoNo)
    if (icone != null) {
        when (icone.tipo) {
            TipoIcone.GIRO -> {
                // Um quarto de volta no sentido horário. "giros" NÃO é reduzido com mod 4 de propósito:
                // a tela anima até giros * 90°, e um número sempre crescente faz a carta continuar
                // girando para o mesmo lado (de 270° para 360°, em vez de voltar de 270° para 0°).
                // Para as regras isso não muda nada, porque girar() já usa mod 4.
                val giros = posicao.giros + 1
                val graus = giros.mod(4) * 90
                // "rotacoes" guarda cada orientação pela qual a carta passou, em graus (0, 90, 180, 270).
                // É essa lista que a saída com sequência confere.
                novaPosicao = novaPosicao.copy(giros = giros, rotacoes = posicao.rotacoes + graus)
                evento = Evento.GIROU
                aviso = Aviso(TipoAviso.INFO, "A carta girou um quarto de volta e agora está em $graus°.")
            }
            TipoIcone.VIRAR -> {
                // Virar troca para o nó da outra face, na mesma posição (a Validacao garante isso).
                // Os giros continuam os mesmos: virar a carta não muda a orientação dela na tela.
                // O "?: proximoNo" só evita quebrar se o destino faltar; a validação já acusa esse erro.
                novaPosicao = novaPosicao.copy(no = icone.destino ?: proximoNo)
                evento = Evento.VIROU
                aviso = Aviso(TipoAviso.INFO, "Você virou a carta e passou para o outro lado.")
            }
        }
    }

    // O passo guarda os giros de ANTES do movimento, porque o rastro quer saber como a carta estava
    // quando o jogador apertou o botão (e não depois de um eventual giro no nó de chegada).
    val passo = Passo(movimento = direcaoNaTela, giros = posicao.giros, evento = evento)
    // "anteriores" recebe a posição ANTIGA: é a pilha de "fotos" que desfazer() usa para voltar.
    val novo = estado.copy(
        posicao = novaPosicao,
        passos = estado.passos + passo,
        anteriores = estado.anteriores + posicao,
        aviso = aviso
    )

    // Saída: só vale se a sequência de rotações exigida (quando existir) tiver sido cumprida.
    // A conferência vem DEPOIS de montar "novo": mesmo quando a sequência não bate, o jogador
    // chegou ao nó da saída, o passo conta e dá para desfazer ou seguir andando.
    if (novaPosicao.no == labirinto.saida.no) {
        val sequencia = labirinto.saida.sequencia
        return if (sequenciaCumprida(novaPosicao.rotacoes, sequencia)) {
            novo.copy(venceu = true, aviso = Aviso(TipoAviso.VITORIA, "Você chegou à saída!"))
        } else {
            // Mostrar o que foi feito ao lado do que é exigido deixa a regra visível para o jogador.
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
// Por que as últimas? Porque o que importa é como a carta chegou à saída: giros antigos, feitos
// lá no começo, não devem contar. Sequência vazia = saída comum, sempre vale.
fun sequenciaCumprida(rotacoes: List<Int>, sequencia: List<Int>): Boolean =
    sequencia.isEmpty() || rotacoes.takeLast(sequencia.size) == sequencia

// Desfazer volta uma "foto" na pilha. É barato de propósito: errar não pode custar caro.
// Como cada Posicao guarda nó, giros e rotações juntos, voltar a foto desfaz também um giro
// ou uma virada, sem nenhuma conta ao contrário.
fun desfazer(estado: EstadoJogo): EstadoJogo {
    // Pilha vazia (início do labirinto): não quebra, só avisa.
    if (estado.anteriores.isEmpty()) {
        return estado.copy(aviso = Aviso(TipoAviso.INFO, "Não há movimento para desfazer."))
    }
    // "anteriores" e "passos" crescem juntos em mover(), então tiramos o último de cada um.
    // venceu = false porque, se o último movimento foi a vitória, desfazê-lo volta a partida.
    return estado.copy(
        posicao = estado.anteriores.last(),
        anteriores = estado.anteriores.dropLast(1),
        passos = estado.passos.dropLast(1),
        venceu = false,
        aviso = Aviso(TipoAviso.INFO, "Último movimento desfeito.")
    )
}

// Texto do rastro: para cada passo, qual lado do cartão era o "para cima" da tela.
// Serve para o jogador entender por que um botão "mudou de sentido" depois de um giro.
// O lado vem de Passo.ladoParaCima, que usa a mesma conta de mover(): CIMA.girar(-giros).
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
