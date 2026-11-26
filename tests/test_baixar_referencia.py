from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "ferramentas"))

from baixar_referencia import destino, pagina_para_md, urls_do_sitemap  # noqa: E402
from validar_repo import ler_frontmatter  # noqa: E402

BASE = "https://studio.ajuda.betha.cloud"

SITEMAP = """<?xml version="1.0"?><urlset>
<url><loc>https://your-docusaurus-test-site.com/extensoes/scripts/bfc-script/api-criterio</loc></url>
<url><loc>https://your-docusaurus-test-site.com/extensoes/scripts/novidades/v1</loc></url>
<url><loc>https://your-docusaurus-test-site.com/extensoes/relatorios/jaspersoft/exemplos</loc></url>
<url><loc>https://your-docusaurus-test-site.com/outra-area/x</loc></url>
</urlset>"""

HTML = """<html><body><nav>menu</nav><article>
<nav aria-label="Breadcrumbs"><ul><li>Scripts</li></ul></nav>
<h1>API de Critério</h1><p>Use <code>Criterio.onde</code>.​</p>
<h2>Criação<a href="#criacao" class="hash-link" title="Link direto para o título">​</a></h2>
<pre><code class="language-groovy">c = Criterio.onde("id").igual(1)
</code></pre></article><footer>rodapé</footer></body></html>"""


def test_urls_do_sitemap_filtra_e_troca_host():
    assert urls_do_sitemap(SITEMAP) == [
        f"{BASE}/extensoes/scripts/bfc-script/api-criterio",
        f"{BASE}/extensoes/relatorios/jaspersoft/exemplos",
    ]


def test_destino_por_secao():
    assert destino(f"{BASE}/extensoes/scripts/bfc-script/api-criterio") == Path("bfc-scripts/api-criterio.md")
    assert destino(f"{BASE}/extensoes/relatorios/jaspersoft/exemplos") == Path("jaspersoft/exemplos.md")
    assert destino(f"{BASE}/extensoes/relatorios/metadados") == Path("studio/relatorios-metadados.md")
    assert destino(f"{BASE}/extensoes/scripts") == Path("studio/scripts-indice.md")
    assert destino(f"{BASE}/extensoes/relatorios/parametros-execu%C3%A7%C3%A3o") == Path(
        "studio/relatorios-parametros-execucao.md"
    )


def test_pagina_para_md(tmp_path):
    md = pagina_para_md(HTML, f"{BASE}/x", "2026-11-26")
    arq = tmp_path / "p.md"
    arq.write_text(md, encoding="utf-8")
    assert ler_frontmatter(arq) == {"origem": f"{BASE}/x", "baixado_em": "2026-11-26"}
    assert "# API de Critério" in md
    assert "```groovy" in md
    assert 'Criterio.onde("id").igual(1)' in md
    assert "menu" not in md and "rodapé" not in md
    assert "## Criação\n" in md
    assert "​" not in md
    assert "Link direto" not in md
    assert "* Scripts" not in md
