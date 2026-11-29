utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()

//Cria a definição da fonte de dados dinâmica
esquema = [
  tipoOrigem: Esquema.caracter,
  numeroDespesaExtra : Esquema.caracter,
  valorDespesaExtra : Esquema.numero,
  totalAnulacao : Esquema.numero,
  valorTotalDE : Esquema.numero,
  listaClassifDE : Esquema.lista(
    Esquema.objeto([
      descricaoClassif: Esquema.caracter,
      valorClassif: Esquema.numero,
      listaRecursosClassifDE: Esquema.lista(
        Esquema.objeto([
          numeroRecursoClassifDE: Esquema.caracter,
          descricaoRecursoClassifDE: Esquema.caracter,
          valorRecursoClassifDE: Esquema.numero
        ]))
    ])),
  nomeCredor : Esquema.caracter,
  cpfCnpjCredor :  Esquema.caracter,
  descricaoCpfCnpjCredor : Esquema.caracter,
  inscricaoEstadualCredor : Esquema.caracter,
  cidadeCredor : Esquema.caracter,
  bairroCredor : Esquema.caracter,
  enderecoCredor : Esquema.caracter,
  cepCredor : Esquema.caracter,
  numeroCredor : Esquema.caracter,
  ufCredor : Esquema.caracter,
  dataDE : Esquema.caracter,
  dataBaixaDE : Esquema.caracter,
  especificacaoDE : Esquema.caracter,
  listaOrigemDE : Esquema.lista(
    Esquema.objeto([
      tipoOrigem: Esquema.caracter,
      numeroOrigemDE : Esquema.caracter,
      valorOrigemDE : Esquema.numero,
      dataOrigemDE : Esquema.caracter,
      anoOrigemDE : Esquema.numero,
      numeroEmpenhoOrigemDE : Esquema.caracter,
      anoEmpenhoOrigemDE : Esquema.numero,
      credorOrigemDE : Esquema.caracter,
      organogramaOrigemDE : Esquema.caracter
    ])),
  totalOrigens : Esquema.numero,
  listaComprovantesDE : Esquema.lista(
    Esquema.objeto([
      descricaoComprovante:Esquema.caracter,
      numeroComprovante : Esquema.caracter,
      dataComprovante : Esquema.caracter,
      valorComprovante: Esquema.numero
    ])),
  listaRetencoesDE : Esquema.lista(
    Esquema.objeto([
      descricaoRetencao:Esquema.caracter,
      valorRetencao: Esquema.numero
    ])),
  totalComprovantes : Esquema.numero,
  totalRetencoes : Esquema.numero,
  liquidoAPagar : Esquema.numero,
  contaNumero : Esquema.caracter,
  contaDigito : Esquema.caracter,
  agenciaNumero : Esquema.caracter,
  agenciaDigito : Esquema.caracter,
  bancoNumero : Esquema.caracter,
  bancoNome : Esquema.caracter,
  contaGeral : Esquema.caracter,
  contaBancoNome: Esquema.caracter,
  listaRecursosDE : Esquema.lista(
    Esquema.objeto([
      numeroRecursoDE: Esquema.caracter,
      descricaoRecursoDE: Esquema.caracter,
      valorRecursoDE: Esquema.numero
    ])),
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  siaficIdentificacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

idsDE = parametros.id.selecionados.valor;
nroDE = parametros.numero?.selecionados?.valor?:0;
exercicio = parametros.exercicio?.valor?:0;
entidade = parametros.entidade?.valor?:0;
p_assinatura = parametros.assinatura?.valor?:nulo;
mostraLog = false
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def p_assinatura_fonte = null 

tipoOrigem = ""
entidadeAux = "";
criterioAux = "";
listAux = [];

// verificamos se vamos ou não emitir a nota

ehValido = true;
ehCadastro = true;
// vamos criar o criterio com base nessa condição.
se(Integer.valueOf(idsDE[0]) == 0){
  ehCadastro = false; // informo se a nota  é de ambiente do sistema ou não.
  // verifica se os parâmeros estão preenchidos.
  se(nroDE == 0 || exercicio == 0 || entidade == 0){
    ehValido = false;
  }senao{  
    
    nroDE.each{ item ->
      if(item.contains("-")){
        item = item.split('-')
        valor1 = item[0].toInteger()
        valor2 = item[1].toInteger()
        maiorNum = valor1 > valor2 ? valor1 : valor2
        menorNum = valor1 < valor2 ? valor1 : valor2

        if(criterioAux == ""){
          criterioAux = "(numeroCadastro.numero >= $menorNum and numeroCadastro.numero <= $maiorNum)"
        }else{
          criterioAux += " or (numeroCadastro.numero >= $menorNum and numeroCadastro.numero <= $maiorNum)"
        }
      }else{
        listAux << item
      }
    }
    
    //nroDE = nroDE.join(","); //cria uma lista de numeros de despesas extras
  } 
}senao{
  idsDE = idsDE.join(",");
}

if(ehCadastro == false && ehValido == false){
  suspender("Para emissão deste relatório devem ser informados Exercício, Entidade e o número de uma ou mais despesas extra!");
}

// funcao que formata cpf ou cnpj
formataCpfCnpj = { tipo,cpfCnpj ->
  formatado = ""
  se(tipo == 'FISICA'){
    //123.456.789-09
    formatado = cpfCnpj.subTexto(0,3) + "." +
      cpfCnpj.subTexto(3,3) + "." +
      cpfCnpj.subTexto(6,3) + "-" +
      cpfCnpj.subTexto(9,2);
  }senao{
    //"00"."000"."000"/"0000-00
    formatado = cpfCnpj.subTexto(0,2) + "." +
      cpfCnpj.subTexto(2,3) + "." +
      cpfCnpj.subTexto(5,3) + "/" +
      cpfCnpj.subTexto(8,4) + "-" +
      cpfCnpj.subTexto(12,2);
  }
  
  retornar formatado;
};

/* ASSINATURA */
criterioRegex = ['EXT','NOTA']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(p_assinatura,
                      						 ehCadastro, 
       										 ordemAcertividadeAssinatura,
                                             criterioRegex)											  

/* FIM ASSINATURA */     
  // verifica se é valida a nota, ou seja, se todos os parametros estão preenchidos corretamente, e caso for geramos os dados;
  se(ehValido){
    
    despesaExtra = Dados.contabilidade.v1.despesasExtras
    camposDespesaExtra = "exercicio.ano,entidade.id,entidade.nome,";
    camposDespesaExtra += "id,data,tipo,especificacao,valor,dataVencimento,numeroCadastro.numero,situacao,";
    camposDespesaExtra += "credor.id,credor.nome,credor.tipo,credor.credorFisica.pessoaFisica.cpf,credor.credorJuridica.pessoaJuridica.cnpj,credor.inscricaoEstadual,"
    camposDespesaExtra += "baixa.data,baixa.numeroDocumento,baixa.contaBancariaEntidade.conta.numero,baixa.contaBancariaEntidade.conta.digito,"
    camposDespesaExtra += "baixa.contaBancariaEntidade.conta.banco.nome,baixa.contaBancariaEntidade.conta.banco.numeroBanco,"
    camposDespesaExtra += "baixa.contaBancariaEntidade.conta.agencia.numeroAgencia,baixa.contaBancariaEntidade.conta.agencia.digitoAgencia,"
    camposDespesaExtra += "contaBancariaCredorDespesaExtra.credor.id,contaBancariaCredorDespesaExtra.conta.id"
    
    ordenacaoDespesaExtra = "numeroCadastro.numero asc"
    
    criterioDespesaExtra = ""; 
    
    se(ehCadastro){
      criterioDespesaExtra = "id in ($idsDE) and estadoCadastro.prontoOuEmConversao = true";
    }senao{
      criterioDespesaExtra = "exercicio.ano = $exercicio and entidade.id = $entidade";
      
      if(!listAux.isEmpty()){
        if(criterioAux == ''){
          criterioDespesaExtra += " and numeroCadastro.numero in (${listAux.join(', ')})"
        }else{
          criterioDespesaExtra += " and ((numeroCadastro.numero in (${listAux.join(', ')})) or $criterioAux)"
        }
      }else{
        criterioDespesaExtra += " and $criterioAux"
      }
    }
    
    percorrer(despesaExtra.busca(ordenacao: ordenacaoDespesaExtra, campos: camposDespesaExtra, criterio: criterioDespesaExtra)){ despesaExtra ->

      exercicio = despesaExtra.data.ano
      
      configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);
      idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
      marcaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma); 
      numeroOrgao = "";
      numeroUnidade = "";    
      
      entidadeAux = despesaExtra.entidade.id;
      entidadeDE = despesaExtra.entidade.id;
      idDE = despesaExtra.id;
      numeroDE = despesaExtra.numeroCadastro.numero;
      valorDE = Numeros.arredonda(despesaExtra.valor,2);
      totalAnulacao = 0.0;
      idCredorContaBancaria = despesaExtra.contaBancariaCredorDespesaExtra.credor.id;
      idContaBancariaCredor = despesaExtra.contaBancariaCredorDespesaExtra.conta.id;
      idCredor        = despesaExtra.credor.id;
      nomeCredor        = despesaExtra.credor.nome;
      tipoCredor        = despesaExtra.credor.tipo;
      dataRegistro      = despesaExtra.data;
      dataDE  =  despesaExtra.data.formatar("dd/MM/yyyy");
      dataBaixaDE = "";
      se(despesaExtra.baixa.data && despesaExtra.baixa.data.ano != 1800){
        dataBaixaDE  =  despesaExtra.baixa.data.formatar("dd/MM/yyyy")
      }      
      especificacaoDE = despesaExtra.especificacao;
      cpfCnpjCredor = ""; 
      descricaoCpfCnpjCredor = "";
      se(tipoCredor == 'FISICA'){
        cpfCnpjCredor = formataCpfCnpj(tipoCredor,despesaExtra.credor.credorFisica.pessoaFisica.cpf);
        descricaoCpfCnpjCredor = "CPF.:";
      }senao{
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
        contaGeral = despesaExtra.baixa.contaBancariaEntidade.conta.numero
        if(despesaExtra.baixa.contaBancariaEntidade.conta.digito){
          contaGeral += " - $despesaExtra.baixa.contaBancariaEntidade.conta.digito";
        }
      }
      
      //Classificações de Despesas Extras 
      classificacoesDE = Dados.contabilidade.v1.classificacoesDespesasExtras
      camposClassifDE  = "despesaExtra.id,receitaExtra.descricao,valor,retencao.descricao,id"
      criterioClassifDE = "despesaExtra.id = $idDE"
      listaClassifDE = [];
      listaOrigemDE = [];
      totalOrigens = 0.0;
      percorrer(classificacoesDE.busca(campos: camposClassifDE, criterio: criterioClassifDE)){ classificacoesDE ->
        
        idClassifDE = classificacoesDE.id ; 
        // recursos classificacao DE 
        recursoClassifDE = Dados.contabilidade.v1.recursos.classificacoesDespesasExtras;
        camposRecursoClassifDE = "recursoVinculo.recurso.descricao,recursoVinculo.recurso.numero,recursoVinculo.valor"
        criterioRecursoClassifDE = "classificacaoDespesaExtra.id = $idClassifDE"
        listaRecursosClassifDE = [];
        percorrer(recursoClassifDE.busca(campos:camposRecursoClassifDE, criterio: criterioRecursoClassifDE)){ recursoClassifDE ->
          listaRecursosClassifDE << [
            numeroRecursoClassifDE : recursoClassifDE.recursoVinculo.recurso.numero,
            descricaoRecursoClassifDE : recursoClassifDE.recursoVinculo.recurso.descricao,
            valorRecursoClassifDE : Numeros.arredonda(recursoClassifDE.recursoVinculo.valor,2)
          ]
        }
        
        // Origens Classificações DE 
        orgensClassifDE = Dados.contabilidade.v1.origensClassificacoesDespesasExtras
        camposOrgensClassifDE  = "despesaExtraOrigem.numeroCadastro.numero,recursoVinculoOrigem.valor,recursoVinculoOrigem.recurso.numero,recursoVinculoOrigem.recurso.descricao,"
        camposOrgensClassifDE += "liquidacaoOrigem.empenho.despesa.organograma.organogramaPai.numero,liquidacaoOrigem.empenho.despesa.organograma.organogramaPai.descricao,"
        camposOrgensClassifDE += "liquidacaoOrigem.empenho.despesa.organograma.numero,liquidacaoOrigem.empenho.despesa.organograma.descricao,"
        camposOrgensClassifDE += "pagamentoOrigem.empenho.despesa.organograma.organogramaPai.numero,pagamentoOrigem.empenho.despesa.organograma.organogramaPai.descricao,"
        camposOrgensClassifDE += "pagamentoOrigem.empenho.despesa.organograma.numero,pagamentoOrigem.empenho.despesa.organograma.descricao,"
        camposOrgensClassifDE += "liquidacaoOrigem(numeroCadastro.numero,data,exercicio.ano,empenho(numeroCadastro.numero,exercicio.ano,credor.nome)),recursoVinculo.valor,"
        camposOrgensClassifDE += "pagamentoOrigem(numeroCadastro.numero,data,exercicio.ano,empenho(numeroCadastro.numero,exercicio.ano,credor.nome)),recursoVinculo.valor,"
        camposOrgensClassifDE += "tipoOrigem, receitaArrecadacaoExtraOrigem(credor(credorReinf(credor(nome))), organograma(descricao), arrecadacao(id, valor, data, retencao(descricao)))"
        
        criteriosOrgensClassifDE = "classificacaoDespesaExtra.id = $idClassifDE";
        listaOrigensClassifDE = [];
        percorrer(orgensClassifDE.busca(campos:camposOrgensClassifDE, criterio:criteriosOrgensClassifDE)){ orgensClassifDE ->
          
          if(numeroOrgao == "" || numeroUnidade == ""){
            numeroOrgao = utilitarios.formatarCampo(marcaraOrganograma, orgensClassifDE.liquidacaoOrigem.empenho.despesa.organograma.organogramaPai.numero);
            numeroUnidade = utilitarios.formatarCampo(marcaraOrganograma, orgensClassifDE.liquidacaoOrigem.empenho.despesa.organograma.numero); 
          }

          //imprimir orgensClassifDE
          listaOrigensClassifDE << [
            numeroOrigem: orgensClassifDE?.liquidacaoOrigem?.numeroCadastro?.numero?:orgensClassifDE?.pagamentoOrigem?.numeroCadastro?.numero,
            numeroOrigem: orgensClassifDE.recursoVinculoOrigem.recurso.numero,
            valorOrigem: Numeros.arredonda(orgensClassifDE.recursoVinculoOrigem.valor,2)
          ]
          if(orgensClassifDE.tipoOrigem == 'RECEITA_EXTRA_ARRECADACAO'){
          	dataOrigemDE = orgensClassifDE.receitaArrecadacaoExtraOrigem.arrecadacao.data.format("dd/MM/yyyy")
            credorOrigemDE = orgensClassifDE.receitaArrecadacaoExtraOrigem.credor.nome
          } else {
          	dataOrigemDE = (orgensClassifDE.liquidacaoOrigem.data.formatar("dd/MM/yyyy") != "01/01/1800")? orgensClassifDE.liquidacaoOrigem.data.formatar("dd/MM/yyyy") : orgensClassifDE.pagamentoOrigem.data.formatar("dd/MM/yyyy") 
            credorOrigemDE = orgensClassifDE?.liquidacaoOrigem?.empenho?.credor?.nome?:orgensClassifDE?.pagamentoOrigem?.empenho?.credor?.nome
          }
          tipoOrigem = orgensClassifDE?.tipoOrigem
          //imprimir "400: "+credorOrigemDE
         
          listaOrigemDE << [
            tipoOrigem: orgensClassifDE?.tipoOrigem,
            numeroOrigemDE : orgensClassifDE?.liquidacaoOrigem?.numeroCadastro?.numero?:orgensClassifDE?.pagamentoOrigem?.numeroCadastro?.numero?:orgensClassifDE.receitaArrecadacaoExtraOrigem.arrecadacao.numeroDocumento, 
            valorOrigemDE : orgensClassifDE.recursoVinculo.valor,
            dataOrigemDE : dataOrigemDE,
            anoOrigemDE : orgensClassifDE?.liquidacaoOrigem?.exercicio?.ano?:orgensClassifDE?.pagamentoOrigem?.exercicio?.ano, 
            numeroEmpenhoOrigemDE : orgensClassifDE?.liquidacaoOrigem?.empenho?.numeroCadastro?.numero?:orgensClassifDE?.pagamentoOrigem?.empenho?.numeroCadastro?.numero, 
            anoEmpenhoOrigemDE :  orgensClassifDE?.liquidacaoOrigem?.empenho?.exercicio?.ano?:orgensClassifDE?.pagamentoOrigem?.empenho?.exercicio?.ano, 
            credorOrigemDE : credorOrigemDE,
            organogramaOrigemDE : orgensClassifDE?.liquidacaoOrigem?.empenho?.despesa?.organograma?.descricao?:orgensClassifDE?.pagamentoOrigem?.empenho?.despesa?.organograma?.descricao
          ]
          totalOrigens += orgensClassifDE.recursoVinculo.valor
          
        }
        
        if(classificacoesDE.receitaExtra.descricao){
          descricaoClassif = classificacoesDE.receitaExtra.descricao;
        }else{
          descricaoClassif = classificacoesDE.retencao.descricao;
        }
        listaClassifDE << [
          descricaoClassif: descricaoClassif,
          valorClassif: Numeros.arredonda(classificacoesDE.valor,2),
          listaRecursosClassifDE : listaRecursosClassifDE
        ] 
      }
      
      // anulação de despesas extras 
      totalAnulacao = 0.0;
      anulacaoDespesasExtras = Dados.contabilidade.v1.anulacoes.despesasExtras;
      camposAnulacaoDE = "anulacao.valor,anulacao";
      criterioAnulacaoDE = "despesaExtra.id = $idDE";
      percorrer(anulacaoDespesasExtras.busca(campos:camposAnulacaoDE, criterio: criterioAnulacaoDE)){ anulacaoDespesasExtras ->
        totalAnulacao = totalAnulacao + Numeros.arredonda(anulacaoDespesasExtras.anulacao.valor,2);
      }
      
      // retencoes despesas extras
      retencoesDE = Dados.contabilidade.v1.retencoes.despesasExtras
      camposRetencoesDE = "retencaoVinculo.valor,retencaoVinculo.retencaoExercicio.retencao.descricao,despesaExtra.id"
      criterioRetencoesDE = "despesaExtra.id = $idDE"
      listaRetencoesDE = [];
      totalRetencoes = 0.0;
      percorrer(retencoesDE.busca(campos: camposRetencoesDE, criterio: criterioRetencoesDE)){ retencoesDE ->
        listaRetencoesDE << [
          descricaoRetencao : retencoesDE.retencaoVinculo.retencaoExercicio.retencao.descricao,
          valorRetencao : Numeros.arredonda(retencoesDE.retencaoVinculo.valor,2)   
        ]
        totalRetencoes = totalRetencoes + Numeros.arredonda(retencoesDE.retencaoVinculo.valor,2);
      }
      
      valorTotalDE = 0.0;
      valorTotalDE = (valorDE - totalAnulacao);
      liquidoAPagar = 0.0;
      liquidoAPagar = (valorTotalDE - totalRetencoes)
      
      ufCredor = "";
      // monta o endereço do credor
      enderecos = Dados.contabilidade.v1.enderecos
      camposEndereco = "municipio.nome,municipio.uf,municipio.estado.nome,logradouro.nome,logradouro.cep,bairro.nome,numero,credor.id,cep"
      criterioEndereco = "credor.id = $idCredor";
      cidadeCredor = "" ;
      bairroCredor = "";
      enderecoCredor = "" ;
      cepCredor = "";
      numeroCredor = "" ;
      percorrer(enderecos.busca(campos: camposEndereco , criterio:criterioEndereco)){ endereco -> 
        cidadeCredor = "" + endereco.municipio.nome;
        bairroCredor = "" + endereco.bairro.nome;
        enderecoCredor = "" + endereco.logradouro.nome;
        cepCredor = "" + endereco.cep;
        numeroCredor = "" + endereco.numero;
        ufCredor = "" + endereco?.municipio?.uf?:"";
      }
      // monta as contas do credor 
      
      contas = Dados.contabilidade.v1.contasBancariasCredores 
      camposContas = "conta.numero,conta.digito,conta.agencia.numeroAgencia,conta.agencia.digitoAgencia,conta.banco.nome,conta.banco.numeroBanco"
      criterioContas = "credor.id = $idCredorContaBancaria and conta.id = $idContaBancariaCredor";
      contaNumero   = "";
      contaDigito   = "";
      agenciaNumero = "";  
      agenciaDigito = ""; 
      bancoNumero   = "";
      bancoNome     = "";
      percorrer(contas.busca(campos: camposContas , criterio:criterioContas)){ contas ->         
        contaNumero   = ""+contas.conta.numero;
        contaDigito   = ""+contas.conta.digito;
        agenciaNumero = ""+contas.conta.agencia.numeroAgencia;  
        agenciaDigito = ""+contas.conta.agencia.digitoAgencia; 
        bancoNumero   = ""+contas.conta.banco.numeroBanco;
        bancoNome     = ""+contas.conta.banco.nome;        
      }
      
      // recursos da baixa da DE 
      
      recursosDespesaExtra =  Dados.contabilidade.v1.recursos.despesasExtras;
      camposRecursoDE = "recursoVinculo.valor,recursoVinculo.recurso.numero,recursoVinculo.recurso.descricao";
      criterioRecursoDE = "despesaExtra.id = $idDE";
      listaRecursosDE = [];
      percorrer(recursosDespesaExtra.busca(campos: camposRecursoDE, criterio:criterioRecursoDE)){recursosDespesaExtra ->
        
        listaRecursosDE << [
          numeroRecursoDE : recursosDespesaExtra.recursoVinculo.recurso.numero ,
          descricaoRecursoDE : recursosDespesaExtra.recursoVinculo.recurso.descricao,
          valorRecursoDE : Numeros.arredonda(recursosDespesaExtra.recursoVinculo.valor,2)
        ]
      }
      
      def linha = [
        tipoOrigem: tipoOrigem,
        numeroDespesaExtra : ""+numeroDE,
        valorDespesaExtra : valorDE,
        totalAnulacao : totalAnulacao,
        valorTotalDE : valorTotalDE,
        listaClassifDE : listaClassifDE,
        nomeCredor : nomeCredor,
        cpfCnpjCredor :  cpfCnpjCredor,
        descricaoCpfCnpjCredor : descricaoCpfCnpjCredor,
        inscricaoEstadualCredor : inscricaoEstadualCredor,
        cidadeCredor : cidadeCredor,
        bairroCredor : bairroCredor,
        enderecoCredor : enderecoCredor,
        cepCredor : cepCredor,
        numeroCredor : numeroCredor,
        ufCredor : ufCredor,
        dataDE : dataDE,
        dataBaixaDE : dataBaixaDE,
        listaOrigemDE : listaOrigemDE,
        totalOrigens : totalOrigens,
        especificacaoDE : especificacaoDE,
        listaRetencoesDE : listaRetencoesDE,
        totalRetencoes : totalRetencoes,
        liquidoAPagar : liquidoAPagar,
        contaNumero : contaNumero,
        contaDigito : contaDigito,
        agenciaNumero : agenciaNumero,
        agenciaDigito : agenciaDigito,
        bancoNumero : bancoNumero,
        bancoNome : bancoNome,
        contaGeral : contaGeral,
        contaBancoNome: contaBancoNome,
        listaRecursosDE : listaRecursosDE,
        listaAssinaturas: listaAssinaturas,
        siaficIdentificacao: siaficIdentificacao,
        dataRegistro: dataRegistro,
        numeroOrgao: numeroOrgao,
        numeroUnidade: numeroUnidade
      ]
      
      if(ehCadastro){
        utilitarios.defineAssinatura(linha, ordemAcertividadeAssinatura)											             
      }
      
      fonte.inserirLinha(linha);  
    }
  }

retornar fonte;