// parâmetros
idEntidade = "" + parametros.idEntidade + ""
dataHora = "" + parametros.dataHoraControleEnvio + ""
data =  "" + parametros.dataPrimeiroEnvio + ""

dataHora =  (dataHora == "" ? data : dataHora) 
ano = Caracteres.esquerda(dataHora,4);

// cria o arquivo do transparencia zip e txt
def fileZip = Arquivo.novo('arquivo_zip.zip','zip')

/*
* Gerar dados fonte movimentacao despesa natureza
*/

anoEnvio = Integer.valueOf(data.toString().esquerda(4))
anoFim = Integer.valueOf(ano)

/*anoEnvio = 2018
anoFim = 2018*/

imprimir "Busca Fonte Dados : ${anoEnvio} - ${anoFim}"

// TODO : Comentar isso depois 
anoFim = anoEnvio


// declarando um mapa
for(ano in anoEnvio..anoFim){
  def arq = Arquivo.novo("dados_fonte_${ano}.csv",'csv')
  //for(mes in 1..12){
    // Atribui os dados da fonte de dados a uma variavel
    movimentacaoContabilDespesaNatureza = Dados.contabilidade.v1.movimentacaoContabilDespesaNatureza;
    campos = "id,exercicio.ano,entidade.id,mes,despesa.id," + 
      "despesa.organograma(id,numero),despesa.funcao(id,numero),despesa.acao(id,numero,descricao),despesa.programa(id,numero),despesa.natureza(id,numero,descricao),"+
      "naturezaDespesaEmpenho(id,numero,descricao),naturezaDespesa(id,descricao,numero)," + 
      "valorOrcado,valorCreditoAlteracaoOrcamentaria,valorOrigemAlteracaoOrcamentaria,valorEmpenhado,valorEmpenhadoAteMes";
    //criterio = "exercicio.ano = $ano and entidade.id = $idEntidade and mes = $mes"; // TODO : 
    criterio = "exercicio.ano = $ano and entidade.id = $idEntidade";
    for(item in movimentacaoContabilDespesaNatureza.busca(campos:campos,criterio:criterio)){
      def line = [
        entidade : item.entidade ,
        exercicio : item.exercicio,
        despesa : item.despesa,
        mes : item.mes,
        naturezaDespesa : item.naturezaDespesa,
        naturezaDespesaEmpenho : item.naturezaDespesaEmpenho,
        valorCreditoAlteracaoOrcamentaria : BigDecimal.valueOf(Numeros.arredonda(item.valorCreditoAlteracaoOrcamentaria,2)),
        valorOrigemAlteracaoOrcamentaria : BigDecimal.valueOf(Numeros.arredonda(item.valorOrigemAlteracaoOrcamentaria,2)),
        valorEmpenhado: BigDecimal.valueOf(Numeros.arredonda(item.valorEmpenhado,2)),
        valorOrcado: BigDecimal.valueOf(Numeros.arredonda(item.valorOrcado,2)),
        valorEmpenhadoAteMes:  BigDecimal.valueOf(Numeros.arredonda(item.valorEmpenhadoAteMes,2))          
      ]
      arq.escrever("${JSON.escrever(line)}")
      arq.novaLinha()
    }
  //}
  fileZip.adicionar(arq)
}

Resultado.arquivo(fileZip)
retornar fileZip