def funcDate(param){
  return (param.getClass().getSimpleName() != "String") ? param : Datas.data(
    Integer.valueOf(param.esquerda(4)),
    Integer.valueOf(param.subTexto(3,2)),
    Integer.valueOf(param.direita(2))
  )
}

def CPF_CNPJ = { cpfCnpj ->
  campoFormatado = ""
  if(cpfCnpj.length() == 14){
    campoFormatado = cpfCnpj.subTexto(0,2) + ".";
    campoFormatado += cpfCnpj.subTexto(2,3) + ".";
    campoFormatado += cpfCnpj.subTexto(5,3) + "/";
    campoFormatado += cpfCnpj.subTexto(8,4) + "-";
    campoFormatado += cpfCnpj.subTexto(12,2);
  }else{
    campoFormatado = cpfCnpj.subTexto(0,3) + ".";
    campoFormatado += cpfCnpj.subTexto(3,3) + ".";
    campoFormatado += cpfCnpj.subTexto(6,3) + "-";
    campoFormatado += cpfCnpj.subTexto(9,2);
  }
  return campoFormatado
}

def RETIRA_CARACTERES(str){
  str = str.replaceAll("[ÀÁÂÃÄÅÆ]","A")
  .replaceAll("[àáâãäåæ]","a")
  .replaceAll("[Ç]","C")
  .replaceAll("[ç]","c")
  .replaceAll("[ÈÉÊË]","E")
  .replaceAll("[èéêë]","e")
  .replaceAll("[ÌÍÎÏ]","I")
  .replaceAll("[ìíîï]","i")
  .replaceAll("[Ñ]","N")
  .replaceAll("[ñ]","n")
  .replaceAll("[ÒÓÔÕÖØ]","O")
  .replaceAll("[òóôõöø]","o")
  .replaceAll("[ÙÚÛÜ]","U")
  .replaceAll("[ùúûü]","u")
  .replaceAll("[-.]","")
  .replaceAll("\\s","")
  return str
}

//! OTIMIZAÇÃO: Simplificar ATIVOS_EXECUTADOS
def ATIVOS_EXECUTADOS = { param -> 
  def upper = param.toUpperCase()
  return upper.contains("EXECUTAD") || upper.contains("CANCELAD") || upper.contains("IMPUGNAD") || 
    upper.contains("CONCLUÍD") || upper.contains("CONCLU�D") || upper.contains("ARQUIVAD") || 
    upper.contains("APROVAD") || upper.contains("HOMOLOGAD") || upper.contains("NÃO RECEBID") || 
    upper.contains("NAO RECEBID") || upper.contains("NÃO LIBERAD") || upper.contains("NAO LIBERAD") || 
    upper.contains("LIQUIDAD")
}

