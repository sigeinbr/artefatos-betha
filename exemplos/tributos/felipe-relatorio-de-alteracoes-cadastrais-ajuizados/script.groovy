// ====================================================================
// SCRIPT MASTER: RELATÓRIO DE ALTERAÇÕES CADASTRAIS (AJUIZADOS)
// Arquitetura: Cross-Module Relacional (codigo -> idUnico) com Rastreabilidade
// ====================================================================

imprimir 'INICIO SCRIPT - RELATÓRIO DE ALTERAÇÕES (CROSS-MODULE RELACIONAL)'

def paramInicio = parametros.dataInicio?.valor
def paramFim = parametros.dataFim?.valor

if (!paramInicio || !paramFim) {
    imprimir "ERRO FATAL: Preencha as datas de Início e Fim na tela."
    return 
}

def dataInicioStr = paramInicio.format('yyyy-MM-dd')
def dataFimStr = paramFim.format('yyyy-MM-dd')
def dhInicio = "${dataInicioStr}T00:00:00"
def dhFim = "${dataFimStr}T23:59:59"

// Definição exata da ordem das colunas solicitada
def arqCsv = Arquivo.novo("Relatorio_Alteracoes_${dataInicioStr}_a_${dataFimStr}.csv", 'csv')
def cabecalho = [
    'Nome_Novo', 
    'Nome_Antigo', 
    'CPF_CNPJ_Novo', 
    'CPF_CNPJ_Antigo', 
    'Endereco_Novo', 
    'Endereco_Antigo', 
    'Data_Modificacao'
]
arqCsv.escrever(cabecalho.join(';'))
arqCsv.novaLinha()

def fonteHistorico = Dados.tributos.v2.contribuintes.historico
def fonteDividasTrib = Dados.tributos.v2.dividas
def fonteDividasProc = Dados.procuradoria.v1.dividas

def ultimoIdHistorico = 0L
def processando = true
def mapaAlteracoesPorId = [:] 

imprimir "Fase 1: Mapeando histórico (Tributos) de ${dhInicio} até ${dhFim}..."

// FASE 1: Coleta do Histórico
while (processando) {
    def filtroHist = "id > ${ultimoIdHistorico} and dhMovimentacao >= '${dhInicio}' and dhMovimentacao <= '${dhFim}'"
    def dadosHistorico = null
    
    try {
        dadosHistorico = fonteHistorico.busca(criterio: filtroHist, ordenacao: "id asc", limite: 200)
    } catch (Exception e) {
        imprimir "ERRO FATAL na API de Histórico: ${e.message}"
        break
    }
    
    if (dadosHistorico && dadosHistorico.size() > 0) {
        dadosHistorico.each { hist ->
            def idContribuinte = hist?.idContribuinte
            if (idContribuinte && hist?.alteracaoCadastral) {
                if (!mapaAlteracoesPorId.containsKey(idContribuinte)) {
                    mapaAlteracoesPorId[idContribuinte] = [
                        dataModificacao: hist.dhMovimentacao,
                        nomeNovo: "", nomeAntigo: "", cpfNovo: "", cpfAntigo: "",
                        endNovo: [], endAntigo: [] 
                    ]
                }
                
                hist.alteracaoCadastral.each { alt ->
                    def campo = alt?.campo ?: ""
                    def anterior = alt?.anterior ?: ""
                    def atual = alt?.atual ?: ""
                    
                    if (campo == 'nome') {
                        mapaAlteracoesPorId[idContribuinte].nomeAntigo = anterior
                        mapaAlteracoesPorId[idContribuinte].nomeNovo = atual
                    } else if (campo == 'cpfCnpj') {
                        mapaAlteracoesPorId[idContribuinte].cpfAntigo = anterior
                        mapaAlteracoesPorId[idContribuinte].cpfNovo = atual
                    } else if (campo.startsWith('enderecos')) {
                        if (anterior) mapaAlteracoesPorId[idContribuinte].endAntigo << anterior
                        if (atual) mapaAlteracoesPorId[idContribuinte].endNovo << atual
                    }
                }
            }
        }
        ultimoIdHistorico = dadosHistorico.last().id
        if (dadosHistorico.size() < 200) processando = false
    } else {
        processando = false
    }
}

