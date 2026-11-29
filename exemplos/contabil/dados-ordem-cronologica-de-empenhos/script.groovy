/************************************************************************************************************************
* FUNÇÕES
*************************************************************************************************************************/

// Escreve os dados gerados 
escreverArquivo = { o ->       
  percorrer(o){        
    arquivoTxt.escrever(item);
  }
  arquivoTxt.novaLinha();
}

entidade = "" + parametros.idEntidade
dtPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio 
ano = Caracteres.esquerda(dtPrimeiroEnvio,4);
databaseTransparenciaId = "" + parametros.databaseTransparenciaId + ""
entidadeTransparenciaId = "" + parametros.entidadeTransparenciaId + ""


MapaOrdemCronologica = [:]
listaIdsLiquidacoesComVencimento = []
mapIdsLiquidacoesVencimento = [:]
mapInfoPagto = [:]
listaIdsLiquidacoesSemVencimento = []
listaIdsAnulacaoLiquidacoesComVencimento = []
listaIdsAnulacaoLiquidacoesSemVencimento = []
listaIdsLiquidacoes = []
listaIdsPagamentos = []

separador = "|";  

arquivoTxt = Arquivo.novo('dados_empenhos_apagar_ordem.txt','txt', [encoding: 'UTF-8']);
arquivoTxt.escrever('i_databases|i_entidades|i_entidades_desktop|i_empenhos|i_liquidacoes|i_recursos|dt_documento|dt_liquidacao|dt_vencimento_parcela|descricao_disp_proc|descricao_recurso|i_documentos|historico|licitacao|nome_credor|i_parcelas_liquidacao|tipo|tipo_licitacao|valor|valor_documento|dh_carga|dt_liquidacao|exercicio|categoria|orgao|unidade|justificativa|');

criteriosBusca = "entidade.id = $entidade and liquidacao.empenho.processoAdministrativo.numeroProcesso is not null and liquidacao.id is not null and anulacao.id is null"
camposBusca = "entidade(id), empenho(processoAdministrativo(numeroProcesso)), liquidacao(empenho(processoAdministrativo(modalidade, numeroContratacaoConversao, numeroContratacao, anoContratacao), numero, despesa(organograma(organogramaPai(descricao), descricao)), recursoVinculo(recurso(numero, descricao, id)), data, especificacao, credor(nome), exercicio(ano)), id, exercicio(ano), numeroCadastro(numero), data, especificacao, valor), vencimento(data)" 

r = Dados.contabilidade.v1.vencimentos.busca(criterio: criteriosBusca, campos: camposBusca);

for(item in r){
  
  mod = item.liquidacao.empenho.processoAdministrativo.modalidade?:"99";
  
  switch(mod.toUpperCase()){
    case "CONVITE P/ COMPRAS E SERVIÇOS": mod = "1"
    break
    case "CONVITE P/ OBRAS E SERV. ENG.": mod = "2"
    break
    case "TOMADA DE PREÇO P/ COMP. E SERV.": mod = "3"
    break
    case "TOMADA DE PREÇO": mod = "3"
    break
    case "TOMADA DE PREÇO P/ OBRAS E SERV. ENg.": mod = "4"
    break
    case "CONCORRÊNCIA P/ COMPRAS E SERV.": mod = "5"
    break
    case "CONCORRÊNCIA P/ OBRAS E SERV. ENG.": mod = "6"  
    break
    case "CONCORRÊNCIA": mod = "5"  
    break
    case "DISPENSA P/ COMPRAS E SERVIÇOS": mod = "8"
    break
    case "DISPENSA DE LICITAÇÃO": mod = "8"                           
    break
    case "INEXIGIBILIDADE": mod = "9"
    break
    case "DISPENSA P/ OBRAS E SERV. ENG.": mod = "11"
    break
    case "CONCORRÊNCIA P/ ALIENAÇÃO": mod = "12"
    break
    case "INEXIGIBILIDADE C/ PROCESSO": mod = "13"
    break
    case "CONCORRÊNCIA POR REGISTRO DE PREÇOS": mod = "15"                   
    break
    case "PREGÃO PRESENCIAL - REGISTRO DE PREÇOS": mod = "17"
    break
    case "PREGÃO ELETRÔNICO - REGISTRO DE PREÇOS": mod = "18"
    break
    case "PREGÃO ELETRÔNICO": mod = "18"
    break
    case "PREGÃO PRESENCIAL": mod = "17"
    break
    case "REGRAS INTERNACIONAIS": mod = "99"
    break
    case "REGIME DIFERENCIADO DE CONTRATAÇÃO (PRESENCIAL)": mod = "99"
    break
    case "REGIME DIFERENCIADO DE CONTRATAÇÃO (PRESENCIAL)": mod = "99"
    break
    case "OUTRAS MODALIDADES/NÃO APLICÁVEL": mod = "99"
    break
    default: mod = "99"
  }
  
  licitacao = item.liquidacao.empenho.processoAdministrativo.numeroContratacaoConversao?:item.liquidacao.empenho.processoAdministrativo.numeroContratacao+"/"+item.liquidacao.empenho.processoAdministrativo.anoContratacao;  
  
  if (item.liquidacao.empenho.processoAdministrativo.numeroProcesso == 999999){
    mod = "8" 
    licitacao = "Dispensa p/ Compras e Serviços"
  }
  
  if (mod == "99") {
    continue
  }  
  tipo = 'E'
  data_documento = item.liquidacao.empenho.data.formatar('yyyy-MM-dd');	       
  valor = item.liquidacao.valor;
  //valor_documento = 0;
  historico = Caracteres.esquerda(item.liquidacao.especificacao,2000)?:Caracteres.esquerda(item.liquidacao.empenho.especificacao,2000); 
  
  if(mapIdsLiquidacoesVencimento[item.liquidacao.id]){
    mapIdsLiquidacoesVencimento[item.liquidacao.id] << [vencimento :  item.vencimento.data ]
  }else{
    mapIdsLiquidacoesVencimento[item.liquidacao.id] = [vencimento :  item.vencimento.data]
  }
  
  listaIdsLiquidacoesComVencimento << item.liquidacao.id    
  
  listaIdsLiquidacoes << item.liquidacao.id  
  codigo_empenho = item.liquidacao.empenho.numero;
  exercicio = item.liquidacao.empenho.exercicio.ano;
  orgao = Caracteres.esquerda(item.liquidacao.empenho.despesa.organograma.organogramaPai.descricao,100);
  unidade = Caracteres.esquerda(item.liquidacao.empenho.despesa.organograma.descricao,100);    
  documento = item.liquidacao.empenho.numero;
  codigo_recurso  = item.liquidacao.empenho.recursoVinculo.recurso.id;
  codigo_liquidacao = item.liquidacao.numeroCadastro.numero;
  descricao_recurso = Caracteres.esquerda(item.liquidacao.empenho.recursoVinculo.recurso.descricao,110); 	    
  data_liquidacao = item.liquidacao.data.formatar('yyyy-MM-dd');  
  nome_credor = Caracteres.esquerda(item.liquidacao.empenho.credor.nome,58);
  tipo_licitacao = mod;  
  descricao_disp_proc = '';
  categoria = ''; 
  justificativa_emliq = '';
  justificativa_liq = '';
  justificativa = '';  
  i_entidades_desktop = item.entidade.id;
  i_entidades = entidadeTransparenciaId; 
  i_databases = databaseTransparenciaId;    
  
  chave = [ 
    i_databases : i_databases,        
    i_entidades:i_entidades, 
    i_entidades_desktop:i_entidades_desktop,
    codigo_empenho:codigo_empenho,
    codigo_liquidacao:codigo_liquidacao,
    codigo_recurso:codigo_recurso,
    data_documento:data_documento,
    data_liquidacao:data_liquidacao,        
    descricao_disp_proc:descricao_disp_proc,
    descricao_recurso:descricao_recurso,
    documento:documento,
    historico:historico,
    licitacao:licitacao,
    nome_credor:nome_credor,        
    tipo : tipo,
    tipo_licitacao:tipo_licitacao,                    
    exercicio:exercicio,
    categoria:categoria,
    orgao:orgao,
    unidade:unidade,  
    justificativa :justificativa                
  ]  
  
  if(MapaOrdemCronologica[chave]){
    MapaOrdemCronologica[chave] << [                      
      valor: Numeros.arredonda(valor,2),                       
      data_vcto_parc : item.vencimento.data.formatar('yyyy-MM-dd'),
      valor_documento : 0
    ]
  } else {
    MapaOrdemCronologica[chave] = [
      valor: Numeros.arredonda(valor,2),
      data_vcto_parc : item.vencimento.data.formatar('yyyy-MM-dd'),                     
      valor_documento : 0,
      parcela_liq : "1",                       
    ]
  }  
}

