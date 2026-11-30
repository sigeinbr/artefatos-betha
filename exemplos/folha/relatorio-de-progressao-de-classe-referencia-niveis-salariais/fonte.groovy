// ---------------- Parâmetro Quantidade de Anos para Progressão --------------
qtdAnos = parametros.qtdAnos.valor
// -------------------------- Parâmetro Seleção Avançada ----------------------
contador = 0
filtroSelecaoAvancada = ''
percorrer(parametros.selecaoAvancada.selecionados) {
  contador++
    }
se(contador > 0) {
  selecaoId = ("" + parametros.selecaoAvancada.selecionados).substituir("[", "").substituir("]", "");
  filtroSelecaoAvancada = "id in ($selecaoId)"
} senao {
  filtroSelecaoAvancada = ''
}

// -------------------------- Competência ------------------------------------
competencia = parametros.competencia.valor
dataMes = 0
if(Datas.mes(competencia) < 10) {
  dataMes = "0" + Datas.mes(competencia)
} else {
  dataMes = Datas.mes(competencia)
}
dataInicial = Datas.ano(competencia) +"-" + (dataMes - 1) + "-" + "01"
mes31 = [1,3,5,7,8,10,12]
mes30 = [4,6,9,11]
mes28 = [2]
dtFinal = ''
if(mes31.contains(Datas.mes(competencia))) {
  dtFinal = 31
} else if(mes30.contains(Datas.mes(competencia))) {
  dtFinal = 30
} else {
  dtFinal = 28
}
dataFinal = Datas.ano(competencia) +"-" + dataMes + "-" + dtFinal
//imprimir "dataInicial " + dataInicial
//imprimir "dataFinal " + dataFinal

// -------------------------- Eventos -----------------------------------------
// Caso o cliente queira que liste eventos que as matrículas que tem progressão recebem, isso se deve pois as vezes
// alguns dos eventos lançados em variáveis precisam ser alterados caso haja alteração salarial
contaEvento = 0
eventoParametro = ''
buscaEvento = false
percorrer(parametros.eventos.selecionados) {
  contador++
    }
