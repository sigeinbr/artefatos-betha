esquema = [ 
  id: Esquema.inteiro,
  numeroPlaca: Esquema.caracter,
  descEtiqueta: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

//Parâmetros
p_entidade = parametros.p_entidade?.selecionado?.valor?:nulo;
p_placaInicio = parametros.p_placaInicio?.valor?:nulo;
p_placaFinal = parametros.p_placaFinal?.valor?:nulo;
p_numeroPlaca = parametros.p_numeroPlaca?.selecionados?.valor?:nulo;
p_orgao = parametros.p_orgao?.valor?:nulo;
p_unidade = parametros.p_unidade?.valor?:nulo;
p_organograma = parametros.p_organograma?.selecionados?.valor?:nulo;
p_dataInicial = parametros.p_dataInicial?.valor?:nulo;
p_dataFinal = parametros.p_dataFinal?.valor?:nulo;
p_descEtiqueta = parametros.p_descEtiqueta?.valor?:"";


//Filtros
filtroBens = "entidade.id = ${p_entidade} and numeroPlaca is not null"
if(p_numeroPlaca){ 
  	filtroBens += " and numeroPlaca in ('${p_numeroPlaca.join("','")}')" 
}
if(p_orgao){ 
  	filtroBens += " and organograma.numero like '${p_orgao}%'" 
}                  
if(p_organograma){
  	filtroBens += " and organograma.id in (${p_organograma.join(',')})"
}
if(p_dataInicial){
  	dataInicial = p_dataInicial.format('yyyy-MM-dd');
  	filtroBens += " and dataAquisicao >= $dataInicial"
}
if(p_dataFinal){
  	dataFinal = p_dataFinal.format('yyyy-MM-dd');
  	filtroBens += " and dataAquisicao <= $dataFinal"
}
if(p_placaInicio){  
  filtroBens += " and numeroPlaca >= $p_placaInicio"
}
if(p_placaFinal){
  filtroBens += " and numeroPlaca <= $p_placaFinal"		   
}
imprimir filtroBens;
count = 0;
//Percorrer bens
fonteBens = Dados.patrimonio.v1.bens;
dadosBens = fonteBens.busca(campos: "id, numeroPlaca, organograma.numero", criterio: filtroBens)

percorrer (dadosBens) { i ->  	
  	//Filtro manual para unidade
  	if(p_unidade){      
      	unidade = i.organograma.numero.substring(2,5)
        if(unidade != p_unidade) { continuar(); }
  	} 
    
  /*Filtro manual para filtrar correto o intervalo inicial e final da placa.
    Replace para trocar letras por vazio, pra não dar problema quando a placa conter letras + numeros*/
    if(p_placaInicio){    	
    	if(p_placaInicio > Long.valueOf(item.numeroPlaca.replaceAll("\\D", ""))){ 
      		continuar();  
    	}    
  	}
    if(p_placaFinal){
   		if(p_placaFinal < Long.valueOf(item.numeroPlaca.replaceAll("\\D", ""))){
     		continuar();  
    	}    
  	}
  
  	count++;
    id = i.id;
    numeroPlaca = i.numeroPlaca;
  	imprimir numeroPlaca
  	fonte.inserirLinha([
    	id: id,
      	numeroPlaca: numeroPlaca,
      	descEtiqueta: p_descEtiqueta
    ])
}

imprimir "Total de Registros: " + count;
retornar fonte;