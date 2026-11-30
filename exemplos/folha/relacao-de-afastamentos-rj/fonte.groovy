// Componentes
UtilParam = importar('utilitario_parametro')

// Esquema
esquema = [
  matricula_codigoMatricula_numero		: Esquema.numero,
  matricula_codigoMatricula_contrato	: Esquema.numero,
  matricula_pessoa_nome					: Esquema.caracter,
  matricula_situacao					: Esquema.caracter,
  quantidadeAfastamento                 : Esquema.caracter,
  inicioAfastamento						: Esquema.data,
  fimAfastamento						: Esquema.data,
  retornoTrabalho                       : Esquema.caracter,
  tipoAfastamento_descricao				: Esquema.caracter,
  tipoAfastamento_classificacao         : Esquema.caracter,
  observacao                            : Esquema.caracter,
  remunerado                            : Esquema.caracter,
  grupoFuncionalDescricao				: Esquema.caracter,
  organogramaDescricao					: Esquema.caracter,
  secretaria							: Esquema.caracter,
  quebraCampo							: Esquema.caracter,
  descricaoQuebra						: Esquema.caracter,
  unidadeMedidaQuantidadeAfastamento    : Esquema.caracter,
  quantidadeAfastamentoHHMM             : Esquema.caracter,
  quantidadeAfastamentoFormatado        : Esquema.caracter,
  
]	

// Fontes de Dados
fonte = Dados.dinamico.v2.novo(esquema)
fonteMatriculas = Dados.pessoal.v2.matriculas
fonteAfastamentos = Dados.pessoal.v2.afastamentos
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica

// Parâmetros
p_Demitidos = parametros.demitidos.selecionado
p_Tipodeafastamento = parametros.tipodeafastamento?.selecionados?.valor?.collect{it.toString()}?:nulo
p_dataInicial = parametros.dataInicial.valor.formatar('yyyy-MM-dd')
p_dataFinal = parametros.dataFinal.valor.formatar('yyyy-MM-dd')
p_Matriculas = parametros.matriculas.selecionados?.valor?:null
p_afastamentosFinalizados = parametros.p_afastamentosFinalizados?.selecionado?.valor?:nulo
gerarAfastamentos = parametros.gerarAfastamentos?.selecionado?.valor?:nulo

// Criterio
filtroAfastamentos = "id > 0"

if(p_afastamentosFinalizados == 'SIM') {
  filtroAfastamentos += " and (fimAfastamento >= ${p_dataInicial} or fimAfastamento is null) and inicioAfastamento <= ${p_dataFinal}"
} else { 
  filtroAfastamentos += " and inicioAfastamento >= ${p_dataInicial} and inicioAfastamento <= ${p_dataFinal}" 
}

if (p_Matriculas) {
  filtroAfastamentos +=" and matricula.id in(${p_Matriculas.join(', ')})"
}

// Ordenações e Quebras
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

remunerado = "N"
observacao = ""
temCedencia = "N"
consideraVencimento = ""

// Execução das Fontes
camposAfastamento = " unidade, id, quantidade, matricula(id, situacao, codigoMatricula(numero,contrato), pessoa(id, nome)), inicioAfastamento, fimAfastamento, retornoTrabalho, observacao, orgaoDestino(razaoSocial), tipoAfastamento(id, descricao, classificacao)"
dadosAfastamentos = fonteAfastamentos.busca(campos: camposAfastamento, criterio: filtroAfastamentos)
objDados = []

