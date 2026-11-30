esquema = [
  nomeMatricula                      : Esquema.caracter,
  dataNascimentoMatricula            : Esquema.caracter,
  nacionalidadeMatricula             : Esquema.caracter,
  ruaAvenidaMatricula                : Esquema.caracter,
  numeroMatricula                    : Esquema.caracter,
  complementoMatricula               : Esquema.caracter,
  bairroMatricula                    : Esquema.caracter,
  cidadeMatricula                    : Esquema.caracter,
  estadoMatricula                    : Esquema.caracter,
  cepMatricula                       : Esquema.caracter,
  sexoMatricula                      : Esquema.caracter,
  docInscricaoMatricula              : Esquema.caracter,
  estadoCivilMatricula               : Esquema.caracter,
  outraVinculacaoPrevidenciaMatricula: Esquema.caracter,
  nomeProcurador                     : Esquema.caracter,
  enderecoProcurador                 : Esquema.caracter,
  ultimoDiaTrabalhoSegurado          : Esquema.caracter,
  cidSegurado                        : Esquema.caracter,
  afastadoSegurado                   : Esquema.caracter,
  dataEmissaoRelatorio               : Esquema.caracter,
  empresa                            : Esquema.caracter,
  cnpjEmpresa                        : Esquema.caracter,
  ruaAvenidaEmpresa                  : Esquema.caracter,
  numeroEmpresa                      : Esquema.caracter,
  complementoEmpresa                 : Esquema.caracter,
  bairroEmpresa                      : Esquema.caracter,
  cidadeEmpresa                      : Esquema.caracter,
  estadoEmpresa                      : Esquema.caracter,
  localidadeEntidade                 : Esquema.caracter,
  cepEmpresa                         : Esquema.caracter,
  selecaoRelatorio                   : Esquema.caracter,
  listaFilhoDependente               : Esquema.lista(Esquema.objeto([
    nomeFilho          : Esquema.caracter,
    dataNascimentoFilho: Esquema.caracter
  ])),
]

/* Fonte de dados */
fonte = Dados.dinamico.v2.novo(esquema)
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
fonteMatriculas = Dados.pessoal.v2.matriculas;
fonteEntidade = Dados.pessoal.v2.entidade;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;

/* Parâmetros Gerais */
competencia = parametros.competencia.valor
matriculaID = Numeros.numero(parametros.matricula.selecionado.valor)
outraVinculacaoPrevidenciaMatricula = parametros.outraVinculacaoPrevidenciaMatricula.selecionado ? parametros.outraVinculacaoPrevidenciaMatricula.selecionado.toString() : ''
nomeProcurador = parametros.nomeProcurador.valor != null ? parametros.nomeProcurador.valor.toString() : ''
enderecoProcurador = parametros.enderecoProcurador.valor != null ? parametros.enderecoProcurador.valor.toString() : ''
ultimoDiaTrabalhoSegurado = parametros.ultimoDiaTrabalhado.valor != null ? parametros.ultimoDiaTrabalhado.valor.formatar('dd/MM/yyyy') : Datas.hoje().formatar('dd/MM/yyyy')
cidSegurado = parametros.cidSegurado.valor != null ? parametros.cidSegurado.valor.toString() : ''
afastadoSegurado = parametros.afastadoSegurado.selecionado ? parametros.afastadoSegurado.selecionado.toString() : ''
dataEmissaoRelatorio = Datas.hoje().formatar('dd/MM/yyyy')
selecaoRelatorio = '*Competência = 1/' + competencia.formatar('MM/yyyy') + ';'

/*  Variáveis Globais */
mapRelatorio = []
mapDependente = []

/* Início */
initMapRelatorio()
dadosMatriculaPessoa()
dadosEntidades()
preenchimentoManualOuAutomatico()
escreveLinha()
debugVariaveis()

