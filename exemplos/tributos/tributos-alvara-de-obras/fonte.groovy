/*************************************************************************************************/
/*                                     Parâmetros do script                                      */
/*************************************************************************************************/
/*  Nome: ano                           Tipo: Inteiro                          Obrigatório: Sim  */
/*  Nome: nroDocumento                  Tipo: Inteiro                          Obrigatório: Sim  */
/*  Nome: alvara                  Tipo: Inteiro                                Obrigatório: Sim  */
/*************************************************************************************************/

esperar 10.segundos;

formatacaoCpfCnpj = { campo ->
  campoFormatado = "";
  if (campo.tamanho() == 14){
    campoFormatado = campo.subTexto(0,2) + ".";
    campoFormatado += campo.subTexto(2,3) + ".";
    campoFormatado += campo.subTexto(5,3) + "/";
    campoFormatado += campo.subTexto(8,4) + "-";
    campoFormatado += campo.subTexto(12,2);
  } else {
    campoFormatado = campo.subTexto(0,3) + ".";
    campoFormatado += campo.subTexto(3,3) + ".";
    campoFormatado += campo.subTexto(6,3) + "-";
    campoFormatado += campo.subTexto(9,2);
  }
  retornar campoFormatado
}

FONTE_TRIBUTOS = Dados.tributos.v2;

enumerador = importar "enumerador";

//estrutura para o relatorio
esquema = [
  nroDocumento: Esquema.inteiro,
  dtEmissao: Esquema.data,
  tipoObra: enumerador.esquema,
  nroProcesso: Esquema.caracter,
  contribuintesOutorgados: Esquema.caracter,
  nomeContribuinte: Esquema.caracter,
  enderecoContribuinte: Esquema.caracter,
  codigoObra: Esquema.inteiro,
  codigoImovel: Esquema.inteiro,
  enderecoImovel: Esquema.caracter,
  inscricaoImobiliaria: Esquema.caracter,
  dataValidade: Esquema.data,
  informacoesComplementares: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

imprimir parametros;

alvara = FONTE_TRIBUTOS.alvara.busca(
  parametros: [
    tipoAlvara: 'OBRAS',
    ano: parametros.ano?.valor,
    nroDocumento: parametros.nroDocumento?.valor
  ],
  primeiro: true
);

imprimir 'alvara';
imprimir alvara;


se (!alvara?.nroDocumento) {
  suspender "Não foi possível encontrar o alvará com os parâmetros [ano: " + 
    parametros.ano?.valor + ", nroDocumento: " + parametros.nroDocumento?.valor + "]";
}

contribuinte = FONTE_TRIBUTOS.contribuintes.busca(
  criterio: "id = " + alvara.obra?.solicitante?.id,
  primeiro: true
);

imprimir 'contribuinte';
imprimir contribuinte;

contribuintesOutorgados = "";
if(alvara.outorgadosAlvaras){
  contribuintesOutorgados = [];
  percorrer(alvara.outorgadosAlvaras){ itContribuintes ->
    contribuintesOutorgados << itContribuintes.contribuinte.codigo + " - " + itContribuintes.contribuinte.nome + " - " + formatacaoCpfCnpj(itContribuintes.contribuinte.cpfCnpj)
  }
  
  contribuintesOutorgados = contribuintesOutorgados.join(',')
}

linha = [
  nroDocumento: alvara.nroDocumento,
  dtEmissao: alvara.dtEmissao,
  nroProcesso: alvara.processo,
  contribuintesOutorgados: contribuintesOutorgados,
  tipoObra: enumerador.converter(alvara.obra?.agrupamento?.tipoProjeto),
  nomeContribuinte: contribuinte?.nome,
  enderecoContribuinte: contribuinte?.enderecoPrincipalFormatado,
  codigoObra: alvara.obra?.codigo,
  codigoImovel: alvara.obra?.imovel?.codigo,
  enderecoImovel: alvara.obra?.imovel?.enderecoFormatado,
  inscricaoImobiliaria: alvara.obra?.imovel?.inscricaoImobiliariaFormatada,
  dataValidade: Datas.diferencaDias(alvara?.dtValidade, Datas.data(1800,1,1)) == 0 ? nulo : alvara?.dtValidade,
  informacoesComplementares: alvara.informacoesComplementares
];

imprimir linha;

fonte.inserirLinha(linha);

retornar fonte;
