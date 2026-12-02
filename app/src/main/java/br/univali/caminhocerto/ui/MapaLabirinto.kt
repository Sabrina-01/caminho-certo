package br.univali.caminhocerto.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import br.univali.caminhocerto.domain.Dica
import br.univali.caminhocerto.domain.EstadoJogo
import br.univali.caminhocerto.domain.TipoIcone
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

// Só DESENHA. O ângulo da carta vem do estado (giros * 90) e é animado; nenhuma regra mora aqui.
@Composable
fun MapaLabirinto(estado: EstadoJogo, dica: Dica?, modifier: Modifier = Modifier) {
    val angulo by animateFloatAsState(
        targetValue = estado.posicao.giros * 90f,
        animationSpec = tween(450),
        label = "giro"
    )
    val l = estado.labirinto
    val face = estado.face
    val minX = l.nos.minOf { it.x }
    val maxX = l.nos.maxOf { it.x }
    val minY = l.nos.minOf { it.y }
    val maxY = l.nos.maxOf { it.y }
    val corCarta = if (face == "A") Cores.CartaA else Cores.CartaB

    Canvas(modifier = modifier.fillMaxWidth().aspectRatio(1f)) {
        val lado = size.minDimension
        val largura = (maxX - minX).coerceAtLeast(1)
        val altura = (maxY - minY).coerceAtLeast(1)
        val margem = lado * 0.16f
        val escala = (lado - 2 * margem) / max(largura, altura)
        val inicioX = (lado - (maxX - minX) * escala) / 2f
        val inicioY = (lado - (maxY - minY) * escala) / 2f
        fun ponto(x: Int, y: Int) = Offset(inicioX + (x - minX) * escala, inicioY + (y - minY) * escala)
        val espessura = (escala * 0.32f).coerceAtMost(lado * 0.07f)
        val raio = espessura * 0.85f

        withTransform({ rotate(angulo, pivot = Offset(lado / 2f, lado / 2f)) }) {
            // a carta
            val folga = margem * 0.55f
            val topo = Offset(inicioX - folga, inicioY - folga)
            val tamanho = Size((maxX - minX) * escala + 2 * folga, (maxY - minY) * escala + 2 * folga)
            drawRect(corCarta, topo, tamanho)
            drawRect(Cores.Texto, topo, tamanho, style = Stroke(lado * 0.006f))
            val recuo = lado * 0.012f
            if (face == "A") {
                drawRect(Cores.Texto, topo + Offset(recuo, recuo),
                    Size(tamanho.width - 2 * recuo, tamanho.height - 2 * recuo),
                    style = Stroke(lado * 0.003f))
            } else {
                var x = recuo
                while (x + recuo < tamanho.width) {
                    for (y in listOf(0f, tamanho.height - recuo)) {
                        drawLine(Cores.Texto, topo + Offset(x, y + recuo),
                            topo + Offset(x + recuo, y), lado * 0.004f)
                    }
                    x += 2 * recuo
                }
            }

            // passagens
            val passagens = l.passagens.filter { l.no(it.de).face == face }
            for (p in passagens) {
                val a = l.no(p.de)
                val b = l.no(p.para)
                drawLine(Cores.Corredor, ponto(a.x, a.y), ponto(b.x, b.y), strokeWidth = espessura, cap = StrokeCap.Round)
            }
            // dica: passagem em destaque
            val destaque = dica?.passagem
            if (destaque != null && l.no(destaque.first).face == face) {
                val a = l.no(destaque.first)
                val b = l.no(destaque.second)
                drawLine(Cores.Destaque, ponto(a.x, a.y), ponto(b.x, b.y), strokeWidth = espessura * 1.5f, cap = StrokeCap.Round)
                drawLine(Cores.Corredor, ponto(a.x, a.y), ponto(b.x, b.y), strokeWidth = espessura, cap = StrokeCap.Round)
            }
            // portas: uma barra e a seta impressa na carta
            for (p in passagens) {
                val seta = p.seta ?: continue
                val a = l.no(p.de)
                val b = l.no(p.para)
                val meio = Offset((ponto(a.x, a.y).x + ponto(b.x, b.y).x) / 2f, (ponto(a.x, a.y).y + ponto(b.x, b.y).y) / 2f)
                desenharPorta(meio, seta.dx.toFloat(), seta.dy.toFloat(), espessura)
            }

            // nós, ícones e saída
            for (n in l.nos.filter { it.face == face }) {
                val c = ponto(n.x, n.y)
                if (n.id == l.saida.no) {
                    drawCircle(Cores.CartaA, raio * 1.3f, c)
                    val passo = raio * 0.6f
                    val haste = Offset(c.x - passo, c.y - raio)
                    drawLine(Cores.Saida, haste, haste + Offset(0f, 2 * raio), raio * 0.2f)
                    for (linha in 0..1) for (coluna in 0..2) {
                        val tinta = if ((linha + coluna) % 2 == 0) Cores.Texto else Cores.CartaA
                        drawRect(tinta, haste + Offset(coluna * passo, linha * passo), Size(passo, passo))
                    }
                } else {
                    drawCircle(Cores.Corredor, raio, c)
                    if (n.id == l.inicio) drawCircle(Cores.CartaA, raio * 0.45f, c)
                }
                when (l.iconeEm(n.id)?.tipo) {
                    TipoIcone.GIRO -> desenharGiro(c, raio, corCarta)
                    TipoIcone.VIRAR -> desenharVirar(c, raio, corCarta)
                    null -> Unit
                }
            }

            // dica: nó em destaque
            val noDica = dica?.no?.let { l.no(it) }
            if (noDica != null && noDica.face == face) {
                drawCircle(Cores.Destaque, raio * 1.7f, ponto(noDica.x, noDica.y), style = Stroke(width = espessura * 0.4f))
            }

            // jogador
            val atual = l.no(estado.posicao.no)
            val centro = ponto(atual.x, atual.y)
            drawCircle(Color.White, raio * 1.15f, centro)
            drawCircle(Cores.Jogador, raio * 0.43f, centro - Offset(0f, raio * 0.38f))
            val peao = Path().apply {
                moveTo(centro.x, centro.y - raio * 0.2f)
                lineTo(centro.x + raio * 0.75f, centro.y + raio * 0.65f)
                lineTo(centro.x - raio * 0.75f, centro.y + raio * 0.65f)
                close()
            }
            drawPath(peao, Cores.Jogador)
        }

        // Marca fixa "para cima da tela": não gira com a carta.
        val t = Path().apply {
            moveTo(lado / 2f, lado * 0.012f)
            lineTo(lado / 2f - lado * 0.035f, lado * 0.065f)
            lineTo(lado / 2f + lado * 0.035f, lado * 0.065f)
            close()
        }
        drawPath(t, Cores.Porta, style = Fill)
    }
}

