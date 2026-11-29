utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();

// formata com máscara só quando máscara e valor existem
def formata = { mascara, valor -> (mascara && valor) ? utilitarios.formatarCampo(mascara, valor) : valor }

def descquebra = { quebra ->
  desc = ""
  switch (quebra) {
    case "QO_N1" : desc = "Organograma Nível 1"; break;
    case "QO_N2": desc = "Organograma Nível 2"; break;
    case "QF": desc = "Função"; break;
    case "QS": desc = "Subfunção"; break;
    case "QA": desc = "Ação" ; break;
    case "QP": desc = "Programa"; break;
    case "QE": desc = "Entidade"; break ;
    case "QNPO": desc = "Natureza da despesa (LOA)"; break;
    case "QNPE": desc = "Natureza da despesa (Executada)"; break;
    case "QRO": desc = "Recurso (LOA)"; break;
    case "QRE": desc = "Recurso (Executado)"; break;
    case "QC" : desc = "Credor"; break;
    case "QI" : desc = "Identificador"; break;
    case "QD" : desc = "Número Despesa"; break;
    case "QDT" : desc = "Data"; break;
    case "QTP" : desc = "Tipo"; break;
  }
  return desc
}

def defineQuebra = { p_p_quebra,params ->
  
  quebra = []
  switch (p_p_quebra) {
    case "QO_N1":
    numeroFormatado = formata(params.mascaraOrganograma, params.numOrganogramaPai)
    quebra = [
      quebra : numeroFormatado,
      descricao : params.descOrganogramaPai
    ]
    break; //Quebra por - Organograma Primiero Nivel
    case "QO_N2":
    numeroFormatado = formata(params.mascaraOrganograma, params.numOrganograma)
    quebra = [
      quebra : numeroFormatado ,
      descricao : params.descOrganograma
    ]
    break; //Quebra por - Organograma Segundo Nivel
    case "QF":
    quebra = [
      quebra : params.numFuncao,
      descricao : params.descFuncao
    ]
    break; //Quebra por  - Função
    case "QS":
    quebra = [
      quebra : params.numSubFuncao,
      descricao : params.descSubFuncao
    ]
    break; //Quebra por  - Subfunção
    case "QA":
    quebra = [
      quebra : params.numAcao,
      descricao : params.descAcao
    ]
    break; //Quebra por  - Ação
    case "QP":
    quebra = [
      quebra : params.numPrograma,
      descricao : params.descPrograma
    ]
    break; //Quebra por - Programa
    case "QE":
    quebra = [
      quebra : params.entidadeId,
      descricao : params.entidadeNome
    ]
    break; //Quebra por  - Entidade
    case "QNPO":
    numeroFormatado = formata(params.mascaraNaturezaDespesa, params.numNaturezaDesp)
    quebra = [
      quebra : numeroFormatado,
      descricao : params.descNaturezaDesp
    ]
    break; //Quebra por - Natureza da despesa (LOA)
    case "QNPE":
    numeroFormatado = formata(params.mascaraNaturezaDespesa, params.numNaturezaEmp)
    quebra = [
      quebra : numeroFormatado,
      descricao : params.descNaturezaEmp
    ]
    break; //Quebra por - Natureza da despesa (Executada)
    case "QRO":
    numeroFormatado = formata(params.mascaraRecurso, params.numRecurso?.replace(".",""))
    quebra = [
      quebra : numeroFormatado,
      descricao : params.descRecurso
    ]
    break; //Quebra por  - Recurso (LOA)
    case "QRE":       
    if(params.numRecursoExecutado != "0"){      
      numeroFormatado = formata(params.mascaraRecurso, params.numRecursoExecutado)      
    } else { 
      numeroFormatado = params.numRecursoExecutado 
    }    
    quebra = [
      quebra : numeroFormatado,
      descricao : params.descRecursoExecutado
    ]
    
    break; //Quebra por  - Recurso (Executado)
    case "QC":
    quebra = [
      quebra : params.nomeCredor,
      descricao : ""
    ]
    break; //Quebra por  - Credor
    case "QI":
    quebra = [
      quebra : params.identificador,
      descricao : "Identificador"
    ]
    break; //Quebra por  - Identificador do empenho
    case "QD":
    quebra = [
      quebra : params.numeroDespesa,
      descricao : "Número da Despesa"
    ]
    break; //Quebra por  - Despesa
    case "QDT":
    quebra = [
      quebra : params.dataEmissao,
      descricao : "Data"
    ]
    break; //Quebra por  - Data
    case "QTP":
    quebra = [
      quebra : params.tipoEmp,
      descricao : "Tipo Empenho"
    ]
    break; //Quebra por  - Tipo do empenho
  }  
  return quebra
}


