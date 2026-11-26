from pathlib import Path
import sys

import yaml

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "ferramentas"))

from ficha import fontes_dados, gravar_extracao, montar_ficha, parametros, slug  # noqa: E402
from validar_repo import validar  # noqa: E402

CODIGO = """
p_entidade = parametros.p_entidade.selecionado.valor
p_unidade = parametros.p_unidade.valor?:nulo
fonteBens = Dados.patrimonio.v1.bens;
fonteUnidade = Dados.patrimonio.v1.organogramas;
x = Dados.patrimonio.v1.bens.busca(campos: "id")
fonte = Dados.dinamico.v2.novo(esquema)
"""

META = {
    "tipo": "relatorio",
    "nome": "Controle de Bens - RJ",
    "sistema": "patrimonio",
    "identificador_publico": "855db6e2-4083-45a9-82ad-68c1a2af4fac",
    "flexibilizado_por": "CUSTOM INFORMATICA LTDA (própria)",
    "origem_url": "https://relatorios.plataforma.betha.cloud/#/entidades/x/sistemas/32/relatorio/3125078",
    "extraido_em": "2026-11-26",
    "descricao": "",
}


def test_slug():
    assert slug("Controle de Bens - RJ") == "controle-de-bens-rj"
    assert slug("Depreciação/Exaustão/Amortização de Bens") == "depreciacao-exaustao-amortizacao-de-bens"
    assert slug("  Balancete (sintético) - RJ  ") == "balancete-sintetico-rj"


def test_fontes_dados_unicas_ordenadas_sem_dinamico():
    assert fontes_dados(CODIGO) == ["Dados.patrimonio.v1.bens", "Dados.patrimonio.v1.organogramas"]


def test_parametros():
    assert parametros(CODIGO) == ["p_entidade", "p_unidade"]


def test_montar_ficha_frontmatter():
    md = montar_ficha(META, CODIGO)
    fm = yaml.safe_load(md.split("---")[1])
    assert fm["fontes_dados"] == ["Dados.patrimonio.v1.bens", "Dados.patrimonio.v1.organogramas"]
    assert fm["parametros"] == ["p_entidade", "p_unidade"]
    assert fm["identificador_publico"] == META["identificador_publico"]
    assert "# Controle de Bens - RJ" in md


def test_gravar_extracao_cria_arquivos_e_controle_validos(tmp_path):
    pasta = gravar_extracao(tmp_path, META, CODIGO)
    assert pasta == tmp_path / "exemplos/patrimonio/controle-de-bens-rj"
    assert (pasta / "fonte.groovy").read_text(encoding="utf-8") == CODIGO
    controle = yaml.safe_load((tmp_path / "exemplos/_controle/patrimonio.yml").read_text(encoding="utf-8"))
    assert controle["extraidos"] == {META["identificador_publico"]: "controle-de-bens-rj"}
    assert validar(tmp_path) == []


def test_gravar_extracao_script_usa_script_groovy(tmp_path):
    pasta = gravar_extracao(tmp_path, dict(META, tipo="script"), CODIGO)
    assert (pasta / "script.groovy").exists()


def test_gravar_extracao_idempotente(tmp_path):
    gravar_extracao(tmp_path, META, CODIGO)
    gravar_extracao(tmp_path, META, CODIGO)
    controle = yaml.safe_load((tmp_path / "exemplos/_controle/patrimonio.yml").read_text(encoding="utf-8"))
    assert len(controle["extraidos"]) == 1


def test_registrar_ignorado_e_ja_visto(tmp_path):
    from ficha import ja_visto, registrar_ignorado

    registrar_ignorado(tmp_path, "patrimonio", "abc", "nome contém teste")
    gravar_extracao(tmp_path, META, CODIGO)
    assert ja_visto(tmp_path, "patrimonio", "abc") is True
    assert ja_visto(tmp_path, "patrimonio", META["identificador_publico"]) is True
    assert ja_visto(tmp_path, "patrimonio", "zzz") is False
    assert validar(tmp_path) == []


def test_gravar_extracao_recusa_invalido(tmp_path):
    import pytest

    with pytest.raises(ValueError):
        gravar_extracao(tmp_path, dict(META, nome="[TESTE] x"), CODIGO)
