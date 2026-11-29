// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()

// Gera a definição da fonte de dados dinâmica
esquema = [ tipoArrecadacao: Esquema.caracter,
            idArrecadacao: Esquema.caracter,
            entidadeArrecadacao: Esquema.caracter,
            numeroDocumento: Esquema.caracter,
            dataArrecadacao: Esquema.data,
            valorArrecadacao: Esquema.numero,
            especificacao: Esquema.caracter,
            tipoConta: Esquema.caracter,
            contaBanco: Esquema.caracter,
            banco: Esquema.caracter,
            numeroAgencia: Esquema.caracter,
            nomeAgencia: Esquema.caracter,
            valorAnulacao: Esquema.numero,
            saldoArrecadacao: Esquema.numero,
            transacaoFinanceira: Esquema.caracter,
            naturezaReceita: Esquema.caracter,
            descricaoNaturezaReceita: Esquema.caracter,
            valorReceita: Esquema.numero,
            siaficIdentificacao : Esquema.caracter,
            listaRecursos: Esquema.objeto([ numeroRecurso: Esquema.caracter,
                                            descricaoRecurso: Esquema.caracter,
                                            valorRecurso: Esquema.numero ]),
            deducao: Esquema.caracter,
            valorDeducao: Esquema.numero,
            listaDeducoes: Esquema.objeto([ numeroRecurso: Esquema.caracter,
                                            descricaoRecurso: Esquema.caracter,
                                            valorRecurso: Esquema.numero ]),
            listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                               cpf: Esquema.caracter,
                                               funcao: Esquema.caracter,
                                               complemento: Esquema.caracter ]) ];

fonte = Dados.dinamico.v2.novo(esquema)

/* Organiza os parâmetros recebidos */
listaIdsAmbiente = parametros.id.selecionados.valor;
//p_exercicio    = parametros.p_exercicio.valor;
//p_consolidado  = parametros.p_consolidado.selecionado.valor;
p_entidadeId   = parametros.p_entidadeId.valor?:nulo;
p_data_inicial = parametros.p_data_inicial?.valor?:nulo;
p_data_final   = parametros.p_data_final?.valor?:nulo;
//p_natureza     = parametros.p_natureza.valor?:nulo;
//p_recurso      = parametros.p_recurso.valor?:nulo;
p_conta        = parametros.p_conta?.selecionados?.valor?:nulo;
//p_receita      = parametros.p_receita?.selecionados?.valor?:nulo;
p_assinatura = parametros.assinatura?.valor?:null;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 


// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

ehAmbienteSistema = true;

if(((p_data_inicial == nulo || p_data_final == nulo) || p_entidadeId == nulo ) && Integer.valueOf(listaIdsAmbiente[0]) == 0 ){
  suspender("Para emissão deste relatório deve ser informada a entidade e um intervalo de datas!");
}

if(mostraLog){
  imprimir "INICIO PARAMETROS"
  imprimir "| listaIdsAmbiente: $listaIdsAmbiente | p_entidadeId: $p_entidadeId | p_data_inicial: $p_data_inicial | p_data_final: $p_data_final | p_conta: $p_conta |"
  imprimir "FIM PARAMETROS"
}

valorAnulacao = 0.0;
mapaArrecadacao = [:];
listaIDsArrecadacao = [];
listaIDsArrecadacaoExtra = [];

// ARRECADACOES ORCAMENTARIAS
fonteArrecadacoesOrcam = Dados.contabilidade.v1.arrecadacoesOrcamentarias;
camposArrecadacoesOrcam = "id, estadoCadastro.pronto, entidade.id, exercicio.ano"

// ARRECADACOES EXTRA-ORCAMENTARIAS
fonteArrecadacoesExtra = Dados.contabilidade.v1.arrecadacoesExtraorcamentarias;
camposArrecadacoesExtra = "id, entidade.id, exercicio.ano"

// vamos criar o criterio com base nessa condição.
if(Integer.valueOf(listaIdsAmbiente[0]) == 0){
  
  ehAmbienteSistema = false

  exercicio = Datas.formatar(p_data_final,'yyyy')

  p_data_inicial = Datas.formatar(p_data_inicial,'yyyy-MM-dd')
  p_data_final = Datas.formatar(p_data_final,'yyyy-MM-dd')
  
  criterioArrecadacoesOrcam = "entidade.id in ($p_entidadeId) and exercicio.ano = $exercicio and data >= $p_data_inicial and data <= $p_data_final"
  criterioArrecadacoesExtra = "entidade.id in ($p_entidadeId) and exercicio.ano = $exercicio and data >= $p_data_inicial and data <= $p_data_final"

  if(p_conta){
    p_conta = (""+p_conta).substituir("[","").substituir("]","");
    criterioArrecadacoesOrcam += " and contaBancariaEntidade.id in ($p_conta)"
    criterioArrecadacoesExtra += " and contaBancariaEntidade.id in ($p_conta)"
  }

}else{

  listaIdsAmbiente = listaIdsAmbiente.join(",");

  criterioArrecadacoesOrcam = "id in ($listaIdsAmbiente)";
  criterioArrecadacoesExtra = "id in ($listaIdsAmbiente)";

}


if(mostraLog){ 
  imprimir "camposArrecadacoesOrcam: $camposArrecadacoesOrcam"
  imprimir "criterioArrecadacoesOrcam: $criterioArrecadacoesOrcam \n"
  imprimir "camposArrecadacoesExtra: $camposArrecadacoesExtra"
  imprimir "criterioArrecadacoesExtra: $criterioArrecadacoesExtra \n"
}

