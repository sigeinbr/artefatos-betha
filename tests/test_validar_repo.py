from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "ferramentas"))

from validar_repo import SISTEMAS, eh_valido, validar  # noqa: E402


def escrever(raiz: Path, rel: str, texto: str = "") -> Path:
    p = raiz / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(texto, encoding="utf-8")
    return p


def fm(campos: dict) -> str:
    linhas = ["---"]
    for k, v in campos.items():
        if isinstance(v, list):
            linhas.append(f"{k}: [{', '.join(repr(x) for x in v)}]")
        else:
            linhas.append(f"{k}: {v!r}" if isinstance(v, str) else f"{k}: {v}")
    linhas.append("---")
    linhas.append("corpo")
    return "\n".join(linhas) + "\n"


FICHA_OK = {
    "tipo": "relatorio",
    "nome": "Balancete com Detalhamento",
    "sistema": "patrimonio",
    "identificador_publico": "c88e5a7e-d6be-4391-adf2-5854cfc2b07b",
    "flexibilizado_por": "BETHA SISTEMAS - DIRETORIA DE PRODUTOS",
    "fontes_dados": ["Dados.patrimonio.v1.bens"],
    "parametros": ["p_entidade"],
    "origem_url": "https://relatorios.plataforma.betha.cloud/x",
    "extraido_em": "2026-11-26",
}

LICAO_OK = {
    "data": "2026-11-18",
    "sistema": "patrimonio",
    "status": "validada",
    "origem": "teste-relatorio-por-fornecedor",
    "tags": ["soma"],
}


def repo_ok(raiz: Path) -> Path:
    escrever(raiz, "exemplos/patrimonio/balancete-com-detalhamento/ficha.md", fm(FICHA_OK))
    escrever(raiz, "exemplos/patrimonio/balancete-com-detalhamento/fonte.groovy", "retornar fonte\n")
    escrever(
        raiz,
        "exemplos/_controle/patrimonio.yml",
        "extraidos:\n  c88e5a7e-d6be-4391-adf2-5854cfc2b07b: balancete-com-detalhamento\n"
        "ignorados: {}\nultima_execucao: '2026-11-26'\n",
    )
    escrever(raiz, "conhecimento/patrimonio/licoes/2026-11-18-soma-duplicada.md", fm(LICAO_OK))
    escrever(raiz, "conhecimento/_geral/armadilhas.md", "# Armadilhas\n")
    escrever(
        raiz,
        "referencia/bfc-scripts/criterio.md",
        fm({"origem": "https://studio.ajuda.betha.cloud/x", "baixado_em": "2026-11-26"}),
    )
    escrever(
        raiz,
        "demandas/2026-11-26-porto-real-x/pedido.md",
        fm(
            {
                "cliente": "Prefeitura de Porto Real",
                "entidade": "PREFEITURA MUNICIPAL DE PORTO REAL",
                "sistema": "patrimonio",
                "tipo": "relatorio",
                "recebido_em": "2026-11-26",
            }
        ),
    )
    return raiz


def test_sistemas():
    assert SISTEMAS == (
        "contabil", "compras", "patrimonio", "folha",
        "tributos", "procuradoria", "educacao", "saude", "almoxarifado", "contratos", "tesouraria", "rh",
        "nota-eletronica",
    )


def test_eh_valido():
    assert eh_valido("Balancete com Detalhamento", "BETHA SISTEMAS - DIRETORIA DE PRODUTOS") is True
    assert eh_valido("[TESTE] Relatório por fornecedor", "CUSTOM INFORMATICA LTDA") is False
    assert eh_valido("Relatório teste final", "CUSTOM") is False
    assert eh_valido("Baixa de bens - RJ", None) is False
    assert eh_valido("Baixa de bens", "custom informatica") is True
    assert eh_valido("Relatório Teste", "BETHA SISTEMAS") is False


def test_eh_valido_exclui_agente_e_apenas_tecnicos():
    assert eh_valido("[AGENTE] Bens por fornecedor", "CUSTOM INFORMATICA LTDA (própria)") is False
    assert eh_valido("Balancete - Inconsistências [Apenas para os técnicos]", "CUSTOM INFORMATICA LTDA (própria)") is False
    assert eh_valido("Relatório agente de compras", "CUSTOM INFORMATICA LTDA (própria)") is True


def test_repo_valido_sem_erros(tmp_path):
    assert validar(repo_ok(tmp_path)) == []


def test_pdf_em_demandas_falha(tmp_path):
    raiz = repo_ok(tmp_path)
    escrever(raiz, "demandas/2026-11-26-porto-real-x/execucao.pdf", "x")
    assert any("execucao.pdf" in e for e in validar(raiz))


def test_csv_em_qualquer_lugar_falha(tmp_path):
    raiz = repo_ok(tmp_path)
    escrever(raiz, "exemplos/patrimonio/balancete-com-detalhamento/dados.csv", "a,b")
    assert any("dados.csv" in e for e in validar(raiz))