imprimir "-> Sucesso Fase 1: ${mapaAlteracoesPorId.size()} contribuintes com alterações encontradas."

if (mapaAlteracoesPorId.isEmpty()) {
    imprimir "Nenhum dado alterado no período. Encerrando script."
    Resultado.arquivo(arqCsv)
    return
}

imprimir "Fase 2: Relacionando Dívidas no Tributos (codigo)..."

// FASE 2: Mapeia codigo da Dívida (Tributos) -> idContribuinte
def mapaCodigoDivParaContribuinte = [:]
def idsContribuintes = mapaAlteracoesPorId.keySet().toList()

idsContribuintes.collate(40).each { loteIds ->
    def clausulaIn = loteIds.join(',')
    def filtroTrib = "contribuinte.id in (${clausulaIn})"
    
    try {
        def dividasTrib = fonteDividasTrib.busca(criterio: filtroTrib, limite: 5000)
        
        dividasTrib?.each { div ->
            if (div?.codigo) {
                mapaCodigoDivParaContribuinte[div.codigo.toString()] = div.contribuinte.id
            }
        }
    } catch(Exception e) {
        imprimir "ERRO API Tributos (Fase 2): ${e.message}"
    }
}

imprimir "-> Sucesso Fase 2: ${mapaCodigoDivParaContribuinte.size()} códigos de dívidas rastreados."

if (mapaCodigoDivParaContribuinte.isEmpty()) {
    imprimir "Nenhuma dívida encontrada para esses contribuintes. Encerrando."
    Resultado.arquivo(arqCsv)
    return
}

imprimir "Fase 3: Verificando Ajuizamento na Procuradoria (idUnico)..."

// FASE 3: Busca na Procuradoria se o idUnico está AJUIZADO
def idsContribuintesAjuizados = []
def codigosParaProcuradoria = mapaCodigoDivParaContribuinte.keySet().toList()

codigosParaProcuradoria.collate(40).each { loteCodigos ->
    def clausulaCodigos = loteCodigos.join(',')
    def filtroProc = "idUnico in (${clausulaCodigos}) and controleDivida = 'AJUIZADA'"
    
    try {
        def dividasProc = fonteDividasProc.buscar(criterio: filtroProc)
        
        dividasProc?.each { dp ->
            def sit = dp?.situacaoDivida ?: ""
            
            if (sit == 'ABERTO' || sit == 'PARCELADA') {
                def chaveCross = dp.idUnico.toString()
                def idContrib = mapaCodigoDivParaContribuinte[chaveCross]
                
                if (idContrib) {
                    idsContribuintesAjuizados << idContrib
                } else {
                    imprimir "ALERTA: Dívida idUnico ${chaveCross} encontrada na Procuradoria, mas não mapeada no Tributos!"
                }
            }
        }
    } catch(Exception e) {
        imprimir "ERRO API Procuradoria (Fase 3): ${e.message}"
    }
}

idsContribuintesAjuizados = idsContribuintesAjuizados.unique()
imprimir "-> Sucesso Fase 3: ${idsContribuintesAjuizados.size()} contribuintes confirmados com Ajuizamento!"

// FASE 4: Escrever o Relatório na Ordem Exata
def totalExportado = 0
idsContribuintesAjuizados.each { idAjuizado ->
    def dados = mapaAlteracoesPorId[idAjuizado]
    if (dados) {
        // Parse de Data Seguro
        def dataStr = ""
        if (dados.dataModificacao) {
            try {
                if (dados.dataModificacao instanceof java.util.Date) {
                    dataStr = dados.dataModificacao.format("dd/MM/yyyy HH:mm:ss")
                } else {
                    def dataParseada = Date.parse("yyyy-MM-dd'T'HH:mm:ss", dados.dataModificacao.toString().take(19))
                    dataStr = dataParseada.format("dd/MM/yyyy HH:mm:ss")
                }
            } catch (Exception e) {
                dataStr = dados.dataModificacao.toString().take(10)
            }
        }
        
        def strEndNovo = dados.endNovo.join(", ")
        def strEndAntigo = dados.endAntigo.join(", ")
        
        // Simetria exata com o array 'cabecalho'
        def linha = [
            dados.nomeNovo,
            dados.nomeAntigo,
            dados.cpfNovo ? "${dados.cpfNovo}\t" : "", 
            dados.cpfAntigo ? "${dados.cpfAntigo}\t" : "",
            strEndNovo,
            strEndAntigo,
            dataStr
        ].join(';')
        
        arqCsv.escrever(linha)
        arqCsv.novaLinha()
        totalExportado++
    }
}

