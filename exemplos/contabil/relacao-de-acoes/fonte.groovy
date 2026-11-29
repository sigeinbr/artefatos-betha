utilitarios = importar "utilitarios_contabil_cloud";
siaficIdentificacao = utilitarios.siaficIdentificacao();

def getDexPara = { tipo ->
    tipoFormatado = tipo;
    switch(tipo) {
        case 'OPERACAO_ESPECIAL': 
        	tipoFormatado = 'Operação Especial';
        break;
        case 'PROJETO': 
        	tipoFormatado = 'Projeto';
        break;
        case 'ATIVIDADE': 
        	tipoFormatado = 'Atividade';
        break;
        case 'RESERVA_CONTINGENCIA': 
        	tipoFormatado = 'Reserva de Contingência';
        break;
    }
    return tipoFormatado
}

// FUNCAO RESPONSAVEL POR GERAR AS COLUNAS ADICIONAIS, CONFORME SELECAO DO USUÁRIO
def setAgrupamentos = { grupo, dados ->
    aux = [
        grupo1: null,
        descGrupo1: null,
        grupo2: null,
        descGrupo2: null,
    ]
    
    getValor = { a, b ->
        log = []
        switch(a){
            case "T": log = [ valor: b.tipo, grupo: ("Tipo") ]; break; 
            case "F": log = [ valor: b.finalidade, grupo: ("Finalidade") ]; break;
        }
        return log
    }

    grupo.eachWithIndex{ k, v ->
        valores = getValor(k,dados)
        posicao = (v+1);
        aux["grupo$posicao"] = valores.grupo
        aux["descGrupo$posicao"] = valores.valor
    }

    return aux
}


esquema = [
    grupo1: Esquema.caracter,
    descGrupo1: Esquema.caracter,
    grupo2: Esquema.caracter,
    descGrupo2: Esquema.caracter,
    numero: Esquema.caracter,
    descricao: Esquema.caracter,
    listaAssinaturas: Esquema.lista(Esquema.objeto([
                nome: Esquema.caracter,
                cpf: Esquema.caracter,
                funcao: Esquema.caracter,
                complemento: Esquema.caracter ])),
    siaficIdentificacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);
fonteAcoes = Dados.contabilidade.v1.acoes;

p_ppa  = parametros.p_ppa.selecionado?.valor?:nulo;
p_tipo = parametros.p_ppa.selecionado?.valor?:nulo;
p_colunas = parametros.p_colunas.selecionados?.valor?:nulo;
p_assinatura  = parametros.p_assinatura.valor?:nulo;
p_nivelAcao = (parametros.p_nivelAcao.valor?:null != null) ? Integer.valueOf(parametros.p_nivelAcao.valor) : null
p_conteudo_acao = parametros?.p_conteudo_acao?.selecionados?.valor?:[]

filtroAcoes = "ppa.id = $p_ppa"

if(p_conteudo_acao.size() > 0 && p_nivelAcao == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do ação, é necessário selecionar um nível!")
}

def filtroListAcao = [];
def idConfigAcao = Dados.contabilidade.v1.acoes.busca(criterio: "ppa.id = $p_ppa", campos: "configuracaoAcao(id)", primeiro : true)?.configuracaoAcao?.id?:null
def niveisAcoes = []
if(p_conteudo_acao.size() > 0){
  if(idConfigAcao == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de ação valida!")
  }
  niveisAcoes = Dados.contabilidade.v1.niveisConfiguracoesAcoes.busca(
    campos: "nivel, descricao, digitos",
    criterio : "configuracaoAcao.id = $idConfigAcao"
  ).collect{it}.sort{it.nivel}
  for(it in p_conteudo_acao){
    if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
      suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível ação' aceita somente números! \nConteúdo com erro : ${it}")
    }
  }
  def qtdAnt = (niveisAcoes.findAll{it.nivel < p_nivelAcao}.size() > 0) ? niveisAcoes.findAll{it.nivel < p_nivelAcao}.digitos.sum() : 0
  def nvAcao = niveisAcoes.find{it.nivel == p_nivelAcao}
  for(it in p_conteudo_acao){
    def aux = nvAcao.digitos - "$it".tamanho()
    if(aux < 0){
      suspender("\n[ERRO] O conteúdo do nível do ação informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvAcao.nivel}-${nvAcao.descricao}' aceita no máximo ${nvAcao.digitos} caracteres, \nconteúdo informado ${it}!")
    }
    filtroListAcao.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
  }
  
  filtroAcoes += " and (${filtroListAcao.collect{"${it}"}.join(' or ')})"
}

listaAcoes = [];

imprimir filtroAcoes

dadosAcoes = fonteAcoes.busca(criterio: filtroAcoes,campos: "numero, descricao, finalidade, tipo")

for (itemAcoes in dadosAcoes) { 
    
    listaAcoes << [
        numero: (itemAcoes.numero.esquerda(1) + "." + itemAcoes.numero.direita(3)),
        tipo: getDexPara(itemAcoes.tipo),
        descricao: itemAcoes.descricao,
        finalidade: itemAcoes.finalidade
    ];

}

def newListDatabase = []
for(ln in listaAcoes){
    linha = setAgrupamentos(p_colunas,ln)
    linha += ln
    newListDatabase << linha
}

imprimir "newListDatabase: $newListDatabase"

/*ASSINATURAS*/
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(p_assinatura)
/* FIM DAS ASSINATURAS */

for(it in newListDatabase){
    fonte.inserirLinha([
    grupo1: it.grupo1,
    descGrupo1: it.descGrupo1,
    grupo2: it.grupo2,
    descGrupo2: it.descGrupo2,
    numero: it.numero,
    descricao: it.descricao,
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao
    ]);
}

retornar fonte;