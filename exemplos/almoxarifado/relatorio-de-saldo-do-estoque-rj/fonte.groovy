// Atualizado - Pedro Souza - 26/08/2025 - Ticket 56355

// Gera a definição da fonte de dados dinâmica
esquema = [
  descMaterial: Esquema.caracter,
  descEspecif: Esquema.caracter,
  unidadeMedida: Esquema.caracter,
  saldoFisico: Esquema.numero,  
  saldoFinanceiro: Esquema.numero,
  totalGeral: Esquema.numero,
  codigoMaterial: Esquema.caracter,
  inconsistente: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

// Organiza os parâmetros recebidos;
p_almoxarifado = parametros.p_almoxarifado.selecionados.valor;
p_grupo = parametros.p_grupo?.selecionado?.valor?:nulo;
p_classe = parametros.p_classe?.selecionados?.valor?:nulo;
p_material = parametros.p_material?.selecionados.valor?:nulo;
p_saldo_zero = parametros.p_descSaldoZero?.selecionado.valor?:nulo;
p_dataFin = parametros.p_datafin?.valor?:nulo;
p_descricaoCompl = parametros.p_descricaoCompl?.selecionado?.valor?:nulo;

// Adicionando segundos na data
se(p_dataFin?:nulo){
  p_dataFin = Datas.dataHora(p_dataFin.ano, p_dataFin.mes, p_dataFin.dia + 1, 0, 0)
}
imprimir p_dataFin

//variaveis extras
totalGeral = 0

//* percorrendo movimentos
fonteMA = Dados.almoxarifado.v1.movimentoAlmoxarifado;
criterioMA = Criterio.onde("almoxarifado.id").contidoEm(p_almoxarifado, [delimitador:""])
.e("dataHoraMovimento").menorQue(p_dataFin)
.e("material.grupo.id").igual(p_grupo ? Numeros.numero(p_grupo) : nulo)
.e("material.classe.id").contidoEm(p_classe, [delimitador:""])
.e("material.id").contidoEm(p_material, [delimitador:""])

imprimir "criterioMA: ${criterioMA}"

camposMA = "tipoMovimento, material(descricaoCompleta, descricao, codigoMaterial, id, unidadeMedida.simbolo), materialEspecificacao.descricao, quantidadeMovimento, valorTotalMovimento, dataHoraMovimento"
dadosMA = fonteMA.busca(campos:camposMA, criterio:criterioMA)
dadosMA = dadosMA.groupBy{[
  descMaterial: p_descricaoCompl == "SIM" ? it.material.descricaoCompleta : it.material.descricao,
  descEspecif:it.materialEspecificacao.descricao,
  codMaterial:it.material.codigoMaterial,
  unidadeMedida:it.material.unidadeMedida.simbolo
]}

//* calculando saldos
dadosMA.sort{a, b ->
  a.key.descMaterial <=> b.key.descMaterial ?:
  a.key.codMaterial <=> b.key.codMaterial
}.each { k, v ->
  inconsistente = "NAO"
  //doPeriodo = v.findAll{it.dataHoraMovimento <= p_datafin}
  
  saldoFisico = v.sum{ a ->
  	a.tipoMovimento == "ENTRADA" ? a.quantidadeMovimento : -a.quantidadeMovimento
  }?:0
  saldoFinanceiro = v.sum{ a ->
  	a.tipoMovimento == "ENTRADA" ? a.valorTotalMovimento : -a.valorTotalMovimento
  }?:0
  
  if((saldoFisico == 0 && saldoFinanceiro != 0) || (saldoFisico > 0 && saldoFinanceiro < 0)){
    inconsistente = "SIM"
  }
  
  if (!(p_saldo_zero == 'SIM' && saldoFisico == 0)) {
    totalGeral += saldoFinanceiro
    
    fonte.inserirLinha([
      descMaterial: k.descMaterial,
      descEspecif: k.descEspecif,
      unidadeMedida: k.unidadeMedida,
      saldoFisico: saldoFisico,
      saldoFinanceiro: saldoFinanceiro,
      totalGeral: totalGeral,
      codigoMaterial: k.codMaterial,
      inconsistente: inconsistente
    ]);
  }
}

retornar fonte;