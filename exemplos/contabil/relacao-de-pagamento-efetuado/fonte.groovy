def listDataBase = [];
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();
utilFiltro = Scripts.util_filtro_nivel_conteudo.importar();

/* INICIO PARAMETROS ORCAMETARIOS*/
buscaParametros = { exercicio ->
  dadosParametros = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos: "exercicio.ano,estagioEfetivacaoRetencao", criterio: "exercicio.ano = $exercicio")
  
  estagioEfetivacaoRetencao = 'P'
  
  for (parametroOrc in dadosParametros) {
    if (parametroOrc.estagioEfetivacaoRetencao == 'LIQUIDACAO') {
      estagioEfetivacaoRetencao = 'L'
    }
  }
  return estagioEfetivacaoRetencao
}

esquema = [
  g1: Esquema.caracter,
  g1Desc: Esquema.caracter,
  g2: Esquema.caracter,
  g2Desc: Esquema.caracter,
  g3: Esquema.caracter,
  g3Desc: Esquema.caracter,
  principalId: Esquema.caracter,
  entidadeId: Esquema.caracter,
  entidadeNome: Esquema.caracter,
  dataMov: Esquema.data,
  dataFormatada: Esquema.caracter,
  tipoDoc: Esquema.caracter,
  numeroDoc: Esquema.caracter,
  numeroPagamento: Esquema.caracter,
  numeroEmpenho: Esquema.caracter,
  organogramaNome: Esquema.caracter,
  organogramaNumero: Esquema.caracter,
  ConcEmpenhoAno: Esquema.caracter,
  anoExerc: Esquema.caracter,
  naturezaElemento: Esquema.caracter,
  numeroConta: Esquema.caracter,
  numeroProcesso: Esquema.caracter,
  numeroSF: Esquema.caracter,
  numeroContrato: Esquema.caracter,
  modalidade: Esquema.caracter,
  licitacao: Esquema.caracter,
  nomeCredor: Esquema.caracter,
  cnpjCredor: Esquema.caracter,
  totalBruto: Esquema.numero,
  totalPago: Esquema.numero,
  totalRetido: Esquema.numero,
  //listaRecursos: Esquema.lista(
  //Esquema.objeto([
  recursoId: Esquema.caracter,
  recursoNumero: Esquema.caracter,
  valorBruto: Esquema.numero,
  valorRetido: Esquema.numero,
  valorPago: Esquema.numero,
  especificacao: Esquema.caracter,
  //])),
  listaDescricao: Esquema.lista(
    Esquema.objeto([
      descricaoEspecificacao: Esquema.caracter,
    ])),
  listaComprovantes: Esquema.lista(
    Esquema.objeto([
      tipoComprovante: Esquema.caracter,
      numeroComprovante: Esquema.caracter,
      dataComprovante: Esquema.caracter,
      nomeCredorComprovante: Esquema.caracter,
      valorLiquidoComprovante: Esquema.numero,
      comprovantes: Esquema.caracter,
      retencoesPrevidenciarias: Esquema.objeto([
        codigo: Esquema.caracter,
        valorInss: Esquema.numero,
        baseInss: Esquema.numero,
        valorSubContratados: Esquema.numero,
        valor15Anos: Esquema.numero,
        valor20Anos: Esquema.numero,
        valor25Anos: Esquema.numero,
      ]),
      retencoesFontes: Esquema.objeto([
        credor: Esquema.caracter,
        natureza: Esquema.caracter,
        classificacao: Esquema.caracter,
        isentoOuNaoTributavel: Esquema.caracter,
        valorBruto: Esquema.numero,
        valorImpostoRenda: Esquema.numero,
        valorImpostoRendaBaseCalculo: Esquema.numero,
        valorRendimentoIsento: Esquema.numero,
        valorCsll: Esquema.numero,
        valorCsllBaseCalculo: Esquema.numero,
        valorCofins: Esquema.numero,
        valorCofinsBaseCalculo: Esquema.numero,
        valorPisPasep: Esquema.numero,
        valorPisPasepBaseCalculo: Esquema.numero,
        valorAgregado: Esquema.numero,
        valorAgregadoBaseCalculo: Esquema.numero,
      ])
    ])),
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  siaficIdentificacao: Esquema.caracter,
  listaItensEmpenho: Esquema.lista(
    Esquema.objeto([
      descricao: Esquema.caracter,
      quantidade: Esquema.numero,
      valorUnitario: Esquema.numero,
      valorTotal: Esquema.numero
    ]))
];

fonte = Dados.dinamico.v2.novo(esquema);

exercicio = parametros.exercicio.valor;
entidade = parametros.entidades.valor;
dtInicial = parametros.dataInicial.valor;
dtFinal = parametros.dataFinal.valor;
dataInicial = parametros.dataInicial.valor.format("yyyy-MM-dd");
dataFinal = parametros.dataFinal.valor.format("yyyy-MM-dd");
tipoDocumento = parametros.tipoDocumento.selecionado.valor;
conta = parametros.conta.valor;
credor = parametros.credor.selecionados?.valor.collect { it.toLong() }
acao = parametros.acao.selecionados?.valor;
comprovantes = parametros.comprovantes.selecionado.valor;
anulacoes = parametros.anulacoes.selecionado.valor;
p_especificacao = parametros.p_especificacao.selecionado?.valor;
organograma = parametros.organograma.selecionados?.valor
natureza = parametros.natureza.valor;
numerosEmpenhos = parametros.numerosEmpenhos.selecionados?.valor;
p_tipoRecurso = parametros.p_tipoRecurso.selecionado.valor;
p_categoriaRecurso = parametros.p_categoriaRecurso.selecionado.valor;
p_nivelRecurso = parametros.p_nivelRecurso.valor?.toInteger();
p_conteudoNivel = parametros.p_conteudoNivel.selecionados?.valor;
recurso = parametros.recurso.selecionados?.valor;
g1 = parametros.agrupador1.valor
g2 = parametros.agrupador2.valor
g3 = parametros.agrupador3.valor
p_funcao = ((parametros?.funcao?.valor ?: null != null) ? parametros.funcao.valor.dividir(~/,/) : null);
p_subfuncao = ((parametros?.subfuncao?.valor ?: null != null) ? parametros.subfuncao.valor.dividir(~/,/) : null);
codigoAssinatura = parametros.assinatura.valor;
p_demonstrar_dr = parametros.p_demonstrar_dr.selecionado.valor;
p_listaItens = parametros.listaItens.valor
p_nivelOrganograma = parametros.p_nivelOrganograma.valor?.toInteger();
p_nivelAcao = parametros.p_nivelAcao.valor?.toInteger();
p_conteudo_acao = parametros.p_conteudo_acao.selecionados?.valor
p_conteudo_organograma = parametros.p_conteudo_organograma.selecionados?.valor
p_anoProcesso = parametros.p_anoProcesso.valor;
p_numeroProcesso = parametros.p_numeroProcesso.valor;
p_contrato = parametros.p_contrato.selecionados;
p_retencoesEFDReinf = parametros.p_retencoesEFDReinf?.selecionado?.valor


formataCPFCNPJ = { numero ->
  if (!numero) return ''
  
  // Remove apenas pontos, traços, barras e espaços, mantendo letras e números
  def documentoLimpo = numero.toString().replaceAll(/[\.\-\/\s]/, '').toUpperCase()
  
  switch (documentoLimpo.length()) {
    case 11: // CPF (Continua igual, apenas números)
    return documentoLimpo.replaceAll(/(\d{3})(\d{3})(\d{3})(\d{2})/, '$1.$2.$3-$4')
    
    case 14: // CNPJ Alfanumérico ou Tradicional
    // Usamos .match para garantir a estrutura correta (8 alfanuméricos + 6 numéricos)
    if (documentoLimpo ==~ /^[A-Z0-9]{8}[0-9]{6}$/) {
      // Captura os grupos mistos e aplica a máscara
      return documentoLimpo.replaceAll(/^([A-Z0-9]{2})([A-Z0-9]{3})([A-Z0-9]{3})([0-9]{4})([0-9]{2})$/, '$1.$2.$3/$4-$5')
    }
    return documentoLimpo // Se tiver 14 caracteres mas fora do padrão da Receita
    
    default:
      return documentoLimpo
  }
}

if (p_contrato) {
  contratosFilter = p_contrato.collect { it.toString() }
}

mapExtratoRec = [:];

// chama função que busca o estagio de efetivação das retenções
estagioEfetivacaoRetencao = buscaParametros(exercicio);

//RECURSOS
utilFiltro.validaRecurso(recurso, p_nivelRecurso, p_conteudoNivel)

if (recurso || p_tipoRecurso != "TODOS" || p_categoriaRecurso != "TODOS" || p_conteudoNivel) {
  
  idConfigRecurso = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configRecurso(id)", criterio : "exercicio.ano = $exercicio", primeiro : true)?.configRecurso?.id ?: null
  if (!idConfigRecurso) {
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de recurso válida!")
  }
  
  niveisRecurso = [];
  listaIdsRecursos = [];
  
  filtroRecursos = "configuracao.id = $idConfigRecurso"
  if (recurso) {
    recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("'").replaceAll(",", "','").replaceAll(" ", "");
    filtroRecursos += " and numero in ($recurso)";
  }
  
  if (p_tipoRecurso in ["ORDINARIO", "VINCULADO"]) {
    filtroRecursos += " and tipo = '${p_tipoRecurso}'";
  } 
  
  if (p_categoriaRecurso == 'PRINCIPAL') {
    filtroRecursos += " and superavitFinanceiro = false"
  } else if (p_categoriaRecurso == 'SUPERAVIT') {
    filtroRecursos += " and superavitFinanceiro = true"
  }
  
  if (p_conteudoNivel) {
    filtroListRec = utilFiltro.recurso(exercicio, p_nivelRecurso, p_conteudoNivel)
    filtroRecursos += " and (${filtroListRec.collect{"${ it } "}.join(' or ')})"
  }
  
  dadosRecursos = Dados.contabilidade.v1.recursos.busca(criterio: filtroRecursos, campos: "id")
  percorrer(dadosRecursos) {
    itemRecursos ->
    listaIdsRecursos << itemRecursos.id
  }
  listaIdsRecursos = (listaIdsRecursos.size() > 0) ? listaIdsRecursos : [0]
}

// ORGANOGRAMAS
filtroListOrg = utilFiltro.organograma(exercicio, organograma, p_nivelOrganograma, p_conteudo_organograma)

// AÇÕES
filtroListAcao = utilFiltro.acao(exercicio, acao, p_nivelAcao, p_conteudo_acao)


// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idRecurso = configuracoesOrcamentarias.find { item -> item.configuracao == "RECURSO" }
idOrganograma = configuracoesOrcamentarias.find { item -> item.configuracao == "ORGANOGRAMA" }
idNaturezaDespesa = configuracoesOrcamentarias.find { item -> item.configuracao == "NATUREZA_DESPESA" }

// pegando as formatações das mascaras de configurações do sistema
marcaraRecurso = utilitarios.formatacaoMascara(idRecurso)
mascaraOrganograma = utilitarios.formatacaoMascara(idOrganograma)
mascaraNarureza = utilitarios.formatacaoMascara(idNaturezaDespesa)

idOrganograma = idOrganograma.id
if (organograma) {
  organograma = organograma.sort{ it }
}

arrayFilterOrgan = [];

// Configura o parâmetro opcional de organograma no filtro


if (organograma) {
  criterioOrganograma = "";
  
  
  fonteConfigOrganograma = Dados.contabilidade.v1.organogramas;
  camposConfigOrganograma = "configuracao.id,id,numero";
  criterioConfigOrganograma = "configuracao.id = $idOrganograma and numero in ('${organograma.join("','")}')"
  
  //percorre a fonte de organogramas para identificar o numero formatado
  for (configOrganograma in fonteConfigOrganograma.busca(campos: camposConfigOrganograma, criterio: criterioConfigOrganograma, ordenacao: "numero asc")) {
    for (map in organograma.indexed()) {
      if (configOrganograma.numero == map.value) {
        arrayFilterOrgan << configOrganograma.id
        break;
      }
    }
  }
  criterioOrganograma += " and pagamento.empenho.despesa.organograma.id in (${arrayFilterOrgan.join(',')})";
}

if (numerosEmpenhos) {
  criterioEmpenhos = " and " + utilitarios.numeracaoDocumentosLotes(numerosEmpenhos);
}
/*BUSCA IDS DAS CONTAS BANCÁRIAS*/

// QUANDO NÃO INFORMADA ENTIDADE, FAZ A BUSCA POR TODAS PARA EMISSÃO CONSOLIDADA
if (!entidade) {
  criterioEntidade = "id > 0"
} else {
  criterioEntidade = "id in ($entidade)"
}
dadosEntidades = Dados.contabilidade.v1.entidades.busca(campos: "id", criterio: criterioEntidade);
entidade = [];
for (ent in dadosEntidades) {
  entidade << ent.id;
}

mapComprovantePagamentos = [: ];
mapComprovanteLiquidacao = [: ];
listaIdsPagamentoLiquidacao = [];
listaComprovantesLiquidacao = [];

fontePagamentoEmpenhos = Dados.contabilidade.v1.pagamentosEmpenhos;

