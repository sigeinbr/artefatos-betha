fonteMatriculas = Dados.pessoal.v2.matriculas;
fonteVerba = Dados.rh.v1.verbaEmprestimo;
fonteBancos = Dados.pessoal.v1.bancos;
fonteEmprestimos = Dados.rh.v1.emprestimos;
def Emprestimos = importar("importacao_emprestimos_econsignado_v2");
Datas.configurar([usarCorrecaoCalculo: true])
arquivoErros = Arquivo.novo('erros.txt', 'txt', [encoding: 'iso-8859-1'])
arquivo = Arquivo.ler(parametros.arquivo.valor, "txt")
json = lerArquivoTexto(arquivo)
erros = []
eConsignadoEmprestimos = lerJsonSimples(json)
emprestimosAgrupadosPorCodigoEsocialMatricula = eConsignadoEmprestimos.groupBy{ it["matricula"]}
codigosConcessoraArquivo = eConsignadoEmprestimos.collect{ it["ifConcessora.codigo"] }
codigosEsocialArquivo = eConsignadoEmprestimos.collect{ it.matricula }

matriculasEncontradasPorCodigo = []

for (codigoEsocial in codigosEsocialArquivo.collate(25)){
  filtroMatriculas = "eSocial in ('${codigoEsocial.join("', '")}')"
  matriculasEncontradasPorCodigo.addAll(fonteMatriculas.busca(criterio: filtroMatriculas, campos: "tipo,situacao,codigoMatricula(contrato, numero),id, eSocial, pessoa(cpf)"))
}

camposIgnoradosValidacaoNulidades = ["qtdEscrituracoes", "qtdPagamentos"]
validaNulidadeCampos(eConsignadoEmprestimos,camposIgnoradosValidacaoNulidades)
validaCodigosEsocial(codigosEsocialArquivo, matriculasEncontradasPorCodigo)
validaCpfsCodigoEsocial(emprestimosAgrupadosPorCodigoEsocialMatricula, matriculasEncontradasPorCodigo)

verbasEncontradas = [:]
encontraVerbasEconsignado(codigosConcessoraArquivo, verbasEncontradas)

matriculasBetha = matriculasEncontradasPorCodigo.collectEntries { [(it.eSocial): it] };
  
  competenciasEconsignado = eConsignadoEmprestimos.collect{formatarData(it.competencia, "yyyy-MM")}.unique()
/* optado pela não validação
if(competenciasEconsignado.size() > 1){
erros << "Deve-se importar apenas uma competência por arquivo."
}*/

if(erros.size() > 0){
  mensagemErro = erros.join(" ")
  Notificacao.nova(mensagemErro).para(usuario.id).enviar()
  
}

//INICIO IMPORTACAO
semErros = [erro: erros.size() == 0, mensagem: ''];

if(erros.size() == 0){
  def nomeArquivo = parametros.arquivo;
  
  def arquivo = Arquivo.ler(nomeArquivo, 'txt', [encoding: 'utf-8']);
  
  int posicao = 0;
  
  matriculasInvalidas = eConsignadoEmprestimos.findAll{matriculaDemitida(matriculasBetha[it.matricula])}
  matriculasValidas = eConsignadoEmprestimos.findAll{ !(it.matricula in matriculasInvalidas.matricula)}
  tamanhoTotalArquivo = matriculasValidas.size()
  semErros = [erro:matriculasInvalidas.size() == 0, mensagem: ''];
  
  
  for (linha in matriculasValidas){
    posicao++;
    
    verbaEconsignadoBanco = verbasEncontradas["${linha["ifConcessora.codigo"]}"]
    
    def financiadorArquivo = verbaEconsignadoBanco.financiador.id;
    
    def matricula = matriculasBetha[linha.matricula]
    
    def numeroContratoArquivo = vazioParaNull(linha.contrato)
    
    emprestimo = [
      matricula         					: [id: matricula.id],
      pessoaJuridica    					: [id: financiadorArquivo],
      verba 								: [id: verbaEconsignadoBanco.id ],
      dataInicial       					: formatarData(linha.dataInicioContrato,"yyyy-MM-dd"),
      dataInicioDesconto					: formatarData(linha.competenciaInicioDesconto, "yyyy-MM"),
      dataFinal							: formatarData(linha.dataFimContrato,"yyyy-MM-dd") ?: "",
      vigenciaParcela 					: formatarData(linha.competencia, "yyyy-MM"),
      valorSolicitado						: linha.valorLiberado,
      valorParcela 						: linha.valorParcela,
      quantidadePagamentosLancadosEsocial : linha.qtdEscrituracoes ?: 0,
      quantidadePagamentosRecolhidosCEF 	: linha.qtdPagamentos ?: 0,
      numeroContrato    					: numeroContratoArquivo,
      valorTotal        					: linha.valorEmprestimo,
      numeroParcelas    					: linha.totalParcelas.toString().toInteger(),
      residuo           					: "ULTIMA_PARCELA",
      valorLiberadoAoTrabalhador			: linha.valorLiberado,
      situacao							: "EM_ANDAMENTO",
      tipo 								: "EMPRESTIMOS",
      econsignado 						: true,
      codigoMatricula						: matricula.codigoMatricula,
      ultimaLinhaArquivo					: posicao == tamanhoTotalArquivo ? true : false
    ]
    println emprestimo
    importacaoEmprestimo = Emprestimos.criar(emprestimo, "EMPRESTIMO")
    println "Sem Erros 1:"+semErros
    if (!importacaoEmprestimo.erro){
      semErros = importacaoEmprestimo
    }
    
    
  }
  
}

