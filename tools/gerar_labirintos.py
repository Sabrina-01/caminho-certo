#!/usr/bin/env python3
"""Gera app/src/main/assets/labirintos.json a partir das definicoes abaixo e VALIDA tudo.

Este script e uma ferramenta de autoria (nao faz parte do app). Voce pode editar o JSON
diretamente; o script existe para desenhar labirintos com nomes curtos, conferir se tem
solucao e se cada labirinto traz no maximo uma mecanica nova (requisito R2).

Uso:  python3 tools/gerar_labirintos.py
"""
import json, os, sys
from collections import deque

CIMA, DIREITA, BAIXO, ESQUERDA = "CIMA", "DIREITA", "BAIXO", "ESQUERDA"
ORDEM = [CIMA, DIREITA, BAIXO, ESQUERDA]          # sentido horario
VET = {CIMA: (0, -1), DIREITA: (1, 0), BAIXO: (0, 1), ESQUERDA: (-1, 0)}

NIVEIS = {
    1: "Caminhos e portas",
    2: "Giros e o outro lado",
    3: "Combinações e planejamento",
}


def lab(id, nome, nivel, ordem, nova, dica, inicio, saida, nos, arestas, icones=None, sequencia=None):
    """nos: {nome: (x, y)} ou {nome: (x, y, 'B')}; arestas: ('a','b') ou ('a','b',SETA);
    icones: {no: 'GIRO'} ou {no: ('VIRAR', destino)}."""
    return dict(id=id, nome=nome, nivel=nivel, ordem=ordem, nova=nova, dica=dica, inicio=inicio,
                saida=saida, sequencia=sequencia, nos=nos, arestas=arestas, icones=icones or {})


