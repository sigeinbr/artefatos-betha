utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();

fonte = Dados.dinamico.v2.novo([
  descricaoliquida: Esquema.caracter,
  despesanumero: Esquema.caracter,
  iddespesanumero: Esquema.numero,
  docs: Esquema.caracter,
  idEntidade: Esquema.caracter,
  nomeEntidade: Esquema.caracter,
  idLiq: Esquema.caracter,
  numeroLiq: Esquema.caracter,
  dataLiq: Esquema.caracter,
  dataVencimentoLiquidacao: Esquema.caracter,
  valorLiq: Esquema.numero,
  valorAnlLiq: Esquema.numero,
  valorRetLiq: Esquema.numero,
  valorSaldo: Esquema.numero,
  numeroEmp: Esquema.caracter,
  numeroRec: Esquema.caracter,
  numeroFuncao: Esquema.caracter,
  numeroSubfuncao: Esquema.caracter,
  numeroPrograma: Esquema.caracter,
  numeroAcao: Esquema.caracter,
  numeroDespesa: Esquema.caracter,
  numeroNaturezaDesp: Esquema.caracter,
  numeroProcesso: Esquema.caracter,
  nomeCredor: Esquema.caracter,
  idCredor: Esquema.caracter,
  numeroOrgao: Esquema.caracter,
  numeroUnidade: Esquema.caracter,
  anoEmp:  Esquema.inteiro,
  periodo: Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                    cpf: Esquema.caracter,
                                    funcao: Esquema.caracter,
                                    complemento: Esquema.caracter ]),
  siaficIdentificacao: Esquema.caracter
]);

especificacaoLiquida = parametros.especificacaoLiquida?.selecionado?.valor?:nulo;
dataIni				 = parametros.dataIni.valor;
dataFim				 = parametros.dataFim.valor;
exercicioEmp 		 = parametros.exercicioEmp.valor;
consolidado			 = parametros.consolidado.selecionado.valor;
entidade			 = parametros.entidade?.valor?:nulo;
numerosLiq			 = parametros.numerosLiq?.selecionados?.valor?:nulo;
despesa				 = parametros.despesa?.valor?:nulo;
recurso				 = parametros.recurso?.selecionados?.valor?:nulo;
credor				 = parametros.credor?.valor?:nulo;
natureza			 = parametros.natureza?.valor?:nulo;
organograma			 = parametros.organograma?.selecionados.valor?:nulo;
funcao				 = parametros.funcao?.selecionados?.valor?:nulo;
subfuncao			 = parametros.subfuncao?.selecionados?.valor?:nulo;
programa			 = parametros.programa?.selecionados?.valor?:nulo;
acao				 = parametros.acao?.selecionados?.valor?:nulo;
marcador			 = parametros.marcador?.selecionados?.valor?:nulo;
codigoAssinatura 	 = parametros.assinatura?.valor?:null;
p_nivelOrganograma 	 = (parametros.p_nivelOrganograma.valor?:null != null) ? Integer.valueOf(parametros.p_nivelOrganograma.valor) : null
p_nivelAcao		     = (parametros.p_nivelAcao.valor?:null != null) ? Integer.valueOf(parametros.p_nivelAcao.valor) : null
p_conteudo_acao 	 = parametros?.p_conteudo_acao?.selecionados?.valor?:[]
p_conteudo_organograma = parametros?.p_conteudo_organograma?.selecionados?.valor?:[]
pListasApenasPagos = parametros.pListasApenasPagos.selecionado.valor

exercicio = Numeros.numero(parametros.dataFim.valor.format("yyyy"));

//FONTES
fonteOrganogramas = Dados.contabilidade.v1.organogramas;
fonteAnulacaoLiquiEmp = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
fonteRetencaoLiq = Dados.contabilidade.v1.retencoes.liquidacoes;
fonteAnulacaoRetencaoLiquiEmp = Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes;
fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.liquidacoesEmpenhos;

// LISTA ASSINATURAS
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: codigoAssinatura, entidade: entidade)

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

