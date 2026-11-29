// ALTERADO POR RODRIGO EUSTÁQUIO - DATA: 30/04/2024 -> ADEQUAÇÃO PARA NOVO SIGFIS 2024
// ALTERADO POR GABRIEL TEIXEIRA  - SIGEIN - DEV-377 - DATA:11/07/2022
// ALTERADO NUMERO CREDOR - CI-60527 - NEEMIAS/GABRIEL -- DATA:26/02/2019
// ALTERADO DESTINOS DA DIÁRIAS - CI-59968 - JOSÉ VITOR -- DATA:07/03/2019
// CORRECAO DO NUMERO DO PROCESSO DA LIQUIDACAO OU EMPENHO - CI-64690 - NEEMIAS -- DATA 24/05/2019
// ADICIONADO A "FONTE" DE ANULAÇÕES DE LIQUIDAÇÕES ANTERIORES CI-7844 GABRIEL 15/05/20
// Alterado para buscar pelo id da liquidação - Gabreil 10/08/2020
// Alterado por pedro.correa em 03/08/2026 com base no ticket 67770, criado forma de limitar o tamanho da especificação, sendo o máximo dela 3000 caracteres para evitar de bugar a geração do relatório

// COMPONENTES
utilitarios = Scripts.utilitarios_contabil_cloud.importar();

// INICIO DEFINIÇÃO DO ESQUEMA 
esquema = [
  dataLiquidacao : Esquema.caracter,
  numeroLiquidacao : Esquema.caracter,
  tipoEmpenho : Esquema.caracter,
  processoDespesa : Esquema.caracter,
  numeroEmpenho : Esquema.caracter,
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
  numeroDespesa : Esquema.caracter,
  valorEmpenho : Esquema.numero,
  valorAnlEmpenho : Esquema.numero,
  valorLiquidacao : Esquema.numero,
  valorLiquidacaoAnt : Esquema.numero,
  valorAnlLiquidacao : Esquema.numero,
  nomeCredor : Esquema.caracter,
  contaCredor : Esquema.caracter,
  nomeBanco : Esquema.caracter,
  enderecoCredor : Esquema.caracter,
  cpfCnpjCredor : Esquema.caracter,
  cidadeCredor : Esquema.caracter,
  ufCredor : Esquema.caracter,
  tipoCredor : Esquema.caracter,
  telefone : Esquema.caracter,
  especificacao : Esquema.caracter,
  processoCompra : Esquema.caracter,
  modalidade : Esquema.caracter,
  fundamento : Esquema.caracter,
  aditivo : Esquema.caracter,
  numeroContrato : Esquema.caracter,
  tipoJustifLicitacao : Esquema.caracter,
  tipoJustifContrato : Esquema.caracter,
  textoJustLicitacao : Esquema.caracter,
  textoJustContrato : Esquema.caracter,
  listaRetencoes : Esquema.lista(
    Esquema.objeto([
      retencoesDescricao : Esquema.caracter,
      retencoesValor : Esquema.numero,
      retencoesLiquidacaoValor : Esquema.numero
    ])
  ),
  valorTotalRetencao : Esquema.numero,
  valorTotalComprovante : Esquema.numero,
  listaComprovantes : Esquema.lista(
    Esquema.objeto([
      comprovantesTipo : Esquema.caracter,
      comprovantesNumero : Esquema.caracter,
      comprovantesData : Esquema.caracter,
      comprovantesValor : Esquema.numero
    ])),
  diariaNumero : Esquema.caracter,
  diariaData : Esquema.caracter,
  diariaCredor : Esquema.caracter,
  diariaFinalidade : Esquema.caracter,
  diariaValorTotal: Esquema.numero,
  listaDiarias : Esquema.lista(
    Esquema.objeto([
      diariaDestino : Esquema.caracter,
      diariaDestinoUf : Esquema.caracter, 
      diariaOrigem : Esquema.caracter,
      diariaOrigemUf : Esquema.caracter,
      diariaDataPartida : Esquema.caracter,
      diariaHoraPartida : Esquema.caracter,
      diariaDataRetorno : Esquema.caracter,
      diariaHoraRetorno : Esquema.caracter,
      diariaNatureza : Esquema.caracter,
      diariaValor: Esquema.numero,
      diariaQuantidade: Esquema.numero
    ])),
  
  empenhoIdentificador: Esquema.caracter,
  cpfsResponsaveis: Esquema.caracter,
  folhaMesReferencia: Esquema.caracter,
  folhaAnoReferencia: Esquema.caracter,
  
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  	listaResumo: Esquema.lista(
      Esquema.objeto([
        unidade: Esquema.caracter,
        liquidacao: Esquema.caracter,
        valorLiquidacao: Esquema.numero
      ])
    )
];

// FONTE DINAMICA
fonte = Dados.dinamico.v2.novo(esquema);