if (!(tipoDocumento in ["DEVOLUCAO_RECEITA", "DESPESAS_EXTRAS"])) {  //inicio documentos de empenho
  
  if (comprovantes == "S" || p_especificacao == "L" || p_retencoesEFDReinf == "SIM") {
    
    fonteLiquidacoesVinculadas = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
    criterioLiquidacoesVinculadas = "pagamento.exercicio.ano = $exercicio and pagamento.data >= $dataInicial and pagamento.data <= $dataFinal and entidade.id in (${entidade.join(',')})";
    
    if (conta) {
      criterioLiquidacoesVinculadas += " and pagamento.baixa.contaBancariaEntidade.id in ($conta)";
    }
    if (tipoDocumento == "EMPENHO_EXERCICIO") {
      criterioLiquidacoesVinculadas += " and pagamento.restoPagar = false";
    } else if (tipoDocumento == "RESTOS_PAGAR") {
      criterioLiquidacoesVinculadas += " and pagamento.restoPagar = true";
    }
    
    criterioLiquidacoesVinculadas += getCriterioEmpenho("pagamento.")
    
    if (credor) {
      criterioLiquidacoesVinculadas += " and pagamento.empenho.credor.id in (${credor.join(',')})";
    }
    
    def lPagamentosEmpenhos = Dados.contabilidade.v1.pagamentosEmpenhos.busca(
      campos: "id",
      criterio: criterioLiquidacoesVinculadas.replaceAll(/pagamento./,'')).collect{ it.id }
    for(lPagto in lPagamentosEmpenhos.collate(200)){
      dadosLiquidacoesVinculadas = fonteLiquidacoesVinculadas.busca(
        campos: "liquidacao(id,especificacao), pagamento(id, empenho(processoAdministrativo(contrato(numeroContratacao, anoContratacao)), contrato(id, numeroContratacao, anoContratacao)))", 
        criterio: "pagamento.id in (${lPagto.join(',')})"
      )
      for (liquidacoesVinculadas in dadosLiquidacoesVinculadas) {
        
        if (p_contrato) {
          contrato = liquidacoesVinculadas.pagamento.empenho.contrato.numeroContratacao == 0 ? liquidacoesVinculadas.pagamento.empenho.processoAdministrativo.contrato.numeroContratacao + '/' + liquidacoesVinculadas.pagamento.empenho.processoAdministrativo.contrato.anoContratacao : liquidacoesVinculadas.pagamento.empenho.contrato.numeroContratacao + '/' + liquidacoesVinculadas.pagamento.empenho.contrato.anoContratacao
          if (!(contrato in (contratosFilter))) {
            continue
          }
        }
        listaIdsPagamentoLiquidacao << [liquidacaoId: liquidacoesVinculadas.liquidacao.id, pagamentoId: liquidacoesVinculadas.pagamento.id, descricaoEspecificacao: liquidacoesVinculadas.liquidacao.especificacao]
      }
    }    
    if (comprovantes == "S" || p_retencoesEFDReinf == "SIM") {
      if (listaIdsPagamentoLiquidacao.size() > 0) {
        
        retencoesPrevidenciarias = [:]
        retencoesFontes = [:]
        
        if (p_retencoesEFDReinf == "SIM") { 
          fonteRetencoesPrevidenciarias = Dados.contabilidade.v1.retencoesPrevidenciariasPrestadorServico;
          retencoesPrevidenciarias = fonteRetencoesPrevidenciarias.busca(campos: "retencaoPrevidenciariaPrestadorServico(codigoServico, valorInss, baseCalculoInss, valorRetSubContratados, valorServico15Anos, valorServico20Anos, valorServico25Anos), comprovante(id)").groupBy { it.comprovante.id }.collectEntries {
            chave, valor ->
            
            [
              (chave): valor.collect {
                [
                  codigo: it.retencaoPrevidenciariaPrestadorServico.codigoServico?.value,
                  valorInss: it.retencaoPrevidenciariaPrestadorServico.valorInss,
                  baseInss: it.retencaoPrevidenciariaPrestadorServico.baseCalculoInss,
                  valorSubContratados: it.retencaoPrevidenciariaPrestadorServico.valorRetSubContratados,
                  valor15Anos: it.retencaoPrevidenciariaPrestadorServico.valorServico15Anos,
                  valor20Anos: it.retencaoPrevidenciariaPrestadorServico.valorServico20Anos,
                  valor25Anos: it.retencaoPrevidenciariaPrestadorServico.valorServico25Anos
                ]
              }
            ]
          }
          
          fonteRetencoesFontes = Dados.contabilidade.v1.retencoesFontesComprovantes;
          retencoesFontes = fonteRetencoesFontes.busca(campos: "comprovante(id), retencaoFonte(credor(nome), naturezaRendimento, origemNaturezaRendimento, origemRendimentoIsento, valorBruto, valorImpostoRenda, valorImpostoRendaBaseCalculo, valorRendimentoIsento, valorCsll, valorCsllBaseCalculo, valorCofins, valorCofinsBaseCalculo, valorPisPasep, valorPisPasepBaseCalculo, valorAgregado, valorAgregadoBaseCalculo)").groupBy { it.comprovante.id }.collectEntries {
            chave, valor ->
            [
              (chave): valor.collect {
                [
                  credor: it.retencaoFonte.credor.nome,
                  natureza: getValor(it.retencaoFonte.naturezaRendimento),
                  classificacao: getDescricao(it.retencaoFonte.origemNaturezaRendimento),
                  isentoOuNaoTributavel: getValor(it.retencaoFonte.origemRendimentoIsento),
                  valorBruto: it.retencaoFonte.valorBruto,
                  valorImpostoRenda: it.retencaoFonte.valorImpostoRenda,
                  valorImpostoRendaBaseCalculo: it.retencaoFonte.valorImpostoRendaBaseCalculo,
                  valorRendimentoIsento: it.retencaoFonte.valorRendimentoIsento,
                  valorCsll: it.retencaoFonte.valorCsll,
                  valorCsllBaseCalculo: it.retencaoFonte.valorCsllBaseCalculo,
                  valorCofins: it.retencaoFonte.valorCofins,
                  valorCofinsBaseCalculo: it.retencaoFonte.valorCofinsBaseCalculo,
                  valorPisPasep: it.retencaoFonte.valorPisPasep,
                  valorPisPasepBaseCalculo: it.retencaoFonte.valorPisPasepBaseCalculo,
                  valorAgregado: it.retencaoFonte.valorAgregado,
                  valorAgregadoBaseCalculo: it.retencaoFonte.valorAgregadoBaseCalculo,
                ]
              }
            ]
          }
        }
        
        for (ids in listaIdsPagamentoLiquidacao.collate(50)) {
          idsLiquidacao = ids.liquidacaoId.join(",")
          
          //IDENTIFICA OS COMPROVANTES DA LIQUIDACAO
          fonteComprovantesPag = Dados.contabilidade.v1.comprovantesLiquidacoes;
          camposComprovantesPag = "comprovanteVinculo(id,valor, comprovante(id)), liquidacao(id,especificacao), comprovanteVinculo.comprovante.credor.nome, comprovanteVinculo.comprovante.tipo.descricao, comprovanteVinculo.comprovante(numero,data,valorLiquido)";
          
          criterioComprovantesPag = "comprovanteVinculo.entidade.id in (${entidade.join(',')}) and liquidacao.id in ($idsLiquidacao)";
          
          dadosComprovantesPag = fonteComprovantesPag.busca(campos: camposComprovantesPag, criterio: criterioComprovantesPag, ordenacao: "comprovanteVinculo.comprovante.data asc")
          
          for (comprovantesPag in dadosComprovantesPag) {
            
            //imprimir comprovantesPag
            listaComprovantesPagamentos = [];
            listaComprovantesLiquidacao = [];
            listaDescricaoEmpenhoLiquidacao = [];
            
            pagamentoIds = listaIdsPagamentoLiquidacao.findAll{ it.liquidacaoId == comprovantesPag.liquidacao.id }.pagamentoId;
            
            for (pagamentoId in pagamentoIds) {
              
              listaComprovantesPagamentos = [];
              listaDescricaoEmpenhoLiquidacao = [];
              
              // Criação do Mapa com os comprovantes do pagamento/liquidacao
              chaveComprovantePagamentos = [pagamentoId: pagamentoId];
              
              // MAP DOS COMPROVANTES DO PAGAMENTO
              listComprovantesAux = [
                tipoComprovante: comprovantesPag.comprovanteVinculo.comprovante.tipo.descricao,
                numeroComprovante: comprovantesPag.comprovanteVinculo.comprovante.numero,
                dataComprovante: comprovantesPag.comprovanteVinculo.comprovante.data.format("dd/MM/yyyy"),
                nomeCredorComprovante: comprovantesPag.comprovanteVinculo.comprovante.credor.nome,
                valorLiquidoComprovante: Numeros.arredonda(comprovantesPag.comprovanteVinculo.valor, 2),
                comprovantes: comprovantes,
                retencoesPrevidenciarias: retencoesPrevidenciarias[comprovantesPag.comprovanteVinculo.comprovante.id],
                retencoesFontes: retencoesFontes[comprovantesPag.comprovanteVinculo.comprovante.id],
              ]
              
              if (mapComprovantePagamentos[chaveComprovantePagamentos]) {
                
                if (mapComprovantePagamentos[chaveComprovantePagamentos].listaComprovantesPagamentos) {
                  
                  listaComprovantesPagamentos = mapComprovantePagamentos[chaveComprovantePagamentos].listaComprovantesPagamentos;
                  
                  listaComprovantesPagamentos << listComprovantesAux
                  
                  mapComprovantePagamentos[chaveComprovantePagamentos] << [listaComprovantesPagamentos: listaComprovantesPagamentos]
                }
              } else {
                listaComprovantesPagamentos << listComprovantesAux
                
                listaDescricaoEmpenhoLiquidacao << [descricaoEspecificacao: comprovantesPag.liquidacao.especificacao]
                mapComprovantePagamentos[chaveComprovantePagamentos] = [listaComprovantesPagamentos: listaComprovantesPagamentos, listaDescricaoEmpenhoLiquidacao: listaDescricaoEmpenhoLiquidacao]
              }
            }
            
            chaveComprovanteLiquidacao = [liquidacaoId: comprovantesPag.liquidacao.id];
            
            
            listaCompLiquidAux = [
              tipoComprovante: comprovantesPag.comprovanteVinculo.comprovante.tipo.descricao,
              numeroComprovante: comprovantesPag.comprovanteVinculo.comprovante.numero,
              dataComprovante: comprovantesPag.comprovanteVinculo.comprovante.data.format("dd/MM/yyyy"),
              nomeCredorComprovante: comprovantesPag.comprovanteVinculo.comprovante.credor.nome,
              valorLiquidoComprovante: Numeros.arredonda(comprovantesPag.comprovanteVinculo.valor, 2),
              comprovantes: comprovantes,
              retencoesPrevidenciarias: retencoesPrevidenciarias[comprovantesPag.comprovanteVinculo.comprovante.id],
              retencoesFontes: retencoesFontes[comprovantesPag.comprovanteVinculo.comprovante.id],
            ]
            
            // MAP DOS COMPROVANTES DA LIQUIDACAO
            if (mapComprovanteLiquidacao[chaveComprovanteLiquidacao]) {
              if (mapComprovanteLiquidacao[chaveComprovanteLiquidacao].listaComprovantesLiquidacao) {
                
                listaComprovantesLiquidacao = mapComprovanteLiquidacao[chaveComprovanteLiquidacao].listaComprovantesLiquidacao;
                
                listaComprovantesLiquidacao << listaCompLiquidAux
                
                mapComprovanteLiquidacao[chaveComprovanteLiquidacao] << [listaComprovantesLiquidacao: listaComprovantesLiquidacao]
              }
            } else {
              listaComprovantesLiquidacao << listaCompLiquidAux
              mapComprovanteLiquidacao[chaveComprovanteLiquidacao] = [listaComprovantesLiquidacao: listaComprovantesLiquidacao]
            }
          }
        } // FIM DO FOR listaIdsPagamentoLiquidacao
      } // FIM DO IF listaIdsPagamentoLiquidacao > 0
    } // FIM DO IF comprovantes
  }
  
  
  /*BUSCA DADOS DOS PAGAMENTOS DOS EMPENHOS*/
  for (ent in entidade) {
    listaIdsPagamentos = [];
    listaIdsAnulacoes = [];
    listaIdsAnulacoesPeriodo = [];
    listaIdsRetencoes = [];
    mapRetencoes = [: ];
    mapPagamentos = [: ];
    mapAnulacoes = [: ];
    
    //ID dos pagamentos
    fontePagamentos = Dados.contabilidade.v1.recursos.pagamentos;
    filtroPagamentos = "pagamento.exercicio.ano = $exercicio and pagamento.entidade.id in ($ent) and pagamento.data >= $dataInicial and pagamento.data <= $dataFinal"
    
    if (conta) {
      filtroPagamentos += " and pagamento.baixa.contaBancariaEntidade.id in ($conta)";
    }
    
    filtroPagamentos += getCriterioEmpenho("pagamento.")
    
    if (credor) {
      filtroPagamentos += " and pagamento.empenho.credor.id in (${credor.join(',')})";
    }
    if (recurso || p_tipoRecurso != "TODOS" || p_categoriaRecurso != "TODOS" || p_conteudoNivel) {
      filtroPagamentos += " and recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})"
    }
    
    dadosPagamentos = fontePagamentos.busca(criterio: filtroPagamentos, campos: "pagamento(id), pagamento.empenho(id, numeroCadastro(numero), processoAdministrativo(contrato(numeroContratacao, anoContratacao)), contrato(id, numeroContratacao, anoContratacao))", ordenacao: "pagamento.id asc")
    
    percorrer(dadosPagamentos) {
      itemPagamentos ->
      //imprimir itemPagamentos
      if (p_contrato) {
        contrato = itemPagamentos.pagamento.empenho.contrato.numeroContratacao == 0 ? itemPagamentos.pagamento.empenho.processoAdministrativo.contrato.numeroContratacao + '/' + itemPagamentos.pagamento.empenho.processoAdministrativo.contrato.anoContratacao : itemPagamentos.pagamento.empenho.contrato.numeroContratacao + '/' + itemPagamentos.pagamento.empenho.contrato.anoContratacao
        if (contrato in (contratosFilter)) {
          listaIdsPagamentos << itemPagamentos.pagamento.id
        }
      } else {
        listaIdsPagamentos << itemPagamentos.pagamento.id
      }
    }
    
    //ID das retenções
    fontePagamentos = Dados.contabilidade.v1.retencoes.pagamentos;
    
    if (recurso || p_tipoRecurso != "TODOS" || p_categoriaRecurso != "TODOS" || p_conteudoNivel) {
      filtroPagamentos = Caracteres.substituir(filtroPagamentos, " and recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})", "")
    }
    if (numerosEmpenhos) {
      filtroNumeros = Caracteres.substituir(criterioEmpenhos, "numeroCadastro.numero", "pagamento.empenho.numeroCadastro.numero");
      filtroPagamentos = Caracteres.substituir(filtroPagamentos, filtroNumeros, "")
    }
    
    dadosPagamentos = fontePagamentos.busca(campos: "retencaoVinculo.id,pagamento(id, empenho(contrato(numeroContratacao, anoContratacao)))", criterio: filtroPagamentos)
    percorrer(dadosPagamentos) {
      itemPagamentos ->
      
      if (p_contrato) {
        contrato = itemPagamentos.pagamento.empenho.contrato.numeroContratacao == 0 ? itemPagamentos.pagamento.empenho.processoAdministrativo.contrato.numeroContratacao + '/' + itemPagamentos.pagamento.empenho.processoAdministrativo.contrato.anoContratacao : itemPagamentos.pagamento.empenho.contrato.numeroContratacao + '/' + itemPagamentos.pagamento.empenho.contrato.anoContratacao
        if (contrato in (contratosFilter)) {
          listaIdsPagamentos << itemPagamentos.pagamento.id
        }
      } else {
        listaIdsPagamentos << itemPagamentos.pagamento.id
      }
    }
    
    
    //* @CON-126196: Criada regra para considerar as anulações independente do pagamento, Cfe parâmetro
    if (anulacoes == "S") {
      
      fonteAnulacaoPagamentos = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;
      camposAnulacaoPagamentos = "anulacao(id,data,valor), numeroCadastro.numero, pagamento(id,data,valorTotalPagamento), pagamento.numeroCadastro.numero"
      
      criterioAnulacaoPagamentos = "anulacao.exercicio.ano = $exercicio and anulacao.entidade.id in ($ent)";
      criterioAnulacaoPagamentos += " and (anulacao.data >= $dataInicial and anulacao.data <= $dataFinal)";
      
      dadosAnulacaoPagamentos = fonteAnulacaoPagamentos.busca(campos: camposAnulacaoPagamentos,
                                                              criterio: criterioAnulacaoPagamentos, 
                                                              ordenacao: "pagamento.id asc")
      
      for (anulacaoEmp in dadosAnulacaoPagamentos) {
        
        if(anulacaoEmp.pagamento.data >= dtInicial && anulacaoEmp.pagamento.data <= dtFinal){
          continue;
        }
        
        listaIdsAnulacoes << anulacaoEmp.anulacao.id
        listaIdsAnulacoesPeriodo << anulacaoEmp.anulacao.id
        
        listaIdsPagamentos << anulacaoEmp.pagamento.id
        
        chave = [id: anulacaoEmp.anulacao.id]
        
        if (!mapAnulacoes[chave]) {
          mapAnulacoes[chave] = [idPagamento: anulacaoEmp.pagamento.id]
        }
        
      }
      
    }
    
    
    listaIdsPagamentos = listaIdsPagamentos.size() > 0 ? listaIdsPagamentos.unique() : []
    
    for (pag in listaIdsPagamentos.collate(100)) {
      
      fonteAnulacaoPagamentos = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;
      
      criterioAnulacaoPagamentos = "anulacao.exercicio.ano = $exercicio and anulacao.entidade.id in ($ent) and pagamento.id in (${pag.join(',')})";
      
      if (anulacoes == "N") {
        criterioAnulacaoPagamentos += " and anulacao.data >= $dataInicial and anulacao.data <= $dataFinal";
      }else{ //* @CON-126196: Criada regra para considerar as anulações até a data do pagamento, Cfe parâmetro
        criterioAnulacaoPagamentos += " and anulacao.data <= $dataFinal";
      }
      
      dadosAnulacaoPagamentos = fonteAnulacaoPagamentos.busca(campos: "pagamento.id,anulacao.id", criterio: criterioAnulacaoPagamentos, ordenacao: "pagamento.id asc")
      
      for (anulacaoEmp in dadosAnulacaoPagamentos) {
        
        listaIdsAnulacoes << anulacaoEmp.anulacao.id
        
        chave = [id: anulacaoEmp.anulacao.id]
        
        if (!mapAnulacoes[chave]) {
          mapAnulacoes[chave] = [idPagamento: anulacaoEmp.pagamento.id]
        } else {
          continue;
        }
      }
      
    }
    
    
    listaIdsAnulacoes.each{
      listaIdsPagamentos << it
    }
    listaIdsPagamentos = listaIdsPagamentos.size() > 0 ? listaIdsPagamentos.unique() : []
    
    for (pag in listaIdsPagamentos.collate(100)) {
      
      fonteExtratoRecursos = Dados.contabilidade.v1.extratoRecursos;
      filtroExtratoRecursos = "exercicio.ano = $exercicio and entidade.id in ($ent) and idRegistro in (${pag.join(',')}) and enquadramento = 'DISPONIVEL'"
      
      if (anulacoes == "N") {
        filtroExtratoRecursos += " and data >= $dataInicial and data <= $dataFinal"
      }
      
      if (recurso || p_tipoRecurso != "TODOS" || p_categoriaRecurso != "TODOS" || p_conteudoNivel) {
        filtroExtratoRecursos += " and recurso.id in (${listaIdsRecursos.join(',')})"
      }
      
      filtroExtratoRecursos += " and tipoRegistroDetalhamento in ('PAGAMENTO_BAIXA','ANULACAO_PAGAMENTO_BAIXA','PAGAMENTO_RETENCAO','ANULACAO_PAGAMENTO_RETENCAO')"
      
      dadosExtratoRecursos = fonteExtratoRecursos.busca(criterio: filtroExtratoRecursos, campos: "enquadramento, fator, recurso(numero,id), data, idRegistro, tipoRegistroDetalhamento, valor", ordenacao: "tipoRegistroDetalhamento desc")
      
      //@CON-143979 - Seleção das pernas de retenção a considerar (uma por retenção).
      //  No extrato cada retenção tem uma perna NEGATIVO (recurso do empenho) e uma POSITIVO (mesmo recurso, na extra, ou 1500.x, na orçamentária),
      //  e algumas têm uma segunda NEGATIVO repetida. Considera-se o valor da POSITIVO, no recurso da NEGATIVO de mesmo valor (recurso do empenho).
      //  Na anulação a lógica é espelhada (POSITIVO = recurso do empenho; NEGATIVO = perna original).
      listaLegsExtrato = []
      for (legAux in dadosExtratoRecursos) { listaLegsExtrato << legAux }
      legsContar = []
      gruposRetLeg = [:]
      for (ixAux = 0; ixAux < listaLegsExtrato.size(); ixAux++) {
        tpAux = listaLegsExtrato[ixAux].tipoRegistroDetalhamento.key
        if (tpAux in ['PAGAMENTO_RETENCAO', 'ANULACAO_PAGAMENTO_RETENCAO']) {
          chaveGrupoAux = "${listaLegsExtrato[ixAux].idRegistro}|${tpAux}"
          if (!gruposRetLeg[chaveGrupoAux]) { gruposRetLeg[chaveGrupoAux] = [preferidos: [], originais: [], tipo: tpAux] }
          fatorPreferido = (tpAux == 'PAGAMENTO_RETENCAO') ? "NEGATIVO" : "POSITIVO"
          if (listaLegsExtrato[ixAux].fator == fatorPreferido) { gruposRetLeg[chaveGrupoAux].preferidos << ixAux } else { gruposRetLeg[chaveGrupoAux].originais << ixAux }
        }
      }
      for (grpAux in gruposRetLeg.values()) {
        usadosAux = []
        for (iOrig in grpAux.originais) {
          parAux = -1
          for (iPref in grpAux.preferidos) {
            if (parAux == -1 && !(iPref in usadosAux)) {
              difAux = listaLegsExtrato[iPref].valor - listaLegsExtrato[iOrig].valor
              if (difAux < 0.005 && difAux > -0.005) { parAux = iPref }
            }
          }
          if (parAux != -1) { usadosAux << parAux; legsContar << parAux } else { legsContar << iOrig }
        }
      }
      idxLeg = -1
      for (itemExtratoRecursos in dadosExtratoRecursos) {
        idxLeg++
        
        if (itemExtratoRecursos.tipoRegistroDetalhamento.key in ['PAGAMENTO_BAIXA', 'PAGAMENTO_RETENCAO']) {
          
          //@CON-143979 - Considera apenas as pernas de retenção selecionadas acima (uma por retenção, no recurso do empenho).
          if (itemExtratoRecursos.tipoRegistroDetalhamento.key in ['PAGAMENTO_RETENCAO'] && !(idxLeg in legsContar)) { continue; }
          
          chave = [id: itemExtratoRecursos.idRegistro]
          
          valorRetido = itemExtratoRecursos.tipoRegistroDetalhamento.key in ['PAGAMENTO_RETENCAO'] ? itemExtratoRecursos.valor : 0.0;
          valorPago = itemExtratoRecursos.tipoRegistroDetalhamento.key in ['PAGAMENTO_BAIXA'] ? itemExtratoRecursos.valor : 0.0;
          
          if (!mapPagamentos[chave]) {
            
            mapPagamentos[chave] = [recurso: [(itemExtratoRecursos.recurso.id) : [recursoNumero: itemExtratoRecursos.recurso.numero, valorRetido: valorRetido, valorPago: valorPago]]];
          } else {
            if (mapPagamentos[chave].recurso[itemExtratoRecursos.recurso.id]) {
              mapPagamentos[chave].recurso[itemExtratoRecursos.recurso.id] << [valorRetido: mapPagamentos[chave].recurso[itemExtratoRecursos.recurso.id].valorRetido + valorRetido, valorPago: mapPagamentos[chave].recurso[itemExtratoRecursos.recurso.id].valorPago + valorPago];
            } else {
              mapPagamentos[chave].recurso << [(itemExtratoRecursos.recurso.id) : [recursoNumero: itemExtratoRecursos.recurso.numero, valorRetido: valorRetido, valorPago: valorPago]];
            }
          }
        } else { //Anulações
          
          //@CON-143979 - Espelho da regra do pagamento: na anulação considera a perna POSITIVO (retorno ao recurso do empenho).
          //if (itemExtratoRecursos.tipoRegistroDetalhamento.key in ['ANULACAO_PAGAMENTO_RETENCAO'] && itemExtratoRecursos.fator == "POSITIVO") { continue; }
          if (itemExtratoRecursos.tipoRegistroDetalhamento.key in ['ANULACAO_PAGAMENTO_RETENCAO'] && !(idxLeg in legsContar)) { continue; }
          
          chaveAnulacao = [id: itemExtratoRecursos.idRegistro]
          idPagamento = mapAnulacoes[chaveAnulacao].idPagamento
          
          valorRetido = itemExtratoRecursos.tipoRegistroDetalhamento.key in ['ANULACAO_PAGAMENTO_RETENCAO'] ? itemExtratoRecursos.valor : 0.0;
          valorPago = itemExtratoRecursos.tipoRegistroDetalhamento.key in ['ANULACAO_PAGAMENTO_BAIXA'] ? itemExtratoRecursos.valor : 0.0;
          
          chave = [id: idPagamento]
          
          if (mapPagamentos[chave]) {
            mapPagamentos[chave].recurso[itemExtratoRecursos.recurso.id] << [valorRetido: mapPagamentos[chave].recurso[itemExtratoRecursos.recurso.id].valorRetido - valorRetido,
                                                                             valorPago: mapPagamentos[chave].recurso[itemExtratoRecursos.recurso.id].valorPago - valorPago]
          } else {
            continue;
          }
        }
        
      }//Fim extratoRecursos
      
    }
    
    
    for (pag in listaIdsPagamentos.collate(100)) {
      //DADOS PAGAMENTOS EFETUADOS DE EMPENHOS
      
      criterioPagamentoEmpenhos = "exercicio.ano = $exercicio and data >= $dataInicial and data <= $dataFinal and empenho.entidade.id in ($ent)";
      
      if (conta) {
        criterioPagamentoEmpenhos += " and baixa.contaBancariaEntidade.id in ($conta)";
      }
      if (tipoDocumento == "EMPENHO_EXERCICIO") {
        criterioPagamentoEmpenhos += " and restoPagar = false";
      }
      if (tipoDocumento == "RESTOS_PAGAR") {
        criterioPagamentoEmpenhos += " and restoPagar = true";
      }
      
      criterioPagamentoEmpenhos += getCriterioEmpenho()
      
      if (credor) {
        criterioPagamentoEmpenhos += " and empenho.credor.id in (${credor.join(',')})";
      }
      
      criterioPagamentoEmpenhos += " and id in (${pag.join(',')})"
      
      camposPagamentoEmpenhos = "numeroCadastro.numero,id,data,empenho.exercicio.ano,exercicio.ano,entidade(id,nome),restoPagar,baixa.numeroDocumento,baixa.contaBancariaEntidade.conta(id,numero,digito), empenho(id,identificador),empenho.numeroCadastro.numero,empenho.natureza.numero,empenho.recursoVinculo.recurso.numero, empenho.contrato(numeroContratacao, anoContratacao, numeroSolicitacaoFornecimento, anoSolicitacaoFornecimento), empenho.processoAdministrativo(contrato(numeroContratacao, anoContratacao, numeroSolicitacaoFornecimento, anoSolicitacaoFornecimento), numeroProcesso,anoProcesso,numeroContratacao,anoContratacao,formaContratacao,modalidade),baixa.valor,baixa.contaBancariaEntidade.id,empenho.despesa.organograma(numero, descricao), empenho.credor(credorJuridica(pessoaJuridica(cnpj)),id,nome),empenho.divida.credor(credorJuridica(pessoaJuridica(cnpj)),id,nome),empenho.precatorio.credor(credorJuridica(pessoaJuridica(cnpj)),id,nome),empenho.diaria.credor(credorJuridica(pessoaJuridica(cnpj)),id,nome),empenho.especificacao, empenho.despesa.acao(numero, descricao)"
      
      numeroContrato = "";
      numeroSF = "";
      
      
      dadosPagamentoEmpenhos = fontePagamentoEmpenhos.busca(campos: camposPagamentoEmpenhos, criterio: criterioPagamentoEmpenhos, ordenacao: "id asc")
      
      for (pagamentosEmpenho in dadosPagamentoEmpenhos) {
        //imprimir pagamentosEmpenho
        if (p_contrato) {
          contrato = pagamentosEmpenho.empenho.contrato.numeroContratacao == 0 ? pagamentosEmpenho.empenho.processoAdministrativo.contrato.numeroContratacao + '/' + pagamentosEmpenho.empenho.processoAdministrativo.contrato.anoContratacao : pagamentosEmpenho.empenho.contrato.numeroContratacao + '/' + pagamentosEmpenho.empenho.contrato.anoContratacao
          if (!(contrato in (contratosFilter))) {
            continue
          }
        }
        
        numeroPagamento = pagamentosEmpenho.numeroCadastro.numero;
        if (numeroPagamento == 0) { continue }
        
        if (pagamentosEmpenho.empenho.processoAdministrativo.contrato.numeroContratacao || pagamentosEmpenho.empenho.processoAdministrativo.contrato.numeroSolicitacaoFornecimento) {
          numeroContrato = "$pagamentosEmpenho.empenho.processoAdministrativo.contrato.numeroContratacao/$pagamentosEmpenho.empenho.processoAdministrativo.contrato.anoContratacao"
          numeroSF = "$pagamentosEmpenho.empenho.processoAdministrativo.contrato.numeroSolicitacaoFornecimento/$pagamentosEmpenho.empenho.processoAdministrativo.contrato.anoSolicitacaoFornecimento"
        } else {
          numeroContrato = "$pagamentosEmpenho.empenho.contrato.numeroContratacao/$pagamentosEmpenho.empenho.contrato.anoContratacao";
          numeroSF = "$pagamentosEmpenho.empenho.contrato.numeroSolicitacaoFornecimento/$pagamentosEmpenho.empenho.contrato.anoSolicitacaoFornecimento"
        }
        
        listaDescricaoEmpenhoLiquidacao = [];
        
        if (p_especificacao == "E") {
          listaDescricaoEmpenhoLiquidacao << [descricaoEspecificacao: pagamentosEmpenho.empenho.especificacao]
        } else if (p_especificacao == "L") {
          listaDescricaoEmpenhoLiquidacao << [descricaoEspecificacao: listaIdsPagamentoLiquidacao.find{ it.pagamentoId == pagamentosEmpenho.id }.descricaoEspecificacao]
        }
        
        idCredor = 0;
        nomeCredor = "";
        cnpjCredor = "";
        
        switch (pagamentosEmpenho.empenho.identificador) {
          case "DIARIA":
          idCredor = pagamentosEmpenho.empenho.diaria.credor.id;
          nomeCredor = pagamentosEmpenho.empenho.diaria.credor.nome;
          cnpjCredor = formataCPFCNPJ(pagamentosEmpenho.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj);
          break;
          case "PRECATORIO":
          idCredor = pagamentosEmpenho.empenho.precatorio.credor.id;
          nomeCredor = pagamentosEmpenho.empenho.precatorio.credor.nome;
          cnpjCredor = formataCPFCNPJ(pagamentosEmpenho.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj);
          break;
          case "DIVIDA":
          idCredor = pagamentosEmpenho.empenho.divida.credor.id;
          nomeCredor = pagamentosEmpenho.empenho.divida.credor.nome;
          cnpjCredor = formataCPFCNPJ(pagamentosEmpenho.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj);
          break;
          default:
            idCredor = pagamentosEmpenho.empenho.credor.id;
          nomeCredor = pagamentosEmpenho.empenho.credor.nome;
          cnpjCredor = formataCPFCNPJ(pagamentosEmpenho.empenho.credor.credorJuridica.pessoaJuridica.cnpj);
          break;
        }
        
        if (idCredor == 0) {
          idCredor = pagamentosEmpenho.empenho.credor.id;  
          nomeCredor = pagamentosEmpenho.empenho.credor.nome;
          cnpjCredor = formataCPFCNPJ(pagamentosEmpenho.empenho.credor.credorJuridica.pessoaJuridica.cnpj);
        }
        
        //IDENTIFICA AS LIQUIDAÇÕES VINCULADAS AO PAGAMENTO
        listaComprovantesPagamentos = [];
        
        chaveComprovantePagamentos = [pagamentoId: pagamentosEmpenho.id];
        
        if (mapComprovantePagamentos[chaveComprovantePagamentos]) {
          listaComprovantesPagamentos = mapComprovantePagamentos[chaveComprovantePagamentos].listaComprovantesPagamentos;
          listaDescricaoEmpenhoLiquidacao = (p_especificacao == "L" ? mapComprovantePagamentos[chaveComprovantePagamentos].listaDescricaoEmpenhoLiquidacao : listaDescricaoEmpenhoLiquidacao);
        }
        
        chave = [id: pagamentosEmpenho.id]
        listaRecursos = [];
        
        totalBruto = 0.0
        totalPago = 0.0
        totalRetido = 0.0
        
        especificacao = listaDescricaoEmpenhoLiquidacao.size() > 0 ? listaDescricaoEmpenhoLiquidacao[0].descricaoEspecificacao.replaceAll("\n","").replaceAll("\r","") : "";
        
        if (mapPagamentos[chave]) {
          for (rec in mapPagamentos[chave].recurso.keySet()) {
            
            valorBruto = mapPagamentos[chave].recurso[rec].valorRetido + mapPagamentos[chave].recurso[rec].valorPago ?: 0.0;
            valorRetido = mapPagamentos[chave].recurso[rec].valorRetido ?: 0.0;
            valorPago = mapPagamentos[chave].recurso[rec].valorPago ?: 0.0;
            recursoNumero = mapPagamentos[chave].recurso[rec].recursoNumero ?: "";
            
            if (valorBruto == 0) { continue; }
            
            totalBruto += valorBruto
            totalPago += valorPago
            totalRetido += valorRetido
            
            //listaRecursos << [recursoId: rec, recursoNumero: utilitarios.formatarCampo(marcaraRecurso, recursoNumero), valorBruto: valorBruto, valorRetido: valorRetido, valorPago: valorPago, especificacao: especificacao]
            
            //DSI-11839 - Complementado a condição "|| valorDesconto != 0"
            //CON-120424 - Realizado o desmembramento dos dados por recurso
            listDados = [
              principalId: pagamentosEmpenho.id,
              entidadeId: pagamentosEmpenho.entidade.id,
              entidadeNome: pagamentosEmpenho.entidade.nome,
              dataMov: pagamentosEmpenho.data,
              tipoDoc: (pagamentosEmpenho.restoPagar == true ? "RESTO" : "EMP."),
              numeroDoc: pagamentosEmpenho.baixa?.numeroDocumento,
              numeroPagamento: pagamentosEmpenho.numeroCadastro.numero,
              empenhoId: pagamentosEmpenho.empenho.id,
              numeroEmpenho: pagamentosEmpenho.empenho.numeroCadastro.numero,
              organogramaNome: pagamentosEmpenho.empenho.despesa.organograma.descricao,
              organogramaNumero: utilitarios.formatarCampo(mascaraOrganograma, pagamentosEmpenho.empenho.despesa.organograma.numero),
              acaoNome: pagamentosEmpenho.empenho.despesa.acao.descricao,
              acaoNumero: pagamentosEmpenho.empenho.despesa.acao.numero,
              anoExerc: Caracteres.subTexto((pagamentosEmpenho.empenho.exercicio.ano + ""), 2, 2),
              naturezaElemento: utilitarios.formatarCampo(mascaraNarureza, pagamentosEmpenho.empenho.natureza.numero),
              numeroConta: "$pagamentosEmpenho.baixa.contaBancariaEntidade.conta.numero-$pagamentosEmpenho.baixa.contaBancariaEntidade.conta.digito",
              numeroProcesso: "$pagamentosEmpenho.empenho.processoAdministrativo.numeroProcesso/$pagamentosEmpenho.empenho.processoAdministrativo.anoProcesso",
              numeroContrato: numeroContrato,
              numeroSF: numeroSF,
              modalidade: pagamentosEmpenho.empenho.processoAdministrativo.modalidade,
              licitacao: "$pagamentosEmpenho.empenho.processoAdministrativo.numeroContratacao/$pagamentosEmpenho.empenho.processoAdministrativo.anoContratacao",
              nomeCredor: nomeCredor,
              cnpjCredor: cnpjCredor,
              //recursoEmpenho: utilitarios.formatarCampo(marcaraRecurso, pagamentosEmpenho.empenho.recursoVinculo.recurso.numero),
              //listaRecursos: listaRecursos,            
              
              recursoId: rec, 
              recursoNumero: utilitarios.formatarCampo(marcaraRecurso, recursoNumero), 
              valorBruto: valorBruto, 
              valorRetido: valorRetido, 
              valorPago: valorPago, 
              especificacao: especificacao,
              
              totalBruto: totalBruto,
              totalPago: totalPago,
              totalRetido: totalRetido,
              listaDescricao: listaDescricaoEmpenhoLiquidacao,
              listaComprovantes: listaComprovantesPagamentos,
            ]
            
            //if (listaRecursos.size() == 0) { continue; }
            if (listDados.size() == 0) { continue; }
            
            if (credor) {
              if (idCredor in credor) {
                listDataBase << listDados
              }
            } else {
              listDataBase << listDados
            }
          }
        }
      }
    } //Fim collate
    
    
    if(anulacoes == "S") {
      
      for(anlPag in listaIdsAnulacoesPeriodo.collate(100)) {
        //DADOS PAGAMENTOS EFETUADOS DE EMPENHOS
        //@CON-144260 - numero e digito da conta serão trazidos da baixa da anulação que foi habilitada
        fonteAnulacaoPagamentos = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;
        camposAnulacaoPagamentos = "anulacao(id,data,valor), numeroCadastro.numero, pagamento(id,data,valorTotalPagamento), pagamento.numeroCadastro.numero, pagamento.empenho.especificacao, "
        camposAnulacaoPagamentos += "pagamento.empenho.contrato(numeroContratacao,anoContratacao,numeroSolicitacaoFornecimento,anoSolicitacaoFornecimento), pagamento.empenho.processoAdministrativo.contrato(numeroContratacao,anoContratacao,numeroSolicitacaoFornecimento,anoSolicitacaoFornecimento), "
        camposAnulacaoPagamentos += "pagamento.empenho.identificador, pagamento.empenho.diaria.credor(id,nome), pagamento.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj, pagamento.empenho.precatorio.credor(id,nome), pagamento.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj, "
        camposAnulacaoPagamentos += "pagamento.empenho.divida.credor(id,nome), pagamento.empenho.divida.credor.credorJuridica.id, pagamento.empenho.credor(id,nome), pagamento.empenho.credor.credorJuridica.pessoaJuridica.cnpj, "
        camposAnulacaoPagamentos += "pagamento.empenho.diaria.credor.credorFisica.pessoaFisica.cpf, pagamento.empenho.precatorio.credor.credorFisica.pessoaFisica.cpf, pagamento.empenho.divida.credor.credorFisica.pessoaFisica.cpf, pagamento.empenho.credor.credorFisica.pessoaFisica.cpf, "
        camposAnulacaoPagamentos += "pagamento.entidade(id,nome), anulacao.data, pagamento.restoPagar, pagamento.baixa.numeroDocumento, pagamento.numeroCadastro.numero, pagamento.empenho.id, pagamento.empenho.numeroCadastro.numero,"
        camposAnulacaoPagamentos += "pagamento.empenho.despesa.organograma(numero,descricao), pagamento.empenho.despesa.acao(numero,descricao), pagamento.exercicio.ano, pagamento.empenho.despesa.natureza.numero, "
        camposAnulacaoPagamentos += "baixa.contaBancariaEntidade.conta(numero,digito), pagamento.empenho.processoAdministrativo(numeroProcesso,anoProcesso), "
        camposAnulacaoPagamentos += "pagamento.empenho.processoAdministrativo(modalidade,numeroContratacao,anoContratacao)"
        
        criterioAnulacaoPagamentos = "anulacao.exercicio.ano = $exercicio and (anulacao.data >= $dataInicial and anulacao.data <= $dataFinal) and anulacao.entidade.id in ($ent)";
        
        if (conta) {
          criterioAnulacaoPagamentos += " and pagamento.baixa.contaBancariaEntidade.id in ($conta)";
        }
        if (tipoDocumento == "EMPENHO_EXERCICIO") {
          criterioAnulacaoPagamentos += " and restoPagar = false";
        }
        if (tipoDocumento == "RESTOS_PAGAR") {
          criterioAnulacaoPagamentos += " and restoPagar = true";
        }
        
        criterioAnulacaoPagamentos += getCriterioEmpenho("pagamento.")
        
        if (credor) {
          criterioAnulacaoPagamentos += " and pagamento.empenho.credor.id in (${credor.join(',')})";
        }
        
        if (numerosEmpenhos) {
          filtroNumeros = (utilitarios.numeracaoDocumentosLotes(numerosEmpenhos)).replaceAll("numeroCadastro.numero", "pagamento.empenho.numeroCadastro.numero");
          criterioAnulacaoPagamentos += " and $filtroNumeros"
        }
        
        criterioAnulacaoPagamentos += " and id in (${anlPag.join(',')})"
        
        numeroContrato = "";
        numeroSF = "";
        
        dadosAnlPagamentoEmpenhos = fonteAnulacaoPagamentos.busca(campos: camposAnulacaoPagamentos, 
                                                                  criterio: criterioAnulacaoPagamentos, 
                                                                  ordenacao: "id asc")
        
        for (pagamentosEmpenho in dadosAnlPagamentoEmpenhos) {
          
          if (p_contrato) {
            contrato = pagamentosEmpenho.pagamento.empenho.contrato.numeroContratacao == 0 ? pagamentosEmpenho.pagamento.empenho.processoAdministrativo.contrato.numeroContratacao + '/' + pagamentosEmpenho.pagamento.empenho.processoAdministrativo.contrato.anoContratacao : pagamentosEmpenho.pagamento.empenho.contrato.numeroContratacao + '/' + pagamentosEmpenho.pagamento.empenho.contrato.anoContratacao
            if (!(contrato in (contratosFilter))) {
              continue
            }
          }
          
          numeroPagamento = pagamentosEmpenho.pagamento.numeroCadastro.numero;
          if (numeroPagamento == 0) { continue }
          
          if (pagamentosEmpenho.pagamento.empenho.processoAdministrativo.contrato.numeroContratacao || pagamentosEmpenho.pagamento.empenho.processoAdministrativo.contrato.numeroSolicitacaoFornecimento) {
            numeroContrato = "$pagamentosEmpenho.pagamento.empenho.processoAdministrativo.contrato.numeroContratacao/$pagamentosEmpenho.pagamento.empenho.processoAdministrativo.contrato.anoContratacao"
            numeroSF = "$pagamentosEmpenho.pagamento.empenho.processoAdministrativo.contrato.numeroSolicitacaoFornecimento/$pagamentosEmpenho.pagamento.empenho.processoAdministrativo.contrato.anoSolicitacaoFornecimento"
          } else {
            numeroContrato = "$pagamentosEmpenho.pagamento.empenho.contrato.numeroContratacao/$pagamentosEmpenho.pagamento.empenho.contrato.anoContratacao";
            numeroSF = "$pagamentosEmpenho.pagamento.empenho.contrato.numeroSolicitacaoFornecimento/$pagamentosEmpenho.pagamento.empenho.contrato.anoSolicitacaoFornecimento"
          }
          
          listaDescricaoEmpenhoLiquidacao = [];
          
          if (p_especificacao == "E") {
            listaDescricaoEmpenhoLiquidacao << [descricaoEspecificacao: pagamentosEmpenho.pagamento.empenho.especificacao]
          } else if (p_especificacao == "L") {
            
            //? @TES-19032: Alterado para que demonstre corretamente a especificação da liquidação
            descricaoEspecificacao = (listaIdsPagamentoLiquidacao.find{ it.pagamentoId == pagamentosEmpenho.pagamento.id }?.descricaoEspecificacao?:"")
            
            if(descricaoEspecificacao != "") {
              listaDescricaoEmpenhoLiquidacao << [descricaoEspecificacao: descricaoEspecificacao ]
            }else{
              
              fonteLiquidacoesVinculadas = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
              camposLiquidacoesVinculadas = "liquidacao(id,especificacao), pagamento(id, empenho(processoAdministrativo(contrato(numeroContratacao, anoContratacao)), contrato(id, numeroContratacao, anoContratacao)))"
              criterioLiquidacoesVinculadas = "pagamento.exercicio.ano = $exercicio and entidade.id in ($ent) and pagamento.id in ($pagamentosEmpenho.pagamento.id)";   
              
              dadosLiquidacoesVinculadas = fonteLiquidacoesVinculadas.busca(campos: camposLiquidacoesVinculadas, criterio: criterioLiquidacoesVinculadas)
              for(liquidacoesVinculadas in dadosLiquidacoesVinculadas) {
                listaDescricaoEmpenhoLiquidacao << [descricaoEspecificacao: liquidacoesVinculadas.liquidacao.especificacao ]
              }
              
            }
            
          }
          
          idCredor = 0;
          nomeCredor = "";
          cnpjCredor = "";
          
          switch (pagamentosEmpenho.pagamento.empenho.identificador) {
            case "DIARIA":
            idCredor = pagamentosEmpenho.pagamento.empenho.diaria.credor.id;
            nomeCredor = pagamentosEmpenho.pagamento.empenho.diaria.credor.nome;
            cnpjCredor = formataCPFCNPJ(pagamentosEmpenho?.pagamento?.empenho?.diaria?.credor?.credorJuridica?.pessoaJuridica?.cnpj?:pagamentosEmpenho.pagamento.empenho.diaria.credor.credorFisica.pessoaFisica.cpf);
            break;
            case "PRECATORIO":
            idCredor = pagamentosEmpenho.pagamento.empenho.precatorio.credor.id;
            nomeCredor = pagamentosEmpenho.pagamento.empenho.precatorio.credor.nome;
            cnpjCredor = formataCPFCNPJ(pagamentosEmpenho?.pagamento?.empenho?.precatorio?.credor?.credorJuridica?.pessoaJuridica?.cnpj?:pagamentosEmpenho.pagamento.empenho.precatorio.credor.credorFisica.pessoaFisica.cpf);
            break;
            case "DIVIDA":
            idCredor = pagamentosEmpenho.pagamento.empenho.divida.credor.id;
            nomeCredor = pagamentosEmpenho.pagamento.empenho.divida.credor.nome;
            cnpjCredor = formataCPFCNPJ(pagamentosEmpenho?.pagamento?.empenho?.divida?.credor?.credorJuridica?.pessoaJuridica?.cnpj?:pagamentosEmpenho.pagamento.empenho.divida.credor.credorFisica.pessoaFisica.cpf);
            break;
            default:
              idCredor = pagamentosEmpenho.pagamento.empenho.credor.id;
            nomeCredor = pagamentosEmpenho.pagamento.empenho.credor.nome;
            cnpjCredor = formataCPFCNPJ(pagamentosEmpenho?.pagamento?.empenho?.credor?.credorJuridica?.pessoaJuridica?.cnpj?:pagamentosEmpenho.pagamento.empenho.credor.credorFisica.pessoaFisica.cpf);
            break;
          }
          
          if (idCredor == 0) {
            idCredor = pagamentosEmpenho.pagamento.empenho.credor.id;  
            nomeCredor = pagamentosEmpenho.pagamento.empenho.credor.nome;
            cnpjCredor = formataCPFCNPJ(pagamentosEmpenho?.pagamento?.empenho?.credor?.credorJuridica?.pessoaJuridica?.cnpj?:pagamentosEmpenho.pagamento.empenho.credor.credorFisica.pessoaFisica.cpf);
          }
          
          //IDENTIFICA AS LIQUIDAÇÕES VINCULADAS AO PAGAMENTO
          listaComprovantesPagamentos = [];
          
          chaveComprovantePagamentos = [pagamentoId: pagamentosEmpenho.pagamento.id];
          
          if (mapComprovantePagamentos[chaveComprovantePagamentos]) {
            listaComprovantesPagamentos = mapComprovantePagamentos[chaveComprovantePagamentos].listaComprovantesPagamentos;
            listaDescricaoEmpenhoLiquidacao = (p_especificacao == "L" ? mapComprovantePagamentos[chaveComprovantePagamentos].listaDescricaoEmpenhoLiquidacao : listaDescricaoEmpenhoLiquidacao);
          }
          
          chave = [id: pagamentosEmpenho.pagamento.id]
          listaRecursos = [];
          
          totalBruto = 0.0
          totalPago = 0.0
          totalRetido = 0.0
          
          especificacao = listaDescricaoEmpenhoLiquidacao.size() > 0 ? listaDescricaoEmpenhoLiquidacao[0].descricaoEspecificacao.replaceAll("\n","").replaceAll("\r","") : "";
          
          if (mapPagamentos[chave]) {
            
            for (rec in mapPagamentos[chave].recurso.keySet()) {
              
              valorBruto = (pagamentosEmpenho.anulacao.valor * -1);
              valorRetido = 0.0;
              valorPago = (pagamentosEmpenho.anulacao.valor * -1);
              recursoNumero = mapPagamentos[chave].recurso[rec].recursoNumero ?: "";
              
              if (valorBruto == 0) { continue; }
              
              totalBruto += valorBruto
              totalPago += valorPago
              totalRetido += valorRetido
              
              //listaRecursos << [recursoId: rec, recursoNumero: utilitarios.formatarCampo(marcaraRecurso, recursoNumero), valorBruto: valorBruto, valorRetido: valorRetido, valorPago: valorPago, especificacao: especificacao]
              
              //DSI-11839 - Complementado a condição "|| valorDesconto != 0"
              //CON-120424 - Realizado o desmembramento dos dados por recurso
              //@CON-144260 - numeroConta será da baixa da anulação que foi habilitada
              listDados = [
                principalId: pagamentosEmpenho.pagamento.id,
                entidadeId: pagamentosEmpenho.pagamento.entidade.id,
                entidadeNome: pagamentosEmpenho.pagamento.entidade.nome,
                dataMov: pagamentosEmpenho.anulacao.data,
                tipoDoc: (pagamentosEmpenho.pagamento.restoPagar == true ? "RESTO" : "EMP."),
                numeroDoc: pagamentosEmpenho.pagamento.baixa?.numeroDocumento,
                numeroPagamento: pagamentosEmpenho.pagamento.numeroCadastro.numero,
                empenhoId: pagamentosEmpenho.pagamento.empenho.id,
                numeroEmpenho: pagamentosEmpenho.pagamento.empenho.numeroCadastro.numero,
                organogramaNome: pagamentosEmpenho.pagamento.empenho.despesa.organograma.descricao,
                organogramaNumero: utilitarios.formatarCampo(mascaraOrganograma, pagamentosEmpenho.pagamento.empenho.despesa.organograma.numero),
                acaoNome: pagamentosEmpenho.pagamento.empenho.despesa.acao.descricao,
                acaoNumero: pagamentosEmpenho.pagamento.empenho.despesa.acao.numero,
                anoExerc: Caracteres.subTexto((pagamentosEmpenho.pagamento.exercicio.ano + ""), 2, 2),
                naturezaElemento: utilitarios.formatarCampo(mascaraNarureza, pagamentosEmpenho.pagamento.empenho.despesa.natureza.numero),
                numeroConta: "$pagamentosEmpenho.baixa.contaBancariaEntidade.conta.numero-$pagamentosEmpenho.baixa.contaBancariaEntidade.conta.digito",
                numeroProcesso: "$pagamentosEmpenho.pagamento.empenho.processoAdministrativo.numeroProcesso/$pagamentosEmpenho.pagamento.empenho.processoAdministrativo.anoProcesso",
                numeroContrato: numeroContrato,
                numeroSF: numeroSF,
                modalidade: pagamentosEmpenho.pagamento.empenho.processoAdministrativo.modalidade,
                licitacao: "$pagamentosEmpenho.pagamento.empenho.processoAdministrativo.numeroContratacao/$pagamentosEmpenho.pagamento.empenho.processoAdministrativo.anoContratacao",
                nomeCredor: nomeCredor,
                cnpjCredor: cnpjCredor,
                //recursoEmpenho: utilitarios.formatarCampo(marcaraRecurso, pagamentosEmpenho.empenho.recursoVinculo.recurso.numero),
                //listaRecursos: listaRecursos,
                
                recursoId: rec, 
                recursoNumero: utilitarios.formatarCampo(marcaraRecurso, recursoNumero),
                valorBruto: valorBruto,
                valorRetido: valorRetido,
                valorPago: valorPago,
                especificacao: especificacao,
                
                totalBruto: totalBruto,
                totalPago: totalPago,
                totalRetido: totalRetido,
                listaDescricao: listaDescricaoEmpenhoLiquidacao,
                listaComprovantes: listaComprovantesPagamentos,
              ]
              
              //if (listaRecursos.size() == 0) { continue; }
              if (listDados.size() == 0) { continue; }
              
              if (credor) {
                if (idCredor in credor) {
                  listDataBase << listDados
                }
              } else {
                listDataBase << listDados
              }
            }
          }
          
        }
        
      }
      
    }
    
  }
  
  
  /*VALORES DE RETENÇÕES*/
  for (ent in entidade) {
    
    mapRetencoes = [: ]
    mapLiquidacoes = [: ]
    mapAnulacoes = [: ]
    listaIdsRetencoes = [];
    listaIdsAnulacoes = [];
    listaIdsLiquidacoes = [];
    listaIdsLiquidRetAnuladas = [];
    
    fonteRetencao = Dados.contabilidade.v1.retencoes.liquidacoes;
    
    criterioRetencao = "liquidacao.exercicio.ano = $exercicio and liquidacao.entidade.id in ($ent) and liquidacao.data >= $dataInicial and liquidacao.data <= $dataFinal";
    
    if (tipoDocumento == "EMPENHO_EXERCICIO") {
      criterioRetencao += " and liquidacao.restoPagar = false";
    } else if (tipoDocumento == "RESTOS_PAGAR") {
      criterioRetencao += " and liquidacao.restoPagar = true";
    }
    
    
    criterioRetencao += getCriterioEmpenho("liquidacao.")
    dadosRetencao = fonteRetencao.busca(campos: "id, liquidacao(id, empenho(processoAdministrativo(numeroContratacao, anoContratacao, contrato(numeroContratacao, anoContratacao)), contrato(numeroContratacao, anoContratacao))), retencaoVinculo(id)", criterio: criterioRetencao, ordenacao: "liquidacao.id asc")
    
    for (ret in dadosRetencao) {
      //imprimir ret
      if (p_contrato) {
        contrato = ret.liquidacao.empenho.contrato.numeroContratacao == 0 ? ret.liquidacao.empenho.processoAdministrativo.contrato.numeroContratacao + '/' + ret.liquidacao.empenho.processoAdministrativo.contrato.anoContratacao : ret.liquidacao.empenho.contrato.numeroContratacao + '/' + ret.liquidacao.empenho.contrato.anoContratacao
        if (contrato in (contratosFilter)) {
          listaIdsLiquidacoes << ret.liquidacao.id
        }
      } else {
        listaIdsLiquidacoes << ret.liquidacao.id
      }
    }
    
    for (i in listaIdsLiquidacoes.collate(200)) {
      
      /*VALORES DE RETENÇÕES ANULADAS*/
      fonteAnulacaoRetencao = Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes;
      
      criterioAnulacaoRetencao = "anulacao.exercicio.ano = $exercicio and anulacao.entidade.id in ($ent) and anulacao.liquidacao.id in (${i.join(',')})";
      
      if (anulacoes == "N") {
        criterioAnulacaoRetencao += " and anulacao.data >= $dataInicial and anulacao.data <= $dataFinal";
      }
      
      dadosAnulacaoRetencao = fonteAnulacaoRetencao.busca(campos: "retencaoVinculo(id), anulacao(id, liquidacao(id))", criterio: criterioAnulacaoRetencao, ordenacao: "anulacao.id asc")
      
      for (anulacaoRet in dadosAnulacaoRetencao) {
        
        listaIdsAnulacoes << anulacaoRet.anulacao.id
        listaIdsLiquidRetAnuladas << anulacaoRet.anulacao.liquidacao.id
        
        chave = [id: anulacaoRet.anulacao.id]
        
        if (!mapAnulacoes[chave]) {
          mapAnulacoes[chave] = [idRetencao: anulacaoRet.anulacao.liquidacao.id]
        } else {
          continue;
        }
        
      } //FIM ANULAÇÃO RETENÇÃO
    }
    
    listaIdsLiquidRetAnuladas = listaIdsLiquidRetAnuladas.size() > 0 ? listaIdsLiquidRetAnuladas.unique() : []
    
    listaIdsAnulacoes.each{
      listaIdsLiquidacoes << it
    }
    
    listaIdsLiquidacoes = listaIdsLiquidacoes.size() > 0 ? listaIdsLiquidacoes.unique() : []
    
    for (retencao in listaIdsLiquidacoes.collate(100)) {
      
      fonteExtratoRecursos = Dados.contabilidade.v1.extratoRecursos;
      
      filtroExtratoRecursos = "exercicio.ano = $exercicio and entidade.id in ($ent) and idRegistro in (${retencao.join(',')}) and tipoRegistroDetalhamento in ('LIQUIDACAO_RETENCAO','ANULACAO_LIQUIDACAO_RETENCAO') and enquadramento = 'DISPONIVEL'"
      
      if (anulacoes == "N") {
        filtroExtratoRecursos += " and data >= $dataInicial and data <= $dataFinal"
      }
      if (recurso || p_tipoRecurso != "TODOS" || p_categoriaRecurso != "TODOS" || p_conteudoNivel) {
        filtroExtratoRecursos += " and recurso.id in (${listaIdsRecursos.join(',')})"
      }
      
      dadosExtratoRecursos = fonteExtratoRecursos.busca(criterio: filtroExtratoRecursos, campos: "enquadramento, fator, recurso(numero,id), data, idRegistro, tipoRegistroDetalhamento, valor", ordenacao: "tipoRegistroDetalhamento desc")
      
      for (itemExtratoRecursos in dadosExtratoRecursos) {
        
        if (itemExtratoRecursos.tipoRegistroDetalhamento.key in ['LIQUIDACAO_RETENCAO'] && itemExtratoRecursos.fator == "POSITIVO") {
          
          chave = [id: itemExtratoRecursos.idRegistro]
          
          if (!mapLiquidacoes[chave]) {
            
            mapLiquidacoes[chave] = [recurso: [(itemExtratoRecursos.recurso.id) : [recursoNumero: itemExtratoRecursos.recurso.numero, valorRetido: itemExtratoRecursos.valor, valorPago: 0.0]]];
          } else {
            
            if (mapLiquidacoes[chave].recurso[itemExtratoRecursos.recurso.id]) {
              mapLiquidacoes[chave].recurso[itemExtratoRecursos.recurso.id] << [valorRetido: mapLiquidacoes[chave].recurso[itemExtratoRecursos.recurso.id].valorRetido + itemExtratoRecursos.valor];
            } else {
              mapLiquidacoes[chave].recurso << [(itemExtratoRecursos.recurso.id) : [recursoNumero: itemExtratoRecursos.recurso.numero, valorRetido: itemExtratoRecursos.valor, valorPago: 0.0]];
            }
          }
        } else if (itemExtratoRecursos.tipoRegistroDetalhamento.key in ['ANULACAO_LIQUIDACAO_RETENCAO'] && itemExtratoRecursos.fator == "NEGATIVO") {
          
          chaveAnulacao = [id: itemExtratoRecursos.idRegistro]
          idRetencao = mapAnulacoes[chaveAnulacao].idRetencao
          
          chave = [id: idRetencao]
          
          if (mapLiquidacoes[chave]) {
            if (mapLiquidacoes[chave].recurso[itemExtratoRecursos.recurso.id]){
              mapLiquidacoes[chave].recurso[itemExtratoRecursos.recurso.id] << [valorRetido: mapLiquidacoes[chave].recurso[itemExtratoRecursos.recurso.id].valorRetido - itemExtratoRecursos.valor]
            }else{
              mapLiquidacoes[chave].recurso[itemExtratoRecursos.recurso.id] = [
                recursoNumero: itemExtratoRecursos.recurso.numero,
                valorRetido: itemExtratoRecursos.valor]
            }
          } else {
            continue;
          }
        }
      }//Fim extratoRecursos
      
      /*VALORES DE RETENÇÕES LIQUIDACÃO*/
      camposRetencao = "id,liquidacao(entidade(id,nome), exercicio(ano), id, especificacao, data, restoPagar,numeroCadastro(numero),empenho(id,numeroCadastro(numero), recursoVinculo(recurso(id,numero,descricao)), credor(id,nome,credorJuridica(pessoaJuridica(cnpj))),diaria(credor(id,nome,credorJuridica(pessoaJuridica(cnpj)))), divida(credor(id,nome,credorJuridica(pessoaJuridica(cnpj)))), precatorio(credor(id,nome,credorJuridica(pessoaJuridica(cnpj)))),especificacao,identificador, processoAdministrativo(numeroProcesso, anoProcesso, modalidade, anoContratacao, numeroContratacao, contrato(numeroContratacao, anoContratacao, numeroSolicitacaoFornecimento, anoSolicitacaoFornecimento)), contrato(id, numeroContratacao, anoContratacao, numeroSolicitacaoFornecimento, anoSolicitacaoFornecimento), despesa(acao(id, numero, descricao), natureza(numero),organograma(numero, descricao)), natureza(numero),exercicio(ano))), retencaoVinculo(valor), retencaoVinculo.id"
      
      criterioRetencao = "liquidacao.exercicio.ano = $exercicio and liquidacao.entidade.id in ($ent) and liquidacao.id in (${retencao.join(',')})";
      
      if (tipoDocumento == "EMPENHO_EXERCICIO") {
        criterioRetencao += " and liquidacao.restoPagar = false";
      } else if (tipoDocumento == "RESTOS_PAGAR") {
        criterioRetencao += " and liquidacao.restoPagar = true";
      }
      
      criterioRetencao += getCriterioEmpenho("liquidacao.")      
      
      if(listaIdsLiquidRetAnuladas != []){
        criterioRetencao += " and liquidacao.id not in (${listaIdsLiquidRetAnuladas.join(', ')})"
      }
      
      dadosRetencao = fonteRetencao.busca(campos: camposRetencao, criterio: criterioRetencao, ordenacao: "liquidacao.id asc")
      
      numeroContrato = "";
      numeroSF = "";
      
      for (ret in dadosRetencao) {
        //imprimir ret
        if (p_contrato) {
          contrato = ret.liquidacao.empenho.contrato.numeroContratacao == 0 ? ret.liquidacao.empenho.processoAdministrativo.contrato.numeroContratacao + '/' + ret.liquidacao.empenho.processoAdministrativo.contrato.anoContratacao : ret.liquidacao.empenho.contrato.numeroContratacao + '/' + ret.liquidacao.empenho.contrato.anoContratacao
          if (!(contrato in (contratosFilter))) {
            continue
          }
        }
        
        chave = [id: ret.liquidacao.id]
        listaRecursos = [];
        
        totalBruto = 0.0;
        totalPago = 0.0;
        totalRetido = 0.0;
        
        listaDescricaoEmpenhoLiquidacao = [];
        especificacao = "";
        
        if (p_especificacao in ["E", "L"]) {
          if (p_especificacao == "E") {
            especificacao = ret.liquidacao.empenho.especificacao;
            listaDescricaoEmpenhoLiquidacao << [descricaoEspecificacao: especificacao]
          } else {
            especificacao = ret.liquidacao.especificacao;
            listaDescricaoEmpenhoLiquidacao << [descricaoEspecificacao: especificacao]
          }
        }
        
        if (mapLiquidacoes[chave]) {
          for (rec in mapLiquidacoes[chave].recurso.keySet()) {
            
            valorRetido = mapLiquidacoes[chave].recurso[rec].valorRetido ?: 0.0;
            valorPago = mapLiquidacoes[chave].recurso[rec].valorPago ?: 0.0;
            recursoNumero = mapLiquidacoes[chave].recurso[rec].recursoNumero ?: "";
            
            if (valorRetido == 0) { continue; }
            
            totalBruto += valorRetido
            totalPago += valorPago
            totalRetido += valorRetido
            
            //listaRecursos << [recursoId: rec, recursoNumero: utilitarios.formatarCampo(marcaraRecurso, recursoNumero), valorBruto: valorRetido, valorRetido: valorRetido, valorPago: valorPago, especificacao: especificacao]
            
            //if (listaRecursos.size() == 0) { continue; }
            
            numeroPagamento = ret.liquidacao.numeroCadastro.numero;
            if (numeroPagamento == 0) { continue }
            
            if (ret.liquidacao.empenho.processoAdministrativo.contrato.numeroContratacao || ret.liquidacao.empenho.processoAdministrativo.contrato.numeroSolicitacaoFornecimento) {
              numeroContrato = "$ret.liquidacao.empenho.processoAdministrativo.contrato.numeroContratacao/$ret.liquidacao.empenho.processoAdministrativo.contrato.anoContratacao";
              numeroSF = "$ret.liquidacao.empenho.processoAdministrativo.contrato.numeroSolicitacaoFornecimento/$ret.liquidacao.empenho.processoAdministrativo.contrato.anoSolicitacaoFornecimento";
            } else {
              numeroContrato = "$ret.liquidacao.empenho.contrato.numeroContratacao/$ret.liquidacao.empenho.contrato.anoContratacao";
              numeroSF = "$ret.liquidacao.empenho.contrato.numeroSolicitacaoFornecimento/$ret.liquidacao.empenho.contrato.anoSolicitacaoFornecimento";
            }
            
            //IDENTIFICA OS COMPROVANTES DA LIQUIDACAO
            listaComprovantesLiquidacao = [];
            
            chaveComprovanteLiquidacao = [liquidacaoId: ret.liquidacao.id];
            
            if (mapComprovanteLiquidacao[chaveComprovanteLiquidacao]) {
              listaComprovantesLiquidacao = mapComprovanteLiquidacao[chaveComprovanteLiquidacao].listaComprovantesLiquidacao;
            }
            
            switch (ret.liquidacao.empenho.identificador) {
              case "DIARIA":
              idCredor = ret.liquidacao.empenho.diaria.credor.id;
              nomeCredor = ret.liquidacao.empenho.diaria.credor.nome;
              cnpjCredor = formataCPFCNPJ(ret.liquidacao.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj);
              break;
              case "PRECATORIO":
              idCredor = ret.liquidacao.empenho.precatorio.credor.id;
              nomeCredor = ret.liquidacao.empenho.precatorio.credor.nome;
              cnpjCredor = formataCPFCNPJ(ret.liquidacao.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj);
              break;
              case "DIVIDA":
              idCredor = ret.liquidacao.empenho.divida.credor.id;
              nomeCredor = ret.liquidacao.empenho.divida.credor.nome;
              cnpjCredor = formataCPFCNPJ(ret.liquidacao.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj);
              break;
              default:
                idCredor = ret.liquidacao.empenho.credor.id;
              nomeCredor = ret.liquidacao.empenho.credor.nome;
              cnpjCredor = formataCPFCNPJ(ret.liquidacao.empenho.credor.credorJuridica.pessoaJuridica.cnpj);
              break;
            }
            
            if (!conta) { //@CON-27933 - Adicionada condição não apresentar dados das retenções quando utilizado filtro por Conta Bancária.
              
              if (p_retencoesEFDReinf == "SIM") { 
                listaComprovantesLiquidacaoAux = []
              } else {
                listaComprovantesLiquidacaoAux = listaComprovantesLiquidacao
              }
              
              //listaRecursos.each{
              
              listDados = [
                principalId: ret.liquidacao.id,
                entidadeId: ret.liquidacao.entidade.id,
                entidadeNome: ret.liquidacao.entidade.nome,
                dataMov: ret.liquidacao.data,
                tipoDoc: (ret.liquidacao.restoPagar == true ? "RESTO" : "EMP."),
                numeroDoc: null,
                numeroPagamento: numeroPagamento,
                empenhoId: ret.liquidacao.empenho.id,
                numeroEmpenho: ret.liquidacao.empenho.numeroCadastro.numero,
                organogramaNome: ret.liquidacao.empenho.despesa.organograma.descricao,
                organogramaNumero: utilitarios.formatarCampo(mascaraOrganograma, ret.liquidacao.empenho.despesa.organograma.numero),
                acaoNome: ret.liquidacao.empenho.despesa.acao.descricao,
                acaoNumero: ret.liquidacao.empenho.despesa.acao.numero,
                anoExerc: Caracteres.subTexto((ret.liquidacao.empenho.exercicio.ano + ""), 2, 2),
                naturezaElemento: utilitarios.formatarCampo(mascaraNarureza, ret.liquidacao.empenho.natureza.numero),
                numeroConta: 0,
                numeroProcesso: "$ret.liquidacao.empenho.processoAdministrativo.numeroProcesso/$ret.liquidacao.empenho.processoAdministrativo.anoProcesso",
                numeroContrato: numeroContrato,
                numeroSF: numeroSF,
                modalidade: ret.liquidacao.empenho.processoAdministrativo.modalidade,
                licitacao: "$ret.liquidacao.empenho.processoAdministrativo.numeroContratacao/$ret.liquidacao.empenho.processoAdministrativo.anoContratacao",
                nomeCredor: nomeCredor,
                cnpjCredor: cnpjCredor,
                //recursoEmpenho: utilitarios.formatarCampo(marcaraRecurso, ret.liquidacao.empenho.recursoVinculo.recurso.numero),
                //listaRecursos: listaRecursos,
                
                recursoId: rec, 
                recursoNumero: utilitarios.formatarCampo(marcaraRecurso, recursoNumero), 
                valorBruto: valorRetido, 
                valorRetido: valorRetido, 
                valorPago: valorPago, 
                especificacao: especificacao,
                
                totalBruto: totalBruto,
                totalRetido: totalRetido,
                totalPago: totalPago,
                listaDescricao: listaDescricaoEmpenhoLiquidacao,
                listaComprovantes: listaComprovantesLiquidacaoAux,
              ]
              
              //if (listaRecursos.size() == 0) { continue; }
              if (listDados.size() == 0) { continue; }
              
              if (credor) {
                if (idCredor in credor) {
                  listDataBase << listDados
                }
              } else {
                listDataBase << listDados
              }            
            }
          }   
        } //fim verificação valor
      } //FIM RETENÇÃO LIQUIDAÇÃO 
    }//Fim collate
  }//Fim for entidade 
  
} //fim documentos de empenho

