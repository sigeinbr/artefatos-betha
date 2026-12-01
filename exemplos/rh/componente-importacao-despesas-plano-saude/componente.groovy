/**
* Alterado por José Paulo Zanardo Marciano: RH-7349 
*
*/

String encode = 'utf-8';

def TipoRegistro = [
  MENSALIDADE   : "MENSALIDADE",
  ADESAO        : "ADESAO",
  PROCEDIMENTO 	: "PROCEDIMENTO",
  PROCEDIMENTOS	: "PROCEDIMENTOS"
]

def criar = { conteudo, tipo, semErros = true ->
  String mensagemConfirmacao = '';
  def importadoComSucesso = false;
  try {

    if ( tipo == TipoRegistro.PROCEDIMENTO ){
      mensagemConfirmacao = Dados.rh.v1.importarProcedimentoMedico.importar(conteudo: conteudo);
      importadoComSucesso = verificaSucesso(conteudo,mensagemConfirmacao, tipo, semErros);
    } else{
      mensagemConfirmacao = Dados.rh.v1.importarDespesaPlanoSaude.importar(conteudo: conteudo);
      importadoComSucesso = verificaSucesso(conteudo, mensagemConfirmacao,tipo, semErros);
    }       
    
    return importadoComSucesso;
  } catch (e) {
    mensagem("$e")
    return false;
  }
}

public mensagem(String msg) {
  String mensagemErro = ''
  try {
    String mensagemTratada = removeUltimoCaractere(msg.replaceAll(/.*"detail":/, '')).toString();
    def objetoMensagem = JSON.ler(mensagemTratada);
    objetoMensagem.each { entry, value -> mensagemErro = "Não foi possível realizar a importação de despesas de planos de saúde. Motivo : $value" }
    imprimir mensagemErro
  } catch (ignore) {
    mensagemErro = "Registro não importado. Motivo : $msg"
    imprimir mensagemErro
    
  }
  Notificacao.nova(mensagemErro).para(usuario.id).enviar() 
}

def verificaSucesso(conteudo, mensagemConfirmacao, tipo, semErros) {
  def objetoMensagem = JSON.ler(mensagemConfirmacao.toString())?."Motivo";
  
  if (!!objetoMensagem) {
   
    if(!semErros) imprimir "Não foi possível realizar a importação de $tipo. Motivo: "+ objetoMensagem + " Conteúdo: " + JSON.escrever(conteudo);
   
    return false;
  }

  return true;
      
}

def removeUltimoCaractere(String s) {
  return (s == null || s.length() == 0)
  ? null
  : (s.substring(0, s.length() - 1));
}


def localDateToLocalDateTime = { d ->
  if (d == null || d.trim().length() == 0) return null;
  return "${d}T01:01:00".toString()
}

def validaData = { value ->
  return (value ==~ /\d{4}-\d{2}-\d{2}T01:01:00/)
}

def getValor = { def valor, range, removerZeros = false ->
  if ( range instanceof java.lang.Integer ){
    return posicao(valor, range,  removerZeros )
  }
  
  if (removerZeros) {
    return removerZerosEsquerda(valor.substring(range[0] - 1, range.last()))
  }
  
  return valor.substring(range[0] - 1, range.last())
}

def parseValor = { def value ->
  try {
    String valor = value.toString()
    if (valor.contains('.') || valor.contains(',')) return Double.parseDouble(valor.replaceAll(/\,/, '.')).round(2)
    
    String valorInteiro = valor[0..-3]
    String valorDecimal = valor[-2..-1]
    
    String valorNovo = valorInteiro.concat('.').concat(valorDecimal)
    
    return Double.parseDouble(valorNovo).round(2)
  } catch (e) {
    suspender "Não foi possível converter $value para um valor numérico! $e";
  }
}

static def removerZerosEsquerda(String valor) {
  boolean encontrouDiferenteZero = false;
  String resultado = ''
  for (caracter in valor) {
    if (caracter != '0' || encontrouDiferenteZero) {
      resultado += caracter
      encontrouDiferenteZero = true;
    }
  }
  return resultado
  
}

def converteCompetenciaArquivo = { String valor ->
  String ano = valor[2..-1]
  String mes = valor[0..1]
  return ano.concat('-').concat(mes)
}

def tipoProcedimento = { def tipo ->
  if ( ! Numeros.ehNumero(tipo.toString())) return tipo;
  //1– Consultas 2– Exames 3– Fisioterapias 4–Proced.Ambulatoriais
  def Tipos = ["1": "Consultas",
               "2": "Exames",
               "3": "Fisioterapias",
               "4": "Proced.Ambulatoriais"]
  
  return Tipos[tipo.toString()] ?: "Outros"
}

def converteDataFormatadaParaLocalDate = {value ->
  if (!Datas.ehData(value)) {
    suspender "O valor $value não é uma data válida!"
  }
  String ano = value[6..9]
  String mes = value[3..4]
  String dia = value[0..1]
  
  return ano.concat('-').concat(mes).concat('-').concat(dia)
}


def parse = { String valor, String descricao ->
  try{
    return JSON.ler(valor)
  }catch(e){
    suspender "Não foi possível ler o valor $valor referente a $descricao"
  }
}

def posicao( campos, posicaoNaLinha, removerZeros = false ){
  try {
    def value = campos.getAt(posicaoNaLinha - 1)
    
    if (removerZeros) {
      value = removerZerosEsquerda(value)
    }
    
    return value
  } catch (ignore) {
    imprimir "Não foi possível retornar o campo posição ${posicaoNaLinha - 1} no registros ${campos.join('|')}"
  }
}

def getPlanoSaude = { long idConfiguracao ->
  def fonteConfiguracaoPlanoSaude = Dados.rh.v1.configuracaoPlanoSaude;
  
  def dados = fonteConfiguracaoPlanoSaude.busca(valorPadrao : false, primeiro : true, criterio: "id = $idConfiguracao",campos: "descricao, empresa(cnpj, numeroAns)")
  
  return [ descricao : dados.descricao, cnpj : dados.empresa.cnpj, numeroAns : dados.empresa.numeroAns ]
  
}

def mensagemUsuario = { boolean semErros ->
  String mensagem = "Importação de despesas de planos de saúde realizada com sucesso!"
  if ( semErros ){
    mensagem += "  Todos os registros foram importados."
  }else{
    mensagem += "  Alguns registros não foram importados. Veja mais detalhes no log de execução de scripts!"
  }
  Notificacao.nova(mensagem).para(usuario.id).link('#', 'Ok', 'Ok'  ).enviar()
}


exportar(criar : criar,
         encode : encode,
         getValor : getValor,
         parseValor : parseValor,
         validaData : validaData,
         parse : parse,
         mensagemUsuario : mensagemUsuario,
         tipoProcedimento : tipoProcedimento,
         getPlanoSaude : getPlanoSaude,
         converteDataFormatadaParaLocalDate : converteDataFormatadaParaLocalDate,
         localDateToLocalDateTime : localDateToLocalDateTime,
         converteCompetenciaArquivo : converteCompetenciaArquivo,
         TipoRegistro : TipoRegistro)

