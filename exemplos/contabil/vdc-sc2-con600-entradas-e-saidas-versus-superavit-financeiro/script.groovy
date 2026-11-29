// [VDC-SC2] CON600 - Entradas e Saídas versus Superávit Financeiro

def fonteDados = importar "vdc.fonte.dados"
def script = importar "vdc.script"
def numeros = importar "vdc.numeros"
def criterios = importar "vdc.criterios"
def dataFim = parametros.dataFinal.valor.format('dd/MM/yyyy')
def params = script.resolver(parametros)
def inconsistencias = []
params.put('dataInicial',Datas.data(params.exercicio,1,1).format('yyyy-MM-dd'))

def mesInicial = params.dataInicial.substring(5,7).toInteger();
def mesFinal = params.dataFinal.substring(5,7).toInteger();
def utils = importar("utilitarios_contabil_cloud")

def getTipoDocumento = { param ->
  def tipoLancamento = ""
  switch (param){
    case 'LANCAMENTO_CONTABIL' : tipoLancamento = "Lançamento Contábil" ; break ;
    case 'ESTORNO_LANCAMENTO_CONTABIL' : tipoLancamento = "Estorno do Lançamento Contábil" ; break ;
    case 'LANCAMENTO_ABERTURA' : tipoLancamento = "Lançamento de Abertura" ; break ;
    case 'LANCAMENTO_ENCERRAMENTO' : tipoLancamento = "Lançamento de Encerramento" ; break ;
    case 'SALDO_INICIAL' : tipoLancamento = "Lancamento de Saldos Iniciais" ; break ;
    case 'TRANSFERENCIA_BANCARIA' : tipoLancamento = "Transferencia Bancária" ; break ;
    case 'AJUSTE_BANCARIO' : tipoLancamento = "Ajuste Bancário" ; break ;
    case 'DESPESA_PPA' : tipoLancamento = "Despesas do PPA" ; break ;
    case 'RECEITA_PPA' : tipoLancamento = "Receitas do PPA" ; break ;
    case 'RECEITA_LDO' : tipoLancamento = "Receitas da LDO" ; break ;
    case 'DESPESA_LDO' : tipoLancamento = "Despesas da LDO" ; break ;
    case 'DESPESA_LOA' : tipoLancamento = "Despesa da LOA" ; break ;
    case 'RECEITA_LOA' : tipoLancamento = "Receitas da LOA" ; break ;
    case 'BLOQUEIO' : tipoLancamento = "Bloqueio" ; break ;
    case 'DESBLOQUEIO' : tipoLancamento = "Desbloqueio" ; break ;
    case 'EMPENHO' : tipoLancamento = "Empenho" ; break ;
    case 'ANULACAO_EMPENHO' : tipoLancamento = "Anulação de Empenho" ; break ;
    case 'EM_LIQUIDACAO' : tipoLancamento = "Em Liquidação" ; break ;
    case 'ANULACAO_EM_LIQUIDACAO' : tipoLancamento = "Anulação de Em Liquidação" ; break ;
    case 'LIQUIDACAO' : tipoLancamento = "Liquidação" ; break ;
    case 'ANULACAO_LIQUIDACAO' : tipoLancamento = "Anulação de Liquidação" ; break ;
    case 'PAGAMENTO' : tipoLancamento = "Pagamento" ; break ;
    case 'ANULACAO_PAGAMENTO' : tipoLancamento = "Anulação de Pagamento" ; break ;
    case 'ARRECADACAO_ORCAMENTARIA' : tipoLancamento = "Arrecadação Orçamentária" ; break ;
    case 'ANULACAO_ARRECADACAO_ORCAMENTARIA' : tipoLancamento = "Anulação de Arrecadação Orçamentária" ; break ;
    case 'ARRECADACAO_EXTRA_ORCAMENTARIA' : tipoLancamento = "Arrecadação Extra Orçamentária" ; break ;
    case 'ANULACAO_ARRECADACAO_EXTRA_ORCAMENTARIA' : tipoLancamento = "Anulação de Arrecadação Extra Orçamentária" ; break ;
    case 'DEVOLUCAO_RECEITA' : tipoLancamento = "Devolução da Receita" ; break ;
    case 'LANCAMENTO_RECEITA' : tipoLancamento = "Lançamento da Receita" ; break ;
    case 'ANULACAO_LANCAMENTO_RECEITA' : tipoLancamento = "Anulação de Lançamento da Receita" ; break ;
    case 'PRESTACAO_CONTAS_ADIANTAMENTO' : tipoLancamento = "Prestação de Contas de Adiantamento" ; break ;
    case 'ANULACAO_PRESTACAO_CONTAS_ADIANTAMENTO' : tipoLancamento = "Anulação de Prestação de Contas de Adiantamento" ; break ;
    case 'PROGRAMACAO_FINANCEIRA_RECEITA' : tipoLancamento = "Programação Financeira da Receita" ; break ;
    case 'DIVIDA' : tipoLancamento = "Dívida" ; break ;
    case 'ACRESCIMO_DIVIDA' : tipoLancamento = "Acrescimo da Dívida" ; break ;
    case 'CANCELAMENTO_PRINCIPAL_DIVIDA' : tipoLancamento = "Cancelamento Principal da Dívida" ; break ;
    case 'CANCELAMENTO_JUROS_DIVIDA' : tipoLancamento = "Cancelamento de Juros da Dívida" ; break ;
    case 'CANCELAMENTO_ENCARGOS_DIVIDA' : tipoLancamento = "Cancelamento de Encargos da Dívida" ; break ;
    case 'CREDITO_ORCAMENTARIO' : tipoLancamento = "Crédito Orçamentária" ; break ;
    case 'ALTERACAO_ORCAMENTARIA_RECEITA' : tipoLancamento = "Alteração Orçamentária da Receita" ; break ;
    case 'DESPESA_EXTRA' : tipoLancamento = "Despesa Extra" ; break ;
    case 'ANULACAO_DESPESA_EXTRA' : tipoLancamento = "Anulação da Despesa Extra" ; break ;
    case 'ANULACAO_DOTACAO_ORCAMENTARIA' : tipoLancamento = "Anulação de Dotação Orçamentária" ; break ;
    case 'PROGRAMACAO_FINANCEIRA_DESPESA' : tipoLancamento = "Programação Financeira da Despesa" ; break ;
    case 'PRECATORIO' : tipoLancamento = "Precatório" ; break ;
    case 'ACRESCIMO_PRECATORIO' : tipoLancamento = "Acrescimo do Precatório" ; break ;
    case 'CANCELAMENTO_PRECATORIO' : tipoLancamento = "Cancelamento do Precatório" ; break ;
    case 'INCORPORACAO_JUROS_DIVIDA' : tipoLancamento = "Incorporação de Juros da Dívida" ; break ;
    case 'INCORPORACAO_ENCARGOS_DIVIDA' : tipoLancamento = "Incorporação de Encargos da Dívida" ; break ;
    case 'APLICACAO_BANCARIA' : tipoLancamento = "Aplicação Bancária" ; break ;
    case 'RESGATE_APLICACAO_BANCARIA' : tipoLancamento = "Resgate de Aplicação Bancária" ; break ;
    case 'AJUSTE_BANCARIO' : tipoLancamento = "Ajuste Bancário" ; break ;
    case 'DEPOSITO_BANCARIO' : tipoLancamento = "Deposito Bancário" ; break ;
    case 'SAQUE_BANCARIO' : tipoLancamento = "Saque Bancário" ; break ;
    case 'CONVENIO_RECEBIDO' : tipoLancamento = "Convênio Recebido" ; break ;
    case 'CONVENIO_REPASSADO' : tipoLancamento = "Convênio Repassado" ; break ;
    case 'PRESTACAO_CONTAS_CONVENIO_RECEBIDO' : tipoLancamento = "Prestação de Contas de Convênio Recebido" ; break ;
    case 'PRESTACAO_CONTAS_CONVENIO_REPASSADO' : tipoLancamento = "Prestação de Contas de Convênio Repassado" ; break ;
    case 'ADITIVO_CONVENIO_RECEBIDO' : tipoLancamento = "Aditivo de Convênio Recebido" ; break ;
    case 'ADITIVO_CONVENIO_REPASSADO' : tipoLancamento = "Aditivo de Convênio Repassado" ; break ;
    case 'TRANSFERENCIA' : tipoLancamento = "Transferencia" ; break ;
    case 'DESCONTO_ADIANTAMENTO_FERIAS' : tipoLancamento = "Desconto de Adiantamento de Férias" ; break ;
    case 'DESCONTO_ADIANTAMENTO_13_SALARIO' : tipoLancamento = "Desconto de Adiantamento de 13º Salário" ; break ;
    case 'DESCONTO_ADIANTAMENTO_REMUNERACAO' : tipoLancamento = "Desconto de Adiantamento de Remuneração" ; break ;
    case 'APROPRIACAO_FERIAS' : tipoLancamento = "Apropriação de Férias" ; break ;
    case 'APROPRIACAO_13_SALARIO' : tipoLancamento = "Apropriação do 13º Salário" ; break ;
    case 'APROPRIACOES_DIVERSAS' : tipoLancamento = "Apropriações Diversas" ; break ;
    case 'BAIXA_APROPRIACAO_FERIAS' : tipoLancamento = "Baixa de Apropriação de Férias" ; break ;
    case 'BAIXA_APROPRIACAO_13_SALARIO' : tipoLancamento = "Baixa de Apropriação do 13º Salário" ; break ;
    case 'BAIXA_APROPRIACOES_DIVERSAS' : tipoLancamento = "Baixa de Apropriações Diversas" ; break ;
    case 'INSCRICAO_DIVIDA_ATIVA' : tipoLancamento = "Inscrição da Dívida Ativa" ; break ;
    case 'CANCELAMENTO_DIVIDA_ATIVA' : tipoLancamento = "Cancelamento da Dívida Ativa" ; break ;
    case 'PRESCRICAO_DIVIDA_ATIVA' : tipoLancamento = "Prescrição da Dívida Ativa" ; break ;
    case 'CONTRATACAO' : tipoLancamento = "Contratação" ; break ;
    case 'RESCISAO_CONTRATACAO' : tipoLancamento = "Rescisão da Contratação" ; break ;
    case 'ADITIVO_CONTRATO' : tipoLancamento = "Aditivo de Contrato" ; break ;
    case 'APOSTILAMENTO_CONTRATO' : tipoLancamento = "Apostilamento de Contrato" ; break ;
    default: tipoLancamento = "N/A" ;
  }
  return tipoLancamento
}


