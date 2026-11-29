// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()
// esquema da fonte dinamica

esquema = [
  numOrgao: Esquema.caracter,
  orgao: Esquema.caracter, 		    
  numPrograma: Esquema.caracter,
  programa: Esquema.caracter, 
  numAcao: Esquema.caracter,
  acao: Esquema.caracter,
  numNatureza: Esquema.caracter,
  natureza : Esquema.caracter,
  numRecurso: Esquema.caracter,
  recurso : Esquema.caracter,
  numFuncao: Esquema.caracter,
  numSubfuncao: Esquema.caracter,
  numEmpenho : Esquema.caracter,
  valorEmpenho: Esquema.numero,
  valorAnulaEmpenho : Esquema.numero,
  numOrdem : Esquema.caracter,
  valorOrdem : Esquema.numero,
  anoOrdem : Esquema.caracter,
  restoPagar : Esquema.caracter,
  dataPagamento : Esquema.data ,
  totalOrdemRet : Esquema.numero,
  totalRetencoesLiquidacao : Esquema.numero,
  valorAnulaOrdem : Esquema.numero,
  totalEmpAnula : Esquema.numero,
  pagamentosAnt : Esquema.numero,
  cpfCnpjCredor : Esquema.caracter,
  descricaoCpfCnpjCredor : Esquema.caracter,
  nomeCredor : Esquema.caracter,
  tipoCredor : Esquema.caracter,
  inscricaoEstadualCredor	: Esquema.caracter,
  saldoAB : Esquema.numero,
  cidadeCredor : Esquema.caracter,
  bairroCredor : Esquema.caracter,
  enderecoCredor : Esquema.caracter ,
  cepCredor : Esquema.caracter,
  numeroCredor : Esquema.caracter,
  ufCredor : Esquema.caracter,
  foneCredor : Esquema.caracter,
  contaNumero : Esquema.caracter,
  contaDigito : Esquema.caracter,
  agenciaNumero : Esquema.caracter,
  agenciaDigito : Esquema.caracter,
  bancoNumero : Esquema.caracter,
  bancoNome : Esquema.caracter,
  siaficIdentificacao : Esquema.caracter,
  especificacaoEmpenho : Esquema.caracter,	
  listaRetencoes : Esquema.lista(
    Esquema.objeto([
      descricao: Esquema.caracter,
      valor: Esquema.numero
    ])), 
  tipoRecursoEmpenho : Esquema.caracter,
  listaRecursosPagamento : Esquema.lista(
    Esquema.objeto([
      numeroRecurso: Esquema.caracter,
      descricaoRecurso: Esquema.caracter,
      valorRecurso: Esquema.numero
    ])),
  contaGeral : Esquema.caracter,
  bancoGeral : Esquema.caracter,
  numeroDocumentoBaixa  : Esquema.caracter,
  valorBaixa : Esquema.numero,
  numFuncional : Esquema.caracter,
  organogramaPaiNum : Esquema.caracter,
  organogramaPaiNome : Esquema.caracter,
  listaAssinaturas: Esquema.lista(Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter
  ]))
];
// criando a fonte dinamica

fonteDinamicaOrdemPagamento = Dados.dinamico.v2.novo(esquema);


dados = [];


//Parametros 
numEmpenho = "";
valorEmpenho = 0.0;
valorOrdem = 0.0;


entidade = parametros.entidade.selecionado.valor;
exercicio = parametros.exercicio.valor;
codigoAssinatura = parametros.assinatura?.valor?:nulo;
dataInicial = parametros.dataInicial.valor?:nulo;
dataFinal = parametros.dataFinal.valor?:nulo;
credor = parametros.credor.valor?:nulo;
numeroOrdem = parametros.numeroOrdem.selecionados?.valor?:nulo;

se (numeroOrdem){
  numeroOrdem = Caracteres.esquerda(""+numeroOrdem,500);
  numeroOrdem = Caracteres.substituir(numeroOrdem,"]", "");
  numeroOrdem = Caracteres.substituir(numeroOrdem,"[", "");
}

