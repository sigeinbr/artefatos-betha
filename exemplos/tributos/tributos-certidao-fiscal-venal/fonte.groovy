// Parâmetros
anoDocumento 		= parametros?.ano?.valor
nroDocumento 		= parametros?.nroDocumento?.valor
idImovel	 		= parametros?.idImovel?.valor
tipoSolicitante 	= parametros?.tipoSolicitante?.valor
idContribuinte		= parametros?.idContribuinte?.valor
nomeSolicitante		= parametros?.nomeSolicitante?.valor
cpfCnpjSolicitante	= parametros?.cpfCnpjSolicitante?.valor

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

// Fontes de dados
fonteTributos 			= Dados.tributos.v2
fonteImoveis 			= fonteTributos.imoveis;
fonteCamposAdicionais 	= fonteTributos.imovel.camposAdicionais;
fonteContribuintes  	= fonteTributos.contribuintes;

esquema = [
  codigo: Esquema.inteiro, 
  idImovelPrincipal: Esquema.inteiro,
  tipoImovel: Esquema.caracter,
  inscricaoImobiliariaFormatada: Esquema.caracter,
  inscricaoIncra: Esquema.caracter,
  unidade: Esquema.inteiro,
  inscricaoanterior: Esquema.caracter,
  situacao: Esquema.caracter,
  tipoImposto: Esquema.caracter,
  matricula: Esquema.caracter,
  contribuinteNome: Esquema.caracter,
  responsavelcpfCnpj: Esquema.caracter,
  responsavelId: Esquema.caracter, 
  coresponsavelId: Esquema.caracter,
  corresponsavelnome:Esquema.caracter,
  corresponsavelCpfCnpj:Esquema.caracter,
  enderecoFormatado: Esquema.caracter,
  logradouroTipo: Esquema.caracter,
  logradouroNome: Esquema.caracter,
  numero: Esquema.caracter,
  condominioNome: Esquema.caracter,
  apartamento: Esquema.caracter,
  bloco: Esquema.caracter,
  loteamento: Esquema.caracter,
  setor: Esquema.caracter,
  quadra: Esquema.caracter,
  lote: Esquema.caracter,
  complemento: Esquema.caracter,
  cbbairos: Esquema.caracter,
  bairroNome: Esquema.caracter,
  distritonome:Esquema.caracter,
  localidadedescricao: Esquema.caracter, 
  cep: Esquema.caracter, 
  secao: Esquema.inteiro,
  face: Esquema.caracter,
  vvt: Esquema.numero,
  vvp: Esquema.numero,
  vvi: Esquema.numero,
  solicitanteNome: Esquema.caracter,
  solicitanteCpfCnpj: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

// Percorre para buscar imovel 
imovel = fonteImoveis.busca(criterio:"id = $idImovel", primeiro: true)


// Pegando valores venais  
filtroCamposAdicionais = "campoAdicional.tipo in ('VALOR_VENAL_TERRITORIAL','VALOR_VENAL','VALOR_VENAL_CONSTRUIDO', 'AREA_CONSTRUIDA')"
dadosCamposAdicionais = fonteCamposAdicionais.busca(criterio: filtroCamposAdicionais,parametros:["idImovel":idImovel,"ano": anoDocumento]).groupBy{it.campoAdicional.tipo.valor};

valorVenalTerritorial 	= dadosCamposAdicionais['VALOR_VENAL_TERRITORIAL']?.get(0)?.vlCampo ?: 0.00;
valorVenalImovel 		= dadosCamposAdicionais['VALOR_VENAL']?.get(0)?.vlCampo ?: 0.00;
valorVenalConstruido 	= dadosCamposAdicionais['VALOR_VENAL_CONSTRUIDO']?.get(0)?.vlCampo ?: 0.00;
areaConstruida			= dadosCamposAdicionais['AREA_CONSTRUIDA']?.get(0)?.vlCampo ?: 0.00;

se (valorVenalImovel == 0.00) {
  valorVenalImovel = valorVenalConstruido + valorVenalTerritorial;
}

//Pega o tipo de imposto cobrado  
/*
se (imovel.tipoImovel.descricao == 'Urbano') {
  tipoImposto =  (imovel.unidade > 0) ? 'Predial' : 'Territorial';
}
*/
tipoImposto =  areaConstruida > 0.00 ? 'Predial' : 'Territorial';

// Tratamento Solicitante: PROPRIETARIO_IMOVEL / CONTRIBUINTE_CADASTRADO / OUTROS
switch(tipoSolicitante){  
  case("CONTRIBUINTE_CADASTRADO"):  	
    filtroContribuintes = "id = $idContribuinte"    
    dadosContribuintes  = fonteContribuintes.busca(criterio: filtroContribuintes,campos: "nome, cpfCnpj", primeiro: true)
    nomeSolicitante		= dadosContribuintes.nome
  	cpfCnpjSolicitante	= dadosContribuintes.cpfCnpj
  	break
  case("OUTROS"):
  	nomeSolicitante		= nomeSolicitante
  	cpfCnpjSolicitante	= cpfCnpjSolicitante
  	break
  default:
    nomeSolicitante		= imovel.responsavel.nome
  	cpfCnpjSolicitante	= imovel.responsavel.cpfCnpj
  	break
}

linha = [
  codigo: imovel.codigo, 
  idImovelPrincipal: imovel.idImovelPrincipal, 
  tipoImovel: imovel.tipoImovel.descricao,
  inscricaoImobiliariaFormatada: imovel.inscricaoImobiliariaFormatada,
  inscricaoIncra: imovel.inscricaoIncra,
  unidade: imovel.unidade,
  inscricaoanterior: imovel.inscricaoAnterior,
  situacao: imovel.situacao.descricao,
  tipoImposto: tipoImposto,
  matricula: imovel.matricula,
  contribuinteNome: imovel.responsavel.nome,
  responsavelcpfCnpj: formatarCpfCnpj(imovel.responsavel.cpfCnpj),
  responsavelId: imovel.responsavel.id,
  coresponsavelId: imovel.corresponsavel.id,
  corresponsavelnome: imovel.corresponsavel.nome,
  corresponsavelCpfCnpj: formatarCpfCnpj(imovel.corresponsavel.cpfCnpj),
  enderecoFormatado: imovel.enderecoFormatado,
  logradouroTipo: imovel.logradouro.tipoLogradouroDescricao,
  logradouroNome: imovel.logradouro.nome,
  numero: imovel.numero,
  condominioNome: imovel.condominio.nome,
  apartamento: imovel.apartamento,
  bloco: imovel.bloco,
  loteamento: imovel.loteamento.nome, 
  setor: imovel.setor,
  quadra: imovel.quadra,
  lote: imovel.lote,
  complemento: imovel.complemento,
  cbbairos: imovel.bairro.id,
  bairroNome: imovel.bairro.nome,
  distritonome: imovel.distrito.nome,
  localidadedescricao: imovel.localidade.descricao,
  cep: imovel.cep,
  secao: imovel.secao,
  face: imovel.face.descricao,
  vvt: valorVenalTerritorial,
  vvp: valorVenalConstruido,
  vvi: valorVenalImovel,
  solicitanteNome: nomeSolicitante,
  solicitanteCpfCnpj: formatarCpfCnpj(cpfCnpjSolicitante)
]

fonte.inserirLinha(linha); 
imprimir linha;


retornar fonte;