/*************************************************************************************************/
/*                 Script para enviar os dados para o Transparência Cloud                        */ 
/*                   Componentes necessários para execução do script                             */
/*************************************************************************************************/
/*************************************************************************************************/
/* Para executar este script, é necessário criar pelo menos um agendamento e informar            */
/* todos os parâmetros.                                                                          */
/*************************************************************************************************/
/*                                    Parâmetros necessários                                     */
/*************************************************************************************************/
/* Nome: token                         Tipo: Caracter                           Obrigatório: Sim */
/* Nome: exercicioInicial              Tipo: Inteiro                            Obrigatório: Sim */
/* Nome: exercicioFinal                Tipo: Inteiro                            Obrigatório: Sim */
/* Nome: email                         Tipo: Caracter                           Obrigatório: Sim */
/* Nome: cargaInicial                  Tipo: Lista Simples                      Obrigatório: Sim */
/*                                                                                               */
/*                                                                                               */
/*                                   IMPORTANTE                                                  */
/* Para que esse script tenha efetividade, o sistema Tributos deve estar configurado:            */
/* Central de Configurações > Transparência Cloud > E habilitar o parâmetro 'Possibilitar o envio*/
/* de informações ao transparência cloud'.                                                        */
/*                                                                                               */
/* Após a habilitação do parâmetro, os dados estarão disponíveis no dia seguinte para serem      */
/* enviados ao transparência cloud. Ou seja, a execução desse script só poderá ocorrer no dia    */
/* seguinte após a habilitação do parâmetro.                                                     */
/*************************************************************************************************/
/*                                    Fontes de Dados                                            */
/*************************************************************************************************/
fonteTransparenciaTributosArrecadacoes = Dados.tributos.v2.TransparenciaTributosArrecadacoes;
fonteIncentivoFiscalTransparencia = Dados.tributos.v2.IncentivoFiscalTransparencia;
fonteBeneficiosFiscais = Dados.tributos.v2.beneficiosFiscais;
fonteEntidades = Dados.suite.licenciamento.v1.entidades;
fonteAtividades = Dados.tributos.v2.economico.atividades;
fonteServicos = Dados.tributos.v2.economico.servicos;
fonteEconomicos = Dados.tributos.v2.economicos;
/*************************************************************************************************/
/*                                Variáveis e parâmetros globais                                 */
/*************************************************************************************************/
AmbientesTransparenciaCloud = [
  TEST: 'https://internal-iteracao.transparencia.test.betha.cloud/transparencia/api/iteracao',
  PROD: 'https://internal-iteracao.transparencia.betha.cloud/transparencia/api/iteracao'
];
urlBaseSelecionada = AmbientesTransparenciaCloud.PROD;

dataBase = Datas.hoje();
exercicioInicial = parametros.exercicioInicial?.valor ?: Datas.ano(dataBase);
exercicioFinal = parametros.exercicioFinal?.valor ?: Datas.ano(dataBase);
isCargaInicial = parametros.cargaInicial.selecionado.toString().equals("SIM") ? true : false;

tokenSelecionado = parametros.token?.valor;
if (tokenSelecionado.vazio()) {
  suspender "É necessário adicionar um token válido como parâmetro!";
}

emailUsuario = parametros.email?.valor;
if (emailUsuario.vazio()) {
  suspender "É necessário adicionar um email válido como parâmetro!";
}
/*************************************************************************************************/
/*                                        Funções globais                                        */
/*************************************************************************************************/
enviarTransparencia = { servico, conteudo ->
    urlBase = urlBaseSelecionada;
    urlServico = urlBase + "/" + servico;

    respostaEnvio = nulo;
    tentativas = 0;
    percorrer(enquanto: { tentativas < 5 }) {
        tentar {
            respostaEnvio = Http.servico(urlServico)
                    .cabecalho("Authorization", 'bearer ' + tokenSelecionado)
                    .cabecalho("Content-Type", "application/json")
                    .aceitarTipoMidia('application/json')
                    .tempoLimite(60000)
                    .POST(conteudo);
            tentativas = 100;
        } tratar {
            imprimir "Exceção na tentativa " + tentativas + ": " + excecao;
            tentativas++;
            esperar tentativas * 15000;
        }
    }
    se(!respostaEnvio) {
        suspender "Não foi possível enviar dados para o sistema Transparência. Url: " + urlServico;
    }
  
    retornar respostaEnvio;
}
/*************************************************************************************************/
/*                                     Funções específicas                                       */
/*************************************************************************************************/
buscaRamoAtividade = { idEconomico ->
  atividade = 'Não possui atividade informada';
  
  servicoPrincipal = fonteServicos.busca(parametros:[idEconomico: idEconomico], criterio: "principal = 'SIM'", primeiro: true);
  se (servicoPrincipal.id != nulo) {
    atividade = servicoPrincipal.servico.descricao; 
  } senao {
    atividadePrincipal = fonteAtividades.busca(parametros:[idEconomico: idEconomico], criterio: "principal = 'SIM'", primeiro: true);
    se (atividadePrincipal.id != nulo) {
      atividade = atividadePrincipal.atividade.descricao;
    }  
  }  
  retornar atividade ;
  
}

