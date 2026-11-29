/* 
INSTRUÇÕES: 
 - Utilizar arquivo CSV(encoding UTF8)
 - Retirar . da coluna de máscara
 - Substituir – por -
 - Delimitador de campo: |
 - Delimitador de aspas: '
 - Reabrir o csv pelo LibreOffice e salvar para retirar os ' desnecessários
 - pelo LibreOffice, remova a coluna N
 - na célula N1 adicione a fórmula =SE(DIREITA(A2;8)="00000000";1;SE(DIREITA(A2;7)="0000000";2;SE(DIREITA(A2;6)="000000";3;SE(DIREITA(A2;5)="00000";4;SE(DIREITA(A2;4)="0000";5;SE(DIREITA(A2;2)="00";6;7))))))
 ---- depois aperte no quadradrinho do canto da célula N1 para que a fórmula se replique nas linhas de baixo
 - Tratar espaços duplos/quebras de linha(\n) no csv através do notepad++
*/

/* Declaração e recebimento de parâmetros */
p_arquivo = parametros.arquivo.valor;
p_exercicio = parametros.exercicio.valor;
//p_authorization = parametros.authorization.valor;
p_ConfigPlanoContas = parametros.planoContas.valor;
p_nivel = parametros.nivel.valor
tentar{
  arquivo = Arquivo.ler(p_arquivo, 'csv', [delimitador: ~/\'/]);
} tratar{
  suspender("Formato inválido para o tipo de arquivo(SUPORTADO: CSV UTF8)");
}

/* Declaração de Variáveis*/
mapaContas = [:];
//url = "https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api/contas-contabeis/";
url = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/contas-contabeis"
dados = [];
mapaArquivo = [:];
listaIncluir = [];
listaEncerradas = [];
listaAlteradas = [];

/*Faz a leitura das contas presente no sistema*/
fonteContaContabil = Dados.contabilidade.v1.contaContabil;
dadosContaContabil = fonteContaContabil.busca(criterio: "configuracao.id = $p_ConfigPlanoContas", campos:"id, mascara, descricao, tipo, nivel, dataVigenciaInicial, dataVigenciaFinal, funcao")

percorrer (dadosContaContabil) { ct ->
  dataFinal = ct.dataVigenciaFinal?:nulo
  dataFinal = dataFinal?dataFinal.formatar('yyyy-MM-dd'):nulo
  
  mapaContas[[mascara: ct.mascara]] = [
    id: ct.id,
    descricao: ct.descricao.removeEspacos,
    tipo: ct.tipo,
    funcao: ct.funcao.removeEspacos,
    dataVigenciaInicial: ct.dataVigenciaInicial.formatar('yyyy-MM-dd')
  ];
}
/* Função para copiar o plano temporariamente para testes
planoContasDestino = 3201;
mapaContas.each{ k,v ->
dados = [
idIntegracao: "1",
content: [
configuracao: [id: planoContasDestino],
mascara: k.mascara,
descricao: v.descricao,
tipo: v.tipo,
funcao: v.funcao?:" ",
dataVigenciaInicial: v.dataVigenciaInicial
]
];
requisicao = Http.servico(url);
requisicao = requisicao.chaveIntegracao(Variavel.chaveIntegracao)//.cabecalho('Authorization', p_authorization);
resposta = requisicao.POST(dados, Http.JSON);
resposta.imprimir();
}
suspender("Executando o script apenas para cópia");
*/

/* Faz a leitura do arquivo */
percorrer(enquanto: { arquivo.contemProximaLinha() }){
  linha = arquivo.lerLinha().expressao(~/\|/).dividir();
  
  mapaArquivo[[mascara: linha[0]+"0000000000"]] = [
    descricao: linha[1].removeEspacos,
    tipo: linha[6]=='Superior'?'SINTETICO':'ANALITICO',
    funcao: linha[2].removeEspacos,
    nivel: linha[13].removeEspacos
  ];
}

/*Percorre o mapa de arquivos para encontrar as contas que serão incluídas e/ou alteradas*/
mapaArquivo.each{ k,v ->
  contaSistema = mapaContas[[mascara: k.mascara]];
  se(contaSistema){
    //Verifica se existe a conta no sistema e se sim, verifica se alguma informação foi alterada(caracteres indevidos atrapalham(– no lugar de -))
    se(contaSistema.descricao!= v.descricao || contaSistema.funcao!= v.funcao|| contaSistema.tipo!= v.tipo){
      listaAlteradas << [
        id: contaSistema.id,
        mascara: k.mascara,
        descricao: v.descricao,
        tipo: v.tipo,
        funcao: v.funcao,
        dataVigenciaInicial: contaSistema.dataVigenciaInicial
      ];
    }
  }senao{
    //Se não, inclui na lista de POST
    listaIncluir << [
      mascara: k.mascara,
      descricao: v.descricao,
      tipo: v.tipo,
      funcao: v.funcao,
      nivel: v.nivel
    ];
  }
}

/* Percorre a fonte de contas para ver quais devem ser encerradas*/
mapaContas.each{k,v ->
  se(!(mapaArquivo[[mascara:k.mascara]]?:false)){
    listaEncerradas << [
      id: v.id,
      mascara: k.mascara,
      descricao: v.descricao,
      tipo: v.tipo,
      funcao: v.funcao,
      dataVigenciaInicial: v.dataVigenciaInicial
      
    ]
  }
}

/* Percorre a lista de contas a serem incluídas e faz a requisição*/
imprimir "Lista de inclusões: ${listaIncluir.size()}";
percorrer(listaIncluir.findAll{it.nivel == p_nivel.toString()}.collate(50)){ incLote ->  
  index = 0
  
  listaIncluirEnvio = incLote.collect{
    index++;
    return [
      idIntegracao: "$index",
      content: [
        configuracao: [id: p_ConfigPlanoContas],
        mascara: it.mascara,
        descricao: it.descricao,
        tipo: it.tipo,
        funcao: it.funcao,
        dataVigenciaInicial: Datas.data(p_exercicio, 1, 1).formatar("yyyy-MM-dd")
      ]
    ]}
  
  /*dados = [[
    idIntegracao: "1",
    content: [
      configuracao: [id: p_ConfigPlanoContas],
      mascara: inc.mascara,
      descricao: inc.descricao,
      tipo: inc.tipo,
      funcao: inc.funcao,
      dataVigenciaInicial: Datas.data(p_exercicio, 1, 1).formatar("yyyy-MM-dd")
    ]
  ]];*/
  
  imprimir "inclusão: ${JSON.escrever(listaIncluirEnvio)}"
  requisicao = Http.servico(url);
  requisicao = requisicao.chaveIntegracao(Variavel.BTH_CONTABIL_CHAVE)//.cabecalho('Authorization', p_authorization);
  resposta = requisicao.POST(JSON.escrever(listaIncluirEnvio), Http.JSON);
  resposta.imprimir();
}
imprimir "Inclusões concluídas";

/* Percorre a lista de contas a serem atualizadas e faz a requisição*/
imprimir "Lista de alterações: ${listaAlteradas.size()}";
percorrer(listaAlteradas){ alt ->
  imprimir "dado: "+alt
  se(alt.tipo=='ANALITICO' && mapaContas[[mascara: alt.mascara]].tipo == 'SINTETICO'){
    //Caso seja uma troca de tipo sintetico para analitico, encerra a conta atual
    imprimir "troca de tipo para analitico -> $alt.mascara será encerrada e re-inserida";
    dados = [
      idIntegracao: "1",
      idGerado: [id: alt.id],
      content: [
        configuracao: [id: p_ConfigPlanoContas],
        mascara: alt.mascara,
        descricao: alt.descricao,
        tipo: 'SINTETICO',
        funcao: alt.funcao,
        dataVigenciaInicial: alt.dataVigenciaInicial,
        dataVigenciaFinal: ""
      ]
    ];
    /*imprimir dados;
    requisicao = Http.servico(url);
    requisicao = requisicao.chaveIntegracao(Variavel.chaveIntegracao)//.cabecalho('Authorization', p_authorization);
    resposta = requisicao.PUT(dados, Http.JSON);
    resposta.imprimir();
    imprimir "";*/
    //Após encerrar a conta atual, insere uma nova
    dados = [
      idIntegracao: "1",
      content: [
        configuracao: [id: p_ConfigPlanoContas],
        mascara: alt.mascara,
        descricao: alt.descricao,
        tipo: alt.tipo,
        funcao: alt.funcao,
        dataVigenciaInicial: Datas.data(p_exercicio, 1, 1).formatar("yyyy-MM-dd")
      ]
    ];
    //imprimir "alteração: ${JSON.escrever(dados)}"
    /*requisicao = Http.servico(url);
    requisicao = requisicao.chaveIntegracao(Variavel.chaveIntegracao)//.cabecalho('Authorization', p_authorization);
    resposta = requisicao.POST(dados, Http.JSON);
    resposta.imprimir();
    imprimir "";*/
  }senao{//Nas demais, apenas executa as alterações
    dadosPUT = [
      idIntegracao: "1",
      idGerado: [id: alt.id],
      content: [
        configuracao: [id: p_ConfigPlanoContas],
        mascara: alt.mascara,
        descricao: alt.descricao,
        tipo: alt.tipo,
        funcao: alt.funcao,
        dataVigenciaInicial: alt.dataVigenciaInicial,
        dataVigenciaFinal: Datas.data(p_exercicio,12,31).formatar('yyyy-MM-dd')
      ]
    ];
    /*requisicao = Http.servico(url);
    requisicao = requisicao.chaveIntegracao(Variavel.chaveIntegracao)//.cabecalho('Authorization', p_authorization);
    resposta = requisicao.PUT(dados, Http.JSON);
    resposta.imprimir();
    
    imprimir "";*/
    
    se(resposta.codigo() in 200..205){
      dadosPOST = [
        idIntegracao: "1",
        content: [
          configuracao: [id: p_ConfigPlanoContas],
          mascara: alt.mascara,
          descricao: alt.descricao,
          tipo: alt.tipo,
          funcao: alt.funcao,
          dataVigenciaInicial: Datas.data(p_exercicio, 1, 1).formatar("yyyy-MM-dd"),
          dataVigenciaFinal: ""
        ]
      ]
      
      /*requisicao = Http.servico(url);
requisicao = requisicao.chaveIntegracao(Variavel.chaveIntegracao)//.cabecalho('Authorization', p_authorization);
resposta = requisicao.POST(dados, Http.JSON);
resposta.imprimir();

imprimir "";*/
    }senao{
      imprimir "[ERRO] erro ao enviar encerramento para alteração: ${JSON.escrever(dadosPUT)}"
    }
  }
}
imprimir "Alterações concluídas";

/* Percorre a lista de contas a serem encerradas e faz a requisição*/
imprimir "Lista de encerramentos: ${listaEncerradas.size()}";
percorrer(listaEncerradas){ enc ->
  dados = [
    idIntegracao: "1",
    idGerado: [id: enc.id],
    content: [
      configuracao: [id: p_ConfigPlanoContas],
      mascara: enc.mascara,
      descricao: enc.descricao,
      tipo: enc.tipo,
      funcao: enc.funcao,
      dataVigenciaInicial: enc.dataVigenciaInicial
    ]
  ];
  /*imprimir dados;
  requisicao = Http.servico(url);
  requisicao = requisicao.chaveIntegracao(Variavel.chaveIntegracao)//.cabecalho('Authorization', p_authorization);
  resposta = requisicao.PUT(dados, Http.JSON);
  resposta.imprimir();
  imprimir "";*/
}
imprimir "Encerramentos concluídos";

//o script também percorrer a fonte de contas contabeis e fazum mapa cujo a chave é a máscara da conta
//o script lê as contas preenchidas no arquivo e faz uma lista dessas contas
//depois é percorrido a lista de contas do arquivo e é consultado o mapa de contas cadastradas, se a conta existe é checado se os campos de descrição, função ou tipo mudaram e se sim é adicionado esta conta em uma lista de contas a serem alteradas, se a conta não existe, ela é adicionada em uma lista de contas a serem cadastradas
//não existe lógica que preenche listaEncerramentos apesar de haver a lógica que envia ela