esquema = [
  numeroAnulacao: Esquema.caracter,
  dataAnulacao: Esquema.caracter, 
  valorAnulacao: Esquema.numero,
  numeroEmpenho: Esquema.caracter,
  dataEmpenho: Esquema.caracter,
  numeroFuncao: Esquema.caracter,
  numeroSubfuncao: Esquema.caracter,
  numeroPrograma: Esquema.caracter,
  numeroRecursoDetalhamento: Esquema.caracter,
  numeroRecurso: Esquema.caracter,
  numeroAcao: Esquema.caracter,
  numeroDespesa: Esquema.caracter,
  numeroNatureza: Esquema.caracter,
  valorEmpenho: Esquema.numero,
  nomeCredorEmpenho: Esquema.caracter,
  nomeCredorDivida: Esquema.caracter,
  idEntidade: Esquema.inteiro,
  nomeEntidade: Esquema.caracter,
  ufEntidade: Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  quebra: Esquema.caracter,
  descricaoQuebra: Esquema.caracter,
  segundaQuebra: Esquema.caracter,
  descricaoSegundaQuebra: Esquema.caracter,
  terceiraQuebra: Esquema.caracter,
  descricaoTerceiraQuebra: Esquema.caracter,
  isPrimeiraQuebra : Esquema.caracter,
  isSegundaQuebra : Esquema.caracter,
  isTerceiraQuebra : Esquema.caracter,
  q1 : Esquema.caracter,
  q2 : Esquema.caracter,
  q3 : Esquema.caracter
]

//Fontes
fonte = Dados.dinamico.v2.novo(esquema)
fonteEmpenhos = Dados.contabilidade.v1.anulacoes.empenhos;

//Campos
camposEmpenhos = "id, anulacao(data, valor, entidade(id, nome, uf)), numeroCadastro(numero), empenho(identificador, tipo, numero, data, valor, despesa(numero, acao(numero, descricao), funcao(numero, descricao), subfuncao(numero, descricao), programa(numero, descricao), organograma(id, numero, descricao, organogramaPai(numero, descricao))), natureza(numero, descricao), credor(nome), divida(credor(nome)), precatorio(credor(nome)), recursoVinculo(recurso(numero, descricao)), recursoVinculoDetalhamento(recurso(numero, descricao)))"

//Parâmetros
pEntidade = parametros.pEntidade?.valor?:nulo
pDataInicial = parametros.pDataInicial?.valor?.format("yyyy-MM-dd")
pDataFinal = parametros.pDataFinal?.valor
exercicioFinal = Datas.ano(pDataFinal)
pDataFinal = parametros.pDataFinal?.valor?.format("yyyy-MM-dd")
pAssinatura = parametros.pAssinatura?.valor?:nulo
pConsolidado = parametros.pConsolidado?.selecionado?.valor ?: nulo
pRecurso = parametros.pRecurso?.valor?:nulo
pNaturezaDespesa = parametros.pNaturezaDespesa?.valor?:nulo
pOrganograma = parametros.pOrganograma?.valor?:nulo
pCredor = parametros.pCredor?.valor?:nulo

p_quebra         = parametros.p_quebra?.valor?:'';
p_segunda_quebra = parametros.p_segunda_quebra?.valor?:'';
p_terceira_quebra = parametros.p_terceira_quebra?.valor?:'';

// LISTA ASSINATURAS
listaAssinaturas = [];
listaAssinaturas = pAssinatura ? utilitarios.geraAssinaturaPorConfiguracao(pAssinatura) : []

