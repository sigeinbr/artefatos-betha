esquema = [
  numeroAta: Esquema.caracter,
  anoAta: Esquema.caracter,
  dataAssinatura: Esquema.caracter,
  dataVencimento: Esquema.caracter,
  nomeFornecedor: Esquema.caracter,
  cpfCnpjFornecedor: Esquema.caracter,
  objetoAta: Esquema.caracter,
  numeroItem: Esquema.caracter,
  especificacaoMaterial: Esquema.caracter,
  unidadeMedida: Esquema.caracter,
  valorUnitario: Esquema.numero,
  qtdAta: Esquema.numero,
  qtdContratado: Esquema.numero,
  qtdSaldoAta: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema);

/*
pEntidadeId = "3796";
pNrAta = "3";
pAnoAta = "2019";
pFornecedor = nulo; //"557782";
pEspecificacao = "N";
*/

// Organiza os parâmetros recebidos
pEntidadeId = parametros.pEntidadeId.valor?:nulo;
pNrAta = parametros.pNrAta.valor?:nulo;
pAnoAta = parametros.pAnoAta.valor?:nulo;
pFornecedor	= parametros.pFornecedor.valor?:nulo;
pEspecificacao = parametros.pEspecificacao.valor?:nulo;
pVigente = parametros.pVigente.selecionado?.valor?:nulo

listaAta = []
listaFornecedor = []

se(pNrAta) {
  percorrer(pNrAta.split(",")){
    listaAta << Numeros.numero(item)
  }
}senao {
  listaAta = nulo
}

se(pFornecedor){
  percorrer(pFornecedor.split(",")){
    listaFornecedor << Numeros.numero(item)
  }
}senao {
  	listaFornecedor = nulo
  }

/*Organiza listas, mapas e variáveis*/
mapaItens = [:];
numProcesso = "";
anoProcesso = "";

/*Fonte Principal de Itens da Atas*/
fonteAtasItens = Dados.compras.v1.atasregistropreco.atasregistroprecoitem;

/*Declaração dos criterios da pesquisa Atas Itens*/
criteriosAtasItens = nulo;
criteriosAtasItens = Criterio.onde("entidade.id").igual(pEntidadeId).
  e("numeroAta").contidoEm(listaAta).
  e("ataRegistroPreco.parametroExercicio.exercicio").igual(pAnoAta).
  e("fornecedor.id").contidoEm(listaFornecedor);

imprimir "criteriosAtasItens: $criteriosAtasItens"
/*Declaração dos campos da pesquisa Atas Itens*/
camposAtasItens = "ataRegistroPreco(numeroAta,situacao, parametroExercicio(exercicio), dataAssinatura, dataVencimento, fornecedor(id, pessoa(nome, cpfCnpj)), objeto, processoAdministrativo(numeroProcesso, parametroExercicio.exercicio)), processoAdministrativoItemGerado(numero), material(descricao, unidadeMedida(simbolo)), materialEspecificacao(descricao), valorUnitario, quantidade";

/*Declaração da ordenacao da pesquisa Atas Itens*/
ordenacaoAtasItens = "fornecedor.id, numeroAta, processoAdministrativoItemGerado.numero";

dadosAtasItens = fonteAtasItens.busca(criterio: criteriosAtasItens, campos: camposAtasItens, ordenacao: ordenacaoAtasItens)

