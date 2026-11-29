def listFonteDados = []
// declarando um mapa
def mapaDados = [:];

/***********************
Criação do Arquivo
************************/
escreveUnidades = Arquivo.novo("dados_proj_atv.txt", 'txt', [encoding: 'iso-8859-1' ]);
escreveUnidades.escrever("/");
escreveUnidades.novaLinha();
escreveUnidades.escrever("Dados_Proj_Atv");
escreveUnidades.novaLinha();
escreveUnidades.escrever("Ano;Mes;Orgao;Unidade;Funcao;Programa;Proj_Atv;Desc_Proj_Atv;Orcado;Suplementado;Anulado;EmpenhadoMes;EmpenhadoAteMes");
escreveUnidades.novaLinha();

def readZip = Arquivo.ler(parametros.arquivoConsolida.valor,'zip')
for(it in readZip){
  imprimir "Lendo o Arquivo : ${it.nome}"
  def fileCSV = Arquivo.ler(it.arquivo,'csv')
  percorrer(enquanto: { fileCSV.contemProximaLinha() }) {
    listFonteDados.add(JSON.ler(fileCSV.lerLinha()))
  }
}

//imprimir "Tamanho Fonte Antes : ${listFonteDados.size()}"
/*listFonteDados = listFonteDados.findAll{
  it.naturezaDespesaEmpenho.id > 0
}*/
//imprimir "Tamanho Fonte Depois : ${listFonteDados.size()}"

for(item in listFonteDados){
  chave = [
    entidade: item.entidade.id,
    exercicioAno: item.exercicio.ano,
    mesGeracao: item.mes,
    numOrgao: Caracteres.esquerda(item.despesa.organograma.numero,2),
    numUnidade: Caracteres.subTexto(item.despesa.organograma.numero, 2, 3),    
    numFuncao: item.despesa.funcao.numero,
    numPrograma: item.despesa.programa.numero,
    numProjAtv: item.despesa.acao.numero,
    numDescrProjAtv: item.despesa.acao.descricao.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-").substituir("“","'").substituir("”","'").substituir("\r","").substituir("’","'").substituir("...",".").substituir("..",".")
  ];
  
  se(!mapaDados[chave]) {
    mapaDados[chave] = [
      valorOrcado: 0,
      valorSuplementado: 0,
      valorAnulado: 0,
      valorEmpenhadoMes: 0,
      valorEmpenhadoAteMes: 0
    ]
  }

  wValorOrcado = mapaDados[chave].valorOrcado + Numeros.arredonda(BigDecimal.valueOf(Numeros.numero(String.valueOf(item.valorOrcado))),2);
  wValorSuplementado = mapaDados[chave].valorSuplementado + Numeros.arredonda(BigDecimal.valueOf(Numeros.numero(String.valueOf(item.valorCreditoAlteracaoOrcamentaria))),2); 
  wValorAnulado = mapaDados[chave].valorAnulado + Numeros.arredonda(BigDecimal.valueOf(Numeros.numero(String.valueOf(item.valorOrigemAlteracaoOrcamentaria))) ,2);
  if(item.naturezaDespesaEmpenho.id > 0){
    wValorEmpenhadoMes = mapaDados[chave].valorEmpenhadoMes + Numeros.arredonda(BigDecimal.valueOf(Numeros.numero(String.valueOf(item.valorEmpenhado))) ,2);
    wValorEmpenhadoAteMes = mapaDados[chave].valorEmpenhadoAteMes + Numeros.arredonda(BigDecimal.valueOf(Numeros.numero(String.valueOf(item.valorEmpenhadoAteMes))) ,2);
  }else{
    wValorEmpenhadoMes = mapaDados[chave].valorEmpenhadoMes 
    wValorEmpenhadoAteMes = mapaDados[chave].valorEmpenhadoAteMes
  }
  
  mapaDados[chave] = [
    valorOrcado: wValorOrcado,
    valorSuplementado: wValorSuplementado,
    valorAnulado: wValorAnulado,
    valorEmpenhadoMes: wValorEmpenhadoMes,
    valorEmpenhadoAteMes: wValorEmpenhadoAteMes
  ]
}


//imprimir mapaDados;
mapaDados.each{ k, v ->
  dados = "$k.exercicioAno;$k.mesGeracao;$k.numOrgao;$k.numUnidade;$k.numFuncao;$k.numPrograma;$k.numProjAtv;$k.numDescrProjAtv;"+
    "$v.valorOrcado;$v.valorSuplementado;$v.valorAnulado;$v.valorEmpenhadoMes;$v.valorEmpenhadoAteMes";
  //imprimir dados;
  escreveUnidades.escrever(dados);
  escreveUnidades.novaLinha();
}

Resultado.arquivo(escreveUnidades);
retornar escreveUnidades;

