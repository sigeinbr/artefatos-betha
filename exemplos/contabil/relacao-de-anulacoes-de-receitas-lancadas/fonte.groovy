def utilitarios = Scripts.utilitarios_contabil_cloud.importar();
// Gera a definição da fonte de dados dinâmica
def esquema = [
    entidadeId: Esquema.caracter,
    entidadeNome: Esquema.caracter,
    idLancamentoReceita : Esquema.inteiro,
    idAnulacao : Esquema.inteiro,
    data: Esquema.data,
    numeroReceita: Esquema.caracter,
    numeroNaturezaReceita: Esquema.caracter,  
    descNaturezaReceita :   Esquema.caracter, 
    valorAnulacao: Esquema.numero,
    valorAnulacaoAnt: Esquema.numero,
    saldo: Esquema.numero,
    valor: Esquema.numero,   
    valorReceita: Esquema.numero,
    valorSaldoInicial : Esquema.numero,
    listaAssinaturas: Esquema.lista(
                        Esquema.objeto([
                                nome: Esquema.caracter,
                                cpf: Esquema.caracter,
                                funcao: Esquema.caracter,
                                complemento: Esquema.caracter
                        ]))
];

def fonte = Dados.dinamico.v2.novo(esquema)

// Organiza os parâmetros recebidos;
def p_entidadeId   = parametros.p_entidadeId.valor?:nulo;
def p_dataInicial  = parametros.p_dataInicial.valor?:nulo;  
def p_dataFinal  = parametros.p_dataFinal.valor?:nulo; 
if(p_dataInicial.ano != p_dataFinal.ano){
    suspender('[PARÂMETROS] - Os parâmetros de data inicial e data final devem estar no mesmo exercicio/ano !')
}
def p_exercicio = p_dataInicial.ano
p_dataInicial = p_dataInicial.format("yyyy-MM-dd");
p_dataFinal = p_dataFinal.format("yyyy-MM-dd");
def codigoAssinatura = parametros.assinatura?.valor?:null;
def listaAssinaturas = []

// // assinatura
// def listaAssinaturas = utilitarios.geraAssinatura(
//     codigoAssinatura: codigoAssinatura,
//     entidade : p_entidadeId
// )  // chama função utilitária que gera a assintura dos relatórios
// verifica se temos assintura no parâmetro

if(codigoAssinatura){
  criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $codigoAssinatura and entidade.id = $p_entidadeId" 
  // acessa fonte de assintura
  fonteAssinantes = Dados.contabilidade.v1.assinatura
  camposAssinantes = "assinante(nome, cpfFormatado, funcao, complemento)";
  ordenacaoAssinantes = "assinante.ordem asc";
  dadosAssinantes = fonteAssinantes.busca(campos: camposAssinantes,
                                        criterio: criteriosAssinantes,
                                        ordenacao: ordenacaoAssinantes );
  for(a in dadosAssinantes){ 
    listaAssinaturas << [ 
      nome: a.assinante.nome,
      cpf: a.assinante.cpfFormatado,
      funcao: a.assinante.funcao,
      complemento: a.assinante.complemento 
    ];
  } 
}


// Declaração de demais variáveis utilizadas na lógica
def mapaReceitas = [:];
def fonteReceitas = Dados.contabilidade.v1.anulacoes.lancamentosReceitas;// Lista os campos necessários no retorno da busca
def criteriosReceitasAnl = "anulacao.entidade.id in ($p_entidadeId) and anulacao.data >= $p_dataInicial and anulacao.data <= $p_dataFinal"; // Configuração dos filtros da busca 
imprimir("criteriosReceitas: $criteriosReceitasAnl")
def camposReceitas = "anulacao.entidade(id,nome),anulacao.exercicio.ano,"
camposReceitas += "anulacao(id,data,valor),lancamentoReceita.receita(id,numero),lancamentoReceita(id,valor),id,lancamentoReceita.receita.natureza(numero,descricao),lancamentoReceita.receita.metaFinanceira";
def ordenacaoReceitas = "anulacao.data asc";// Faz a ordenação do resultado da busca

def mapAnlAnteriores = [:]

def listReceitasIn = fonteReceitas.busca(campos: camposReceitas,criterio: criteriosReceitasAnl).collect{it -> it.lancamentoReceita.receita.id}
for(pag in listReceitasIn.collate(300)){
    // imprimir(pag) 
    def newCriterio = "lancamentoReceita.receita.id in (${pag.join(',')}) and anulacao.data < $p_dataInicial"
    for(it in fonteReceitas.busca(campos: camposReceitas,criterio: newCriterio)){
        // imprimir it 
        if(mapAnlAnteriores[it.lancamentoReceita.id]){
            mapAnlAnteriores[it.lancamentoReceita.id] << [ 
                anlAnteriores : mapAnlAnteriores[it.lancamentoReceita.id].anlAnteriores + it.anulacao.valor,
                saldoInicial : mapAnlAnteriores[it.lancamentoReceita.id].saldoInicial + it.anulacao.valor
            ]
        }else{
            mapAnlAnteriores[it.lancamentoReceita.id] = [
                saldoInicial : it.anulacao.valor,
                anlAnteriores : it.anulacao.valor,
                vlReceitaLancamento : it.lancamentoReceita.valor,
                vlReceitaOrcamentaria : it.lancamentoReceita.receita.metaFinanceira
            ]
        }
    }
}

