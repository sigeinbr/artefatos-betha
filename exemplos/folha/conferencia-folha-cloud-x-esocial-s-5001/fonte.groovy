//base INSS da folha nao bate com o relatorio.
//colocar as validações manuais
//colocar infocalccp para buscar o valor correto do governo

//PARAMETROS
competenciaParam = parametros.competencia.valor.toString()
selecaoAvancada = parametros.selecaoAvancada?.selecionado?:"0"
selecaoAvancada = Numeros.numero(""+selecaoAvancada)
matriculas = parametros.matricula.selecionados.valor
Boolean somenteDiferentes = (""+parametros.somenteDiferentes.selecionado).toBoolean()
diferenca = parametros.diferenca.valor
liquidoInicial = parametros.liquidoInicial.valor
liquidoFinal = parametros.liquidoFinal.valor
ordenacao = parametros.ordenacao.selecionado.valor

//matriculasId = [15832418]


imprimir "parametros: $parametros"

se(selecaoAvancada > 0){
  selecaoAvancada = "id in (${(""+selecaoAvancada).substituir("[","").substituir("]","")})"
}senao{
  selecaoAvancada = ""
}


esquema = [
  competencia: Esquema.caracter,
  //MATRICULA
  idMatricula: Esquema.numero,
  numeroMatricula: Esquema.caracter,
  contratoMatricula: Esquema.caracter,
  
  //DADOS PESSOAIS
  nome: Esquema.caracter,
  cpf: Esquema.caracter,
  //FOLHA
  totalBruto: Esquema.numero,
  totalDesconto: Esquema.numero,
  valorLiquido: Esquema.numero,
  //FOLHA INSS
  folhaEventoINSS: Esquema.numero,
  folhaEventoINSS13: Esquema.numero,
  folhaBaseINSS: Esquema.numero,
  folhaBaseINSS13: Esquema.numero,
  //ESOCIAL INSS
  esocialEventoINSS: Esquema.numero,
  esocialEventoINSS13: Esquema.numero,
  esocialBaseINSS: Esquema.numero,
  esocialBaseINSS13: Esquema.numero,
  comDiferenca: Esquema.caracter,
  valorDiferenca: Esquema.numero,
  observacao: Esquema.caracter,
  
  difBaseMensal: Esquema.numero,
  difEventoMensal: Esquema.numero,
  difBaseDecimo: Esquema.numero,
  difEventoDecimo: Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema)

ano = Numeros.numero(competenciaParam.esquerda(4))
mes = Numeros.numero(competenciaParam.direita(2))
vigenciaInicial = Datas.data(ano,mes,1)
vigenciaInicialFormatado = vigenciaInicial.formatar("yyyy-MM-dd") + "T00:00:00"
vigenciaFinal = (vigenciaInicial + 1.mes -1.dia)
vigenciaFinalFormatado = vigenciaFinal.formatar("yyyy-MM-dd") + "T00:00:00"

//BUSCA DA FONTE DE REMUNERACOES OS EVENTOS
fonteRemuneracoes = Dados.folha.v2.remuneracoes;

filtroRemuneracoes = Criterio.onde("competencia").igual(competenciaParam).
  //e("tipoProcessamento").contidoEm(tipoProcessamentoSelecao, [delimitador: "'"]).
  //e("subTipoProcessamento").contidoEm(subTipoProcessamentoSelecao, [delimitador: "'"]).
  e("matricula.id").contidoEm(matriculas, [delimitador: ""]).
  e("valorLiquido").maiorOuIgualQue(liquidoInicial).
  e("valorLiquido").menorOuIgualQue(liquidoFinal)

imprimir "filtro remuneracoes: $filtroRemuneracoes"

mapaFolha = [:]
dadosRemuneracoes = fonteRemuneracoes.buscaComEventos(criterio: filtroRemuneracoes,campos: "id, matricula(funcionario(previdenciaFederal),codigoMatricula(numero, contrato), pessoa(nome, cpf), id), eventos(id, tipo, classificacaoEvento, configuracaoEventoId, codigoEvento, valorCalculado, valorReferencia, descricaoEvento, replicado), totalBruto, totalDesconto, competencia, tipoProcessamento, subTipoProcessamento, valorLiquido",parametros:["selecaoAvancada":selecaoAvancada])

