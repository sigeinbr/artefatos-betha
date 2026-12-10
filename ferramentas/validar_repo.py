"""Valida a estrutura e o conteúdo da base de conhecimento do agente.

Uso: python ferramentas/validar_repo.py [raiz]
Sai com código 1 e lista os erros se algo estiver fora do padrão.
"""
from __future__ import annotations

import re
import sys
import unicodedata
from pathlib import Path

import yaml

SISTEMAS: tuple[str, ...] = (
    "contabil", "compras", "patrimonio", "folha",
    "tributos", "procuradoria", "educacao", "saude", "almoxarifado", "contratos", "tesouraria", "rh",
    "nota-eletronica",
)

PROIBIDAS_GERAL = {".pdf", ".xls", ".xlsx", ".csv"}
PROIBIDAS_DADOS = PROIBIDAS_GERAL | {".json"}

CAMPOS_FICHA = (
    "tipo", "nome", "sistema", "identificador_publico", "flexibilizado_por",
    "fontes_dados", "parametros", "origem_url", "extraido_em",
)
CAMPOS_LICAO = ("data", "sistema", "status", "origem", "tags")
CAMPOS_REFERENCIA = ("origem", "baixado_em")
CAMPOS_PEDIDO = ("cliente", "entidade", "sistema", "tipo", "recebido_em")

REDIGIDO = "<REDIGIDO>"
# (padrão, substituição) — usados para achar e para mascarar credenciais literais em código
SEGREDOS = (
    (re.compile(r"(?i)(bearer\s+)(?!<REDIGIDO>)[A-Za-z0-9._\-]{16,}"), r"\1" + REDIGIDO),
    (re.compile(r"(?i)(user-access['\"]\s*,\s*['\"])(?!<REDIGIDO>)[^'\"]+(['\"])"), r"\1" + REDIGIDO + r"\2"),
    (re.compile(r"(?i)(\b\w*user_?access\w*\s*=\s*['\"])(?!<REDIGIDO>)[^'\"]{6,}(['\"])"), r"\1" + REDIGIDO + r"\2"),
    # token/user-access literal em variável, inclusive comentada (//tokenAux = "uuid"); exige dígito para poupar textos
    (re.compile(r"(?i)(\b\w*(?:token|user_?access)\w*\s*=\s*['\"])(?!<REDIGIDO>)(?=[^'\"]*\d)[A-Za-z0-9+/=_.-]{16,}(['\"])"),
     r"\1" + REDIGIDO + r"\2"),
    # valor guardado em comentário na linha de um parâmetro de token/user-access: p_token = parametros...; //'uuid'
    (re.compile(r"(?i)(\b\w*(?:token|user_?access)\w*\b[^\n]*//\s*['\"])(?!<REDIGIDO>)[A-Za-z0-9+/=_.-]{16,}(['\"])"),
     r"\1" + REDIGIDO + r"\2"),
    # senha e usuário (CPF) anotados em comentário: // Senha: abc123 / // Usuário: 00000000000
    (re.compile(r"(?i)(//[^\n]*\b(?:senha|password)\s*[:=]\s*)(?!<REDIGIDO>)[^\s'\"]{4,}"), r"\1" + REDIGIDO),
    (re.compile(r"(?i)(\b\w*(?:senha|password)\w*\s*=\s*['\"])(?!<REDIGIDO>)[^'\"\s]{4,}(['\"])"), r"\1" + REDIGIDO + r"\2"),
    (re.compile(r"(?i)(\busu[aá]rio\s*:\s*)\d{11}\b"), r"\1" + REDIGIDO),
    # chave de autorização literal em variável (pAuthorization = "uuid"), inclusive comentada
    (re.compile(r"(?i)(\b\w*authorization\w*\s*=\s*['\"])(?!<REDIGIDO>)[A-Za-z0-9+/=_.-]{16,}(['\"])"), r"\1" + REDIGIDO + r"\2"),
    # token concatenado ao Bearer: 'Bearer ' + 'uuid'
    (re.compile(r"(?i)(bearer\s*['\"]\s*\+\s*['\"])(?!<REDIGIDO>)[A-Za-z0-9+/=_.-]{16,}(['\"])"), r"\1" + REDIGIDO + r"\2"),
    # chave de integração literal passada ao Http: .chaveIntegracao('uuid') (Service Layer do Tributos)
    (re.compile(r"(?i)(chaveIntegracao\s*\(\s*['\"])(?!<REDIGIDO>)[A-Za-z0-9+/=_.-]{16,}(['\"])"), r"\1" + REDIGIDO + r"\2"),
    # chave de API do Google e key/token na URL (webhooks)
    (re.compile(r"AIza[0-9A-Za-z_\-]{30,}"), REDIGIDO),
    (re.compile(r"([?&](?:key|token)=)(?!<REDIGIDO>)[A-Za-z0-9_\-%.]{16,}"), r"\1" + REDIGIDO),
)
EXT_TEXTO = {".md", ".groovy", ".jrxml", ".yml", ".yaml", ".txt"}


