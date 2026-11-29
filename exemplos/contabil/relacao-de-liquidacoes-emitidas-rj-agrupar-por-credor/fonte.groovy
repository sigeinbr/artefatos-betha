/*25-02-2019 - correção dos valores pagos e retidos vindo zerados. CI-60662. Neemias
01/03/2019 - Alteração nos filtros, filtrar por empenho.exercicio.ano - José Vitor
01/04/2019 - Adicionado filtro por tipo de liquidação todas/paga/a pagar - Gabriel/CI-62286
09/04/2019 - Corrigido ordenação do agrupador - Gabriel
10/04/2019 - Correção no Filtro de Credor/Ano Empenho - José Vitor
16/04/2019 - Correção no Filtro de Recurso - José Vitor
26/04/2019 - Remoção da Obrigatoriedade do Parametro Entidade - José Vitor
09/08/2019 - Alterado o nº processo do empenho para o da liquidação - Gabriel/CI-67895
*/
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
esquema = [
  nomeEntidade : Esquema.caracter,
  numeroLiquidacao : Esquema.caracter,
  dataEmissao : Esquema.data,
  numeroEmpenho : Esquema.caracter,
  nomeCredor : Esquema.caracter,
  dotacao : Esquema.caracter,
  numeroProcesso : Esquema.caracter,
  
  valorEmitido : Esquema.numero,
  valorAnulado : Esquema.numero,
  valorLiquidado : Esquema.numero,
  valorRetido : Esquema.numero,
  valorPago : Esquema.numero,
  valorAPagar : Esquema.numero,
  
  agrupador : Esquema.numero
]
fonte = Dados.dinamico.v2.novo(esquema);

/*PARAMETROS*/
data_ini = parametros.data_ini.valor;
exercicio = data_ini.formatar("yyyy");
data_ini = data_ini.formatar("yyyy-MM-dd");
data_fim = parametros.data_fim.valor;
data_fim = data_fim.formatar("yyyy-MM-dd");
p_recurso = parametros.recurso?.valor?:"";
p_entidade = parametros.entidade?.valor?:"";
p_numero = parametros.numero?.valor?:"";
p_numero_empenho = parametros.numero_empenho?.valor?:"";
p_ano_empenho = parametros.ano_empenho?.valor?:"";
p_despesa = parametros.despesa?.valor?:"";
p_programa = parametros.programa?.valor?:"";
p_acao = parametros.acao?.valor?:"";

p_credor = parametros.credor?.valor?:"";
p_elemento = parametros.elementos?.selecionados?.valor?:"";
p_funcao = parametros.funcao?.valor?:"";
p_subfuncao = parametros.subfuncao?.valor?:"";
p_organograma = parametros.organograma?.valor?:"";
p_processo = parametros.processo?.valor?:"";
p_ano_processo = parametros.ano_processo?.valor?:0;
p_agruparProcesso  = parametros.agruparProcesso.selecionado.valor;
p_tipoLiq   = parametros.p_tipoLiq?.valor?:nulo;
p_identificador = parametros.p_identificador.selecionados.valor;


p_recurso = (""+p_recurso).expressao(~/[,]/).substituirPor("', '")
imprimir "Recursos: $p_recurso";
p_entidade = (""+p_entidade).expressao(~/[\[\]]/).substituirPor("")
p_numero = (""+p_numero).expressao(~/[\[\]]/).substituirPor("")
p_numero_empenho = (""+p_numero_empenho).expressao(~/[\[\]]/).substituirPor("")
p_ano_empenho = (""+p_ano_empenho).expressao(~/[\[\]]/).substituirPor("")
p_despesa = (""+p_despesa).expressao(~/[\[\]]/).substituirPor("")
p_programa = (""+p_programa).expressao(~/[\[\]]/).substituirPor("")
p_acao = (""+p_acao).expressao(~/[\[\]]/).substituirPor("")
p_credor =("" + p_credor).expressao(~/[\[\]]/).substituirPor("")
//p_elemento = (""+p_elemento).expressao(~/[\[\]]/).substituirPor("")
p_funcao = (""+p_funcao).expressao(~/[\[\]]/).substituirPor("")
p_subfuncao = (""+p_subfuncao).expressao(~/[\[\]]/).substituirPor("")
p_organograma = (""+p_organograma).expressao(~/[\[\]]/).substituirPor("")
//p_processo = (""+p_processo).expressao(~/[\[\]]/).substituirPor("")