// MONTA LISTA COM IDS DAS ARRECADACOES ORCAMENTARIAS
dadosArrecadacoesOrcam = fonteArrecadacoesOrcam.busca(campos: camposArrecadacoesOrcam,
                                                      criterio: criterioArrecadacoesOrcam,
                                                      ordenacao: "data, numeroDocumento, id asc" )

percorrer (dadosArrecadacoesOrcam){ itemArrecadacoesOrcam ->

  if(String.valueOf(itemArrecadacoesOrcam.estadoCadastro).expressao(~/true/).encontrouPadrao() == true){

    listaIDsArrecadacao << itemArrecadacoesOrcam.id

    exercicio = itemArrecadacoesOrcam.exercicio.ano
    p_entidadeId = itemArrecadacoesOrcam.entidade.id

  } // FIM DA CONDICAO DO ESTADO DO CADASTRO

}


// MONTA LISTA COM IDS DAS ARRECADACOES EXTRA-ORCAMENTARIAS
dadosArrecadacoesExtra = fonteArrecadacoesExtra.busca(campos: camposArrecadacoesExtra,
                                                      criterio: criterioArrecadacoesExtra,
                                                      ordenacao: "data, numeroDocumento, id asc" )

percorrer(dadosArrecadacoesExtra){ itemArrecadacoesExtra ->

    listaIDsArrecadacaoExtra << itemArrecadacoesExtra.id

    exercicio = itemArrecadacoesExtra.exercicio.ano
    p_entidadeId = itemArrecadacoesExtra.entidade.id

}



  if(mostraLog){
    imprimir "listaIDsArrecadacao.size(): " + listaIDsArrecadacao.size()
    imprimir "listaIDsArrecadacao: " + listaIDsArrecadacao

    imprimir "listaIDsArrecadacaoExtra.size(): " + listaIDsArrecadacaoExtra.size()
    imprimir "listaIDsArrecadacaoExtra: " + listaIDsArrecadacaoExtra
    imprimir "\n\n\n"
  }





  if(listaIDsArrecadacao.size() > 0){

    /* INICIO - CONFIGURACOES UTILITARIAS */
    // pegando os parametros orçamentários do exercicio
    configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);

    // pegando os ids das configurações do exercicio retornada pelo componente anterior
    idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
    idNaturezaReceita = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_RECEITA"};
    idOrganograma = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
    idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};

    // pegando as formatações das mascaras de configurações do sistema
    mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
    mascaraNaturezaReceita = utilitarios.formatacaoMascara(idNaturezaReceita);
    mascaraOrganograma = utilitarios.formatacaoMascara(idOrganograma);
    mascaraRecurso = utilitarios.formatacaoMascara(idRecurso);

  if(mostraLog){
    imprimir "mascaraNaturezaDespesa: $mascaraNaturezaDespesa | mascaraNaturezaReceita: $mascaraNaturezaReceita | mascaraOrganograma: $mascaraOrganograma | mascaraRecurso: $mascaraRecurso |"
  }
  /* FIM - INICIO - CONFIGURACOES UTILITARIAS */

    listaIDsArrecadacao = listaIDsArrecadacao.unique();

    for(ids in listaIDsArrecadacao.collate(300)){

      idsArrecadacao = ids.join(",")

      //idsArrecadacao = ("" + listaIDsArrecadacao).expressao(~/[\[\]]/).substituirPor("")

      // INICIO - BUSCA RECEITAS ARRECADACOES ORCAMENTARIAS
      fonteReceitasArrecadOrcam = Dados.contabilidade.v1.recursos.receitas.arrecadacoes;

      camposReceitasArrecadOrcam = "receitaArrecadacao.receitaOrcamentaria.organograma(numero, organogramaPai(numero)), receitaArrecadacao(id,valor,lancada,totalDeducoes), receitaArrecadacao.receitaOrcamentaria(id,numero), receitaArrecadacao.receitaOrcamentaria.natureza(id, numero, descricao),"
      camposReceitasArrecadOrcam += " receitaArrecadacao.arrecadacao(id,data,numeroDocumento,valor,especificacao,tipoConta,tipoClassificacao,situacao), receitaArrecadacao.arrecadacao.entidade(id,nome),"
      camposReceitasArrecadOrcam += " receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta(id,numero,digito), receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco(id,nome,numeroBanco),"
      camposReceitasArrecadOrcam += " receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia(id,nome,numeroAgencia,digitoAgencia), receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira(id,descricao,tipo),"
      camposReceitasArrecadOrcam += " recurso(id,numero,descricao), valor"

      criterioReceitasArrecadOrcam = "entidade.id in ($p_entidadeId) and exercicio.ano = $exercicio and receitaArrecadacao.arrecadacao.id in ($idsArrecadacao)"

      if(mostraLog){ imprimir "criterioReceitasArrecadOrcam: $criterioReceitasArrecadOrcam" }

      dadosReceitasArrecadOrcam = fonteReceitasArrecadOrcam.busca(campos: camposReceitasArrecadOrcam,
                                                                  criterio: criterioReceitasArrecadOrcam,
                                                                  ordenacao: "receitaArrecadacao.arrecadacao.data, receitaArrecadacao.arrecadacao.id")

      percorrer(dadosReceitasArrecadOrcam) { itemReceitasArrecadOrcam ->

        deducao = ""
        valorDeducao = 0.0
        listaRecursos = []
        listaDeducoes = []

        tipoArrecadacao = "ORCAMENTARIA"
        idArrecadacao = itemReceitasArrecadOrcam.receitaArrecadacao.arrecadacao.id
        entidadeArrecadacao = itemReceitasArrecadOrcam.receitaArrecadacao.arrecadacao.entidade.nome
        idReceitaArrecadacao = itemReceitasArrecadOrcam.receitaArrecadacao.receitaOrcamentaria.id

        numeroDocumento = itemReceitasArrecadOrcam.receitaArrecadacao.arrecadacao.numeroDocumento
        dataArrecadacao = itemReceitasArrecadOrcam.receitaArrecadacao.arrecadacao.data
        valorArrecadacao = itemReceitasArrecadOrcam.receitaArrecadacao.arrecadacao.valor

        numeroOrgao = itemReceitasArrecadOrcam.receitaArrecadacao.receitaOrcamentaria.organograma.organogramaPai.numero
        numeroUnidade = itemReceitasArrecadOrcam.receitaArrecadacao.receitaOrcamentaria.organograma.numero
        
        if(itemReceitasArrecadOrcam.receitaArrecadacao.arrecadacao.especificacao){
          especificacao = "" + itemReceitasArrecadOrcam.receitaArrecadacao.arrecadacao.especificacao
          especificacao = especificacao.removeEspacosEsquerda.removeEspacosDireita.expressao(~/\s/).substituirPor(" ")
        }else{
          especificacao = "Sem especificação informada"
        }

        tipoConta = itemReceitasArrecadOrcam.receitaArrecadacao.arrecadacao.tipoConta
          if(tipoConta == "CORRENTE"){ tipoConta = "Corrente" }
            else if(tipoConta == "POUPANCA"){ tipoConta = "Poupança" }
              else{ tipoConta = "Salário" }

        contaBanco = itemReceitasArrecadOrcam.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.numero
          if(itemReceitasArrecadOrcam.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.digito){
              contaBanco += "-" + itemReceitasArrecadOrcam.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.digito
          }

        banco = itemReceitasArrecadOrcam.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.numeroBanco + " - " + itemReceitasArrecadOrcam.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.nome
        numeroAgencia = itemReceitasArrecadOrcam.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.numeroAgencia
          if(itemReceitasArrecadOrcam.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.digitoAgencia){
            numeroAgencia += "-" + itemReceitasArrecadOrcam.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.digitoAgencia
          }
        nomeAgencia = itemReceitasArrecadOrcam.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.nome?:""

        valorAnulacao = 0.0

        transacaoFinanceira = itemReceitasArrecadOrcam.receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira?.tipo?:""
          switch(transacaoFinanceira){
            case "CREDITO_BANCARIO": transacaoFinanceira = "Crédito bancário"
              break
            case "DEBITO_AUTOMATICO": transacaoFinanceira = "Débito Automático"
              break
            case "ORDEM_BANCARIA": transacaoFinanceira = "Ordem Bancária"
              break
            case "CHEQUE": transacaoFinanceira = "Cheque"
              break
            case "DINHEIRO": transacaoFinanceira = "Dinheiro"
              break
            case "TRANSFERENCIA": transacaoFinanceira = "Transferência"
              break
            case "BEM_PATRIMONIAL": transacaoFinanceira = "Bem patrimonial"
              break
            case "OBRIGACAO": transacaoFinanceira = "Obrigação"
              break
            default: transacaoFinanceira = "Inexistente"
              break
          }

          transacaoFinanceira = itemReceitasArrecadOrcam.receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira.descricao + " ($transacaoFinanceira)"

        naturezaReceita = utilitarios.formatarCampo(mascaraNaturezaReceita, itemReceitasArrecadOrcam.receitaArrecadacao.receitaOrcamentaria.natureza.numero)
        descricaoNaturezaReceita = itemReceitasArrecadOrcam.receitaArrecadacao.receitaOrcamentaria.natureza.descricao
        valorReceita = itemReceitasArrecadOrcam.receitaArrecadacao.valor

        numeroRecurso = utilitarios.formatarCampo(mascaraRecurso, itemReceitasArrecadOrcam.recurso.numero)
        descricaoRecurso = itemReceitasArrecadOrcam.recurso.descricao
        valorRecurso = itemReceitasArrecadOrcam.valor


        chaveMapa = [ idArrecadacao: idArrecadacao,
                      tipoArrecadacao: tipoArrecadacao,
                      entidadeArrecadacao: entidadeArrecadacao,
                      idReceitaArrecadacao: idReceitaArrecadacao ]


          if(mapaArrecadacao[chaveMapa]){

            if(mapaArrecadacao[chaveMapa].listaRecursos){

              listaRecursos = mapaArrecadacao[chaveMapa].listaRecursos

              listaRecursos << [ numeroRecurso: numeroRecurso,
                                 descricaoRecurso: descricaoRecurso,
                                 valorRecurso: valorRecurso ]

              mapaArrecadacao[chaveMapa] = [ numeroDocumento: numeroDocumento,
                                             dataArrecadacao: dataArrecadacao,
                                             dataRegistro: dataArrecadacao,
                                             numeroOrgao: numeroOrgao,
                                             numeroUnidade: numeroUnidade,
                                             valorArrecadacao: valorArrecadacao,
                                             especificacao: especificacao,
                                             tipoConta: tipoConta,
                                             contaBanco: contaBanco,
                                             banco: banco,
                                             numeroAgencia: numeroAgencia,
                                             nomeAgencia: nomeAgencia,
                                             valorAnulacao: valorAnulacao,
                                             transacaoFinanceira: transacaoFinanceira,
                                             naturezaReceita: naturezaReceita,
                                             descricaoNaturezaReceita: descricaoNaturezaReceita,
                                             valorReceita: valorReceita,
                                             listaRecursos: listaRecursos,
                                             deducao: deducao,
                                             valorDeducao: valorDeducao,
                                             listaDeducoes: listaDeducoes ]
            }

          }else{

            listaRecursos << [ numeroRecurso: numeroRecurso,
                               descricaoRecurso: descricaoRecurso,
                               valorRecurso: valorRecurso ]

            mapaArrecadacao[chaveMapa] = [ numeroDocumento: numeroDocumento,
                                           dataArrecadacao: dataArrecadacao,
                                           dataRegistro: dataArrecadacao,
                                           numeroOrgao: numeroOrgao,
                                           numeroUnidade: numeroUnidade,
                                           valorArrecadacao: valorArrecadacao,
                                           especificacao: especificacao,
                                           tipoConta: tipoConta,
                                           contaBanco: contaBanco,
                                           banco: banco,
                                           numeroAgencia: numeroAgencia,
                                           nomeAgencia: nomeAgencia,
                                           valorAnulacao: valorAnulacao,
                                           transacaoFinanceira: transacaoFinanceira,
                                           naturezaReceita: naturezaReceita,
                                           descricaoNaturezaReceita: descricaoNaturezaReceita,
                                           valorReceita: valorReceita,
                                           listaRecursos: listaRecursos,
                                           deducao: deducao,
                                           valorDeducao: valorDeducao,
                                           listaDeducoes: listaDeducoes ]
          }


      }


      fonteDeducaoArrecadOrcam = Dados.contabilidade.v1.recurso.deducao.arrecadacaoOrcamentaria;
      camposDeducaoArrecadOrcam = "exercicio.ano, entidade(id,nome), deducaoArrecadacao.receitaArrecadacao.arrecadacao(id,data,valor), deducaoArrecadacao.receitaArrecadacao.arrecadacao.entidade(id,nome),"
      camposDeducaoArrecadOrcam += " deducaoArrecadacao.receitaArrecadacao.receitaOrcamentaria.id, deducaoArrecadacao.deducaoReceitaExercicio.deducaoReceita(id,descricao,tipo), deducaoArrecadacao(id, valor),"
      camposDeducaoArrecadOrcam += " recurso(id,numero,descricao), id, valor"

      criterioDeducaoArrecadOrcam = "exercicio.ano = $exercicio and entidade.id in ($p_entidadeId) and deducaoArrecadacao.receitaArrecadacao.arrecadacao.id in ($idsArrecadacao)"

      if(mostraLog){
        imprimir "camposDeducaoArrecadOrcam: $camposDeducaoArrecadOrcam"
        imprimir "criterioDeducaoArrecadOrcam: $criterioDeducaoArrecadOrcam"
      }

      dadosDeducaoArrecadOrcam = fonteDeducaoArrecadOrcam.busca(campos: camposDeducaoArrecadOrcam,
                                                                criterio: criterioDeducaoArrecadOrcam )

      percorrer(dadosDeducaoArrecadOrcam){ itemDeducaoArrecadOrcam ->

        listaDeducoes = []

        tipoArrecadacao = "ORCAMENTARIA"
        idArrecadacao = itemDeducaoArrecadOrcam.deducaoArrecadacao.receitaArrecadacao.arrecadacao.id
        entidadeArrecadacao = itemDeducaoArrecadOrcam.deducaoArrecadacao.receitaArrecadacao.arrecadacao.entidade.nome
        idReceitaArrecadacao = itemDeducaoArrecadOrcam.deducaoArrecadacao.receitaArrecadacao.receitaOrcamentaria.id

        deducao = itemDeducaoArrecadOrcam.deducaoArrecadacao.deducaoReceitaExercicio.deducaoReceita.tipo
          switch(deducao){
            case "DESCONTOS_CONCEDIDOS": deducao = "Descontos Concedidos"
              break
            case "FUNDEB": deducao = "FUNDEB"
              break
            case "RESTITUICOES": deducao = "Restituições"
              break
            case "RENUNCIA": deducao = "Renúncia"
              break
            case "RETIFICACOES": deducao = "Retificações"
              break
            case "COMPENSACOES": deducao = "Compensações"
              break
            default: deducao = "Outras Deduções"
              break
          }

          deducao = itemDeducaoArrecadOrcam.deducaoArrecadacao.deducaoReceitaExercicio.deducaoReceita.descricao + " ($deducao)"

        valorDeducao = itemDeducaoArrecadOrcam.deducaoArrecadacao.valor

        numeroRecurso = utilitarios.formatarCampo(mascaraRecurso, itemDeducaoArrecadOrcam.recurso.numero)
        descricaoRecurso = itemDeducaoArrecadOrcam.recurso.descricao
        valorRecurso = itemDeducaoArrecadOrcam.valor


        chaveMapa = [ idArrecadacao: idArrecadacao,
                      tipoArrecadacao: tipoArrecadacao,
                      entidadeArrecadacao: entidadeArrecadacao,
                      idReceitaArrecadacao: idReceitaArrecadacao ]


        if(mapaArrecadacao[chaveMapa].listaDeducoes){

              mapaArrecadacao[chaveMapa] << [ deducao: deducao ]
              mapaArrecadacao[chaveMapa] << [ valorDeducao: valorDeducao ]

              listaDeducoes = mapaArrecadacao[chaveMapa].listaDeducoes

              listaDeducoes << [ numeroRecurso: numeroRecurso,
                                 descricaoRecurso: descricaoRecurso,
                                 valorRecurso: valorRecurso ]

              mapaArrecadacao[chaveMapa] << [ listaDeducoes: listaDeducoes ]

          }else{

            mapaArrecadacao[chaveMapa] << [ deducao: deducao ]
            mapaArrecadacao[chaveMapa] << [ valorDeducao: valorDeducao ]

            listaDeducoes << [ numeroRecurso: numeroRecurso,
                               descricaoRecurso: descricaoRecurso,
                               valorRecurso: valorRecurso ]

            mapaArrecadacao[chaveMapa] << [ listaDeducoes: listaDeducoes ]

          }


      } // FIM - DEDUCAO ARRECADACAO ORCAMENTARIA


    } // FIM DO FOR PARA O collate(300)


  } // FIM LISTA IDs ARRECADACAO


