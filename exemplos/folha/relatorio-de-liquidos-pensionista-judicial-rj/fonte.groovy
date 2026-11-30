UtilParam = importar('utilitario_parametro')
dados = []
//BUSCAR REMUNERACOES DO EVENTO 44 DO FUNCIONARIO
//BUSCAR DEPENDENTE PELO ID FOLHA E ID EVENTO (44)
competenciaParam = parametros.competencia.valor
competencia = UtilParam.retornaInicioFimMes(competenciaParam).inicio
eventos = parametros.eventos.valor
quebra = parametros.quebra.selecionados?.valor?:[]

agenciaParam = parametros.agenciaParam?.selecionados?.valor?:[]
bancoParam = parametros.bancoParam?.selecionados?.valor?:[]

agencias = []
se(agenciaParam.size() > 0){
  percorrer(agenciaParam){
    agencias << it.toInteger()
  }
}

bancos = []
se(bancoParam.size() > 0){
  percorrer(bancoParam){
    bancos << it.toInteger()
  }
}
formaPagto = parametros.formaPagto?.selecionados?.valor?:[]

imprimir "formaPagto: $formaPagto, agenciaParam: $agenciaParam"

//parametro de selecao avancada
filtroSelecaoAvancada = ''
if (parametros.selecao_avancada.selecionados.size() > 0) {
  selecaoId = ("" + parametros.selecao_avancada.selecionados).substituir("[", "").substituir("]", "");
  filtroSelecaoAvancada = "id in ($selecaoId)"
}

// Parâmetro de Tipo de Processamentos
tipoProcessamentoSelecao = []
percorrer(parametros.tipoProcessamento.selecionados) {
  tipoProcessamentoSelecao << item.valor
}
subTipoProcessamentoSelecao = []
percorrer(parametros.subTipoProcessamento.selecionados) {
  subTipoProcessamentoSelecao << item.valor
}

listaEventosParam = []

se(eventos) {
  percorrer(eventos.split(",")){
    listaEventosParam << Numeros.numero(item)
  }
}senao {
  listaEventosParam = nulo
}

listaEventos = (""+listaEventosParam).expressao(~/[\[\]]/).substituirPor("")
//imprimir "listaEventosParam: $listaEventosParam, listaEventos"

esquema = [
  matriculaInstituidor: Esquema.caracter,
  contratoMatriculaInstituidor: Esquema.caracter,
  nomeInstituidor: Esquema.caracter,
  
  nomePensionista: Esquema.caracter,
  cpfPensionista: Esquema.caracter,
  
  formaPagamento: Esquema.caracter,
  banco: Esquema.caracter,
  bancoNumero: Esquema.caracter,
  agencia: Esquema.caracter,
  agenciaNumero: Esquema.caracter,
  agenciaDigito: Esquema.caracter,
  agenciaDescricao: Esquema.caracter,
  conta: Esquema.caracter,
  tipoConta: Esquema.caracter,
  
  tipoProcessamento: Esquema.caracter,
  subTipoProcessamento: Esquema.caracter,
  competencia: Esquema.caracter,
  valor: Esquema.numero,
  organograma: Esquema.caracter,
  eventos: Esquema.caracter
]
fonte = Dados.dinamico.v2.novo(esquema);

//Buscar os calculos da competencia
fonteRemuneracoes = Dados.folha.v2.remuneracoes;
filtroRemuneracoes = Criterio.onde('competencia').igual(competencia.formatar("yyyy-MM"))
.e('tipoProcessamento').contidoEm(tipoProcessamentoSelecao)
.e('subTipoProcessamento').contidoEm(subTipoProcessamentoSelecao)
.e('dataPagamento').igual(parametros.dataPagamento.valor, [formatacao: 'yyyy-MM-dd'])

/*ORGANOGRAMAS PRINCIPAIS*/
mapaOrganPrincipal = [:]
fonteOrganogramas = Dados.pessoal.v2.organogramas;
filtroOrganogramas = "configuracao.emUso = true and nivel = 1"
dadosOrganogramas = fonteOrganogramas.busca(criterio: filtroOrganogramas,campos: "configuracao(niveis(separador, quantidadeDigitos, nivel, nivelSecretaria)), id, descricao, numero, nivel")

percorrer (dadosOrganogramas) { o ->
  chave = [numero: o.numero]
  mapaOrganPrincipal[chave] = [
    numero: o.numero,
    descricao: o.descricao
  ]
}
/*ORGANOGRAMAS*/
mapaOrganogramas = [:]
fonteOrganogramas = Dados.pessoal.v2.organogramas;
filtroOrganogramas = "configuracao.emUso = true"
dadosOrganogramas = fonteOrganogramas.busca(criterio: filtroOrganogramas,campos: "configuracao(niveis(separador, quantidadeDigitos, nivel, nivelSecretaria)), id, descricao, numero, nivel")

