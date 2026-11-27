esquema = [
  descMaterial: Esquema.caracter,
  nomeMes: Esquema.caracter,
  unidade: Esquema.caracter,
  consumoMensal:Esquema.numero,
  consumoDia:Esquema.numero,
  qtdMes: Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema);

/* PARAMETROS */
p_almoxarifado = parametros.p_almoxarifado.selecionado.valor;
p_material = parametros.p_material.selecionado.valor;
p_dataIni = parametros.p_dataIni.valor
parametroDhInicial= Datas.dataHora(p_dataIni.ano, p_dataIni.mes, p_dataIni.dia, 0, 0)
parametroDhInicial = parametroDhInicial.formatar('yyyy-MM-dd HH:mm:ss')
p_dataFin = parametros.p_dataFin.valor
parametroDhFinal= Datas.dataHora(p_dataFin.ano, p_dataFin.mes, p_dataFin.dia, 23, 59)
parametroDhFinal = parametroDhFinal.formatar('yyyy-MM-dd HH:mm:ss')

/* VARIAVEIS */
mapa = [:]
dias = 0
qtd = 0
nomeMes = ''


fonteMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;
filtroMovimentoAlmoxarifado = "almoxarifado.id = $p_almoxarifado and dataHoraMovimento >= '$parametroDhInicial' and dataHoraMovimento <= '$parametroDhFinal' and material.id = $p_material and tipoMovimento = 'SAIDA'"
dadosMovimentoAlmoxarifado = fonteMovimentoAlmoxarifado.busca(criterio: filtroMovimentoAlmoxarifado,campos: "dataHoraMovimento,material.id,tipoMovimento, quantidadeMovimento, valorTotalMovimento, material.descricao,material.unidadeMedida.simbolo")

percorrer (dadosMovimentoAlmoxarifado) { i ->
  mes = i.dataHoraMovimento.mes
  dias++;
  qtd += i.quantidadeMovimento  
  chave = [mes: mes]
  
  switch(mes){
    case '1':
    	nomeMes = 'JANEIRO'
    	break;
    case '2':
    	nomeMes = 'FEVEREIRO'
    	break;
    case '3':
    	nomeMes = 'MARÇO'
    	break;
    case '4':
    	nomeMes = 'ABRIL'
    	break;
    case '5':
    	nomeMes = 'MAIO'
    	break;
    case '6':
    	nomeMes = 'JUNHO'
    	break;
    case '7':
    	nomeMes = 'JULHO'
    	break;
    case '8':
    	nomeMes = 'AGOSTO'
    	break;
    case '9':
    	nomeMes = 'SETEMBRO'
    	break;
    case '10':
    	nomeMes = 'OUTUBRO'
    	break;
    case '11':
    	nomeMes = 'NOVEMBRO'
    	break;
    default:
      nomeMes = 'DEZEMBRO'
    break;
    
  }
  
  se (mapa[chave]){
    mapa[chave].qtd += i.quantidadeMovimento
  }senao{
    mapa[chave] = [
      nomeMes: nomeMes,
      descMaterial: i.material.descricao,
      unidade: i.material.unidadeMedida.simbolo,
      qtd: i.quantidadeMovimento
    ]
  }
}


mapa.each{k,v ->
  imprimir "$k -> $v"
 
  fonte.inserirLinha([
    descMaterial: v.descMaterial,
    nomeMes: v.nomeMes,
    unidade: v.unidade,
    consumoMensal: qtd/mapa.size(),
    consumoDia: Numeros.arredonda(qtd/dias, 3),
	qtdMes: v.qtd
  ]);
  
}


retornar fonte