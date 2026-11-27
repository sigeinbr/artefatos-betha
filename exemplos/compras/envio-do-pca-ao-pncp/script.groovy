def componenteDiversos = importar("pncp_utilitarios_diversos")

pArquivo = parametros.arquivo.valor
ano = parametros.pAno.valor
pAcao = parametros.pAcao.selecionado?.valor
pSequencial = parametros.pSequencial.valor
ambiente = parametros.pAmbiente.selecionado?.valor

if (pAcao != "EXCLUIR" && !pArquivo) { 
  suspender("Para ações do tipo envio é necessário informar um arquivo CSV.")
}
if (pAcao != "ENVIAR" && pAcao != "INSERIR" && !pSequencial) { 
  suspender("Para ações do tipo exclusão é necessário informar um sequencial.")
}

def iIdEntidade = contextoExecucao.idEntidade

dadosOrgaoUnidade = componenteDiversos.fBuscaOrgaoUnidade(iIdEntidade)

def token = dadosOrgaoUnidade.sToken
def codigoUnidade = dadosOrgaoUnidade.sCodigoUnidade
def cnpjOrgao = dadosOrgaoUnidade.sCnpjOrgao

def URL_PRODUCAO = "https://pncp-gateway.betha.cloud/pncp-gateway/v1/api/orgaos/${cnpjOrgao}/pca"
def URL_HOMOLOGACAO = "https://pncp-gateway.test.betha.cloud/pncp-gateway/v1/api/orgaos/${cnpjOrgao}/pca"

if (ambiente == "producao") {
  URL_ENVIO = URL_PRODUCAO
  
} else {
  
  URL_ENVIO = URL_HOMOLOGACAO
  token = null //Inserir TOKEN do ambiente de testes.
  codigoUnidade = null //Inserir codigoUnidade do ambiente de testes.
  
  if (!token) {
    suspender("Para ambiente de homologação é necessário configurar o 'token' e 'codigoUnidade' de homologação.")
  }
}


def URL_EXCLUSAO = "${URL_ENVIO}/${ano}/${pSequencial}"
def URL_CONSULTA = "${URL_ENVIO}/${ano}/consolidado/unidades"

servicoEnvio = getServico(URL_ENVIO, ambiente, token)
servicoExclusao = getServico(URL_EXCLUSAO, ambiente, token)
servicoConsulta = getServico(URL_CONSULTA, ambiente, token)

if (pAcao != "ENVIAR") {
  respostaExlusao = servicoExclusao.DELETE()
  if (respostaExlusao.sucesso()) {
    imprimir "-------------------------------------"
    imprimir "Preparando exclusao"
    imprimir "Exclusao bem sucedida!!"
  } else {
    suspender("Erro na exclusao: " + JSON.escrever(respostaExlusao.conteudo()))
  }
}


