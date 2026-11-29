utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  quebra: Esquema.inteiro,
  quebraDescricao: Esquema.caracter,
  id: Esquema.inteiro,
  anulacaoId: Esquema.inteiro,
  entidadeId: Esquema.inteiro,
  numero: Esquema.caracter,
  data: Esquema.caracter,
  valorAnulado: Esquema.numero,
  anulacaoMotivo: Esquema.caracter,
  ordem: Esquema.caracter,
  dataOrdem: Esquema.caracter,
  despesa: Esquema.caracter,
  naturezaDespesa: Esquema.caracter,
  valorOrdem: Esquema.numero,
  saldo: Esquema.numero,
  credor: Esquema.caracter,
  credorId: Esquema.inteiro,
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
];

fonte = Dados.dinamico.v2.novo(esquema);
fontePagamentosEmpenhos = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;

pConsolidado = parametros.pConsolidado.selecionado.valor
pEntidade = parametros.pEntidade.selecionados?.valor
pDataInicial = parametros.pDataInicial.valor.format("yyyy-MM-dd")
pDataFinal = parametros.pDataFinal.valor.format("yyyy-MM-dd")
pAgrupador = parametros.pAgrupador.selecionado?.valor
pCredor = parametros.pCredor.selecionados?.valor
pNumEmpenho = parametros.pNumEmpenho.selecionados?.valor
pTipoRecurso = parametros.pTipoRecurso.selecionado.valor
pNivelRecurso = parametros.pNivelRecurso.selecionado?.valor?.toInteger()
pConteudoNivel = parametros.pConteudoNivel.selecionados?.valor
pRecurso = parametros.pRecurso.selecionados?.valor
pNaturezaDespesa = parametros.pNaturezaDespesa.selecionados?.valor
pOrganograma = parametros.pOrganograma.selecionados?.valor
pAcao = parametros.pAcao.selecionados?.valor
pFuncao = parametros.pFuncao.selecionados?.valor
pSubFuncao = parametros.pSubFuncao.selecionados?.valor
pMotivo = parametros.pMotivo.selecionado.valor
pAssinatura = parametros.pAssinatura?.valor
pExercicio = parametros.pDataFinal.valor.ano

// importação de utilitários
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
configuracoesOrcamentarias = utilitarios.configuracoesCloud(pExercicio);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};

// pegando as formatações das mascaras de configurações do sistema
mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

idOrganograma = idOrganograma.id

