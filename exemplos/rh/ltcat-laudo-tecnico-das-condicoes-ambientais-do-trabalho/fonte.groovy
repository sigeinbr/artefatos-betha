fonteEntidade       = Dados.pessoal.v2.entidade;
fonteMatriculas     = Dados.pessoal.v2.matriculas;
fonteGHE            = Dados.rh.v1.grupoExposicao;
fonteProfissional   = Dados.rh.v1.profissional;

dataBase = parametros.vigencia.valor ? parametros.vigencia.valor : Datas.hoje();
dataVigencia = dataBase.formatar("yyyy-MM-dd'T00:00:00'");

isPrefeitura = parametros.isPrefeitura.selecionado.valor == "SIM" ? true : false;
valorCNAE = isPrefeitura ? "8411-6/00" : (parametros.CNAE.valor ?: "");

if (!isPrefeitura && (!valorCNAE || valorCNAE.size() <= 1)){
    valorCnae = ""
}

esquema = [
    nomeEntidade: Esquema.caracter,
    cnpjEntidade: Esquema.caracter,
    cnaeEntidade: Esquema.caracter,
    enderecoEntidade: Esquema.caracter,
    cepEntidade: Esquema.caracter,
    bairroEntidade: Esquema.caracter,
    cidadeEntidade: Esquema.caracter,
    ufEntidade: Esquema.caracter,
    telefoneEntidade: Esquema.caracter,
    emailEntidade: Esquema.caracter,
    tipoEntidade: Esquema.caracter,
    porteEntidade: Esquema.caracter,
    
    qtdTotalServidores: Esquema.inteiro, 
    qtdHomens: Esquema.inteiro,
    qtdMulheres: Esquema.inteiro,

    nomeResponsavel: Esquema.caracter,
    cargoResponsavel: Esquema.caracter,
    telefoneResponsavel: Esquema.caracter,
    emailResponsavel: Esquema.caracter,
    
    contatoNome: Esquema.caracter,
    contatoCargo: Esquema.caracter,
    contatoTelefone: Esquema.caracter,
    contatoEmail: Esquema.caracter,

    introducaoLTCAT: Esquema.caracter,
    baseLegalLTCAT: Esquema.caracter,
    conclusaoLTCAT: Esquema.caracter,

    listaGHE: Esquema.lista(Esquema.objeto([
        nomeGHE: Esquema.caracter,
        descricaoGHE: Esquema.caracter,
        cargosGHE: Esquema.caracter,
        riscosResumo: Esquema.caracter 
    ])),

    listaMetodologias: Esquema.lista(Esquema.objeto([
        gruposGHE: Esquema.caracter,
        tipoRisco: Esquema.caracter,
        nomeRisco: Esquema.caracter,
        tecnicaMedicao: Esquema.caracter,
        fonteGeradora: Esquema.caracter,
        viaTransmissao: Esquema.caracter,
       	avaliacao: Esquema.caracter,
        unidade: Esquema.caracter,
        intensidade: Esquema.caracter,
        tipoAvaliacao: Esquema.caracter,
        observacaoRisco: Esquema.caracter
    ])),

    listaRiscos: Esquema.lista(Esquema.objeto([
        nomeGHE: Esquema.caracter,
        tipoRisco: Esquema.caracter,
        nomeRisco: Esquema.caracter,
        tipoAvaliacao: Esquema.caracter,
        avaliacao: Esquema.caracter,
        unidade: Esquema.caracter,
        intensidade: Esquema.caracter,
        tecnicaMedicao: Esquema.caracter,
        fonteGeradora: Esquema.caracter,
        viaTransmissao: Esquema.caracter,
        observacaoRisco: Esquema.caracter,
        probabilidadeRisco: Esquema.caracter,
        efeitoRisco: Esquema.caracter,
        grauRisco: Esquema.caracter,
        nivelRisco: Esquema.caracter,
        classificacaoRisco: Esquema.caracter,
        isPericuloso: Esquema.caracter,
        isInsalubre: Esquema.caracter,
        tempoExposicao: Esquema.caracter,
        observacaoVazia: Esquema.caracter
    ])),

    listaMedidas: Esquema.lista(Esquema.objeto([
        nomeGHE: Esquema.caracter,
        tipoRisco: Esquema.caracter,
        nomeRisco: Esquema.caracter,
        tipoMedidaControle: Esquema.caracter,
        descricaoEPI: Esquema.caracter,
        obsMedidaControle: Esquema.caracter,
        procedimentoMedico: Esquema.caracter
    ])),
    
    listaResponsaveis: Esquema.lista(Esquema.objeto([
        nomeProfissional: Esquema.caracter,
        profissao: Esquema.caracter,
        registroConselho: Esquema.caracter,
        ghesAssociados: Esquema.caracter
    ]))
]

