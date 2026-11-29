
// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()

/*******************************************
Cria a definição da fonte de dados dinâmica
********************************************/
esquema = [ numeroAnulacaoDE: Esquema.caracter,
           anoAnulacaoDE: Esquema.caracter,
           dataAnulacaoDE: Esquema.caracter,
           valorAnulacaoDE: Esquema.numero,
           motivoAnulacao: Esquema.caracter,
           numeroDespesaExtra: Esquema.caracter,
           valorDespesaExtra: Esquema.numero,
           totalAnulacao: Esquema.numero,
           valorTotalDE: Esquema.numero,
           listaOrgaoUnidade: Esquema.caracter,
           tipoRecursoDE: Esquema.caracter,
           listaClassifDE: Esquema.objeto([ descricaoClassif: Esquema.caracter,
                                           valorClassif: Esquema.numero,
                                           listaRecursosClassifDE: Esquema.objeto([ numeroRecursoClassifDE: Esquema.caracter,
                                                                                   descricaoRecursoClassifDE: Esquema.caracter,
                                                                                   valorRecursoClassifDE: Esquema.numero ]) ]),
           nomeCredor: Esquema.caracter,
           cpfCnpjCredor: Esquema.caracter,
           descricaoCpfCnpjCredor: Esquema.caracter,
           inscricaoEstadualCredor: Esquema.caracter,
           cidadeCredor: Esquema.caracter,
           bairroCredor: Esquema.caracter,
           enderecoCredor: Esquema.caracter,
           cepCredor: Esquema.caracter,
           numeroCredor: Esquema.caracter,
           ufCredor: Esquema.caracter,
           dataDE: Esquema.caracter,
           dataBaixaDE: Esquema.caracter,
           listaLiquidacoes: Esquema.caracter,
           especificacaoDE: Esquema.caracter,
           listaRetencoesDE: Esquema.objeto([ descricaoRetencao:Esquema.caracter,
                                             valorRetencao: Esquema.numero ]),
           totalRetencoes: Esquema.numero,
           liquidoAPagar: Esquema.numero,
           saldoAPagar: Esquema.numero,
           contaNumero: Esquema.caracter,
           contaDigito: Esquema.caracter,
           agenciaNumero: Esquema.caracter,
           agenciaDigito: Esquema.caracter,
           bancoNumero: Esquema.caracter,
           bancoNome: Esquema.caracter,
           contaGeral: Esquema.caracter,
           contaBancoNome: Esquema.caracter,
           listaRecursosDE: Esquema.objeto([ numeroRecursoDE: Esquema.caracter,
                                            descricaoRecursoDE: Esquema.caracter,
                                            valorRecursoDE: Esquema.numero ]),
           listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                             cpf: Esquema.caracter,
                                             funcao: Esquema.caracter,
                                             complemento: Esquema.caracter ]), 
           siaficIdentificacao: Esquema.caracter
          ];

fonte = Dados.dinamico.v2.novo(esquema);

idsAnlDE = parametros.id.selecionados.valor;
nroAnulaDE = parametros.numero?.selecionados?.valor?:nulo;
exercicio = parametros.exercicio?.valor?:nulo;
entidade = parametros.entidade?.valor?:nulo;
dataInicial = parametros.dataInicial?.valor?:nulo;
dataFinal = parametros.dataFinal?.valor?:nulo;
codigoAssinatura = parametros.assinatura?.valor?:nulo;

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = true;


ehCadastro = true;

if(Integer.valueOf(idsAnlDE[0]) == 0){
  ehCadastro = false;
}

if(mostraLog){
  imprimir "-----INICIO DOS PARAMETROS-----"
  imprimir "| idsAnlDE: $idsAnlDE | nroAnulaDE: $nroAnulaDE | exercicio: $exercicio | entidade: $entidade | dataInicial: $dataInicial | dataFinal: $dataFinal | codigoAssinatura: $codigoAssinatura |"
  imprimir "-----FIM DOS PARAMETROS-----"
}

//if(nroAnulaDE == nulo && (dataInicial == nulo || dataFinal == nulo) && Integer.valueOf(idsAnlDE[0]) == 0 ){
if((nroAnulaDE == nulo || entidade == nulo || exercicio == nulo) && ((dataInicial == nulo || dataFinal == nulo) || entidade == nulo) && Integer.valueOf(idsAnlDE[0]) == 0 ){
  suspender("Para emissão deste relatório deve ser informado um intervalo de datas ou o número de uma ou mais Anulações de Despesa Extra!");
}

