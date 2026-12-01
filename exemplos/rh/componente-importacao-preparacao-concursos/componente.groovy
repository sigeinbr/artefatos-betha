String encode = 'utf-8';
String delimitador = '|';
def tipoComissaoAvaliacao = 'tipoComissaoAvaliacao';
def comissaoAvaliacao = 'comissaoAvaliacao';
def concurso = 'concurso';
def candidato = 'candidato';
def avaliacao = 'avaliacao';
def classificacao = 'classificacao';
def convocacao = 'convocacao';
def lista = [];

def criar = { conteudo, tipo, semErros = true ->
  imprimir JSON.escrever(conteudo)
  try {
    def mensagemConfirmacao
    mensagemConfirmacao = Servico(tipo).importarPreparacao(conteudo: conteudo);
    
    if(mensagemConfirmacao){            
      def objetoMensagem = JSON.ler(mensagemConfirmacao.toString()) 
      objetoMensagem.each{k, v -> 
        if (k.toString().toUpperCase().contains('MOTIVO')){
          imprimir "Não foi possível realizar a importação de $tipo. Motivo: "+ v
        }
      }
    }
  } catch (Exception ex) {   
    imprimir "NÃO FOI POSSÍVEL IMPORTAR O REGISTRO";
    imprimir mensagem("$ex", tipo);
  }
}

public mensagem(String message, tipo) {
  if (message != null) {
    def index = message.indexOf('{message=');
    def offSet = 9;
    if (index > 0) {
      return "Motivo: {" + message.substring(index + offSet)
    }
  }
  return message;
}

def verificaSucesso(conteudo, mensagemConfirmacao, tipo, semErros) {
  def objetoMensagem = JSON.ler(mensagemConfirmacao.toString())?."Motivo:";
  if (!!objetoMensagem) {
    return false;
  }
  return true;
      
}


public Servico(tipo) {
  switch (tipo) {
    case 'tipoComissaoAvaliacao':
    return Dados.rh.v1.importarPreparacaoTipoComissaoAvaliacao;
    break;
    case 'comissaoAvaliacao':
    return Dados.rh.v1.importarPreparacaoComissaoAvaliacao;
    break;
    case 'concurso':
    return Dados.rh.v1.importarPreparacaoConcursoProcessoSeletivo;
    break;
    case 'candidato':
    return Dados.rh.v1.importarPreparacaoCandidato;
    break;
    case 'avaliacao':
    return Dados.rh.v1.importarPreparacaoAvaliacaoCandidato;
    break;
    case 'classificacao':
    return Dados.rh.v1.importarPreparacaoClassificacaoCandidato;
    break;
    case 'convocacao':
    return Dados.rh.v1.importarPreparacaoConvocacao;
    break;
    default:
      suspender "Não foi possível encontrar uma fonte para importação de $tipo"
    break
  }
}

def getSize = { value, consideraString = true, k ->
  if ( value == null ) return 0;  
  if ( value.getClass().find{ it ==~ /.*ArrayList/ } ) return value.size();  
  if ( value.getClass().find{ it ==~ /.*LinkedHashMap/ } ) return value.size();  
  
  if(!consideraString && (value instanceof String)) {
      return 1
  }
  
  return value.toString().length()
                                                    
}

def removeNulls = { map, consideraString = true ->                                                     
    map.collectEntries { k, v -> [k, v instanceof Map ? owner.call(v, consideraString) : v]}           
            //.findAll { k, v -> ( v != null || v.size() > 0 ) }                      
            .findAll { k, v -> ( getSize(v, consideraString, k) > 0 ) }                                   
}  


def posicao = { campos, posicaoNaLinha, retornarNull = false, converterParaBoolean = false ->
  try {
    def value = campos.getAt(posicaoNaLinha - 1)
    if (converterParaBoolean) return value == "S";
    if (value.toString().trim().length() == 0 && retornarNull) return null;
    return value
  } catch (ignore) {
    imprimir "Não foi possível retornar o campo posição ${posicaoNaLinha - 1} no registros ${campos.join('|')}"
  }
}
  