def getEspecificacaoTCE = { espec -> 
    switch(espec.toString()) {
        case '500' : return '500 - Recursos não Vinculados de Impostos';
        case '501' : return '501 - Outros Recursos não Vinculados';
        case '540' : return '540 - Transferências do FUNDEB - Impostos e Transferências de Impostos';
        case '541' : return '541 - Transferências do FUNDEB - Complementação da União - VAAF';
        case '542' : return '542 - Transferências do FUNDEB - Complementação da União - VAAT';
        case '543' : return '543 - Transferências do FUNDEB - Complementação da União - VAAR';
        case '544' : return '544 - Recursos de Precatórios do FUNDEF';
        case '550' : return '550 - Transferência do Salário-Educação';
        case '551' : return '551 - Transferências de Recursos do FNDE referentes ao Programa Dinheiro Direto na Escola (PDDE)';
        case '552' : return '552 - Transferências de Recursos do FNDE referentes ao Programa Nacional de Alimentação Escolar (PNAE)';
        case '553' : return '553 - Transferências de Recursos do FNDE Referentes ao Programa Nacional de Apoio ao Transporte Escolar (PNATE)';
        case '559' : return '559 - Outros Recursos Vinculados à Educação';
        case '569' : return '569 - Outras Transferências de Recursos do FNDE';
        case '570' : return '570 - Transferências do Governo Federal referentes a Convênios e Instrumentos Congêneres vinculados à Educação';
        case '571' : return '571 - Transferências do Estado referentes a Convênios e Instrumentos Congêneres vinculados à Educação';
        case '572' : return '572 - Transferências de Municípios referentes a Convênios e Instrumentos Congêneres vinculados à Educação';
        case '573' : return '573 - Royalties do Petróleo e Gás Natural Vinculados à Educação';
        case '574' : return '574 - Operações de Crédito Vinculadas à Educação';
        case '575' : return '575 - Outras Transferências de Convênios e Instrumentos Congêneres vinculados à Educação';
        case '576' : return '576 - Transferências de Recursos dos Estados para programas de educação';
        case '599' : return '599 - Outros Recursos Vinculados à Educação';
        case '600' : return '600 - Transferências Fundo a Fundo de Recursos do SUS provenientes do Governo Federal - Bloco de Manutenção das Ações e Serviços Públicos de Saúde';
        case '601' : return '601 - Transferências Fundo a Fundo de Recursos do SUS provenientes do Governo Federal - Bloco de Estruturação da Rede de Serviços Públicos de Saúde';
        case '602' : return '602 - Transferências Fundo a Fundo de Recursos do SUS provenientes do Governo Federal - Blc de Manut Ações e Serv Públic de Saúde COVID-19 bojo da ação 21C0';
        case '603' : return '603 - Transferências Fundo a Fundo de Recursos do SUS provenientes do Governo Federal - Blc de Manut Ações e Serv Públic de Saúde COVID-19 bojo da ação 21C0';
        case '604' : return '604 - Transferências provenientes do Governo Federal destinadas ao vencimento dos agentes comunitários de saúde e dos agentes de combate às endemias';
        case '621' : return '621 - Transferências Fundo a Fundo de Recursos do SUS provenientes do Governo Estadual';
        case '622' : return '622 - Transferências Fundo a Fundo de Recursos do SUS provenientes dos Governos Municipais';
        case '631' : return '631 - Transferências do Governo Federal referentes a Convênios e Instrumentos Congêneres vinculados à Saúde';
        case '632' : return '632 - Transferências do Estado referentes a Convênios e Instrumentos Congêneres vinculados à Saúde';
        case '633' : return '633 - Transferências de Municípios referentes a Convênios Instrumentos Congêneres vinculados à Saúde';
        case '634' : return '634 - Operações de Crédito vinculadas à Saúde';
        case '635' : return '635 - Royalties do Petróleo e Gás Natural vinculados à Saúde';
        case '636' : return '636 - Outras Transferências de Convênios e Instrumentos Congêneres vinculados à Saúde';
        case '659' : return '659 - Outros Recursos Vinculados à Saúde';
        case '660' : return '660 - Transferência de Recursos do Fundo Nacional de Assistência Social - FNAS';
        case '661' : return '661 - Transferência de Recursos dos Fundos Estaduais de Assistência Social';
        case '662' : return '662 - Transferências de Recursos dos Fundos Municipais de Assistência Social';
        case '665' : return '665 - Transferências de Convênios e Instrumentos Congêneres vinculados à Assistência Social';
        case '669' : return '669 - Outros Recursos Vinculados à Assistência Social';
        case '700' : return '700 - Outras Transferências de Convênios ou Instrumentos Congêneres da União';
        case '701' : return '701 - Outras Transferências de Convênios ou Instrumentos Congêneres dos Estados';
        case '702' : return '702 - Outras Transferências de Convênios ou Instrumentos Congêneres dos Municípios';
        case '703' : return '703 - Outras Transferências de Convênios ou Instrumentos Congêneres de outras Entidades';
        case '704' : return '704 - Transferências da União Referentes a Compensações Financeiras pela Exploração de Recursos Naturais';
        case '705' : return '705 - Transferências dos Estados Referentes a Compensações Financeiras pela Exploração de Recursos Naturais';
        case '706' : return '706 - Transferência Especial da União';
        case '707' : return '707 - Transferências da União – inciso I do art. 5º da Lei Complementar 173/2020';
        case '708' : return '708 - Transferência da União Referente à Compensação Financeira de Recursos Minerais';
        case '709' : return '709 - Transferência da União referente à Compensação Financeira de Recursos Hídricos';
        case '710' : return '710 - Transferência Especial dos Estados';
        case '711' : return '711 - Demais Transferências Obrigatórias não Decorrentes de Repartições de Receitas.';
        case '712' : return '712 - Transferências Fundo a Fundo de Recursos do Fundo Penitenciário - FUNPEN';
        case '713' : return '713 - Transferências Fundo a Fundo de Recursos do Fundo de Segurança Pública - FSP';
        case '714' : return '714 - Transferências Fundo a Fundo de Recursos do Fundo de Amparo ao Trabalhador - FAT';
        case '715' : return '715 - Transferências Destinadas ao Setor Cultural - LC nº 195/2022 – Art. 5º - Audiovisual';
        case '716' : return '716 - Transferências Destinadas ao Setor cultural - LC nº 195/2022 – Art. 8º - Demais Setores da Cultura';
        case '717' : return '717 - Assistência Financeira Transporte Coletivo – Art. 5º Inciso IV EC nº 123/2022';
        case '718' : return '718 - Auxílio Financeiro – Outorga Crédito Tributário ICMS – Art. 5º Inciso V EC nº 123/2022';
        case '719' : return '719 - Transferências da Política Nacional Aldir Blanc de Fomento à Cultura - Lei nº 14.399/2022';
        case '749' : return '749 - Outras vinculações de transferências';
        case '750' : return '750 - Recursos da Contribuição de Intervenção no Domínio Econômico - CIDE';
        case '751' : return '751 - Recursos da Contribuição para o Custeio do Serviço de Iluminação Pública - COSIP';
        case '752' : return '752 - Recursos Vinculados ao Trânsito';
        case '753' : return '753 - Recursos Provenientes de Taxas Contribuições e Preços Públicos';
        case '754' : return '754 - Recursos de Operações de Crédito';
        case '755' : return '755 - Recursos de Alienação de Bens/Ativos - Administração Direta';
        case '756' : return '756 - Recursos de Alienação de Bens/Ativos - Administração Direta';
        case '757' : return '757 - Recursos de Depósitos Judiciais – Lides das quais o Ente faz parte';
        case '758' : return '758 - Recursos de Depósitos Judiciais – Lides das quais o Ente não faz parte';
        case '759' : return '759 - Recursos Vinculados a Fundos';
        case '760' : return '760 - Recursos de Emolumentos Taxas e Custas';
        case '761' : return '761 - Recursos Vinculados ao Fundo de Combate e Erradicação da Pobreza';
        case '799' : return '799 - Outras Vinculações Legais';
        case '800' : return '800 - Recursos Vinculados ao RPPS - Fundo em Capitalização (Plano Previdenciário)';
        case '801' : return '801 - Recursos Vinculados ao RPPS - Fundo em Repartição (Plano Financeiro)';
        case '802' : return '802 - Recursos Vinculados ao RPPS - Taxa de Administração';
        case '862' : return '862 - Recursos de Depósitos de Terceiros';
        case '869' : return '869 - Outros Recursos Extraorçamentários';
        case '880' : return '880 - Recursos Próprios dos Consórcios';
        case '899' : return '899 - Outros Recursos Vinculados';        
        case '980' : return '980 - Recursos a Classificar';
        case '990' : return '990 - Outros Recursos Vinculados';
        default : return "${espec}";
    }

}


