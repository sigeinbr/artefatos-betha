utilitarios = importar "utilitarios_contabil_cloud";
siaficIdentificacao = utilitarios.siaficIdentificacao();

// FUNCAO RESPONSAVEL POR GERAR AS COLUNAS ADICIONAIS, CONFORME SELECAO DO USUÁRIO
def setAgrupamentos = { grupo, dados ->
    aux = [
        grupo1: null,
        descGrupo1: null,
        grupo2: null,
        descGrupo2: null,
        grupo3: null,
        descGrupo3: null,
        grupo4: null,
        descGrupo4: null
    ]
    
    getValor = { a, b ->
        log = []
        switch(a){
            case "P": log = [ valor: b.publicoAlvo, grupo: ("Público-alvo") ]; break;
            case "O": log = [ valor: b.objetivos, grupo: ("Objetivos") ]; break;
            case "J": log = [ valor: b.justificativa, grupo: ("Justificativa") ]; break;
            case "D": log = [ valor: b.diretrizes, grupo: ("Diretrizes") ]; break;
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
    grupo3: Esquema.caracter,
    descGrupo3: Esquema.caracter,
    grupo4: Esquema.caracter,
    descGrupo4: Esquema.caracter,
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

p_ppa         = parametros.p_ppa.selecionado?.valor?:nulo;
p_colunas      = parametros.p_colunas.selecionados?.valor?:nulo;
p_assinatura  = parametros.p_assinatura.selecionado?.valor?:nulo;

listaProgramas = [];

fonteProgramas = Dados.contabilidade.v1.programas;

filtroProgramas = "ppa.id = $p_ppa"

dadosProgramas = fonteProgramas.busca(criterio: filtroProgramas,campos: "numero, descricao, publicoAlvo, objetivos, justificativa, diretrizes")

for (itemProgramas in dadosProgramas) { 
    
    listaProgramas << [
        numero: String.format("%04d",itemProgramas.numero),
        descricao: itemProgramas.descricao,
        publicoAlvo: itemProgramas.publicoAlvo,
        objetivos: itemProgramas.objetivos,
        justificativa: itemProgramas.justificativa,
        diretrizes: itemProgramas.diretrizes
    ];

}

def newListDatabase = []
for(ln in listaProgramas){
    linha = setAgrupamentos(p_colunas,ln)
    linha += ln
    newListDatabase << linha
}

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
    grupo3: it.grupo3,
    descGrupo3: it.descGrupo3,
    grupo4: it.grupo4,
    descGrupo4: it.descGrupo4,
    numero: it.numero,
    descricao: it.descricao,
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao
    ]);
}

retornar fonte;