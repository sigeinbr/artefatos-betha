//esquema

esquema = [
  cpf								: Esquema.caracter,
  nome								: Esquema.caracter,
  matricula							: Esquema.caracter,
  competencia						: Esquema.caracter,
  dataPagamento						: Esquema.caracter,
  codigoCategoria					: Esquema.caracter,
  
  isDecimo							: Esquema.caracter,
  rendimentosTributaveis 			: Esquema.numero,
  rendimentosNaoTributaveis 		: Esquema.numero,
  retencaoIrrf 						: Esquema.numero,
  previdenciaSocial					: Esquema.numero,
  pensaoAlimenticia					: Esquema.numero,
  planoSaude						: Esquema.numero,
  
  folhaRendimentosTributaveis 		: Esquema.numero,
  folhaRendimentosNaoTributaveis 	: Esquema.numero,
  folhaRetencaoIrrf 				: Esquema.numero,
  folhaPrevidenciaSocial			: Esquema.numero,
  folhaPensaoAlimenticia 			: Esquema.numero,
  folhaPlanoSaude					: Esquema.numero,
  
  difRendimentosTributaveis			: Esquema.caracter,
  difRendimentosNaoTributaveis		: Esquema.caracter,
  difRetencaoIrrf					: Esquema.caracter,
  difPrevidenciaSocial				: Esquema.caracter,
  difPensaoAlimenticia				: Esquema.caracter,
  difFolhaPlanoSaude				: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

//parametros

competenciaInicial = parametros.competenciaInicial.valor
competenciaFinal = parametros.competenciaFinal.valor
matriculasParam = parametros.matriculas.selecionados.valor
somenteDiferentes = parametros.somenteDiferentes?.selecionado?.valor?.toBoolean()

anoInicial = Numeros.numero(competenciaInicial.toString().esquerda(4))
mesInicial = Numeros.numero(competenciaInicial.toString().direita(2))

anoFinal = Numeros.numero(competenciaFinal.toString().esquerda(4))
mesFinal = Numeros.numero(competenciaFinal.toString().direita(2))

dataInicial = Datas.data(anoInicial, mesInicial,1)
dataFinal = Datas.data(anoFinal, mesFinal,1) + 1.mes - 1.dia

dataInicialFormatada = dataInicial.formatar("yyyy-MM-dd")
dataFinalFormatada = dataFinal.formatar("yyyy-MM-dd")

//FORMATACAO DO CPF
def formataCpf = { value ->
  try {
    return value.replaceAll(/(\d{3}).*(\d{3}).*(\d{3}).*(\d{2})/) { tudo, grupo1, grupo2, grupo3, grupo4 -> "$grupo1.$grupo2.$grupo3-$grupo4" }
  } catch (ignore) {
    return value
  }  
  
}


imprimir "datas parametros: ", dataInicial, dataFinal


//codigos dos campos do IRRF
codRendimentosTributaveis = ['11', '13','12','9011','9012','9014'] 
codRendimentosNaoTributaveis = ['70','71','72','73','74','75','76','77','700','701','702','703','704','79']
codRetencaoIrrf = ['31','32','33','9031','9032','9034','9831','9832','9834']
codPrevidenciaSocial = ['41', '42', '43','46','47','9041','9042','9046','9047']
codPensaoAlimenticia = ['51','52','53','54','55','9051','9052','9054']
codPlanoSaude = ['67','9067']

//busca a incidencia do evento
mapaEventos = []
fonteConfiguracaoEvento = Dados.folha.v1.configuracaoEvento;
filtroConfiguracaoEvento = "enviaEsocial = true"
dadosConfiguracaoEvento = fonteConfiguracaoEvento.buscaHistorico(criterio: filtroConfiguracaoEvento,campos: "id, codigo, descricao, inicioVigencia, tipo, enviaEsocial, incidenciaIrrf, origem.id",parametros:["inicioVigencia":"${dataFinalFormatada}T23:59:59"], ordenacao: "inicioVigencia asc")


percorrer (dadosConfiguracaoEvento) { e ->
  codigoIncidenciaIrrf = ""
  imprimir "configuracao evento: $e.codigo - $e.descricao; ${e.incidenciaIrrf.toString()}"
  if(e.incidenciaIrrf != null && e.incidenciaIrrf.toString() != ''){
    descricao = e.$incidenciaIrrf?.descricao?:""
    codigoIncidenciaIrrf = descricao.split("-")[0].trim()
  }
  
  registro =  [
    id: e.origem?.id?:e.id,
    codigo: e.codigo,
    descricao: e.descricao,
    tipo: e.tipo,
    inicioVigencia: e.inicioVigencia,
    codigoIncidenciaIrrf: codigoIncidenciaIrrf,
    descricaoIncidencia: descricao
  ]  
  mapaEventos << registro
}

//coleção de eventos de cada grupo
idsRendimentosTributaveis = mapaEventos.findAll{g -> g.codigoIncidenciaIrrf in codRendimentosTributaveis && g.tipo == 'VENCIMENTO'}.collect{it.id.toLong()}
idsRendimentosTributaveisNegativos = mapaEventos.findAll{g -> g.codigoIncidenciaIrrf in codRendimentosTributaveis && g.tipo == 'DESCONTO'}.collect{it.id.toLong()}
idsRendimentosNaoTributaveis = mapaEventos.findAll{g -> g.codigoIncidenciaIrrf in codRendimentosNaoTributaveis && g.tipo == 'VENCIMENTO'}.collect{it.id.toLong()}
idsRetencaoIrrf = mapaEventos.findAll{g -> g.codigoIncidenciaIrrf in codRetencaoIrrf && g.tipo == 'DESCONTO'}.collect{it.id.toLong()}
idsDevolucaoIrrf = mapaEventos.findAll{g -> g.codigoIncidenciaIrrf in codRetencaoIrrf && g.tipo == 'VENCIMENTO'}.collect{it.id.toLong()}
idsPrevidenciaSocial = mapaEventos.findAll{g -> g.codigoIncidenciaIrrf in codPrevidenciaSocial && g.tipo == 'DESCONTO'}.collect{it.id.toLong()}
idsPrevidenciaSocialNegativos = mapaEventos.findAll{g -> g.codigoIncidenciaIrrf in codPrevidenciaSocial && g.tipo == 'VENCIMENTO'}.collect{it.id.toLong()}
idsPensaoAlimenticia = mapaEventos.findAll{g -> g.codigoIncidenciaIrrf in codPensaoAlimenticia}.collect{it.id.toLong()}
idsPlanoSaude = mapaEventos.findAll{g -> g.codigoIncidenciaIrrf in codPlanoSaude}.collect{it.id.toLong()}

imprimir "idsRendimentosTributaveis:$idsRendimentosTributaveis"
imprimir "idsRendimentosNaoTributaveis: $idsRendimentosNaoTributaveis"
imprimir "idsRetencaoIrrf:$idsRetencaoIrrf"
imprimir "idsPrevidenciaSocial:$idsPrevidenciaSocial"
imprimir "idsPensaoAlimenticia: $idsPensaoAlimenticia"
imprimir "idsPlanoSaude: $idsPlanoSaude"


//dados do retorno s5002 do esocial
dadosEsocial = [:]
dados = [:]

//BUSCA PELAS MATRICULAS SELECIONADAS
listaCpf = []
se(matriculasParam.size() > 0){
  fonteMatriculas = Dados.pessoal.v2.matriculas;
  filtroMatriculas = Criterio.onde("id").contidoEm(matriculasParam, [delimitador: ""])
  listaCpf = fonteMatriculas.busca(criterio: filtroMatriculas,campos: "pessoa(cpf)").collect{it.pessoa.cpf}.unique()
  
}

fonteRetornoS5002 = Dados.pessoal.esocial.v1.retornoS5002;
filtroRetornoS5002 = Criterio.onde("ideEvento.perApur").maiorOuIgualQue(competenciaInicial.toString()).
  e("ideEvento.perApur").menorOuIgualQue(competenciaFinal.toString()).
  e("ideTrabalhador.cpfBenef").contidoEm(listaCpf, [delimitador: "'"])

imprimir "filtroRetornoS5002: $filtroRetornoS5002"
dadosRetornoS5002 = fonteRetornoS5002.busca(criterio: filtroRetornoS5002,campos: "eventoId, id, ideTrabalhador(dmDevs(infoRra(tpProcRra, nrProcRra, descRra, qtdMesesRra), infoPgtoExt(paisResidExt, indNif, nifBenef, frmTribut), infoIrs(tpInfoIr, valor, descRendimento), totApurMens(crMen, vlrCrMen, vlrRendTrib, vlrRendTrib13, vlrPrevOficial, vlrPrevOficial13, vlrCr13Men, vlrParcIsenta65, vlrParcIsenta65Dec, vlrDiarias, vlrAjudaCusto, vlrIndResContrato, vlrAbonoPec, vlrRendMoleGrave, vlrRendMoleGrave13, vlrAuxMoradia, vlrBolsaMedico, vlrBolsaMedico13, vlrJurosMora, vlrIsenOutros, descRendimento), totApurDias(frmTribut, vlrPagoDia, paisResidExt, perApurDia, crDia, vlrCrDia), perRef, ideDmDev, tpPgto, dtPgto, codCateg), totInfoIr(consolidApurMens(crMen, vlrCrMen, vlrRendTrib, vlrRendTrib13, vlrPrevOficial, vlrPrevOficial13, vlrCr13Men, vlrParcIsenta65, vlrParcIsenta65Dec, vlrDiarias, vlrAjudaCusto, vlrIndResContrato, vlrAbonoPec, vlrRendMoleGrave, vlrRendMoleGrave13, vlrAuxMoradia, vlrBolsaMedico, vlrBolsaMedico13, vlrJurosMora, vlrIsenOutros, descRendimento)), infoIrComplems(perAnt(perRefAjuste, nrRec1210Orig), ideDeps(cpfDep, depIrrf, dtNascto, nome, tpDep, descrDep), infoIrcrs(tpCr), planSaudes(cnpjOper, regAns, vlrSaudeTit), infoReembMeds(indOrgReemb, cnpjOper, regAns), dtLaudo), cpfBenef), ideEmpregador(nrInsc, tpInsc), ideEvento(indApuracao, perApur, nrRecArqBase)")
	
percorrer(dadosRetornoS5002){ esocial ->
  cpfFormatado = formataCpf(esocial?.ideTrabalhador?.cpfBenef?:"")
  demonstrativo = esocial?.ideTrabalhador?.dmDevs?:[]
  
  imprimir "esocial do $cpfFormatado: ${JSON.escrever(esocial)}"
  if(demonstrativo.size() > 0){
    percorrer(demonstrativo){ d ->
      rendimentosTributaveis = Numeros.absoluto( d.infoIrs.flatten().findAll { it?.tpInfoIr?.toString() in codRendimentosTributaveis}.sum(0G,{it.valor.toBigDecimal()}) ) //remuneracaoMensal + decimo
      rendimentosNaoTributaveis = Numeros.absoluto( d.infoIrs.flatten().findAll { it?.tpInfoIr?.toString() in codRendimentosNaoTributaveis }.sum(0G,{it.valor.toBigDecimal()}) ) //remuneracaoMensal + decimo
      
      retencaoIrrf = Numeros.absoluto( d.infoIrs.flatten().findAll { it?.tpInfoIr?.toString() in codRetencaoIrrf }.sum(0G,{it.valor.toBigDecimal()}) )
      previdenciaSocial = Numeros.absoluto( d.infoIrs.flatten().findAll { it?.tpInfoIr?.toString() in codPrevidenciaSocial }.sum(0G,{it.valor.toBigDecimal()}) )
      pensaoAlimenticia = Numeros.absoluto( d.infoIrs.flatten().findAll { it?.tpInfoIr?.toString() in codPensaoAlimenticia }.sum(0G,{it.valor.toBigDecimal()}) )
      planoSaude = Numeros.absoluto( d.infoIrs.flatten().findAll { it?.tpInfoIr?.toString() in codPlanoSaude }.sum(0G,{it.valor.toBigDecimal()}) )
      
      //totais apurados
      
      totalizadores = d.totApurMens.flatten().findAll()
      vlrCrMen = totalizadores.sum(0G,{it.vlrCrMen.toBigDecimal()})
      vlrRendTrib = totalizadores.sum(0G,{it.vlrRendTrib.toBigDecimal()})
      vlrRendTrib13 = totalizadores.sum(0G,{it.vlrRendTrib13.toBigDecimal()})
      vlrPrevOficial = totalizadores.sum(0G,{it.vlrPrevOficial.toBigDecimal()})
      vlrPrevOficial13 = totalizadores.sum(0G,{it.vlrPrevOficial13.toBigDecimal()})
      
      vlrParcIsenta65 = totalizadores.sum(0G,{it.vlrParcIsenta65.toBigDecimal()})
      vlrParcIsenta65Dec = totalizadores.sum(0G,{it.vlrParcIsenta65Dec.toBigDecimal()})
      vlrDiarias = totalizadores.sum(0G,{it.vlrDiarias.toBigDecimal()})
      vlrAjudaCusto = totalizadores.sum(0G,{it.vlrAjudaCusto.toBigDecimal()})
      
      vlrIndResContrato = totalizadores.sum(0G,{it.vlrIndResContrato.toBigDecimal()})
      vlrAbonoPec = totalizadores.sum(0G,{it.vlrAbonoPec.toBigDecimal()})
      vlrRendMoleGrave = totalizadores.sum(0G,{it.vlrRendMoleGrave.toBigDecimal()})
      vlrRendMoleGrave13 = totalizadores.sum(0G,{it.vlrRendMoleGrave13.toBigDecimal()})
      vlrAuxMoradia = totalizadores.sum(0G,{it.vlrAuxMoradia.toBigDecimal()})
      vlrBolsaMedico = totalizadores.sum(0G,{it.vlrBolsaMedico.toBigDecimal()})
      vlrBolsaMedico13 = totalizadores.sum(0G,{it.vlrBolsaMedico13.toBigDecimal()})
      
      vlrJurosMora = totalizadores.sum(0G,{it.vlrJurosMora.toBigDecimal()})
      vlrIsenOutros = totalizadores.sum(0G,{it.vlrIsenOutros.toBigDecimal()})
      
      
      isDecimo = d.perRef.toString().tamanho == 4 ? 'true' : 'false'
      competenciaFormatada = "${d.dtPgto.esquerda(7).direita(2)}/${d.dtPgto.esquerda(4)}".toString()
      
      chave = [cpf: cpfFormatado,competencia: competenciaFormatada]
      
      imprimir "chave esocial: $chave; classes cpt: ${competenciaFormatada.getClass()}; classes cpf: ${cpfFormatado.getClass()}"
      
      def valores = [
        //mensal e decimo
        rendimentosTributaveis      : rendimentosTributaveis,
        rendimentosNaoTributaveis   : rendimentosNaoTributaveis,
        retencaoIrrf                : retencaoIrrf,
        previdenciaSocial           : previdenciaSocial,
        pensaoAlimenticia           : pensaoAlimenticia,
        planoSaude                  : planoSaude,
        /*
        //totalizadores
        vlrCrMen                    : vlrCrMen,
        vlrRendTrib                 : vlrRendTrib,
        vlrRendTrib13               : vlrRendTrib13,
        vlrPrevOficial              : vlrPrevOficial,
        vlrPrevOficial13            : vlrPrevOficial13,
        
        vlrParcIsenta65             : vlrParcIsenta65,
        vlrParcIsenta65Dec          : vlrParcIsenta65Dec,
        vlrDiarias                  : vlrDiarias,
        vlrAjudaCusto               : vlrAjudaCusto,
        
        vlrIndResContrato           : vlrIndResContrato,
        vlrAbonoPec                 : vlrAbonoPec,
        vlrRendMoleGrave            : vlrRendMoleGrave,
        vlrRendMoleGrave13          : vlrRendMoleGrave13,
        vlrAuxMoradia               : vlrAuxMoradia,
        vlrBolsaMedico              : vlrBolsaMedico,
        vlrBolsaMedico13            : vlrBolsaMedico13,
        
        vlrJurosMora                : vlrJurosMora,
        vlrIsenOutros               : vlrIsenOutros,
        */
        //dados da folha
        folhaRendimentosTributaveis      : 0,
        folhaRendimentosNaoTributaveis   : 0,
        folhaRetencaoIrrf                : 0,
        folhaPrevidenciaSocial           : 0,
        folhaPensaoAlimenticia           : 0,
        folhaPlanoSaude                  : 0,
      ]
      def dataPagamentoParse = Date.parse("yyyy-MM-dd", d.dtPgto).format("dd/MM/yyyy")
      
      
      if (!dados[chave]) {
        
        dados[chave] = [
          cpf: cpfFormatado,
          nome: "",
          matricula: "",
          competencia: competenciaFormatada,
          dataPagamento: dataPagamentoParse,
          codigoCategoria: d.codCateg,
          isDecimo: isDecimo,
          
          difRendimentosTributaveis: 'true',
          difRendimentosNaoTributaveis: 'true',
          difRetencaoIrrf: 'true',
          difPrevidenciaSocial: 'true',
          difPensaoAlimenticia: 'true',
          difFolhaPlanoSaude: 'true'
        ] + valores.collectEntries { k, v ->
          [(k): v ?: 0]
        }
        
      } else {
        valores.each { k, v ->
          dados[chave][k] = (dados[chave][k] ?: 0) + (v ?: 0)
        }
      }
    }
    imprimir "esocial: ${dados[chave]}"
  }
  
}

fonteRemuneracoes = Dados.folha.v1.remuneracoes;
filtroRemuneracoes = Criterio.onde("dataPagamento").maiorOuIgualQue(dataInicialFormatada, [delimitador: ""]).
  e("dataPagamento").menorOuIgualQue(dataFinalFormatada, [delimitador: ""]).
  e("matricula.id").contidoEm(matriculasParam, [delimitador: ""])
/*.
  e("tipoProcessamento").contidoEm(["MENSAL","DECIMO_TERCEIRO_SALARIO"]).
  e("subTipoProcessamento").contidoEm(["INTEGRAL", "COMPLEMENTAR", "ADIANTAMENTO"])*/
imprimir "filtroRemuneracoes:$filtroRemuneracoes"
dadosRemuneracoes = fonteRemuneracoes.buscaComEventos(criterio: filtroRemuneracoes,campos: "eventos(id, tipo, codigoEvento, valorCalculado, descricaoEvento, replicado), codigoMatricula(numero, contrato), matricula(pessoa(nome, cpf, id)), id, subTipoProcessamento, competencia, tipoProcessamento, totalBruto, totalDesconto, valorLiquido",parametros:["selecaoAvancada":""])

percorrer (dadosRemuneracoes) { r ->
  competencia = Datas.data(r.dataPagamento.ano, r.dataPagamento.mes, 1).formatar("MM/yyyy")
  cpfFormatado = formataCpf(r.matricula.pessoa.cpf)
  isDecimo = r.tipoProcessamento == "DECIMO_TERCEIRO_SALARIO" ? 'true' : 'false'
  chave = [cpf: cpfFormatado, competencia: competencia]
  imprimir "chave remuneracao: $chave; classe cpt: ${competencia.getClass()}; classe cpf: ${cpfFormatado.getClass()}"
  
  folhaRendimentosTributaveis = Numeros.absoluto( r.eventos.findAll{it.configuracaoEventoId.toLong() in idsRendimentosTributaveis}.sum(0G,{it.valorCalculado.toBigDecimal() })?:0)
  folhaRendimentosTributaveis -= Numeros.absoluto( r.eventos.findAll{it.configuracaoEventoId.toLong() in idsRendimentosTributaveisNegativos}.sum(0G,{it.valorCalculado.toBigDecimal() })?:0)
  folhaRendimentosNaoTributaveis =Numeros.absoluto( r.eventos.findAll{it.configuracaoEventoId.toLong() in idsRendimentosNaoTributaveis}.sum(0G,{it.valorCalculado.toBigDecimal() })?:0)
  folhaRetencaoIrrf = Numeros.absoluto( r.eventos.findAll{it.configuracaoEventoId.toLong() in idsRetencaoIrrf}.sum(0G,{it.valorCalculado.toBigDecimal() })?:0)
  folhaRetencaoIrrf -= Numeros.absoluto( r.eventos.findAll{it.configuracaoEventoId.toLong() in idsDevolucaoIrrf}.sum(0G,{it.valorCalculado.toBigDecimal() })?:0)
  folhaPrevidenciaSocial = Numeros.absoluto( r.eventos.findAll{it.configuracaoEventoId.toLong() in idsPrevidenciaSocial}.sum(0G,{it.valorCalculado.toBigDecimal() })?:0)
  folhaPrevidenciaSocial -= Numeros.absoluto( r.eventos.findAll{it.configuracaoEventoId.toLong() in idsPrevidenciaSocialNegativos}.sum(0G,{it.valorCalculado.toBigDecimal() })?:0)
  folhaPensaoAlimenticia =Numeros.absoluto( r.eventos.findAll{it.configuracaoEventoId.toLong() in idsPensaoAlimenticia}.sum(0G,{it.valorCalculado.toBigDecimal() })?:0)
  folhaPlanoSaude = Numeros.absoluto( r.eventos.findAll{it.configuracaoEventoId.toLong() in idsPlanoSaude}.sum(0G,{it.valorCalculado.toBigDecimal() })?:0)
  /*
  difRendimentosTributaveis = 'true'
  difRendimentosNaoTributaveis = 'true'
  difRetencaoIrrf = 'true'
  difPrevidenciaSocial = 'true'
  difPensaoAlimenticia = 'true'
  difFolhaPlanoSaude = 'true'
  */
  
  imprimir "chave remuneracoes: $chave"
  se(!dados[chave]){
    imprimir "chave nao existe"
    dados[chave] = [
      cpf: cpfFormatado,
      nome: r.matricula.pessoa.nome,
      matricula: r.codigoMatricula.numero.toString(),
      competencia: competencia,
      dataPagamento: r.dataPagamento.formatar("dd/MM/yyyy"),
      codigoCategoria: "",
      isDecimo: isDecimo,
      rendimentosTributaveis      : 0,
      rendimentosNaoTributaveis   : 0,
      retencaoIrrf                : 0,
      previdenciaSocial           : 0,
      pensaoAlimenticia           : 0,
      planoSaude                  : 0,
      /*
      //totalizadores
      vlrCrMen                    : 0,
      vlrRendTrib                 : 0,
      vlrRendTrib13               : 0,
      vlrPrevOficial              : 0,
      vlrPrevOficial13            : 0,
      
      vlrParcIsenta65             : 0,
      vlrParcIsenta65Dec          : 0,
      vlrDiarias                  : 0,
      vlrAjudaCusto               : 0,
      
      vlrIndResContrato           : 0,
      vlrAbonoPec                 : 0,
      vlrRendMoleGrave            : 0,
      vlrRendMoleGrave13          : 0,
      vlrAuxMoradia               : 0,
      vlrBolsaMedico              : 0,
      vlrBolsaMedico13            : 0,
      
      vlrJurosMora                : 0,
      vlrIsenOutros               : 0,
      */
      //dados da folha
      
      folhaRendimentosTributaveis      : folhaRendimentosTributaveis,
      folhaRendimentosNaoTributaveis   : folhaRendimentosNaoTributaveis,
      folhaRetencaoIrrf                : folhaRetencaoIrrf,
      folhaPrevidenciaSocial           : folhaPrevidenciaSocial,
      folhaPensaoAlimenticia           : folhaPensaoAlimenticia,
      folhaPlanoSaude                  : folhaPlanoSaude,
      
      difRendimentosTributaveis 	: "true",
      difRendimentosNaoTributaveis 	: "true",
      difRetencaoIrrf 				: "true",
      difPrevidenciaSocial 			: "true",
      difPensaoAlimenticia 			: "true",
      difFolhaPlanoSaude 			: "true"
    ]
    
  }senao{
    imprimir "chave nao existe"
    //se existe dados, soma os valores da folha e seta os diferentes como false se os valores forem iguais.
    dados[chave].nome = r.matricula.pessoa.nome
    dados[chave].matricula = r.codigoMatricula.numero
    
    dados[chave].folhaRendimentosTributaveis += folhaRendimentosTributaveis
    dados[chave].folhaRendimentosNaoTributaveis += folhaRendimentosNaoTributaveis
    dados[chave].folhaRetencaoIrrf += folhaRetencaoIrrf
    dados[chave].folhaPrevidenciaSocial += folhaPrevidenciaSocial
    dados[chave].folhaPensaoAlimenticia += folhaPensaoAlimenticia
    dados[chave].folhaPlanoSaude += folhaPlanoSaude
    
    imprimir "conferencia: ${dados[chave].folhaRendimentosTributaveis.getClass()} - ${dados[chave].rendimentosTributaveis.getClass()}"
    
    dados[chave].difRendimentosTributaveis = dados[chave].folhaRendimentosTributaveis == dados[chave].rendimentosTributaveis ? 'false' : 'true'
    dados[chave].difRendimentosNaoTributaveis = dados[chave].folhaRendimentosNaoTributaveis == dados[chave].rendimentosNaoTributaveis ? 'false' : 'true'
    dados[chave].difRetencaoIrrf = dados[chave].folhaRetencaoIrrf == dados[chave].retencaoIrrf ? 'false' : 'true'
    dados[chave].difPrevidenciaSocial = dados[chave].folhaPrevidenciaSocial == dados[chave].previdenciaSocial ? 'false' : 'true'
    dados[chave].difPensaoAlimenticia = dados[chave].folhaPensaoAlimenticia == dados[chave].pensaoAlimenticia ? 'false' : 'true'
    dados[chave].difFolhaPlanoSaude = dados[chave].folhaPlanoSaude == dados[chave].planoSaude ? 'false' : 'true'
    
  }
  imprimir "dadoschave: ${dados[chave]}"
}

//dados = dados.sort{it.key.cpf <=> it.value.cpf ?: it.key.matricula <=> it.value.matricula}


dados.each{ k,v ->
  imprimir "dados: $k; $v"
  
  if(somenteDiferentes){
    if(v.difRendimentosTributaveis == 'true' ||
       v.difRendimentosNaoTributaveis == 'true' ||
       v.difRetencaoIrrf == 'true' ||
       v.difPrevidenciaSocial == 'true' || 
       v.difPensaoAlimenticia == 'true' ||
       v.difFolhaPlanoSaude == 'true'){
      fonte.inserirLinha(v)
    }
  }else{ 
    fonte.inserirLinha(v)
  }
}
retornar fonte
