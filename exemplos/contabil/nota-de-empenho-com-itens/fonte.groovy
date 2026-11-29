
// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
listaAssinaturas = []
// criando esquema
esquema = [
  listaitens: Esquema.lista(
    Esquema.objeto([
      numero : Esquema.caracter,
      descricao : Esquema.caracter,
      quantidade : Esquema.caracter,
      vlrunitario: Esquema.numero,
      vlrtotal : Esquema.numero
    ])),
  despNumero : Esquema.caracter,
  despDesc : Esquema.caracter,
  tipoEmpenho : Esquema.caracter,
  sf			: Esquema.caracter,
  numeroOrgao : Esquema.caracter,
  descricaoOrgao : Esquema.caracter,
  numeroUnidade : Esquema.caracter,
  descricaoUnidade : Esquema.caracter,
  numeroFuncional : Esquema.caracter,
  descricaoFuncional : Esquema.caracter,
  numeroProjAtiv : Esquema.caracter,
  descricaoProjAtiv : Esquema.caracter,
  numeroNaturezaDespesa : Esquema.caracter,
  descricaoNaturezaDespesa : Esquema.caracter,
  numeroRecurso : Esquema.caracter,
  descricaoRecurso : Esquema.caracter,
  totalA : Esquema.numero,
  numeroEmpenho : Esquema.caracter,
  dataEmpenho : Esquema.data,
  valorEmpenho : Esquema.numero,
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
  valorDotacao : Esquema.numero,
  valorDotacaoAtualizada : Esquema.numero,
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
  totalGeralEmpenho : Esquema.numero
];


// criando fonte dinamica
fonte = Dados.dinamico.v2.novo(esquema);

// acessando os dados do parâmetro
listaIdsEmpenhos = parametros.id.selecionados.valor;
numerosEmpenhos = parametros.numerosEmpenhos?.selecionados?.valor?:nulo;
p_assinatura = parametros.assinatura?.valor?:nulo;
/*Parametros do Relatório*/
exercicio = parametros.p_exercicio?.valor?:nulo;
entidade  = parametros.p_entidade?.valor?:nulo; //parametros.entidade.valor?:nulo;
dataInicial = parametros.dataInicial?.valor?:nulo;
dataFinal = parametros.dataFinal?.valor?:nulo;
listaIdsDespesas= [];

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = true;

if(mostraLog){
  imprimir "-----INICIO DOS PARAMETROS-----"
  imprimir "listaIdsEmpenhos: $listaIdsEmpenhos | numerosEmpenhos: $numerosEmpenhos | p_assinatura: $p_assinatura | exercicio: $exercicio | entidade: $entidade | dataInicial: $dataInicial | dataFinal: $dataFinal"
  imprimir "-----FIM DOS PARAMETROS-----"
}

if(numerosEmpenhos == nulo && ((dataInicial == null || dataInicial == nulo) || (dataFinal == null || dataFinal == nulo)) && Integer.valueOf(listaIdsEmpenhos[0]) == 0 ) {
  suspender("Para emissão deste relatório deve ser informado um intervalo de datas ou o número de um ou mais empenhos!");
}


ehValido = true;
ehAmbienteSistema = true;
// vamos criar o criterio com base nessa condição.
if(Integer.valueOf(listaIdsEmpenhos[0]) == 0){
  ehAmbienteSistema = false; // informo se a nota  é de ambiente do sistema ou não.
  // verifica se os parâmeros estão preenchidos.
  
  if(((numerosEmpenhos == nulo && exercicio == nulo) && ((dataInicial == null || dataInicial == nulo) || (dataFinal == null || dataFinal == nulo))) || entidade == nulo ){
    
    ehValido = false;
    
  }
  
}else{
  listaIdsEmpenhos = listaIdsEmpenhos.join(",");
}

if(mostraLog){ imprimir "ehValido: $ehValido | ehAmbienteSistema: $ehAmbienteSistema" }

