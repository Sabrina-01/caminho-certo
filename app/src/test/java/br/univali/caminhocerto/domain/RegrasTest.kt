package br.univali.caminhocerto.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Testes da regra do jogo (R4). Rodam na JVM, sem emulador: a regra não depende da interface.
class RegrasTest {

    // a(0,0) --- b(2,0) --porta(seta ESQUERDA)-- c(4,0)
    //               |
    //             d(2,2)  [GIRO]
    // A porta aponta para a esquerda: fechada. Depois de UM giro, a seta aponta para cima: abre.
    private fun labirintoComPorta() = labirinto(
        nos = listOf(No("a", 0, 0), No("b", 2, 0), No("c", 4, 0), No("d", 2, 2)),
        passagens = listOf(
            Passagem("a", "b"),
            Passagem("b", "c", seta = Direcao.ESQUERDA),
            Passagem("b", "d")
        ),
        icones = listOf(Icone("d", TipoIcone.GIRO)),
        saida = Saida("c")
    )

    @Test
    fun movimentoValidoMudaDeNoERegistraOPasso() {
        val estado = mover(iniciar(labirintoComPorta()), Direcao.DIREITA)
        assertEquals("b", estado.posicao.no)
        assertEquals(1, estado.passos.size)
        assertEquals(1, estado.anteriores.size)
    }

    @Test
    fun semPassagemNaDirecaoOJogadorFicaOndeEstava() {
        val inicio = iniciar(labirintoComPorta())
        val estado = mover(inicio, Direcao.CIMA)
        assertEquals(inicio.posicao, estado.posicao)
        assertEquals(TipoAviso.INFO, estado.aviso?.tipo)
    }

    @Test
    fun portaFechadaBloqueiaEDizAConDicaoComOsTermosDoJogo() {
        val noB = mover(iniciar(labirintoComPorta()), Direcao.DIREITA)
        val tentativa = mover(noB, Direcao.DIREITA)
        assertEquals("b", tentativa.posicao.no)
        assertEquals(TipoAviso.BLOQUEIO, tentativa.aviso?.tipo)
        val texto = tentativa.aviso!!.texto
        assertTrue(texto, texto.contains("a seta aponta para cima"))
        assertTrue(texto, texto.contains("para a esquerda"))
        assertEquals(noB.passos.size, tentativa.passos.size)   // bloqueio não gasta passo
    }

    @Test
    fun giroAbreUmaPortaQueEstavaFechada() {
        var e = iniciar(labirintoComPorta())
        e = mover(e, Direcao.DIREITA)            // a -> b
        e = mover(e, Direcao.BAIXO)              // b -> d (giro: a carta fica em 90 graus)
        assertEquals(90, e.rotacao)
        // Com a carta girada, "para a direita" na tela já não é "para a direita" no cartão.
        e = mover(e, Direcao.DIREITA)            // d -> b  (o cartão manda subir; na tela é a direita)
        assertEquals("b", e.posicao.no)
        e = mover(e, Direcao.BAIXO)              // b -> c  (no cartão é a direita; na tela é para baixo)
        assertEquals("c", e.posicao.no)
        assertTrue(e.venceu)
    }

    @Test
    fun oBotaoDaTelaSignificaOutraCoisaDepoisDoGiro() {
        var e = iniciar(labirintoComPorta())
        e = mover(mover(e, Direcao.DIREITA), Direcao.BAIXO)       // agora a carta está girada
        val tentativaAntiga = mover(e, Direcao.CIMA)               // antes do giro, "cima" de d era b
        assertEquals("d", tentativaAntiga.posicao.no)              // agora "cima" na tela não leva a b
    }

    @Test
    fun desfazerVoltaAoEstadoAnteriorInclusiveNoGiro() {
        var e = iniciar(labirintoComPorta())
        e = mover(e, Direcao.DIREITA)
        val antesDoGiro = e
        e = mover(e, Direcao.BAIXO)
        assertEquals(90, e.rotacao)
        e = desfazer(e)
        assertEquals(antesDoGiro.posicao, e.posicao)
        assertEquals(0, e.rotacao)
        assertEquals(antesDoGiro.passos, e.passos)
    }

    @Test
    fun desfazerSemHistoricoNaoQuebra() {
        val inicio = iniciar(labirintoComPorta())
        val e = desfazer(inicio)
        assertEquals(inicio.posicao, e.posicao)
    }