se(p_elemento != ""){ 
  elementoBusca = ""
  
  percorrer(p_elemento){
    se(elementoBusca != ""){elementoBusca += " or "}
    elementoBusca += "empenho.natureza.numero like '$item%'"
  }
  imprimir elementoBusca
}

se(p_elemento != ""){ 
  elementoBuscaLiq = ""
  
  percorrer(p_elemento){
    se(elementoBuscaLiq != ""){elementoBuscaLiq += " or "}
    elementoBuscaLiq += "liquidacao.empenho.natureza.numero like '$item%'"
  }
  imprimir elementoBuscaLiq
}


/*FORMATACOES UTILITARIOS*/
ano = ("" +data_fim).esquerda(4);
configuracoesOrcamentarias = utilitarios.configuracoesCloud(ano);
idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
  idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
    
    mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

/*BUSCAR DA FONTE*/

fonteLiqEmpenhos = Dados.contabilidade.v1.liquidacoesEmpenhos;

camposLiqEmp  = "id, data, valor, numeroCadastro.numero, entidade.nome, exercicio.ano, "
camposLiqEmp += "empenho(id, tipo, identificador, numeroCadastro.numero, valor, exercicio.ano, credor.id, credor.nome, natureza(id, numero, tipo)), "
camposLiqEmp += "empenho.despesa(id, numero, tipo, programa(id, numero), acao(id, numero)), "
camposLiqEmp += "empenho.despesa(organograma(numero, descricao), funcao(id, numero)), "
camposLiqEmp += "empenho.despesa(subfuncao(id, numero, descricao), natureza(id, numero)), "
camposLiqEmp += "empenho.precatorio.credor.nome, empenho.divida.credor.nome, empenho.diaria.credor.nome, "
camposLiqEmp += "empenho.recursoVinculo.id, empenho.recursoVinculo.recurso.numero,";
camposLiqEmp += "camposAdicionais.padrao.ano_processo_desp, camposAdicionais.padrao.processo_desp, ";
camposLiqEmp += "empenho.camposAdicionais.padrao.ano_processo_desp, empenho.camposAdicionais.padrao.processo_desp";

criterioLiqEmp = "data >= $data_ini and data <= $data_fim and numeroCadastro.numero > 0 and empenho.identificador in ('${p_identificador.join("', '")}') ";

se(p_recurso != ""){ criterioLiqEmp += "and empenho.recursoVinculo.recurso.numero in ('$p_recurso') "; }
se(p_entidade != ""){ criterioLiqEmp += "and entidade.id in ($p_entidade) "; }
se(p_numero != ""){ criterioLiqEmp += "and numeroCadastro.numero in ($p_numero) "; }
se(p_numero_empenho != ""){ criterioLiqEmp += "and empenho.numeroCadastro.numero in ($p_numero_empenho) "; }
se(p_ano_empenho != ""){ criterioLiqEmp += "and empenho.exercicio.ano in ($p_ano_empenho) "; }
se(p_despesa != ""){ criterioLiqEmp += "and empenho.despesa.numero in ($p_despesa) ";}
se(p_programa != ""){ criterioLiqEmp += "and empenho.despesa.programa.id in ($p_programa) "; }
se(p_acao != ""){ criterioLiqEmp += "and empenho.despesa.acao.id in ($p_acao) "; }
se(p_credor != ""){ criterioLiqEmp += "and empenho.credor.id in ($p_credor) "; }
se(p_elemento != ""){ criterioLiqEmp += "and ("+elementoBusca+") "; }
se(p_funcao != ""){ criterioLiqEmp += "and empenho.despesa.funcao.id in ($p_funcao) "; }
se(p_subfuncao != ""){ criterioLiqEmp += "and empenho.despesa.subfuncao.id in ($p_subfuncao) "; }
se(p_organograma != ""){ criterioLiqEmp += "and empenho.despesa.organograma.numero in ($p_organograma) "; }

