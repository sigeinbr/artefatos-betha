// EDITADO POR pedro.correa EM 04/04/2025 COM BASE NO TICKET 43976 PARA ADICIONAR O CAMPO DE PROCESSO

utilitarios = Scripts.utilitarios_contabil_cloud.importar();

// Parâmentros//
entidade = parametros.entidade?.selecionados?:"";
data_ini = parametros.data_ini.valor;
data_fim = parametros.data_fim.valor;
tipo =  parametros.tipo?.selecionado.valor?:"";
tipo2 =  parametros.tipo?.selecionado.descricao?:"";

/*MONTAR ESQUEMA*/
esquema = [
  data :  Esquema.caracter,
  numero : Esquema.numero,
  credor : Esquema.caracter,
  valor : Esquema.numero,
  numeroAtoJuridicoTCE : Esquema.caracter,
  codigoTipoAtoJuridico :  Esquema.caracter,
  justAtoJuridico :  Esquema.caracter,
  numeroInstrumentoPrevTCE : Esquema.caracter,
  codigoTipoInstrumentoPrev :  Esquema.caracter,
  justInstrumentoPrevio : Esquema.caracter,
  tipo2 :  Esquema.caracter,
  processo : Esquema.caracter
]

entidade = (""+entidade).expressao(~/[\[\]]/).substituirPor("")
fonte = Dados.dinamico.v2.novo(esquema);

// FONTES
fonteEmpenhos = Dados.contabilidade.v1.empenhos;
fonteContratos = Dados.contratos.v1.contratacoes; 
fonteProcAdmin = Dados.compras.v1.processosAdministrativos;

camposEmpenhos = "despesa.natureza.numero,valor,identificador,entidade(nome, id), credor(nome), data, numero, camposAdicionais(padrao(numeroInstrumentoPrevTCE, tipo_justif_licitacao, justAtoJuridico, tipo_justif_contrato, justInstrumentoPrevio, codigoTipoAtoJuridico, codigoTipoInstrumentoPrev, numeroAtoJuridicoTCE, ano_processo_desp, processo_desp))"
filtroEmpenhos = "entidade.id = $entidade"
dadosEmpenhos = fonteEmpenhos.busca(criterio:filtroEmpenhos, campos:camposEmpenhos, ordenacao:"numeroCadastro.numero asc")
dadosEmpenhos = dadosEmpenhos.findAll{s -> (s.data >= data_ini && s.data <= data_fim) && s.identificador in ['CONTRATO','PROCESSO','CREDOR'] }.sort{it.numero}
dadosEmpenhos = dadosEmpenhos.findAll{ s -> !(s.despesa.natureza.numero.subTexto(4,2) in [
  "01","03","04","06","07","08","10","11","12","13","14","15","16","17","18","19","20","21","22","23","24","25","26","27","28","29","41","42","43",
  "45","46","47","48","49","53","54","55","56","57","58","59","65","70","71","72","73","74","75","76","77","81","91","93","94","95","96","97","98"
]) }

mapaEmpenho = [:]

