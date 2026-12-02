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


def test_slug_longo_corta_em_100_sem_quebrar_palavra():
    nome = "PCG Deliberação 285 Modelo 04 - Quadro A.2 - Relação consolidada de todos os decretos de abertura de créditos adicionais suplementares, especiais e extraordinários"
    s = slug(nome)
    assert len(s) <= 100
    assert s == "pcg-deliberacao-285-modelo-04-quadro-a-2-relacao-consolidada-de-todos-os-decretos-de-abertura-de"
    assert not s.endswith("-")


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


def test_redigir_segredos():
    from ficha import redigir_segredos

    codigo = (
        'delete = Http.servico(url).cabecalho("Authorization","bearer d4596295-25bd-41e5-bf74-a43b8bb85d53")\n'
        "authorization = 'Bearer 73dffa7f-23b4-4cfa-9875-29c621040f82'\n"
        "requisicao.cabecalho('user-access', 'sY3Xgf9oQiM=');\n"
        "requisicao.cabecalho('Authorization', 'Bearer ' + token)\n"
    )
    r = redigir_segredos(codigo)
    assert "d4596295" not in r and "73dffa7f" not in r and "sY3Xgf9oQiM" not in r
    assert r.count("<REDIGIDO>") == 3
    assert "'Bearer ' + token" in r


def test_gravar_extracao_redige_segredos(tmp_path):
    pasta = gravar_extracao(tmp_path, META, 'x.cabecalho("Authorization","Bearer eb06e56a-4915-48a9-a71b-b393f892a824")\n')
    assert "eb06e56a" not in (pasta / "fonte.groovy").read_text(encoding="utf-8")


def test_gravar_extracao_colisao_de_pasta(tmp_path):
    p1 = gravar_extracao(tmp_path, META, CODIGO)
    outro = dict(META, tipo="script", identificador_publico="outro-id")
    p2 = gravar_extracao(tmp_path, outro, CODIGO)
    assert p1 != p2
    assert p2.name == "controle-de-bens-rj-script"
    assert validar(tmp_path) == []


def test_gravar_extracao_recusa_invalido(tmp_path):
    import pytest

    with pytest.raises(ValueError):
        gravar_extracao(tmp_path, dict(META, nome="[TESTE] x"), CODIGO)


def test_redigir_segredos_em_comentario_e_webhook():
    from ficha import redigir_segredos

    codigo = (
        "p_token_tela = parametros.p_token?.valor; //'11111111-2222-4333-8444-555555555555'\n"
        "p_user_access = parametros.p_user_access?.valor; //'AbCdEfGh1234IjKlMn56=='\n"
        '//tokenAux = "aaaaaaaa-bbbb-4ccc-8ddd-eeeeeeeeeeee"; // comentario\n'
        "urlChat = 'https://chat.googleapis.com/v1/spaces/XXXX/messages?key=AIzaFAKEFAKEFAKEFAKEFAKEFAKEFAKE12345&token=FakeTokenFakeToken1234567890abcdefGHIJ%3D';\n"
        'token = "token_nao_requisitado";\n'
    )
    r = redigir_segredos(codigo)
    for s in ("11111111-2222", "AbCdEfGh1234", "aaaaaaaa-bbbb", "AIzaFAKE", "FakeTokenFake"):
        assert s not in r, s
    assert 'token = "token_nao_requisitado"' in r
    assert "chat.googleapis.com/v1/spaces/XXXX/messages?key=" in r


def test_gravar_componente_usa_nome_de_importacao():
    meta = dict(META, tipo="componente", nome="Utilitários Contábil Cloud", importado_como="utilitarios_contabil_cloud",
                identificador_publico="comp-1")
    pasta = gravar_extracao(tmp_path_factory_dir := Path(__import__("tempfile").mkdtemp()), meta, "def f() { retornar 1 }\n")
    assert pasta.name == "componente-utilitarios-contabil-cloud"
    assert (pasta / "componente.groovy").exists()
    assert "importado_como: utilitarios_contabil_cloud" in (pasta / "ficha.md").read_text(encoding="utf-8")


def test_componente_com_nome_ja_prefixado_nao_duplica(tmp_path):
    meta = dict(META, tipo="componente", nome="RREO 3", importado_como="componente_rreo_anexo3_2026", identificador_publico="c3")
    assert gravar_extracao(tmp_path, meta, "x = 1\n").name == "componente-rreo-anexo3-2026"


def test_redigir_senha_usuario_e_authorization():
    codigo = (
        "// Usuário: 11122233344\n"
        "// Senha: abc123\n"
        "senhaFixa = \"Xy12ab\"\n"
        "//pAuthorizationOficial     = \"00000000-1111-2222-3333-444444444444\"\n"
        "senha = Variavel.senha_DOM\n"
    )
    from ficha import redigir_segredos

    r = redigir_segredos(codigo)
    assert "11122233344" not in r and "abc123" not in r and "Xy12ab" not in r and "00000000-1111" not in r
    assert r.count("<REDIGIDO>") == 4
    assert "senha = Variavel.senha_DOM" in r  # referência a variável não é segredo


def test_redigir_chave_integracao_e_bearer_concatenado():
    codigo = (
        "Http.servico(url).chaveIntegracao('00000000-1111-2222-3333-444444444444').GET()\n"
        ".cabecalho('Authorization','Bearer ' + 'aaaabbbb-cccc-dddd-eeee-ffff00001111')\n"
        "Http.servico(url).chaveIntegracao(Variavel.CHAVE).GET()\n"
    )
    from ficha import redigir_segredos

    r = redigir_segredos(codigo)
    assert "00000000-1111" not in r and "aaaabbbb-cccc" not in r
    assert r.count("<REDIGIDO>") == 2
    assert "chaveIntegracao(Variavel.CHAVE)" in r  # referência a variável não é segredo
