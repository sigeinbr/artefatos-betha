// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();

// array de assinturas
listaAssinaturas = [];
// funcao para criação da assintura
geraAssinatura = { codigoAssinatura ->
    listaAssinaturas = []
    // verifica se temos assintura no parâmetro
    if (codigoAssinatura != null){
        criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $codigoAssinatura";
    }else{
        criteriosAssinantes = "grupoConfiguracaoAssinatura.id = 0";
    }
//  imprimir "criteriosAssinantes : " + criteriosAssinantes
    // acessa fonte de assintura
    camposAssinantes    = "assinante(nome, cpfFormatado, funcao, complemento)";
    ordenacaoAssinantes = "assinante.ordem asc";
    assinantes = Dados.contabilidade
            .v1
            .assinatura
            .busca(criterio: criteriosAssinantes,
                    campos: camposAssinantes,
                    ordenacao: ordenacaoAssinantes);

    for(a in assinantes) {
        listaAssinaturas << [
                nome: a.assinante.nome,
                cpf: a.assinante.cpfFormatado,
                funcao: a.assinante.funcao,
                complemento: a.assinante.complemento
        ];
    }
//  imprimir "listaAssinaturas 1 : " + listaAssinaturas
    return listaAssinaturas
}

//DEFININDO A ESTRUTURA DA FONTE DINAMICA, ESSES CAMPOS IRÃO COMPOR AS FIELDS DO JRXML
esquema = [
  idEntidade: Esquema.caracter,
  nomeEntidade: Esquema.caracter,
  idLiq: Esquema.caracter,
  numeroLiq: Esquema.caracter,
  dataLiq: Esquema.caracter,
  valorLiq: Esquema.numero,
  valorAnlLiq: Esquema.numero,
  valorRetLiq: Esquema.numero,
  valorSaldo: Esquema.numero,
  numeroEmp: Esquema.caracter,
  numeroRec: Esquema.caracter,
  numeroFuncao: Esquema.caracter,
  numeroSubfuncao: Esquema.caracter,
  numeroPrograma: Esquema.caracter,
  numeroAcao: Esquema.caracter,
  numeroDespesa: Esquema.caracter,
  numeroNaturezaDesp: Esquema.caracter,
  nomeCredor: Esquema.caracter,
  idCredor: Esquema.caracter,
  especificacao: Esquema.caracter,
  numeroOrgao: Esquema.caracter,
  numeroUnidade: Esquema.caracter,
  anoEmp:  Esquema.inteiro,
  periodo: Esquema.caracter,
  listaAssinaturas: Esquema.lista(
                Esquema.objeto([
                        nome: Esquema.caracter,
                        cpf: Esquema.caracter,
                        funcao: Esquema.caracter,
                        complemento: Esquema.caracter
                ]))
];

fonte = Dados.dinamico.v2.novo(esquema);

//parametros
dataIni = parametros.dataIni.valor;
dataFim = parametros.dataFim.valor;
exercicioEmp = parametros.exercicioEmp.valor;
consolidado = parametros.consolidado.selecionado.valor;
entidade = parametros.entidade?.valor?:nulo;
numerosLiq = parametros.numerosLiq?.selecionados?.valor?:nulo;
especificacao = parametros.consolidado.selecionado.valor;
despesa = parametros.despesa?.valor?:nulo;
recurso = parametros.recurso?.selecionados?.valor?:nulo;
credor = parametros.credor?.valor?:nulo;
natureza = parametros.natureza?.valor?:nulo;
organograma = parametros.organograma?.selecionados.valor?:nulo;
funcao = parametros.funcao?.selecionados?.valor?:nulo;
subfuncao = parametros.subfuncao?.selecionados?.valor?:nulo;
programa = parametros.programa?.selecionados?.valor?:nulo;
acao = parametros.acao?.selecionados?.valor?:nulo;
marcador = parametros.marcador?.selecionados?.valor?:nulo;

