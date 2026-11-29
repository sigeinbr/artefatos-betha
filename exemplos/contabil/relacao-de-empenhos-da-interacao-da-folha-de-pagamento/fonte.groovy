utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao();

// criando esquema
esquema = [
  idEntidade : Esquema.caracter,
  nomeEntidade : Esquema.caracter,
  numeroEmpenho : Esquema.caracter,
  anoEmpenho : Esquema.caracter,
  tipoEmpenho : Esquema.caracter,  
  especificacao : Esquema.caracter,
  data : Esquema.data,
  numContaCredor : Esquema.caracter,
  digContaCredor : Esquema.caracter,
  ContaCredor: Esquema.caracter,
  numFuncao : Esquema.caracter,
  numSubfuncao : Esquema.caracter,
  numPrograma : Esquema.caracter,
  numFuncional: Esquema.caracter,
  numRecurso : Esquema.caracter,
  numAcao : Esquema.caracter,
  numDespesa : Esquema.caracter,
  numOrganograma : Esquema.caracter,
  numNaturezaDesp : Esquema.caracter,
  numNaturezaEmp : Esquema.caracter,
  idCredor : Esquema.caracter,
  idEmpenho : Esquema.caracter,
  nomeCredor : Esquema.caracter,
  valorEmpenhado : Esquema.numero,
  valorTotalRetencao : Esquema.numero,
  identificador : Esquema.caracter,  
  listaRetencoes : Esquema.objeto([descricaoRetencao: Esquema.caracter,
                                  valorRetencao: Esquema.numero ]),
  listaAssinaturas: Esquema.lista(
                Esquema.objeto([
                        nome: Esquema.caracter,
                        cpf: Esquema.caracter,
                        funcao: Esquema.caracter,
                        complemento: Esquema.caracter
                ])),
  siaficIdentificacao: Esquema.caracter
];

// criando fonte dinamica
fonte = Dados.dinamico.v2.novo(esquema);

// acessando os dados do parâmetro
entidade= parametros.entidade?.selecionado?.valor?:nulo; 
dataIni = parametros.dataIni?.valor?:nulo;
dataIni = dataIni.format("yyyy-MM-dd");
dataFim = parametros.dataFim?.valor?:nulo;
exercicio = Datas.ano(dataFim);
dataFim = dataFim.format("yyyy-MM-dd");
recurso     = parametros.recurso?.selecionados?.valor?:nulo;
numeroDespesa =  parametros.numeroDespesa?.valor?:nulo;
organograma = parametros.organograma?.selecionados.valor?:nulo;
identificador = parametros.identificador?.selecionados?.valor?:nulo;
ordena = parametros.ordena?.selecionado?.valor?:nulo;
codigoAssinatura = parametros.assinatura?.valor?:null;
p_nivelOrganograma = (parametros.p_nivelOrganograma.valor?:null != null) ? Integer.valueOf(parametros.p_nivelOrganograma.valor) : null
p_conteudo_organograma = parametros?.p_conteudo_organograma?.selecionados?.valor?:[]
exercicio = dataIni.esquerda(4);


// ORGANOGRAMAS
if(p_conteudo_organograma.size() > 0 && p_nivelOrganograma == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do organograma, é necessário selecionar um nível!")
}
if(organograma != null && p_conteudo_organograma.size() > 0){ // quando tiver filtro por organograma e por nível deve 
  suspender("\n[ERRO] - Não podemos aplicar o filtro por organograma e por conteúdo do nível de um organograma ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}

def filtroListOrg = [];
def idConfigOrganograma = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configOrganograma(id)",criterio : "exercicio.ano = $exercicio", primeiro : true)?.configOrganograma?.id?:null
def niveisOrganogramas = []
if(p_conteudo_organograma.size() > 0){
  if(idConfigOrganograma == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de organograma valida!")
  }
  niveisOrganogramas = Dados.contabilidade.v1.niveisOrganogramas.busca(
    campos: "nivel, descricao, digitos",
    criterio : "configuracao.id = $idConfigOrganograma"
  ).collect{it}.sort{it.nivel}
  for(it in p_conteudo_organograma){
    if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
      suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível organograma' aceita somente números! \nConteúdo com erro : ${it}")
    }
  }
  def qtdAnt = (niveisOrganogramas.findAll{it.nivel < p_nivelOrganograma}.size() > 0) ? niveisOrganogramas.findAll{it.nivel < p_nivelOrganograma}.digitos.sum() : 0
  def nvOrganograma = niveisOrganogramas.find{it.nivel == p_nivelOrganograma}
  for(it in p_conteudo_organograma){
    def aux = nvOrganograma.digitos - "$it".tamanho()
    if(aux < 0){
      suspender("\n[ERRO] O conteúdo do nível do organograma informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvOrganograma.nivel}-${nvOrganograma.descricao}' aceita no máximo ${nvOrganograma.digitos} caracteres, \nconteúdo informado ${it}!")
    }
    filtroListOrg.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
  }
}

fonteAcoes = Dados.contabilidade.v1.acoes;
mapFormatacaoAcoes = [:]

mapFormatacaoAcoes = fonteAcoes.busca(criterio: "ppa.quadrienio.inicio <= $exercicio and ppa.quadrienio.fim >= $exercicio", campos: "numero, numeroFormatado").collectEntries {[it.numero, it.numeroFormatado]}

def getAcaoFormatada(numeroAcao){
  numeroFormatado = ''
  numeroFormatado = mapFormatacaoAcoes[numeroAcao]
  retornar numeroFormatado
}

listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)

