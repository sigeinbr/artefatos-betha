//Desenvolvido por Neemias - CI-88122
def utils = importar('dirf_utils')
//Esquema
imprimir "Montando o esquema"
esquema = [
  dataGeracao			 : Esquema.caracter,
  anoCalendario          : Esquema.caracter,
  anoExercicio           : Esquema.caracter,
  cnpjEntidade           : Esquema.caracter,
  cnpjEntidadeFormatado  : Esquema.caracter,
  nomeEntidade           : Esquema.caracter,
  nomeResponsavel        : Esquema.caracter,
  cpfResponsavel         : Esquema.caracter,
  cpfResponsavelFormatado: Esquema.caracter,
  codigoMatricula        : Esquema.caracter,
  nomeMatricula          : Esquema.caracter,
  cpfMatricula           : Esquema.caracter,
  cpfMatriculaFormatado  : Esquema.caracter,
  codigoNatureza         : Esquema.caracter,
  descricaoNatureza      : Esquema.caracter,
  quantidadeMeses        : Esquema.numero,
  cpo0301                : Esquema.numero,
  cpo0302                : Esquema.numero,
  cpo0303                : Esquema.numero,
  cpo0304                : Esquema.numero,
  cpo0305                : Esquema.numero,
  cpo0401                : Esquema.numero,
  cpo0402                : Esquema.numero,
  cpo0403                : Esquema.numero,
  cpo0404                : Esquema.numero,
  cpo0405                : Esquema.numero,
  cpo0406                : Esquema.numero,
  cpo0407                : Esquema.numero,
  cpo0501                : Esquema.numero,
  cpo0502                : Esquema.numero,
  cpo0503                : Esquema.numero,
  cpo0601                : Esquema.numero,
  cpo0602                : Esquema.numero,
  cpo0603                : Esquema.numero,
  cpo0604                : Esquema.numero,
  cpo0605                : Esquema.numero,
  cpo0606                : Esquema.numero,
  cpo0700                : Esquema.caracter,  		
  cpo0407Desc            : Esquema.caracter,
  saude                  : Esquema.lista(Esquema.objeto([
    beneficiario : Esquema.caracter,
    tipo : Esquema.caracter,
    tipoBeneficiario : Esquema.caracter,
    valor : Esquema.numero,
    valorSubsidio : Esquema.numero,
    valorTotal : Esquema.numero
  ])),
  descontoPorDependente  : Esquema.numero,
  situacao               : Esquema.caracter,
  totalIrrf              : Esquema.numero,
  matriculaPrincipal     : Esquema.caracter,
  numeroProcessoRRA	   : Esquema.caracter,
  naturezaRendimentoRRA  : Esquema.caracter,
  temDespesaPlanoSaude : Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

//Parâmetros
def anobase = parametros.anobase.valor
def selecaoPensionistas = parametros.selecaoPensionistas?.selecionado?.valor?:""
selecaoPensionistas = (""+selecaoPensionistas).substituir("[","").substituir("]","")
def selecaoMatriculas = parametros.selecaoMatriculas?.selecionados?.valor?:""
selecaoMatriculas = (""+selecaoMatriculas).substituir("[","").substituir("]","")

imprimir "selecaoMatriculas: $selecaoMatriculas :: selecaoPensionistas: $selecaoPensionistas"

//Variáveis
def registro = [:]

imprimir "Gerando dados do responsável"
fonteEntidade = Dados.pessoal.v2.entidade;
dadosEntidade = fonteEntidade.buscaEntidade(campos: "cnpj, nome")
percorrer (dadosEntidade) { itemEntidade ->
	entidadeNome = itemEntidade.nome
  	entidadeCNPJ = itemEntidade.cnpj
}

mapaRemuneracoes = [:]

fonteRemuneracoes = Dados.folha.v1.remuneracoes;
percorrer(1..12){ mes ->
  competencia = "$anobase-" + Caracteres.direita("00"+mes,2)
  imprimir competencia
  filtroRemuneracoes = "competencia = '$competencia'"
  se(selecaoMatriculas != ""){
    filtroRemuneracoes += " and matricula.id in ($selecaoMatriculas)"
  }
  dadosRemuneracoes = fonteRemuneracoes.busca(criterio: filtroRemuneracoes,campos: "codigoMatricula(numero), matricula(pessoa(id), id), competencia, id")
  percorrer (dadosRemuneracoes) { r ->
    filtroEventos = "configuracao.classificacao in ('PENSAOALIMENTICIA', 'PENSJUDDESC')"
    dadosEventos = fonteRemuneracoes.buscaEventosDaFolha(campos: "id,tipo,valorCalculado,codigoEvento,lancamentoVariavel",
                                                         criterio: filtroEventos,parametros:["idFolha":r.id])
    
    percorrer (dadosEventos) { evento ->
      se(evento.tipo != 'DESCONTO'){
        continuar();
      }
      dadosDep = fonteRemuneracoes.buscaRateioDependentesEventoDaFolha(campos: "valor, dependencia(pessoaDependente(nome, cpf, id))",
                                                                       parametros:["idFolha":r.id,"idEvento":evento.id])
      percorrer (dadosDep) { dep ->
        se(selecaoPensionistas != "" && !(dep.dependencia.pessoaDependente.cpf in selecaoPensionistas)){
          continuar()
        }
        imprimir "Gerando dados do funcionário $r.codigoMatricula.numero e dependente $dep.dependencia.pessoaDependente.cpf - valor: $dep.valor"
        chave = [cpf: dep.dependencia.pessoaDependente.cpf]
        se(!mapaRemuneracoes[chave]){
          mapaRemuneracoes[chave]  = [
            cpf: dep.dependencia.pessoaDependente.cpf,
            nome: dep.dependencia.pessoaDependente.nome,
            valorPensao: dep.valor
          ]
        }senao{
          valorPensao = mapaRemuneracoes[chave].valorPensao + dep.valor
          mapaRemuneracoes[chave] << [
            valorPensao: valorPensao
          ]
        }
      }
    }
  }
}
imprimir mapaRemuneracoes

mapaRemuneracoes.each{ k, v ->
  //Geração dos dados da entidade
  registro['anoCalendario'] = anobase.toString()
  registro['anoExercicio'] = anobase.plus(1).toString()
  registro['nomeEntidade'] = entidadeNome.toUpperCase()
  registro['cnpjEntidade'] = entidadeCNPJ
  registro['cnpjEntidadeFormatado'] = utils.formataCnpj(entidadeCNPJ)
  registro['codigoNatureza'] = '0'
  registro['descricaoNatureza'] = "Aposentadoria, Reserva, Reforma ou pensão pagos por Previdência Pública"
  
  //Geração dos dados do responsável
  imprimir "Geração dos dados do responsável"
  registro['nomeResponsavel'] = entidadeNome.toUpperCase()
  registro['cpfResponsavel'] = entidadeCNPJ
  registro['cpfResponsavelFormatado'] = utils.formataCnpj(entidadeCNPJ)
  registro['dataGeracao'] = Datas.hoje().formatar('dd/MM/YYYY')
  
  //Geração do registro servidor
  imprimir "Geração do registro do servidor"
  registro['codigoMatricula'] = ' '
  registro['nomeMatricula'] = v.nome.toUpperCase()
  registro['cpfMatricula'] = v.cpf
  registro['cpfMatriculaFormatado'] = utils.formataCpf(v.cpf)
  
  //Geração do quadro 3    
  imprimir "Geração do quadro 3"
  registro['cpo0301'] = 0.0
  registro['cpo0302'] = 0.00
  registro['cpo0303'] = 0.00 
  registro['cpo0304'] = 0.00
  registro['cpo0305'] = 0.00
  
  //Geração do quadro 4
  imprimir "Geração do quadro 4"
  registro['cpo0401'] = v.valorPensao
  registro['cpo0402'] = 0.00
  registro['cpo0403'] = 0.00
  registro['cpo0404'] = 0.00
  registro['cpo0405'] = 0.00
  registro['cpo0406'] = 0.00
  
  //Geração do campo 7 (outros) - quadro 4 
  registro['cpo0407'] = 0.00
  registro['cpo0407Desc'] = 0.00
  
  //Geração do quadro 5
  imprimir "Geração do quadro 5"
  registro['cpo0501'] = 0.00
  registro['cpo0502'] = 0.00
  registro['cpo0503'] = 0.00
  
  //Geração do quadro 6 - RRA
  imprimir "Geração do quadro 6"
  registro['cpo0601'] = 0.00
  registro['cpo0602'] = 0.00 //TODO
  registro['cpo0603'] = 0.00
  registro['cpo0604'] = 0.00
  registro['cpo0605'] = 0.00
  registro['cpo0606'] = 0.00
  registro['quantidadeMeses'] = 0
  registro['numeroProcessoRRA'] = '' //TODO
  registro['naturezaRendimentoRRA'] = '' //'Aposentadoria, Reserva, Reforma ou Pensão Pagos por Previdência Pública'
  registro['descontoPorDependente'] = 0.00 
  
  //Geração do quadro 7 - informações complementares 
  imprimir "Geração do quadro 7"
  registro['cpo0700'] = ''
  registro['saude'] = ''
  registro['situacao'] = ''
  registro['totalIrrf'] = ''
  registro['matriculaPrincipal'] = ''
  registro['descricaoNatureza'] = ''
  registro['temDespesaPlanoSaude'] = false
  
  imprimir JSON.escrever(registro)
  
  fonte.inserirLinha(registro)
}

return fonte 