imprimir "Filtros: $criterioLiqEmp";

ordenacaoLiqEmp = "entidade.id, data, numeroCadastro.numero";

fonteLiqEmpenhos = fonteLiqEmpenhos.busca(campos: camposLiqEmp, criterio: criterioLiqEmp, ordenacao: ordenacaoLiqEmp);

mapaLiqEmp = [:];
percorrer(fonteLiqEmpenhos){ l ->
  /*FORMATACAO DOTACAO*/
  organograma = utilitarios.formatarCampo(mascaraOrganograma, (""+l.empenho.despesa.organograma.numero));
  natureza = "0.0.00.00.00.00.00.00";
  se((""+l.empenho.natureza.numero).tamanho > 0){
    natureza = (""+l.empenho.natureza.numero);
    natureza = Caracteres.subTexto(natureza,0,1) + "." + 
      Caracteres.subTexto(natureza,1,1) + "." + 
      Caracteres.subTexto(natureza,2,2) + "." + 
      Caracteres.subTexto(natureza,4,2) + "." + 
      Caracteres.subTexto(natureza,6,2) + "." + 
      Caracteres.subTexto(natureza,8,2) + "." + 
      Caracteres.subTexto(natureza,10,2) + "." + 
      Caracteres.subTexto(natureza,12,2)
  }
  recurso = utilitarios.formatarCampo(mascaraRecurso,(""+l.empenho.recursoVinculo.recurso.numero));
  
  funcao = ("00"+l.empenho.despesa.funcao.numero).direita(2);
  subfuncao = ("000" + l.empenho.despesa.subfuncao.numero).direita(3);
  programa = ("0000"+l.empenho.despesa.programa.numero).direita(4);
  acao= (""+l.empenho.despesa.acao.numero).subTexto(0,1) + "." + (""+l.empenho.despesa.acao.numero).subTexto(1,3);
  
  numeroDotacao = "$l.empenho.despesa.numero-$organograma.$funcao.$subfuncao.$programa.$acao.$natureza.$recurso"
  imprimir "Empenho: $l.empenho.numeroCadastro.numero, Dotação: $numeroDotacao";
  /*FIM FORMATACAO DA DOTACAO - RETORNO: numeroDotacao*/
  ano_processo = l.camposAdicionais?.padrao?.ano_processo_desp?:l.empenho.camposAdicionais?.padrao?.ano_processo_desp?:"";
  numero_processo = l.camposAdicionais?.padrao?.processo_desp?:l.empenho.camposAdicionais?.padrao?.processo_desp?:"";
  imprimir "$numero_processo/$ano_processo"
  
  emitido = l.valor;
  chaveLiqEmp = [
    id : l.id
  ]
  
  /*FILTRO PARA O DADO ADICIONAL NUMERO_PROCESSO/ANO_PROCESSO*/
  valido = 1;
  se((""+p_processo).expressao(~/[\[\]]/).substituirPor("") != ""){
    percorrer(p_processo){
      se((""+p_ano_processo) == (""+ano_processo)){
        imprimir "AnoProcesso: $ano_processo; Numero processo: $numero_processo; Numero processo da lista: $item"
        se( (""+numero_processo) == (""+item) ){
          valido = 0;
          imprimir "validar = true; $numero_processo;"
        }
      }
    }
    se(valido == 1){
      imprimir "continuando processo -> $numero_processo" 
      continuar();
    }
  }
  
  imprimir "Processo adicionado -> $numero_processo"
  mapaLiqEmp[chaveLiqEmp] = [
    nomeEntidade : l.entidade.nome,
    numeroLiquidacao : l.numeroCadastro.numero + "/" + l.exercicio.ano,
    dataEmissao : l.data,
    numeroEmpenho : l.empenho.numeroCadastro.numero + "/" + l.empenho.exercicio.ano,
    idCredor : l.empenho.credor.id,
    nomeCredor : l.empenho.credor.nome,
    dotacao : numeroDotacao,
    numeroProcesso : numero_processo + "/" + ano_processo,
    numero_processo : numero_processo,
    ano_processo : ano_processo,
    
    valorEmitido : emitido,
    valorAnulado : 0.0, /*FONTE DE ANULACAO*/
    valorLiquidado : 0.0,/*VAI FICAR NO PERCORRER DO MAPA = EMITIDO - ANULADO*/
    valorRetido : 0.0, /*FONTE DE RETENCAO*/
    valorPago : 0.0, // FONTE PAGAMENTOSVINCULOSLIQUIDACOES 
    valorAPagar : 0.0 // APAGAR = LIQUIDADO - RETIDO - PAGO - VAI FICAR NO PERCORRER DO MAPA
  ]
  imprimir "OK"
}