percorrer (dadosAtasItens) { itensAta ->
  /*Organiza variáveis e trata resultados*/
  
  /* Organizar variáveis conforme forem Vigente igual a "SIM" */ 
  se(pVigente == "SIM") {
    
    se(itensAta.ataRegistroPreco.dataVencimento > Datas.hoje()) {
     
      se(pEspecificacao == "S"){
        especificacaoMaterial = itensAta.materialEspecificacao.descricao?:"";
      }senao{
        especificacaoMaterial = itensAta.material.descricao?:"";
      }
      auxNumProcesso = ""+itensAta.ataRegistroPreco.processoAdministrativo.numeroProcesso;
      auxAnoProcesso = ""+itensAta.ataRegistroPreco.processoAdministrativo.parametroExercicio.exercicio;
      se (numProcesso == ""){
        numProcesso = itensAta.ataRegistroPreco.processoAdministrativo.numeroProcesso+"";
        anoProcesso = itensAta.ataRegistroPreco.processoAdministrativo.parametroExercicio.exercicio+"";
      } senao{
        se(numProcesso.expressao(~/$auxNumProcesso+/).encontrouPadrao() == false){
          numProcesso += ", " + itensAta.ataRegistroPreco.processoAdministrativo.numeroProcesso;
        }
        se(anoProcesso.expressao(~/$auxAnoProcesso+/).encontrouPadrao() == false){
          anoProcesso += ", " + itensAta.ataRegistroPreco.processoAdministrativo.parametroExercicio.exercicio;
        }
      }
      /*Preenchimento das chaves do Mapa*/
      chaveAta = [
        numeroProcesso: itensAta.ataRegistroPreco.processoAdministrativo.numeroProcesso,
        anoProcesso: itensAta.ataRegistroPreco.processoAdministrativo.parametroExercicio.exercicio,
        idFornecedor: itensAta.ataRegistroPreco.fornecedor.id,
        numeroItem: itensAta.processoAdministrativoItemGerado.numero
      ];
      /*Preenchimento dos valores do Mapa*/
      mapaItens[chaveAta] = [
        numeroAta: itensAta.ataRegistroPreco.numeroAta,   
        anoAta: itensAta.ataRegistroPreco.parametroExercicio.exercicio,
        dataAssinatura: itensAta.ataRegistroPreco.dataAssinatura.formatar("dd/MM/yyyy"),
        dataVencimento: itensAta.ataRegistroPreco.dataVencimento.formatar("dd/MM/yyyy"),
        especificacaoMaterial: especificacaoMaterial,
        nomeFornecedor: itensAta.ataRegistroPreco.fornecedor.pessoa.nome?:"",
        cpfCnpjFornecedor: itensAta.ataRegistroPreco.fornecedor.pessoa.cpfCnpj?:"",
        objetoAta: itensAta.ataRegistroPreco.objeto?:"",
        unidadeMedida: itensAta.material.unidadeMedida.simbolo?:"",
        valorUnitario: itensAta.valorUnitario?:0,
        qtdAta: itensAta.quantidade,
        qtdContratado: 0,
        qtdSaldoAta: itensAta.quantidade
      ];
    }
  }
  
  se(pVigente == "NAO" || pVigente == null) {
   
    /* Organizar variáveis conforme forem Vigente igual a "NAO" */
    se(pEspecificacao == "S"){
      especificacaoMaterial = itensAta.materialEspecificacao.descricao?:"";
    }senao{
      especificacaoMaterial = itensAta.material.descricao?:"";
    }
    auxNumProcesso = ""+itensAta.ataRegistroPreco.processoAdministrativo.numeroProcesso;
    auxAnoProcesso = ""+itensAta.ataRegistroPreco.processoAdministrativo.parametroExercicio.exercicio;
    se (numProcesso == ""){
      numProcesso = itensAta.ataRegistroPreco.processoAdministrativo.numeroProcesso+"";
      anoProcesso = itensAta.ataRegistroPreco.processoAdministrativo.parametroExercicio.exercicio+"";
    } senao{
      se(numProcesso.expressao(~/$auxNumProcesso+/).encontrouPadrao() == false){
        numProcesso += ", " + itensAta.ataRegistroPreco.processoAdministrativo.numeroProcesso;
      }
      se(anoProcesso.expressao(~/$auxAnoProcesso+/).encontrouPadrao() == false){
        anoProcesso += ", " + itensAta.ataRegistroPreco.processoAdministrativo.parametroExercicio.exercicio;
      }
    }
    /*Preenchimento das chaves do Mapa*/
    chaveAta = [
      numeroProcesso: itensAta.ataRegistroPreco.processoAdministrativo.numeroProcesso,
      anoProcesso: itensAta.ataRegistroPreco.processoAdministrativo.parametroExercicio.exercicio,
      idFornecedor: itensAta.ataRegistroPreco.fornecedor.id,
      numeroItem: itensAta.processoAdministrativoItemGerado.numero
    ];
    /*Preenchimento dos valores do Mapa*/
    mapaItens[chaveAta] = [
      numeroAta: itensAta.ataRegistroPreco.numeroAta,   
      anoAta: itensAta.ataRegistroPreco.parametroExercicio.exercicio,
      dataAssinatura: itensAta.ataRegistroPreco.dataAssinatura.formatar("dd/MM/yyyy"),
      dataVencimento: itensAta.ataRegistroPreco.dataVencimento.formatar("dd/MM/yyyy"),
      especificacaoMaterial: especificacaoMaterial,
      nomeFornecedor: itensAta.ataRegistroPreco.fornecedor.pessoa.nome?:"",
      cpfCnpjFornecedor: itensAta.ataRegistroPreco.fornecedor.pessoa.cpfCnpj?:"",
      objetoAta: itensAta.ataRegistroPreco.objeto?:"",
      unidadeMedida: itensAta.material.unidadeMedida.simbolo?:"",
      valorUnitario: itensAta.valorUnitario?:0,
      qtdAta: itensAta.quantidade,
      qtdContratado: 0,
      qtdSaldoAta: itensAta.quantidade
    ];
  }
}

