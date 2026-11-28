utilFiltro = Scripts.util_filtro_nivel_conteudo.importar();
utilitarios = Scripts.utilitarios_contabil_cloud.importar();

buscaParametros = { exercicio ->
  dadosParametros = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos: "exercicio.ano,estagioEfetivacaoRetencao, utilizaOrdemBaixa", criterio: "exercicio.ano = $exercicio")
  
  estagioEfetivacaoRetencao = 'P'
  utilizaOrdemBaixa = false
  
  for (parametroOrc in dadosParametros) {
    imprimir parametroOrc
    if (parametroOrc.estagioEfetivacaoRetencao == 'LIQUIDACAO') {
      estagioEfetivacaoRetencao = 'L'
    }
    utilizaOrdemBaixa = parametroOrc.utilizaOrdemBaixa
  }
  return [
    estagioEfetivacaoRetencao: estagioEfetivacaoRetencao,
    utilizaOrdemBaixa: utilizaOrdemBaixa
  ]
}

formatarCpfCnpj = { tipo,cnpjCpf -> 
  numeroFormatado = ""
  se(tipo == 'FISICA'){
    numeroFormatado += cnpjCpf.esquerda(3) + ".";
    numeroFormatado += cnpjCpf.subTexto(3,3) + ".";
    numeroFormatado += cnpjCpf.subTexto(6,3) + "-";
    numeroFormatado += cnpjCpf.subTexto(9,2) 
  }senao{
    numeroFormatado += cnpjCpf.esquerda(2) + ".";
    numeroFormatado += cnpjCpf.subTexto(2,3) + ".";
    numeroFormatado += cnpjCpf.subTexto(5,3) + "/";
    numeroFormatado += cnpjCpf.subTexto(8,4)  + "-";
    numeroFormatado += cnpjCpf.subTexto(12,2);
  }
  
  retornar numeroFormatado
}

retirarCaracteres = { texto -> 
  texto = texto.expressao(~/[à|á|ã]/).substituirPor("a")
  .expressao(~/[Á|Ã|À]/).substituirPor("A")
  .expressao(~/[é|ê]/).substituirPor("e")
  .expressao(~/[É|É]/).substituirPor("E")
  .expressao(~/[É|É]/).substituirPor("")
  .expressao(~/[í]/).substituirPor("i")  
  .expressao(~/[Í]/).substituirPor("I")  
  .expressao(~/[õ|ó|ô]/).substituirPor("o")  
  .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
  .expressao(~/[ü|ú]/).substituirPor("u")
  .expressao(~/[Ú|Ü]/).substituirPor("U")
  .expressao(~/[ç]/).substituirPor("c")
  .expressao(~/[Ç]/).substituirPor("C")
  .expressao(~/  /).substituirPor(" ")
  .expressao(~/[,|~\\n~\|~\/~\|-|_|*|.|!|@|#|$|%|¨|&|*|^|´|.|~|:|;|)|(|%|~\-|]/).substituirPor("");
  retornar texto
}

// funcaoGetAnoEmpenho
getAnoEmp = { entidade, anoSubEmpenho,idSubempenho -> 
  anoEmpenho = ""
  
  filtroSubempenhos = "entidade.id = $entidade and exercicio.ano = $anoSubEmpenho and id = $idSubempenho"
  anoEmpenho = Dados.contabilidade.v1.subempenhos.busca(criterio: filtroSubempenhos,campos: "empenho(exercicio(ano)),empenho.numero",primeiro: true).empenho.exercicio.ano;
  
  retornar anoEmpenho
}


// CRIANDO O ESQUEMA DA FONTE DE DADOS DINAMICA E CRIANDO A FONTE DINAMICA
esquema = [
  idPacote:                      Esquema.inteiro,
  idCredor:                      Esquema.inteiro,
  bancoEntidade:                 Esquema.caracter,
  agenciaEntidade:               Esquema.caracter,
  contaCorrenteEntidade:         Esquema.caracter,
  contadorRegistrosPacote:       Esquema.inteiro,
  valorTotalPacote:              Esquema.numero,
  dataPacotePagamento:           Esquema.caracter,
  numeroPacotePagamentos:        Esquema.inteiro,
  credorNome:                Esquema.caracter,
  exercicioDocumento:        Esquema.inteiro,
  numeroDocumento:           Esquema.inteiro,
  tipoDocumento:             Esquema.caracter,
  numeroDocumentoFormatado:  Esquema.caracter,
  numeroDocumentoPagamento:  Esquema.inteiro,
  dataDocumento:             Esquema.caracter,
  valorDocumentoPagamento:   Esquema.numero,
  dataPacotePagamento:       Esquema.caracter,
  bancoCredor:               Esquema.caracter,
  agenciaCredor:             Esquema.caracter,
  contaCredor:               Esquema.caracter,
  credorCnpjCpf:             Esquema.caracter,
  processoSEI:                Esquema.caracter, 
  numeroLiquidacao:		     Esquema.caracter,	
  utilizaOrdemBaixa:         Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome:        Esquema.caracter,
      cpf:         Esquema.caracter,
      funcao:      Esquema.caracter,
      complemento: Esquema.caracter
    ]))
];


fonteDinamica = Dados.dinamico.v2.novo(esquema);

gerarConteudoRelatorio = true;
entidades              = parametros.entidade?.valor?:nulo;
dataInicio             = parametros.dataInicio?.valor?:nulo;
dataFim                = parametros.dataFim?.valor?:nulo;
pacotesPagamentos      = parametros.pacotes?.valor?:nulo;
p_assinatura           = parametros.p_assinatura.valor?:nulo;
idsPacotes             = parametros.id.selecionados.valor;
ehAmbienteSistema      = true;
organograma 		   = parametros.organograma.selecionados?.valor
p_conteudo_organograma = parametros.p_conteudo_organograma.selecionados?.valor
p_nivelOrganograma	   = parametros.p_nivelOrganograma.valor?.toInteger();
contaBancaria		   = parametros.contaBancaria.selecionados
p_considerarOganograma = parametros.p_considerarOganograma.selecionado?.valor
exercicio 			   = dataInicio? dataInicio.ano : Datas.hoje().ano
pAgruparPor			   = parametros.pAgruparPor.selecionado?.valor?:nulo;

parametrosOrcamentarios = buscaParametros(exercicio);

estagioEfetivacaoRetencao = parametrosOrcamentarios.estagioEfetivacaoRetencao
utilizaOrdemBaixa = parametrosOrcamentarios.utilizaOrdemBaixa
imprimir "utilizaOrdemBaixa: " + utilizaOrdemBaixa

// vamos criar o criterio com base nessa condição.
se(Integer.valueOf(idsPacotes[0]) == 0){
  ehAmbienteSistema = false; // informo que o relatório  não será emitido pelo ambiente;
}senao{
  idsPacotes = idsPacotes.join(",");
}
// FIM PARAMETROS

// FONTE DE DADOS
dadosPacotes    = Dados.contabilidade.v1.pacotesPagamentos
dadosVinculoLiq = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes
dadosvencEmp    = Dados.contabilidade.v1.vencimentos
dadosPagEmp     = Dados.contabilidade.v1.documentosPagamentos.empenhos
dadosPagSub     = Dados.contabilidade.v1.documentosPagamentos.subempenhos
dadosPagDespex  = Dados.contabilidade.v1.documentosPagamentos.despesasExtras
dadosEndereco   = Dados.contabilidade.v1.enderecos
dadosEntidades  = Dados.suite.licenciamento.v1.entidades
dadosContas     = Dados.contabilidade.v1.contaBancariaEntidadeExercicioOrganograma;
dadosDevolucaoReceita = Dados.contabilidade.v1.documentosPagamentos.devolucoesReceitas
dadosPagamentosVinculosLiquidacoes = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;

filtroListOrg = utilFiltro.organograma(exercicio, organograma, p_nivelOrganograma, p_conteudo_organograma)

// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
configOrganograma = configuracoesOrcamentarias.find { item -> item.configuracao == "ORGANOGRAMA" }

// pegando as formatações das mascaras de configurações do sistema
//mascaraOrganograma = utilitarios.formatacaoMascara(configOrganograma)
idConfigOrganograma = configOrganograma.id