entidadeAux = "";
exercicioAux = exercicio;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 

// verificamos se vamos ou não emitir a nota
ehValido = true;
ehAmbienteSistema = true;
// vamos criar o criterio com base nessa condição.
if(Integer.valueOf(idsAnlDE[0]) == 0){
  ehAmbienteSistema = false; // informo se a nota  é de ambiente do sistema ou não.
  // verifica se os parâmeros estão preenchidos.
  //if(nroAnulaDE == 0 || exercicio == 0 || entidade == 0){
  if(((nroAnulaDE == 0 && exercicio == nulo) && ((dataInicial == null || dataInicial == nulo) || (dataFinal == null || dataFinal == nulo))) || entidade == 0) {
    ehValido = false;
  }/*else{
nroAnulaDE = nroAnulaDE.join(","); //cria uma lista de numeros de despesas extras
}*/
}else{
  idsAnlDE = idsAnlDE.join(",");
}

// funcao que formata cpf ou cnpj

formataCpfCnpj = { tipo,cpfCnpj ->
  formatado = ""
  if(tipo == 'FISICA'){
    //123.456.789-09
    formatado = cpfCnpj.subTexto(0,3) + "." +
      cpfCnpj.subTexto(3,3) + "." +
      cpfCnpj.subTexto(6,3) + "-" +
      cpfCnpj.subTexto(9,2);
  }else{
    //"00"."000"."000"/"0000-00
    formatado = cpfCnpj.subTexto(0,2) + "." +
      cpfCnpj.subTexto(2,3) + "." +
      cpfCnpj.subTexto(5,3) + "/" +
      cpfCnpj.subTexto(8,4) + "-" +
      cpfCnpj.subTexto(12,2);
  }
  
  retornar formatado;
};