/*BUSCA DADOS DOS PAGAMENTOS DAS DESPESA EXTRA*/

mapComprovanteDex = [: ];
listaComprovantesDex = [];
idDespesaExtra = [];

if (tipoDocumento in ["TODOS", "DESPESAS_EXTRAS"] && numerosEmpenhos.isEmpty() && !natureza) {
  for (ent in entidade) {
    criterioDE = "entidade.id in ($ent) and baixa.data >= $dataInicial and baixa.data <= $dataFinal and estadoCadastro.prontoOuEmConversao = true"
    
    if (conta) {
      criterioDE += " and baixa.contaBancariaEntidade.id in ($conta)";
    }
    if (credor) {
      criterioDE += " and credor.id in (${credor.join(',')})";
    }
    
    fonteDE = Dados.contabilidade.v1.despesasExtras.busca(campos: "id", criterio: criterioDE)
    
    idDespesaExtra = fonteDE.collect{ it -> it.id };
      if (idDespesaExtra.size() == 0) idDespesaExtra << 0; // criando esse critério fake para não trazer nada de movimentação e o relatório cair fora dessa logica...
    
    if (recurso || p_tipoRecurso != "TODOS" || p_categoriaRecurso != "TODOS" || p_conteudoNivel) {
      
      criterioRecDE = "despesaExtra.baixa.data >= $dataInicial and despesaExtra.baixa.data <= $dataFinal and despesaExtra.entidade.id in ($ent) and recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})";    
      
      def idDespesaExtraRecurso = [];
      for (pag in idDespesaExtra.collate(300)) {
        newCriterio = criterioRecDE.concat(" and despesaExtra.id in (${pag.join(',')})");
        for (de in Dados.contabilidade.v1.recursos.despesasExtras.busca(campos: "despesaExtra.id", criterio: newCriterio, ordenacao: "despesaExtra.id asc")) {
          idDespesaExtraRecurso << de.despesaExtra.id;
        }
      }
      
      if (idDespesaExtraRecurso.size() > 0) {
        idDespesaExtra = idDespesaExtraRecurso.unique();
      } else {
        idDespesaExtra = [];
        idDespesaExtra << 0
      }
    }
    // @CON-27634 - Inclusão de filtro pelo organograma na Despesa extra (organograma de origem da classificação)
    if (organograma) {
      
      def criterioOrigem = "";
      def idDespesaExtraOrigem = [];
      criterioOrigem = Caracteres.substituir(criterioOrigem, ")", "");
      
      for (pag in idDespesaExtra.collate(300)) {
        newCriterio = criterioOrigem.concat("classificacaoDespesaExtra.despesaExtra.id in (${pag.join(", ")})")
        fonteOrgan = Dados.contabilidade.v1.origensClassificacoesDespesasExtras.busca(
          campos: "classificacaoDespesaExtra.despesaExtra.id,liquidacaoOrigem.empenho.despesa.organograma.numero,pagamentoOrigem.empenho.despesa.organograma.numero",
          criterio: newCriterio
        )
        for (origem in fonteOrgan) {
          if (estagioEfetivacaoRetencao == "L") {
            if ("$origem.liquidacaoOrigem.empenho.despesa.organograma.numero" in arrayFilterOrgan) {
              idDespesaExtraOrigem << origem.classificacaoDespesaExtra.despesaExtra.id;
            }
          } else {
            if ("$origem.pagamentoOrigem.empenho.despesa.organograma.numero" in arrayFilterOrgan) {
              idDespesaExtraOrigem << origem.classificacaoDespesaExtra.despesaExtra.id;
            }
          }
        }
      }
      
      if (idDespesaExtraOrigem.size() > 0) {
        idDespesaExtra = idDespesaExtraOrigem.unique()
      } else {
        idDespesaExtra = []
        idDespesaExtra << 0
      }
    }
    // @CON-38822 - Inclusão de filtro pela ação na Despesa extra (ação de origem da classificação)
    if (acao) {
      //arrayFilterAcao = acao.dividir(~/,/)
      arrayFilterAcao = acao.collect { valor -> valor.toString().replaceAll("\\.", "") }
      
      def idDespesaExtraAcao = [];
      for (pag in idDespesaExtra.collate(300)) {
        fonteOrgan = Dados.contabilidade.v1.origensClassificacoesDespesasExtras.busca(
          campos: "classificacaoDespesaExtra.despesaExtra.id,liquidacaoOrigem.empenho.despesa.acao(id),pagamentoOrigem.empenho.despesa.acao(id)",
          criterio: "classificacaoDespesaExtra.despesaExtra.id in (${pag.join(',')})"
        )
        for (origem in fonteOrgan) {
          if (estagioEfetivacaoRetencao == "L") {
            idAcao = origem.liquidacaoOrigem.empenho.despesa.acao.numero;
            for (i in arrayFilterAcao) {
              if (i == String.valueOf(idAcao)) idDespesaExtraAcao << origem.classificacaoDespesaExtra.despesaExtra.id;
            }
          } else {
            idAcao = origem.pagamentoOrigem.empenho.despesa.acao.numero
            for (i in arrayFilterAcao) {
              if (i == String.valueOf(idAcao)) idDespesaExtraAcao << origem.pagamentoOrigem.empenho.despesa.acao.id;
            }
          }
        }
      }
      
      if (idDespesaExtraAcao.size() > 0) {
        idDespesaExtra = idDespesaExtraAcao.unique()
      } else {
        idDespesaExtra = []
        idDespesaExtra << 0
      }
    }
    
    // @Adicionado para paranavai, visita dirlei..
    if (p_funcao || p_subfuncao || p_contrato) {
      
      def arrayFuncao = p_funcao;
      def arraySubfuncao = p_subfuncao;
      def isFuncao = (p_funcao == null) ? false : true;
      def isSubfuncao = (p_subfuncao == null) ? false : true;
      def idDespesaExtraFunSubFunc = [];
      for (pag in idDespesaExtra.collate(300)) {
        
        fonteOrgan = Dados.contabilidade.v1.origensClassificacoesDespesasExtras.busca(
          campos: "classificacaoDespesaExtra(despesaExtra(id)), liquidacaoOrigem(empenho(contrato(numeroContratacao, anoContratacao), processoAdministrativo(contrato(numeroContratacao, anoContratacao)), despesa(funcao(id), subfuncao(id)))), pagamentoOrigem(empenho(contrato(numeroContratacao, anoContratacao), processoAdministrativo(contrato(numeroContratacao, anoContratacao)), despesa(funcao(id),subfuncao(id))))",
          criterio: "classificacaoDespesaExtra.despesaExtra.id in (${pag.join(',')})"
        )
        
        for (origem in fonteOrgan) {
          
          if (p_contrato) {
            listContratoDex = []
            if (estagioEfetivacaoRetencao == "L") { 
              contrato = origem.liquidacaoOrigem.empenho.contrato.numeroContratacao == 0 ? origem.liquidacaoOrigem.empenho.processoAdministrativo.contrato.numeroContratacao + '/' + origem.liquidacaoOrigem.empenho.processoAdministrativo.contrato.anoContratacao : origem.liquidacaoOrigem.empenho.contrato.numeroContratacao + '/' + origem.liquidacaoOrigem.empenho.contrato.anoContratacao
            } else {
              contrato = origem.pagamentoOrigem.empenho.contrato.numeroContratacao == 0 ? origem.pagamentoOrigem.empenho.processoAdministrativo.contrato.numeroContratacao + '/' + origem.pagamentoOrigem.empenho.processoAdministrativo.contrato.anoContratacao : origem.pagamentoOrigem.empenho.contrato.numeroContratacao + '/' + origem.pagamentoOrigem.empenho.contrato.anoContratacao
            }
            
            if (!(contrato in (contratosFilter))) {
              continue
            } else {
              idDespesaExtraFunSubFunc << origem.classificacaoDespesaExtra.despesaExtra.id
            }
          }
          
          if (estagioEfetivacaoRetencao == "L") {
            idFuncao = origem.liquidacaoOrigem.empenho.despesa.funcao.id;
            idSubfuncao = origem.liquidacaoOrigem.empenho.despesa.subfuncao.id;
            if (isFuncao) {
              for (i in arrayFuncao) {
                if (i == String.valueOf(idFuncao)) idDespesaExtraFunSubFunc << origem.classificacaoDespesaExtra.despesaExtra.id;
              }
            }
            if (isSubfuncao) {
              for (i in arraySubfuncao) {
                if (i == String.valueOf(idSubfuncao)) idDespesaExtraFunSubFunc << origem.classificacaoDespesaExtra.despesaExtra.id;
              }
            }
          } else {
            idFuncao = origem.pagamentoOrigem.empenho.despesa.funcao.id;
            idSubfuncao = origem.pagamentoOrigem.empenho.despesa.subfuncao.id;
            if (isFuncao && isSubfuncao) { // os dois são filtros;
              isTrue = false; // variavel coringa que trabalha com as duas possibilidades de filtro
              for (i in arrayFuncao) {
                if (i == String.valueOf(idFuncao)) {
                  isTrue = true;
                  break;
                }
              }
              if (isTrue) {
                for (i in arraySubfuncao) {
                  if (i == String.valueOf(idSubfuncao)) {
                    isTrue = true;
                    break;
                  } else {
                    isTrue = false;
                  }
                }
              }
              if (isTrue) {
                idDespesaExtraFunSubFunc << origem.classificacaoDespesaExtra.despesaExtra.id;
              }
            } else if (isFuncao) { //funcao 
              for (i in arrayFuncao) {
                if (i == String.valueOf(idFuncao)) idDespesaExtraFunSubFunc << origem.classificacaoDespesaExtra.despesaExtra.id;
              }
            } else { // subfuncao
              for (i in arraySubfuncao) {
                if (i == String.valueOf(idSubfuncao)) idDespesaExtraFunSubFunc << origem.classificacaoDespesaExtra.despesaExtra.id;
              }
            }
          }
        }
      }
      
      if (idDespesaExtraFunSubFunc.size() > 0) {
        idDespesaExtra = idDespesaExtraFunSubFunc.unique();
      } else {
        idDespesaExtra = [];
        idDespesaExtra << 0
      }
      
    }
    
    mapAnulacoes = [: ]
    mapDespesasExtras = [: ]
    
    if (idDespesaExtra.size() > 0) {
      
      for (i in idDespesaExtra.collate(300)) {
        
        //IDENTIFICA OS COMPROVANTES DA DESPESA EXTRA  
        if (comprovantes == "S" && p_retencoesEFDReinf == "NAO") {
          
          fonteComprovantesDex = Dados.contabilidade.v1.comprovantes.despesasExtras;
          
          camposComprovantesDex = "despesaExtra.id, comprovanteVinculo.valor, comprovanteVinculo.comprovante.credor.nome, comprovanteVinculo.comprovante.tipo.descricao, comprovanteVinculo.comprovante.numero, comprovanteVinculo.comprovante.data";
          
          criterioComprovantesDex = "despesaExtra.id in (${i.join(',')}) and comprovanteVinculo.entidade.id in ($ent) and despesaExtra.baixa.data >= $dataInicial and despesaExtra.baixa.data <= $dataFinal";
          
          if (conta) {
            criterioComprovantesDex += " and despesaExtra.baixa.contaBancariaEntidade.id in ($conta)";
          }
          if (credor) {
            criterioComprovantesDex += " and despesaExtra.credor.id in (${credor.join(',')})";
          }
          
          dadosComprovantesDex = fonteComprovantesDex.busca(campos: camposComprovantesDex, criterio: criterioComprovantesDex, ordenacao: "comprovanteVinculo.comprovante.data asc")
          
          for (comprovantesDex in dadosComprovantesDex) {
            
            listaComprovantesDex = [];
            
            chaveComprovanteDex = [despesaExtraId: comprovantesDex.despesaExtra.id];
            
            listCompAux = [
              tipoComprovante: comprovantesDex.comprovanteVinculo.comprovante.tipo.descricao,
              numeroComprovante: comprovantesDex.comprovanteVinculo.comprovante.numero,
              dataComprovante: comprovantesDex.comprovanteVinculo.comprovante.data.format("dd/MM/yyyy"),
              nomeCredorComprovante: comprovantesDex.comprovanteVinculo.comprovante.credor.nome,
              valorLiquidoComprovante: Numeros.arredonda(comprovantesDex.comprovanteVinculo.valor, 2),
              comprovantes: comprovantes,
              retencoesPrevidenciarias: null,
              retencoesFontes: null,
            ]
            
            // MAP DOS COMPROVANTES DA DESPESA EXTRA
            if (mapComprovanteDex[chaveComprovanteDex]) {
              if (mapComprovanteDex[chaveComprovanteDex].listaComprovantesDex) {
                listaComprovantesDex = mapComprovanteDex[chaveComprovanteDex].listaComprovantesDex
                listaComprovantesDex << listCompAux
                mapComprovanteDex[chaveComprovanteDex] << [listaComprovantesDex: listaComprovantesDex]
              }
            } else {
              listaComprovantesDex << listCompAux
              mapComprovanteDex[chaveComprovanteDex] = [listaComprovantesDex: listaComprovantesDex]
            }
          }
        }
        
        listaAnulacoesDE = [];
        
        //DADOS DA ANULAÇÃO DA DESPESA EXTRA
        fonteAnulacao = Dados.contabilidade.v1.anulacoes.despesasExtras;
        
        criterioAnulacao = "id > 0 and despesaExtra.id in (${i.join(',')}) and despesaExtra.entidade.id in ($ent)";
        
        if (anulacoes == "N") {
          criterioAnulacao += " and anulacao.data >= $dataInicial and anulacao.data <= $dataFinal";
        }
        
        dadosAnulacaoDE = fonteAnulacao.busca(campos: "id,anulacao(id),despesaExtra.id", criterio: criterioAnulacao)
        
        for (anulac in dadosAnulacaoDE) {
          
          listaAnulacoesDE << anulac.anulacao.id;
          
          chave = [id : anulac.anulacao.id]
          
          if (!mapAnulacoes[chave]) {
            mapAnulacoes[chave] = [idDespesaExtra: anulac.despesaExtra.id]
          } else {
            continue;
          }
        } //FIM ANULAÇÃO
        
        listaAnulacoesDE.each{
          i << it
        }
        
        fonteExtratoRecursos = Dados.contabilidade.v1.extratoRecursos;
        
        filtroExtratoRecursos = "exercicio.ano = $exercicio and entidade.id in ($ent) and idRegistro in (${i.join(',')}) and enquadramento = 'DISPONIVEL' and tipoRegistroDetalhamento in ('DESPESA_EXTRA_BAIXA','DESPESA_EXTRA_RETENCAO','ANULACAO_DESPESA_EXTRA_BAIXA','ANULACAO_DESPESA_EXTRA_RETENCAO')"
        
        if (anulacoes == "N") {
          filtroExtratoRecursos += " and data >= $dataInicial and data <= $dataFinal"
        }
        
        dadosExtratoRecursos = fonteExtratoRecursos.busca(criterio: filtroExtratoRecursos, campos: "fator, recurso(numero,id), data, idRegistro, tipoRegistroDetalhamento, valor", ordenacao: "tipoRegistroDetalhamento desc")
        
        for (itemExtratoRecursos in dadosExtratoRecursos) {
          
          if ((itemExtratoRecursos.tipoRegistroDetalhamento.key in ['DESPESA_EXTRA_RETENCAO'] && itemExtratoRecursos.fator == "NEGATIVO") ||
              (itemExtratoRecursos.tipoRegistroDetalhamento.key in ['ANULACAO_DESPESA_EXTRA_RETENCAO'] && itemExtratoRecursos.fator == "POSITIVO")) { continue; }
          
          if (itemExtratoRecursos.tipoRegistroDetalhamento.key in ['DESPESA_EXTRA_BAIXA', 'DESPESA_EXTRA_RETENCAO']) {
            
            chave = [id: itemExtratoRecursos.idRegistro]
            
            valorRetido = itemExtratoRecursos.tipoRegistroDetalhamento.key in ['DESPESA_EXTRA_RETENCAO'] ? itemExtratoRecursos.valor : 0.0;
            valorPago = itemExtratoRecursos.tipoRegistroDetalhamento.key in ['DESPESA_EXTRA_BAIXA'] ? itemExtratoRecursos.valor : 0.0;
            
            if (!mapDespesasExtras[chave]) {
              mapDespesasExtras[chave] = [recurso: [(itemExtratoRecursos.recurso.id) : [recursoNumero: itemExtratoRecursos.recurso.numero, valorRetido: valorRetido, valorPago: valorPago]]];
            } else {
              //mapDespesasExtras[chave].recurso << [ (itemExtratoRecursos.recurso.id) : [ recursoNumero: itemExtratoRecursos.recurso.numero, valorRetido: valorRetido, valorPago: valorPago ]];
              if (mapDespesasExtras[chave].recurso[itemExtratoRecursos.recurso.id]) {
                mapDespesasExtras[chave].recurso << [(itemExtratoRecursos.recurso.id) : [recursoNumero: itemExtratoRecursos.recurso.numero, valorRetido: mapDespesasExtras[chave].recurso[itemExtratoRecursos.recurso.id].valorRetido + valorRetido, valorPago: mapDespesasExtras[chave].recurso[itemExtratoRecursos.recurso.id].valorPago + valorPago]];
              } else {
                mapDespesasExtras[chave].recurso << [(itemExtratoRecursos.recurso.id) : [recursoNumero: itemExtratoRecursos.recurso.numero, valorRetido: valorRetido, valorPago: valorPago]];
              }
            }
            
          } else { //Anulações
            
            chaveAnulacao = [id: itemExtratoRecursos.idRegistro]
            idDespesaExtra = mapAnulacoes[chaveAnulacao].idDespesaExtra
            
            valorRetido = itemExtratoRecursos.tipoRegistroDetalhamento.key in ['ANULACAO_DESPESA_EXTRA_RETENCAO'] ? itemExtratoRecursos.valor : 0.0;
            valorPago = itemExtratoRecursos.tipoRegistroDetalhamento.key in ['ANULACAO_DESPESA_EXTRA_BAIXA'] ? itemExtratoRecursos.valor : 0.0;
            
            chave = [id: idDespesaExtra]
            
            if (mapDespesasExtras[chave]) {
              mapDespesasExtras[chave].recurso[itemExtratoRecursos.recurso.id] << [
                valorRetido: mapDespesasExtras[chave].recurso[itemExtratoRecursos.recurso.id].valorRetido - valorRetido,
                valorPago: mapDespesasExtras[chave].recurso[itemExtratoRecursos.recurso.id].valorPago - valorPago]
            } else {
              continue;
            }
          }
        }//Fim extratoRecursos
        
        //DADOS DA DESPESA EXTRA
        fonteDespesaExtra = Dados.contabilidade.v1.despesasExtras;
        camposDespesaExtra = "id,entidade(id,nome,uf),exercicio.ano, data, credor(nome,id,credorJuridica(pessoaJuridica(cnpj))), baixa.data, numeroCadastro.numero, paga, baixa(numeroDocumento,data), dataVencimento, valor, especificacao, tipo, baixa.contaBancariaEntidade.conta(id,numero,digito),especificacao"
        criteriosDespesaExtra = "entidade.id in ($ent) and baixa.data >= $dataInicial and baixa.data <= $dataFinal and id in (${i.join(',')}) and estadoCadastro.prontoOuEmConversao = true";
        
        if (conta) {
          criteriosDespesaExtra += " and baixa.contaBancariaEntidade.id in ($conta)";
        }
        if (credor) {
          criteriosDespesaExtra += " and credor.id in (${credor.join(',')})";
        }
        
        dadosDespesaExtra = fonteDespesaExtra.busca(campos: camposDespesaExtra, criterio: criteriosDespesaExtra, ordenacao: "id asc")
        
        for (despesaExtra in dadosDespesaExtra) {
          
          listaDescricaoDE = [];
          if (p_especificacao != "N") {
            listaDescricaoDE << [descricaoEspecificacao: despesaExtra.especificacao]
          }
          
          //IDENTIFICA OS COMPROVANTES DA DESPESA EXTRA
          listaComprovantesDex = [];
          
          chaveComprovanteDex = [despesaExtraId: despesaExtra.id];
          
          if (mapComprovanteDex[chaveComprovanteDex]) {
            listaComprovantesDex = mapComprovanteDex[chaveComprovanteDex].listaComprovantesDex;
          }
          
          //Recursos
          chave = [id: despesaExtra.id]
          listaRecursos = [];
          
          totalBruto = 0.0;
          totalPago = 0.0;
          totalRetido = 0.0;
          
          if (mapDespesasExtras[chave]) {
            for (rec in mapDespesasExtras[chave].recurso.keySet()) {
              
              valorBruto = mapDespesasExtras[chave].recurso[rec].valorRetido + mapDespesasExtras[chave].recurso[rec].valorPago ?: 0.0;
              valorRetido = mapDespesasExtras[chave].recurso[rec].valorRetido ?: 0.0;
              valorPago = mapDespesasExtras[chave].recurso[rec].valorPago ?: 0.0;
              recursoNumero = mapDespesasExtras[chave].recurso[rec].recursoNumero ?: "";
              recursoEmpenho = utilitarios.formatarCampo(marcaraRecurso, mapDespesasExtras[chave].recurso[rec].recursoNumero ?: "");
              
              if (valorBruto == 0) { continue; }
              
              totalBruto += valorBruto
              totalPago += valorPago
              totalRetido += valorRetido
              
              //listaRecursos << [recursoId: rec, recursoNumero: utilitarios.formatarCampo(marcaraRecurso, recursoNumero), valorBruto: valorBruto, valorRetido: valorRetido, valorPago: valorPago, especificacao: despesaExtra?.especificacao?:""]
              
              listDataBase << [
                principalId: despesaExtra.id,
                entidadeId: despesaExtra.entidade.id,
                entidadeNome: despesaExtra.entidade.nome,
                dataMov: despesaExtra.baixa.data,
                tipoDoc: "D.EX.",
                numeroDoc: despesaExtra.baixa?.numeroDocumento ?: null,
                numeroPagamento: "",
                empenhoId: 0,
                numeroEmpenho: despesaExtra.numeroCadastro.numero,
                organogramaNome: "",
                organogramaNumero: "",
                acaoNome: "",
                acaoNumero: "",
                anoExerc: Caracteres.subTexto((despesaExtra.exercicio.ano + ""), 2, 2),
                naturezaElemento: "",
                numeroConta: "$despesaExtra.baixa.contaBancariaEntidade.conta.numero-$despesaExtra.baixa.contaBancariaEntidade.conta.digito",
                numeroProcesso: "",
                numeroSF: "",
                numeroContrato: "",
                modalidade: "",
                licitacao: "",
                nomeCredor: despesaExtra.credor.nome,
                cnpjCredor: formataCPFCNPJ(despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj),
                //recursoEmpenho: recursoEmpenho,
                //listaRecursos: listaRecursos,
                
                recursoId: rec, 
                recursoNumero: utilitarios.formatarCampo(marcaraRecurso, recursoNumero), 
                valorBruto: valorBruto, 
                valorRetido: valorRetido, 
                valorPago: valorPago, 
                especificacao: despesaExtra?.especificacao?:"",
                
                totalBruto: totalBruto,
                totalPago: totalPago,
                totalRetido: totalRetido,
                listaDescricao: listaDescricaoDE,
                listaComprovantes: listaComprovantesDex,
              ]
              
              
            }
          }
          
          //if (listaRecursos.size() == 0) { continue; }
          if (listDataBase.size() == 0) { continue; }
          
        } // FIM PERCORRER DESPESA EXTRA
      } //FIM COLLATE
    }//FIM DO IF
  }//fim ent
}

