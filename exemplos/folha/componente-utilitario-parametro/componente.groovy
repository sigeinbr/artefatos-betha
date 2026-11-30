//Revisado em 23/03/2020 por André Brunelli: #FOL-15197
//Revisado em 08/07/2020 por Jonas Americo: #FOL-15571
//Revisado em 04/02/2021 por Jonas Americo: #FOL-22227
//Revisado em 03/09/2021 por Abener Souza: #FOL-28800
//Revisado em 23/11/2021 por Abener Souza: #FOL-30689
//Revisado em 24/05/2022 por Abener Souza: #FOL-36064

def fonteConfiguracaoOrg = Dados.pessoal.v1.'configuracoes-organogramas';
def fonteOrganogramas = Dados.pessoal.v1.organogramas;

def getSeparador = { sep, ultimoNivel = false ->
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

def criarMascara = { organograma, idConfiguracao ->
  def configuracao = fonteConfiguracaoOrg.busca(campos: "id, niveis(id, nivel, quantidadeDigitos, separador)", primeiro: true, criterio: "id = ${idConfiguracao}")
  def niveis = configuracao.niveis
  
  String regex = '';
  String delimiter = '';
  niveis.sort { it.nivel }.eachWithIndex { n, int index ->
    delimiter = getSeparador(n.separador)
    regex = regex + "(\\d{${n.quantidadeDigitos}})"
  }
  
  String organogramaFormatado = ''
  organograma.replaceAll(/${regex}/, { n ->
    for (int i = 1; i < n.size(); i++) {
      organogramaFormatado += n[i] + (i < (n.size().minus(1)) ? delimiter : '')
    }
  })
  
  return organogramaFormatado
}

//Função parametro insenção patronal
fonteParametrosGerais = Dados.folha.v2.parametrosGerais
def isencaoInssPatronalAfastamento = {
  def isencaoInssPatronalAfast = null
  fonteParametrosGerais.buscaParametroCalculo(campos: "isencaoInssPatronalAfastamento").each { itemParametrosGerais ->
    isencaoInssPatronalAfast = itemParametrosGerais.isencaoInssPatronalAfastamento
  }
  return isencaoInssPatronalAfast
}


// ---> funções criadas para FOL-13536, precisa ser implementado nos outros relatórios também
def retornaDescricaoQuebraSecretariaGabarito = { organogramaMatricula ->
  
  def listaNiveisConfiguracaoOrganograma = organogramaMatricula.configuracao.niveis
  
  //imprimir "listaNiveisConfiguracaoOrganograma: " + listaNiveisConfiguracaoOrganograma
  
  def nivelSecretaria = retornaNivelSecretaria(listaNiveisConfiguracaoOrganograma)
  
  //imprimir "nivelSecretaria: " + nivelSecretaria
  
  if (nivelSecretaria) {
    nivelSecretaria = nivelSecretaria.nivel
  }
  
  def numeroMascarado = criarMascara(organogramaMatricula.numero, organogramaMatricula.configuracao.id)
  
  //	imprimir "numeroMascarado: " + numeroMascarado
  
  if (organogramaMatricula.nivel == nivelSecretaria) {
    return numeroMascarado + ' - ' + organogramaMatricula.descricao
  }
  
  def numeroOrganogramaSecretaria = ""
  numeroMascarado
  .replaceAll("-", ".")
  .replaceAll("/", ".")
  .split("\\.")
  .eachWithIndex { it, index ->
    numeroOrganogramaSecretaria += (index < nivelSecretaria) ? "$it" : '0'.multiply(it.size())
  }
  
  //	imprimir "numeroOrganogramaSecretaria: " + numeroOrganogramaSecretaria
  
  def descricaoOrganogramaSecretaria
  def criterioOrganogramas = Criterio.onde('numero').igual(numeroOrganogramaSecretaria)
  fonteOrganogramas.busca(criterio: criterioOrganogramas).each { it ->
    if (it.configuracao.id == organogramaMatricula.configuracao.id) {
      descricaoOrganogramaSecretaria = criarMascara(it.numero, it.configuracao.id) + ' - ' + it.descricao
    }
  }
  
  //	imprimir "descricaoOrganogramaSecretaria: " + descricaoOrganogramaSecretaria
  
  return descricaoOrganogramaSecretaria
}

//Função para retorna a quebra para organograma
def retornaDescricaoQuebraSecretaria = { organograma ->
  def organogramaMatricula = organograma
  def descricaoOrganogramaSecretaria = ''
  def listaNiveisConfiguracaoOrganograma = organogramaMatricula.configuracao.niveis
  def nivelSecretaria = retornaNivelSecretaria(listaNiveisConfiguracaoOrganograma)
  
  intervaloDigitos = 0
  listaNiveisConfiguracaoOrganograma.each{itemNiveis->
    if(itemNiveis.nivel <= nivelSecretaria.nivel){
      intervaloDigitos += itemNiveis.quantidadeDigitos
    }
  }
  def numeroOrganogramaMatricula = organogramaMatricula.numero.toString().substring(0, (intervaloDigitos))
  def filtroOrganogramas = Criterio.onde('nivel').igual(nivelSecretaria.nivel).e('configuracao.emUso').ehVerdadeiro()
  fonteOrganogramas.busca(criterio: filtroOrganogramas, campos: "id, nivel, numero, descricao, configuracao(niveis(quantidadeDigitos, separador, nivel))").each { item ->
    if (numeroOrganogramaMatricula == item.numero.toString().substring(0, (intervaloDigitos))) {
      organogramaMatricula = item
    }
  }
  if (nivelSecretaria) {
    nivelSecretaria = nivelSecretaria.nivel
  }
  
  if (organogramaMatricula.nivel >= nivelSecretaria) {
    def numeroOrganograma = formataNumeroOrganograma(
      organogramaMatricula.numero,
      organogramaMatricula.nivel,
      organogramaMatricula.configuracao.niveis.sort { a, b -> a.nivel <=> b.nivel }
    )
    descricaoOrganogramaSecretaria = "Secretaria: " + numeroOrganograma + " - " + organogramaMatricula.descricao
  }
  return descricaoOrganogramaSecretaria
}

def retornaInicioFimMes = { anoMes ->
  def hoje = Datas.hoje()
  
  def data
  switch (anoMes) {
    case 'MES_ATUAL':
    data = hoje
    break
    
    case 'PRIMEIRO_MES_ANO':
    data = Datas.data(hoje.ano, 1, 1)
    break
    
    case 'ULTIMO_MES_ANO':
    data = Datas.data(hoje.ano, 12, 1)
    break
    
    case 'PROXIMO_MES':
    data = Datas.data(hoje.ano, hoje.mes + 1, 1)
    break
    
    case 'MES_ANTERIOR':
    data = Datas.data(hoje.ano, hoje.mes - 1, 1)
    break
    
    default:
      int anoEspecifico = String.valueOf(anoMes).substring(0, 4).toInteger()
    int mesEspecifico = String.valueOf(anoMes).substring(5, 7).toInteger()
    data = Datas.data(anoEspecifico, mesEspecifico, 1)
  }
  
  def ano = data.ano
  def mes = data.mes
  
  def primeiroDiaMes = Datas.data(ano, mes, 1)
  def ultimoDiaMes = finalMes(Datas.data(ano, mes, 1))
  
  return ["inicio": primeiroDiaMes, "fim": ultimoDiaMes]
}

def getDescricaoOrganograma = { long id, boolean nivelSecretaria = true, int nivelRetorno = 0 ->
  fonteOrganogramas = Dados.pessoal.v2.organogramas
  Object organograma = fonteOrganogramas.busca(campos: "id, descricao, numero, nivel, configuracao(niveis(nivelSecretaria, nivel, quantidadeDigitos, separador), id, descricao)", criterio: "id = $id").find()
  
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
      
      return [
        secretariaDescricao : "Secretaria: ${formatado} - ${organogramaBusca.descricao}",
        secretariaNumero : organogramaBusca.numero
      ]
  } catch (e) {
    return "Não foi possível formatar o organograma. Erro : $e"
  }
}