def achar_segredos(texto: str) -> list[str]:
    return [m.group(0) for padrao, _ in SEGREDOS for m in padrao.finditer(texto)]


NOME_LICAO = re.compile(r"^\d{4}-\d{2}-\d{2}-[a-z0-9-]+\.md$")
IGNORAR = {".git", ".superpowers", ".venv", "__pycache__", ".pytest_cache", "node_modules"}


def eh_valido(nome: str, flexibilizado_por: str | None) -> bool:
    """Artefato válido = flexibilizado por Betha ou Custom e sem 'teste' no nome."""
    if not flexibilizado_por:
        return False
    flex = flexibilizado_por.upper()
    if "BETHA SISTEMAS" not in flex and "CUSTOM" not in flex:
        return False
    nome_norm = unicodedata.normalize("NFKD", nome).encode("ascii", "ignore").decode().lower()
    proibidos = ("teste", "[agente]", "apenas para os tecnicos")
    return not any(p in nome_norm for p in proibidos)


def ler_frontmatter(caminho: Path) -> dict | None:
    texto = caminho.read_text(encoding="utf-8")
    if not texto.startswith("---"):
        return None
    partes = texto.split("---", 2)
    if len(partes) < 3:
        return None
    dados = yaml.safe_load(partes[1])
    return dados if isinstance(dados, dict) else None


def _faltando(dados: dict | None, campos: tuple[str, ...]) -> list[str]:
    if dados is None:
        return list(campos)
    return [c for c in campos if dados.get(c) in (None, "")]


def _arquivos(raiz: Path):
    for p in raiz.rglob("*"):
        if p.is_file() and not (set(p.relative_to(raiz).parts) & IGNORAR):
            yield p


def _checar_extensoes(raiz: Path, erros: list[str]) -> None:
    for p in _arquivos(raiz):
        rel = p.relative_to(raiz)
        if rel.parts[:2] == ("tests", "fixtures"):
            continue
        proibidas = PROIBIDAS_DADOS if rel.parts[0] in ("exemplos", "demandas") else PROIBIDAS_GERAL
        if p.suffix.lower() in proibidas:
            erros.append(f"{rel.as_posix()}: arquivo de dados/saída não pode ser commitado")
        elif p.suffix.lower() in EXT_TEXTO and rel.parts[0] not in ("tests", "referencia"):
            if achar_segredos(p.read_text(encoding="utf-8", errors="ignore")):
                erros.append(f"{rel.as_posix()}: contém segredo literal (token/user-access); rode ficha.py redigir")