/*LISTA ASSINATURAS*/
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)

// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
  idOrganograma = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
    idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
      
      // pegando as formatações das mascaras de configurações do sistema
      marcaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
marcaraOrganograma 	   = utilitarios.formatacaoMascara(idOrganograma);
marcaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

/*
FIM DOS COMPONENTES
*/

pagamentos_emp = Dados.contabilidade.v1.pagamentosEmpenhos;

camposFonte= "empenho.despesa.organograma.numero,"+
  "empenho.despesa.funcao.numero,"+
  "empenho.despesa.subfuncao.numero,"+
  "empenho.despesa.programa.numero,"+
  "empenho.despesa.acao.numero,"+
  "empenho.despesa.natureza.numero,"+
  "empenho.recursoVinculo.recurso.numero,"+    
  "empenho.despesa.organograma.descricao,"+
  "empenho.despesa.organograma.organogramaPai.descricao,"+
  "empenho.despesa.organograma.organogramaPai.numero,"+
  "empenho.despesa.programa.descricao,"+
  "empenho.despesa.acao.descricao,"+
  "empenho.despesa.natureza.descricao,"+
  "empenho.recursoVinculo.recurso.descricao,"+
  "baixa.numeroDocumento,"+
  "numeroCadastro.numero,"+
  "exercicio.ano,"+
  "entidade.id," +
  "entidade.nome," +
  "entidade.cnpj," +
  "data," +
  "restoPagar," +
  "empenho.numeroCadastro.numero,"+
  "empenho.valor,"+
  "id,"+
  "empenho.id,"+
  "empenho.credor.id," + 
  "empenho.credor.nome," + 
  "empenho.credor.tipo," + 
  "empenho.credor.inscricaoEstadual," + 
  "empenho.credor.credorJuridica.pessoaJuridica.cnpj," + 
  "empenho.credor.credorFisica.pessoaFisica.cpf,"  + 
  "empenho.especificacao," +
  "empenho.recursoVinculo.recurso.tipo," + 
  "baixa.contaBancariaEntidade.conta.numero," + 
  "baixa.contaBancariaEntidade.conta.banco.numeroBanco," + 
  "baixa.contaBancariaCredor.conta.numero,"  + 
  "baixa.contaBancariaEntidade.conta.digito," + 
  "baixa.contaBancariaCredor.conta.banco.numeroBanco," + 
  "baixa.contaBancariaCredor.conta.banco.nome," + 
  "baixa.contaBancariaEntidade.conta.banco.nome," + 
  "baixa.numeroDocumento," + 
  "baixa.valor," ;
camposFonte +=	"empenho.identificador,empenho.credor(id,nome,tipo,inscricaoEstadual),"
camposFonte +=	"empenho.credor.credorFisica.pessoaFisica(rg,cpf),"
camposFonte +=	"empenho.credor.credorJuridica.pessoaJuridica.cnpj,"
camposFonte +=	"empenho.precatorio.credor(id,nome,tipo,inscricaoEstadual),"
camposFonte +=	"empenho.precatorio.credor.credorFisica.pessoaFisica(rg,cpf),"
camposFonte +=	"empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj,"
camposFonte +=	"empenho.divida.credor(id,nome,tipo,inscricaoEstadual),"
camposFonte +=	"empenho.divida.credor.credorFisica.pessoaFisica(rg,cpf),"
camposFonte +=	"empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj,"
camposFonte +=	"empenho.diaria.credor(id,nome,tipo,inscricaoEstadual),"
camposFonte +=	"empenho.diaria.credor.credorFisica.pessoaFisica(rg,cpf),"
camposFonte +=	"empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj"
;
  
  criterioFonte =  "exercicio.ano = $exercicio and entidade.id = $entidade";

se(dataInicial) { 
  criterioFonte += " and data >= $dataInicial"; 
}

se(dataFinal) { 
  criterioFonte += " and data <= $dataFinal";
}

se(numeroOrdem) { 
  criterioFonte += " and numeroCadastro.numero in ($numeroOrdem)"; 
}