if ((tipoDocumento == "DEVOLUCAO_RECEITA" || tipoDocumento == "TODOS") && p_demonstrar_dr == "S" && numerosEmpenhos.isEmpty()) {
  
  listaRecursos = [];
  
  totalBruto = 0.0;
  totalPago = 0.0;
  totalRetido = 0.0;
  
  for (ent in entidade) {
    
    criterioDR = "entidade.id in ($ent) and baixa.data >= $dataInicial and baixa.data <= $dataFinal"
    
    if (conta) {
      criterioDR += " and baixa.contaBancariaEntidade.id in ($conta)";
    }
    if (credor) {
      criterioDR += " and credor.id in (${credor.join(',')})";
    }
    
    Dados.contabilidade.v1.devolucoesReceitas.busca(campos: "id, credor(nome), exercicio(ano), entidade(id, nome), data, numeroCadastro(numero), baixa(numeroDocumento, contaBancariaEntidade(conta(numero, digito))), credor(nome,credorJuridica(pessoaJuridica(cnpj))), valor", criterio: criterioDR).each{
      itemDevolucoesReceitas ->
      
      listaRecursos =[];
      totalBruto = 0.0;
      totalPago = 0.0;
      totalRetido = 0.0;
      
      filtroExtratoRecursos = "idRegistro in (${itemDevolucoesReceitas.id}) and tipoRegistroDetalhamento in ('DEVOLUCAO_RECEITA_RECEITA')"
      
      if (recurso || p_tipoRecurso != "TODOS" || p_categoriaRecurso != "TODOS" || p_conteudoNivel) {
        filtroExtratoRecursos += " and recurso.id in (${listaIdsRecursos.join(',')})"
      }
      
      Dados.contabilidade.v1.extratoRecursos.busca(criterio: filtroExtratoRecursos, campos: "enquadramento, fator, recurso(numero,id), data, idRegistro, tipoRegistroDetalhamento, valor, naturezaReceita.numero", ordenacao: "tipoRegistroDetalhamento desc").each {
        itemExtratoRecursos ->
        
        chave =[id: itemExtratoRecursos.idRegistro]
        listAux = [recursoId: itemExtratoRecursos.recurso.id, recursoNumero: itemExtratoRecursos.recurso.numero, valorRetido: 0.0, valorPago: itemExtratoRecursos.valor, naturezaNumero: itemExtratoRecursos.naturezaReceita.numero]
        
        if (!mapExtratoRec[chave]) {
          recursoEmpenho = utilitarios.formatarCampo(marcaraRecurso, itemExtratoRecursos.recurso.numero);
          
          //listAux = [recursoId: itemExtratoRecursos.recurso.id, recursoNumero: itemExtratoRecursos.recurso.numero, valorRetido: 0.0, valorPago: itemExtratoRecursos.valor]
          
          mapExtratoRec[chave] = [listAux];
          
        } else {
          mapExtratoRec[chave] << listAux
        }
      }//Fim extratoRecursos
      
      chave = [id: itemDevolucoesReceitas.id]
      
      mapExtratoRec[chave].each{
        map ->
        
        valorBruto = map.valorRetido + map.valorPago ?: 0.0;
        valorRetido = map.valorRetido ?: 0.0;
        valorPago = map.valorPago ?: 0.0;
        recursoNumero = map.recursoNumero ?: "";
        naturezaNumero = map.naturezaNumero ?: "";
        
        totalBruto += valorBruto
        totalPago += valorPago
        totalRetido += valorRetido
        
        //listaRecursos << [recursoId: map.recursoId, recursoNumero: utilitarios.formatarCampo(marcaraRecurso, recursoNumero), valorBruto: valorBruto, valorRetido: valorRetido, valorPago: valorPago, especificacao: ""]
        
        listDataBase << [
          principalId: itemDevolucoesReceitas.id + "-" + naturezaNumero,
          entidadeId: itemDevolucoesReceitas.entidade.id,
          entidadeNome: itemDevolucoesReceitas.entidade.nome,
          dataMov: itemDevolucoesReceitas.data,
          tipoDoc: "D.R.",
          numeroDoc: itemDevolucoesReceitas.baixa?.numeroDocumento ?: null,
          numeroPagamento: itemDevolucoesReceitas.numeroCadastro.numero,
          empenhoId: 0,
          numeroEmpenho: "",
          organogramaNome: "",
          organogramaNumero: "",
          acaoNome: "",
          acaoNumero: "",
          anoExerc: itemDevolucoesReceitas.exercicio.ano,
          naturezaElemento: "",
          numeroConta: "$itemDevolucoesReceitas.baixa.contaBancariaEntidade.conta.numero-$itemDevolucoesReceitas.baixa.contaBancariaEntidade.conta.digito",
          numeroProcesso: "",
          numeroContrato: "",
          numeroSF: "",
          modalidade: "",
          licitacao: "",
          nomeCredor: itemDevolucoesReceitas.credor.nome,
          cnpjCredor: formataCPFCNPJ(itemDevolucoesReceitas.credor.credorJuridica.pessoaJuridica.cnpj),
          //recursoEmpenho: recursoEmpenho,
          //listaRecursos: listaRecursos,
          
          recursoId: map.recursoId, 
          recursoNumero: utilitarios.formatarCampo(marcaraRecurso, recursoNumero),
          valorBruto: valorBruto, 
          valorRetido: valorRetido, 
          valorPago: valorPago, 
          especificacao: "",
          
          totalBruto: totalBruto,
          totalPago: totalPago,
          totalRetido: totalRetido,
          listaDescricao: [],
          listaComprovantes: []
        ]
        
      }
    }
  }
}

