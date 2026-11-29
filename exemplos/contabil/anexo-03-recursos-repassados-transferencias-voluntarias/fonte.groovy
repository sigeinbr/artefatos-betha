utilitarios = Scripts.utilitarios_contabil_cloud.importar()
def siaficIdentificacao = utilitarios.siaficIdentificacao()

esquema = [    
  convenio: Esquema.caracter,
  numeroConvenio: Esquema.caracter,  
  numeroaditivo : Esquema.caracter,
  ehCorrente: Esquema.caracter,
  valorPagoPeriodo: Esquema.numero,
  valorPagoAtePeriodo: Esquema.numero,
  nomeConvenente: Esquema.caracter,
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

se (p_periodo){
  p_periodo = Numeros.numero(p_periodo);
}senao{
  p_periodo = 12
}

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

numeroConvenio = "";
mapaConvenio = [:];
idConvenio = "";
nomeConvenente = "";

/*LISTA ASSINATURAS*/
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(p_assinantes,
                       						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)		

percorrer (listaEntidades){ entidades-> 
  
  B = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;
  camposB = "entidade(id,nome),valorPago,mes,empenho.identificador,empenho.convenio(id,numeroConvenio,objeto,convenioId),empenho.convenio.aditivo(id,aditivoId)"
  criterioB = "entidade.id = " +entidades[0]+ " and exercicio.ano = $p_exercicio and mes <= $p_periodo and empenho.identificador = 'CONVENIO'";
  
  /*PERCORRENDO O BALANCETE MENSAL*/  
  percorrer (B.busca(campos: camposB,criterio:criterioB)){balancete ->
    
    imprimir "VALORES: >> $balancete.empenho.identificador >> $balancete.mes >> $balancete.valorPago"
    
    mes = balancete.mes;
        
    se (mes >= p_periodo && mes <= p_periodo){
      valorPagoPeriodo = balancete.valorPago;
    }senao{
      valorPagoPeriodo = 0.0;
    }      
    
    se (mes <= p_periodo){
      valorPagoAtePeriodo = balancete.valorPago;
    }senao{
      valorPagoAtePeriodo = 0.0;
    }    
    
    idConvenio = balancete.empenho.convenio.convenioId;
    numeroConvenio = balancete.empenho.convenio.numeroConvenio;
    idAditivo = balancete.empenho.convenio.aditivo.aditivoId;
    
    /*PERCORRENDO CONVENIOS Repassados*/
    Convenios = Dados.convenio.v1.conveniosRepassados;
    camposConvenios = "id,convenio.id,convenente(id,nome)"; 
    
    percorrer(Convenios.busca(campos:camposConvenios, criterio: "convenio.id = $idConvenio")) { conv ->
      id = conv.id;
      idConvenioRepassado = conv.convenio.id;
      nomeConvenente = conv.convenente.nome;
      convenente = conv.convenente.id;    
      //imprimir "CONVENENTE: >> $id >> $idConvenioRepassado >> $nomeConvenente >> $convenente"
      
      se (!idAditivo){
        
        chave = [
          nomeConvenente: nomeConvenente,
          numeroConvenio: numeroConvenio       
        ];
        
        se(mapaConvenio[chave]){
          mapaConvenio[chave] << [
            valorPagoPeriodo: mapaConvenio[chave].valorPagoPeriodo + valorPagoPeriodo,
            valorPagoAtePeriodo: mapaConvenio[chave].valorPagoAtePeriodo + valorPagoAtePeriodo
          ];    
        }senao{
          mapaConvenio[chave] = [          
            valorPagoPeriodo: valorPagoPeriodo,
            valorPagoAtePeriodo: valorPagoAtePeriodo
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
          nomeConvenente: nomeConvenente,
          numeroConvenio: numeroConvenio,
          numeroaditivo: numeroaditivo
        ];
        
        se(mapaConvenio[chave]){
          mapaConvenio[chave] << [
            valorPagoPeriodo: mapaConvenio[chave].valorPagoPeriodo + valorPagoPeriodo,
            valorPagoAtePeriodo: mapaConvenio[chave].valorPagoAtePeriodo + valorPagoAtePeriodo
          ];    
        }senao{
          mapaConvenio[chave] = [          
            valorPagoPeriodo: valorPagoPeriodo,
            valorPagoAtePeriodo: valorPagoAtePeriodo
          ];
        }
      }        
    }
  }
}

mapaConvenio.each { chave, valores ->      
  se (valores.valorPagoPeriodo != 0 || valores.valorPagoAtePeriodo != 0){      
    imprimir "$chave >> $valores"
    fonte.inserirLinha([
      numeroConvenio: chave.numeroConvenio,    
      convenio: chave.convenio,   
      nomeConvenente: chave.nomeConvenente,
      numeroaditivo: chave.numeroaditivo,
      valorPagoPeriodo: valores.valorPagoPeriodo,
      valorPagoAtePeriodo: valores.valorPagoAtePeriodo,   
      listaAssinaturas: listaAssinaturas,
      siaficIdentificacao: siaficIdentificacao
    ]);
  }
}

retornar fonte;