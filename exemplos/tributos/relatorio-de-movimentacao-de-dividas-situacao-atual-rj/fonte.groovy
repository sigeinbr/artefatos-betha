//ESQUEMA
esquema = [
  cod_divida: 	Esquema.caracter,
  situacao: 	Esquema.caracter,
  dataPresc: 	Esquema.caracter,
  ano: 			Esquema.caracter,
  contribuinte: Esquema.caracter,
  referente: 	Esquema.caracter,
  credito:		Esquema.caracter,
  historico:	Esquema.lista(Esquema.objeto([
    tipo_mov: Esquema.caracter,
    dt_hr_mov:Esquema.caracter,
    nr_processo:Esquema.caracter,
    valor_tributo:Esquema.numero,
    valor_correcao:Esquema.numero,
    valor_juros:Esquema.numero,
    valor_multa:Esquema.numero,
    comentario: 	Esquema.caracter,
    login:   	Esquema.caracter,
  ]))
]

//FONTES
fonte = Dados.dinamico.v2.novo(esquema)

// PARAMETRO DA DÍVIDA
cod_divida = parametros.cod_divida.valor

contP = ''
if(parametros.contribuinte.selecionado){
	contP = parametros.contribuinte.selecionado
}

ano_div = 0
if(parametros.ano.valor){
	ano_div = parametros.ano.valor
}  

credito = []
if(parametros.credito.selecionados){
	credito = parametros.credito.selecionados
}

pSituacao = []
if(pSituacao){
	pSituacao = parametros.w_situacao.valor.split(",")
}  

// VARIÁVEIS
situacao = ""
dataPresc = ""
ano  = ""
contribuinte = ""
referente = ""
credito= ""

// PARAMETRO DO HISTORICO
tipo_mov = parametros.tipo_mov.selecionados

dt_base_inicial = (parametros.dt_mov_inicial.valor ? Datas.formatar(parametros.dt_mov_inicial.valor,'yyyy-MM-dd') : '1900-01-01')
dt_base_final = (parametros.dt_mov_final.valor ? Datas.formatar(parametros.dt_mov_final.valor,'yyyy-MM-dd') : '2999-12-31')

dt_mov_inicial = (parametros.dt_mov_inicial.valor ? Datas.formatar(parametros.dt_mov_inicial.valor,'yyyy-MM-dd') : '1900-01-01') + ' 00:00:00'
dt_mov_final =   (parametros.dt_mov_final.valor ? Datas.formatar(parametros.dt_mov_final.valor,'yyyy-MM-dd') : '2999-12-31') + ' 23:59:59'

// FILTRO DA DÍVIDA

filtroDividas = ""

imprimir 'cod_divida '+cod_divida
if(cod_divida){
  se (filtroDividas ==""){
    listaCod = cod_divida.split(",").join("','")
    filtroDividas = "codigo in ('$listaCod')"
  }
}  

imprimir "contribuinte "+contP
if(contP){
  se (filtroDividas ==""){
    filtroDividas = "contribuinte.id = $contP"
  }senao{
    filtroDividas += " and contribuinte.id = $contP "
  } 
}  

imprimir "credito "+credito
if(credito){
   se (filtroDividas !=""){
  		filtroDividas += " and creditoTributario.id in (${credito.join(",")})"
   }senao{
    	filtroDividas += "contribuinte.id = $contP "
  }  
}  

imprimir "ano_div "+ano_div
if(ano_div){
  se (filtroDividas !=""){
  		filtroDividas += " and ano = $ano_div"
   }senao{
    	filtroDividas += "ano = $ano_div"
  }  
}  

if (pSituacao) {
   se (filtroDividas !=""){
  		filtroDividas += " and situacao in ('${pSituacao.join("','")}')"
   }senao{
    	filtroDividas += "situacao in ('${pSituacao.join("','")}')"
  }  
}
 