// verifica se é valida a nota, ou seja, se todos os parametros estão preenchidos corretamente, e caso for geramos os dados;
if(ehValido){
  
  // anulação de despesas extras
  
  fonteAnulacaoDExtra = Dados.contabilidade.v1.anulacoes.despesasExtras;
  camposAnulacaoDExtra = "id, anulacao(id,data,valor,motivo), anulacao.entidade(id,nome), anulacao.exercicio.ano, numeroCadastro.numero,";
  camposAnulacaoDExtra += " despesaExtra.id, despesaExtra.numeroCadastro.numero";
  
  criterioAnulacaoDExtra = "";
  
  if(ehAmbienteSistema){
    criterioAnulacaoDExtra = "anulacao.id in ($idsAnlDE)";
  }else{
    
    if(nroAnulaDE != nulo){
      
      nroAnulaDE = utilitarios.numeracaoDocumentosLotes(nroAnulaDE)
      criterioAnulacaoDExtra = "anulacao.exercicio.ano = $exercicio and anulacao.entidade.id in ($entidade) and $nroAnulaDE";
      
    }else{
      
      if(exercicio == nulo){ exercicio = dataFinal.formatar('yyyy') }
      
      dataInicial = dataInicial.formatar('yyyy-MM-dd')
      dataFinal = dataFinal.formatar('yyyy-MM-dd')
      
      criterioAnulacaoDExtra = "anulacao.exercicio.ano = $exercicio and anulacao.entidade.id in ($entidade) and (anulacao.data >= $dataInicial and anulacao.data <= $dataFinal)";
      
    }
    
  }
  
  if(mostraLog){ imprimir "criterioAnulacaoDExtra: $criterioAnulacaoDExtra" }
  
  
  // INICIO DOS PARAMETROS ORCAMENTARIOS
  
  dadosAnulacaoDExtra = fonteAnulacaoDExtra.busca(campos: camposAnulacaoDExtra,
                                                  criterio: criterioAnulacaoDExtra )
  
  percorrer(dadosAnulacaoDExtra){ anulacaoDespesaExtra ->
    
    exercicioAux = anulacaoDespesaExtra.anulacao.exercicio.ano;
    if (!entidade){ entidade = anulacaoDespesaExtra.anulacao.entidade.id }
    
    if(mostraLog){ imprimir "exercicioAux: $exercicioAux" }
    
    // pegando os parametros orçamentários do exercicio
    configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicioAux);
    
    // pegando os ids das configurações do exercicio retornada pelo componente anterior
    idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
      idOrganograma = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
        idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
          
          // pegando as formatações das mascaras de configurações do sistema
          marcaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
    
    mascaraOrganograma = utilitarios.formatacaoMascara(idOrganograma);
    mascaraRecurso = utilitarios.formatacaoMascara(idRecurso);
    
    parar();
    
  }
  // FIM DOS PARAMETROS ORCAMENTARIOS
  
  /*PEGANDO DADOS PARA ASSINATURA*/
  
  
    criterioRegex = ['EXTRA', 'ANUL','NOTA','TODAS']
    listaAssinaturas = [] 
    listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                          						 ehCadastro, 
       											 ordemAcertividadeAssinatura,
                                                 criterioRegex)   
  
  /*FIM DAS ASSINATURAS*/
  
  
  // INICIO DA BUSCA NA FONTE DE ANULACAO DE DESPESAS EXTRA
  percorrer(dadosAnulacaoDExtra){ anulacaoDespesaExtra ->
    
    numeroAnulacaoDE = anulacaoDespesaExtra.numeroCadastro.numero
    anoAnulacaoDE = anulacaoDespesaExtra.anulacao.exercicio.ano
    dataAnulacaoDE = anulacaoDespesaExtra.anulacao.data.formatar("dd/MM/yyyy");
    dataRegistro = anulacaoDespesaExtra.anulacao.data;
    valorAnulacaoDE = Numeros.arredonda(anulacaoDespesaExtra.anulacao.valor,2);
    motivoAnulacao = "" + anulacaoDespesaExtra.anulacao.motivo
    entidadeAux = anulacaoDespesaExtra.anulacao.entidade.id
    
    fonteDespesaExtra = Dados.contabilidade.v1.despesasExtras
    camposDespesaExtra = "exercicio.ano, entidade(id,nome), id, data, tipo, especificacao, valor, dataVencimento, situacao,"
    camposDespesaExtra += " numeroCadastro.numero, credor(id,nome,tipo,inscricaoEstadual), credor.credorFisica.pessoaFisica.cpf,"
    camposDespesaExtra += " credor.credorJuridica.pessoaJuridica.cnpj,baixa.data, baixa.numeroDocumento,"
    camposDespesaExtra += " baixa.contaBancariaEntidade.conta(numero,digito), baixa.contaBancariaEntidade.conta.banco(nome,numeroBanco),"
    camposDespesaExtra += " baixa.contaBancariaEntidade.conta.agencia(numeroAgencia,digitoAgencia),"
    camposDespesaExtra += " contaBancariaCredorDespesaExtra.credor.id,contaBancariaCredorDespesaExtra.conta.id"
    
    criterioDespesaExtra = "entidade.id = $anulacaoDespesaExtra.anulacao.entidade.id and id in ($anulacaoDespesaExtra.despesaExtra.id)";
    
    if(mostraLog){ imprimir "criterioDespesaExtra: $criterioDespesaExtra" }
    
    dadosDespesaExtra = fonteDespesaExtra.busca(campos: camposDespesaExtra,
                                                criterio: criterioDespesaExtra )
    
    percorrer(dadosDespesaExtra){ despesaExtra ->
      
      entidadeAux = despesaExtra.entidade.id;
      //imprimir despesaExtra;
      
      entidadeDE = despesaExtra.entidade.id;
      idDE = despesaExtra.id;
      numeroDE = despesaExtra.numeroCadastro.numero;
      valorDE  = Numeros.arredonda(despesaExtra.valor,2);
      listaOrgaoUnidade = "";
      listaLiquidacoes  = "";
      idCredorContaBancaria = despesaExtra.contaBancariaCredorDespesaExtra.credor.id;
      idContaBancariaCredor = despesaExtra.contaBancariaCredorDespesaExtra.conta.id;
      idCredor    = despesaExtra.credor.id;
      nomeCredor  = despesaExtra.credor.nome;
      tipoCredor  = despesaExtra.credor.tipo;
      dataDE      =  despesaExtra.data.formatar("dd/MM/yyyy");
      dataBaixaDE = "";
      
      if(despesaExtra.baixa.data){
        dataBaixaDE  =  despesaExtra.baixa.data.formatar("dd/MM/yyyy")
      } 
      especificacaoDE = despesaExtra.especificacao;
      cpfCnpjCredor = "";
      descricaoCpfCnpjCredor = "";
      if(tipoCredor == 'FISICA'){
        cpfCnpjCredor = formataCpfCnpj(tipoCredor,despesaExtra.credor.credorFisica.pessoaFisica.cpf);
        descricaoCpfCnpjCredor = "CPF.:";
      }else{
        cpfCnpjCredor = formataCpfCnpj(tipoCredor,despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj);
        descricaoCpfCnpjCredor = "CNPJ.:";
      }
      // inscricao estadual
      if(despesaExtra.credor.inscricaoEstadual){
        inscricaoEstadualCredor = "S/ Dados"
      }else{
        inscricaoEstadualCredor = despesaExtra.credor.inscricaoEstadual;
      }
      
      //conta banco nome
      contaBancoNome = ""+despesaExtra.baixa.contaBancariaEntidade.conta.banco.nome;
      
      // conta geral
      contaGeral = "";
      if(despesaExtra.baixa.contaBancariaEntidade.conta.numero){
        contaGeral = despesaExtra.baixa.contaBancariaEntidade.conta.numero;
        if(despesaExtra.baixa.contaBancariaEntidade.conta.digito){
          contaGeral += " - $despesaExtra.baixa.contaBancariaEntidade.conta.digito";
        }
      }
      
      //Classificações de Despesas Extras
      fonteClassifDE = Dados.contabilidade.v1.classificacoesDespesasExtras
      camposClassifDE = "despesaExtra.id, receitaExtra.descricao, valor, retencao.descricao, id"
      criterioClassifDE = "despesaExtra.id = $idDE"
      listaClassifDE = [];
      
      dadosClassifDE = fonteClassifDE.busca(campos: camposClassifDE,
                                            criterio: criterioClassifDE )
      
      percorrer(dadosClassifDE){ classificacoesDE ->
        
        idClassifDE = classificacoesDE.id;
        // recursos classificacao DE
        fonteRecursoClassifDE = Dados.contabilidade.v1.recursos.classificacoesDespesasExtras;
        camposRecursoClassifDE = "recursoVinculo.recurso(tipo,descricao,numero), recursoVinculo.valor"
        criterioRecursoClassifDE = "classificacaoDespesaExtra.id = $idClassifDE"
        listaRecursosClassifDE = [];
        
        dadosRecursoClassifDE = fonteRecursoClassifDE.busca(campos:camposRecursoClassifDE,
                                                            criterio: criterioRecursoClassifDE )
        
        percorrer(dadosRecursoClassifDE){ recursoClassifDE ->
          
          // tipo do recurso da Classificação
          tipoRecursoDE = ""
          if(recursoClassifDE.recursoVinculo.recurso.tipo == "ORDINARIO"){
            tipoRecursoDE = "Ordinário";
          }else{
            tipoRecursoDE = "Vinculado";
          }
          
          listaRecursosClassifDE << [ numeroRecursoClassifDE: utilitarios.formatarCampo(mascaraRecurso, recursoClassifDE.recursoVinculo.recurso.numero),
                                     descricaoRecursoClassifDE: recursoClassifDE.recursoVinculo.recurso.descricao,
                                     valorRecursoClassifDE: Numeros.arredonda(recursoClassifDE.recursoVinculo.valor,2) ]
          
        }
        
        // Origens Classificações DE 
        fonteOrigensClassifDE = Dados.contabilidade.v1.origensClassificacoesDespesasExtras;
        camposOrigensClassifDE = "despesaExtraOrigem.numeroCadastro.numero, liquidacaoOrigem.numeroCadastro.numero, liquidacaoOrigem.empenho.exercicio.ano,"
        camposOrigensClassifDE += " liquidacaoOrigem.empenho.despesa.organograma.organogramaPai(numero,descricao),"
        camposOrigensClassifDE += " liquidacaoOrigem.empenho.despesa.organograma(numero,descricao), recursoVinculoOrigem.valor, recursoVinculoOrigem.recurso.numero"
        criteriosOrigensClassifDE = "classificacaoDespesaExtra.id = $idClassifDE";
        listaOrigensClassifDE = [];
        
        dadosOrigensClassifDE = fonteOrigensClassifDE.busca(campos: camposOrigensClassifDE,
                                                            criterio: criteriosOrigensClassifDE )
        numeroOrgao = ""
        numeroUnidade = ""
        percorrer(dadosOrigensClassifDE){ origensClassifDE ->
          numeroOrgao = origensClassifDE.liquidacaoOrigem.empenho.despesa.organograma.numero.esquerda(2) + "." + origensClassifDE.liquidacaoOrigem.empenho.despesa.organograma.numero.direita(3);
          numeroUnidade = origensClassifDE.liquidacaoOrigem.empenho.despesa.organograma.descricao
          listaOrigensClassifDE << [ numeroLiquidacaoOrigem: origensClassifDE.liquidacaoOrigem.numeroCadastro.numero,
                                    numeroRecursoOrigem: utilitarios.formatarCampo(mascaraRecurso, origensClassifDE.recursoVinculoOrigem.recurso.numero),
                                    valorRecursoOrigem: Numeros.arredonda(origensClassifDE.recursoVinculoOrigem.valor,2) ]
          
          if(listaOrgaoUnidade.tamanho>0){
            listaOrgaoUnidade[0];
            //listaOrgaoUnidade += ",";
          }else{
            listaOrgaoUnidade += origensClassifDE.liquidacaoOrigem.empenho.despesa.organograma.numero.esquerda(2) + "." + origensClassifDE.liquidacaoOrigem.empenho.despesa.organograma.numero.direita(3) + " - ";
            listaOrgaoUnidade += origensClassifDE.liquidacaoOrigem.empenho.despesa.organograma.descricao
          } 
          if(listaLiquidacoes.tamanho>0){
            listaLiquidacoes += ",";
          }
          listaLiquidacoes += origensClassifDE.liquidacaoOrigem.numeroCadastro.numero;
          
        }
        
        if(classificacoesDE.receitaExtra.descricao){
          descricaoClassif = classificacoesDE.receitaExtra.descricao;
        }else{
          descricaoClassif = classificacoesDE.retencao.descricao;
        }
        
        listaClassifDE << [ descricaoClassif: descricaoClassif,
                           valorClassif: Numeros.arredonda(classificacoesDE.valor,2),
                           listaRecursosClassifDE : listaRecursosClassifDE/*,
listaOrigensClassifDE : listaOrigensClassifDE*/ ]
        
      }
      
      // anulação de despesas extras
      totalAnulacao = 0.0;
      
      //fonteAnulacaoDE = Dados.contabilidade.v1.anulacoes.despesasExtras;
      //camposAnulacaoDE = "anulacao(id,data,valor,motivo), anulacao.entidade(id,nome), anulacao.exercicio.ano";
      camposAnulacaoDE = "anulacao(id,data,valor,motivo)";
      criterioAnulacaoDE = "despesaExtra.id = $idDE and anulacao.data < " + anulacaoDespesaExtra.anulacao.data.formatar("yyyy-MM-dd");
      
      dadosAnulacaoDE = fonteAnulacaoDExtra.busca(campos: camposAnulacaoDE,
                                                  criterio: criterioAnulacaoDE );
      
      percorrer(dadosAnulacaoDE){ anulacaoDE ->
        
        totalAnulacao = totalAnulacao + Numeros.arredonda(anulacaoDE.anulacao.valor,2);
        
      }
      
      // retencoes despesas extras
      fonteRetencoesDE = Dados.contabilidade.v1.retencoes.despesasExtras;
      camposRetencoesDE = "retencaoVinculo.valor, retencaoVinculo.retencaoExercicio.retencao.descricao, despesaExtra.id";
      criterioRetencoesDE = "despesaExtra.id = $idDE";
      listaRetencoesDE = [];
      totalRetencoes = 0.0;
      
      dadosRetencoesDE = fonteRetencoesDE.busca(campos: camposRetencoesDE,
                                                criterio: criterioRetencoesDE )
      
      percorrer(dadosRetencoesDE){ retencoesDE ->
        
        listaRetencoesDE << [ descricaoRetencao: retencoesDE.retencaoVinculo.retencaoExercicio.retencao.descricao,
                             valorRetencao: Numeros.arredonda(retencoesDE.retencaoVinculo.valor,2) ]
        
        totalRetencoes = totalRetencoes + Numeros.arredonda(retencoesDE.retencaoVinculo.valor,2);
        
      }
      
      valorTotalDE = 0.0;
      valorTotalDE = (valorDE - totalAnulacao);
      liquidoAPagar = 0.0;
      liquidoAPagar = (valorTotalDE - totalRetencoes);
      
      saldoAPagar = 0.0;
      saldoAPagar = (valorDE - valorTotalDE)
      
      if(mostraLog){
        imprimir "idDE: $idDE - numeroDE: $numeroDE - valorDE: $valorDE - totalAnulacao: $totalAnulacao";
        imprimir "listaClassifDE: " + listaClassifDE;
        imprimir "listaRetencoesDE: " + listaRetencoesDE;
        imprimir "listaOrgaoUnidade: " + listaOrgaoUnidade;
      }
      
      ufCredor = "";
      
      // monta o endereço do credor
      fonteEnderecos = Dados.contabilidade.v1.enderecos;
      camposEndereco = "municipio(nome,uf), municipio.estado.nome, logradouro(nome,cep), bairro.nome, numero, credor.id, cep";
      criterioEndereco = "credor.id = $idCredor";
      cidadeCredor = "";
      bairroCredor = "";
      enderecoCredor = "";
      cepCredor = "";
      numeroCredor = "" ;
      
      dadosEndereco = fonteEnderecos.busca(campos: camposEndereco,
                                           criterio: criterioEndereco )
      
      percorrer(dadosEndereco){ endereco ->
        
        cidadeCredor = "" + endereco.municipio.nome;
        bairroCredor = "" + endereco.bairro.nome;
        enderecoCredor = "" + endereco.logradouro.nome;
        cepCredor = "" + endereco.cep;
        numeroCredor = "" + endereco.numero;
        ufCredor = "" + endereco?.municipio?.uf?:"";
        
      }
      
      // monta as contas do credor
      fonteContas = Dados.contabilidade.v1.contasBancariasCredores;
      camposContas = "conta(numero,digito), conta.agencia(numeroAgencia,digitoAgencia), conta.banco(nome,numeroBanco)";
      criterioContas = "credor.id = $idCredorContaBancaria and conta.id = $idContaBancariaCredor";
      contaNumero   = "";
      contaDigito   = "";
      agenciaNumero = "";
      agenciaDigito = "";
      bancoNumero   = "";
      bancoNome     = "";
      
      dadosContas = fonteContas.busca(campos: camposContas,
                                      criterio: criterioContas )
      
      percorrer(dadosContas){ contas ->
        
        contaNumero   = ""+contas.conta.numero;
        contaDigito   = ""+contas.conta.digito;
        agenciaNumero = ""+contas.conta.agencia.numeroAgencia;
        agenciaDigito = ""+contas.conta.agencia.digitoAgencia;
        bancoNumero   = ""+contas.conta.banco.numeroBanco;
        bancoNome     = ""+contas.conta.banco.nome;
        
      }
      
      // recursos da baixa da DE
      
      fonterecursosDE = Dados.contabilidade.v1.recursos.despesasExtras;
      camposRecursoDE = "recursoVinculo.valor, recursoVinculo.recurso(numero,descricao)";
      criterioRecursoDE = "despesaExtra.id = $idDE";
      listaRecursosDE = [];
      
      dadosRecursosDE = fonterecursosDE.busca(campos: camposRecursoDE,
                                              criterio: criterioRecursoDE )
      
      percorrer(dadosRecursosDE){ recursosDespesaExtra ->
        
        listaRecursosDE << [ numeroRecursoDE: utilitarios.formatarCampo(mascaraRecurso, recursosDespesaExtra.recursoVinculo.recurso.numero),
                            descricaoRecursoDE: recursosDespesaExtra.recursoVinculo.recurso.descricao,
                            valorRecursoDE: Numeros.arredonda(recursosDespesaExtra.recursoVinculo.valor,2) ]
        
      }
      
    } // Fim do Percorrer de Despesas Extra
    
    if(mostraLog){
      imprimir "---------------------INICIO INSERIR LINHA---------------------"
      imprimir "| numeroAnulacaoDE: $numeroAnulacaoDE | anoAnulacaoDE: anoAnulacaoDE | dataAnulacaoDE: $dataAnulacaoDE | valorAnulacaoDE: $valorAnulacaoDE | motivoAnulacao: $motivoAnulacao | numeroDespesaExtra: $numeroDE | valorDespesaExtra: $valorDE | totalAnulacao: $totalAnulacao | valorTotalDE: $valorTotalDE | listaOrgaoUnidade: $listaOrgaoUnidade | tipoRecursoDE: $tipoRecursoDE | listaClassifDE: $listaClassifDE |  nomeCredor: $nomeCredor | cpfCnpjCredor: $cpfCnpjCredor | descricaoCpfCnpjCredor: $descricaoCpfCnpjCredor | inscricaoEstadualCredor: $inscricaoEstadualCredor | cidadeCredor: $cidadeCredor | bairroCredor: $bairroCredor | enderecoCredor: $enderecoCredor | cepCredor: $cepCredor | numeroCredor: $numeroCredor | ufCredor: $ufCredor | dataDE: $dataDE | dataBaixaDE: $dataBaixaDE | listaLiquidacoes: $listaLiquidacoes | especificacaoDE: $especificacaoDE | listaRetencoesDE: $listaRetencoesDE | totalRetencoes: $totalRetencoes | liquidoAPagar: $liquidoAPagar | contaNumero: $contaNumero | contaDigito: $contaDigito | agenciaNumero: $agenciaNumero | agenciaDigito: $agenciaDigito | bancoNumero: $bancoNumero | bancoNome: $bancoNome | contaGeral: $contaGeral | contaBancoNome: $contaBancoNome | listaRecursosDE: $listaRecursosDE | listaAssinaturas: $listaAssinaturas |"
      imprimir "---------------------FIM INSERIR LINHA---------------------"
    }
    
    def linha  = [ numeroAnulacaoDE: numeroAnulacaoDE,
                  numeroOrgao: numeroOrgao,
                  numeroUnidade: numeroUnidade,
                  anoAnulacaoDE: anoAnulacaoDE,
                  dataAnulacaoDE: dataAnulacaoDE,
                  dataRegistro: dataRegistro,
                  valorAnulacaoDE: valorAnulacaoDE,
                  motivoAnulacao: motivoAnulacao,
                  numeroDespesaExtra: ""+numeroDE,
                  valorDespesaExtra: valorDE,
                  totalAnulacao: totalAnulacao,
                  valorTotalDE: valorTotalDE,
                  listaOrgaoUnidade: listaOrgaoUnidade,
                  tipoRecursoDE: tipoRecursoDE,
                  listaClassifDE: listaClassifDE,
                  nomeCredor: nomeCredor,
                  cpfCnpjCredor: cpfCnpjCredor,
                  descricaoCpfCnpjCredor: descricaoCpfCnpjCredor,
                  inscricaoEstadualCredor: inscricaoEstadualCredor,
                  cidadeCredor: cidadeCredor,
                  bairroCredor: bairroCredor,
                  enderecoCredor: enderecoCredor,
                  cepCredor: cepCredor,
                  numeroCredor: numeroCredor,
                  ufCredor: ufCredor,
                  dataDE: dataDE,
                  dataBaixaDE: dataBaixaDE,
                  listaLiquidacoes: listaLiquidacoes,
                  especificacaoDE: especificacaoDE,
                  listaRetencoesDE: listaRetencoesDE,
                  totalRetencoes: totalRetencoes,
                  liquidoAPagar: liquidoAPagar,
                  saldoAPagar: saldoAPagar,
                  contaNumero: contaNumero,
                  contaDigito: contaDigito,
                  agenciaNumero: agenciaNumero,
                  agenciaDigito: agenciaDigito,
                  bancoNumero: bancoNumero,
                  bancoNome: bancoNome,
                  contaGeral: contaGeral,
                  contaBancoNome: contaBancoNome,
                  listaRecursosDE: listaRecursosDE,
                  listaAssinaturas: listaAssinaturas, 
                  siaficIdentificacao: siaficIdentificacao
                 ]
    
       
    if(ehCadastro){
      utilitarios.defineAssinatura(linha,ordemAcertividadeAssinatura)
    }
    
    fonte.inserirLinha(linha);
  } // FIM ANULACAO DESPESA EXTRA
  
} // FIM EHVALIDO

retornar fonte;