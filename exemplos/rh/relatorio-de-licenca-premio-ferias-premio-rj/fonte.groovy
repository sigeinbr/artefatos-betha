//PARAMETROS
p_dataEmissao = parametros.dataEmissao?.valor
p_situacoes = parametros.situacoes.selecionados?.valor
p_matricula = parametros.matricula.selecionados?.valor
//p_matricula = [13463655] //teste na cm res


//ESQUEMA
esquema = [
  matricula: Esquema.caracter,
  nome: Esquema.caracter,
  dataAdmissao: Esquema.caracter,
  dataDemissao: Esquema.caracter,
  secretaria: Esquema.caracter,
  regime: Esquema.caracter,
  cargo: Esquema.caracter,
  cargoComissionado: Esquema.caracter,
  periodos: Esquema.lista(Esquema.objeto([
    dataInicial           : Esquema.caracter,
    dataFinal             : Esquema.caracter,
    suspensos             : Esquema.caracter,
    faltas                : Esquema.caracter,
    interesseParticular   : Esquema.caracter,
    acompanhamentoConjuge : Esquema.caracter,
    vacancia              : Esquema.caracter,
    semFrequencia         : Esquema.caracter,
    numLinha              : Esquema.caracter,
    situacao              : Esquema.caracter
  ])),
  afastamentos: Esquema.lista(Esquema.objeto([
    dataInicial		      : Esquema.caracter,
    dataFinal			  : Esquema.caracter,
    dataRetorno			  : Esquema.caracter,
    motivo				  : Esquema.caracter
  ])),
  pagamentos: Esquema.lista(Esquema.objeto([
    nomeEvento		      	: Esquema.caracter,
    competencia			  	: Esquema.caracter,
    referencia				: Esquema.numero,
    valor				  	: Esquema.numero
  ]))
]


calcularDiasNoPeriodo = { afast, periodoDe, periodoAte ->
  overlapInicio = periodoDe
  se(afast.inicioAfastamento > periodoDe){
    overlapInicio = afast.inicioAfastamento
  }
  overlapFim = periodoAte
  se(afast.fimAfastamento < periodoAte){
    overlapFim = afast.fimAfastamento
  }
  dias = 0
  se(overlapInicio <= overlapFim){
    dias = Datas.diferencaDias(overlapInicio, overlapFim) +1 
  }
  dias
}


fonte = Dados.dinamico.v2.novo(esquema)
mapa = [:]
fonteGestaoPeriodoAquisitivo = Dados.rh.v1.gestaoPeriodoAquisitivo;
fonteMatriculas = Dados.pessoal.v2.matriculas;
fonteAfastamentos = Dados.pessoal.v2.afastamentos;

filtroGestaoPeriodoAquisitivo = Criterio.onde("situacao").contidoEm(p_situacoes, [delimitador: "'"]).
  e("matricula").contidoEm(p_matricula,[delimitador: ""])

imprimir "filtroGestaoPeriodoAquisitivo: $filtroGestaoPeriodoAquisitivo"
imprimir "idMatricula: $p_matricula"

camposPeriodo = "matricula(numero, tipo, id, pessoa(id, nome, cpf, dataNascimento), contrato), movimentacoes(motivo, quantidade, dataMovimento, tipo, id, concessao(dataInicioGozo, id, dataFimGozo, dataMovimento, dataPagamento, diasGozo, diasAbono), cancelamento(id, dataCancelamento), suspensao(dataFim, dataInicio, id)), composicoes(dataInicio, dataFim, quantidade), id, situacao, dataInicial, dataFinal, cancelados, suspensos, saldo, direito, configuracaoLicencaPremio(id,tipoAfastamento(id, descricao, classificacao))"


camposMatricula =  "grupoFuncional(descricao, id), organograma(numero, nivel, descricao, id), pessoa(id, cpf, nome), rescisao(data, id), id, tipo, dataInicioContrato, situacao, inicioVigencia, rendimentoMensal, funcionario(cargo(id, descricao), cargoComissionado(id, descricao), vinculoEmpregaticio(descricao, sefip))"

dadosGestaoPeriodoAquisitivo = fonteGestaoPeriodoAquisitivo.busca(criterio: filtroGestaoPeriodoAquisitivo, ordenacao: "matricula, dataInicial", campos: camposPeriodo)

