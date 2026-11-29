utilitarios = Scripts.utilitarios_contabil_cloud.importar()
def siaficIdentificacao = utilitarios.siaficIdentificacao()

esquema = [  
  nomeEntidade: Esquema.caracter,
  entidade: Esquema.caracter,
  convenente: Esquema.caracter,
  convenio: Esquema.caracter,
  nomeConvenente: Esquema.caracter,
  numeroConvenio: Esquema.caracter,
  valorConvenio: Esquema.numero,
  valorContrapartida: Esquema.numero,
  objeto: Esquema.caracter,,
  dataAssinatura : Esquema.caracter,
  dataInicio: Esquema.caracter,
  dataTermino: Esquema.caracter,    
  numeroaditivo : Esquema.caracter,
  justificativa : Esquema.caracter,  
  classificacao: Esquema.caracter,
  tipo: Esquema.caracter,   
  somavalorConvenio: Esquema.numero,
  somavalorContrapartida: Esquema.numero,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  siaficIdentificacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

// Organiza os parâmetros recebidos;
p_exercicio     = parametros.p_exercicio.valor;
p_consolidado   = parametros.p_consolidado.selecionado.valor;
p_entidadeId    = parametros.p_entidadeId?.selecionados?.valor?:nulo;
p_periodo       = parametros.p_periodo?.selecionado?.valor?:nulo;
p_assinantes 	= parametros.p_assinantes?.selecionado?.valor?:nulo;
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

listaEntidades =[];

se(p_entidadeId) { 
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor(""); 
}

se (p_consolidado =='S') {
  percorrer(Dados.contabilidade.v1.entidades.busca(campos:"id,nome")){ e->
    listaEntidades << [e.id,
                       e.nome];
  }
}senao{
  percorrer(Dados.contabilidade.v1.entidades.busca(campos:"id,nome",criterio: "id in ($p_entidadeId)")){ e->
    listaEntidades << [e.id,
                       e.nome];
  }
}

se (p_periodo) {
  p_periodo = Numeros.numero(p_periodo);
  dataIni = Datas.data(p_exercicio, p_periodo, 1).format("yyyy-MM-dd");
  mesAux = p_periodo + 1;
  dataFin = (Datas.data(p_exercicio, mesAux, 1) - 1.dia).format("yyyy-MM-dd");  
}senao{
  dataIni = "$p_exercicio-01-01"
  dataFin = "$p_exercicio-12-31"
}

nomeConvenente = "";
numeroConvenio = "";
valorConvenio = 0.0;
valorContrapartida = 0.0;
objeto = "";
dataInicio = "";
dataTermino = "";
dataAssinatura = "";
listaConvenio = [];
listaAditivo = [];
somavalorConvenio = 0.0;
somavalorContrapartida = 0.0;
valorRepasse = 0.0;
somaConvenio = 0.0;
somaAditivo = 0.0;
somaContrapartidaConvenio = 0.0;
somaContrapartidaAditivo = 0.0;
mapaConvenio = [:];
ehConvenio = "";
idConvenio = "";

/*LISTA ASSINATURAS*/
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(p_assinantes,
                       						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)	

percorrer (listaEntidades){ entidades-> 
  
  nomeEntidade =  entidades[1];
  
  Convenios = Dados.convenio.v1.conveniosRepassados;
  camposConvenios = "id,convenente(id,nome),convenio(id,numeroConvenio,valorRepasse,valorContrapartida,valorGlobal,objeto,dataInicio,dataTermino,dataAssinatura),convenio.entidade.id"  
  criterioConvenios = "convenio.entidade.id = " +entidades[0]+ " and convenio.dataAssinatura >= $dataIni and convenio.dataAssinatura <= $dataFin";
  
  imprimir criterioConvenios;
  ordenaConvenios = "convenio.dataAssinatura asc"
  
  /*------FONTE DE ADITIVOS DE CONVÊNIOS--------*/
  aditivos = Dados.convenio.v1.conveniosAditivos;
  camposAditivos = "aditivo,convenio(id,numeroConvenio),justificativa,valorRepasse,valorContrapartida,dataAssinatura,dataTermino," +
    "tipoAditivo(classificacao,tipo),entidade.id";
  criterioAditivos = "entidade.id = " +entidades[0]+ " and dataAssinatura >= $dataIni and dataAssinatura <= $dataFin";
  ordenaAditivos = "convenio.id,convenio.numeroConvenio asc"
    
  /*---------------------------------------------*/
  
  percorrer(Convenios.busca(campos:camposConvenios,criterio: criterioConvenios,ordena:ordenaConvenios )) { c ->
    
    entidade = c.convenio.entidade.id;  
    convenio = c.id;
    convenente = c.convenente.id;
    nomeConvenente = c.convenente.nome; 
    numeroConvenio = c.convenio.numeroConvenio;
    valorConvenio = c.convenio.valorRepasse;
    valorContrapartida = c.convenio.valorContrapartida;
    objeto = c.convenio.objeto;
    dataInicio = c.convenio.dataInicio.format("yyyy-MM-dd");
    dataTermino = c.convenio.dataTermino.format("yyyy-MM-dd");
    dataAssinatura = c.convenio.dataAssinatura.format("yyyy-MM-dd");
    
    chave = [
      entidade: entidade,
      nomeEntidade: nomeEntidade,
      convenente : convenente,
      id: convenio,
      numeroConvenio: numeroConvenio
    ];
    
    se(mapaConvenio[chave]){
      mapaConvenio[chave] << [
        valorConvenio: mapaConvenio[chave].valorConvenio + valorConvenio,
        valorContrapartida: mapaConvenio[chave].valorContrapartida + valorContrapartida,
        ehConvenio: "S"
      ];    
    }senao{
      mapaConvenio[chave] = [
        nomeEntidade: nomeEntidade,
        entidade: entidade,
        convenio : convenio,
        convenente: convenente,
        valorConvenio: valorConvenio,
        valorContrapartida: valorContrapartida,
        nomeConvenente: nomeConvenente,
        numeroConvenio: numeroConvenio,
        valorConvenio: valorConvenio,
        valorContrapartida: valorContrapartida,
        objeto: objeto,
        dataAssinatura : dataAssinatura,
        dataInicio: dataInicio,
        dataTermino: dataTermino,
        ehConvenio: "S"      
      ];
    }
    
    somaConvenio = somaConvenio + valorConvenio;
    somaContrapartidaConvenio = somaContrapartidaConvenio + valorContrapartida;   
  }
  
  /*PERCORRENDO OS ADITIVOS */
  percorrer (aditivos.busca(campos: camposAditivos, criterio:criterioAditivos, ordena: ordenaAditivos)){ ad ->  
    convenio = ad.convenio.id;
    imprimir "ADITIVO: $convenio"
    
    percorrer(Convenios.busca(campos:"id,convenente(id,nome)",criterio: "id = $ad.convenio.id",ordena:ordenaConvenios )) { conv ->
      nomeConvenente = conv.convenente.nome;
      convenente = conv.convenente.id;    
      imprimir "CONVENIO: $ad.convenio.id";
      entidade = ad.entidade.id;
      numeroConvenio = ad.convenio.numeroConvenio;
      numeroaditivo = ad.aditivo;
      justificativa = ad.justificativa;
      dataTermino = ad.dataTermino.format("yyyy-MM-dd");
      dataAssinatura = ad.dataAssinatura.format("yyyy-MM-dd");
      classificacao = ad.tipoAditivo.classificacao;
      tipo = ad.tipoAditivo.tipo; 
      
      se (classificacao == "DECRESCIMO" && tipo == "VALOR"){
        valorConvenio = ad.valorRepasse*-1
        valorContrapartida = ad.valorContrapartida*-1    
      }senao{
        valorConvenio = ad.valorRepasse
        valorContrapartida = ad.valorContrapartida
      }   
      
      chave = [
        entidade: entidade,
        nomeEntidade: nomeEntidade,
        convenente : convenente,
        id: convenio,
        numeroConvenio: numeroConvenio
      ];
      
      se(mapaConvenio[chave]){
        mapaConvenio[chave] << [
          valorConvenio: mapaConvenio[chave].valorConvenio + valorConvenio,
          valorContrapartida: mapaConvenio[chave].valorContrapartida + valorContrapartida,
          ehConvenio: "N"
        ];    
      }senao{
        mapaConvenio[chave] = [          
          entidade: entidade,
          nomeEntidade: nomeEntidade,
          convenente: convenente,
          convenio : convenio,      
          numeroConvenio: numeroConvenio,
          numeroaditivo : numeroaditivo,
          justificativa : justificativa,
          valorConvenio : valorConvenio,
          valorContrapartida : valorContrapartida,
          classificacao: classificacao,
          tipo: tipo,
          dataTermino : dataTermino,
          dataAssinatura : dataAssinatura,
          ehConvenio: "N"
        ];
      }  
      
      somaAditivo = somaAditivo + valorRepasse;
      somaContrapartidaAditivo = somaContrapartidaAditivo + valorContrapartida;   
    }
  }
}

somavalorConvenio = somaConvenio + somaAditivo;
somavalorContrapartida = somaContrapartidaConvenio + somaContrapartidaAditivo; 

imprimir mapaConvenio;

mapaConvenio.each { chave, valores ->
  
  fonte.inserirLinha([
    entidade: valores.entidade,
    nomeEntidade: valores.nomeEntidade,
    convenente: valores.convenente,
    nomeConvenente: valores.nomeConvenente,
    numeroConvenio: valores.numeroConvenio,    
    valorConvenio: valores.valorConvenio,
    valorContrapartida: valores.valorContrapartida,
    objeto: valores.objeto,
    convenio: valores.convenio,
    dataAssinatura : valores.dataAssinatura,
    dataInicio: valores.dataInicio,
    dataTermino: valores.dataTermino,     
    numeroaditivo : valores.numeroaditivo,
    justificativa : valores.justificativa,    
    classificacao: valores.classificacao,
    tipo: valores.tipo,           
    ehConvenio: valores.ehConvenio,
    listaAssinaturas: listaAssinaturas,
    somavalorConvenio: somavalorConvenio,
    somavalorContrapartida: somavalorContrapartida, 
    siaficIdentificacao: siaficIdentificacao
  ]);
}

retornar fonte;