// liquidações sem vencimento

if(listaIdsLiquidacoesComVencimento.size() > 0 ){   
  criteriosBusca = "entidade.id = $entidade and empenho.processoAdministrativo.numeroProcesso is not null"    
  camposBusca = "entidade(id), empenho(processoAdministrativo(numeroProcesso, modalidade, numeroContratacaoConversao, numeroContratacao, anoContratacao), numero, despesa(organograma(organogramaPai(descricao), descricao)), recursoVinculo(recurso(numero, descricao, id)), data, especificacao, credor(nome), exercicio(ano)), id, exercicio(ano), numeroCadastro(numero), data, especificacao, valor" 
  
  r = Dados.contabilidade.v1.liquidacoesEmpenhos.busca(criterio: criteriosBusca, campos: camposBusca);    
  
  for(item in r){
    if (listaIdsLiquidacoesComVencimento.contains(item.id)) {
      continue
    }
    mod = item.empenho.processoAdministrativo.modalidade?:"99";
    switch(mod.toUpperCase()){
      case "CONVITE P/ COMPRAS E SERVIÇOS": mod = "1"
      break
      case "CONVITE P/ OBRAS E SERV. ENG.": mod = "2"
      break
      case "TOMADA DE PREÇO P/ COMP. E SERV.": mod = "3"
      break
      case "TOMADA DE PREÇO": mod = "3"
      break
      case "TOMADA DE PREÇO P/ OBRAS E SERV. ENg.": mod = "4"
      break
      case "CONCORRÊNCIA P/ COMPRAS E SERV.": mod = "5"
      break
      case "CONCORRÊNCIA P/ OBRAS E SERV. ENG.": mod = "6"  
      break
      case "CONCORRÊNCIA": mod = "5"  
      break
      case "DISPENSA P/ COMPRAS E SERVIÇOS": mod = "8"
      break
      case "DISPENSA DE LICITAÇÃO": mod = "8"                           
      break
      case "INEXIGIBILIDADE": mod = "9"
      break
      case "DISPENSA P/ OBRAS E SERV. ENG.": mod = "11"
      break
      case "CONCORRÊNCIA P/ ALIENAÇÃO": mod = "12"
      break
      case "INEXIGIBILIDADE C/ PROCESSO": mod = "13"
      break
      case "CONCORRÊNCIA POR REGISTRO DE PREÇOS": mod = "15"                   
      break
      case "PREGÃO PRESENCIAL - REGISTRO DE PREÇOS": mod = "17"
      break
      case "PREGÃO ELETRÔNICO - REGISTRO DE PREÇOS": mod = "18"
      break
      case "PREGÃO ELETRÔNICO": mod = "18"
      break
      case "PREGÃO PRESENCIAL": mod = "17"
      break
      case "REGRAS INTERNACIONAIS": mod = "99"
      break
      case "REGIME DIFERENCIADO DE CONTRATAÇÃO (PRESENCIAL)": mod = "99"
      break
      case "REGIME DIFERENCIADO DE CONTRATAÇÃO (PRESENCIAL)": mod = "99"
      break
      case "OUTRAS MODALIDADES/NÃO APLICÁVEL": mod = "99"
      break
      default: mod = "99"
    }
    
    licitacao = item.empenho.processoAdministrativo.numeroContratacaoConversao?:item.empenho.processoAdministrativo.numeroContratacao+"/"+item.empenho.processoAdministrativo.anoContratacao;  
    
    if (item.empenho.processoAdministrativo.numeroProcesso == 999999){
      mod = "8" 
      licitacao = "Dispensa p/ Compras e Serviços"
    }
    
    if (mod == "99") {
      continue
    }  
    tipo = 'E'
    data_documento = item.empenho.data.formatar('yyyy-MM-dd');	       
    valor = item.valor;
    //valor_documento = 0;
    historico = Caracteres.esquerda(item.especificacao,2000)?:Caracteres.esquerda(item.empenho.especificacao,2000);  
    listaIdsLiquidacoesSemVencimento << item.id    
    listaIdsLiquidacoes << item.id   
    codigo_empenho = item.empenho.numero;
    exercicio = item.empenho.exercicio.ano
    orgao = Caracteres.esquerda(item.empenho.despesa.organograma.organogramaPai.descricao,100);
    unidade = Caracteres.esquerda(item.empenho.despesa.organograma.descricao,100);    
    documento = item.empenho.numero;
    codigo_recurso  = item.empenho.recursoVinculo.recurso.id;
    codigo_liquidacao = item.numeroCadastro.numero;
    descricao_recurso = Caracteres.esquerda(item.empenho.recursoVinculo.recurso.descricao,110); 	    
    data_liquidacao = item.data.formatar('yyyy-MM-dd');  
    nome_credor = Caracteres.esquerda(item.empenho.credor.nome,58);
    tipo_licitacao = mod;  
    descricao_disp_proc = '';
    categoria = ''; 
    justificativa_emliq = '';
    justificativa_liq = '';
    justificativa = '';  
    i_entidades_desktop = item.entidade.id;
    i_entidades = entidadeTransparenciaId; 
    i_databases = databaseTransparenciaId;    
    
    chave = [ 
      i_databases : i_databases,        
      i_entidades:i_entidades, 
      i_entidades_desktop:i_entidades_desktop,
      codigo_empenho:codigo_empenho,
      codigo_liquidacao:codigo_liquidacao,
      codigo_recurso:codigo_recurso,
      data_documento:data_documento,
      data_liquidacao:data_liquidacao,        
      descricao_disp_proc:descricao_disp_proc,
      descricao_recurso:descricao_recurso,
      documento:documento,
      historico:historico,
      licitacao:licitacao,
      nome_credor:nome_credor,        
      tipo : tipo,
      tipo_licitacao:tipo_licitacao,                    
      exercicio:exercicio,
      categoria:categoria,
      orgao:orgao,
      unidade:unidade,  
      justificativa :justificativa                
    ]  
    
    if(MapaOrdemCronologica[chave]){
      MapaOrdemCronologica[chave] << [                      
        valor: Numeros.arredonda(valor,2),                       
        data_vcto_parc : Datas.adicionaDias(item.data, 30).formatar('yyyy-MM-dd'),
        valor_documento : 0
      ]
    } else {
      MapaOrdemCronologica[chave] = [
        valor: Numeros.arredonda(valor,2),
        data_vcto_parc : Datas.adicionaDias(item.data, 30).formatar('yyyy-MM-dd'),                 
        valor_documento : 0,
        parcela_liq : "1",                       
      ]
    }  
  }
}
/************************/

