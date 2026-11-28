package br.univali.caminhocerto.domain

// As quatro direções, em ordem de sentido horário: CIMA, DIREITA, BAIXO, ESQUERDA.
// Girar uma direção em "quartos de volta" é só somar na ordem (com volta ao início).
enum class Direcao(val dx: Int, val dy: Int, val rotulo: String, val lado: String) {
    CIMA(0, -1, "para cima", "de cima"),
    DIREITA(1, 0, "para a direita", "da direita"),
    BAIXO(0, 1, "para baixo", "de baixo"),
    ESQUERDA(-1, 0, "para a esquerda", "da esquerda");

    // quartos > 0 gira no sentido horário; quartos < 0, no anti-horário
    fun girar(quartos: Int): Direcao = entries[(ordinal + quartos).mod(4)]

    fun oposta(): Direcao = girar(2)
}
