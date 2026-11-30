esquema = [
  matricula: Esquema.numero,
  nome_serv: Esquema.caracter,
  cargo_sev: Esquema.caracter,
  cargo_cc_sev: Esquema.caracter,
  dt_admissao_sev: Esquema.caracter,
  ctps_numero_sev: Esquema.caracter,
  ctps_serie_sev: Esquema.caracter,
  cargaHora_serv: Esquema.caracter,
  centro_custo: Esquema.caracter,
  unidade: Esquema.caracter,
  data_ini: Esquema.caracter,
  data_fim: Esquema.caracter,
  regime: Esquema.caracter,
  situacao: Esquema.caracter,
  local: Esquema.caracter,
  quebra: Esquema.caracter,
  competencia: Esquema.caracter, 
  origemSalario: Esquema.caracter, 
  origemSalarioFiltro: Esquema.caracter, 
  ponto_lista: Esquema.lista(Esquema.objeto([
    data_ponto: Esquema.caracter,
    dia_semana: Esquema.caracter,
    situacao: Esquema.caracter
  ])),
]

organogramaParam = parametros.organograma?.selecionados?.valor?:nulo
principalParam = parametros.principal?.selecionado?.valor?:nulo
imprimir "principalParam $principalParam"

selecoesSelecao = []
parametros.selecaoAvancada.selecionados.each() { item ->
  selecoesSelecao << item.valor
}
if (parametros.selecaoAvancada.selecionados.size() == 0) {
  selecoesSelecao = nulo
}

fonte = Dados.dinamico.v2.novo(esquema)

fonteMatriculas = Dados.pessoal.v2.matriculas
fonteRemuneracoes = Dados.folha.v2.remuneracoes

criterioMatricula = Criterio.onde('organograma.id').contidoEm(organogramaParam, [delimitador:''])
.e('situacao').naoContidoEm(['DEMITIDO','CESSADO'])

criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])

param = [selecaoAvancada: criterioSelecaoAvancada]
imprimir "selecaoParam $param"

dadosMatriculas = fonteMatriculas.busca(
  campos: "id, codigoMatricula(numero), pessoa(id, nome), funcionario(cargo(descricao),cargoComissionado(id,descricao),quantidadeHorasSemana,vinculoEmpregaticio(descricao)), situacao, dataInicioContrato, organograma(numero, descricao)",
  criterio: criterioMatricula,
  parametros: param
)

imprimir "Quantidade registro matricula: " + dadosMatriculas.size()

// -------------------------- FILTRO DE EVENTOS --------------------------
// Regra:
// Gerar somente matrículas que possuem evento código 1
// e NÃO possuem evento código 2.
//
// Debug:
// Acompanhar por matrícula, nome, folha e eventos encontrados.

EVENTO_OBRIGATORIO = 1
EVENTO_BLOQUEIO = 2

mapaEventosMatricula = [:]
mapaFolhaMatricula = [:]
mapaInfoMatricula = [:]

idsMatriculas = dadosMatriculas.collect { it.id }.unique()

imprimir "DEBUG inicio montagem mapa eventos"
imprimir "DEBUG total ids matriculas: ${idsMatriculas.size()}"

percorrer(dadosMatriculas) { mat ->
  mapaInfoMatricula[mat.id] = [
    numero: mat.codigoMatricula?.numero,
    nome: mat.pessoa?.nome
  ]

  mapaEventosMatricula[mat.id] = [
    temEvento1: false,
    temEvento2: false,
    eventosEncontrados: []
  ]
}

contadorLoteMat = 0