arrayFilterOrgan = [];
if (organograma) {
  criterioOrganograma = "";
  
  fonteConfigOrganograma = Dados.contabilidade.v1.organogramas;
  camposConfigOrganograma = "configuracao.id,id,numero";
  criterioConfigOrganograma = "configuracao.id = $idConfigOrganograma and numero in ('${organograma.join("','")}')"
  
  //percorre a fonte de organogramas para identificar o numero formatado
  for (configOrganograma in fonteConfigOrganograma.busca(campos: camposConfigOrganograma, criterio: criterioConfigOrganograma, ordenacao: "numero asc")) {
    for (map in organograma.indexed()) {
      if (configOrganograma.numero == map.value) {
        arrayFilterOrgan << configOrganograma.id
        break;
      }
    }
  }
  criterioOrganograma += " and despesa.organograma.id in (${arrayFilterOrgan.join(',')})";
}

//pagamentosVinculosLiquidacoes.busca
mapaRegistros  = [:]

//VERIFICA OS DADOS DO PACOTE DE PAGAMENTO
camposConfig  = "id,numero,data,";
camposConfig += "entidade(id,cnpj,nome),"; 
camposConfig += "contaBancariaEntidade(id,descricao),";
camposConfig += "contaBancariaEntidade.conta.banco(nome,numeroBanco),";
camposConfig += "contaBancariaEntidade.conta.agencia(numeroAgencia,digitoAgencia,nome),";
camposConfig += "contaBancariaEntidade.conta(numero,digito,tipo),";
camposConfig += "transacaoFinanceiraExercicio.transacaoFinanceira.tipo";


if(ehAmbienteSistema == false && (organograma || p_conteudo_organograma) && !p_considerarOganograma){
  suspender "Quando utilizar os parâmetros 'Organograma' ou 'Conteúdo Nível do Organograma', é necessário definir o parâmetro 'Considerar filtro do organograma por'!"
}

if (ehAmbienteSistema == true) {
  criteriosConfig = "id in ($idsPacotes)";
} else {
  
  if ((p_considerarOganograma in ['CONTA','AMBOS']) && (organograma || p_conteudo_organograma)) {
    
    if (organograma) {
      criterioContas = "organograma.id in (${arrayFilterOrgan.join(',')})";
    }
    if (p_conteudo_organograma) {
      criterioContas = "(${filtroListOrg.collect{"organograma.${it}"}.join(' or ')})"
    }
    listaContasOrganograma = []
    dadosContas.busca(criterio: criterioContas,campos: "organograma(numero, id), contaBancariaExercicio(contaBancariaEntidade(id))").each{ 
      listaContasOrganograma << it.contaBancariaExercicio.contaBancariaEntidade.id
    }
    
    if (listaContasOrganograma && contaBancaria) {
      contaBancaria = contaBancaria.intersect(listaContasOrganograma)
    } else if (listaContasOrganograma && !contaBancaria) {
      contaBancaria = listaContasOrganograma
    } else {
      contaBancaria = [0]
    }
    
  }
  
  if (!entidades) {
    entidades = contextoExecucao.idEntidade
  }
  
  criteriosConfig = "transacaoFinanceiraExercicio.transacaoFinanceira.tipo = 'ORDEM_BANCARIA' and entidade.id = $entidades";
  
  if (pacotesPagamentos) {
    criteriosConfig += " and numero in ($pacotesPagamentos)";
  }
  
  if (dataInicio) {
    criteriosConfig += " and data >= ${dataInicio.formatar('yyyy-MM-dd')}";
  }
  
  if (dataFim) {
    criteriosConfig += " and data <= ${dataFim.formatar('yyyy-MM-dd')}";
  }
  imprimir "contaBancaria: " + contaBancaria
  if (contaBancaria) {
    criteriosConfig += " and contaBancariaEntidade.id in (${contaBancaria.join(', ')})";
  }
  
}     


entidadeAux = ""
idsPacotesAux = [] ; // lista auxiliar contendo os ids dos pacotes de pagamentos;