def dadosMatriculaPessoa() {
  criterioMatricula = Criterio.onde('id').igual(matriculaID)
  fonteMatriculas.busca(criterio: criterioMatricula, campos: "codigoMatricula(numero, contrato), pessoa(id, endereco(cep, numero, complemento, bairro(nome, municipio(nome, uf)), logradouro(descricao, tipoLogradouro(descricao))))").each { matricula ->
    selecaoRelatorio += " *Funcinário = " + matricula.codigoMatricula.numero
    mapRelatorio.ruaAvenidaMatricula = matricula.pessoa.endereco.logradouro.descricao
    mapRelatorio.numeroMatricula = matricula.pessoa.endereco.numero
    mapRelatorio.complementoMatricula = matricula.pessoa.endereco.numero
    mapRelatorio.bairroMatricula = matricula.pessoa.endereco.bairro.nome
    mapRelatorio.cidadeMatricula = matricula.pessoa.endereco.bairro.municipio.nome
    mapRelatorio.estadoMatricula = matricula.pessoa.endereco.bairro.municipio.uf
    mapRelatorio.cepMatricula = formatarCep(matricula.pessoa.endereco.cep)
    mapRelatorio.selecaoRelatorio = selecaoRelatorio
    
    //Funções dependente de matrícula
    dadosPessoaFisica(matricula)
    buscaDependentePessoaFisica(matricula)
  }
}

def dadosPessoaFisica(matricula) {
  filtroPessoaFisica = Criterio.onde('id').igual(matricula.pessoa.id)
  fontePessoaFisica.busca(criterio: filtroPessoaFisica, campos: "estadoCivil, nome, dataNascimento, nacionalidade, paisNascimento, naturalizado, numeroCarteiraTrabalho, serieCarteiraTrabalho, ufCarteiraTrabalho, dataEmissaoCarteiraTrabalho, sexo").each { itemPessoaFisica ->
    carteiraTrabalhoFormatado = itemPessoaFisica.numeroCarteiraTrabalho +
      (itemPessoaFisica.numeroCarteiraTrabalho != '' ? " / " : "") +
      itemPessoaFisica.serieCarteiraTrabalho
    mapRelatorio.nomeMatricula = itemPessoaFisica.nome
    mapRelatorio.dataNascimentoMatricula = itemPessoaFisica.dataNascimento.formatar('dd/MM/yyyy')
    mapRelatorio.nacionalidadeMatricula = itemPessoaFisica.nacionalidade
    mapRelatorio.sexoMatricula = itemPessoaFisica.sexo
    mapRelatorio.docInscricaoMatricula = carteiraTrabalhoFormatado
    mapRelatorio.estadoCivilMatricula = itemPessoaFisica.estadoCivil
  }
}

def buscaDependentePessoaFisica(matricula) {
  filtroPessoaFisica = Criterio.onde('grau').igual('FILHO')
  mapDependente = []
  fontePessoaFisica.buscaDependente(criterio: filtroPessoaFisica, campos: "pessoaDependente(nome, dataNascimento)", parametros: ["pessoaFisicaId": matricula.pessoa.id]).each { itemPessoaFisica ->
    mapDependente << [
      nomeFilho          : itemPessoaFisica.pessoaDependente.nome,
      dataNascimentoFilho: itemPessoaFisica.pessoaDependente.dataNascimento.formatar('dd/MM/yyyy')
    ]
  }
  mapRelatorio.listaFilhoDependente = mapDependente
}


def dadosEntidades() {
  fonteEntidade.buscaEntidade(campos: "nome, cnpj, endereco(cep,logradouro(tipoLogradouro(descricao), descricao), numero, complemento, bairro(nome, municipio(nome, estado(sigla), cep)))").each { itemEntidade ->
    ruaFormatada = itemEntidade.endereco.logradouro.tipoLogradouro.descricao + " " + itemEntidade.endereco.logradouro.descricao
    mapRelatorio.empresa = itemEntidade.nome
    mapRelatorio.cnpjEmpresa = formatarCnpj(itemEntidade.cnpj)
    mapRelatorio.ruaAvenidaEmpresa = ruaFormatada
    mapRelatorio.numeroEmpresa = itemEntidade.endereco.numero
    mapRelatorio.complementoEmpresa = itemEntidade.endereco.complemento
    mapRelatorio.bairroEmpresa = itemEntidade.endereco.bairro.nome
    mapRelatorio.cidadeEmpresa = itemEntidade.endereco.bairro.municipio.nome
    mapRelatorio.estadoEmpresa = itemEntidade.endereco.bairro.municipio.estado.sigla
    mapRelatorio.localidadeEntidade = itemEntidade.endereco.bairro.municipio.nome
    mapRelatorio.cepEmpresa = formatarCep(itemEntidade.endereco.cep)
  }
}

def preenchimentoManualOuAutomatico() {
  mapRelatorio.nomeProcurador = nomeProcurador
  mapRelatorio.enderecoProcurador = enderecoProcurador
  mapRelatorio.ultimoDiaTrabalhoSegurado = ultimoDiaTrabalhoSegurado
  mapRelatorio.cidSegurado = cidSegurado
  mapRelatorio.afastadoSegurado = afastadoSegurado
  mapRelatorio.dataEmissaoRelatorio = dataEmissaoRelatorio
  mapRelatorio.outraVinculacaoPrevidenciaMatricula = outraVinculacaoPrevidenciaMatricula
}

