esquema = [
  id: Esquema.inteiro,
  nome: Esquema.caracter,
  IBGEMunicipio: Esquema.inteiro,
  NomeMunicipio: Esquema.caracter,
  estadoUF: Esquema.caracter, 
  NomeEstado : Esquema.caracter,
  paisNome: Esquema.caracter,
  SiglaPais: Esquema.caracter,
  codigo: Esquema.inteiro,
  cep: Esquema.caracter,
  tipoLogradouroDescricao: Esquema.caracter,
  tipoLogradouroAbreviatura: Esquema.caracter,
  municipioId : Esquema.caracter,
];

fonte = Dados.dinamico.v2.novo(esquema);

idParam = parametros.cdrua?.valor;
idParamMunicipio = parametros.codmunicipio?.valor;

// Busca ruas
rua = Dados.tributos.v2.logradouros;

camposrua = "id,nome,tipoLogradouroAbreviatura,tipoLogradouroDescricao,cep"

criteriorua = "";
se (parametros.cdrua?.valor){
  criteriorua = "id in($idParam)";
};  
se (parametros.codmunicipio?.valor) {
	se (criteriorua!='') {
		criteriorua += ' and ';
  	}
	criteriorua += "municipioId in('$idParamMunicipio')";  // " ' " converte em string o parametro $idParamMunicipio
  };   
imprimir criteriorua;

// Percorre para buscar rua 
percorrer(rua.busca(campos:camposrua,criterio:criteriorua)){ rua ->
 	linha = [id : rua.id,
          nome: rua.nome ,
          IBGEMunicipio: rua.municipio.codigoIBGE,
          NomeMunicipio: rua.municipio.nome,
          estadoUF: rua.municipio.estado.uf,
  		  NomeEstado : rua.municipio.estado.nome,
  		  paisNome: rua.municipio.estado.pais.nome,
  		  SiglaPais: rua.municipio.estado.pais.sigla2C,
          codigo: rua.codigo,
  		  cep: rua.cep,
  		  tipoLogradouroDescricao: rua.tipoLogradouroDescricao,
  		  tipoLogradouroAbreviatura: rua.tipoLogradouroAbreviatura,
          municipioId: rua.municipio.id        ]
	fonte.inserirLinha(linha);
imprimir linha
}

retornar fonte;