dadosRemuneracoes = dadosRemuneracoes.findAll{s -> s.matricula.funcionario.previdenciaFederal == true}.collect()

imprimir "Dados remuneracoes total: " + dadosRemuneracoes.size()
listaCPF = []
percorrer (dadosRemuneracoes) { r ->
  //imprimir "r: $r"
  cpf = r.matricula.pessoa.cpf
  competencia = r.competencia.toString()
  
  se(matriculas.size() > 0){
    listaCPF << cpf
  }
  
  //chave = [cpf: cpf,competencia:competencia]
  chave = [cpf: cpf]
  
  //imprimir "chave: $chave"
  folhaEventoINSS = r.eventos.findAll{s -> s.classificacaoEvento in ['INSS']}?.sum(0, {it.valorCalculado})?:0
  folhaEventoINSS13 = r.eventos.findAll{s -> s.classificacaoEvento in ['INSS13SAL']}?.sum(0, {it.valorCalculado})?:0
  
  filtroRemuneracoes = "base.classificacao in ('INSS','INSS_FERIAS','INSS_13_SALARIO')"
  dadosRemuneracoes = fonteRemuneracoes.buscaComposicoesBasesFolha(criterio: filtroRemuneracoes,campos: "valor, classificacaoBaseCalculo, descricaoBase, codigoEvento, descricaoEvento",parametros:["idFolha":r.id])
  
  folhaBaseINSS = dadosRemuneracoes.groupBy{it.classificacaoBaseCalculo}['INSS']?.sum(0, {it.valor})?:0
  folhaBaseINSS += dadosRemuneracoes.groupBy{it.classificacaoBaseCalculo}['INSS_FERIAS']?.sum(0, {it.valor})?:0
  folhaBaseINSS13 = dadosRemuneracoes.groupBy{it.classificacaoBaseCalculo}['INSS_13_SALARIO']?.sum(0, {it.valor})?:0
  
  imprimir "folha competencia: $competencia; cpf: $cpf; Valor INSS: $folhaEventoINSS; decimo: $folhaEventoINSS13"
  imprimir "folha competencia: $competencia; cpf: $cpf; Base INSS: $folhaBaseINSS; decimo: $folhaBaseINSS13"
  
  se(!mapaFolha[chave]){
    //cria
    mapaFolha[chave] = [
      idMatricula: r.matricula.id,
      numeroMatricula: "$r.matricula.codigoMatricula.numero",
      contratoMatricula: "$r.matricula.codigoMatricula.contrato",
      competencia: r.competencia,
      
      nome: r.matricula.pessoa.nome,
      cpf: r.matricula.pessoa.cpf,
      
      totalBruto: r.totalBruto,
      totalDesconto: r.totalDesconto,
      valorLiquido: r.valorLiquido,
      //FOLHA
      folhaEventoINSS: folhaEventoINSS,
      folhaEventoINSS13: folhaEventoINSS13,
      folhaBaseINSS: folhaBaseINSS,
      folhaBaseINSS13: folhaBaseINSS13,
      //ESOCIAL
      esocialEventoINSS: 0,
      esocialEventoINSS13: 0,
      esocialBaseINSS: 0,
      esocialBaseINSS13: 0,
      observacao: []
    ]
  }senao{
    mapaFolha[chave].totalBruto += r.totalBruto
    mapaFolha[chave].totalDesconto += r.totalDesconto
    mapaFolha[chave].valorLiquido += r.valorLiquido
    
    mapaFolha[chave].folhaEventoINSS += folhaEventoINSS
    mapaFolha[chave].folhaEventoINSS13 += folhaEventoINSS13
    
    mapaFolha[chave].folhaBaseINSS += folhaBaseINSS
    mapaFolha[chave].folhaBaseINSS13 += folhaBaseINSS13
    
  }
}