// PARÂMETROS
listaIdsLiqs = parametros.id.selecionados.valor;
numerosLiquidacao = parametros.liquidacao?.selecionados?.valor?:nulo;
assinatura = parametros.assinatura?.valor?:"Liquidação"; 
exercicio = parametros.exercicio?.valor?:nulo;
entidade  = parametros.entidade?.valor?:nulo;
assinatura = assinatura == 'Liquidação'?"'Liquidação', 'LIQUIDAÇÃO'":"'$assinatura'"
ehValido = true;
ehAmbienteSistema = true;
liquidacaoIn = parametros.liquidacaoIn?.valor?:nulo;
liquidacaoFin = parametros.liquidacaoFin?.valor?:nulo;
limitarEspecificacao = parametros.limitarEspecificacao?.selecionado?.valor?:"3000"

imprimir "liquidacaoIn: $liquidacaoIn ---- liquidacaoFin: $liquidacaoFin"

// pegando numero de liquidação conforme o range.
/*se(liquidacaoIn != nulo && liquidacaoFin){
numerosLiquidacao = []

percorrer(liquidacaoIn..liquidacaoFin){ liquiNum ->
numerosLiquidacao << liquiNum
}
}*/


// vamos criar o criterio com base nessa condição.
se(Integer.valueOf(listaIdsLiqs[0]) == 0){
  ehAmbienteSistema = false; // informo se a nota  é de ambiente do sistema ou não.
  // verifica se os parâmeros estão preenchidos.
  se((numerosLiquidacao == nulo && liquidacaoIn == nulo && liquidacaoFin == nulo) || exercicio == nulo || entidade == nulo){
    ehValido = false;
  }senao{
    se(numerosLiquidacao != nulo){
      numerosLiquidacao = numerosLiquidacao.unique();
      numerosLiquidacao = numerosLiquidacao.join(",");
    }
  }
}senao{
  listaIdsLiqs = listaIdsLiqs.join(",");
}

//MAPAS, LISTAS e VARIAVEIS

//PRIMEIRO BLOCO DE INFORMAÇÕES
dataLiquidacao = "";
numeroLiquidacao = "";
tipoEmpenho = "";
numeroProcessoDespesa = "";
anoProcessoDespesa = "";
processoDespesa = "";
numeroEmpenho = "";

//SEGUNDO BLOCO DE INFORMAÇÕES
numeroOrgao = "";
descricaoOrgao = "";
numeroUnidade = "";
descricaoUnidade = "";
numeroFuncional = "";
descricaoFuncional = "";
numeroProjAtiv = "";
descricaoProjAtiv = "";
numeroNaturezaDespesa = "";
descricaoNaturezaDespesa = "";
numeroRecurso = "";
descricaoRecurso = "";
numeroDespesa = "";
dataC = "";

//TERCEIRO BLOCO DE INFORMAÇÕES
valorEmpenho = 0.0;
valorAnlEmpenho = 0.0;
valorLiquidacao = 0.0;
valorLiquidacaoAnt = 0.0;
valorAnlLiquidacao = 0.0;

//QUARTO BLOCO DE INFORMAÇÕES
nomeCredor = "";
contaCredor = "";
nomeBanco = "";
enderecoCredor = "";
cpfCnpjCredor = "";
cidadeCredor = "";
ufCredor = "";
tipoCredor = "";
telefone = "";
especificacao = "";

//QUINTO BLOCO DE INFORMAÇÕES
valorTotalRetencao = 0.0;
valorTotalComprovante = 0.0;

//SEXTO BLOCO DE INFORMAÇÕES
processoCompra = "";
modalidade = "";
fundamento = "";
aditivo = "";
numeroContrato = "";
tipoJustifLicitacao = "";
tipoJustifContrato = "";
textoJustLicitacao = "";
textoJustContrato = "";

// BLOCO DO TCE/RJ
empenhoIdentificador = ""
cpfsResponsaveis = ""
folhaMesReferencia = ""
folhaAnoReferencia = ""

//SETIMO BLOCO DE INFORMAÇÕES
diariaNumero = "";
diariaData = "";
diariaCredor = "";
diariaFinalidade = "";
diariaValorTotal = 0.0;

// BLOCO DA PÁGINA FINAL
listaFonte = []
listaResumo = []

