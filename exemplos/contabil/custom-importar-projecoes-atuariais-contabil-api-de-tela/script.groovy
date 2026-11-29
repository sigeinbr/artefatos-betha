// CRIADO POR pedro.correa (CUSTOM) em 02/05/2025 COM BASE NO TICKET 50999

/*
leitura de arquivo que tenha os campos ano, valorContribuicaoPatronal, valorReceita, valorDespesa, valorDeficitRpps
A API pede alguns valores que virão do parâmetro e mais um campo do tipo lista que receberá um array com os valores do arquivo

esses dados serão importados como projeção atuarial previdenciária ou projeção atuarial de plano financeiro conforme parâmetro marcado

delimitador: ;
separador de decimal: ponto (não usar vírgula)
*/

//parametros
p_atuario = parametros.p_atuario.selecionado.valor
p_database = parametros.p_database.valor
p_tipo_projecaoAtuarial = parametros.p_tipo_projecaoAtuarial.selecionado.valor
p_saldoFinanceiro = parametros.p_saldoFinanceiro.valor?:0
p_LOA = parametros.p_LOA.selecionado.valor
p_arquivoCSV = parametros.p_arquivoCSV.valor
p_authorization = parametros.p_authorization.valor
p_userAccess = parametros.p_userAccess.valor
p_appContext = parametros.p_appContext.valor

//buscando ano da LOA
Loa = Dados.contabilidade.v1.loa.busca(campos: "exercicio.ano", criterio:"id = $p_LOA", primeiro:true)

urlEnvio = ""
existeProjecao_id = 0
ids_saldos = [:]

// DEFININDO QUAL API SERÁ USADA COM BASE NO TIPO ESCOLHIDO E SE JÁ EXISTE OU NÃO PROJEÇÃO
se(p_tipo_projecaoAtuarial == "PREVIDENCIARIAS"){
  urlEnvio = "https://con-api-rest.betha.cloud/contabilidade/api/contabil/projecoes-atuariais-previdenciario"
  
  //verificando se a projeção atuarial já existe
  criterioPA = "atuario.id = $p_atuario and ano = $Loa.exercicio.ano"
  existeProjecao_id = Dados.contabilidade.v1.projecaoAtuarialContabilidade.busca(campos:"id", criterio:criterioPA, primeiro:true)
  
  se(existeProjecao_id?:false){
    urlEnvio = "$urlEnvio/$existeProjecao_id.id"
    
    // pegando ids do saldos de cada ano da projeção já existente
    fontePAPFSC = Dados.contabilidade.v1.projecaoAtuarialSaldosContabilidade;
    ids_saldos = fontePAPFSC.busca(campos:"id, ano.ano", criterio:"projecaoAtuarial.id = $existeProjecao_id.id").groupBy{it.ano.ano.toString()}
  }
}senao{
  urlEnvio = "https://con-api-rest.betha.cloud/contabilidade/api/contabil/projecoes-atuariais-plano-financeiro"
  
  //verificando se a projeção atuarial já existe
  criterioPA = "atuario.id = $p_atuario and ano = $Loa.exercicio.ano"
  existeProjecao_id = Dados.contabilidade.v1.projecaoAtuarialPlanoFinanceiroContabilidade.busca(campos:"id", criterio:criterioPA, primeiro:true)
  
  se(existeProjecao_id?:false){
    urlEnvio = "$urlEnvio/$existeProjecao_id.id"
    
    // pegando ids do saldos de cada ano da projeção já existente
    fontePAPFSC = Dados.contabilidade.v1.projecaoAtuarialPlanoFinanceiroSaldosContabilidade;
    ids_saldos = fontePAPFSC.busca(campos:"id, ano.ano", criterio:"projecaoAtuarial.id = $existeProjecao_id.id").groupBy{it.ano.ano.toString()}
  }
}

//importando arquivo
arquivoCSV = Arquivo.ler(p_arquivoCSV,"csv")