se(contador > 0) {
  //imprimir "parametros.eventos.selecionados " + parametros.eventos.selecionados
  selecaoId = parametros.eventos.selecionados.join(",")//("" + parametros.eventos.selecionados).substituir("[", "").substituir("]", "");
  eventoParametro = selecaoId
  buscaEvento = true
} senao {
  eventoParametro = ''
}
//imprimir "eventoParametro " + eventoParametro
// ------------------------- Esquema + Declaração Fonte -----------------------
esquema = [
  numMatricula  : Esquema.caracter,
  nomeMatricula : Esquema.caracter,
  nivel         : Esquema.caracter,
  salAntigo     : Esquema.numero,
  classeRefAnt  : Esquema.caracter,
  salNovo       : Esquema.numero,
  classeRefNova : Esquema.caracter,
  possuiEventos : Esquema.caracter,
  dataAdmissao  : Esquema.caracter,
  tempoCasa     : Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

// ------------------------ Declaração de Variáveis Úteis/Globais --------------
possuiEventos = []
dadosFonte = []
// ------------------------ Monta Critério -------------------------------------
criterio = "grupoFuncional.descricao not in ('CARGO EM COMISSAO','ESTAGIARIOS') and situacao not in ('DEMITIDO','SEM_VINCULO','APOSENTADO','PENSIONISTA','CESSADO','BENEFICIO_SUSPENSO','EM_SERVICO','INATIVO')"
//id = 15484803 and 
//imprimir "criterio " + criterio

// ------------------------ Declaração Fontes ---------------------------------
fonteMatriculas = Dados.pessoal.v2.matriculas;
fonteLancamentoEvento = Dados.folha.v2.lancamentoEvento;
fonteNivelSalarial = Dados.pessoal.v2.nivelSalarial;
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula;
// ------------------------ Percorrer da Fonte ---------------------------------
dadosMatriculas = fonteMatriculas.busca(criterio: criterio,campos: "pessoa(nome),id,grupoFuncional(descricao),rendimentoMensal,funcionario(nivelSalarial(id,descricao,valor)),dataInicioContrato, situacao, codigoMatricula(numero)")
percorrer (dadosMatriculas) { i ->
  //Identifica as matrículas que precisam ter progressão, o  2023 não impacta em nada pois está sendo usado apenas o mês e dia
  tempoCasa = Datas.diferencaAnos(i.dataInicioContrato,Datas.data(Datas.ano(competencia).toInteger(),dataMes.toInteger(),dtFinal.toInteger()))
  validaTempoCasa = tempoCasa % 5
  if(i.dataInicioContrato.format("MM-dd") >= Datas.data(2023,(Datas.mes(competencia)-1),1).format("MM-dd") && i.dataInicioContrato.format("MM-dd") <= Datas.data(2023,(Datas.mes(competencia)-1),dtFinal).format("MM-dd") && validaTempoCasa == 0 && tempoCasa > 0) {
    //Busca o nível salarial da matrícula
    dadosNivelSalarial = fonteNivelSalarial.busca(criterio: "id = " + i.funcionario.nivelSalarial.id,campos: "id, descricao, classesReferencias(id, classe, referencia, classeTce, referenciaTce, fatorValor, ordem), remuneracoes(classeReferenciaInicial(id, ordem, classe, referencia, classeTce, referenciaTce, valor), classeReferenciaFinal(id, ordem, classe, referencia, classeTce, referenciaTce, valor), nivelSalarial(id, descricao, valor), id), valor")  
    percorrer (dadosNivelSalarial) { j ->
      //imprimir i.codigoMatricula.numero
      if(j.classesReferencias.size() > 0) {
        salarioAtual = i.rendimentoMensal
        nivelSalarialDesc = j.descricao
        classeRefAtual = ''//j.classesReferencias.find{ f -> f.fatorValor == i.rendimentoMensal }.classe + "/" + j.classesReferencias.find{ f -> f.fatorValor == i.rendimentoMensal }.referencia
        nivelOrdenado =  j.classesReferencias.sort{it.classe}
        salarioNovo = 0
        classeRefNova = ''
        anos = 0
        // Histórico Do Funcionário
        dadosHistoricoMatricula = fonteHistoricoMatricula.buscaHistoricoMatricula(criterio: "id = " + i.id,campos: "inicioVigencia,funcionario(classeReferencia(classe, referencia))")
        
        percorrer (dadosHistoricoMatricula) { h ->
          classeRefAtual = h.funcionario.classeReferencia.classe + "/" + h.funcionario.classeReferencia.referencia
        }
        for(f = 0; f < j.classesReferencias.classe.size(); f++) {
          //imprimir "Anos " + anos
          //imprimir j.classesReferencias[f].classe
          if(anos == tempoCasa) {
            classeRefNova =  nivelOrdenado[f].classe + "/" + nivelOrdenado[f].referencia
            salarioNovo = nivelOrdenado[f].fatorValor
          }
          anos += qtdAnos
        }
      } else {
        imprimir "Matrícula " + i.codigoMatricula.numero + " não possui classe e ferência"
      }
    }
    // Busca se tem os eventos lançados em variáveis
    if(buscaEvento) {
      possuiEventos = []
      filtroLancamentoEvento = "matricula.id = ${i.id} and configuracao.codigo in (${eventoParametro}) and dataFinal >= ${dataFinal}"
      //imprimir "filtroLancamentoEvento " + filtroLancamentoEvento
      dadosLancamentoEvento = fonteLancamentoEvento.buscaLacamentoEvento(criterio: filtroLancamentoEvento,campos: "valor,tipoProcessamento,configuracao(codigo), matricula(id), dataInicial, dataFinal")  
      percorrer (dadosLancamentoEvento) { e ->
        if(!possuiEventos.contains(e.configuracao.codigo)) {
          possuiEventos << e.configuracao.codigo
        }
      }
    }
    
    if(possuiEventos.size() == 0) {
      possuiEventos = "Não Possui"
    } else {
      possuiEventos = possuiEventos.join(",")
    }
    
    dadosFonte << [
      numMatricula      : i.codigoMatricula.numero,
      nomeMatricula     : i.pessoa.nome,
      nivel : nivelSalarialDesc,
      salAntigo      : salarioAtual,
      classeRefAnt    : classeRefAtual,
      salNovo       : salarioNovo,
      classeRefNova     : classeRefNova,
      possuiEventos     : possuiEventos,
      dataAdmissao  : i.dataInicioContrato.format("dd/MM/yyyy"),
      tempoCasa     : tempoCasa
    ]
  }
}

imprimir "dadosFonte " + dadosFonte
imprimir "dadosFonte.size() " + dadosFonte.size()

// Insere na fonte
dadosFonte.each { i->
  imprimir "i " + i
  fonte.inserirLinha(i)
}

return fonte