esquema = [   
  entidadeParticipanteId: Esquema.caracter,
  entidadeParticipanteNome: Esquema.caracter,
  contratacao: Esquema.caracter,
  organograma: Esquema.caracter,
  descricaoOrganograma: Esquema.caracter,
  processo: Esquema.caracter,
  anoProcesso: Esquema.caracter,
  licitacao: Esquema.caracter,
  dataHomologacao: Esquema.caracter,
  registroPreco: Esquema.caracter,
  fornecedorNome: Esquema.caracter,
  fornecedorCpfCnpj: Esquema.caracter,  
  itemNumero: Esquema.numero,
  idMaterial: Esquema.caracter,
  material: Esquema.caracter,
  especMaterial: Esquema.caracter,
  unidadeMedida: Esquema.caracter,
  despesa: Esquema.numero,
  anoDespesa: Esquema.numero,
  natureza: Esquema.caracter,
  vlrUnitario: Esquema.numero,
  vlrTotal: Esquema.numero,
  qtdPorOrg: Esquema.numero,
  vlrSolicitacao: Esquema.numero,
  vlrUnitarioSolicitacao: Esquema.numero,
  qtdSolicitacao: Esquema.numero,
  qtdPendente: Esquema.numero,
  saldo: Esquema.numero,
  listaDivisaoPorOrg: Esquema.objeto([
    numeroItem:  Esquema.numero,
    material:  Esquema.caracter,
    organograma: Esquema.caracter,
    quantidade:  Esquema.numero,
    vlrUnitario: Esquema.numero,
    vlrTotal:  Esquema.numero
  ]),
  totalDivisaoOrg: Esquema.numero
]

// PARÂMETROS
def p_entidade = parametros.p_entidade?.selecionado
def p_processoAno = parametros.p_processoAno?.selecionado
def p_fornecedor = parametros.p_fornecedor?.selecionado
def p_organograma = parametros.p_organograma?.selecionados?.valor
def p_material = parametros.p_material?.selecionados?.valor
def p_especMaterial = parametros.p_especMaterial?.selecionados?.valor
def p_mostrarEspec = parametros.p_mostrarEspec?.selecionado?.valor
def p_contrato = parametros.p_contrato?.selecionado?.valor

def listaOrganograma = []
if(p_organograma) {
  p_organograma.each {
    listaOrganograma << it.esquerda(5)
  }
}

fonte = Dados.dinamico.v2.novo(esquema)
fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos
fonteContratacoes = Dados.contratos.v1.contratacoes
fonteItens = Dados.contratos.v1.contratacoes.itens
fonteAtosFinais = Dados.compras.v1.processosAdministrativos.atosFinais
fonteSaldoitemcontratoorganograma = Dados.contratos.v1.saldoitemcontratoorganograma

fonteDespesas = Dados.contratos.v1.contratacaoEntidadeParticipanteItem.despesas
fonteSolicitacoes = Dados.contratos.v1.solicitacoesFornecimento.itens.despesas
fonteDespesasFonte = Dados.contratos.v1.despesas
fonteOrganogramas = Dados.contratos.v1.organogramas

def objDados = []

def filtroContratacoes = "id = $p_contrato and entidade.id = $p_entidade"
if (p_processoAno) {
  filtroContratacoes += " and processoAdministrativo.idProcessoAdministrativo = $p_processoAno"
}
if (p_fornecedor) {
  filtroContratacoes += " and fornecedor.id = $p_fornecedor"
}

dadosContratacoes = fonteContratacoes.busca(criterio: filtroContratacoes, campos: "id, sequencial, ano, processoAdministrativo(idProcessoAdministrativo,numeroProcesso, parametroExercicio(exercicio)), numeroProcesso, anoProcesso")