private fun DrawScope.desenharPorta(meio: Offset, dx: Float, dy: Float, espessura: Float) {
    // barra atravessando o corredor
    val px = -dy
    val py = dx
    val meia = espessura * 0.95f
    drawLine(Cores.Porta, Offset(meio.x - px * meia, meio.y - py * meia), Offset(meio.x + px * meia, meio.y + py * meia), strokeWidth = espessura * 0.35f, cap = StrokeCap.Round)
    // seta impressa: aponta para (dx, dy) no sistema da carta
    val comprimento = espessura * 0.55f
    val ponta = Offset(meio.x + dx * comprimento, meio.y + dy * comprimento)
    val cauda = Offset(meio.x - dx * comprimento, meio.y - dy * comprimento)
    val larguraLinha = espessura * 0.2f
    drawLine(Color.White, cauda, ponta, strokeWidth = larguraLinha, cap = StrokeCap.Round)
    val cabeca = comprimento * 0.7f
    drawLine(Color.White, ponta, Offset(ponta.x - dx * cabeca + px * cabeca, ponta.y - dy * cabeca + py * cabeca), strokeWidth = larguraLinha, cap = StrokeCap.Round)
    drawLine(Color.White, ponta, Offset(ponta.x - dx * cabeca - px * cabeca, ponta.y - dy * cabeca - py * cabeca), strokeWidth = larguraLinha, cap = StrokeCap.Round)
}

// Ícone de giro: arco com ponta de seta.
private fun DrawScope.desenharGiro(c: Offset, raio: Float, cor: Color) {
    val r = raio * 0.55f
    drawArc(
        color = cor, startAngle = -60f, sweepAngle = 270f, useCenter = false,
        topLeft = Offset(c.x - r, c.y - r), size = Size(2 * r, 2 * r),
        style = Stroke(width = raio * 0.28f, cap = StrokeCap.Round)
    )
    val fim = Math.toRadians(210.0)
    val ponto = Offset(c.x + r * cos(fim).toFloat(), c.y + r * sin(fim).toFloat())
    val tangente = Offset((-sin(fim)).toFloat(), cos(fim).toFloat())
    val radial = Offset(cos(fim).toFloat(), sin(fim).toFloat())
    val s = raio * 0.38f
    val seta = Path().apply {
        moveTo(ponto.x + tangente.x * s, ponto.y + tangente.y * s)
        lineTo(ponto.x + radial.x * s * 0.8f, ponto.y + radial.y * s * 0.8f)
        lineTo(ponto.x - radial.x * s * 0.8f, ponto.y - radial.y * s * 0.8f)
        close()
    }
    drawPath(seta, cor)
}

// Ícone de virar: duas setas opostas (⇄), indicando "outro lado".
private fun DrawScope.desenharVirar(c: Offset, raio: Float, cor: Color) {
    val s = raio * 0.55f
    val direita = Path().apply {
        moveTo(c.x + s, c.y - s * 0.45f); lineTo(c.x + s * 0.1f, c.y - s * 0.95f); lineTo(c.x + s * 0.1f, c.y + s * 0.05f); close()
    }
    val esquerda = Path().apply {
        moveTo(c.x - s, c.y + s * 0.45f); lineTo(c.x - s * 0.1f, c.y + s * 0.95f); lineTo(c.x - s * 0.1f, c.y - s * 0.05f); close()
    }
    drawPath(direita, cor)
    drawPath(esquerda, cor)
}