try{
  
  def fonteDados = importar "vdc.fonte.dados"
  def script = importar "vdc.script"
  def numeros = importar "vdc.numeros"
  def criterios = importar "vdc.criterios"
  def params = script.resolver(parametros)
  
  def newMapBalanceteCC = [:]
  def newMapContratos = [:]
  def inconsistencias = []
  
  def dataInicial = parametros.dataInicial.valor
  def dataFinal = parametros.dataFinal.valor
  
  def naturezaJuridica = Dados.contabilidade.v1.entidades.busca(campos: "codigoNatureza", criterio: "id = $params.entidadeId", primeiro: true)?.codigoNatureza?:"";
  
  def isGerencialCredor = Dados.contabilidade.v1.configuracaoContaCorrenteComponentes.busca(
    campos: "id, componente(id, descricao), configuracao(id, lote, descricao)",
    criterio: "configuracao.lote = 'Gerencial' and configuracao.descricao = 'Credor' and configuracao.entidade.id = ${params.entidadeId} and configuracao.exercicio.ano = ${params.exercicio}",
    primeiro: true
  )
  
  if(!isGerencialCredor){
    script.anexar([titulo: "Saldo contratual físico versus saldo contratual contábil",
                   validacao: "Foram encontrados credores com saldos contratuais desequilibrados entre físico (Contratos Cloud) versus contábil (Contábil Cloud: grupo \"8.1.2.3 - Execução de obrigações contratuais\") na presente data da validação ${parametros.dataFinal.valor.formatar('dd/MM/yyyy')}.",
                   nomeCampoDescricao: "Informativo",
                   nomeCampoValor: "Credor",
                   inconsistencias: inconsistencias])
    return
  }
  
  def filtroBalancete = "(conta.mascara like '8123*')"  
  def mascaraFiltro = ['${naturezaJuridica == 1210 ? "812310901" : "812319902"}', "8123105"]
  filtroBalancete += "and (conta.mascara not like '".concat(mascaraFiltro.join("*' and conta.mascara not like '")).concat("*')")  
  filtroBalancete += " and conta.tipo = 'A'"
  filtroBalancete += " and lote = 'Gerencial'"
  
  def buscaBalanceteDinamicoCC = { filtro ->
    
    dadosBalanceteDinamicoCC = fonteDados.balanceteDinamicoContaCorrente().busca(
      campos: "conta(mascara),contasCorrentes(contaCorrente(componentes(valor), lote, descricao), saldoAtual), conta(mascara, descricao)",
      criterio: filtro,
      parametros: fonteDados.pathParamsBalanceteDinamicoContaCorrente_GET(params))
    return dadosBalanceteDinamicoCC
  }
  
  for(ln in buscaBalanceteDinamicoCC(filtroBalancete)){
    if(ATIVOS_EXECUTADOS(ln.conta.descricao)) {
      continue;
    }
    
    for(cc in ln.contasCorrentes.findAll{it.contaCorrente.descricao == "Credor"}){
      def chave = cc.contaCorrente.componentes[0].valor
      
      if(newMapBalanceteCC[chave]){
        newMapBalanceteCC[chave].vlDebito += (cc.saldoAtual >= 0.00) ? cc.saldoAtual : 0.00
        newMapBalanceteCC[chave].vlCredito += (cc.saldoAtual <= 0.00) ? cc.saldoAtual.abs() : 0.00
      }else{
        newMapBalanceteCC[chave] = [
          vlDebito: (cc.saldoAtual >= 0.00) ? cc.saldoAtual : 0.00,
          vlCredito: (cc.saldoAtual <= 0.00) ? cc.saldoAtual.abs() : 0.00
        ]
      }
    }
  }
  
  //! OTIMIZAÇÃO 4: Buscar credores de uma só vez e mapear
  def todosOsCPFCNPJ = newMapBalanceteCC.keySet()
  def listCPF = todosOsCPFCNPJ.findAll{it.length() == 11}
  def listCNPJ = todosOsCPFCNPJ.findAll{it.length() == 14}
  def newMapBalanceteCredores = [:]
  
  if(listCPF){
    for(pessoaFisica in listCPF.collate(500)){
      def list = ("'".concat(pessoaFisica.join('\',\'')).concat("'"))
      def fonte = Dados.contabilidade.v1.credores.busca(
        campos: "credorFisica.pessoaFisica.cpf,nome", 
        criterio: "credorFisica.pessoaFisica.cpf in ($list)"
      )
      for(credor in fonte){
        def chave = RETIRA_CARACTERES(credor.credorFisica.pessoaFisica.cpf)
        def dadosBalancete = newMapBalanceteCC[credor.credorFisica.pessoaFisica.cpf]
        newMapBalanceteCredores[chave] = [
          nome: credor.nome.replaceAll(/[^a-zA-Z0-9á-úÁ-Úà-ùÀ-Ùã-õÃ-Õâ-ûÂ-ÛçÇ\s]/, '')
                           .replaceAll(/\s+/, ' ') // Normaliza múltiplos espaços para um só
                           .trim(),
          cpfCnpj: credor.credorFisica.pessoaFisica.cpf,
          vlDebito: dadosBalancete.vlDebito,
          vlCredito: dadosBalancete.vlCredito,
          vlSaldo: dadosBalancete.vlDebito - dadosBalancete.vlCredito
        ]
      }
    }
  }
  
  if(listCNPJ){
    for(pessoaJuridica in listCNPJ.collate(500)){
      def list = ("'".concat(pessoaJuridica.join('\',\'')).concat("'"))
      def fonte = Dados.contabilidade.v1.credores.busca(
        campos: "credorJuridica.pessoaJuridica.cnpj,nome", 
        criterio: "credorJuridica.pessoaJuridica.cnpj in ($list)"
      )
      for(credor in fonte){
        def chave = RETIRA_CARACTERES(credor.credorJuridica.pessoaJuridica.cnpj)
        def dadosBalancete = newMapBalanceteCC[credor.credorJuridica.pessoaJuridica.cnpj]
        newMapBalanceteCredores[chave] = [
          nome: credor.nome.replaceAll(/[^a-zA-Z0-9á-úÁ-Úà-ùÀ-Ùã-õÃ-Õâ-ûÂ-ÛçÇ\s]/, '')
                           .replaceAll(/\s+/, ' ') // Normaliza múltiplos espaços para um só
                           .trim(),
          cpfCnpj: credor.credorJuridica.pessoaJuridica.cnpj,
          vlDebito: dadosBalancete.vlDebito,
          vlCredito: dadosBalancete.vlCredito,
          vlSaldo: dadosBalancete.vlDebito - dadosBalancete.vlCredito
        ]
      }
    }
  }
  
  //! OTIMIZAÇÃO 5: Liberar memória
  newMapBalanceteCC.clear()
  newMapBalanceteCC = null
  
  //! CONTRATOS
  def newRescisoes = [:]
  def newCancelamentos = [:]
  def newSuspensoes = [:]
  def newItensRecebimentos = [:]
  
  def dadosRescisoes = Dados.contratos.v1.contratacoes.rescisoes.busca(
    campos: "dataRescisao, id, contratacao(id)"
  )
  for(rescisao in dadosRescisoes) {
    if(rescisao.dataRescisao > dataFinal){continue;}
    if(!newRescisoes[rescisao.contratacao.id]){
      newRescisoes[rescisao.contratacao.id] = [
        id: rescisao.id,
        data: rescisao.dataRescisao
      ]
    }
  }
  
  def dadosCancelamentos = Dados.contratos.v1.contratos.cancelamento.busca(
    campos: "dataCancelamento, id, contratacao(id)"
  )
  for(cancelamento in dadosCancelamentos) {
    if(cancelamento.dataCancelamento > dataFinal){continue;}
    if(!newCancelamentos[cancelamento.contratacao.id]){
      newCancelamentos[cancelamento.contratacao.id] = [
        id: cancelamento.id,
        data: cancelamento.dataCancelamento
      ]
    }
  }
  
  /*
  def dadosSuspensoes = Dados.contratos.v1.suspensaoContratual.busca(
    campos: "contratacao(id), id, dataSuspensao, dataFinalSuspensao"
  )
  for(suspensoes in dadosSuspensoes) {
    if(suspensoes.dataSuspensao > dataFinal){continue;}
    if(suspensoes.dataFinalSuspensao.ano != 1800 && suspensoes.dataFinalSuspensao <= dataFinal){continue;}
    if(!newSuspensoes[suspensoes.contratacao.id]){
      newSuspensoes[suspensoes.contratacao.id] = [
        id: suspensoes.id,
        data: suspensoes.dataSuspensao
      ]
    }
  }
  */  
  listaContratacoes = [];
  filtroContratacoes = "entidade.id = $params.entidadeId and (ano > 1800 or ano is null) and tipoInstrumento.classificacao != 'ATA' and tipoInstrumento.exigeTermo = true"
  
  dadosContratacoes = Dados.contratos.v1.contratacoes.busca(
    campos: "id, ano,fornecedor.pessoa.cpfCnpj,dataAssinatura,tipoObjeto.tipoObjeto",
    criterio: filtroContratacoes
  ).findAll{
    (it.tipoObjeto.tipoObjeto in ["CONCESSAO" ,"CESSAO_DIREITOS","PERMISSAO","ALIENACAO","SEGUROS_DIREITOS","OUTROS_DIREITOS"]) == false &&
      it.dataAssinatura.ano() != 1800
  }
  
  listaContratacoes = dadosContratacoes*.id
  
  mapCessao = [:];
  mapAditivos = [:];
  mapApostilamentos = [:]
  
  //* CORREÇÃO CON-145895: valor unitário vigente por item da contratação (original ou do último reequilíbrio)
  def valorUnitarioVigente = [:]

  for(ids in listaContratacoes.collate(100)){

    fonteAditivoItens = Dados.contratos.v1.contratacoes.aditivos.itens;
    camposAditivoItens = "id, quantidade, valorItem, valorTotal, aditivo.dataAditivo,aditivo.contratacao.id, contratacaoItem(id, quantidade, valorTotal), contratacaoItem.contratacao.id, aditivo.tipoAditivo.classificacao, aditivo.contratacao(situacao,dataEncerramento,fornecedor.pessoa.cpfCnpj,fornecedor.pessoa.nome),aditivo.fornecedor(pessoa(cpfCnpj,nome))"
    filtroAditivoItens = "entidade.id = $params.entidadeId and aditivo.dataAditivo <= ${dataFinal.format('yyyy-MM-dd')} and aditivo.contratacao.id in (${ids.join(',')})"

    //* CORREÇÃO CON-145895: ordenado por data para identificar o valor unitário vigente antes de cada reequilíbrio
    dadosAditivoItens = fonteAditivoItens.busca(campos: camposAditivoItens, criterio: filtroAditivoItens).collect{ it }.sort{ it.aditivo.dataAditivo }

    for(itemAditivo in dadosAditivoItens) {
      if(itemAditivo.valorTotal == 0) { continue; }
      def contratacaoId = itemAditivo.contratacaoItem.contratacao.id > 0 ? itemAditivo.contratacaoItem.contratacao.id : itemAditivo.aditivo.contratacao.id
      
      if(newRescisoes[contratacaoId] || newCancelamentos[contratacaoId] || newSuspensoes[contratacaoId] || (itemAditivo.aditivo.contratacao.situacao in ["ENCERRADO"] && dataFinal > itemAditivo.aditivo.contratacao.dataEncerramento)){
        continue;
      }
      
      def cnpjFornecedorContrato = itemAditivo.aditivo.fornecedor.pessoa.cpfCnpj?:itemAditivo.aditivo.contratacao.fornecedor.pessoa.cpfCnpj
      chave = RETIRA_CARACTERES(cnpjFornecedorContrato)
      
      if(mapCessao[contratacaoId] && itemAditivo.aditivo.dataAditivo >= mapCessao[contratacaoId].data){
        chave = mapCessao[contratacaoId].novoFornecedor
      }
      
      //* CORREÇÃO CON-145895: no aditivo de REEQUILIBRIO_FINANCEIRO há duas formas de lançamento:
      //*  - item com a quantidade TOTAL do item do contrato: o valorTotal é o valor cheio do item
      //*    (quantidade x novo valor unitário) e somá-lo duplicava o principal do contrato
      //*    (ex.: contrato 164/2025, aditivo 534967 somava 79.330,00). Nesse caso considera-se
      //*    apenas a variação de preço em relação ao valor unitário vigente do item;
      //*  - item com quantidade PARCIAL (saldo reequilibrado): mantém-se o valorTotal do aditivo,
      //*    como já era feito (ex.: contrato 63/2026 da ELEVATE, aditivo 738355).
      def valorItemAditivo = itemAditivo.valorTotal
      
      if(itemAditivo.aditivo.tipoAditivo.classificacao in ['REEQUILIBRIO_FINANCEIRO']){
        def idItemContratacao = itemAditivo.contratacaoItem.id
        def quantidadeItemContrato = itemAditivo.contratacaoItem.quantidade ?: 0
        
        if(quantidadeItemContrato > 0 && itemAditivo.quantidade >= quantidadeItemContrato){
          def unitarioAnterior = valorUnitarioVigente[idItemContratacao] ?: (itemAditivo.contratacaoItem.valorTotal / quantidadeItemContrato)
          valorItemAditivo = (itemAditivo.valorItem - unitarioAnterior) * itemAditivo.quantidade
          valorUnitarioVigente[idItemContratacao] = itemAditivo.valorItem
          
          if(valorItemAditivo == 0) { continue; }
        }
      }

      valorTotal = (itemAditivo.aditivo.tipoAditivo.classificacao in ['SUPRESSAO','PRAZO_SUPRESSAO'] ? (valorItemAditivo * -1) : valorItemAditivo)
      
      if(!mapAditivos[chave]){
        mapAditivos[chave] = [ valor: valorTotal , contratacoesId : [contratacaoId].toSet()]
      }else{
        mapAditivos[chave].valor += valorTotal
        mapAditivos[chave].contratacoesId.add(contratacaoId) 
      }
      
      if(itemAditivo.aditivo.tipoAditivo.classificacao in ['CESSAO_CONTRATUAL']){
        if(!mapCessao[contratacaoId]){
          mapCessao[contratacaoId] = [ 
            data: itemAditivo.aditivo.dataAditivo,
            valorTotal: itemAditivo.valorTotal, 
            novoFornecedor: chave,
            flag: false
          ]
        }
      }
    }
  }
  
  for(map in mapAditivos){
    def ajusteAditivosValores = mapCessao.findAll{map.value.contratacoesId.contains(it.key) && map.key == it.value.novoFornecedor}
    ajusteAditivosValores.each{
      mapAditivos[map.key].valor -= it.value.valorTotal
    }
  }
  
  for(ids in listaContratacoes.collate(100)){
    
    fonteItens = Dados.contratos.v1.contratacoes.apostilamentos.itens;
    camposItens = "valorDiferencaItem, valorItem, valorAtual, contratacaoItem.quantidade, contratacaoItem.qtdAditivo, contratacaoItem.qtdSolFornec, apostilamento.contratacao.fornecedor.pessoa.cpfCnpj, apostilamento.contratacao.ano, apostilamento.contratacao.novoFornecedor.pessoa.cpfCnpj, apostilamento.contratacao.id,apostilamento.contratacao.situacao,apostilamento.contratacao.dataEncerramento, apostilamento.dataApostilamento"
    filtroItens = "entidade.id in ($params.entidadeId) and apostilamento.dataApostilamento <= ${dataFinal.format('yyyy-MM-dd')} and apostilamento.contratacao.id in (${ids.join(',')})"

    dadosItens = fonteItens.busca(criterio: filtroItens, campos: camposItens)

    for(itemItens in dadosItens){

      if(newRescisoes[itemItens.apostilamento.contratacao.id] || newCancelamentos[itemItens.apostilamento.contratacao.id] || newSuspensoes[itemItens.apostilamento.contratacao.id] || (itemItens.apostilamento.contratacao.situacao in ["ENCERRADO"] && dataFinal > itemItens.apostilamento.contratacao.dataEncerramento)){
        continue;
      }

      chave = RETIRA_CARACTERES(itemItens.apostilamento.contratacao.fornecedor.pessoa.cpfCnpj)

      if(mapCessao[itemItens.apostilamento.contratacao.id] && itemItens.apostilamento.dataApostilamento <= mapCessao[itemItens.apostilamento.contratacao.id].data){
        chave = RETIRA_CARACTERES(itemItens.apostilamento.contratacao.novoFornecedor.pessoa.cpfCnpj?:itemItens.apostilamento.contratacao.fornecedor.pessoa.cpfCnpj)
      }

      //* CORREÇÃO CON-140775: valorDiferencaItem (e o qtdeItensPendente usado para
      //* calculá-lo) fica congelado com o saldo pendente no momento da criação do
      //* apostilamento. Quando esse saldo era 0 na criação, o valor gravado fica
      //* zerado, mesmo que hoje exista saldo pendente. Nesse caso, recalcula-se a
      //* diferença usando o saldo pendente "vivo" do item da contratação
      //* (quantidade + qtdAditivo - qtdSolFornec).
      valorDiferencaEfetiva = itemItens.valorDiferencaItem
      if(valorDiferencaEfetiva == 0){
        quantidadePendenteViva = itemItens.contratacaoItem.quantidade + itemItens.contratacaoItem.qtdAditivo - itemItens.contratacaoItem.qtdSolFornec
        valorDiferencaEfetiva = (itemItens.valorItem - itemItens.valorAtual) * quantidadePendenteViva
      }

      if(!mapApostilamentos[chave]){
        mapApostilamentos[chave] = [ valor: valorDiferencaEfetiva ]
      }else{
        mapApostilamentos[chave].valor += valorDiferencaEfetiva
      }

    }
  }
  
  listaSolicitacoes = [];
  def filtroSF = "entidade.id = $params.entidadeId" 
  
  dadosSolicitacoesFornecimento = Dados.contratos.v1.solicitacoesFornecimento.busca(criterio: filtroSF, campos: "id")
  listaSolicitacoes = dadosSolicitacoesFornecimento*.id
  
  for(ids in listaSolicitacoes.collate(100)){
    
    bItensRecC = Dados.contratos.v1.solicitacoesFornecimento.recebimentos.itens;
    camposItensRec = "id,quantidade,valorTotal,solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.contratacao.id,solicitacaoFornecimentoItem.contratacaoItem.id,"
    camposItensRec += "solicitacaoFornecimentoRecebimento.dataProvisoria,solicitacaoFornecimentoRecebimento.dataDefinitiva,"
    camposItensRec += "solicitacaoFornecimentoItem.solicitacaoFornecimento.dataSolicitacao, solicitacaoFornecimentoItem.solicitacaoFornecimento.fornecedor.pessoa(cpfCnpj,nome),solicitacaoFornecimentoItem.solicitacaoFornecimento.contratacaoItem.id"
    
    for(bItensRec in bItensRecC.busca(
      criterio: "entidade.id = $params.entidadeId and solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.id in (${ids.join(',')})",
      campos: camposItensRec)){
      
      dataProvisoria = bItensRec.solicitacaoFornecimentoRecebimento.dataProvisoria?: null;
      dataDefinitiva = bItensRec.solicitacaoFornecimentoRecebimento.dataDefinitiva?: null;
      isDefinitiva = (dataDefinitiva == Datas.data(1800,1,1)) ? false : (funcDate(dataDefinitiva) >= Datas.data(1800,1,1) && funcDate(dataDefinitiva) <= dataFinal)
      
      if(!isDefinitiva) continue;
      
      fornecedorSolicitacao = bItensRec.solicitacaoFornecimentoItem.solicitacaoFornecimento.fornecedor.pessoa.cpfCnpj
      key = [
        idContrato: bItensRec.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.contratacao.id,
        idItem: bItensRec?.solicitacaoFornecimentoItem?.contratacaoItem?.id?:bItensRec.solicitacaoFornecimentoItem.solicitacaoFornecimento.contratacaoItem.id,
        fornecedor: fornecedorSolicitacao
      ]
      
      if(!newItensRecebimentos[key]){
        newItensRecebimentos[key] = [itens: [[
          idItem: bItensRec.id,
          quantidade: bItensRec.quantidade,
          valor: bItensRec.valorTotal
        ]]]
      }else{
        newItensRecebimentos[key].itens << [
          idItem: bItensRec.id,
          quantidade: bItensRec.quantidade,
          valor: bItensRec.valorTotal
        ]
      }
      
    }
    
  }
  
  
  for(ids in listaContratacoes.collate(100)){
    
    bItensContratacaoC = Dados.contratos.v1.contratacoes.itens;
    criteriosItens = "contratacao.entidade.id in ($params.entidadeId) and contratacao.id in (${ids.join(',')})"
    
    camposItens = "contratacao(id,numeroTermo,ano,sequencial,dataAssinatura,situacao,dataEncerramento,valorOriginal,processoAdministrativo(formaEspecial)), contratacao.tipoInstrumento(classificacao,exigeTermo), contratacao(fornecedor(id,pessoa(nome,cpfCnpj))), contratacao.novoFornecedor.pessoa(nome,cpfCnpj), id, numero, quantidade, valorTotal, valorUnitarioPercentual, vlAditivo, vlSolFornec, aditivoItem.id";
    
    for(bItensContratacao in bItensContratacaoC.busca(criterio: criteriosItens, campos: camposItens)){
      
      if(bItensContratacao.contratacao.dataAssinatura > dataFinal) { continue; }
      
      contratacao_fornecedor_id = bItensContratacao.contratacao.fornecedor.id?:"";
      fornecedor = bItensContratacao.contratacao.fornecedor.pessoa.nome.replaceAll(/[^a-zA-Z0-9á-úÁ-Úà-ùÀ-Ùã-õÃ-Õâ-ûÂ-ÛçÇ\s]/, '')
                           .replaceAll(/\s+/, ' ') // Normaliza múltiplos espaços para um só
                           .trim()?:"";
      cpfCnpj = bItensContratacao.contratacao.fornecedor.pessoa.cpfCnpj?:"";
      valorTotal = bItensContratacao.valorTotal?:0.0;
      valorUnitarioPercentual = bItensContratacao.valorUnitarioPercentual?:0.0;
      vlSolFornec = bItensContratacao.vlSolFornec?:0.0;
      idContratacao = bItensContratacao.contratacao.id;
      numeroItem = bItensContratacao.numero;
      vlAditivo = 0.0;
      vlApostilamento = 0.0;
      valorRec = 0.00
      
      //! Aplicar desconto quando houver formaEspecial configurada
      def formaEspecial = bItensContratacao.contratacao.processoAdministrativo?.formaEspecial
      
      if(formaEspecial && formaEspecial in ['MAIOR_DESCONTO_ITEM', 'MAIOR_DESCONTO_TABELA', 'MENOR_TAXA_ADMINISTRATIVA', 'MENOR_ADICIONAL_TABELA']){
        def valorOriginalContratacao = bItensContratacao.contratacao.valorOriginal?:0.0
        
        if(valorOriginalContratacao > 0 && bItensContratacao.valorTotal > 0){
          def fatorDesconto = valorOriginalContratacao / bItensContratacao.valorTotal
          //valorTotal = bItensContratacao.valorTotal * fatorDescontoUsado
          
          //! Comentado devido incidente CON-137797 -> Rever esta lógica pois está impactando em outros contratos, está fazendo com que todos os itens do contrato fiquem com o valor total do contrato, deixando o valor total original maior que o devido quando tem 2 itens.
        }
      }
      
      if(bItensContratacao.contratacao.tipoInstrumento.classificacao == "ATA" || bItensContratacao.contratacao.tipoInstrumento.exigeTermo == false) continue;
      
      if(newRescisoes[idContratacao] || newCancelamentos[idContratacao] || newSuspensoes[idContratacao] || (bItensContratacao.contratacao.situacao in ["ENCERRADO"] && dataFinal > bItensContratacao.contratacao.dataEncerramento)){
        continue;
      }
      
      def temCessao = mapCessao[bItensContratacao.contratacao.id] && 
        mapCessao[bItensContratacao.contratacao.id]?.data < dataFinal
      
      if(!temCessao){
        
        chave = RETIRA_CARACTERES(cpfCnpj)
        
        key = [
          idContrato: bItensContratacao.contratacao.id,
          idItem: bItensContratacao.id,
          fornecedor: chave
        ]
        if(!newItensRecebimentos[key]){
          valorRec = 0.00
        }else{
          valorRec = newItensRecebimentos[key].itens*.valor.sum()
        }
        
        if(mapAditivos[chave]){
          vlAditivo = mapAditivos[chave].valor?:0.0;
        }
        
        if(mapApostilamentos[chave]){
          vlApostilamento = mapApostilamentos[chave].valor?:0.0;
        }
        
        if(bItensContratacao.aditivoItem.id > 0) {
          valorTotal = 0;
        }
        
        if(newMapContratos[chave]){
          newMapContratos[chave].vlTotal += valorTotal
          newMapContratos[chave].vlAditivo = vlAditivo
          newMapContratos[chave].valorRec += valorRec
          newMapContratos[chave].vlApostilamento = vlApostilamento
        }else{
          newMapContratos[chave] = [
            fornecedor: fornecedor,
            cpfCnpj: cpfCnpj,
            vlTotal: valorTotal,
            vlAditivo: vlAditivo,
            valorRec: valorRec,
            vlApostilamento: vlApostilamento
          ]
        }
      } 
      
      if(temCessao){
        
        vlApostilamento = 0.0;
        valorTotal = bItensContratacao.valorTotal?:0.0
        
        formaEspecial = bItensContratacao.contratacao.processoAdministrativo?.formaEspecial
        if(formaEspecial && formaEspecial in ['MAIOR_DESCONTO_ITEM', 'MAIOR_DESCONTO_TABELA', 'MENOR_TAXA_ADMINISTRATIVA', 'MENOR_ADICIONAL_TABELA']){
          def valorOriginalContratacaoCessao = bItensContratacao.contratacao.valorOriginal?:0.0
          
          if(valorOriginalContratacaoCessao > 0 && bItensContratacao.valorTotal > 0){
            def fatorDescontoCessao = valorOriginalContratacaoCessao / bItensContratacao.valorTotal
            valorTotal = bItensContratacao.valorTotal * fatorDescontoCessao
          }
        }
        
        novoChave = RETIRA_CARACTERES(bItensContratacao.contratacao.novoFornecedor.pessoa.cpfCnpj);
        novoFornecedor = bItensContratacao.contratacao.novoFornecedor.pessoa.nome?:"";
        novoCpfCnpj = bItensContratacao.contratacao.novoFornecedor.pessoa.cpfCnpj?:"";
        
        key = [
          idContrato: bItensContratacao.contratacao.id,
          idItem: bItensContratacao.id,
          fornecedor: novoChave
        ]
        
        valorRec = 0.00
        
        if(newItensRecebimentos[key]){
          valorRec = newItensRecebimentos[key].itens*.valor.sum()
        }
        
        def chaveFornecedorAntigo = RETIRA_CARACTERES(bItensContratacao.contratacao.fornecedor.pessoa.cpfCnpj)
        def keyAntigo = [
          idContrato: bItensContratacao.contratacao.id,
          idItem: bItensContratacao.id,
          fornecedor: chaveFornecedorAntigo
        ]
        
        if(newItensRecebimentos[keyAntigo]){
          valorRec += newItensRecebimentos[keyAntigo].itens*.valor.sum()
        }
        
        if(mapApostilamentos[novoChave]){
          vlApostilamento = mapApostilamentos[novoChave].valor?:0.0;
        }
        
        if(mapAditivos[novoChave]){
          vlAditivo = mapAditivos[novoChave].valor?:0.0;
        }
        
        def chaveFornecedorAntigoAditivos = RETIRA_CARACTERES(bItensContratacao.contratacao.fornecedor.pessoa.cpfCnpj)
        if(mapAditivos[chaveFornecedorAntigoAditivos]){
          vlAditivo += mapAditivos[chaveFornecedorAntigoAditivos].valor?:0.0
        }
        
        if(newMapContratos[novoChave]){
          newMapContratos[novoChave].vlTotal += valorTotal
          newMapContratos[novoChave].vlAditivo = vlAditivo
          newMapContratos[novoChave].valorRec += valorRec
          newMapContratos[novoChave].vlApostilamento = vlApostilamento
        }else{
          newMapContratos[novoChave] = [
            fornecedor: novoFornecedor,
            cpfCnpj: novoCpfCnpj,
            vlTotal: valorTotal,
            vlAditivo: vlAditivo,
            valorRec: valorRec,
            vlApostilamento: vlApostilamento
          ]
        }
      }
    }
  }
  
  for(map in newMapContratos){
    newMapContratos[map.key].vlSaldo = (newMapContratos[map.key].vlTotal + newMapContratos[map.key].vlAditivo + newMapContratos[map.key].vlApostilamento) - newMapContratos[map.key].valorRec
  }
  
  //! FORNECEDORES SEM CREDOR: identifica os fornecedores dos contratos que não possuem credor cadastrado no Contábil
  //! Só é verificado quem não está no balancete, pois quem está em newMapBalanceteCredores já teve o credor localizado
  def chavesContratosSemContabil = newMapContratos.keySet().findAll{ !newMapBalanceteCredores.containsKey(it) }
  def credoresLocalizadosContabil = [].toSet()

  for(lotePF in chavesContratosSemContabil.findAll{it.length() == 11}.collate(500)){
    def list = ("'".concat(lotePF.join('\',\'')).concat("'"))
    def fonte = Dados.contabilidade.v1.credores.busca(
      campos: "credorFisica.pessoaFisica.cpf",
      criterio: "credorFisica.pessoaFisica.cpf in ($list)"
    )
    for(credor in fonte){
      credoresLocalizadosContabil << RETIRA_CARACTERES(credor.credorFisica.pessoaFisica.cpf)
    }
  }

  for(lotePJ in chavesContratosSemContabil.findAll{it.length() == 14}.collate(500)){
    def list = ("'".concat(lotePJ.join('\',\'')).concat("'"))
    def fonte = Dados.contabilidade.v1.credores.busca(
      campos: "credorJuridica.pessoaJuridica.cnpj",
      criterio: "credorJuridica.pessoaJuridica.cnpj in ($list)"
    )
    for(credor in fonte){
      credoresLocalizadosContabil << RETIRA_CARACTERES(credor.credorJuridica.pessoaJuridica.cnpj)
    }
  }

  //! CPF/CNPJ fora do padrão (diferente de 11 ou 14 dígitos) não pode ser localizado no Contábil
  //def fornecedoresDocumentoInvalido = chavesContratosSemContabil.findAll{ !(it.length() in [11, 14]) }.toSet()
  //def fornecedoresSemCredorContabil = chavesContratosSemContabil.findAll{ !credoresLocalizadosContabil.contains(it) && !fornecedoresDocumentoInvalido.contains(it) }.toSet()
  def fornecedoresSemCredorContabil = chavesContratosSemContabil.findAll{ !credoresLocalizadosContabil.contains(it)}.toSet()
  
  def listKeyMaps = (newMapBalanceteCredores.keySet() + newMapContratos.keySet()).unique()
  
  for(key in listKeyMaps){
    def isContabil = newMapBalanceteCredores.containsKey(key)
    def isContratos = newMapContratos.containsKey(key)
    
    if(isContratos && isContabil){
      def resultCont = newMapBalanceteCredores[key]
      def resultContra = newMapContratos[key]
      def vlContabil = (resultCont.vlSaldo *-1)
      def diferenca = resultContra.vlSaldo - vlContabil
      
      if(Math.abs(diferenca) > 0.01){
        inconsistencias << [descricao: "Problemas entre o confronto dos saldos contratuais.",
                            valor: resultCont.nome.concat(" (".concat(CPF_CNPJ(resultCont.cpfCnpj)).concat(")")),
                            detalhes: ["Saldo a executar Fisico Contratual": numeros.formata(resultContra.vlSaldo),
                                       "Saldo a executar Contábil Contratual": numeros.formata(vlContabil),
                                       "Diferença": numeros.formata(diferenca)]
                           ]
      }
      continue;
    }
    if(isContabil && !isContratos){
      def resultCont = newMapBalanceteCredores[key]
      def vlContabil = (resultCont.vlSaldo *-1)
      if(vlContabil == 0.00) continue;
      inconsistencias << [descricao: "Problemas entre o confronto dos saldos contratuais.",
                          valor: resultCont.nome.concat(" (".concat(CPF_CNPJ(resultCont.cpfCnpj)).concat(")")),
                          detalhes: ["Saldo a executar Fisico Contratual": numeros.formata(0.00),
                                     "Saldo a executar Contábil Contratual": numeros.formata(vlContabil),
                                     "Diferença": numeros.formata(0.00 - vlContabil)]
                         ]
      continue;
    }
    if(!isContabil && isContratos){
      def resultContra = newMapContratos[key]
      
      if(resultContra.vlSaldo == 0.00) continue;
      
      def descricaoInconsistencia = ""
      if(fornecedoresSemCredorContabil.contains(key)){
        descricaoInconsistencia = "Credor não cadastrado no Contábil: realizar o cadastro do credor (Administrando >> Credor) para resolver diferença apresentada."        							
      }else{
  		descricaoInconsistencia = "Problemas entre o confronto dos saldos contratuais."
      }
            
      //def valorInconsistencia = resultContra.fornecedor.concat(" (".concat(CPF_CNPJ(resultContra.cpfCnpj)).concat(".) "))
      //valorInconsistencia = valorInconsistencia.concat(descricaoInconsistencia)
            
      inconsistencias << [descricao: descricaoInconsistencia,
                          valor: resultContra.fornecedor.concat(" (".concat(CPF_CNPJ(resultContra.cpfCnpj)).concat(")")),
                          detalhes: ["Saldo a executar Fisico Contratual": numeros.formata(resultContra.vlSaldo),
                                     "Saldo a executar Contábil Contratual": numeros.formata(0.00),
                                     "Diferença": numeros.formata(resultContra.vlSaldo - 0.00)]
                         ]
      continue;
    }
  }
  
  inconsistencias.each { imprimir it }
  
  script.anexar([titulo: "Saldo contratual físico versus saldo contratual contábil",
                 validacao: "Foram encontrados credores com saldos contratuais desequilibrados entre físico (Contratos Cloud: itens do contrato, com termo formal) versus contábil (Contábil Cloud: grupo \"8.1.2.3 - Execução de obrigações contratuais\") na presente data da validação ${parametros.dataFinal.valor.formatar('dd/MM/yyyy')}. Pode-se emitir o \"Relatório de Validações Saldo contratual físico versus saldo contratual\", que permitirá verificar de forma analítica a compatibilidade entre os saldos dos contratos e os saldos contábeis.",
                 nomeCampoDescricao: "Informativo",
                 nomeCampoValor: "Credor",
                 inconsistencias: inconsistencias])
  
}catch(msgError){
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "VDC", isMsgApp: true);
  suspender("${msgError.toString()}");
}