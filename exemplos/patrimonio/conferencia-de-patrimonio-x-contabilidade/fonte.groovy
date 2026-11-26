// Esquema dos dados
esquema = [
  entidadeNome: Esquema.caracter,
  entidadeCnpj: Esquema.caracter,
  entidadeBairro: Esquema.caracter,
  entidadeEndereco: Esquema.caracter,
  entidadeCep: Esquema.caracter,
  entidadeNumero: Esquema.caracter,
  entidadeTelefone: Esquema.caracter,
  entidadeNomeEstado: Esquema.caracter,
  entidadeNomeMunicipio: Esquema.caracter,
  numBem: Esquema.inteiro,
  descBem: Esquema.caracter,
  codGrupoBem: Esquema.inteiro,
  descGrupoBem: Esquema.caracter,
  vlAquisicao: Esquema.numero,
  vlDepreciado: Esquema.numero,
  dtUltimaReaval: Esquema.caracter,
  vlUltimaReavaliacao: Esquema.numero,
  vlLiquidoContabil: Esquema.numero,
  inconsistencia: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

// Parâmetros
p_entidade = parametros.entidade.selecionado.valor
p_dataIni = parametros.dataIni.valor.formatar("yyyy-MM-dd")
p_dataFin = parametros.dataFin.valor.formatar("yyyy-MM-dd")
p_dataFinBaixa = Datas.dataHora(parametros.dataFin.valor.ano, parametros.dataFin.valor.mes, parametros.dataFin.valor.dia, 23, 59)
p_placa = parametros.placa?.selecionado?.valor ?: nulo
p_grupo = parametros.grupo?.selecionado?.valor ?: nulo
p_organograma = parametros.organograma?.selecionado?.valor ?: nulo
p_localizacaoFis = parametros.localizacaoFis?.selecionado?.valor ?: nulo
p_especieBem = parametros.especieBem?.selecionado?.valor ?: nulo
p_tipoDocumento = parametros.tipoDocumento?.selecionado?.valor ?: nulo
p_situacaoBem = parametros.situacaoBem.selecionados.valor.collect { "'$it'" }
p_situacaoBem = p_situacaoBem.collect { it.expressao(~/[\[|\]]/).substituirPor("") }.join(", ")

contador = 0
inconsistencia = "NAO"
ordenacaoBem = null
ordenacaoGrupo = null

// Fontes
fonteEntidades = Dados.patrimonio.v1.entidades
fonteBens = Dados.patrimonio.v1.bens
fonteMovimentos = Dados.patrimonio.v1.bens.movimentos

// Dados da entidade
filtroEntidades = "id = $p_entidade"
dadosEntidades = fonteEntidades.busca(
  criterio: filtroEntidades,
  campos: "nome, cnpj, bairro, endereco, cep, numero, telefone, nomeEstado, nomeMunicipio",
  primeiro: true
)

// Filtro de bens
filtroBens = "entidade.id = $p_entidade and dataAquisicao >= $p_dataIni and dataAquisicao <= $p_dataFin"
if (p_situacaoBem) filtroBens += " and situacaoBem in ($p_situacaoBem)"
if (p_placa) filtroBens += " and numeroPlaca = $p_placa"
if (p_grupo) filtroBens += " and grupoBem.id = $p_grupo"
if (p_organograma) filtroBens += " and organograma.id = $p_organograma"
if (p_localizacaoFis) filtroBens += " and localizacaoFisica.id = $p_localizacaoFis"
if (p_especieBem) filtroBens += " and especieBem.id = $p_especieBem"

dadosBens = fonteBens.busca(
  criterio: filtroBens,
  campos: "numeroRegistro, descricao, grupoBem(id, descricao), bemValores(vlAquisicao, vlDepreciado, vlUltimaReavaliacao, vlLiquidoContabil), id, situacaoBem",
  ordenacao: "numeroRegistro"
)

if (!dadosBens) retornar fonte

// Carrega todos os movimentos em lote
todosDepreciacoes = fonteMovimentos.busca(
  criterio: "bem.entidade.id = $p_entidade and origem = 'DEPRECIACAO'",
  campos: "bem.id, dhMovimento, vlMovimento"
).groupBy { it.bem.id }

todosBaixas = fonteMovimentos.busca(
  criterio: "bem.entidade.id = $p_entidade and origem = 'BAIXA'",
  campos: "bem.id, baixa(dhBaixa), bem(numeroRegistro)"
).groupBy { it.bem.id }

todosBens = fonteMovimentos.busca(
  criterio: "bem.entidade.id = $p_entidade",
  campos: "bem(id, bemValores(vlAquisicao, dtUltimaReavaliacao, vlUltimaReavaliacao)), tipoReavaliacao(variacao), vlMovimento, vlLiquidoAnterior, dhMovimento, origem"
).groupBy { it.bem.id }

// Função para montar o registro padrão
def gerarRegistro(itemBens, vlDepreciado) {
  return [
    entidadeNome: dadosEntidades.nome ?: null,
    entidadeCnpj: dadosEntidades.cnpj ?: null,
    entidadeBairro: dadosEntidades.bairro ?: null,
    entidadeEndereco: dadosEntidades.endereco ?: null,
    entidadeCep: dadosEntidades.cep ?: null,
    entidadeNumero: dadosEntidades.numero ?: null,
    entidadeTelefone: dadosEntidades.telefone ?: null,
    entidadeNomeEstado: dadosEntidades.nomeEstado ?: null,
    entidadeNomeMunicipio: dadosEntidades.nomeMunicipio ?: null,
    numBem: itemBens.numeroRegistro,
    descBem: itemBens.descricao,
    codGrupoBem: itemBens.grupoBem.id,
    descGrupoBem: itemBens.grupoBem.descricao,
    //vlUltimaReavaliacao: itemBens.bemValores?.vlUltimaReavaliacao ?: 0,
    //vlAquisicao: (itemBens.bemValores?.vlUltimaReavaliacao ?: 0) > 0 ? itemBens.bemValores.vlUltimaReavaliacao : itemBens.bemValores?.vlAquisicao,
    vlAquisicao: vlAquisicao,
    vlDepreciado: vlDepreciado ?: 0,
    //vlLiquidoContabil: itemBens.bemValores.vlLiquidoContabil
    //vlLiquidoContabil: ((itemBens.bemValores?.vlUltimaReavaliacao ?: 0) > 0 ? itemBens.bemValores.vlUltimaReavaliacao : itemBens.bemValores?.vlAquisicao) - (vlDepreciado ?: 0)
    vlLiquidoContabil: temTransferencia == "SIM" ? vlTransferencia : vlAquisicao - vlDepreciado,
    inconsistencia: inconsistencia
  ]
}

arquivo = Arquivo.novo('arquivo.csv', 'csv')

arquivo.escrever("NumeroBem | VlAquisicao")
arquivo.novaLinha()

// Mapa para dados sintéticos
mapaBens = [:]

dadosBens.collate(50).each { bloco ->
  bloco.each { itemBens ->
    if (!itemBens) return // segurança: pula nulos
    idBem = itemBens.id
    if (!idBem) return
    
    //percorrer(dadosBens) { itemBens ->
    
    inconsistencia = "NAO"
    
    baixas = todosBaixas[idBem] ?: []
    baixadoValido = baixas.any { it.baixa.dhBaixa <= p_dataFinBaixa }
    
    if (itemBens.situacaoBem == "BAIXADO" && baixadoValido) {
      return
    }
    
    // Busca todas depreciações do bem
    depreciacoes = todosDepreciacoes[idBem] ?: []
    
    // Busca dados do bem
    bens = todosBens[idBem] ?: []
    bens = bens.sort { it.dhMovimento }
    
    // Busca reavaliações
    reavaliacoes = bens.findAll { it.origem == "REAVALIACAO" }
    
    if (reavaliacoes) {
      //imprimir "tem reavaliacao"
      
      // Pega a última reavaliação
      ultimaReav = reavaliacoes.max { it.dhMovimento }
      //imprimir "Data da última reavaliação --> ${ultimaReav.dhMovimento}"
      
      tipoVariacao = ultimaReav.tipoReavaliacao?.variacao ?: ""
      
      vlLiquidoAnterior = ultimaReav.vlLiquidoAnterior ?: 0
      vlMovimento = ultimaReav.vlMovimento ?: 0
      
      if (tipoVariacao == "V") {
        vlAquisicao = vlLiquidoAnterior + vlMovimento
      } else {
        vlAquisicao = vlLiquidoAnterior - vlMovimento
      }
      
      // Filtra depreciações APENAS após a última reavaliação
      depreciacoes = depreciacoes.findAll { it.dhMovimento > ultimaReav.dhMovimento }
      
    } else {
      //imprimir "nao tem reavaliacao"
      // Soma todas aquisições
      vlAquisicao = bens.findAll { it.origem == "AQUISICAO" }
      .sum { it.vlMovimento ?: 0 } ?: 0
    }
    
    // Soma os valores de depreciação (filtrados)
    vlDepreciado = depreciacoes.sum { it.vlMovimento ?: 0 } ?: 0
    
    /*imprimir "vlAquisicao --> $vlAquisicao"
    imprimir "vlDepreciado --> $vlDepreciado"*/
    
    vlTransferencia = 0
    temTransferencia = "NAO"
    transferencia = bens.max{ it.dhMovimento }
    //imprimir "data do ultimo registro --> " + transferencia
    se(transferencia?.origem == "TRANSFERENCIA_ENTRADA" || transferencia?.origem == "TRANSFERENCIA_SAIDA"){
      //imprimir "transferencia é o ultimo registro"
      temTransferencia = "SIM"
      vlTransferencia = transferencia?.vlMovimento?:0
      //imprimir "vlTransferencia --> " + vlTransferencia
    }
    
    calculo = temTransferencia == "SIM" ? vlTransferencia : vlAquisicao - vlDepreciado
    calculo = Numeros.arredonda(calculo,2)
    //imprimir "calculo --> " + calculo
    liquidoContabilBem = Numeros.arredonda(itemBens.bemValores.vlLiquidoContabil,2)
    //imprimir "liquidoContabilBem --> " + liquidoContabilBem
    
    se(calculo != liquidoContabilBem){
      //imprimir "há inconsistência"
      inconsistencia = "SIM"
    }
    
    // Pega o último vlMovimento
    vlMovimentoUltimo = bens ? bens.last().bem.bemValores.vlLiquidoContabil : 0
    //bens ? bens.last().vlMovimento : 0
    vlLiquidoContabil = vlMovimentoUltimo
    
    if (p_tipoDocumento == "ANALITICO") {
      registro = gerarRegistro(itemBens, vlDepreciado)
      /*arquivo.escrever("$registro.numBem | $registro.vlAquisicao")
      arquivo.novaLinha()*/
      fonte.inserirLinha(registro)
      contador += 1
      //imprimir registro
      //imprimir "---------------"
    } else {
      chave = [grupoBem: itemBens.grupoBem.id]
      if (mapaBens[chave]) {
        mapaBens[chave].vlAquisicao += vlAquisicao
        mapaBens[chave].vlDepreciado += vlDepreciado ?: 0.0
        mapaBens[chave].vlLiquidoContabil += temTransferencia == "SIM" ? vlTransferencia : vlAquisicao - vlDepreciado
        // Se algum bem do grupo for inconsistente, marca o grupo como inconsistente
        if (inconsistencia == "SIM") {
          mapaBens[chave].inconsistencia = "SIM"
        }
      } else {
        mapaBens[chave] = gerarRegistro(itemBens, vlDepreciado)
      }
    }
  }
}
//imprimir contador

// Gera registros sintéticos
if (p_tipoDocumento != "ANALITICO") {
  mapaBens.each { k, v ->
    //imprimir v
    fonte.inserirLinha(v)
  }
}

//Resultado.arquivo(arquivo)

retornar fonte