se(listaCPF.size() > 0){
  listaCPF = listaCPF.unique()
}

//EVENTOS ENVIADOS

fonteEventosEnviados = Dados.pessoal.esocial.v1.eventosEnviados;

//filtroEventosEnviados = "descricaoConfiguracaoEvento like '%pagam%' and tipo = 'PERIODICO' and vigencia >= '$vigenciaInicialFormatado' and vigencia <= '$vigenciaFinalFormatado'"
//filtroEventosEnviados = "(descricaoConfiguracaoEvento like '%S-1200%' or descricaoConfiguracaoEvento like '%S-1210%') and tipo = 'PERIODICO' and vigencia >= '$vigenciaInicialFormatado' and vigencia <= '$vigenciaFinalFormatado'"
filtroEventosEnviados = Criterio.onde("tipo").igual("PERIODICO").
  e("vigencia").maiorOuIgualQue(vigenciaInicialFormatado).
  e("vigencia").menorOuIgualQue(vigenciaFinalFormatado).
  e(Criterio.grupo(Criterio.onde("descricaoConfiguracaoEvento").contem("S-1200").ou("descricaoConfiguracaoEvento").contem("S-1210")))
imprimir "filtroEventosEnviados: $filtroEventosEnviados"

criterioCPF = Criterio.novo()
se(listaCPF.size() > 0){
  percorrer(listaCPF){
    se(indice == 0){
      criterioCPF = criterioCPF.onde("identificador").contem(item,[delimitador: "'"])
    }senao{
      criterioCPF = criterioCPF.ou("identificador").contem(item,[delimitador: "'"])
    }
  }
  filtroEventosEnviados = filtroEventosEnviados.e(Criterio.grupo(criterioCPF))
  imprimir "filtroEventosEnviados CPF: $filtroEventosEnviados"
}

dadosEventosEnviados = fonteEventosEnviados.busca(criterio: filtroEventosEnviados,campos: "identificador, protocolo, dominios, lotes, recibo, validacaoManual, mensagens(nivel), id, descricaoConfiguracaoEvento, descricao, tipo, situacaoEvento, vigencia")
mapaEventosEnviados = [:]
imprimir "Quantidade registro dadosEventosEnviados: " + dadosEventosEnviados.size()
percorrer (dadosEventosEnviados) { e ->
  cpf = e.identificador.esquerda(11)
  erro = e.mensagens.findAll{s -> s.nivel == "ERROR"}.size() > 0? 'ERRO': ''
  chave = [cpf: cpf]
  validacaoManual = e.validacaoManual == true ? "MANUAL" : ""
  se(!mapaEventosEnviados[chave]){
    mapaEventosEnviados[chave] = [
      validacaoManual: validacaoManual,
      erro: erro,
      cpf: cpf
    ]
  }senao{
    se(e.validacaoManual == true){
      mapaEventosEnviados[chave] << [validacaoManual: validacaoManual]
    }
    se(erro == "*"){
      mapaEventosEnviados[chave] << [erro: erro]
    }
  }
}
imprimir "Eventos enviados: " + mapaEventosEnviados
//RETORNO S 5001
//imprimir "mapaFolha: " + mapaFolha

List tpVrBaseRemun = ['11','12','13','14','15','16','17','18','19']
List tpVrDescRemun = ['21','22','23']

List tpVrBaseCS = ['11','12','13','14','15','16','17','18','19','41','42','43','44','45','46','47','48','49','81','82','83','84','85','86','87','88','91','92','93','94','95','96','97','98']
List tpVrDescCS = ['21','22','23']

se(listaCPF.size() == 0){
  listaCPF = null
}

fonteRetornoS5001 = Dados.pessoal.esocial.v1.retornoS5001;
//filtroRetornoS5001 = "ideTrabalhador.cpfTrab = '78614732791' and ideEvento.perApur = '$competenciaParam'"

