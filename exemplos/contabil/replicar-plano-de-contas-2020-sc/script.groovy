idParamBase = parametros.planoOrigem.selecionado.valor
idParamDestino = parametros.planoDestino.selecionado.valor
token = parametros.token.valor
token = "Bearer ".concat(token)
tokenDiretoria = "Bearer <REDIGIDO>"
final dataVigenciaIni = Datas.data(2020,1,1).formatar('yyyy-MM-dd')
final dataVigenciaFim = Datas.data(2020,12,31).formatar('yyyy-MM-dd')


fonteParametroEscrituracao = Dados.contabilidade.v1.parametroEscrituracao.busca(campos: "configuracao(id, descricao), id",criterio: "id = $idParamBase",primeiro : true)
idConfigBase = fonteParametroEscrituracao.configuracao.id

fonteParametroEscrituracao = Dados.contabilidade.v1.parametroEscrituracao.busca(campos: "configuracao(id, descricao), id",criterio: "id = $idParamDestino",primeiro : true)
idConfigDestino = fonteParametroEscrituracao.configuracao.id


/*imprimir idConfigBase
imprimir idConfigDestino*/
//idConfigBase = 1001

// consulta configuração de plano de contas
url = "https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api/configuracoes-planos-contas/$idConfigBase"
consulta = Http.servico(url).cabecalho('Authorization' , token).GET()
if(consulta.codigo() != 200){
  suspender("Erro ao consultar o a configuração de plano de contas, verfique seus parâmetros e tente executar o processo novamente! \n" + consulta.conteudo())
}
resultado = consulta.json()
if(resultado.size() == 0){
  suspender("Não foi possível identificar a configuração de plano de contas $fonteParametros.configuracao.nome !")
}

def niveis = []
for(dados in resultado.content.niveis){ 
  niveis << [
    nivel : dados.nivel, 
    digitos : dados.digitos,
    separador : dados.separador['key'],
    descricao : dados.descricao
  ]
}

/*niveis = []
niveis << [nivel : 1  , digitos : 1, separador : "NENHUM" , descricao : "Classe" ]
niveis << [nivel : 2  , digitos : 1, separador : "PONTO", descricao : "Grupo"]
niveis << [nivel : 3  , digitos : 1, separador : "PONTO", descricao : "Subgrupo"]
niveis << [nivel : 4  , digitos : 1, separador : "PONTO", descricao : "Elemento"]
niveis << [nivel : 5  , digitos : 1, separador : "PONTO", descricao : "Subelemento"]
niveis << [nivel : 6  , digitos : 2, separador : "PONTO", descricao : "Item"]
niveis << [nivel : 7  , digitos : 2, separador : "PONTO", descricao : "Subitem"]
niveis << [nivel : 8  , digitos : 2, separador : "PONTO", descricao : "Detalhamento Nivel 8"]
niveis << [nivel : 9  , digitos : 2, separador : "PONTO", descricao : "Detalhamento Nivel 9"]
niveis << [nivel : 10 , digitos : 6, separador : "PONTO", descricao : "Detalhamento Nivel 10"]
*/

getMascara = { param ->
    tamanho = param.tamanho()
    masc = ""
    nivel = 0
    baseTxt = 0
    for(i in niveis.sort{it.nivel}){
        if(i.separador == "PONTO"){ masc += "."}
        complementar = param.subTexto(baseTxt,i.digitos)
        masc += complementar
        baseTxt = (baseTxt +  i.digitos)
        //achanado o nível
        ZEROS = ""
        for(xi in 1..i.digitos){ ZEROS += "0"}
        if(complementar != ZEROS){
            nivel = i.nivel
        }
    }
    return [mascaraFormatada:  masc , nivel : nivel, mascara : param ]
}

def niveisAux = niveis
for(i in 0..9){
    niveisAux[i].remove('descricao')
    if(niveisAux[i]['separador'] == "NENHUM") { 
        niveisAux[i]['separador'] = "" 
    }else{
        niveisAux[i]['separador'] = "."
    }
}

getContaPai = { param ->
    masc = param.mascaraFormatada.replace('.','')
    tamanho = niveisAux.digitos.sum()
    tamNivel =  niveisAux.findAll{it -> it.nivel <= param.nivel}.digitos.sum()   
    mascPai = masc.take((tamNivel - niveisAux[param.nivel-1].digitos))
    for(count in 1..((tamanho - tamNivel) + niveisAux[param.nivel-1].digitos)){ mascPai += "0"} 
    return mascPai 
}


