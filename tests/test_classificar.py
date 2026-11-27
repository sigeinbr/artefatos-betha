from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "ferramentas"))

from classificar import operacoes_que_gravam  # noqa: E402


def test_fonte_so_leitura_nao_tem_operacoes():
    codigo = 'b = Dados.patrimonio.v1.bens.busca(campos: "id")\nfonte.inserirLinha(a: 1)\nretornar fonte'
    assert operacoes_que_gravam(codigo) == []


def test_detecta_cria_atualiza_exclui():
    codigo = "x.telefones.cria(conteudo: t)\ny.atualiza(parametros: p)\nDados.patrimonio.v1.bens.exclui(parametros: [id: 1])"
    achados = operacoes_que_gravam(codigo)
    assert any(".cria(" in a for a in achados)
    assert any(".atualiza(" in a for a in achados)
    assert any(".exclui(" in a for a in achados)


def test_detecta_http_que_grava_em_qualquer_caixa_e_chave_integracao():
    codigo = "Http.servico(u).chaveIntegracao(k).DELETE()\nHttp.servico(u).post(corpo)"
    achados = operacoes_que_gravam(codigo)
    assert any("DELETE" in a for a in achados)
    assert any("post" in a for a in achados)
    assert any("chaveIntegracao" in a for a in achados)


def test_detecta_email_notificacao_scripts_soap_assinador():
    codigo = (
        "Email.novo().enviar()\nNotificacao.nova('x').enviar()\n"
        "Scripts.outro.executar([:])\nSoap.servico(u)\nAssinador.assinar(a)"
    )
    assert len(operacoes_que_gravam(codigo)) >= 5


def test_ignora_comentarios_e_strings_de_imprimir():
    codigo = '// Dados.patrimonio.v1.bens.exclui(parametros: [id: 1])\nimprimir "EXCLUIRIA bem"'
    assert operacoes_que_gravam(codigo) == []


def test_url_com_barras_nao_vira_comentario():
    codigo = 'urlReq = "https://services.patrimonio.betha.cloud/api/bens/${id}"\nresposta = Http.servico(urlReq)\n  .chaveIntegracao(k)\n  .DELETE()\n'
    achados = operacoes_que_gravam(codigo)
    assert any("DELETE" in a for a in achados)


def test_script_real_de_exclusao_em_lote_grava():
    arq = Path(__file__).resolve().parent.parent / "exemplos/patrimonio/exclusao-de-bens-patrimoniais-em-lote/script.groovy"
    assert operacoes_que_gravam(arq.read_text(encoding="utf-8")) != []


def test_operacao_de_tema_diferente_de_busca_grava():
    codigo = "dep = Dados.patrimonio.v1.depreciacaoBens;\nlista = dep.busca(campos: 'id')\ndep.atualizarDepreciacao(conteudo: lista)\n"
    achados = operacoes_que_gravam(codigo)
    assert any("atualizarDepreciacao" in a for a in achados)


def test_operacao_direta_em_dados_diferente_de_busca_grava():
    assert operacoes_que_gravam("Dados.folha.v1.calculos.processar(parametros: [a: 1])") != []


def test_script_real_de_depreciacao_grava():
    arq = Path(__file__).resolve().parent.parent / "exemplos/patrimonio/depreciacao-metodo-linear/script.groovy"
    assert operacoes_que_gravam(arq.read_text(encoding="utf-8")) != []


def test_operacao_de_leitura_propria_do_tema_nao_grava():
    codigo = 'f = Dados.patrimonio.v1.manutencoesBens;\nf.manutencoesBens(criterio: c, campos: "bem(id)").each{ x -> }\n'
    assert operacoes_que_gravam(codigo) == []


def test_operacao_com_conteudo_grava_mesmo_com_criterio():
    codigo = "f = Dados.patrimonio.v1.bens;\nf.processar(criterio: c, conteudo: lista)\n"
    assert operacoes_que_gravam(codigo) != []


def test_http_get_sozinho_nao_grava():
    assert operacoes_que_gravam("r = Http.servico(u).GET()") == []