criterioEmpenhos = "anulacao.data >= $pDataInicial and anulacao.data <= $pDataFinal and cancelamentoResto = false and estadoCadastro.pronto = true"

if(pEntidade){
  criterioEmpenhos += " and anulacao.entidade.id = $pEntidade"
}

if(pRecurso){
  criterioEmpenhos += " and empenho.recursoVinculo.recurso.id in ($pRecurso)"
}

if(pNaturezaDespesa){
  criterioEmpenhos += " and empenho.natureza.numero in ($pNaturezaDespesa)"
}

if(pOrganograma){
  criterioEmpenhos += " and empenho.despesa.organograma.id in ($pOrganograma)"
}

if(pCredor){
  criterioEmpenhos += " and empenho.credor.id = $pCredor"
}

// condições para verificar se existe quebras
def isPrimeiraQuebra = false
def isSegundaQuebra = false
def isTerceiraQuebra = false


// trata o preenchimento dos dados da quebra no paramentro do relatório
switch ([p_quebra,p_segunda_quebra,p_terceira_quebra]){
  case {it -> it[0] != '' && it[1] != '' && it[2] != ''} :
    isPrimeiraQuebra = true
  isSegundaQuebra = true
  isTerceiraQuebra = true; break;
  case {it -> it[0] != '' && it[1] != '' && it[2] == ''} :
    isPrimeiraQuebra = true
  isSegundaQuebra = true; break;
  case {it -> it[0] == '' && it[1] != '' && it[2] != ''  } :
    isPrimeiraQuebra = true
  isSegundaQuebra = true
  p_quebra = p_segunda_quebra
  p_segunda_quebra = p_terceira_quebra
  p_terceira_quebra = ''; break;
  case {it -> it[0] == '' && it[1] == '' && it[2] != ''} :
    isPrimeiraQuebra = true
  p_quebra = p_terceira_quebra
  p_terceira_quebra = ''; break;
  case {it -> it[0] != '' && it[1] == '' && it[2] != ''} :
    isPrimeiraQuebra = true
  isSegundaQuebra = true
  p_segunda_quebra = p_terceira_quebra
  p_terceira_quebra = ''; break;
  case {it -> it[0] == '' && it[1] != '' && it[2] == ''} :
    isPrimeiraQuebra = true
  p_quebra = p_segunda_quebra
  p_segunda_quebra = ''; break;
  case {it -> it[0] != '' && it[1] == '' && it[2] == ''} :
    isPrimeiraQuebra = true; break;
}


// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicioFinal) ?: [];
def mascaraDe = { tipo ->
  def cfg = configuracoesOrcamentarias.find{ item -> item.configuracao == tipo }
  cfg ? utilitarios.formatacaoMascara(cfg) : nulo
}
mascaraNaturezaDespesa = mascaraDe("NATUREZA_DESPESA");
mascaraOrganograma     = mascaraDe("ORGANOGRAMA");
mascaraRecurso         = mascaraDe("RECURSO");

if(isPrimeiraQuebra) { // se tivermos um quebra
  // case que trata a igualdade que os campos parametros possuem agora, visto que eles foram alterados no switch de preenchimento
  switch ([p_quebra, p_segunda_quebra, p_terceira_quebra,isPrimeiraQuebra,isSegundaQuebra,isTerceiraQuebra]) {
    case { it -> it[0] == it[1] && it[0] == it[2] }:
      isPrimeiraQuebra = true
    isSegundaQuebra = false
    isTerceiraQuebra = false
    p_segunda_quebra = ''
    p_terceira_quebra = ''; break;
    case { it -> it[0] != it[1] && it[1] == it[2] }:
      isTerceiraQuebra = false
    p_terceira_quebra = ''; break;
    case { it -> it[0] == it[1] && it[1] != it[2] }:
      isPrimeiraQuebra = true
    isSegundaQuebra = true
    isTerceiraQuebra = false
    p_terceira_quebra = ''; break;
  }
}

dadosEmpenhos = fonteEmpenhos.busca(campos: camposEmpenhos, criterio: criterioEmpenhos)