Resultado.arquivo(arqCsv)
imprimir "FIM SCRIPT | Total de contribuintes ajuizados exportados no CSV: ${totalExportado}"


/*fonteDividas = Dados.tributos.v2.dividas;
filtroDividas = "codigo = '343'"
dadosDividas = fonteDividas.busca(criterio: filtroDividas)
percorrer (dadosDividas) { itemDividas ->
  imprimir itemDividas
}*/

/*fonteContribuintes = Dados.tributos.v2.contribuintes;
filtroContribuintes = "codigo in ('55','75')"
dadosContribuintes = fonteContribuintes.busca(criterio: filtroContribuintes)

MEI = 'NAO'

percorrer (dadosContribuintes) { itemContribuintes ->
  se (itemContribuintes.pessoaJuridica.optanteMei == "SIM") {
    MEI = 'SIM'
  }
  
  imprimir "id: ${itemContribuintes.id} | Codigo: ${itemContribuintes.codigo} | optanteSimplesNacional: ${itemContribuintes.pessoaJuridica.optanteMei} | MEI: ${MEI}"
}*/


/*fonteManutencoesCalculos = Dados.tributos.v2.manutencoesCalculos;
filtroManutencoesCalculos = "tipoSolicitacao = 'IMUNIDADE'"
dadosManutencoesCalculos = fonteManutencoesCalculos.busca(criterio: filtroManutencoesCalculos)
percorrer (dadosManutencoesCalculos) { itemManutencoesCalculos ->
  imprimir "ID: ${itemManutencoesCalculos.id} | Abrangencia: ${itemManutencoesCalculos.abrangencia.descricao} | anoVigencia: ${itemManutencoesCalculos.anoVigencia} | idBeneficioFiscal: ${itemManutencoesCalculos.beneficioFiscal.id} | dtRequerimento: ${itemManutencoesCalculos.dataRequerimento.format('yyyy-MM-dd')} | dtIniVigencia: ${itemManutencoesCalculos.dataIniVigencia.format('yyyy-MM-dd')} | dtFimVigencia: ${itemManutencoesCalculos.dataFimVigencia.format('yyyy-MM-dd')} | idManutencoesCalculos: ${itemManutencoesCalculos.idManutencoesCalculos} | justificativa: ${itemManutencoesCalculos.justificativa} | nroProcesso: ${itemManutencoesCalculos.numeroProcesso} | observacao: ${itemManutencoesCalculos.observacao} | idRequerente: ${itemManutencoesCalculos.requerente.id} | situacao: ${itemManutencoesCalculos.situacao.descricao} | tipoRequerimento: ${itemManutencoesCalculos.tipoRequerimento.descricao} | tipoSolicitacao: ${itemManutencoesCalculos.tipoSolicitacao.descricao} | tipoVigencia: ${itemManutencoesCalculos.tipoVigencia.descricao} | ${itemManutencoesCalculos}"
}*/

/*fonteImoveis = Dados.tributos.v2.imoveis;
filtroImoveis = "codigo = 9"
dadosImoveis = fonteImoveis.busca(criterio: filtroImoveis)
percorrer (dadosImoveis) { itemImoveis ->
  imprimir itemImoveis.id, itemImoveis.codigo, itemImoveis
}*/

/*fonteCreditosTributarios = Dados.tributos.v2.creditosTributarios;
filtroCreditosTributarios = "id = 2242"
dadosCreditosTributarios = fonteCreditosTributarios.busca(criterio: filtroCreditosTributarios)
percorrer (dadosCreditosTributarios) { itemCreditosTributarios ->
  imprimir itemCreditosTributarios
}*/