se(credor) { 
  criterioFonte += " and empenho.credor.id = $credor"; 
}


ordenacaoFonte = "entidade.id, exercicio.ano, restoPagar desc, numeroCadastro.numero";

chave = "";
mapaPagamentoEmpenhos = [:];

percorrer(pagamentos_emp.busca(campos:camposFonte,criterio:criterioFonte,ordenacao:ordenacaoFonte)){ pagamentos_emp ->
  
  // VERIFICANDO SEGUNDO O IDENTIFICADOR DO EMPENHO, QUAL ARVORE EU TENHO QUE ACESSAR PARA PEGAR OS DADOS DO CREDOR
  idCredor = "";
  //imprimir pagamentos_emp.empenho.identificador
  se(pagamentos_emp.empenho.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA"]){
    idCredor = pagamentos_emp.empenho.credor.id;
    nomeCredor = pagamentos_emp.empenho.credor.nome;
    se(pagamentos_emp.empenho.credor.tipo == "FISICA"){ cpfCnpjCredor = pagamentos_emp.empenho.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); descricaoCpfCnpjCredor = "CPF.:"; }senao{ cpfCnpjCredor = pagamentos_emp.empenho.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor); descricaoCpfCnpjCredor = "CNPJ.:";}
  }senao{
    se(pagamentos_emp.empenho.identificador in ["DIARIA"]){
      idCredor = pagamentos_emp.empenho.diaria.credor.id;
      nomeCredor = pagamentos_emp.empenho.diaria.credor.nome;
      se(pagamentos_emp.empenho.diaria.credor.tipo == "FISICA"){ cpfCnpjCredor = pagamentos_emp.empenho.diaria.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); descricaoCpfCnpjCredor = "CPF.:"; }senao{ cpfCnpjCredor = pagamentos_emp.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor); descricaoCpfCnpjCredor = "CNPJ.:";}   
    }senao{
      se(pagamentos_emp.empenho.identificador in ["PRECATORIO"]){
        idCredor = pagamentos_emp.empenho.precatorio.credor.id;
        nomeCredor = pagamentos_emp.empenho.precatorio.credor.nome;
        se(pagamentos_emp.empenho.precatorio.credor.tipo == "FISICA"){ cpfCnpjCredor = pagamentos_emp.empenho.precatorio.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); descricaoCpfCnpjCredor = "CPF.:";}senao{ cpfCnpjCredor = pagamentos_emp.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor); descricaoCpfCnpjCredor = "CNPJ.:";}   
      }senao{
        se(pagamentos_emp.empenho.identificador in ["DIVIDA"]){
          idCredor = pagamentos_emp.empenho.divida.credor.id;
          nomeCredor = pagamentos_emp.empenho.divida.credor.nome;
          se(pagamentos_emp.empenho.divida.credor.tipo == "FISICA"){ cpfCnpjCredor = pagamentos_emp.empenho.divida.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); descricaoCpfCnpjCredor = "CPF.:";}senao{ cpfCnpjCredor = pagamentos_emp.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor); descricaoCpfCnpjCredor = "CNPJ.:";}          
        }
      }
    }
  }
  
  //imprimir "$idCredor >> $nomeCredor >> $cpfCnpjCredor"
  
  // tipo do recurso do empenho
  tipoRecursoEmpenho = ""
  se(pagamentos_emp.empenho.recursoVinculo.recurso.tipo == "ORDINARIO"){
    tipoRecursoEmpenho = "Ordinário";
  }senao{
    tipoRecursoEmpenho = "Vinculado";
  }
  // inscricao estadual
  se(pagamentos_emp.empenho.credor.inscricaoEstadual.tamanho > 0){
    inscricaoEstadualCredor = "S/ Dados"
  }senao{
    inscricaoEstadualCredor	= pagamentos_emp.empenho.credor.inscricaoEstadual;
  }
  
  especificacaoEmpenho = ""
  
  especificacaoEmpenho = pagamentos_emp.empenho.especificacao;
  
  // conta geral 
  contaGeral = "";
  bancoGeral = "";
  se(pagamentos_emp.baixa.contaBancariaEntidade.conta.numero.tamanho > 0){
    contaGeral = pagamentos_emp.baixa.contaBancariaEntidade.conta.numero
    se(pagamentos_emp.baixa.contaBancariaEntidade.conta.digito.tamanho > 0){
      contaGeral += " - $pagamentos_emp.baixa.contaBancariaEntidade.conta.digito";
    }
  }senao{
    contaGeral = pagamentos_emp.baixa.contaBancariaCredor.conta.numero
    se(pagamentos_emp.baixa.contaBancariaCredor.conta.digito.tamanho > 0){
      contaGeral += " - $pagamentos_emp.baixa.contaBancariaCredor.conta.digito";
    }		
  }
  // banco geral 
  bancoGeral = pagamentos_emp.baixa.contaBancariaEntidade.conta.banco.nome;
  se(bancoGeral.tamanho > 0){
    bancoGeral = "$pagamentos_emp.baixa.contaBancariaEntidade.conta.banco.numeroBanco - $pagamentos_emp.baixa.contaBancariaEntidade.conta.banco.nome";
  }senao{
    bancoGeral = "$pagamentos_emp.baixa.contaBancariaCredor.conta.banco.numeroBanco - $pagamentos_emp.baixa.contaBancariaCredor.conta.banco.nome";
  }
  
  numFuncao = pagamentos_emp.empenho.despesa.funcao.numero?:""
  numSubfuncao = pagamentos_emp.empenho.despesa.subfuncao.numero?:""
  numAcao = pagamentos_emp.empenho.despesa.acao.numero?:""
  
  // PEGANDO DADOS DO PAGAMENTO
  lista = [
    idPagamento  			 : pagamentos_emp.id,
    idEmpenho	 		 	 : pagamentos_emp.empenho.id,
    idLiquidacao             : "",
    organogramaPaiNome		 : pagamentos_emp.empenho.despesa.organograma.organogramaPai.descricao,
    orgao 		    		 : pagamentos_emp.empenho.despesa.organograma.descricao,
    programa 				 : pagamentos_emp.empenho.despesa.programa.descricao,  
    acao 					 : pagamentos_emp.empenho.despesa.acao.descricao,
    natureza 				 : pagamentos_emp.empenho.despesa.natureza.descricao,
    recurso   	    		 : pagamentos_emp.empenho.recursoVinculo.recurso.descricao,
    numOrgao 	    		 : utilitarios.formatarCampo(marcaraOrganograma,pagamentos_emp.empenho.despesa.organograma.numero),
    organogramaPaiNum		 : utilitarios.formatarCampo(marcaraOrganograma,pagamentos_emp.empenho.despesa.organograma.organogramaPai.numero),
    numPrograma				 : pagamentos_emp.empenho.despesa.programa.numero,
    numAcao					 : pagamentos_emp.empenho.despesa.acao.numero,
    numNatureza				 : utilitarios.formatarCampo(marcaraNaturezaDespesa,pagamentos_emp.empenho.despesa.natureza.numero),
    numRecurso	    		 : utilitarios.formatarCampo(marcaraRecurso,pagamentos_emp.empenho.recursoVinculo.recurso.numero),
    numFuncao 	    		 : numFuncao,
    numSubfuncao    		 : pagamentos_emp.empenho.despesa.subfuncao.numero,
    numEmpenho				 : ""+pagamentos_emp.empenho.numeroCadastro.numero,
    valorEmpenho 			 : Numeros.arredonda(pagamentos_emp.empenho.valor,2),
    valorOrdem				 : Numeros.arredonda(pagamentos_emp.baixa.valor,2), 
    dataPagamento			 : pagamentos_emp.data,
    numOrdem				 : ""+pagamentos_emp.numeroCadastro.numero,
    anoOrdem				 : "" + pagamentos_emp.exercicio.ano,
    idCredor				 : idCredor,
    nomeCredor 				 : nomeCredor,
    tipoCredor				 : pagamentos_emp.empenho.credor.tipo,
    tipoRecursoEmpenho 		 : tipoRecursoEmpenho,
    numeroDocumentoBaixa     : pagamentos_emp.baixa.numeroDocumento,
    valorBaixa               : pagamentos_emp.baixa.valor,
    numFuncional			 : numFuncao + "." + numSubfuncao + "." + numAcao,
    cnpjEntidade 			 : utilitarios.formatacoesUtilitarias("CNPJ",pagamentos_emp.entidade.cnpj),	
    restoPagar				 : pagamentos_emp.restoPagar,
    bancoGeral               : bancoGeral,
    contaGeral               : contaGeral,
    especificacaoEmpenho     : especificacaoEmpenho,
    inscricaoEstadualCredor  : inscricaoEstadualCredor,
    cpfCnpjCredor            : cpfCnpjCredor,
    descricaoCpfCnpjCredor   : descricaoCpfCnpjCredor,
    pagamentosAnt            : 0.0,
    saldoAB                  : 0.0,
    totalRetencoesLiquidacao : 0.0,
    totalEmpAnula            : 0.0,
    valorAnulaOrdem          : 0.0,
    valorAnulaEmpenho        : 0.0,
    listaRecursosPagamento   : [],
    listaAssinaturas         : listaAssinaturas,
    listaRetencoes           : [],
    idPagEmp                 : 0,
    foneCredor               : "",
    contaNumero              : "",
    contaDigito              : "",
    agenciaNumero            : "",  
    agenciaDigito            : "", 
    bancoNumero              : "",
    bancoNome                : "",
    cidadeCredor             : "" ,
    bairroCredor             : "",
    enderecoCredor           : "" ,
    cepCredor                : "",
    numeroCredor             : "" ,
    ufCredor                 : "",
    siaficIdentificacao      : siaficIdentificacao
  ]
  
  chave = pagamentos_emp.id
  mapaPagamentoEmpenhos[chave] = lista
  
}