fonte = Dados.dinamico.v2.novo(esquema);

dadosEntidade = fonteEntidade.buscaEntidade(primeiro: true, campos: "id, nome, cnpj, endereco(logradouro(municipio(nome, estado(sigla)), descricao), bairro(nome), cep, numero), telefone(telefonePrincipal), email(emailPrincipal), nomeResponsavel, cpfResponsavel, telefoneResponsavel, emailResponsavel, tipoEntidade");

if (!dadosEntidade) return fonte;

def montarEndereco(pEndereco) {
    if (!pEndereco) return "";
    def end = "";
    if (pEndereco.logradouro?.tipoLogradouro?.descricao) end += pEndereco.logradouro.tipoLogradouro.descricao + ' ';
    if (pEndereco.logradouro?.descricao) end += pEndereco.logradouro.descricao;
    if (pEndereco.numero) end += ', N° ' + pEndereco.numero;
    return end;
};
def formataTelefone(v) { if (!v) return ''; v = v.toString(); return v.length() > 10 ? "(${v.substring(0,2)}) ${v.substring(2,7)}-${v.substring(7)}" : v; }
def formataCNPJ(v) { if (!v) return ''; v = v.toString(); return "${v.substring(0,2)}.${v.substring(2,5)}.${v.substring(5,8)}/${v.substring(8,12)}-${v.substring(12)}"; }
def formataCep(v) { if (!v) return ''; v = v.toString(); return "${v.substring(0,5)}-${v.substring(5)}"; }
def getPorteEntidade(t) { if (t <= 20) return "Micro"; if (t <= 100) return "Pequeno"; if (t <= 500) return "Médio"; return "Grande"; }

endCompleto = montarEndereco(dadosEntidade.endereco);
telEntidade = formataTelefone(dadosEntidade.telefone?.telefonePrincipal);
emailEntidade = dadosEntidade.email?.emailPrincipal; 
descPorte = "Não Identificado";
totalGeral = 0; totalHomens = 0; totalMulheres = 0;

situacoes = ["TRABALHANDO", "APOSENTADO", "PENSIONISTA", "EM_SERVICO", "FERIAS", "AFASTADO", "FALTA", "CEDIDO", "SUSPENSO", "BENEFICIO_SUSPENSO"];
criterioGeral = Criterio.onde('situacao').contidoEm(situacoes, [delimitador: "'"]).e('tipo').igual('FUNCIONARIO');
criterioHomens = Criterio.onde('pessoa.sexo').igual('MASCULINO').e('situacao').contidoEm(situacoes, [delimitador: "'"]).e('tipo').igual('FUNCIONARIO');
criterioMulheres = Criterio.onde('pessoa.sexo').igual('FEMININO').e('situacao').contidoEm(situacoes, [delimitador: "'"]).e('tipo').igual('FUNCIONARIO');

totalGeral = fonteMatriculas.busca(criterio:criterioGeral).size();
totalHomens = fonteMatriculas.busca(criterio:criterioHomens).size();
totalMulheres = fonteMatriculas.busca(criterio:criterioMulheres).size();
descPorte = getPorteEntidade(totalGeral);