/*
  
    		percorrer(w_situacao){w_sit ->
              imprimir 'situacao '+w_sit
              
    			if(w_sit == 'PRESCRITA'){
                  se(filtroSituacao == ''){
     				filtroSituacao += " ((situacaoDivida = 'PRESCRITA' and dataPrescricao>= '$dt_base_inicial' and dataPrescricao<= '$dt_base_final')"
                  }senao{  
                    filtroSituacao += " or (situacaoDivida = 'PRESCRITA' and dataPrescricao>= '$dt_base_inicial' and dataPrescricao<= '$dt_base_final')"
                  }   
    		    }
    
    			if(w_sit in ['PAGA','PAGA_PARCELAMENTO']){
                  se(filtroSituacao == ''){
     				filtroSituacao += " ((situacaoDivida in ('PAGA','PAGA_PARCELAMENTO') and dataQuitacao>=	'$dt_base_inicial' and dataQuitacao<= '$dt_base_final')"
                  }senao{  
                    filtroSituacao += " or (situacaoDivida in ('PAGA','PAGA_PARCELAMENTO') and dataQuitacao>=	'$dt_base_inicial' and dataQuitacao<= '$dt_base_final')"
    			  }
                }  
    
    			if(w_sit == 'CANCELADA'){
                   se(filtroSituacao == ''){
     				filtroSituacao += " ((situacaoDivida = 'CANCELADA' and dataCancelamento>= '$dt_base_inicial' and dataCancelamento<= '$dt_base_final')"
                  }senao{
                    filtroSituacao += " or (situacaoDivida = 'CANCELADA' and dataCancelamento>= '$dt_base_inicial' and dataCancelamento<= '$dt_base_final')"
    			  }
                } 
    			
                if(w_sit == 'INSCRITA'){
                   se(filtroSituacao == ''){
     					filtroSituacao += " ((situacaoDivida = 'INSCRITA' and dataInscricao>=	'$dt_base_inicial' and dataInscricao<= '$dt_base_final' and dataEstorno is null) "
                  }senao{  
                    	filtroSituacao += " or (situacaoDivida = 'INSCRITA' and dataInscricao>=	'$dt_base_inicial' and dataInscricao<= '$dt_base_final' and dataEstorno is null) "
                  }  
    			}
              
              if( (w_sit != 'PRESCRITA') && (w_sit !='PAGA') && (w_sit != 'PAGA_PARCELAMENTO') && (w_sit !='CANCELADA') && (w_sit != 'INSCRITA') ){
                   se(filtroSituacao == ''){
    				filtroSituacao += " (situacaoDivida = '$w_sit')"
                  }senao{  
                    filtroSituacao += " or (situacaoDivida = '$w_sit')"
     			}
   			  }
              imprimir filtroSituacao
 		}
  
  	se(filtroSituacao!=''){
 		filtroSituacao += ")"
    }  
  
  filtroDividas += filtroSituacao
  
  }  

*/

imprimir 'Filtro : '+filtroDividas


// -------- INICIO DA EXECUÇÃO DO SCRIPT -------------------------

fonteDividas = Dados.tributos.v2.dividas;
dadosDividas = fonteDividas.busca(criterio: filtroDividas)