def escreveLinha() {
  fonte.inserirLinha(
    nomeMatricula: mapRelatorio.nomeMatricula,
    dataNascimentoMatricula: mapRelatorio.dataNascimentoMatricula,
    nacionalidadeMatricula: mapRelatorio.nacionalidadeMatricula,
    ruaAvenidaMatricula: mapRelatorio.ruaAvenidaMatricula,
    numeroMatricula: mapRelatorio.numeroMatricula,
    complementoMatricula: mapRelatorio.complementoMatricula,
    bairroMatricula: mapRelatorio.bairroMatricula,
    cidadeMatricula: mapRelatorio.cidadeMatricula,
    estadoMatricula: mapRelatorio.estadoMatricula,
    cepMatricula: mapRelatorio.cepMatricula,
    sexoMatricula: mapRelatorio.sexoMatricula,
    docInscricaoMatricula: mapRelatorio.docInscricaoMatricula,
    estadoCivilMatricula: mapRelatorio.estadoCivilMatricula,
    outraVinculacaoPrevidenciaMatricula: mapRelatorio.outraVinculacaoPrevidenciaMatricula,
    nomeProcurador: mapRelatorio.nomeProcurador,
    enderecoProcurador: mapRelatorio.enderecoProcurador,
    empresa: mapRelatorio.empresa,
    cnpjEmpresa: mapRelatorio.cnpjEmpresa,
    ruaAvenidaEmpresa: mapRelatorio.ruaAvenidaEmpresa,
    numeroEmpresa: mapRelatorio.numeroEmpresa,
    complementoEmpresa: mapRelatorio.complementoEmpresa,
    bairroEmpresa: mapRelatorio.bairroEmpresa,
    cidadeEmpresa: mapRelatorio.cidadeEmpresa,
    estadoEmpresa: mapRelatorio.estadoEmpresa,
    cepEmpresa: mapRelatorio.cepEmpresa,
    ultimoDiaTrabalhoSegurado: mapRelatorio.ultimoDiaTrabalhoSegurado,
    cidSegurado: mapRelatorio.cidSegurado,
    afastadoSegurado: mapRelatorio.afastadoSegurado,
    localidadeEntidade: mapRelatorio.localidadeEntidade,
    dataEmissaoRelatorio: mapRelatorio.dataEmissaoRelatorio,
    selecaoRelatorio: mapRelatorio.selecaoRelatorio,
    listaFilhoDependente: mapRelatorio.listaFilhoDependente,
  )
}

def initMapRelatorio() {
  mapRelatorio = [
    nomeMatricula                      : '',
    dataNascimentoMatricula            : '',
    nacionalidadeMatricula             : '',
    ruaAvenidaMatricula                : '',
    numeroMatricula                    : '',
    complementoMatricula               : '',
    bairroMatricula                    : '',
    cidadeMatricula                    : '',
    estadoMatricula                    : '',
    cepMatricula                       : '',
    sexoMatricula                      : '',
    docInscricaoMatricula              : '',
    estadoCivilMatricula               : '',
    outraVinculacaoPrevidenciaMatricula: '',
    nomeProcurador                     : '',
    enderecoProcurador                 : '',
    empresa                            : '',
    cnpjEmpresa                        : '',
    ruaAvenidaEmpresa                  : '',
    numeroEmpresa                      : '',
    complementoEmpresa                 : '',
    bairroEmpresa                      : '',
    cidadeEmpresa                      : '',
    estadoEmpresa                      : '',
    cepEmpresa                         : '',
    ultimoDiaTrabalhoSegurado          : '',
    cidSegurado                        : '',
    afastadoSegurado                   : '',
    localidadeEntidade                 : '',
    dataEmissaoRelatorio               : '',
    selecaoRelatorio                   : '',
    listaFilhoDependente               : []
  ]
}

