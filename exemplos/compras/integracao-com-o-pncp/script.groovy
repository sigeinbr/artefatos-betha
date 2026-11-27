//Titulo: [PNCP] Enviar dados

final util_parametros = importar("pncp_utilitarios_parametros")
final util_identificadores = importar("pncp_utilitarios_identificadores")
final util_exclusao = importar("pncp_excluir")

def params = util_parametros.buscar(parametros)
def lIdentificadores = util_identificadores.buscar(params)

def listaValidacoes = []

if (params.excluir == "sim") {
  lIdentificadores = lIdentificadores.reverse()
}

lIdentificadores.each {
  try {
    if (params.excluir == "nao") {
      oResultado = it.identificador().gerar(params << [assunto: it.assunto])
    } else {
      util_exclusao.excluir([params: params, assunto: it.assunto, assuntos: lIdentificadores])
    }
  } catch (Exception error) {
    listaValidacoes << [
            tipoMsg: "E", sistema: "Compras", link: "", solucao: "",
            msg    : "$error.message"
    ]
  }
}

try {
  if (!listaValidacoes.isEmpty()) params.componentes.apiValidacaoHTML.insereLogHtml(params.entidade, 'Geral', listaValidacoes.unique())
  lParametrosHTML = util_parametros.fBuscaParametrosHTML([params: params, identificadores: lIdentificadores]);
  params.componentes.apiValidacaoHTML.montaLogHtml('PNCP', lParametrosHTML);
  params.componentes.apiValidacaoHTML.salvarHtml('PNCP');
} catch (Exception error) {
  imprimir "Entrou no catch! linha 37"+error
}