def finalMes(d) {
  Calendar calendar = Calendar.getInstance();
  calendar.set(d.ano, (d.mes - 1), 1);
  calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
  return calendar.getTime()
}

//Funções auxiliares
def formataNumeroOrganograma(numeroOrganogramaMatricula, nivelOrganogramaMatricula, niveisOrganogramaConfiguracao) {
  
  def numeroString = numeroOrganogramaMatricula.toString()
  def numeroTemp = ""
  def posicaoInicial = 0
  def posicaoFinal = 0
  
  for (int i = 1; i < nivelOrganogramaMatricula + 1; i++) {
    posicaoInicial = posicaoFinal
    posicaoFinal += retornaQuantidadeDigitosNivelOrganograma(i, niveisOrganogramaConfiguracao)
    numeroTemp += numeroString.substring(posicaoInicial, posicaoFinal)
    if (i < nivelOrganogramaMatricula) {
      numeroTemp += retornaSeparadorNivelOrganograma(i, niveisOrganogramaConfiguracao)
    }
    
  }
  return numeroTemp
}

def retornaQuantidadeDigitosNivelOrganograma(nivelOrganograma, niveisOrganogramaConfiguracao) {
  return niveisOrganogramaConfiguracao.stream()
  .filter({ configuracao -> configuracao.nivel == nivelOrganograma })
  .findFirst().get().quantidadeDigitos
}

def retornaSeparadorNivelOrganograma(nivelOrganograma, niveisOrganogramaConfiguracao) {
  def separadoresMap = [
    'PONTO': '.',
    'HIFEN': '-',
    'BARRA': '/'
  ]
  
  def separador = niveisOrganogramaConfiguracao.stream()
  .filter({ configuracao -> configuracao.nivel == nivelOrganograma })
  .findFirst().get().separador
  
  return separadoresMap[separador]
}

def retornaNivelSecretaria(listaNiveisConfiguracaoOrganograma) {
  return listaNiveisConfiguracaoOrganograma.stream()
  .filter({ configuracao -> configuracao.nivelSecretaria })
  .findFirst().orElse(0)
}

exportar(
  retornaDescricaoQuebraSecretariaGabarito: retornaDescricaoQuebraSecretariaGabarito,
  getDescricaoOrganograma: getDescricaoOrganograma,
  retornaDescricaoQuebraSecretaria: retornaDescricaoQuebraSecretaria,
  retornaInicioFimMes: retornaInicioFimMes,
  criarMascara: criarMascara,
  getIsencaoInssPatronalAfastamento : isencaoInssPatronalAfastamento
)


