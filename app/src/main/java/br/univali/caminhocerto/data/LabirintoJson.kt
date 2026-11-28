package br.univali.caminhocerto.data

import br.univali.caminhocerto.domain.Direcao
import br.univali.caminhocerto.domain.Icone
import br.univali.caminhocerto.domain.Labirinto
import br.univali.caminhocerto.domain.No
import br.univali.caminhocerto.domain.Passagem
import br.univali.caminhocerto.domain.Saida
import br.univali.caminhocerto.domain.TipoIcone
import br.univali.caminhocerto.domain.validar
import org.json.JSONArray
import org.json.JSONObject

// Lê o formato descrito no README (assets/labirintos.json) e devolve objetos do domínio.
// Se o arquivo tiver algum problema, o erro diz qual labirinto e o que está errado.
object LabirintoJson {

    fun ler(texto: String): List<Labirinto> {
        val raiz = JSONObject(texto)
        val lista = raiz.getJSONArray("labirintos")
        val labirintos = (0 until lista.length()).map { paraLabirinto(lista.getJSONObject(it)) }
        val problemas = labirintos.flatMap { validar(it) }
        require(problemas.isEmpty()) { "Labirintos inválidos:\n" + problemas.joinToString("\n") }
        return labirintos
    }

    private fun paraLabirinto(o: JSONObject): Labirinto {
        val saidaJson = o.getJSONObject("saida")
        val saida = Saida(
            no = saidaJson.getString("no"),
            sequencia = inteiros(saidaJson.optJSONArray("sequencia"))
        )
        val nos = objetos(o.getJSONArray("nos")).map {
            No(id = it.getString("id"), x = it.getInt("x"), y = it.getInt("y"), face = it.optString("face", "A"))
        }
        val passagens = objetos(o.getJSONArray("arestas")).map {
            Passagem(
                de = it.getString("de"),
                para = it.getString("para"),
                seta = if (it.has("seta")) Direcao.valueOf(it.getString("seta")) else null
            )
        }
        val icones = objetos(o.optJSONArray("icones")).map {
            Icone(
                no = it.getString("no"),
                tipo = TipoIcone.valueOf(it.getString("tipo")),
                destino = if (it.has("destino")) it.getString("destino") else null
            )
        }
        val mecanicas = (0 until o.getJSONArray("mecanicas").length()).map { o.getJSONArray("mecanicas").getString(it) }
        return Labirinto(
            id = o.getString("id"),
            nome = o.getString("nome"),
            nivel = o.getInt("nivel"),
            nivelNome = o.optString("nivelNome", "Nível ${o.getInt("nivel")}"),
            ordem = o.getInt("ordem"),
            novaMecanica = if (o.has("novaMecanica")) o.getString("novaMecanica") else null,
            mecanicas = mecanicas,
            dica = o.optString("dica", ""),
            inicio = o.getString("inicio"),
            saida = saida,
            nos = nos,
            passagens = passagens,
            icones = icones
        )
    }

    private fun objetos(array: JSONArray?): List<JSONObject> =
        if (array == null) emptyList() else (0 until array.length()).map { array.getJSONObject(it) }

    private fun inteiros(array: JSONArray?): List<Int> =
        if (array == null) emptyList() else (0 until array.length()).map { array.getInt(it) }
}
