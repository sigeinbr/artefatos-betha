/**
* Alterado por José Paulo Zanardo Marciano: RH-7349 
*
*/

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
def tipoServico = 69..69
def valorCoparticipacao = 70..76
def codigoCartao = 77..91
def dataRealizacao = 92..101
def numeroFatura = 102..109
def cnpjEmpresa = 110..127
def nomeOperadora = 128..157
def cnpjOperadora = 158..175
def cpfBeneficiario = 176..186
def dataNascimento = 187..196
def dependencia = 197..198
def matricula = 199..208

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

if ( tipo != TipoRegistro.PROCEDIMENTOS ){
  suspender "O tipo de importação é diferente de PROCEDIMENTOS"
}

boolean semErros = true;
Object registro = [:]
Object procedimento = [:]
List registros = []
List procedimentos = []


int posicao = 0;
while (arquivo.contemProximaLinha()) {
  posicao++;
  
  def linha = arquivo.lerLinha().toString()
  if ( utilizaDelimitador ) linha = linha.split(delimitador);
  
  if (pularPrimeiraLinha && posicao == 1) continue;
  
  String competenciaArquivo = Despesas.converteCompetenciaArquivo(getValor(linha, competencia))
  
  if (competenciaParametro != competenciaArquivo) {
    suspender "A competência do registro no arquivo ($competenciaArquivo) não pode ser diferente da competência informada no parâmetro ($competenciaParametro)"
  }
  
  String nomeTitular = getValor(linha, nome)
  imprimir "Importando despesas de plano de saúde de $nomeTitular"
  
  registro = [
    cpfTitular    : getValor(linha, cpfTitular),
    competencia   : competenciaParametro,
    detalhar	  : detalhar,
    valorTotal    : parseValor(getValor(linha, valorCoparticipacao)),
    valorEntidade : BigDecimal.valueOf(0),
    valorMatricula: parseValor(getValor(linha, valorCoparticipacao)),
    planoSaude     : [
      carteiraIdentificacao: getValor(linha, codigoCartao, removerZerosEsquerdaNumCarteira),
      configuracao         : [
        descricao: configuracaoPlanoSaude.descricao,
        empresa  : [
          cnpj     : configuracaoPlanoSaude.cnpj,
          numeroAns: configuracaoPlanoSaude.numeroAns
        ]
      ]      
    ],
    beneficiario   : [
      cpf: getValor(linha, cpfBeneficiario)
    ],
    detalhes      : [[
      data                          : Despesas.converteDataFormatadaParaLocalDate(getValor(linha, dataRealizacao)),
      valor                         : parseValor(getValor(linha, valorCoparticipacao)),
      configuracaoProcedimentoMedico: [
        descricao     : Despesas.tipoProcedimento(getValor(linha, tipoServico))
      ]
      
    ]]
  ];
  
  procedimento = [    
    cpfTitular : registro.cpfTitular,
    beneficiario : registro.beneficiario,
    planoSaude : registro.planoSaude,
    valor : registro.valorMatricula,
    competencia : registro.competencia,
    detalhes : registro.detalhes
  ] ;
  
  procedimentos.add(procedimento)
  registros.add(registro)  
}



List procedimentosAgrupados = procedimentos.groupBy { el -> [cpfTitular: el.cpfTitular, competencia: el.competencia, planoSaude: el.planoSaude, beneficiario : el.beneficiario] }.collect { k, v ->
  [
    competencia		: k.competencia,
    cpfTitular		: k.cpfTitular,
    beneficiario 	: k.beneficiario,
    planoSaude 		: k.planoSaude,
    competencia 	: k.competencia,
    detalhar		: detalhar,
    valor		   	: Numeros.arredonda(v.collect { it.valor }.sum(),2),
    detalhes 		: detalhar ? v.collect{ it.detalhes }.flatten() : []
  ]
}

boolean importadoComSucesso = false;
List registrosToIgnore = []
for (p in procedimentosAgrupados) {
  importadoComSucesso = Despesas.criar(p, TipoRegistro.PROCEDIMENTO, false);
  
  if(!importadoComSucesso) {
    registrosToIgnore.add([
      cpfTitular: p.cpfTitular,
      beneficiario: p.beneficiario,
      planoSaude: p.planoSaude,
      competencia: p.competencia
    ]);
  }
}

Map registrosMap = registros.groupBy { el -> [cpfTitular: el.cpfTitular, competencia: el.competencia, planoSaude: el.planoSaude, beneficiario : el.beneficiario] }
def keysSet = registrosMap.keySet();
keysSet.each{key->
    precisaRemover =  filtrarSomenteProcedimentosImportadosComSucesso(key,registrosToIgnore );
  
  if(precisaRemover) registrosMap.remove(key)
}


List registrosAgrupados = registrosMap
	.collect { k, v ->
      [
    	//matricula     : k.matricula,
    	competencia   : k.competencia,
    	valorTotal    : Numeros.arredonda(v.collect { it.valorTotal }.sum(),2),
    	valorEntidade : Numeros.arredonda(v.collect { it.valorEntidade }.sum(),2),
    	valorMatricula: Numeros.arredonda(v.collect { it.valorMatricula }.sum(),2),
    	despesas      : [[
      		tipo         : TipoRegistro.PROCEDIMENTOS,
      		beneficiario : k.beneficiario,
      		valorSubsidio: BigDecimal.valueOf(0),
      		valorTotal   : Numeros.arredonda(v.collect { it.valorMatricula }.sum(),2),
      		valor        : Numeros.arredonda(v.collect { it.valorMatricula }.sum(),2),
      		planoSaude   : k.planoSaude,
      		detalhes     : detalhar ? v.collect { it.detalhes }.flatten() : []
    ]]
  ]
}


for (r in registrosAgrupados) {
  semErros = Despesas.criar(r, TipoRegistro.PROCEDIMENTOS, false)
}


imprimir "Operação concluida"

Despesas.mensagemUsuario(semErros)



def filtrarSomenteProcedimentosImportadosComSucesso (key, keysToIgnore = []) {
  return keysToIgnore.find{it == key} != null;
}