def setContaPai = { param ->
    nivelPai = param.dadosConta.nivel - 1
    for(i = nivelPai ; i > 0 ; i--){
        tamanhoNivel = niveis.findAll{it -> it.nivel <= i}.digitos.sum()
        complemento = param.dadosConta.mascara.tamanho() - tamanhoNivel
        mascaraPai = param.dadosConta.mascara.take(tamanhoNivel).concat("0".multiply(complemento))
        if(!param.map[mascaraPai]){        
            dadosContaPai = getMascara(mascaraPai)
            param.map["$mascaraPai"] = [ 
                mascara : dadosContaPai.mascara ,
                mascaraFormatada : dadosContaPai.mascaraFormatada,
                descricao : param.descricao,
                tipo : "SINTETICO",
                nivel : dadosContaPai.nivel,
                funcao : ".",
                dataVigenciaInicial : dataVigenciaIni,
                dataVigenciaFinal : dataVigenciaFim
            ]
        }else{
            break
        }
    }
    return param.map
}


//3.2.5.1.0.00.00.00.00.000000
//exercicio = 2020
//idConfigBase = 1001 ;
camposContas = "id, mascara, mascaraFormatada, mascaraFormatadaReduzida, camposAdicionais(padrao(conta_stn)), descricao, tipo, nivel, funcao, dataVigenciaInicial, dataVigenciaFinal,"
camposContas += "contaContabilPai(id, mascara, mascaraFormatada, mascaraFormatadaReduzida, descricao, tipo, nivel, contaContabilPai(id, mascara, mascaraFormatada, mascaraFormatadaReduzida, descricao, tipo,nivel))"
//fonteContasContabeis = Dados.contabilidade.v1.contaContabil.busca(campos:camposContas,criterio:"configuracao.id = $idConfigBase and id in (522752,522753)")
fonteContasContabeis = Dados.contabilidade.v1.contaContabil.busca(campos:camposContas,criterio:"configuracao.id = $idConfigBase")

mapContas = [:]
for(contas in fonteContasContabeis){
    //contas?.camposAdicionais?.padrao?.conta_stn
    mapContas[contas.mascara] = [
        mascara : contas.mascara ,
        mascaraFormatada : contas.mascaraFormatada,
        descricao : contas.descricao,
        tipo : contas.tipo,
        nivel : contas.nivel,
        funcao : contas?.funcao?:".",
        dataVigenciaInicial : contas.dataVigenciaInicial.formatar('yyyy-MM-dd'),
        dataVigenciaFinal : contas.dataVigenciaFinal.formatar('yyyy-MM-dd'),
      //  camposAdicionais : [ variavel : "conta_stn"]
        contasPai1 : contas?.contaContabilPai?.mascara?:null,
        contasPai2 : contas?.contaContabilPai?.contaContabilPai?.mascara?:null
    ]
}



//userAccess = "<REDIGIDO>" // diretoria de produtos
//System.setProperty(Dados.USER_ACCESS, userAccess)
//System.setProperty(Dados.AUTHORIZATION, "Bearer $token") // Token
//System.setProperty(Dados.BASE_URL, "https://contabilidade-fontes-dados.cloud.betha.com.br")
//System.setProperty(ENV, PROD)

fonte = Dados.contabilidade.v1.fonteAdicionalPlanosContasAlteracoes
fonte = fonte.busca(campos: "funcao, descricao, acao, mascara, tipo",parametros:["_uf":"SC","exercicio":2019])
for( it in fonte){
    dadosConta = getMascara(it.mascara)
    //imprimir dadosConta
    if(mapContas[it.mascara]){ // exclusão ou alteração
        if(it.acao == "INCLUSAO"){ imprimir "@ Contas que deveriam ser incluidas porem já existem no plano de contas da entidade : $it.mascara" ;  continue ; }
        // regras para exclusão
        if(it.tipo == mapContas[it.mascara].tipo){ // caso as contas tenham o mesmo tipo finaliza a conta
            mapContas.remove(it.mascara) // conta deletada
        }else{ // caso as contas não tenham o mesmo tipo, aplicamos regras para exclusão
            imprimir "Definir regra para exclusão -> Dados do tribunal : $it.mascara >> $it.tipo  / Dados da Entidade : ${mapContas[it.mascara].mascara} >> ${mapContas[it.mascara].tipo}"
            if(mapContas[it.mascara].tipo == "SINTETICO"){ // caso caia nessa validação é porque a conta segundo o tribunal era para ser analitica
                // TODO : caso acharmos falha na rotina, podemos adicionar no filtro a conta pai 2 como base de busca
                if(mapContas.findAll{aux99 -> aux99.value.contasPai1 == mapContas[it.mascara].mascara || aux99.value.contasPai2 == mapContas[it.mascara].mascara}.size() > 0){ // verifica se a conta sintetica é pai de alguma outra conta
                    mapDeleteContas = mapContas.findAll{aux1 -> aux1.value.contasPai2 == mapContas[it.mascara].mascara}
                    // remove todas as contas que são filhas da conta sintetica
                    mapDeleteContas.each{ k, v ->
                        mapContas.remove(k)
                    }
                    mapDeleteContas = mapContas.findAll{aux3 -> aux3.value.contasPai1 == mapContas[it.mascara].mascara}
                    // remove todas as contas que são filhas da conta sintetica
                    mapDeleteContas.each{ k, v ->
                        mapContas.remove(k)
                    }
                    mapContas.remove(it.mascara) // remove a conte sintetica pai, para finalizar o processo.
                }else{
                    // deletar a conta sintetica para depois deletar a analitica
                    mapContas.remove(it.mascara)
                }
            }
        }
    }else{ //inclusão
        if(it.acao == "EXCLUSAO"){ imprimir "# Conta que deveriam ser excluidas mais não existe no plano atual da prefeitura: $it.mascara" ;  continue ; }
        // TODO : atendes de incluir, verificar se existe uma conta pai desse cara ?
        //dadosConta.mascara.susbtituir(".","")
        // verificando as contas sinteticas 'pai' para verificar se precisa ou não inserir...
        mapContas = setContaPai([dadosConta : dadosConta , map : mapContas , descricao : it.descricao])
        mapContas[it.mascara] = [
                mascara : it.mascara ,
                mascaraFormatada : dadosConta.mascaraFormatada,
                descricao : it.descricao,
                tipo : ((it.tipo == "Sintético") ? "SINTETICO" : "ANALITICO"),
                nivel : dadosConta.nivel,
                funcao : it?.funcao?:".",
                dataVigenciaInicial : dataVigenciaIni,
                dataVigenciaFinal : dataVigenciaFim
        ]
//        imprimir mapContas[it.mascara]
    }
}


