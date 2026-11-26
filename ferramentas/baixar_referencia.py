"""Baixa as páginas de Scripts e Relatórios da central de ajuda do Studio para referencia/.

Uso: python ferramentas/baixar_referencia.py [raiz]
"""
from __future__ import annotations

import datetime as dt
import re
import sys
import unicodedata
import urllib.parse
import urllib.request
from pathlib import Path

from bs4 import BeautifulSoup
from markdownify import markdownify

BASE = "https://studio.ajuda.betha.cloud"
SITEMAP_URL = f"{BASE}/sitemap.xml"
AGENTE = "artefatos-betha-referencia/1.0"


def _sem_acento(texto: str) -> str:
    return unicodedata.normalize("NFKD", texto).encode("ascii", "ignore").decode()


def urls_do_sitemap(xml: str) -> list[str]:
    """URLs de /extensoes/scripts e /extensoes/relatorios, sem 'novidades', no host real."""
    urls = []
    for loc in re.findall(r"<loc>([^<]+)</loc>", xml):
        caminho = urllib.parse.urlparse(loc).path
        if not re.match(r"^/extensoes/(scripts|relatorios)(/|$)", caminho):
            continue
        if "novidades" in caminho:
            continue
        urls.append(BASE + caminho)
    return urls


def destino(url: str) -> Path:
    """Caminho relativo a referencia/ para a página."""
    caminho = urllib.parse.unquote(urllib.parse.urlparse(url).path).strip("/")
    partes = _sem_acento(caminho).split("/")[1:]  # remove 'extensoes'
    area = partes[0]
    resto = partes[1:]
    if area == "scripts" and resto[:1] == ["bfc-script"] and len(resto) > 1:
        return Path("bfc-scripts") / f"{resto[-1]}.md"
    if area == "relatorios" and resto[:1] == ["jaspersoft"] and len(resto) > 1:
        return Path("jaspersoft") / f"{resto[-1]}.md"
    nome = "-".join(resto) if resto else "indice"
    return Path("studio") / f"{area}-{nome}.md"


def pagina_para_md(html: str, url: str, data: str) -> str:
    """Converte o <article> da página em Markdown com frontmatter origem/baixado_em."""
    sopa = BeautifulSoup(html, "html.parser")
    artigo = sopa.find("article") or sopa.body or sopa
    for lixo in artigo.select('nav, a.hash-link, .theme-doc-toc-mobile, [class*="tocCollapsible"]'):
        lixo.decompose()
    for pre in artigo.find_all("pre"):
        code = pre.find("code")
        classes = (code.get("class") if code else None) or []
        lang = next((c.split("-", 1)[1] for c in classes if c.startswith("language-")), "")
        texto = (code or pre).get_text()
        novo = sopa.new_tag("pre")
        novo.string = f"\u0000{lang}\u0000{texto}"
        pre.replace_with(novo)
    corpo = markdownify(str(artigo), heading_style="ATX", code_language="")

    def bloco(m: re.Match) -> str:
        lang, codigo = m.group(1), m.group(2)
        return f"\n```{lang}\n{codigo.rstrip()}\n```\n"

    corpo = re.sub(r"```\s*\x00([^\x00]*)\x00(.*?)```", bloco, corpo, flags=re.S)
    corpo = corpo.replace("​", "")
    corpo = re.sub(r"\n{3,}", "\n\n", corpo).strip()
    return f"---\norigem: {url}\nbaixado_em: '{data}'\n---\n\n{corpo}\n"


def _baixar(url: str) -> str:
    req = urllib.request.Request(url, headers={"User-Agent": AGENTE})
    with urllib.request.urlopen(req, timeout=30) as r:
        return r.read().decode("utf-8")


def main(argv: list[str]) -> int:
    raiz = Path(argv[1]) if len(argv) > 1 else Path(".")
    ref = raiz / "referencia"
    hoje = dt.date.today().isoformat()
    urls = urls_do_sitemap(_baixar(SITEMAP_URL))
    indice = ["# Índice da referência", "", "| Página | Arquivo | Origem |", "|---|---|---|"]
    for url in urls:
        rel = destino(url)
        md = pagina_para_md(_baixar(url), url, hoje)
        titulo = next((l[2:] for l in md.splitlines() if l.startswith("# ")), rel.stem)
        (ref / rel).parent.mkdir(parents=True, exist_ok=True)
        (ref / rel).write_text(md, encoding="utf-8")
        indice.append(f"| {titulo} | [{rel.as_posix()}]({rel.as_posix()}) | {url} |")
        print(rel.as_posix())
    (ref / "INDICE.md").write_text("\n".join(indice) + "\n", encoding="utf-8")
    print(f"{len(urls)} páginas")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
