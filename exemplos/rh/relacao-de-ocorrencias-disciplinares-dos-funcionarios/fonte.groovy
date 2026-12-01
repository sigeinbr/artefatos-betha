esquema = [
  codigo: Esquema.caracter,
  nome : Esquema.caracter,
  responsavel : Esquema.caracter,
  tipo : Esquema.caracter,
  diasSuspensao : Esquema.caracter,
  afastamento : Esquema.caracter,
  dataOcorrencia : Esquema.caracter,
  descricao : Esquema.caracter,
  ato : Esquema.caracter,
  sequencial : Esquema.caracter,
  quebra : Esquema.caracter
]
def fonte = Dados.dinamico.v2.novo(esquema)

def fonteOcorrenciasDisciplinar =  Dados.pessoal.v2.ocorrenciasDisciplinar;

def dataInicial = parametros.dataInicial.valor
def dataFinal = parametros.dataFinal.valor
def funcionarios = parametros.funcionarios.selecionados.collect { Long.parseLong(it.toString()) }
def ordem = parametros.ordem.selecionado.valor.toString()

def filtro = Criterio.onde('id').naoEhNulo()

if (dataInicial) {
  filtro.e('dataOcorrencia').maiorOuIgualQue(dataInicial, [formatacao: "data", delimitador: "'"])
}
if (dataFinal) {
  filtro.e('dataOcorrencia').menorOuIgualQue(dataFinal, [formatacao: "data", delimitador: "'"])
}
/*if (funcionarios) {
filtro.e('funcionarios.id').contidoEm(funcionarios)
}*/

//imprimir ordem
//imprimir filtro

fonteOcorrenciasDisciplinar.busca(valorPadrao: false, criterio: filtro, ordenacao: ordem, campos: "ato(numeroOficial), funcionario(pessoa(id, nome, cpf, dataNascimento), id, tipo, numero, contrato), motivo(id, descricao), responsavel(pessoa(nome, cpf)), afastamento(tipoAfastamento(descricao), quantidade, matricula(codigoMatricula(numero, contrato, digitoVerificador), pessoa(nome))), id, dataOcorrencia, tipoOcorrenciaDisciplinar(descricao, id)")

.findAll { oc -> funcionarios ? funcionarios.contains(oc.funcionario.id) : true }
.each { ocorrencia ->
  Object registro = [
    codigo: ocorrencia.funcionario.numero ? getMatricula(ocorrencia.funcionario) : (ocorrencia.afastamento?.matricula?.codigoMatricula ? getMatricula(ocorrencia.afastamento.matricula.codigoMatricula) : ''),
    nome: ocorrencia.funcionario.pessoa ? ocorrencia.funcionario.pessoa.nome : (ocorrencia.afastamento?.matricula?.pessoa?.nome ?: ''),
    responsavel: ocorrencia.responsavel?.pessoa?.nome ?: '',
    tipo: getTipo(ocorrencia.tipoOcorrenciaDisciplinar?.descricao),
    diasSuspensao: ocorrencia.afastamento ? ocorrencia.afastamento.quantidade.toString() : '',
    afastamento: getDescricaoAfastamento(ocorrencia.afastamento),
    dataOcorrencia: Datas.formatar(ocorrencia.dataOcorrencia, 'dd/MM/yyyy'),
    descricao: ocorrencia?.motivo?.descricao ? "Motivo : " + ocorrencia?.motivo?.descricao : '',
    ato: ocorrencia?.ato?.numeroOficial ?: '',
    quebra: ordem.indexOf('funcionario.pessoa') >= 0 ? (ocorrencia.funcionario.pessoa ? ocorrencia.funcionario.pessoa.nome : (ocorrencia.afastamento?.matricula?.pessoa?.nome ?: '')) : getMatricula(ocorrencia.funcionario)
  ]
  fonte.inserirLinha(registro)
}


def getTipo(tipo){
  switch (tipo){
    case 'ELOGIO' : 
    return 'Elogio';
    break;
    case 'ADVERTENCIA' : 
    return 'Advertência';
    break;
    case 'SUSPENSAO' : 
    return 'Suspensão';
    break;
    default:
      return tipo
  }
}


def getDescricaoAfastamento(af){
  if ( ! af ) return '';
  return "Afastamento : $af.quantidade dia(s) em $af.tipoAfastamento.descricao"
}

def getMatricula(f){
  String m = f.numero;
  if ( f.contrato ) m.concat("/" + f.contrato)
  
  return m
}

retornar fonte