idsMatriculas.collate(500).each { loteMatriculas ->
  contadorLoteMat++

  imprimir "DEBUG lote matriculas ${contadorLoteMat} tamanho: ${loteMatriculas.size()}"

  filtroFolhasEventos = "matricula.id in (${loteMatriculas.join(',')})"

  dadosFolhasEventos = fonteRemuneracoes.busca(
    criterio: filtroFolhasEventos,
    campos: "id, matricula(id)",
    parametros: param
  )

  folhasIds = []

  percorrer(dadosFolhasEventos) { folha ->
    folhasIds << folha.id
    mapaFolhaMatricula[folha.id] = folha.matricula.id
  }

  imprimir "DEBUG lote matriculas ${contadorLoteMat} folhas encontradas: ${folhasIds.size()}"

  contadorLoteFolha = 0

  folhasIds.unique().collate(50).each { loteFolhas ->
    contadorLoteFolha++

    imprimir "DEBUG lote matriculas ${contadorLoteMat} / lote folhas ${contadorLoteFolha} tamanho: ${loteFolhas.size()}"

    criterioEventosFiltro = Criterio.onde('configuracao.codigo').contidoEm(
      [EVENTO_OBRIGATORIO, EVENTO_BLOQUEIO],
      [delimitador: '']
    )

    eventosFolhas = fonteRemuneracoes.buscaEventosDeFolhas(
      campos: "folhaId, codigoEvento, descricaoEvento",
      criterio: criterioEventosFiltro,
      parametros: [folhasIds: loteFolhas.join(', ')]
    )

    qtdEventosLote = 0

    percorrer(eventosFolhas) { evento ->
      qtdEventosLote++

      idMatriculaEvento = mapaFolhaMatricula[evento.folhaId]

      se(idMatriculaEvento){
        infoMatricula = mapaInfoMatricula[idMatriculaEvento]

        codigoEventoNumero = evento.codigoEvento?.toString()?.toInteger()

        mapaEventosMatricula[idMatriculaEvento].eventosEncontrados << codigoEventoNumero

        imprimir "DEBUG EVENTO ENCONTRADO | matId: ${idMatriculaEvento} | matricula: ${infoMatricula?.numero} | nome: ${infoMatricula?.nome} | folhaId: ${evento.folhaId} | evento: ${codigoEventoNumero} - ${evento.descricaoEvento}"

        se(codigoEventoNumero == EVENTO_OBRIGATORIO){
          mapaEventosMatricula[idMatriculaEvento].temEvento1 = true
        }

        se(codigoEventoNumero == EVENTO_BLOQUEIO){
          mapaEventosMatricula[idMatriculaEvento].temEvento2 = true
        }
      }
    }

    imprimir "DEBUG eventos encontrados no lote folhas ${contadorLoteFolha}: ${qtdEventosLote}"
  }
}

qtdComEvento1 = mapaEventosMatricula.findAll { k, v -> v.temEvento1 }.size()
qtdComEvento2 = mapaEventosMatricula.findAll { k, v -> v.temEvento2 }.size()
qtdElegiveis = mapaEventosMatricula.findAll { k, v -> v.temEvento1 && !v.temEvento2 }.size()

imprimir "DEBUG com evento 1: ${qtdComEvento1}"
imprimir "DEBUG com evento 2: ${qtdComEvento2}"
imprimir "DEBUG elegiveis evento 1 sem evento 2: ${qtdElegiveis}"

mapaEventosMatricula.each { idMat, ev ->
  infoMat = mapaInfoMatricula[idMat]

  se(ev.temEvento1 || ev.temEvento2){
    imprimir "DEBUG RESUMO MATRICULA | matId: ${idMat} | matricula: ${infoMat?.numero} | nome: ${infoMat?.nome} | temEvento1: ${ev.temEvento1} | temEvento2: ${ev.temEvento2} | eventos: ${ev.eventosEncontrados}"
  }
}

// -------------------------- GERAÇÃO DO RELATÓRIO --------------------------