se(mes == 12){ //PARA BUSCAR O DECIMO TERCEIRO
  filtroRetornoS5001 = Criterio.onde("ideTrabalhador.cpfTrab").contidoEm(listaCPF, [delimitador: "'"]).
    e(Criterio.grupo(Criterio.onde("ideEvento.perApur").igual(competenciaParam).ou("ideEvento.perApur").igual(ano.toString()) ))
}senao{
  filtroRetornoS5001 = Criterio.onde("ideTrabalhador.cpfTrab").contidoEm(listaCPF, [delimitador: "'"]).
    e("ideEvento.perApur").igual(competenciaParam)
}


imprimir "filtro s5001: $filtroRetornoS5001"
dadosRetornoS5001 = fonteRetornoS5001.busca(criterio: filtroRetornoS5001,campos: "ideEvento(indApuracao, perApur, nrRecArqBase), ideEmpregador(nrInsc, tpInsc), ideTrabalhador(cpfTrab), infoCpCalcs(tpCR, vrCpSeg, vrDescSeg), infoCp(ideEstabLots(infoCategIncids(infoBaseCSs(ind13, tpValor, valor), infoPerRefs(detInfoPerRefs(ind13, tpVrPerRef, vrPerRef), perRef), matricula, codCateg), tpInsc, nrInsc, codLotacao), classTrib), id, eventoId")

imprimir "Quantidade registros S5001: " + dadosRetornoS5001.size()