def mascaraEscrituracaoFiltro = [
  "8211102",
  "6212",
  "6213",
  "45112",
  "4512201",
  "45132",
  "6319",
  "6329",
  "4641102",
  "4641202",
  "4641302",
  "4641402",
  "4641502",
  "6221301",
  "6221302",
  "6221303",
  "6221304",
  "35112",
  "35132",
  "3512201",
  "351320202",
  "34511",
  "34521",
  "3614103",
  "1134104",
  "3651103",
  "3651203",
  "3651303",
  "3651403",
  "3651503",
  "8211101"
]
def filterBL = "(conta.mascara like '".concat(mascaraEscrituracaoFiltro.join("*' or conta.mascara like '")).concat("*')")
def mapRecurso = [:]

def getUltimoDiaMes = { mes, ano ->
  mes = mes.toInteger();
  ano = ano.toInteger();
  return ultimoDia = (mes == 12 ? (Datas.data(ano,mes,31)) : (Datas.data(ano,(mes+1),1) - 1.dia) )
}

def findKeyRecurso = { especificacao ->
  grupoEspecificacao = ""
  switch(especificacao){
    default: grupoEspecificacao = especificacao; break;
  }
  return grupoEspecificacao
}

def configRC = [
  "exercicio": params.exercicio,
  "entidadeId": params.entidadeId,
  "configuracaoPlanoContasId": params.planoContasId
]

