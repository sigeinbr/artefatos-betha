esquema = [
  matricula: Esquema.numero,
  nome_serv: Esquema.caracter,
  cargo_sev: Esquema.caracter,
  dt_admissao_sev: Esquema.caracter,
  ctps_numero_sev: Esquema.caracter,
  ctps_serie_sev: Esquema.caracter,
  cargaHora_serv: Esquema.caracter,
  centro_custo: Esquema.caracter,
  unidade: Esquema.caracter,
  regime: Esquema.caracter,
  situacao: Esquema.caracter,
  local: Esquema.caracter,
  competencia: Esquema.caracter, 
  ponto_lista: Esquema.lista(Esquema.objeto([
    data_ponto: Esquema.caracter,
    dia_semana: Esquema.caracter,
    situacao: Esquema.caracter
  ])),
]

matriculaParam = parametros.matricula?.selecionados?.valor?:nulo
organogramaParam = parametros.organograma?.selecionados?.valor?:nulo
grupoParam = parametros.grupo_funcional?.selecionados?.valor?:nulo
mesParam = parametros.competencia.valor
//mesParam = mesParam.toString()

ano = Numeros.numero(mesParam.esquerda(4))
mes = Numeros.numero(mesParam.direita(2))
dataInicial = Datas.data(ano, mes, 1)
dataFinal = dataInicial + 1.mes - 1.dia
imprimir "Datas: $dataInicial - $dataFinal"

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

//FONTE DE AFASTAMENTOS

mapaAfastamento = [:]
fonteAfastamentos = Dados.pessoal.v2.afastamentos;
criterioAfastamento = Criterio.onde('matricula.id').contidoEm(matriculaParam, [delimitador:''])
					.e("inicioAfastamento").menorOuIgualQue(dataFinal.formatar("yyyy-MM-dd"),[delimitador:"'"])
					.e("fimAfastamento").maiorOuIgualQue(dataInicial.formatar("yyyy-MM-dd"),[delimitador:"'"]) 

//inicioAfastamento <= dataFinal and fimAfastamento >= dataInicial

dadosAfastamentos = fonteAfastamentos.busca(criterio: criterioAfastamento, campos: "matricula(id), inicioAfastamento, fimAfastamento, tipoAfastamento.classificacao")

//16/02/2022-18/02/2022///01/03/2022-03/03/2022
percorrer (dadosAfastamentos) { ia ->
  se(mapaAfastamento[ia.matricula.id]){
  	mapaAfastamento[ia.matricula.id] << [inicio: ia.inicioAfastamento, fim: ia.fimAfastamento, motivo: ia.tipoAfastamento.classificacao]
  }senao{
  	mapaAfastamento[ia.matricula.id] = [[inicio: ia.inicioAfastamento, fim: ia.fimAfastamento, motivo: ia.tipoAfastamento.classificacao]]
  }
}

//FONTE DE MATRÍCULAS
fonteMatriculas = Dados.pessoal.v2.matriculas;

criterioMatricula = Criterio.onde('id').contidoEm(matriculaParam, [delimitador:''])
.e('organograma.id').contidoEm(organogramaParam, [delimitador:''])
.e('grupoFuncional.id').contidoEm(grupoParam, [delimitador:''])
.e('situacao').naoContidoEm(['DEMITIDO','CESSADO'])

