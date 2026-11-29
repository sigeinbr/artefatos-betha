/*
percorer fonte de bloqueios{
pegar os dados do bloqueio e jogar para variaveis
dotacao_inicial = buscar o saldo inicial na fonte "loa.recursosDespesas"
total_empenhos = buscar o total dos empenhos da fonte "empenhos" até a data do dia anterior ao bloqueio
total_anl_empenhos = buscar o total dos empenhos da fonte "anulacao.empenhos" até a data do dia anterior ao bloqueio
total_alteracoes = buscar o total das alterações orçamentarias da fonte "origensCreditosOrcamentariosVinculos" com situação FECHADA e data de sanção até o dia do bloqueio
total_origens = buscar o total das alterações orçamentarias da fonte "recursos.origensCreditosOrcamentarios" com situação FECHADA e data de sanção até o dia do bloqueio
total_bloqueios = buscar o total dos bloqueios da fonte "recursos.bloqueios" até a data do bloqueio com id menor que id do bloqueio
total_desbloqueios = buscar o total dos desbloqueios da fonte "recursos.desbloqueios" até a data do bloqueio com id do bloqueio menor que id do bloqueio
saldo_dotacao = dotacao_inicial - total_empenhos + total_anl_empenhos + total_alteracoes - total_origens - total_bloqueios + total_desbloqueios 
preencher a fonta dinamica
}
*/  
// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
// criando esquema
esquema = [
  numeroOrgao : Esquema.caracter,
  descricaoOrgao : Esquema.caracter,
  numeroUnidade : Esquema.caracter,
  descricaoUnidade : Esquema.caracter,
  numeroFuncional : Esquema.caracter,
  descricaoFuncional : Esquema.caracter,
  numeroProjAtiv : Esquema.caracter,
  descricaoProjAtiv : Esquema.caracter,
  numeroNaturezaDespesa : Esquema.caracter,
  descricaoNaturezaDespesa : Esquema.caracter,
  numeroRecurso : Esquema.caracter,
  descricaoRecurso : Esquema.caracter,
  numeroDespesa : Esquema.caracter,
  dataBloqueio : Esquema.data,
  finalidade : Esquema.caracter,
  valorBloqueio : Esquema.numero,
  saldoDotacao : Esquema.numero,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ]))
];


// criando fonte dinamica
fonte = Dados.dinamico.v2.novo(esquema);

/*Parametros do Relatório*/
exercicio 		= parametros.p_exercicio.valor;
exercicio 		= Dados.contabilidade.v1.loa.busca(criterio: "id = $exercicio", campos: "exercicio.ano", primeiro:true).exercicio?.ano?:0;

entidade  		= parametros.p_entidade.valor; 
despesa 		= parametros.despesa.valor;
recurso 		= parametros.recurso?.valor?:"";
data 			= parametros.data.valor;
dataFormatada 	= data.formatar('yyyy-MM-dd');
assinatura		= parametros.assinatura?.selecionado?.valor?:0;

ehValido = true;