LABIRINTOS = [
    # ---------------- Nivel 1: percurso e porta ----------------
    lab("n1-01", "Primeiro passo", 1, 1, "percurso",
        "Siga o caminho com os olhos. Nem todo ramo leva até a saída.",
        "a", "d",
        {"a": (0, 2), "b": (2, 2), "c": (2, 0), "d": (4, 0), "e": (4, 2)},
        [("a", "b"), ("b", "c"), ("c", "d"), ("b", "e")]),

    lab("n1-02", "Bifurcações", 1, 2, None,
        "Quando um ramo termina sem saída, volte e tente outro.",
        "a", "h",
        {"a": (0, 4), "b": (0, 2), "c": (2, 2), "d": (2, 0), "e": (2, 4), "f": (4, 4),
         "g": (4, 2), "h": (4, 0), "i": (3, 2), "j": (0, 0)},
        [("a", "b"), ("b", "c"), ("c", "d"), ("c", "e"), ("e", "f"), ("f", "g"),
         ("g", "h"), ("g", "i"), ("b", "j")]),

    lab("n1-03", "A porta", 1, 3, "porta",
        "Uma porta só abre quando a seta dela aponta para cima, na tela.",
        "a", "e",
        {"a": (0, 2), "b": (2, 2), "c": (4, 2), "d": (2, 0), "e": (4, 0)},
        [("a", "b"), ("b", "c", CIMA), ("b", "d", DIREITA), ("d", "e"), ("c", "e")]),

    lab("n1-04", "Duas portas", 1, 4, None,
        "Olhe a seta de cada porta, não a direção em que você anda.",
        "a", "h",
        {"a": (0, 4), "b": (2, 4), "c": (2, 2), "i": (2, 0), "d": (4, 4), "e": (4, 2),
         "f": (6, 4), "g": (6, 2), "h": (6, 0)},
        [("a", "b"), ("b", "c", ESQUERDA), ("c", "i"), ("b", "d", CIMA), ("d", "e", CIMA),
         ("e", "g", CIMA), ("g", "h"), ("d", "f", BAIXO), ("f", "g")]),

    # ---------------- Nivel 2: giro e virar ----------------
    lab("n2-01", "O giro", 2, 1, "giro",
        "O ícone de seta circular gira a carta. Depois do giro, as setas apontam para outros lados.",
        "a", "e",
        {"a": (0, 2), "b": (2, 2), "c": (2, 0), "d": (4, 2), "e": (6, 2)},
        [("a", "b"), ("b", "c"), ("b", "d", ESQUERDA), ("d", "e")],
        icones={"c": "GIRO"}),

    lab("n2-02", "Meia volta", 2, 2, None,
        "Cada giro é um quarto de volta. Esta porta precisa de meia volta.",
        "a", "e",
        {"a": (0, 2), "b": (2, 2), "c": (2, 0), "d": (4, 2), "e": (6, 2), "f": (2, 4)},
        [("a", "b"), ("b", "c"), ("b", "f"), ("b", "d", BAIXO), ("d", "e")],
        icones={"c": "GIRO"}),

    lab("n2-03", "Do outro lado", 2, 3, "virar",
        "O ícone de duas setas opostas vira a carta: o caminho continua do outro lado.",
        "a", "f2",
        {"a": (0, 2), "b": (2, 2), "c": (2, 0), "d": (4, 2),
         "c2": (2, 0, "B"), "e2": (4, 0, "B"), "f2": (4, 2, "B")},
        [("a", "b"), ("b", "c"), ("b", "d"), ("c2", "e2"), ("e2", "f2")],
        icones={"c": ("VIRAR", "c2")}),

    lab("n2-04", "Ida e volta", 2, 4, None,
        "Há lugares que só existem de um lado. Vá ao outro lado e volte por um ponto diferente.",
        "a", "h",
        {"a": (0, 0), "b": (2, 0), "g": (4, 2), "h": (4, 4),
         "b2": (2, 0, "B"), "c2": (2, 2, "B"), "g2": (4, 2, "B")},
        [("a", "b"), ("g", "h"), ("b2", "c2"), ("c2", "g2")],
        icones={"b": ("VIRAR", "b2"), "g2": ("VIRAR", "g")}),

    # ---------------- Nivel 3: combinacoes e sequencia ----------------
    lab("n3-01", "Girar e virar", 3, 1, None,
        "O giro que você fez continua valendo quando você volta para o outro lado.",
        "a", "c",
        {"a": (0, 2), "b": (2, 2), "c": (2, 0), "b2": (2, 2, "B"), "d2": (4, 2, "B")},
        [("a", "b"), ("b", "c", ESQUERDA), ("b2", "d2")],
        icones={"b": ("VIRAR", "b2"), "b2": ("VIRAR", "b"), "d2": "GIRO"}),

    lab("n3-02", "A ordem importa", 3, 2, None,
        "A primeira porta pede um giro e a segunda pede dois. Não gire antes da hora.",
        "a", "i",
        {"a": (0, 6), "b": (2, 6), "c": (2, 4), "d": (0, 4), "e": (4, 4), "f": (4, 6),
         "g": (4, 2), "h": (2, 2), "i": (2, 0)},
        [("a", "b"), ("b", "c"), ("c", "d"), ("c", "e", ESQUERDA), ("e", "f"), ("e", "g"),
         ("g", "h", BAIXO), ("h", "i")],
        icones={"d": "GIRO", "f": "GIRO"}),

    lab("n3-03", "Saída trancada", 3, 3, "sequencia",
        "A saída só vale com a sequência de rotações certa. Leia o aviso para saber qual.",
        "a", "d",
        {"a": (0, 2), "b": (2, 2), "c": (4, 2), "d": (4, 0), "e": (6, 2)},
        [("a", "b"), ("b", "c"), ("c", "d"), ("c", "e")],
        icones={"b": "GIRO"}, sequencia=[90, 180]),

    lab("n3-04", "Desafio final", 3, 4, None,
        "Planeje do fim para o começo: a saída pede três giros seguidos. Descubra onde cada giro cabe.",
        "a", "x2",
        {"a": (0, 6), "b": (2, 6), "c": (2, 4), "m": (0, 4), "d": (4, 4), "e": (4, 6), "h": (4, 2),
         "b2": (2, 6, "B"), "f2": (4, 6, "B"), "k2": (0, 6, "B"),
         "h2": (4, 2, "B"), "i2": (2, 2, "B"), "x2": (2, 0, "B")},
        [("a", "b"), ("b", "c", ESQUERDA), ("c", "m"), ("c", "d"), ("d", "e"), ("d", "h", BAIXO),
         ("b2", "f2"), ("b2", "k2"), ("h2", "i2"), ("i2", "x2")],
        icones={"b": ("VIRAR", "b2"), "b2": ("VIRAR", "b"), "h": ("VIRAR", "h2"),
                "d": "GIRO", "f2": "GIRO", "k2": "GIRO", "i2": "GIRO"},
        sequencia=[90, 180, 270]),
]