if (dadosEntidade.nomeResponsavel && dadosEntidade.cpfResponsavel) {
    try {
        def matriculaResp = fonteMatriculas.busca(criterio: "pessoa.cpf = '${dadosEntidade.cpfResponsavel}' and "+criterioGeral, primeiro: true);
        cargoResponsavelDesc = matriculaResp.funcionario.cargo.descricao;
    } catch (e) {}
}

def ghesList = []
def riscosList = []
def medidasList = []
def metodologiaMap = [:] 
def mapResponsaveis = [:] 
criterioGHE = "inicioVigencia >= '${dataVigencia}'";
listaGHEsBusca = fonteGHE.busca(criterio: criterioGHE);

if (listaGHEsBusca) {
    listaGHEsBusca.each { ghe ->
        def cargosColecao = ghe.riscosAmbientais.cargos?.collect { it.cargo?.descricao };
        def listaCargosTexto = cargosColecao ? cargosColecao?.flatten().join(", ") : "Não informado"
        
        if (ghe.responsavel) {
             def respId = ghe.responsavel.id;
             if (!mapResponsaveis.containsKey(respId)) {
                filtroProfissional = "id in (${respId})"    
                dadosProfissional = fonteProfissional.busca(criterio: filtroProfissional, primeiro: true)
                
                mapResponsaveis[respId] = [
                    nome: ghe.responsavel.nome,
                    profissao: dadosProfissional?.profissao ?: "Não informada",
                    registro: dadosProfissional?.numeroConselho ?: "Não informado",
                    ghes: [ghe.descricao]
                ]
             } else {
                 if (!mapResponsaveis[respId].ghes.contains(ghe.descricao)) {
                     mapResponsaveis[respId].ghes.add(ghe.descricao)
                 }
             }
        }

        def riscosNomes = ghe.riscosAmbientais?.collect { it.fatorRisco?.descricao }?.join(", ") ?: "Sem riscos";
        
        ghesList.add([
            nomeGHE: ghe.descricao,
            descricaoGHE: ghe.descricao,
            cargosGHE: listaCargosTexto ?: "Não informado" ,
            riscosResumo: riscosNomes
        ])

        if (ghe.riscosAmbientais) {
            ghe.riscosAmbientais.each { risco ->
                
                def keyMetod = "${risco.fatorRisco?.tipoFator}|${risco.fatorRisco?.descricao}|${risco.tecnicaMedicao}|${risco.fontesGeradoras}|${risco.viasTransmissao}|${risco.tipoAvaliacaoRisco}|${risco.observacao}"
                
                if (!metodologiaMap.containsKey(keyMetod)) {
                    metodologiaMap[keyMetod] = [
                        ghes: [ghe.descricao],
                        tipoRisco: risco.fatorRisco?.tipoFator,
                        nomeRisco: risco.fatorRisco?.descricao,
                        tecnicaMedicao: risco.tecnicaMedicao,
                        fonteGeradora: risco.fontesGeradoras,
                        viaTransmissao: risco.viasTransmissao,
                      	intensidade: risco.intensidade,
                      	unidade: risco.unidade,
                      	avaliacao: risco.avaliacao,
                        tipoAvaliacao: risco.tipoAvaliacaoRisco,
                        observacaoRisco: risco.observacao
                    ]
                } else {
                    if (!metodologiaMap[keyMetod].ghes.contains(ghe.descricao)) {
                        metodologiaMap[keyMetod].ghes.add(ghe.descricao)
                    }
                }

                riscosList.add([
                    nomeGHE: ghe.descricao,
                    tipoRisco: risco.fatorRisco?.tipoFator,
                    nomeRisco: risco.fatorRisco?.descricao,
                    tipoAvaliacao: risco.tipoAvaliacaoRisco,
                    avaliacao: risco.avaliacao,
                    unidade: risco.unidade,
                    intensidade: risco.intensidade,
                    tecnicaMedicao: risco.tecnicaMedicao,
                    fonteGeradora: risco.fontesGeradoras,
                    viaTransmissao: risco.viasTransmissao,
                    observacaoRisco: risco.observacao,
                    probabilidadeRisco: risco.probabilidadeRisco,
                    efeitoRisco: risco.efeitoRisco,
                    grauRisco: risco.grauRisco,
                    nivelRisco: risco.nivelRisco,
                    classificacaoRisco: risco.classificacaoRisco,
                    isPericuloso: risco.periculosidade ? "Sim" : "Não",
                    isInsalubre: risco.insalubridade ? "Sim" : "Não",
                    tempoExposicao: risco.exposicao,
                    observacaoVazia: ""
                ])

                if (risco.medidasControle) {
                    risco.medidasControle.each { medida ->
                        medidasList.add([
                            nomeGHE: ghe.descricao,
                            tipoRisco: risco.fatorRisco?.tipoFator,
                            nomeRisco: risco.fatorRisco?.descricao,
                            tipoMedidaControle: medida.tipoEquipamento,
                            descricaoEPI: medida.equipamentoProtecao ? medida.equipamentoProtecao.descricao : (medida.descricao ?: ""),
                            obsMedidaControle: medida.observacao,
                        ])
                    }
                }
            }
        }
    }
}