exercicio = Numeros.numero(parametros.dataFim.valor.format("yyyy"));
// assinatura
codigoAssinatura = parametros.assinatura?.valor?:null;
imprimir "codigoAssinatura : $codigoAssinatura"

listaAssinaturas = geraAssinatura(codigoAssinatura)  // chama função que gera a assintura dos relatórios
imprimir "Assinaturas : " + listaAssinaturas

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

//montando dados para executar o filtro do organograma corretamente
idOrganograma = idOrganograma.id;
if(organograma){
	organograma = organograma.sort{it}
}
organograma_aux = ""

// Adiciona filtros obrigatórios
periodoIni = Datas.formatar(dataIni,'dd/MM/yyyy')
periodoFim = Datas.formatar(dataFim,'dd/MM/yyyy')
periodo = ("Período de " + (periodoIni) + " a " + (periodoFim));

dataIni = dataIni.format("yyyy-MM-dd");
dataFim = dataFim.format("yyyy-MM-dd");

criterioLiquidacoes = "empenho.exercicio.ano = $exercicioEmp and data >= $dataIni and data <= $dataFim";

// Adiciona filtros adicionais
if(entidade) { 
  entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor("");
  criterioLiquidacoes += " and entidade.id in ($entidade)";
}

if(numerosLiq){
  numerosLiq = utilitarios.numeracaoDocumentosLotes(numerosLiq);
  criterioLiquidacoes += " and $numerosLiq";
}

if(credor) { 
  credor = ("" + credor).expressao(~/[\[\]]/).substituirPor("");
  criterioLiquidacoes += " and (empenho.credor.id in ($credor) or empenho.precatorio.credor.id in ($credor) or empenho.divida.credor.id in ($credor))";
}

if(despesa) { 
despesa = ("" + despesa).expressao(~/[\[\]]/).substituirPor("");
  criterioLiquidacoes += " and empenho.despesa.numero in ($despesa)";
}

if(recurso) { 
recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("");
  criterioLiquidacoes += " and empenho.recursoVinculo.recurso.id in ($recurso)";
}

if(natureza) { 
natureza = natureza.dividir(~/,/);
  criterioLiquidacoes += " and (";
  percorrer(natureza) {
    se(indice == 0){
      criterioLiquidacoes += "empenho.despesa.natureza.numero like '$item%'"; 
    } senao {
      criterioLiquidacoes +=" or empenho.despesa.natureza.numero like '$item%'"; 
    }    
  }
  criterioLiquidacoes += ")";
}

if(organograma) { 
  criterioLiquidacoes += " and (";
  percorrer (organograma){
  if(organograma_aux != ""){organograma_aux += ","}
    organograma_aux += "'$item'"
  }
  
  fonteConfigOrganograma = Dados.contabilidade.v1.organogramas;
  camposConfigOrganograma = "configuracao.id,nivel,numero,descricao,numeroFormatado,numeroFormatadoReduzido";
  criterioConfigOrganograma = "configuracao.id = $idOrganograma and numero in ($organograma_aux)"    
  
  //percorre a fonte de organogramas para identificar o numero formatado 
  percorrer(fonteConfigOrganograma.busca(campos:camposConfigOrganograma,criterio:criterioConfigOrganograma,ordenacao:"numero asc")){ configOrganograma ->
    percorrer(organograma){
      if(configOrganograma.numero == item){
        numOrganograma = configOrganograma.numeroFormatadoReduzido;
        o =  Caracteres.substituir(numOrganograma,".", "");
        if(indice == 0){
          criterioLiquidacoes += "empenho.despesa.organograma.numero like '$o%'"; 
        } else {
          criterioLiquidacoes +=" or empenho.despesa.organograma.numero like '$o%'"; 
        }  
        parar();
      }
    }
  }
  criterioLiquidacoes += ")";
}

