	def Emprestimos = importar("importacao_emprestimos")

Datas.configurar([usarCorrecaoCalculo: true])

boolean pularPrimeiraLinha = true;
boolean utilizaDelimitador = true;
String delimitador = /\|/
boolean removerZerosEsquerdaNumCarteira = true;

def financiador = 2
def matricula = 3
def contrato = 4
def dataEmprestimo = 5
def competenciaInicio = 6
def quantidadeParcelas = 7
def valorEmprestimo = 8
def situacao = 9
/*def verba = 10*/
def residuo = 10

def getValor = Emprestimos.getValor

def nomeArquivo = parametros.arquivo;
def arquivo = Arquivo.ler(nomeArquivo, 'txt', [encoding: 'utf-8']);

def financiadorParametro = parametros.financiador.valor

boolean semErros = true;
int posicao = 0;
while (arquivo.contemProximaLinha()) {
  posicao++;
  if (pularPrimeiraLinha && posicao == 1) pularLinha(arquivo)
  
  String linha = arquivo.lerLinha().toString()
  List dados = linha.split(delimitador);
  
  

  boolean importarRegistro = true;
  
  def residuoParametro = parametros.residuo.valor;
  def residuoArquivo = getValor(dados, residuo);
  if(vazioParaNull(residuoParametro) && vazioParaNull(residuoArquivo)){
    if(residuoParametro.toString() != residuoArquivo.toString()){
      imprimir "Resíduo do arquivo não confere com o resíduo informado no parâmetro da importação!";
      Notificacao.nova("Resíduo do arquivo não confere com o resíduo informado no parâmetro da importação!").para(usuario.id).enviar()
      importarRegistro = false; 
      semErros = false;
    }
  
  
  }
  
  def financiadorArquivo = getFinanciador(getValor(dados, financiador));
  
  if ( vazioParaNull(financiadorParametro) && vazioParaNull(financiadorArquivo) ){    
    if ( financiadorParametro.toString() != financiadorArquivo.toString() ){
      imprimir "Financiador do arquivo não confere com financiador informado no parâmetro da importação!";
      Notificacao.nova("Financiador do arquivo não confere com financiador informado no parâmetro da importação!").para(usuario.id).enviar()
      importarRegistro = false; 
      semErros = false;
    }
  }else{
    if ( ! vazioParaNull(financiadorArquivo)  && vazioParaNull(financiadorParametro) ){
      financiadorArquivo = financiadorParametro
    }else{
      if ( ! vazioParaNull(financiadorArquivo) ){
        imprimir "Não foi encontrado um financiador no arquivo"
        Notificacao.nova("Não foi encontrado um financiador no arquivo").para(usuario.id).enviar()
        importarRegistro = false;
        semErros = false;
      }
      
    }
  }
  
  def matriculaArquivo = getMatricula(getValor(dados, matricula));
                                      
  if ( ! matriculaArquivo ){
    imprimir "Matrícula ${getValor(dados, matricula)} não encontrada!"
    Notificacao.nova("Matrícula ${getValor(dados, matricula)} não encontrada!").para(usuario.id).enviar()
    importarRegistro = false;
    semErros = false;
  }
  
  
  def numeroContratoArquivo = vazioParaNull(getValor(dados, contrato))
  
  if ( verificaEmprestimoExistente(matriculaArquivo, financiadorArquivo, getValor(dados, dataEmprestimo), numeroContratoArquivo )){
    imprimir "Já existe um empréstimo para esta matrícula com os mesmos critérios"
    Notificacao.nova("Já existe um empréstimo para esta matrícula com os mesmos critérios").para(usuario.id).enviar()
    importarRegistro = false;
    semErros = false;
  }
 
                     
  imprimir importarRegistro
  
  if ( importarRegistro ){
   
    
    Object emprestimo = [
      matricula         : [id: getMatricula(getValor(dados, matricula).toString())],
      pessoaJuridica    : [id: financiadorArquivo ],
      dataInicial       : getValor(dados, dataEmprestimo),
      dataInicioDesconto: getValor(dados, competenciaInicio),
      numeroContrato    : numeroContratoArquivo,
      valorTotal        : Emprestimos.parseValor(getValor(dados, valorEmprestimo)),
      numeroParcelas    : getValor(dados, quantidadeParcelas).toString().toInteger(),
      residuo           : vazioParaNull(parametros.residuo.valor) ?: vazioParaNull(getValor(dados, residuo)) ?: "ULTIMA_PARCELA",
      situacao          : getSituacaoEmprestimo(getValor(dados, situacao)),      
      parcelas : []
    ]
    
    if ( parametros.verba.valor ){
      emprestimo['verba'] = [ id : parametros.verba.valor ]
    }
    
    List parcelas = geraParcelas(emprestimo.valorTotal, emprestimo.dataInicioDesconto, emprestimo.numeroParcelas, emprestimo.residuo)
    emprestimo['parcelas'] = parcelas;   
    
    
    imprimir JSON.escrever(emprestimo)
    
    semErros = Emprestimos.criar(emprestimo, "EMPRESTIMO", semErros)
    
  }    
}