listaRecursosPagamento = []

for(i in mapaPagamentoEmpenhos.keySet().collate(200)){
  // anulação da OP
  valorAnulaOrdem = 0.0;
  Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos.busca(campos:"pagamento.id, valorAnulacaoBaixa", criterio:"pagamento.id in (${i.join(',')})").each{ anula_pagamentos ->
    chave = anula_pagamentos.pagamento.id
    if(mapaPagamentoEmpenhos[chave]){
      mapaPagamentoEmpenhos[chave]["valorAnulaOrdem"] = Numeros.arredonda((valorAnulaOrdem + anula_pagamentos.valorAnulacaoBaixa),2);
    } 
  }
  
  // percorrer as liquidações do pagamento
  Dados.contabilidade.v1.pagamentosVinculosLiquidacoes.busca(campos:"liquidacao.id, valor, liquidacao.especificacao, pagamento.id", criterio:"pagamento.id in (${i.join(',')})").each{ pagamentos_liq ->
    
    mapaPagamentoEmpenhos[pagamentos_liq.pagamento.id]["idLiquidacao"] = pagamentos_liq.liquidacao.id;
    
    se(pagamentos_liq.liquidacao.especificacao.tamanho > 0){
      if(mapaPagamentoEmpenhos[pagamentos_liq.pagamento.id]){
        mapaPagamentoEmpenhos[pagamentos_liq.pagamento.id]["especificacaoEmpenho"] = pagamentos_liq.liquidacao.especificacao;
      }
    }    
    
  }
  numeroRecurso = ""
  // montando lista de recursos
  Dados.contabilidade.v1.recursos.pagamentos.busca(campos: "recursoVinculo.recurso.numero,recursoVinculo.recurso.descricao,recursoVinculo.valor,pagamento.id", criterio: "pagamento.id in (${i.join(',')})").each{ recursosPagamento ->
    
    listaRecursosPagamento = [
      numeroRecurso : recursosPagamento.recursoVinculo.recurso.numero,
      descricaoRecurso : recursosPagamento.recursoVinculo.recurso.descricao,
      valorRecurso : Numeros.arredonda(recursosPagamento.recursoVinculo.valor,2)
    ]
    
    if(mapaPagamentoEmpenhos[recursosPagamento.pagamento.id]){
      mapaPagamentoEmpenhos[recursosPagamento.pagamento.id]["listaRecursosPagamento"] = listaRecursosPagamento;
    }    
    
  }
  
}
// FIM DAS ANULAÇÕES

