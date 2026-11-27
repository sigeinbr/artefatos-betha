from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "ferramentas"))

from catalogo_fontes import achatar_campos, catalogar_codigo, gerar_markdown  # noqa: E402

CODIGO = '''
fonteBens = Dados.patrimonio.v1.bens;
camposBens = "bemValores(vlAquisicao), fornecedor(pessoa(nome)), organograma(numero), numeroAnoEmpenho"
dadosBens = fonteBens.busca(campos:camposBens, criterio:criterioBens)
fonteUnidade = Dados.patrimonio.v1.organogramas;
dadosUnidade = fonteUnidade.busca(campos:"numero, descricao", criterio:c, primeiro:true)
x = Dados.patrimonio.v1.bens.busca(campos: 'id, placa')
y = Dados.dinamico.v2.novo(esquema)
'''


def test_achatar_campos():
    assert achatar_campos("bemValores(vlAquisicao), fornecedor(pessoa(nome, cpf)), id") == [
        "bemValores.vlAquisicao",
        "fornecedor.pessoa.nome",
        "fornecedor.pessoa.cpf",
        "id",
    ]


def test_catalogar_codigo_resolve_alias_e_variavel_de_campos():
    assert catalogar_codigo(CODIGO) == {
        "Dados.patrimonio.v1.bens": {
            "bemValores.vlAquisicao", "fornecedor.pessoa.nome", "organograma.numero",
            "numeroAnoEmpenho", "id", "placa",
        },
        "Dados.patrimonio.v1.organogramas": {"numero", "descricao"},
    }


def test_catalogar_campos_aninhados_inline():
    codigo = 'x = Dados.patrimonio.v1.bens.busca(campos: "id, tipo(id), fornecedor(pessoa(nome))", criterio: "a = 1")'
    assert catalogar_codigo(codigo) == {
        "Dados.patrimonio.v1.bens": {"id", "tipo.id", "fornecedor.pessoa.nome"}
    }


def test_catalogar_parenteses_dentro_de_string_do_criterio():
    codigo = "y = Dados.patrimonio.v1.bens.busca(criterio: \"x in (1,2)\", campos: 'placa, organograma(numero)')"
    assert catalogar_codigo(codigo) == {"Dados.patrimonio.v1.bens": {"placa", "organograma.numero"}}


def test_gerar_markdown_cita_exemplos():
    md = gerar_markdown("patrimonio", {"controle-de-bens": CODIGO, "outro": "z = Dados.patrimonio.v1.bens.busca(campos:'id')"})
    assert "## Dados.patrimonio.v1.bens" in md
    assert "| `fornecedor.pessoa.nome` | controle-de-bens |" in md
    assert "| `id` | controle-de-bens, outro |" in md