tentar{
  listaSaldos = []
  num_linhaArquivo = 1
  
  percorrer(enquanto:{arquivoCSV.contemProximaLinha()}){
    linhaCSV = arquivoCSV.lerLinha().split(";")
    imprimir "linhaCSV: ${linhaCSV}"
    
    se(Numeros.ehNumero(linhaCSV[0]) && Numeros.ehNumero(linhaCSV[1]) && Numeros.ehNumero(linhaCSV[2]) &&
       Numeros.ehNumero(linhaCSV[3]) && Numeros.ehNumero(linhaCSV[4])
      ){
      //verificando se o usuário está seguindo a regra dos anos
      se(Numeros.numero(linhaCSV[0]) < (Loa.exercicio.ano - 1) || Numeros.numero(linhaCSV[0]) > (Loa.exercicio.ano + 73)){
        suspender("O arquivo deve conter do ano anterior ao ano do exercício da projeção até 73 anos depois, revise seu arquivo, o arquivo contém o ano ${Numeros.numero(linhaCSV[0])}")
      }
      
      linhaSaldo = [
        ano: Numeros.numero(linhaCSV[0]),
        valorContribuicaoPatronal: Numeros.numero(linhaCSV[1]),
        valorReceita: Numeros.numero(linhaCSV[2]),
        valorDespesa: Numeros.numero(linhaCSV[3]),
        valorDeficitRpps: Numeros.numero(linhaCSV[4]),
        isExercicioLogado: (Numeros.numero(linhaCSV[0]) == Loa.exercicio.ano)
      ]
      
      //adicionando o id das linhas de saldo por ano caso o registro já exista
      se(existeProjecao_id?:false){
        se(ids_saldos[linhaCSV[0].trim()]?:false){
          linhaSaldo += [id:ids_saldos[linhaCSV[0].trim()].id[0]]
        }senao{
          suspender("Não foi possível editar a projeção, o ano ${linhaCSV[0]} não existe na projeção de $Loa.exercicio.ano")
        }
      }
    }senao{
      suspender("ERRO ARQUIVO: verifique a linha $num_linhaArquivo do arquivo")
    }
    
    listaSaldos << linhaSaldo
    
    num_linhaArquivo++;
  }
  
  // montando conteudo do POST/PUT
  conteudo = [
    atuario: [
      id: Numeros.numero(p_atuario)
    ],
    saldoFinanceiro: p_saldoFinanceiro,
    dataBaseCalculo: p_database.formatar("yyyy-MM-dd"),
    saldos: listaSaldos
  ]
}tratar{
  suspender("ERRO TALVEZ NO ARQUIVO: $excecao")
}

imprimir "ids_saldos: ${ids_saldos}"
imprimir "teste: ${JSON.escrever(conteudo)}"
imprimir "urlEnvio: $urlEnvio"

// fazendo POST ou PUT
requisicao = null
se(existeProjecao_id?:false){
  requisicao = Http.servico(urlEnvio)
  .cabecalho("content-type","application/json;charset=UTF-8")
  .cabecalho("user-access",p_userAccess)
  .cabecalho("app-context",p_appContext)
  .cabecalho("authorization",p_authorization)
  requisicao = requisicao.PUT(JSON.escrever(conteudo), Http.JSON)
}senao{
  requisicao = Http.servico(urlEnvio)
  .cabecalho("content-type","application/json;charset=UTF-8")
  .cabecalho("user-access",p_userAccess)
  .cabecalho("app-context",p_appContext)
  .cabecalho("authorization",p_authorization)
  requisicao = requisicao.POST(JSON.escrever(conteudo), Http.JSON)
}

se(requisicao.codigo() in 200..205){
  imprimir "RESULTADO: ${requisicao.codigo()} == ${requisicao.conteudo()}"
}senao{
  se(existeProjecao_id?:false){
    suspender("ERRO PUT: ${JSON.ler(requisicao.conteudo())}")
  }senao{
    suspender("ERRO POST: ${JSON.ler(requisicao.conteudo())}")
  }
}