se(funcao) {
  funcao = ("" + funcao).expressao(~/[\[\]]/).substituirPor("");
  criterioLiquidacoes += " and empenho.despesa.funcao.id in ($funcao)";  
  imprimir "criterioLiquidacoes::: $criterioLiquidacoes";
}


if(subfuncao) { 
subfuncao = ("" + subfuncao).expressao(~/[\[\]]/).substituirPor("");
  criterioLiquidacoes += " and empenho.despesa.subfuncao.id in ($subfuncao)";
}


if(programa) { 
programa = ("" + programa).expressao(~/[\[\]]/).substituirPor("");
  criterioLiquidacoes += " and empenho.despesa.programa.id in ($programa)";
}


if(acao) { 
acao = ("" + acao).expressao(~/[\[\]]/).substituirPor("");
  criterioLiquidacoes += " and empenho.despesa.acao.id in ($acao)";
}
/*
if(marcador) { 
marcador = ("" + marcador).expressao(~/[\[\]]/).substituirPor("");
  criterioLiquidacoes += " and empenho.marcadores in ($marcador)";
}*/


valorLiq = 0;
valorAnlLiq = 0;
valorRetLiq = 0;
valorSaldo = 0;
idCredor = 0;
nomeCredor = "";
mapaLiquidacoes = [:];
mapaAnulacaoLiq = [:];
mapaAnlRetencoes = [:]; 
mapaRetencoes = [:];
valorAnulado = 0;
valorAnlRet = 0;
valorRetencao = 0;


//BUSCA ANULACOES DAS LIQUIDACOES
  fonteAnulacao = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
  criterioAnulacao = "liquidacao.empenho.exercicio.ano = $exercicioEmp and liquidacao.data >= $dataIni and liquidacao.data <= $dataFim";

  if(entidade) { 
    entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor("");
    criterioAnulacao += " and liquidacao.entidade.id in ($entidade)";
  }

  percorrer(fonteAnulacao.busca(campos:"id, liquidacao.id, anulacao.valor", criterio: criterioAnulacao)){anulacaoLiq ->
        
    idAnulacao = anulacaoLiq.id;
    idLiqAnulacao = anulacaoLiq.liquidacao.id;
    valorAnulado = anulacaoLiq.anulacao.valor;
    
    //Criação do Mapa com valor da Retenção por Id do pagamento
    chaveAnulacaoLiq = [
      idLiqAnulacao: idLiqAnulacao
    ];
    
    if(mapaAnulacaoLiq[chaveAnulacaoLiq]){
      mapaAnulacaoLiq[chaveAnulacaoLiq] = [
        valorAnulado: mapaAnulacaoLiq[chaveAnulacaoLiq].valorAnulado + valorAnulado
      ];
    }else{
      mapaAnulacaoLiq[chaveAnulacaoLiq] = [
        valorAnulado: valorAnulado
      ]
    }
  } // FIM BUSCA ANULACOES DAS LIQUIDACOES


 //BUSCA VALOR DAS RETENÇÕES NA LIQUIDAÇÃO
  retencoes = Dados.contabilidade.v1.retencoes.liquidacoes;
  camposRetencoes = "retencaoVinculo.valor, liquidacao.id";
  criterioRetencoes = "liquidacao.empenho.exercicio.ano = $exercicioEmp and liquidacao.data >= $dataIni and liquidacao.data <= $dataFim";

  if(entidade) { 
    entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor("");
    criterioRetencoes += " and liquidacao.entidade.id in ($entidade)";
  }
 
  percorrer(retencoes.busca(campos:camposRetencoes,criterio:criterioRetencoes)){retencoes ->
    //imprimir "retencoesLiquidacao ::::::::::::::::::: $retencoesLiquidacao";
    
    liquidacaoID  = retencoes.liquidacao.id;
    valorRetencao	= retencoes.retencaoVinculo.valor;
   
    
    //BUSCA ANULACOES DA RETENÇÃO DA LIQUIDACAO
    percorrer(Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes.busca(campos:"retencaoVinculo.valor,anulacao.liquidacao.id")){anulacaoRet ->
      if (anulacaoRet.anulacao.liquidacao.id == liquidacaoID){
        //imprimir "anulacaoRet ::::::::::::::::::: $anulacaoRet";
        valorAnlRet = 0;
        idLiqAnulacao = anulacaoRet.anulacao.liquidacao.id;
        valorAnlRet = anulacaoRet.retencaoVinculo.valor;
        
        valorRetencao = valorRetencao - valorAnlRet
      }
    }
    
    //Criação do Mapa com valor da Retenção por Id do pagamento
    chaveRetencoes = [
      idLiqAnulacao: liquidacaoID
    ];
    
    if(mapaRetencoes[chaveRetencoes]){
      mapaRetencoes[chaveRetencoes] << [
        valorRetencao: mapaRetencoes[chaveRetencoes].valorRetencao + valorRetencao
      ];
    }else{
      mapaRetencoes[chaveRetencoes] = [
        valorRetencao: valorRetencao
      ]
    }
  }//FIM BUSCA RETENÇÕES NA LIQUIDAÇÃO
  