// TODO: IMPLEMENTAR A RECEITA EXTRA
  if(listaIDsArrecadacaoExtra.size() > 0){

    /* INICIO - CONFIGURACOES UTILITARIAS */
    // pegando os parametros orçamentários do exercicio
    configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);

    // pegando os ids das configurações do exercicio retornada pelo componente anterior
    idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
    idNaturezaReceita = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_RECEITA"};
    idOrganograma = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
    idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};

    // pegando as formatações das mascaras de configurações do sistema
    mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
    mascaraNaturezaReceita = utilitarios.formatacaoMascara(idNaturezaReceita);
    mascaraOrganograma = utilitarios.formatacaoMascara(idOrganograma);
    mascaraRecurso = utilitarios.formatacaoMascara(idRecurso);

    if(mostraLog){
      imprimir "mascaraNaturezaDespesa: $mascaraNaturezaDespesa | mascaraNaturezaReceita: $mascaraNaturezaReceita | mascaraOrganograma: $mascaraOrganograma | mascaraRecurso: $mascaraRecurso |"
    }
  /* FIM - INICIO - CONFIGURACOES UTILITARIAS */

    listaIDsArrecadacaoExtra = listaIDsArrecadacaoExtra.unique();

    for(ids in listaIDsArrecadacaoExtra.collate(300)){

      idsArrecadacaoExtra = ids.join(",")

      //idsArrecadacao = ("" + listaIDsArrecadacaoExtra).expressao(~/[\[\]]/).substituirPor("")

      // INICIO - BUSCA RECEITAS ARRECADACOES EXTRA-ORCAMENTARIAS
      fonteReceitasArrecadExtra = Dados.contabilidade.v1.recursos.receitas.arrecadacoesExtrasOrcamentarias;

      camposReceitasArrecadExtra = "receitaArrecadacao.arrecadacao(id,data,numeroDocumento,valor,especificacao,tipoConta), receitaArrecadacao.arrecadacao.receitaExtra(id,tipo,descricao),"
      camposReceitasArrecadExtra += " receitaArrecadacao.arrecadacao.retencao(id,descricao,tipo), receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta(id,numero,digito),"
      camposReceitasArrecadExtra += " receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco(id,nome,numeroBanco), receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia(id,nome,numeroAgencia,digitoAgencia),"
      camposReceitasArrecadExtra += " receitaArrecadacao.organograma(numero, organogramaPai(numero)), receitaArrecadacao.arrecadacao.entidade(id,nome), receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira(id,descricao,tipo),"
      camposReceitasArrecadExtra += " receitaArrecadacao.receitaExtraExercicio.receitaExtra(id,tipo,descricao), recursoVinculo.recurso(id,numero,descricao), recursoVinculo.valor, receitaArrecadacao.valor"


      criterioReceitasArrecadExtra = "receitaArrecadacao.entidade.id in ($p_entidadeId) and receitaArrecadacao.exercicio.ano = $exercicio and receitaArrecadacao.arrecadacao.id in ($idsArrecadacaoExtra)"

      if(mostraLog){ imprimir "criterioReceitasArrecadExtra: $criterioReceitasArrecadExtra" }

      dadosReceitasArrecadOrcam = fonteReceitasArrecadExtra.busca(campos: camposReceitasArrecadExtra,
                                                                  criterio: criterioReceitasArrecadExtra,
                                                                  ordenacao: "receitaArrecadacao.arrecadacao.data, receitaArrecadacao.arrecadacao.id")

      percorrer(dadosReceitasArrecadOrcam){ itemReceitasArrecadExtra ->

        deducao = ""
        valorDeducao = 0.0
        listaRecursos = []
        listaDeducoes = []

        tipoArrecadacao = "EXTRAORCAMENTARIA"


        idArrecadacao = itemReceitasArrecadExtra.receitaArrecadacao.arrecadacao.id
        entidadeArrecadacao = itemReceitasArrecadExtra.receitaArrecadacao.arrecadacao.entidade.nome
        idReceitaArrecadacao = itemReceitasArrecadExtra.receitaArrecadacao.receitaExtraExercicio.receitaExtra.id

        numeroDocumento = itemReceitasArrecadExtra.receitaArrecadacao.arrecadacao.numeroDocumento
        dataArrecadacao = itemReceitasArrecadExtra.receitaArrecadacao.arrecadacao.data
        valorArrecadacao = itemReceitasArrecadExtra.receitaArrecadacao.arrecadacao.valor

        numeroOrgao = itemReceitasArrecadExtra.receitaArrecadacao.organograma.organogramaPai.numero
        numeroUnidade = itemReceitasArrecadExtra.receitaArrecadacao.organograma.numero
        
        if(itemReceitasArrecadExtra.receitaArrecadacao.arrecadacao.especificacao){
          especificacao = "" + itemReceitasArrecadExtra.receitaArrecadacao.arrecadacao.especificacao
          especificacao = especificacao.removeEspacosEsquerda.removeEspacosDireita.expressao(~/\s/).substituirPor(" ")
        }else{
          especificacao = "Sem especificação informada"
        }

        tipoConta = itemReceitasArrecadExtra.receitaArrecadacao.arrecadacao.tipoConta
          if(tipoConta == "CORRENTE"){ tipoConta = "Corrente" }
            else if(tipoConta == "POUPANCA"){ tipoConta = "Poupança" }
              else{ tipoConta = "Salário" }

        contaBanco = itemReceitasArrecadExtra.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.numero
          if(itemReceitasArrecadExtra.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.digito){
              contaBanco += "-" + itemReceitasArrecadExtra.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.digito
          }

        banco = itemReceitasArrecadExtra.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.numeroBanco + " - " + itemReceitasArrecadExtra.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.nome
        numeroAgencia = itemReceitasArrecadExtra.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.numeroAgencia
          if(itemReceitasArrecadExtra.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.digitoAgencia){
            numeroAgencia += "-" + itemReceitasArrecadExtra.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.digitoAgencia
          }
        nomeAgencia = itemReceitasArrecadExtra.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.nome?:""

        valorAnulacao = 0.0

        transacaoFinanceira = itemReceitasArrecadExtra.receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira?.tipo?:""
          switch(transacaoFinanceira){
            case "CREDITO_BANCARIO": transacaoFinanceira = "Crédito bancário"
              break
            case "DEBITO_AUTOMATICO": transacaoFinanceira = "Débito Automático"
              break
            case "ORDEM_BANCARIA": transacaoFinanceira = "Ordem Bancária"
              break
            case "CHEQUE": transacaoFinanceira = "Cheque"
              break
            case "DINHEIRO": transacaoFinanceira = "Dinheiro"
              break
            case "TRANSFERENCIA": transacaoFinanceira = "Transferência"
              break
            case "BEM_PATRIMONIAL": transacaoFinanceira = "Bem patrimonial"
              break
            case "OBRIGACAO": transacaoFinanceira = "Obrigação"
              break
            default: transacaoFinanceira = "Inexistente"
              break
          }

          transacaoFinanceira = itemReceitasArrecadExtra.receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira.descricao + " ($transacaoFinanceira)"

        naturezaReceita = itemReceitasArrecadExtra.receitaArrecadacao.receitaExtraExercicio.receitaExtra.tipo
          switch(naturezaReceita){
            case "ARO": naturezaReceita = "ARO"
              break
            case "DEPOSITO": naturezaReceita = "Depósito"
              break
            case "CONSIGNACAO": naturezaReceita = "Consignação"
              break
            case "TRANSFERENCIA_FINANCEIRA": naturezaReceita = "Transferência Financeira"
              break
            case "TRANSFERENCIA_DUODECIMO": naturezaReceita = "Transferência de Duodécimo"
              break
            case "PAGAMENTO_ANTECIPADO": naturezaReceita = "Pagamento antecipado"
              break
            default: naturezaReceita = "Outros"
              break
          }

          naturezaReceita = itemReceitasArrecadExtra.receitaArrecadacao.receitaExtraExercicio.receitaExtra.descricao + " ($naturezaReceita)"



        descricaoNaturezaReceita = itemReceitasArrecadExtra.receitaArrecadacao.arrecadacao.receitaExtra.descricao
        valorReceita = itemReceitasArrecadExtra.receitaArrecadacao.valor

        numeroRecurso = utilitarios.formatarCampo(mascaraRecurso, itemReceitasArrecadExtra.recursoVinculo.recurso.numero)
        descricaoRecurso = itemReceitasArrecadExtra.recursoVinculo.recurso.descricao
        valorRecurso = itemReceitasArrecadExtra.recursoVinculo.valor


        chaveMapa = [ idArrecadacao: idArrecadacao,
                      tipoArrecadacao: tipoArrecadacao,
                      entidadeArrecadacao: entidadeArrecadacao,
                      idReceitaArrecadacao: idReceitaArrecadacao ]


          if(mapaArrecadacao[chaveMapa]){

            if(mapaArrecadacao[chaveMapa].listaRecursos){

              listaRecursos = mapaArrecadacao[chaveMapa].listaRecursos

              listaRecursos << [ numeroRecurso: numeroRecurso,
                                 descricaoRecurso: descricaoRecurso,
                                 valorRecurso: valorRecurso ]

              mapaArrecadacao[chaveMapa] = [ numeroDocumento: numeroDocumento,
                                             dataArrecadacao: dataArrecadacao,
                                             dataRegistro: dataArrecadacao,
                                             numeroOrgao: numeroOrgao,
                                             numeroUnidade: numeroUnidade,
                                             valorArrecadacao: valorArrecadacao,
                                             especificacao: especificacao,
                                             tipoConta: tipoConta,
                                             contaBanco: contaBanco,
                                             banco: banco,
                                             numeroAgencia: numeroAgencia,
                                             nomeAgencia: nomeAgencia,
                                             valorAnulacao: valorAnulacao,
                                             transacaoFinanceira: transacaoFinanceira,
                                             naturezaReceita: naturezaReceita,
                                             descricaoNaturezaReceita: descricaoNaturezaReceita,
                                             valorReceita: valorReceita,
                                             listaRecursos: listaRecursos,
                                             deducao: deducao,
                                             valorDeducao: valorDeducao,
                                             listaDeducoes: listaDeducoes ]
            }

          }else{

            listaRecursos << [ numeroRecurso: numeroRecurso,
                               descricaoRecurso: descricaoRecurso,
                               valorRecurso: valorRecurso ]

            mapaArrecadacao[chaveMapa] = [ numeroDocumento: numeroDocumento,
                                           dataArrecadacao: dataArrecadacao,
                                           dataRegistro: dataArrecadacao,
                                           numeroOrgao: numeroOrgao,
                                           numeroUnidade: numeroUnidade,
                                           valorArrecadacao: valorArrecadacao,
                                           especificacao: especificacao,
                                           tipoConta: tipoConta,
                                           contaBanco: contaBanco,
                                           banco: banco,
                                           numeroAgencia: numeroAgencia,
                                           nomeAgencia: nomeAgencia,
                                           valorAnulacao: valorAnulacao,
                                           transacaoFinanceira: transacaoFinanceira,
                                           naturezaReceita: naturezaReceita,
                                           descricaoNaturezaReceita: descricaoNaturezaReceita,
                                           valorReceita: valorReceita,
                                           listaRecursos: listaRecursos,
                                           deducao: deducao,
                                           valorDeducao: valorDeducao,
                                           listaDeducoes: listaDeducoes ]
          }


      }




    } // FIM DO FOR PARA O collate(300)


  } // // FIM LISTA IDs ARRECADACAO-EXTRA


	/*
    * ASSINATURA
    */

    criterioRegex = ['EXTRAOR', 'ARRECAD']
    listaAssinaturas = [] 
    listaAssinaturas = utilitarios.getAssinatura(p_assinatura,
                                                 ehAmbienteSistema,
                                                 ordemAcertividadeAssinatura,
                                                 criterioRegex)    

