fonteFonteGenerica = Dados.folha.v2.fonteGenerica;

esquema = [
  dataAtual: Esquema.caracter,
  nome : Esquema.caracter,
  cpf : Esquema.caracter,
  dataNascimento : Esquema.caracter,
  numeroDocumento : Esquema.caracter,
  numeroLivro : Esquema.caracter,
  numeroFolha: Esquema.caracter,
  dataDocumento: Esquema.caracter,
  cartorio: Esquema.caracter,
  modelo: Esquema.caracter,
  situacao: Esquema.caracter
]

def fonte = Dados.dinamico.v2.novo(esquema)

def Situacao = [ NAO_IMPORTADA : 'NAO_IMPORTADA', IMPORTADA : 'IMPORTADA', TODAS : 'TODAS']

dataInicial = parametros.dataInicial.valor
dataFinal = parametros.dataFinal.valor
String situacaoIntegracao = parametros.situacaoIntegracao.selecionado.valor

String filtroFonteGenerica = "tipoRegistro = 'SISOBI'"

imprimir filtroFonteGenerica

List registros = []
fonteFonteGenerica.busca(criterio: filtroFonteGenerica,campos: "id, identificador, tipoRegistro, conteudo").each{ el ->
  registro = JSON.ler(el.conteudo)  
  if ( locaDateToDate(registro.dataDocumento) >= dataInicial && locaDateToDate(registro.dataDocumento) <= dataFinal ){
    if ( registro.situacao.equals(situacaoIntegracao) || situacaoIntegracao.equals(Situacao.TODAS)){
      registro['dataAtual'] = Datas.formatar(Datas.hoje(),'dd/MM/yyyy')
      registro['dataNascimento'] = Datas.formatar(locaDateToDate(registro.dataNascimento),'dd/MM/yyyy')
      registro['dataDocumento'] = Datas.formatar(locaDateToDate(registro.dataDocumento),'dd/MM/yyyy')
      registro['cpf'] = formataCpf(registro.cpf)
      registros.add(registro)
    }
  }
}
if ( registros.size() > 0 ){
  registros.sort{ it.nome }.each{ r ->
    fonte.inserirLinha(r)
  }
}

def locaDateToDate(valor) {
  if ( valor instanceof Date) return valor;
  def dataString = valor.toString();
  def data;
  dataString = dataString.replaceAll(/\W/, '').trim()
  if (dataString.length().equals(6)) dataString += '01'
  try {
    dataString.replaceAll(/(\d{4}).*(\d{2}).*(\d{2})/) { tudo, ano, mes, dia -> data = Datas.data(ano.toInteger(), mes.toInteger(), dia.toInteger()) }
    return data
  } catch (e) {
    suspender "O valor ${valor} não pode ser convertido para uma data válida ${e}"
  }
}

def formataCpf(value){
  try {
    return value.replaceAll(/(\d{3}).*(\d{3}).*(\d{3}).*(\d{2})/) { tudo, grupo1, grupo2, grupo3, grupo4 -> "$grupo1.$grupo2.$grupo3-$grupo4" }
  }catch(ignore){
    return value
  }
}

retornar fonte