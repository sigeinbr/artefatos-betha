// Componentes
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
anoIni = 0
anoFim = 0


// Esquema
esquema = [
  tipoArrecadacao: Esquema.caracter,
  idArrecadacao: Esquema.caracter,
  entidadeArrecadacao: Esquema.caracter,
  numeroDocumento: Esquema.caracter,
  dataArrecadacao: Esquema.data,
  valorArrecadacao: Esquema.numero,
  especificacao: Esquema.caracter,
  motivo: Esquema.caracter,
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
  listaRecursos: Esquema.objeto([ 
    numeroRecurso: Esquema.caracter,                    
    descricaoRecurso: Esquema.caracter,
    valorRecurso: Esquema.numero
  ]),
  deducao: Esquema.caracter,
  valorDeducao: Esquema.numero,
  listaDeducoes: Esquema.objeto([
    numeroRecurso: Esquema.caracter,                           
    descricaoRecurso: Esquema.caracter,
    valorRecurso: Esquema.numero
  ]),
  listaAssinaturas: Esquema.objeto([ 
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter
  ])
];

fonte = Dados.dinamico.v2.novo(esquema)

/* Organiza os parâmetros recebidos */
listaIdsAmbiente = parametros.id.selecionados.valor;
p_entidadeId     = parametros.p_entidadeId.valor?:nulo;
p_data_inicial   = parametros.p_data_inicial?.valor?:nulo;
p_data_final     = parametros.p_data_final?.valor?:nulo;
p_conta          = parametros.p_conta?.selecionados?.valor?:nulo;
codigoAssinatura = parametros.assinatura?.valor?:null;

ehCadastro = true;

if(Integer.valueOf(listaIdsAmbiente[0]) == 0 ){
	ehCadastro = false;
}

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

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
ordemAcertividadeAssinatura = [:];
def listaAssinaturas = [] 
def p_assinatura_fonte = null 

// ARRECADACOES ORCAMENTARIAS
fonteArrecadacoesOrcam = Dados.contabilidade.v1.anulacoes.arrecadacoesOrcamentarias;
camposArrecadacoesOrcam = "anulacao(id, entidade.id, exercicio.ano, data), estadoCadastro.pronto, arrecadacao(id)"

// ARRECADACOES EXTRA-ORCAMENTARIAS
fonteArrecadacoesExtra = Dados.contabilidade.v1.anulacoes.arrecadacoesExtraorcamentarias;
camposArrecadacoesExtra = "anulacao(id, entidade.id, exercicio.ano, data), arrecadacao(id)"

ehCadastro = true;

// vamos criar o criterio com base nessa condição.
if(Integer.valueOf(listaIdsAmbiente[0]) == 0){
  ehCadastro = false;
  exercicio = Datas.formatar(p_data_final,'yyyy')
  p_data_inicial = Datas.formatar(p_data_inicial,'yyyy-MM-dd')
  p_data_final = Datas.formatar(p_data_final,'yyyy-MM-dd')
  
  criterioArrecadacoesOrcam = "anulacao.entidade.id in ($p_entidadeId) and anulacao.exercicio.ano = $exercicio and anulacao.data >= $p_data_inicial and anulacao.data <= $p_data_final and estadoCadastro.estado = 'PRONTO'"
  criterioArrecadacoesExtra = "anulacao.entidade.id in ($p_entidadeId) and anulacao.exercicio.ano = $exercicio and anulacao.data >= $p_data_inicial and anulacao.data <= $p_data_final"
  
  if(p_conta){
    criterioArrecadacoesOrcam += " and arrecadacao.contaBancariaEntidade.id in (${p_conta.join(', ')})"
    criterioArrecadacoesExtra += " and arrecadacao.contaBancariaEntidade.id in (${p_conta.join(', ')})"
  } 
}else{
  listaIdsAmbiente = listaIdsAmbiente.join(",");
  criterioArrecadacoesOrcam = "arrecadacao.id in ($listaIdsAmbiente)";
  criterioArrecadacoesExtra = "arrecadacao.id in ($listaIdsAmbiente)";
}

if(mostraLog){ 
  imprimir "camposArrecadacoesOrcam: $camposArrecadacoesOrcam"
  imprimir "criterioArrecadacoesOrcam: $criterioArrecadacoesOrcam \n"
  imprimir "camposArrecadacoesExtra: $camposArrecadacoesExtra"
  imprimir "criterioArrecadacoesExtra: $criterioArrecadacoesExtra \n"
}

