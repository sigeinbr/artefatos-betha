"""Gera fichas de exemplos e mantém o controle de extração (exemplos/_controle/<sistema>.yml).

Uso pela skill extrair-base:
  python ferramentas/ficha.py gravar <meta.json> <arquivo_codigo>
  python ferramentas/ficha.py ignorar <sistema> <identificador_publico> "<motivo>"
  python ferramentas/ficha.py visto <sistema> <identificador_publico>   # imprime sim/nao
  python ferramentas/ficha.py redigir   # mascara tokens/user-access literais em exemplos/ e conhecimento/

meta.json: {tipo (relatorio|script|componente), nome, sistema, identificador_publico, flexibilizado_por, origem_url,
            extraido_em, descricao?, natureza?, versao?, fonte_nome?, importado_como? (componente)}
"""
from __future__ import annotations

import json
import re
import sys
import unicodedata
from pathlib import Path

import yaml

sys.path.insert(0, str(Path(__file__).resolve().parent))
from validar_repo import SEGREDOS, eh_valido, ler_frontmatter  # noqa: E402


def redigir_segredos(codigo: str) -> str:
    """Troca tokens Bearer e valores de user-access literais por <REDIGIDO>."""
    for padrao, troca in SEGREDOS:
        codigo = padrao.sub(troca, codigo)
    return codigo


SLUG_MAX = 100


def slug(nome: str) -> str:
    s = unicodedata.normalize("NFKD", nome).encode("ascii", "ignore").decode().lower()
    s = re.sub(r"[^a-z0-9]+", "-", s).strip("-")
    if len(s) > SLUG_MAX:
        # nomes muito longos estouram o limite de caminho do Windows; corta entre palavras
        corte = s[: SLUG_MAX + 1]
        s = corte.rsplit("-", 1)[0] if "-" in corte else s[:SLUG_MAX]
    return s


def fontes_dados(codigo: str) -> list[str]:
    achados = re.findall(r"\bDados\.([a-zA-Z0-9_]+)\.(v\d+)\.([a-zA-Z0-9_]+)", codigo)
    return sorted({f"Dados.{s}.{v}.{r}" for s, v, r in achados if s != "dinamico"})


def parametros(codigo: str) -> list[str]:
    vistos: list[str] = []
    for p in re.findall(r"\bparametros\.([a-zA-Z_][a-zA-Z0-9_]*)", codigo):
        if p not in vistos:
            vistos.append(p)
    return vistos


def montar_ficha(meta: dict, codigo: str) -> str:
    fm = {
        "tipo": meta["tipo"],
        "nome": meta["nome"],
        "sistema": meta["sistema"],
        "identificador_publico": meta["identificador_publico"],
        "flexibilizado_por": meta["flexibilizado_por"],
        "fontes_dados": fontes_dados(codigo),
        "parametros": parametros(codigo),
        "origem_url": meta["origem_url"],
        "extraido_em": meta["extraido_em"],
    }
    for extra in ("importado_como", "natureza", "versao", "fonte_nome"):
        if meta.get(extra):
            fm[extra] = meta[extra]
    corpo = [f"# {meta['nome']}", ""]
    if meta.get("descricao"):
        corpo += [meta["descricao"], ""]
    corpo += [
        "## Para que serve",
        "",
        "_(a preencher por quem revisar: o que o artefato entrega e quando usar como modelo)_",
        "",
    ]
    return "---\n" + yaml.safe_dump(fm, allow_unicode=True, sort_keys=False) + "---\n\n" + "\n".join(corpo)


def _controle_path(raiz: Path, sistema: str) -> Path:
    return Path(raiz) / "exemplos" / "_controle" / f"{sistema}.yml"


def _ler_controle(raiz: Path, sistema: str) -> dict:
    p = _controle_path(raiz, sistema)
    dados = yaml.safe_load(p.read_text(encoding="utf-8")) if p.exists() else None
    dados = dados or {}
    return {
        "extraidos": dados.get("extraidos") or {},
        "ignorados": dados.get("ignorados") or {},
        "ultima_execucao": dados.get("ultima_execucao"),
    }