// Processar cada linha do arquivo
if (pAcao != "EXCLUIR") {
  imprimir "--------------------------------------"
  imprimir "Preparando envio"
  arquivo = Arquivo.ler(pArquivo, 'txt', [encoding: 'UTF-8'])
  
  numeroItens = []
  def linhas = []
  def contadorLinhas = 0
  def inserirItens = false //Váriavel para verificar quando irá passar a realizar o inserir através da api de inserção, deixando de usar a API principal de envio inicial
  boolean primeiraLinha = true
  
  if(pAcao == 'INSERIR'){
    inserirItens = true
  }
  
  try{
    arquivo.contemProximaLinha()
  }catch (Exception e) {
    imprimir "Erro de execução: Encoding inválido. O arquivo deve estar salvo em CSV, com caracter limitador ; e encoding UTF-8!."
    suspender "Arquivo com codificação inválida. Favor verificar se o mesmo está salvo em CSV, com caracter limitador ; e com encoding UTF-8!"
  }
  
  percorrer(enquanto: { arquivo.contemProximaLinha() }) {
    linha = arquivo.lerLinha()
    
    if (primeiraLinha) {
      if (linha.split(';').size() == 1) {
        suspender("CSV com formato incorreto!! É necessário que o delimitador seja por ';' (Ponto e vírgula).")
      }
      primeiraLinha = false
    } else {
      
      //imprimir 'contadorLinhas: ' + contadorLinhas
      //imprimir 'linha: ' + linha
      
      if(contadorLinhas < 1000 && arquivo.contemProximaLinha()){
        contadorLinhas ++
        linhas.add(processarLinhaCsv(linha)) 
      }else{//Contador atingiu 1000 linhas, irá entrar aqui para fazer o envio

        if(!inserirItens){ //Enviar PCA
          payloadValor = [
            "codigoUnidade": codigoUnidade,
            "anoPca": ano,
            "itensPlano": linhas
          ]
          
          imprimir "Qtd Itens Payload Envio: " + linhas.size()
          imprimir "Payload Envio: ${JSON.escrever(payloadValor)}"
          imprimir "--------------------------------------"
          enviarPca(payloadValor)   
          inserirItens = true
          contadorLinhas = 0
          linhas = []
          
        }else{ //Inserir Itens PCA
          sequencialGerado = consultarPCA(codigoUnidade)
          imprimir 'sequencialGerado: ' + sequencialGerado
          
          payloadValor = linhas
          
          imprimir "Qtd Itens Payload Inserir: " + payloadValor.size()
          imprimir "Payload Inserir: ${JSON.escrever(payloadValor)}"
          imprimir "--------------------------------------"
          inserirItensPca(payloadValor, sequencialGerado, ambiente, token)   
          
          contadorLinhas = 0
          linhas = []
        }
      }
    }
  }
}


def getServico(pUrl, pAmbiente, pToken) {
  return Http.servico(pUrl)
  .cabecalho("Authorization", "Bearer " + pToken)
  .cabecalho("Content-Type", "application/json")
  .cabecalho("ambiente", pAmbiente)
  
}

// Função para enviar PCA
def enviarPca(in_payload) {
  try {
    def resposta = servicoEnvio.POST(in_payload, Http.JSON)
    if (resposta.sucesso()) {
      imprimir "Envio do PCA bem sucedido!!"
    } else {
      conteudoJson = JSON.ler(resposta.conteudo())
      imprimir "Resposta: " + JSON.escrever(conteudoJson)
      imprimir "--------------------------------------"
      if (conteudoJson?.message) {
        suspender(conteudoJson.message)
      } else if (conteudoJson?.erros) {
        suspender(conteudoJson.erros?.mensagem?.unique().join(', '))
      } else {
        suspender(conteudoJson)
      }
    }
    
  } catch (Exception e) {
    suspender("Falha ao enviar PCA ao PNCP: ${e.message}")
  }
}

// Função para inserir itens no PCA
def inserirItensPca(in_payload, sequencial, ambiente, token) {
  esperar 30.segundo
  def URL_INSERIR = "${URL_ENVIO}/${ano}/${sequencial}/itens"
  servicoInserir = getServico(URL_INSERIR, ambiente, token)
  
  try {
    def resposta = servicoInserir.POST(in_payload, Http.JSON)
    if (resposta.sucesso()) {
      imprimir "Envio de itens do PCA bem sucedido!!"
    } else {
      conteudoJson = JSON.ler(resposta.conteudo())
      imprimir "Resposta: " + JSON.escrever(conteudoJson)
      imprimir "--------------------------------------"
      if (conteudoJson?.message) {
        suspender(conteudoJson.message)
      } else if (conteudoJson?.erros) {
        suspender(conteudoJson.erros?.mensagem?.unique().join(', '))
      } else {
        suspender(conteudoJson)
      }
    }
    
  } catch (Exception e) {
    suspender("Falha ao inserir itens no PCA: ${e.message}")
  }
}

