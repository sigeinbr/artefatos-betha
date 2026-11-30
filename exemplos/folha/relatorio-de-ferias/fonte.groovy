UtilParam = importar('utilitario_parametro')
histMatricula = importar('dados_historico_matricula')

esquema = [
        competenciaParametro       : Esquema.caracter,
        codigoMatricula            : Esquema.caracter,
        nomePessoa                 : Esquema.caracter,
        periodoAquisitivo          : Esquema.caracter,
        periodoGozo                : Esquema.caracter,
        diasGozo                   : Esquema.caracter,
        diasDireito                : Esquema.caracter,
        diasAbono                  : Esquema.caracter,
        dataPagamento              : Esquema.caracter,
        contrato                   : Esquema.caracter,
        faltasDescontarPeriodo     : Esquema.caracter,
        faltasDescontadasGozoFerias: Esquema.caracter,
        pagarUmTercoIntegral       : Esquema.caracter,

        totalBruto                 : Esquema.numero,
        totalDesconto              : Esquema.numero,
        totalLiquido               : Esquema.numero,

        folhasInternas             : Esquema.lista(Esquema.objeto([
                competenciaFolhasInternas  : Esquema.caracter,
                totalBrutoFolhasInternas   : Esquema.numero,
                totalDescontoFolhasInternas: Esquema.numero,
                totalLiquidoFolhasInternas : Esquema.numero
        ])),

        //quebra
        grupoFuncionalDescricao    : Esquema.caracter,
        organogramaDescricao       : Esquema.caracter,
        secretaria                 : Esquema.caracter,
  		quebraCampo				   : Esquema.caracter,
    	descricaoQuebra			   : Esquema.caracter
]

//-------------------- Método para tratar datas com ano de 1800
def tratarDatasComAnoIncorreto(data) {
    if (data.equals("01/01/1800")) {
        return ""
    }
    return data
}

//-------------------- Parâmetros histórico -----------------
pHistorico = parametros.pHistorico.selecionado

//-------------------- Parâmetros competência -----------------
competenciaParam = parametros.competencia.valor
competencia = UtilParam.retornaInicioFimMes(competenciaParam).inicio

competenciaFinal = UtilParam.retornaInicioFimMes(competenciaParam).fim
competenciaLocalDate = competenciaFinal.formatar("yyyy-MM-dd") + 'T00:00:00.000'

//-------------------- Parâmetro seleção avançada -------------
contador = 0
percorrer(parametros.selecaoAvancada.selecionados) {
    contador++
}
se(contador > 0) {
    selecaoId = ("" + parametros.selecaoAvancada.selecionados).substituir("[", "").substituir("]", "");
    filtroSelecaoAvancada = "id in ($selecaoId)"
}senao {
    filtroSelecaoAvancada = ''
}

//-------------------- Ordenações e quebras --------------------
ordenar = "${parametros.ordem.selecionado}"
if (ordenar == 'codigo') {
    ordenacao = "matricula.codigoMatricula.numero"
} else {
    ordenacao = "matricula.pessoa.nome"
}

quebra = "${parametros.quebra.selecionado}"
if (quebra == 'grupoFuncional') {
    ordem = "matricula.grupoFuncional.descricao," + ordenacao
} else if (quebra == 'organogramaNivel3' || quebra == 'secretaria') {
    ordem = "matricula.organograma.descricao," + ordenacao
} else {
    ordem = ordenacao
}

//-------------------- Criando filtro -------------------
filtro = Criterio.onde('tipoProcessamento').igual('FERIAS')
        .e('competencia').igual(competencia.formatar("yyyy-MM"));