percorrer (dadosOrganogramas) { o ->
  qtdDigitos = 0
  qtdTotal = 0 
  percorrer(o.configuracao.niveis){ n ->
    se(n.nivelSecretaria){
      qtdDigitos = n.quantidadeDigitos
    }
    qtdTotal += n.quantidadeDigitos
  }
  //imprimir "qtdTotal: $qtdTotal; qtdDigitos: $qtdDigitos"
  numeroSecretaria = o.numero.esquerda(qtdDigitos) + "0".repetir(qtdTotal - qtdDigitos)
  chave = [numero: o.numero]
  
  descricaoSecretaria = ""
  if(mapaOrganPrincipal[[numero: numeroSecretaria]]){
    descricaoSecretaria = mapaOrganPrincipal[[numero: numeroSecretaria]].descricao
  }
  
  mapaOrganogramas[chave] = [
    nivel: o.nivel,
    numero: o.numero,
    descricao: o.descricao,
    qtdTotal: qtdTotal,
    qtdDigitos: qtdDigitos,
    numeroSecretaria: numeroSecretaria,
    descricaoSecretaria: descricaoSecretaria,
    separador: "."
  ]
}

//imprimir "dados organogramas: " + mapaOrganogramas
//imprimir "filtro: $filtroRemuneracoes"

camposRemuneracoes = "eventos(id, codigoEvento, valorReferencia, descricaoEvento,classificacaoEvento, valorCalculado), matricula(organograma(id,numero, descricao)), matricula(organograma(configuracao(niveis(descricao)))), codigoMatricula(numero, contrato), matricula(id, pessoa(id, nome)), tipoProcessamento, subTipoProcessamento, competencia, id"
dadosRemuneracoes = fonteRemuneracoes.buscaComEventos(criterio: filtroRemuneracoes,
                                                      campos: camposRemuneracoes,
                                                      parametros: ["selecaoAvancada":filtroSelecaoAvancada])
.findAll{ l -> /*l.eventos.findAll {p -> p.codigoEvento in listaEventosParam}*/
  l.eventos.findAll{s ->s.classificacaoEvento == "PENSAOALIMENTICIA"}
}
.collect()

//imprimir "Dados Remuneracoes: "+ dadosRemuneracoes

