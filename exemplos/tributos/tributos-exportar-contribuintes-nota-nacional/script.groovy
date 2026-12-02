fonteEconomicos = Dados.tributos.v2.economicos;
fonteMovimentacoesMEI = Dados.tributos.v2.movimentacoesMEI;
fonteMovimentacoes = Dados.tributos.v2.economicos.movimentacoes;
fonteEntidades = Dados.suite.licenciamento.v1.entidades;

filtroEntidades = "id = $contextoExecucao.idEntidade"
dadosEntidades = fonteEntidades.busca(criterio: filtroEntidades, campos: "municipio(nome)", primeiro: true)
nomeMunicipioEntidade = dadosEntidades.municipio.nome

arquivoContribuintes = Arquivo.novo('dadosNotaNacional.csv', 'csv')

parametroRegime = parametros.regime?.selecionados
parametroTipoPessoa = parametros.tipoPessoa?.selecionado?.valor

filtroEconomicos = "situacao not in ('CANCELADO','BAIXADO','SUSPENSO')"
if(parametroRegime){
  filtroEconomicos += " and regimeCobrancaIss in ('${parametroRegime.join("','")}')"
} else {
  filtroEconomicos += " and regimeCobrancaIss in ('HOMOLOGADO','ESTIMADO','FIXO')"
}


dadosEconomicos = fonteEconomicos.busca(criterio: filtroEconomicos)

idContribuinteLista = []
idEconLista = []
idContribuinteLista = dadosEconomicos.collect{it.contribuinte.id}
idEconLista = dadosEconomicos.collect{it.id}
mapaMovimentacoesMEI = [:]
mapaMovimentacoesEcon = [:]

arquivosGerados = []
MAX_REGISTROS_POR_ARQUIVO = 800
numeroArquivo = 1
registroNoArquivo = 0

def criarNovoArquivo() {
  nomeArquivo = "dadosNotaNacional_${numeroArquivo}.csv"
  arquivoContribuintes = Arquivo.novo(nomeArquivo, 'csv')
  arquivosGerados << arquivoContribuintes
  numeroArquivo++
    registroNoArquivo = 0
}

criarNovoArquivo()

if (idContribuinteLista.size() > 0) {
  idContribuinteLista.collate(20).each{ itemContribuinteLista ->
    filtroMovimentacoesMEI = "contribuinte.id in (" + itemContribuinteLista.join(',') + ")"
    
    dadosMovimentacoesMEI = fonteMovimentacoesMEI.busca(criterio: filtroMovimentacoesMEI)
    percorrer (dadosMovimentacoesMEI) { itemMovimentacoesMEI ->
      
      id = itemMovimentacoesMEI.contribuinte.id
      dataAtual = itemMovimentacoesMEI.dtEfeito     
      if (!mapaMovimentacoesMEI[id] || dataAtual > mapaMovimentacoesMEI[id].maiorData) {
        mapaMovimentacoesMEI[id] = [ 
          maiorData: dataAtual, 
          optante: itemMovimentacoesMEI.optante.valor 
        ]
      }
    }
  }
}

if(idEconLista.size() > 0){
  idEconLista.collate(20).each{ itemEconLista ->
    
    filtroMovimentacoes = "idEconomico in (" + itemEconLista.join(',') + ")"
    
    dadosMovimentacoes = fonteMovimentacoes.busca(criterio: filtroMovimentacoes)
    
    percorrer (dadosMovimentacoes) { itemMovimentacoes ->
      id = itemMovimentacoes.idEconomico
      dataAtual = itemMovimentacoes.dhMovimentacao     
      if (!mapaMovimentacoesEcon[id] || dataAtual > mapaMovimentacoesEcon[id].maiorData) {
        mapaMovimentacoesEcon[id] = [ 
          maiorData: dataAtual
        ]
      }
    }
  }
}

