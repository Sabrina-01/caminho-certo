package br.univali.caminhocerto.domain

// Confere se um labirinto escrito no JSON faz sentido. Devolve uma lista de problemas
// (vazia = tudo certo). Assim, quem acrescentar um labirinto sabe o que errou.
fun validar(l: Labirinto): List<String> {
    val erros = mutableListOf<String>()
    val ids = l.nos.map { it.id }
    if (ids.size != ids.toSet().size) erros += "${l.id}: há nós com o mesmo id."
    if (l.inicio !in ids) erros += "${l.id}: o início '${l.inicio}' não existe."
    if (l.saida.no !in ids) erros += "${l.id}: a saída '${l.saida.no}' não existe."
    if (l.iconeEm(l.saida.no) != null) erros += "${l.id}: a saída não pode ter ícone."

    val direcoesUsadas = mutableSetOf<Pair<String, Direcao>>()
    for (p in l.passagens) {
        val a = l.nos.firstOrNull { it.id == p.de }
        val b = l.nos.firstOrNull { it.id == p.para }
        if (a == null || b == null) { erros += "${l.id}: passagem ${p.de}-${p.para} usa nó inexistente."; continue }
        val d = direcaoEntre(a, b)
        if (d == null) { erros += "${l.id}: passagem ${p.de}-${p.para} não é reta (horizontal ou vertical)."; continue }
        if (a.face != b.face) erros += "${l.id}: passagem ${p.de}-${p.para} liga faces diferentes."
        if (!direcoesUsadas.add(a.id to d)) erros += "${l.id}: o nó ${a.id} tem duas passagens ${d.rotulo}."
        if (!direcoesUsadas.add(b.id to d.oposta())) erros += "${l.id}: o nó ${b.id} tem duas passagens ${d.oposta().rotulo}."
    }

    for (i in l.icones) {
        val no = l.nos.firstOrNull { it.id == i.no }
        if (no == null) { erros += "${l.id}: ícone em nó inexistente ${i.no}."; continue }
        if (i.tipo == TipoIcone.VIRAR) {
            val destino = l.nos.firstOrNull { it.id == i.destino }
            if (destino == null || destino.x != no.x || destino.y != no.y || destino.face == no.face) {
                erros += "${l.id}: VIRAR em ${i.no} precisa de um destino na outra face, na mesma posição."
            }
        }
    }
    if (l.icones.map { it.no }.let { it.size != it.toSet().size }) erros += "${l.id}: um nó tem mais de um ícone."
    return erros
}