/*
CRIANDO A CHAMADA DE LIQUIDACOES
*/
se(ehValido){
  
  fonteEmpenhos = Dados.contabilidade.v1.empenhos  
  camposEmpenhos  = "entidade.id,entidade.nome,exercicio.ano,";
  camposEmpenhos += "exercicio.ano,";
  camposEmpenhos += "id,valor,data,tipo,identificador,especificacao,";
  camposEmpenhos += "numeroCadastro.numero,"
  camposEmpenhos += "natureza(numero,descricao),";
  camposEmpenhos += "despesa.id, despesa.numero,"
  camposEmpenhos += "despesa.programa(numero,descricao),"
  camposEmpenhos += "despesa.acao(numero,descricao),"
  camposEmpenhos += "despesa.organograma(numero,descricao),";
  camposEmpenhos += "despesa.organograma.organogramaPai(numero,descricao), processoAdministrativo.contrato.anoContratacao,processoAdministrativo.contrato.numeroSolicitacaoFornecimento,processoAdministrativo.contrato.anoSolicitacaoFornecimento,"
  camposEmpenhos += "despesa.funcao(numero,descricao),"
  camposEmpenhos += "despesa.subfuncao(numero,descricao),";
  camposEmpenhos += "recursoVinculo.recurso(numero,descricao,tipo),";
  camposEmpenhos += "credor(id,nome,tipo,inscricaoEstadual),"
  camposEmpenhos += "credor.credorFisica.pessoaFisica(rg,cpf),"
  camposEmpenhos += "credor.credorJuridica.pessoaJuridica.cnpj,";
  camposEmpenhos += "precatorio.credor(id,nome,tipo,inscricaoEstadual),"
  camposEmpenhos += "precatorio.credor.credorFisica.pessoaFisica(rg,cpf),"
  camposEmpenhos += "precatorio.credor.credorJuridica.pessoaJuridica.cnpj,contrato.numeroSolicitacaoFornecimento,";
  camposEmpenhos += "divida.credor(id,nome,tipo,inscricaoEstadual),contrato.anoSolicitacaoFornecimento,"
  camposEmpenhos += "divida.credor.credorFisica.pessoaFisica(rg,cpf),"
  camposEmpenhos += "divida.credor.credorJuridica.pessoaJuridica.cnpj,"
  camposEmpenhos += "diaria.credor(id,nome,tipo,inscricaoEstadual),"
  camposEmpenhos += "diaria.credor.credorFisica.pessoaFisica(rg,cpf),processoAdministrativo.contrato.anoSolicitacaoFornecimento,"
  camposEmpenhos += "diaria.credor.credorJuridica.pessoaJuridica.cnpj,processoAdministrativo.contrato.numeroSolicitacaoFornecimento,";
  camposEmpenhos += "processoAdministrativo(id,processoId,numeroProcesso,anoProcesso,formaContratacao,numeroContratacao,numeroChamadaPublicaContratacao,anoContratacao,tipoContratacao,modalidade),";
  camposEmpenhos += "processoAdministrativo.contrato(id, contratacaoId, numeroContratacao,anoContratacao),";
  camposEmpenhos += "contrato(id,contratacaoId,numeroContratacao,anoContratacao,codigoObra,descricaoObra,idTipoObjeto,tipoObjeto,descricaoTipoObjeto)";
  
  if(dataInicial != null || dataInicial != nulo){
    dataInicial = dataInicial.format("yyyy-MM-dd")
  }
  if(dataFinal != null || dataFinal != nulo){
    dataFinal = dataFinal.format("yyyy-MM-dd")
  }
  
  if(mostraLog){ imprimir "dataInicial: $dataInicial | dataFinal: $dataFinal" }
  
  if(Integer.valueOf(listaIdsEmpenhos[0]) == 0){
    
    if(numerosEmpenhos != nulo){
      
      numerosEmpenhos = utilitarios.numeracaoDocumentosLotes(numerosEmpenhos);  
      criterioEmpenhos = "$numerosEmpenhos and exercicio.ano = $exercicio and entidade.id in ($entidade)";     
      
    }else{
      criterioEmpenhos = "entidade.id in($entidade) and (data >= $dataInicial and data <= $dataFinal)"
    }
    
  }else{
    criterioEmpenhos = "id in ($listaIdsEmpenhos)";
  }
  
  if(mostraLog){
    imprimir "camposEmpenhos: $camposEmpenhos"
    imprimir "criterioEmpenhos: $criterioEmpenhos"
  }
  
  listaIdsEmpenhosAux = [] ;
  listaIdsDespesasAux = [] ;
  exercicioAux = "";
  entidadeAux = "";
  
  fonteEmpenhos = fonteEmpenhos.busca(campos: camposEmpenhos,
                                      criterio: criterioEmpenhos);
  // pegando todos os ids de liquidações com base nos numeros informados no parâmetros numero da liquidação
  percorrer(fonteEmpenhos){   
    listaIdsEmpenhosAux   << item.id;
    listaIdsDespesasAux << item.despesa.id
    exercicioAux = item.exercicio.ano
    entidadeAux = item.entidade.id;
  }
  
  listaIdsEmpenhosAux   = listaIdsEmpenhosAux.unique();
  listaIdsDespesasAux =  listaIdsDespesasAux.unique(); 
  if(listaIdsEmpenhosAux.size() < 1){
    suspender "Empenho selecionado invalido!"
  }
  listaIdsEmpenhosAux = listaIdsEmpenhosAux.join(",");
  listaIdsDespesasAux = listaIdsDespesasAux.join(",");
  
  // imprimir listaIdsEmpenhos ;  
  // imprimir listaIdsDespesas ;
  // imprimir criterioEmpenhos ;
  
  /*
FIM DA CRIAÇÃO;
*/
  
  /*
CAMPOS PARA O RELATÓRIO
*/
  // CAMPOS AUXILIARES 
  idCredor = "";
  
  // PRIMEIRO BLOCO DE INFORMAÇÕES
  despNumero = "";
  despDesc = "";
  tipoEmpenho = "";
  numeroOrgao = "";
  descricaoOrgao   = "";
  numeroUnidade    = "";
  descricaoUnidade = "";
  numeroFuncional  = "";
  descricaoFuncional = "";
  numeroProjAtiv     = "";
  descricaoProjAtiv  = "";
  numeroNaturezaDespesa    = "";
  descricaoNaturezaDespesa = "";
  numeroRecurso    = "";
  descricaoRecurso = "";
  
  // SEGUNDO BLOCO DE INFORMAÇÕES
  numeroEmpenho = "";
  valorEmpenho  = 0.0;
  valorAnulacaoEmpenho = 0.0;
  totalA = 0.0;
  
  numeroEmpenho = "";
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
  
  /*
FIM
*/
  totalAnulacao = 0.0;
  mapaAnulacaoEmpenho = [:];
  
  /*
BUSCANDO DADOS DAS ANULAÇÕES
*/
  
  if(mostraLog){
    imprimir "listaIdsEmpenhosAux: " + listaIdsEmpenhosAux
    imprimir listaIdsEmpenhosAux.size()
    imprimir "---------------------------------------"
  }
  
  if(listaIdsEmpenhosAux.size() > 0){
    // ANULAÇÃO DE EMPENHO
    fonteAnulacaoEmpenho    = Dados.contabilidade.v1.anulacoes.empenhos;
    camposAnulacaoEmpenho   = "anulacao.valor,empenho.id,estadoCadastro.prontoOuEmConversao";
    criterioAnulacaoEmpenho = "empenho.id in ($listaIdsEmpenhosAux) and estadoCadastro.prontoOuEmConversao = true"
    fonteAnulacaoEmpenho = fonteAnulacaoEmpenho.busca(campos:camposAnulacaoEmpenho,criterio:criterioAnulacaoEmpenho);
    // percorrendo a fonte de anulações
    percorrer(fonteAnulacaoEmpenho){ anulaEmpenhos -> 
      chave = [id: ""+anulaEmpenhos.empenho.id];
      
      //  imprimir "chave anulaEmpenhos: $chave"
      //  imprimir "valor anulaEmpenhos: $anulaEmpenhos.anulacao.valor"
      
      se(mapaAnulacaoEmpenho[chave]){
        mapaAnulacaoEmpenho[chave] << [
          totalAnulacao : mapaAnulacaoEmpenho[chave].totalAnulacao + Numeros.arredonda(anulaEmpenhos.anulacao.valor,2)
        ]
      }senao{
        mapaAnulacaoEmpenho[chave] = [
          totalAnulacao : anulaEmpenhos.anulacao.valor
        ]
      }
    } // FIM DA ANULAÇÃO DE EMPENHO
    
    // pegando os parametros orçamentários do exercicio
    configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicioAux);
    
    // pegando os ids das configurações do exercicio retornada pelo componente anterior
    idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
      idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
        idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
          
          // pegando as formatações das mascaras de configurações do sistema
          marcaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
    marcaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
    marcaraRecurso         = utilitarios.formatacaoMascara(idRecurso);
    
    
    
    /*
FIM DOS COMPONENTES
*/
    
    /*
PEGANDO DADOS PARA ASSINTURA
*/
    
    //@CON-25163: Adicionada condição para buscar configuração de assinatura apenas quando relatório for emitido pelo ambiente
    if(p_assinatura == nulo && ehAmbienteSistema == true){
      // primeiro tentamos achar uma assinatura que atenda as condições abaixo
      percorrer(Dados.contabilidade.v1.assinatura.busca(campos:"grupoConfiguracaoAssinatura.descricao,grupoConfiguracaoAssinatura.id",criterio:"entidade.id = $entidadeAux")){
        // pega a primeira assinatura que ele achar para essa entidade;
        se(p_assinatura == nulo ){p_assinatura = item.grupoConfiguracaoAssinatura.id}
        // tenta achar alguma configuração com descrição de notas
        se(item.grupoConfiguracaoAssinatura.descricao.expressao(~/Emp/).encontrouPadrao() == true || 
           item.grupoConfiguracaoAssinatura.descricao.expressao(~/EMP/).encontrouPadrao() == true){
          p_assinatura = item.grupoConfiguracaoAssinatura.id;
        }
      }
    }
    // buscar a assinatura de
    listaAssinaturas = [];
    
    
    //@CON-25163: Adicionada condição para buscar fonte de assinatura, somente quando tiver sido informada ou encontrar padrão pelo ambiente
    if(p_assinatura){
      criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $p_assinatura and entidade.id = $entidadeAux";
      
      if(mostraLog){ imprimir "CRITERIO ASSINANTES >>> " + criteriosAssinantes; }
      
      fonteAssinaturas = Dados.contabilidade.v1.assinatura;
      camposAssinatura = "grupoConfiguracaoAssinatura(id,descricao),assinante(id,nome,cpfFormatado,funcao,complemento)"
      ordenacaoAssinatura = "assinante.ordem asc"
      fonteAssinaturas = fonteAssinaturas.busca(campos:camposAssinatura,
                                                criterio: criteriosAssinantes,
                                                ordenacao: ordenacaoAssinatura);
      listaAssinaturas = [] 
      nome = "";
      cpf = "";
      funcao = "";
      complemento = "";
      
      percorrer(fonteAssinaturas){ assinatura ->
        
        if(mostraLog){ imprimir "assinatura: $assinatura" }
        
        nome = assinatura.assinante.nome;
        cpf =  assinatura.assinante.cpfFormatado;
        funcao = assinatura.assinante.funcao;
        complemento =  assinatura.assinante.complemento;
        
        if(mostraLog){ imprimir "NOME: $nome -> CPF: $cpf -> FUNCAO: $funcao -> COMPLEMENTO: $complemento" }
        
        listaAssinaturas << [
          nome: assinatura.assinante.nome,
          cpf: assinatura.assinante.cpfFormatado,
          funcao: assinatura.assinante.funcao, 
          complemento: assinatura.assinante.complemento
        ];
      }
      
    }
    
    if(mostraLog){ imprimir "listaAssinaturas: " + listaAssinaturas }
    
    
    // DADOS DA SUPLEMENTAÇÃO 
    
    criterioDotacao = "despesa.id in ($listaIdsDespesasAux) and tipoRegistro = 'ORCAMENTO' ";
    camposDotacao = "valorPrevisto,valorAlteracao,despesa.id";
    fonteDotacao = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;
    fonteDotacao = fonteDotacao.busca(campos:camposDotacao , criterio:criterioDotacao);
    mapaDotacao = [:]
    
    percorrer(fonteDotacao){ dotacao -> 
      chave = [id: ""+dotacao.despesa.id];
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
    
    // DADOS DO PAGAMENTO
    
    mapaPagamentos = [:]
    fontePagamento = Dados.contabilidade.v1.pagamentosEmpenhos
    camposPagamento ="numeroCadastro.numero,empenho.id,valorTotalPagamento,valorTotalRetencao,"
    camposPagamento +="baixa.contaBancariaCredor.id.contaId,baixa.contaBancariaCredor.conta(numero,digito),baixa.contaBancariaCredor.conta.banco(numeroBanco,nome),"
    camposPagamento +="baixa.contaBancariaEntidade.id,baixa.contaBancariaEntidade.conta(numero,digito),baixa.contaBancariaEntidade.conta.banco(numeroBanco,nome)"
    
    criterioPagamento = "empenho.id in ($listaIdsEmpenhosAux)";
    
    fontePagamento = fontePagamento.busca(campos: camposPagamento,criterio: criterioPagamento)
    
    percorrer(fontePagamento){ p -> 
      
      listaAux = [];
      
      numeroPagamento = p.numeroCadastro.numero;
      valorPago = p.valorTotalPagamento;
      valorRetido = p.valorTotalRetencao;
      valorLiquidoPago = (p.valorTotalPagamento  - p.valorTotalRetencao);
      contaBanco = "";
      
      se(p.baixa.contaBancariaCredor.id.contaId != 0){
        contaBanco =  p.baixa.contaBancariaCredor.conta.banco.numeroBanco;
        contaBanco +=  " - " + p.baixa.contaBancariaCredor.conta.banco.nome;
        contaBanco +=  " / " + p.baixa.contaBancariaCredor.conta.numero;
        contaBanco +=  " - " + p.baixa.contaBancariaCredor.conta.digito;
      }senao{
        contaBanco =  p.baixa.contaBancariaEntidade.conta.banco.numeroBanco;
        contaBanco +=  " - " + p.baixa.contaBancariaEntidade.conta.banco.nome;
        contaBanco +=  " / " + p.baixa.contaBancariaEntidade.conta.numero;
        contaBanco +=  " - " + p.baixa.contaBancariaEntidade.conta.digito;
      }
      
      chave = [ id : ""+p.empenho.id];
      se(mapaPagamentos[chave]){
        listaAux = mapaPagamentos[chave].listaDadosPagamentos;
        listaAux << [ 
          numeroPagamento : numeroPagamento,
          contaBanco : contaBanco,
          valorPago : valorPago, 
          valorRetido : valorRetido, 
          valorLiquidoPago : valorLiquidoPago
        ];
        mapaPagamentos[chave] = [
          listaDadosPagamentos : listaAux,
          valorTotalPago : mapaPagamentos[chave].valorTotalPago + valorLiquidoPago
        ]
      }senao{
        listaAux << [ 
          numeroPagamento : numeroPagamento,
          contaBanco : contaBanco,
          valorPago : valorPago, 
          valorRetido : valorRetido, 
          valorLiquidoPago : valorLiquidoPago
        ];
        mapaPagamentos[chave] = [
          listaDadosPagamentos : listaAux,
          valorTotalPago : valorLiquidoPago
        ] 
      }
      //se(indice == 10){parar()}
    }
    
    // DADOS DAS RETENÇÕES
    fonteRetencoes = Dados.contabilidade.v1.retencoes.liquidacoes
    camposRetencoes = "retencaoVinculo.valor,liquidacao.empenho.id";
    criterioRetencoes = "liquidacao.empenho.id in ($listaIdsEmpenhosAux)";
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
  
  // DADOS DO EMPENHO
  
  percorrer(fonteEmpenhos){ empenhos -> 
    
    // VERIFICANDO SEGUNDO O IDENTIFICADOR DO EMPENHO, QUAL ARVORE EU TENHO QUE ACESSAR PARA PEGAR OS DADOS DO CREDOR
    idCredor = "";
    se(empenhos.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA"]){
      idCredor   = empenhos.credor.id;
      nomeCredor = empenhos.credor.nome;
      se(empenhos.credor.tipo == "FISICA"){ cpfCnpjCredor = empenhos.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); }senao{ cpfCnpjCredor = empenhos.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}
    }senao{
      se(empenhos.identificador in ["DIARIA"]){
        idCredor   = empenhos.diaria.credor.id;
        nomeCredor = empenhos.diaria.credor.nome;
        se(empenhos.diaria.credor.tipo == "FISICA"){ cpfCnpjCredor = empenhos.diaria.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); }senao{ cpfCnpjCredor = empenhos.diaria.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}   
      }senao{
        se(empenhos.identificador in ["PRECATORIO"]){
          idCredor   = empenhos.precatorio.credor.id;
          nomeCredor = empenhos.precatorio.credor.nome;
          se(empenhos.precatorio.credor.tipo == "FISICA"){ cpfCnpjCredor = empenhos.precatorio.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); }senao{ cpfCnpjCredor = empenhos.precatorio.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}   
        }senao{
          se(empenhos.identificador in ["DIVIDA"]){
            idCredor   = empenhos.divida.credor.id;
            nomeCredor = empenhos.divida.credor.nome;
            se(empenhos.divida.credor.tipo == "FISICA"){ cpfCnpjCredor = empenhos.divida.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);}senao{ cpfCnpjCredor = empenhos.divida.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}          
          }
        }
      }
    }
    
    // imprimir empenhos
    // parar();
    
    // PRIMEIRO BLOCO DE INFORMAÇÕES
    despNumero = empenhos.despesa.numero;
    imprimir "--------------------------------" + despNumero
    despDesc = empenhos.despesa.acao.descricao;
    tipoEmpenho = empenhos.tipo;
    numeroOrgao = utilitarios.formatarCampo(marcaraOrganograma,empenhos.despesa.organograma.organogramaPai.numero);
    descricaoOrgao = empenhos.despesa.organograma.organogramaPai.descricao.maiusculo;
    numeroUnidade  = utilitarios.formatarCampo(marcaraOrganograma,empenhos.despesa.organograma.numero);
    descricaoUnidade = empenhos.despesa.organograma.descricao.maiusculo;
    numeroFuncional  =  empenhos.despesa.funcao.numero + "."  + empenhos.despesa.subfuncao.numero + "." + empenhos.despesa.programa.numero;
    descricaoFuncional = empenhos.despesa.programa.descricao;
    numeroProjAtiv     = empenhos.despesa.acao.numero;
    descricaoProjAtiv  = empenhos.despesa.acao.descricao.maiusculo;
    numeroNaturezaDespesa    = utilitarios.formatarCampo(marcaraNaturezaDespesa,empenhos.natureza.numero);
    descricaoNaturezaDespesa = empenhos.natureza.descricao.maiusculo;
    numeroRecurso    = utilitarios.formatarCampo(marcaraRecurso,empenhos.recursoVinculo.recurso.numero);
    descricaoRecurso = empenhos.recursoVinculo.recurso.descricao.maiusculo;
    valorDotacao = 0.0; 
    valorDotacaoAtualizada = 0.0;
    sf = ""
    sfNumero = empenhos?.processoAdministrativo?.contrato?.numeroSolicitacaoFornecimento?:"" 
    sfAno = empenhos?.processoAdministrativo?.contrato?.anoSolicitacaoFornecimento?:""    
    if(sfNumero.toString().length() > 0){
      sf = sfNumero.toString() + "/" + sfAno.toString()
    }
    
    // SEGUNDO BLOCO DE INFORMAÇÕES
    numeroEmpenho = (empenhos.numeroCadastro.numero + "/" + empenhos.exercicio.ano);
    valorEmpenho  = Numeros.arredonda(empenhos.valor,2);
    chave = [id: ""+empenhos.id]
    se(mapaAnulacaoEmpenho[chave]){
      valorAnulacaoEmpenho = mapaAnulacaoEmpenho[chave].totalAnulacao;  // acha os valores das anluações de empenho do mapa 
    }senao{
      valorAnulacaoEmpenho = 0.0;
    }
    
    numeroEmpenhos = (empenhos.numeroCadastro.numero + "/" + empenhos.exercicio.ano);
    dataEmpenho   = empenhos.data;
    valorEmpenhosAnteriores = 0.0;
    // pegando os valores dos empenhos anteriores
    dataEmpAux = empenhos.data.formatar('yyyy-MM-dd');
    fonteMovEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho
    camposMovEmpenho = "empenho(id,data),empenho.despesa.id,valorEmpenhadoBruto,valorEmpenhadoAnulado"
    criterioMovEmpenho = "tipoRegistro = 'EMPENHO' and despesa.id = $empenhos.despesa.id and empenho.numero < $empenhos.numeroCadastro.numero"
    fonteMovEmpenho = fonteMovEmpenho.busca(campos: camposMovEmpenho, criterio: criterioMovEmpenho)
    // percorrendo para pegar os valores dos empenhos anteriores.
    percorrer(fonteMovEmpenho){ mov -> 
      valorEmpenhosAnteriores = valorEmpenhosAnteriores + (mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado)  ;
    }
    // fim dos valores dos empenhos anteriores 
    
    valorEmpenhos = Numeros.arredonda(empenhos.valor,2);
    chave = [id: ""+empenhos.despesa.id];
    // valor da dotacao
    se(mapaDotacao[chave]){
      valorDotacao = mapaDotacao[chave].valorDotacao;
      valorDotacaoAtualizada = mapaDotacao[chave].valorAtualizado;
    }
    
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
      //imprimir camposEndereco;
      //imprimir criterioEndereco;
      
      fonteEndereco = fonteEndereco.busca(campos:camposEndereco,criterio: criterioEndereco);
      percorrer(fonteEndereco){ enderecos ->
        enderecoCredor = (enderecos.logradouro.nome + " - " + enderecos.numero);
        cidadeCredor   = enderecos.municipio.nome;
        ufCredor       = enderecos.municipio.estado.uf;
        //enderecos.logradouro.cep;
        //enderecos.municipio.estado.nome;
        parar();
      } 
      
      
      fonteContaCredor    = Dados.contabilidade.v1.contasBancariasCredores;
      camposContaCredor   = "padrao,conta(numero,digito,tipo),conta.banco(numeroBanco,nome),conta.agencia(numeroAgencia,digitoAgencia,nome)"
      criterioContaCredor = "credor.id = $idCredor and padrao = true"
      //imprimir camposContaCredor;
      //imprimir criterioContaCredor;
      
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
      
      fonteTelefoneCredor    = Dados.contabilidade.v1.telefones;
      camposTelefoneCredor   = "tipo,numero,principal,credor.id"
      criterioTelefoneCredor = "credor.id = $idCredor and (principal = true or principal is null)"
      
      //imprimir "criterioTelefoneCredor: $criterioTelefoneCredor"
      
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
      
    } // FIM TERCEIRO BLOCO DE INFORMACOES
    
    // QUARTO BLOCO DE INFORMAÇÕES
    especificacaoEmpenho = empenhos.especificacao;
    se(empenhos.recursoVinculo.recurso.tipo == "ORDINARIO"){
      fonteRecursoEmpenho = "Ordinário"
    }senao{
      fonteRecursoEmpenho = "Vinculado"
    }
    
    
    // DADOS DO CONTRATOS
    imprimir "empenhos.identificador: ${empenhos.identificador}"
    
    fundamentoLegal = ""
    if (empenhos.identificador == "PROCESSO") {
      imprimir "É PROCESSO"
      imprimir empenhos.processoAdministrativo
      if (empenhos.processoAdministrativo.contrato.numeroContratacao) {
        pNumeroProc = empenhos.processoAdministrativo.numeroProcesso
        pAnoProc = empenhos.processoAdministrativo.anoProcesso
        pNumeroContratacao = empenhos.processoAdministrativo.contrato.numeroContratacao
        pAnoContratacao = empenhos.processoAdministrativo.contrato.anoContratacao
        pCriterioFundamento = "numeroProcesso = $pNumeroProc and anoProcesso = $pAnoProc and numeroTermo = $pNumeroContratacao and ano = $pAnoContratacao"
        fundamentoLegal = getFundamento(pCriterioFundamento)
      }
      
    } else if (empenhos.identificador == "CONTRATO") {
      
      pNumeroContratacao = empenhos.contrato.numeroContratacao
      pAnoContratacao = empenhos.contrato.anoContratacao
      pCriterioFundamento = "numeroTermo = $pNumeroContratacao and ano = $pAnoContratacao"
      fundamentoLegal = getFundamento(pCriterioFundamento)
      
    } 
    

    contrato = empenhos.processoAdministrativo.numeroContratacao + "/" + empenhos.processoAdministrativo.anoContratacao;
    se(contrato == "0/0"){contrato = "";}
    modalidadeLicitacao = empenhos.processoAdministrativo.modalidade;
    numeroContrato      = empenhos.processoAdministrativo.numeroProcesso  + "/" + empenhos.processoAdministrativo.anoProcesso;
    se(numeroContrato == "0/0"){numeroContrato = "";}
    
    numeroAnoContrato = empenhos.processoAdministrativo.contrato.numeroContratacao  + "/" + empenhos.processoAdministrativo.contrato.anoContratacao;
    se(numeroAnoContrato == "0/0"){numeroAnoContrato = "";}
    
    if(sf.tamanho() < 3){
      filtroIntegracoesContabeisDados = "interacaoContratoContabil.numeroEmpenho = $empenhos.numeroCadastro.numero "     
      Dados.contratos.v1.integracoesContabeisDados.busca(campos:"interacaoContabilidade.solicitacaoFornecimento.parametroExercicio.exercicio,interacaoContabilidade.contratacao.ano,interacaoContratoContabil.empenhoContabilidade.anoEmpenho,interacaoContabilidade(solicitacaoFornecimento(numero, dataSolicitacao, contratacao(numeroProcesso, anoProcesso, ano))), interacaoContratoContabil(entidade(id), empenhoContabilidade(numeroEmpenho), interacaoContabilidade(solicitacaoFornecimento(numero, dataSolicitacao, contratacao(ano, anoProcesso, numeroProcesso))))",criterio: filtroIntegracoesContabeisDados).each{item->
        imprimir item
        imprimir "${item.interacaoContratoContabil.entidade.id} == ${empenhos.entidade.id} && ${item.interacaoContabilidade.solicitacaoFornecimento.parametroExercicio.exercicio} == ${empenhos.exercicio.ano.toInteger()}"
        if(item.interacaoContratoContabil.entidade.id == empenhos.entidade.id && item.interacaoContabilidade.solicitacaoFornecimento.parametroExercicio.exercicio == empenhos.exercicio.ano.toInteger()){
          //if(item.interacaoContratoContabil.empenhoContabilidade.anoEmpenho = empenhos)
          sfNumero = item?.interacaoContratoContabil?.interacaoContabilidade?.solicitacaoFornecimento?.numero?:"" 
          imprimir "item.interacaoContabilidade.solicitacaoFornecimento.numero: $item.interacaoContabilidade.solicitacaoFornecimento.numero"
          imprimir "item.interacaoContabilidade.solicitacaoFornecimento.dataSolicitacao: $item.interacaoContabilidade.solicitacaoFornecimento.dataSolicitacao"            
          imprimir "item.interacaoContratoContabil.interacaoContabilidade.solicitacaoFornecimento.numero: $item.interacaoContratoContabil.interacaoContabilidade.solicitacaoFornecimento.numero"
          imprimir "item.interacaoContratoContabil.interacaoContabilidade.solicitacaoFornecimento.dataSolicitacao: $item.interacaoContratoContabil.interacaoContabilidade.solicitacaoFornecimento.dataSolicitacao"
          sfAno = item.interacaoContabilidade.solicitacaoFornecimento.dataSolicitacao.formatar("yyyy")
          //sfAno = item?.interacaoContabilidade?.solicitacaoFornecimento?.contratacao?.ano?:item.interacaoContratoContabil.interacaoContabilidade.solicitacaoFornecimento.dataSolicitacao.formatar("yyyy")
          if(sfNumero.toString().length() > 0){
            sf = sfNumero.toString() + "/" + sfAno.toString()
          }
        }          
      }
 
    }
 
    
    

    
    valorTotalPago = 0.0;
    existeOP = "false"
    // DADOS DO PAGAMENTO 
    chave = [id: ""+empenhos.id]
    listaPagamentosEmpenhos = []
    
    if(tipoEmpenho == "ORDINARIO"){
      if(mapaPagamentos[chave]){
        existeOP = "true"
        //imprimir mapaPagamentos[chave]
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
    //------------------
    filtroEmpenhoItem = "empenho.id in ($listaIdsEmpenhosAux)"
    imprimir filtroEmpenhoItem
    listaitens=[]
    Dados.contabilidade.v1.empenhoItem.busca(criterio: filtroEmpenhoItem,campos: "empenho.numero,empenho.entidade.nome,numero, descricao, quantidade, valorUnitario, valorTotal").each{gg->
      listaitens<<[numero:gg.numero, descricao: gg.descricao, quantidade: gg.quantidade, vlrunitario: gg.valorUnitario, vlrtotal: gg.valorTotal]
      imprimir gg.empenho.entidade.nome
      imprimir gg.empenho.numero
    }
    
    
    listaAssinaturas << [
      nome: 'Encarregado do serviço',
      cpf: '',
      funcao: '',
      complemento: ''
    ]
    //--------------
    // inserindo linha dentro da fonte dinamica
    fonte.inserirLinha([
      despNumero : despNumero,
      despDesc : despDesc,
      sf:sf,
      listaitens:listaitens,
      tipoEmpenho : tipoEmpenho,
      numeroOrgao : numeroOrgao,
      descricaoOrgao : descricaoOrgao,
      numeroUnidade : numeroUnidade,
      descricaoUnidade : descricaoUnidade,
      numeroFuncional : numeroFuncional,
      descricaoFuncional : descricaoFuncional,
      numeroProjAtiv : numeroProjAtiv,
      descricaoProjAtiv : descricaoProjAtiv,
      numeroNaturezaDespesa : numeroNaturezaDespesa,
      descricaoNaturezaDespesa : descricaoNaturezaDespesa,
      numeroRecurso : numeroRecurso,
      descricaoRecurso : descricaoRecurso,
      numeroEmpenho : numeroEmpenho,
      valorEmpenho : valorEmpenho,
      valorAnulacaoEmpenho : valorAnulacaoEmpenho,
      totalA : totalA,
      numeroEmpenho : numeroEmpenho,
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
      numeroContrato : numeroContrato,
      numeroAnoContrato : numeroAnoContrato,
      listaAssinaturas : listaAssinaturas,
      valorDotacao : valorDotacao,
      valorDotacaoAtualizada : valorDotacaoAtualizada,
      listaPagamentosEmpenhos : listaPagamentosEmpenhos,
      valorTotalPago : valorTotalPago,
      valorTotalAPagar : valorTotalAPagar,
      existeOP : existeOP,
      totalGeralEmpenho : totalGeralEmpenho
    ]); 
  }
}

// retornar fonte de dados
retornar fonte

def getFundamento(pCriterio){
  fundamentoFormat = ""
  imprimir pCriterio
  dadosContratacoes = Dados.contratos.v1.contratacoes.busca(criterio: pCriterio,campos: "entidade(id), ano, numeroTermo, fundamentoLegal(ano, lei, artigo, inciso)").each{ itemContratacoes ->
    
    fundamento = itemContratacoes.fundamentoLegal
    fundamentoFormat = ""
    if(fundamento.lei){
      fundamentoFormat += "Lei $fundamento.lei"
      if(fundamento.ano){
        fundamentoFormat += "/$fundamento.ano"
      }
      if (fundamento.artigo) {
        fundamentoFormat += ", Art.$fundamento.artigo"
      }
      if (fundamento.inciso) {
        fundamentoFormat += ", $fundamento.inciso"
      }
    }
    imprimir "FUNDAMENTO LEGAL: " + fundamentoFormat
    
  }
  return fundamentoFormat
}