    @Test
    fun aSaidaPodeExigirUmaSequenciaDeRotacoes() {
        // a(0,0) - b(2,0)[GIRO] - c(4,0) saída, que só vale com 90 e depois 180
        val l = labirinto(
            nos = listOf(No("a", 0, 0), No("b", 2, 0), No("c", 4, 0)),
            passagens = listOf(Passagem("a", "b"), Passagem("b", "c")),
            icones = listOf(Icone("b", TipoIcone.GIRO)),
            saida = Saida("c", sequencia = listOf(90, 180))
        )
        var e = iniciar(l)
        e = mover(e, Direcao.DIREITA)            // a -> b: giro 1 (rotações 0, 90)
        e = mover(e, Direcao.BAIXO)              // b -> c: chegou, mas a sequência ainda não bate
        assertFalse(e.venceu)
        assertEquals(TipoAviso.BLOQUEIO, e.aviso?.tipo)
        assertTrue(e.aviso!!.texto.contains("90° → 180°"))
        e = mover(e, Direcao.CIMA)               // c -> b: giro 2 (rotações 0, 90, 180)
        e = mover(e, Direcao.ESQUERDA)           // b -> c: agora vale
        assertTrue(e.venceu)
    }

    @Test
    fun virarLevaParaOutraFaceNaMesmaPosicao() {
        val l = labirinto(
            nos = listOf(No("a", 0, 0), No("b", 2, 0), No("b2", 2, 0, "B"), No("c2", 4, 0, "B")),
            passagens = listOf(Passagem("a", "b"), Passagem("b2", "c2")),
            icones = listOf(Icone("b", TipoIcone.VIRAR, destino = "b2")),
            saida = Saida("c2")
        )
        var e = iniciar(l)
        assertEquals("A", e.face)
        e = mover(e, Direcao.DIREITA)
        assertEquals("b2", e.posicao.no)
        assertEquals("B", e.face)
        e = mover(e, Direcao.DIREITA)
        assertTrue(e.venceu)
    }

    @Test
    fun oRastroDizQualLadoDoCartaoEstavaParaCima() {
        var e = iniciar(labirintoComPorta())
        e = mover(e, Direcao.DIREITA)            // passo 1: carta em 0 graus
        e = mover(e, Direcao.BAIXO)              // passo 2: carta em 0 graus, chega no giro
        e = mover(e, Direcao.DIREITA)            // passo 3: carta em 90 graus
        assertEquals(Direcao.CIMA, e.passos[0].ladoParaCima)
        assertEquals(Direcao.ESQUERDA, e.passos[2].ladoParaCima)   // girou 90: o lado esquerdo foi para cima
        val texto = descreverRastro(e.passos)
        assertEquals(3, texto.size)
        assertTrue(texto[2], texto[2].contains("lado da esquerda da carta"))
    }

    @Test
    fun oSolverEncontraUmCaminhoQueDeFatoVence() {
        val inicio = iniciar(labirintoComPorta())
        val caminho = resolver(inicio)
        assertNotNull(caminho)
        var e = inicio
        for (d in caminho!!) e = mover(e, d)
        assertTrue(e.venceu)
    }

    @Test
    fun dicasSaoProgressivasENuncaDaoARespostaInteira() {
        val l = labirintoComPorta().copy(dica = "Uma porta só abre com a seta para cima.")
        val e = iniciar(l)
        val d1 = gerarDica(e, 1)
        val d2 = gerarDica(e, 2)
        val d3 = gerarDica(e, 3)
        assertEquals("Uma porta só abre com a seta para cima.", d1.texto)
        assertEquals(null, d1.no)                        // dica 1 só nomeia a condição
        assertNotNull(d2.no)                              // dica 2 mostra onde olhar
        assertNotNull(d3.no)                              // dica 3 mostra o próximo passo
        assertTrue(d3.texto.startsWith("O próximo passo"))
    }

    @Test
    fun validacaoPegaErrosComuns() {
        val ruim = labirinto(
            nos = listOf(No("a", 0, 0), No("b", 2, 2)),
            passagens = listOf(Passagem("a", "b")),       // diagonal
            saida = Saida("zzz")                          // saída inexistente
        )
        val erros = validar(ruim)
        assertTrue(erros.toString(), erros.any { it.contains("não é reta") })
        assertTrue(erros.toString(), erros.any { it.contains("saída") })
    }

    private fun labirinto(
        nos: List<No>,
        passagens: List<Passagem>,
        saida: Saida,
        icones: List<Icone> = emptyList()
    ) = Labirinto(
        id = "teste", nome = "Teste", nivel = 1, nivelNome = "Teste", ordem = 1, novaMecanica = null,
        mecanicas = listOf("percurso"), dica = "", inicio = "a", saida = saida,
        nos = nos, passagens = passagens, icones = icones
    )
}