percorrer (dadosEconomicos) { itemEconomicos ->
  if(nomeMunicipioEntidade == itemEconomicos.municipio.nome){
    idContribuinte = itemEconomicos.contribuinte.id
    id = itemEconomicos.id
    movimentacao = null
    maiorData = null
    maiorDataMov = null
    optante = null
    
    if(mapaMovimentacoesMEI[idContribuinte]){
      movimentacao = mapaMovimentacoesMEI[idContribuinte]
      maiorData = movimentacao ? movimentacao.maiorData : null
      optante = movimentacao ? movimentacao.optante : null
    }
    
    if(mapaMovimentacoesEcon[id]){
      maiorDataMov = mapaMovimentacoesEcon[id].maiorData
    }
    
    // NOVO: data de início da atividade do econômico (campo do modelo de dados)
    dataInicioAtividade = itemEconomicos.dhInicioAtividade
    
    // NOVO: data que será usada para o Indicador Municipal
    // Regra: início de atividade; se nulo por algum motivo, cai para maiorDataMov
    dataIndicadorMunicipal = dataInicioAtividade ?: maiorDataMov
    
    if(!mapaMovimentacoesMEI[idContribuinte] || (mapaMovimentacoesMEI[idContribuinte] && optante == "NAO")){
      if(registroNoArquivo >= MAX_REGISTROS_POR_ARQUIVO){
        criarNovoArquivo()
      }
      linha = itemEconomicos.contribuinte.cpfCnpj!=null?itemEconomicos.contribuinte.cpfCnpj:"" // 1 CPF/CNPJ
      linha += "|" 
      linha += itemEconomicos.contribuinte.inscricaoMunicipal !=null ? itemEconomicos.contribuinte.inscricaoMunicipal.replaceAll("[^0-9]", "") : ""  // 2 Indicador Municipal
      linha += "|" 
      linha += dataIndicadorMunicipal?.format("yyyy-MM-dd") // 3 Data do Indicador Municipal
      linha += "|" 
      
      if(itemEconomicos.contribuinte.nomeFantasia!=null && itemEconomicos.contribuinte.nomeFantasia!="" && itemEconomicos.contribuinte.nomeFantasia!="."){
        linha += itemEconomicos.contribuinte.nomeFantasia // 4 Nome Fantasia
      } else {
        linha += itemEconomicos.contribuinte.nome!=null?itemEconomicos.contribuinte.nome:"" // 4 Nome
      }
      
      linha += "|" 
      linha += itemEconomicos.cep!=null?itemEconomicos.cep:"" // 5 CEP
      linha += "|" 
      linha += itemEconomicos.bairro.nome!=null?itemEconomicos.bairro.nome:"" // 6 Bairro
      linha += "|" 
      linha += itemEconomicos.logradouro.tipoLogradouroDescricao!=null?itemEconomicos.logradouro.tipoLogradouroDescricao:"" // 7 Logradouro
      linha += " " 
      linha += itemEconomicos.logradouro.nome!=null?itemEconomicos.logradouro.nome:"" // 7 Logradouro
      linha += "|" 
      linha += itemEconomicos.numero!=null?itemEconomicos.numero:"" // 8 Número
      linha += "|"
      linha += itemEconomicos.complemento!=null?itemEconomicos.complemento:"" // 9 Complemento
      linha += "|" 
      linha += itemEconomicos.contribuinte.telefone!=null?itemEconomicos.contribuinte.telefone:"" // 10 Telefone
      linha += "|"
      linha += itemEconomicos.contribuinte.email!=null?itemEconomicos.contribuinte.email:"" // 11 E-mail
      linha += "|" 
      // 12 Situação (Deve ser nulo)
      linha += "|" 
      // 13 Motivo Situação (Deve ser nulo)
      linha += "|"
      linha += "1" // 14 Situação Emissão NFS-e (Definino 1 - Habilitado)
      linha += "|" 
      linha += "1" // 15 Situação Cadastral do Contribuinte no CNC (Definino 1 - Ativo)
      linha += "|" 
      linha += maiorDataMov?.format("yyyy-MM-dd") // 15 Situação Cadastral do Contribuinte no CNC
      
      if(!parametroTipoPessoa || itemEconomicos.contribuinte.tipoPessoa.valor == parametroTipoPessoa){
        if(itemEconomicos.contribuinte.tipoPessoa.valor == 'FISICA'){
          arquivoContribuintes.escrever(linha)
          arquivoContribuintes.novaLinha()
          registroNoArquivo++
            } else {
          if(itemEconomicos.principal.valor == 'SIM'){
            arquivoContribuintes.escrever(linha)
            arquivoContribuintes.novaLinha()
            registroNoArquivo++
              }
        }	
      }
    }
  }
}
arquivosGerados.each{ item ->
  Resultado.arquivo(item)
}