if(pConsolidado == 'N' && !pEntidade) {
  suspender("Para emissão deste relatório deve ser informado uma ou mais entidades.");
}
if(pConteudoNivel && !pNivelRecurso){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do recurso, \né necessário selecionar um nível!")
}
if(pRecurso && pConteudoNivel){
  suspender("\n[ERRO] - Não é possível aplicar o filtro por recurso e \npor conteúdo do nível de um recurso ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}
if(pNivelRecurso && !pConteudoNivel){
  suspender("\n[ERRO] - É necessário informar um conteúdo válido para o nível do recurso escolhido!")  
}


if(pRecurso || pTipoRecurso != "TODOS" || pConteudoNivel){
  
  idConfigRecurso = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configRecurso(id)",criterio : "exercicio.ano = $pExercicio", primeiro : true)?.configRecurso?.id?:null
  
  filtroList = []
  niveisRecurso = []
  
  if(idConfigRecurso == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de recurso válida!")
  }
  
  //Monta a lista de recursos de acordo com os parâmetros selecionados
  listaIdsRecursos = [];
  fonteRecursos = Dados.contabilidade.v1.recursos;
  
  filtroRecursos = "configuracao.id = $idConfigRecurso"

  if(pRecurso){
    filtroRecursos += " and numero in ('${pRecurso.join("', '")}')"; 
  }
  
  if(pTipoRecurso == "ORDINARIO"){
    filtroRecursos += " and tipo = 'ORDINARIO'";
  }else if(pTipoRecurso == "VINCULADO"){
    filtroRecursos += " and tipo = 'VINCULADO'";
  }
  
  if(pConteudoNivel){
    
    niveisRecurso = Dados.contabilidade.v1.niveisRecursos.busca(
      campos: "nivel, descricao, digitos",
      criterio : "configuracao.id = $idConfigRecurso"
    ).collect{it}.sort{it.nivel}
    for(it in pConteudoNivel){
      if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
        suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível Recurso' aceita somente números! \nConteúdo com erro : ${it}")
      }
    }
    
    def qtdAnt = (niveisRecurso.findAll{it.nivel < pNivelRecurso}.size() > 0) ? niveisRecurso.findAll{it.nivel < pNivelRecurso}.digitos.sum() : 0
    imprimir "qtdAnt: $qtdAnt"
    def nvRecurso = niveisRecurso.find{it.nivel == pNivelRecurso}
    for(it in pConteudoNivel){
      def aux = nvRecurso.digitos - "$it".tamanho()
      if(aux < 0){
        suspender("\n[ERRO] O conteúdo do nível do recurso informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvRecurso.nivel}-${nvRecurso.descricao}' aceita no máximo ${nvRecurso.digitos} caracteres, \nconteúdo informado ${it}!")
      }
      filtroList.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
    }
    filtroRecursos += " and (${filtroList.collect{"${it}"}.join(' or ')})"
  }
  
  dadosRecursos = fonteRecursos.busca(criterio: filtroRecursos, campos: "id, numero, tipo, superavitFinanceiro")
  
  percorrer (dadosRecursos) { itemRecursos ->
    listaIdsRecursos << itemRecursos.id
  }
  

  listaIdsRecursos = (listaIdsRecursos.size() > 0) ? listaIdsRecursos.unique() : [0]
}

criterioAnulacoes = "anulacao.data >= $pDataInicial and anulacao.data <= $pDataFinal and restoPagar = false"

if(pEntidade){
  criterioAnulacoes += " and anulacao.entidade.id in (${pEntidade.join(', ')})"
}

if(pCredor){
  criterioAnulacoes += " and pagamento.empenho.credor.id in (${pCredor.join(', ')})"
}

if(pNumEmpenho){
  criterioAnulacoes += " and pagamento.empenho.numeroCadastro.numero in (${pNumEmpenho.join(', ')})"
}

if(pRecurso || pTipoRecurso != "TODOS" || pConteudoNivel){
  criterioAnulacoes += " and (pagamento.empenho.recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')}) or pagamento.empenho.recursoVinculoDetalhamento.id in (${listaIdsRecursos.join(',')}))";
}


if(pNaturezaDespesa){
  criterioAnulacoes += " and (";
  percorrer(pNaturezaDespesa) {
    item = item.replace("?", "_")
    if(indice == 0){
      criterioAnulacoes += "pagamento.empenho.despesa.natureza.numero like '$item%'"; 
    } else {
      criterioAnulacoes +=" or pagamento.empenho.despesa.natureza.numero like '$item%'"; 
    }    
  }
  criterioAnulacoes += ")";
}

if(pOrganograma){
  p_organograma_aux = ""
  criterioAnulacoes += " and (";
  percorrer(pOrganograma){
    if(p_organograma_aux != ""){
      p_organograma_aux += ","
    }
    p_organograma_aux += "'$item'"
  }
  
  fonteConfigOrganograma = Dados.contabilidade.v1.organogramas;
  camposConfigOrganograma = "configuracao.id,nivel,numero,descricao,numeroFormatado,numeroFormatadoReduzido";
  criterioConfigOrganograma = "configuracao.id = $idOrganograma and numero in ($p_organograma_aux)"    
  
  //percorre a fonte de organogramas para identificar o numero formatado 
  percorrer(fonteConfigOrganograma.busca(campos:camposConfigOrganograma, criterio:criterioConfigOrganograma, ordenacao:"numero asc")){ configOrganograma ->
    percorrer(pOrganograma){
      if(configOrganograma.numero == item){
        numOrganograma = configOrganograma.numeroFormatadoReduzido;
        o =  Caracteres.substituir(numOrganograma,".", "");
        if(indice == 0){
          criterioAnulacoes += "pagamento.empenho.despesa.organograma.numero like '$o%'"; 
        } else {
          criterioAnulacoes +=" or pagamento.empenho.despesa.organograma.numero like '$o%'"; 
        }  
        parar();
      }
    }
  }
  criterioAnulacoes += ")";
}

index = 0
if(pAcao) {
  criterioAnulacoes += " and ("
  for(item in pAcao){
    o =  Caracteres.substituir(item,".", "");
    if(index == 0){
      criterioAnulacoes += "pagamento.empenho.despesa.acao.numero like '$o%'";
    } else {
      criterioAnulacoes +=" or pagamento.empenho.despesa.acao.numero like '$o%'"
    }
    index++
      } 
  
  criterioAnulacoes += ")"
}

if(pFuncao){
  criterioAnulacoes += " and pagamento.empenho.despesa.funcao.id in (${pFuncao.join(', ')})"
}

if(pSubFuncao){
  criterioAnulacoes += " and pagamento.empenho.despesa.subfuncao.id in (${pSubFuncao.join(', ')})"
}

// array de assinturas
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(pAssinatura)

mapAnulacoes = [:]

dadosPagamentosEmpenhos = fontePagamentosEmpenhos.busca(criterio: criterioAnulacoes, ordenacao: "numeroCadastro.numero", campos: "id, anulacao(id, data, valor, motivo, entidade(id, nome)), pagamento(data, empenho(recursoVinculo(recurso(id, numero, descricao)), recursoVinculoDetalhamento(recurso(id, numero, descricao)), credor(id, nome), despesa(organograma(id, numero, descricao), numero), divida(credor(id, nome)), diaria(credor(id, nome)), identificador, natureza(numero), precatorio(credor(id, nome))), baixa(valor), numeroCadastro(numero)), numeroCadastro(numero)").each{ itemAnulacoes ->
  
  identificador = itemAnulacoes.pagamento.empenho.identificador
  
  if(identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA"]){
    nomeCredor = itemAnulacoes.pagamento.empenho.credor.nome
    credorId = itemAnulacoes.pagamento.empenho.credor.id
  }else{
    nomeCredor = itemAnulacoes.pagamento.empenho."${identificador.minusculo}".credor.nome
    credorId = itemAnulacoes.pagamento.empenho."${identificador.minusculo}".credor.id
  }
  
  quebra = pAgrupador.equals("E") ? itemAnulacoes.anulacao.entidade.id : pAgrupador.equals("O") ? itemAnulacoes.pagamento.empenho.despesa.organograma.id : pAgrupador.equals("C") ? credorId : pAgrupador.equals("R") ? itemAnulacoes.pagamento.empenho.recursoVinculo.recurso.id ?: itemAnulacoes.pagamento.empenho.recursoVinculoDetalhamento.recurso.id : ""

  quebraDescricao = pAgrupador.equals("E") ? "Entidade: " + itemAnulacoes.anulacao.entidade.nome : pAgrupador.equals("O") ? "Organograma: " + utilitarios.formatarCampo(mascaraOrganograma, itemAnulacoes.pagamento.empenho.despesa.organograma.numero) + ' - ' + itemAnulacoes.pagamento.empenho.despesa.organograma.descricao: pAgrupador.equals("C") ? "Credor: " + nomeCredor : pAgrupador.equals("R") ? "Recurso: " + utilitarios.formatarCampo(mascaraRecurso, itemAnulacoes.pagamento.empenho.recursoVinculo.recurso.numero ?: itemAnulacoes.pagamento.empenho.recursoVinculoDetalhamento.recurso.numero) + ' - ' + itemAnulacoes.pagamento.empenho.recursoVinculo.recurso.descricao ?: itemAnulacoes.pagamento.empenho.recursoVinculoDetalhamento.recurso.descricao : ""
  
  //imprimir itemAnulacoes
  chave = itemAnulacoes.id
  
  mapAnulacoes[chave] = [
    quebra: quebra,
    quebraDescricao: quebraDescricao,
    id: itemAnulacoes.id,
    anulacaoId: itemAnulacoes.anulacao.id,
    entidadeId: itemAnulacoes.anulacao.entidade.id,
    numero: itemAnulacoes.numeroCadastro.numero,
    data: itemAnulacoes.anulacao.data.format("dd/MM/yyyy"),
    valorAnulado: itemAnulacoes.anulacao.valor,
    ordem: itemAnulacoes.pagamento.numeroCadastro.numero,
    dataOrdem: itemAnulacoes.pagamento.data.format("dd/MM/yyyy"),
    despesa: itemAnulacoes.pagamento.empenho.despesa.numero,
    naturezaDespesa: utilitarios.formatarCampo(mascaraNaturezaDespesa, itemAnulacoes.pagamento.empenho.natureza.numero),
    valorOrdem: itemAnulacoes.pagamento.baixa.valor,
    saldo: itemAnulacoes.pagamento.baixa.valor - itemAnulacoes.anulacao.valor,
    credorId: credorId,
    credor: nomeCredor,
    anulacaoMotivo: itemAnulacoes.anulacao.motivo,
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao,
  ]
}

mapAnulacoes = mapAnulacoes.sort{a, b -> a.value.get('quebraDescricao') <=> b.value.get('quebraDescricao') ?: a.value.get('numero') <=> b.value.get('numero')}

mapAnulacoes.each{ chave, valor ->
  //imprimir valor
  fonte.inserirLinha(valor)
}

retornar fonte;