//Anulação de empenhos
mapaEmpenho = [:];
for(i in mapaPagamentoEmpenhos.values().idEmpenho.unique().collate(200)){
  Dados.contabilidade.v1.anulacoes.empenhos.busca(campos:"empenho.id, anulacao.valor", criterio:"empenho.id in (${i.join(',')})").each{ anula_empenhos ->
    
    if(mapaEmpenho[anula_empenhos.empenho.id]){
      mapaEmpenho[anula_empenhos.empenho.id].valorAnulaEmpenho += Numeros.arredonda(anula_empenhos.anulacao.valor,2)
    }else {
      mapaEmpenho[anula_empenhos.empenho.id] = [ valorAnulaEmpenho: Numeros.arredonda(anula_empenhos.anulacao.valor,2), pagamentos: [] ]
    }
    
  }
  
  // acha valor dos pagamentos anteriores
  Dados.contabilidade.v1.pagamentosEmpenhos.busca(campos: "empenho.id, baixa.valor, valorTotalPagamento, id", criterio: "empenho.id in (${i.join(',')})").each{ pagamentos_ant ->
    
    if(mapaEmpenho[pagamentos_ant.empenho.id]){
      mapaEmpenho[pagamentos_ant.empenho.id]["pagamentos"] << [ valor: (pagamentos_ant.valorTotalPagamento?:0.0), id: pagamentos_ant.id ];
    }else {
      mapaEmpenho[pagamentos_ant.empenho.id] = [ valorAnulaEmpenho: 0.0, pagamentos: [[ valor: (pagamentos_ant.valorTotalPagamento?:0.0), id: pagamentos_ant.id ]] ]
    }
    
  }
  
}
mapaLiquidacao = [:];
for(i in mapaPagamentoEmpenhos.values().idLiquidacao.unique().collate(200)){
  // percorrer  as retenções do pagamento 
  totalRetencoesLiquidacao = 0.0;  
  
  //PERCORRENDO RETENCOES DOS PAGAMENTOS 
  Dados.contabilidade.v1.retencoes.liquidacoes.busca(campos:"liquidacao.id,retencaoVinculo.valor,retencaoVinculo.retencaoExercicio.retencao.descricao",criterio:"liquidacao.id in (${i.join(',')})").each{ retLiq ->
    
    listaRetencoes = [
      descricao: retLiq.retencaoVinculo.retencaoExercicio.retencao.descricao,
      valor: Numeros.arredonda(retLiq.retencaoVinculo.valor,2)
    ]
    
    if(mapaLiquidacao[retLiq.liquidacao.id]){
      mapaLiquidacao[retLiq.liquidacao.id]["listaRetencoes"] = listaRetencoes;
      mapaLiquidacao[retLiq.liquidacao.id]["totalRetencoesLiquidacao"] = Numeros.arredonda((totalRetencoesLiquidacao + retLiq.retencaoVinculo.valor),2);
    }
    
  } // fechando retenção 
}

