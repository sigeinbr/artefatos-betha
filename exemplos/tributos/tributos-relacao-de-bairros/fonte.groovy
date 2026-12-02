
esquema = [
  id: Esquema.inteiro,
  nome: Esquema.caracter,
  IBGEMunicipio: Esquema.inteiro,
  NomeMunicipio: Esquema.caracter,
  estadoUF: Esquema.caracter, 
  NomeEstado : Esquema.caracter,
  paisNome: Esquema.caracter,
  SiglaPais: Esquema.caracter, 
];

fonte = Dados.dinamico.v2.novo(esquema);

idParam = parametros.CdBairro?.valor;
idParamMunicipio = parametros.codmunicipio?.valor;

// Busca Bairros
bairro = Dados.tributos.v2.bairros;

camposbairro = "id,nome"

criteriobairro = "";
se (parametros.CdBairro?.valor){
  criteriobairro = "id in($idParam)";
};
  
se (parametros.codmunicipio?.valor) {
	se (criteriobairro!='') {
		criteriobairro += ' and ';
  	}
	criteriobairro += "codigoIBGE in('$idParamMunicipio')";  // "'" converte em string o parametro $idParamMunicipio
  }; 
  
imprimir criteriobairro;

// Percorre para buscar bairro 
percorrer(bairro.busca(campos:camposbairro,criterio:criteriobairro)){ bairro ->
 	linha = [id : bairro.id,
          nome: bairro.nome ,
          IBGEMunicipio: bairro.municipio.codigoIBGE,
          NomeMunicipio: bairro.municipio.nome,
          estadoUF: bairro.municipio.estado.uf,
  		  NomeEstado : bairro.municipio.estado.nome,
  		  paisNome: bairro.municipio.estado.pais.nome,
  		  SiglaPais: bairro.municipio.estado.pais.sigla2C
                   ]
	fonte.inserirLinha(linha);
imprimir linha
}

retornar fonte;