# ------------------------------------------------------------------ conversao para JSON
def para_json(l):
    nos = []
    for nome, c in l["nos"].items():
        n = {"id": nome, "x": c[0], "y": c[1]}
        if len(c) > 2:
            n["face"] = c[2]
        nos.append(n)
    arestas = []
    for a in l["arestas"]:
        e = {"de": a[0], "para": a[1]}
        if len(a) > 2:
            e["seta"] = a[2]
        arestas.append(e)
    icones = []
    for no, ic in l["icones"].items():
        if isinstance(ic, tuple):
            icones.append({"no": no, "tipo": ic[0], "destino": ic[1]})
        else:
            icones.append({"no": no, "tipo": ic})
    saida = {"no": l["saida"]}
    if l["sequencia"]:
        saida["sequencia"] = l["sequencia"]
    mecanicas = usadas(l)
    out = {"id": l["id"], "nome": l["nome"], "nivel": l["nivel"], "nivelNome": NIVEIS[l["nivel"]],
           "ordem": l["ordem"]}
    if l["nova"]:
        out["novaMecanica"] = l["nova"]
    out.update({"mecanicas": sorted(mecanicas), "dica": l["dica"], "inicio": l["inicio"],
                "saida": saida, "nos": nos, "arestas": arestas, "icones": icones})
    return out


def usadas(l):
    m = {"percurso"}
    if any(len(a) > 2 for a in l["arestas"]):
        m.add("porta")
    for ic in l["icones"].values():
        m.add("giro" if ic == "GIRO" else "virar")
    if l["sequencia"]:
        m.add("sequencia")
    return m


# ------------------------------------------------------------------ simulacao (espelha a regra do app)
def direcao_aresta(l, a, b):
    (x1, y1), (x2, y2) = l["nos"][a][:2], l["nos"][b][:2]
    dx = (x2 > x1) - (x2 < x1)
    dy = (y2 > y1) - (y2 < y1)
    for d, v in VET.items():
        if v == (dx, dy):
            return d


def vizinhos(l):
    viz = {n: {} for n in l["nos"]}
    for a in l["arestas"]:
        seta = a[2] if len(a) > 2 else None
        viz[a[0]][direcao_aresta(l, a[0], a[1])] = (a[1], seta)
        viz[a[1]][direcao_aresta(l, a[1], a[0])] = (a[0], seta)
    return viz


def resolver(l):
    viz = vizinhos(l)
    k = len(l["sequencia"]) if l["sequencia"] else 0
    ini = (l["inicio"], 0, (0,))
    fila = deque([(ini, [])])
    visto = {(ini[0], ini[1], ini[2][-k:] if k else ())}
    while fila:
        (no, giros, rot), caminho = fila.popleft()
        for dtela in range(4):
            dcard = ORDEM[(dtela - giros) % 4]
            if dcard not in viz[no]:
                continue
            dest, seta = viz[no][dcard]
            if seta is not None and (ORDEM.index(seta) + giros) % 4 != 0:
                continue
            g, r = giros, rot
            ic = l["icones"].get(dest)
            if ic == "GIRO":
                g += 1
                r = rot + (g % 4 * 90,)
            elif ic is not None:
                dest = ic[1]
            passo = caminho + [(ORDEM[dtela], dest)]
            if dest == l["saida"] and (not l["sequencia"] or list(r[-k:]) == l["sequencia"]):
                return passo
            chave = (dest, g % 4, r[-k:] if k else ())
            if chave not in visto:
                visto.add(chave)
                fila.append(((dest, g % 4, r), passo))
    return None


