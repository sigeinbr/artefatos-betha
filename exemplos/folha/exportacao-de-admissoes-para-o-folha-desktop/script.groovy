def fonte = Dados.pessoal.v2.matriculas
def data = parametros.data.valor
def filter = "tipo = 'FUNCIONARIO' and dataInicioContrato >= ${data.formatar('yyyy-MM-dd')}"
def dados = fonte.busca(criterio: filter, campos: "codigoMatricula(numero, contrato, digitoVerificador),grupoFuncional(id, descricao), contaBancariaPagamento(agencia(banco(id, nome, numeroBanco, sigla, cnpj, site, associadoFebraban), logradouro(id, descricao, cep), bairro(id, nome, zonaRural), municipio(id, nome, codigoIbge, codigoSiafi, cep), id, nome, numero, digito, numeroEndereco, cep), id, numero, digito, tipo, dataAbertura, dataFechamento, situacao, principal), atoContrato(tipo(id, descricao, classificacao), id, numeroOficial, ementa), codigoMatricula(numero, contrato, digitoVerificador), organograma(configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador), id, descricao, emUso), id, numero, nivel, descricao), pessoa(deficiencias(id, tipo), endereco(logradouro(id, descricao), bairro(id, nome), id, cep, numero, complemento), filiacao(id, nome, tipoFiliacao), telefone(id, descricao, tipo, numero), email(id, descricao, endereco), id, nome, cpf, dataNascimento, sexo, ufEmissaoCtps, pis, ctps, serieCtps, grauInstrucao, situacaoGrauInstrucao, raca, quantidadeDependentesIrrf, quantidadeDependentesSalarioFamilia, mesAniversario), jornadaTrabalho(periodos(horario(id, codigo, entrada, saida), id, dia), id, cargaHorariaSemanal), funcionario(leiContrato(id, numeroOficial, ementa, tipo(id, descricao, classificacao)), vinculoEmpregaticio(vinculoTemporario, tipo, id, descricao, sefip, geraCaged, dataFinalObrigatoria), sindicato(sindicato(tipo, mesContribuicao, numero, diasAviso, dataBase), id, tipo, razaoSocial, nomeFantasia, cnpj), areaAtuacao(id, descricao, habilitacao), cargo(tipo(id, descricao, classificacao), cbo(id, codigoClassificacao, descricao, nivel), id, descricao), atoAlteracaoCargo(tipo(id, descricao, classificacao), id, numeroOficial, ementa), motivoAlteracaoCargo(id, descricao), nivelSalarial(id, descricao, valor, cargaHoraria), cargoComissionado(tipo(id, descricao, classificacao), cbo(id, codigoClassificacao, descricao, nivel), id, descricao), areaAtuacaoComissionado(id, descricao, habilitacao), atoSaidaCargoComissionado(tipo(id, descricao, classificacao), id, numeroOficial, ementa), atoAlteracaoSalarioComissionado(tipo(id, descricao, classificacao), id, numeroOficial, ementa), classeReferencia(classe, referencia), ocupaVaga, tipoAdmissao, primeiroEmprego, optanteFgts, dataOpcao, tipoProvimento, quantidadeHorasMes, quantidadeHorasSemana, previdenciaEstadual, previdenciaFundoAssistencia, previdenciaFundoPrevidencia, previdenciaFundoFinanceiro, previdenciaFederal), tipo, id, dataInicioContrato, eSocial, formaPagamento, situacao, inicioVigencia, rendimentoMensal, isConselheiroTutelar, regimeClt")
def nomeArquivo = "Admissoes.txt"

def addLinha = { value , file = null, create = false  ->
  if ( create ){    
    def nome = "Admissoes.txt"
    file = Arquivo.novo(nome, 'txt', [encoding: 'iso-8859-1'])
  } 	   
  file.escrever(value)
  file.novaLinha()
  
  return file 
}

def file = Arquivo.novo(nomeArquivo, 'txt', [encoding: 'iso-8859-1'])

String linha = ''


dados.each{ el ->
  linha  = "1;${el.dataInicioContrato.formatar('yyyy-MM-dd')};"
  linha += "${el.codigoMatricula.numero};"
  linha += "${el.rendimentoMensal};"
  linha += "${el.organograma.numero};"
  linha += "${el.pessoa.nome};"
  linha += "${el.pessoa.cpf};"
  linha += "${el.formaPagamento};"
  linha += "${el.funcionario.vinculoEmpregaticio.descricao};"
  linha += "${el.grupoFuncional.descricao};"
  linha += "${el.funcionario?.cargo?.descricao};"
  linha += "${el.funcionario?.nivelSalarial?.descricao};"
  linha += "${el.funcionario?.classeReferencia?.classe};" //add
  linha += "${el.funcionario?.classeReferencia?.referencia};" //add
  linha += "${el.funcionario?.ocupaVaga};" //add
  linha += "${el.funcionario?.tipoAdmissao};" //add
  linha += "${el.funcionario?.primeiroEmprego};" //add
  linha += "${el.funcionario?.optanteFgts};" //add
  linha += "${el.funcionario?.dataOpcao};" //add
  linha += "${el.funcionario?.tipoProvimento};" //add
  linha += "${el.funcionario?.quantidadeHorasMes};" //add
  linha += "${el.funcionario?.quantidadeHorasSemana};" //add
  linha += "${el.funcionario?.previdenciaEstadual};" //add
  linha += "${el.funcionario?.previdenciaFundoAssistencia};" //add
  linha += "${el.funcionario?.previdenciaFundoPrevidencia};" //add
  linha += "${el.funcionario?.previdenciaFundoFinanceiro};" //add
  linha += "${el.funcionario?.previdenciaFederal};" //add
  addLinha(linha, file)
}

Resultado.arquivo(file)