percorrer (dadosContratacoes) { itemContratacoes ->
  imprimir "numPro ${itemContratacoes.processoAdministrativo?.numeroProcesso} / anoProcesso: ${itemContratacoes.processoAdministrativo?.parametroExercicio?.exercicio}"
  
  def licitacao = getLicitacao(itemContratacoes.processoAdministrativo?.idProcessoAdministrativo)
  def dataHomologacao = getDataHomologacao(itemContratacoes.processoAdministrativo?.idProcessoAdministrativo)
  
  def filtroItens = "contratacao.id = $itemContratacoes.id"
  if (p_material) {
    filtroItens += " and material.id in (${p_material.join(', ')}) "
  }
  if (p_especMaterial) {
    filtroItens += " and especificacao.id in (${p_especMaterial.join(', ')}) "
  }
  
  // -- ÍNICIO PERCORRER FONTE CONTRATACOES.ITENS
  dadosItens = fonteItens.busca(criterio: filtroItens, campos: "contratacao(ano, processoAdministrativo(numeroProcesso, parametroExercicio(exercicio), registroPreco), fornecedor(id, pessoa(nome, cpfCnpj)), id), numero, material(id, codigoMaterial, descricaoCompleta, unidadeMedida(simbolo)), especificacao(codigoEspecificacao, descricaoCompleta), id, valorUnitarioPercentual, quantidade, qtdSolFornec")

  percorrer (dadosItens) { itemItens ->
    def listaDivisaoPorOrg = []
    def totalDivisaoOrg = 0.0
    
    def divisaoPorDespesa = "NAO"
    def contratacao = "${itemContratacoes.sequencial}/${itemItens.contratacao?.ano}"
    def processo = itemItens.contratacao?.processoAdministrativo?.numeroProcesso ?: ""
    def anoProcesso = itemItens.contratacao?.processoAdministrativo?.parametroExercicio?.exercicio ?: ""
    def processoCompleto = processo ? "${processo}/${anoProcesso}" : ""

    def fornecedorId = itemItens.contratacao?.fornecedor?.id ?: 0
    def fornecedorNome = itemItens.contratacao?.fornecedor?.pessoa?.nome ?: ""
    def fornecedorCpfCnpj = itemItens.contratacao?.fornecedor?.pessoa?.cpfCnpj ?: ""
    def itemNumero = itemItens.numero
    def idMaterial = itemItens.material?.id
    def material = "${itemItens.material?.codigoMaterial} - ${itemItens.material?.descricaoCompleta}"
    def unidadeMedida = itemItens.material?.unidadeMedida?.simbolo ?: ""
    
    def especMaterial = ""
    def especMaterialStyle = ""
    
    if (p_mostrarEspec == "SIM" && itemItens.especificacao) {
      especMaterial = "${itemItens.especificacao?.codigoEspecificacao} - ${itemItens.especificacao?.descricaoCompleta}"
      especMaterialStyle = " (<style size=\"8\">${especMaterial}</style>)"
    }
    
    def registroPreco = itemItens.contratacao?.processoAdministrativo?.registroPreco ? "Sim" : "Não"
    
    dadosSaldoitemcontratoorganograma = fonteSaldoitemcontratoorganograma.busca(criterio: "contratacaoitem.contratacao.id = ${itemItens.contratacao?.id}", campos: "id, quantidade, organograma(configuracao(mascara), numero, descricao), contratacaoItem(numero, material(codigoMaterial, descricao), valorUnitarioPercentual, valorTotal, quantidade)")
    percorrer (dadosSaldoitemcontratoorganograma) { itemDivOrg ->
      def organogramaDiv = itemDivOrg.organograma?.numero ?: ""
      def mascaraDiv = itemDivOrg.organograma?.configuracao?.mascara ?: ""
      def organogramaDivisao = getOrganograma(organogramaDiv, mascaraDiv)
      
      listaDivisaoPorOrg << [
        numeroItem: itemDivOrg.contratacaoItem?.numero,
        material: "${itemDivOrg.contratacaoItem?.material?.codigoMaterial} - ${itemDivOrg.contratacaoItem?.material?.descricao}",
        organograma: "${organogramaDivisao} - ${itemDivOrg.organograma?.descricao}",
        quantidade: itemDivOrg.quantidade,
        vlrUnitario: itemDivOrg.contratacaoItem?.valorUnitarioPercentual,
        vlrTotal: (itemDivOrg.quantidade ?: 0) * (itemDivOrg.contratacaoItem?.valorUnitarioPercentual ?: 0)
      ]
      totalDivisaoOrg += ((itemDivOrg.quantidade ?: 0) * (itemDivOrg.contratacaoItem?.valorUnitarioPercentual ?: 0))
    }

    dadosDespesas = fonteDespesas.busca(criterio: "contratacaoItem.id = ${itemItens.id}", campos: "valorTotal,contratacaoItem(valorUnitarioPercentual), despesa(id,natureza,numeroDespesa, parametroExercicio(exercicio), entidade(id, nome))")
    
    percorrer (dadosDespesas) { itemDespesas ->
      imprimir "itemDespesas: ${itemDespesas}"
      
      divisaoPorDespesa = "SIM"
      
      // Valores padrão (se existirem na consulta eles sobreescrevem)
      def entidadeParticipanteId = itemDespesas.despesa?.entidade?.id ?: 0
      def entidadeParticipanteNome = itemDespesas.despesa?.entidade?.nome ?: ""
      def organograma = ""
      def organogramaComMascara = ""
      def descricaoOrganograma = ""
      def despesa = itemDespesas.despesa?.numeroDespesa ?: 0
      def anoDespesa = itemDespesas.despesa?.parametroExercicio?.exercicio ?: 0
      def natureza = itemDespesas.despesa?.natureza ?: ""
      
      def vlrUnitario = itemDespesas.contratacaoItem?.valorUnitarioPercentual ?: 0.0
      def vlrTotal = itemDespesas.valorTotal ?: 0.0
      def qtdPorOrg = vlrUnitario > 0 ? (vlrTotal / vlrUnitario) : 0.0
      
      def vlrSolicitacao = 0.0
      def vlrUnitarioSolicitacao = 0.0
      def qtdSolicitacao = 0.0 
      
      // -- PERCORRER FONTE DE DESPESAS
      if (itemDespesas.despesa?.id) {
          def filtroDespesasFonte = "id = ${itemDespesas.despesa.id}"
          def dadosDespesasFonte = fonteDespesasFonte.busca(criterio: filtroDespesasFonte, campos: "organograma,parametroExercicio(configOrgan(mascara,id)),mascara")
          percorrer (dadosDespesasFonte) { itemDespesasFonte ->
            organograma = itemDespesasFonte.organograma ?: ""
            def mascara = itemDespesasFonte.parametroExercicio?.configOrgan?.mascara ?: ""
            organogramaComMascara = getOrganograma(organograma, mascara)
            
            if (organograma && mascara) {
                organograma.each {
                  mascara = mascara.replaceFirst("#", it) 
                }
            }
            def organogramaComZeros = mascara ? mascara.replace('.','').replace('#','0') : ""
            
            def filtroOrganogramas = "(numero = '${itemDespesasFonte.organograma}' or numero = '${organogramaComZeros}') and configuracao.id = ${itemDespesasFonte.parametroExercicio?.configOrgan?.id}"
            def dadosOrganogramas = fonteOrganogramas.busca(criterio: filtroOrganogramas, campos: "descricao, numero")
            percorrer (dadosOrganogramas) { itemOrganogramas ->
              descricaoOrganograma = itemOrganogramas.descricao ?: ""
            }
          }
      }
      // -- FIM PERCORRER FONTE DESPESAS
      
      // -- VERIFICAÇÃO SE O ORGANOGRAMA DA DESPESA ESTÁ CONTEMPLADO
      if (!(listaOrganograma.isEmpty()) && !(organograma in (listaOrganograma.join(',')))) {
        continuar()
      }
      
      // -- PERCORRER DAS SOLICITAÇÕES 
      if (anoDespesa && despesa) {
          def filtroSolicitacoes = "anoDespesa = $anoDespesa and despesa.numeroDespesa = $despesa and material.id = $idMaterial and entidade.id = $p_entidade"
          def dadosSolicitacoes = fonteSolicitacoes.busca(criterio: filtroSolicitacoes, campos: "valorTotal, solicitacaoFornecimentoItem(valorUnitario)")
          percorrer (dadosSolicitacoes) { itemSolicitacoes ->
            vlrSolicitacao = itemSolicitacoes.valorTotal ?: 0.0
            vlrUnitarioSolicitacao = itemSolicitacoes.solicitacaoFornecimentoItem?.valorUnitario ?: 0.0
            qtdSolicitacao = vlrUnitarioSolicitacao > 0 ? (vlrSolicitacao / vlrUnitarioSolicitacao) : 0.0
          }
      }
      // -- FIM PERCORRER SOLICITAÇÕES
      
      def qtdPendente = qtdPorOrg - qtdSolicitacao
      def saldo = vlrTotal - vlrSolicitacao      
      
      objDados << [
        entidadeParticipanteId: entidadeParticipanteId,
        entidadeParticipanteNome: entidadeParticipanteNome,
        contratacao: contratacao,
        organograma: organogramaComMascara,
        descricaoOrganograma: descricaoOrganograma,
        processo: processoCompleto,
        anoProcesso: anoProcesso,
        licitacao: licitacao,
        dataHomologacao: dataHomologacao,
        registroPreco: registroPreco,
        fornecedorNome: fornecedorNome,
        fornecedorCpfCnpj: fornecedorCpfCnpj,  
        itemNumero: itemNumero,
        idMaterial: idMaterial,
        material: material,
        especMaterial: especMaterialStyle,
        unidadeMedida: unidadeMedida,
        despesa: despesa,
        anoDespesa: anoDespesa,
        natureza: natureza,
        vlrUnitario: vlrUnitario,
        vlrTotal: vlrTotal,
        qtdPorOrg: qtdPorOrg,
        vlrSolicitacao: vlrSolicitacao,
        vlrUnitarioSolicitacao: vlrUnitarioSolicitacao,
        qtdSolicitacao: qtdSolicitacao,
        qtdPendente: qtdPendente,
        saldo: saldo,
        listaDivisaoPorOrg: listaDivisaoPorOrg,
        totalDivisaoOrg: totalDivisaoOrg
      ]
      
    } // -- FIM PERCORRER contratacaoEntidadeParticipanteItem
    
    if (divisaoPorDespesa == "NAO") {
      // Declarar as variáveis fora do laço para existirem mesmo se o `percorrer` for ignorado (vazio)
      def entidadeParticipanteId = 0
      def entidadeParticipanteNome = ""
      def despesa = 0
      def anoDespesa = 0
      def natureza = ""
      def organograma = ""
      def organogramaComMascara = ""
      def descricaoOrganograma = ""
      
      def fonteDespesasUnica = Dados.contratos.v1.contratacoes.despesas
      def filtroDespesasUnica = "contratacao.id = ${itemContratacoes.id}"
      
      def dadosDespesasUnica = fonteDespesasUnica.busca(criterio: filtroDespesasUnica, campos: "despesa(entidade(nome, id), numeroDespesa, organograma, descricao, mascara, parametroExercicio(exercicio), natureza)")
      
      percorrer (dadosDespesasUnica) { itemDespesasUnica ->
        entidadeParticipanteId = itemDespesasUnica.despesa?.entidade?.id ?: 0
        entidadeParticipanteNome = itemDespesasUnica.despesa?.entidade?.nome ?: ""
        
        despesa = itemDespesasUnica.despesa?.numeroDespesa ?: 0
        anoDespesa = itemDespesasUnica.despesa?.parametroExercicio?.exercicio ?: 0
        natureza = itemDespesasUnica.despesa?.natureza ?: ""
        
        organograma = itemDespesasUnica.despesa?.organograma ?: ""
        def mascara = itemDespesasUnica.despesa?.mascara ?: ""
        organogramaComMascara = getOrganograma(organograma, mascara)
        
        if (itemDespesasUnica.despesa?.id) {
            def filtroDespesasFonte = "id = ${itemDespesasUnica.despesa.id}"
            def dadosDespesasFonte = fonteDespesasFonte.busca(criterio: filtroDespesasFonte, campos: "organograma,parametroExercicio(configOrgan(mascara,id))")
            percorrer (dadosDespesasFonte) { itemDespesasFonte ->
              
              organograma = itemDespesasFonte.organograma ?: ""
              mascara = itemDespesasFonte.parametroExercicio?.configOrgan?.mascara ?: ""
              organogramaComMascara = getOrganograma(organograma, mascara)
              
              if (organograma && mascara) {
                  organograma.each {
                    mascara = mascara.replaceFirst("#", it) 
                  }
              }
              
              def organogramaComZeros = mascara ? mascara.replace('.','').replace('#','0') : ""
              descricaoOrganograma = ""
              
              def filtroOrganogramas = "(numero = '${itemDespesasFonte.organograma}' or numero = '${organogramaComZeros}') and configuracao.id = ${itemDespesasFonte.parametroExercicio?.configOrgan?.id}"
              def dadosOrganogramas = fonteOrganogramas.busca(criterio: filtroOrganogramas, campos: "descricao, numero")
              percorrer (dadosOrganogramas) { itemOrganogramas ->
                descricaoOrganograma = itemOrganogramas.descricao ?: ""
              }
            }
        }
      }
      
      def vlrUnitario = itemItens.valorUnitarioPercentual ?: 0.0
      def qtdPorOrg = itemItens.quantidade ?: 0.0
      
      
      def vlrTotal = vlrUnitario > 0 ? (qtdPorOrg * vlrUnitario) : 0.0
      def qtdSolicitacao = itemItens.qtdSolFornec ?: 0.0
      def vlrSolicitacao = vlrUnitario > 0 ? (qtdSolicitacao * vlrUnitario) : 0.0
      def vlrUnitarioSolicitacao = itemItens.valorUnitarioPercentual ?: 0.0
      
      def qtdPendente = qtdPorOrg - qtdSolicitacao
      def saldo = vlrTotal - vlrSolicitacao
      
      imprimir 'vlrTotal: ' + vlrTotal
      imprimir 'vlrSolicitacao: ' + vlrSolicitacao
      
      imprimir 'saldo: ' + saldo
      
      objDados << [
        entidadeParticipanteId: entidadeParticipanteId,
        entidadeParticipanteNome: entidadeParticipanteNome,
        contratacao: contratacao,
        organograma: organogramaComMascara,
        descricaoOrganograma: descricaoOrganograma,
        processo: processoCompleto,
        anoProcesso: anoProcesso,
        licitacao: licitacao,
        dataHomologacao: dataHomologacao,
        registroPreco: registroPreco,
        fornecedorNome: fornecedorNome,
        fornecedorCpfCnpj: fornecedorCpfCnpj,  
        itemNumero: itemNumero,
        idMaterial: idMaterial,
        material: material,
        especMaterial: especMaterialStyle,
        unidadeMedida: unidadeMedida,
        despesa: despesa,
        anoDespesa: anoDespesa,
        natureza: natureza,
        vlrUnitario: vlrUnitario,
        vlrTotal: vlrTotal,
        qtdPorOrg: qtdPorOrg,
        vlrSolicitacao: vlrSolicitacao,
        vlrUnitarioSolicitacao: vlrUnitarioSolicitacao,
        qtdSolicitacao: qtdSolicitacao,
        qtdPendente: qtdPendente,
        saldo: saldo,
        listaDivisaoPorOrg: listaDivisaoPorOrg,
        totalDivisaoOrg: totalDivisaoOrg
      ]
    }
    
  } // -- FIM PERCORRER contratacoes.itens
  
}

