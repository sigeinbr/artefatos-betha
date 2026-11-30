UtilParam = importar('utilitario_parametro')
histMatricula = importar('dados_historico_matricula')

pFuncionario 		= parametros.funcionario.selecionados.valor
pSelecao 			= parametros.selecao.selecionados
pCompetencia 		= parametros.competencia.valor
pHistorico 			= parametros.pHistorico.selecionado




esquema = [
  nome 				: Esquema.caracter,  
  codigo			: Esquema.caracter,
  totalVencidas		: Esquema.inteiro,
  dataAdmissao		: Esquema.caracter,
  dataInicial		: Esquema.caracter,
  dataFinal			: Esquema.caracter,
  dataPrevisto		: Esquema.caracter,
  quebraCampo       : Esquema.caracter,
  descricaoQuebra 	: Esquema.caracter,
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteMatricula = Dados.pessoal.v2.matriculas
fontePeriodoAquisitivo = Dados.folha.v2.periodoAquisitivo
fonteOrganogramas = Dados.pessoal.v2.organogramas
dado = []


// Ordenações e Quebras
quebra = "${parametros.quebra.selecionado}"
imprimir "Quebra: "+ quebra
ordem = ''
if (quebra == 'grupoFuncional') {
    ordem = "grupoFuncional.descricao "
} else if (quebra == 'organogramaNivel3') {
    ordem = "organograma.numero asc"
} else if (quebra == 'secretaria') {
    ordem = "organograma.numero asc"
} /*else if (quebra == 'lotacaoFisica') {
  ordem = "lotacaoFisica.descricao "
}*/ else if (quebra == 'vinculoEmpregaticio') {
  ordem = "funcionario.vinculoEmpregaticio.descricao "
}
imprimir "ordem " + ordem

fSelecao = ""
if(pSelecao){
  mSelecao = []
  pSelecao.each{
    mSelecao << it.valor
  }
  fSelecao = Criterio.onde('id').contidoEm(mSelecao, [delimitador: ''])
}

fFuncionario = ""
if(pFuncionario){
  pFuncionario = pFuncionario.join(",")
  fFuncionario = "id in (${pFuncionario})"
}


camposMatricula = "grupoFuncional(descricao), organograma(numero, descricao, id), id, codigoMatricula(numero, contrato), pessoa(nome, id), dataInicioContrato, funcionario(vinculoEmpregaticio(descricao), cargo(descricao))"
fonteMatricula.busca(campos: camposMatricula, criterio: fFuncionario, ordenacao: ordem, parametros: [selecaoAvancada: fSelecao]).each() { imat ->
  
  if(pCompetencia < imat.dataInicioContrato){
    competenciaLocalDate = imat.dataInicioContrato.formatar("yyyy-MM-dd") + 'T00:00:00.000'
    
  }else{
  	competenciaLocalDate = pCompetencia.formatar("yyyy-MM-dd") + 'T00:00:00.000'
  }
  
  if(pHistorico.toString() == "SIM"){
    matriculas = histMatricula.getHistorico(imat.id, competenciaLocalDate)

  }else{
    matriculas = imat
  }
  
  imprimir 'matriculas ' + matriculas
  
  imprimir 'imat ' + imat
  
  
  def quebraCampo = ""
  def descricaoQuebra = ""
    if (quebra == 'grupoFuncional') {
        quebraCampo = matriculas.grupoFuncional.descricao
        descricaoQuebra = "Grupo funcional"
    } else if (quebra == 'organogramaNivel3') {
        //quebraCampo = matriculas.organograma.numero.substring(0,2) + "." + matriculas.organograma.numero.substring(2,4) + "." + matriculas.organograma.numero.substring(4,8) + " - " + matriculas.organograma.descricao
      	quebraCampo = matriculas?.organograma?.numero + " - " + matriculas.organograma.descricao
        descricaoQuebra = "Estrutura organizacional"
    } else if (quebra == 'vinculoEmpregaticio') {
      	quebraCampo = matriculas.funcionario.vinculoEmpregaticio.descricao
    	descricaoQuebra = "Vinculo Empregatício"    
    } else if (quebra == 'lotacaoFisica') {
    	fonteMatricula.buscaMatriculaLotacaoFisica(criterio: "principal = true", parametros:["matriculaId":matriculas.id]).each{ itemLotacao ->      	
		  quebraCampo = itemLotacao.lotacaoFisica.numero + " - " + itemLotacao.lotacaoFisica.descricao
		}    
    	descricaoQuebra = "Lotação Física Principal"    
  } else if (quebra == 'cargo') {
    	quebraCampo = matriculas.funcionario.cargo.descricao
    	descricaoQuebra = "Cargo"
  } else if (quebra == 'secretaria') {
      	imprimir matriculas.organograma
        quebraCampo = getDescricaoOrganograma(matriculas.organograma.id, true )
        descricaoQuebra = "Secretaria"
        if (!quebraCampo) {
            continuar()
        }
    } else {
        quebraCampo = ""
    }
  imprimir "quebraCampo" + quebraCampo
  
  totalVencidas = 0
  periodoInicial = ""
  periodoFinal = ""
  dataPrevisto = ""
  
  camposPeriodoAquisitivo = "situacao, dataInicial, dataFinal, competenciaFechamentoProvisao"
  criterioPeriodoAquisitivo = "situacao in ('EM_ANDAMENTO','ADQUIRIDO')"
  
  fontePeriodoAquisitivo.buscaPeriodoAquisitivo(parametros: ["matriculaId":imat.id], criterio: criterioPeriodoAquisitivo, campos: camposPeriodoAquisitivo, ordenacao: "id asc", valorPadrao: false).each() { periodos ->       
    
    periodoInicial = Datas.formatar(periodos.dataInicial,'dd/MM/yyyy').toString()
    periodoFinal = Datas.formatar(periodos.dataFinal,'dd/MM/yyyy').toString()          
    diferencaMes = Datas.diferencaMeses(periodos.dataFinal,pCompetencia)
    imprimir "periodos.situacao : " + periodos.situacao
    
    switch(periodos.situacao){
      case 'EM_ANDAMENTO':
      if(diferencaMes in [10,11,12]){
        situacao = 'A Vencer'
      }else{
        situacao = 'Proporcional'
      }
      break
      case 'ADQUIRIDO':
      if(diferencaMes < 20){
        totalVencidas =+ 1
      }else if(diferencaMes > 20){
        totalVencidas =+ 1    
      }else{
        totalVencidas =+ 1
      }
      break
    }
    
    if( periodoInicial ) {
      imprimir "Vai inserir o registro : " + periodoInicial
      dado << [
        nome			: matriculas.pessoa.nome, 
        codigo		    : matriculas.codigoMatricula.numero + "/" + matriculas.codigoMatricula.contrato,
        totalVencidas	: totalVencidas,
        dataAdmissao	: matriculas.dataInicioContrato.formatar("dd/MM/yyyy"),
        dataInicial	    : periodoInicial,
        dataFinal		: periodoFinal,
        dataPrevisto	: dataPrevisto,
        quebraCampo     : quebraCampo,
        descricaoQuebra : descricaoQuebra,
      ]     
    }
  }
}

dado.sort{ it.quebraCampo}

imprimir dado

dado.each{ idad ->
  fonte.inserirLinha(idad)
}

//Funções

def getDescricaoConfiguracaoOrganograma(Object organograma, Boolean secretaria = true, int nivel = 0) {
  if (secretaria) {
    return organograma.configuracao.niveis.find { n -> n.nivelSecretaria }?.descricao
  }
  return organograma.configuracao.niveis.find { n -> n.nivel.toInteger().equals(nivel) }?.descricao
}

def getQuebra(String quebra, Object objeto) {
  switch (quebra) {
    case 'grupoFuncional':
    return objeto.grupoFuncional
    break;
    case 'organogramaNivel3':
    return objeto.organogramaDescricao
    break;
    case 'secretaria':
    return objeto.secretariaDescricao
    break;
  }
}

def getDescricaoOrganograma(long id, boolean nivelSecretaria = true, int nivelRetorno = 0) {
  camposOrg = "nivel, id, configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador), id), descricao, numero"
  Object organograma = fonteOrganogramas.busca(campos: camposOrg, criterio: "id = $id").find()
  
  int nivel = organograma.nivel
  int nivelBusca = nivelRetorno

  
  try {
    List niveisConfiguracao = organograma.configuracao.niveis
    if (nivelSecretaria) nivelBusca = niveisConfiguracao.find { no -> no.nivelSecretaria }.nivel
    int tamanhoOrganograma = organograma.numero.toString().length()
    int quantidadeDigitos = niveisConfiguracao.findAll { it.nivel <= nivelBusca }.sort {
      it.nivel
    }.sum(0, { o -> o.quantidadeDigitos })
    String mascara = niveisConfiguracao.findAll().sort {
      it.nivel
    }.collect { o -> "(\\w{${o.quantidadeDigitos}})" }.toString().replaceAll(/\[|\]|\,|\s*/, '')
    String numeroOrganogramaBusca = organograma.numero.take(quantidadeDigitos).toString().padRight(tamanhoOrganograma, '0')
    Object organogramaBusca = fonteOrganogramas.busca(criterio: "numero = '$numeroOrganogramaBusca'").find { o -> o.configuracao.id.equals(organograma.configuracao.id) }
    String formatado = ''
    organogramaBusca.numero.toString().replaceAll(mascara) { matcher ->
      matcher.eachWithIndex { entry, int i ->
        i > 0 ? formatado = formatado + (entry + getSeparador(niveisConfiguracao.find {
          it.nivel == 1
        }.separador, i == niveisConfiguracao.size())) : ''
      }
    };
      return formatado + " - " + organogramaBusca.descricao
  } catch (e) {
    return "Não foi possível formatar o organograma. Erro : $e"
  }
}


def getSeparador(sep, ultimoNivel = false) {
  if (ultimoNivel) return '';
  switch (sep) {
    case 'PONTO':
    return '.';
    break;
    case 'HIFEN':
    return '-';
    break;
    case 'BARRA':
    return '/';
    break;
  }
}

return fonte