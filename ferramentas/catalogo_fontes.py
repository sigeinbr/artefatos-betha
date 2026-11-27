"""Gera conhecimento/<sistema>/fontes-observadas.md a partir dos códigos em exemplos/<sistema>/.

Uso: python ferramentas/catalogo_fontes.py <sistema>
Lista, por tema Dados.<ativo>.<versao>.<tema>, os campos pedidos em busca(campos: ...) e em quais exemplos.
"""
from __future__ import annotations

import re
import sys
from collections import defaultdict
from pathlib import Path

TEMA = r"Dados\.(?!dinamico\.)[a-zA-Z0-9_]+\.v\d+\.[a-zA-Z0-9_]+"
STR = r"(?:\"([^\"]*)\"|'([^']*)')"


def achatar_campos(texto: str) -> list[str]:
    """'a(b, c(d)), e' -> ['a.b', 'a.c.d', 'e']"""
    saida: list[str] = []
    pilha: list[str] = []
    atual = ""

    def fechar():
        nonlocal atual
        if atual.strip():
            saida.append(".".join(pilha + [atual.strip()]))
        atual = ""

    for ch in texto:
        if ch == "(":
            pilha.append(atual.strip())
            atual = ""
        elif ch == ")":
            fechar()
            if pilha:
                pilha.pop()
        elif ch == ",":
            fechar()
        else:
            atual += ch
    fechar()
    return [c for c in saida if c and re.match(r"^[\w.]+$", c)]


def _argumentos(codigo: str, inicio: int) -> str:
    """Texto entre o '(' já consumido em `inicio-1` e o ')' que o fecha, respeitando aninhamento e strings."""
    nivel, i, aspas = 1, inicio, None
    while i < len(codigo):
        ch = codigo[i]
        if aspas:
            if ch == "\\":
                i += 1
            elif ch == aspas:
                aspas = None
        elif ch in "\"'":
            aspas = ch
        elif ch == "(":
            nivel += 1
        elif ch == ")":
            nivel -= 1
            if nivel == 0:
                return codigo[inicio:i]
        i += 1
    return codigo[inicio:]


def catalogar_codigo(codigo: str) -> dict[str, set[str]]:
    aliases = {m.group(1): m.group(2) for m in re.finditer(rf"\b(\w+)\s*=\s*({TEMA})\b", codigo)}
    strings = {m.group(1): (m.group(2) if m.group(2) is not None else m.group(3))
               for m in re.finditer(rf"\b(\w+)\s*=\s*{STR}", codigo)}
    resultado: dict[str, set[str]] = defaultdict(set)
    for m in re.finditer(rf"({TEMA}|\b\w+)\s*\.busca\s*\(", codigo):
        alvo, args = m.group(1), _argumentos(codigo, m.end())
        tema = alvo if alvo.startswith("Dados.") else aliases.get(alvo)
        if not tema:
            continue
        mc = re.search(rf"campos\s*:\s*(?:{STR}|(\w+))", args)
        if not mc:
            resultado[tema]
            continue
        texto = mc.group(1) if mc.group(1) is not None else mc.group(2)
        if texto is None:
            texto = strings.get(mc.group(3), "")
        resultado[tema].update(achatar_campos(texto))
    return dict(resultado)


def gerar_markdown(sistema: str, codigos: dict[str, str]) -> str:
    usos: dict[str, dict[str, set[str]]] = defaultdict(lambda: defaultdict(set))
    for exemplo, codigo in sorted(codigos.items()):
        for tema, campos in catalogar_codigo(codigo).items():
            usos[tema]["*"].add(exemplo)
            for c in campos:
                usos[tema][c].add(exemplo)
    linhas = [
        f"# Fontes observadas nos exemplos: {sistema}",
        "",
        "Gerado por `python ferramentas/catalogo_fontes.py " + sistema + "` a partir de `exemplos/" + sistema + "/`.",
        "Mostra os campos que os exemplos válidos pedem em `busca(campos: ...)`, ou seja, campos que **existem**.",
        "Para campos que nenhum exemplo usa, consulte **Explorar fontes de dados** no editor de scripts.",
        "",
    ]
    for tema in sorted(usos):
        exemplos = sorted(usos[tema].pop("*"))
        linhas += [f"## {tema}", "", f"Usado em {len(exemplos)} exemplo(s): {', '.join(exemplos[:8])}{' ...' if len(exemplos) > 8 else ''}", ""]
        if usos[tema]:
            linhas += ["| Campo | Visto em |", "|---|---|"]
            for campo in sorted(usos[tema]):
                vistos = sorted(usos[tema][campo])
                txt = ", ".join(vistos[:4]) + (f" (+{len(vistos) - 4})" if len(vistos) > 4 else "")
                linhas.append(f"| `{campo}` | {txt} |")
            linhas.append("")
    return "\n".join(linhas) + "\n"


def main(argv: list[str]) -> int:
    sistema = argv[1]
    raiz = Path(".")
    codigos = {}
    for g in sorted((raiz / "exemplos" / sistema).glob("*/*.groovy")):
        codigos[g.parent.name] = g.read_text(encoding="utf-8")
    destino = raiz / "conhecimento" / sistema / "fontes-observadas.md"
    destino.write_text(gerar_markdown(sistema, codigos), encoding="utf-8")
    print(destino.as_posix())
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