/*Fonte Principal de Itens da Contratação*/
fonteContratacoesItens = Dados.contratos.v1.contratacoes.itens;

/*Declaração dos criterios da pesquisa Contratação Itens*/

se(numProcesso && anoProcesso){
	criteriosContratacoesItens = "contratacao.numeroProcesso in ($numProcesso) and contratacao.anoProcesso in ($anoProcesso)";
}senao {
	criteriosContratacoesItens = "";
}

se(pFornecedor && numProcesso == "" && anoProcesso == ""){
  criteriosContratacoesItens += "contratacao.fornecedor.id in ($pFornecedor)";
}
se(pFornecedor && numProcesso != "" && anoProcesso != ""){
	 criteriosContratacoesItens += " and contratacao.fornecedor.id in ($pFornecedor)";
}

se(!pFornecedor && numProcesso == "" && anoProcesso == ""){
  criteriosContratacoesItens += "";
}

/*Declaração dos campos da pesquisa Contratação Itens*/
camposContratacoesItens = "contratacao(ataRegistroPreco(dataVencimento), entidadePA.id, sequencial, numeroAtaRegistroPreco, anoAtaRegistroPreco, processoAdministrativo(numeroProcesso, parametroExercicio.exercicio), fornecedor.id), numero, quantidade";

/*Declaração da ordenacao da pesquisa Contratação Itens*/
ordenacaoContratacoesItens = "contratacao.fornecedor.id, contratacao.sequencial, numero";

dadosContratacoesItens = fonteContratacoesItens.busca(criterio: criteriosContratacoesItens, campos: camposContratacoesItens, ordenacao: ordenacaoContratacoesItens)

percorrer (dadosContratacoesItens) { itensContratacao ->
  
   /* Organizar variáveis conforme forem Vigente igual a "SIM" */
  se(pVigente == "SIM") {
    se(itensContratacao.contratacao.ataRegistroPreco.dataVencimento > Datas.hoje()) {
      
      se(itensContratacao.contratacao.entidadePA.id == pEntidadeId){
        /*Preenchimento das chaves do Mapa*/
        chaveContratacao = [
          numeroProcesso: itensContratacao.contratacao.processoAdministrativo.numeroProcesso,
          anoProcesso: itensContratacao.contratacao.processoAdministrativo.parametroExercicio.exercicio,
          idFornecedor: itensContratacao.contratacao.fornecedor.id,
          numeroItem: itensContratacao.numero
        ];
        se(mapaItens[chaveContratacao]){
          mapaItens[chaveContratacao].qtdContratado += itensContratacao.quantidade;
          mapaItens[chaveContratacao].qtdSaldoAta -= itensContratacao.quantidade;
        }
      }
    }
  }
  
  se(pVigente == "NAO" || pVigente == null) {
   
    /* Organizar variáveis conforme forem Vigente igual a "NAO" */
    se(itensContratacao.contratacao.entidadePA.id == pEntidadeId){
      /*Preenchimento das chaves do Mapa*/
      chaveContratacao = [
        numeroProcesso: itensContratacao.contratacao.processoAdministrativo.numeroProcesso,
        anoProcesso: itensContratacao.contratacao.processoAdministrativo.parametroExercicio.exercicio,
        idFornecedor: itensContratacao.contratacao.fornecedor.id,
        numeroItem: itensContratacao.numero
      ];
      se(mapaItens[chaveContratacao]){
        mapaItens[chaveContratacao].qtdContratado += itensContratacao.quantidade;
        mapaItens[chaveContratacao].qtdSaldoAta -= itensContratacao.quantidade;
      }
    }
  }
}

mapaItens.each{ k,v ->
  fonte.inserirLinha([
    numeroAta: v.numeroAta,
    anoAta: v.anoAta,
    dataAssinatura: v.dataAssinatura,
    dataVencimento: v.dataVencimento,
    nomeFornecedor: v.nomeFornecedor,
    cpfCnpjFornecedor: v.cpfCnpjFornecedor,
    objetoAta: v.objetoAta,
    numeroItem: k.numeroItem,
    especificacaoMaterial: v.especificacaoMaterial,
    unidadeMedida: v.unidadeMedida,
    valorUnitario: v.valorUnitario,
    qtdAta: v.qtdAta,
    qtdContratado: v.qtdContratado,
    qtdSaldoAta: v.qtdSaldoAta
  ]);
}

mapaItens.each { k,v ->
 imprimir "$k - $v";
}

retornar fonte;