mapaCredor = [:];
for(i in mapaPagamentoEmpenhos.values().idCredor.unique().collate(200)){
  // monta o endereço do credor
  cidadeCredor = "" ;
  bairroCredor = "";
  enderecoCredor = "" ;
  cepCredor = "";
  numeroCredor = "" ;
  ufCredor = ""
  Dados.contabilidade.v1.enderecos.busca(campos: "municipio.nome, municipio.uf, municipio.estado.nome, logradouro.nome, logradouro.cep, bairro.nome, numero, credor.id, cep", criterio: "credor.id in (${i.join(',')})").each{ endereco ->
    
    mapaCredor[endereco.credor.id] = [
      cidadeCredor: "" + endereco.municipio.nome,  
      bairroCredor: "" + endereco.bairro.nome,
      enderecoCredor: "" + endereco.logradouro.nome,
      cepCredor: "" + endereco.cep,
      numeroCredor: "" + "" + endereco.numero,
      ufCredor: "" + endereco.municipio.uf,
      foneCredor: "",
      contaNumero: "",
      contaDigito: "",
      agenciaNumero: "", 
      agenciaDigito: "",
      bancoNumero: "",
      bancoNome: ""
    ]
    
  }
  
  // pega o telefone do credor
  foneCredor = "" ;
  Dados.contabilidade.v1.telefones.busca(campos: "numero,principal,credor.id", criterio:"credor.id in (${i.join(',')}) and (principal = true or principal is null)").each{ fone -> 
    foneCredor = "" + fone.numero;
    
    se (foneCredor != ""){
      foneCredor = utilitarios.formatacoesUtilitarias("TELEFONE",foneCredor) 
    }
    
    if(mapaCredor[fone.credor.id]){
      mapaCredor[fone.credor.id]["foneCredor"] = foneCredor
    }
    
  }
  
  // monta as contas do credor 
  contaNumero 	= "";
  contaDigito 	= "";
  agenciaNumero	= "";  
  agenciaDigito	= ""; 
  bancoNumero  	= "";
  bancoNome    	= "";
  Dados.contabilidade.v1.contasBancariasCredores.busca(campos: "conta.numero,conta.digito,conta.agencia.numeroAgencia,conta.agencia.digitoAgencia,conta.banco.nome,conta.banco.numeroBanco,credor.id" , criterio:"credor.id in (${i.join(',')})").each{ contas -> 
    
    if(mapaCredor[contas.credor.id]){
      mapaCredor[contas.credor.id]["contaNumero"] = ""+contas.conta.numero;
      mapaCredor[contas.credor.id]["contaDigito"] = ""+contas.conta.digito;
      mapaCredor[contas.credor.id]["agenciaNumero"] = ""+contas.conta.agencia.numeroAgencia; 
      mapaCredor[contas.credor.id]["agenciaDigito"] = ""+contas.conta.agencia.digitoAgencia; 
      mapaCredor[contas.credor.id]["bancoNumero"] = ""+contas.conta.banco.numeroBanco;
      mapaCredor[contas.credor.id]["bancoNome"] = ""+contas.conta.banco.nome;
    }
    
  }
}