percorrer (dadosDividas) { itemDividas ->
  i_dividas = itemDividas.id
  
  // FILTRO DO HISTÓRICO DA DÍVIDA
  filtroMovimentacoes = ''
  filtroMovimentacoes = "idDivida = $i_dividas"
  
  if(tipo_mov){
    filtroMovimentacoes += " and tipoMovimentacao in ('${tipo_mov.join(",")}')"
  }  
  
  if(dt_mov_inicial){
    filtroMovimentacoes += " and dhMovimentacao >= '$dt_mov_inicial' and dhMovimentacao <= '$dt_mov_final' "
  }  

  imprimir filtroMovimentacoes	
  
  fonteMovimentacoes = Dados.tributos.v2.dividas.movimentacoes;
  dadosMovimentacoes = fonteMovimentacoes.busca(criterio: filtroMovimentacoes)
  
  cod_divida = 	itemDividas.codigo
  ano = 			itemDividas.ano
  contribuinte =  itemDividas.contribuinte.codigo + ' - '  + itemDividas.contribuinte.nome 
  referente =    itemDividas.referente.tipo == null || itemDividas.referente.tipo.isEmpty() ? "" : itemDividas.referente.tipo.descricao.toString()?: + ' - ' + itemDividas.referente.codigo
  credito =		itemDividas.creditoTributario.abreviatura+ ' - ' +itemDividas.creditoTributario.descricao
  situacao = 		itemDividas.situacaoResumidaDivida?:""
  dataPresc = 	itemDividas.dataPrescricao.formatar("dd/MM/yyyy") == "01/01/1800" ? "-" : itemDividas.dataPrescricao.formatar('dd/MM/yyyy')
  
  tipo_movimentacao = ''
  dt_hr_mov = ''
  nr_processo = ''
  valor_tributo = 0
  valor_correcao = 0
  valor_juros = 0
  valor_multa = 0
  
  hist_div = []
  percorrer (dadosMovimentacoes) { itemMovimentacoes ->
    
    imprimir itemMovimentacoes
    
  //  imprimir itemMovimentacoes
    tipo_movimentacao = itemMovimentacoes.tipoMovimentacao.descricao
    dt_hr_mov = Datas.formatar(itemMovimentacoes.dhMovimentacao,'dd/MM/yyyy hh:mm:dd') 
    nr_processo = itemMovimentacoes.nroProcesso?:''
    valor_tributo = itemMovimentacoes.vlInscrito?:itemMovimentacoes.vlAnistiaSaldo?: itemMovimentacoes.vlPago?:itemMovimentacoes.vlRemissaoSaldo ?: itemMovimentacoes.vlSaldo?:0
    valor_correcao = itemMovimentacoes.vlCorrecao?:itemMovimentacoes.vlAnistiaCorrecao?:0 
    valor_juros = itemMovimentacoes.vlJuros?:itemMovimentacoes.vlAnistiaJuro?:0
    valor_multa = itemMovimentacoes.vlMulta?:itemMovimentacoes.vlAnistiaMulta?:0 
    comentario =  itemMovimentacoes.comentario?:""+" "+itemMovimentacoes.observacao?:""
    login =	 (itemMovimentacoes.usuario == "revenda-6" ? "Migração" : itemMovimentacoes.usuario?:"-")
    
   // imprimir tipo_movimentacao + ' >>  dt_hr_mov ' + dt_hr_mov + ' nr_processo ' + nr_processo + ' valor tributo '+valor_tributo + ' valor correcao '+valor_correcao + ' valor juros '+valor_juros + ' valor multa '+valor_multa
	
    se(dt_hr_mov == dataPresc){
      valor_tributo = itemDividas.valorTributoAtual
      tipo_movimentacao = 'Prescrição'
    }
    
    hist_div << [
      tipo_mov:tipo_movimentacao,
      dt_hr_mov:dt_hr_mov,
      nr_processo:nr_processo,
      valor_tributo:valor_tributo,
      valor_correcao:valor_correcao,
      valor_juros:valor_juros,
      valor_multa:valor_multa,
      comentario: comentario ,
      login: login
    ]
   
    imprimir hist_div
    
  }
  
  list_dividas = [
    cod_divida : cod_divida,
    situacao : situacao,
    dataPresc : dataPresc,
    ano : ano,
    contribuinte : contribuinte,
    referente : referente,
    credito : credito,
    historico: hist_div
  ]
  
  
  imprimir list_dividas
  
  se (dadosMovimentacoes.size() > 0){	
    fonte.inserirLinha(list_dividas) 
  }
}

retornar fonte  	