def listaMetodologiasFinal = []
metodologiaMap.each { key, val ->
    listaMetodologiasFinal.add([
        gruposGHE: val.ghes.join(", "), 
        tipoRisco: val.tipoRisco,
        nomeRisco: val.nomeRisco,
        tecnicaMedicao: val.tecnicaMedicao,
        fonteGeradora: val.fonteGeradora,
        viaTransmissao: val.viaTransmissao,
      	avaliacao: val.avaliacao,
        tipoAvaliacao: val.tipoAvaliacao,
      	unidade: val.unidade,
      	intensidade: val.intensidade,
        observacaoRisco: val.observacaoRisco
    ])
}

def listaResponsaveisFinal = []
mapResponsaveis.each { key, val ->
    listaResponsaveisFinal.add([
        nomeProfissional: val.nome,
        profissao: val.profissao,
        registroConselho: val.registro,
        ghesAssociados: val.ghes.join(', ')
    ])
}

fonte.inserirLinha(
    nomeEntidade: dadosEntidade.nome,
    cnpjEntidade: formataCNPJ(dadosEntidade.cnpj),
    cnaeEntidade: valorCNAE,
    enderecoEntidade: endCompleto,
    cepEntidade: formataCep(dadosEntidade.endereco?.cep),
    bairroEntidade: dadosEntidade.endereco?.bairro?.nome,
    cidadeEntidade: dadosEntidade.endereco?.logradouro?.municipio?.nome,
    ufEntidade: dadosEntidade.endereco?.logradouro?.municipio?.estado?.sigla,
    telefoneEntidade: telEntidade,
    emailEntidade: emailEntidade,
    tipoEntidade: dadosEntidade.tipoEntidade,
    porteEntidade: descPorte,
    
    qtdTotalServidores: (Long)totalGeral,
    qtdHomens: (Long)totalHomens,
    qtdMulheres: (Long)totalMulheres,

    nomeResponsavel: dadosEntidade.nomeResponsavel,
    cargoResponsavel: cargoResponsavelDesc,
    telefoneResponsavel: formataTelefone(dadosEntidade.telefoneResponsavel),
    emailResponsavel: dadosEntidade.emailResponsavel,
    
    contatoNome: "",
    contatoCargo: "",
    contatoTelefone: telEntidade,
    contatoEmail: emailEntidade,
    
    introducaoLTCAT: "Insira aqui a introdução ao LTCAT",
    baseLegalLTCAT: "Insira aqui a base legal do LTCAT",
    conclusaoLTCAT: "Insira aqui conclusão ao LTCAT",

    listaGHE: ghesList,
    listaMetodologias: listaMetodologiasFinal,
    listaRiscos: riscosList,
    listaMedidas: medidasList,
    listaResponsaveis: listaResponsaveisFinal
)

return fonte;