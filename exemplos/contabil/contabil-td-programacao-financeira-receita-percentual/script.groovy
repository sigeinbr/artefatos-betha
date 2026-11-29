/*
Criado Por Roberto Tosta
Data 26/11/2019
Script para alimentar a Programação Financeira - Receita.
*/

// Script De Cronologia

//Parametros

ano = parametros.ano.valor;
entidade = parametros.entidade.selecionado.valor;
jan = parametros.jan.valor;
fev = parametros.fev.valor;
mar = parametros.mar.valor;
abr = parametros.abr.valor;
maio = parametros.maio.valor;
jun = parametros.jun.valor;
jul = parametros.jul.valor;
ago = parametros.ago.valor;
set = parametros.set.valor;
out = parametros.out.valor;
nov = parametros.nov.valor;
dez = parametros.dez.valor;

//Busca dados no componente unidadegestora
unidadeGestora = Scripts.unidadegestora.importar();
unidadeGestora.retornaEntidade(entidade);
token =  unidadeGestora.retornaEntidade.token;
//imprimir 'token '+ token
if ( !token ){
  imprimir("Erro, não existe token informado no cadastro de Entidades.");
  suspender("Erro, não existe token informado no cadastro de Entidades.");
}

vljan = 0;
vlfev = 0;
vlmar = 0;
vlabr = 0;
vlmaio =0;
vljun = 0;
vljul = 0;
vlago = 0;
vlset = 0;
vlout = 0;
vlnov = 0;
vldez = 0;

total = Numeros.arredonda(jan + fev + mar + abr + maio + jun + jul + ago + set + out + nov + dez,2)

se (total != 100) {
  imprimir( ' Percentual total difere de 100%, favor verificar os parâmetros...');
  suspender( ' Percentual total difere de 100%, favor verificar os parâmetros...');
}

listCronog = [];

contador = 0;
// Fonte
fonteReceitas = Dados.contabilidade.v1.loa.receitas;
filtroReceitas = "loa.exercicio.ano = $ano"

dadosReceitas = fonteReceitas.busca(criterio: filtroReceitas,campos: "natureza.numero, id, metaFinanceira")