numeroLinha = 0

imprimir "montagem configuracao"
/*TIPOS DE AFASTAMENTOS DA CONFIGURACAO*/
fonteConfiguracaoLicencaPremio = Dados.rh.v1.configuracaoLicencaPremio; 
listaIdsCOnfig = dadosGestaoPeriodoAquisitivo.collect{it.configuracaoLicencaPremio.id}.unique()
filtroConfiguracaoLicencaPremio = Criterio.onde("id").contidoEm(listaIdsCOnfig, [delimitador: ""])
imprimir "filtroConfiguracaoLicencaPremio: $filtroConfiguracaoLicencaPremio"

dadosConfiguracaoLicencaPremio = fonteConfiguracaoLicencaPremio.busca(criterio: filtroConfiguracaoLicencaPremio,campos: "id, suspensoes(tipoAfastamento(descricao, classificacao, id)), cancelamentos(tipoAfastamento(id, descricao))")

def mapaTiposAfastamento = dadosConfiguracaoLicencaPremio.collectEntries { cfg ->

    def descricoes = cfg.suspensoes.collect { it.tipoAfastamento.descricao } +
        cfg.cancelamentos.collect { it.tipoAfastamento.descricao }

    [(cfg.id): descricoes.unique()]
}

imprimir "mapaTiposAfastamento: $mapaTiposAfastamento"