criteriosBusca = "entidade.id = $entidade and anulacao.id is not null"
camposBusca = "entidade.id,anulacao.id,anulacao.data,anulacao.valor,anulacao.motivo"  

r = Dados.contabilidade.v1.vencimentos.busca(criterio: criteriosBusca, campos: camposBusca);

for(def idAnulacao : r.collect{it.anulacao.id}.collate(500)){    
  // tipo = 'ANL' 
  // data_documento = itemAnulacao.anulacao.data.formatar('yyyy-MM-dd');	          
  // valor_documento = itemAnulacao.anulacao.valor;
  // //valor = 0;  
  // idAnulacao = itemAnulacao.anulacao.id;
  
  criteriosBusca = "anulacao.entidade.id = $entidade and anulacao.id in (${idAnulacao.join(",")})"
  camposBusca = "anulacao.id,anulacao.data,anulacao.valor,anulacao.motivo,anulacao(entidade(id)), liquidacao(empenho(processoAdministrativo(numeroProcesso, modalidade, numeroContratacaoConversao, numeroContratacao, anoContratacao), numero, despesa(organograma(organogramaPai(descricao), descricao)), recursoVinculo(recurso(numero, descricao, id)), data, especificacao, credor(nome), exercicio(ano)), id, exercicio(ano), numeroCadastro(numero), data, especificacao, valor)"  
  
  fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
  dadosLiquidacoesEmpenhos = fonteLiquidacoesEmpenhos.busca(campos: camposBusca, criterio:criteriosBusca)
  
  for (itemLiquidacoesEmpenhos in dadosLiquidacoesEmpenhos) { 
    tipo = 'ANL' 
    data_documento = itemLiquidacoesEmpenhos.anulacao.data.formatar('yyyy-MM-dd');	          
    valor_documento = itemLiquidacoesEmpenhos.anulacao.valor;
    //valor = 0;  
    idAnulacao = itemLiquidacoesEmpenhos.anulacao.id;
    mod = itemLiquidacoesEmpenhos.liquidacao.empenho.processoAdministrativo.modalidade?:"99";
    switch(mod.toUpperCase()){
      case "CONVITE P/ COMPRAS E SERVIÇOS": mod = "1"
      break
      case "CONVITE P/ OBRAS E SERV. ENG.": mod = "2"
      break
      case "TOMADA DE PREÇO P/ COMP. E SERV.": mod = "3"
      break
      case "TOMADA DE PREÇO": mod = "3"
      break
      case "TOMADA DE PREÇO P/ OBRAS E SERV. ENg.": mod = "4"
      break
      case "CONCORRÊNCIA P/ COMPRAS E SERV.": mod = "5"
      break
      case "CONCORRÊNCIA P/ OBRAS E SERV. ENG.": mod = "6"  
      break
      case "CONCORRÊNCIA": mod = "5"  
      break
      case "DISPENSA P/ COMPRAS E SERVIÇOS": mod = "8"
      break
      case "DISPENSA DE LICITAÇÃO": mod = "8"                           
      break
      case "INEXIGIBILIDADE": mod = "9"
      break
      case "DISPENSA P/ OBRAS E SERV. ENG.": mod = "11"
      break
      case "CONCORRÊNCIA P/ ALIENAÇÃO": mod = "12"
      break
      case "INEXIGIBILIDADE C/ PROCESSO": mod = "13"
      break
      case "CONCORRÊNCIA POR REGISTRO DE PREÇOS": mod = "15"                   
      break
      case "PREGÃO PRESENCIAL - REGISTRO DE PREÇOS": mod = "17"
      break
      case "PREGÃO ELETRÔNICO - REGISTRO DE PREÇOS": mod = "18"
      break
      case "PREGÃO ELETRÔNICO": mod = "18"
      break
      case "PREGÃO PRESENCIAL": mod = "17"
      break
      case "REGRAS INTERNACIONAIS": mod = "99"
      break
      case "REGIME DIFERENCIADO DE CONTRATAÇÃO (PRESENCIAL)": mod = "99"
      break
      case "REGIME DIFERENCIADO DE CONTRATAÇÃO (PRESENCIAL)": mod = "99"
      break
      case "OUTRAS MODALIDADES/NÃO APLICÁVEL": mod = "99"
      break
      default: mod = "99"
    }
    
    licitacao = itemLiquidacoesEmpenhos.liquidacao.empenho.processoAdministrativo.numeroContratacaoConversao?:itemLiquidacoesEmpenhos.liquidacao.empenho.processoAdministrativo.numeroContratacao+"/"+itemLiquidacoesEmpenhos.liquidacao.empenho.processoAdministrativo.anoContratacao;  
    
    if (itemLiquidacoesEmpenhos.liquidacao.empenho.processoAdministrativo.numeroProcesso == 999999){
      mod = "8" 
      licitacao = "Dispensa p/ Compras e Serviços"
    }
    
    if (mod == "99") {
      continue
    }  
    
    listaIdsAnulacaoLiquidacoesComVencimento << itemLiquidacoesEmpenhos.liquidacao.id    
    codigo_empenho = itemLiquidacoesEmpenhos.liquidacao.empenho.numero;
    exercicio = itemLiquidacoesEmpenhos.liquidacao.empenho.exercicio.ano;
    orgao = Caracteres.esquerda(itemLiquidacoesEmpenhos.liquidacao.empenho.despesa.organograma.organogramaPai.descricao,100);
    unidade = Caracteres.esquerda(itemLiquidacoesEmpenhos.liquidacao.empenho.despesa.organograma.descricao,100);    
    documento = itemLiquidacoesEmpenhos.liquidacao.empenho.numero;
    codigo_recurso  = itemLiquidacoesEmpenhos.liquidacao.empenho.recursoVinculo.recurso.id;
    codigo_liquidacao = itemLiquidacoesEmpenhos.liquidacao.numeroCadastro.numero;
    descricao_recurso = Caracteres.esquerda(itemLiquidacoesEmpenhos.liquidacao.empenho.recursoVinculo.recurso.descricao,110); 	    
    data_liquidacao = itemLiquidacoesEmpenhos.liquidacao.data.formatar('yyyy-MM-dd');  
    nome_credor = Caracteres.esquerda(itemLiquidacoesEmpenhos.liquidacao.empenho.credor.nome,58);
    historico = Caracteres.esquerda(itemLiquidacoesEmpenhos.liquidacao.empenho.especificacao,2000);
    tipo_licitacao = mod;  
    descricao_disp_proc = '';
    categoria = ''; 
    justificativa_emliq = '';
    justificativa_liq = '';
    justificativa = '';  
    i_entidades_desktop = itemLiquidacoesEmpenhos.anulacao.entidade.id;
    i_entidades = entidadeTransparenciaId; 
    i_databases = databaseTransparenciaId;  
    idLiquidacao = itemLiquidacoesEmpenhos.liquidacao.id 
    
    criteriosBusca = "entidade.id = $entidade and liquidacao.id = $idLiquidacao";               
    camposBusca = "vencimento.data"
    ordenacaoBusca = "vencimento.data asc";
    parcela_liq = "1";
    data_vcto_parc = Dados.contabilidade.v1.vencimentos.busca(criterio: criteriosBusca, campos: camposBusca, ordenacao: ordenacaoBusca, primeiro:true).vencimento.data;
    data_vcto_parc = data_vcto_parc.formatar('yyyy-MM-dd') 
    
    chave = [ 
      i_databases : i_databases,        
      i_entidades:i_entidades, 
      i_entidades_desktop:i_entidades_desktop,
      codigo_empenho:codigo_empenho,
      codigo_liquidacao:codigo_liquidacao,
      codigo_recurso:codigo_recurso,
      data_documento:data_documento,
      data_liquidacao:data_liquidacao,        
      descricao_disp_proc:descricao_disp_proc,
      descricao_recurso:descricao_recurso,
      documento:documento,
      historico:historico,
      licitacao:licitacao,
      nome_credor:nome_credor,        
      tipo : tipo,
      tipo_licitacao:tipo_licitacao,                    
      exercicio:exercicio,
      categoria:categoria,
      orgao:orgao,
      unidade:unidade,  
      justificativa :justificativa                
    ]
    
    
    if(MapaOrdemCronologica[chave]){
      MapaOrdemCronologica[chave] << [                                            
        valor_documento : Numeros.arredonda(valor_documento,2), 
        valor : 0,
        data_vcto_parc : data_vcto_parc,
        parcela_liq :parcela_liq
      ]
    } else {
      MapaOrdemCronologica[chave] = [                      
        valor_documento : Numeros.arredonda(valor_documento,2),
        valor : 0,
        data_vcto_parc : data_vcto_parc,
        parcela_liq : parcela_liq
      ]
    }   
  }
}