/*fonteImoveis = Dados.tributos.v2.imoveis;
filtroImoveis = "codigo = 9"
dadosImoveis = fonteImoveis.busca(criterio: filtroImoveis)
percorrer (dadosImoveis) { itemImoveis ->
  
  fonteCamposAdicionais = Dados.tributos.v2.imoveis.camposAdicionais;
  filtroCamposAdicionais = "idImovel = ${itemImoveis.id} and ano in (2023) "
  dadosCamposAdicionais = fonteCamposAdicionais.busca(criterio: filtroCamposAdicionais)
  percorrer (dadosCamposAdicionais) { itemCamposAdicionais ->
    imprimir itemCamposAdicionais
  }
}

fonteCamposAdicionais = Dados.tributos.v2.camposAdicionais;
filtroCamposAdicionais = " titulo = 'Topografia do terreno' or tituloCampoPai = 'Topografia do terreno' "
dadosCamposAdicionais = fonteCamposAdicionais.busca(criterio: filtroCamposAdicionais)
percorrer (dadosCamposAdicionais) { itemCamposAdicionais ->
  imprimir itemCamposAdicionais
}*/



/*fonteCamposAdicionais = Dados.tributos.v2.camposAdicionais;
filtroCamposAdicionais = "tituloCampoPai = 'Topografia do terreno'"
dadosCamposAdicionais = fonteCamposAdicionais.busca(criterio: filtroCamposAdicionais)
percorrer (dadosCamposAdicionais) { itemCamposAdicionais ->
  imprimir "Filho: ${itemCamposAdicionais.campoAdicionalFilho.id} | " + itemCamposAdicionais
}*/



/*fonteManutencoesCalculos = Dados.tributos.v2.manutencoesCalculos;
filtroManutencoesCalculos = "idManutencoesCalculos in (89,90,109,111)"
dadosManutencoesCalculos = fonteManutencoesCalculos.busca(criterio: filtroManutencoesCalculos)
percorrer (dadosManutencoesCalculos) { itemManutencoesCalculos ->
  imprimir itemManutencoesCalculos
}*/

/*fonteCreditosTributarios = Dados.tributos.v2.creditosTributarios;
filtroCreditosTributarios = "abreviatura = 'IPTU'"
dadosCreditosTributarios = fonteCreditosTributarios.busca(criterio: filtroCreditosTributarios)
percorrer (dadosCreditosTributarios) { itemCreditosTributarios ->
  imprimir itemCreditosTributarios
}*/


/*fonteCreditosTributarios = Dados.tributos.v2.manutencoesCalculos.creditosTributarios;
filtroCreditosTributarios = "id >= 1" //224177298"
dadosCreditosTributarios = fonteCreditosTributarios.busca(criterio: filtroCreditosTributarios)
percorrer (dadosCreditosTributarios) { itemCreditosTributarios ->
  imprimir itemCreditosTributarios
}*/

/*fonteV2 = Dados.tributos.v2.manutencoesCalculos.lancamentos.v2;
dadosV2 = fonteV2.busca(parametros:["idManutencaoCalculo":null])
percorrer (dadosV2) { itemV2 ->
  imprimir itemV2
}*/

/*fonteCreditosReceitas = Dados.tributos.v2.manutencoesCalculos.creditosReceitas;
dadosCreditosReceitas = fonteCreditosReceitas.busca(parametros:["idManutencaoCalculo":231031921])
percorrer (dadosCreditosReceitas) { itemCreditosReceitas ->
  imprimir itemCreditosReceitas
}*/

/*fonteCreditosTributarios = Dados.tributos.v2.creditosTributarios;
filtroCreditosTributarios = "abreviatura = 'IPTU'"
dadosCreditosTributarios = fonteCreditosTributarios.busca(criterio: filtroCreditosTributarios)
percorrer (dadosCreditosTributarios) { itemCreditosTributarios ->
  imprimir itemCreditosTributarios
}*/

/*fonteReceitas = Dados.tributos.v2.receitas;
filtroReceitas = "abreviatura in ('IPTU','TxCol')"
dadosReceitas = fonteReceitas.busca(criterio: filtroReceitas)
percorrer (dadosReceitas) { itemReceitas ->
  //imprimir itemReceitas
}*/

