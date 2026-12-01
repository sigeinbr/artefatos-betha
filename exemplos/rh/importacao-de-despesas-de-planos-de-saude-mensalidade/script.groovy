/**************** INÍCIO DA CONFIGURAÇÃO DE LAYOUT ****************/

/**
* Para customizar esse script conforme layout de importação faça uma cópia do mesmo, nos campos abaixo defina o layout de importação
* Para layouts com delimitador informe apenas a posição do campo.
* Para layouts com coordenadas informe a posição inicial e final ex : 1..10
*/

boolean pularPrimeiraLinha = false;
boolean utilizaDelimitador = false;
String delimitador = ''
boolean removerZerosEsquerdaNumCarteira = true;

def tipoArquivo = 1..10
def competencia = 11..16
def cpfTitular = 17..27
def tipoBeneficiario = 28..28
def nome = 29..68
def abrangencia = 69..69
def valorEmpresa = 70..76
def valorBeneficiario = 77..83
def codigoCartao = 84..98
def numeroFatura = 99..106
def cnpjEmpresa = 107..124
def nomeOperadora = 125..154
def cnpjOperadora = 155..172
def cpfBeneficiario = 173..183
def dataNascimento = 184..193
def dependencia = 194..195
def matricula = 196..205


/**************** FIM DA CONFIGURAÇÃO DE LAYOUT ****************/

//Importações
def Despesas = importar('importacao_despesas_plano_saude')
def getValor = Despesas.getValor
def parseValor = Despesas.parseValor
def TipoRegistro = Despesas.TipoRegistro;

//Parâmetros
def configuracaoPlanoSaude = Despesas.getPlanoSaude(parametros.configuracaoPlanoSaude.valor.toString().toLong())
def nomeArquivo = parametros.arquivo.valor
String competenciaParametro = parametros.competencia.valor.toString()
String tipo = parametros.tipo.valor.toString()
boolean detalhar = parametros.importarDetalhamento.valor.toString().toBoolean()



def arquivo = Arquivo.ler(nomeArquivo, 'txt');

if ( tipo != TipoRegistro.MENSALIDADE ){
  suspender "O tipo de importação é diferente de MENSALIDADE"
}

boolean semErros = true;
Object registro = [:]
List membros = [];

int posicao = 0;
while (arquivo.contemProximaLinha()) {
  posicao++;
  def linha = arquivo.lerLinha().toString()
  if ( utilizaDelimitador ) linha = linha.split(delimitador);
  
  if ( pularPrimeiraLinha && posicao == 1 ) continue;
  
  String competenciaArquivo = Despesas.converteCompetenciaArquivo(getValor(linha, competencia))
  
  if ( competenciaParametro != competenciaArquivo ){
    suspender "A competência do registro no arquivo ($competenciaArquivo) não pode ser diferente da competência informada no parâmetro ($competenciaParametro)"
  }
  
  String nomeTitular = getValor(linha, nome)
  
  imprimir "Importando despesas de plano de saúde de $nomeTitular"
  
  registro = [
    competencia    : competenciaParametro,
    valorTotal    : parseValor(parseValor(getValor(linha, valorEmpresa)) + parseValor(getValor(linha, valorBeneficiario))),
    valorEntidade : parseValor(getValor(linha, valorEmpresa)),
    valorMatricula: parseValor(getValor(linha, valorBeneficiario)),
    despesas      : [
      [
        tipo          : TipoRegistro.MENSALIDADE,
        valorSubsidio : parseValor(getValor(linha, valorEmpresa)),
        valorTotal    : parseValor(parseValor(getValor(linha, valorEmpresa)) + parseValor(getValor(linha, valorBeneficiario))),
        valor         : parseValor(getValor(linha, valorBeneficiario)),
        beneficiario   : [
          cpf: getValor(linha, cpfBeneficiario)
        ],        
        planoSaude     : [
          carteiraIdentificacao: getValor(linha, codigoCartao, removerZerosEsquerdaNumCarteira),
          configuracao         : [
            descricao: configuracaoPlanoSaude.descricao ,
            empresa  : [
              cnpj     : configuracaoPlanoSaude.cnpj,
              numeroAns: configuracaoPlanoSaude.numeroAns
            ]
          ]
        ]
      ]
    ]
  ]
  
  semErros = Despesas.criar(registro, TipoRegistro.MENSALIDADE, false)  
  
}

Despesas.mensagemUsuario(semErros)







