//Criado por André Brunelli em 02/12/2019

//Fontes
fonteMatriculas 	= Dados.pessoal.v1.matriculas;

def getIdMatricula = { numero, contrato ->
  def idMatricula
  def filtro
  if (contrato == null || contrato == 0 || contrato == '0') {
    idMatricula = fonteMatriculas.busca(primeiro: true, criterio: "codigoMatricula.numero = '${numero.toString().trim()}' and codigoMatricula.contrato is null", campos: "id")?.id
    return idMatricula
  }
  idMatricula = fonteMatriculas.busca(primeiro: true, criterio: "codigoMatricula.numero = '${numero.toString().trim()}' and codigoMatricula.contrato = '${contrato.toString().trim()}'", campos: "id")?.id
  return idMatricula
  
}



def addLinha = { value , file = null, create = false  ->
  if ( create ){    
    def nomeArquivo = "ManadFolha.txt"
    return Arquivo.novo(nomeArquivo, 'txt', [encoding: 'iso-8859-1']);  
  } 	   
  file.escrever(value)
  file.novaLinha()
  
  return file
  
  
};  
  def removeAcentosMethod(String value) {
    if (value == null) return value;
    String stringValue = value
    
    replaced = ['À': 'A', 'Á': 'A', 'Â': 'A', 'Ã': 'A', 'Ä': 'A', 'È': 'E', 'É': 'E', 'Ê': 'E', 'Ë': 'E', 'Í': 'I', 'Ì': 'I', 'Î': 'I', 'Ï': 'I', 'Ù': 'U', 'Ú': 'U', 'Û': 'U', 'Ü': 'U', 'Ò': 'O', 'Ó': 'O', 'Ô': 'O', 'Õ': 'O', 'Ö': 'O', 'Ñ': 'N', 'Ç': 'C', 'ª': 'A', 'º': 'O', '§': 'S', '³': '3', '²': '2', '¹': '1', 'à': 'a', 'á': 'a', 'â': 'a', 'ã': 'a', 'ä': 'a', 'è': 'e', 'é': 'e', 'ê': 'e', 'ë': 'e', 'í': 'i', 'ì': 'i', 'î': 'i', 'ï': 'i', 'ù': 'u', 'ú': 'u', 'û': 'u', 'ü': 'u', 'ò': 'o', 'ó': 'o', 'ô': 'o', 'õ': 'o', 'ö': 'o', 'ñ': 'n', 'ç': 'c']
    
    replaced.each { el ->
      stringValue = stringValue.replaceAll(el.key, el.value)
    }
    return stringValue
  }

def parseDouble = { value -> 
  if ( ! value.isNumber() ) return 0
  
  return Double.parseDouble(value)
  
}

def parseBigDecimal = { value ->
  if (value.toString().trim() == '') return 0.00
  def valor = value.toString().toBigDecimal()
  def valorString = valor.toString()
  if ( valorString.length() < 3 ) return valor
  if ( valorString.indexOf('.') < 0 && valorString.indexOf(',')  ){
    valor = valorString.substring(0, valorString.length() - 2 ) + '.' + valorString.substring(valorString.length() - 2, valorString.length() )
  }
  return  valor.toBigDecimal()
}


def valorString = { valorNumerico ->   
  
  if ( ! valorNumerico.toString().isNumber() ) return ''
  
  def decimalValorNumerico = valorNumerico.toDouble().round(2).abs()
  
  def retorno = decimalValorNumerico.toString().replaceAll(/(\d*).(\d*)/, { valor , inteiros, digitos -> "${inteiros}${digitos.padRight(2,'0')}"  } )
  
  return retorno
}

def removeAcentos = { String value -> removeAcentosMethod(value) }  




def formataCpf = { value ->
  try {
    return value.replaceAll(/(\d{3}).*(\d{3}).*(\d{3}).*(\d{2})/) { tudo, grupo1, grupo2, grupo3, grupo4 -> "$grupo1.$grupo2.$grupo3-$grupo4" }
  }catch(ignore){
    return value
  }
}

def formataCnpj = { value ->
  try {
    return value.replaceAll(/(\d{2}).*(\d{3}).*(\d{3}).*(\d{4}).*(\d{2})/) { tudo, grupo1, grupo2, grupo3, grupo4, grupo5 -> "$grupo1.$grupo2.$grupo3/$grupo4-$grupo5" }
  }catch(ignore){
    return value
  }
}


