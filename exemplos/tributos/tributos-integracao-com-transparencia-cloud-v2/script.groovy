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
fonteEntidades = Dados.suite.licenciamento.v1.entidades;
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

criaReceitaItem = { loteGerado ->
  imprimir "                                                                                  ";
  imprimir "+--------------------------------------------------------------------------------+";
  imprimir "¦        Adiciona itens ao Lote das Receitas Tributarias                         ¦";
  imprimir "+--------------------------------------------------------------------------------+";
  
  dadosEntidades = fonteEntidades.busca(campos: "id, nome", criterio: "id = ${contextoExecucao.idEntidade}", primeiro: true);
  contentReceita = []
  percorrer( exercicioInicial..exercicioFinal) {ano->
    
    dadosTransparenciaTributosArrecadacoes = fonteTransparenciaTributosArrecadacoes.busca(criterio: "ano = ${ano}")
    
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
        
        contentReceita << [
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
        if (contentReceita.size == 10) {
          respostaReceita = enviarTransparencia("receitasTributarias/item", contentReceita);
          respostaReceita.fechar();
          contentReceita = []
        }
      }
    }
  }
  if (contentReceita.size > 0) {
    respostaReceita = enviarTransparencia("receitasTributarias/item", contentReceita);
    respostaReceita.fechar();
    contentReceita = []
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
respostaReceita = criaLoteTransparencia("receitasTributarias");
if (respostaReceita.sucesso() && respostaReceita.ehJson()){
  conteudoResposta =  respostaReceita.json();
  respostaReceita.fechar();
  
  LoteGeradoReceita = conteudoResposta.id;
  criaReceitaItem(LoteGeradoReceita);
  
  respostaFechaLote = fechaLoteTransparencia("receitasTributarias/finaliza/"+LoteGeradoReceita);
  respostaFechaLote.fechar();
}


