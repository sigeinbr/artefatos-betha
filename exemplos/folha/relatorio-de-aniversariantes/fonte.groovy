// ==========================================================
// PARÂMETROS
// ==========================================================
def sexoSelecionado = parametros.sexo.selecionado
def selecao = parametros.selecao.selecionados
def mesInicial = parametros.mesInicial.valor.toInteger()
def mesFinal = parametros.mesFinal.valor.toInteger()
def ordenacao = parametros.ordem.selecionado

// ==========================================================
// ESQUEMA DO RELATÓRIO
// ==========================================================
def esquema = [
  nome                   : Esquema.caracter,
  dataNascimento         : Esquema.caracter,
  idade                  : Esquema.caracter,
  codigo                 : Esquema.numero,
  contrato               : Esquema.numero,
  admissao               : Esquema.caracter,
  dataNascimentoOrdenacao: Esquema.numero,
  admissaoOrdenacao      : Esquema.caracter
]

def fonte = Dados.dinamico.v2.novo(esquema)
def dados = []

def filtroSexo = []
switch (sexoSelecionado) {
  case "M":
  filtroSexo << "MASCULINO"
  break
  case "F":
  filtroSexo << "FEMININO"
  break
  case "T":
  filtroSexo += ["MASCULINO", "FEMININO"]
  break
}

def filtroSelecao = selecao ? "id in (${selecao*.toString().join(',')})" : ""

def criterioMatriculas = "id > 0"
if (filtroSexo) {
  criterioMatriculas += " and pessoa.sexo in ('${filtroSexo.join("','")}')"
}

imprimir "filtroMatriculas: $criterioMatriculas"


def listaMatriculas = Dados.pessoal.v2.matriculas.busca(
  campos: "pessoa(id), codigoMatricula(numero, contrato), dataInicioContrato",
  criterio: criterioMatriculas,
  parametros: ["selecaoAvancada": filtroSelecao]
)


listaMatriculas.each { matricula ->
  def pessoaId = matricula.pessoa.id
  
  Dados.pessoal.v2.pessoaFisica.busca(
    campos: "nome, dataNascimento, sexo, idade",
    criterio: "id = $pessoaId"
  ).each { pessoa ->
    
    if (filtroSexo.contains(pessoa.sexo)) {
      def dataNasc = pessoa.dataNascimento
      def mesNasc = Datas.formatar(dataNasc, "MM").toInteger()
      
      if (mesNasc in mesInicial..mesFinal) {
        def linha = [
          nome                   : pessoa.nome,
          dataNascimento         : Datas.formatar(dataNasc, "dd/MM"),
          idade                  : pessoa.idade,
          codigo                 : matricula.codigoMatricula.numero,
          contrato               : matricula.codigoMatricula.contrato,
          admissao               : Datas.formatar(matricula.dataInicioContrato, "dd/MM/yyyy"),
          admissaoOrdenacao      : matricula.dataInicioContrato,
          dataNascimentoOrdenacao: Datas.formatar(dataNasc, "MMdd").toInteger()
        ]
        dados << linha
      }
    }
  }
}


if (ordenacao.toString() == "codigoMatricula") {
  dados = dados.sort { o1, o2 -> o1.codigo <=> o2.codigo }
}
if (ordenacao.toString() == "nomeMatricula") {
  dados = dados.sort { o1, o2 -> o1.nome <=> o2.nome }
}
if (ordenacao.toString() == "dataAdmissao") {
  dados = dados.sort { o1, o2 -> o1.admissaoOrdenacao <=> o2.admissaoOrdenacao }
}
if (ordenacao.toString() == "dataAniversario") {
  dados = dados.sort { o1, o2 -> o1.dataNascimentoOrdenacao <=> o2.dataNascimentoOrdenacao }
}

dados.each() { idad ->
  imprimir idad
  fonte.inserirLinha(idad)
}

return fonte