// anulação de liquidação sem vencimento

if(listaIdsAnulacaoLiquidacoesComVencimento.size() > 0 ){   
  criteriosBusca = "anulacao.entidade.id = $entidade"
  camposBusca = "anulacao(entidade(id)), liquidacao(empenho(processoAdministrativo(numeroProcesso, modalidade, numeroContratacaoConversao, numeroContratacao, anoContratacao), numero, despesa(organograma(organogramaPai(descricao), descricao)), recursoVinculo(recurso(numero, descricao, id)), data, especificacao, credor(nome), exercicio(ano)), id, exercicio(ano), numeroCadastro(numero), data, especificacao, valor)"  
  
  fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
  dadosLiquidacoesEmpenhos = fonteLiquidacoesEmpenhos.busca(campos: camposBusca, criterio:criteriosBusca)
  
  for (itemLiquidacoesEmpenhos in dadosLiquidacoesEmpenhos) { 
    if (listaIdsAnulacaoLiquidacoesComVencimento.contains(itemLiquidacoesEmpenhos.anulacao.id)) {
      continue
    }
    mod = itemLiquidacoesEmpenhos.liquidacao.empenho.processoAdministrativo.modalidade?:"99";
    switch(mod.toUpperCase()){
      case "CONVITE P/ COMPRAS E SERVIÇOS": mod = "1"
      break
      case "CONVITE P/ OBRAS E SERV. ENG.": mod = "2"
      break
      case "TOMADA DE PREÇO P/ COMP. E SERV.": mod = "3"
      break
      case "TOMADA DE PREÇO": mod = "3"
      break
      case "TOMADA DE PREÇO P/ OBRAS E SERV. ENg.": mod = "4"
      break
      case "CONCORRÊNCIA P/ COMPRAS E SERV.": mod = "5"
      break
      case "CONCORRÊNCIA P/ OBRAS E SERV. ENG.": mod = "6"  
      break
      case "CONCORRÊNCIA": mod = "5"  
      break
      case "DISPENSA P/ COMPRAS E SERVIÇOS": mod = "8"
      break
      case "DISPENSA DE LICITAÇÃO": mod = "8"                           
      break
      case "INEXIGIBILIDADE": mod = "9"
      break
      case "DISPENSA P/ OBRAS E SERV. ENG.": mod = "11"
      break
      case "CONCORRÊNCIA P/ ALIENAÇÃO": mod = "12"
      break
      case "INEXIGIBILIDADE C/ PROCESSO": mod = "13"
      break
      case "CONCORRÊNCIA POR REGISTRO DE PREÇOS": mod = "15"                   
      break
      case "PREGÃO PRESENCIAL - REGISTRO DE PREÇOS": mod = "17"
      break
      case "PREGÃO ELETRÔNICO - REGISTRO DE PREÇOS": mod = "18"
      break
      case "PREGÃO ELETRÔNICO": mod = "18"
      break
      case "PREGÃO PRESENCIAL": mod = "17"
      break
      case "REGRAS INTERNACIONAIS": mod = "99"
      break
      case "REGIME DIFERENCIADO DE CONTRATAÇÃO (PRESENCIAL)": mod = "99"
      break
      case "REGIME DIFERENCIADO DE CONTRATAÇÃO (PRESENCIAL)": mod = "99"
      break
      case "OUTRAS MODALIDADES/NÃO APLICÁVEL": mod = "99"
      break
      default: mod = "99"
    }
    
    licitacao = itemLiquidacoesEmpenhos.liquidacao.empenho.processoAdministrativo.numeroContratacaoConversao?:itemLiquidacoesEmpenhos.liquidacao.empenho.processoAdministrativo.numeroContratacao+"/"+itemLiquidacoesEmpenhos.liquidacao.empenho.processoAdministrativo.anoContratacao;  
    
    if (itemLiquidacoesEmpenhos.liquidacao.empenho.processoAdministrativo.numeroProcesso == 999999){
      mod = "8" 
      licitacao = "Dispensa p/ Compras e Serviços"
    }
    
    if (mod == "99") {
      continue
    }  
    
    listaIdsAnulacaoLiquidacoesSemVencimento << itemLiquidacoesEmpenhos.liquidacao.id    
    codigo_empenho = itemLiquidacoesEmpenhos.liquidacao.empenho.numero;
    exercicio = itemLiquidacoesEmpenhos.liquidacao.empenho.exercicio.ano;
    orgao = Caracteres.esquerda(itemLiquidacoesEmpenhos.liquidacao.empenho.despesa.organograma.organogramaPai.descricao,100);
    unidade = Caracteres.esquerda(itemLiquidacoesEmpenhos.liquidacao.empenho.despesa.organograma.descricao,100);    
    documento = itemLiquidacoesEmpenhos.liquidacao.empenho.numero;
    codigo_recurso  = itemLiquidacoesEmpenhos.liquidacao.empenho.recursoVinculo.recurso.id;
    codigo_liquidacao = itemLiquidacoesEmpenhos.liquidacao.numeroCadastro.numero;
    descricao_recurso = Caracteres.esquerda(itemLiquidacoesEmpenhos.liquidacao.empenho.recursoVinculo.recurso.descricao,110); 	    
    data_liquidacao = itemLiquidacoesEmpenhos.liquidacao.data.formatar('yyyy-MM-dd');  
    nome_credor = Caracteres.esquerda(itemLiquidacoesEmpenhos.liquidacao.empenho.credor.nome,58);
    historico = Caracteres.esquerda(itemLiquidacoesEmpenhos.liquidacao.empenho.especificacao,2000);
    tipo_licitacao = mod;  
    descricao_disp_proc = '';
    categoria = ''; 
    justificativa_emliq = '';
    justificativa_liq = '';
    justificativa = '';  
    i_entidades_desktop = itemLiquidacoesEmpenhos.anulacao.entidade.id;
    i_entidades = entidadeTransparenciaId; 
    i_databases = databaseTransparenciaId;  
    idLiquidacao = itemLiquidacoesEmpenhos.liquidacao.id 
    data_vcto_parc = Datas.adicionaDias(itemLiquidacoesEmpenhos.liquidacao.data, 30)
    
    chave = [ 
      i_databases : i_databases,        
      i_entidades:i_entidades, 
      i_entidades_desktop:i_entidades_desktop,
      codigo_empenho:codigo_empenho,
      codigo_liquidacao:codigo_liquidacao,
      codigo_recurso:codigo_recurso,
      data_documento:data_documento,
      data_liquidacao:data_liquidacao,        
      descricao_disp_proc:descricao_disp_proc,
      descricao_recurso:descricao_recurso,
      documento:documento,
      historico:historico,
      licitacao:licitacao,
      nome_credor:nome_credor,        
      tipo : tipo,
      tipo_licitacao:tipo_licitacao,                    
      exercicio:exercicio,
      categoria:categoria,
      orgao:orgao,
      unidade:unidade,  
      justificativa :justificativa                
    ]
    
    
    if(MapaOrdemCronologica[chave]){
      MapaOrdemCronologica[chave] << [                                            
        valor_documento : Numeros.arredonda(valor_documento,2), 
        valor : 0,
        data_vcto_parc : data_vcto_parc,
        parcela_liq :parcela_liq
      ]
    } else {
      MapaOrdemCronologica[chave] = [                      
        valor_documento : Numeros.arredonda(valor_documento,2),
        valor : 0,
        data_vcto_parc : data_vcto_parc,
        parcela_liq : parcela_liq
      ]
    }   
  }
}