/*fonteReceitas = Dados.tributos.v2.creditotributario.receitas;
dadosReceitas = fonteReceitas.busca(parametros:["idCredito":2242])
percorrer (dadosReceitas) { itemReceitas ->
  imprimir itemReceitas
}*/

/*fonteCreditosReceitas = Dados.tributos.v2.manutencoesCalculos.creditosReceitas;
dadosCreditosReceitas = fonteCreditosReceitas.busca(parametros:["idManutencaoCalculo":111])
percorrer (dadosCreditosReceitas) { itemCreditosReceitas ->

}*/

/*fonteCreditosTributarios = Dados.tributos.v2.manutencoesCalculos.creditosTributarios;
filtroCreditosTributarios = "manutencao.id > 1"
dadosCreditosTributarios = fonteCreditosTributarios.busca(criterio: filtroCreditosTributarios)
percorrer (dadosCreditosTributarios) { itemCreditosTributarios ->
  imprimir itemCreditosTributarios
}*/

/*fonteBeneficiosFiscais = Dados.tributos.v2.beneficiosFiscais;
filtroBeneficiosFiscais = "id >= 1"
dadosBeneficiosFiscais = fonteBeneficiosFiscais.busca(criterio: filtroBeneficiosFiscais)
percorrer (dadosBeneficiosFiscais) { itemBeneficiosFiscais ->
  imprimir itemBeneficiosFiscais
}

fonteImoveis = Dados.tributos.v2.imoveis;
filtroImoveis = "codigo = 102"
dadosImoveis = fonteImoveis.busca(criterio: filtroImoveis)
percorrer (dadosImoveis) { itemImoveis ->
  imprimir itemImoveis
}*/

/*fonteDividas = Dados.tributos.v2.dividas;
filtroDividas = "codigo = '95'"
dadosDividas = fonteDividas.busca(criterio: filtroDividas)
percorrer (dadosDividas) { itemDividas ->
  imprimir itemDividas.idReceitaDiversa, itemDividas.idImovel, itemDividas
}*/

/*fonteNumerosBaixa = Dados.tributos.v2.numerosBaixa;
filtroNumerosBaixa = "id = 74"
dadosNumerosBaixa = fonteNumerosBaixa.busca(criterio: filtroNumerosBaixa)
percorrer (dadosNumerosBaixa) { itemNumerosBaixa ->
  imprimir itemNumerosBaixa.dtVencimento
}*/



/*fonteDividas = Dados.tributos.v2.dividas;
filtroDividas = "codigo = '38'"//"id = 174605021 and situacaoDivida = 'CANCELADA'" //"id = 222378699 and situacaoDivida = 'CANCELADA' and ano = 2024 and dataCancelamento >= '2025-01-03'"
dadosDividas = fonteDividas.busca(criterio: filtroDividas)
percorrer (dadosDividas) { itemDividas ->
  imprimir itemDividas.valorTributoInscrito, itemDividas
}*/

/*fonteMovimentacoes = Dados.tributos.v2.dividas.movimentacoes;
filtroMovimentacoes = "idDivida = 174605021"
dadosMovimentacoes = fonteMovimentacoes.busca(criterio: filtroMovimentacoes)
percorrer (dadosMovimentacoes) { itemMovimentacoes ->
  imprimir itemMovimentacoes
}*/

/*fonteReceitas = Dados.tributos.v2.dividas.receitas;
filtroReceitas = "divida.codigo = '38'"
dadosReceitas = fonteReceitas.busca(criterio: filtroReceitas)
percorrer (dadosReceitas) { itemReceitas ->
  imprimir itemReceitas.valorTributoInscrito, itemDividas
}*/

/*fonteLancamentos = Dados.tributos.v2.lancamentos;
filtroLancamentos = "id = 983001624"
dadosLancamentos = fonteLancamentos.busca(criterio: filtroLancamentos)
percorrer (dadosLancamentos) { itemLancamentos ->
  imprimir itemLancamentos
}

fonteDebitos = Dados.tributos.v2.debitos;
filtroDebitos = "idLancamento = 983001624"
dadosDebitos = fonteDebitos.busca(criterio: filtroDebitos)
percorrer (dadosDebitos) { itemDebitos ->
  imprimir itemDebitos
}*/

