fontePessoaFisica = Dados.pessoal.v1.pessoaFisica;
fonteFonteGenerica = Dados.folha.v1.fonteGenerica;
fontePessoaFisicaIntegracao = Dados.'folha-minhafolha'.v1.pessoaFisicaIntegracao;

removeNulls = importar("utils_object").removeNulls

arquivoParametro = parametros.arquivo.valor
somenteRelatorio = parametros.somenteRelatorio.selecionado.valor.toString().toBoolean()
descartarImportacoesAnteriores = parametros.descartarImportacoesAnteriores.selecionado.valor.toString().toBoolean()

def Situacao = [ NAO_IMPORTADA : 'NAO_IMPORTADA', IMPORTADA : 'IMPORTADA', TODAS : 'TODAS']

if (descartarImportacoesAnteriores) descartarImportacoesAnterioresDoRelatorio();

arquivo = Arquivo.ler(arquivoParametro, 'txt')

// Inicia a exportação das marcações
marcacoes = []
while (arquivo.contemProximaLinha()) {
  String linha = arquivo.lerLinha()
  
  def numeroLivroregistroObito = linha.substring(0,6)
  def numeroFolhalivroregistroObito = linha.substring(6,11)
  def numeroTermoObito = linha.substring(11,21)
  def dataLavraturaCertidaoObito = linha.substring(21,29)
  def numeroBenefícioINSS = linha.substring(29,39)
  def nomeFalecido  = linha.substring(39,115)
  def nomeMae = linha.substring(115,147)
  def dataNascimento = linha.substring(147,155)
  def dataObito = linha.substring(155,163)
  def cpf = linha.substring(163,174)
  def nit = linha.substring(174,185)
  def tipoIdentificacaoCartorio = linha.substring(185,186)
  def identificacaoCartorio = linha.substring(186,200)
  
  def idPessoa = getIdPessoa(cpf)
  
  if ( idPessoa == null ){
    imprimir "Pessoa física com o CPF '${cpf}' não encontrada."
  }else {
    def pessoa = buscaPessoa(idPessoa)
    
    if ( pessoa == null ) continue;    
    
    if ( pessoa.certidoes.findAll{ it.tipo.equals('OBITO') }.size() > 0 ){
      imprimir "Já existe uma certidão de óbito cadastrada para a pessoa '${nomeFalecido}'."
    }else{
      
      List certidoes = getCertidoes(pessoa.certidoes);
      
      Object obito = [
        tipo : "OBITO",
        numeroDocumento : numeroTermoObito,
        numeroLivro : numeroLivroregistroObito,
        numeroFolha: numeroFolhalivroregistroObito,
        dataDocumento: parseData(dataObito),
        cartorio: identificacaoCartorio,
        modelo: "ANTIGO",
        principal: false
      ]
      
      certidoes.push(obito)
      
      def content = [id : idPessoa, certidoes : certidoes ]
      boolean isAtualizado = true
      String situacaoCertidao = Situacao.NAO_IMPORTADA 
      if( ! somenteRelatorio ){
        isAtualizado = atualiza(idPessoa, content)
        situacaoCertidao = Situacao.IMPORTADA 
      }
      
      if ( isAtualizado ){
        Object registroRelatorio = [
          idPessoa : idPessoa,
          nome : pessoa.nome,
          cpf : pessoa.cpf,
          dataNascimento : Datas.formatar(pessoa.dataNascimento, 'yyyy-MM-dd') ,
          numeroDocumento : numeroTermoObito,
          numeroLivro : numeroLivroregistroObito,
          numeroFolha: numeroFolhalivroregistroObito,
          dataDocumento: parseData(dataObito),
          cartorio: identificacaoCartorio,
          modelo: "ANTIGO",
          situacao : situacaoCertidao
        ]
        
        Object registro = [ tipoRegistro : 'SISOBI' , identificador : dataObito , conteudo : JSON.escrever(registroRelatorio) ] 
        
        fonteFonteGenerica.importa(conteudo : registro);
      }
      
    }    
  }
}


def toDate (String valor){
  def dataString = valor.toString();
  def data;
  dataString = dataString.replaceAll(/\W/,'')
  if (dataString.length().equals(6)) dataString += '01'
  try {
    dataString.replaceAll(/(\d{4}).*(\d{2}).*(\d{2})/) { tudo, ano, mes, dia -> data = Datas.data(ano.toInteger(), mes.toInteger(), dia.toInteger()) }
    return data
  } catch (ignore) {
    imprimir "O valor '${valor}' não pôde ser convertido em uma data válida."
    return null
  }
}

def parseData(String d){
  def date = toDate(d)
  
  return date.formatar('yyyy-MM-dd')
  
}


def atualiza(long idPessoa, conteudo){
  try{
    fontePessoaFisicaIntegracao.atualizar(conteudo: conteudo, parametros:["id":idPessoa])
    return true
  }catch(e){
    imprimir "Não foi possível inserir a certidão. Motivo: $e"
    return false
  }
}

def buscaPessoa(long idPessoa){
  imprimir "Buscando dados da pessoa física com o ID: $idPessoa"
  return fontePessoaFisicaIntegracao.buscar(campos: "id, nome, cpf, dataNascimento, certidoes", parametros:["id":idPessoa]).find()
}

def getIdPessoa(String cpfPessoa){
  String filtroPessoaFisica = "cpf = '${cpfPessoa}'"
  
  return fontePessoaFisica.busca(primeiro: true, criterio: filtroPessoaFisica,campos: "id, cpf")?.id
}

def getCertidoes(c) {
  List certidoes = []
  LinkedHashMap certidao = [:]
  c.each { el ->
    el.each { k, v -> certidao[k] = converteDataDocumento(v) }
    certidoes.add(removeNulls(certidao))
    certidao = [:]    
  }
  return certidoes
}

def converteDataDocumento(value) {
  return value instanceof Date ? Datas.formatar(value, 'yyyy-MM-dd') : value
}

def descartarImportacoesAnterioresDoRelatorio(){
  fonteFonteGenerica.busca(criterio: "tipoRegistro = 'SISOBI'").each{ el ->
    fonteFonteGenerica.exclui(parametros : [ id : el.id ] )
  }  
}