def sorted = objDados.sort { o1, o2 -> o1.entidadeParticipanteId <=> o2.entidadeParticipanteId ?: o1.processo <=> o2.processo ?: o1.organograma <=> o2.organograma ?: o1.fornecedorNome <=> o2.fornecedorNome ?: o1.itemNumero <=> o2.itemNumero }

sorted.each { item ->
  fonte.inserirLinha(item)  
}

retornar fonte

/*********************************FUNÇÕES********************************
*************************************************************************/
def getLicitacao(id) {
  if (!id) return ""
  def licitacao = ""
  def dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: "id = $id", campos: "formaContratacao(numeroSequencial, anoSequencial)")
  percorrer (dadosProcessosAdministrativos) { itemProcessosAdministrativos ->
    if (itemProcessosAdministrativos.formaContratacao?.numeroSequencial) {
      licitacao = "${itemProcessosAdministrativos.formaContratacao.numeroSequencial}/${itemProcessosAdministrativos.formaContratacao.anoSequencial}"
    }
  }  
  return licitacao
}

def getDataHomologacao(id) {
  if (!id) return ""
  def dataHomologacao = ""
  def dadosAtosFinais = fonteAtosFinais.busca(criterio: "processoAdministrativo.id = $id", campos: "dhAto")
  percorrer (dadosAtosFinais) { itemAtosFinais ->
    if (itemAtosFinais.dhAto) {
       dataHomologacao = itemAtosFinais.dhAto.format('dd/MM/yyyy')
    }
  }
  return dataHomologacao
}

def getOrganograma(organograma, mascara) {
  if (!organograma || !mascara) return ""
  organograma.each {
    mascara = mascara.replaceFirst("#", it) 
  }
  mascara = mascara.replaceAll(".#", "").replaceAll("#", "")
  return mascara
}