// AÇÕES
if(p_conteudo_acao.size() > 0 && p_nivelAcao == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do ação, é necessário selecionar um nível!")
}
if(acao != null && p_conteudo_acao.size() > 0){ // quando tiver filtro por acao e por nível deve 
  suspender("\n[ERRO] - Não podemos aplicar o filtro por ação e por conteúdo do nível de um ação ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}


def filtroListAcao = [];
def idConfigAcao = Dados.contabilidade.v1.acoes.busca(criterio: "ppa.quadrienio.inicio <= $exercicio and ppa.quadrienio.fim >= $exercicio", campos: "configuracaoAcao(id)", primeiro : true)?.configuracaoAcao?.id?:null
def niveisAcoes = []
if(p_conteudo_acao.size() > 0){
  if(idConfigAcao == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de ação valida!")
  }
  niveisAcoes = Dados.contabilidade.v1.niveisConfiguracoesAcoes.busca(
    campos: "nivel, descricao, digitos",
    criterio : "configuracaoAcao.id = $idConfigAcao"
  ).collect{it}.sort{it.nivel}
  for(it in p_conteudo_acao){
    if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
      suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível ação' aceita somente números! \nConteúdo com erro : ${it}")
    }
  }
  def qtdAnt = (niveisAcoes.findAll{it.nivel < p_nivelAcao}.size() > 0) ? niveisAcoes.findAll{it.nivel < p_nivelAcao}.digitos.sum() : 0
  def nvAcao = niveisAcoes.find{it.nivel == p_nivelAcao}
  for(it in p_conteudo_acao){
    def aux = nvAcao.digitos - "$it".tamanho()
    if(aux < 0){
      suspender("\n[ERRO] O conteúdo do nível do ação informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvAcao.nivel}-${nvAcao.descricao}' aceita no máximo ${nvAcao.digitos} caracteres, \nconteúdo informado ${it}!")
    }
    filtroListAcao.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
  }
}


fonteAcoes = Dados.contabilidade.v1.acoes;
mapFormatacaoAcoes = [:]

mapFormatacaoAcoes = fonteAcoes.busca(criterio: "ppa.quadrienio.inicio <= $exercicioEmp and ppa.quadrienio.fim >= $exercicioEmp", campos: "numero, numeroFormatado").collectEntries {[it.numero, it.numeroFormatado]}

def getAcaoFormatada(numeroAcao){
  numeroFormatado = ''
  numeroFormatado = mapFormatacaoAcoes[numeroAcao]
  retornar numeroFormatado
}

//Verifica se existe troca de configuração de recursos de um exercício para o outro para mostrar o recurso de acordo com a configuração atual
hasTrocaConfiguracao = false;

configuracoesOrcamentarias = utilitarios.configuracoesCloudV2(Datas.ano(dataFim));
configuracoesOrcamentariasAux = utilitarios.configuracoesCloudV2(exercicioEmp);

hasTrocaConfiguracao = configuracoesOrcamentariasAux.recurso && configuracoesOrcamentarias.recurso != configuracoesOrcamentariasAux.recurso ? true : false;



mascaraNaturezaDespesa = utilitarios.formatacaoMascara([configuracao: "NATUREZA_DESPESA", id: configuracoesOrcamentarias.naturezaDespesa]);
mascaraOrganograma 	   = utilitarios.formatacaoMascara([configuracao: "ORGANOGRAMA", id: configuracoesOrcamentarias.organograma]);
mascaraRecurso         = utilitarios.formatacaoMascara([configuracao: "RECURSO", id: (hasTrocaConfiguracao ? configuracoesOrcamentariasAux.recurso : configuracoesOrcamentarias.recurso)]);
periodo = "Período de " + dataIni.format('dd/MM/yyyy') + " a " + dataFim.format('dd/MM/yyyy');

dataIni = dataIni.format("yyyy-MM-dd");
dataFim = dataFim.format("yyyy-MM-dd");

criterioLiquidacoes = "empenho.exercicio.ano = ${exercicioEmp}"

if(entidade){   
  criterioLiquidacoes += " and empenho.entidade.id in (${entidade})";
}

if(credor){ 
  criterioLiquidacoes += " and (empenho.credor.id in ($credor) or empenho.precatorio.credor.id in ($credor) or empenho.divida.credor.id in ($credor))";
}

if(despesa){ 
  criterioLiquidacoes += " and empenho.despesa.numero in (${despesa})";
}

if(recurso){ 
  criterioLiquidacoes += " and recurso.id in (${recurso.join(',')})";
}

if(natureza) {
  natureza = natureza.replace("?", "_");
  natureza = natureza.dividir(~/,/);
  criterioLiquidacoes += " and (";
  percorrer(natureza) {
    se(indice == 0){
      criterioLiquidacoes += "empenho.natureza.numero like '$item%'"; 
    } senao {
      criterioLiquidacoes +=" or empenho.natureza.numero like '$item%'"; 
    }    
  }
  criterioLiquidacoes += ")";
}

if(organograma){ 
  
  organograma_aux = []
  criterioLiquidacoesOrg = []
  
  organograma.sort{it}.each{
    organograma_aux << "'$it'"
  }
  
  fonteOrganogramas.busca(campos:"configuracao(id), nivel, numero, descricao, numeroFormatado, numeroFormatadoReduzido", criterio:"configuracao.id = $configuracoesOrcamentarias.organograma and numero in (${organograma_aux.join(', ')})", ordenacao:"numero asc").each{ configOrganograma ->
    percorrer(organograma.sort{it}){
      if(configOrganograma.numero == it){
        o =  Caracteres.substituir(configOrganograma.numeroFormatadoReduzido,".", "");
        criterioLiquidacoesOrg << "empenho.despesa.organograma.numero like '$o%'"; 
        parar();
      }
    }
  }
  
  criterioLiquidacoes += " and (" + criterioLiquidacoesOrg.join(' or ') + ")";
}

if(funcao){
  criterioLiquidacoes += " and empenho.despesa.funcao.id in (${funcao.join(',')})";  
}

if(subfuncao){ 
  criterioLiquidacoes += " and empenho.despesa.subfuncao.id in (${subfuncao.join(',')})";
}

if(programa){ 
  criterioLiquidacoes += " and empenho.despesa.programa.id in (${programa.join(',')})";
}

index = 0
if(acao){ 
  //criterioLiquidacoes += " and empenho.despesa.acao.id in (${acao.join(',')})";
  criterioLiquidacoes += " and ("
  for(item in acao){
    o =  Caracteres.substituir(item,".", "");
    if(index == 0){
      criterioLiquidacoes += " empenho.despesa.acao.numero like '$o%'";
    } else {
      criterioLiquidacoes +=" or empenho.despesa.acao.numero like '$o%'"
    }
    index++
      }
  criterioLiquidacoes += ")"
}



if(p_conteudo_organograma.size() > 0) {
  criterioLiquidacoes += " and (${filtroListOrg.collect{"empenho.despesa.organograma.${it}"}.join(' or ')})"
}
if(p_conteudo_acao.size() > 0) {
  criterioLiquidacoes += " and (${filtroListAcao.collect{"empenho.despesa.acao.${it}"}.join(' or ')})"
}

mapaRecursos = [:];
mascarasRecursos = [:];

if(hasTrocaConfiguracao){
  
  fonteRecursosEmpenhosExercicios = Dados.contabilidade.v1.recursosEmpenhosExercicios;
  
  dadosRecursosEmpenhosExercicios = fonteRecursosEmpenhosExercicios.busca(criterio: criterioLiquidacoes,
                                                                          campos: "exercicio.ano, empenho.id, recurso(numero)",
                                                                          ordenacao: "empenho.exercicio.ano asc")
  
  for (itemRecursosEmpenhos in dadosRecursosEmpenhosExercicios) { 
    mapaRecursos[itemRecursosEmpenhos.empenho.id] = [ exercicioAno: itemRecursosEmpenhos.exercicio.ano,
                                                     numeroRecurso: itemRecursosEmpenhos.recurso.numero ]
  }
  mapaRecursos.groupBy{it.value.exercicioAno}.collect{it.key}.each{ ano ->
    mascarasRecursos[ano] = utilitarios.formatacaoMascara(utilitarios.configuracoesCloud(ano).find{item -> item.configuracao == "RECURSO"})
  }
  
}

if(mapaRecursos.size() > 0){
  listaIds = mapaRecursos.collect{it.key};
    criterioLiquidacoes = "empenho.exercicio.ano = $exercicioEmp";
}else{
  listaIds = [];
  if(recurso){ criterioLiquidacoes = criterioLiquidacoes.replaceAll("recurso.id","empenho.recursoVinculo.recurso.id") }
}

if(numerosLiq){
  numerosLiq = utilitarios.numeracaoDocumentosLotes(numerosLiq);
  criterioLiquidacoes += " and $numerosLiq";
}

criterioLiquidacoes += " and data >= $dataIni and data <= $dataFim and estadoCadastro.estado in ('PRONTO','EM_CONVERSAO')"

idCredor = 0;
nomeCredor = "";
mapa = [:]

camposLiquidacoes = "especificacao, entidade(id, nome), empenho(id, exercicio(ano), numero, natureza(id, numero), despesa(natureza(numero), id, numero, funcao(id, numero), subfuncao(id, numero), organograma(id, numero), programa(id, numero), acao(id, numero)), recursoVinculo(recurso(id, numero)), identificador, id, credor(id, nome), diaria(credor(id, nome)), precatorio(credor(id, nome)), divida(credor(id, nome)), marcadores), numeroCadastro(numero), id, data, valor, estadoCadastro(estado, pronto, prontoOuEmConversao), empenho.camposAdicionais.padrao.ano_processo_desp, empenho.camposAdicionais.padrao.processo_compra, camposAdicionais.padrao.processo_desp, camposAdicionais.padrao.ano_processo_desp" ;
ordenacaoliquidacoes = "entidade.id asc, data asc, numeroCadastro.numero asc";

for(it in (listaIds.size() > 0 ? listaIds.collate(100) : 1)){
  
  newCriterio = listaIds.size() > 0 ? criterioLiquidacoes.concat(" and empenho.id in (${it.join(',')})") : criterioLiquidacoes;
  
  percorrer(fonteLiquidacoesEmpenhos.busca(campos: camposLiquidacoes, criterio: newCriterio, ordenacao: ordenacaoliquidacoes)){ liquidacao ->
    
    existeMarcador = false
    
    marcadoresRegistro = liquidacao.empenho.marcadores?:"";
    // se não tiver marcador
    if(marcadoresRegistro == "" && marcador != null){
      continuar();
    }else{
      if(marcadoresRegistro != "" && marcador != null){
        for(item2 in marcador){
          if(marcadoresRegistro.expressao(~/$item2$/).encontrouPadrao() == true){
            existeMarcador = true; break;
          }
        }
      }
      // se o marcador do parâmetro for diferente de null porem existeMarcador = false (nenhum marcador está de acordo com o parâemtro)
      if(marcador != null && !existeMarcador){continuar()}
    }  
    
    if(liquidacao.empenho.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA"]){
      idCredor = liquidacao.empenho.credor.id;  
      nomeCredor = liquidacao.empenho.credor.nome;
    }else{
      if(liquidacao.empenho.identificador in ["DIARIA"]){
        idCredor = liquidacao.empenho.diaria.credor.id;
        nomeCredor = liquidacao.empenho.diaria.credor.nome;
      }else{
        if(liquidacao.empenho.identificador in ["PRECATORIO"]){
          idCredor = liquidacao.empenho.precatorio.credor.id;
          nomeCredor = liquidacao.empenho.precatorio.credor.nome;
        }else{
          if(liquidacao.empenho.identificador in ["DIVIDA"]){
            idCredor = liquidacao.empenho.divida.credor.id;
            nomeCredor = liquidacao.empenho.divida.credor.nome;
          }
        }
      }
    }
    
    if(mapaRecursos[liquidacao.empenho.id]){
      map = mapaRecursos[liquidacao.empenho.id];
      numeroRec = utilitarios.formatarCampo(mascarasRecursos[map.exercicioAno], map.numeroRecurso);
    }else{
      numeroRec =  utilitarios.formatarCampo(mascaraRecurso, liquidacao.empenho.recursoVinculo.recurso.numero)
    }
    
    numero_processo = liquidacao.camposAdicionais.padrao.processo_desp?:liquidacao.empenho.camposAdicionais.padrao.processo_compra
    ano_processo = liquidacao.camposAdicionais.padrao.ano_processo_desp?:liquidacao.empenho.camposAdicionais.padrao.ano_processo_desp
    numeroEmp = liquidacao.empenho.numero
    numeroProcesso = "$numero_processo/$ano_processo"
    imprimir "numeroEmp -- $numeroEmp"
    imprimir "numeroProcesso -- $numeroProcesso"
    
    mapa[liquidacao.id] = [
      descricaoliquida : null,
      iddespesanumero: liquidacao.empenho.natureza.id,
      despesanumero: liquidacao.empenho.natureza.numero,
      docs: "",
      idEntidade: liquidacao.entidade.id,
      dataVencimentoLiquidacao: "",
      nomeEntidade: liquidacao.entidade.nome,
      idLiq: liquidacao.id,
      numeroLiq: liquidacao.numeroCadastro.numero,
      dataLiq: liquidacao.data.format('dd/MM/yyyy'),
      valorLiq: liquidacao.valor, 
      valorAnlLiq: 0,
      valorRetLiq: 0,
      valorSaldo: liquidacao.valor,
      numeroEmp: liquidacao.empenho.numero,
      numeroRec: numeroRec,
      numeroFuncao: liquidacao.empenho.despesa.funcao.numero,
      numeroSubfuncao: liquidacao.empenho.despesa.subfuncao.numero,
      numeroPrograma: liquidacao.empenho.despesa.programa.numero,
      numeroAcao: getAcaoFormatada(liquidacao.empenho.despesa.acao.numero),
      numeroDespesa: liquidacao.empenho.despesa.numero,
      numeroNaturezaDesp: utilitarios.formatarCampo(mascaraNaturezaDespesa,liquidacao.empenho.despesa.natureza.numero),
      numeroProcesso: numeroProcesso,
      idCredor: idCredor,
      nomeCredor: nomeCredor,
      numeroOrgao: utilitarios.formatarCampo(mascaraOrganograma,liquidacao.empenho.despesa.organograma.numero),
      anoEmp: liquidacao.empenho.exercicio.ano,
      periodo: periodo,
      descricaoliquida: especificacaoLiquida.equals("S") ? "<b>Especificação: </b>" + liquidacao.especificacao : "",
      listaAssinaturas: listaAssinaturas,
      siaficIdentificacao: siaficIdentificacao
    ]
  }
}

mapa.keySet().collate(200).each{
  Dados.contabilidade.v1.pagamentosVinculosLiquidacoes.busca(
    criterio: 
    "liquidacao.id in (${it.join(',')}) and pagamento.data >= $dataIni and pagamento.data <= $dataFim",
    campos:
    "liquidacao(id), valor"
  ).each{ ipagl ->
    mapa[ipagl.liquidacao.id]['valorSaldo'] -= ipagl.valor 
  }
  
  Dados.contabilidade.v1.anulacoes.vinculosPagamentosLiquidacoes.busca(
    criterio:
    "pagamentoLiquidacao.liquidacao.id in (${it.join(',')}) and pagamentoLiquidacao.pagamento.data >= $dataIni and pagamentoLiquidacao.pagamento.data <= $dataFim",
    campos:
    "valor, pagamentoLiquidacao.liquidacao.id"
  ).each{ ianpagl ->
    mapa[ianpagl.pagamentoLiquidacao.liquidacao.id]['valorSaldo'] += ianpagl.valor
  }
  
  Dados.contabilidade.v1.retencoes.liquidacoes.busca(
    criterio:  
    "liquidacao.id in (${it.join(',')}) and liquidacao.data >= $dataIni and liquidacao.data <= $dataFim",
    campos: 
    "retencaoVinculo.valor, liquidacao.id"  
  ).each{ iliret ->
    mapa[iliret.liquidacao.id]['valorSaldo'] -= iliret.retencaoVinculo.valor
    mapa[iliret.liquidacao.id]['valorRetLiq'] += iliret.retencaoVinculo.valor
  }
  
  Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos.busca(
    criterio: 
    "liquidacao.id in (${it.join(',')}) and anulacao.data >= $dataIni and anulacao.data <= $dataFim",
    campos:
    "anulacao.valor, liquidacao.id"
  ).each{ ilian ->
    mapa[ilian.liquidacao.id]['valorSaldo'] -= ilian.anulacao.valor
    mapa[ilian.liquidacao.id]['valorAnlLiq'] += ilian.anulacao.valor
  }
  
  Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes.busca(
    criterio: 
    "anulacao.liquidacao.id in (${it.join(',')}) and anulacao.data >= $dataIni and anulacao.data <= $dataFim",
    campos:
    "retencaoVinculo.valor, anulacao.liquidacao.id"
  ).each{ ilianret ->
    mapa[ilianret.anulacao.liquidacao.id]['valorSaldo'] += ilianret.retencaoVinculo.valor
  }
  
  Dados.contabilidade.v1.comprovantesLiquidacoes.busca(campos: "liquidacao.id, comprovanteVinculo(comprovante(numero,data,valor))", criterio: "liquidacao.id in (${it.join(',')})").each{ item ->
    docs = ""
    if(mapa[item.liquidacao.id]['docs'] != ""){
      docs += "<br>"
    }
    docs += " Comprovante: Nota fiscal eletrônica: $item.comprovanteVinculo.comprovante.numero "
    dataComprovante = Datas.formatar(item.comprovanteVinculo.comprovante.data,"dd/MM/yyyy")
    docs += " Data: $dataComprovante "
    docs += "  				Valor Comprovante: $item.comprovanteVinculo.comprovante.valor "  
    
    mapa[item.liquidacao.id]['docs'] += docs
  }
  
  Dados.contabilidade.v1.vencimentos.busca(
    criterio: 
    "liquidacao.id in (${it.join(',')})",
    campos: 
    "vencimento.data, liquidacao.id"
  ).each{ ivenc ->
    mapa[ivenc.liquidacao.id]['dataVencimentoLiquidacao'] = Datas.formatar(ivenc.vencimento.data,'dd/MM/yyyy')
  }
}

if(pListasApenasPagos.equals("S")){
  mapa = mapa.findAll{it.value.valorSaldo != 0}
}

mapa.each{ chave, dado ->
  //imprimir JSON.escrever(dado)
  fonte.inserirLinha(dado);
}

//imprimir mapa.size()

return fonte;