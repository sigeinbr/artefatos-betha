p_processo = parametros.p_processo.valor
p_matricula = parametros.p_matricula.selecionado.valor
p_emitente = parametros.p_emitente.selecionado.valor
p_competencia = parametros.p_competencia.valor
//competenciaData = Datas.data(parametros.p_competencia.valor.year,parametros.p_competencia.valor.monthValue,1)

esquema = [
  processo      : Esquema.caracter,
  pessoaNome    : Esquema.caracter,
  matricula     : Esquema.caracter,
  organograma   : Esquema.caracter,
  nomeDiretor   : Esquema.caracter,
  matrDiretor   : Esquema.caracter,
  dataHoje      : Esquema.caracter,
  licencaPremio : Esquema.caracter,
  periodoAquis  : Esquema.caracter,
  retroativo    : Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

licencaPremio = ""
periodoAquis = ""
retroativo = ""

fonteMatriculas = Dados.pessoal.v2.matriculas;
filtroMatriculas = "id = $p_matricula"
dadosMatriculas = fonteMatriculas.busca(
  criterio: filtroMatriculas,
  campos: "pessoa(nome), codigoMatricula(numero), organograma(descricao)"
)

percorrer (dadosMatriculas) { item ->
  
  fonteAfastamentos = Dados.pessoal.v2.afastamentos;
  filtroAfastamentos = "matricula.id = $p_matricula and tipoAfastamento.classificacao = 'LICENCA_COM_VENCIMENTOS'"
  dadosAfastamentos = fonteAfastamentos.busca(
    criterio: filtroAfastamentos,campos: "inicioAfastamento, fimAfastamento, competenciaAbono, competenciaDesconto"
  )
  
  percorrer (dadosAfastamentos) { itemLicenca ->
    
    inicioAfastamento = itemLicenca.inicioAfastamento
    fimAfastamento = itemLicenca.fimAfastamento?:Datas.hoje()
    
    se (
      (itemLicenca.inicioAfastamento.ano < p_competencia.year ||
       (itemLicenca.inicioAfastamento.ano == p_competencia.year &&
        itemLicenca.inicioAfastamento.mes <= p_competencia.monthValue))
      &&
      (itemLicenca.fimAfastamento.ano > p_competencia.year ||
       (itemLicenca.fimAfastamento.ano == p_competencia.year &&
        itemLicenca.fimAfastamento.mes >= p_competencia.monthValue))
    ) {
      licencaPremio = "${itemLicenca.inicioAfastamento.formatar("dd 'de' MMMM 'de' yyyy")} à ${itemLicenca.fimAfastamento.formatar("dd 'de' MMMM 'de' yyyy")}"
    }
  }
  
  fontePeriodoAquisitivo = Dados.folha.v2.periodoAquisitivo;
  dadosPeriodoAquisitivo = fontePeriodoAquisitivo.buscaPeriodoAquisitivo(
    campos: "dataInicial, dataFinal",
    ordenacao: "dataFinal asc",
    parametros:["matriculaId":p_matricula]
  )
  
  se (fimAfastamento < Datas.hoje()) {
    
    // Pega o último período aquisitivo
    ultimoPeriodo = null
    
    percorrer(dadosPeriodoAquisitivo) { periodo ->
      ultimoPeriodo = periodo
      retroativo = "SIM"
    }
    
    se (ultimoPeriodo != null) {
      periodoAquis = "${ultimoPeriodo.dataInicial.formatar("dd/MM/yyyy")} a ${ultimoPeriodo.dataFinal.formatar("dd/MM/yyyy")}"
    }
    
  } senao {
    
    // Mantém a lógica atual
    percorrer(dadosPeriodoAquisitivo) { periodo ->
          retroativo = "NÃO"
      se (periodo.dataInicial <= inicioAfastamento &&
          periodo.dataFinal >= fimAfastamento) {
        
        periodoAquis = "${periodo.dataInicial.formatar("dd/MM/yyyy")} a ${periodo.dataFinal.formatar("dd/MM/yyyy")}"
      }
    }
  }
  
  imprimir "Período formatado: ${periodoAquis}"
  
  fonteMatriculas = Dados.pessoal.v2.matriculas;
  filtroMatriculas = "id = $p_emitente"
  dadosEmitente = fonteMatriculas.busca(
    criterio: filtroMatriculas,
    campos: "pessoa(nome), codigoMatricula(numero)",
    primeiro:true
  )
  
  processo      = p_processo
  pessoaNome    = item.pessoa.nome
  matricula     = item.codigoMatricula.numero
  organograma   = item.organograma.descricao
  nomeDiretor   = dadosEmitente.pessoa.nome
  matrDiretor   = dadosEmitente.codigoMatricula.numero
  
  fonte.inserirLinha(
    processo      : processo,
    pessoaNome    : pessoaNome,
    matricula     : matricula,
    organograma   : organograma,
    nomeDiretor   : nomeDiretor,
    matrDiretor   : matrDiretor,
    dataHoje      : Datas.hoje().formatar("dd ' de ' MMMM ' de ' yyyy"),
    licencaPremio : licencaPremio,
    periodoAquis  : periodoAquis,
    retroativo    : retroativo
  )
  
  imprimir "processo - " + processo
  imprimir "pessoaNome - " + pessoaNome
  imprimir "matricula - " + matricula
  imprimir "organograma - " + organograma
  imprimir "nomeDiretor - " + nomeDiretor
  imprimir "matrDiretor - " + matrDiretor
  imprimir "licencaPremio - " + licencaPremio
  imprimir "periodoAquis - " + periodoAquis
  imprimir "retroativo - " + retroativo
}

retornar fonte