// MONTA LISTA COM IDS DAS ANULACOES DE ARRECADACOES ORCAMENTARIAS
dadosArrecadacoesOrcam = fonteArrecadacoesOrcam.busca(campos: camposArrecadacoesOrcam, criterio: criterioArrecadacoesOrcam, ordenacao: "anulacao.data, arrecadacao.numeroDocumento, anulacao.id asc" ).each{ itemArrecadacoesOrcam ->
  
  //if(String.valueOf(itemArrecadacoesOrcam.estadoCadastro).expressao(~/true/).encontrouPadrao() == true){
  
  listaIDsArrecadacao << itemArrecadacoesOrcam.anulacao.id
  
  exercicio = itemArrecadacoesOrcam.anulacao.exercicio.ano
  p_entidadeId = itemArrecadacoesOrcam.anulacao.entidade.id 
  //}// FIM DA CONDICAO DO ESTADO DO CADASTRO
}

// MONTA LISTA COM IDS DAS ANULACOES DE ARRECADACOES EXTRA-ORCAMENTARIAS
dadosArrecadacoesExtra = fonteArrecadacoesExtra.busca(campos: camposArrecadacoesExtra, criterio: criterioArrecadacoesExtra, ordenacao: "anulacao.data, arrecadacao.numeroDocumento, anulacao.id asc").each{ itemArrecadacoesExtra ->
  
  listaIDsArrecadacaoExtra << itemArrecadacoesExtra.anulacao.id
  
  exercicio = itemArrecadacoesExtra.anulacao.exercicio.ano
  p_entidadeId = itemArrecadacoesExtra.anulacao.entidade.id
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
  
  
  /* INICIO DAS ASSINATURAS*/
  // chama função utilitária que gera a assintura dos relatórios
    criterioRegex = ['ARRECA', 'ANUL','NOTA','TODAS']
    listaAssinaturas = [] 
    listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                          						 ehCadastro, 
       											 ordemAcertividadeAssinatura,
                                                 criterioRegex)   
  
  if(mostraLog){ imprimir "listaAssinaturas: " + listaAssinaturas }
  /* FIM DAS ASSINATURAS */
  
  listaIDsArrecadacao = listaIDsArrecadacao.unique();
  
  for(idsArrecadacao in listaIDsArrecadacao.collate(300)){
    
    // INICIO - BUSCA RECEITAS ANULACOES ARRECADACOES ORCAMENTARIAS
    fonteReceitasArrecadOrcam = Dados.contabilidade.v1.recursos.receitas.anulacoes.arrecadacoes;
    
    camposReceitasArrecadOrcam = "receitaAnulacaoArrecadacao(anulacaoArrecadacao(anulacao(id, data, motivo)), valor, receitaArrecadacao(receitaOrcamentaria(numero, id, natureza(id, numero, descricao)), id, valor, lancada, totalDeducoes, arrecadacao(id, data, numeroDocumento, valor, especificacao, tipoConta, tipoClassificacao, situacao, entidade(id, nome), contaBancariaEntidade(conta(id, numero, digito, banco(id, nome, numeroBanco), agencia(id, nome, numeroAgencia, digitoAgencia))), transacaoFinanceiraExercicio(transacaoFinanceira(id, descricao, tipo))))), recursoArrecadacao(valor, recurso(id, numero, descricao)), valor"
    
    criterioReceitasArrecadOrcam = "entidade.id in ($p_entidadeId) and exercicio.ano = $exercicio and receitaAnulacaoArrecadacao.anulacaoArrecadacao.id in (${idsArrecadacao.join(', ')})"
    
    if(mostraLog){ imprimir "criterioReceitasArrecadOrcam: $criterioReceitasArrecadOrcam" }
    
    dadosReceitasArrecadOrcam = fonteReceitasArrecadOrcam.busca(campos: camposReceitasArrecadOrcam, criterio: criterioReceitasArrecadOrcam, ordenacao: "receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.data, receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.id").each{ itemReceitasArrecadOrcam ->
      
      if(mostraLog){ imprimir "itemReceitasArrecadOrcam: $itemReceitasArrecadOrcam" }
      
      deducao = ""
      valorDeducao = 0.0
      valorAnulacao = 0.0
      listaRecursos = []
      listaDeducoes = []
      
      tipoArrecadacao = "ORCAMENTARIA"
      idArrecadacao = itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.id
      entidadeArrecadacao = itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.entidade.nome
      idReceitaArrecadacao = itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.receitaArrecadacao.receitaOrcamentaria.id
      
      dataRegistro = itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data
      numeroDocumento = itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.numeroDocumento
      dataArrecadacao = itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data
      valorArrecadacao = itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.valor
      motivo = itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.motivo
      
      if(itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.especificacao){
        especificacao = "" + itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.especificacao
        especificacao = especificacao.removeEspacosEsquerda.removeEspacosDireita.expressao(~/\s/).substituirPor(" ")
      }else{
        especificacao = "Sem especificação informada"
      }
      
      tipoConta = itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.tipoConta
      if(tipoConta == "CORRENTE"){ tipoConta = "Corrente" }
      else if(tipoConta == "POUPANCA"){ tipoConta = "Poupança" }
      else{ tipoConta = "Salário" }
      
      contaBanco = itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.numero
      if(itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.digito){
        contaBanco += "-" + itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.digito
      }
      
      banco = itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.numeroBanco + " - " + itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.nome
      numeroAgencia = itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.numeroAgencia
      if(itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.digitoAgencia){
        numeroAgencia += "-" + itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.digitoAgencia
      }
      nomeAgencia = itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.nome?:""
      
      valorAnulacao = itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.valor
      
      transacaoFinanceira = itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira?.tipo?:""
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
      
      transacaoFinanceira = itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira.descricao + " ($transacaoFinanceira)"
      
      naturezaReceita = utilitarios.formatarCampo(mascaraNaturezaReceita, itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.receitaArrecadacao.receitaOrcamentaria.natureza.numero)
      descricaoNaturezaReceita = itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.receitaArrecadacao.receitaOrcamentaria.natureza.descricao
      valorReceita = itemReceitasArrecadOrcam.receitaAnulacaoArrecadacao.valor
      
      numeroRecurso = utilitarios.formatarCampo(mascaraRecurso, itemReceitasArrecadOrcam.recursoArrecadacao.recurso.numero)
      descricaoRecurso = itemReceitasArrecadOrcam.recursoArrecadacao.recurso.descricao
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
                            valorRecurso: valorRecurso]
          
          mapaArrecadacao[chaveMapa] = [ numeroDocumento: numeroDocumento,
                                        dataRegistro: dataRegistro,
                                        dataArrecadacao: dataArrecadacao,
                                        valorArrecadacao: valorArrecadacao,
                                        especificacao: especificacao,
                                        motivo: motivo,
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
                          valorRecurso: valorRecurso]
        
        mapaArrecadacao[chaveMapa] = [ numeroDocumento: numeroDocumento,
                                      dataRegistro: dataRegistro,
                                      dataArrecadacao: dataArrecadacao,
                                      valorArrecadacao: valorArrecadacao,
                                      especificacao: especificacao,
                                      motivo: motivo,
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
  
  for(idsArrecadacaoExtra in listaIDsArrecadacaoExtra.collate(300)){
    
    //idsArrecadacao = ("" + listaIDsArrecadacaoExtra).expressao(~/[\[\]]/).substituirPor("")
    
    // INICIO - BUSCA RECEITAS ARRECADACOES EXTRA-ORCAMENTARIAS
    fonteReceitasArrecadExtra = Dados.contabilidade.v1.recursos.receitas.anulacoes.arrecadacaosExtrasOrcamentarias;
    
    camposReceitasArrecadExtra = "receitaAnulacaoArrecadacao(valor, anulacaoArrecadacao(anulacao(id, data, motivo)), receitaArrecadacao(arrecadacao(id, data, numeroDocumento, valor, especificacao, tipoConta, receitaExtra(id, descricao, tipo), retencao(id, tipo, descricao), contaBancariaEntidade(conta(id, numero, digito, banco(id, nome, numeroBanco), agencia(id, nome, numeroAgencia, digitoAgencia))), entidade(id, nome), transacaoFinanceiraExercicio(transacaoFinanceira(id, descricao, tipo))), receitaExtraExercicio(receitaExtra(id, descricao, tipo)), valor)), recursoVinculo(recurso(id, numero, descricao), valor)"
    
    criterioReceitasArrecadExtra = "receitaAnulacaoArrecadacao.receitaArrecadacao.entidade.id in ($p_entidadeId) and receitaAnulacaoArrecadacao.receitaArrecadacao.exercicio.ano = $exercicio and receitaAnulacaoArrecadacao.anulacaoArrecadacao.id in (${idsArrecadacaoExtra.join(', ')})"
    
    if(mostraLog){ imprimir "criterioReceitasArrecadExtra: $criterioReceitasArrecadExtra" }
    
    dadosReceitasArrecadOrcam = fonteReceitasArrecadExtra.busca(campos: camposReceitasArrecadExtra, criterio: criterioReceitasArrecadExtra, ordenacao: "receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.data, receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.id").each{ itemReceitasArrecadExtra ->
      
      if(mostraLog){ imprimir "itemReceitasArrecadExtra: $itemReceitasArrecadExtra" }
      
      deducao = ""
      valorDeducao = 0.0
      valorAnulacao = 0.0
      listaRecursos = []
      listaDeducoes = []
      
      tipoArrecadacao = "EXTRAORCAMENTARIA"
      
      
      idArrecadacao = itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.id
      entidadeArrecadacao = itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.entidade.nome
      idReceitaArrecadacao = itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.receitaArrecadacao.receitaExtraExercicio.receitaExtra.id
      
      numeroDocumento = itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.numeroDocumento
      dataArrecadacao = itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data
      dataRegistro = itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data
      valorArrecadacao = itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.valor
      motivo = itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.motivo
      
      if(itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.especificacao){
        especificacao = "" + itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.especificacao
        especificacao = especificacao.removeEspacosEsquerda.removeEspacosDireita.expressao(~/\s/).substituirPor(" ")
      }else{
        especificacao = "Sem especificação informada"
      }
      
      tipoConta = itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.tipoConta
      if(tipoConta == "CORRENTE"){ tipoConta = "Corrente" }
      else if(tipoConta == "POUPANCA"){ tipoConta = "Poupança" }
      else{ tipoConta = "Salário" }
      
      contaBanco = itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.numero
      if(itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.digito){
        contaBanco += "-" + itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.digito
      }
      
      banco = itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.numeroBanco + " - " + itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.nome
      numeroAgencia = itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.numeroAgencia
      if(itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.digitoAgencia){
        numeroAgencia += "-" + itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.digitoAgencia
      }
      nomeAgencia = itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.nome?:""
      
      valorAnulacao = itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.valor
      
      transacaoFinanceira = itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira?.tipo?:""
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
      
      transacaoFinanceira = itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira.descricao + " ($transacaoFinanceira)"
      
      naturezaReceita = itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.receitaArrecadacao.receitaExtraExercicio.receitaExtra.tipo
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
      
      naturezaReceita = itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.receitaArrecadacao.receitaExtraExercicio.receitaExtra.descricao + " ($naturezaReceita)"
      
      descricaoNaturezaReceita = itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.receitaExtra.descricao
      valorReceita = itemReceitasArrecadExtra.receitaAnulacaoArrecadacao.valor
      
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
                            valorRecurso: valorRecurso]
          
          mapaArrecadacao[chaveMapa] = [ numeroDocumento: numeroDocumento,
                                        dataRegistro: dataRegistro,
                                        dataArrecadacao: dataArrecadacao,
                                        valorArrecadacao: valorArrecadacao,
                                        especificacao: especificacao,
                                        motivo: motivo,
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
                                      dataRegistro: dataRegistro,
                                      dataArrecadacao: dataArrecadacao,
                                      valorArrecadacao: valorArrecadacao,
                                      especificacao: especificacao,
                                      motivo: motivo,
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


if(mostraLog){ imprimir " INICIO - INSERINDO LINHA NA FONTE DINAMICA \n \n" }

mapaArrecadacao.each{ chave, valor ->
  
  if(mostraLog){ imprimir "chave: $chave | valor: $valor" }
  
  mapRecursos = [:]
    for(recursos in valor.listaRecursos){
        if(mapRecursos[recursos.numeroRecurso]){
            mapRecursos[recursos.numeroRecurso].valorRecurso += recursos.valorRecurso;
        }else{
            mapRecursos[recursos.numeroRecurso] = [ numeroRecurso: recursos.numeroRecurso,
                                                    descricaoRecurso: recursos.descricaoRecurso,
                                                    valorRecurso: recursos.valorRecurso ]
        }
  }
  
  linha = [ tipoArrecadacao: chave.tipoArrecadacao,
           idArrecadacao: chave.idArrecadacao,
           entidadeArrecadacao: chave.entidadeArrecadacao,
           numeroOrgao: "",
           numeroUnidade: "",
           numeroDocumento: valor.numeroDocumento,
           dataRegistro: valor.dataRegistro,
           dataArrecadacao: valor.dataArrecadacao,
           valorArrecadacao: valor.valorArrecadacao,
           especificacao: valor.especificacao,
           motivo: valor.motivo,
           tipoConta: valor.tipoConta,
           contaBanco: valor.contaBanco,
           banco: valor.banco,
           numeroAgencia: valor.numeroAgencia,
           nomeAgencia: valor.nomeAgencia,
           valorAnulacao: mapRecursos.values().sum{ it?.valorRecurso?:0 }, //! valor.valorAnulacao,
           saldoArrecadacao: (valor.valorArrecadacao - valor.valorAnulacao),
           transacaoFinanceira: valor.transacaoFinanceira,
           naturezaReceita: valor.naturezaReceita,
           descricaoNaturezaReceita: valor.descricaoNaturezaReceita,
           valorReceita: mapRecursos.values().sum{ it?.valorRecurso?:0 }, //! valor.valorReceita,
           listaRecursos: mapRecursos.values(), //! valor.listaRecursos,
           deducao: valor.deducao,
           valorDeducao: valor.valorDeducao,
           listaDeducoes: valor.listaDeducoes,
           listaAssinaturas: listaAssinaturas ]
  
  
  if(ehCadastro){
    utilitarios.defineAssinatura(linha,ordemAcertividadeAssinatura)
  } 
  
  fonte.inserirLinha(linha);
  
  //valorAnulacao = 0.0
  
}

retornar fonte;