/*fonteContribuintes = Dados.tributos.v2.contribuintes;
filtroContribuintes = "codigo = '75'"
dadosContribuintes = fonteContribuintes.busca(criterio: filtroContribuintes)
percorrer (dadosContribuintes) { itemContribuintes ->
  imprimir itemContribuintes
}

fonteHistorico = Dados.tributos.v2.contribuintes.historico;
filtroHistorico = "idContribuinte = 93168440"
dadosHistorico = fonteHistorico.busca(criterio: filtroHistorico)
percorrer (dadosHistorico) { itemHistorico ->
  imprimir itemHistorico
}*/

/*fonteContribuintes = Dados.tributos.v2.contribuintes;
filtroContribuintes = "codigo = '1'"
dadosContribuintes = fonteContribuintes.busca(criterio: filtroContribuintes)
percorrer (dadosContribuintes) { itemContribuintes ->
  imprimir itemContribuintes
}

fonteHistorico = Dados.tributos.v2.contribuintes.historico;
filtroHistorico = "idContribuinte = 352921"
dadosHistorico = fonteHistorico.busca(criterio: filtroHistorico)
percorrer (dadosHistorico) { itemHistorico ->
  imprimir itemHistorico
}*/

/*fonteSaldos = Dados.tributos.v2.manutencao.saldos;
filtroSaldos = "idSaldo in (33)"
dadosSaldos = fonteSaldos.busca(criterio: filtroSaldos)
percorrer (dadosSaldos) { itemSaldos ->
  imprimir itemSaldos
}

fontePagamentos = Dados.tributos.v2.pagamentos;
filtroPagamentos = "nroBaixa = 264"
dadosPagamentos = fontePagamentos.busca(criterio: filtroPagamentos)
percorrer (dadosPagamentos) { itemPagamentos ->
  imprimir itemPagamentos
}

fonteManutencaoDeSaldos = Dados.tributos.v2.manutencaoDeSaldos;
filtroManutencaoDeSaldos = "idSaldo = 33"
dadosManutencaoDeSaldos = fonteManutencaoDeSaldos.busca(criterio: filtroManutencaoDeSaldos)
percorrer (dadosManutencaoDeSaldos) { itemManutencaoDeSaldos ->
  imprimir itemManutencaoDeSaldos
}

fonteCompensacoesRenunciasFiscais = Dados.contabilidade.v1.compensacoesRenunciasFiscais;
filtroCompensacoesRenunciasFiscais = "id >= 0"
dadosCompensacoesRenunciasFiscais = fonteCompensacoesRenunciasFiscais.busca(criterio: filtroCompensacoesRenunciasFiscais)
percorrer (dadosCompensacoesRenunciasFiscais) { itemCompensacoesRenunciasFiscais ->
  imprimir itemCompensacoesRenunciasFiscais
}*/

/*fonteHistorico = Dados.tributos.v2.imoveis.historico;
filtroHistorico = "usuario = 'FelipeGerolimich' and dhAlteracao >= '2026-05-14 00:00:00' and dhAlteracao <= '2026-05-14 23:59:59'"
dadosHistorico = fonteHistorico.busca(criterio: filtroHistorico)
percorrer (dadosHistorico) { itemHistorico ->
  imprimir itemHistorico
}*/

/*fonteImoveis = Dados.tributos.v2.imoveis;
filtroImoveis = "codigo = 101"
dadosImoveis = fonteImoveis.busca(criterio: filtroImoveis)
percorrer (dadosImoveis) { itemImoveis ->
  fonteMovimentacoes = Dados.tributos.v2.imoveis.movimentacoes;
  filtroMovimentacoes = "idImovel = $itemImoveis.id and dhMovimentacao >= '2026-05-14 00:00:00' and dhMovimentacao <= '2026-05-14 23:59:59'"
  dadosMovimentacoes = fonteMovimentacoes.busca(criterio: filtroMovimentacoes)
  percorrer (dadosMovimentacoes) { itemMovimentacoes ->
    imprimir itemMovimentacoes
  }
}*/