percorrer (dadosEmpenhos) {v ->
  // Verificando se existe número e tipo de ato jurídico no contrato vinculado
  cpfCnpj = v.credor.credorFisica.pessoaFisica?.cpf?:v.credor.credorJuridica.pessoaJuridica?.cnpj?:""
  criterioContratos = "numeroProcesso = $v.processoAdministrativo.numeroProcesso and anoProcesso = $v.processoAdministrativo.anoProcesso and fornecedor.pessoa.cpfCnpj = '$cpfCnpj' and entidade.id = $entidade"
  camposContratos = "camposAdicionais(padrao(codigoTipoAtoJuridico, numeroAtoJuridicoTCE))"
  dadosContratos = fonteContratos.busca(criterio: criterioContratos, campos: camposContratos, primeiro: true)
  
  NumeroAtoJuridicoTCE = dadosContratos.camposAdicionais?.padrao?.numeroAtoJuridicoTCE?:v.camposAdicionais?.padrao?.numeroAtoJuridicoTCE?:""
  CodigoTipoAtoJuridico = dadosContratos.camposAdicionais?.padrao?.codigoTipoAtoJuridico?.descricao?:v.camposAdicionais?.padrao?.codigoTipoAtoJuridico?.descricao?:""
  codigoAto = dadosContratos.camposAdicionais?.padrao?.codigoTipoAtoJuridico?.valor?:v.camposAdicionais?.padrao?.codigoTipoAtoJuridico?.valor?:""
  
  
  // Verificando se existe número e tipo do instrumento previo
  criterioProcAdmin = "numeroProcesso = $v.processoAdministrativo.numeroProcesso and parametroExercicio.exercicio = $v.processoAdministrativo.anoProcesso and entidade.id = $entidade"
  camposProcAdmin = "camposAdicionais(padrao(codigoTipoInstrumentoPrev, numeroInstrumentoPrevTCE))"
  dadosProcAdmin = fonteProcAdmin.busca(criterio: criterioProcAdmin, campos: camposProcAdmin, primeiro: true)
  
  NumeroInstrumentoTCE = dadosProcAdmin.camposAdicionais?.padrao?.numeroInstrumentoPrevTCE?:v.camposAdicionais?.padrao?.numeroInstrumentoPrevTCE?:""
  CodigoTipoInstrumentoPrevio = dadosProcAdmin.camposAdicionais?.padrao?.codigoTipoInstrumentoPrev?.descricao?:v.camposAdicionais?.padrao?.codigoTipoInstrumentoPrev?.descricao?:""
  códigoInstr = dadosProcAdmin.camposAdicionais?.padrao?.codigoTipoInstrumentoPrev?.valor?:v.camposAdicionais?.padrao?.codigoTipoInstrumentoPrev?.valor?:""
  
  chave = [emp:v.numero,
           entidade:v.entidade.id]
  
  if ((códigoInstr != "99" && códigoInstr != "" ) && tipo == "2" ){
    se(!mapaEmpenho[chave]){
      mapaEmpenho[chave] = [  
        data : v.data.formatar("dd/MM/yyyy"),
        numero : v.numero,
        credor : v.credor.nome,
        valor : v.valor,
        numeroAtoJuridicoTCE : NumeroAtoJuridicoTCE,//v.camposAdicionais?.padrao?.numeroAtoJuridicoTCE?:"",
        codigoTipoAtoJuridico : CodigoTipoAtoJuridico,//v.camposAdicionais?.padrao?.codigoTipoAtoJuridico?.descricao?:"",
        justAtoJuridico :  v.camposAdicionais?.padrao?.justAtoJuridico?.descricao?:"",
        numeroInstrumentoPrevTCE : NumeroInstrumentoTCE,//v.camposAdicionais?.padrao?.numeroInstrumentoPrevTCE?:"",
        codigoTipoInstrumentoPrev :  CodigoTipoInstrumentoPrevio,//v.camposAdicionais?.padrao?.codigoTipoInstrumentoPrev?.descricao?:"",
        justInstrumentoPrevio : v.camposAdicionais?.padrao?.justInstrumentoPrevio?.descricao?:"",
        processo : (v.camposAdicionais?.padrao?.processo_desp?:"")+"/"+(v.camposAdicionais?.padrao?.ano_processo_desp?:"")
      ]
    }senao{
      mapaEmpenho[chave].valor += v.valor
    }
  }
  if((codigoAto != "99" && codigoAto != "") && tipo == "1"){
    se(!mapaEmpenho[chave]){
      mapaEmpenho[chave] = [  
        data : v.data.formatar("dd/MM/yyyy"),
        numero : v.numero,
        credor : v.credor.nome,
        valor : v.valor,
        numeroAtoJuridicoTCE : NumeroAtoJuridicoTCE,//v.camposAdicionais?.padrao?.numeroAtoJuridicoTCE?:"",
        codigoTipoAtoJuridico : CodigoTipoAtoJuridico,//v.camposAdicionais?.padrao?.codigoTipoAtoJuridico?.descricao?:"",
        justAtoJuridico :  v.camposAdicionais?.padrao?.justAtoJuridico?.descricao?:"",
        numeroInstrumentoPrevTCE : NumeroInstrumentoTCE,//v.camposAdicionais?.padrao?.numeroInstrumentoPrevTCE?:"",
        codigoTipoInstrumentoPrev :  CodigoTipoInstrumentoPrevio,//v.camposAdicionais?.padrao?.codigoTipoInstrumentoPrev?.descricao?:"",
        justInstrumentoPrevio : v.camposAdicionais?.padrao?.justInstrumentoPrevio?.descricao?:"",
        processo : (v.camposAdicionais?.padrao?.processo_desp?:"")+"/"+(v.camposAdicionais?.padrao?.ano_processo_desp?:"")
      ]
    }senao{
      mapaEmpenho[chave].valor += v.valor
    }
  }
  if(tipo == "3"){
    se(!mapaEmpenho[chave]){
      mapaEmpenho[chave] = [  
        data : v.data.formatar("dd/MM/yyyy"),
        numero : v.numero,
        credor : v.credor.nome,
        valor : v.valor,
        numeroAtoJuridicoTCE : NumeroAtoJuridicoTCE,//v.camposAdicionais?.padrao?.numeroAtoJuridicoTCE?:"",
        codigoTipoAtoJuridico : CodigoTipoAtoJuridico,//v.camposAdicionais?.padrao?.codigoTipoAtoJuridico?.descricao?:"",
        justAtoJuridico :  v.camposAdicionais?.padrao?.justAtoJuridico?.descricao?:"",
        numeroInstrumentoPrevTCE : NumeroInstrumentoTCE,//v.camposAdicionais?.padrao?.numeroInstrumentoPrevTCE?:"",
        codigoTipoInstrumentoPrev :  CodigoTipoInstrumentoPrevio,//v.camposAdicionais?.padrao?.codigoTipoInstrumentoPrev?.descricao?:"",
        justInstrumentoPrevio : v.camposAdicionais?.padrao?.justInstrumentoPrevio?.descricao?:"",
        processo : (v.camposAdicionais?.padrao?.processo_desp?:"")+"/"+(v.camposAdicionais?.padrao?.ano_processo_desp?:"")
      ]
    }senao{
      mapaEmpenho[chave].valor += v.valor
    }
  }
}


imprimir "mapaEmpenho"
mapaEmpenho.each{k,v ->
  imprimir "$k -> $v"
  
  fonte.inserirLinha([  
    data : v.data,
    numero : v.numero,
    credor : v.credor,
    valor : v.valor,
    numeroAtoJuridicoTCE : v.numeroAtoJuridicoTCE,
    codigoTipoAtoJuridico : v.codigoTipoAtoJuridico,
    justAtoJuridico :  v.justAtoJuridico,
    numeroInstrumentoPrevTCE : v.numeroInstrumentoPrevTCE,
    codigoTipoInstrumentoPrev :  v.codigoTipoInstrumentoPrev,
    justInstrumentoPrevio : v.justInstrumentoPrevio,
    tipo2: tipo2,
    processo: v.processo
  ]);
}

retornar fonte;