def debugVariaveis() {
  /* DEBUG parâmetros */
  imprimir "********** INÍCIO DEBUG PARÂMETROS **********"
  imprimir "competencia..........................: " + competencia
  imprimir "matriculaID..........................: " + matriculaID
  imprimir "outraVinculacaoPrevidenciaMatricula..: " + outraVinculacaoPrevidenciaMatricula
  imprimir "nomeProcurador.......................: " + nomeProcurador
  imprimir "enderecoProcurador...................: " + enderecoProcurador
  imprimir "ultimoDiaTrabalhoSegurado............: " + ultimoDiaTrabalhoSegurado
  imprimir "cidSegurado..........................: " + cidSegurado
  imprimir "afastadoSegurado.....................: " + afastadoSegurado
  imprimir "dataEmissaoRelatorio.................: " + dataEmissaoRelatorio
  imprimir "selecaoRelatorio.....................: " + selecaoRelatorio
  imprimir "********** FIM DEBUG PARÂMETROS **********"
  
  imprimir "*"
  imprimir "*"
  imprimir "*"
  
  imprimir "********** INÍCIO DEBUG VARIÁVEIS PARA O RELATORIO **********"
  imprimir "nomeMatricula......................: " + mapRelatorio.nomeMatricula
  imprimir "dataNascimentoMatricula............: " + mapRelatorio.dataNascimentoMatricula
  imprimir "nacionalidadeMatricula.............: " + mapRelatorio.nacionalidadeMatricula
  imprimir "ruaAvenidaMatricula................: " + mapRelatorio.ruaAvenidaMatricula
  imprimir "numeroMatricula....................: " + mapRelatorio.numeroMatricula
  imprimir "complementoMatricula...............: " + mapRelatorio.complementoMatricula
  imprimir "bairroMatricula....................: " + mapRelatorio.bairroMatricula
  imprimir "cidadeMatricula....................: " + mapRelatorio.cidadeMatricula
  imprimir "estadoMatricula....................: " + mapRelatorio.estadoMatricula
  imprimir "cepMatricula.......................: " + mapRelatorio.cepMatricula
  imprimir "sexoMatricula......................: " + mapRelatorio.sexoMatricula
  imprimir "docInscricaoMatricula..............: " + mapRelatorio.docInscricaoMatricula
  imprimir "estadoCivilMatricula...............: " + mapRelatorio.estadoCivilMatricula
  imprimir "outraVinculacaoPrevidenciaMatricula: " + mapRelatorio.outraVinculacaoPrevidenciaMatricula
  imprimir "nomeProcurador.....................: " + mapRelatorio.nomeProcurador
  imprimir "enderecoProcurador.................: " + mapRelatorio.enderecoProcurador
  imprimir "ultimoDiaTrabalhoSegurado..........: " + mapRelatorio.ultimoDiaTrabalhoSegurado
  imprimir "cidSegurado........................: " + mapRelatorio.cidSegurado
  imprimir "afastadoSegurado...................: " + mapRelatorio.afastadoSegurado
  imprimir "dataEmissaoRelatorio...............: " + mapRelatorio.dataEmissaoRelatorio
  imprimir "empresa............................: " + mapRelatorio.empresa
  imprimir "cnpjEmpresa........................: " + mapRelatorio.cnpjEmpresa
  imprimir "ruaAvenidaEmpresa..................: " + mapRelatorio.ruaAvenidaEmpresa
  imprimir "numeroEmpresa......................: " + mapRelatorio.numeroEmpresa
  imprimir "complementoEmpresa.................: " + mapRelatorio.complementoEmpresa
  imprimir "bairroEmpresa......................: " + mapRelatorio.bairroEmpresa
  imprimir "cidadeEmpresa......................: " + mapRelatorio.cidadeEmpresa
  imprimir "estadoEmpresa......................: " + mapRelatorio.estadoEmpresa
  imprimir "localidadeEntidade.................: " + mapRelatorio.localidadeEntidade
  imprimir "cepEmpresa.........................: " + mapRelatorio.cepEmpresa
  imprimir "listaFilhoDependente...............: " + mapRelatorio.listaFilhoDependente
  imprimir "********** FIM DEBUG VARIÁVEIS PARA O RELATORIO **********"
  imprimir "  "
}

/* FUNÇÕES DE FORMATAÇÃO */
def formatarCep(cep) {
  cep = cep + ""
  cep = cep.length() == 8 ? cep.substring(0, 5) + "-" + cep.substring(5, 8) : cep
  return cep
}

def formatarCnpj(nrCnpj) {
  nrCnpj = nrCnpj != "" ? (nrCnpj.substring(0, 2) + "." + nrCnpj.substring(2, 5) + "." + nrCnpj.substring(5, 8) + "/" + nrCnpj.substring(8, 12) + "-" + nrCnpj.substring(12, 14)) : ""
  return nrCnpj
}

retornar fonte