//FONTE LIQUIDACOES DE EMPENHOS
se(ehValido){
  fonteLiquidacao = Dados.contabilidade.v1.liquidacoesEmpenhos; 
  
  camposLiquidacoes = "id, data, numeroCadastro.numero, valor, especificacao";
  camposLiquidacoes += ", exercicio.ano, entidade.id";
  camposLiquidacoes += ", camposAdicionais(padrao(mesFolha, anoFolha))"
  camposLiquidacoes += ", camposAdicionais(padrao(cpfResponsavel1, cpfResponsavel2, cpfResponsavel3))"
  camposLiquidacoes += ", empenho.camposAdicionais.padrao(processo_desp,ano_processo_desp)";
  camposLiquidacoes += ", empenho(identificador, id, numero, numeroCadastro.numero, valor, data, tipo)";
  camposLiquidacoes += ", empenho.despesa(numero)";
  camposLiquidacoes += ", empenho.despesa.organograma(numero, descricao)";
  camposLiquidacoes += ", empenho.despesa.organograma.organogramaPai(numero, descricao)";
  camposLiquidacoes += ", empenho.despesa.funcao(numero, descricao)";
  camposLiquidacoes += ", empenho.despesa.subfuncao(numero, descricao)";
  camposLiquidacoes += ", empenho.despesa.programa(numero,descricao)";
  camposLiquidacoes += ", empenho.despesa.acao(numero,descricao)";
  camposLiquidacoes += ", empenho.natureza(numero,descricao)";
  camposLiquidacoes += ", empenho.recursoVinculo.recurso(id, numero, descricao, tipo)";
  camposLiquidacoes += ", empenho.credor(id, nome, tipo)";
  camposLiquidacoes += ", empenho.credor.credorFisica.pessoaFisica.cpf";
  camposLiquidacoes += ", empenho.credor.credorJuridica.pessoaJuridica.cnpj";
  camposLiquidacoes += ", empenho.diaria.credor(id, nome, tipo)";
  camposLiquidacoes += ", empenho.diaria.credor.credorFisica.pessoaFisica.cpf";
  camposLiquidacoes += ", empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj";
  camposLiquidacoes += ", empenho.diaria.numeroCadastro.numero";
  camposLiquidacoes += ", empenho.precatorio.credor(id, nome, tipo)";
  camposLiquidacoes += ", empenho.precatorio.credor.credorFisica.pessoaFisica.cpf";
  camposLiquidacoes += ", empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj";
  camposLiquidacoes += ", empenho.divida.credor(id, nome, tipo)";
  camposLiquidacoes += ", empenho.divida.credor.credorFisica.pessoaFisica.cpf";
  camposLiquidacoes += ", empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj";
  camposLiquidacoes += ", empenho.contaBancariaCredor.conta.agencia.numeroAgencia, empenho.contaBancariaCredor.conta.numero, empenho.contaBancariaCredor.conta.agencia.digitoAgencia, empenho.contaBancariaCredor.conta.banco.nome";
  camposLiquidacoes += ", empenho.camposAdicionais.padrao(processo_desp, ano_processo_desp, processo_compra, modalidade, fundamento, tipo_justif_licitacao, tipo_justif_contrato, texto_just_contrato, texto_just_licitacao, aditivo, contrato)";
  camposLiquidacoes += ", camposAdicionais.padrao(processo_desp, ano_processo_desp, diaria)";
  camposLiquidacoes += ", empenho.camposAdicionais.padrao(numeroAtoJuridicoTCE, codigoTipoAtoJuridico, codigoUnidGestoraAtoJurid, justAtoJuridico)"
  camposLiquidacoes += ", empenho.camposAdicionais.padrao(numeroInstrumentoPrevTCE, codigoTipoInstrumentoPrev, codigoUnidGestoraInstPrev, justInstrumentoPrevio)"
  
  se(!ehAmbienteSistema){
    criterioLiquidacoes = "exercicio.ano = $exercicio and entidade.id = $entidade";
    se(liquidacaoIn != nulo){
      criterioLiquidacoes += " and numeroCadastro.numero >= $liquidacaoIn"
    }
    se(liquidacaoFin != nulo){
      criterioLiquidacoes += " and numeroCadastro.numero <= $liquidacaoFin"
    }
    se(numerosLiquidacao != nulo){
      criterioLiquidacoes += " and numeroCadastro.numero in ($numerosLiquidacao)";
    }
  }senao{
    criterioLiquidacoes = "id in ($listaIdsLiqs)";
  }
  
  imprimir "criterioLiquidacoes: $criterioLiquidacoes"
  /*  
    se(!ehAmbienteSistema && liquidacaoIn == nulo){
    	criterioLiquidacoes = "numeroCadastro.numero in ($numerosLiquidacao) and exercicio.ano = $exercicio and entidade.id = $entidade";
    }senao{
    	criterioLiquidacoes = "id in ($listaIdsLiqs)";
  	}
  */
  
  ordernacaoLiquidacoes = "empenho.exercicio.ano, empenho.numeroCadastro.numero, exercicio.ano, numeroCadastro.numero";
  
  primeiraLiquidacao = fonteLiquidacao.busca(campos: camposLiquidacoes, criterio: criterioLiquidacoes, primeiro: true);
  exercicioAux    = primeiraLiquidacao.exercicio.ano
  entidadeAux     = primeiraLiquidacao.entidade.id;
  
  // pegando os parametros orçamentários do exercicio
  configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicioAux);
  
  // pegando os ids das configurações do exercicio retornada pelo componente anterior
  idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"}
  idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"}
  idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"}
  
  // pegando as formatações das mascaras de configurações do sistema
  mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
  mascaraOrganograma 	 = utilitarios.formatacaoMascara(idOrganograma);
  mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);
  
  fonteLiquidacao = fonteLiquidacao.busca(campos: camposLiquidacoes, criterio: criterioLiquidacoes, ordenacao: ordernacaoLiquidacoes);
  
  percorrer(fonteLiquidacao){ liquidacoesEmpenhos ->
    imprimir "-------------------------------------------";
    imprimir "DADOS DA LIQUIDAÇÃO: " + liquidacoesEmpenhos;
    vLiquidacaoData = liquidacoesEmpenhos.data.formatar("yyyy-MM-dd");
    vEmpenhoId = liquidacoesEmpenhos.empenho.id;
    vLiquidacaoId = liquidacoesEmpenhos.id;
    vLiquidacaoAno = liquidacoesEmpenhos.exercicio.ano;
    vEntidadeId = liquidacoesEmpenhos.entidade.id;
    vDiariaNumero = liquidacoesEmpenhos.empenho.diaria?.numeroCadastro?.numero?:"";
    imprimir "vDiariaNumero: $vDiariaNumero";
    
    //PRIMEIRO BLOCO DE INFORMAÇÕES
    dataLiquidacao = liquidacoesEmpenhos.data.formatar("dd/MM/yyyy");
    numeroLiquidacao = liquidacoesEmpenhos.numeroCadastro.numero + "/" + liquidacoesEmpenhos.data.formatar("yyyy");
    tipoEmpenho = liquidacoesEmpenhos.empenho.tipo;
    numeroProcessoDespesa = liquidacoesEmpenhos.camposAdicionais?.padrao?.processo_desp?:liquidacoesEmpenhos.empenho.camposAdicionais?.padrao?.processo_desp?:"";
    anoProcessoDespesa = liquidacoesEmpenhos.camposAdicionais?.padrao?.ano_processo_desp?:liquidacoesEmpenhos.empenho.camposAdicionais?.padrao?.ano_processo_desp?:"";
    numeroEmpenho = liquidacoesEmpenhos.empenho.numeroCadastro.numero + "/" + liquidacoesEmpenhos.empenho.data.formatar("yyyy");
    imprimir "----------------------"
    imprimir "Numero do empenho: $numeroEmpenho"
    imprimir "----------------------"
    dataC = liquidacoesEmpenhos.data
    //SEGUNDO BLOCO DE INFORMAÇÕES
    numeroOrgao = utilitarios.formatarCampo(mascaraOrganograma, liquidacoesEmpenhos.empenho.despesa.organograma.organogramaPai.numero);
    descricaoOrgao = liquidacoesEmpenhos.empenho.despesa.organograma.organogramaPai.descricao;
    numeroUnidade = utilitarios.formatarCampo(mascaraOrganograma,liquidacoesEmpenhos.empenho.despesa.organograma.numero);
    descricaoUnidade = liquidacoesEmpenhos.empenho.despesa.organograma.descricao;
    numeroFuncional = liquidacoesEmpenhos.empenho.despesa.funcao.numero + "."  + liquidacoesEmpenhos.empenho.despesa.subfuncao.numero + "." + liquidacoesEmpenhos.empenho.despesa.programa.numero;
    descricaoFuncional = liquidacoesEmpenhos.empenho.despesa.programa.descricao;
    numeroProjAtiv = liquidacoesEmpenhos.empenho.despesa.acao.numero;
    descricaoProjAtiv = liquidacoesEmpenhos.empenho.despesa.acao.descricao;
    numeroNaturezaDespesa = utilitarios.formatarCampo(mascaraNaturezaDespesa,liquidacoesEmpenhos.empenho.natureza.numero);
    descricaoNaturezaDespesa = liquidacoesEmpenhos.empenho.natureza.descricao;
    
    numeroRecurso = utilitarios.formatarCampo(mascaraRecurso,liquidacoesEmpenhos?.empenho?.recursoVinculo?.recurso?.numero?:numeroRecurso)
    descricaoRecurso = liquidacoesEmpenhos.empenho.recursoVinculo.recurso.descricao;
    
    numeroDespesa = liquidacoesEmpenhos.empenho.despesa.numero;  
    
    //Comentado essa parte do código pois estava trazendo o recurso errado do empenho, ticket 30880
    /* 
      //ATUALIZANDO O RECURSO VINCULADO    
      numeroRecurso = liquidacoesEmpenhos.empenho.recursoVinculo.recurso.numero
      imprimir "TESTE -- $numeroRecurso"
      descricaoRecurso = liquidacoesEmpenhos.empenho.recursoVinculo.recurso.descricao;
      
      fonteRelacionamentoRecurso = Dados.contabilidade.v1.relacionamentoRecurso;    
      filtroRelacionamentoRecurso = "recursoOrigem.id = $liquidacoesEmpenhos.empenho.recursoVinculo.recurso.id "    
      dadosRelacionamentoRecurso = fonteRelacionamentoRecurso.busca(criterio: filtroRelacionamentoRecurso,campos: "id, recursoDestino(numero, id, tipo, descricao), recursoOrigem(id,numero, descricao, tipo)", primeiro:true)
      numeroRecurso = utilitarios.formatarCampo(mascaraRecurso,dadosRelacionamentoRecurso?.recursoDestino?.numero?:numeroRecurso)
      imprimir "TESTE 2 -- $numeroRecurso"
      descricaoRecurso = dadosRelacionamentoRecurso?.recursoDestino?.descricao?:descricaoRecurso
    */         
    
    //TERCEIRO BLOCO DE INFORMAÇÕES
    valorEmpenho = liquidacoesEmpenhos.empenho.valor;
    valorLiquidacao = liquidacoesEmpenhos.valor;
    
    //VALOR DA ANULAÇÃO DE EMPENHOS
    anlEmpenhos = Dados.contabilidade.v1.anulacoes.empenhos;
    camposAnlEmpenhos = "empenho.numero, anulacao(id, valor)";
    criteriosAnlEmpenhos = "anulacao.data < $vLiquidacaoData and anulacao.exercicio.ano = $vLiquidacaoAno and anulacao.entidade.id = $vEntidadeId and empenho.id = $vEmpenhoId";
    anlEmpenhos = anlEmpenhos.busca(campos:camposAnlEmpenhos, criterio: criteriosAnlEmpenhos);
    valorAnlEmpenho = 0.0;
    percorrer(anlEmpenhos){ anlEmpenho ->
      imprimir "-------------------------------------------";
      imprimir "VALOR ANL EMP: " + anlEmpenho.anulacao.valor;
      valorAnlEmpenho += anlEmpenho.anulacao.valor?:0;
    }
    
    //VALOR DAS LIQUIDAÇÕES ANTERIORES
    liquidacoesAnt = Dados.contabilidade.v1.liquidacoesEmpenhos;
    camposLiquidacoesAnt = "empenho.numero, data, valor, numeroCadastro.numero, empenho.numeroCadastro.numero";
    criteriosLiquidacoesAnt = "empenho.id = $vEmpenhoId and data <= $vLiquidacaoData and entidade.id = $vEntidadeId and (id < $vLiquidacaoId and exercicio.ano = $vLiquidacaoAno or exercicio.ano < $vLiquidacaoAno)";
    liquidacoesAnt = liquidacoesAnt.busca(campos:camposLiquidacoesAnt, criterio: criteriosLiquidacoesAnt);
    valorLiquidacaoAnt = 0.0;
    percorrer(liquidacoesAnt){ liquidacoesAnt -> 
      imprimir "-------------------------------------------";
      imprimir "VALOR LIQ ANT: " + liquidacoesAnt.valor;
      valorLiquidacaoAnt += liquidacoesAnt.valor?:0;
    }
    
    //VALOR DA ANULAÇÃO DA LIQUIDAÇÃO
    anlLiquidacoes = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
    camposAnlLiquidacoes = "liquidacao.empenho.numeroCadastro.numero, anulacao(data, valor)";
    criteriosAnlLiquidacoes = "anulacao.data <= $vLiquidacaoData and liquidacao.id = $vLiquidacaoId";
    anlLiquidacoes = anlLiquidacoes.busca(campos:camposAnlLiquidacoes, criterio: criteriosAnlLiquidacoes);
    valorAnlLiquidacao = 0.0;
    percorrer(anlLiquidacoes){ anlLiquidacao ->  
      imprimir "-------------------------------------------";
      imprimir "VALOR ANL LIQ: " + anlLiquidacao.anulacao.valor;
      valorAnlLiquidacao += anlLiquidacao.anulacao.valor?:0;
    }
    
    //VALOR DA ANULAÇÃO DAS LIQUIDAÇÃO ANTERIORES
    
    anlLiquidacoesAnt = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
    criteriosAnlLiquidacoesAnt = "liquidacao.empenho.id = $vEmpenhoId and liquidacao.data <= $vLiquidacaoData and liquidacao.entidade.id = $vEntidadeId"
    criteriosAnlLiquidacoesAnt += " and (liquidacao.id < $vLiquidacaoId and liquidacao.exercicio.ano = $vLiquidacaoAno or liquidacao.exercicio.ano < $vLiquidacaoAno)";
    anlLiquidacoesAnt = anlLiquidacoesAnt.busca(campos:camposAnlLiquidacoes, criterio: criteriosAnlLiquidacoesAnt);
    percorrer(anlLiquidacoesAnt){ anlLiquidacao ->  
      imprimir "-------------------------------------------";
      imprimir "VALOR ANL LIQ ANT: " + anlLiquidacao.anulacao.valor;
      valorLiquidacaoAnt -= anlLiquidacao.anulacao.valor?:0;
    }
    
    //QUARTO BLOCO DE INFORMAÇÕES
    
    // INFORMAÇÕES SOBRE O CREDOR
    idCredor = "";
    se(liquidacoesEmpenhos.empenho.identificador in ["CREDOR", "CONVENIO", "ADIANTAMENTO", "PROCESSO", "CONTRATO", "FOLHA", "DIARIA"]){
      idCredor = liquidacoesEmpenhos.empenho.credor.id;
      nomeCredor = liquidacoesEmpenhos.empenho.credor.nome;
      tipoCredor = liquidacoesEmpenhos.empenho.credor.tipo;
      cpf = liquidacoesEmpenhos.empenho.credor.credorFisica.pessoaFisica.cpf
      cnpj = liquidacoesEmpenhos.empenho.credor.credorJuridica.pessoaJuridica.cnpj;
      cpfCnpjCredor = cpf?:cnpj;
      contaCredor = liquidacoesEmpenhos.empenho.contaBancariaCredor.conta.agencia.numeroAgencia+"-"+liquidacoesEmpenhos.empenho.contaBancariaCredor.conta.agencia.digitoAgencia +"  "+ liquidacoesEmpenhos.empenho.contaBancariaCredor.conta.numero;
      nomeBanco = liquidacoesEmpenhos.empenho.contaBancariaCredor.conta.banco.nome;
    }senao{
      se(liquidacoesEmpenhos.empenho.identificador in ["PRECATORIO"]){
        idCredor = liquidacoesEmpenhos.empenho.precatorio.credor.id;
        nomeCredor = liquidacoesEmpenhos.empenho.precatorio.credor.nome;
        tipoCredor = liquidacoesEmpenhos.empenho.precatorio.credor.tipo;
        cpf = liquidacoesEmpenhos.empenho.precatorio.credor.credorFisica.pessoaFisica.cpf;
        cnpj = liquidacoesEmpenhos.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj; 
        cpfCnpjCredor = cpf?:cnpj;
        contaCredor = liquidacoesEmpenhos.empenho.contaBancariaCredor.conta.agencia.numeroAgencia+"-"+liquidacoesEmpenhos.empenho.contaBancariaCredor.conta.agencia.digitoAgencia +"  "+ liquidacoesEmpenhos.empenho.contaBancariaCredor.conta.numero
        nomeBanco = liquidacoesEmpenhos.empenho.contaBancariaCredor.conta.banco.nome;
      }senao{
        se(liquidacoesEmpenhos.empenho.identificador in ["DIVIDA"]){
          idCredor = liquidacoesEmpenhos.empenho.divida.credor.id;
          nomeCredor = liquidacoesEmpenhos.empenho.divida.credor.nome;
          tipoCredor = liquidacoesEmpenhos.empenho.divida.credor.tipo;
          cpf = liquidacoesEmpenhos.empenho.divida.credor.credorFisica.pessoaFisica.cpf;
          cnpj = liquidacoesEmpenhos.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj;
          cpfCnpjCredor = cpf?:cnpj;
          contaCredor = liquidacoesEmpenhos.empenho.contaBancariaCredor.conta.agencia.numeroAgencia+"-"+liquidacoesEmpenhos.empenho.contaBancariaCredor.conta.agencia.digitoAgencia +"  "+ liquidacoesEmpenhos.empenho.contaBancariaCredor.conta.numero
          nomeBanco = liquidacoesEmpenhos.empenho.contaBancariaCredor.conta.banco.nome;
        }
      }
    }
    
    //ENDEREÇOS DOS CREDORES
    enderecos = Dados.contabilidade.v1.enderecos;
    camposEnderecos = "credor.id, logradouro.nome, municipio.nome, municipio.estado.uf, numero";
    criteriosEnderecos = "credor.id = $idCredor and (principal = true or principal is null)"
    enderecos = enderecos.busca(campos: camposEnderecos, criterio: criteriosEnderecos);
    percorrer(enderecos){ endereco ->
      enderecoCredor = endereco.logradouro.nome + ", " + endereco.numero;
      cidadeCredor = endereco.municipio.nome;
      ufCredor = endereco.municipio.estado.uf;
      imprimir "Endereco: $endereco.logradouro; Cidade: $cidadeCredor; uf: $ufCredor";
    }
    
    //TELEFONES DOS CREDORES
    numeroTel = "";
    telefones = Dados.contabilidade.v1.telefones;
    camposTelefones = "numero, credor.id, tipo";
    criteriosTelefones = "credor.id = $idCredor and (principal = true or principal is null)";
    telefones = telefones.busca(campos:camposTelefones, criterio: criteriosTelefones);
    percorrer(telefones){ telefone ->
      numeroTel = telefone.numero?:"";
      se (numeroTel != ""){
        numeroTel = utilitarios.formatacoesUtilitarias("TELEFONE", numeroTel);
      }
    }
    especificacao = liquidacoesEmpenhos.especificacao;
    
    //QUINTO BLOCO DE INFORMAÇÕES
    
    //INFORMAÇÕES SOBRE OS COMPROVANTES
    comprovantes = Dados.contabilidade.v1.comprovantesLiquidacoes;
    camposComprovantes = "liquidacao.id, comprovanteVinculo.comprovante.tipo.descricao, comprovanteVinculo.comprovante(id, numero, data, valor)";  
    criteriosComprovantes = "liquidacao.id = $vLiquidacaoId and liquidacao.exercicio.ano = $vLiquidacaoAno and liquidacao.entidade.id = $vEntidadeId";
    comprovantes = comprovantes.busca(campos:camposComprovantes, criterio: criteriosComprovantes);
    
    listaComprovantes = [];
    vValorTotalComprovantes = 0;
    percorrer(comprovantes){ comprovante -> 
      listaComprovantes << [
        comprovantesTipo : comprovante.comprovanteVinculo.comprovante.tipo.descricao,
        comprovantesNumero : comprovante.comprovanteVinculo.comprovante.numero,
        comprovantesData : comprovante.comprovanteVinculo.comprovante.data.formatar("dd/MM/yyyy"),
        comprovantesValor : comprovante.comprovanteVinculo.comprovante.valor
      ]; 
      vValorTotalComprovantes += comprovante.comprovanteVinculo.comprovante.valor;
    }
    //INFORMAÇÕES SOBRE AS RETENÇÕES
    retencoes = Dados.contabilidade.v1.retencoes.liquidacoes;
    camposRetencoes = "liquidacao.id, retencaoVinculo.retencaoExercicio.retencao(id, descricao), retencaoVinculo.valor, liquidacao.valor";
    criteriosRetencoes = "liquidacao.id = $vLiquidacaoId and liquidacao.exercicio.ano = $vLiquidacaoAno and liquidacao.entidade.id = $vEntidadeId";
    retencoes = retencoes.busca(campos:camposRetencoes, criterio: criteriosRetencoes);
    
    listaRetencoes = [];
    vValorTotalRetencao = 0;
    percorrer(retencoes){ retencao ->
      listaRetencoes << [
        retencoesDescricao : retencao.retencaoVinculo.retencaoExercicio.retencao.descricao,
        retencoesValor : retencao.retencaoVinculo.valor
      ];
      vValorTotalRetencao += retencao.retencaoVinculo.valor; 
    }
    
    //SEXTO BLOCO DE INFORMAÇÕES
    processoCompra = liquidacoesEmpenhos.empenho.camposAdicionais.padrao.processo_compra?:"";
    modalidade = liquidacoesEmpenhos.empenho.camposAdicionais.padrao.modalidade?.descricao?.maiusculo?:"";
    fundamento = liquidacoesEmpenhos.empenho.camposAdicionais.padrao.fundamento?.descricao?.maiusculo?:"";
    tipoJustifLicitacao = liquidacoesEmpenhos.empenho.camposAdicionais.padrao.tipo_justif_licitacao?.descricao?.maiusculo?:"";
    tipoJustifContrato = liquidacoesEmpenhos.empenho.camposAdicionais.padrao.tipo_justif_contrato?.descricao?.maiusculo?:"";
    textoJustLicitacao = liquidacoesEmpenhos.empenho.camposAdicionais.padrao.texto_just_licitacao?:"";
    textoJustContrato = liquidacoesEmpenhos.empenho.camposAdicionais.padrao.texto_just_contrato?:"";
    aditivo = liquidacoesEmpenhos.empenho.camposAdicionais.padrao.aditivo?:"";
    numeroContrato = liquidacoesEmpenhos.empenho.camposAdicionais.padrao.contrato?:"";
    
    // INÍCIO BLOCO DO TCE/RJ
    empenhoIdentificador = liquidacoesEmpenhos.empenho.identificador
    
    ResponsaveisLiquidacao = []
    cpfResponsavel1 = liquidacoesEmpenhos.camposAdicionais?.padrao?.cpfResponsavel1?:""
    se (cpfResponsavel1 != "") { ResponsaveisLiquidacao << [CPF: cpfResponsavel1] }
    cpfResponsavel2 = liquidacoesEmpenhos.camposAdicionais?.padrao?.cpfResponsavel2?:""
    se (cpfResponsavel2 != "") { ResponsaveisLiquidacao << [CPF: cpfResponsavel2] }
    cpfResponsavel3 = liquidacoesEmpenhos.camposAdicionais?.padrao?.cpfResponsavel3?:""
    se (cpfResponsavel3 != "") { ResponsaveisLiquidacao << [CPF: cpfResponsavel3] }
    
    cpfsResponsaveis = ResponsaveisLiquidacao.join(", ")
    
    folhaMesReferencia = liquidacoesEmpenhos.camposAdicionais?.padrao?.mesFolha?:""
    folhaAnoReferencia = liquidacoesEmpenhos.camposAdicionais?.padrao?.anoFolha?:""
    // FIM BLOCO DO TCE/RJ
    
    //SETIMO BLOCO DE INFORMAÇÕES
    //INFORMAÇÕES SOBRE AS DIÁRIAS
    listaDiarias = [];
    se(vDiariaNumero != ""){
      diarias = Dados.contabilidade.v1.diarias;
      camposDiarias = "id, numeroCadastro.numero, data, credor.nome, finalidade, valor, exercicio.ano";  
      criteriosDiarias = "numeroCadastro.numero = $vDiariaNumero and exercicio.ano = $vLiquidacaoAno and entidade.id = $vEntidadeId";
      diarias = diarias.busca(campos:camposDiarias, criterio: criteriosDiarias);
      
      vValorTotalDiarias = 0;
      percorrer(diarias){ diaria -> 
        diariaNumero = diaria.numeroCadastro.numero + "/" + diaria.exercicio.ano;
        diariaData = diaria.data.formatar("dd/MM/yyyy");
        diariaCredor = diaria.credor.nome;
        diariaFinalidade = diaria.finalidade;
        diariaValorTotal = diaria.valor;
        
        destinoDiarias = Dados.contabilidade.v1.destinosDiarias;
        camposDestinaDiarias = "municipioDestino(nome, uf), municipioOrigem(nome, uf), dataPartida, horaPartida, dataRetorno, horaRetorno, natureza(descricao), valor, quantidade";
        criterioDestinoDiarias = "diaria.id = $diaria.id";
        
        destinoDiarias = destinoDiarias.busca(campos: camposDestinaDiarias, criterio: criterioDestinoDiarias)
        
        percorrer (destinoDiarias) { destinoDiaria ->
          listaDiarias << [
            diariaDestino : destinoDiaria.municipioDestino.nome,
            diariaDestinoUf : destinoDiaria.municipioDestino.uf, 
            diariaOrigem : destinoDiaria.municipioOrigem.nome,
            diariaOrigemUf : destinoDiaria.municipioOrigem.uf,
            diariaDataPartida : destinoDiaria.dataPartida.formatar("dd/MM/yyyy"),
            diariaHoraPartida : destinoDiaria.horaPartida.formatar("HH:mm"),
            diariaDataRetorno : destinoDiaria.dataRetorno.formatar("dd/MM/yyyy"),
            diariaHoraRetorno : destinoDiaria.horaRetorno.formatar("HH:mm"),
            diariaNatureza : destinoDiaria.natureza.descricao,
            diariaValor: destinoDiaria.valor,
            diariaQuantidade: destinoDiaria.quantidade
          ]; 
          vValorTotalDiarias += destinoDiaria.valor
        }
      }
    }
    imprimir "LISTA DIÁRIA: $listaDiarias";
    //OITAVO BLOCO DE INFORMAÇÕES
    
    // INFORMAÇÕES SOBRE A ASSINATURA
    fonteAssinaturas    = Dados.contabilidade.v1.assinatura;
    camposAssinatura    = "grupoConfiguracaoAssinatura(id,descricao),assinante(id,nome,cpfFormatado,funcao,complemento),dataInicial,dataFinal"
    criteriosAssinantes = "entidade.id = $vEntidadeId and grupoConfiguracaoAssinatura.descricao in ($assinatura)";
    ordenacaoAssinatura = "assinante.ordem asc"
    fonteAssinaturas    = fonteAssinaturas.busca(campos:camposAssinatura, criterio: criteriosAssinantes, ordenacao: ordenacaoAssinatura);
    fonteAssinaturas = fonteAssinaturas.findAll{s -> s.dataInicial <= dataC && s.dataFinal >= dataC}
    listaAssinaturas    = [] 
    
    percorrer(fonteAssinaturas){ assinatura ->      
      
      listaAssinaturas << [
        nome: assinatura.assinante.nome,
        cpf: assinatura.assinante.cpfFormatado,
        funcao: assinatura.assinante.funcao, 
        complemento: assinatura.assinante.complemento
      ];
    }
    processoDespesa = "$numeroProcessoDespesa/$anoProcessoDespesa";
    
    //Limitando tamanho da especificação, porque ela é demonstrada no cabeçalho e como o cabeçalho repete
    //obrigatoriamente em todas as páginas, se ele for muito grande buga a geração do relatório
    se(especificacao.size() > Numeros.numero(limitarEspecificacao)){
      especificacao = especificacao.take(Numeros.numero(limitarEspecificacao).toInteger()) + " [...]"
    }
    
    listaFonte << [
      dataLiquidacao : dataLiquidacao,
      numeroLiquidacao : numeroLiquidacao,
      tipoEmpenho : tipoEmpenho,
      processoDespesa : processoDespesa,
      numeroEmpenho : numeroEmpenho,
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
      numeroDespesa : numeroDespesa,
      valorEmpenho : valorEmpenho,
      valorLiquidacao : valorLiquidacao,
      valorAnlEmpenho : valorAnlEmpenho,
      valorLiquidacaoAnt : valorLiquidacaoAnt,
      valorAnlLiquidacao : valorAnlLiquidacao,
      nomeCredor : nomeCredor,
      contaCredor : contaCredor,
      nomeBanco : nomeBanco,
      enderecoCredor : enderecoCredor,
      cpfCnpjCredor : cpfCnpjCredor,
      cidadeCredor : cidadeCredor,
      ufCredor : ufCredor,
      tipoCredor: tipoCredor,
      telefone : numeroTel,
      especificacao : especificacao,
      processoCompra : processoCompra,
      modalidade : modalidade,
      fundamento : fundamento,
      tipoJustifLicitacao : tipoJustifLicitacao,
      tipoJustifContrato : tipoJustifContrato,
      textoJustLicitacao : textoJustLicitacao,
      textoJustContrato : textoJustContrato,
      aditivo : aditivo,
      numeroContrato : numeroContrato,
      listaRetencoes : listaRetencoes,
      valorTotalRetencao : vValorTotalRetencao,
      valorTotalComprovante : vValorTotalComprovantes,
      listaComprovantes : listaComprovantes,
      diariaNumero : diariaNumero,
      diariaData : diariaData,
      diariaCredor : diariaCredor,
      diariaFinalidade : diariaFinalidade,
      diariaValorTotal : diariaValorTotal,
      listaDiarias : listaDiarias,
      empenhoIdentificador: empenhoIdentificador,
      cpfsResponsaveis: cpfsResponsaveis,
      folhaMesReferencia: folhaMesReferencia,
      folhaAnoReferencia: folhaAnoReferencia,
      listaAssinaturas : listaAssinaturas
    ]
  }
  
  listaResumo = listaFonte.collect{[
    unidade: it.numeroUnidade+" - "+it.descricaoUnidade,
    liquidacao: it.numeroLiquidacao,
    valorLiquidacao: it.valorLiquidacao
  ]}
  
  listaFonte.each{ l ->
    l.listaResumo = listaResumo
    l.listaAssinaturas = listaFonte.collect{it.listaAssinaturas}.flatten().unique()
    
    // inserindo linha dentro da fonte dinamica
    fonte.inserirLinha(l);	
  }
}

retornar fonte