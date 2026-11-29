utilitarios = Scripts.utilitarios_contabil_cloud.importar()
def siaficIdentificacao = utilitarios.siaficIdentificacao()

esquema = [  
  nomeEntidade: Esquema.caracter,
  entidade: Esquema.caracter,
  convenio: Esquema.caracter,
  numeroConvenio: Esquema.caracter,  
  numeroaditivo : Esquema.caracter,
  ehCorrente: Esquema.caracter,
  valorArrecadacaoPeriodo: Esquema.numero,
  valorArrecadacaoAtePeriodo: Esquema.numero,
  nomeConcedente: Esquema.caracter,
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

se(p_entidadeId) { 
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor(""); 
}

listaEntidades =[];

se ((p_consolidado =='S') || ((p_consolidado =='N') && (p_entidadeId == nulo))) {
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

numeroConvenio = "";
mapaConvenio = [:];
idConvenio = "";
valorArrecadacaoPeriodo = 0.0;
valorArrecadacaoAtePeriodo = 0.0;
nomeConvenente = "";

criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(p_assinantes,
                      						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)	

percorrer (listaEntidades){ entidades-> 
  
  Arrecadacao = Dados.contabilidade.v1.receitas.arrecadacoesOrcamentarias;
  camposArrecadacao = "entidade(id,nome),valor,arrecadacao.data,receitaOrcamentaria.natureza.numero,convenio(id,numeroConvenio,objeto,convenioId),convenio.aditivo.aditivoId"
  criterioArrecadacao = "entidade.id = " +entidades[0]+ " and exercicio.ano = $p_exercicio and arrecadacao.data <= $dataFin and (convenio.convenioId is not null or convenio.aditivo.aditivoId is not null)";
  
  /*PERCORRENDO A ARRECADACAO*/  
  percorrer (Arrecadacao.busca(campos: camposArrecadacao,criterio:criterioArrecadacao)){arrecad ->
    
    data = arrecad.arrecadacao.data.format("yyyy-MM-dd");
    
    se (data >= dataIni && data <= dataFin){
      valorArrecadacaoPeriodo = arrecad.valor;
    }senao{
      valorArrecacaoPeriodo = 0.0;
    }      
    
    se (data <= dataFin){
      valorArrecadacaoAtePeriodo = arrecad.valor;
    }senao{
      valorArrecadacaoAtePeriodo = 0.0;
    }    
    
    
    idConvenio = arrecad.convenio.convenioId;
    numeroReceita = arrecad.receitaOrcamentaria.natureza.numero;
    numeroConvenio = arrecad.convenio.numeroConvenio;
    idAditivo = arrecad.convenio.aditivo.aditivoId;
    
    se (numeroReceita.subTexto(0,1) == "1")  {
      ehCorrente = 'S'
    }senao{
      ehCorrente = 'N'
    }    
    
    /*PERCORRENDO CONVENIOS RECEBIDOS*/
    Convenios = Dados.convenio.v1.conveniosRecebidos;
    camposConvenios = "id,convenio.id,concedente(id,nome)"; 
    
    percorrer(Convenios.busca(campos:camposConvenios, criterio: "convenio.id = $idConvenio")) { conv ->
      id = conv.id;
      idConvenioRepassado = conv.convenio.id;
      nomeConcedente = conv.concedente.nome;
      concedente = conv.concedente.id;    
      //imprimir "CONVENENTE: >> $id >> $idConvenioRepassado >> $nomeConcedente >> $concedente"
      
      se (!idAditivo){
      
      chave = [
        nomeConcedente: nomeConcedente,
        ehCorrente: ehCorrente,
        numeroReceita :numeroReceita,
        numeroConvenio: numeroConvenio       
      ];
        
        se(mapaConvenio[chave]){
          mapaConvenio[chave] << [
            valorArrecadacaoPeriodo: mapaConvenio[chave].valorArrecadacaoPeriodo + valorArrecadacaoPeriodo,
            valorArrecadacaoAtePeriodo: mapaConvenio[chave].valorArrecadacaoAtePeriodo + valorArrecadacaoAtePeriodo
          ];    
        }senao{
          mapaConvenio[chave] = [          
            valorArrecadacaoPeriodo: valorArrecadacaoPeriodo,
            valorArrecadacaoAtePeriodo: valorArrecadacaoAtePeriodo
          ];
        }
      }
      
      /*------FONTE DE ADITIVOS DE CONVÊNIOS--------*/
      aditivos = Dados.convenio.v1.conveniosAditivos;
      camposAditivos = "id,aditivo,convenio(id,numeroConvenio),entidade.id";
      criterioAditivos = "entidade.id = " +entidades[0]+ " and convenio.id = $idConvenio and id = $idAditivo";
      ordenaAditivos = "convenio.id,convenio.numeroConvenio asc"
      /*---------------------------------------------*/          
      
      /*PERCORRENDO OS ADITIVOS */
      percorrer (aditivos.busca(campos: camposAditivos, criterio:criterioAditivos, ordena: ordenaAditivos)){ ad ->  
        convenio = ad.id;
        convenioID = ad.convenio.id;
        numeroaditivo = ad.aditivo;     
        //imprimir "ADITIVO: >> $convenio >> $idConvenio >> $numeroaditivo"
        
        chave = [
          nomeConcedente: nomeConcedente,
          ehCorrente: ehCorrente,
          numeroReceita :numeroReceita,
          numeroConvenio: numeroConvenio,
          numeroaditivo: numeroaditivo
        ];
        
        se(mapaConvenio[chave]){
          mapaConvenio[chave] << [
            valorArrecadacaoPeriodo: mapaConvenio[chave].valorArrecadacaoPeriodo + valorArrecadacaoPeriodo,
            valorArrecadacaoAtePeriodo: mapaConvenio[chave].valorArrecadacaoAtePeriodo + valorArrecadacaoAtePeriodo
          ];    
        }senao{
          mapaConvenio[chave] = [          
            valorArrecadacaoPeriodo: valorArrecadacaoPeriodo,
            valorArrecadacaoAtePeriodo: valorArrecadacaoAtePeriodo
          ];
        }
      }        
    }
  }
}

//imprimir mapaConvenio;

mapaConvenio.each { chave, valores ->  
  
  imprimir "$chave >> $valores"
  fonte.inserirLinha([
    numeroConvenio: chave.numeroConvenio,    
    convenio: chave.convenio,   
    ehCorrente: chave.ehCorrente,
    nomeConcedente: chave.nomeConcedente,
    numeroaditivo: chave.numeroaditivo,
    valorArrecadacaoPeriodo: valores.valorArrecadacaoPeriodo,
    valorArrecadacaoAtePeriodo: valores.valorArrecadacaoAtePeriodo,   
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao
  ]);
}

retornar fonte;