percorrer (dadosMatriculas) { i ->

  eventosMatricula = mapaEventosMatricula[i.id] ?: [temEvento1: false, temEvento2: false, eventosEncontrados: []]

  imprimir "DEBUG VALIDANDO MATRICULA | matId: ${i.id} | matricula: ${i.codigoMatricula?.numero} | nome: ${i.pessoa?.nome} | temEvento1: ${eventosMatricula.temEvento1} | temEvento2: ${eventosMatricula.temEvento2} | eventos: ${eventosMatricula.eventosEncontrados}"

  passouFiltroEventos = eventosMatricula.temEvento1 && !eventosMatricula.temEvento2

  se(!passouFiltroEventos){
    imprimir "DEBUG IGNORADA PELO FILTRO EVENTOS | matricula: ${i.codigoMatricula?.numero} | nome: ${i.pessoa?.nome}"
  }

  se(passouFiltroEventos){

    imprimir "DEBUG APROVADA PELO FILTRO EVENTOS | matricula: ${i.codigoMatricula?.numero} | nome: ${i.pessoa?.nome}"

    idCC = i?.funcionario?.cargoComissionado?.id?:0

    se(idCC > 0){
    
    unidade_orga = ""

    fonteOrganogramas = Dados.pessoal.v2.organogramas
    filtroOrganogramas = "numero = '" + i.organograma.numero + "'"
    
    dadosOrganogramas = fonteOrganogramas.busca(
      criterio: filtroOrganogramas,
      campos: "responsavel(nome, idPessoa), nivel, descricao, id, configuracao(id, niveis(id, descricao, nivel, quantidadeDigitos)), numero"
    )

    orgaDigitosNivel1 = 0
    orgaDigitosNivel2 = 0

    percorrer (dadosOrganogramas) { itemOrganogramas ->
      
      fonteConfiguracoesOrganogramas = Dados.pessoal.v2.configuracoesOrganogramas
      filtroConfiguracoesOrganogramas = "id = $itemOrganogramas.configuracao.id"

      dadosConfiguracoesOrganogramas = fonteConfiguracoesOrganogramas.busca(
        criterio: filtroConfiguracoesOrganogramas,
        campos: "id, descricao, niveis(descricao, nivel, quantidadeDigitos)"
      )

      percorrer (dadosConfiguracoesOrganogramas) { itemConfiguracoesOrganogramas ->
        niveis = itemConfiguracoesOrganogramas.niveis

        percorrer(niveis){ n ->
          se(n.nivel == 1){  
            orgaDigitosNivel1 = n.quantidadeDigitos
          }

          se(n.nivel == 2){  
            orgaDigitosNivel2 = n.quantidadeDigitos
          }
        }
      }
    }

    organogramaPrincipal = i.organograma.numero.esquerda(orgaDigitosNivel1)
    organogramaPrincipal = organogramaPrincipal+''+'0'.repetir(orgaDigitosNivel2)
    
    fonteOrganogramas = Dados.pessoal.v2.organogramas
    filtroOrganogramas = "numero = '" + organogramaPrincipal + "'"

    dadosOrganogramas = fonteOrganogramas.busca(
      criterio: filtroOrganogramas,
      campos: "descricao"
    )
    
    percorrer (dadosOrganogramas) { itemOrganogramas ->
      unidade_orga = itemOrganogramas.descricao
    }
    
    matricula = i.codigoMatricula.numero
    servNome = i.pessoa.nome
    servCargo = i.funcionario.cargo.descricao
    servCargoCc = i.funcionario.cargoComissionado.descricao
    ponto_lista = []
    
    filtroRemuneracoes = "matricula.id = ${i.id}"

    dadosRemuneracoes = fonteRemuneracoes.busca(
      criterio: filtroRemuneracoes,
      campos: "matricula(id, funcionario(origemSalario, cargo(tipo(classificacao)), cargoComissionado(tipo(classificacao))))",
      parametros: param
    )

    mapaMat = [:]

    percorrer(dadosRemuneracoes) { item ->
      se(!mapaMat[item.matricula.id]){
        mat = item.matricula
        mapaMat[item.matricula.id] = [
          origemSalario: mat?.funcionario?.origemSalario?:"", 
          cargo: mat?.funcionario?.cargo?.tipo?.classificacao?:"",
          cargoComissionado: mat?.funcionario?.cargoComissionado?.tipo?.classificacao?:"",
        ]
      }
    }

    origemSalario = mapaMat[i.id]?.origemSalario?:""
    origemSalarioFiltro = mapaMat[i.id]?.origemSalario?:""

    se(origemSalario=="CARGO"){
      origemSalario = "Contratual"
    }

    se(origemSalario=="CARGO_COMISSIONADO"){
      origemSalario = "Comissionado"
    }
    
    se(!principalParam || origemSalarioFiltro==principalParam){
      fonte.inserirLinha(
        matricula: matricula,
        nome_serv: servNome,
        cargo_sev: servCargo,
        cargo_cc_sev: servCargoCc,
        ctps_numero_sev: "",
        ctps_serie_sev: "",
        cargaHora_serv: i.funcionario?.quantidadeHorasSemana?:"",
        centro_custo: i.organograma?.descricao?:"",
        unidade: unidade_orga,
        data_ini: "",
        data_fim: "",
        regime: i.funcionario?.vinculoEmpregaticio?.descricao?:"",
        situacao: "", 
        local: "",
        quebra: "",
        competencia: "",
        origemSalario: origemSalario,
        origemSalarioFiltro: origemSalarioFiltro, 
        dt_admissao_sev: i.dataInicioContrato.format("dd/MM/yyyy"),
        ponto_lista: ponto_lista
      )
    }
  }
}

}

retornar fonte