def localDateToDate = { dataLocal ->
  def dataString = dataLocal.toString();
  imprimir "Data local : $dataString"
  def data;
  dataString = dataString.replaceAll(/\W/,'')
  if (dataString.length().equals(6)) dataString += '01'
  try {
    dataString.replaceAll(/(\d{4}).*(\d{2}).*(\d{2})/) { tudo, ano, mes, dia -> data = Datas.data(ano.toInteger(), mes.toInteger(), dia.toInteger()) }
    return data
  } catch (ignore) {
    suspender 'O valor ${valor} não pode ser convertido para uma data válida'
  }
}

def quantidadeDias(int mes, int ano) {
  Date data = Datas.data(ano, mes, 1)
  Calendar calendar = Calendar.getInstance();
  calendar.setTime(data);
  return calendar.getActualMaximum(Calendar.DAY_OF_MONTH);  
}

def finalMes = { data ->
  return Datas.data(data.ano, data.mes, quantidadeDias(data.mes, data.ano))
}

def indicativoTipoFolha = { String tipo, String subTipo ->
  ind_tipo = 6
  switch(tipo) {            
    case "MENSAL": 
    ind_tipo = 1
    break;
    case "DECIMO_TERCEIRO_SALARIO": 
    ind_tipo = 2
    break;
    case "FERIAS": 
    ind_tipo = 3    
    break;
  }
  
  if(subTipo == "COMPLEMENTAR"){
    switch(tipo) {            
      case "MENSAL": 
      ind_tipo = 4
      break;
      case "DECIMO_TERCEIRO_SALARIO": 
      ind_tipo = 5
      break;
    }
  } else if(subTipo == "ADIANTAMENTO"){
    ind_tipo = 6
  }
  
  return ind_tipo
}

def indicativoRubrica = { String tipo ->
  ind_tipo = "O"
  switch(tipo) {            
    case "DESCONTO": 
      ind_tipo = "D"
      break;
    case "VENCIMENTO": 
      ind_tipo = "P" 
      break;
    case "INFORMATIVO_MENOS":
      ind_tipo = "D" 
      break;
  }
  
  return ind_tipo
}

/*
Indicador de Base de Cálculo para o
Imposto de Renda – Pessoas Física:
1 – base de cálculo salário mensal
2 – base de cálculo 13º Salário
3 – não é base de cálculo
9 – outras bases de cálculo
*/
def indicativoIRRF = { composicoesBases, codigoEvento, classificacaoEvento, tipoEvento ->
  ind_tipo = "3"
  composicoesBases = composicoesBases.findAll{it.codigoEvento.toString() == codigoEvento.toString()}    
  if(composicoesBases.findAll{it.classificacaoBaseCalculo == 'IRRF'}.size() > 0 ||
     composicoesBases.findAll{it.classificacaoBaseCalculo == 'IRRF_FERIAS_RESCISAO'}.size() > 0 ||
     composicoesBases.findAll{it.classificacaoBaseCalculo == 'IRRF_FERIAS'}.size() > 0){
    ind_tipo = "1"
  }else if(composicoesBases.findAll{it.classificacaoBaseCalculo == 'IRRF_13_SALARIO'}.size() > 0){
    ind_tipo = "2"
  }else{
    if(composicoesBases.size() > 0){
      ind_tipo = "9"
    }else{
      ind_tipo = "3"
    }
  }  
  return ind_tipo
}