if(listaIdsLiquidacoes.size() > 0 ){   
  for(ids in listaIdsLiquidacoes.collate(500)){
    idsLiquidacoes = ids.join(",");
    
    criteriosBusca = "entidade.id = $entidade and liquidacao.id in ($idsLiquidacoes)"
    camposBusca = "pagamento(id, numeroCadastro(numero), data, valorTotalPagamento), liquidacao(id, data, numeroCadastro(numero), empenho(exercicio(ano), processoAdministrativo(modalidade, numeroContratacaoConversao, numeroContratacao, anoContratacao, numeroProcesso), numeroCadastro(numero), despesa(organograma(organogramaPai(descricao), descricao)), recursoVinculo(recurso(id, descricao)), especificacao, credor(nome)), valor, especificacao), entidade(id)" 
    
    r = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes.busca(criterio: criteriosBusca, campos: camposBusca);
    
    for(itemPagamento in r) {
      chavePag = [
        idPag : itemPagamento.pagamento.id,
        idLiq : itemPagamento.liquidacao.id
      ]
      
      if(mapInfoPagto[chavePag]){
        mapInfoPagto[chavePag] << [
          data_liquidacao : itemPagamento.liquidacao.data.formatar('yyyy-MM-dd'),
          codigo_liquidacao : itemPagamento.liquidacao.numeroCadastro.numero,
          idLiquidacao : itemPagamento.liquidacao.id
        ]        
      }else{
        mapInfoPagto[chavePag] = [
          data_liquidacao : itemPagamento.liquidacao.data.formatar('yyyy-MM-dd'),
          codigo_liquidacao : itemPagamento.liquidacao.numeroCadastro.numero,
          idLiquidacao : itemPagamento.liquidacao.id
        ]
      }
      
      
      mod = itemPagamento.liquidacao.empenho.processoAdministrativo.modalidade?:"99";
      switch(mod.toUpperCase()){
        case "CONVITE P/ COMPRAS E SERVIÇOS": mod = "1"
        break
        case "CONVITE P/ OBRAS E SERV. ENG.": mod = "2"
        break
        case "TOMADA DE PREÇO P/ COMP. E SERV.": mod = "3"
        break
        case "TOMADA DE PREÇO": mod = "3"
        break
        case "TOMADA DE PREÇO P/ OBRAS E SERV. ENg.": mod = "4"
        break
        case "CONCORRÊNCIA P/ COMPRAS E SERV.": mod = "5"
        break
        case "CONCORRÊNCIA P/ OBRAS E SERV. ENG.": mod = "6"  
        break
        case "CONCORRÊNCIA": mod = "5"  
        break
        case "DISPENSA P/ COMPRAS E SERVIÇOS": mod = "8"
        break
        case "DISPENSA DE LICITAÇÃO": mod = "8"                           
        break
        case "INEXIGIBILIDADE": mod = "9"
        break
        case "DISPENSA P/ OBRAS E SERV. ENG.": mod = "11"
        break
        case "CONCORRÊNCIA P/ ALIENAÇÃO": mod = "12"
        break
        case "INEXIGIBILIDADE C/ PROCESSO": mod = "13"
        break
        case "CONCORRÊNCIA POR REGISTRO DE PREÇOS": mod = "15"                   
        break
        case "PREGÃO PRESENCIAL - REGISTRO DE PREÇOS": mod = "17"
        break
        case "PREGÃO ELETRÔNICO - REGISTRO DE PREÇOS": mod = "18"
        break
        case "PREGÃO ELETRÔNICO": mod = "18"
        break
        case "PREGÃO PRESENCIAL": mod = "17"
        break
        case "REGRAS INTERNACIONAIS": mod = "99"
        break
        case "REGIME DIFERENCIADO DE CONTRATAÇÃO (PRESENCIAL)": mod = "99"
        break
        case "REGIME DIFERENCIADO DE CONTRATAÇÃO (PRESENCIAL)": mod = "99"
        break
        case "OUTRAS MODALIDADES/NÃO APLICÁVEL": mod = "99"
        break
        default: mod = "99"
      }
      
      licitacao = itemPagamento.liquidacao.empenho.processoAdministrativo.numeroContratacaoConversao?:itemPagamento.liquidacao.empenho.processoAdministrativo.numeroContratacao+"/"+itemPagamento.liquidacao.empenho.processoAdministrativo.anoContratacao;              
      
      if (itemPagamento.liquidacao.empenho.processoAdministrativo.numeroProcesso == 999999){
        mod = "8"
        licitacao = "Dispensa p/ Compras e Serviços"
      }
      
      if (mod == "99") {
        continue
      }
      
      tipo = 'O'     
      codigo_empenho = itemPagamento.liquidacao.empenho.numeroCadastro.numero;
      exercicio = itemPagamento.liquidacao.empenho.exercicio.ano;
      orgao = Caracteres.esquerda(itemPagamento.liquidacao.empenho.despesa.organograma.organogramaPai.descricao,100);
      unidade = Caracteres.esquerda(itemPagamento.liquidacao.empenho.despesa.organograma.descricao,100);     
      documento = itemPagamento.pagamento.numeroCadastro.numero;
      codigo_recurso  = itemPagamento.liquidacao.empenho.recursoVinculo.recurso.id ;
      codigo_liquidacao = itemPagamento.liquidacao.numeroCadastro.numero;
      descricao_recurso = Caracteres.esquerda(itemPagamento.liquidacao.empenho.recursoVinculo.recurso.descricao,110); 	    
      data_documento = itemPagamento.pagamento.data.formatar('yyyy-MM-dd');  
      data_liquidacao = itemPagamento.liquidacao.data.formatar('yyyy-MM-dd'); 
      data_vencimento_fake = itemPagamento.liquidacao.data; 
      valor_pagamento = itemPagamento.pagamento.valorTotalPagamento;
      
      
      if (valor_pagamento <= itemPagamento.liquidacao.valor){
        valor_documento = valor_pagamento
      } else {
        valor_documento = itemPagamento.liquidacao.valor
      }
      
      historico = Caracteres.esquerda(itemPagamento.liquidacao.empenho.especificacao,2000)?:Caracteres.esquerda(itemPagamento.liquidacao.especificacao,2000);
      nome_credor = Caracteres.esquerda(itemPagamento.liquidacao.empenho.credor.nome,58);
      tipo_licitacao = mod;      
      descricao_disp_proc = '';
      categoria = '' ;
      justificativa_emliq = '';
      justificativa_liq = '';
      justificativa = '';  
      idLiquidacao = itemPagamento.liquidacao.id 
      listaIdsPagamentos << itemPagamento.pagamento.id  
      i_entidades_desktop = itemPagamento.entidade.id;
      i_entidades = entidadeTransparenciaId; 
      i_databases = databaseTransparenciaId;
      
      
      if(mapIdsLiquidacoesVencimento[idLiquidacao]){
        data_vcto_parc = mapIdsLiquidacoesVencimento[idLiquidacao].vencimento.formatar('yyyy-MM-dd');
      }else{
        data_vcto_parc = Datas.adicionaDias(data_vencimento_fake, 30).formatar('yyyy-MM-dd');
      }
      
      
      chave = [ 
        i_databases : i_databases,        
        i_entidades:i_entidades, 
        i_entidades_desktop:i_entidades_desktop,
        codigo_empenho:codigo_empenho,
        codigo_liquidacao:codigo_liquidacao,
        codigo_recurso:codigo_recurso,
        data_documento:data_documento,
        data_liquidacao:data_liquidacao,        
        descricao_disp_proc:descricao_disp_proc,
        descricao_recurso:descricao_recurso,
        documento:documento,
        historico:historico,
        licitacao:licitacao,
        nome_credor:nome_credor,        
        tipo : tipo,
        tipo_licitacao:tipo_licitacao,                
        exercicio:exercicio,
        categoria:categoria,
        orgao:orgao,
        unidade:unidade,  
        justificativa :justificativa 
      ]
      if(MapaOrdemCronologica[chave]){
        MapaOrdemCronologica[chave] << [                      
          valor_documento : Numeros.arredonda(valor_documento,2),                     
          valor: 0          
        ]
      } else {
        MapaOrdemCronologica[chave] = [
          valor: 0,
          valor_documento : Numeros.arredonda(valor_documento,2), 
          data_vcto_parc : data_vcto_parc, 
          parcela_liq : "1"          
        ]
      }  
    } 
  }
}  