percorrer (dadosRetornoS5001) { s ->
  observacao = []
  s2 = JSON.escrever(s)
  imprimir "s: $s2"
  cpf = s.ideTrabalhador.cpfTrab.toString()
  competencia = s.ideEvento.perApur.toString()
  Double esocialEventoINSS = 0
  Double esocialEventoINSS13 = 0
  Double esocialBaseINSS = 0
  Double esocialBaseINSS13 = 0
  Double esocialEventoINSSPR = 0
  Double esocialEventoINSS13PR = 0
  
  se(s.infoCp.size() == 0){
    imprimir "infoCp vazio"
    observacao << "InfoCp vazio"
  }senao{
    perRefs = s.infoCp.ideEstabLots.infoCategIncids.infoPerRefs.detInfoPerRefs.flatten()
    jperRefs = JSON.escrever(perRefs)
    imprimir "perRefs: $jperRefs"
    esocialBaseINSS = perRefs.findAll{ it.tpVrPerRef in tpVrBaseRemun && it.ind13 == '0'}?.sum(0, {it.vrPerRef.toDouble()})
    esocialBaseINSS13 = perRefs.findAll{ it.tpVrPerRef in tpVrBaseRemun && it.ind13 != '0'}?.sum(0, {it.vrPerRef.toDouble()})
    
    esocialEventoINSSPR = perRefs.findAll{ it.tpVrPerRef in tpVrDescRemun && it.ind13 == '0'}?.sum(0, {it.vrPerRef.toDouble()})
    esocialEventoINSS13PR = perRefs.findAll{ it.tpVrPerRef in tpVrDescRemun && it.ind13 != '0'}?.sum(0, {it.vrPerRef.toDouble()})
    
    imprimir "evento PR: MENSAL: $esocialEventoINSSPR; DECIMO: $esocialEventoINSS13PR"
  }
  se(s.infoCpCalcs.size() == 0){
    imprimir "infoCpCalcs vazio"
    observacao << "infoCpCalcs vazio"
  }senao{
    //esocialEventoINSS = s.infoCpCalcs.findAll{it.tpCR in ["108201","109901"]}?.sum(0, {it.vrCpSeg.toDouble()}) // trocado pois a matricula José Marcio dos Santos Machado esta com valor menor no vrCpSeg
    //esocialEventoINSS13 = s.infoCpCalcs.findAll{!(it.tpCR in ["108201","109901"])}?.sum(0, {it.vrCpSeg.toDouble()})
    esocialEventoINSS = s.infoCpCalcs.findAll{it.tpCR in ["108201","109901"]}?.sum(0, {it.vrDescSeg.toDouble()})
    esocialEventoINSS13 = s.infoCpCalcs.findAll{!(it.tpCR in ["108201","109901"])}?.sum(0, {it.vrDescSeg.toDouble()})
    
    imprimir "infocpcalcs: $s.infoCpCalcs"
    imprimir "INFOCALCSANTES: MENSAL: $esocialEventoINSS; DECIMO: $esocialEventoINSS13"
    //O retorno do esocial tras tudo somado nos valores.
    //AJUSTADO EM 26122023
    //esocialEventoINSS -= esocialEventoINSS13PR
    //esocialEventoINSS13 += esocialEventoINSS13PR
    
    imprimir "INFOCALCS: MENSAL: $esocialEventoINSS; DECIMO: $esocialEventoINSS13"
  }
  
  imprimir "esocial competencia: $competencia; cpf: $cpf;"
  imprimir "esocialEventoINSS: $esocialBaseINSS; esocialEventoINSS: $esocialEventoINSS"
  imprimir "esocialBaseINSS13: $esocialBaseINSS13; esocialEventoINSS13: $esocialEventoINSS13"
  imprimir "----------"
  
  
  //chave = [cpf: cpf, competencia:competencia]
  chave = [cpf: cpf]
  valorLiquido = esocialBaseINSS + esocialBaseINSS13
  
  chaveMapaEventos = [cpf:cpf]
  se(mapaFolha[chave]){
    imprimir "atualizando informacoes"
    mapaFolha[chave].valorLiquido += valorLiquido
    
    mapaFolha[chave].esocialEventoINSS += esocialEventoINSS
    mapaFolha[chave].esocialEventoINSS13 += esocialEventoINSS13
    mapaFolha[chave].esocialBaseINSS += esocialBaseINSS
    mapaFolha[chave].esocialBaseINSS13 += esocialBaseINSS13
    mapaFolha[chave].observacao += observacao
  }senao{
    imprimir "Criando registro de esocial."
    
    mapaFolha[chave] = [
      idMatricula: 0,
      numeroMatricula: "",
      contratoMatricula: "",
      competencia: competencia,
      
      nome: "",
      cpf: cpf,
      
      totalBruto: 0,
      totalDesconto: 0,
      valorLiquido: valorLiquido,
      //FOLHA
      folhaEventoINSS: 0,
      folhaEventoINSS13: 0,
      folhaBaseINSS: 0,
      folhaBaseINSS13: 0,
      //ESOCIAL
      esocialEventoINSS: esocialEventoINSS,
      esocialEventoINSS13: esocialEventoINSS13,
      esocialBaseINSS: esocialBaseINSS,
      esocialBaseINSS13: esocialBaseINSS13,
      observacao: observacao
    ]
  }
}
se(ordenacao == "codigo"){
  mapaFolha = mapaFolha.sort{ a, b -> a.value.numeroMatricula <=> b.value.numeroMatricula }
}
se(ordenacao == "nome"){
  mapaFolha = mapaFolha.sort{ a, b -> a.value.nome <=> b.value.nome }
}
se(ordenacao == "cpf"){
  mapaFolha = mapaFolha.sort{ a, b -> a.value.cpf <=> b.value.cpf }
}

//arquivo = Arquivo.novo("conferenciaEsocialS5001.csv", "csv", [delimitador: ";"])