percorrer (dadosGestaoPeriodoAquisitivo) { p ->
  chave = [matricula: p.matricula.id]
  se(mapa[chave]){
    numeroLinha ++;
  }senao{
    numeroLinha = 1;
  }
  //buscar dados da matricula
  fonteMatricula = fonteMatriculas.busca(campos:camposMatricula, criterio: Criterio.onde("id").contidoEm(p_matricula, [delimitador: ""])).each{ m ->
    dataAdmissao = m.dataInicioContrato.formatar("dd/MM/yyyy")
    dataDemissao = m.rescisao?.data?.formatar("dd/MM/yyyy")
    se(dataDemissao == "01/01/1800"){
      dataDemissao = ""
    }
    secretaria = "$m.organograma.numero - $m.organograma.descricao"
    se(!mapa[chave]){
      mapa[chave] = [
        matriculaId: p.matricula.id,
        matricula: p.matricula.numero,
        nome: p.matricula.pessoa.nome,
        dataAdmissao: dataAdmissao,
        dataDemissao: dataDemissao,
        secretaria: secretaria,
        regime: m.funcionario.vinculoEmpregaticio.descricao,
        cargo: m.funcionario.cargo.descricao,
        cargoComissionado: m.funcionario.cargoComissionado.descricao,
        periodos: [],
        afastamentos: [],
        pagamentos: []
      ]
    }
  }
  
  
  /*PAGAMENTOS*/
  fonteAfastamentosLicPremio = Dados.pessoal.v2.afastamentos;
  filtroAfastamentosLicPremio = Criterio.onde("matricula.id").igual(p.matricula.id)
  .e("inicioAfastamento").menorOuIgualQue(p.dataFinal.format("yyyy-MM-dd"),[delimitador: "'"])
  .e("fimAfastamento").maiorOuIgualQue(p.dataInicial.format("yyyy-MM-dd"),[delimitador: "'"])
  .e("tipoAfastamento.descricao").contidoEm(p.configuracaoLicencaPremio.tipoAfastamento.descricao, [delimitador: "'"])
  
  imprimir "filtroAfastamentosLicPremio: $filtroAfastamentosLicPremio"
  
  dadosAfastamentosLicPremio = fonteAfastamentosLicPremio.busca(criterio: filtroAfastamentosLicPremio,campos: "id,inicioAfastamento, fimAfastamento, retornoTrabalho, unidade, decorrente, tipoAfastamento(descricao, classificacao), quantidadeDias")
  
  percorrer(dadosAfastamentosLicPremio){ afast -> 
    String competenciaInicial = afast?.inicioAfastamento?.format("yyyy-MM")
    String competenciaFinal   = afast?.fimAfastamento?.format("yyyy-MM")
    
    imprimir p.matricula.id, competenciaInicial, competenciaFinal
    
    fonteRemuneracoes = Dados.folha.v2.remuneracoes;
    /*filtroRemuneracoes = Criterio.onde("matricula.id").igual(p.matricula.id)
    .e("subTipoProcessamento").igual('INTEGRAL')
    .e("tipoProcessamento").igual('MENSAL')
    .e("competencia").maiorOuIgualQue(competenciaInicial, [delimitador: "'"])
    .e("competencia").menorOuIgualQue(competenciaFinal, [delimitador: "'"])
    */
    
    /*PARA LICENÇAS GOZADAS*/
    filtroRemuneracoes = "matricula.id = $p.matricula.id and tipoProcessamento in ('MENSAL') and competencia >= '$competenciaInicial' and competencia <= '$competenciaFinal'"
    imprimir "filtroRemuneracoes: $filtroRemuneracoes"
    
    dadosRemuneracoes = fonteRemuneracoes.buscaComEventos(criterio: filtroRemuneracoes,campos: "eventos(id, tipo, classificacaoEvento, valorCalculado, valorReferencia, codigoEvento, descricaoEvento), id, tipoProcessamento, competencia, subTipoProcessamento, totalBruto, totalDesconto, valorLiquido")
    
    percorrer (dadosRemuneracoes) { r ->
      imprimir "remuneracao: $r"
      percorrer(r.eventos.findAll{s -> s.codigoEvento.toString() in ['1']}){ evento -> 
        descricaoEvento = "$evento.codigoEvento - $evento.descricaoEvento"
        imprimir "descricaoEvento: $descricaoEvento"
        competencia = r.competencia.toString().split("-").reverse().join("/")
        mapa[chave].pagamentos << [
          nomeEvento: descricaoEvento,
          competencia: competencia,
          referencia: evento.valorReferencia,
          valor: evento.valorCalculado
        ]
      }
    }
  }
  /*FIM PAGAMENTOS*/
  
  /*AFASTAMENTOS DO PERIODO*/
  fonteAfastamentos = Dados.pessoal.v2.afastamentos;
  filtroAfastamentos = Criterio.onde("matricula.id").igual(p.matricula.id)
  .e("inicioAfastamento").menorOuIgualQue(p.dataFinal.format("yyyy-MM-dd"),[delimitador: "'"])
  .e("fimAfastamento").maiorOuIgualQue(p.dataInicial.format("yyyy-MM-dd"),[delimitador: "'"])
  //.e("unidade").igual("DIAS")
  //.e("abonar").ehFalso()
  //.e("decorrente").igual("FALTAS")
  
  imprimir "filtroAfastamentos: $filtroAfastamentos"
  
  dadosFaltas = fonteAfastamentos.busca(criterio: filtroAfastamentos,campos: "id,inicioAfastamento, unidade,abonar, fimAfastamento, decorrente, tipoAfastamento(descricao, classificacao), quantidadeDias")
  
  
  /*FIM AFASTAMENTOS*/
  diasSuspensos = dadosFaltas
  .findAll {
    it.tipoAfastamento.descricao in ['SUSPENSÃO', 'SUSPENSAO DE ESTAGIO PROBATORIO']
  }.sum {
    calcularDiasNoPeriodo(it, p.dataInicial, p.dataFinal)
  }?:0
  
  diasFaltas = dadosFaltas.findAll {
    it.decorrente == "FALTAS" && it.unidade == 'DIAS' && it.abonar == false
  }.sum {
    calcularDiasNoPeriodo(it, p.dataInicial, p.dataFinal)
  }?:0
  
  diasInteresseParticular = dadosFaltas
  .findAll {
    it.decorrente == "LICENCA" &&
      it.tipoAfastamento.descricao in ['Licença p/ Acomp.de Familia (após 60 dias)', 'Licença p/ Acomp.de Familia (até 60 dias)', 'Licença sem Vencimentos']
  }
  .sum {
    calcularDiasNoPeriodo(it, p.dataInicial, p.dataFinal)
  }?:0
  
  diasAcompanhamentoConjuge = dadosFaltas
  .findAll {
    it.decorrente == "LICENCA" &&
      it.tipoAfastamento.descricao in ['Licença p/ acomp. cônjuge s/ venc.']
  }
  .sum {
    calcularDiasNoPeriodo(it, p.dataInicial, p.dataFinal)
  }?:0
  
  diasVacancia = dadosFaltas
  .findAll {
    it.tipoAfastamento.descricao in ['VACÂNCIA']
  }
  .sum {
    calcularDiasNoPeriodo(it, p.dataInicial, p.dataFinal)
  }?:0
  
  diasSemFrequencia = dadosFaltas
  .findAll {
    it.tipoAfastamento.descricao in ['Afastado s/ frequência', 'Afastado sem frequência (lic sem remuneração)']
  }
  .sum {
    calcularDiasNoPeriodo(it, p.dataInicial, p.dataFinal)
  }?:0
  
  dataInicial = p.dataInicial?.formatar("dd/MM/yyyy")
  dataFinal = p.dataFinal?.formatar("dd/MM/yyyy")  
  situacaoPeriodo = p.$situacao.descricao
  mapa[chave].periodos << [
    dataInicial : dataInicial,
    dataFinal : dataFinal,
    suspensos : diasSuspensos,
    faltas : diasFaltas,
    interesseParticular : diasInteresseParticular,
    acompanhamentoConjuge : diasAcompanhamentoConjuge,
    vacancia : diasVacancia,
    semFrequencia : diasSemFrequencia, 
    numLinha : numeroLinha,
    situacao : situacaoPeriodo
  ]
  
  imprimir mapa[chave].periodos
}

