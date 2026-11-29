def listFonteDados = []
// declarando um mapa
def mapaOrganogramas = [:];

/***********************
Criação do Arquivo
************************/
def escreveMovimentoOrgao = Arquivo.novo("orgaos.txt");
escreveMovimentoOrgao.escrever("/");
escreveMovimentoOrgao.novaLinha();
escreveMovimentoOrgao.escrever("Dados_Orgao");
escreveMovimentoOrgao.novaLinha();
escreveMovimentoOrgao.escrever("Ano;Mes;Orgao;Orcado;Suplementado;Anulado;EmpenhadoMes;EmpenhadoAteMes");
escreveMovimentoOrgao.novaLinha();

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
    numOrgao: Caracteres.esquerda(item.despesa.organograma.numero,2)
  ];
  
  se(!mapaOrganogramas[chave]) {
    mapaOrganogramas[chave] = [
      valorOrcado: 0,
      valorSuplementado: 0,
      valorAnulado: 0,
      valorEmpenhadoMes: 0,
      valorEmpenhadoAteMes: 0
    ]
  }

  wValorOrcado = mapaOrganogramas[chave].valorOrcado + Numeros.arredonda(BigDecimal.valueOf(Numeros.numero(String.valueOf(item.valorOrcado))),2);
  wValorSuplementado = mapaOrganogramas[chave].valorSuplementado + Numeros.arredonda(BigDecimal.valueOf(Numeros.numero(String.valueOf(item.valorCreditoAlteracaoOrcamentaria))),2); 
  wValorAnulado = mapaOrganogramas[chave].valorAnulado + Numeros.arredonda(BigDecimal.valueOf(Numeros.numero(String.valueOf(item.valorOrigemAlteracaoOrcamentaria))) ,2);
  
  if(item.naturezaDespesaEmpenho.id > 0){
    wValorEmpenhadoMes = mapaOrganogramas[chave].valorEmpenhadoMes + Numeros.arredonda(BigDecimal.valueOf(Numeros.numero(String.valueOf(item.valorEmpenhado))) ,2);
    wValorEmpenhadoAteMes = mapaOrganogramas[chave].valorEmpenhadoAteMes + Numeros.arredonda(BigDecimal.valueOf(Numeros.numero(String.valueOf(item.valorEmpenhadoAteMes))) ,2);
  }else{
    wValorEmpenhadoMes = mapaOrganogramas[chave].valorEmpenhadoMes 
    wValorEmpenhadoAteMes = mapaOrganogramas[chave].valorEmpenhadoAteMes
  }
  
  mapaOrganogramas[chave] = [
    valorOrcado: wValorOrcado,
    valorSuplementado: wValorSuplementado,
    valorAnulado: wValorAnulado,
    valorEmpenhadoMes: wValorEmpenhadoMes,
    valorEmpenhadoAteMes: wValorEmpenhadoAteMes
  ]
}

//imprimir mapaOrganogramas;
mapaOrganogramas.each{ k, v ->
//  imprimir "$k.exercicioAno;$k.mesGeracao;$k.numOrgao;$v.valorOrcado;$v.valorSuplementado;$v.valorAnulado;$v.valorEmpenhadoMes;$v.valorEmpenhadoAteMes";
  escreveMovimentoOrgao.escrever("$k.exercicioAno;$k.mesGeracao;$k.numOrgao;$v.valorOrcado;$v.valorSuplementado;$v.valorAnulado;$v.valorEmpenhadoMes;$v.valorEmpenhadoAteMes");
  escreveMovimentoOrgao.novaLinha();
}

Resultado.arquivo(escreveMovimentoOrgao);
retornar escreveMovimentoOrgao;