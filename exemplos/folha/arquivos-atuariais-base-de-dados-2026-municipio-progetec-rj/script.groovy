/* FUNÇÃO TIRAR CARACTERES ESPECIAIS */
def funcaoAlfa(texto){
  alfa = "$texto"
  alfa = alfa.expressao(~/[à|á|ã|â]/).substituirPor("a")
  .expressao(~/[Á|Ã|À|Â]/).substituirPor("A")
  .expressao(~/[é|ê]/).substituirPor("e")
  .expressao(~/[É|Ê]/).substituirPor("E")
  .expressao(~/[í]/).substituirPor("i")  
  .expressao(~/[Í]/).substituirPor("I")  
  .expressao(~/[õ|ó|ô]/).substituirPor("o")  
  .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
  .expressao(~/[ü|ú]/).substituirPor("u")
  .expressao(~/[Ú|Ü]/).substituirPor("U")
  .expressao(~/[ç]/).substituirPor("c")
  .expressao(~/[Ç]/).substituirPor("C")
  .expressao(~/[,|~\|~\/~\|-|_|*|!|@|#|$|%|¨|&|*|^|´|º|ª|~|:|;|)|(|%|~\-|]/).substituirPor(" ")
  retornar alfa
}

/* PARÂMETROS */
competenciaInicial = parametros.competenciaInicial.valor
competenciaFinal = parametros.competenciaFinal.valor
selecaoAvancada = parametros?.selecaoAvancada?.selecionado?.valor?:''
se(selecaoAvancada != ''){
  selecaoAvancada = "id = $selecaoAvancada"
}

arquivosGerados = []
percorrer(parametros.arquivosGerados.selecionados) {
  arquivosGerados << item.valor
}
imprimir "arquivosGerados: $arquivosGerados"

/* VARIÁVEIS */
mapaServidores = [:]
mapaServFalecExon = [:]
mapaCargo = [:]
mapaPessoa = [:]
mapaDependente = [:]
valorBase = 0
valorEvento = 0
diasOutros = 0
diasMun = 0
diasEst = 0
diasFed = 0
dataInicial = Datas.data(Numeros.numero(competenciaInicial.toString().esquerda(4)), Numeros.numero(competenciaInicial.toString().direita(2)),1)
dataFinal = Datas.data(Numeros.numero(competenciaFinal.toString().esquerda(4)), Numeros.numero(competenciaFinal.toString().direita(2))+1,1-1)

imprimir "dataInicial: " + dataInicial
imprimir "dataFinal: " + dataFinal

/* DADOS */
/* Entidade */
fonteEntidade = Dados.pessoal.v2.entidade;
dadosEntidade = fonteEntidade.buscaEntidade(campos: "municipioEfr.codigoIbge, nome, endereco.logradouro.municipio.estado.sigla, cnpj, tipoOrgaoPublico, tipoAdministracao, tetoRemuneratorio", primeiro: true)
CO_IBGE = dadosEntidade.municipioEfr.codigoIbge
NO_ENTE = dadosEntidade.nome
SG_UF = dadosEntidade.endereco.logradouro.municipio.estado.sigla
CO_COMP_MASSA = "1"
CO_TIPO_FUNDO = "1"
NU_CNPJ_ORGAO = dadosEntidade.cnpj
NO_ORGAO = dadosEntidade.nome
CO_PODER = "1"
switch(dadosEntidade.tipoOrgaoPublico){
  case "EXECUTIVO" : CO_PODER =  "1"; break;
  case "LEGISLATIVO" : CO_PODER =  "2"; break;
  case "JUDICIARIO" : CO_PODER =  "3"; break;
  case "MINISTERIO_PUBLICO" : CO_PODER =  "4"; break;
  case "TRIBUNAL_CONTAS" : CO_PODER =  "5"; break;
  case "DEFENSORIA_PUBLICA" : CO_PODER =  "6"; break;
}
CO_TIPO_PODER = "1"
switch(dadosEntidade.tipoAdministracao){
  case "ORGAO_PODER_EXECUTIVO" : CO_TIPO_PODER = "1"; break;
  case "ORGAO_PODER_LEGISTLATIVO" : CO_TIPO_PODER = "1"; break;
  default: CO_TIPO_PODER = "2";
}
CO_TIPO_POPULACAO = "1"
CO_CRITERIO_ELEGIBILIDADE = CO_TIPO_POPULACAO in (["2", "3"]) ? "3" : "1"
VL_TETO_ESPECIFICO = dadosEntidade.tetoRemuneratorio


/* Remunerações */
fonteRemuneracoes = Dados.folha.v2.remuneracoes;
camposRemuneracoes = "id, dataPagamento, competencia, matricula.id, codigoMatricula.numero, matricula.funcionario.cargo.id,  matricula.pessoa.id, matricula.pessoa.nome, matricula.pessoa.cpf, matricula.pessoa.pis, matricula.pessoa.sexo, matricula.pessoa.dataNascimento,  matricula.funcionario.cargo.id, matricula.funcionario.cargo.descricao, matricula.funcionario.cargoComissionado.id, matricula.funcionario.cargoComissionado.descricao, matricula.funcionario.dataBase, matricula.funcionario.dataNomeacao, matricula.dataInicioContrato, totalBruto, matricula.pessoa.quantidadeDependentesIrrf, matricula.pessoa.id, matricula.tipo, matricula.pessoa.nome"
camposRemuneracoes += ", matricula.codigoMatricula.numero, matricula.rescisao.data, matricula.rescisao.motivoRescisao.classificacaoSefip, matricula.funcionario.previdenciaFundoPrevidencia"
criterioRemuneracoes = Criterio.onde('competencia').maiorOuIgualQue(competenciaInicial.toString())
.e('competencia').menorOuIgualQue(competenciaFinal.toString())
.e('tipoProcessamento').igual('MENSAL')
.e('subTipoProcessamento').igual('INTEGRAL')
.e('matricula.tipo').igual('FUNCIONARIO')

dadosRemuneracoes = fonteRemuneracoes.busca(campos: camposRemuneracoes, criterio: criterioRemuneracoes, ordenacao: "competencia, matricula.pessoa.nome", parametros:["selecaoAvancada": selecaoAvancada])

/* Critérios necessários apenas se for filtrar para gerar APENAS quem tem base/desconto de Fundo de Previdência */
criterioBases = "base.classificacao in ('FUNDO_PREVIDENCIA', 'FUNDO_PREVIDENCIA_13_SALARIO', 'FUNDO_PREVIDENCIA_FERIAS')" 
criterioEventos = "classificacaoEvento in ('FUNDPREV', 'FUNDPREV13SAL')"

percorrer (dadosRemuneracoes) { Folha ->
  se(!Folha.matricula.funcionario.previdenciaFundoPrevidencia){
    imprimir "Funcionario $Folha.matricula.codigoMatricula.numero não tem fundo previdencia"
    continuar();
  }
  
  competenciaConvertido = Datas.data(Numeros.numero(Folha.competencia.toString().esquerda(4)), Numeros.numero(Folha.competencia.toString().direita(2)),1)
  chaveFolha = [idFolha: Folha.matricula.id, idCompetencia: Folha.competencia]
  
  dadosBases = fonteRemuneracoes.buscaComposicoesBasesFolha(campos: "id, valor, classificacaoBaseCalculo", parametros:["idFolha":Folha.id], criterio: criterioBases)
  dadosEventos = fonteRemuneracoes.buscaEventosDaFolha(campos: "id, valorCalculado, classificacaoEvento", parametros:["idFolha":Folha.id], criterio: criterioEventos)
  
  /* Busca estado civil da fonte pessoaFisica pois não tem na fonte remuneracoes */
  if(!mapaPessoa[Folha.matricula.pessoa.id]){
    fontePessoaFisica = Dados.pessoal.v2.pessoaFisica; //funcionario
    filtroPessoaFisica = "id = $Folha.matricula.pessoa.id"
    estadoCivil = fontePessoaFisica.busca(criterio: filtroPessoaFisica, campos: "estadoCivil", primeiro: true).estadoCivil
    
    mapaPessoa[Folha.matricula.pessoa.id] = [
      idPessoa: Folha.matricula.pessoa.id,
      CO_EST_CIVIL_SERVIDOR: estadoCivil
    ]
  }else{
    estadoCivil = mapaPessoa[Folha.matricula.pessoa.id].CO_EST_CIVIL_SERVIDOR
  }
  /* Fim busca fonte pessoaFisica */
  
  /* Busca dado adicional cargo */
  if(!mapaCargo[Folha.matricula.funcionario.cargo.id]){ //efetivo
    fonteCargo = Dados.pessoal.v2.cargo;
    filtroCargo = "id = $Folha.matricula.funcionario.cargo.id"
    co_tipo_cargo = fonteCargo.busca(criterio: filtroCargo,campos: "camposAdicionais.padrao.co_tipo_cargo", primeiro:true)?.camposAdicionais?.padrao?.co_tipo_cargo?.valor?:"7"
    mapaCargo[Folha.matricula.funcionario.cargo.id] = [
      CO_TIPO_CARGO: co_tipo_cargo
    ]
  }else{
    co_tipo_cargo = mapaCargo[Folha.matricula.funcionario.cargo.id].CO_TIPO_CARGO
  }
  
  if(!mapaCargo[Folha.matricula.funcionario.cargoComissionado.id]){ //comissionado
    fonteCargo = Dados.pessoal.v2.cargo;
    filtroCargo = "id = $Folha.matricula.funcionario.cargoComissionado.id"
    co_tipo_cargo = fonteCargo.busca(criterio: filtroCargo,campos: "camposAdicionais.padrao.co_tipo_cargo", primeiro:true)?.camposAdicionais?.padrao?.co_tipo_cargo?.valor?:"7"
    mapaCargo[Folha.matricula.funcionario.cargoComissionado.id] = [
      CO_TIPO_CARGO: co_tipo_cargo
    ]
  }else{
    co_tipo_cargo = mapaCargo[Folha.matricula.funcionario.cargoComissionado.id].CO_TIPO_CARGO
  }
  /* Fim busca dado adicional cargo */
  
  dataRescisao = Folha.matricula.rescisao.data
  
  valorEvento = 0
  valorBase = 0
  
  percorrer (dadosBases) { Bases ->
    valorBase += Bases.valor
  }
  percorrer (dadosEventos) { Eventos ->
    valorEvento += Eventos.valorCalculado
  }
  
  /* INICIO EXPERIENCIAS ANTERIORES */
  fonteExperienciaAnterior = Dados.rh.v1.experienciaAnterior;
  filtroExperienciaAnterior = "pessoafisica.id = $Folha.matricula.pessoa.id"
  dadosExperienciaAnterior = fonteExperienciaAnterior.busca(criterio: filtroExperienciaAnterior,campos: "experienciaAnteriorPrevidencia(tipoPrevidencia, inicioPrevidencia, finalPrevidencia)")
  
  percorrer (dadosExperienciaAnterior) { itemExperienciaAnterior ->
    switch(itemExperienciaAnterior.experienciaAnteriorPrevidencia.tipoPrevidencia){
      case "OUTRAS" : diasOutros += Datas.diferencaDias(itemExperienciaAnterior.experienciaAnteriorPrevidencia.inicioPrevidencia, itemExperienciaAnterior.experienciaAnteriorPrevidencia.finalPrevidencia); break;
      case "MUNICIPAL" : diasMun += Datas.diferencaDias(itemExperienciaAnterior.experienciaAnteriorPrevidencia.inicioPrevidencia, itemExperienciaAnterior.experienciaAnteriorPrevidencia.finalPrevidencia); break;
      case "ESTADUAL" : diasEst += Datas.diferencaDias(itemExperienciaAnterior.experienciaAnteriorPrevidencia.inicioPrevidencia, itemExperienciaAnterior.experienciaAnteriorPrevidencia.finalPrevidencia); break;
      case "FEDERAL" : diasFed += Datas.diferencaDias(itemExperienciaAnterior.experienciaAnteriorPrevidencia.inicioPrevidencia, itemExperienciaAnterior.experienciaAnteriorPrevidencia.finalPrevidencia); break;
    }
  }
  /* FIM EXPERIENCIAS ANTERIORES */
  
  /* INICIO SERVIDORES */
  if("1" in (arquivosGerados)){
    mapaServidores[chaveFolha] = [
      NU_ANO: competenciaConvertido.ano,
      NU_MES: competenciaConvertido.mes,
      CO_TIPO_CARGO: co_tipo_cargo,
      ID_SERVIDOR_NOME: Folha.matricula.pessoa.nome,
      ID_SERVIDOR_MATRICULA: Folha.codigoMatricula.numero,
      ID_SERVIDOR_CPF: Folha.matricula.pessoa.cpf,
      ID_SERVIDOR_PIS_PASEP: Folha.matricula.pessoa.pis,
      CO_SEXO_SERVIDOR: Folha.matricula.pessoa.sexo == "FEMININO" ? "1" : "2",
      CO_EST_CIVIL_SERVIDOR: estadoCivil,
      DT_NASC_SERVIDOR: Folha.matricula.pessoa.dataNascimento.formatar("dd/MM/yyyy"),
      CO_SITUACAO_FUNCIONAL: dadosEntidade.tipoAdministracao == "TRABALHANDO" ? "1":
      dadosEntidade.tipoAdministracao == "AFASTADO" ? "2" :
      dadosEntidade.tipoAdministracao == "CEDIDO" ? "4" : "11",
      CO_TIPO_VINCULO: Folha.matricula.funcionario.cargo.descricao != "" && Folha.matricula.funcionario.cargoComissionado.descricao == "" ? "1" : Folha.matricula.funcionario.cargo.descricao != "" && Folha.matricula.funcionario.cargoComissionado.descricao != "" ? "2" : "4",
      DT_ING_SERV_PUB: Folha.matricula.funcionario.dataBase.formatar("dd/MM/yyyy"),
      DT_ING_ENTE: Folha.matricula.dataInicioContrato.formatar("dd/MM/yyyy"),
      DT_ING_CARREIRA: Folha.matricula.funcionario.dataNomeacao.formatar("dd/MM/yyyy"),
      NO_CARREIRA: Folha.matricula.funcionario.cargo.descricao == "" ? Folha.matricula.funcionario.cargoComissionado.descricao : Folha.matricula.funcionario.cargo.descricao,
      DT_ING_CARGO: Folha.matricula.funcionario.dataNomeacao.formatar("dd/MM/yyyy"),
      NO_CARGO: Folha.matricula.funcionario.cargo.descricao == "" ? Folha.matricula.funcionario.cargoComissionado.descricao : Folha.matricula.funcionario.cargo.descricao,
      VL_BASE_CALCULO: valorBase,
      VL_REMUNERACAO: Folha.totalBruto,
      VL_CONTRIBUICAO: valorEvento,
      NU_TEMPO_RGPS: diasOutros,
      NU_TEMPO_RPPS_MUN: diasMun,
      NU_TEMPO_RPPS_EST: diasEst,
      NU_TEMPO_RPPS_FED: diasFed,
      NU_DEPENDENTES: Folha.matricula.pessoa.quantidadeDependentesIrrf,
      IN_ABONO_PERMANENCIA: "", //existe no dados de contrato
      DT_INICIO_ABONO: "", //existe no dados de contrato
      IN_PREV_COMP: "", //nao precisa
      DT_PROV_APOSENT: "", //data de rescisao de aposentadoria
      idPessoa: folha.matricula.pessoa.id
    ]
  }
  /* FIM SERVIDORES */
  
  /* INÍCIO SERV_FALEC_EXON */
  if("2" in (arquivosGerados)){
    matriculaRescisao = Folha.matricula.codigoMatricula.numero
    if(dataRescisao >= dataInicial && dataRescisao <= dataFinal){
      mapaServFalecExon[chaveFolha] = [
        NU_ANO: competenciaConvertido.ano,
        NU_MES: competenciaConvertido.mes,
        CO_TIPO_CARGO: co_tipo_cargo,
        ID_SERVIDOR_MATRICULA: Folha.codigoMatricula.numero,
        ID_SERVIDOR_NOME: Folha.matricula.pessoa.nome,
        ID_SERVIDOR_CPF: Folha.matricula.pessoa.cpf,
        ID_SERVIDOR_PIS_PASEP: Folha.matricula.pessoa.pis,
        CO_SEXO_SERVIDOR: Folha.matricula.pessoa.sexo == "FEMININO" ? "1" : "2",
        CO_EST_CIVIL_SERVIDOR: estadoCivil,
        DT_NASC_SERVIDOR: Folha.matricula.pessoa.dataNascimento.formatar("dd/MM/yyyy"),
        CO_SITUACAO: Folha.matricula.rescisao.motivoRescisao.classificacaoSefip in (['FALECIMENTO', 'FALECIMENTO_ACIDENTE_TRABALHO']) ? "13" : "12", //campo diferente
        DT_SITUACAO: Folha.matricula.rescisao.data, //campo diferente
        CO_TIPO_VINCULO: Folha.matricula.funcionario.cargo.descricao != "" && Folha.matricula.funcionario.cargoComissionado.descricao == "" ? "1" : Folha.matricula.funcionario.cargo.descricao != "" && Folha.matricula.funcionario.cargoComissionado.descricao != "" ? "2" : "4",
        DT_ING_SERV_PUB: Folha.matricula.funcionario.dataBase.formatar("dd/MM/yyyy"),
        DT_ING_ENTE: Folha.matricula.dataInicioContrato.formatar("dd/MM/yyyy"),
        DT_ING_CARREIRA: Folha.matricula.funcionario.dataNomeacao.formatar("dd/MM/yyyy"),
        NO_CARREIRA: Folha.matricula.funcionario.cargo.descricao == "" ? Folha.matricula.funcionario.cargoComissionado.descricao : Folha.matricula.funcionario.cargo.descricao,
        DT_ING_CARGO: Folha.matricula.funcionario.dataNomeacao.formatar("dd/MM/yyyy"),
        NO_CARGO: Folha.matricula.funcionario.cargo.descricao == "" ? Folha.matricula.funcionario.cargoComissionado.descricao : Folha.matricula.funcionario.cargo.descricao,
        VL_BASE_CALCULO: valorBase,
        VL_REMUNERACAO: Folha.totalBruto,
        VL_CONTRIBUICAO: valorEvento,
        NU_TEMPO_RGPS: diasOutros,
        NU_TEMPO_RPPS_MUN: diasMun,
        NU_TEMPO_RPPS_EST: diasEst,
        NU_TEMPO_RPPS_FED: diasFed,
        NU_DEPENDENTES: Folha.matricula.pessoa.quantidadeDependentesIrrf,
        IN_ABONO_PERMANENCIA: "", //pensar em como retornar... talvez dado adicional no cadastro de funcionário
        DT_INICIO_ABONO: "", //pensar em como retornar... talvez dado adicional no cadastro de funcionário também
        IN_PREV_COMP: "" //verificar se tem em algum cadastro, se não te que criar dado adicional também
      ]
    }
  }
  /* FIM SERV_FALEC_EXON */
  
  /* INÍCIO DEPENDENTES */
  if("3" in (arquivosGerados)){
    fontePessoaFisicaDependente = Dados.pessoal.v2.pessoaFisica;
    dadosPessoaFisicaDependente = fontePessoaFisicaDependente.buscaDependente(campos: "id, grau, pessoaDependente.nome, pessoaDependente.id",parametros:["pessoaFisicaId":Folha.matricula.pessoa.id])
    
    percorrer (dadosPessoaFisicaDependente) { itemPessoaFisicaDependente ->
      
      /* Dados do dependente */
      fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
      filtroPessoaFisica = "id = $itemPessoaFisicaDependente.pessoaDependente.id"
      dadosPessoaFisica = fontePessoaFisicaDependente.busca(criterio: filtroPessoaFisica,campos: "id, cpf, dataNascimento, sexo")
      
      /* Dados do cadastro de pessoa dependente */
      percorrer (dadosPessoaFisica) { itemPessoaFisica ->
        if(!mapaDependente[itemPessoaFisicaDependente.pessoaDependente.id]){
          mapaDependente[itemPessoaFisicaDependente.pessoaDependente.id] = [
            NU_ANO: competenciaConvertido.ano,
            NU_MES: competenciaConvertido.mes,
            ID_SEGURADO_MATRICULA: Folha.codigoMatricula.numero,
            ID_SEGURADO_NOME: Folha.matricula.pessoa.nome,
            ID_SEGURADO_CPF: Folha.matricula.pessoa.cpf,
            ID_SEGURADO_PIS_PASEP: Folha.matricula.pessoa.pis,
            CO_SEXO_SEGURADO: Folha.matricula.pessoa.sexo == "FEMININO" ? "1" : "2",
            ID_DEPENDENTE: itemPessoaFisicaDependente.pessoaDependente.id,
            ID_DEPENDENTE_CPF: itemPessoaFisica?.cpf?:"",
            DT_NASC_DEPENDENTE: itemPessoaFisica?.dataNascimento.formatar("dd/MM/yyyy")?:"",
            CO_SEXO_DEPENDENTE: itemPessoaFisica.sexo == "FEMININO" ? "1" : "2",
            CO_CONDICAO_DEPENDENTE: "1",
            CO_TIPO_DEPENDECIA: itemPessoaFisicaDependente.grau == "FILHO" ? "3" :
            itemPessoaFisicaDependente.grau == "CONJUGE" ? "1" :
            itemPessoaFisicaDependente.grau == "PAI_MAE" ? "5" :
            itemPessoaFisicaDependente.grau == "IRMAO" ? "8" :
            itemPessoaFisicaDependente.grau == "NETO" ? "11" :
            itemPessoaFisicaDependente.grau == "ENTEADO" ? "6" :
            itemPessoaFisicaDependente.grau == "COMPANHEIRO" ? "2" : "99"
          ]
        }
      }
    }
  }
  /* FIM DEPENDENTES */
}



if("1" in (arquivosGerados)){
  arquivo = Arquivo.novo("SERVIDORES" + ".csv", "csv", [delimitador:';'])
  mapaServidores.each{ k, v ->
    arquivo.escrever(v.NU_ANO)
    arquivo.escrever(v.NU_MES)
    arquivo.escrever(CO_IBGE)
    arquivo.escrever(funcaoAlfa(NO_ENTE))
    arquivo.escrever(SG_UF)
    arquivo.escrever(CO_COMP_MASSA)
    arquivo.escrever(CO_TIPO_FUNDO)
    arquivo.escrever(NU_CNPJ_ORGAO)
    arquivo.escrever(funcaoAlfa(NO_ORGAO))
    arquivo.escrever(CO_PODER)
    arquivo.escrever(CO_TIPO_PODER)
    arquivo.escrever(CO_TIPO_POPULACAO)
    arquivo.escrever(v.CO_TIPO_CARGO)
    arquivo.escrever(CO_CRITERIO_ELEGIBILIDADE)   
    arquivo.escrever(v.ID_SERVIDOR_MATRICULA)
    arquivo.escrever(v.ID_SERVIDOR_CPF)
    arquivo.escrever(v.ID_SERVIDOR_NOME)
    arquivo.escrever(v.ID_SERVIDOR_PIS_PASEP)
    arquivo.escrever(v.CO_SEXO_SERVIDOR)
    arquivo.escrever(v.CO_EST_CIVIL_SERVIDOR)
    arquivo.escrever(v.DT_NASC_SERVIDOR)
    arquivo.escrever(v.CO_SITUACAO_FUNCIONAL)
    arquivo.escrever(v.CO_TIPO_VINCULO)
    arquivo.escrever(v.DT_ING_SERV_PUB)
    arquivo.escrever(v.DT_ING_ENTE)
    arquivo.escrever(v.DT_ING_CARREIRA)
    arquivo.escrever(funcaoAlfa(v.NO_CARREIRA))
    arquivo.escrever(v.DT_ING_CARGO)
    arquivo.escrever(funcaoAlfa(v.NO_CARGO))
    arquivo.escrever(v.VL_BASE_CALCULO)
    arquivo.escrever(v.VL_REMUNERACAO)
    arquivo.escrever(v.VL_CONTRIBUICAO)
    arquivo.escrever(v.IN_ABONO_PERMANENCIA)
    arquivo.escrever(v.DT_INICIO_ABONO)
    arquivo.escrever(v.IN_PREV_COMP)
    arquivo.escrever(VL_TETO_ESPECIFICO)
    arquivo.escrever(v.NU_TEMPO_RGPS)
    arquivo.escrever(v.NU_TEMPO_RPPS_MUN)
    arquivo.escrever(v.NU_TEMPO_RPPS_EST)
    arquivo.escrever(v.NU_TEMPO_RPPS_FED)
    arquivo.escrever(v.NU_DEPENDENTES)
    arquivo.escrever(v.DT_PROV_APOSENT)
    arquivo.novaLinha()
  }
  Resultado.arquivo(arquivo)
}

if("2" in (arquivosGerados)){
  arquivo = Arquivo.novo("SERV_FALEC_EXON" + ".csv", "csv", [delimitador:';'])
  mapaServFalecExon.each{ k, v ->
    arquivo.escrever(v.NU_ANO)
    arquivo.escrever(v.NU_MES)
    arquivo.escrever(CO_IBGE)
    arquivo.escrever(funcaoAlfa(NO_ENTE))
    arquivo.escrever(SG_UF)
    arquivo.escrever(CO_COMP_MASSA)
    arquivo.escrever(CO_TIPO_FUNDO)
    arquivo.escrever(NU_CNPJ_ORGAO)
    arquivo.escrever(funcaoAlfa(NO_ORGAO))
    arquivo.escrever(CO_PODER)
    arquivo.escrever(CO_TIPO_PODER)
    
    arquivo.escrever(CO_TIPO_POPULACAO)
    arquivo.escrever(v.CO_TIPO_CARGO)
    arquivo.escrever(CO_CRITERIO_ELEGIBILIDADE)
    
    //arquivo.escrever(v.ID_SERVIDOR_NOME)
    arquivo.escrever(v.ID_SERVIDOR_MATRICULA)
    arquivo.escrever(v.ID_SERVIDOR_CPF)
    arquivo.escrever(v.ID_SERVIDOR_PIS_PASEP)
    arquivo.escrever(v.CO_SEXO_SERVIDOR)
    arquivo.escrever(v.CO_EST_CIVIL_SERVIDOR)
    arquivo.escrever(v.DT_NASC_SERVIDOR)
    arquivo.escrever(v.CO_SITUACAO)
    arquivo.escrever(v.DT_SITUACAO)
    
    arquivo.escrever(v.CO_TIPO_VINCULO)
    arquivo.escrever(v.DT_ING_SERV_PUB)
    arquivo.escrever(v.DT_ING_ENTE)
    arquivo.escrever(v.DT_ING_CARREIRA)
    arquivo.escrever(funcaoAlfa(v.NO_CARREIRA))
    arquivo.escrever(v.DT_ING_CARGO)
    arquivo.escrever(funcaoAlfa(v.NO_CARGO))
    
    arquivo.escrever(v.VL_BASE_CALCULO)
    arquivo.escrever(v.VL_REMUNERACAO)
    arquivo.escrever(v.VL_CONTRIBUICAO)
    
    arquivo.escrever(v.NU_TEMPO_RGPS)
    arquivo.escrever(v.NU_TEMPO_RPPS_MUN)
    arquivo.escrever(v.NU_TEMPO_RPPS_EST)
    arquivo.escrever(v.NU_TEMPO_RPPS_FED)
    arquivo.escrever(v.IN_ABONO_PERMANENCIA)
    arquivo.escrever(v.DT_INICIO_ABONO)
    arquivo.escrever(v.IN_PREV_COMP)
    arquivo.escrever(VL_TETO_ESPECIFICO)
    
    /*
percorrer a fonte de dados de dependente dessa pessoa e cada dependnete adiciona os 3 campos.
*/
    fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
    dadosPessoaFisica = fontePessoaFisica.buscaDependente(campos: "pessoaDependente(dataNascimento, id, nome, cpf),duracao, grau, id, dataInicio, dataTermino, grauDescricao",parametros:["pessoaFisicaId":v.idPessoa])
    percorrer (dadosPessoaFisica) { pfDep ->
      
      dataNascimentoDependente = pfDep.pessoaDependente.dataNascimento.formatar("dd/mm/yyyy")
      condicaoDependente = fontePessoaFisica.buscaDeficiencia(campos: "grau, tipo, id, grauDeficiencia",parametros:["pessoaFisicaId":pfDep.id]).any{ s - s. grau in ["TOTAL", "PARCIAL"]  } ? 1 : 2 // 1 valido, 2 invalido
      tipoDependencia = 6
      switch(pfDep.grau){
        case "CONJUGE" : tipoDependencia = 1; break;
        case "FILHO" : tipoDependencia = condicaoDependente == 1 ? 2 : 3 ; break;
        case "IRMAO" : tipoDependencia = 5; break;
        case "PAI_MAE" : tipoDependencia = 4; break;
      }
     arquivo.escrever(dataNascimentoDependente)
    arquivo.escrever(condicaoDependente)
    arquivo.escrever(tipoDependencia)
      
    }
    
    
    arquivo.novaLinha()
  }
  Resultado.arquivo(arquivo)
}

if("3" in (arquivosGerados)){
  arquivo = Arquivo.novo("DEPENDENTES" + ".csv", "csv", [delimitador:';'])
  mapaDependente.each{ k, v ->
   // arquivo.escrever("Ativo")
    //arquivo.escrever(v.ID_SEGURADO_NOME)
    arquivo.escrever(v.NU_ANO)
    arquivo.escrever(v.NU_MES)
    arquivo.escrever(CO_IBGE)
    arquivo.escrever(funcaoAlfa(NO_ENTE))
    arquivo.escrever(SG_UF)
    arquivo.escrever(CO_COMP_MASSA)
    arquivo.escrever(CO_TIPO_FUNDO)
    arquivo.escrever(NU_CNPJ_ORGAO)
    arquivo.escrever(funcaoAlfa(NO_ORGAO))
    arquivo.escrever(CO_PODER)
    arquivo.escrever(CO_TIPO_PODER)
    arquivo.escrever(v.ID_SEGURADO_MATRICULA)
    arquivo.escrever(v.ID_SEGURADO_CPF)
    arquivo.escrever(v.ID_SEGURADO_PIS_PASEP)
    arquivo.escrever(v.CO_SEXO_SEGURADO)
    arquivo.escrever(v.ID_DEPENDENTE)
    arquivo.escrever(v.ID_DEPENDENTE_CPF)
    arquivo.escrever(v.DT_NASC_DEPENDENTE)
    arquivo.escrever(v.CO_SEXO_DEPENDENTE)
    arquivo.escrever(v.CO_CONDICAO_DEPENDENTE)
    arquivo.escrever(v.CO_TIPO_DEPENDECIA)
    arquivo.novaLinha()
  }
  Resultado.arquivo(arquivo)
}

if("1" in (arquivosGerados)){
  mapaServidores.each{ k, v ->
    imprimir "$k - $v"
  }
}

if("2" in (arquivosGerados)){
  mapaServFalecExon.each{ k, v ->
    imprimir "$k - $v"
  }
}

if("3" in (arquivosGerados)){
  mapaDependente.each{ k, v ->
    imprimir "$k - $v"
  }
}