se(gerarConteudoRelatorio){ // vamos gerar dados apenas se tivermos os dados dos parametros corretamente 
  
  dadosPacotesPagamento = []; // lista para guardar os dados do pacote;
  percorrer(dadosPacotes.busca(campos:camposConfig, criterio: criteriosConfig )){
    idsPacotesAux << item.id;
    entidadeAux = item.entidade.id; 
    
    pCnpjEntidade        = item.entidade.cnpj;
    pAgenciaEntidade     = item.contaBancariaEntidade.conta.agencia.numeroAgencia;
    pDigAgenciaEntidade  = item.contaBancariaEntidade.conta.agencia?.digitoAgencia?:nulo;
    pNomeAgenciaEntidade = item.contaBancariaEntidade.conta.agencia?.nome?:nulo;
    pContaEntidade       = item.contaBancariaEntidade.conta?.numero?:nulo;
    pDigContaEntidade    = item.contaBancariaEntidade.conta?.digito?:nulo;  
    pNomeEntidade        = item.entidade.nome;   
    pIdEntidade          = item.entidade.id;
    pNumeroPacote        = item.numero;
    pContaBancariaId     = item.contaBancariaEntidade.id;
    pTipoContaEntidade   = item.contaBancariaEntidade.conta?.tipo?:nulo;
    dataPagamento        = item.data.formatar('dd/MM/yyyy');
    pDescricaoConta      = item.contaBancariaEntidade?.descricao?:nulo;
    pBanco               = "$item.contaBancariaEntidade.conta.banco.numeroBanco - " + item.contaBancariaEntidade.conta.banco.nome
    
    se(pDigAgenciaEntidade != nulo){ pAgenciaEntidade += " - $pDigAgenciaEntidade"; }
    se(pNomeAgenciaEntidade != nulo){ pAgenciaEntidade += " | $pNomeAgenciaEntidade |"; }
    se(pDigContaEntidade != nulo){pContaEntidade += " - $pDigContaEntidade"}
    se(pDescricaoConta != nulo){ pContaEntidade += " | $pDescricaoConta |" }
    
    //Seta variáveis com "" caso estejam nulas
    se (!pCnpjEntidade)        {pCnpjEntidade         = "" }  
    se (!pAgenciaEntidade)     {pAgenciaEntidade      = "" }  
    se (!pDigAgenciaEntidade)  {pDigAgenciaEntidade   = " "} //Já seta vazio para exibição
    se (!pContaEntidade)       {pContaEntidade        = "" }
    se (!pDigContaEntidade)    {pDigContaEntidade     = " "} //Já seta vazio para exibição
    se (!pNomeEntidade)        {pNomeEntidade         = "" }  
    se (!pNumeroPacote)        {pNumeroPacote         = "" }  
    se (!pTipoContaEntidade)   {pTipoContaEntidade    = "" }
    
    pNomeEntidade = pNomeEntidade
    idCredor = 0;
    
    dadosPacotesPagamento << [
      idPacote:               item.id,
      cnpjEntidade:           pCnpjEntidade,
      bancoEntidade:          pBanco,
      agenciaContaEntidade:   pAgenciaEntidade,
      contaEntidade:          pContaEntidade,
      nomeEntidade:           pNomeEntidade,
      idEntidade:             pIdEntidade,
      numeroPacotePagamentos: pNumeroPacote,
      idContaEntidade:        pContaBancariaId,
      tipoContaEntidade:      pTipoContaEntidade,
      dataPacotePagamento:    dataPagamento
    ]
  }
  
  // convertendo a lista de pacotes auxiliar para uma string de ids separada por virgula
  idsPacotesAux = idsPacotesAux.sort{it};
    idsPacotesAux = idsPacotesAux.join(",");
  
  //ASSINATURAS
  
  p_assinatura = nulo;
  assinaturaAux = nulo;
  
  
  // primeiro tentamos achar uma assinatura que atenda as condições abaixo
  se(entidades == nulo){ 
    criterioAssinatura = "entidade.id = $entidadeAux";
    se((entidadeAux == nulo)||entidadeAux == "" ){gerarConteudoRelatorio = false} 
  }senao{
    criterioAssinatura = "entidade.id = $entidades";
  }
  
  
  se(gerarConteudoRelatorio){
    
    percorrer(Dados.contabilidade.v1.assinatura.busca(campos: "grupoConfiguracaoAssinatura.descricao,grupoConfiguracaoAssinatura.id",criterio: criterioAssinatura)){
      // pega a primeira assinatura que ele achar para essa entidade;
      se(assinaturaAux == nulo ){assinaturaAux = item.grupoConfiguracaoAssinatura.id}
      // tenta achar alguma configuração com descrição de notas
      se(item.grupoConfiguracaoAssinatura.descricao.expressao(~/Nota/).encontrouPadrao() == true || 
         item.grupoConfiguracaoAssinatura.descricao.expressao(~/NOTA/).encontrouPadrao() == true || 
         item.grupoConfiguracaoAssinatura.descricao.expressao(~/Emp/).encontrouPadrao()  == true || 
         item.grupoConfiguracaoAssinatura.descricao.expressao(~/EMP/).encontrouPadrao()  == true){
        p_assinatura = item.grupoConfiguracaoAssinatura.id;
      }
    }
    
    listaAssinaturas = [];
    se (p_assinatura != nulo){
      se(entidades == nulo){ 
        criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $p_assinatura and entidade.id = $entidadeAux";
      }senao{
        criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $p_assinatura and entidade.id = $entidades";
      }
    }senao{
      se (assinaturaAux != nulo){
        se(entidades == nulo){ 
          criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $assinaturaAux and entidade.id = $entidadeAux";
        }senao{
          criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $assinaturaAux and entidade.id = $entidades";
        }
      }senao{
        criteriosAssinantes = "grupoConfiguracaoAssinatura.id = 0"
      }
    }
    
    // Caso o relatório seja emitido pela tela ou o parâmetro 'assinaturas' deixado nulo,
    // procura um grupo de assinaturas chamado 'Ordem Bancária' automaticamente.
    se(!parametros.p_assinatura.valor?:nulo){
      se(entidades == nulo){ 
        criteriosAssinantes = "grupoConfiguracaoAssinatura.descricao = 'Ordem Bancária' and entidade.id = $entidadeAux";
      }senao{
        criteriosAssinantes = "grupoConfiguracaoAssinatura.descricao = 'Ordem Bancária' and entidade.id = $entidades";
      }  
    }senao {
      se(entidades == nulo){ 
        criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $parametros.p_assinatura.valor and entidade.id = $entidadeAux";
      }senao{
        criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $parametros.p_assinatura.valor and entidade.id = $entidades";
      }      
    }
    
    fonteAssinaturas    = Dados.contabilidade.v1.assinatura;
    camposAssinatura    = "grupoConfiguracaoAssinatura(id,descricao),assinante(id,nome,cpfFormatado,funcao,complemento)"
    ordenacaoAssinatura = "assinante.ordem asc"
    fonteAssinaturas    = fonteAssinaturas.busca(campos:camposAssinatura,
                                                 criterio: criteriosAssinantes,
                                                 ordenacao: ordenacaoAssinatura);
    listaAssinaturas = [] 
    nome         = "";
    cpf              = "";
    funcao           = "";
    complemento      = "";
    
    percorrer(fonteAssinaturas){ assinatura ->         
      
      nome        = assinatura.assinante.nome;
      cpf         =  assinatura.assinante.cpfFormatado;
      funcao      = assinatura.assinante.funcao;
      complemento =  assinatura.assinante.complemento;
      
      listaAssinaturas << [
        nome:        assinatura.assinante.nome,
        cpf:         assinatura.assinante.cpfFormatado,
        funcao:      assinatura.assinante.funcao, 
        complemento: assinatura.assinante.complemento
      ];
      
    }
    /*FIM DAS ASSINATURAS*/
  }
}
se(idsPacotesAux.empty){ gerarConteudoRelatorio = false };
  
  
  se(gerarConteudoRelatorio){
    
    // DADOS DO PAGAMENTO DE EMPENHO
    
    camposConfig    = "pacote(id,numero,descricao)," 
    camposConfig    += "contaBancariaCredor.conta.banco(numeroBanco,nome)," 
    camposConfig    += "contaBancariaCredor.conta.agencia(numeroAgencia,digitoAgencia,nome),"
    camposConfig    += "contaBancariaCredor.conta(numero,digito,tipo),"
    camposConfig    += "documentoPagamento.documento.credor(nome,tipo),"
    camposConfig    += "documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj,"
    camposConfig    += "documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf,"
    camposConfig    += "contaBancariaCredor.credor.id, documentoPagamento.documento.credor.id,"
    camposConfig    += "documentoPagamento(id,valor,codigoBarras,valorBaixa),"
    camposConfig    += "documentoPagamento.numeroCadastro.numero,"
    camposConfig    += "documentoPagamento.exercicio.ano,"
    camposConfig    += "documentoPagamento.documento(numero, tipoDocumento, numeroSubdocumento, data, idOrigem, exercicio(ano))"
    
    criteriosConfig = "pacote.id in ($idsPacotesAux)"
    
    
    
    pEmpValor           = 0;
    valorTotalLote      = 0;
    numBanco            = 0;
    tipoCC              = ''
    ehTed               = '';
    tipoCredor          = ''
    cnpj                = ''
    cpf                 = ''
    loteServico         = 0;
    contaLinhaLote      = 0;
    nroSeq              = 0;
    nroDocEmpre         = 0;
    valor_empSemPonto   = 0;
    valor_totalSemPonto = 0;
    
    mapaPacotesPagamentos = [:];
    chavePacotePagamento  = [];
    
    criterioEmpenho = ""
    if (organograma) {
      criterioEmpenho += "despesa.organograma.id in (${arrayFilterOrgan.join(',')})";
    }
    if (p_conteudo_organograma) {
      criterioEmpenho += "(${filtroListOrg.collect{"despesa.organograma.${it}"}.join(' or ')})"
    }
    
    
    percorrer(dadosPagEmp.busca(campos:camposConfig, criterio: criteriosConfig )){ pagEmp ->
      imprimir "pagEmp: $pagEmp"
      idOrigem = pagEmp.documentoPagamento.documento.idOrigem
      if ( (p_considerarOganograma in ['MOVIMENTACAO','AMBOS']) && (organograma || p_conteudo_organograma) ) {
        criterioEmpenhoAux = criterioEmpenho += " and id = $idOrigem"
        idEmpenho = Dados.contabilidade.v1.empenhos.busca(campos: "id", criterio: criterioEmpenhoAux, primeiro:true)
        if (!idEmpenho) {
          continuar()  
        }
      }
      
      processoSEI = 0
      numeroLiquidacao = ""
    //  utilizaOrdemBaixa = true 
      se(utilizaOrdemBaixa) {
        numeroPagamento = pagEmp.documentoPagamento.numeroCadastro.numero
        anoPagamento    = pagEmp.documentoPagamento.exercicio.ano
        
        dadosPagamentosVinculosLiquidacoes.busca(
          criterio: "pagamento.numeroCadastro.numero = $numeroPagamento and pagamento.exercicio.ano = $anoPagamento",
          campos:   "liquidacao.empenho.camposAdicionais.padrao.processo_desp_SEI, liquidacao(numeroCadastro(numero))"
        ).each { vinc ->
        //  imprimir "vinc: $vinc"
          numeroLiquidacao = vinc.liquidacao.numeroCadastro.numero
          processoSEI      = vinc.liquidacao.empenho.camposAdicionais.padrao.processo_desp_SEI   // <<< AQUI PEGA O SEI
          imprimir "processoSEI: $processoSEI"
        }
      }senao{
        
        numeroPagamento = pagEmp.documentoPagamento.numeroCadastro.numero
        anoPagamento    = pagEmp.documentoPagamento.exercicio.ano
        
        dadosPagamentosVinculosLiquidacoes.busca(
          criterio: "pagamento.numeroCadastro.numero = $numeroPagamento and pagamento.exercicio.ano = $anoPagamento",
          campos:   "liquidacao.empenho.camposAdicionais.padrao.processo_desp_SEI, liquidacao(numeroCadastro(numero))"
        ).each { vinc ->
        //  imprimir "vinc: $vinc"
     //     numeroLiquidacao = vinc.liquidacao.numeroCadastro.numero
          processoSEI      = vinc.liquidacao.empenho.camposAdicionais.padrao.processo_desp_SEI   // <<< AQUI PEGA O SEI
          imprimir "processoSEI: $processoSEI"
        }
        
        
        
      }
      imprimir "numeroLiquidacao: $numeroLiquidacao"
      // monta mapa com os registros dos pacotes de pagamentos 
      pacoteAux = dadosPacotesPagamento.find { item -> item.idPacote == pagEmp.pacote.id }; // acessa os dados da lista que possui os dados dos pacotes de pagamentos que foram selecionados no parâmetro
        // cria um agrupador para o mapa de pacotes de pagamentos
        chavePacotePagamento = [
          idPacote:               pacoteAux.idPacote,
          cnpjEntidade:           pacoteAux.cnpjEntidade,
          bancoEntidade:          pacoteAux.bancoEntidade,
          agenciaContaEntidade:   pacoteAux.agenciaContaEntidade,
          contaEntidade:          pacoteAux.contaEntidade,
          nomeEntidade:           pacoteAux.nomeEntidade,
          idEntidade:             pacoteAux.idEntidade,
          numeroPacotePagamentos: pacoteAux.numeroPacotePagamentos,
          idContaEntidade:        pacoteAux.idContaEntidade,
          tipoContaEntidade:      pacoteAux.tipoContaEntidade,
          dataPacotePagamento:    pacoteAux.dataPacotePagamento,
          idCredor:				  pagEmp.documentoPagamento.documento.credor.id,
          idDocumento:		  	  pagEmp.documentoPagamento.id
        ];
      
      bancoCredor   = "";
      agenciaCredor = "";
      contaCredor   = "";
      
      // montando o banco referen a conta do credor
      bancoCredor += "$pagEmp.contaBancariaCredor.conta.banco.numeroBanco - " + pagEmp.contaBancariaCredor.conta.banco.nome.maiusculo;
      // montando a agencia bancaria do credor
      se(pagEmp.contaBancariaCredor.conta.agencia.numeroAgencia){
        agenciaCredor += pagEmp.contaBancariaCredor.conta.agencia.numeroAgencia;
        se(pagEmp.contaBancariaCredor.conta.agencia.digitoAgencia){
          agenciaCredor += " - $pagEmp.contaBancariaCredor.conta.agencia.digitoAgencia";
        }
      /*  se(pagEmp.contaBancariaCredor.conta.agencia.nome != ""){
          agenciaCredor += " | " + pagEmp.contaBancariaCredor.conta.agencia.nome.maiusculo;
        }*/
      }
      // montando a conta do credor
      se(pagEmp.contaBancariaCredor.conta.numero){
        contaCredor += pagEmp.contaBancariaCredor.conta.numero;
        se(pagEmp.contaBancariaCredor.conta.digito){
          contaCredor += " - $pagEmp.contaBancariaCredor.conta.digito";
        }
      }
      
      cnpjCpfCredor = pagEmp.documentoPagamento.documento.credor.credorJuridica?.pessoaJuridica?.cnpj?:pagEmp.documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf;
      // cria lista auxiliar para inserir os registros de pagamentos dentro do mapa de pacote de pagamentos
      // alimenta o mapa de pacotes de pagamentos com os seus respectivos registros.
      se(!mapaPacotesPagamentos[chavePacotePagamento]){
        
        mapaPacotesPagamentos[chavePacotePagamento] = [
          contadorRegistrosPacote:   1,
          processoSEI:               processoSEI,          
          valorTotalPacote:          pagEmp.documentoPagamento.valorBaixa,
          idCredor:         		 pagEmp.documentoPagamento.documento.credor.id,
          credorNome:                pagEmp.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote:                  pagEmp.pacote.id,
          exercicioDocumento:        pagEmp.documentoPagamento.documento.exercicio.ano,
          numeroDocumento:           pagEmp.documentoPagamento.documento.numero,
          tipoDocumento:             pagEmp.documentoPagamento.documento.tipoDocumento,
          numeroDocumentoFormatado:  "$pagEmp.documentoPagamento.documento.numero/" + (pagEmp.documentoPagamento.documento.exercicio.ano+"").direita(2),        
          numeroDocumentoPagamento:  pagEmp.documentoPagamento.numeroCadastro.numero,
          dataDocumento:             pagEmp.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          valorDocumentoPagamento:   pagEmp.documentoPagamento.valorBaixa,
          dataPacotePagamento:       pacoteAux.dataPacotePagamento,
          bancoCredor:               bancoCredor,
          agenciaCredor:             agenciaCredor,
          contaCredor:               contaCredor,
          credorCnpjCpf:             formatarCpfCnpj(pagEmp.documentoPagamento.documento.credor.tipo,cnpjCpfCredor),
          numeroLiquidacao :		 numeroLiquidacao
        ]
      }senao{
        //aux = [];
        //aux = mapaPacotesPagamentos[chavePacotePagamento].registrosPacotePagamento
        mapaPacotesPagamentos[chavePacotePagamento] << [
          processoSEI:               processoSEI,
          contadorRegistrosPacote:  (mapaPacotesPagamentos[chavePacotePagamento].contadorRegistrosPacote + 1),
          valorTotalPacote:         (mapaPacotesPagamentos[chavePacotePagamento].valorTotalPacote + pagEmp.documentoPagamento.valorBaixa),
          idCredor:         (mapaPacotesPagamentos[chavePacotePagamento].idCredor + pagEmp.documentoPagamento.documento.credor.id),
          credorNome:                pagEmp.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote:                   pagEmp.pacote.id,
          exercicioDocumento:         pagEmp.documentoPagamento.documento.exercicio.ano,
          numeroDocumento:            pagEmp.documentoPagamento.documento.numero,
          tipoDocumento:              "EMPENHO", //pagEmp.documentoPagamento.documento.tipoDocumento,
          numeroDocumentoFormatado:   "$pagEmp.documentoPagamento.documento.numero/" + (pagEmp.documentoPagamento.documento.exercicio.ano+"").direita(2),        
          numeroDocumentoPagamento:   pagEmp.documentoPagamento.numeroCadastro.numero,
          dataDocumento :             pagEmp.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          valorDocumentoPagamento:    pagEmp.documentoPagamento.valorBaixa,
          dataPacotePagamento:        pacoteAux.dataPacotePagamento,
          bancoCredor:                bancoCredor,
          agenciaCredor:              agenciaCredor,
          contaCredor:                contaCredor,
          credorCnpjCpf:              formatarCpfCnpj(pagEmp.documentoPagamento.documento.credor.tipo,cnpjCpfCredor),
          numeroLiquidacao :		  numeroLiquidacao
        ]
        
      }
      
    }   
    
    // DADOS DO PAGAMENTO DE SUBEMPENHO
    
    camposConfig    = "pacote(id,numero,descricao)," 
    camposConfig    += "contaBancariaCredor.conta.banco(numeroBanco,nome)," 
    camposConfig    += "contaBancariaCredor.conta.agencia(numeroAgencia,digitoAgencia,nome),"
    camposConfig    += "contaBancariaCredor.conta(numero,digito,tipo),"
    camposConfig    += "documentoPagamento.documento.credor(nome,tipo),"
    camposConfig    += "documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj,"
    camposConfig    += "documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf,"
    camposConfig    += "contaBancariaCredor.credor.id, documentoPagamento.documento.credor.id,"
    camposConfig    += "documentoPagamento(id,valor,codigoBarras,valorBaixa),"
    camposConfig    += "documentoPagamento.numeroCadastro.numero,"
    camposConfig    += "documentoPagamento.exercicio.ano,"
    camposConfig    += "documentoPagamento.documento(numero,tipoDocumento,numeroSubdocumento,data,entidade(id),exercicio(ano),idOrigem)"
    
    criteriosConfig = "pacote.id in ($idsPacotesAux)"
    
    pEmpValor      = 0;
    valorTotalLote = 0;
    numBanco       = 0;
    tipoCC         = ''
    ehTed          = '';
    tipoCredor     = ''
    cnpj           = ''
    cpf            = ''
    loteServico    = 0;
    contaLinhaLote = 0;
    nroSeq         = 0;
    nroDocEmpre    = 0;
    valor_empSemPonto   = 0;
    valor_totalSemPonto = 0;
    
    criterioSubEmpenho = ""
    if (organograma) {
      criterioSubEmpenho += "empenho.despesa.organograma.id in (${arrayFilterOrgan.join(',')})";
    }
    if (p_conteudo_organograma) {
      criterioSubEmpenho += "(${filtroListOrg.collect{"empenho.despesa.organograma.${it}"}.join(' or ')})"
    }
    
    percorrer(dadosPagSub.busca(campos:camposConfig, criterio: criteriosConfig )){ pagSub ->
      
      idOrigem = pagSub.documentoPagamento.documento.idOrigem
      
      if ( (p_considerarOganograma in ['MOVIMENTACAO','AMBOS']) && (organograma || p_conteudo_organograma) ) {
        criterioSubEmpenhoAux = criterioSubEmpenho += " and id = $idOrigem"
        idSubEmpenho = Dados.contabilidade.v1.subempenhos.busca(campos: "id", criterio: criterioSubEmpenhoAux, primeiro:true)
        if (!idSubEmpenho) {
          continuar()  
        }
      }
      
       processoSEI = 0
      numeroLiquidacao = ""
      if (utilizaOrdemBaixa) {
        numeroPagamento = pagSub.documentoPagamento.numeroCadastro.numero
        anoPagamento = pagSub.documentoPagamento.exercicio.ano
        dadosPagamentosVinculosLiquidacoes.busca(criterio: "pagamento.numeroCadastro.numero = $numeroPagamento and pagamento.exercicio.ano = $anoPagamento", campos: "liquidacao.empenho.camposAdicionais.padrao.processo_desp_SEI,liquidacao(numeroCadastro(numero))").each {
          numeroLiquidacao = it.liquidacao.numeroCadastro.numero
           processoSEI = it.liquidacao.empenho.camposAdicionais.padrao.processo_desp_SEI
        }
      }
      idCredor = pagSub.documentoPagamento.documento.credor.id;
      exercicioDoc = (pagSub.documentoPagamento.documento.tipoDocumento == 'SUBEMPENHO' ? getAnoEmp(pagSub.documentoPagamento.documento.entidade.id,pagSub.documentoPagamento.documento.exercicio.ano,pagSub.documentoPagamento.documento.idOrigem) : pagSub.documentoPagamento.documento.exercicio.ano)
      
      // monta mapa com os registros dos pacotes de pagamentos 
      pacoteAux = dadosPacotesPagamento.find { item -> item.idPacote == pagSub.pacote.id }; // acessa os dados da lista que possui os dados dos pacotes de pagamentos que foram selecionados no parâmetro
        // cria um agrupador para o mapa de pacotes de pagamentos
        chavePacotePagamento = [
          idPacote:               pacoteAux.idPacote,
          cnpjEntidade:           pacoteAux.cnpjEntidade,
          bancoEntidade:          pacoteAux.bancoEntidade,
          agenciaContaEntidade:   pacoteAux.agenciaContaEntidade,
          contaEntidade:          pacoteAux.contaEntidade,
          nomeEntidade:           pacoteAux.nomeEntidade,
          idEntidade:             pacoteAux.idEntidade,
          numeroPacotePagamentos: pacoteAux.numeroPacotePagamentos,
          idContaEntidade:        pacoteAux.idContaEntidade,
          tipoContaEntidade:      pacoteAux.tipoContaEntidade,
          dataPacotePagamento:    pacoteAux.dataPacotePagamento,
          idCredor:				  pagSub.documentoPagamento.documento.credor.id,
          idDocumento:		  	  pagSub.documentoPagamento.id
        ];
      
      bancoCredor   = "";
      agenciaCredor = "";
      contaCredor   = "";
      
      // montando o banco referen a conta do credor
      bancoCredor += "$pagSub.contaBancariaCredor.conta.banco.numeroBanco - " + pagSub.contaBancariaCredor.conta.banco.nome.maiusculo;
      // montando a agencia bancaria do credor
      se(pagSub.contaBancariaCredor.conta.agencia.numeroAgencia){
        agenciaCredor += pagSub.contaBancariaCredor.conta.agencia.numeroAgencia;
        se(pagSub.contaBancariaCredor.conta.agencia.digitoAgencia){
          agenciaCredor += " - $pagSub.contaBancariaCredor.conta.agencia.digitoAgencia";
        }
       /* se(pagSub.contaBancariaCredor.conta.agencia.nome != ""){
          agenciaCredor += " | " + pagSub.contaBancariaCredor.conta.agencia.nome.maiusculo;
        }*/
      }
      // montando a conta do credor
      se(pagSub.contaBancariaCredor.conta.numero){
        contaCredor += pagSub.contaBancariaCredor.conta.numero;
        se(pagSub.contaBancariaCredor.conta.digito){
          contaCredor += " - $pagSub.contaBancariaCredor.conta.digito";
        }
      }
      
      cnpjCpfCredor = pagSub.documentoPagamento.documento.credor.credorJuridica?.pessoaJuridica?.cnpj?:pagSub.documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf;
      // cria lista auxiliar para inserir os registros de pagamentos dentro do mapa de pacote de pagamentos
      
      // alimenta o mapa de pacotes de pagamentos com os seus respectivos registros.
      se(!mapaPacotesPagamentos[chavePacotePagamento]){
        
        mapaPacotesPagamentos[chavePacotePagamento] = [
          contadorRegistrosPacote:   1,
          valorTotalPacote :         pagSub.documentoPagamento.valorBaixa,
          idCredor :           pagSub.documentoPagamento.documento.credor.id,
          credorNome :              pagSub.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote :                pagSub.pacote.id,
          exercicioDocumento :      exercicioDoc,
          numeroDocumento :         pagSub.documentoPagamento.documento.numero,
          tipoDocumento :           pagSub.documentoPagamento.documento.tipoDocumento,
          numeroDocumentoFormatado: "$pagSub.documentoPagamento.documento.numero/" + (exercicioDoc+"").direita(2),        
          numeroDocumentoPagamento: pagSub.documentoPagamento.numeroCadastro.numero,
          dataDocumento :           pagSub.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          valorDocumentoPagamento:  pagSub.documentoPagamento.valorBaixa,
          dataPacotePagamento:      pacoteAux.dataPacotePagamento,
          bancoCredor:              bancoCredor,
          agenciaCredor:            agenciaCredor,
          contaCredor:              contaCredor,
          credorCnpjCpf :           formatarCpfCnpj(pagSub.documentoPagamento.documento.credor.tipo,cnpjCpfCredor),
          numeroLiquidacao :		numeroLiquidacao,
          processoSEI:              processoSEI
        ]
      }senao{
        //aux = [];
        //aux = mapaPacotesPagamentos[chavePacotePagamento].registrosPacotePagamento
        mapaPacotesPagamentos[chavePacotePagamento] << [
          contadorRegistrosPacote:   (mapaPacotesPagamentos[chavePacotePagamento].contadorRegistrosPacote + 1),
          valorTotalPacote :         (mapaPacotesPagamentos[chavePacotePagamento].valorTotalPacote + pagSub.documentoPagamento.valorBaixa),
          idCredor :         (mapaPacotesPagamentos[chavePacotePagamento].idCredor + pagSub.documentoPagamento.documento.credor.id),
          credorNome :            pagSub.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote :               pagSub.pacote.id,
          exercicioDocumento :     exercicioDoc,
          numeroDocumento :        pagSub.documentoPagamento.documento.numero,
          tipoDocumento :          pagSub.documentoPagamento.documento.tipoDocumento,
          numeroDocumentoFormatado: "$pagSub.documentoPagamento.documento.numero/" + (exercicioDoc+"").direita(2),        
          numeroDocumentoPagamento:pagSub.documentoPagamento.numeroCadastro.numero,
          dataDocumento :          pagSub.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          valorDocumentoPagamento: pagSub.documentoPagamento.valorBaixa,
          dataPacotePagamento:     pacoteAux.dataPacotePagamento,
          bancoCredor:             bancoCredor,
          agenciaCredor:           agenciaCredor,
          contaCredor:             contaCredor,
          credorCnpjCpf :          formatarCpfCnpj(pagSub.documentoPagamento.documento.credor.tipo,cnpjCpfCredor),
          numeroLiquidacao :	   numeroLiquidacao,
          processoSEI:             processoSEI
        ]
        
      }
      
    }   
    
    
    
    // DADOS DA DESPESA EXTRA
    
    camposConfig  = "pacote.id,"
    camposConfig += "documentoPagamento(valor,codigoBarras,id),"
    camposConfig += "documentoPagamento.documento.credor(nome,tipo),"
    camposConfig += "documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj,"
    camposConfig += "documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf,"
    camposConfig += "contaBancariaCredor.credor.id, documentoPagamento.documento.credor.id, "
    camposConfig += "contaBancariaCredor.conta.tipo,"
    camposConfig += "contaBancariaCredor.conta.banco(numeroBanco,nome),"
    camposConfig += "contaBancariaCredor.conta.agencia(numeroAgencia,digitoAgencia,nome),"
    camposConfig += "contaBancariaCredor.conta(numero,digito),documentoPagamento.valorBaixa,"
    camposConfig += "documentoPagamento.documento.numero,documentoPagamento.documento.exercicio.ano,"
    camposConfig += "documentoPagamento.documento.data, documentoPagamento.documento.idOrigem, documentoPagamento.documento.id"
    
    criteriosConfig = "pacote.id in ($idsPacotesAux)";
    
    pDespexValor   = 0;
    valorTotalLote = 0;
    numBanco    = 0;
    tipoCC      = ''
    ehTed       = '';
    tipoCredor  = ''
    cnpj        = ''
    cpf         = ''
    contaLinhaLote = 0;
    nroSeq      = 0;
    nroDocEmpre = 0;
    valor_empSemPonto= 0;
    valor_totalSemPonto = 0;
    
    criterioDespExtra = ""
    if (organograma) {
      //criterioDespExtra += "(liquidacaoOrigem.empenho.despesa.organograma.id in (${arrayFilterOrgan.join(',')}) or pagamentoOrigem.empenho.despesa.organograma.id in (${arrayFilterOrgan.join(',')}))";
      if (estagioEfetivacaoRetencao == "L") { 
        criterioDespExtra += "liquidacaoOrigem.empenho.despesa.organograma.id in (${arrayFilterOrgan.join(',')})"
      } else {
        criterioDespExtra += "pagamentoOrigem.empenho.despesa.organograma.id in (${arrayFilterOrgan.join(',')})"
      }
    }
    if (p_conteudo_organograma) {
      //criterioDespExtra += "((${filtroListOrg.collect{"liquidacaoOrigem.empenho.despesa.organograma.${it}"}.join(' or ')}) or (${filtroListOrg.collect{"pagamentoOrigem.empenho.despesa.organograma.${it}"}.join(' or ')}))"
      if (estagioEfetivacaoRetencao == "L") { 
        criterioDespExtra += "(${filtroListOrg.collect{"liquidacaoOrigem.empenho.despesa.organograma.${it}"}.join(' or ')})"
      } else {
        criterioDespExtra += "(${filtroListOrg.collect{"pagamentoOrigem.empenho.despesa.organograma.${it}"}.join(' or ')})"
      }
    }
    
    
    percorrer(dadosPagDespex.busca(campos:camposConfig, criterio: criteriosConfig )) { pagDespex ->
      
      idOrigem = pagDespex.documentoPagamento.documento.idOrigem
      if ( (p_considerarOganograma in ['MOVIMENTACAO','AMBOS']) && (organograma || p_conteudo_organograma) ) {
        criterioDespExtraAux = criterioDespExtra += " and classificacaoDespesaExtra.despesaExtra.id = $idOrigem"
        idDespExtra = Dados.contabilidade.v1.origensClassificacoesDespesasExtras.busca(criterio: criterioDespExtraAux, primeiro: true)
        if (!idDespExtra) {
          continuar()  
        }
      }
      
      // caso os parametros dos relátorios não esteja preenchido corretamente não vamos retornar nada para o relatório;
      se(!gerarConteudoRelatorio){parar();}
      
      pDespexValor   = pagDespex.documentoPagamento.valorBaixa;
      numBanco    = pagDespex.contaBancariaCredor.conta.banco.numeroBanco;
      tipoCC      = pagDespex.contaBancariaCredor.conta.tipo;
      ehTed       = 'N';
      tipoCredor  = pagDespex.documentoPagamento.documento.credor.tipo;
      cnpj        = pagDespex.documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj;
      cpf         = pagDespex.documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf;  
      IdPagamento = pagDespex.documentoPagamento.id;
      idCredor    = pagDespex.contaBancariaCredor.credor.id;
      codBarra    = pagDespex.documentoPagamento.codigoBarras;
      
      // monta mapa com os registros dos pacotes de pagamentos 
      pacoteAux = dadosPacotesPagamento.find { item -> item.idPacote == pagDespex.pacote.id }; // acessa os dados da lista que possui os dados dos pacotes de pagamentos que foram selecionados no parâmetro
        // cria um agrupador para o mapa de pacotes de pagamentos
        chavePacotePagamento = [
          idPacote :               pacoteAux.idPacote,
          cnpjEntidade :           pacoteAux.cnpjEntidade,
          bancoEntidade :          pacoteAux.bancoEntidade,
          agenciaContaEntidade:    pacoteAux.agenciaContaEntidade,
          contaEntidade :          pacoteAux.contaEntidade,
          nomeEntidade :           pacoteAux.nomeEntidade,
          idEntidade :             pacoteAux.idEntidade,
          numeroPacotePagamentos : pacoteAux.numeroPacotePagamentos,
          idContaEntidade :        pacoteAux.idContaEntidade,
          tipoContaEntidade :      pacoteAux.tipoContaEntidade,
          dataPacotePagamento :    pacoteAux.dataPacotePagamento,
          idCredor:				   idCredor,
          idDocumento:		  	   pagDespex.documentoPagamento.id
        ];
      
      bancoCredor   = "";
      agenciaCredor = "";
      contaCredor   = "";
      // montando o banco referen a conta do credor
      bancoCredor += "$pagDespex.contaBancariaCredor.conta.banco.numeroBanco - " + pagDespex.contaBancariaCredor.conta.banco.nome.maiusculo;
      // montando a agencia bancaria do credor
      se(pagDespex.contaBancariaCredor.conta.agencia.numeroAgencia){
        agenciaCredor += pagDespex.contaBancariaCredor.conta.agencia.numeroAgencia;
        se(pagDespex.contaBancariaCredor.conta.agencia.digitoAgencia){
          agenciaCredor += " - $pagDespex.contaBancariaCredor.conta.agencia.digitoAgencia";
        }
       /* se(pagDespex.contaBancariaCredor.conta.agencia.nome != ""){
          agenciaCredor += " | " + pagDespex.contaBancariaCredor.conta.agencia.nome.maiusculo;
        }*/
      }
      // montando a conta do credor
      se(pagDespex.contaBancariaCredor.conta.numero){
        contaCredor += pagDespex.contaBancariaCredor.conta.numero;
        se(pagDespex.contaBancariaCredor.conta.digito){
          contaCredor += " - $pagDespex.contaBancariaCredor.conta.digito";
        }
      }
      
      cnpjCpfCredor = pagDespex.documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj?:pagDespex.documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf;
      // cria lista auxiliar para inserir os registros de pagamentos dentro do mapa de pacote de pagamentos
      registrosPagamentos = [];
      
      // alimenta o mapa de pacotes de pagamentos com os seus respectivos registros.
      se(!mapaPacotesPagamentos[chavePacotePagamento]){
        
        mapaPacotesPagamentos[chavePacotePagamento] = [
          contadorRegistrosPacote:   1,
          valorTotalPacote :         pagDespex.documentoPagamento.valorBaixa,
          idCredor :           pagDespex.documentoPagamento.documento.credor.id,
          credorNome :               pagDespex.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote :                 pagDespex.pacote.id,
          exercicioDocumento :       pagDespex.documentoPagamento.documento.exercicio.ano,
          numeroDocumento :          pagDespex.documentoPagamento.documento.numero,
          tipoDocumento :            pagDespex.documentoPagamento.documento.tipoDocumento,
          numeroDocumentoFormatado: "$pagDespex.documentoPagamento.documento.numero/" + (pagDespex.documentoPagamento.documento.exercicio.ano+"").direita(2),        
          numeroDocumentoPagamento:  pagDespex.documentoPagamento.numeroCadastro.numero,
          dataDocumento :            pagDespex.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          valorDocumentoPagamento:   pagDespex.documentoPagamento.valorBaixa,
          dataPacotePagamento:       pacoteAux.dataPacotePagamento,
          bancoCredor:               bancoCredor,
          agenciaCredor:             agenciaCredor,
          contaCredor:               contaCredor,
          credorCnpjCpf :            formatarCpfCnpj(pagDespex.documentoPagamento.documento.credor.tipo,cnpjCpfCredor)
        ]
      }senao{
        mapaPacotesPagamentos[chavePacotePagamento] << [
          contadorRegistrosPacote:   (mapaPacotesPagamentos[chavePacotePagamento].contadorRegistrosPacote + 1),
          valorTotalPacote :         (mapaPacotesPagamentos[chavePacotePagamento].valorTotalPacote + pagDespex.documentoPagamento.valorBaixa),
          idCredor :               (mapaPacotesPagamentos[chavePacotePagamento].idCredor + pagDespex.documentoPagamento.documento.credor.id),
          credorNome :            pagDespex.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote :              pagDespex.pacote.id,
          exercicioDocumento :    pagDespex.documentoPagamento.documento.exercicio.ano,
          numeroDocumento :       pagDespex.documentoPagamento.documento.numero,
          tipoDocumento :         pagDespex.documentoPagamento.documento.tipoDocumento,
          numeroDocumentoFormatado:"$pagDespex.documentoPagamento.documento.numero/" + (pagDespex.documentoPagamento.documento.exercicio.ano+"").direita(2),        
          numeroDocumentoPagamento:pagDespex.documentoPagamento.numeroCadastro.numero,
          dataDocumento :         pagDespex.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          valorDocumentoPagamento:pagDespex.documentoPagamento.valorBaixa,
          dataPacotePagamento:    pacoteAux.dataPacotePagamento,
          bancoCredor:            bancoCredor,
          agenciaCredor:          agenciaCredor,
          contaCredor:            contaCredor,
          credorCnpjCpf :         formatarCpfCnpj(pagDespex.documentoPagamento.documento.credor.tipo,cnpjCpfCredor)
        ]
        
      }  
    } // fim do percorrer pagDespex
    
    camposConfig  = "pacote(id, numero, descricao, data),"
    camposConfig  += "documentoPagamento(numeroCadastro(numero),valor,valorBaixa,exercicio.ano, documento(exercicio.ano, idOrigem, data,credor(tipo,nome, credorFisica(pessoaFisica(cpf), credor(nome)), credorJuridica(pessoaJuridica(cnpj)), id)), codigoBarras, id), id, contaBancariaCredor(conta(banco(numeroBanco,nome), tipo, agencia(nome,numeroAgencia, digitoAgencia), numero, digito))";
    criteriosConfig = "pacote.id in ($idsPacotesAux)";
    
    vlDevReceita   = 0;
    valorTotalLote = 0;
    numBanco    = 0;
    tipoCC      = ''
    ehTed       = '';
    tipoCredor  = ''
    cnpj        = ''
    cpf         = ''
    contaLinhaLote = 0;
    nroSeq      = 0;
    nroDocEmpre = 0;
    valor_empSemPonto= 0;
    valor_totalSemPonto = 0;
    
    criterioDevReceita = ""
    if (organograma) {
      criterioDevReceita += "receita.organograma.id in (${arrayFilterOrgan.join(',')})";
    }
    if (p_conteudo_organograma) {
      criterioDevReceita += "(${filtroListOrg.collect{"receita.organograma.${it}"}.join(' or ')})"
    }
    
    percorrer(dadosDevolucaoReceita.busca(campos:camposConfig, criterio: criteriosConfig )) { pagDevReceita ->
      idOrigem = pagDevReceita.documentoPagamento.documento.idOrigem
      if ( (p_considerarOganograma in ['MOVIMENTACAO','AMBOS']) && (organograma || p_conteudo_organograma) ) {
        criterioDevReceitaAux = criterioDevReceita += " and devolucao.id = $idOrigem"
        idDevReceita = Dados.contabilidade.v1.receitasDevolucoes.busca(criterio: criterioDevReceitaAux, primeiro: true)
        if (!idDevReceita) {
          continuar()  
        }
      }
      // caso os parametros dos relátorios não esteja preenchido corretamente não vamos retornar nada para o relatório;
      se(!gerarConteudoRelatorio){parar();}
      vlDevReceita = pagDevReceita?.documentoPagamento?.valor?:0.00;
      numBanco    = pagDevReceita?.contaBancariaCredor?.conta?.banco?.numeroBanco?:0;
      tipoCC      = pagDevReceita?.contaBancariaCredor?.conta?.tipo?:"";
      ehTed       = 'N';
      tipoCredor  = pagDevReceita.documentoPagamento.documento.credor.tipo;
      cnpj        = pagDevReceita.documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj;
      cpf         = pagDevReceita.documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf;  
      idPagamento = pagDevReceita.documentoPagamento.id;
      idCredor    = pagDevReceita.contaBancariaCredor.credor.id;
      codBarra    = pagDevReceita.documentoPagamento.codigoBarras;
      
      // monta mapa com os registros dos pacotes de pagamentos 
      pacoteAux = dadosPacotesPagamento.find { item -> item.idPacote == pagDevReceita.pacote.id }; // acessa os dados da lista que possui os dados dos pacotes de pagamentos que foram selecionados no parâmetro
        // cria um agrupador para o mapa de pacotes de pagamentos
        chavePacotePagamento = [
          idPacote :               pacoteAux.idPacote,
          cnpjEntidade :           pacoteAux.cnpjEntidade,
          bancoEntidade :          pacoteAux.bancoEntidade,
          agenciaContaEntidade:    pacoteAux.agenciaContaEntidade,
          contaEntidade :          pacoteAux.contaEntidade,
          nomeEntidade :           pacoteAux.nomeEntidade,
          idEntidade :             pacoteAux.idEntidade,
          numeroPacotePagamentos : pacoteAux.numeroPacotePagamentos,
          idContaEntidade :        pacoteAux.idContaEntidade,
          tipoContaEntidade :      pacoteAux.tipoContaEntidade,
          dataPacotePagamento :    pacoteAux.dataPacotePagamento,
          idCredor:				   idCredor,
          idDocumento:		  	 pagDevReceita.documentoPagamento.id
        ];
      bancoCredor   = "";
      agenciaCredor = "";
      contaCredor   = "";
      // montando o banco referen a conta do credor
      bancoCredor += "$pagDevReceita.contaBancariaCredor.conta.banco.numeroBanco - " + pagDevReceita.contaBancariaCredor.conta.banco.nome.maiusculo;
      // montando a agencia bancaria do credor
      se(pagDevReceita.contaBancariaCredor.conta.agencia.numeroAgencia){
        agenciaCredor += pagDevReceita.contaBancariaCredor.conta.agencia.numeroAgencia;
        se(pagDevReceita.contaBancariaCredor.conta.agencia.digitoAgencia){
          agenciaCredor += " - $pagDevReceita.contaBancariaCredor.conta.agencia.digitoAgencia";
        }
        se(pagDevReceita.contaBancariaCredor.conta.agencia.nome != ""){
          agenciaCredor += " | " + pagDevReceita.contaBancariaCredor.conta.agencia.nome.maiusculo;
        }
      }
      // montando a conta do credor
      se(pagDevReceita.contaBancariaCredor.conta.numero){
        contaCredor += pagDevReceita.contaBancariaCredor.conta.numero;
        se(pagDevReceita.contaBancariaCredor.conta.digito){
          contaCredor += " - $pagDevReceita.contaBancariaCredor.conta.digito";
        }
      }
      cnpjCpfCredor = pagDevReceita.documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj?:pagDevReceita.documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf;
      // cria lista auxiliar para inserir os registros de pagamentos dentro do mapa de pacote de pagamentos
      registrosPagamentos = [];
      // alimenta o mapa de pacotes de pagamentos com os seus respectivos registros.
      se(!mapaPacotesPagamentos[chavePacotePagamento]){
        mapaPacotesPagamentos[chavePacotePagamento] = [
          contadorRegistrosPacote:   1,
          valorTotalPacote :         pagDevReceita.documentoPagamento.valorBaixa,
          idCredor :           pagDevReceita.documentoPagamento.documento.credor.id,
          credorNome :               pagDevReceita.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote :                 pagDevReceita.pacote.id,
          exercicioDocumento :       pagDevReceita.documentoPagamento.documento.exercicio.ano,
          numeroDocumento :          pagDevReceita.documentoPagamento.numeroCadastro.numero,
          // tipoDocumento :            pagDevReceita.documentoPagamento.documento.tipoDocumento, // não está vindo na fonte de dados
          tipoDocumento :            "DEVOLUCAO_RECEITA", // não está vindo na fonte de dados
          numeroDocumentoFormatado: "$pagDevReceita.documentoPagamento.numeroCadastro.numero/" + (pagDevReceita.documentoPagamento.documento.exercicio.ano+"").direita(2),        
          numeroDocumentoPagamento:  pagDevReceita.documentoPagamento.numeroCadastro.numero,
          dataDocumento :            pagDevReceita.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          valorDocumentoPagamento:   pagDevReceita.documentoPagamento.valorBaixa,
          dataPacotePagamento:       pacoteAux.dataPacotePagamento,
          bancoCredor:               bancoCredor,
          agenciaCredor:             agenciaCredor,
          contaCredor:               contaCredor,
          credorCnpjCpf :            formatarCpfCnpj(pagDevReceita.documentoPagamento.documento.credor.tipo,cnpjCpfCredor)
        ]
      }senao{
        mapaPacotesPagamentos[chavePacotePagamento] << [
          contadorRegistrosPacote:   (mapaPacotesPagamentos[chavePacotePagamento].contadorRegistrosPacote + 1),
          valorTotalPacote :         (mapaPacotesPagamentos[chavePacotePagamento].valorTotalPacote + pagDevReceita.documentoPagamento.valorBaixa),
          idCredor :               (mapaPacotesPagamentos[chavePacotePagamento].idCredor + pagDevReceita.documentoPagamento.documento.credor.id),
          credorNome :            pagDevReceita.documentoPagamento.documento.credor.nome.maiusculo,
          idPacote :              pagDevReceita.pacote.id,
          exercicioDocumento :    pagDevReceita.documentoPagamento.documento.exercicio.ano,
          numeroDocumento :       pagDevReceita.documentoPagamento.numeroCadastro.numero,
          // tipoDocumento :         pagDevReceita.documentoPagamento.documento.tipoDocumento,
          tipoDocumento :            "DEVOLUCAO_RECEITA", // não está vindo na fonte de dados
          numeroDocumentoFormatado:"$pagDevReceita.documentoPagamento.numeroCadastro.numero/" + (pagDevReceita.documentoPagamento.documento.exercicio.ano+"").direita(2),        
          numeroDocumentoPagamento:pagDevReceita.documentoPagamento.numeroCadastro.numero,
          dataDocumento :         pagDevReceita.documentoPagamento.documento.data.formatar('dd/MM/yyyy'),
          valorDocumentoPagamento:pagDevReceita.documentoPagamento.valorBaixa,
          dataPacotePagamento:    pacoteAux.dataPacotePagamento,
          bancoCredor:            bancoCredor,
          agenciaCredor:          agenciaCredor,
          contaCredor:            contaCredor,
          credorCnpjCpf :         formatarCpfCnpj(pagDevReceita.documentoPagamento.documento.credor.tipo,cnpjCpfCredor)
        ]
        
      }  
    } // fim do percorrer pagDevReceita
    
    if(pAgruparPor){
      if(pAgruparPor.equals("CREDOR")){
        mapaPacotesPagamentos = mapaPacotesPagamentos.sort{a,b -> a.key.get("numeroPacotePagamentos") <=>  b.key.get("numeroPacotePagamentos") ?: a.value.get("credorNome") <=>  b.value.get("credorNome") ?: a.value.get("numeroDocumento") <=>  b.value.get("numeroDocumento") ?: a.value.get("exercicioDocumento") <=>  b.value.get("exercicioDocumento")}  
      }else if(pAgruparPor.equals("DOCUMENTO")){
        mapaPacotesPagamentos = mapaPacotesPagamentos.sort{a,b -> a.key.get("numeroPacotePagamentos") <=>  b.key.get("numeroPacotePagamentos") ?: a.value.get("numeroDocumento") <=>  b.value.get("numeroDocumento") ?: a.value.get("exercicioDocumento") <=>  b.value.get("exercicioDocumento") ?: a.value.get("credorNome") <=>  b.value.get("credorNome")}  
      }else if(pAgruparPor.equals("LIQUIDACAO")){
        mapaPacotesPagamentos = mapaPacotesPagamentos.sort{a,b -> a.key.get("numeroPacotePagamentos") <=>  b.key.get("numeroPacotePagamentos") ?: a.value.get("numeroLiquidacao") <=>  b.value.get("numeroLiquidacao") ?: a.value.get("credorNome") <=>  b.value.get("credorNome") ?: a.value.get("numeroDocumento") <=>  b.value.get("numeroDocumento") ?: a.value.get("exercicioDocumento") <=>  b.value.get("exercicioDocumento")}  
      }else if(pAgruparPor.equals("DATA")){
        mapaPacotesPagamentos = mapaPacotesPagamentos.sort{a,b -> a.key.get("numeroPacotePagamentos") <=>  b.key.get("numeroPacotePagamentos") ?: a.value.get("dataDocumento") <=>  b.value.get("dataDocumento") ?: a.value.get("credorNome") <=>  b.value.get("credorNome") ?: a.value.get("numeroDocumento") <=>  b.value.get("numeroDocumento") ?: a.value.get("exercicioDocumento") <=>  b.value.get("exercicioDocumento")}  
      }
    }
    // GERANDO DADOS PARA A FONTE DINAMICA  
    
    
    mapaPacotesPagamentos.each { chave,valor ->
      // caso os parametros dos relátorios não esteja preenchido corretamente não vamos retornar nada para o relatório;
      
      
      
      se(!gerarConteudoRelatorio){
        parar();
      }
      imprimir "$chave >> $valor"
      fonteDinamica.inserirLinha([
        idPacote:                  chave.idPacote,
        bancoEntidade:             chave.bancoEntidade,
        agenciaEntidade:           chave.agenciaContaEntidade,
        contaCorrenteEntidade:     chave.contaEntidade,
        contadorRegistrosPacote:   valor.contadorRegistrosPacote,
        valorTotalPacote:          valor.valorTotalPacote,
        idCredor:                  chave.idCredor,
        dataPacotePagamento:       chave.dataPacotePagamento,
        numeroPacotePagamentos:    chave.numeroPacotePagamentos,
        credorNome:                valor.credorNome,
        exercicioDocumento:        valor.exercicioDocumento,
        numeroDocumento:           valor.numeroDocumento,
        tipoDocumento:             valor.tipoDocumento,
        numeroDocumentoFormatado:  valor.numeroDocumentoFormatado,
        numeroDocumentoPagamento:  valor.numeroDocumentoPagamento,
        dataDocumento:             valor.dataDocumento,
        valorDocumentoPagamento:   valor.valorDocumentoPagamento,
        dataPacotePagamento:       valor.dataPacotePagamento,
        bancoCredor:               valor.bancoCredor,
        agenciaCredor:             valor.agenciaCredor,
        contaCredor:               valor.contaCredor,
        credorCnpjCpf:             valor.credorCnpjCpf,
        numeroLiquidacao:		   valor.numeroLiquidacao,
       // processoSEI:               valor.processoSEI,
        processoSEI: (
    valor.processoSEI ? valor.processoSEI : "Sem Processo"
),
        utilizaOrdemBaixa:         utilizaOrdemBaixa? "SIM" : "NAO",
        listaAssinaturas:          listaAssinaturas
      ]);  
    }
  }

retornar fonteDinamica