//BUSCA LIQUIDACOES
fonteLiquidacoes = Dados.contabilidade.v1.liquidacoesEmpenhos;
camposLiquidacoes = "entidade(id,nome),empenho.exercicio.ano,numeroCadastro.numero, id, data, valor, empenho.numero,especificacao,";
camposLiquidacoes += "empenho.despesa.natureza.numero, empenho.despesa(id,numero), empenho.recursoVinculo.recurso(id,numero),";
camposLiquidacoes += "empenho.identificador, empenho.credor(id,nome), empenho.diaria.credor(id,nome),empenho.precatorio.credor(id,nome),empenho.divida.credor(id,nome),";
camposLiquidacoes += "empenho.despesa.funcao(id,numero), empenho.despesa.subfuncao(id,numero), empenho.despesa.organograma(id,numero),";
camposLiquidacoes += "empenho.despesa.programa(id,numero), empenho.despesa.acao(id,numero), empenho.marcadores,estadoCadastro(estado, pronto, prontoOuEmConversao)";
criterioLiquidacoes += " and estadoCadastro.estado in ('PRONTO','EM_CONVERSAO')"
ordenacaoliquidacoes = "entidade.id asc, data asc, numeroCadastro.numero asc";

percorrer(fonteLiquidacoes.busca(campos:camposLiquidacoes,criterio:criterioLiquidacoes, ordenacao: ordenacaoliquidacoes)){liquidacao ->
  //imprimir "liquidacao:::::::::::: $liquidacao"
  
  valorAnulado = 0;
valorAnlRet = 0;
valorRetencao = 0;
  
  idEntidade = liquidacao.entidade.id;
  nomeEntidade = liquidacao.entidade.nome;
  idLiq = liquidacao.id;
  numeroLiq = liquidacao.numeroCadastro.numero;
  dataLiq = liquidacao.data;
  dataLiq = Datas.formatar(dataLiq,'dd/MM/yyyy')
  valorLiq = liquidacao.valor;
  numeroEmp = liquidacao.empenho.numero;
  numeroRec =  utilitarios.formatarCampo(marcaraRecurso,liquidacao.empenho.recursoVinculo.recurso.numero);
  numeroFuncao = liquidacao.empenho.despesa.funcao.numero;
  numeroSubfuncao = liquidacao.empenho.despesa.subfuncao.numero;
  numeroPrograma = liquidacao.empenho.despesa.programa.numero;
  numeroAcao = liquidacao.empenho.despesa.acao.numero;
  numeroDespesa = liquidacao.empenho.despesa.numero;
  numeroNaturezaDesp = utilitarios.formatarCampo(marcaraNaturezaDespesa,liquidacao.empenho.despesa.natureza.numero);
  numeroOrgao = utilitarios.formatarCampo(marcaraOrganograma,liquidacao.empenho.despesa.organograma.numero);
  anoEmp = liquidacao.empenho.exercicio.ano;
  especificacao = liquidacao.especificacao;
	
  if(liquidacao.empenho.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO"]){
    idCredor = liquidacao.empenho.credor.id;  
    nomeCredor = liquidacao.empenho.credor.nome;
  }else{
    if(liquidacao.empenho.identificador in ["DIARIA"]){
      idCredor = liquidacao.empenho.diaria.credor.id;
      nomeCredor = liquidacao.empenho.diaria.credor.nome;
    }else{
      if(liquidacao.empenho.identificador in ["PRECATORIO"]){
        idCredor = liquidacao.empenho.precatorio.credor.id;
        nomeCredor = liquidacao.empenho.precatorio.credor.nome;
      }else{
        if(liquidacao.empenho.identificador in ["DIVIDA"]){
          idCredor = liquidacao.empenho.divida.credor.id;
          nomeCredor = liquidacao.empenho.divida.credor.nome;
        }
      }
    }
  }
  
  //IDENTIFICA VALOR DA ANULACAO DA LIQUIDAÇÃO
  chaveAnulacaoLiq = [
    idLiqAnulacao: idLiq
  ];
  
  se(mapaAnulacaoLiq[chaveAnulacaoLiq]){
    valorAnlLiq = mapaAnulacaoLiq[chaveAnulacaoLiq].valorAnulado
  }
  
  //IDENTIFICA VALOR DA RETENÇÃO DA LIQUIDAÇÃO
  chaveRetencoes = [
    idLiqAnulacao: idLiq
  ];
  
  se(mapaRetencoes[chaveRetencoes]){
    valorRetLiq = mapaRetencoes[chaveRetencoes].valorRetencao
  }
    
  valorSaldo = valorLiq - valorRetLiq - valorAnlLiq;
  
  existeMarcador = "false";
  // pega marcador da despesa
  marcadorEmp = liquidacao.empenho.marcadores?:"";
  // se não tiver marcador 
    se(marcadorEmp == "" && marcador != nulo){
      continuar();
    }senao{
      se(marcadorEmp != "" && marcador != nulo){
        percorrer(marcador){ item2 ->
          se(marcadorEmp.expressao(~/$item2/).encontrouPadrao() == true){
            existeMarcador = "true"; parar();
          }    
        }
      }
    }
  
  fonte.inserirLinha([
      idEntidade: idEntidade,
      nomeEntidade: nomeEntidade,
      idLiq: idLiq,
      numeroLiq: numeroLiq,
      dataLiq: dataLiq,
      valorLiq: valorLiq,
      valorAnlLiq: valorAnlLiq,
      valorRetLiq: valorRetLiq,
      valorSaldo: valorSaldo,
      numeroEmp: numeroEmp,
      numeroRec: numeroRec,
      numeroFuncao: numeroFuncao,
      numeroSubfuncao: numeroSubfuncao,
      numeroPrograma: numeroPrograma,
      numeroAcao: numeroAcao,
      numeroDespesa: numeroDespesa,
      numeroNaturezaDesp: numeroNaturezaDesp,
      idCredor: idCredor,
      nomeCredor: nomeCredor,
      numeroOrgao: numeroOrgao,
      anoEmp: anoEmp,
      especificacao: especificacao,
      periodo: periodo,
      listaAssinaturas: listaAssinaturas
    ]);
  
  	  valorAnlLiq = 0.0;
      valorAnlRet = 0.0;
      valorRetLiq = 0.0;
      valorSaldo = 0.0;
  	  valorRetencao = 0.0;
  
} // FIM BUSCA LIQUIDAÇÕES
 
retornar fonte;