if(mostraLog){ imprimir " INICIO - INSERINDO LINHA NA FONTE DINAMICA \n \n" }

    /*
    * ANULAÇÕES
    * O total anulado é da ARRECADAÇÃO (cabeçalho: Valor Anulado (B) e Saldo (A - B)).
    * No detalhamento, cada RECEITA deve descontar apenas o que foi anulado nela,
    * e não o total da anulação.
    *
    * Fonte receitas.anulacoes.ArrecadacoesOrcamentarias: uma linha por receita anulada
    * (campos: entidade, exercicio, anulacaoArrecadacao, receitaArrecadacao, receitaOrcamentaria, id, valor).
    */
    fonteAnulaReceitaOrcam      = Dados.contabilidade.v1.receitas.anulacoes.ArrecadacoesOrcamentarias
    campoAnulaRecIdArrecadacao  = "receitaArrecadacao.arrecadacao.id"
    campoAnulaRecIdReceita      = "receitaOrcamentaria.id"
    campoAnulaRecValor          = "valor"

    mapaAnulacaoTotal   = [:]   // idArrecadacao -> total anulado da arrecadação
    mapaAnulacaoReceita = [:]   // "idArrecadacao|idReceita" -> valor anulado da receita
    arrecadacoesSemDetalhe = [] // arrecadações orçamentárias em que não foi possível detalhar a anulação por receita

    // lê um caminho "a.b.c" de um item retornado pela fonte
    lerCaminho = { item, caminho ->
      def atual = item
      caminho.tokenize(".").each{ parte -> atual = (atual == null) ? null : atual."$parte" }
      return atual
    }

    // quantidade de receitas de cada arrecadação (para o fallback de receita única)
    qtdReceitasPorArrecadacao = [:]
    mapaArrecadacao.each{ chave, valor ->
      qtdReceitasPorArrecadacao[chave.idArrecadacao] = (qtdReceitasPorArrecadacao[chave.idArrecadacao] ?: 0) + 1
    }

    mapaArrecadacao.each{ chave, valor ->

      idArrecadacaoAtual = chave.idArrecadacao

      // INICIO - TOTAL ANULADO DA ARRECADAÇÃO (busca uma única vez por arrecadação e SOMA todas as anulações)
      if(!mapaAnulacaoTotal.containsKey(idArrecadacaoAtual)){

        if(chave.tipoArrecadacao == "ORCAMENTARIA"){
          fonteAnulaArr = Dados.contabilidade.v1.anulacoes.arrecadacoesOrcamentarias;
        }else{
          fonteAnulaArr = Dados.contabilidade.v1.anulacoes.arrecadacoesExtraorcamentarias;
        }

        camposAnulaArr = "anulacao.entidade(id,nome), anulacao.exercicio.ano, anulacao(id, data, valor, motivo),"
        camposAnulaArr += " arrecadacao.entidade(id,nome), arrecadacao.exercicio.ano, arrecadacao(id,data,situacao)"

        criterioAnulaArr = "anulacao.entidade.id in($p_entidadeId) and anulacao.exercicio.ano = $exercicio and arrecadacao.id in ($idArrecadacaoAtual)"

        if(mostraLog){
          imprimir "camposAnulaArr: $camposAnulaArr"
          imprimir "criterioAnulaArr: $criterioAnulaArr"
        }

        totalAnulado = 0.0

        dadosAnulaArr = fonteAnulaArr.busca(campos: camposAnulaArr,
                                            criterio: criterioAnulaArr )

        percorrer(dadosAnulaArr){ itemAnulaArrecadacao ->
          totalAnulado += (itemAnulaArrecadacao.anulacao.valor ?: 0.0)
        }

        mapaAnulacaoTotal[idArrecadacaoAtual] = totalAnulado

        // INICIO - ANULADO POR RECEITA (somente orçamentária)
        if(chave.tipoArrecadacao == "ORCAMENTARIA" && totalAnulado > 0){
          try{
            camposAnulaRec   = "$campoAnulaRecIdArrecadacao, $campoAnulaRecIdReceita, $campoAnulaRecValor"
            criterioAnulaRec = "entidade.id in ($p_entidadeId) and exercicio.ano = $exercicio and $campoAnulaRecIdArrecadacao in ($idArrecadacaoAtual)"

            if(mostraLog){
              imprimir "camposAnulaRec: $camposAnulaRec"
              imprimir "criterioAnulaRec: $criterioAnulaRec"
            }

            dadosAnulaRec = fonteAnulaReceitaOrcam.busca(campos: camposAnulaRec,
                                                         criterio: criterioAnulaRec )

            percorrer(dadosAnulaRec){ itemAnulaRec ->
              chaveRec = "" + idArrecadacaoAtual + "|" + lerCaminho(itemAnulaRec, campoAnulaRecIdReceita)
              mapaAnulacaoReceita[chaveRec] = (mapaAnulacaoReceita[chaveRec] ?: 0.0) + (lerCaminho(itemAnulaRec, campoAnulaRecValor) ?: 0.0)
            }
          }catch(e){
            arrecadacoesSemDetalhe << idArrecadacaoAtual
            if(mostraLog){ imprimir "Não foi possível detalhar a anulação por receita da arrecadação $idArrecadacaoAtual: $e" }
          }
        } // FIM - ANULADO POR RECEITA

      } // FIM - TOTAL ANULADO DA ARRECADAÇÃO

      valorAnulacaoTotal = mapaAnulacaoTotal[idArrecadacaoAtual] ?: 0.0

      if(chave.tipoArrecadacao == "ORCAMENTARIA"){
        if(arrecadacoesSemDetalhe.contains(idArrecadacaoAtual)){
          // sem o detalhamento por receita: só é seguro abater se a arrecadação tiver uma única receita
          valorAnulacaoReceita = (qtdReceitasPorArrecadacao[idArrecadacaoAtual] == 1) ? valorAnulacaoTotal : 0.0
        }else{
          valorAnulacaoReceita = mapaAnulacaoReceita["" + idArrecadacaoAtual + "|" + chave.idReceitaArrecadacao] ?: 0.0
        }
      }else{
        // extraorçamentária: uma receita extra por arrecadação
        valorAnulacaoReceita = valorAnulacaoTotal
      }

      // INICIO - DESCONTA A ANULAÇÃO TAMBÉM DA(S) LINHA(S) DE RECURSO DA RECEITA
      listaRecursosAjustada = valor.listaRecursos.collect{ rec -> [:] + rec }

      if(valorAnulacaoReceita > 0 && listaRecursosAjustada.size() > 0){
        if(listaRecursosAjustada.size() == 1){
          listaRecursosAjustada[0].valorRecurso = (listaRecursosAjustada[0].valorRecurso ?: 0.0) - valorAnulacaoReceita
        }else{
          // mais de um recurso na receita: rateia proporcionalmente e joga a diferença de arredondamento no último
          totalRecursos = listaRecursosAjustada.collect{ it.valorRecurso ?: 0.0 }.sum() ?: 0.0
          if(totalRecursos > 0){
            restante = valorAnulacaoReceita
            listaRecursosAjustada.eachWithIndex{ rec, i ->
              if(i == listaRecursosAjustada.size() - 1){
                parcela = restante
              }else{
                parcela = Math.round(((rec.valorRecurso ?: 0.0) * valorAnulacaoReceita / totalRecursos) * 100) / 100
                restante -= parcela
              }
              rec.valorRecurso = (rec.valorRecurso ?: 0.0) - parcela
            }
          }
        }
      }
      // FIM - DESCONTA A ANULAÇÃO DA(S) LINHA(S) DE RECURSO

      if(mostraLog){ imprimir "chave: $chave | valorAnulacaoTotal: $valorAnulacaoTotal | valorAnulacaoReceita: $valorAnulacaoReceita | valor: $valor" }
      
        if(ehAmbienteSistema){
          utilitarios.defineAssinatura(valor, ordemAcertividadeAssinatura)
        }else{
          valor.listaAssinaturas = listaAssinaturas
        }

        fonte.inserirLinha([ tipoArrecadacao: chave.tipoArrecadacao,
                             idArrecadacao: chave.idArrecadacao,
                             entidadeArrecadacao: chave.entidadeArrecadacao,
                             numeroDocumento: valor.numeroDocumento,
                             dataArrecadacao: valor.dataArrecadacao,
                             valorArrecadacao: valor.valorArrecadacao,
                             especificacao: valor.especificacao,
                             tipoConta: valor.tipoConta,
                             contaBanco: valor.contaBanco,
                             banco: valor.banco,
                             numeroAgencia: valor.numeroAgencia,
                             nomeAgencia: valor.nomeAgencia,
                             valorAnulacao: valorAnulacaoTotal,
                             saldoArrecadacao: (valor.valorArrecadacao - valorAnulacaoTotal),
                             transacaoFinanceira: valor.transacaoFinanceira,
                             naturezaReceita: valor.naturezaReceita,
                             descricaoNaturezaReceita: valor.descricaoNaturezaReceita,
                             valorReceita: listaRecursosAjustada.collect{it.valorRecurso}.sum() - valor.valorDeducao,
                             listaRecursos: listaRecursosAjustada,
                             deducao: valor.deducao,
                             valorDeducao: valor.valorDeducao,
                             listaDeducoes: valor.listaDeducoes,
                             listaAssinaturas: valor.listaAssinaturas,
                             siaficIdentificacao: siaficIdentificacao]);

}

retornar fonte;