def getCriterioEmpenho(campo = "") {
  criterioAux = ""
  
  if (acao) {
    index = 0
    criterioAux += " and ("
    for (item in acao) {
      if (index == 0) {
        criterioAux += " ${campo}empenho.despesa.acao.numero like '${Caracteres.substituir(item,".", "")}%'";
      } else {
        criterioAux += " or ${campo}empenho.despesa.acao.numero like '${Caracteres.substituir(item,".", "")}%'"
      }
      index++
        }
    criterioAux += ")"
  }
  if (organograma) {
    criterioAux += Caracteres.substituir(criterioOrganograma, "pagamento.", campo);
  }
  if (p_conteudo_organograma) {
    criterioAux += " and (${filtroListOrg.collect{"${campo}empenho.despesa.organograma.${it}"}.join(' or ')})"
  }
  if (p_conteudo_acao) {
    criterioAux += " and (${filtroListAcao.collect{"${campo}empenho.despesa.acao.${it}"}.join(' or ')})"
  }
  if (p_anoProcesso) {
    criterioAux += " and ${campo}empenho.processoAdministrativo.anoProcesso in ($p_anoProcesso)";
  }
  if (p_numeroProcesso) {
    criterioAux += " and ${campo}empenho.processoAdministrativo.numeroProcesso in ($p_numeroProcesso)";
  }
  
  if (natureza) {
    p_natureza = natureza.replace("?", "_")
    p_natureza = p_natureza.dividir(~/,/);
    criterioAux += " and (";
    percorrer(p_natureza) {
      if (indice == 0) {
        criterioAux += "${campo}empenho.natureza.numero like '$item%'";
      } else {
        criterioAux += " or ${campo}empenho.natureza.numero like '$item%'";
      }
    }
    criterioAux += ")";
  }
  if (numerosEmpenhos) {
    criterioAux += Caracteres.substituir(criterioEmpenhos, "numeroCadastro.numero", "${campo}empenho.numeroCadastro.numero");
  }
  if (p_funcao) {
    criterioAux += " and ${campo}empenho.despesa.funcao.id in (${p_funcao.join(',')})";
  }
  if (p_subfuncao) {
    criterioAux += " and ${campo}empenho.despesa.subfuncao.id in (${p_subfuncao.join(',')})";
  }
  return criterioAux
}