listaDescartes = [];
fonteIntegracoesDados = Dados.contabilidade.v1.integracoesDados;
filtroIntegracoesDados = "tipo in ('FOLHA_REMESSA_PROVENTOS_E_DESCONTOS','FOLHA_REMESSA_ENCARGOS') and exercicio.ano = $exercicio and status = 'DESCARTADO'"
if(entidade) { 
  filtroIntegracoesDados += " and entidade.id = $entidade"; 
}
dadosIntegracoesDados = fonteIntegracoesDados.busca(criterio: filtroIntegracoesDados,campos: "idIntegracao")
for(item in dadosIntegracoesDados) { 
listaDescartes << item.idIntegracao
}

//montando dados para executar o filtro do organograma corretamente
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
      
// pegando as formatações das mascaras de configurações do sistema
mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

idOrganograma = idOrganograma.id;
if(organograma){
  organograma = organograma.sort{it}
}
p_organograma_aux = ""

fonteMovimentoEmpenho = Dados.contabilidade.v1.integracoesDadosEmpenhos;

camposFonte  = "id,idIntegracao,idLote, entidade(id,nome), empenho(id, valor,data, tipo, identificador, especificacao), empenho.numeroCadastro.numero, "
camposFonte += "empenho.recursoVinculoDetalhamento.recurso.numero, empenho.recursoVinculo.recurso.numero, empenho.despesa.numero, empenho.exercicio.ano, empenho.credor(id,nome), "
camposFonte += "empenho.valor,empenho.credor.tipo,empenho.contaBancariaCredor.conta(numero,digito),empenho.despesa.organograma.numero, "
camposFonte += "empenho.contaBancariaCredor.credor.nome, empenho.despesa.programa.numero, empenho.despesa.acao.numero,empenho.estadoCadastro.pronto, "
camposFonte += "empenho.despesa.funcao.numero, empenho.despesa.subfuncao.numero, empenho.despesa.natureza.numero, empenho.natureza.numero"

//criterioFonte = "tipoRegistro = 'EMPENHO'" 

criterioFonte = "tipoIntegracao in ('FOLHA_REMESSA_PROVENTOS_E_DESCONTOS','FOLHA_REMESSA_ENCARGOS') and empenho.data >= $dataIni and empenho.data <= $dataFim";

if(entidade) { 
  criterioFonte += " and entidade.id = $entidade"; 
}

