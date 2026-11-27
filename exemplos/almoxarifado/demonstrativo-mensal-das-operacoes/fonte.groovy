/* esquema*/ 

esquema = [
  nomeEntidade: Esquema.caracter,
  municipio: Esquema.caracter,
  mes: Esquema.caracter,
  nomeMes: Esquema.caracter,
  ano: Esquema.caracter,
  dataInicial: Esquema.caracter,
  dataFinal: Esquema.caracter,
  tipo: Esquema.caracter,
  
  saldoMesAnterior: Esquema.numero,
  entradas: Esquema.lista(Esquema.objeto([
    descricao: Esquema.caracter, 
    valor: Esquema.numero
  ])),
  
  saidas: Esquema.lista(Esquema.objeto([
    descricao: Esquema.caracter, 
    valor: Esquema.numero
  ])),
  
  totalEntradas: Esquema.numero,
  totalSaidas: Esquema.numero,
  totalEstoque: Esquema.numero,
  
  assinantesRelatorio : Esquema.lista(Esquema.objeto([
    tipo: Esquema.caracter,
    nome : Esquema.caracter,
    cargo : Esquema.caracter,
    matricula : Esquema.caracter
  ]))
]
fonte = Dados.dinamico.v2.novo(esquema);

/*PARAMETROS*/
entidade = parametros.entidade.valor;
almoxarifado = parametros.almoxarifado.valor; //329
mesAno = parametros.mes_ano.valor;
ano = Numeros.numero((""+mesAno).esquerda(4))
mes = Numeros.numero((""+mesAno).direita(2))
nomeMes=mes == 1? "janeiro": mes == 2? "fevereiro":	mes == 3? "março": mes == 4? "abril": mes == 5? "maio": mes == 6? "junho": mes == 7? "julho":mes == 8? "agosto":
		mes == 9? "setembro": mes == 10? "outubro":	mes == 11? "novembro": "dezembro"
tipo_material = parametros.tipo_material.valor; /*PERMANENTE - CONSUMO*/


data_inicial = Datas.data(ano, mes, 1);
data_final = Datas.adicionaSegundos(Datas.adicionaMeses(data_inicial,1),-1);
dataHoraInicial = data_inicial.formatar("yyyy-MM-dd 00:00:00")
dataHoraFinal = data_final.formatar("yyyy-MM-dd 23:59:59")

/*LISTAGEM DE ENTIDADES*/
municipioEntidade = "";
nomeEntidade = "";
fonteEntidades = Dados.almoxarifado.v1.entidades;
criterio = "id = $entidade"
campos = "nome, nomeMunicipio"
dadosEntidades = fonteEntidades.busca(criterio: criterio,campos: campos)
percorrer (dadosEntidades) { e ->
  municipioEntidade = e.nomeMunicipio;
  nomeEntidade = e.nome;
}

imprimir "Parametros -> ano: $ano, mes: $mes, entidade: $nomeEntidade, almox: $almoxarifado,datainicial: $data_inicial, datafinal: $data_final, tipo_material: $tipo_material"

/*RESPONSAVEIS*/
assinantes = []
resp_bens = parametros.resp_bens?.valor?:0;
resp_conferencia = parametros.resp_conferencia?.valor?:0;
resp_visto = parametros.resp_visto?.valor?:0;

fonteResponsaveis = Dados.almoxarifado.v1.pessoas.responsaveis;
filtroResponsaveis = "id = $resp_bens"
campos = "cargo(nome), pessoa(nome), matricula";
dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: campos)
percorrer (dadosResponsaveis) { r ->
  assinantes << [
    tipo: "Responsável pelos Bens em Almoxarifado",
    nome: r.pessoa.nome,
    cargo: r.cargo?.nome?:"",
    matricula: r.matricula?:""
  ]
}

filtroResponsaveis = "id = $resp_conferencia"
dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: campos)
percorrer (dadosResponsaveis) { r ->
  assinantes << [
    tipo: "Responsável pela Conferência",
    nome: r.pessoa.nome,
    cargo: r.cargo?.nome?:"",
    matricula: r.matricula?:""
  ]
}

filtroResponsaveis = "id = $resp_visto"
dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: campos)
percorrer (dadosResponsaveis) { r ->
  assinantes << [
    tipo: "Responsável pelo Visto",
    nome: r.pessoa.nome,
    cargo: r.cargo?.nome?:"",
    matricula: r.matricula?:""
  ]
}

imprimir "Responsaveis - > $assinantes"

/*SALDO INICIAL*/
fonteMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;
filtro = "entidade.id = $entidade and almoxarifado.id = $almoxarifado "
filtro += "and dataHoraMovimento < '$dataHoraInicial'"
imprimir filtro
campos = "quantidadeMovimento, valorUnitarioMovimento, valorTotalMovimento, dataHoraMovimento, tipoMovimento, entradaMaterial(dataEntrada, situacaoEntrada,naturezaMovimentacao(descricao)), saidaMaterial(dataSaida, situacaoSaida,naturezaMovimentacao(descricao)),material.tipoMaterial"
dadosMovimentoAlmoxarifado = fonteMovimentoAlmoxarifado.busca(criterio: filtro,campos: campos)