mapaFolha.each{ k, v->
  comDiferenca = false
  
  valor1 = Numeros.trunca(v.folhaEventoINSS,2)
  valor2 = Numeros.trunca(v.esocialEventoINSS,2)
  difEventoMensal = Numeros.trunca(Numeros.absoluto(valor1 - valor2),2)
  imprimir "evento INSS: valor1: $valor1, valor2: $valor2, absoluto: $difEventoMensal"
  se(valor1 != valor2 && difEventoMensal > diferenca){
    imprimir "diferenca folha evento"
    comDiferenca = true
  }
  
  valor1 = Numeros.trunca(v.folhaEventoINSS13,2)
  valor2 = Numeros.trunca(v.esocialEventoINSS13,2)
  difEventoDecimo = Numeros.trunca(Numeros.absoluto(valor1 - valor2),2)
  imprimir "evento INSS13: valor1: $valor1, valor2: $valor2, absoluto: $difEventoDecimo"
  se(valor1 != valor2 && difEventoDecimo > diferenca){
    imprimir "diferenca folha evento 13"
    comDiferenca = true
  }
  valor1 = Numeros.trunca(v.folhaBaseINSS,2)
  valor2 = Numeros.trunca(v.esocialBaseINSS,2)
  difBaseMensal = Numeros.trunca(Numeros.absoluto(valor1 - valor2),2)
  imprimir "Base INSS: valor1: $valor1, valor2: $valor2, absoluto: $difBaseMensal"
  se(valor1 != valor2 && difBaseMensal > diferenca){
    imprimir "diferenca base"
    comDiferenca = true
  }
  valor1 = Numeros.trunca(v.folhaBaseINSS13,2)
  valor2 = Numeros.trunca(v.esocialBaseINSS13,2)
  difBaseDecimo = Numeros.trunca(Numeros.absoluto(valor1 - valor2),2)
  imprimir "Base INSS13: valor1: $valor1, valor2: $valor2, absoluto: $difBaseDecimo"
  se(valor1 != valor2 && difBaseDecimo > diferenca){
    imprimir "diferenca base 13"
    comDiferenca = true
  }
  
  
  se(v.valorLiquido < liquidoInicial && v.valorLiquido > liquidoFinal){
    imprimir "Valor esta fora do liquido inicial e final. CPF: $cpf, competencia: $competencia"
    somenteDiferentes = true
    comDiferenca = false
  }
  
  imprimir "somenteDiferentes: $somenteDiferentes; $comDiferenca"
  chaveEventosEnviados = [cpf:v.cpf]
  manual = mapaEventosEnviados[chaveEventosEnviados]?.validacaoManual?:""
  erro = mapaEventosEnviados[chaveEventosEnviados]?.erro?:""
  observacao = []
  observacao << [manual, erro, v.observacao]
  
  observacao = observacao.join("").toString().substituir("[","").substituir("]","")
  imprimir "OBSERVACAO: $observacao"
  
  se((somenteDiferentes == false) || (somenteDiferentes == true && comDiferenca == true)){
    
    registro = [
      competencia: v.competencia.toString(),
      idMatricula: v.idMatricula,
      numeroMatricula: v.numeroMatricula,
      contratoMatricula: v.contratoMatricula,
      nome: v.nome,
      cpf: v.cpf,
      totalBruto: v.totalBruto,
      totalDesconto: v.totalDesconto,
      valorLiquido: v.valorLiquido,
      folhaEventoINSS: Numeros.trunca(v.folhaEventoINSS,2),
      folhaEventoINSS13: Numeros.trunca(v.folhaEventoINSS13,2),
      folhaBaseINSS: Numeros.trunca(v.folhaBaseINSS,2),
      folhaBaseINSS13: Numeros.trunca(v.folhaBaseINSS13,2),
      
      esocialEventoINSS: Numeros.trunca(v.esocialEventoINSS,2),
      esocialEventoINSS13: Numeros.trunca(v.esocialEventoINSS13,2),
      esocialBaseINSS: Numeros.trunca(v.esocialBaseINSS,2),
      esocialBaseINSS13: Numeros.trunca(v.esocialBaseINSS13,2),
      comDiferenca: comDiferenca.toString(),
      valorDiferenca: diferenca,
      observacao: observacao,
      
      difEventoMensal: difEventoMensal,
      difBaseMensal: difBaseMensal,
      difEventoDecimo: difEventoDecimo,
      difBaseDecimo: difBaseDecimo
    ]
    imprimir "registro: $registro"
    //arquivo.escrever(registro)
    fonte.inserirLinha(registro)
  }
}
//Resultado.arquivo(arquivo)
retornar fonte