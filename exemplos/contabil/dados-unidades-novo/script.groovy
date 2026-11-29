def listFonteDados = []
// declarando um mapa
def mapaUnidades = [:];

/***********************
Criação do Arquivo
************************/
escreveUnidades = Arquivo.novo("dados_unidades.txt", 'txt', [encoding: 'iso-8859-1' ]);
escreveUnidades.escrever("/");
escreveUnidades.novaLinha();
escreveUnidades.escrever("Dados_Unidades");
escreveUnidades.novaLinha();
escreveUnidades.escrever("Ano;Mes;Orgao;Unidade;Orcado;Suplementado;Anulado;EmpenhadoMes;EmpenhadoAteMes");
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
    numUnidade: Caracteres.subTexto(item.despesa.organograma.numero, 2, 3)    
  ];
  
  se(!mapaUnidades[chave]) {
    mapaUnidades[chave] = [
      valorOrcado: 0,
      valorSuplementado: 0,
      valorAnulado: 0,
      valorEmpenhadoMes: 0,
      valorEmpenhadoAteMes: 0
    ]
  }
  

  wValorOrcado = mapaUnidades[chave].valorOrcado + Numeros.arredonda(BigDecimal.valueOf(Numeros.numero(String.valueOf(item.valorOrcado))),2);
  wValorSuplementado = mapaUnidades[chave].valorSuplementado + Numeros.arredonda(BigDecimal.valueOf(Numeros.numero(String.valueOf(item.valorCreditoAlteracaoOrcamentaria))),2); 
  wValorAnulado = mapaUnidades[chave].valorAnulado + Numeros.arredonda(BigDecimal.valueOf(Numeros.numero(String.valueOf(item.valorOrigemAlteracaoOrcamentaria))) ,2);
  if(item.naturezaDespesaEmpenho.id > 0){
    wValorEmpenhadoMes = mapaUnidades[chave].valorEmpenhadoMes + Numeros.arredonda(BigDecimal.valueOf(Numeros.numero(String.valueOf(item.valorEmpenhado))) ,2);
    wValorEmpenhadoAteMes = mapaUnidades[chave].valorEmpenhadoAteMes + Numeros.arredonda(BigDecimal.valueOf(Numeros.numero(String.valueOf(item.valorEmpenhadoAteMes))) ,2);
  }else{
    wValorEmpenhadoMes = mapaUnidades[chave].valorEmpenhadoMes 
    wValorEmpenhadoAteMes = mapaUnidades[chave].valorEmpenhadoAteMes
  }
  
  mapaUnidades[chave] = [
    valorOrcado: wValorOrcado,
    valorSuplementado: wValorSuplementado,
    valorAnulado: wValorAnulado,
    valorEmpenhadoMes: wValorEmpenhadoMes,
    valorEmpenhadoAteMes: wValorEmpenhadoAteMes
  ]
}


//imprimir mapaUnidades;
mapaUnidades.each{ k, v ->
//  imprimir "$k.exercicioAno;$k.mesGeracao;$k.numOrgao;$k.numUnidade;$v.valorOrcado;$v.valorSuplementado;$v.valorAnulado;$v.valorEmpenhadoMes;$v.valorEmpenhadoAteMes";
  escreveUnidades.escrever("$k.exercicioAno;$k.mesGeracao;$k.numOrgao;$k.numUnidade;$v.valorOrcado;$v.valorSuplementado;$v.valorAnulado;$v.valorEmpenhadoMes;$v.valorEmpenhadoAteMes");
  escreveUnidades.novaLinha();
}

Resultado.arquivo(escreveUnidades);
retornar escreveUnidades;