criaLoteTransparencia = { servicoCriado ->
  imprimir "                                                                                  ";
  imprimir "+--------------------------------------------------------------------------------+";
  imprimir "¦        1 - Cria Lote do " + servicoCriado + "                                  ¦";
  imprimir "+--------------------------------------------------------------------------------+";
  
  contentCriarLoteTransparencia = [
    cargaInicial: isCargaInicial,
    emails:[[
      usuario: usuario.id,
      nome: usuario.id,
      enderecoEmail: emailUsuario
    ]]  
  ]
  retornar enviarTransparencia(servicoCriado, contentCriarLoteTransparencia);  
}

criaIncentivoItem = { loteGerado ->
  imprimir "                                                                                  ";
  imprimir "+--------------------------------------------------------------------------------+";
  imprimir "¦        Adiciona itens ao Lote dos Incentivos Fiscais                       ¦";
  imprimir "+--------------------------------------------------------------------------------+";
  
  dadosEntidades = fonteEntidades.busca(campos: "id, nome", criterio: "id = ${contextoExecucao.idEntidade}", primeiro: true);
  
  dadosIncentivoFiscalTransparencia = fonteIncentivoFiscalTransparencia.busca(criterio: "exercicio >= ${exercicioInicial} and exercicio <= ${exercicioFinal}");
  percorrer (dadosIncentivoFiscalTransparencia) { itemIncentivoFiscalTransparencia ->
    
    se (itemIncentivoFiscalTransparencia.cpfCnpj.vazio()) {
      imprimir "É necessário adicionar um CPF/CNPJ válido para a pessoa " + itemIncentivoFiscalTransparencia.nomeBeneficiario + "(" + itemIncentivoFiscalTransparencia.codigoBeneficiario + ")!";
    }
    
    se (!itemIncentivoFiscalTransparencia.cpfCnpj.vazio()) {    
      	dadosBeneficioFiscal = fonteBeneficiosFiscais.busca(criterio: "id = " + itemIncentivoFiscalTransparencia.idBeneficiosFiscal, primeiro:true);
      
      	ramoAtividade = "Não possui atividade informada";
      	se(itemIncentivoFiscalTransparencia.idEconomico > 0){
        	ramoAtividade = buscaRamoAtividade(itemIncentivoFiscalTransparencia.idEconomico);      
      	} senao {
          criterioEconomico = "contribuinte.id = ${itemIncentivoFiscalTransparencia.idPessoa}";          
          economicoPrincipal = fonteEconomicos.busca(criterio: "contribuinte.id = ${itemIncentivoFiscalTransparencia.idPessoa} and principal = 'SIM'", primeiro: true) 
          se(economicoPrincipal.id > 0) {
          	  ramoAtividade = buscaRamoAtividade(economicoPrincipal.id);      
          }
          
    	}
      
       dataInicialEnquadramento = Datas.formatar(itemIncentivoFiscalTransparencia.dataInicialEnquadramento,'yyyy-MM-dd');
       dataFinalEnquadramento = Datas.formatar(itemIncentivoFiscalTransparencia.dataFinalEnquadramento,'yyyy-MM-dd');
      
      se (itemIncentivoFiscalTransparencia.ano > 0) { 
        dataInicialEnquadramento = itemIncentivoFiscalTransparencia.ano + "-01-01";
        dataFinalEnquadramento = itemIncentivoFiscalTransparencia.ano + "-12-31";
      }
      
      contentIncentivo = [
          iteracao:[
              id: loteGerado
          ],conteudo:[
              uuid: itemIncentivoFiscalTransparencia.uuid,
              database: itemIncentivoFiscalTransparencia.idDatabase,
              idBeneficiario : itemIncentivoFiscalTransparencia.codigoBeneficiario, 
              nomeBeneficiario : itemIncentivoFiscalTransparencia.nomeBeneficiario,
              cnpjCpfBeneficiario : itemIncentivoFiscalTransparencia.cpfCnpj,
              idIncentivoFiscal : '' + itemIncentivoFiscalTransparencia.idBeneficiosFiscal,  
              numeroProcesso: itemIncentivoFiscalTransparencia.numeroProcesso,          
              justificativa:  itemIncentivoFiscalTransparencia.descricaoJustificativa,
              dataInicialEnquadramento : dataInicialEnquadramento,
              dataFinalEnquadramento : dataFinalEnquadramento,
              valorBeneficio : itemIncentivoFiscalTransparencia.valorPercentualBeneficio, 
              naturezaTributo : itemIncentivoFiscalTransparencia.descricaoNaturezaReceita,
              ano : itemIncentivoFiscalTransparencia.exercicio,
              valorRenunciaReceita : itemIncentivoFiscalTransparencia.valorRenunciaReceita, 
              fundamentoLegal: dadosBeneficioFiscal.fundamentacaoLegal,
              descricao: dadosBeneficioFiscal.fundamentacaoLegal,
              dataInicial: Datas.formatar(dadosBeneficioFiscal.dataInicio,'yyyy-MM-dd'),
              dataFinal: Datas.formatar(dadosBeneficioFiscal.dataFinal,'yyyy-MM-dd'),
              ramoAtividade : ramoAtividade,
              situacao : "Aberto",
              tipoDesconto : "Base de Calculo",
              orgao : dadosEntidades.nome,
              nomeEntidade : dadosEntidades.nome,
              entidade : dadosEntidades.id
          ]
      ]
      imprimir "contentIncentivo: ${contentIncentivo}"
      respostaIncentivo = enviarTransparencia("incentivosFiscais/item", [contentIncentivo]); 
      respostaIncentivo.fechar();
    }
  } 
}