for(map in mapaPagamentoEmpenhos){
  
  if(mapaEmpenho[map.value.idEmpenho]){
    map['value']['valorAnulaEmpenho'] = mapaEmpenho[map.value.idEmpenho].valorAnulaEmpenho
    totalPagAnt = 0.0;
    mapaEmpenho[map.value.idEmpenho].pagamentos.each{ i -> 
      if(i.id != map.value.idPagamento){
        totalPagAnt += i.valor
      }
    }
  }
  if(mapaLiquidacao[map.value.idLiquidacao]){
    map['value']['listaRetencoes'] = mapaLiquidacao[map.value.idLiquidacao].listaRetencoes
    map['value']['totalRetencoesLiquidacao'] = mapaLiquidacao[map.value.idLiquidacao].totalRetencoesLiquidacao
  }
  if(mapaCredor[map.value.idCredor]){
    map['value']['cidadeCredor'] = mapaCredor[map.value.idCredor].cidadeCredor
    map['value']['bairroCredor'] = mapaCredor[map.value.idCredor].bairroCredor
    map['value']['enderecoCredor'] = mapaCredor[map.value.idCredor].enderecoCredor
    map['value']['cepCredor'] = mapaCredor[map.value.idCredor].cepCredor
    map['value']['numeroCredor'] = mapaCredor[map.value.idCredor].numeroCredor
    map['value']['ufCredor'] = mapaCredor[map.value.idCredor].ufCredor
    map['value']['foneCredor'] = mapaCredor[map.value.idCredor].foneCredor
    map['value']['contaNumero'] = mapaCredor[map.value.idCredor].contaNumero
    map['value']['contaDigito'] = mapaCredor[map.value.idCredor].contaDigito
    map['value']['agenciaNumero'] = mapaCredor[map.value.idCredor].agenciaNumero
    map['value']['agenciaDigito'] = mapaCredor[map.value.idCredor].agenciaDigito
    map['value']['bancoNumero'] = mapaCredor[map.value.idCredor].bancoNumero
    map['value']['bancoNome'] = mapaCredor[map.value.idCredor].bancoNome
  }
  
  totalOrdemRet = ((map.value.totalRetencoesLiquidacao + map.value.valorOrdem) - map.value.valorAnulaOrdem)
  totalEmpAnula = map.value.valorEmpenho - map.value.valorAnulaEmpenho
  
  dados << [
    numOrgao: map.value.numOrgao,
    orgao: map.value.orgao, 		    
    numPrograma: map.value.numPrograma,
    programa: map.value.programa, 
    numAcao: map.value.numAcao,
    acao: map.value.acao,
    numNatureza: map.value.numNatureza,
    natureza : map.value. natureza,
    numRecurso: map.value.numRecurso,
    recurso : map.value. recurso,
    numFuncao: map.value.numFuncao,
    numSubfuncao: map.value.numSubfuncao,
    numEmpenho : map.value.numEmpenho,
    valorEmpenho: map.value.valorEmpenho,
    valorAnulaEmpenho: map.value.valorAnulaEmpenho,
    numOrdem : map.value.numOrdem,
    valorOrdem : map.value.valorOrdem,
    anoOrdem: map.value.anoOrdem,
    restoPagar: map.value.restoPagar,
    dataPagamento: map.value.dataPagamento,
    totalOrdemRet: totalOrdemRet,
    totalRetencoesLiquidacao: map.value.totalRetencoesLiquidacao,
    valorAnulaOrdem: map.value.valorAnulaOrdem,
    totalEmpAnula: totalEmpAnula,
    pagamentosAnt: totalPagAnt,
    cpfCnpjCredor: map.value.cpfCnpjCredor,
    descricaoCpfCnpjCredor: map.value.descricaoCpfCnpjCredor,
    nomeCredor: map.value.nomeCredor,
    tipoCredor: map.value.tipoCredor,
    inscricaoEstadualCredor: map.value.inscricaoEstadualCredor,
    saldoAB: totalEmpAnula - (totalOrdemRet + totalPagAnt),
    cidadeCredor: map.value.cidadeCredor,
    bairroCredor: map.value.bairroCredor,
    enderecoCredor: map.value.enderecoCredor ,
    cepCredor: map.value.cepCredor,
    numeroCredor: map.value.numeroCredor,
    ufCredor: map.value.ufCredor,
    foneCredor: map.value.foneCredor,
    contaNumero: map.value.contaNumero,
    contaDigito: map.value.contaDigito,
    agenciaNumero: map.value.agenciaNumero,
    agenciaDigito: map.value.agenciaDigito,
    bancoNumero: map.value.bancoNumero,
    bancoNome: map.value.bancoNome,
    especificacaoEmpenho: map.value.especificacaoEmpenho,
    listaRetencoes: map.value.listaRetencoes,
    tipoRecursoEmpenho: map.value.tipoRecursoEmpenho,
    listaRecursosPagamento: map.value.listaRecursosPagamento,
    contaGeral: map.value.contaGeral,
    bancoGeral: map.value.bancoGeral,
    numeroDocumentoBaixa : map.value.numeroDocumentoBaixa,
    valorBaixa: map.value.valorBaixa,
    numFuncional: map.value.numFuncional,
    organogramaPaiNum: map.value.organogramaPaiNum,
    organogramaPaiNome: map.value.organogramaPaiNome,
    listaAssinaturas: map.value.listaAssinaturas,
    siaficIdentificacao: map.value.siaficIdentificacao
  ]
  
}

// ADICIONANDO PAGAMENTOS A COLEÇÃO
dados.each{ i ->
  imprimir i
  fonteDinamicaOrdemPagamento.inserirLinha(i)
}

retornar fonteDinamicaOrdemPagamento;