def geraParcelas(valorTotal, competenciaInicial, quantidadeParcelas, residual) {
  List parcelas = []
  Double residuo = Double.valueOf(0)
  for (int i = 0; i < quantidadeParcelas; i++) {
    String competencia = Datas.adicionaMeses(paraData(competenciaInicial), i).formatar("yyyy-MM")
    Object parcela = getValorParcela(valorTotal, quantidadeParcelas)
    residuo += parcela.valorResidual
    parcelas.add([
      numero       : i + 1,
      dataParcela  : competencia,
      dataPagamento: null,
      valorParcela : parcela.valor,
      situacao: "PENDENTE"
    ])
  }
  if ( residual == "PRIMEIRA_PARCELA" ){
    parcelas[0]['valorParcela'] = parcelas[0].valorParcela + residuo.round(2)
  }else{
    parcelas[parcelas.size()-1]['valorParcela'] = parcelas[parcelas.size()-1].valorParcela + residuo.round(2)
  }
  return parcelas
  
}

def getValorParcela(valorTotal, quantidadeParcelas) {
  
  Double valorReal = valorTotal / quantidadeParcelas;
  Double valorArredondado = valorReal.trunc(2)
  Double valorResidual = valorReal - valorArredondado
  return [
    valor        : valorArredondado,
    valorResidual: valorResidual
  ]
}

def getSituacaoEmprestimo(String s){
  if ( ! s || s.trim() == "") return "EM_ANDAMENTO";
  return s;
}


def vazioParaNull(value){
    if ( ! value ) return null;
    if ( value.toString() == 'null' ) return null;
    if ( value.toString().trim().length() == 0 ) return null;
    return value

}


def verificaEmprestimoExistente(matricula, financiador, dataInicial, numeroContrato = null){
  def fonteEmprestimos = Dados.rh.v1.emprestimos;
  String filtro = "matricula.id = $matricula and dataInicial = $dataInicial"
  if ( numeroContrato ) filtro += " and numeroContrato = '$numeroContrato'"
  imprimir filtro
  def dadosEmprestimos = fonteEmprestimos.busca(campos: "id, pessoaJuridica(id)", criterio: filtro)
  
  if ( dadosEmprestimos.findAll{ e -> e.pessoaJuridica.id.toString() == financiador.toString() }.size() > 0 ) return true;
  return false;

}

def getFinanciador(cnpj) {
  def fontePessoaJuridica = Dados.pessoal.v1.pessoaJuridica;
  return fontePessoaJuridica.busca(criterio: "cnpj = '$cnpj'", campos: "id, cnpj", primeiro: true)?.id
}

def pularLinha(arquivo) {
  arquivo.lerLinha()
}

def getMatricula(String matricula) {
  def fonteMatriculas = Dados.pessoal.v1.matriculas;
  
  String numero = null
  String contrato = null
  matricula.replaceAll(/(\d*)\/(\d*)/) { all, n, c ->
    numero = n; contrato = c;
  }
  if (numero == null) numero = matricula;
  
  String filtroMatriculas = "codigoMatricula.numero = '$numero'"
  if (contrato) filtroMatriculas += " and codigoMatricula.contrato = '$contrato'"
  
  return fonteMatriculas.busca(criterio: filtroMatriculas, campos: "id", primeiro: true)?.id
  
}

def paraData(valor) {
  if (valor instanceof java.util.Date) return valor;
  def dataString = valor.toString();
  def data;
  dataString = dataString.replaceAll(/\W/, '').trim()
  if (dataString.length() == 6) dataString += '01'
  
  try {
    dataString.replaceAll(/(\d{4}).*(\d{2}).*(\d{2})/) { tudo, ano, mes, dia -> data = Datas.data(ano.toInteger(), mes.toInteger(), dia.toInteger()) }
    return data
  } catch (e) {
    suspender "O valor ${valor} não pode ser convertido para uma data válida ${e}"
  }
}

Emprestimos.mensagemUsuario(semErros)