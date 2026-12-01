fonteConfiguracaoOrg = Dados.pessoal.v2.configuracoesOrganogramas;

def getSeperador = { sep, ultimoNivel = false ->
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
  def ultimo = niveis.size().minus(1);
  niveis.sort { it.nivel }.eachWithIndex { n, int index ->
    int i = index + 1;
    delimiter = getSeperador(n.separador)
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


//Função para retorna a quebra para organograma
fonteOrganogramas = Dados.pessoal.v2.organogramas;
def retornaDescricaoQuebraSecretaria = { organogramaMatricula ->
  listaNiveisConfiguracaoOrganograma = organogramaMatricula.configuracao.niveis
  nivelSecretaria = retornaNivelSecretaria(listaNiveisConfiguracaoOrganograma)
  
  if (nivelSecretaria) {
    nivelSecretaria = nivelSecretaria.nivel
  }
  
  def numeroMascarado = criarMascara(organogramaMatricula.numero, organogramaMatricula.configuracao.id)
  
  if (organogramaMatricula.nivel == nivelSecretaria) {
    return numeroMascarado + ' - ' + organogramaMatricula.descricao
  }
  
  numeroOrganogramaSecretaria = ""
  numeroMascarado
  .replaceAll("-", ".")
  .replaceAll("/", ".")
  .split("\\.")
  .eachWithIndex {it, index ->  
    numeroOrganogramaSecretaria += (index < nivelSecretaria) ? "$it" : '0'.multiply(it.size())
  }
  
  fonteOrganogramas.busca(campos: "descricao, configuracao(id), numero",criterio: "numero = '$numeroOrganogramaSecretaria'").each{ it ->
    descricaoOrganogramaSecretaria = criarMascara(it.numero, it.configuracao.id) + ' - ' + it.descricao
  }
  
  return descricaoOrganogramaSecretaria
}


//Funções auxiliares
def formataNumeroOrganograma(numeroOrganogramaMatricula, nivelOrganogramaMatricula, niveisOrganogramaConfiguracao) {
  def numeroString = numeroOrganogramaMatricula.toString()
  
  def numeroTemp = ""
  def posicaoInicial = 0
  def posicaoFinal = 0
  for (int i = 1; i < nivelOrganogramaMatricula + 1; i++) {
    posicaoFinal += retornaQuantidadeDigitosNivelOrganograma(i, niveisOrganogramaConfiguracao)
    numeroTemp += numeroString.substring(posicaoInicial, posicaoFinal)
    if (i < nivelOrganogramaMatricula) {
      numeroTemp += retornaSeparadorNivelOrganograma(i, niveisOrganogramaConfiguracao)
    }
    posicaoInicial += posicaoFinal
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
  retornaDescricaoQuebraSecretaria: retornaDescricaoQuebraSecretaria,
  criarMascara: criarMascara
)