arqPlanoContas = Arquivo.novo("arquivoPlanoContas.csv" , 'txt')
arqPlanoContas.escrever("mascara|descricao|funcao|tipo|nivel|dataVigenciaInicial|dataVigenciaFinal")
arqPlanoContas.novaLinha()

 for(map in mapContas.sort{a,b -> a.key <=> b.key ?: a.value.nivel <=> b.value.nivel}){

    arqPlanoContas.escrever(map.value.mascara + "|")
    arqPlanoContas.escrever(map.value.descricao + "|")
    arqPlanoContas.escrever(String.valueOf(map?.value?.funcao?:"") + "|")
    arqPlanoContas.escrever(map.value.tipo + "|")
    arqPlanoContas.escrever(String.valueOf(map.value.nivel) + "|")
    arqPlanoContas.escrever(String.valueOf(map.value.dataVigenciaInicial) + "|")
    arqPlanoContas.escrever(String.valueOf(map.value.dataVigenciaFinal))
    arqPlanoContas.novaLinha()
}

Resultado.arquivo(arqPlanoContas)

// verificando se o plano novo possui contas

idPlanoContas = idConfigDestino 
isConta = Dados.contabilidade.v1.contaContabil.busca(campos:"id",criterio:"configuracao.id = $idPlanoContas", primeiro : true)?.id
/*if(isConta){
  suspender " O plano de contas selecionado para inserção de dados já possui contas! \n Por favor verficar os parâmetros Plano Contas Destino e Plano Contas Origem!"
}*/


arqLogLotes = Arquivo.novo('logLotes.txt','txt')
for(pag in mapContas.sort{a,b -> a.key <=> b.key ?: a.value.nivel <=> b.value.nivel}.values().collate(50)){
  JSONenvio = []
  count = 0
  for(i in 0..49){
    count++

    if(!pag[i]){imprimir "Problemas >> ".concat("indice $i para o map  >> $pag") ; continue ;}

    array = [
      idIntegracao : String.valueOf(count) ,
      content : [
        configuracao : [
          id : Integer.valueOf(String.valueOf(idPlanoContas))
        ],
        mascara : pag[i].mascara ,
        descricao : pag[i].descricao ,
        tipo : pag[i].tipo ,
        funcao : pag[i]?.funcao?:"." ,
        dataVigenciaInicial : dataVigenciaIni ,
        dataVigenciaFinal : dataVigenciaFim
      ]
    ]
    //imprimir array
    JSONenvio << array
  }
  imprimir  JSONenvio
  API = "https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api/contas-contabeis"
  servico = Http.servico(API)
      //.cabecalho('Authorization' , tokenDiretoria)
      .cabecalho('Authorization' , token)
      .POST(JSONenvio,Http.JSON)
  imprimir servico.conteudo()
  resultado = servico.json()
  arqLogLotes.escrever(resultado.idLote)
  arqLogLotes.novaLinha()
  //break // finalizando o envio do primeiro lote 
}

Resultado.arquivo(arqLogLotes)