//Anulação de empenhos
anula_empenhos = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
camposFonteAnEmp = "liquidacao.id, anulacao.valor";
criterioFonteAnEmp = "liquidacao.data >= $data_ini and liquidacao.data <= $data_fim "//and liquidacao.empenho.exercicio.ano = $exercicio ";

se(p_recurso != ""){ criterioFonteAnEmp += "and liquidacao.empenho.recursoVinculo.recurso.numero in ('$p_recurso') "; }
se(p_entidade != ""){ criterioFonteAnEmp += "and liquidacao.entidade.id in ($p_entidade) "; }
se(p_numero != ""){ criterioFonteAnEmp += "and liquidacao.numeroCadastro.numero in ($p_numero) "; }
se(p_ano_empenho != ""){ criterioFonteAnEmp += "and liquidacao.empenho.exercicio.ano in ($p_ano_empenho) "; }
se(p_numero_empenho != ""){ criterioFonteAnEmp += "and liquidacao.empenho.numeroCadastro.numero in ($p_numero_empenho) "; }
se(p_despesa != ""){ criterioFonteAnEmp += "and liquidacao.empenho.despesa.numero in ($p_despesa) ";}
se(p_programa != ""){ criterioFonteAnEmp += "and liquidacao.empenho.despesa.programa.id in ($p_programa) "; }
se(p_acao != ""){ criterioFonteAnEmp += "and liquidacao.empenho.despesa.acao.id in ($p_acao) "; }
se(p_credor != ""){ criterioFonteAnEmp += "and liquidacao.empenho.credor.id in ($p_credor) "; }
se(p_elemento != ""){ criterioFonteAnEmp += "and ("+elementoBuscaLiq+") "; }
se(p_funcao != ""){ criterioFonteAnEmp += "and liquidacao.empenho.despesa.funcao.id in ($p_funcao) "; }
se(p_subfuncao != ""){ criterioFonteAnEmp += "and liquidacao.empenho.despesa.subfuncao.id in ($p_subfuncao) "; }
se(p_organograma != ""){ criterioFonteAnEmp += "and liquidacao.empenho.despesa.organograma.numero in ($p_organograma) "; }
imprimir "Filtros: $criterioFonteAnEmp";

// PERCORRENDO ANULAÇÕES DE EMPENHOS
percorrer(anula_empenhos.busca(campos:camposFonteAnEmp, criterio:criterioFonteAnEmp)){ anula_empenhos ->
  chaveAnEmp = [
    id : anula_empenhos.liquidacao.id
  ]
  se(mapaLiqEmp[chaveAnEmp]){
    mapaLiqEmp[chaveAnEmp].valorAnulado += Numeros.arredonda(anula_empenhos.anulacao.valor,2);
  }
  imprimir "anulacao: anula_empenhos.anulacao.valor" 
}  
// fim anula empenho

/*RETENCOES DAS LIQUIDACOES*/
retencoes_liquidacoes = Dados.contabilidade.v1.retencoes.liquidacoes;
camposRetencoes = "liquidacao.id, liquidacao.data, retencaoVinculo.valor";
criterioRetencoes = "liquidacao.data >= $data_ini and liquidacao.data <= $data_fim "//and liquidacao.empenho.exercicio.ano = $exercicio ";