def fonteBalanceteDinamicoContaCorrente = Dados.contabilidade.v1.registroContabil.busca(
  campos: "valor, data, tipo, identificacao, historico,documento(documentoEscrituracaoId,tipo), registroContabilId, id, contasCorrentes(componentes(posicao, propriedade, valor), lote, descricao, tipo, valor, chaveContaCorrente), conta(id, mascara, mascaraFormatada, mascaraReduzida, mascaraReduzidaFormatada, descricao, tipo, nivel), exercicio(ano), configuracao(id, descricao)",
  criterio: filterBL.concat(" and data >= ${params.dataInicial} and data <= ${params.dataFinal} and contasCorrentes.lote = 'e-Sfinge'"),
  parametros: configRC
)

for(items in fonteBalanceteDinamicoContaCorrente){ 
  def contaCorrenteValidacao = items.contasCorrentes.findAll{
    it.lote == 'e-Sfinge' && 
      it.componentes.find{it.propriedade in ['Fonte de recurso','Destinação de recurso']}
  }
  for(cc in contaCorrenteValidacao){
    
    def keyRecurso = findKeyRecurso((cc.componentes.find{it.propriedade in ['Fonte de recurso','Destinação de recurso']}?.valor?:"000000").subTexto(1,3))

    if(keyRecurso == "000"){
      continue
    }    
    
    if(!mapRecurso[keyRecurso]){
      mapRecurso[keyRecurso] = [
        "superavit_inicial_1": (items.conta.mascara =~/^8211101.*|^8211102.*/ && ['I','A'].contains(items.identificacao)) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00,
        "arrecadacoes_2"     : (items.conta.mascara =~/^6212.*|^6213.*/ && 'D' == items.identificacao) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00,
        "transf_recebida_3"  : (items.conta.mascara =~/^45112.*|^4512201.*|^45132.*/ && 'D' == items.identificacao) && !(items.conta.mascara =~/^451320202.*/) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00,
        "cancel_passivos_4"  : (items.conta.mascara =~/^6319.*|^6329.*|^4641102.*|^4641202.*|^4641302.*|^4641402.*|^4641502.*/ && 'D' == items.identificacao) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00,
        "empenhado_5"        : (items.conta.mascara =~/^6221301.*|^6221302.*|^6221303.*|^6221304.*/ && 'D' == items.identificacao) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00,
        "transf_concedida_6" : (items.conta.mascara =~/^35112.*|^35132.*|^3512201.*|^351320202.*/ && 'D' == items.identificacao) ? (cc.tipo == "D" ? cc.valor : cc.valor*-1) : 0.00,
        "perdas_rpps_7"      : (items.conta.mascara =~/^34511.*|^34521.*|^3614103.*/ && 'D' == items.identificacao) ? (cc.tipo == "D" ? cc.valor : cc.valor*-1) : 0.00,
        "saidas_irreg_cx_8"  : (items.conta.mascara =~/^1134104.*/ && 'D' == items.identificacao) ? (cc.tipo == "D" ? cc.valor : cc.valor*-1) : 0.00,
        "transf_F_P_9"       : (items.conta.mascara =~/^3651103.*|^3651203.*|^3651303.*|^3651403.*|^3651503.*/ && 'D' == items.identificacao) ? (cc.tipo == "D" ? cc.valor : cc.valor*-1) : 0.00,
        "superavit_final_10" : (items.conta.mascara =~/^8211101.*|^8211102.*/) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00,
        "superavit_inicial"  : 0.00,
        "entradas"           : 0.00,
        "saidas"             : 0.00,
        "superavit_final"    : 0.00,
        "superavitDif"       : 0.00,
        "contas"             : [:]
      ]
    }else{
      mapRecurso[keyRecurso] << [
        "superavit_inicial_1": mapRecurso[keyRecurso].superavit_inicial_1 + ((items.conta.mascara =~/^8211101.*|^8211102.*/ && ['I','A'].contains(items.identificacao)) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00),
        "arrecadacoes_2"     : mapRecurso[keyRecurso].arrecadacoes_2 + ((items.conta.mascara =~/^6212.*|^6213.*/ && 'D' == items.identificacao) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00),
        "transf_recebida_3"  : mapRecurso[keyRecurso].transf_recebida_3 + ((items.conta.mascara =~/^45112.*|^4512201.*|^45132.*/ && 'D' == items.identificacao) && !(items.conta.mascara =~/^451320202.*/) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00),
        "cancel_passivos_4"  : mapRecurso[keyRecurso].cancel_passivos_4 + ((items.conta.mascara =~/^6319.*|^6329.*|^4641102.*|^4641202.*|^4641302.*|^4641402.*|^4641502.*/ && 'D' == items.identificacao) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00),
        "empenhado_5"        : mapRecurso[keyRecurso].empenhado_5 + ((items.conta.mascara =~/^6221301.*|^6221302.*|^6221303.*|^6221304.*/ && 'D' == items.identificacao) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00),
        "transf_concedida_6" : mapRecurso[keyRecurso].transf_concedida_6 + ((items.conta.mascara =~/^35112.*|^35132.*|^3512201.*|^351320202.*/ && 'D' == items.identificacao) ? (cc.tipo == "D" ? cc.valor : cc.valor*-1) : 0.00),
        "perdas_rpps_7"      : mapRecurso[keyRecurso].perdas_rpps_7 + ((items.conta.mascara =~/^34511.*|^34521.*|^3614103.*/ && 'D' == items.identificacao) ? (cc.tipo == "D" ? cc.valor : cc.valor*-1) : 0.00),
        "saidas_irreg_cx_8"  : mapRecurso[keyRecurso].saidas_irreg_cx_8 + ((items.conta.mascara =~/^1134104.*/ && 'D' == items.identificacao) ? (cc.tipo == "D" ? cc.valor : cc.valor*-1) : 0.00),
        "transf_F_P_9"       : mapRecurso[keyRecurso].transf_F_P_9 + ((items.conta.mascara =~/^3651103.*|^3651203.*|^3651303.*|^3651403.*|^3651503.*/ && 'D' == items.identificacao) ? (cc.tipo == "D" ? cc.valor : cc.valor*-1) : 0.00),
        "superavit_final_10" : mapRecurso[keyRecurso].superavit_final_10 + ((items.conta.mascara =~/^8211101.*|^8211102.*/) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00)
      ]
    }
    if(items.conta.mascara =~/^1.*|^2.*|^6221301.*|^6311.*|^6315.*|^6316.*|^63171.*|^8211101.*|8211102.*/){
      if(!mapRecurso[keyRecurso].contas[items.conta.id]){
        mapRecurso[keyRecurso].contas[items.conta.id] = items.conta
      }
    }
  }
}