percorrer (dadosReceitas) { itemReceitas ->
  idRecLoa = itemReceitas.id; 
contador = + contador + 1;
  
  //Deduções
valorded = 0;  
    listDeducao = [];
  fonteRecursosDeducoesReceitas = Dados.contabilidade.v1.loa.recursosDeducoesReceitas;
filtroRecursosDeducoesReceitas = "deducao.receita.id = $idRecLoa"
dadosRecursosDeducoesReceitas = fonteRecursosDeducoesReceitas.busca(criterio: filtroRecursosDeducoesReceitas,campos: "deducao.detalhe.deducao.deducaoReceita.id, deducao.id, detalhe(valor, recurso(id))")
percorrer (dadosRecursosDeducoesReceitas) { itemRecursosDeducoesReceitas ->
  valorded = valorded + itemRecursosDeducoesReceitas.detalhe.valor
  metaFinanceiraD = itemRecursosDeducoesReceitas.detalhe.valor
  vljanD = Numeros.arredonda((metaFinanceiraD * jan) / 100,2)
  vlfevD = Numeros.arredonda((metaFinanceiraD * fev) / 100,2)
  vlmarD = Numeros.arredonda((metaFinanceiraD * mar) / 100,2)
  vlabrD = Numeros.arredonda((metaFinanceiraD * abr) / 100,2)
  vlmaioD = Numeros.arredonda((metaFinanceiraD * maio) / 100,2)
  vljunD = Numeros.arredonda((metaFinanceiraD * jun) / 100,2)
  vljulD = Numeros.arredonda((metaFinanceiraD * jul) / 100,2)
  vlagoD = Numeros.arredonda((metaFinanceiraD * ago) / 100,2)
  vlsetD = Numeros.arredonda((metaFinanceiraD * set) / 100,2)
  vloutD = Numeros.arredonda((metaFinanceiraD * out) / 100,2)
  vlnovD = Numeros.arredonda((metaFinanceiraD * nov) / 100,2)
  vldezD = Numeros.arredonda((metaFinanceiraD * dez) / 100,2)  

   listDeducao << [
    recurso : [ 
      id : itemRecursosDeducoesReceitas.detalhe.recurso.id.intValue()
    ],
    deducao : [ 
      id : itemRecursosDeducoesReceitas.deducao.detalhe.deducao.deducaoReceita.id.intValue()
    ],
    cronogramas : [
        [
          valorMensal: vljanD,
          mes: "JANUARY"
        ],
        [
          valorMensal: vlfevD,
          mes: "FEBRUARY"
        ],
        [
          valorMensal: vlmarD,
          mes: "MARCH"
        ],
        [
          valorMensal: vlabrD,
          mes: "APRIL"
        ],
        [
          valorMensal: vlmaioD,
          mes: "MAY"
        ],  
        [
          valorMensal: vljunD,
          mes: "JUNE"
        ],
        [
          valorMensal: vljulD,
          mes: "JULY"
        ],
        [
          valorMensal: vlagoD,
          mes: "AUGUST"
        ],
        [
          valorMensal: vlsetD,
          mes: "SEPTEMBER"
        ],
        [
          valorMensal: vloutD,
          mes: "OCTOBER"
        ],
        [
          valorMensal: vlnovD,
          mes: "NOVEMBER"
        ],
        [
          valorMensal: vldezD,
          mes: "DECEMBER"
        ]
      ]
  ]
  
}
  
   metaFinanceira = itemReceitas.metaFinanceira - valorded;

  //Recurso
  listRecurso = [];
  fonteReceitas = Dados.contabilidade.v1.loa.recursosReceitas;
filtroReceitas = "receita.id = $idRecLoa"
dadosReceitas = fonteReceitas.busca(criterio: filtroReceitas,campos: "detalhe.recurso.id, receita(id), detalhe.valor")
percorrer (dadosReceitas) { itemRecurso ->
  metaFinanceiraR = itemRecurso.detalhe.valor
  
  vljanR = Numeros.arredonda((metaFinanceiraR * jan) / 100,2)
  vlfevR = Numeros.arredonda((metaFinanceiraR * fev) / 100,2)
  vlmarR = Numeros.arredonda((metaFinanceiraR * mar) / 100,2)
  vlabrR = Numeros.arredonda((metaFinanceiraR * abr) / 100,2)
  vlmaioR = Numeros.arredonda((metaFinanceiraR * maio) / 100,2)
  vljunR = Numeros.arredonda((metaFinanceiraR * jun) / 100,2)
  vljulR = Numeros.arredonda((metaFinanceiraR * jul) / 100,2)
  vlagoR = Numeros.arredonda((metaFinanceiraR * ago) / 100,2)
  vlsetR = Numeros.arredonda((metaFinanceiraR * set) / 100,2)
  vloutR = Numeros.arredonda((metaFinanceiraR * out) / 100,2)
  vlnovR = Numeros.arredonda((metaFinanceiraR * nov) / 100,2)
  vldezR = Numeros.arredonda((metaFinanceiraR * dez) / 100,2)  
  
  
  listRecurso << [
    recurso : [ 
      id : itemRecurso.detalhe.recurso.id.intValue()
    ],
    cronogramas : [
        [
          valorMensal: vljanR,
          mes: "JANUARY"
        ],
        [
          valorMensal: vlfevR,
          mes: "FEBRUARY"
        ],
        [
          valorMensal: vlmarR,
          mes: "MARCH"
        ],
        [
          valorMensal: vlabrR,
          mes: "APRIL"
        ],
        [
          valorMensal: vlmaioR,
          mes: "MAY"
        ],  
        [
          valorMensal: vljunR,
          mes: "JUNE"
        ],
        [
          valorMensal: vljulR,
          mes: "JULY"
        ],
        [
          valorMensal: vlagoR,
          mes: "AUGUST"
        ],
        [
          valorMensal: vlsetR,
          mes: "SEPTEMBER"
        ],
        [
          valorMensal: vloutR,
          mes: "OCTOBER"
        ],
        [
          valorMensal: vlnovR,
          mes: "NOVEMBER"
        ],
        [
          valorMensal: vldezR,
          mes: "DECEMBER"
        ]
      ]
  ]
}
  
  
  
  imprimir 'natureza ' + itemReceitas.natureza.numero
  imprimir 'metaFinanceira ' + metaFinanceira
  vljan = Numeros.arredonda((metaFinanceira * jan) / 100,2)
  vlfev = Numeros.arredonda((metaFinanceira * fev) / 100,2)
  vlmar = Numeros.arredonda((metaFinanceira * mar) / 100,2)
  vlabr = Numeros.arredonda((metaFinanceira * abr) / 100,2)
  vlmaio = Numeros.arredonda((metaFinanceira * maio) / 100,2)
  vljun = Numeros.arredonda((metaFinanceira * jun) / 100,2)
  vljul = Numeros.arredonda((metaFinanceira * jul) / 100,2)
  vlago = Numeros.arredonda((metaFinanceira * ago) / 100,2)
  vlset = Numeros.arredonda((metaFinanceira * set) / 100,2)
  vlout = Numeros.arredonda((metaFinanceira * out) / 100,2)
  vlnov = Numeros.arredonda((metaFinanceira * nov) / 100,2)
  vldez = Numeros.arredonda((metaFinanceira * dez) / 100,2)  
  imprimir 'vljan ' + Numeros.arredonda((metaFinanceira * jan) / 100,2)
  totalMetaCalculada =   (vljan + vlfev + vlmar + vlabr + vlmaio + vljun + vljul + vlago + vlset + vlout + vlnov + vldez)  ;
  
  se (totalMetaCalculada > metaFinanceira ) {
    vldez = vldez - (totalMetaCalculada-metaFinanceira) 
  }
  se (totalMetaCalculada < metaFinanceira ) {
    vldez = vldez + (metaFinanceira - totalMetaCalculada) 
  }  
  
  // alimentando o json de envio
  listCronog << [
    idGerado : [ 
      id : itemReceitas.id.intValue()
    ],
    idIntegracao: String.valueOf(contador),    
    content : [
      exercicio:ano,
      cronogramasMensaisReceita : [
        [
          valorMensal: vljan,
          mes: "JANUARY"
        ],
        [
          valorMensal: vlfev,
          mes: "FEBRUARY"
        ],
        [
          valorMensal: vlmar,
          mes: "MARCH"
        ],
        [
          valorMensal: vlabr,
          mes: "APRIL"
        ],
        [
          valorMensal: vlmaio,
          mes: "MAY"
        ],  
        [
          valorMensal: vljun,
          mes: "JUNE"
        ],
        [
          valorMensal: vljul,
          mes: "JULY"
        ],
        [
          valorMensal: vlago,
          mes: "AUGUST"
        ],
        [
          valorMensal: vlset,
          mes: "SEPTEMBER"
        ],
        [
          valorMensal: vlout,
          mes: "OCTOBER"
        ],
        [
          valorMensal: vlnov,
          mes: "NOVEMBER"
        ],
        [
          valorMensal: vldez,
          mes: "DECEMBER"
        ]
      ],
      loa : [
        id: itemReceitas.id.intValue()
      ],
      cronogramasRecursos: listRecurso,
      cronogramasDeducoes: listDeducao
    ]
  ]; 
  
  
}