criaReceitaItem = { loteGerado ->
  imprimir "                                                                                  ";
  imprimir "+--------------------------------------------------------------------------------+";
  imprimir "¦        Adiciona itens ao Lote das Receitas Tributarias                         ¦";
  imprimir "+--------------------------------------------------------------------------------+";
  
  dadosEntidades = fonteEntidades.busca(campos: "id, nome", criterio: "id = ${contextoExecucao.idEntidade}", primeiro: true);
  dadosTransparenciaTributosArrecadacoes = fonteTransparenciaTributosArrecadacoes.busca(criterio: "ano >= ${exercicioInicial} and ano <= ${exercicioFinal}")

  percorrer (dadosTransparenciaTributosArrecadacoes) { itemTransparenciaTributosArrecadacoes ->
    
    se (itemTransparenciaTributosArrecadacoes.cpfCnpj.vazio()) {
      imprimir "É necessário adicionar um CPF/CNPJ válido para a pessoa " + itemTransparenciaTributosArrecadacoes.nomePessoa + "(" + itemTransparenciaTributosArrecadacoes.idPessoas + ")!";
    }
    
    se (!itemTransparenciaTributosArrecadacoes.cpfCnpj.vazio()) { 
    
      exigibilidadesExtintas = []
      percorrer (itemTransparenciaTributosArrecadacoes.tributosExtintos) { tributoExtinto ->
             exigibilidadesExtintas << [
                  valorExtinto:tributoExtinto.valorExtinto,
                  causa: tributoExtinto.causa,
                  naturezaReceita: tributoExtinto.descricao
              ]
      }
      
      exigibilidadesSuspensas = []
      percorrer (itemTransparenciaTributosArrecadacoes.tributosSuspensos) { tributoSuspenso ->
             exigibilidadesSuspensas << [
                  valorSuspenso:tributoSuspenso.valorSuspenso,
                  naturezaReceita: tributoSuspenso.descricao
              ]
      }
      
      dividaAtiva = []
      percorrer (itemTransparenciaTributosArrecadacoes.tributosDividas) { tributoDivida ->
             dividaAtiva << [
                  valorInscrito:	tributoDivida.valorDivida,
                  naturezaReceita: tributoDivida.descricao,
                  valorPago: tributoDivida.valorPago
              ]
      }
      
      valoresAPagar = []
      percorrer (itemTransparenciaTributosArrecadacoes.tributosAbertos) { tributoAberto ->
             valoresAPagar << [             
                  naturezaReceita: tributoAberto.descricao,
                  valorDevido: tributoAberto.valorAberto
              ]
      }    
      
      arrecadacoes = []
      percorrer (itemTransparenciaTributosArrecadacoes.tributosPagos) { tributosPagos ->
             arrecadacoes << [             
                  naturezaReceita: tributosPagos.descricao,
                  valorArrecadado: tributosPagos.valorPago
              ]
      }          
      
      uuidPessoa = itemTransparenciaTributosArrecadacoes.ano + '' + itemTransparenciaTributosArrecadacoes.idPessoas;
      
      contentReceita = [
            iteracao:[
                id: loteGerado
            ],conteudo:[
                entidade: dadosEntidades.id,
                uuid: uuidPessoa,
                id: uuidPessoa,
                database: itemTransparenciaTributosArrecadacoes.database,
                nomeEntidade : dadosEntidades.nome,
                nome: itemTransparenciaTributosArrecadacoes.nomePessoa,
                cnpjCpf: itemTransparenciaTributosArrecadacoes.cpfCnpj,
                ano: itemTransparenciaTributosArrecadacoes.ano,
                tipo: itemTransparenciaTributosArrecadacoes.tipoPessoa.descricao,
                valorInscritoDividaAtiva: itemTransparenciaTributosArrecadacoes.valorInscrito,
                valorParceladoDevido: itemTransparenciaTributosArrecadacoes.valorParcelado,
                valorDevidoNaoInscrito: itemTransparenciaTributosArrecadacoes.valorNaoInscrito,
                valorArrecadadoDividaAtiva: itemTransparenciaTributosArrecadacoes.valorPagoDividaExercicio,
                valorArrecadadoParcelamento: itemTransparenciaTributosArrecadacoes.valorPagoParcelamentoExercicio,
                valorArrecadado: itemTransparenciaTributosArrecadacoes.valorArrecadado,
                valorExigibilidadeExtinta: itemTransparenciaTributosArrecadacoes.valorDebitoExtinto,
                valorExigibilidadeSuspensa: itemTransparenciaTributosArrecadacoes.valorDebitoSuspenso,
                exigibilidadesExtintas: exigibilidadesExtintas,
                exigibilidadesSuspensas: exigibilidadesSuspensas,
                dividaAtiva: dividaAtiva,
                valoresAPagar: valoresAPagar,
                arrecadacoes: arrecadacoes
            ]
      ]
      respostaReceita = enviarTransparencia("receitasTributarias/item", [contentReceita]);     
      respostaReceita.fechar();
    }
  }
}