for (itemAfastamentos in dadosAfastamentos) {
  
  if(itemAfastamentos.tipoAfastamento.classificacao == "FALTA" && itemAfastamentos.unidade != "DIAS"){
    continue
  }
  
  if(itemAfastamentos.tipoAfastamento.classificacao == "CEDENCIA"){
    temCedencia = "S"
  }
  
  if (p_Tipodeafastamento) {
    if (!p_Tipodeafastamento.contains(itemAfastamentos.tipoAfastamento.id.toString())) {
      continue
    }
  }
  
  if (p_Demitidos) {
    if (p_Demitidos.toString().equals("Nao") && itemAfastamentos.matricula.situacao.toString().equals("DEMITIDO")) {
      continue
    }
  }
  
  filtroMatriculas = "id = ${itemAfastamentos.matricula.id}"
  camposMatricula = "id, grupoFuncional(descricao), organograma(id, numero,descricao, configuracao(id, niveis)), funcionario(vinculoEmpregaticio(descricao), cargo(descricao)),estagiario.cargo.descricao"
  dadosMatriculas = fonteMatriculas.busca(campos : camposMatricula, criterio : filtroMatriculas)
  
  for (itemMatriculas in dadosMatriculas) {
    grupoFuncionalDescricao	= itemMatriculas.grupoFuncional.descricao
    organogramaDescricao	= itemMatriculas.organograma.descricao
    vinculoEmpregaticio		= itemMatriculas.funcionario.vinculoEmpregaticio.descricao  
    cargo					= itemMatriculas.funcionario.cargo.descricao ?: itemMatriculas.estagiario.cargo.descricao
    
    // Definindo Quebras
    secretaria = ''
    descricaoQuebra = ""
    quebraCampo	  = ""
    if (quebra == 'grupoFuncional') {   
      quebraCampo = grupoFuncionalDescricao
      descricaoQuebra = "Grupo funcional"
    } else if (quebra == 'organogramaNivel3') {
      quebraCampo = organogramaDescricao
      descricaoQuebra = "Estrutura organizacional"
    } else if (quebra == 'vinculoEmpregaticio') {
      quebraCampo = vinculoEmpregaticio
      descricaoQuebra = "Vinculo Empregatício"    
    } else if (quebra == 'lotacaoFisica') {
      camposLotacao = "lotacaoFisica(numero, descricao)"
      fonteMatriculas.buscaMatriculaLotacaoFisica(campos : camposLotacao, criterio : "principal = true", parametros :["matriculaId":itemMatriculas.id]).each{ itemLotacao ->   
        quebraCampo = itemLotacao.lotacaoFisica.numero + " - " + itemLotacao.lotacaoFisica.descricao
      }
      descricaoQuebra = "Lotação Física Principal"    
    } else if (quebra == 'cargo') {
      quebraCampo = cargo
      descricaoQuebra = "Cargo"  
    } else if (quebra == 'secretaria') {
      secretaria = UtilParam.retornaDescricaoQuebraSecretaria(itemMatriculas.organograma)
      if(secretaria){
        quebraCampo = secretaria.substring(11)
      }
      
      descricaoQuebra = "Secretaria"
      if (!secretaria) {
        continue
      }
    }
  }
  
  fonteTipoAfastamento = Dados.pessoal.v2.tipoAfastamento;
  filtroTipoAfastamento = "id = $itemAfastamentos.tipoAfastamento.id"
  dadosTipoAfastamento = fonteTipoAfastamento.busca(criterio: filtroTipoAfastamento,campos: "consideraVencimento")
  
  percorrer(dadosTipoAfastamento) { itemTiposAfastamento ->
    consideraVencimento = itemTiposAfastamento.consideraVencimento
    
    objDados << [
      unidadeMedidaQuantidadeAfastamento  : (itemAfastamentos.unidade ?: "").toLowerCase(),
      quantidadeAfastamentoFormatado : {
        def qtd = itemAfastamentos.quantidade ?: 0
        def unidade = (itemAfastamentos.unidade ?: "").toLowerCase()
        
        if (unidade.contains("dia")) {
          int dias = (int) Math.round(qtd)
          return "${dias} dia(s)"
        } else if (unidade.contains("hora")) {
          int horas = (int) qtd
          int minutos = (int) ((qtd - horas) * 60)
          def tempo = String.format("%02d:%02d", horas, minutos)
          return "${tempo} hora(s)"
        } else {
          // Caso queira só imprimir número e unidade em minúsculo
          return "${qtd} ${unidade}"
        }
        
      }(),
      
      matricula_codigoMatricula_numero	    : itemAfastamentos.matricula.codigoMatricula.numero,
      matricula_codigoMatricula_contrato	: itemAfastamentos.matricula.codigoMatricula.contrato,
      nomeSocial							: getNomeSocial(itemAfastamentos.matricula.pessoa.id),
      matricula_pessoa_nome				    : nomeSocial ?: itemAfastamentos.matricula.pessoa.nome,
      matricula_situacao					: itemAfastamentos.matricula.situacao,
      quantidadeAfastamento                 : itemAfastamentos.quantidade,
      inicioAfastamento					    : itemAfastamentos.inicioAfastamento,
      fimAfastamento						: itemAfastamentos.fimAfastamento.format("dd/MM/yyyy") == "01/01/1800" ? null : itemAfastamentos.fimAfastamento,
      retornoTrabalho                       : itemAfastamentos.retornoTrabalho.formatar("dd/MM/yyyy"),
      tipoAfastamento_descricao			    : itemAfastamentos.tipoAfastamento.descricao,
      tipoAfastamento_classificacao         : itemAfastamentos.tipoAfastamento.$classificacao.descricao,
      observacao                            : temCedencia == "N" ? itemAfastamentos.observacao : itemAfastamentos.orgaoDestino.razaoSocial,
      remunerado                            : consideraVencimento == true ? "S" : "N",
      grupoFuncionalDescricao				: grupoFuncionalDescricao != "" ? grupoFuncionalDescricao : "Não definido(s)",
      organogramaDescricao				    : organogramaDescricao != "" ? organogramaDescricao : "Não definido(s)",
      secretaria							: secretaria != "" ? secretaria : "Não definida(s)",
      quebraCampo							: quebraCampo,
      descricaoQuebra						: descricaoQuebra
    ]
  }
}

imprimir "151: " + objDados


if (gerarAfastamentos == 'emAberto') {
  objDados = objDados.findAll { it.fimAfastamento == null }
} else if (gerarAfastamentos == 'finalizados') {
  objDados = objDados.findAll { it.fimAfastamento != null }
}

//----- Ordenação lista ----
if (ordenar == 'codigo') {
  sorted = objDados.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.matricula_codigoMatricula_numero <=> o2.matricula_codigoMatricula_numero }
} else {
  sorted = objDados.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.matricula_pessoa_nome <=> o2.matricula_pessoa_nome }
}

sorted.each{ item ->
  imprimir item
  fonte.inserirLinha(item)
}



def getNomeSocial(idPessoa){
  nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}

retornar fonte