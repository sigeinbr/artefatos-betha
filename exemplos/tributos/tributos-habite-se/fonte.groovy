/*************************************************************************************************/
/*                                     Parâmetros do script                                      */
/*************************************************************************************************/
/*  Nome: ano                           Tipo: Inteiro                          Obrigatório: Sim  */
/*  Nome: nroDocumento                  Tipo: Inteiro                          Obrigatório: Sim  */
/*  Nome: habitese                      Tipo: Inteiro                          Obrigatório: Sim  */
/*************************************************************************************************/

FONTE_TRIBUTOS = Dados.tributos.v2;

enumerador = importar "enumerador";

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

codigo = "";
inscricao = "";
enderecoDescritivo = "";

//estrutura para o relatorio
esquema = [
  nroDocumento: Esquema.inteiro,
  nroProcesso: Esquema.caracter,
  contribuintesOutorgados: Esquema.caracter,
  dtEmissao: Esquema.data,
  tipo: enumerador.esquema,
  metragem: Esquema.numero,
  contribuinte: Esquema.caracter,
  codigo: Esquema.inteiro,
  inscricao: Esquema.caracter,
  enderecoDescritivo: Esquema.caracter,
  restricao: enumerador.esquema,
  restricaoObservacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

imprimir parametros;

habitese = FONTE_TRIBUTOS.habitese.busca(
  parametros: [ano: parametros.ano?.valor, nroDocumento: parametros.nroDocumento?.valor], 
  primeiro: true
);

imprimir 'habitese';
imprimir habitese;

se (!habitese?.idObra) {
  suspender "Não foi possível encontrar o habite-se com os parâmetros [ano: " + parametros.ano?.valor + ", nroDocumento: " + parametros.nroDocumento?.valor + "]";
}

contribuintesOutorgados = "";
if(habitese.outorgadosHabitese){
  contribuintesOutorgados = [];
  percorrer(habitese.outorgadosHabitese){ itContribuintes ->
    contribuintesOutorgados << itContribuintes.contribuinte.codigo + " - " + itContribuintes.contribuinte.nome + " - " + formatacaoCpfCnpj(itContribuintes.contribuinte.cpfCnpj)
  }
  
  contribuintesOutorgados = contribuintesOutorgados.join(',')
}

obra = FONTE_TRIBUTOS.obras.busca(
  criterio: "id = ${habitese.idObra}",
  primeiro: true
);

imprimir 'obra';
imprimir obra;

se (!obra) {
  suspender "Não foi possível encontrar a obra com o identificador " + habitese?.idObra;
}

se (obra.imovel) {
  codigo = obra.imovel.codigo;
  inscricao = obra.imovel.inscricaoImobiliariaFormatada;
  enderecoDescritivo = obra.imovel.enderecoFormatado;
} senao {
  se (obra.imovelRural) {
    codigo = obra.imovelRural.codigo;
    inscricao = obra.imovelRural.inscricaoIncra;
    enderecoDescritivo = obra.imovelRural.enderecoFormatado;
  }
}

linha = [
  nroDocumento: habitese.nroDocumento,
  nroProcesso: habitese.processo,
  contribuintesOutorgados: contribuintesOutorgados,
  dtEmissao: habitese.dtEmissao,
  tipo: enumerador.converter(habitese.tipo),
  metragem: habitese.metragem ?: 0,
  contribuinte: obra.solicitante.nome,
  codigo: codigo,
  inscricao: inscricao,
  enderecoDescritivo: enderecoDescritivo,
  restricao: enumerador.converter(habitese.restricao),
  restricaoObservacao: habitese.restricaoObservacao
];

imprimir linha;

fonte.inserirLinha(linha);

retornar fonte;