if(numeroDespesa) {
  numeroDespesa = ("" + numeroDespesa).expressao(~/[\[\]\"]/).substituirPor("");
  criterioFonte += " and empenho.despesa.numero in ($numeroDespesa)";    
}

if(recurso) { 
  recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("");
  criterioFonte += " and empenho.recursoVinculo.recurso.id in ($recurso)"; 
}

if(identificador) { 
  identificador = ("" + identificador).expressao(~/[\[\]]/).substituirPor("'").expressao(~/,/).substituirPor("','").replaceAll(" ",""); 
  criterioFonte += " and idIntegracao in ($identificador)"; 
}
// Configura o parâmetro opcional de organograma no filtro
if(organograma){
  criterioFonte += " and (";
  percorrer(organograma){
    if(p_organograma_aux != ""){p_organograma_aux += ","}
    p_organograma_aux += "'$item'"
  }
  
  fonteConfigOrganograma = Dados.contabilidade.v1.organogramas;
  camposConfigOrganograma = "configuracao.id,nivel,numero,descricao,numeroFormatado,numeroFormatadoReduzido";
  criterioConfigOrganograma = "configuracao.id = $idOrganograma and numero in ($p_organograma_aux)"    
  
  percorrer(fonteConfigOrganograma.busca(campos:camposConfigOrganograma,criterio:criterioConfigOrganograma,ordenacao:"numero asc")){ configOrganograma ->
    percorrer(organograma){
      if(configOrganograma.numero == item){
        numOrganograma = configOrganograma.numeroFormatadoReduzido;
        o =  Caracteres.substituir(numOrganograma,".", "");
        if(indice == 0){
          criterioFonte += "empenho.despesa.organograma.numero like '$o%'"; 
        } else {
          criterioFonte +=" or empenho.despesa.organograma.numero like '$o%'"; 
        }  
        parar();
      }
    }
  }
  criterioFonte += ")";
}  

if(p_conteudo_organograma.size() > 0) {
    criterioFonte += " and (${filtroListOrg.collect{"empenho.despesa.organograma.${it}"}.join(' or ')})"
}

valorEmpenhado = 0.0;

mapa = [:];
arrayEmp = []

switch(ordena){
  case "EMPENHO": ordenacaoFonte = "entidade.id asc, empenho.numero asc"; break;
  case "DESPESA": ordenacaoFonte = "entidade.id asc, empenho.despesa.numero asc"; break;  
}

percorrer(fonteMovimentoEmpenho.busca(campos:camposFonte,criterio:criterioFonte, ordenacao: ordenacaoFonte)){ emp ->   

    identificador = emp.idIntegracao; 
    idEntidade = emp.entidade.id;    
    idEmpenho = emp.empenho.id;
    arrayEmp << idEmpenho   
    nomeEntidade = emp.entidade.nome;
    numeroEmpenho = emp.empenho.numeroCadastro.numero;
    anoEmpenho = emp.empenho.exercicio.ano;
    tipoEmpenho = emp.empenho.tipo;
    especificacao = emp.empenho.especificacao;
    data = emp.empenho.data;
    numContaCredor = emp.empenho.contaBancariaCredor.conta.numero;
    digContaCredor = emp.empenho.contaBancariaCredor.conta.digito;
    numFuncao = emp.empenho.despesa.funcao.numero;
    numSubfuncao = emp.empenho.despesa.subfuncao.numero;
    numPrograma = emp.empenho.despesa.programa.numero;
    numFuncional = numFuncao+"."+numSubfuncao+"."+numPrograma;
    numRecurso =       (emp?.empenho?.recursoVinculoDetalhamento?.recurso?.numero?utilitarios.formatarCampo(mascaraRecurso,emp.empenho.recursoVinculoDetalhamento.recurso.numero):utilitarios.formatarCampo(mascaraRecurso,emp.empenho.recursoVinculo.recurso.numero));
    numAcao = getAcaoFormatada(emp.empenho.despesa.acao.numero);
    numDespesa = emp.empenho.despesa.numero;  
    numOrganograma = utilitarios.formatarCampo(mascaraOrganograma,emp.empenho.despesa.organograma.numero);
    numNaturezaDesp = utilitarios.formatarCampo(mascaraNaturezaDespesa,emp.empenho.despesa.natureza.numero);
    numNaturezaEmp = utilitarios.formatarCampo(mascaraNaturezaDespesa,emp.empenho.natureza.numero);
    idCredor = emp.empenho.credor.id;
    nomeCredor = emp.empenho.credor.nome;
    valorEmpenhado = emp.empenho.valor;
    valorTotalRetencao = 0.0;
    valorRetencao = 0.0;
    descricaoRetencao = "";
    
    
    grupo = [
        idEntidade: idEntidade,
        numeroEmpenho: numeroEmpenho,
        idEmpenho: idEmpenho,
        anoEmpenho: anoEmpenho    
    ];
    
    if(mapa[grupo]) {
        mapa[grupo] << [
            valorEmpenhado: mapa[grupo].valorEmpenhado + valorEmpenhado      
        ];
    } else {
        mapa[grupo] = [
        idEntidade: idEntidade,
        nomeEntidade: nomeEntidade,
        numeroEmpenho: numeroEmpenho,
        anoEmpenho: anoEmpenho,
        tipoEmpenho: tipoEmpenho,
        especificacao: especificacao,
        data : data,
        numContaCredor : numContaCredor,
        digContaCredor : digContaCredor,
        numFuncao : numFuncao,
        numSubfuncao : numSubfuncao,
        numPrograma : numPrograma,
        numFuncional: numFuncional,
        numRecurso : numRecurso,
        numAcao : numAcao,
        numDespesa : numDespesa,
        numOrganograma : numOrganograma,
        numNaturezaDesp : numNaturezaDesp,
        numNaturezaEmp : numNaturezaEmp,
        idCredor : idCredor,
        idEmpenho : idEmpenho,
        nomeCredor : nomeCredor,
        valorEmpenhado : valorEmpenhado,
        identificador : identificador,
        valorTotalRetencao : valorTotalRetencao      
        ];    
    }  
}  


arrayEmp = arrayEmp.unique()

if (arrayEmp.size() > 0) {
  for(emp in arrayEmp.collate(100)){
    fonteEmpenhos = Dados.contabilidade.v1.retencoes.empenhos;  
    emp = ("" + emp).expressao(~/[\[\]]/).substituirPor("")  
    
    criterioFonte = "empenho.id in ($emp)";
    
    if(entidade){
      criterioFonte += " and empenho.entidade.id = $entidade"
    }
    
    camposFonte  = "retencaoVinculo(valor, retencaoExercicio(retencao(descricao))), empenho(id, valor,data, tipo, identificador, especificacao), empenho.numeroCadastro.numero, "
    camposFonte += "empenho.recursoVinculo.recurso.numero, empenho.despesa.numero, empenho.exercicio.ano, empenho.credor(id,nome), "
    camposFonte += "empenho.valor,empenho.credor.tipo,empenho.contaBancariaCredor.conta(numero,digito), empenho.entidade(nome,id), "
    camposFonte += "empenho.contaBancariaCredor.credor.nome, empenho.despesa.programa.numero, empenho.despesa.acao.numero, "
    camposFonte += "empenho.despesa.funcao.numero, empenho.despesa.subfuncao.numero, empenho.despesa.natureza.numero, empenho.natureza.numero"

    dadosEmpenhos = fonteEmpenhos.busca(campos: camposFonte, criterio:criterioFonte)

    percorrer (dadosEmpenhos) { itemRetencao ->  
      
      listaRetencoes = []
      valorTotalRetencao = 0
      
      descricaoRetencao = itemRetencao.retencaoVinculo.retencaoExercicio.retencao.descricao;
      valorRetencao = itemRetencao.retencaoVinculo.valor;
      valorTotalRetencao = itemRetencao.retencaoVinculo.valor
      idEmpenhoRetencao = itemRetencao.empenho.id;
      anoEmpenhoRetencao = itemRetencao.empenho.exercicio.ano;
      numeroEmpenhoRetencao = itemRetencao.empenho.numeroCadastro.numero;
      idEntidadeRetencao = itemRetencao.empenho.entidade.id;         
      
      listaRetencoes << [ descricaoRetencao: descricaoRetencao,                                   
                            valorRetencao: valorRetencao ]
          
      grupo = [
        idEntidade: idEntidadeRetencao,
        numeroEmpenho: numeroEmpenhoRetencao,
        idEmpenho: idEmpenhoRetencao,
        anoEmpenho: anoEmpenhoRetencao      
      ];
      
      if(mapa[grupo]){
        
        if(mapa[grupo].listaRetencoes){        
          listaRetencoes = mapa[grupo].listaRetencoes;          
          valorTotalRetencao = mapa[grupo].valorTotalRetencao + valorTotalRetencao
          
          listaRetencoes << [ descricaoRetencao: descricaoRetencao,                                   
                            valorRetencao: valorRetencao ]        
        }
        
        mapa[grupo] << [
          listaRetencoes : listaRetencoes, 
          valorTotalRetencao: valorTotalRetencao
        ]
        
      }else{
        
        mapa[grupo] << [
          listaRetencoes : listaRetencoes,
          valorTotalRetencao: valorTotalRetencao
        ]
        
      }
    }
  }
  
}

if(listaDescartes){
    newMap = mapa.findAll{it.value.identificador in listaDescartes == false}
} else {
    newMap = mapa
}

newMap.each { k, v ->
  imprimir "Empenho: " + v.numNaturezaEmp
  imprimir "Despesa: " + v.numNaturezaDesp
  fonte.inserirLinha([
    idEntidade : k.idEntidade,
    nomeEntidade : v.nomeEntidade,
    numeroEmpenho : k.numeroEmpenho,
    anoEmpenho : k.anoEmpenho,
    tipoEmpenho : v.tipoEmpenho,
    especificacao : v.especificacao,
    data : v.data,
    numContaCredor : v.numContaCredor,
    digContaCredor : v.digContaCredor,
    numFuncao : v.numFuncao,
    numSubfuncao : v.numSubfuncao,
    numPrograma : v.numPrograma,
    numFuncional: v.numFuncional,
    numRecurso : v.numRecurso,
    numAcao : v.numAcao,
    numDespesa : v.numDespesa,
    numOrganograma : v.numOrganograma,
    numNaturezaDesp : v.numNaturezaDesp,
    numNaturezaEmp : v.numNaturezaEmp,
    idCredor : v.idCredor,
    idEmpenho : k.idEmpenho,
    nomeCredor : v.nomeCredor,    
    valorEmpenhado : v.valorEmpenhado,
    valorTotalRetencao : v.valorTotalRetencao,
    identificador : v.identificador,
    listaRetencoes : v.listaRetencoes,
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao     
   ]); 
}

retornar fonte