def _checar_conhecimento(raiz: Path, erros: list[str]) -> None:
    base = raiz / "conhecimento"
    if not base.is_dir():
        return
    for pasta in base.iterdir():
        if pasta.is_dir() and pasta.name not in SISTEMAS + ("_geral",):
            erros.append(f"conhecimento/{pasta.name}: sistema desconhecido (use {', '.join(SISTEMAS)} ou _geral)")
    for licao in base.glob("*/licoes/*.md"):
        rel = licao.relative_to(raiz).as_posix()
        if not NOME_LICAO.match(licao.name):
            erros.append(f"{rel}: nome de lição deve ser AAAA-MM-DD-<slug>.md")
        dados = ler_frontmatter(licao)
        for c in _faltando(dados, CAMPOS_LICAO):
            erros.append(f"{rel}: frontmatter sem '{c}'")
        if dados and dados.get("status") not in (None, "validada", "nao_validada"):
            erros.append(f"{rel}: status deve ser 'validada' ou 'nao_validada'")


def _ler_controle(raiz: Path, sistema: str, erros: list[str]) -> dict:
    arq = raiz / "exemplos" / "_controle" / f"{sistema}.yml"
    if not arq.exists():
        return {"extraidos": {}, "ignorados": {}}
    dados = yaml.safe_load(arq.read_text(encoding="utf-8")) or {}
    extraidos = dados.get("extraidos") or {}
    ignorados = dados.get("ignorados") or {}
    for ident in set(extraidos) & set(ignorados):
        erros.append(f"exemplos/_controle/{sistema}.yml: {ident} está em extraidos e ignorados")
    return {"extraidos": extraidos, "ignorados": ignorados}


def _checar_exemplos(raiz: Path, erros: list[str]) -> None:
    base = raiz / "exemplos"
    if not base.is_dir():
        return
    for pasta in base.iterdir():
        if not pasta.is_dir() or pasta.name == "_controle":
            continue
        if pasta.name not in SISTEMAS:
            erros.append(f"exemplos/{pasta.name}: sistema desconhecido")
            continue
        controle = _ler_controle(raiz, pasta.name, erros)
        for ficha in pasta.glob("*/ficha.md"):
            rel = ficha.relative_to(raiz).as_posix()
            dados = ler_frontmatter(ficha)
            for c in _faltando(dados, CAMPOS_FICHA):
                erros.append(f"{rel}: frontmatter sem '{c}'")
            if not dados:
                continue
            if not eh_valido(str(dados.get("nome", "")), dados.get("flexibilizado_por")):
                erros.append(f"{rel}: artefato não é válido (precisa ser flexibilizado por Betha/Custom e sem 'teste' no nome)")
            ident = dados.get("identificador_publico")
            if ident and ident not in controle["extraidos"]:
                erros.append(f"{rel}: identificador {ident} ausente do controle exemplos/_controle/{pasta.name}.yml")


def _checar_referencia(raiz: Path, erros: list[str]) -> None:
    base = raiz / "referencia"
    if not base.is_dir():
        return
    for md in base.rglob("*.md"):
        if md.name == "INDICE.md":
            continue
        rel = md.relative_to(raiz).as_posix()
        for c in _faltando(ler_frontmatter(md), CAMPOS_REFERENCIA):
            erros.append(f"{rel}: frontmatter sem '{c}'")


def _checar_demandas(raiz: Path, erros: list[str]) -> None:
    base = raiz / "demandas"
    if not base.is_dir():
        return
    for pedido in base.glob("*/pedido.md"):
        rel = pedido.relative_to(raiz).as_posix()
        for c in _faltando(ler_frontmatter(pedido), CAMPOS_PEDIDO):
            erros.append(f"{rel}: frontmatter sem '{c}'")


def validar(raiz: Path) -> list[str]:
    raiz = Path(raiz)
    erros: list[str] = []
    _checar_extensoes(raiz, erros)
    _checar_conhecimento(raiz, erros)
    _checar_exemplos(raiz, erros)
    _checar_referencia(raiz, erros)
    _checar_demandas(raiz, erros)
    return erros


def main(argv: list[str]) -> int:
    raiz = Path(argv[1]) if len(argv) > 1 else Path(".")
    erros = validar(raiz)
    for e in erros:
        print(e)
    if not erros:
        print("ok")
    return 1 if erros else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