def listaValidacaoMacro = []
mapRecurso.sort{it.key}.each{
  mapRecurso[it.key].put('entradas', mapRecurso[it.key].arrecadacoes_2 + mapRecurso[it.key].transf_recebida_3 + mapRecurso[it.key].cancel_passivos_4)
  mapRecurso[it.key].put('saidas', mapRecurso[it.key].empenhado_5 + mapRecurso[it.key].transf_concedida_6 + mapRecurso[it.key].perdas_rpps_7 + mapRecurso[it.key].saidas_irreg_cx_8 + mapRecurso[it.key].transf_F_P_9)
  mapRecurso[it.key].put('superavitDif', mapRecurso[it.key].superavit_inicial_1 + mapRecurso[it.key].entradas - mapRecurso[it.key].saidas - mapRecurso[it.key].superavit_final_10)
  if(mapRecurso[it.key].superavitDif != 0.00){
    linha = "${getEspecificacaoTCE(it.key)}||"
    linha += "${numeros.formata(BigDecimal.valueOf(mapRecurso[it.key].superavit_inicial_1))}|" 
    linha += "${numeros.formata(BigDecimal.valueOf(mapRecurso[it.key].entradas))}|" 
    linha += "${numeros.formata(BigDecimal.valueOf(mapRecurso[it.key].saidas))}|" 
    linha += "${numeros.formata(BigDecimal.valueOf(mapRecurso[it.key].superavit_final_10))}|" 
    linha += "${numeros.formata(BigDecimal.valueOf(mapRecurso[it.key].superavitDif))}"
    listaValidacaoMacro.add(linha)
  }
}
imprimir JSON.escrever(listaValidacaoMacro)