def removeUltimoCaractere = {s = "" -> 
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

def podeCriarEnvio = { isArquivoCriado, arquivo, tipoRegistro, TipoRegistro ->
  return (isArquivoCriado && tipoRegistro == TipoRegistro.CONCURSO) || !arquivo.contemProximaLinha()
}


def TipoConvocacao = [
  AGUARDANDO_NOMEACAO     : "AGUARDANDO_NOMEACAO",
  NOMEADO                 : "NOMEADO",
  NAO_NOMEADO             : "NAO_NOMEADO",
  CANCELADO_NOMEACAO      : "CANCELADO_NOMEACAO",
  EMPOSSADO               : "EMPOSSADO",
  CANCELADO_POSSE         : "CANCELADO_POSSE",
  ADMITIDO                : "ADMITIDO",
  PRORROGAR_POSSE         : "PRORROGAR_POSSE",
  
  getConvocacoesAnteriores: { String tipo ->
    switch (tipo) {
      case ['AGUARDANDO_NOMEACAO']:
      return []
      break;
      case ['NOMEADO', 'NAO_NOMEADO', 'CANCELADO_NOMEACAO']:
      return ['AGUARDANDO_NOMEACAO']
      break;
      case ['EMPOSSADO']:
      return ['AGUARDANDO_NOMEACAO', 'NOMEADO']
      break;
      case ['ADMITIDO', 'CANCELADO_POSSE', 'PRORROGAR_POSSE']:
      return ['AGUARDANDO_NOMEACAO', 'NOMEADO', 'EMPOSSADO']
      break;
      default: return lista
    }
  }
]

def formatoDataIsValid = { data-> 
  if(data == null || data.trim().length() == 0) return true;
  data = data != null
  ? data.toString()
  : '';
  
  return data ==~ (/(19|20)\d{2}-(0[1-9]|1[0,1,2])-(0[1-9]|[12][0-9]|3[01])/);
}

def validaCampoInteger = { info-> 
  if(info == null) return true;
  
  return Caracteres.expressao(info.toString(), ~/^\d*$/).equivalente();
}

def TipoRegistro = [
  CONCURSO          : "CONCURSO",
  MEMBRO            : "MEMBRO",
  AVALIACAO         : "AVALIACAO",
  QUESTAO           : "QUESTAO",
  TIPOCOMISSAO      : "TIPOCOMISSAO",
  COMISSAO          : "COMISSAO",
  CARGO             : "CARGO",
  CARGOAREAREGIAO   : "CARGOAREAREGIAO",
  CARGOAVALIACAO    : "CARGOAVALIACAO",
  CARGOAVALIACAOAREA: "CARGOAVALIACAOAREA",
  EDITAL            : "EDITAL",
  LOCAL             : "LOCAL",
  CANDIDATO			: "CANDIDATO",
  CLASSIFICACAO     : "CLASSIFICACAO",
  CONVOCACAO        : "CONVOCACAO",
  AVALIACAO_SIMPLIFICADO : "AVALIACAO_SIMPLIFICADO",
  FIM 				: "FIM"
]


exportar(criar : criar, 
         encode : encode, 
         delimitador : delimitador,
         removeUltimoCaractere: removeUltimoCaractere,
         tipoComissaoAvaliacao : tipoComissaoAvaliacao, 
         comissaoAvaliacao : comissaoAvaliacao,
         concurso : concurso,
         candidato : candidato,
         avaliacao : avaliacao,
         classificacao : classificacao,
         convocacao : convocacao,
         posicao : posicao,
         validaData : validaData,
         localDateToLocalDateTime : localDateToLocalDateTime,
         TipoRegistro : TipoRegistro,
         TipoConvocacao : TipoConvocacao,
         podeCriarEnvio : podeCriarEnvio,
         removeNulls: removeNulls,
         formatoDataIsValid : formatoDataIsValid,
         validaCampoInteger: validaCampoInteger)