if(listaIdsPagamentos.size() > 0 ){    
  for(idss in listaIdsPagamentos.collate(500)){
    idsPagamentos = idss.join(",");
    
    criteriosBusca = "anulacao.entidade.id = $entidade and pagamento.id in ($idsPagamentos)"
    camposBusca = "anulacao(entidade(id), data, valor, motivo), pagamento(empenho(numeroCadastro(numero), despesa(organograma(organogramaPai(descricao), descricao)), recursoVinculo(recurso(numero, descricao, id)), especificacao, credor(nome), processoAdministrativo(modalidade, numeroProcesso, numeroContratacaoConversao, numeroContratacao, anoContratacao), exercicio(ano)), exercicio(ano), numeroCadastro(numero), id)"
    
    r = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos.busca(criterio: criteriosBusca, campos: camposBusca);
    
    for(itemAnulacaoPagamento in r){
      
      mod = itemAnulacaoPagamento.pagamento.empenho.processoAdministrativo.modalidade?:"99";
      switch(mod.toUpperCase()){
        case "CONVITE P/ COMPRAS E SERVIÇOS": mod = "1"
        break
        case "CONVITE P/ OBRAS E SERV. ENG.": mod = "2"
        break
        case "TOMADA DE PREÇO P/ COMP. E SERV.": mod = "3"
        break
        case "TOMADA DE PREÇO": mod = "3"
        break
        case "TOMADA DE PREÇO P/ OBRAS E SERV. ENg.": mod = "4"
        break
        case "CONCORRÊNCIA P/ COMPRAS E SERV.": mod = "5"
        break
        case "CONCORRÊNCIA P/ OBRAS E SERV. ENG.": mod = "6"  
        break
        case "CONCORRÊNCIA": mod = "5"  
        break
        case "DISPENSA P/ COMPRAS E SERVIÇOS": mod = "8"
        break
        case "DISPENSA DE LICITAÇÃO": mod = "8"                           
        break
        case "INEXIGIBILIDADE": mod = "9"
        break
        case "DISPENSA P/ OBRAS E SERV. ENG.": mod = "11"
        break
        case "CONCORRÊNCIA P/ ALIENAÇÃO": mod = "12"
        break
        case "INEXIGIBILIDADE C/ PROCESSO": mod = "13"
        break
        case "CONCORRÊNCIA POR REGISTRO DE PREÇOS": mod = "15"                   
        break
        case "PREGÃO PRESENCIAL - REGISTRO DE PREÇOS": mod = "17"
        break
        case "PREGÃO ELETRÔNICO - REGISTRO DE PREÇOS": mod = "18"
        break
        case "PREGÃO ELETRÔNICO": mod = "18"
        break
        case "PREGÃO PRESENCIAL": mod = "17"
        break
        case "REGRAS INTERNACIONAIS": mod = "99"
        break
        case "REGIME DIFERENCIADO DE CONTRATAÇÃO (PRESENCIAL)": mod = "99"
        break
        case "REGIME DIFERENCIADO DE CONTRATAÇÃO (PRESENCIAL)": mod = "99"
        break
        case "OUTRAS MODALIDADES/NÃO APLICÁVEL": mod = "99"
        break
        default: mod = "99"
      }
      
      licitacao = itemAnulacaoPagamento.pagamento.empenho.processoAdministrativo.numeroContratacaoConversao?:itemAnulacaoPagamento.pagamento.empenho.processoAdministrativo.numeroContratacao+"/"+itemAnulacaoPagamento.pagamento.empenho.processoAdministrativo.anoContratacao;              
      
      if (itemAnulacaoPagamento.pagamento.empenho.processoAdministrativo.numeroProcesso == 999999){  
        mod = "8"
        licitacao = "Dispensa p/ Compras e Serviços"
      }  
      
      if (mod == "99") {
        continue
      }
      
      tipo = 'ANO'    
      codigo_empenho = itemAnulacaoPagamento.pagamento.empenho.numeroCadastro.numero;
      exercicio = itemAnulacaoPagamento.pagamento.empenho.exercicio.ano;
      orgao = Caracteres.esquerda(itemAnulacaoPagamento.pagamento.empenho.despesa.organograma.organogramaPai.descricao,100);
      unidade = Caracteres.esquerda(itemAnulacaoPagamento.pagamento.empenho.despesa.organograma.descricao,100);   
      documento = itemAnulacaoPagamento.pagamento.numeroCadastro.numero;
      codigo_recurso  = itemAnulacaoPagamento.pagamento.empenho.recursoVinculo.recurso.id;	  
      descricao_recurso = Caracteres.esquerda(itemAnulacaoPagamento.pagamento.empenho.recursoVinculo.recurso.descricao,110); 	    
      data_documento = itemAnulacaoPagamento.anulacao.data.formatar('yyyy-MM-dd');    
      valor_documento = itemAnulacaoPagamento.anulacao.valor;       
      historico = Caracteres.esquerda(itemAnulacaoPagamento.pagamento.empenho.especificacao,2000);
      nome_credor = Caracteres.esquerda(itemAnulacaoPagamento.pagamento.empenho.credor.nome,58);
      tipo_licitacao = mod;    
      descricao_disp_proc = '';
      categoria = '' ;
      justificativa_emliq = '';
      justificativa_liq = '';
      justificativa = '';
      i_entidades_desktop = itemAnulacaoPagamento.anulacao.entidade.id;
      i_entidades = entidadeTransparenciaId; 
      i_databases = databaseTransparenciaId;
      idPagamento = itemAnulacaoPagamento.pagamento.id
      
      mapInfoPagto.findAll{it -> it.key.idPag == idPagamento}.each{ k ,v ->             
        
        if(mapIdsLiquidacoesVencimento[k.idLiq]){
          data_vcto_parc = mapIdsLiquidacoesVencimento[k.idLiq].vencimento.formatar('yyyy-MM-dd');
        }else{
          data_vcto_parc = Datas.adicionaDias(data_vencimento_fake, 30).formatar('yyyy-MM-dd');
        }
        
        codigo_liquidacao = v.codigo_liquidacao;
        data_liquidacao = v.data_liquidacao;
        
        chave = [ 
          i_databases : i_databases,        
          i_entidades:i_entidades, 
          i_entidades_desktop:i_entidades_desktop,
          codigo_empenho:codigo_empenho,
          codigo_liquidacao:codigo_liquidacao,
          codigo_recurso:codigo_recurso,
          data_documento:data_documento,
          data_liquidacao:data_liquidacao,        
          descricao_disp_proc:descricao_disp_proc,
          descricao_recurso:descricao_recurso,
          documento:documento,
          historico:historico,
          licitacao:licitacao,
          nome_credor:nome_credor,        
          tipo : tipo,
          tipo_licitacao:tipo_licitacao,                
          exercicio:exercicio,
          categoria:categoria,
          orgao:orgao,
          unidade:unidade,  
          justificativa :justificativa 
        ] 
        
        if(MapaOrdemCronologica[chave]){
          MapaOrdemCronologica[chave] << [                      
            valor_documento: Numeros.arredonda(valor_documento,2)
          ]
        } else {
          MapaOrdemCronologica[chave] = [
            valor: 0,
            valor_documento : Numeros.arredonda(valor_documento,2), 
            data_vcto_parc : data_vcto_parc, 
            parcela_liq : "1"  
          ]      	
        }      
      } 
    }
  }
} 

