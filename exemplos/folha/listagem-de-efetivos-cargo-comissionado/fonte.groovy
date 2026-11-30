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

//matriculaParam = parametros.matricula?.selecionados?.valor?:nulo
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

situacaoMap = [:]
situacaoMap["TRABALHANDO"]      = [descricao: "Trabalhando"]
situacaoMap["FALTA"]            = [descricao: "Falta"]
situacaoMap["AFASTADO"]         = [descricao: "Afastado"]
situacaoMap["CEDIDO"]           = [descricao: "Cedido"]
situacaoMap["SUSPENSO"]         = [descricao: "Suspenso"]
situacaoMap["FERIAS"]           = [descricao: "Em férias"]
situacaoMap["DEMITIDO"]         = [descricao: "Demitido"]
situacaoMap["SEM_VINCULO"]      = [descricao: "Trabalhador sem vínculo"]
situacaoMap["APOSENTADO"]       = [descricao: "Aposentado"]
situacaoMap["PENSIONISTA"]      = [descricao: "Pensionista"]
situacaoMap["CESSADO"]          = [descricao: "Cessado"]
situacaoMap["BENEFICIO_SUSPENSO"] = [descricao: "Benefício suspenso"]
situacaoMap["EM_SERVICO"]       = [descricao: "Em serviço"]
situacaoMap["INATIVO"]          = [descricao: "Inativo"]

fonte = Dados.dinamico.v2.novo(esquema)


//FONTE DE MATRÍCULAS
fonteMatriculas = Dados.pessoal.v2.matriculas;

criterioMatricula = Criterio.onde('organograma.id').contidoEm(organogramaParam, [delimitador:''])
.e('situacao').naoContidoEm(['DEMITIDO','CESSADO'])
criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])

param = [selecaoAvancada: criterioSelecaoAvancada]
imprimir "selecaoParam $param"

dadosMatriculas = fonteMatriculas.busca(campos: "id, codigoMatricula(numero), pessoa(id, nome), funcionario(cargo(descricao),cargoComissionado(id,descricao),quantidadeHorasSemana,vinculoEmpregaticio(descricao)), situacao, dataInicioContrato, organograma(numero, descricao)"
                                        , criterio: criterioMatricula, parametros: param)
imprimir "Quantidade registro matricula: " + dadosMatriculas.size()
percorrer (dadosMatriculas) { i ->
  //imprimir "idCC Raw ${i?.funcionario?.cargoComissionado?.id}"
  idCC = i?.funcionario?.cargoComissionado?.id?:0

  se(idCC > 0){
    //imprimir "matricula ${i.codigoMatricula.numero}"
    
    unidade_orga = ""
    /*Responsavel do organograma*/
    fonteOrganogramas = Dados.pessoal.v2.organogramas;
    filtroOrganogramas = "numero = '" + i.organograma.numero + "'"
    
    dadosOrganogramas = fonteOrganogramas.busca(criterio: filtroOrganogramas,campos: "responsavel(nome, idPessoa), nivel, descricao, id, configuracao(id, niveis(id, descricao, nivel, quantidadeDigitos)), numero")
    orgaDigitosNivel1 = 0
    orgaDigitosNivel2 = 0
    percorrer (dadosOrganogramas) { itemOrganogramas ->
      
      fonteConfiguracoesOrganogramas = Dados.pessoal.v2.configuracoesOrganogramas;
      filtroConfiguracoesOrganogramas = "id = $itemOrganogramas.configuracao.id"
      dadosConfiguracoesOrganogramas = fonteConfiguracoesOrganogramas.busca(criterio: filtroConfiguracoesOrganogramas,campos: "id, descricao, niveis(descricao, nivel, quantidadeDigitos)")
      percorrer (dadosConfiguracoesOrganogramas) { itemConfiguracoesOrganogramas ->
        niveis = itemConfiguracoesOrganogramas.niveis
        percorrer(niveis){ n ->
          
          se(n.nivel == 1){  
            //imprimir "nivel 1 -> $n"
            orgaDigitosNivel1 = n.quantidadeDigitos
          }
          se(n.nivel == 2){  
            //imprimir "nivel 2 -> $n"
            orgaDigitosNivel2 = n.quantidadeDigitos
          }
        }
        //imprimir "orgaDigitos Nivel 1 $orgaDigitosNivel1"
        //imprimir "orgaDigitos Nivel 2 $orgaDigitosNivel2"
        
      }
      
    }
    organogramaPrincipal = i.organograma.numero.esquerda(orgaDigitosNivel1);
    organogramaPrincipal = organogramaPrincipal+''+'0'.repetir(orgaDigitosNivel2);
    //imprimir "organogramaPrincipal -> $organogramaPrincipal"
    
    fonteOrganogramas = Dados.pessoal.v2.organogramas;
    filtroOrganogramas = "numero = '" + organogramaPrincipal + "'"
    //imprimir "filtro -> $filtroOrganogramas"
    dadosOrganogramas = fonteOrganogramas.busca(criterio: filtroOrganogramas,campos: "descricao")
    
    percorrer (dadosOrganogramas) { itemOrganogramas ->
      //imprimir "unidade/organograma principal -> $itemOrganogramas"
      unidade_orga = itemOrganogramas.descricao
      //imprimir unidade_orga
    }
    
    /*Responsavel do organograma*/
    matricula = i.codigoMatricula.numero
    servNome = i.pessoa.nome
    servCargo = i.funcionario.cargo.descricao
    servCargoCc = i.funcionario.cargoComissionado.descricao
    ponto_lista = []
    
    
    fonteRemuneracoes = Dados.folha.v2.remuneracoes
    filtroRemuneracoes = "matricula.id = ${i.id}"
    dadosRemuneracoes = fonteRemuneracoes.busca(criterio: filtroRemuneracoes, campos: "matricula(id, funcionario(origemSalario, cargo(tipo(classificacao)), cargoComissionado(tipo(classificacao))))",
                                                parametros: param)
    mapaMat = [:]
    percorrer(dadosRemuneracoes) { item ->
      //imprimir "itemRemuneracoes -> ${item.matricula.id} - ${item.matricula.funcionario.origemSalario} -> ${item.matricula.funcionario.cargo.tipo.classificacao} / ${item.matricula.funcionario.cargoComissionado.tipo.classificacao}"
      
      se(!mapaMat[item.matricula.id]){
        mat = item.matricula
        mapaMat[item.matricula.id] = [
          origemSalario: mat?.funcionario?.origemSalario?:"", 
          cargo: mat?.funcionario?.cargo?.tipo?.classificacao?:"",
          cargoComissionado: mat?.funcionario?.cargoComissionado?.tipo?.classificacao?:"",
        ]
        
      }
    }

    
    /*mapaMat[i.id].each {k, v ->
imprimir "k, v -> $k -> $v" 
}*/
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

retornar fonte