/*AFASTAMENTOS DO PERIODO*/

filtroAfastamentos = Criterio.onde("matricula.id").contidoEm(p_matricula,[delimitador: ""])
.e("tipoAfastamento.descricao").contidoEm(['FERIAS PREMIO'], [delimitador: "'"])

imprimir "filtroAfastamentos: $filtroAfastamentos"

dadosAfastamentos = fonteAfastamentos.busca(criterio: filtroAfastamentos,campos: "id,inicioAfastamento, unidade, fimAfastamento, retornoTrabalho, decorrente, tipoAfastamento(descricao, classificacao), quantidadeDias, observacao")
percorrer(dadosAfastamentos){ a -> 
  mapa[chave].afastamentos << [
    dataInicial: a.inicioAfastamento?.formatar("dd/MM/yyyy"),
    dataFinal: a.fimAfastamento?.formatar("dd/MM/yyyy"),
    dataRetorno: a.retornoTrabalho?.formatar("dd/MM/yyyy"),
    motivo: a?.observacao?.substituir("\n", " ")?:""
  ]
}

/*FIM AFASTAMENTOS*/

/*PARA LICENÇAS PAGAS COMO ABONO*/
fonteRemuneracoes = Dados.folha.v2.remuneracoes;
//filtroRemuneracoes = "matricula.id = $p.matricula.id"
filtroRemuneracoes = Criterio.onde("matricula.id").contidoEm(p_matricula,[delimitador: ""])
imprimir "filtroRemuneracoes abono: $filtroRemuneracoes"

dadosRemuneracoes = fonteRemuneracoes.buscaComEventos(criterio: filtroRemuneracoes,campos: "eventos(id, tipo, classificacaoEvento, valorCalculado, valorReferencia, codigoEvento, descricaoEvento), id, tipoProcessamento, competencia, subTipoProcessamento, totalBruto, totalDesconto, valorLiquido")
dadosRemuneracoes = dadosRemuneracoes.findAll{s -> s.eventos.any{ e -> e.codigoEvento.toString() in ['345']}}
percorrer (dadosRemuneracoes) { r ->
  imprimir "remuneracao abono: $r"
  percorrer(r.eventos.findAll{s -> s.codigoEvento.toString() in ['345']}){ evento -> 
    descricaoEvento = "abono $evento.codigoEvento - $evento.descricaoEvento"
    imprimir "descricaoEvento abono: $descricaoEvento"
    competencia = r.competencia.toString().split("-").reverse().join("/")
    mapa[chave].pagamentos << [
      nomeEvento: descricaoEvento,
      competencia: competencia,
      referencia: evento.valorReferencia,
      valor: evento.valorCalculado
    ]
  }
}


mapa.each{ k, v->
  imprimir "k: $k, v: $v"
  imprimir v.periodos.size()
  fonte.inserirLinha(v)
}


retornar fonte