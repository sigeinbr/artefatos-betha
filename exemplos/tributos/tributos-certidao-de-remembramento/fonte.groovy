//COMPONENTES
enumerador = importar "enumerador";

//FONTE
FonteTributos = Dados.tributos.v2

//PARAMETROS
p_nroDocumento = parametros?.nroDocumento?.valor;
p_anoDocumento = parametros?.ano?.valor;
p_idImovel = parametros?.idImovel.valor;
p_tipoSolicitante = parametros?.tipoSolicitante.valor;
p_idContribuinte = parametros?.idContribuinte.valor;
p_nomeSolicitante = parametros?.nomeSolicitante.valor;
p_cpfCnpjSolicitante = parametros?.cpfCnpjSolicitante.valor;

//FUNÇÕES
//FUNÇÃO PARA PEGAR CAMPO ADICIONAL
camposAdicionaisImovel = { pImovel ->
  params = [idImovel: pImovel];
  
  retornoCamposAdicionais = Dados.tributos.v2.imovel.camposAdicionais.busca(parametros: params)
  
  mapCamposAdicionais = [:]
  retornoCamposAdicionais.each{ camposAdicionais ->
    chave = enumerador.converter(camposAdicionais.campoAdicional.tipo).valor
    mapCamposAdicionais[chave] = camposAdicionais
  }
  retornar mapCamposAdicionais
}

formatarCpfCnpj = { campo ->
  campoFormatado = "";
  switch(campo.tamanho()){
      case 11:
        mascara = ~/(\d{3})(\d{3})(\d{3})(\d{2})/
        campo.replaceAll(mascara){ documento, a, b, c, d ->
              campoFormatado = "${a}.${b}.${c}-${d}"
        }
        break
      case 14:
        mascara = ~/(\d{2})(\d{3})(\d{3})(\d{4})(\d{2})/
        campo.replaceAll(mascara){ cnpj, a, b, c, d, e ->
          campoFormatado = "${a}.${b}.${c}/${d}-${e}"
        }
        break
      default:
        campoFormatado = campo
        break    
  }  
  retornar campoFormatado
}

//ESQUEMA
esquema = [
  nroDocumento: Esquema.inteiro,
  anoDocumento: Esquema.inteiro,
  codigoContribuinte: Esquema.inteiro, 
  codigoImovel: Esquema.inteiro,
  tipoImovel: Esquema.caracter,
  inscricaoImobiliariaFormatada : Esquema.caracter,
  inscricaoIncra : Esquema.caracter,
  tipoImposto: Esquema.caracter,
  contribuinteNome : Esquema.caracter,
  contribuinteCpfCnpj : Esquema.caracter,
  corresponsavelnome:Esquema.caracter,
  corresponsavelCpfCnpj:Esquema.caracter,
  enderecoFormatado: Esquema.caracter,
  quadra : Esquema.caracter,
  lote : Esquema.caracter,
  solicitanteNome: Esquema.caracter,
  solicitanteCpfCnpj: Esquema.caracter,
  area: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema);

//MONTAGEM DOCUMENTO
imovel = FonteTributos.imoveis.busca(criterio: "id = $p_idImovel", primeiro: true);
se(imovel.size() <= 0){
  suspender "Não foi localizado o imóvel passado pelo parametro!";
}

contribuinte = FonteTributos.contribuintes.busca(criterio: "id = $p_idContribuinte", primeiro: true);
se(contribuinte.size() <= 0){
  suspender "Não foi localizado o contribuinte passado pelo parametro!";
}

campoAreaConstruida = FonteTributos.camposAdicionais.busca(criterio: "tipo = 'AREA_CONSTRUIDA'", primeiro: true)
se(campoAreaConstruida.size() <= 0){
  suspender "Não foi encontrado campo adicional dos imóveis com a configuração do tipo: 'Area construída da unidade'"
}

campoAreaTerreno = FonteTributos.camposAdicionais.busca(criterio: "tipo = 'AREA_TERRENO'", primeiro: true)
se(campoAreaConstruida.size() <= 0){
  suspender "Não foi encontrado campo adicional dos imóveis com a configuração do tipo: 'Area terreno'"
}

//VERIFICA SE TEM VALOR NA AREA CONSTRUIDA PARA SABER SE É DO TIPO PREDIAL OU TERRITORIAL
buscaCampo = camposAdicionaisImovel(imovel.id)
areaConstruida = buscaCampo['AREA_CONSTRUIDA']?.vlCampo ?: 0;
areaTerreno = buscaCampo['AREA_TERRENO']?.vlCampo ?: 0;

//VALIDA O SOLICITANTE
se(p_tipoSolicitante == 'PROPRIETARIO_IMOVEL'){
  solicitanteNome = imovel.responsavel.nome;
  solicitanteCpfCnpj = imovel.responsavel.cpfCnpj;
} senao {
  se(p_tipoSolicitante == 'CONTRIBUINTE_CADASTRADO'){
    solicitanteNome = contribuinte.nome;
    solicitanteCpfCnpj = contribuinte.cpfCnpj
  } senao {
    solicitanteNome = p_nomeSolicitante
    solicitanteCpfCnpj = p_cpfCnpjSolicitante
  }
}

linha = [
  nroDocumento: p_nroDocumento,
  anoDocumento: p_anoDocumento,
  codigoContribuinte: contribuinte.codigo, 
  codigoImovel: imovel.codigo,
  tipoImovel: enumerador.converter(imovel.tipoImovel).valor,
  inscricaoImobiliariaFormatada : imovel.inscricaoImobiliariaFormatada ?: "",
  inscricaoIncra : imovel.inscricaoIncra ?: "",
  tipoImposto: areaConstruida > 0 ? "Predial" : "Territorial",
  contribuinteNome : contribuinte.nome,
  contribuinteCpfCnpj : formatarCpfCnpj(contribuinte.cpfCnpj),
  corresponsavelnome: imovel.corresponsavel.nome,
  corresponsavelCpfCnpj: formatarCpfCnpj(imovel.corresponsavel.cpfCnpj),
  enderecoFormatado: imovel.enderecoFormatado,
  quadra : imovel.quadra ?: "",
  lote : imovel.lote ?: "",
  solicitanteNome: solicitanteNome,
  solicitanteCpfCnpj: formatarCpfCnpj(solicitanteCpfCnpj),
  area: areaTerreno
];

imprimir linha;
fonte.inserirLinha(linha);	
retornar fonte;