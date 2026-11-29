utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  tipoEmpenho : Esquema.caracter,
  numeroOrgao : Esquema.caracter,
  descricaoOrgao : Esquema.caracter,
  numeroUnidade : Esquema.caracter,
  descricaoUnidade : Esquema.caracter,
  numeroFuncional : Esquema.caracter,
  descricaoFuncional : Esquema.caracter,
  numeroProjAtiv : Esquema.caracter,
  descricaoProjAtiv : Esquema.caracter,
  numeroDespesa : Esquema.caracter,
  numeroNaturezaDespesa : Esquema.caracter,
  descricaoNaturezaDespesa : Esquema.caracter,
  numeroRecurso : Esquema.caracter,
  descricaoRecurso : Esquema.caracter,
  totalA : Esquema.numero,
  numeroEmpenho : Esquema.caracter,
  numeroCadastroEmpenho : Esquema.inteiro,
  dataEmpenho : Esquema.data,
  valorEmpenho : Esquema.numero,
  totalComplemento: Esquema.numero,
  valorAnulacaoEmpenho : Esquema.numero,
  valorEmpenhosAnteriores : Esquema.numero,
  totalB : Esquema.numero,
  totalAB : Esquema.numero,
  nomeCredor : Esquema.caracter,
  enderecoCredor : Esquema.caracter,
  cpfCnpjCredor : Esquema.caracter,
  cidadeCredor : Esquema.caracter,
  ufCredor : Esquema.caracter,
  banco : Esquema.caracter,
  agencia : Esquema.caracter,
  conta : Esquema.caracter,
  tipoConta : Esquema.caracter,
  telefone :  Esquema.caracter,
  inscricaoEstadualCredor : Esquema.caracter,
  especificacaoEmpenho : Esquema.caracter,
  fonteRecursoEmpenho : Esquema.caracter,
  valorGeral : Esquema.caracter,
  fundamentoLegal : Esquema.caracter,
  modalidadeLicitacao : Esquema.caracter,
  contrato : Esquema.caracter,
  numeroContrato : Esquema.caracter,
  numeroAnoContrato : Esquema.caracter,
  numeroAnoAta : Esquema.caracter,
  dataHomologacao: Esquema.caracter,
  dataContrato: Esquema.caracter,
  valorDotacao : Esquema.numero,
  valorDotacaoAtualizada : Esquema.numero,
  siaficIdentificacao : Esquema.caracter,
  numeroAditivo : Esquema.caracter,
  dataAditivo : Esquema.caracter,
  numeroApostilamento : Esquema.caracter,
  dataApostilamento : Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  listaPagamentosEmpenhos : Esquema.lista(
    Esquema.objeto([
      numeroPagamento : Esquema.caracter,
      contaBanco : Esquema.caracter,
      valorPago : Esquema.numero,
      valorRetido : Esquema.numero,
      valorLiquidoPago : Esquema.numero
    ])),
  valorTotalPago : Esquema.numero,
  valorTotalAPagar : Esquema.numero,
  existeOP : Esquema.caracter,
  totalGeralEmpenho : Esquema.numero,
  numeroSolicitacaoFornecimento : Esquema.caracter,
  categoria: Esquema.caracter
];


fonte = Dados.dinamico.v2.novo(esquema);

listaIdsEmpenhos = parametros.id.selecionados.valor;
numerosEmpenhos = parametros.numerosEmpenhos?.selecionados?.valor?:nulo;
p_assinatura = parametros.assinatura?.valor?:nulo;
exercicio = parametros.p_exercicio?.valor?:nulo;
entidade  = parametros.p_entidade?.valor?:nulo; 
dataInicial = parametros.dataInicial?.valor?:nulo;
dataFinal = parametros.dataFinal?.valor?:nulo;
listaIdsDespesas = [];
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 
mostraLog = true
if(numerosEmpenhos == nulo && ((dataInicial == null || dataInicial == nulo) || (dataFinal == null || dataFinal == nulo)) && Integer.valueOf(listaIdsEmpenhos[0]) == 0 ) {
  suspender("Para emissão deste relatório deve ser informado um intervalo de datas ou o número de um ou mais empenhos!");
}


ehValido = true;
ehCadastro = true;

if(Integer.valueOf(listaIdsEmpenhos[0]) == 0){
  ehCadastro = false;
  
  if(((numerosEmpenhos == nulo && exercicio == nulo) && ((dataInicial == null || dataInicial == nulo) || (dataFinal == null || dataFinal == nulo))) || entidade == nulo ){
    ehValido = false;
  }
  
}else{
  listaIdsEmpenhos = listaIdsEmpenhos.join(",");
}