for(itemEmpenhos in dadosEmpenhos){    
  numOrganogramaPai = itemEmpenhos.empenho.despesa.organograma.organogramaPai.numero
  numOrganograma = itemEmpenhos.empenho.despesa.organograma.numero
  descOrganogramaPai = itemEmpenhos.empenho.despesa.organograma.organogramaPai.descricao
  descOrganograma = itemEmpenhos.empenho.despesa.organograma.descricao
  numFuncao = itemEmpenhos.empenho.despesa.funcao.numero
  descFuncao = itemEmpenhos.empenho.despesa.funcao.descricao
  numSubFuncao = itemEmpenhos.empenho.despesa.subfuncao.numero
  descSubFuncao = itemEmpenhos.empenho.despesa.subfuncao.descricao
  numAcao = itemEmpenhos.empenho.despesa.acao.numero
  descAcao = itemEmpenhos.empenho.despesa.acao.descricao
  numPrograma = itemEmpenhos.empenho.despesa.programa.numero
  descPrograma = itemEmpenhos.empenho.despesa.programa.descricao
  entidadeId = itemEmpenhos.anulacao.entidade.id
  entidadeNome = itemEmpenhos.anulacao.entidade.nome
  numNaturezaDesp = itemEmpenhos.empenho.despesa.natureza.numero
  numNaturezaEmp = itemEmpenhos.empenho.natureza.numero
  descNaturezaEmp = itemEmpenhos.empenho.natureza.descricao
  descNaturezaDesp = itemEmpenhos.empenho.despesa.natureza.descricao
  numRecurso = itemEmpenhos.empenho.recursoVinculo.recurso.numero
  descRecurso = itemEmpenhos.empenho.recursoVinculo.recurso.descricao
  numRecursoExecutado = itemEmpenhos.empenho.recursoVinculoDetalhamento.recurso.numero ?: itemEmpenhos.empenho.recursoVinculo.recurso.numero
  descRecursoExecutado = itemEmpenhos.empenho.recursoVinculoDetalhamento.recurso.descricao ?: itemEmpenhos.empenho.recursoVinculo.recurso.descricao
  identificador = itemEmpenhos.empenho.identificador
  tipoEmp = itemEmpenhos.empenho.tipo
  numeroDespesa = itemEmpenhos.empenho.despesa.numero
  dataEmissao = itemEmpenhos.empenho.data.formatar('dd/MM/yy')
  
  //IDENTIFICA NOME DO CREDOR
  if(itemEmpenhos.empenho.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA"]){
    idCredor = itemEmpenhos.empenho.credor.id;  
    nomeCredor = itemEmpenhos.empenho.credor.nome;  
  }else{
    if(itemEmpenhos.empenho.identificador in ["DIARIA"]){
      idCredor = itemEmpenhos.empenho.diaria.credor.id;
      nomeCredor = itemEmpenhos.empenho.diaria.credor.nome;
    }else{
      if(itemEmpenhos.empenho.identificador in ["PRECATORIO"]){
        idCredor = itemEmpenhos.empenho.precatorio.credor.id;
        nomeCredor = itemEmpenhos.empenho.precatorio.credor.nome;
      }else{
        if(itemEmpenhos.empenho.identificador in ["DIVIDA"]){
          idCredor = itemEmpenhos.empenho.divida.credor.id;
          nomeCredor = itemEmpenhos.empenho.divida.credor.nome;
        }
      }
    }
  }  
   
  regAux = [
    mascaraOrganograma: mascaraOrganograma,
    numOrganogramaPai: numOrganogramaPai,
    descOrganogramaPai: descOrganogramaPai,
    numOrganograma: numOrganograma,
    descOrganograma: descOrganograma,
    numFuncao: numFuncao,
    descFuncao: descFuncao,
    numSubFuncao: numSubFuncao,
    descSubFuncao: descSubFuncao,
    numAcao: numAcao,
    descAcao: descAcao,
    numPrograma: numPrograma,
    descPrograma: descPrograma,
    entidadeId: entidadeId,
    entidadeNome: entidadeNome,
    mascaraNaturezaDespesa: mascaraNaturezaDespesa,
    numNaturezaDesp: numNaturezaDesp,
    descNaturezaDesp: descNaturezaDesp,
    mascaraRecurso: mascaraRecurso,
    numRecurso: numRecurso,
    descRecurso: descRecurso,
    numRecursoExecutado: numRecursoExecutado,
    descRecursoExecutado: descRecursoExecutado,
    numNaturezaEmp: numNaturezaEmp,
    descNaturezaEmp: descNaturezaEmp,
    idCredor: idCredor,
    nomeCredor: nomeCredor,
    numeroDespesa: numeroDespesa,
    dataEmissao: dataEmissao
  ]
  
  // Alimenta a quebra da listagem
  quebraChave = "";
  quebraDescricao = "";
  defquebra = defineQuebra(p_quebra,regAux);
  quebraChave = defquebra.quebra
  quebraDescricao = defquebra.descricao
  
  // segunda quebra
  segundaQuebraChave = "";
  segundaQuebraDescricao = "";
  if(isSegundaQuebra) {    
    defquebra = defineQuebra(p_segunda_quebra,regAux);    
    segundaQuebraChave = defquebra.quebra
    segundaQuebraDescricao = defquebra.descricao
  }   
  // terceira quebra
  terceiraQuebraChave = "";
  terceiraQuebraDescricao = "";
  if(isTerceiraQuebra) {
    defquebra = defineQuebra(p_terceira_quebra,regAux);
    terceiraQuebraChave = defquebra.quebra
    terceiraQuebraDescricao = defquebra.descricao
  }
  
  q1 = (isPrimeiraQuebra == true) ? descquebra(p_quebra) : ''
  q2 = (isSegundaQuebra == true) ? descquebra(p_segunda_quebra) : ''
  q3 = (isTerceiraQuebra == true) ? descquebra(p_terceira_quebra) : ''
  
  linha = [
    numeroAnulacao: itemEmpenhos.numeroCadastro.numero,
    dataAnulacao: itemEmpenhos.anulacao.data.format("dd/MM/yyyy"), 
    valorAnulacao: itemEmpenhos.anulacao.valor,
    numeroEmpenho: itemEmpenhos.empenho.numero,
    dataEmpenho: itemEmpenhos.empenho.data.format("dd/MM/yyyy"),
    numeroFuncao: itemEmpenhos.empenho.despesa.funcao.numero,
    numeroSubfuncao: itemEmpenhos.empenho.despesa.subfuncao.numero,
    numeroPrograma: itemEmpenhos.empenho.despesa.programa.numero,
    numeroRecursoDetalhamento: itemEmpenhos.empenho.recursoVinculoDetalhamento.recurso.numero,
    numeroRecurso: itemEmpenhos.empenho.recursoVinculo.recurso.numero,
    numeroAcao: itemEmpenhos.empenho.despesa.acao.numero,
    numeroDespesa: itemEmpenhos.empenho.despesa.numero,
    numeroNatureza: itemEmpenhos.empenho.natureza.numero,
    valorEmpenho: itemEmpenhos.empenho.valor,
    nomeCredorEmpenho: itemEmpenhos.empenho.credor.nome,
    nomeCredorDivida: itemEmpenhos.empenho.divida.credor.nome,
    idEntidade: itemEmpenhos.anulacao.entidade.id,
    nomeEntidade: itemEmpenhos.anulacao.entidade.nome,
    ufEntidade: itemEmpenhos.anulacao.entidade.uf,
    listaAssinaturas: listaAssinaturas,
    isPrimeiraQuebra:  isPrimeiraQuebra,
    isSegundaQuebra: isSegundaQuebra,
    isTerceiraQuebra: isTerceiraQuebra,
    q1: q1,
    q2: q2,
    q3: q3,
    quebra: quebraChave ?: '',
    descricaoQuebra: quebraDescricao ?: '',
    segundaQuebra: segundaQuebraChave ?: '',
    descricaoSegundaQuebra: segundaQuebraDescricao ?: '',
    terceiraQuebra: terceiraQuebraChave ?: '',
    descricaoTerceiraQuebra: terceiraQuebraDescricao ?: ''
  ]  
  imprimir linha
  fonte.inserirLinha(linha)
}

retornar fonte