contador = 0;
//imprimir listCronog.size()
percorrer(listCronog.collate(25) ) {
  
  contador = contador + 1;  
  
  imprimir 'Inicio da Cronologia '+ Datas.hoje().formatar('HH:mm:ss')
  // Inicio do envio dos pacotes 
  urlEnvio = 'https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/programacoes-financeiras-receitas-loas'
  //token = parametros.token.valor;
  token = 'Bearer ' + token;
  conteudoLote = item;
  imprimir 'conteudoLote ' + conteudoLote
  serviceLayerContabil = "https://con-sl-rest.betha.cloud/contabil/service-layer";
  servicoServiveLayer = "PUT";
  
  idLote = ""
  
  // preparando os dados para envio
  // criando o serviço http 
  servico = Http.servico(urlEnvio)  
  //criando o PUT dos dados para o cloud
  resposta = servico.cabecalho('Authorization',token)
  .cabecalho('Content-Type','application/json')
  .PUT(conteudoLote, Http.JSON);
  
  // pegando o resultado do metodo post e trannsformando ele em json
  respostaJSON = resposta.json();  
  imprimir 'Lote Envio ' + respostaJSON;
  imprimir 'Código Resposta Lote ' + resposta.codigo();
  
  // verifica se o retorno veio sem erros contendo o lote de migração e criando tratativas
  se(resposta.codigo() == 200){ // código 200 significa que a consulta foi correta
    idLote =  respostaJSON.idLote; // retornando o id do lote que foi processado e inserindo o mesmo em uma lista de ids para posterior consulta
    imprimir '|************************************************************************************************|'
    imprimir '       Lote Processado com Sucesso, Lote/Id: ' + contador + " / " + idLote
    imprimir '|************************************************************************************************|'
  }senao{
    // imprimir os dados do lote que não foi enviado via service layer    
    imprimir "Lote não processado, erro: " + resposta.codigo()
    imprimir "Resultado do envio : " + resposta.conteudo();
    imprimir "Conteudo de envio"
    imprimir "---------------------------------------"
    imprimir    conteudoLote
    imprimir "---------------------------------------"
    //mensagensErros("ENVIA_LOTE",'roberto.tosta');
    
  }
  imprimir 'Saída - Envio de Lote ao Service Layer : '  + Datas.hoje().formatar('HH:mm:ss')
  retornar idLote
  
  
  // consulta estado dos lotes
  consultaSituacaoLotes = { listaIdsLotes,token,servicoServiceLayer,mapaLotesIntegracao ->
    imprimir "consultaSituacaoLotes"
    imprimir 'Entrada - Consulta Situação dos Lotes : '  + Datas.hoje().formatar('HH:mm:ss')
    // efetuar a consulta para verificar se os lotes já foram processados
    // sairá desta condição até que tudo esteja pronto, ou quando alguma tentativa tenha estourado o limite de tentativas 
    imprimir "-------------------------------------"
    imprimir "CONSULTA PROCESSAMENTO DOS LOTES"
    imprimir "-------------------------------------"
    sairLoop = false;
    while(sairLoop != true){
      // funcao que retorna os status dos lotes
      listaIdsLotes = consultaProcessamentoLote(listaIdsLotes,token,servicoServiceLayer,mapaLotesIntegracao); // atualiza o mapa com o retorno da consulta;
      // verificação que fará o controle dos lotes que ainda ficaram pendentes
      se(listaIdsLotes.size() == 0){sairLoop = true}
    }
    imprimir mapaLotesIntegracao
    imprimir 'Saída - Consulta Situação dos Lotes : '  + Datas.hoje().formatar('HH:mm:ss')
    imprimir "-------------------------------------"
    retornar mapaLotesIntegracao
  }
}
