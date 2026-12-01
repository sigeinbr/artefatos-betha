"""Procura no código BFC as operações que gravam dados ou têm efeito externo.

Uso: python ferramentas/classificar.py <arquivo.groovy>
Imprime cada ocorrência; sai com código 1 se houver alguma ("grava") e 0 se não houver ("só leitura").
Lista mantida junto com .claude/skills/escrever-fonte/operacoes-que-gravam.md.
"""
from __future__ import annotations

import re
import sys
from pathlib import Path

PADROES = (
    r"\.(cria|atualiza|exclui)\s*\(",
    r"(?i)\.(post|patch|delete)\s*\(",
    r"\.PUT\s*\(",  # `.put(` minúsculo é o put de mapa do Groovy, não HTTP
    r"^\s*(POST|PUT|PATCH|DELETE)\s*\(",  # cadeia quebrada depois do ponto: `Http.servico(u).` + `DELETE()`
    r"\.\w*[Ee]nvi[ao]\w*\s*\(",  # envio por componente: setEnvioLote, enviaLoteServiceLayer, cfgCarga.envio
    r"\.update\w*\s*\(",
    r"\.(aplicar|criar|insercao|remover|excluir|gravar\w*|incluir\w*|cadastrar\w*)\s*\(",  # componentes que gravam
    r"\.executar\s*\(",  # Scripts.x.executar e integrações injetadas (parametros.integracao.executar)
    r"\.(consolidar|finalizar)\s*\(",  # IntegracaoService da integração contábil antiga da Folha
    r"\.\w+\s*\(\s*conteudo\s*:",  # operação de tema com conteudo: mesmo sem `Dados.` à vista (Servico(tipo).importar(conteudo: x))
    r"\bVariavel\.\w*CHAVE\w*",  # chave de integração passada a componente
    r"\.setMsgError\s*\(",  # bth.contabil.utilitarios.notifica.execucao: POST em webhook do Google Chat
    r"\.chaveIntegracao\s*\(",
    r"\bSoap\.servico\s*\(",
    r"\bEmail\.novo\b",
    r"\bNotificacao\.nova\b",
    r"\bAssinador\.assinar\s*\(",
    r"\bScripts\.[\w.]+\.executar\s*\(",
    r"\bScripts\.[\w.]+\.variaveis\s*\(",
)


def _sem_comentarios_e_strings(codigo: str) -> str:
    """Troca o conteúdo de strings e comentários por espaços, preservando as quebras de linha."""
    saida: list[str] = []
    i, n = 0, len(codigo)
    while i < n:
        ch = codigo[i]
        if codigo.startswith("//", i):
            while i < n and codigo[i] != "\n":
                i += 1
            continue
        if codigo.startswith("/*", i):
            fim = codigo.find("*/", i + 2)
            fim = n if fim < 0 else fim + 2
            saida.append(re.sub(r"[^\n]", " ", codigo[i:fim]))
            i = fim
            continue
        for delim in ('"""', "'''", '"', "'"):
            if codigo.startswith(delim, i):
                j = i + len(delim)
                while j < n and not codigo.startswith(delim, j):
                    if codigo[j] == "\\":
                        j += 1
                    elif codigo[j] == "\n" and len(delim) == 1:
                        break  # string simples não atravessa linha
                    j += 1
                j = min(n, j + len(delim))
                saida.append(delim + re.sub(r"[^\n]", " ", codigo[i + len(delim):j - len(delim)]) + delim)
                i = j
                break
        else:
            saida.append(ch)
            i += 1
    return "".join(saida)


# o nome do ativo pode vir entre aspas (Dados.'folha-integracao'.v1) ou em colchetes (Dados['folha'].v2);
# aqui o conteúdo das strings já chegou trocado por espaços
TEMA = r"""Dados(?:\.(?!dinamico\b)\w+|\.'[^'\n]*'|\."[^"\n]*"|\[\s*['"][^'"\n]*['"]\s*\])\.v\d+\.\w+"""


def operacoes_que_gravam(codigo: str) -> list[str]:
    limpo = _sem_comentarios_e_strings(codigo)
    achados: list[str] = []
    # variáveis que apontam para um tema de dados (ex.: dep = Dados.patrimonio.v1.depreciacaoBens)
    aliases = set(re.findall(rf"\b(\w+)\s*=\s*{TEMA}\s*;?\s*$", limpo, flags=re.M))
    alvos = [TEMA] + [rf"\b{re.escape(a)}\b" for a in aliases]
    originais = codigo.splitlines()
    for n, linha in enumerate(limpo.splitlines(), start=1):
        # verbo HTTP passado como texto a um componente (verbo: "POST"): olha a linha original. A linha limpa
        # tem o mesmo tamanho até onde começa um comentário `//`, então o corte tira só o comentário.
        original = originais[n - 1] if n - 1 < len(originais) else ""
        for m in re.finditer(r"\bverbo\s*:\s*['\"](POST|PUT|PATCH|DELETE)['\"]", original[: len(linha)]):
            achados.append(f"linha {n}: {m.group(0)}")
        for p in PADROES:
            for m in re.finditer(p, linha):
                achados.append(f"linha {n}: {m.group(0)}")
        # qualquer operação de tema que não seja busca* (cria/atualiza/exclui já entram acima)
        for alvo in alvos:
            for m in re.finditer(rf"{alvo}(?:\.\w+)*?\.(\w+)\s*\(", linha):
                metodo = m.group(1)
                args = linha[m.end():]
                leitura = re.search(r"\b(campos|criterio)\s*:", args) and not re.search(r"\bconteudo\s*:", args)
                if not metodo.startswith("busca") and metodo not in ("cria", "atualiza", "exclui") and not leitura:
                    achados.append(f"linha {n}: operação de tema '{metodo}' ({m.group(0)})")
    return achados


def main(argv: list[str]) -> int:
    achados = operacoes_que_gravam(Path(argv[1]).read_text(encoding="utf-8"))
    for a in achados:
        print(a)
    print("grava" if achados else "so_leitura")
    return 1 if achados else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