fechaLoteTransparencia = { servicoFechar ->
  contentFechaLoteTransparencia = [
    emails:[[
      usuario: usuario.id,
      nome: usuario.id,
      enderecoEmail: emailUsuario
    ]]  
  ]
  retornar enviarTransparencia(servicoFechar, contentFechaLoteTransparencia);  
}

/*************************************************************************************************/
/*                                    CHAMADA DOS SCRIPTS                                        */
/*************************************************************************************************/

respostaIncentivo = criaLoteTransparencia("incentivosFiscais");
if (respostaIncentivo.sucesso() && respostaIncentivo.ehJson()){
	conteudoResposta =  respostaIncentivo.json();  
  	respostaIncentivo.fechar();
  
    LoteGeradoIncentivo = conteudoResposta.id;
  	criaIncentivoItem(LoteGeradoIncentivo);
  
    respostaFechaLote = fechaLoteTransparencia("incentivosFiscais/finaliza/"+LoteGeradoIncentivo);
  	respostaFechaLote.fechar();
}


respostaReceita = criaLoteTransparencia("receitasTributarias");
if (respostaReceita.sucesso() && respostaReceita.ehJson()){
    conteudoResposta =  respostaReceita.json();
  	respostaReceita.fechar();
  
    LoteGeradoReceita = conteudoResposta.id;
    criaReceitaItem(LoteGeradoReceita);
  
    respostaFechaLote = fechaLoteTransparencia("receitasTributarias/finaliza/"+LoteGeradoReceita);
  	respostaFechaLote.fechar();
}