se(p_recurso != ""){ criterioRetencoes += "and liquidacao.empenho.recursoVinculo.recurso.numero in ('$p_recurso') "; }
se(p_entidade != ""){ criterioRetencoes += "and liquidacao.entidade.id in ($p_entidade) "; }
se(p_numero != ""){ criterioRetencoes += "and liquidacao.numeroCadastro.numero in ($p_numero) "; }
se(p_ano_empenho != ""){ criterioRetencoes += "and liquidacao.empenho.exercicio.ano in ($p_ano_empenho) "; }
se(p_numero_empenho != ""){ criterioRetencoes += "and liquidacao.empenho.numeroCadastro.numero in ($p_numero_empenho) "; }
se(p_despesa != ""){ criterioRetencoes += "and liquidacao.empenho.despesa.numero in ($p_despesa) ";}
se(p_programa != ""){ criterioRetencoes += "and liquidacao.empenho.despesa.programa.id in ($p_programa) "; }
se(p_acao != ""){ criterioRetencoes += "and liquidacao.empenho.despesa.acao.id in ($p_acao) "; }
se(p_credor != ""){ criterioRetencoes += "and liquidacao.empenho.credor.id in ($p_credor) "; }
se(p_elemento != ""){ criterioRetencoes += "and ("+elementoBuscaLiq+") "; }
se(p_funcao != ""){ criterioRetencoes += "and liquidacao.empenho.despesa.funcao.id in ($p_funcao) "; }
se(p_subfuncao != ""){ criterioRetencoes += "and liquidacao.empenho.despesa.subfuncao.id in ($p_subfuncao) "; }
se(p_organograma != ""){ criterioRetencoes += "and liquidacao.empenho.despesa.organograma.numero in ($p_organograma) "; }
imprimir "Filtros: $criterioRetencoes";

percorrer(retencoes_liquidacoes.busca( campos: camposRetencoes, criterio: criterioRetencoes)) { retencoes ->
  chaveRetencoes = [
    id : retencoes.liquidacao.id
  ]
  se(mapaLiqEmp[chaveRetencoes]){
    mapaLiqEmp[chaveRetencoes].valorRetido += Numeros.arredonda(retencoes.retencaoVinculo.valor,2);
  }
  imprimir "retencao: $retencoes.retencaoVinculo.valor" 
}

/*PAGAMENTOS DAS LIQUIDACOES*/
pagamentos_liquidacoes = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
camposPag = "liquidacao.id, liquidacao.data, liquidacao.numeroCadastro.numero, valor";// pagamento.valorTotalPagamento,
criterioPag = "liquidacao.data >= $data_ini and liquidacao.data <= $data_fim "//and liquidacao.empenho.exercicio.ano = $exercicio ";

se(p_recurso != ""){ criterioPag += "and liquidacao.empenho.recursoVinculo.recurso.numero in ('$p_recurso') "; }
se(p_entidade != ""){ criterioPag += "and liquidacao.entidade.id in ($p_entidade) "; }
se(p_numero != ""){ criterioPag += "and liquidacao.numeroCadastro.numero in ($p_numero) "; }
se(p_ano_empenho != ""){ criterioPag += "and liquidacao.empenho.exercicio.ano in ($p_ano_empenho) "; }
se(p_numero_empenho != ""){ criterioPag += "and liquidacao.empenho.numeroCadastro.numero in ($p_numero_empenho) "; }
se(p_despesa != ""){ criterioPag += "and liquidacao.empenho.despesa.numero in ($p_despesa) ";}
se(p_programa != ""){ criterioPag += "and liquidacao.empenho.despesa.programa.id in ($p_programa) "; }
se(p_acao != ""){ criterioPag += "and liquidacao.empenho.despesa.acao.id in ($p_acao) "; }
se(p_credor != ""){ criterioPag += "and liquidacao.empenho.credor.id in ($p_credor) "; }
se(p_elemento != ""){ criterioPag += "and ("+elementoBuscaLiq+") "; }
se(p_funcao != ""){ criterioPag += "and liquidacao.empenho.despesa.funcao.id in ($p_funcao) "; }
se(p_subfuncao != ""){ criterioPag += "and liquidacao.empenho.despesa.subfuncao.id in ($p_subfuncao) "; }
se(p_organograma != ""){ criterioPag += "and liquidacao.empenho.despesa.organograma.numero in ($p_organograma) "; }
imprimir "Filtros: $criterioPag";

