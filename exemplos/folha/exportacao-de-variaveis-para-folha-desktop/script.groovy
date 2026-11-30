def fonte = Dados.folha.v2.lancamentoEvento
def competencia = parametros.competencia.valor
def filter =  "dataInicial = ${competencia}-01 and tipoProcessamento in ('MENSAL','FERIAS', 'RESCISAO')"
def dados = fonte.buscaLacamentoEvento(criterio : filter, campos: "configuracao(codigo),matricula(codigoMatricula(numero, contrato, digitoVerificador)), tipoProcessamento, subTipoProcessamento, id, dataInicial, dataFinal, valor, truncarValor")
def nomeArquivo = "Lancamentos.txt"

def valorString = { valorNumerico ->   
  
  if ( ! valorNumerico.toString().isNumber() ) return ''
  
  def decimalValorNumerico = valorNumerico.toDouble().round(2).abs()
  
  def retorno = decimalValorNumerico.toString().replaceAll(/(\d*).(\d*)/, { valor , inteiros, digitos -> "${inteiros}${digitos.padRight(2,'0')}"  } )
  
  return retorno
}

def addLinha = { value , file = null, create = false  ->
  if ( create ){    
    def nome = "Lancamentos.txt"
    file = Arquivo.novo(nome, 'txt', [encoding: 'iso-8859-1'])
  } 	   
  file.escrever(value)
  file.novaLinha()
  
  return file 
}
  
def file = Arquivo.novo(nomeArquivo, 'txt', [encoding: 'iso-8859-1'])

String linha = ''

dados.each{ el ->
  linha = "1;${el.dataInicial.formatar('MM/yyyy')};${el.dataFinal.formatar('MM/yyyy')};${el.configuracao.codigo};${valorString(el.valor)};${el.matricula.codigoMatricula.numero};Importado do Folha Cloud"
  addLinha(linha, file)
}

Resultado.arquivo(file)