// Função para consultar PCA
def consultarPCA(codigoUnidade){
  sequencialPca = 0
  respostaConsulta = servicoConsulta.GET()
  if (respostaConsulta.sucesso()) {
    
    jsonString = respostaConsulta.conteudo()
    conteudoJson = JSON.ler(jsonString.substring(1, jsonString.length() - 1))
    codigoUnidadeRetorno = conteudoJson.codigoUnidade

    imprimir 'codigoUnidade: ' + codigoUnidade
    imprimir 'codigoUnidadeRetorno: ' + codigoUnidadeRetorno
    
    if(codigoUnidadeRetorno == codigoUnidade){
      sequencialPca = conteudoJson.sequencialPca
    }
    
  } else {
    suspender("ERRO NA CONSULTA: Não existe PCA enviado" + (respostaConsulta.conteudo() ? " ou " + JSON.ler(respostaConsulta.conteudo()).message : ""))
  }
  
  retornar sequencialPca 
}

// Função para processar o conteúdo do CSV
def processarLinhaCsv(linhaCsv) {
  
  //imprimir 'linhaCsv: ' + linhaCsv
  
  linhaCsv += "; Coluna Final"
  def colunas = linhaCsv.split(';')
  
  if(!(numeroItens.contains(colunas[3].toInteger()))){
    numeroItens << colunas[3].toInteger()
  }else{
    suspender "Existem itens com numeração repetida. Item: ${colunas[3].toInteger()}"
  }
  
  try{
    return [
      "numeroItem": colunas[3].toInteger(),
      "categoriaItemPca": getCategoriaItemPca(colunas[4]),
      "catalogo": getCatalogo(colunas[5]),
      "classificacaoCatalogo": getClassificacaoCatalogo(colunas[6]),
      "classificacaoSuperiorCodigo": colunas[7],
      "classificacaoSuperiorNome": colunas[8],
      "pdmCodigo": colunas[9],
      "pdmDescricao": colunas[10],
      "codigoItem": colunas[11],
      "descricao": colunas[12],
      "unidadeFornecimento": colunas[13],
      "quantidade": colunas[14]?.replace(".", "").replace(",", ".").toBigDecimal(),
      "valorUnitario": colunas[15]?.replace(".", "").replace(",", ".").toBigDecimal(),
      "valorTotal": colunas[16]?.replace(".", "").replace(",", ".").toBigDecimal(),
      "valorOrcamentoExercicio": colunas[17]?.replace(".", "").replace(",", ".").toBigDecimal(),
      // "renovacaoContrato": colunas[16].toBoolean(), 
      "dataDesejada": getData(colunas[18]),
      "unidadeRequisitante": colunas[19],
      "grupoContratacaoCodigo": colunas[20],
      "grupoContratacaoNome": colunas[21]
    ]
    
  } catch(Exception e){
    imprimir "Item com erro: " + colunas[3]
    imprimir "Dados Item: " + colunas
    imprimir "--------------------------------------"
    suspender "Foram identificados itens com erro em seu cadastro na planilha. Favor revisar o Log de execução gerado."
    
  }
}


// FUNÇÕES UTILITÁRIAS
def getCategoriaItemPca(catItem) {
  if (Numeros.ehNumero(catItem)) {
    return catItem
  } else {  
    mapCategoriaItemPca = [
      "Material": "1",
      "Serviço": "2",
      "Obras": "3",
      "Serviços de Engenharia": "4",
      "Soluções de TIC": "5",
      "Locação de Imóveis": "6",
      "Alienação/Concessão/Permissão": "7",
      "Obras e Serviços de Engenharia": "8"
    ]
    return mapCategoriaItemPca[catItem.trim()]?:""
  }
}

def getCatalogo(catItem) {
  if (Numeros.ehNumero(catItem)) {
    return catItem
  } else {  
    mapCatalogo = [
      "CNBS (Catálogo Nacional de Bens e Serviços)": "1",
      "Catálogo de bens e serviços do Compras.gov.br": "1",
      "Outros": "2",
    ]
    return mapCatalogo[catItem.trim()]?:""
  }
}

def getClassificacaoCatalogo(catItem) {
  if (Numeros.ehNumero(catItem)) {
    return catItem
  } else {  
    maptClassificacaoCatalogo = [
      "Material": "1",
      "Serviço": "2",
    ]
    return maptClassificacaoCatalogo[catItem.trim()]?:""
  }
}

def getData(data) {
  Date.parse("dd/MM/yyyy", data).format("yyyy-MM-dd")
  
}