//criando esquema
esquema = [
  	almoxarifado: Esquema.caracter,
  	nroOrganograma: Esquema.caracter,
  	descrOrganograma: Esquema.caracter,
  	tipoMaterial: Esquema.caracter, 
  	idMaterial: Esquema.inteiro,
  	codMaterial: Esquema.inteiro,
  	descrMaterial: Esquema.caracter,
  	idEspecif: Esquema.inteiro,
  	cod_especif: Esquema.inteiro,
  	descrEspecif: Esquema.caracter,
  	unidMed: Esquema.caracter,
  	quantidade: Esquema.numero,
  	valorUnit: Esquema.numero,
  	totalMaterial: Esquema.numero,
  	dataIni: Esquema.caracter,
  	dataFim: Esquema.caracter
];
fonte = Dados.dinamico.v2.novo(esquema);

//criando variáveis
hoje = Datas.hoje();
materialAnt = "";
cont = 0;
dataIni = "";
dataFim = "";
resultado = [];

//setando parametros recebidos
p_almoxarifado = parametros.p_almoxarifado.selecionado;
p_organograma = parametros.p_organograma.selecionados;
p_tipo = parametros.p_tipo.selecionados;
p_dataIni = parametros.p_dataIni.valor?:null;
p_dataFin = parametros.p_dataFin.valor?:null;


//montando critério de busca**********************************************************************************************
p_almoxarifado = ("" + p_almoxarifado).expressao(~/[\[\]]/).substituirPor("");
criterioMovimento = "almoxarifado.id in ($p_almoxarifado) and tipoMovimento = 'SAIDA'";

if(p_organograma){
	percorrer(p_organograma){
    	se(indice == 0){
          p_organogramaAux = ("" + p_organograma[indice]).substituir("[","").substituir("]","");
      	  criterioMovimento += " and (organograma.numero = '$p_organogramaAux'";
    	}senao{
          p_organogramaAux = ("" + p_organograma[indice]).substituir("[","").substituir("]","");  
      	  criterioMovimento += " or organograma.numero = '$p_organogramaAux'";      
    	}  
	}
criterioMovimento += ")"
}

if(p_tipo){
	percorrer(p_tipo){
    	se(indice == 0){
          p_tipoAux = ("" + p_tipo[indice]).substituir("[","").substituir("]","");
      	  criterioMovimento += " and (material.grupo.id = $p_tipoAux";
    	}senao{
          p_tipoAux = ("" + p_tipo[indice]).substituir("[","").substituir("]","");  
      	  criterioMovimento += " or material.grupo.id = $p_tipoAux";      
    	}  
	}
criterioMovimento += ")"
}

if(p_dataIni) {
	parametroDhInicial= Datas.dataHora(p_dataIni.ano, p_dataIni.mes, p_dataIni.dia, 0, 0);
  	criterioMovimento += " and dataHoraMovimento >= '" + parametroDhInicial.formatar('yyyy-MM-dd HH:mm:ss') + "'";
  	dataIni = parametroDhInicial.formatar('dd/MM/yyy');
}

if(p_dataFin) {
	parametroDhFinal= Datas.dataHora(p_dataFin.ano, p_dataFin.mes, p_dataFin.dia, 23, 59);
  	criterioMovimento += " and dataHoraMovimento <= '" + parametroDhFinal.formatar('yyyy-MM-dd HH:mm:ss') + "'";
  	dataFim = parametroDhFinal.formatar('dd/MM/yyy');
}
//FIM critérios***********************************************************************************************************


//montando campos de busca
camposMovimento = 'almoxarifado.descricao, organograma(id, numero, descricao, configuracao(id,descricao)), material(id, descricao, codigoMaterial, unidadeMedida(simbolo)), materialEspecificacao(id, descricao, codigoEspecificacao), ';
camposMovimento += 'quantidadeMovimento, valorUnitarioMovimento, material.grupo.descricao, material.grupo.id';

//definindo ordenação
ordenacaoMovimento = 'material.id';

//consultando fonte de movimentações
fonteMovimentos= Dados.almoxarifado.v1.movimentoAlmoxarifado.busca(campos: camposMovimento, criterio: criterioMovimento, ordenacao: ordenacaoMovimento);

//percorrendo resultado
for(item in fonteMovimentos){
	resultado << [
     	almoxarifado           : item.almoxarifado.descricao,
      	idMaterial		       : item.material.id,	
      	codMaterial            : item.material.codigoMaterial,
      	descrMaterial          : item.material.descricao,
      	unidMed			       : item.material.unidadeMedida.simbolo,
      	nroOrganograma         : item.organograma.numero,
      	descrOrganograma       : item.organograma.descricao,
      	tipoMaterial           : item.material.grupo.descricao,
      	quantidadeMovimento    : item.quantidadeMovimento,
      	valorUnitarioMovimento : item.valorUnitarioMovimento
    ]
} 

//somando quantidade e valor total por material com uma condição para não repitir materiais inseridos no esquema
for(item in resultado){
	somaValor = 0;
  	somaQuantidade = 0;
  	materialId = item.idMaterial;
  	
  	if(cont == 0){
    	resultado.findAll{it.idMaterial == materialId}.each{
      		somaQuantidade += it.quantidadeMovimento
        	somaValor      += (it.valorUnitarioMovimento*it.quantidadeMovimento)
      	}
    
		cont += 1;
   		materialAnt = materialId; 
      
      	fonte.inserirLinha(
              	dataIni			 : dataIni,
              	dataFim          : dataFim,
        		almoxarifado     : item.almoxarifado,
              	codMaterial      : item.codMaterial,
              	descrMaterial    : item.descrMaterial,
              	unidMed          : item.unidMed,
  				quantidade       : somaQuantidade,
  				totalMaterial    : somaValor,
              	nroOrganograma   : item.nroOrganograma,
              	descrOrganograma : item.descrOrganograma,
              	tipoMaterial     : item.tipoMaterial
        )	
  	}
  
 	if(materialId != materialAnt){
  		resultado.findAll{it.idMaterial == materialId}.each{		
        	somaQuantidade += it.quantidadeMovimento
        	somaValor      += (it.valorUnitarioMovimento*it.quantidadeMovimento)
       	} 
  			
    	materialAnt = materialId;  
            		
      	fonte.inserirLinha(
              	dataIni			 : dataIni,
              	dataFim          : dataFim,
        		almoxarifado     : item.almoxarifado,
              	codMaterial      : item.codMaterial,
              	descrMaterial    : item.descrMaterial,
              	unidMed          : item.unidMed,
  				quantidade       : somaQuantidade,
  				totalMaterial    : somaValor,
              	nroOrganograma   : item.nroOrganograma,
              	descrOrganograma : item.descrOrganograma,
              	tipoMaterial     : item.tipoMaterial
        )
	} 
}  

retornar fonte