//-------------------- Fontes de Dados ------------------
fonte = Dados.dinamico.v2.novo(esquema)
DadosRemuneracoes = Dados.folha.v2.remuneracoes
fonteMatricula = Dados.pessoal.v2.matriculas
registro = []
listDadosRemuneracoes = []
DadosRemuneracoes.busca(campos: "competencia, codigoMatricula(numero, contrato), matricula(id, funcionario(cargo(descricao), vinculoEmpregaticio(descricao)), pessoa(nome), organograma(id, numero, nivel, descricao, configuracao(id, descricao, emUso, niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador))), grupoFuncional(descricao), codigoMatricula(numero, contrato)), parametrosCalculoFerias(diasGozo, diasDireito, diasAbono, dataPagamento, faltasEnquadradas, faltasProporcionais, pagarUmTercoIntegral, dataInicioPeriodoAquisitivoFerias, dataFinalPeriodoAquisitivoFerias, dataInicioGozo, dataFimGozo, folhasInternasFerias(id, competencia, totalBruto, totalDesconto, totalLiquido, diasGozo)), totalBruto, totalDesconto, valorLiquido", criterio: filtro, parametros: [selecaoAvancada: filtroSelecaoAvancada], ordenacao: ordem).each { folha ->
    listDadosRemuneracoes << folha 
}