/*fonteImoveis = Dados.tributos.v2.imoveis;
filtroImoveis = "codigo in (9,15)"
dadosImoveis = fonteImoveis.busca(criterio: filtroImoveis)
percorrer (dadosImoveis) { itemImoveis ->
  
  idimovel = itemImoveis.id
  imovel = itemImoveis.codigo
  TipoCalculo = "Não Informado"
  
  fonteCamposAdicionais = Dados.tributos.v2.imovel.camposAdicionais;
  dadosCamposAdicionais = fonteCamposAdicionais.busca(parametros:["idImovel":itemImoveis.id,"ano":2026])
  percorrer (dadosCamposAdicionais) { itemCamposAdicionais ->
    switch (itemCamposAdicionais.campoAdicional.titulo) {
        case 'Situação do Imóvel':
        TipoCalculo = itemCamposAdicionais.opcoes
      imprimir "IDImovel: ${idimovel} | Imovel: ${imovel} | Agrupamento: ${itemCamposAdicionais.agrupamento.id} || Campo Adicional: ${itemCamposAdicionais.campoAdicional.id} || vlCampo: ${itemCamposAdicionais.opcoes} ", itemCamposAdicionais
        break
    }
    //imprimir itemCamposAdicionais
  }
  //imprimir "ID: ${idimovel} | Imóvel: ${imovel} | Tipo de Cálculo: ${TipoCalculo}"
}

fonteImoveisInfoComplementaresOpcoes = Dados.arrecadacao2.v1.imoveisInfoComplementaresOpcoes;
filtroImoveisInfoComplementaresOpcoes = "id > 0"
dadosImoveisInfoComplementaresOpcoes = fonteImoveisInfoComplementaresOpcoes.busca(criterio: filtroImoveisInfoComplementaresOpcoes,ordenacao: "id asc")
percorrer (dadosImoveisInfoComplementaresOpcoes) { itemImoveisInfoComplementaresOpcoes ->
  imprimir itemImoveisInfoComplementaresOpcoes
}*/

/*fonteDividas = Dados.tributos.v2.dividas;
filtroDividas = "codigo = '382'"
dadosDividas = fonteDividas.busca(criterio: filtroDividas)
percorrer (dadosDividas) { itemDividas ->
  imprimir itemDividas
}


fonteReceitas = Dados.tributos.v2.dividas.receitas;
filtroReceitas = "divida.codigo = '382'"
dadosReceitas = fonteReceitas.busca(criterio: filtroReceitas)
percorrer (dadosReceitas) { itemReceitas ->
  imprimir itemReceitas
}*/

/*fonteImoveis = Dados.tributos.v2.imoveis;
filtroImoveis = "codigo = 8"
dadosImoveis = fonteImoveis.busca(criterio: filtroImoveis)
percorrer (dadosImoveis) { itemImoveis ->
  
  fonteCorresponsaveis = Dados.tributos.v2.imoveis.corresponsaveis;
  filtroCorresponsaveis = "idImovel = ${itemImoveis.id}"
  dadosCorresponsaveis = fonteCorresponsaveis.busca(criterio: filtroCorresponsaveis)
  percorrer (dadosCorresponsaveis) { itemCorresponsaveis ->
    imprimir itemCorresponsaveis
  }
}*/

/*fonteContribuintes = Dados.tributos.v2.contribuintes;
filtroContribuintes = "codigo >= '1'"
dadosContribuintes = fonteContribuintes.busca(criterio: filtroContribuintes,ordenacao: "codigo asc")
percorrer (dadosContribuintes) { itemContribuintes ->
  imprimir "IDContribuinte: ${itemContribuintes.id} | Código Contribuinte: ${itemContribuintes.codigo} | Nome Contribuinte: ${itemContribuintes.nome}"
}

fonteLogradouros = Dados.tributos.v2.logradouros;
filtroLogradouros = "codigo >= 1 "
dadosLogradouros = fonteLogradouros.busca(criterio: filtroLogradouros,ordenacao: "id asc")
percorrer (dadosLogradouros) { itemLogradouros ->
  imprimir "IDLogradouro: ${itemLogradouros.id} | Código Logradouro: ${itemLogradouros.codigo} | Nome Logradouro: ${itemLogradouros.nome}"
}*/