Emprestimos.mensagemUsuario(semErros.erro)
if(!semErros.erro) erros << semErros.mensagem

percorrer(erros){ item ->
  arquivoErros.escrever(item)
  arquivoErros.novaLinha()
}	
Resultado.arquivo(arquivoErros)
//FIM IMPORTACAO
def getValorParcela(valorTotal, quantidadeParcelas) {
  
  Double valorReal = valorTotal / quantidadeParcelas;
  Double valorArredondado = valorReal.trunc(2)
  Double valorResidual = valorReal - valorArredondado
  return [
    valor        : valorArredondado,
    valorResidual: valorResidual
  ]
}

def vazioParaNull(value){
  if ( ! value ) return null;
  if ( value.toString() == 'null' ) return null;
  if ( value.toString().trim().length() == 0 ) return null;
  return value
  
}

def formatarData (data, formato){
  try {
    data = paraData(data)
    return data.formatar(formato)
  } catch (Exception e) {
    return null
  }
}


def paraData(valor) {
  if (valor instanceof java.util.Date) return valor
  
  def dataString = valor.toString().trim()
  def data
  
  try {
    if (dataString ==~ /\d{2}\/\d{2}\/\d{4}/) {
      def partes = dataString.split('/')
      def dia = partes[0].toInteger()
      def mes = partes[1].toInteger()
      def ano = partes[2].toInteger()
      data = Datas.data(ano, mes, dia)
      
    } else if (dataString ==~ /\d{2}\/\d{4}/) {
      def partes = dataString.split('/')
      def mes = partes[0].toInteger()
      def ano = partes[1].toInteger()
      data = Datas.data(ano, mes, 1)
      
    } else {
      dataString = dataString.replaceAll(/\D/, '')
      if (dataString.length() == 6) dataString += '01'
      if (dataString.length() == 8) {
        def ano = dataString[0..3].toInteger()
        def mes = dataString[4..5].toInteger()
        def dia = dataString[6..7].toInteger()
        data = Datas.data(ano, mes, dia)
      } else if (dataString == "") {
        data = ""
      } else {
        suspender "Formato de data inválido: ${dataString}"
      }
    }
    
    return data
  } catch (e) {
    suspender "O valor '${valor}' não pode ser convertido para uma data válida: ${e.message}"
  }
}

def lerJsonSimples(String jsonArrayString) {
  
  String compact = jsonArrayString.replaceAll(/\s/, '')
  
  String content = compact.substring(1, compact.length() - 1)
  
  if (content.isEmpty()) return ''
  
  String[] objects = content.split(/},\{/)
  
  def result = []
  objects.each { obj ->
    def fullJson = obj.startsWith('{') ? obj : '{' + obj
    fullJson = fullJson.endsWith('}') ? fullJson : fullJson + '}'
    result << JSON.ler(fullJson)
  }     
  return result
  
}