dadosMatriculas = fonteMatriculas.busca(campos: "id, codigoMatricula(numero), pessoa(id, nome), funcionario(cargo(descricao),quantidadeHorasSemana,vinculoEmpregaticio(descricao)), situacao, dataInicioContrato, organograma(numero, descricao)", criterio: criterioMatricula)
imprimir "Quantidade registro matricula: " + dadosMatriculas.size()
percorrer (dadosMatriculas) { i ->
  imprimir "VINCULO " + i.funcionario.vinculoEmpregaticio.descricao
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
          imprimir "nivel 1 -> $n"
          orgaDigitosNivel1 = n.quantidadeDigitos
        }
        se(n.nivel == 2){  
          imprimir "nivel 2 -> $n"
          orgaDigitosNivel2 = n.quantidadeDigitos
        }
      }
      imprimir "orgaDigitos Nivel 1 $orgaDigitosNivel1"
      imprimir "orgaDigitos Nivel 2 $orgaDigitosNivel2"
      
    }
    
  }
  organogramaPrincipal = i.organograma.numero.esquerda(orgaDigitosNivel1);
  organogramaPrincipal = organogramaPrincipal+''+'0'.repetir(orgaDigitosNivel2);
  imprimir "organogramaPrincipal -> $organogramaPrincipal"
  
  fonteOrganogramas = Dados.pessoal.v2.organogramas;
  filtroOrganogramas = "numero = '" + organogramaPrincipal + "'"
  imprimir "filtro -> $filtroOrganogramas"
  dadosOrganogramas = fonteOrganogramas.busca(criterio: filtroOrganogramas,campos: "descricao")

  percorrer (dadosOrganogramas) { itemOrganogramas ->
    imprimir "unidade/organograma principal -> $itemOrganogramas"
    unidade_orga = itemOrganogramas.descricao
    imprimir unidade_orga
  }
  

  
  /*Responsavel do organograma*/
  
  
  ctps_numero = ""
  ctps_serie = ""
  fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
  dadosPessoaFisica = fontePessoaFisica.busca(criterio: "id = " + i.pessoa.id,campos: "dataEmissaoRg,grauEscolaridade,situacaoGrauEscolaridade,estadoCivil,naturalidade,ufNaturalidade,dataNascimento,numeroRgIdentidade, orgaoEmissorRg, ufRg, numeroCarteiraTrabalho, serieCarteiraTrabalho, ufCarteiraTrabalho, dataEmissaoCarteiraTrabalho, numeroPisPasep, cpf, numeroTituloEleitor, zonaTituloEleitor, secaoTituloEleitor, numeroCertificadoReservista")
  percorrer (dadosPessoaFisica) { p ->
    ctps_numero = p.numeroCarteiraTrabalho
    ctps_serie = p.serieCarteiraTrabalho
      
  }
  imprimir "Matricula: $i"
  matricula = i.codigoMatricula.numero
  servNome = i.pessoa.nome
  servCargo = i.funcionario.cargo.descricao
  ponto_lista = []
  
  percorrer(dataInicial..dataFinal){ dt ->
    situacao = ''
    
    se(mapaAfastamento[i.id]){
      percorrer(mapaAfastamento[i.id]){ afast ->
        imprimir "Matricula: $i.id; afast: $afast"
        /*se(afast.inicio <= dataFinal && afast.fim.formatar("yyyy-MM-dd") == '1800-01-01'){
        	continuar 'percMatricula'
        }*/
        
        se(afast.fim.formatar("yyyy-MM-dd") == "1800-01-01" && dt >= afast.inicio){
          situacao = afast.motivo
        }
        se(dt >= afast.inicio && dt <= afast.fim){
          situacao = afast.motivo
        }
      };
    }
    
    //imprimir "situacao: $situacao // data: $dt"
    
    ponto_lista << [
      //data_ponto: dt.formatar('dd/MM/yyyy'),
      data_ponto: dt.formatar('dd'),
      //dia_semana: dt.nomeDiaSemana,
      dia_semana: dt.nomeDiaSemana.dividir('-')[0],
      situacao: situacao
    ]
  }
  
  compet = "$dataInicial.nomeMes/$ano"
  situacaoTratada = situacaoMap[i.situacao]?.descricao?:""
  imprimir "Situacao -> $situacaoTratada"
  imprimir "compet -> $compet"
  imprimir mesParam
  lotacaoFisica = (fonteMatriculas.buscaMatriculaLotacaoFisica(criterio: "principal = true", campos: "lotacaoFisica(descricao), principal", parametros:["matriculaId":i.id]).collect {it.lotacaoFisica.descricao}[0]) ?: 'Sem lotação principal'
  imprimir "lotacaoFisica -> $lotacaoFisica"
  fonte.inserirLinha(
    matricula: matricula,
    nome_serv: servNome,
    cargo_sev: servCargo,
    ctps_numero_sev: ctps_numero,
    ctps_serie_sev: ctps_serie,
    cargaHora_serv: i.funcionario?.quantidadeHorasSemana?:"",
    centro_custo: i.organograma?.descricao?:"",
    unidade: unidade_orga,
    regime: i.funcionario?.vinculoEmpregaticio?.descricao?:"",
    situacao: situacaoTratada, 
    local: lotacaoFisica,
    competencia: compet,
    dt_admissao_sev: i.dataInicioContrato.format("dd/MM/yyyy"),
    ponto_lista: ponto_lista
  )
}

retornar fonte