# ------------------------------------------------------------------ validacao
def validar():
    erros = []
    ja_usadas = set()
    ordem_esperada = ["percurso", "porta", "giro", "virar", "sequencia"]
    for l in LABIRINTOS:
        id_ = l["id"]
        for a in l["arestas"]:
            for n in a[:2]:
                if n not in l["nos"]:
                    erros.append(f"{id_}: aresta usa no inexistente {n}")
            x1, y1 = l["nos"][a[0]][:2]; x2, y2 = l["nos"][a[1]][:2]
            if (x1 != x2) == (y1 != y2):
                erros.append(f"{id_}: aresta {a[0]}-{a[1]} nao e horizontal/vertical")
            if l["nos"][a[0]][2:] != l["nos"][a[1]][2:]:
                erros.append(f"{id_}: aresta {a[0]}-{a[1]} liga faces diferentes")
        viz_dir = {}
        for a in l["arestas"]:
            for p, q in ((a[0], a[1]), (a[1], a[0])):
                k = (p, direcao_aresta(l, p, q))
                if k in viz_dir:
                    erros.append(f"{id_}: no {p} tem duas passagens na direcao {k[1]}")
                viz_dir[k] = q
        # no em cima de uma aresta / cruzamento
        for a in l["arestas"]:
            x1, y1 = l["nos"][a[0]][:2]; x2, y2 = l["nos"][a[1]][:2]
            face = l["nos"][a[0]][2:]
            for n, c in l["nos"].items():
                if n in a[:2] or c[2:] != face:
                    continue
                if min(x1, x2) <= c[0] <= max(x1, x2) and min(y1, y2) <= c[1] <= max(y1, y2):
                    erros.append(f"{id_}: no {n} esta em cima da aresta {a[0]}-{a[1]}")
        for i, a in enumerate(l["arestas"]):
            for b in l["arestas"][i + 1:]:
                if set(a[:2]) & set(b[:2]) or l["nos"][a[0]][2:] != l["nos"][b[0]][2:]:
                    continue
                ax = sorted([l["nos"][a[0]][0], l["nos"][a[1]][0]]); ay = sorted([l["nos"][a[0]][1], l["nos"][a[1]][1]])
                bx = sorted([l["nos"][b[0]][0], l["nos"][b[1]][0]]); by = sorted([l["nos"][b[0]][1], l["nos"][b[1]][1]])
                if ax[0] <= bx[1] and bx[0] <= ax[1] and ay[0] <= by[1] and by[0] <= ay[1]:
                    erros.append(f"{id_}: arestas {a[:2]} e {b[:2]} se cruzam")
        for no, ic in l["icones"].items():
            if isinstance(ic, tuple):
                d = ic[1]
                if d not in l["nos"] or l["nos"][d][:2] != l["nos"][no][:2] or l["nos"][d][2:] == l["nos"][no][2:]:
                    erros.append(f"{id_}: VIRAR em {no} precisa de destino na outra face, na mesma posicao")
        if l["saida"] in l["icones"]:
            erros.append(f"{id_}: a saida nao pode ter icone")
        # R2: no maximo uma mecanica nova, e ela precisa estar declarada
        novas = usadas(l) - ja_usadas
        if len(novas) > 1:
            erros.append(f"{id_}: mais de uma mecanica nova: {sorted(novas)}")
        if l["nova"] and novas != {l["nova"]}:
            erros.append(f"{id_}: declara nova={l['nova']} mas as novas sao {sorted(novas)}")
        if not l["nova"] and novas:
            erros.append(f"{id_}: tem mecanica nova {sorted(novas)} e nao declara")
        ja_usadas |= usadas(l)
        sol = resolver(l)
        if sol is None:
            erros.append(f"{id_}: SEM SOLUCAO")
        else:
            print(f"{id_} {l['nome']:<18} nova={str(l['nova']):<10} solucao em {len(sol):>2} passos (tela): "
                  + " ".join(d[0] for d, _ in sol))
    if len(LABIRINTOS) < 12:
        erros.append("menos de 12 labirintos (R1)")
    if {l["nivel"] for l in LABIRINTOS} != {1, 2, 3}:
        erros.append("precisa de 3 niveis (R1)")
    if not set(ordem_esperada) <= ja_usadas:
        erros.append("faltam mecanicas (R2: minimo de quatro)")
    return erros


if __name__ == "__main__":
    erros = validar()
    if erros:
        print("\nERROS:")
        for e in erros:
            print(" -", e)
        sys.exit(1)
    saida = {"formato": 1, "labirintos": [para_json(l) for l in LABIRINTOS]}
    caminho = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "assets", "labirintos.json")
    with open(caminho, "w", encoding="utf-8") as f:
        json.dump(saida, f, ensure_ascii=False, indent=2)
        f.write("\n")
    print(f"\nOK: {len(LABIRINTOS)} labirintos validados e gravados em app/src/main/assets/labirintos.json")