def test_json_em_demandas_falha(tmp_path):
    raiz = repo_ok(tmp_path)
    escrever(raiz, "demandas/2026-11-26-porto-real-x/saida.json", "{}")
    assert any("saida.json" in e for e in validar(raiz))


def test_ficha_sem_campo_falha(tmp_path):
    raiz = repo_ok(tmp_path)
    ficha = dict(FICHA_OK)
    del ficha["identificador_publico"]
    escrever(raiz, "exemplos/patrimonio/balancete-com-detalhamento/ficha.md", fm(ficha))
    assert any("identificador_publico" in e for e in validar(raiz))


def test_ficha_invalida_em_exemplos_falha(tmp_path):
    raiz = repo_ok(tmp_path)
    ficha = dict(FICHA_OK, nome="[TESTE] X")
    escrever(raiz, "exemplos/patrimonio/balancete-com-detalhamento/ficha.md", fm(ficha))
    assert any("não é válido" in e for e in validar(raiz))


def test_licao_nome_fora_do_padrao_falha(tmp_path):
    raiz = repo_ok(tmp_path)
    escrever(raiz, "conhecimento/patrimonio/licoes/licao.md", fm(LICAO_OK))
    assert any("AAAA-MM-DD" in e for e in validar(raiz))


def test_licao_status_invalido_falha(tmp_path):
    raiz = repo_ok(tmp_path)
    escrever(
        raiz,
        "conhecimento/patrimonio/licoes/2026-11-19-x.md",
        fm(dict(LICAO_OK, status="talvez")),
    )
    assert any("status" in e for e in validar(raiz))


def test_sistema_desconhecido_falha(tmp_path):
    raiz = repo_ok(tmp_path)
    escrever(raiz, "conhecimento/recursos/padroes.md", "# x\n")
    assert any("recursos" in e for e in validar(raiz))


def test_referencia_sem_origem_falha(tmp_path):
    raiz = repo_ok(tmp_path)
    escrever(raiz, "referencia/jaspersoft/bandas.md", "# sem frontmatter\n")
    assert any("origem" in e for e in validar(raiz))


def test_pedido_sem_campo_falha(tmp_path):
    raiz = repo_ok(tmp_path)
    escrever(raiz, "demandas/2026-11-26-outra/pedido.md", fm({"cliente": "X"}))
    assert any("entidade" in e for e in validar(raiz))


def test_token_bearer_no_codigo_falha(tmp_path):
    raiz = repo_ok(tmp_path)
    escrever(
        raiz,
        "exemplos/patrimonio/balancete-com-detalhamento/fonte.groovy",
        'h.cabecalho("Authorization","bearer d4596295-25bd-41e5-bf74-a43b8bb85d53")\n',
    )
    assert any("segredo" in e for e in validar(raiz))


def test_user_access_literal_falha(tmp_path):
    raiz = repo_ok(tmp_path)
    escrever(raiz, "conhecimento/_geral/x.md", "requisicao.cabecalho('user-access', 'sY3Xgf9oQiM=')\n")
    assert any("segredo" in e for e in validar(raiz))


def test_user_access_em_variavel_falha(tmp_path):
    raiz = repo_ok(tmp_path)
    escrever(raiz, "exemplos/patrimonio/balancete-com-detalhamento/fonte.groovy", 'P_user_access = "6eb5v1qAm-k="\n')
    assert any("segredo" in e for e in validar(raiz))


def test_referencia_publica_nao_e_checada_para_segredo(tmp_path):
    raiz = repo_ok(tmp_path)
    escrever(
        raiz,
        "referencia/bfc-scripts/api-soap.md",
        "---\norigem: x\nbaixado_em: '2026-11-26'\n---\nBearer 239e3d8e-1e93-4f2b-beff-c430103b9287\n",
    )
    assert validar(raiz) == []


def test_token_vindo_de_parametro_passa(tmp_path):
    raiz = repo_ok(tmp_path)
    escrever(
        raiz,
        "exemplos/patrimonio/balancete-com-detalhamento/fonte.groovy",
        "requisicao.cabecalho('Authorization', 'Bearer ' + token)\nr.cabecalho('user-access', userAccess)\n"
        'h.cabecalho("Authorization","Bearer <REDIGIDO>")\n',
    )
    assert validar(raiz) == []


def test_controle_sem_duplicata(tmp_path):
    raiz = repo_ok(tmp_path)
    escrever(
        raiz,
        "exemplos/_controle/patrimonio.yml",
        "extraidos:\n  c88e5a7e-d6be-4391-adf2-5854cfc2b07b: balancete-com-detalhamento\n"
        "ignorados:\n  c88e5a7e-d6be-4391-adf2-5854cfc2b07b: teste\n",
    )
    assert any("c88e5a7e" in e for e in validar(raiz))


def test_ficha_sem_entrada_no_controle_falha(tmp_path):
    raiz = repo_ok(tmp_path)
    escrever(raiz, "exemplos/_controle/patrimonio.yml", "extraidos: {}\nignorados: {}\n")
    assert any("controle" in e for e in validar(raiz))