def AGRUPADORES(param){
  value = []
  for (i in param.group) {
    switch (i) {
      case 'ENTID':
      value += param.dados.entidadeNome
      value += 'Entidade'
      break;
      case 'ORG':
      value += param.dados.organogramaNumero + (param.dados.organogramaNome ? ' - ' + param.dados.organogramaNome : "")
      value += 'Organograma'
      break;
      case 'CRE':
      value += param.dados.nomeCredor
      value += 'Credor'
      break;
      case 'CONTA':
      value += param.dados.numeroConta
      value += 'Conta Bancária'
      break;
      case 'DATA':
      value += param.dados.dataMov
      value += 'Data'
      break;
      case 'TIPO':
      value += param.dados.tipoDoc
      value += 'Tipo Documento'
      break;
      case 'REC':
      value += param.dados.recursoNumero//param.dados.recursoEmpenho
      value += 'Recurso do Empenho'
      break;
      case 'ACAO':
      value += param.dados.acaoNumero + (param.dados.acaoNome ? ' - ' + param.dados.acaoNome : "")
      value += 'Ação'
      break;
    }
  }
  return value
}

def getDescricao(param) {
  if (param) {
    return param.description
  }
  return "-"
}

def getValor(param) {
  if (param) {
    return param.value
  }
  return "-"
}