saldoMesAnterior = 0.0;
percorrer(dadosMovimentoAlmoxarifado){ m ->
  //pegar somente material de consumo ou permanente do parametro
  se(m.material.tipoMaterial != tipo_material){
    continuar();
  }
  //somente finalizadas
  se((m.tipoMovimento == 'ENTRADA' && m.entradaMaterial.situacaoEntrada != 'FINALIZADA') || 
     (m.tipoMovimento  == 'SAIDA'   && m.saidaMaterial.situacaoSaida != 'FINALIZADA')){
    continuar();
  }
  qtdadeMovimento = item.quantidadeMovimento?:0.0;
  valorUnitario = m.valorUnitarioMovimento?:0.0;
  se(m.tipoMovimento == "ENTRADA"){
    saldoMesAnterior += m.valorTotalMovimento;
  }senao{
    saldoMesAnterior -= m.valorTotalMovimento;
  }
}
imprimir "Saldo mes anterior: $saldoMesAnterior"


/*MOVIMENTACAO MENSAL*/
fonteMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;
filtro = "entidade.id = $entidade and almoxarifado.id = $almoxarifado "
filtro += " and dataHoraMovimento >= '$dataHoraInicial' and dataHoraMovimento <= '$dataHoraFinal' "
campos = "valorTotalMovimento, dataHoraMovimento, tipoMovimento, quantidadeMovimento, valorUnitarioMovimento";
campos += ", entradaMaterial(dataEntrada, situacaoEntrada,naturezaMovimentacao(descricao))";
campos += ", saidaMaterial(dataSaida, situacaoSaida,naturezaMovimentacao(descricao)),material.tipoMaterial";
dadosMovimentoAlmoxarifado = fonteMovimentoAlmoxarifado.busca(criterio: filtro,campos: campos)

mapaMovimentoMensal = [:]
qtdadeMovimento = 0;

percorrer (dadosMovimentoAlmoxarifado) { m ->
  //pegar somente material de consumo ou permanente do parametro
  se(m.material.tipoMaterial != tipo_material){
    continuar();
  }
  //somente finalizadas
  se((m.tipoMovimento == 'ENTRADA' && m.entradaMaterial.situacaoEntrada != 'FINALIZADA') || 
     (m.tipoMovimento  == 'SAIDA'   && m.saidaMaterial.situacaoSaida != 'FINALIZADA')){
    continuar();
  }
  
  //PARA PEGAR A DESCRICAO DE ACORDO COM A ENTRADA E SAIDA
  descricaoNatureza = ""
  se(m.tipoMovimento == "SAIDA"){
    descricaoNatureza = m.saidaMaterial.naturezaMovimentacao.descricao
  } senao{
    descricaoNatureza = m.entradaMaterial.naturezaMovimentacao.descricao
  }
  
  qtdadeMovimento = m.quantidadeMovimento?:0.0;
  valorUnitario = m.valorUnitarioMovimento?:0.0;
  valorTotalMovimento = m.valorTotalMovimento?:0.0;
  //valorTotalMovimento = qtdadeMovimento * valorUnitario;
  
  chave = [
    tipoMovimento: m.tipoMovimento,
    descricao: descricaoNatureza
  ]
  se(mapaMovimentoMensal[chave]){
    mapaMovimentoMensal[chave] << [valor: mapaMovimentoMensal[chave].valor + valorTotalMovimento]
  }senao{
    mapaMovimentoMensal[chave] = [ descricao: descricaoNatureza, valor: valorTotalMovimento ]
  }
}
imprimir "Mapa Movimentos: $mapaMovimentoMensal"

listaSaidas = []
listaEntradas = []

totalSaidas = 0.0;
totalEntradas = 0.0;
mapaMovimentoMensal.each{ k, v ->
  se(k.tipoMovimento == 'ENTRADA'){
    listaEntradas << [
      descricao: v.descricao,
      valor: v.valor
    ]
    totalEntradas += v.valor;
  }
  se(k.tipoMovimento == 'SAIDA'){
    listaSaidas << [
      descricao: v.descricao,
      valor: v.valor
    ]
    totalSaidas += v.valor;
  }
}


se(totalEntradas == 0){
  listaEntradas << [ descricao: "", valor: 0.0]
}
se(totalSaidas == 0){
  listaSaidas << [ descricao: "", valor: 0.0]
}
totalEstoque = (saldoMesAnterior + totalEntradas) - totalSaidas
imprimir "Entradas: $listaEntradas, Saidas: $listaSaidas, TotalEntradas: $totalEntradas, TotalSaidas: $totalSaidas, TotalEStoque: $totalEstoque"


fonte.inserirLinha(
  nomeEntidade: nomeEntidade,
  municipio: municipioEntidade,
  mes: ""+mes,
  nomeMes: nomeMes,
  ano: ""+ano,
  tipo: tipo_material,
  dataInicial: data_inicial.formatar("dd/MM/yyyy"),
  dataFinal: data_final.formatar("dd/MM/yyyy"),
  saldoMesAnterior: saldoMesAnterior,
  entradas: listaEntradas,
  saidas: listaSaidas,
  
  totalEntradas: totalEntradas,
  totalSaidas: totalSaidas,
  totalEstoque: totalEstoque,
  
  assinantesRelatorio: assinantes
)

retornar fonte;