for (folhas in listDadosRemuneracoes) {
  
  	if(pHistorico.toString() == "SIM"){
    	matricula = histMatricula.getHistorico(folhas.matricula.id, competenciaLocalDate)
  	}else{
    	matricula = folhas.matricula
  	}
  
    competenciaParametro = competencia.formatar("MM/yyyy")
    codigoMatricula = matricula.codigoMatricula.numero
    contrato = matricula.codigoMatricula.contrato
    nomePessoa = matricula.pessoa.nome
    diasGozo = folhas.parametrosCalculoFerias.diasGozo?.toString()
    diasDireito = folhas.parametrosCalculoFerias.diasDireito?.toString()
    diasAbono = folhas.parametrosCalculoFerias.diasAbono?.toString()
    dataPagamento = tratarDatasComAnoIncorreto(
        folhas.parametrosCalculoFerias.dataPagamento.formatar("dd/MM/yyyy")
    )
    faltasDescontarPeriodo = folhas.parametrosCalculoFerias.faltasEnquadradas.toString()
    faltasDescontadasGozoFerias = folhas.parametrosCalculoFerias.faltasProporcionais.toString()
    pagarUmTercoIntegral = folhas.parametrosCalculoFerias.pagarUmTercoIntegral ? "Sim" : "Não"
    totalBrutoFolha = folhas.totalBruto
    totalDescontoFolha = folhas.totalDesconto
    totalLiquidoFolha = folhas.valorLiquido
    
    grupoFuncionalDescricao = matricula.grupoFuncional.descricao
    organogramaDescricao = matricula.organograma.descricao
    vinculoEmpregaticio = matricula.funcionario.vinculoEmpregaticio.descricao  
    cargo = matricula.funcionario.cargo.descricao


    secretaria = ''
    /*if (quebra == 'secretaria') {
        secretaria = UtilParam.retornaDescricaoQuebraSecretaria(folhas.matricula.organograma)
        if (!secretaria) {
            secretaria = ''
            continue
        }
    }*/
//--------------------------- Definindo Quebras --------------------------------
  
  descricaoQuebra = ""
  quebraCampo	  = ""
  if(quebra == 'grupoFuncional') {   
    quebraCampo = grupoFuncionalDescricao
    descricaoQuebra = "Grupo funcional"
  
  } else if(quebra == 'organogramaNivel3') {
    quebraCampo = organogramaDescricao
    descricaoQuebra = "Estrutura organizacional"
 
  } else if (quebra == 'vinculoEmpregaticio') {
      	
    	quebraCampo = vinculoEmpregaticio
    	descricaoQuebra = "Vinculo Empregatício"    
    
  } else if (quebra == 'lotacaoFisica') {
    	fonteMatricula.buscaMatriculaLotacaoFisica(criterio: "principal = true", parametros:["matriculaId":folhas.matricula.id]).each{ itemLotacao ->  
		  quebraCampo = itemLotacao.lotacaoFisica.numero + " - " + itemLotacao.lotacaoFisica.descricao
		}    
    	descricaoQuebra = "Lotação Física Principal"    
 
  } else if (quebra == 'cargo') {
    	quebraCampo = cargo
    	descricaoQuebra = "Cargo"  
  } else if (quebra == 'secretaria') {
    secretaria = UtilParam.retornaDescricaoQuebraSecretaria(folhas.matricula.organograma)
    quebraCampo = secretaria    
    descricaoQuebra = "Secretaria"
    if (!secretaria) {
      continue
    }
  }
  

imprimir "1"
    //Validando periodo aquisitivo
    dataInicioPeriodoAquisitivoFerias =
            tratarDatasComAnoIncorreto(
                    folhas.parametrosCalculoFerias.dataInicioPeriodoAquisitivoFerias.formatar("dd/MM/yyyy")
            )
    dataFinalPeriodoAquisitivoFerias =
            tratarDatasComAnoIncorreto(
                    folhas.parametrosCalculoFerias.dataFinalPeriodoAquisitivoFerias.formatar("dd/MM/yyyy")
            )
imprimir "2"
    //Validando periodo de gozo
    dataInicioGozo =
            tratarDatasComAnoIncorreto(
                    folhas.parametrosCalculoFerias.dataInicioGozo.formatar("dd/MM/yyyy")
            )
    dataFimGozo =
            tratarDatasComAnoIncorreto(
                    folhas.parametrosCalculoFerias.dataFimGozo.formatar("dd/MM/yyyy")
            )
imprimir "3"
    //Criando lista de folhas com ordenação por competência
    folhasInternasList = []
    sorted = folhas.parametrosCalculoFerias.folhasInternasFerias.sort { it.competencia }
    sorted.each { item ->
        //criando string competencia folhas internas
        array = item.competencia.toString().split("-")
        competenciaFolhaInterna = array[1] + "/" + array[0]

        folhasInternasList << [
                competenciaFolhasInternas  : competenciaFolhaInterna,
                totalBrutoFolhasInternas   : item.totalBruto,
                totalDescontoFolhasInternas: item.totalDesconto,
                totalLiquidoFolhasInternas : item.totalLiquido
        ]
    }
imprimir "4"
    registro << [
            competenciaParametro: competenciaParametro,
            codigoMatricula: codigoMatricula,
            contrato: contrato,
            nomePessoa: nomePessoa,
            periodoAquisitivo: dataInicioPeriodoAquisitivoFerias + " - " + dataFinalPeriodoAquisitivoFerias,
            periodoGozo: dataInicioGozo + " - " + dataFimGozo,
            diasGozo: diasGozo,
            diasDireito: diasDireito,
            diasAbono: diasAbono,
            dataPagamento: dataPagamento,
            faltasDescontarPeriodo: faltasDescontarPeriodo,
            faltasDescontadasGozoFerias: faltasDescontadasGozoFerias,
            pagarUmTercoIntegral: pagarUmTercoIntegral,
            totalBruto: totalBrutoFolha,
            totalDesconto: totalDescontoFolha,
            totalLiquido: totalLiquidoFolha,
            folhasInternas: folhasInternasList,
            //quebra
            grupoFuncionalDescricao: grupoFuncionalDescricao != "" ? grupoFuncionalDescricao : "Não definido(s)",
            organogramaDescricao: organogramaDescricao != "" ? organogramaDescricao : "Não definido(s)",
            secretaria: secretaria != "" ? secretaria : "Não definida(s)",
      		quebraCampo: quebraCampo,
    		descricaoQuebra: descricaoQuebra
    ]
}

//----- Ordenação lista ----
if (ordenar == 'codigo') {
  sorted = registro.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.codigoMatricula <=> o2.codigoMatricula }
} else {
  sorted = registro.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.nomePessoa <=> o2.nomePessoa }
}

sorted.each{ item ->
fonte.inserirLinha(item)
}

retornar fonte