mapa = [:]
percorrer (dadosRemuneracoes) { r ->
  imprimir "funcionario: $r.codigoMatricula.numero"
  eventos = r.eventos.findAll{s -> s.classificacaoEvento == "PENSAOALIMENTICIA"}
  percorrer(eventos){ rEvento ->
    /*se(!(rEvento.codigoEvento in listaEventosParam)){
       imprimir "evento não está na listagem: $rEvento.codigoEvento"
      continuar()
    }*/
    
    
    //imprimir "Remuneracao> $r"
    //BUSCAR DADOS DE QUEM DESCONTA O EVENTO 44
    /*fonteRemuneracoes.buscaEventosDaFolha(criterio: "configuracao.codigo in ($listaEventos)", 
campos:"id, valorCalculado, valorReferencia",
parametros: [idFolha: r.id]).each{ rEvento ->*/
    // imprimir "Remuneracao Evento: $rEvento"
    
    //BUSCAR DADOS DOS DEPENDENTES
    fonteRemuneracoes.buscaRateioDependentesEventoDaFolha(campos: "dependencia(pessoaDependente(id, nome, cpf)), valor",
                                                          parametros:[idFolha:r.id,idEvento:rEvento.id]).each{ rDep ->
      chave = [idMat: r.matricula.id, rDep: rDep.dependencia.pessoaDependente.id]
      se(mapa[chave]){
        //  imprimir "chave ja existe: $chave; r.codigoMatricula.numero; valor: $rDep.valor"
        //suspender "chave ja existe: $chave; r.codigoMatricula.numero; valor: $rDep.valor"
      }senao{
        mapa[chave] = [valor: rDep.valor]
      }
      //imprimir "Dependente > $rDep"
      se(rDep.valor > 0){
        //BUSCAR DADOS DA CONTA BANCARIA DO DEPENDENTE DA PENSAO
        fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
        filtroPessoaFisica = "pensao = true and pessoaDependente.cpf = '$rDep.dependencia.pessoaDependente.cpf'" 
        
        dadosPessoaFisica = fontePessoaFisica.buscaDependente(criterio: filtroPessoaFisica,campos: "formaPagamento, contaBancaria(agencia(banco(id, nome, numeroBanco), id, nome, numero, digito), id, numero, digito, tipo, situacao, principal), id, eventoPensao(id, classificacao)",parametros:["pessoaFisicaId":r.matricula.pessoa.id], primeiro:true)
      
        nomeDependente = rDep.dependencia.pessoaDependente.nome
        
        se(formaPagto.size() > 0){
          imprimir "formaPagto: $dadosPessoaFisica"
          se(!(dadosPessoaFisica.formaPagamento in formaPagto)){
            imprimir "formaPagto nao selecionado: $dadosPessoaFisica"
            dadosPessoaFisica = null
          }
        }
        
        se(dadosPessoaFisica == null){
          imprimir "pessoa nula"
          continuar()
        }
        
        se(agencias.size() > 0){
          imprimir "agencia: $dadosPessoaFisica"
          se(dadosPessoaFisica.formaPagamento == "CREDITO_EM_CONTA"){
            se(!(dadosPessoaFisica.contaBancaria.agencia.id.toInteger() in agencias)){
              imprimir "agencia 2: $dadosPessoaFisica"
              dadosPessoaFisica = null
            }
          }senao{
            imprimir "agencia 3: $dadosPessoaFisica nao tem conta bancaria."
            dadosPessoaFisica = null
          }
        }
        se(bancos.size() > 0){
          imprimir "banco: $dadosPessoaFisica"
          se(dadosPessoaFisica.formaPagamento == "CREDITO_EM_CONTA"){
            se(!(dadosPessoaFisica.contaBancaria.agencia.banco.id.toInteger() in bancos)){
              imprimir "banco 2: $dadosPessoaFisica"
              dadosPessoaFisica = null
            }
          }senao{
            imprimir "banco 3: $dadosPessoaFisica nao tem conta bancaria."
            dadosPessoaFisica = null
          }
        }
        
        se(dadosPessoaFisica == null){
          imprimir "pessoa nula 2"
          continuar()
        }
        
        formaPagamento = dadosPessoaFisica == null ? "DINHEIRO" : "Crédito em conta"
        banco = dadosPessoaFisica?.contaBancaria?.agencia?.banco?.nome?.substituir("(NAO USAR)","")?:"SEM CONTA"
        bancoNumero = dadosPessoaFisica?.contaBancaria?.agencia?.banco?.numeroBanco?:""
        agencia = dadosPessoaFisica?.contaBancaria?.agencia?.nome?:""
        agenciaNumero = dadosPessoaFisica?.contaBancaria?.agencia?.numero?:""
        agenciaDigito = dadosPessoaFisica?.contaBancaria?.agencia?.digito?:""
        agenciaDescricao = agenciaNumero
        conta = dadosPessoaFisica?.contaBancaria?.numero?:"" 
        se(dadosPessoaFisica?.contaBancaria?.digito?:"" != ""){
          conta += "-" + dadosPessoaFisica?.contaBancaria?.digito?:""
        }
        tipoConta = dadosPessoaFisica?.contaBancaria?.tipo?:"DINHEIRO"
        
        organograma = mapaOrganogramas[[numero:r.matricula.organograma.numero]].numeroSecretaria + " - " + mapaOrganogramas[[numero:r.matricula.organograma.numero]].descricaoSecretaria      
        dados << [ 
          matriculaInstituidor: r.codigoMatricula.numero,
          contratoMatriculaInstituidor: r.codigoMatricula.contrato,
          nomeInstituidor: r.matricula.pessoa.nome,
          nomePensionista: rDep.dependencia.pessoaDependente.nome,
          cpfPensionista: rDep.dependencia.pessoaDependente.cpf,
          formaPagamento: tipoConta?formaPagamento: "Dinheiro",
          banco: banco,
          bancoNumero: bancoNumero,
          agencia: agencia,
          agenciaNumero: agenciaNumero,
          agenciaDigito: agenciaDigito,
          agenciaDescricao: agenciaDescricao,
          conta: conta,
          tipoConta: tipoConta,
          tipoProcessamento: r.tipoProcessamento,
          subTipoProcessamento: r.subTipoProcessamento,
          competencia: competencia.formatar("MM/yyyy"),
          valor: rDep.valor,
          organograma: organograma, //r.matricula.organograma.numero + " - " + r.matricula.organograma.descricao
          eventos: listaEventos
        ]
      }
    }
  }
}

//dados = dados.sort {a,b -> a.organograma <=> b.organograma ?: a.agencia <=> b.agencia ?: a.nomePensionista <=> b.nomePensionista}
if(quebra.size() == 0){
  imprimir "Ordenacao nome"

  dados = dados.sort { a, b ->
    a.nomePensionista <=> b.nomePensionista
  }

}else{
  imprimir "Ordenacao dinamica por quebra: $quebra"

  dados = dados.sort { a, b ->

    resultado = 0

    if(resultado == 0 && quebra.contains("ORGANOGRAMA")){
      resultado = a.organograma <=> b.organograma
    }

    if(resultado == 0 && quebra.contains("BANCO")){
      resultado = a.bancoNumero <=> b.bancoNumero
    }

    if(resultado == 0 && quebra.contains("AGENCIA")){
      resultado = a.agenciaNumero <=> b.agenciaNumero
    }

    if(resultado == 0){
      resultado = a.nomePensionista <=> b.nomePensionista
    }

    resultado
  }
}
//imprimir dados

dados.each { y ->
  imprimir y.organograma +" # "+ y.bancoNumero + " # "+ y.agenciaNumero +" # "+ y.nomePensionista +" ---> ;"+ y.matriculaInstituidor + ";" + y.nomeInstituidor + ";" + y.valor
  fonte.inserirLinha(y)
}


retornar fonte;