listDataBase = listDataBase.size() > 0 ? listDataBase.unique() : [];
  
  if (p_retencoesEFDReinf == "SIM") {
    listDataBase = listDataBase.findAll {
      item ->
      item.listaComprovantes.any {
        comprovante ->
        comprovante.retencoesPrevidenciarias || comprovante.retencoesFontes
      }
    }
  }

def group = [g1, g2, g3].unique()
(!group.findAll{ it == null}.isEmpty()) ? group.remove(group.indexOf(null)) : group
def newBaseList = []
for (i in listDataBase) {
  def agrupador = AGRUPADORES([group : group, dados : i])
  def ln = [g1: agrupador[0] ?: null, g1Desc: agrupador[1] ?: null, g2: agrupador[2] ?: null, g2Desc: agrupador[3] ?: null, g3: agrupador[4] ?: null, g3Desc: agrupador[5] ?: null,]
  ln += i
  newBaseList << ln
}

/*ASSINATURAS*/
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)
/* FIM DAS ASSINATURAS */

linha = [];

for (i in newBaseList) {
  fonteEmpenhoItem = Dados.contabilidade.v1.empenhoItem;
  
  filtroEmpenhoItem = "empenho.id = $i.empenhoId"
  
  dadosEmpenhoItem = fonteEmpenhoItem.busca(criterio: filtroEmpenhoItem, campos: "valorUnitario, valorTotal, quantidade, descricao")
  listaItensEmpenho = []
  if (p_listaItens == 'SIM') {
    percorrer(dadosEmpenhoItem) {
      itemEmpenhoItem ->
      listaItensEmpenho << [descricao: itemEmpenhoItem.descricao, valorUnitario: itemEmpenhoItem.valorUnitario, quantidade: itemEmpenhoItem.quantidade, valorTotal: itemEmpenhoItem.valorTotal]
    }
  }
  
  linha = [
    g1: i.g1,
    g1Desc: i.g1Desc,
    g2: i.g2,
    g2Desc: i.g2Desc,
    g3: i.g3,
    g3Desc: i.g3Desc,
    principalId: i.principalId,
    entidadeId: i.entidadeId,
    entidadeNome: i.entidadeNome,
    dataMov: i.dataMov ?: " ",
    dataFormatada: i.dataMov.format("dd/MM/yyyy") ?: " ",
    tipoDoc: i.tipoDoc ?: " ",
    numeroDoc: i.numeroDoc ?: " ",
    numeroPagamento: i.numeroPagamento ?: " ",
    numeroEmpenho: i.numeroEmpenho ?: " ",
    organogramaNome: i.organogramaNome ?: " ",
    organogramaNumero: i.organogramaNumero ?: " ",
    anoExerc: i.anoExerc ?: " ",
    ConcEmpenhoAno: i.numeroEmpenho + "/" + i.anoExerc,
    naturezaElemento: i.naturezaElemento ?: " ",
    numeroConta: i.numeroConta ?: " ",
    numeroProcesso: i.numeroProcesso ?: " ",
    numeroSF: i.numeroSF ?: " ",
    numeroContrato: i.numeroContrato ?: " ",
    modalidade: i.modalidade ?: " ",
    licitacao: i.licitacao ?: " ",
    nomeCredor: i.nomeCredor ?: " ",
    cnpjCredor: i.cnpjCredor ?: " ",
    //listaRecursos: i.listaRecursos ?: " ",
    
    recursoId: i.recursoId, 
    recursoNumero: i.recursoNumero, 
    valorBruto: i.valorBruto, 
    valorRetido: i.valorRetido, 
    valorPago: i.valorPago, 
    
    especificacao: (i.listaDescricao ?: []).collect{ it.descricaoEspecificacao }.findAll{ it }.join(" | ").replaceAll("\r", " ").replaceAll("\n", " ").trim(),
    totalBruto: i.totalBruto,
    totalPago: i.totalPago,
    totalRetido: i.totalRetido,
    listaDescricao: i.listaDescricao,
    listaComprovantes: i.listaComprovantes,
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao,
    listaItensEmpenho: listaItensEmpenho
  ]
  //imprimir linha  
  fonte.inserirLinha(linha)
}

retornar fonte