/*
Indicador de Base de Cálculo para a
Previdência Social:
1 – base de calculo do Salário de
Contribuição mensal
2 – base de cálculo do 13º salário
3 – refere-se a valor descontado do
segurado
4 – refere-se a valor pago de
Salário Família
5 – base de cálculo do SalárioMaternidade
6 – base de cálculo exclusiva FGTS
7 – reduções da base de cálculo 
8 – não é base de cálculo
9 – outras bases de cálculo 
*/
def indicativoPS = { composicoesBases, codigoEvento, classificacaoEvento, tipoEvento ->
  ind_tipo = "8"
  composicoesBases = composicoesBases.findAll{it.codigoEvento.toString() == codigoEvento.toString()}    
  if(!['INSS13SAL','INSS','SALFAMCEL','ABATSALM','INSSSOBHAUXMATNPAG','ABATSALM13'].contains(classificacaoEvento)){
    if(composicoesBases.findAll{it.classificacaoBaseCalculo == 'INSS'}.size() > 0){
      if(tipoEvento == "DESCONTO"){
        ind_tipo = "7"
      }else{
        ind_tipo = "1"
      }
    }else if(composicoesBases.findAll{it.classificacaoBaseCalculo == 'INSS_13_SALARIO'}.size() > 0){
      if(tipoEvento == "DESCONTO"){
        ind_tipo = "7"
      }else{
        ind_tipo = "2"
      }
    }else if(composicoesBases.findAll{it.classificacaoBaseCalculo == 'FGTS'}.size() > 0 || composicoesBases.findAll{it.classificacaoBaseCalculo == 'FGTS_13_SALARIO'}.size() > 0 || composicoesBases.findAll{it.classificacaoBaseCalculo == 'FGTS_AVISO_PREVIO'}.size() > 0){    	
      ind_tipo = "6"
    }else{
      if(composicoesBases.size() > 0){
        ind_tipo = "9"
      }else{
        ind_tipo = "8"
      }
    }
  }else if(['INSS','INSS13SAL','INSSSOBHAUXMATNPAG'].contains(classificacaoEvento)){
    ind_tipo = "3"
  }else if(['SALFAMCEL'].contains(classificacaoEvento)){
    ind_tipo = "4"
  }
  return ind_tipo
}

def baseIRRF = { composicoesBases ->  
  composicoesBases = composicoesBases.findAll{['IRRF_OUTRAS_EMPRESAS','IRRF_OUTRAS_EMP_13_SAL','IRRF','IRRF_13_SALARIO','IRRF_FERIAS_RESCISAO', 'IRRF_FERIAS'].contains(it.classificacaoBaseCalculo)}
  return composicoesBases.valor.sum()  
}

def basePS = { composicoesBases ->
  composicoesBases = composicoesBases.findAll{['INSS_OUTRAS_EMPRESAS','INSS_OUTRAS_EMP_13_SAL','INSS_FERIAS','INSS_13_SALARIO','INSS'].contains(it.classificacaoBaseCalculo)}
  return composicoesBases.valor.sum()  
}

def ocorrencia = { classificacao, duploVinculo ->  
  OCORRENCIA = [     
    NUNCA_EXPOSTO_AGENTES_NOCIVOS : "01",
    EXPOSTO_ALGUMA_VEZ : "01",
    EXPOSTO_APOSENTADORIA_15_ANOS : "02",
    EXPOSTO_APOSENTADORIA_20_ANOS : "03",
    EXPOSTO_APOSENTADORIA_25_ANOS : "04"
  ]
  if(duploVinculo){
    OCORRENCIA = [
      NUNCA_EXPOSTO_AGENTES_NOCIVOS : "05",
      EXPOSTO_ALGUMA_VEZ : "05",
      EXPOSTO_APOSENTADORIA_15_ANOS : "06",
      EXPOSTO_APOSENTADORIA_20_ANOS : "07",
      EXPOSTO_APOSENTADORIA_25_ANOS : "08"
    ]
  }
  
  return OCORRENCIA[classificacao]
}

def isNull = { value ->
  if ( value == null ) return '';
  if ( ! value ) return '';
  return value.toString()
}

exportar(
  getIdMatricula : getIdMatricula, 
  addLinha : addLinha, 
  removeAcentos : removeAcentos, 
  parseDouble : parseDouble, 
  parseBigDecimal : parseBigDecimal,
  valorString : valorString,         
  formataCpf : formataCpf, 
  formataCnpj : formataCnpj,
  localDateToDate : localDateToDate      ,
  finalMes : finalMes,
  indicativoTipoFolha : indicativoTipoFolha,
  indicativoRubrica : indicativoRubrica,
  indicativoIRRF : indicativoIRRF,
  indicativoPS : indicativoPS,
  baseIRRF : baseIRRF,
  basePS : basePS,
  ocorrencia : ocorrencia,
  isNull : isNull
)




