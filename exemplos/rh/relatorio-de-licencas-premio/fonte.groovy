fonteGestaoPeriodoAquisitivo = Dados.rh.v1.gestaoPeriodoAquisitivo;

esquema = [
  matricula    : Esquema.caracter,
  concessoes   : Esquema.lista(Esquema.objeto([
    tipo                : Esquema.caracter,
    motivo              : Esquema.caracter,
    dataMovimento		: Esquema.caracter,
    quantidade          : Esquema.caracter,
    diasAbono           : Esquema.caracter,
    diasGozo            : Esquema.caracter,
    dataInicioGozo      : Esquema.caracter,
    dataFimGozo         : Esquema.caracter
  ])),
  suspensoesCancelamentos   : Esquema.lista(Esquema.objeto([
    tipo                : Esquema.caracter,
    motivo              : Esquema.caracter,
    dataMovimento		: Esquema.caracter,
    quantidade          : Esquema.caracter    
  ])),
  quebra       : Esquema.caracter,
  quebra2      : Esquema.caracter,
  configuracao : Esquema.caracter,
  situacao     : Esquema.caracter,
  dataInicial  : Esquema.caracter,
  dataFinal    : Esquema.caracter,
  cancelados   : Esquema.caracter,
  suspensos    : Esquema.caracter,
  saldo        : Esquema.caracter,
  direito      : Esquema.caracter,
  possuiConcessao : Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

//Define filtros e ordenação
String filter = "id is not null "

String quebra = parametros.quebra.selecionado.toString()
String ordenacao = parametros.ordem.selecionado.toString()

List situacoes = parametros.situacoes.selecionados

if (situacoes) filter += " and situacao in (${situacoes.collect { "'$it'" }.join(',')})"
def selecoesAvancadas = parametros.selecoesAvancadas.selecionados
if (selecoesAvancadas) {
  selecoesAvancadas = [selecaoAvancada: "id in (${selecoesAvancadas.join(',')})"]
} else {
  selecoesAvancadas = [selecaoAvancada: "id in (0)"]
}

def dados = fonteGestaoPeriodoAquisitivo.busca(criterio: filter, parametros: selecoesAvancadas, valorPadrao: false, campos: "matricula(id, tipo), configuracaoLicencaPremio(descricao), movimentacoes(tipo, dataMovimento, quantidade, motivo), id, situacao, dataInicial, dataFinal, cancelados, suspensos, saldo, direito")

List periodosLicencas = []
for (licenca in dados) {
  Object registro = [
    matricula     : licenca.matricula,
    dadosMatricula: getDadosMatricula(licenca.matricula.id, parametros.dataEmissao.valor, quebra),
    concessoes 				: getConcessao(licenca.movimentacoes),
    suspensoesCancelamentos : getSuspensoesCancelamentos(licenca.movimentacoes),
    configuracao  : licenca.configuracaoLicencaPremio?.descricao,
    situacao      : getSituacoes(licenca.situacao),
    dataInicial   : Datas.formatar(licenca.dataInicial, 'dd/MM/yyyy'),
    dataFinal     : Datas.formatar(licenca.dataFinal, 'dd/MM/yyyy'),
    cancelados    : licenca.cancelados.toString(),
    suspensos     : licenca.suspensos.toString(),
    saldo         : licenca.saldo.toInteger().toString(),
    direito       : licenca.direito.toString()
  ]
  
  periodosLicencas.add(registro)  
  
}

periodosLicencas.sort { a, b -> 
  getOrdem(a, quebra) <=> getOrdem(b, quebra) ?: getOrdem(a, ordenacao) <=> getOrdem(b, ordenacao) ?: Date.parse('dd/MM/yyyy', a.dataInicial) <=> Date.parse('dd/MM/yyyy', b.dataInicial) 
}

periodosLicencas.each { el ->
  Object registro = el;
  if (registro != null){
  registro['quebra'] = getQuebra(registro, quebra)
  registro['matricula'] = registro.dadosMatricula.codigoMatricula + ' - ' + registro.dadosMatricula.nome
  registro['quebra2'] = ordenacao == 'NOME' ? registro.dadosMatricula.nome : registro.dadosMatricula.codigoMatricula
  registro['possuiConcessao'] = registro.concessoes?.size() > 0 ? 'Sim' : 'Não'
  fonte.inserirLinha(registro)
  }
}


static def getQuebra(item, quebra) {
  if (quebra == "NENHUMA") return "";
  switch (quebra) {
    case "SECRETARIA":
    return item.dadosMatricula.organograma;
    case "ORGANOGRAMA":
    return item.dadosMatricula.organograma;
    case "GRUPO":
    return item.dadosMatricula.grupoFuncional;
    default: return ""
    
  }
}

static def getOrdem(item, quebraOuOrdem) {
  if (quebraOuOrdem == "NENHUMA") return true;
  switch (quebraOuOrdem) {
    case "SECRETARIA":
    return item.dadosMatricula.organograma;
    case "ORGANOGRAMA":
    return item.dadosMatricula.organograma;
    case "NOME":
    return item.dadosMatricula.nome;
    case "CODIGO":
    return item.dadosMatricula.codigoMatricula;
    case "GRUPO":
    return item.dadosMatricula.grupoFuncional ?: "Sem grupo informado";
    default: return true;
  }
}

def getDadosMatricula(def matriculaId, def vigencia = Datas.hoje(), String quebra) {
  def fonteHistoricoMatricula = Dados.pessoal.v1.historicoMatricula;
  def params = ["inicioVigencia": "${Datas.formatar(vigencia, 'yyyy-MM-dd')}T23:59:59"]
  def matricula = fonteHistoricoMatricula.buscaHistoricoMatricula(valorPadrao: false, criterio: "(origem.id = $matriculaId or id = $matriculaId)", parametros: params, campos: "grupoFuncional(descricao), codigoMatricula(numero, contrato), organograma(nivel, numero, descricao, configuracao(id)), pessoa(nome, cpf)").collect {
 
    [
      grupoFuncional : it?.grupoFuncional?.descricao ?: "Sem grupo informado",
      codigoMatricula: formataCodigoMatricula(it.codigoMatricula), 
      nome           : it.pessoa.nome,
      organograma    : getDescricaoOrganograma(it.organograma, quebra, it.organograma.nivel)
    ]
  }.find()
  if (matricula == null){
    suspender matriculaId;
  }
  return matricula
}

def formataCodigoMatricula(Object o) {
  if (o.numero != null){
  String codigoFormatado = o.numero.toString()
  if (o.contrato != null) {
    codigoFormatado = codigoFormatado + o.contrato.toString()
  } else {
    codigoFormatado = codigoFormatado + ' '
  }
  return codigoFormatado
  }
  else {
    return o
  }
}


def getSuspensoesCancelamentos(mov){
  List movimentacoes = []
  for (m in mov.findAll{ !it.tipo == 'CONCESSAO' } ) {
    
    movimentacoes.add([
      tipo                : m.tipo,
      motivo              : m.motivo,
      dataMovimento       : m.dataMovimento,
      quantidade          : m.quantidade.toString()
    ])
  }
  return movimentacoes
}

def getConcessao(mov) {    
  List movimentacoes = []
  for (movimento in mov.findAll{ it.tipo == 'CONCESSAO' } ) {
    def m = movimento.toString()

    m = JSON.ler(m)
    
    def concMovimentacao = m.concessao
    
    if (concMovimentacao != null) {
      movimentacoes.add([
        tipo                : m.tipo,
        motivo              : m.motivo,
        dataMovimento		  : m.dataMovimento,
        //diasAbono           : m.diasAbono.toString(),
        //diasGozo            : m.diasGozo.toString(),
        //dataInicioGozo      : m.dataInicioGozo == null?  m.dataInicioGozo : Datas.formatar(paraData(m.dataInicioGozo), 'dd/MM/yyyy'),
        //dataFimGozo         : m.dataFimGozo == null? m.dataFimGozo : Datas.formatar(paraData(m.dataFimGozo), 'dd/MM/yyyy'),
        diasAbono           : concMovimentacao.diasAbono.toString(),
        diasGozo            : concMovimentacao.diasGozo.toString(),
        dataInicioGozo      : concMovimentacao.dataInicioGozo == null ? concMovimentacao.dataInicioGozo : Datas.formatar(paraData(concMovimentacao.dataInicioGozo), 'dd/MM/yyyy'),
        dataFimGozo         : concMovimentacao.dataFimGozo == null ? concMovimentacao.dataFimGozo : Datas.formatar(paraData(concMovimentacao.dataFimGozo), 'dd/MM/yyyy'),        
        quantidade          : m.quantidade.toString()
      ])
    }
  }
  return movimentacoes
}

def getSituacoes(situacao){
    switch (situacao){
        case 'EM_ANDAMENTO' :
            return 'Em andamento';
        break;
        case 'QUITADO' :
            return 'Quitado';
            break;
        case 'CANCELADO' :
            return 'Cancelado';
            break;
        case 'ADQUIRIDO' :
            return 'Adquirido';
            break;
        case 'ANULADO' :
            return 'Anulado em rescisão';
            break;
    }
}

def getDescricaoOrganograma(Object organogramaMatricula, String quebra, Integer nivelRetorno = 0) {
  if (["GRUPO", "NENHUMA"].contains(quebra)) return organogramaMatricula.descricao
  
  Boolean nivelSecretaria = false;
  if (quebra == "SECRETARIA") nivelSecretaria = true;
  
  def camposOrgangorama = "nivel, configuracao(niveis(nivelSecretaria, nivel, quantidadeDigitos, separador, descricao, id), id, descricao, emUso), numero, id, descricao, sigla"
  Object organograma = Dados.pessoal.v2.organogramas.busca(campos: camposOrgangorama, criterio: "id = $organogramaMatricula.id").find()
  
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
    
    Object organogramaBusca = Dados.pessoal.v2.organogramas.busca(campos: camposOrgangorama, criterio: "numero = '$numeroOrganogramaBusca'").find { o -> o.configuracao.id.equals(organograma.configuracao.id) }
    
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


static def getSeparador(sep, ultimoNivel = false) {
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


def paraData(valor){  
  def dataString = valor.toString();
  def data;
  dataString = dataString.replaceAll(/\W/,'').trim()
  if (dataString.length() == 6) dataString += '01'
  dataString = dataString.take(8)
  try {
    dataString.replaceAll(/(\d{4}).*(\d{2}).*(\d{2})/) { tudo, ano, mes, dia -> data = Datas.data(ano.toInteger(), mes.toInteger(), dia.toInteger()) }
    return data
  } catch (e) {
    suspender "O valor ${valor} não pode ser convertido para uma data válida ${e}"
  }
}

retornar fonte