se(ehValido){
  
  fonteEmpenhos = Dados.contabilidade.v1.empenhos  
  camposEmpenhos  = "entidade.id,entidade.nome,exercicio.ano,";
  camposEmpenhos += "exercicio.ano,";
  camposEmpenhos += "id,valor,data,tipo,identificador,especificacao,";
  camposEmpenhos += "numeroCadastro.numero,"
  camposEmpenhos += "natureza(numero,descricao),";
  camposEmpenhos += "despesa.id,"
  camposEmpenhos += "contaBancariaCredor(id(contaId), padrao, conta(numero, digito, tipo, banco(numeroBanco, nome), agencia(numeroAgencia, digitoAgencia, nome))),"
  camposEmpenhos += "despesa.numero,"
  camposEmpenhos += "despesa.programa(numero,descricao),"
  camposEmpenhos += "despesa.acao(numero,descricao),"
  camposEmpenhos += "despesa.organograma(numero,descricao),";
  camposEmpenhos += "despesa.organograma.organogramaPai(numero,descricao),"
  camposEmpenhos += "despesa.funcao(numero,descricao),"
  camposEmpenhos += "despesa.subfuncao(numero,descricao),";
  camposEmpenhos += "recursoVinculo.recurso(id,superavitFinanceiro,numero,descricao,tipo),recursoVinculoDetalhamento.id,";
  camposEmpenhos += "recursoVinculoDetalhamento.recurso(tipo, numero, superavitFinanceiro, descricao),";
  camposEmpenhos += "credor(id,nome,tipo,inscricaoEstadual),"
  camposEmpenhos += "credor.credorFisica.pessoaFisica(rg,cpf),"
  camposEmpenhos += "credor.credorJuridica.pessoaJuridica.cnpj,";
  camposEmpenhos += "precatorio.credor(id,nome,tipo,inscricaoEstadual),"
  camposEmpenhos += "precatorio.credor.credorFisica.pessoaFisica(rg,cpf),"
  camposEmpenhos += "precatorio.credor.credorJuridica.pessoaJuridica.cnpj,";
  camposEmpenhos += "divida.credor(id,nome,tipo,inscricaoEstadual),"
  camposEmpenhos += "divida.credor.credorFisica.pessoaFisica(rg,cpf),"
  camposEmpenhos += "divida.credor.credorJuridica.pessoaJuridica.cnpj,"
  camposEmpenhos += "diaria.credor(id,nome,tipo,inscricaoEstadual),"
  camposEmpenhos += "diaria.credor.credorFisica.pessoaFisica(rg,cpf),"
  camposEmpenhos += "diaria.credor.credorJuridica.pessoaJuridica.cnpj,";
  camposEmpenhos += "processoAdministrativo(id,processoId,numeroProcesso,anoProcesso,formaContratacao,numeroContratacao,numeroChamadaPublicaContratacao,anoContratacao,tipoContratacao,modalidade),";
  camposEmpenhos += "processoAdministrativo.contrato(contratacaoId,numeroContratacao,anoContratacao),"; 
  camposEmpenhos += "processoAdministrativo.contrato.numeroSolicitacaoFornecimento, processoAdministrativo.contrato.anoSolicitacaoFornecimento,"; 
  camposEmpenhos += "contrato(id,contratacaoId,numeroContratacao,anoContratacao,codigoObra,descricaoObra,idTipoObjeto,tipoObjeto,descricaoTipoObjeto),";
  camposEmpenhos += "despesa.loa.ppa.quadrienio.inicio,despesa.loa.ppa.quadrienio.fim,despesa.loa.exercicio.ano,";
  camposEmpenhos += "processoAdministrativo(contrato(alteracaoContratual(descricaoTipoAditivo, classificacaoTipoAditivo, sequencial, tipoAlteracaoApostilamento, tipoAlteracao))),"
  camposEmpenhos += "contrato(alteracaoContratual(tipoAlteracao, descricaoTipoAditivo, classificacaoTipoAditivo, sequencial, tipoAlteracaoApostilamento))"
  
  if(dataInicial != null || dataInicial != nulo){
    dataInicial = dataInicial.format("yyyy-MM-dd")
  }
  if(dataFinal != null || dataFinal != nulo){
    dataFinal = dataFinal.format("yyyy-MM-dd")
  }
  
  if(Integer.valueOf(listaIdsEmpenhos[0]) == 0){
    
    if(numerosEmpenhos != nulo){
      
      numerosEmpenhos = utilitarios.numeracaoDocumentosLotes(numerosEmpenhos);  
      criterioEmpenhos = "$numerosEmpenhos and exercicio.ano = $exercicio and entidade.id in($entidade)";     
      
    }else{
      criterioEmpenhos = "entidade.id in($entidade) and (data >= $dataInicial and data <= $dataFinal)"
    }
    
    criterioEmpenhos += " and estadoCadastro.prontoOuEmConversao = true";
    
  }else{
    criterioEmpenhos = "id in ($listaIdsEmpenhos)";
  }
  
  listaIdsEmpenhosAux = [] ;
  listaIdsDespesasAux = [] ;
  exercicioAux = "";
  entidadeAux = "";
  
  fonteEmpenhos = fonteEmpenhos.busca(campos: camposEmpenhos,
                                      criterio: criterioEmpenhos);
  
  percorrer(fonteEmpenhos){   
    listaIdsEmpenhosAux << item.id;
    listaIdsDespesasAux << [idDespesa: item.despesa.id, exercicioLoa: item.despesa.loa.exercicio.ano, recurso: item.recursoVinculo.recurso.id]
    exercicioAux = item.exercicio.ano
    entidadeAux = item.entidade.id;
    
  }
  
  listaIdsEmpenhosAux = listaIdsEmpenhosAux.unique();
  listaIdsDespesasAux = listaIdsDespesasAux.unique(); 
  
  
  idCredor = "";
  numeroSolicitacaoFornecimento = "0"
  // PRIMEIRO BLOCO DE INFORMAÇÕES
  tipoEmpenho = "";
  numeroOrgao = "";
  descricaoOrgao   = "";
  numeroUnidade    = "";
  descricaoUnidade = "";
  numeroFuncional  = "";
  descricaoFuncional = "";
  numeroProjAtiv     = "";
  descricaoProjAtiv  = "";
  numeroDespesa = "";
  numeroNaturezaDespesa    = "";
  descricaoNaturezaDespesa = "";
  numeroRecurso    = "";
  descricaoRecurso = "";
  
  // SEGUNDO BLOCO DE INFORMAÇÕES
  numeroEmpenho = "";
  numeroCadastroEmpenho = 0;
  valorEmpenho  = 0.0;
  valorAnulacaoEmpenho = 0.0;
  totalA = 0.0;
  
  dataEmpenho   = "";
  valorEmpenho  = 0.0;
  valorAnulacaoEmpenho    = 0.0;
  valorEmpenhosAnteriores = 0.0;
  totalB = 0.0;
  
  totalAB = 0.0;
  
  // TERCEIRO BLOCO DE INFORMAÇÕES
  nomeCredor     = "";
  enderecoCredor = "";
  cpfCnpjCredor  = "";
  cidadeCredor   = "";
  ufCredor       = "";
  inscricaoEstadualCredor = "";
  banco     = "";
  agencia   = "";
  conta     = "";
  tipoConta = "";
  
  telefone  = "";
  
  // QUARTO BLOCO DE INFORMAÇÕES
  especificacaoEmpenho = "";
  fonteRecursoEmpenho     = "";
  valorGeral  = "";
  
  // QUINTO BLOCO DE INFORMAÇÕES
  fundamentoLegal     = "";
  modalidadeLicitacao = "";
  contrato          = "";
  numeroContrato    = "";
  numeroAnoContrato = "";
  
  
  totalAnulacao = 0.0;
  mapaAnulacaoEmpenho = [:];
  
  
  
  if(listaIdsEmpenhosAux.size() > 0){
    
    for(ids in listaIdsEmpenhosAux.collate(50)){
      fonteAnulacaoEmpenho    = Dados.contabilidade.v1.anulacoes.empenhos;
      camposAnulacaoEmpenho   = "anulacao.valor,empenho.id,estadoCadastro.prontoOuEmConversao,empenho.recursoVinculo.recurso.id";
      criterioAnulacaoEmpenho = "empenho.id in (${ids.join(',')}) and estadoCadastro.prontoOuEmConversao = true"
      fonteAnulacaoEmpenho = fonteAnulacaoEmpenho.busca(
        campos:camposAnulacaoEmpenho,
        criterio:criterioAnulacaoEmpenho
      ).each{ anulaEmpenhos -> 
        chave = [id: ""+anulaEmpenhos.empenho.id];
        
        se(mapaAnulacaoEmpenho[chave]){
          mapaAnulacaoEmpenho[chave] << [
            totalAnulacao : mapaAnulacaoEmpenho[chave].totalAnulacao + Numeros.arredonda(anulaEmpenhos.anulacao.valor,2)
          ]
        }senao{
          mapaAnulacaoEmpenho[chave] = [
            totalAnulacao : anulaEmpenhos.anulacao.valor
          ]
        }
      } 
    }
    
    configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicioAux);
    idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
      idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
        idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
          marcaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
    marcaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
    marcaraRecurso         = utilitarios.formatacaoMascara(idRecurso);
    
    
    // DADOS DA SUPLEMENTAÇÃO 
    mapaDotacao = [:];
    camposDotacao = "valorPrevisto,valorAlteracao,despesa.id, recurso.id";
    fonteDotacao = Dados.contabilidade.v1.balanceteOrcamentarioDespesaAnual;
    
    listaIdsDespesasAux.groupBy{[exercicioLoa:it.exercicioLoa, recurso:it.recurso]}.each{ key, value ->
      
      for( idsDespesa in value.idDespesa.collate(50) ) {
        
        criterioDotacao = "exercicio.ano = $key.exercicioLoa and despesa.id in (${idsDespesa.join(",")}) and entidade.id = $contextoExecucao.idEntidade and recurso.id in ($key.recurso)";
        
        dadosDotacao = fonteDotacao.busca(campos: camposDotacao, 
                                          criterio: criterioDotacao);
        
        percorrer(dadosDotacao){ dotacao -> 
          chave = [id: ""+dotacao.despesa.id, idRecurso: ""+dotacao.recurso.id];
          
          se(mapaDotacao[chave]){
            mapaDotacao[chave] << [
              valorDotacao : mapaDotacao[chave].valorDotacao + dotacao.valorPrevisto,
              valorAtualizado : mapaDotacao[chave].valorAtualizado + (dotacao.valorPrevisto + dotacao.valorAlteracao)
            ]
          }senao{
            mapaDotacao[chave] = [
              valorDotacao :  dotacao.valorPrevisto,
              valorAtualizado : (dotacao.valorPrevisto + dotacao.valorAlteracao)
            ] 
          }
        }
      }
    }  
    
    mapaPagamentos = [:]
    for(ids in listaIdsEmpenhosAux.collate(50)){
      fontePagamento = Dados.contabilidade.v1.pagamentosEmpenhos
      camposPagamento ="id,numeroCadastro.numero,empenho.id,valorTotalPagamento,valorTotalRetencao,"
      camposPagamento +="baixa.contaBancariaCredor.id.contaId,baixa.contaBancariaCredor.conta(numero,digito),baixa.contaBancariaCredor.conta.banco(numeroBanco,nome),"
      camposPagamento +="baixa.contaBancariaEntidade.id,baixa.contaBancariaEntidade.conta(numero,digito),baixa.contaBancariaEntidade.conta.banco(numeroBanco,nome)"    
      criterioPagamento = "empenho.id in (${ids.join(',')})";
      
      fontePagamento = fontePagamento.busca(campos: camposPagamento,criterio: criterioPagamento)
      
      percorrer(fontePagamento){ p -> 
        
        listaAux = [];
        
        numeroPagamento = p.numeroCadastro.numero;
        valorPago = p.valorTotalPagamento;
        valorRetido = p.valorTotalRetencao;
        valorLiquidoPago = (p.valorTotalPagamento  - p.valorTotalRetencao);
        contaBanco = "";
        
        se(p.baixa.contaBancariaEntidade.id != 0){
          contaBanco =  p.baixa.contaBancariaEntidade.conta.banco.numeroBanco;
          contaBanco +=  " - " + p.baixa.contaBancariaEntidade.conta.banco.nome;
          contaBanco +=  " / " + p.baixa.contaBancariaEntidade.conta.numero;
          contaBanco +=  " - " + p.baixa.contaBancariaEntidade.conta.digito;
        }senao{
          contaBanco =  p.baixa.contaBancariaCredor.conta.banco.numeroBanco;
          contaBanco +=  " - " + p.baixa.contaBancariaCredor.conta.banco.nome;
          contaBanco +=  " / " + p.baixa.contaBancariaCredor.conta.numero;
          contaBanco +=  " - " + p.baixa.contaBancariaCredor.conta.digito;
        }
        
        chave = [ id : ""+p.empenho.id];
        
        fontePagamentosEmpenhos = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;
        valorAnuladoPagamento = fontePagamentosEmpenhos.busca(criterio: "pagamento.id = $p.id", campos: "valorAnulacaoBaixa").collect{it.valorAnulacaoBaixa}.sum() ?: 0.0
        
        valorLiquidoPago = valorLiquidoPago - valorAnuladoPagamento
        
        if(valorLiquidoPago == 0.0){
          return
        }
        
        se(mapaPagamentos[chave]){
          
          mapaPagamentos[chave]['listaDadosPagamentos'] << [
            numeroPagamento: numeroPagamento,
            contaBanco: contaBanco,
            valorPago: valorPago, 
            valorRetido: valorRetido, 
            valorLiquidoPago: valorLiquidoPago
          ]
          mapaPagamentos[chave]['valorTotalPago'] += valorLiquidoPago
          
        }senao{
          mapaPagamentos[chave] = [
            listaDadosPagamentos: [[
              numeroPagamento: numeroPagamento,
              contaBanco: contaBanco,
              valorPago: valorPago, 
              valorRetido: valorRetido, 
              valorLiquidoPago: valorLiquidoPago
            ]],
            valorTotalPago: valorLiquidoPago
          ] 
        }
      }
    }
    
    for(ids in listaIdsEmpenhosAux.collate(50)){
      fonteRetencoes = Dados.contabilidade.v1.retencoes.liquidacoes
      camposRetencoes = "retencaoVinculo.valor,liquidacao.empenho.id";
      criterioRetencoes = "liquidacao.empenho.id in (${ids.join(',')})";
      fonteRetencoes = fonteRetencoes.busca(campos: camposRetencoes, criterio: criterioRetencoes);
      mapaRetencoes = [:]
      percorrer(fonteRetencoes){ retencoes -> 
        chave = [id : ""+retencoes.liquidacao.empenho.id];
        
        se(mapaRetencoes[chave]){
          mapaRetencoes[chave] << [
            valorTotalRetencoes : mapaRetencoes[chave].valorTotalRetencoes + retencoes.retencaoVinculo.valor
          ];  
        }senao{
          mapaRetencoes[chave] = [
            valorTotalRetencoes : retencoes.retencaoVinculo.valor
          ];  
        }
      } 
    }
    
    mapaRecursos = [:]
    mascarasRecursos = [:]
    for(ids in listaIdsEmpenhosAux.collate(50)){
      Dados.contabilidade.v1.recursosEmpenhosExercicios.busca(criterio: "empenho.id in (${ids.join(',')})",campos: "exercicio.ano, empenho(id, recursoVinculo(recurso(numero))), recurso(descricao, numero, superavitFinanceiro, tipo)").sort{a,b -> a.exercicio.ano <=> b.exercicio.ano}.each{ itemEmpExer ->
        
        mapaRecursos[itemEmpExer.empenho.id] = [
          exercicioAno: itemEmpExer.exercicio.ano,
          numeroRecurso: itemEmpExer.empenho.recursoVinculo.recurso.numero,
          descricaoRecurso: (itemEmpExer.recurso.superavitFinanceiro == true? "(SF) - " : "") + itemEmpExer.recurso.descricao,
          tipoRecurso: itemEmpExer.recurso.tipo
        ]
      }
    }
    mapaRecursos.groupBy{it.value.exercicioAno}.collect{it.key}.each{ ano ->
      mascarasRecursos[ano] = utilitarios.formatacaoMascara(utilitarios.configuracoesCloud(ano).find{item -> item.configuracao == "RECURSO"})
    }
  }
  
  percorrer(fonteEmpenhos){ empenhos -> 
    
    numeroSolicitacaoFornecimento = "0/0"
    
    if(empenhos.processoAdministrativo.contrato.numeroSolicitacaoFornecimento && empenhos.processoAdministrativo.contrato.anoSolicitacaoFornecimento) {
      numeroSolicitacaoFornecimento = "$empenhos.processoAdministrativo.contrato.numeroSolicitacaoFornecimento/$empenhos.processoAdministrativo.contrato.anoSolicitacaoFornecimento";
    }
    
    criterioRegex = ['EMP', 'NOTA DE EMP', 'NOTA']
    listaAssinaturas = [] 
    listaAssinaturas = utilitarios.getAssinatura(p_assinatura,
                                                 ehCadastro, 
                                                 ordemAcertividadeAssinatura,
                                                 criterioRegex)    
    
    idCredor   = empenhos.credor.id;
    nomeCredor = empenhos.credor.nome;
    if(empenhos.credor.tipo == "FISICA"){ 
      cpfCnpjCredor = empenhos.credor.credorFisica.pessoaFisica.cpf
      cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); 
    }else{ 
      cpfCnpjCredor = empenhos.credor.credorJuridica.pessoaJuridica.cnpj
      cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
    }
    
    // PRIMEIRO BLOCO DE INFORMAÇÕES
    tipoEmpenho = empenhos.tipo;
    numeroOrgao = utilitarios.formatarCampo(marcaraOrganograma,empenhos.despesa.organograma.organogramaPai.numero);
    descricaoOrgao = empenhos.despesa.organograma.organogramaPai.descricao.maiusculo;
    numeroUnidade  = utilitarios.formatarCampo(marcaraOrganograma,empenhos.despesa.organograma.numero);
    descricaoUnidade = empenhos.despesa.organograma.descricao.maiusculo;
    numeroFuncional  =  empenhos.despesa.funcao.numero + "."  + empenhos.despesa.subfuncao.numero + "." + empenhos.despesa.programa.numero;
    descricaoFuncional = empenhos.despesa.programa.descricao;
    numeroProjAtiv     = empenhos.despesa.acao.numero;
    descricaoProjAtiv  = empenhos.despesa.acao.descricao.maiusculo;
    numeroDespesa = empenhos.despesa.numero;
    numeroNaturezaDespesa    = utilitarios.formatarCampo(marcaraNaturezaDespesa,empenhos.natureza.numero);
    descricaoNaturezaDespesa = empenhos.natureza.descricao.maiusculo;  
    categoria = empenhos.identificador    
    if(mapaRecursos[empenhos.id]){
      mapa = mapaRecursos[empenhos.id];
      numeroRecurso = utilitarios.formatarCampo(mascarasRecursos[mapa.exercicioAno], mapa.numeroRecurso);
      descricaoRecurso = mapa.descricaoRecurso.maiusculo;
      tipoRecurso = mapa.tipoRecurso;
    }else{
      tipoRecurso = empenhos?.recursoVinculoDetalhamento?.recurso?.tipo?:empenhos.recursoVinculo.recurso.tipo;
      numeroRecurso   = (empenhos?.recursoVinculoDetalhamento?.recurso?.numero?utilitarios.formatarCampo(marcaraRecurso,empenhos.recursoVinculoDetalhamento.recurso.numero):utilitarios.formatarCampo(marcaraRecurso,empenhos.recursoVinculo.recurso.numero));
      recursoExecutadoSuperavit = (empenhos?.recursoVinculoDetalhamento?.recurso?.superavitFinanceiro?: empenhos.recursoVinculo.recurso.superavitFinanceiro);
      descricaoRecurso = ((recursoExecutadoSuperavit == true ? "(SF) - " : "" ) + (empenhos?.recursoVinculoDetalhamento?.recurso?.descricao?.maiusculo?: empenhos.recursoVinculo.recurso.descricao.maiusculo));
    }
    valorDotacao = 0.0; 
    valorDotacaoAtualizada = 0.0;
    
    
    // SEGUNDO BLOCO DE INFORMAÇÕES
    numeroEmpenho = (empenhos.numeroCadastro.numero + "/" + empenhos.exercicio.ano);
    numeroCadastroEmpenho = empenhos.numeroCadastro.numero;
    valorEmpenho  = Numeros.arredonda(empenhos.valor,2);
    chave = [id: ""+empenhos.id];
    
    se(mapaAnulacaoEmpenho[chave]){
      valorAnulacaoEmpenho = mapaAnulacaoEmpenho[chave].totalAnulacao;  
    }senao{
      valorAnulacaoEmpenho = 0.0;
    }
    
    dataEmpenho   = empenhos.data;
    fonteMovEmpenho = Dados.contabilidade.v1.balanceteAnualEmpenhos
    camposMovEmpenho = "empenho(id,data),empenho.despesa.id,valorEmpenhado,valorEmpenhado,empenho.recursoVinculo.recurso.id"
    criterioMovEmpenho = "despesa.id = $empenhos.despesa.id and empenho.numeroCadastro.numero < $empenhos.numeroCadastro.numero and entidade.id = $contextoExecucao.idEntidade and exercicio.ano = ${empenhos.data.ano} and recurso.id in ($empenhos.recursoVinculo.recurso.id)"
    
    fonteMovEmpenho = fonteMovEmpenho.busca(campos: camposMovEmpenho, criterio: criterioMovEmpenho)
    
    valorEmpenhosAnteriores = fonteMovEmpenho.sum{it.valorEmpenhado}?: 0.0;
    
    
    valorEmpenhos = Numeros.arredonda(empenhos.valor,2);
    chave = [id: ""+empenhos.despesa.id, idRecurso: ""+empenhos.recursoVinculo.recurso.id]; 
    
    se(mapaDotacao[chave]){
      valorDotacao = mapaDotacao[chave].valorDotacao;
      valorDotacaoAtualizada = mapaDotacao[chave].valorAtualizado;
    }
    
    
    fonteComplementosEmpenhos = Dados.contabilidade.v1.complementosEmpenhos;
    filtroComplementosEmpenhos = "empenho.id = $empenhos.id"
    
    vlComplemento = 0.0
    dadosComplementosEmpenhos = fonteComplementosEmpenhos.busca(criterio: filtroComplementosEmpenhos, campos: "valor").each{ itemComplementosEmpenhos ->
      vlComplemento += itemComplementosEmpenhos.valor
    }
    
    valorEmpenhos += vlComplemento
    
    totalA  = valorDotacaoAtualizada;
    totalB  = ((valorEmpenhosAnteriores + valorEmpenhos) - valorAnulacaoEmpenho);
    totalAB = (totalA - totalB);
    totalGeralEmpenho = 0.0;
    totalGeralEmpenho = (valorEmpenhos - valorAnulacaoEmpenho);
    
    // TERCEIRO BLOCO DE INFORMAÇÕES - ENDERECO DO CREDOR
    se((idCredor+"").tamanho > 0){
      
      banco     = "";
      agencia   = "";
      conta     = "";
      tipoConta = "";
      enderecoCredor = "";
      cidadeCredor   = "";
      ufCredor       = "";
      telefone  	   = "";
      
      fonteEndereco    = Dados.contabilidade.v1.enderecos;
      camposEndereco   = "municipio(nome),logradouro(nome,cep),numero,municipio.estado(nome,uf)"
      criterioEndereco = "credor.id = $idCredor"
      
      fonteEndereco = fonteEndereco.busca(campos:camposEndereco,criterio: criterioEndereco);
      percorrer(fonteEndereco){ enderecos ->
        enderecoCredor = (enderecos.logradouro.nome + " - " + enderecos.numero);
        cidadeCredor   = enderecos.municipio.nome;
        ufCredor       = enderecos.municipio.estado.uf;
        parar();
      } 
      
      contaEmpenho       = empenhos?.contaBancariaCredor?.id?.contaId ? true : false
      
      se(contaEmpenho){
        banco     = (empenhos.contaBancariaCredor.conta.banco.numeroBanco + " - " + empenhos.contaBancariaCredor.conta.banco.nome);
        agencia   = (empenhos.contaBancariaCredor.conta.agencia.numeroAgencia + "-" + empenhos.contaBancariaCredor.conta.agencia.digitoAgencia  + " - " + empenhos.contaBancariaCredor.conta.agencia.nome);
        conta     = (empenhos.contaBancariaCredor.conta.numero + "-" + empenhos.contaBancariaCredor.conta.digito);
        tipoConta = empenhos.contaBancariaCredor.conta.tipo;
        se(tipoConta == "CORRENTE") {
          tipoConta = "Corrente"
        } senao{
          se (tipoConta == "POUPANCA") {
            tipoConta = "Poupança"
          }senao{
            se (tipoConta == "SALARIO") {
              tipoConta = "Salário"
            }
          }
        }
      }senao{
        fonteContaCredor    = Dados.contabilidade.v1.contasBancariasCredores;
        camposContaCredor   = "padrao,conta(numero,digito,tipo),conta.banco(numeroBanco,nome),conta.agencia(numeroAgencia,digitoAgencia,nome)"
        criterioContaCredor = "credor.id = $idCredor and padrao = true"
        
        fonteContaCredor = fonteContaCredor.busca(campos:camposContaCredor, criterio:criterioContaCredor);
        percorrer(fonteContaCredor){ contaCredor ->
          banco     = (contaCredor.conta.banco.numeroBanco + " - " + contaCredor.conta.banco.nome);
          agencia   = (contaCredor.conta.agencia.numeroAgencia + "-" + contaCredor.conta.agencia.digitoAgencia  + " - " + contaCredor.conta.agencia.nome);
          conta     = (contaCredor.conta.numero + "-" + contaCredor.conta.digito);
          tipoConta = contaCredor.conta.tipo;
          
          se(tipoConta == "CORRENTE") {
            tipoConta = "Corrente"
          } senao{
            se (tipoConta == "POUPANCA") {
              tipoConta = "Poupança"
            }senao{
              se (tipoConta == "SALARIO") {
                tipoConta = "Salário"
              }
            }
          }
          parar();
        }
      }
      
      fonteTelefoneCredor    = Dados.contabilidade.v1.telefones;
      camposTelefoneCredor   = "tipo,numero,principal,credor.id"
      criterioTelefoneCredor = "credor.id = $idCredor and (principal = true or principal is null)"
      
      fonteTelefoneCredor = fonteTelefoneCredor.busca(campos:camposTelefoneCredor, criterio:criterioTelefoneCredor);
      mapaTelefones       = [:];
      relacaoTelefones    = "";
      
      percorrer(fonteTelefoneCredor){ telefoneCredor ->
        chave = [id: ""+telefoneCredor.credor.id];
        
        relacaoTelefones = telefoneCredor.numero;
        
        se(mapaTelefones[chave]){
          mapaTelefones[chave] = [ telefone : relacaoTelefones ]
        }senao{
          mapaTelefones[chave] = [ telefone : relacaoTelefones ]
          parar()
        }
        relacaoTelefones = "";
        
      }
      
      chave = [id: ""+idCredor];
      se(mapaTelefones[chave]){
        telefone = mapaTelefones[chave].telefone;
      } senao{
        telefone ="";
      }
      
      se (telefone != ""){
        telefone = utilitarios.formatacoesUtilitarias("TELEFONE",telefone) 
      }
      
    } 
    
    // QUARTO BLOCO DE INFORMAÇÕES
    especificacaoEmpenho = empenhos.especificacao;
    se(tipoRecurso == "ORDINARIO"){
      fonteRecursoEmpenho = "Ordinário"
    }senao{
      fonteRecursoEmpenho = "Vinculado"
    }
    
    def contratacaoId = 0
    def sequencialAditivo = 0
    // DADOS DO CONTRATOS
    se(empenhos.identificador != "CONTRATO"){
      sequencialAditivo = "${empenhos?.processoAdministrativo?.contrato?.alteracaoContratual?.sequencial?:0}".toInteger()
      contrato = empenhos.processoAdministrativo.numeroContratacao + "/" + empenhos.processoAdministrativo.anoContratacao; //Nº Licitação
      se(contrato == "0/0"){contrato = "";}
      modalidadeLicitacao = empenhos.processoAdministrativo.modalidade;
      numeroContrato      = empenhos.processoAdministrativo.numeroProcesso  + "/" + empenhos.processoAdministrativo.anoProcesso;
      se(numeroContrato == "0/0"){numeroContrato = "";}
      
      numeroAnoContrato = empenhos.processoAdministrativo.contrato.numeroContratacao  + "/" + empenhos.processoAdministrativo.contrato.anoContratacao;
      se(numeroAnoContrato == "0/0"){numeroAnoContrato = "";}
      
      fundamentoLegal = "";
      
      dataHomologacao     = "";
      dataContrato        = "";
      numeroAditivo       = "";
      dataAditivo         = "";
      numeroApostilamento = "";
      dataApostilamento   = ""; 
      fonteContratacoes = Dados.contratos.v1.contratacoes;
      filtroContratacoes = "anoProcesso = $empenhos.processoAdministrativo.anoProcesso and numeroProcesso = $empenhos.processoAdministrativo.numeroProcesso and (fornecedor.pessoa.cpfCnpj = '${empenhos.credor.credorFisica.pessoaFisica.cpf?:empenhos.credor.credorJuridica.pessoaJuridica.cnpj}')"
      dadosContratacoes = fonteContratacoes.busca(criterio: filtroContratacoes,campos: "sequencial, ataRegistroPreco(numeroAta, dataAta), fundamentoLegal(ano, lei, artigo, inciso), dataAssinatura,processoAdministrativo(dataProcesso),id")  
      numeroAnoAta = ""
      fonteAtosFinais = Dados.compras.v1.processosAdministrativos.atosFinais;      
      dadosAtosFinais = fonteAtosFinais.busca(criterio: "processoAdministrativo.id = $empenhos.processoAdministrativo.processoId",campos: "tipoAto, dhAto")      
      
      dadosAtosFinais.each{ itemAtosFinais ->               
        if(itemAtosFinais.tipoAto == "HOMOLOGACAO_E_ADJUDICACAO"){
          dataHomologacao = itemAtosFinais.dhAto.format("dd/MM/yyyy")
        }
      }
      
      percorrer (dadosContratacoes) { itemContratacoes ->  
        contratacaoId =   itemContratacoes?.id?:0
        dataContrato = itemContratacoes.dataAssinatura.formatar("dd/MM/yyyy")?:"";
        fundamentoLegal = "Lei ${itemContratacoes.fundamentoLegal.lei?:""}/${itemContratacoes.fundamentoLegal.ano.toString().subTexto(2,2)?:""} Art.${itemContratacoes.fundamentoLegal.artigo?:""} ${itemContratacoes.fundamentoLegal.inciso?:""}"
        if(itemContratacoes.ataRegistroPreco.numeroAta && itemContratacoes.ataRegistroPreco.numeroAta != 0) {numeroAnoAta = "$itemContratacoes.ataRegistroPreco.numeroAta/${itemContratacoes.ataRegistroPreco.dataAta.ano()}"}
      }
      
    }senao{
      contratacaoId = empenhos?.contrato?.contratacaoId?:0
      sequencialAditivo = "${empenhos?.contrato?.alteracaoContratual?.sequencial?:0}".toInteger()
      contrato = "";
      se(contrato == "0/0"){contrato = "";}
      modalidadeLicitacao = "";
      numeroContrato      = "";
      numeroAnoContrato   = empenhos.contrato.numeroContratacao + "/" + empenhos.contrato.anoContratacao;
      fundamentoLegal     = "";  
      
      dataHomologacao     = "";
      dataContrato        = "";
      numeroAnoAta        = "";
      numeroAditivo       = "";
      dataAditivo         = "";
      numeroApostilamento = "";
      dataApostilamento   = "";
      
      fonteContratacoes = Dados.contratos.v1.contratacoes;
      filtroContratacoes = contratacaoId > 0 ? "id = $contratacaoId" : "numeroTermo = ${empenhos?.contrato?.numeroContratacao?:0} and ano = ${empenhos?.contrato?.anoContratacao?:0}"
      dadosContratacoes = fonteContratacoes.busca(criterio: filtroContratacoes,campos: "sequencial, ataRegistroPreco(numeroAta, dataAta), fundamentoLegal(ano, lei, artigo, inciso), numeroProcesso, anoProcesso, dataAssinatura, dataInicioVigencia,id")  
      
      percorrer (dadosContratacoes) { itemContratacoes ->
        contratacaoId = itemContratacoes?.id?:0
        fundamentoLegal = "Lei ${itemContratacoes.fundamentoLegal.lei?:""}/${itemContratacoes.fundamentoLegal.ano.toString().subTexto(2,2)?:""} Art.${itemContratacoes.fundamentoLegal.artigo?:""} ${itemContratacoes.fundamentoLegal.inciso?:""}"
        dataContrato = itemContratacoes.dataAssinatura.formatar("dd/MM/yyyy")?:"";
        if(itemContratacoes.ataRegistroPreco.numeroAta && itemContratacoes.ataRegistroPreco.numeroAta != 0) {numeroAnoAta = "$itemContratacoes.ataRegistroPreco.numeroAta/${itemContratacoes.ataRegistroPreco.dataAta.ano()}"}
        
      }  
    }    
    
    def criterioFonte = sequencialAditivo > 0 ? "contratacao.id = $contratacaoId and sequencial = ${sequencialAditivo}" : "contratacao.id = $contratacaoId"
    fonteAditivos = Dados.contratos.v1.contratacoes.aditivos;
    dadosAditivos = fonteAditivos.busca(criterio: criterioFonte,campos: "sequencial, dataAditivo")
    percorrer (dadosAditivos) { itemAditivos ->      
      numeroAditivo = itemAditivos.sequencial;
      dataAditivo   = itemAditivos.dataAditivo.formatar("dd/MM/yyyy");        
      parar()
    }
    
    fonteApostilamentos = Dados.contratos.v1.contratacoes.apostilamentos;
    dadosApostilamentos = fonteApostilamentos.busca(criterio: "id = $contratacaoId",campos: "sequencial, dataApostilamento")
    
    percorrer (dadosApostilamentos) { itemApostilamentos ->
      numeroApostilamento = itemApostilamentos.sequencial;
      dataApostilamento   = itemApostilamentos.dataApostilamento.formatar("dd/MM/yyyy");
    }    
    
    valorTotalPago = 0.0;
    existeOP = "false"
    // DADOS DO PAGAMENTO 
    chave = [id: ""+empenhos.id];
    
    listaPagamentosEmpenhos = []
    
    if(tipoEmpenho == "ORDINARIO"){
      if(mapaPagamentos[chave]){
        existeOP = "true"
        listaPagamentosEmpenhos = mapaPagamentos[chave].listaDadosPagamentos;
        if(listaPagamentosEmpenhos.size() != 0){
          percorrer(listaPagamentosEmpenhos){ valor -> 
            valorTotalPago = valorTotalPago + valor.valorLiquidoPago
          }
        }
      }
    }
    // DADOS DAS RETENÇÕES
    chave = [id: ""+empenhos.id]; 
    
    valorTotalRetencao = 0.0;
    se(mapaRetencoes[chave]){
      valorTotalRetencao  = mapaRetencoes[chave].valorTotalRetencoes
    }
    
    valorTotalAPagar = (valorEmpenho - (valorTotalPago + valorTotalRetencao));
    
    def linha = [
      tipoEmpenho : tipoEmpenho,
      numeroOrgao : numeroOrgao,
      descricaoOrgao : descricaoOrgao,
      numeroUnidade : numeroUnidade,
      descricaoUnidade : descricaoUnidade,
      numeroFuncional : numeroFuncional,
      descricaoFuncional : descricaoFuncional,
      numeroProjAtiv : numeroProjAtiv,
      descricaoProjAtiv : descricaoProjAtiv,
      numeroDespesa : numeroDespesa,
      numeroNaturezaDespesa : numeroNaturezaDespesa,
      descricaoNaturezaDespesa : descricaoNaturezaDespesa,
      numeroRecurso : numeroRecurso,
      descricaoRecurso : descricaoRecurso,
      numeroEmpenho : numeroEmpenho,
      numeroCadastroEmpenho : numeroCadastroEmpenho,
      valorEmpenho : valorEmpenho,
      totalComplemento : vlComplemento,
      valorAnulacaoEmpenho : valorAnulacaoEmpenho,
      totalA : totalA,
      dataEmpenho : dataEmpenho,
      valorEmpenho : valorEmpenho,
      valorAnulacaoEmpenho : valorAnulacaoEmpenho,
      valorEmpenhosAnteriores : valorEmpenhosAnteriores,
      totalB : totalB,
      totalAB : totalAB,
      nomeCredor : nomeCredor,
      enderecoCredor : enderecoCredor,
      cpfCnpjCredor : cpfCnpjCredor,
      cidadeCredor : cidadeCredor,
      ufCredor : ufCredor,
      banco :banco,
      agencia : agencia,
      conta : conta,
      tipoConta : tipoConta,
      telefone : telefone,
      inscricaoEstadualCredor : inscricaoEstadualCredor,
      especificacaoEmpenho : especificacaoEmpenho,
      fonteRecursoEmpenho : fonteRecursoEmpenho,
      valorGeral : valorGeral,
      fundamentoLegal : fundamentoLegal,
      modalidadeLicitacao : modalidadeLicitacao,
      contrato : contrato,
      numeroContrato : numeroContrato?:"",
      numeroAnoContrato : numeroAnoContrato,
      numeroAnoAta : numeroAnoAta,
      dataHomologacao : dataHomologacao,
      dataContrato : dataContrato,
      listaAssinaturas : listaAssinaturas,
      valorDotacao : valorDotacao,
      valorDotacaoAtualizada : valorDotacaoAtualizada,
      listaPagamentosEmpenhos : listaPagamentosEmpenhos,
      valorTotalPago : valorTotalPago,
      valorTotalAPagar : valorTotalAPagar,
      existeOP : existeOP,
      totalGeralEmpenho : totalGeralEmpenho,
      siaficIdentificacao : siaficIdentificacao,
      numeroSolicitacaoFornecimento : numeroSolicitacaoFornecimento,
      categoria : categoria,
      dataRegistro : dataEmpenho,
      numeroAditivo : numeroAditivo,
      dataAditivo : dataAditivo,
      numeroApostilamento : numeroApostilamento,
      dataApostilamento : dataApostilamento
    ]    
    
    if(ehCadastro || p_assinatura != nulo){
      utilitarios.defineAssinatura(linha, ordemAcertividadeAssinatura, mostraLog)
    }
    //imprimir "linha: " + JSON.escrever(linha)
    fonte.inserirLinha(linha); 
  }
}

return fonte