/*
CRIANDO A CHAMADA DE BLOQUEIOS
*/
se(ehValido){
  
  
  //BLOQUEIOS
  fonteBloqueios = Dados.contabilidade.v1.recursos.bloqueios;  
  camposBloqueios  = "bloqueio.entidade(id, nome), bloqueio.exercicio.ano";
  camposBloqueios += ", bloqueio(id, valor, data, tipo, finalidade)";
  camposBloqueios += ", bloqueio.despesa.natureza(numero, descricao)";
  camposBloqueios += ", bloqueio.despesa(id, metaFinanceira)";
  camposBloqueios += ", bloqueio.despesa.programa(numero, descricao)";
  camposBloqueios += ", bloqueio.despesa.acao(numero, descricao)";
  camposBloqueios += ", bloqueio.despesa.organograma(numero, descricao)";
  camposBloqueios += ", bloqueio.despesa.organograma.organogramaPai(numero, descricao)";
  camposBloqueios += ", bloqueio.despesa.funcao(numero, descricao)";
  camposBloqueios += ", bloqueio.despesa.subfuncao(numero, descricao)";
  camposBloqueios += ", recursoVinculo(valor, recurso(id, numero, descricao, tipo))";
  camposBloqueios += ", bloqueio.despesa.numero";
  criterioBloqueios = "bloqueio.estadoCadastro.estado = 'PRONTO' and bloqueio.despesa.numero = $despesa and bloqueio.entidade.id = $entidade and bloqueio.exercicio.ano = $exercicio and bloqueio.data = $dataFormatada";
  se(recurso != ""){
    criterioBloqueios += " and recursoVinculo.recurso.numero = $recurso";
  }
  
  fonteBloqueios   = fonteBloqueios.busca(campos: camposBloqueios, criterio: criterioBloqueios);
  
  // PRIMEIRO BLOCO DE INFORMAÇÕES - DOTAÇÃO
  numeroOrgao 				= "";
  descricaoOrgao   			= "";
  numeroUnidade    			= "";
  descricaoUnidade 			= "";
  numeroFuncional  			= "";
  descricaoFuncional 		= "";
  numeroProjAtiv     		= "";
  descricaoProjAtiv  		= "";
  numeroNaturezaDespesa    	= "";
  descricaoNaturezaDespesa 	= "";
  numeroRecurso    			= "";
  descricaoRecurso 			= "";
  numeroDespesa			  = "";
  dataBloqueio            = "";
  finalidade 			  = "";
  valorBloqueio           = 0.0;
  valorDotacaoAtualizada  = 0.0;
  
  // pegando os parametros orçamentários do exercicio
 
  configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);
  
  // pegando os ids das configurações do exercicio retornada pelo componente anterior
  idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
    idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
      idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
        
        // pegando as formatações das mascaras de configurações do sistema
        marcaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
  marcaraOrganograma 	 = utilitarios.formatacaoMascara(idOrganograma);
  marcaraRecurso         = utilitarios.formatacaoMascara(idRecurso);
  
  // fonte de assinaturas
  fonteAssinaturas    = Dados.contabilidade.v1.assinatura;
  camposAssinatura    = "grupoConfiguracaoAssinatura(id,descricao),assinante(id,nome,cpfFormatado,funcao,complemento)"
  criteriosAssinantes = "entidade.id = $entidade and grupoConfiguracaoAssinatura.id = $assinatura";
  ordenacaoAssinatura = "assinante.ordem asc"
  fonteAssinaturas    = fonteAssinaturas.busca(campos:camposAssinatura, criterio: criteriosAssinantes, ordenacao: ordenacaoAssinatura);
  listaAssinaturas    = [] 
  nome                = "";
  cpf                 = "";
  funcao              = "";
  complemento         = "";
  
  // lista de assinantes
  percorrer(fonteAssinaturas){ assinatura ->         
    nome = assinatura.assinante.nome;
    cpf =  assinatura.assinante.cpfFormatado;
    funcao = assinatura.assinante.funcao;
    complemento =  assinatura.assinante.complemento;  	
    listaAssinaturas << [
      nome: assinatura.assinante.nome,
      cpf: assinatura.assinante.cpfFormatado,
      funcao: assinatura.assinante.funcao, 
      complemento: assinatura.assinante.complemento
    ];
  }
  
  
  percorrer(fonteBloqueios){ bloqueios -> 
    //INICIO SALDO DOTACAO
    fonteSaldo = Dados.contabilidade.v1.loa.recursosDespesas;
    campos = "despesa.numero, detalhe.valor";
    criterio = "despesa.entidade.id = $entidade and exercicio.ano = $exercicio and ";
    criterio += "despesa.numero = $despesa";
    
    fonteSaldo = fonteSaldo.busca(campos: campos, criterio: criterio);
    dotacao_inicial = 0.0;    
    percorrer(fonteSaldo){ despesas ->
      dotacao_inicial += despesas.detalhe.valor;
      imprimir "saldo aqui -> $dotacao_inicial"
    }
    imprimir "dotacao_inicial: $dotacao_inicial";
    
    //TOTAL EMPENHADO
    fonteSaldo = Dados.contabilidade.v1.empenhos;
    campos = "numeroCadastro.numero, valor";
    criterio = "entidade.id = $entidade and exercicio.ano = $exercicio and data < $dataFormatada and despesa.numero = $despesa and recursoVinculo.recurso.numero = $bloqueios.recursoVinculo.recurso.numero and numeroCadastro.numero is not null";
    fonteSaldo = fonteSaldo.busca(campos: campos, criterio: criterio);
    total_empenhos = 0.0;
    percorrer(fonteSaldo){ empenhos ->
      total_empenhos += empenhos.valor;
      imprimir "numero empenho: $empenhos.numeroCadastro.numero; valor Empenho: $empenhos.valor;";
    }
    imprimir "total empenhos: $total_empenhos";
    
    //TOTAL ANULACAO EMPENHO
    fonteSaldo = Dados.contabilidade.v1.anulacoes.empenhos;
    campos = "anulacao.valor, numeroCadastro.numero";
    criterio = "empenho.entidade.id = $entidade and empenho.exercicio.ano = $exercicio and anulacao.data <= $dataFormatada and empenho.despesa.numero = $despesa and empenho.recursoVinculo.recurso.numero = $bloqueios.recursoVinculo.recurso.numero";
    fonteSaldo = fonteSaldo.busca(campos: campos, criterio: criterio);
    total_anl_empenhos = 0.0;
    percorrer(fonteSaldo){ empenhos ->
      total_anl_empenhos += empenhos.anulacao.valor;
      imprimir "numero anl empenho: $empenhos.numeroCadastro.numero; valor anulacao Empenho: $empenhos.anulacao.valor; ";
    }
    imprimir "total anl empenhos: $total_anl_empenhos";
    
    // ALTERAÇÕES
    fonteSaldo = Dados.contabilidade.v1.recursos.creditosOrcamentarios;
    campos = "recursoVinculo.valor, creditoOrcamentario.dataSancao, creditoOrcamentario.situacao, creditoOrcamentario.id";
    criterio = "creditoOrcamentario.despesa.entidade.id = $entidade and creditoOrcamentario.exercicio.ano = $exercicio and ";
    criterio += "creditoOrcamentario.despesa.numero = $despesa and recursoVinculo.recurso.numero = $bloqueios.recursoVinculo.recurso.numero"
    fonteSaldo = fonteSaldo.busca(campos: campos, criterio: criterio);
    total_alteracoes = 0.0;  
    percorrer(fonteSaldo){ alteracao ->
      situacao = Dados.contabilidade.v1.creditoPropostaOrcamentaria.busca(criterio: "creditoOrcamentario.id = $alteracao.creditoOrcamentario.id", campos: "propostaOrcamentaria.situacao", primeiro:true).propostaOrcamentaria?.situacao?:"";
      imprimir "Alteração: $alteracao;"
      se(alteracao.creditoOrcamentario.dataSancao <= data && situacao == "SANCIONADA"){
        total_alteracoes += alteracao.recursoVinculo.valor;
      }
    }
    imprimir "total alteracoes: $total_alteracoes";
    
    //ORIGENS
    fonteSaldo = Dados.contabilidade.v1.recursos.origensCreditosOrcamentarios;
    campos = "recursoVinculo.valor, origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao, origemCreditoOrcamentarioVinculo.creditoOrcamentario.situacao";
    criterio = "origemCreditoOrcamentarioVinculo.despesa.entidade.id = $entidade and origemCreditoOrcamentarioVinculo.despesa.loa.exercicio.ano = $exercicio and ";
    criterio += "origemCreditoOrcamentarioVinculo.despesa.numero = $despesa and recursoVinculo.recurso.numero = $bloqueios.recursoVinculo.recurso.numero"
    fonteSaldo = fonteSaldo.busca(campos: campos, criterio: criterio);
    total_origens = 0.0;
    percorrer(fonteSaldo){ origens ->
      situacao = Dados.contabilidade.v1.creditoPropostaOrcamentaria.busca(criterio: "creditoOrcamentario.id = $origens.origemCreditoOrcamentarioVinculo.creditoOrcamentario.id", campos: "propostaOrcamentaria.situacao", primeiro:true).propostaOrcamentaria?.situacao?:"";
      imprimir "origens: $origens;"
      se(origens.origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao <= data && situacao == "SANCIONADA"){
        total_origens += origens.recursoVinculo.valor;
      }
      
    }
    imprimir "total origens: $total_origens";
    
    //BLOQUEIOS PARA PEGAR PELO ID
    fonteSaldo = Dados.contabilidade.v1.recursos.bloqueios;
    campos = "bloqueio.id, recursoVinculo.valor, bloqueio.data";
    criterio = "bloqueio.estadoCadastro.estado = 'PRONTO' and bloqueio.despesa.numero = $despesa and bloqueio.entidade.id = $entidade and bloqueio.exercicio.ano = $exercicio and bloqueio.data <= $dataFormatada and bloqueio.id < $bloqueios.bloqueio.id and recursoVinculo.recurso.id = $bloqueios.recursoVinculo.recurso.id";
    fonteSaldo = fonteSaldo.busca(campos: campos, criterio: criterio);
    total_bloqueios = 0.0;    
    percorrer(fonteSaldo){ blq ->
      total_bloqueios += blq.recursoVinculo.valor;
      imprimir "IDBLOQ: $blq.bloqueio.id; VALOR BLOQUEIO: $blq.recursoVinculo.valor;";
    }
    imprimir "total bloqueio: $total_bloqueios;";
    
    //DESBLOQUEIOS PARA PEGAR PELO ID
    fonteSaldo = Dados.contabilidade.v1.recursos.desbloqueios;
    campos = "desbloqueio.id, recursoVinculo.valor, desbloqueio.data";
    criterio = "desbloqueio.estadoCadastro.estado = 'PRONTO' and desbloqueio.bloqueio.despesa.numero = $despesa and desbloqueio.entidade.id = $entidade and desbloqueio.exercicio.ano = $exercicio and desbloqueio.data <= $dataFormatada and desbloqueio.bloqueio.id != $bloqueios.bloqueio.id and recursoVinculo.recurso.id = $bloqueios.recursoVinculo.recurso.id";
    fonteSaldo = fonteSaldo.busca(campos: campos, criterio: criterio);
    total_desbloqueios = 0.0;   
    percorrer(fonteSaldo){ blq ->
      total_desbloqueios += blq.recursoVinculo.valor;
      imprimir "id desbloqueio: $blq.desbloqueio.id; valor desbloqueio: $blq.recursoVinculo.valor;";
    }
    imprimir "total desbloqueio: $total_desbloqueios;";
    
    saldoDotacao = dotacao_inicial - total_empenhos + total_anl_empenhos + total_alteracoes - total_origens - total_bloqueios + total_desbloqueios
    imprimir "Saldo dotação: $saldoDotacao";
    
    
    // PRIMEIRO BLOCO DE INFORMAÇÕES
    numeroOrgao              = utilitarios.formatarCampo(marcaraOrganograma,bloqueios.bloqueio.despesa.organograma.organogramaPai.numero);
    descricaoOrgao           = bloqueios.bloqueio.despesa.organograma.organogramaPai.descricao.maiusculo;
    numeroUnidade            = utilitarios.formatarCampo(marcaraOrganograma,bloqueios.bloqueio.despesa.organograma.numero);
    descricaoUnidade         = bloqueios.bloqueio.despesa.organograma.descricao.maiusculo;
    numeroFuncional          = bloqueios.bloqueio.despesa.funcao.numero + "."  + bloqueios.bloqueio.despesa.subfuncao.numero + "." + bloqueios.bloqueio.despesa.programa.numero;
    descricaoFuncional       = bloqueios.bloqueio.despesa.programa.descricao;
    numeroProjAtiv           = bloqueios.bloqueio.despesa.acao.numero;
    descricaoProjAtiv        = bloqueios.bloqueio.despesa.acao.descricao.maiusculo;
    numeroNaturezaDespesa    = utilitarios.formatarCampo(marcaraNaturezaDespesa,bloqueios.bloqueio.despesa.natureza.numero);
    descricaoNaturezaDespesa = bloqueios.bloqueio.despesa.natureza.descricao.maiusculo;
    numeroRecurso            = utilitarios.formatarCampo(marcaraRecurso,bloqueios.recursoVinculo.recurso.numero);
    descricaoRecurso         = bloqueios.recursoVinculo.recurso.descricao.maiusculo;
    
    // SEGUNDO BLOCO DE INFORMAÇÕES
    numeroDespesa			= bloqueios.bloqueio.despesa.numero;
    dataBloqueio            = bloqueios.bloqueio.data;
    finalidade   		    = bloqueios.bloqueio.finalidade;
    valorBloqueio           = Numeros.arredonda(bloqueios.recursoVinculo.valor,2);
    
    fonte.inserirLinha([
      numeroOrgao : numeroOrgao,
      descricaoOrgao : descricaoOrgao,
      numeroUnidade : numeroUnidade,
      descricaoUnidade : descricaoUnidade,
      numeroFuncional : numeroFuncional,
      descricaoFuncional : descricaoFuncional,
      numeroProjAtiv : numeroProjAtiv,
      descricaoProjAtiv : descricaoProjAtiv,
      numeroNaturezaDespesa : numeroNaturezaDespesa,
      descricaoNaturezaDespesa : descricaoNaturezaDespesa,
      numeroRecurso : numeroRecurso,
      descricaoRecurso : descricaoRecurso,
      numeroDespesa : numeroDespesa,
      dataBloqueio : dataBloqueio,
      finalidade : finalidade,
      valorBloqueio : valorBloqueio,
      saldoDotacao : saldoDotacao,
      listaAssinaturas : listaAssinaturas,
    ]);
  }
}
retornar fonte