def _gravar_controle(raiz: Path, sistema: str, controle: dict) -> None:
    p = _controle_path(raiz, sistema)
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(yaml.safe_dump(controle, allow_unicode=True, sort_keys=True), encoding="utf-8")


def ja_visto(raiz: Path, sistema: str, ident: str) -> bool:
    c = _ler_controle(raiz, sistema)
    return ident in c["extraidos"] or ident in c["ignorados"]


def registrar_ignorado(raiz: Path, sistema: str, ident: str, motivo: str) -> None:
    c = _ler_controle(raiz, sistema)
    c["extraidos"].pop(ident, None)
    c["ignorados"][ident] = motivo
    _gravar_controle(raiz, sistema, c)


def _slug_livre(raiz: Path, meta: dict) -> str:
    """Slug do nome; se a pasta já pertence a outro artefato, acrescenta -<tipo> e depois -2, -3..."""
    base = raiz / "exemplos" / meta["sistema"]
    if meta["tipo"] == "componente":
        # componente é achado pelo nome usado no importar(...), não pelo título
        base_slug = slug(meta.get("importado_como") or meta["nome"])
        base_slug = base_slug if base_slug.startswith("componente-") else "componente-" + base_slug
        candidatos = [base_slug] + [f"{base_slug}-{n}" for n in range(2, 50)]
    else:
        candidatos = [slug(meta["nome"]), f"{slug(meta['nome'])}-{meta['tipo']}"]
        candidatos += [f"{candidatos[1]}-{n}" for n in range(2, 50)]
    for c in candidatos:
        ficha = base / c / "ficha.md"
        if not ficha.exists():
            return c
        dados = ler_frontmatter(ficha) or {}
        if dados.get("identificador_publico") == meta["identificador_publico"] and dados.get("tipo") == meta["tipo"]:
            return c
    raise ValueError(f"sem pasta livre para {meta['nome']!r}")


def gravar_extracao(raiz: Path, meta: dict, codigo: str) -> Path:
    if not eh_valido(meta["nome"], meta.get("flexibilizado_por")):
        raise ValueError(f"artefato não é válido: {meta['nome']!r} / {meta.get('flexibilizado_por')!r}")
    raiz = Path(raiz)
    codigo = redigir_segredos(codigo)
    s = _slug_livre(raiz, meta)
    pasta = raiz / "exemplos" / meta["sistema"] / s
    pasta.mkdir(parents=True, exist_ok=True)
    (pasta / "ficha.md").write_text(montar_ficha(meta, codigo), encoding="utf-8")
    arquivo = {"script": "script.groovy", "componente": "componente.groovy"}.get(meta["tipo"], "fonte.groovy")
    (pasta / arquivo).write_text(codigo, encoding="utf-8")
    c = _ler_controle(raiz, meta["sistema"])
    c["ignorados"].pop(meta["identificador_publico"], None)
    c["extraidos"][meta["identificador_publico"]] = s
    c["ultima_execucao"] = meta["extraido_em"]
    _gravar_controle(raiz, meta["sistema"], c)
    return pasta


def main(argv: list[str]) -> int:
    raiz = Path(".")
    cmd = argv[1] if len(argv) > 1 else ""
    if cmd == "gravar":
        meta = json.loads(Path(argv[2]).read_text(encoding="utf-8"))
        codigo = Path(argv[3]).read_text(encoding="utf-8")
        print(gravar_extracao(raiz, meta, codigo).as_posix())
        return 0
    if cmd == "ignorar":
        registrar_ignorado(raiz, argv[2], argv[3], argv[4])
        return 0
    if cmd == "redigir":
        for p in sorted(list(raiz.glob("exemplos/**/*.groovy")) + list(raiz.glob("conhecimento/**/*.md"))):
            texto = p.read_text(encoding="utf-8")
            novo = redigir_segredos(texto)
            if novo != texto:
                p.write_text(novo, encoding="utf-8")
                print(f"redigido: {p.as_posix()}")
        return 0
    if cmd == "visto":
        print("sim" if ja_visto(raiz, argv[2], argv[3]) else "nao")
        return 0
    print(__doc__)
    return 2


if __name__ == "__main__":
    sys.exit(main(sys.argv))