def lerArquivoTexto(arquivo){
  conteudoCompleto = ''
  
  while (arquivo.contemProximaLinha()) {
    linha = arquivo.lerLinha()
    
    conteudoCompleto += linha + '\n'
  }
  
  conteudoCompleto = conteudoCompleto.trim()
  return conteudoCompleto
}

def validaCodigosEsocial(codigosEsocial, matriculasEncontradasPorCodigo){
  codigosEsocialNaoEncontrados = codigosEsocial.findAll{!(it in matriculasEncontradasPorCodigo.eSocial)}
  
  if(codigosEsocialNaoEncontrados) {
    erros << "O(s) código(s) eSocial: ${codigosEsocialNaoEncontrados.join(", ")} referente(s) ao campo matrícula existente(s) no arquivo não pertence(m) a nenhuma matrícula do sistema Folha."
    
  }
  
}

def preencherComZeros(numero, caracteres){
  if (numero instanceof String){
    return numero.padLeft(caracteres, '0')
  }
  return numero.toString().padLeft(caracteres, '0')
}


def encontraVerbasEconsignado(codigosConcessoraArquivo, verbasEncontradas = [:]){
  dadosBancos = []
  
  codigosConcessoraArquivo.each{codigoConcessora -> 
    bancoEncontrado = fonteBancos.busca(criterio: "numeroBanco = '${preencherComZeros(codigoConcessora, 3)}'", primeiro:true)
    if(!bancoEncontrado){
      erros << "Não foi encontrado um banco com o número ${codigoConcessora} correpondente ao campo ifConcessora.codigo do arquivo. Necessário cadastrar um banco com esse número e verba eConsignado válida."
    }
    
    verbaEconsignadoBanco = fonteVerba.busca(criterio: "econsignado = true and banco = ${bancoEncontrado.id}", primeiro: true) 
    if(!verbaEconsignadoBanco && bancoEncontrado){
      erros << "Necessário cadastrar Verba eConsignado para o Banco de número: ${bancoEncontrado.numeroBanco}."
    }
    
    verbasEncontradas["${codigoConcessora}"] = verbaEconsignadoBanco
    
    
  }
}

def validaNulidadeCampos (arquivoEmprestimoVerificado, camposIgnorados){
  nulidades = [:]
  arquivoEmprestimoVerificado.eachWithIndex{ linhaArquivoEmprestimos, indice ->
    
    linhaArquivoEmprestimos.each { key, value ->
      if (!value && !(key in camposIgnorados) ) {
        if (nulidades[indice + 1]){
          nulidades[indice + 1] << key
        } else {
          nulidades[indice + 1] = [key]
        }
        
        
      }
    }
  }
  nulidades.each{ item, camposNulos ->
    erros << "O empréstimo na posição ${item} do arquivo contém os seguintes campos não preenchidos: '${camposNulos.join("', '")}'. Por favor, verifique e preencha os campos obrigatórios."
  } 
  
}

def matriculaDemitida (matricula){
  if (matricula.situacao == "DEMITIDO"){
    mensagemMatriculaDemitida = "A matricula ${ "${matricula.codigoMatricula.numero}${matricula.codigoMatricula.contrato ? "/${matricula.codigoMatricula.contrato}":""}" } está demitida e não serão importados empréstimos para ela."
    Notificacao.nova(mensagemMatriculaDemitida).para(usuario.id).enviar()
    imprimir mensagemMatriculaDemitida
    return true
  }
  return false
}

def validaCpfsCodigoEsocial(emprestimosAgrupadosPorCodigoEsocialMatricula, matriculasEncontradasPorCodigo){
  matriculasEncontradasPorCodigo.each{ matriculaEncontrada -> 
    emprestimosAgrupadosPorCodigoEsocialMatricula[matriculaEncontrada.eSocial].each{ it ->
      if(preencherComZeros(it.cpf, 11) != preencherComZeros(matriculaEncontrada.pessoa.cpf, 11)){
        erros << "O CPF ${it.cpf} do arquivo não corresponde ao cpf da matrícula com código eSocial ${matriculaEncontrada.eSocial} correspondente."
        
      } 
      
    }
    
  }
  
}