arquivoTxt.novaLinha();

MapaOrdemCronologica = MapaOrdemCronologica.sort{a,b -> a.key.get('entidades') <=> b.key.get('entidades') ?:
  a.key.get('codigo_empenho') <=> b.key.get('codigo_empenho')?:
  a.key.get('tipo') <=> b.key.get('tipo')} 

MapaOrdemCronologica.each { k, v ->   
  if (v.valor == 0){
    valor = ""
  } else {
    valor = "'" + v.valor + "'"
  }  
  
  if (v.valor_documento == 0){
    valor_documento = ""
  } else {
    valor_documento = "'" + v.valor_documento + "'"
  }
  
  escreverArquivo([      
    "'" + k.i_databases + "'" + separador,        
    "'" + k.i_entidades + "'" + separador, 
    "'0'" + separador,
    "'" + k.codigo_empenho + "'" + separador,
    "'" + k.codigo_liquidacao + "'" + separador,
    "'" + k.codigo_recurso + "'" + separador,
    "'" + k.data_documento + "'" + separador,
    "'" + k.data_liquidacao + "'" + separador,
    "'" + v.data_vcto_parc + "'" + separador,
    k.descricao_disp_proc + separador,
    k.descricao_recurso.substituir(";","").substituir("\n","").substituir("\r","").substituir("|","").substituir("'","") + separador,
    "'" + k.documento + "'" + separador,
    "'" + k.historico.substituir(";","").substituir("\n","").substituir("\r","").substituir("|","").substituir("'","") + "'" + separador,
    "'" + k.licitacao + "'" + separador,
    k.nome_credor.substituir(";","").substituir("\n","").substituir("\r","").substituir("|","").substituir("'","") + separador,
    "'" + v.parcela_liq + "'" + separador,
    "'" + k.tipo + "'" + separador,
    "'" + k.tipo_licitacao + "'" + separador,
    valor + separador,
    valor_documento + separador,
    "'" + Datas.hoje().formatar('yyyy-MM-dd HH:mm:ss') + "'" + separador,   
    "'" + k.data_liquidacao + "'" + separador,
    "'" + k.exercicio + "'" + separador,
    k.categoria + separador,
    "'" + k.orgao.replaceAll("'", "") + "'" + separador,
    "'" + k.unidade + "'" + separador, 
    k.justificativa 
  ])
}

Resultado.arquivo(arquivoTxt);

retornar arquivoTxt;