percorrer(pagamentos_liquidacoes.busca(campos:camposPag, criterio: criterioPag)) { pagamentos ->
  chavePagamentos = [
    id : pagamentos.liquidacao.id
  ]
  se(mapaLiqEmp[chavePagamentos]){
    mapaLiqEmp[chavePagamentos].valorPago += Numeros.arredonda(pagamentos.valor,2);
    imprimir "liquidacao id: $pagamentos.liquidacao.id";
  }
  imprimir "Liquidacao $pagamentos.liquidacao.numeroCadastro.numero valor pago $pagamentos.valor" 
}
imprimir "agrupadores"
imprimir mapaLiqEmp;
mapaLiqEmp.each(){ k,v ->
  liquidado = v.valorEmitido - v.valorAnulado;
  aPagar = liquidado - v.valorRetido - v.valorPago;
  dataTemp = v.dataEmissao.formatar("yyyy-MM-dd");
  dataEmissaoFormatada = dataTemp.expressao(~/[\-]/).substituirPor("");
  //gruptemp = ""+utilitarios.completarComZeros(4-(Caracteres.tamanho(""+v.numero_processo)))+v.numero_processo;
  //imprimir "gruptemp - $gruptemp"
  //agrupador = p_agruparProcesso == 'S' ? Numeros.numero((""+ano_processo)+(""+gruptemp)) : Numeros.numero(dataEmissaoFormatada);
  agrupador = p_agruparProcesso == 'S' ? v.idCredor : Numeros.numero(dataEmissaoFormatada); 
  
  se(p_tipoLiq=="TD"){
    fonte.inserirLinha([
      nomeEntidade : v.nomeEntidade,
      numeroLiquidacao : v.numeroLiquidacao,
      dataEmissao : v.dataEmissao,
      numeroEmpenho : v.numeroEmpenho,
      nomeCredor : v.nomeCredor,
      dotacao : v.dotacao,
      numeroProcesso : v.numeroProcesso,
      
      valorEmitido : v.valorEmitido,
      valorAnulado : v.valorAnulado,
      valorLiquidado : liquidado,
      valorRetido : v.valorRetido,
      valorPago : v.valorPago,
      valorAPagar : aPagar,
      
      agrupador : agrupador
    ])
  }
  se(p_tipoLiq=="AP"&& aPagar>0){
    fonte.inserirLinha([
      nomeEntidade : v.nomeEntidade,
      numeroLiquidacao : v.numeroLiquidacao,
      dataEmissao : v.dataEmissao,
      numeroEmpenho : v.numeroEmpenho,
      nomeCredor : v.nomeCredor,
      dotacao : v.dotacao,
      numeroProcesso : v.numeroProcesso,
      
      valorEmitido : v.valorEmitido,
      valorAnulado : v.valorAnulado,
      valorLiquidado : liquidado,
      valorRetido : v.valorRetido,
      valorPago : v.valorPago,
      valorAPagar : aPagar,
      
      agrupador : agrupador
    ])
  }
  se(p_tipoLiq=="PG"&& aPagar==0){
    fonte.inserirLinha([
      nomeEntidade : v.nomeEntidade,
      numeroLiquidacao : v.numeroLiquidacao,
      dataEmissao : v.dataEmissao,
      numeroEmpenho : v.numeroEmpenho,
      nomeCredor : v.nomeCredor,
      dotacao : v.dotacao,
      numeroProcesso : v.numeroProcesso,
      
      valorEmitido : v.valorEmitido,
      valorAnulado : v.valorAnulado,
      valorLiquidado : liquidado,
      valorRetido : v.valorRetido,
      valorPago : v.valorPago,
      valorAPagar : aPagar,
      
      agrupador : agrupador
    ])
  }
}


retornar fonte;