def mapCausaOrigem = [:]

if(listaValidacaoMacro.size() > 0){
  def especificacoesCausaOrigem = mapRecurso.findAll{it.value.superavitDif != 0.00}.keySet()
  def fonteRegistroContabil = Dados.contabilidade.v1.registroContabil.busca(
    campos: "valor, data, tipo, identificacao, historico,documento(documentoEscrituracaoId,tipo), registroContabilId, id, contasCorrentes(componentes(posicao, propriedade, valor), lote, descricao, tipo, valor, chaveContaCorrente), conta(id, mascara, mascaraFormatada, mascaraReduzida, mascaraReduzidaFormatada, descricao, tipo, nivel), exercicio(ano), configuracao(id, descricao)",
    criterio: filterBL.concat(" and data >= ${params.dataInicial} and data <= ${params.dataFinal} and identificacao.tipo = 'D' and contasCorrentes.lote = 'e-Sfinge'"),
    //TODO : tentar filtrar depois de componentes.valor like '_${items.key}*'
    parametros : configRC)
  for(RC in fonteRegistroContabil){
    def contaCorrenteValidacao = RC.contasCorrentes.findAll{
      it.lote == 'e-Sfinge' && 
        it.componentes.find{it.propriedade in ['Fonte de recurso','Destinação de recurso']}
    }

    for(cc in contaCorrenteValidacao){
      def chaveEspecificacao = findKeyRecurso((cc.componentes.find{it.propriedade in ['Fonte de recurso','Destinação de recurso']}?.valor?:"000000").subTexto(1,3))
      if(!especificacoesCausaOrigem.contains(chaveEspecificacao)){
        continue
      }
      def idDoc = RC.documento.tipo == "SALDO_INICIAL" ? "1" : RC.documento.documentoEscrituracaoId
      keyMap = "${chaveEspecificacao}_${idDoc}"
      if(!mapCausaOrigem[keyMap]){
        mapCausaOrigem[keyMap] = [
          "dataLançamento"         : RC.data,
          "tipoDocumento"          : getTipoDocumento(RC.documento.tipo),
          "tipoLancamento"         : RC.tipo,
          "idDocumentoEscrituracao": RC.documento.documentoEscrituracaoId,
          "especificacao"          : chaveEspecificacao,
          "historico"              : RC.historico,
          "arrecadacoes_2"         : (RC.conta.mascara =~/^6212.*|^6213.*/) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00,
          "transf_recebida_3"      : (RC.conta.mascara =~/^45112.*|^4512201.*|^45132.*/) && !(RC.conta.mascara =~/^451320202.*/) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00,
          "cancel_passivos_4"      : (RC.conta.mascara =~/^6319.*|^6329.*|^4641102.*|^4641202.*|^4641302.*|^4641402.*|^4641502.*/) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00,
          "empenhado_5"            : (RC.conta.mascara =~/^6221301.*|^6221302.*|^6221303.*|^6221304.*/) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00,
          "transf_concedida_6"     : (RC.conta.mascara =~/^35112.*|^35132.*|^3512201.*|^351320202.*/) ? (cc.tipo == "D" ? cc.valor : cc.valor*-1) : 0.00,
          "perdas_rpps_7"          : (RC.conta.mascara =~/^34511.*|^34521.*|^3614103.*/) ? (cc.tipo == "D" ? cc.valor : cc.valor*-1) : 0.00,
          "saidas_irreg_cx_8"      : (RC.conta.mascara =~/^1134104.*/) ? (cc.tipo == "D" ? cc.valor : cc.valor*-1) : 0.00,
          "transf_F_P_9"           : (RC.conta.mascara =~/^3651103.*|^3651203.*|^3651303.*|^3651403.*|^3651503.*/) ? (cc.tipo == "D" ? cc.valor : cc.valor*-1) : 0.00,
          "superavit_final_10"     : (RC.conta.mascara =~/^8211101.*|^8211102.*/) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00,
          "superavit_inicial"      : 0.00,
          "entradas"               : 0.00,
          "saidas"                 : 0.00,
          "superavit_final"        : 0.00,
          "superavitDif"           : 0.00
        ]
      }else{
        mapCausaOrigem[keyMap] << [
          "arrecadacoes_2"     : mapCausaOrigem[keyMap].arrecadacoes_2 + ((RC.conta.mascara =~/^6212.*|^6213.*/) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00),
          "transf_recebida_3"  : mapCausaOrigem[keyMap].transf_recebida_3 + ((RC.conta.mascara =~/^45112.*|^4512201.*|^45132.*/) && !(RC.conta.mascara =~/^451320202.*/) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00),
          "cancel_passivos_4"  : mapCausaOrigem[keyMap].cancel_passivos_4 + ((RC.conta.mascara =~/^6319.*|^6329.*|^4641102.*|^4641202.*|^4641302.*|^4641402.*|^4641502.*/) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00),
          "empenhado_5"        : mapCausaOrigem[keyMap].empenhado_5 + ((RC.conta.mascara =~/^6221301.*|^6221302.*|^6221303.*|^6221304.*/) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00),
          "transf_concedida_6" : mapCausaOrigem[keyMap].transf_concedida_6 + ((RC.conta.mascara =~/^35112.*|^35132.*|^3512201.*|^351320202.*/) ? (cc.tipo == "D" ? cc.valor : cc.valor*-1) : 0.00),
          "perdas_rpps_7"      : mapCausaOrigem[keyMap].perdas_rpps_7 + ((RC.conta.mascara =~/^34511.*|^34521.*|^3614103.*/) ? (cc.tipo == "D" ? cc.valor : cc.valor*-1) : 0.00),
          "saidas_irreg_cx_8"  : mapCausaOrigem[keyMap].saidas_irreg_cx_8 + ((RC.conta.mascara =~/^1134104.*/) ? (cc.tipo == "D" ? cc.valor : cc.valor*-1) : 0.00),
          "transf_F_P_9"       : mapCausaOrigem[keyMap].transf_F_P_9 + ((RC.conta.mascara =~/^3651103.*|^3651203.*|^3651303.*|^3651403.*|^3651503.*/) ? (cc.tipo == "D" ? cc.valor : cc.valor*-1) : 0.00),
          "superavit_final_10" : mapCausaOrigem[keyMap].superavit_final_10 + ((RC.conta.mascara =~/^8211101.*|^8211102.*/) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00)
        ]
      }
      
    }
  }
  for(it in mapCausaOrigem.sort{it.value.especificacao}){ 
    mapCausaOrigem[it.key].put('entradas', mapCausaOrigem[it.key].arrecadacoes_2 + mapCausaOrigem[it.key].transf_recebida_3 + mapCausaOrigem[it.key].cancel_passivos_4)
    mapCausaOrigem[it.key].put('saidas', mapCausaOrigem[it.key].empenhado_5 + mapCausaOrigem[it.key].transf_concedida_6 + mapCausaOrigem[it.key].perdas_rpps_7 + mapCausaOrigem[it.key].saidas_irreg_cx_8 + mapCausaOrigem[it.key].transf_F_P_9)
    mapCausaOrigem[it.key].put('superavitDif', mapCausaOrigem[it.key].entradas - mapCausaOrigem[it.key].saidas - mapCausaOrigem[it.key].superavit_final_10)
    if(it.value.superavitDif != 0.00){
      def linha = [descricao: it.value.tipoDocumento,
                   valor: it.value.dataLançamento.formatar("dd/MM/yyyy"),
                   detalhes: ["Id doc.": "${it.value.idDocumentoEscrituracao}",
                              "Especificação": "$it.value.especificacao",
                              "Entrada": numeros.formata(it.value.entradas),
                              "Saída": numeros.formata(it.value.saidas),
                              "Superavit": numeros.formata(it.value.superavit_final_10),
                              "Dif.": numeros.formata(it.value.superavitDif),
                              "Histórico": it.value.historico]]
      inconsistencias << linha
    }
  }
}

imprimir inconsistencias.size()

def validacao = "Foram encontrados desequilíbrios entre Entradas e Saídas versus Superávit Financeiro para a(s) seguinte(s) especificação(ções) na presente data da validação ${dataFim}.[SC2]"
validacao += listaValidacaoMacro.join('[SC2]')


script.anexar([titulo: "CON600 - Entradas e Saídas versus Superávit Financeiro",
               validacao: validacao,
               correcao: "Emita o relatório 'Balancete de Verificação' no Contábil (Cloud) e analise as diferenças apresentadas. Abaixo listamos possíveis causas origens das diferenças:",
               nomeCampoDescricao: "Documento",
               nomeCampoValor: "Data",
               inconsistencias: inconsistencias])