// Realiza a busca propriamente dita nos balancetes de receitas
//bReceitas = fonteReceitas.busca(criterio: criteriosReceitasAnl,campos: camposReceitas,ordenacao: ordenacaoReceitas);
fonteReceitas = fonteReceitas.busca(campos: camposReceitas,criterio: criteriosReceitasAnl);
// Loop dos dados retornados
for(bReceitas in  fonteReceitas){ 
//   imprimir "bReceitas: $bReceitas"
    //Organiza variáveis e trata resultados
    exercicio       = bReceitas.anulacao.exercicio.ano
    entidadeId      = bReceitas.anulacao.entidade.id?:"";
    entidadeNome    = bReceitas.anulacao.entidade.nome?:"";
    //numeroReceita   = bReceitas.lancamentoReceita.receita.numero?:"";
    data            = bReceitas.anulacao.data;
    // data = bReceitas
    valorAnulacao   = bReceitas.anulacao.valor?:0.0;
    valor           = bReceitas.lancamentoReceita.valor?:0.0;
    vlAnulacoesAnt  = 0.00;
    vlSaldoInicial  = 0.00;
    if(mapAnlAnteriores[bReceitas.lancamentoReceita.id]){
        vlAnulacoesAnt = mapAnlAnteriores[bReceitas.lancamentoReceita.id].anlAnteriores
        vlSaldoInicial = mapAnlAnteriores[bReceitas.lancamentoReceita.id].saldoInicial
        mapAnlAnteriores[bReceitas.lancamentoReceita.id] << [  // atualiza tambem o valor das anteriores
            anlAnteriores : mapAnlAnteriores[bReceitas.lancamentoReceita.id].anlAnteriores + valorAnulacao
        ]
    }else{
        mapAnlAnteriores[bReceitas.lancamentoReceita.id] = [  // atualiza tambem o valor das anteriores
            anlAnteriores : valorAnulacao
        ]
    }

    grupo = [
        entidadeId: bReceitas.anulacao.entidade.id,
        entidadeNome: entidadeNome,
        idLancamentoReceita : bReceitas.lancamentoReceita.id,
        idAnulacao : bReceitas.anulacao.id,
        numeroReceita: String.valueOf(bReceitas.lancamentoReceita.receita.numero)?:"",
        numeroNaturezaReceita: bReceitas.lancamentoReceita.receita.natureza.numero,
        descNaturezaReceita: bReceitas.lancamentoReceita.receita.natureza.descricao,
        data: data
    ];
  
  if(mapaReceitas[grupo]) {
    mapaReceitas[grupo] << [
      valorAnulacao: mapaReceitas[grupo].valorAnulacao + valorAnulacao
    ];
  } else {
    mapaReceitas[grupo] = [  
        valorAnulacao: valorAnulacao,
        valor: valor,
        saldo : (valor - (valorAnulacao + vlAnulacoesAnt)),
        valorAnulacaoAnt : vlAnulacoesAnt,
        valorSaldoInicial : vlSaldoInicial,
        valorReceita : bReceitas.lancamentoReceita.receita.metaFinanceira
    ]
  }
}
if(p_exercicio != ""){
    configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);// começar pegando as configurações do cloud
    idNaturezaReceita = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_RECEITA"};// pegando os ids das configurações do exercicio retornada pelo componente anterior
    mascaraNaturezaReceita = utilitarios.formatacaoMascara(idNaturezaReceita);// pegando as formatações das mascaras de configurações do sistema
}

for(map in mapaReceitas){
    def line = [
        entidadeId: map.key.entidadeId,
        entidadeNome: map.key.entidadeNome,
        idLancamentoReceita : map.key.idLancamentoReceita,
        idAnulacao : map.key.idAnulacao,
        data: map.key.data,
        numeroReceita: map.key.numeroReceita,
        numeroNaturezaReceita: utilitarios.formatarCampo(mascaraNaturezaReceita,map.key.numeroNaturezaReceita),
        descNaturezaReceita: map.key.descNaturezaReceita,
        valorAnulacao: map.value.valorAnulacao,
        valor: map.value.valor,
        saldo : map.value.saldo,
        valorAnulacaoAnt : map.value.valorAnulacaoAnt,
        valorReceita : map.value.valorReceita,
        valorSaldoInicial : map.value.valorSaldoInicial,
        listaAssinaturas: listaAssinaturas
    ]
    imprimir line
    fonte.inserirLinha(line);
}

retornar fonte;