// importando um componente
componenteAnexo2 = importar "componente_rreo_anexo2_2026";
utilitarios = importar "utilitarios_contabil_cloud";

//CRIA ESQUEMA
camposDinamicos = [
  numeroFuncao: Esquema.caracter,
  numeroFuncaoInt: Esquema.inteiro,
  descricaoFuncao: Esquema.caracter,
  numeroSubfuncao: Esquema.caracter,
  descricaoSubFuncao: Esquema.caracter,
  ordem: Esquema.numero,
  totalPrevisto: Esquema.numero,
  totalAtualizacao: Esquema.numero,
  totalEmpenhadoNoPeriodo: Esquema.numero,
  totalEmpenhadoAtePeriodo: Esquema.numero,
  totalLiquidadoNoPeriodo: Esquema.numero,
  totalLiquidadoAtePeriodo: Esquema.numero,
  totalEmpenho: Esquema.numero,
  totalLiquidado: Esquema.numero,
  percentualEmpenhado: Esquema.numero,
  percentualLiquidado: Esquema.numero,
  ehIntra: Esquema.caracter,
  listaAssinaturas: Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter
  ]),
  dataAtual: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(camposDinamicos);

//PARAMETROS
exercicio      = parametros.exercicio.valor;
exercicio      = parametros.exercicio.valor;
consolidado    = parametros.consolidado?.selecionado?.valor;
entidadesLista = parametros.entidade?.valor?:nulo;
emissao        = parametros.emissao?.selecionado?.valor?:nulo;
periodo        = parametros.periodo.valor;
assinatura     = parametros.assinatura?.valor?:nulo;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = []
def p_assinatura_fonte = null

if(periodo > 12){
  suspender("\n[ERRO] - O argumento 'Período', deve ser compreendido entre 1 e 12!")
}

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

// pré defininndo as entidades conforme os parâmetros
//Data atual a ser gerada no Relatório
dataAtual = Datas.hoje();
dataAtual = dataAtual.formatar('dd/MM/yyyy');

listaEntidade = [];

//MAPA DAS FUNÇÕES ESPERADAS
mapaFuncoes = [
  "1":"LEGISLATIVA",
  "2":"JUDICIÁRIA",
  "3":"ESSENCIAL A JUSTIÇA",
  "4":"ADMINISTRAÇÃO",
  "5":"DEFESA NACIONAL",
  "6":"SEGURANÇA PÚBLICA",
  "7":"RELAÇÕES EXTERIORES",
  "8":"ASSISTÊNCIA SOCIAL",
  "9":"PREVIDÊNCIA SOCIAL",
  "10":"SAÚDE",
  "11":"TRABALHO",
  "12":"EDUCAÇÃO",
  "13":"CULTURA",
  "14":"DIREITOS DA CIDADANIA",
  "15":"URBANISMO",
  "16":"HABITAÇÃO",
  "17":"SANEAMENTO",
  "18":"GESTÃO AMBIENTAL",
  "19":"CIÊNCIA E TECNOLOGIA",
  "20":"AGRICULTURA",
  "21":"ORGANIZAÇÃO AGRÁRIA",
  "22":"INDÚSTRIA",
  "23":"COMÉRCIO E SERVIÇOS",
  "24":"COMUNICAÇÕES",
  "25":"ENERGIA",
  "26":"TRANSPORTE",
  "27":"DESPORTO E LAZER",
  "28":"ENCARGOS ESPECIAIS",
  "99":"RESERVA DE CONTINGÊNCIA"
]

//LISTA DAS SUBFUNÇÕES ESPERADAS NA ORDEM
listaSubFuncoes = [
  ["Ação Legislativa", "1", "31"],
  ["Controle Externo", "1", "32"],
  ["Administração Geral", "1", "122"],
  ["Demais Subfunções", "1", ""],
  ["Ação Judiciária", "2", "61"],
  ["Defesa do Interesse Público no Processo Judiciário", "2", "62"],
  ["Administração Geral", "2", "122"],
  ["Demais Subfunções", "2", ""],
  ["Defesa da Ordem Jurídica", "3", "91"],
  ["Representação Judicial e Extrajudicial", "3", "92"],
  ["Administração Geral", "3", "122"],
  ["Demais Subfunções", "3", ""],
  ["Planejamento e Orçamento", "4", "121"],
  ["Administração Geral", "4", "122"],
  ["Administração Financeira", "4", "123"],
  ["Controle Interno", "4", "124"],
  ["Normatização e Fiscalização", "4", "125"],
  ["Tecnologia da Informação", "4", "126"],
  ["Ordenamento Territorial", "4", "127"],
  ["Formação de Recursos Humanos", "4", "128"],
  ["Administração de Receitas", "4", "129"],
  ["Administração de Concessões", "4", "130"],
  ["Comunicação Social", "4", "131"],
  ["Demais Subfunções", "4", ""],
  ["Defesa Aérea", "5", "151"],
  ["Defesa Naval", "5", "152"],
  ["Defesa Terrestre", "5", "153"],
  ["Administração Geral", "5", "122"],
  ["Demais Subfunções", "5", ""],
  ["Policiamento", "6", "181"],
  ["Defesa Civil", "6", "182"],
  ["Informação e Inteligência", "6", "183"],
  ["Administração Geral", "6", "122"],
  ["Demais Subfunções", "6", ""],
  ["Relações Diplomáticas", "7", "211"],
  ["Cooperação Internacional", "7", "212"],
  ["Administração Geral", "7", "122"],
  ["Demais Subfunções", "7", ""],
  ["Assistência ao Idoso", "8", "241"],
  ["Assistência ao Portador de Deficiência", "8", "242"],
  ["Assistência à Criança e ao Adolescente", "8", "243"],
  ["Assistência Comunitária", "8", "244"],
  ["Administração Geral", "8", "122"],
  ["Serviços Socioassistenciais", "8", "245"],
  ["Segurança e Renda", "8", "246"],
  ["Demais Subfunções", "8", ""],
  ["Previdência Básica", "9", "271"],
  ["Previdência do Regime Estatutário", "9", "272"],
  ["Previdência Complementar", "9", "273"],
  ["Previdência Especial", "9", "274"],
  ["Administração Geral", "9", "122"],
  ["Demais Subfunções", "9", ""],
  ["Atenção Básica", "10", "301"],
  ["Assistência Hospitalar e Ambulatorial", "10", "302"],
  ["Suporte Profilático e Terapêutico", "10", "303"],
  ["Vigilância Sanitária", "10", "304"],
  ["Vigilância Epidemiológica", "10", "305"],
  ["Alimentação e Nutrição", "10", "306"],
  ["Administração Geral", "10", "122"],
  ["Demais Subfunções", "10", ""],
  ["Proteção e Benefícios ao Trabalhador", "11", "331"],
  ["Relações de Trabalho", "11", "332"],
  ["Empregabilidade", "11", "333"],
  ["Fomento ao Trabalho", "11", "334"],
  ["Administração Geral", "11", "122"],
  ["Demais Subfunções", "11", ""],
  ["Ensino Fundamental", "12", "361"],
  ["Ensino Médio", "12", "362"],
  ["Ensino Profissional", "12", "363"],
  ["Ensino Superior", "12", "364"],
  ["Educação Infantil", "12", "365"],
  ["Educação de Jovens e Adultos", "12", "366"],
  ["Educação Especial", "12", "367"],
  ["Educação Básica", "12", "368"],
  ["Administração Geral", "12", "122"],
  ["Demais Subfunções", "12", ""],
  ["Patrimônio Histórico, Artístico e Arqueológico", "13", "391"],
  ["Difusão Cultural", "13", "392"],
  ["Administração Geral", "13", "122"],
  ["Demais Subfunções", "13", ""],
  ["Custódia e Reintegração Social", "14", "421"],
  ["Direitos Individuais, Coletivos e Difusos", "14", "422"],
  ["Assistência aos Povos Indígenas", "14", "423"],
  ["Administração Geral", "14", "122"],
  ["Demais Subfunções", "14", ""],
  ["Infra-Estrutura Urbana", "15", "451"],
  ["Serviços Urbanos", "15", "452"],
  ["Transportes Coletivos Urbanos", "15", "453"],
  ["Administração Geral", "15", "122"],
  ["Demais Subfunções", "15", ""],
  ["Habitação Rural", "16", "481"],
  ["Habitação Urbana", "16", "482"],
  ["Administração Geral", "16", "122"],
  ["Demais Subfunções", "16", ""],
  ["Saneamento Básico Rural", "17", "511"],
  ["Saneamento Básico Urbano", "17", "512"],
  ["Administração Geral", "17", "122"],
  ["Demais Subfunções", "17", ""],
  ["Preservação e Conservação Ambiental", "18", "541"],
  ["Controle Ambiental", "18", "542"],
  ["Recuperação de Áreas Degradadas", "18", "543"],
  ["Recursos Hídricos", "18", "544"],
  ["Meteorologia", "18", "545"],
  ["Administração Geral", "18", "122"],
  ["Demais Subfunções", "18", ""],
  ["Desenvolvimento Científico", "19", "571"],
  ["Desenvolvimento Tecnológico e Engenharia", "19", "572"],
  ["Difusão do Conhecimento Científico e Tecnológico", "19", "573"],
  ["Administração Geral", "19", "122"],
  ["Demais Subfunções", "19", ""],
  ["Abastecimento", "20", "605"],
  ["Extensão Rural", "20", "606"],
  ["Irrigação", "20", "607"],
  ["Promoção da Produção Agropecuária", "20", "608"],
  ["Defesa Agropecuária", "20", "609"],
  ["Administração Geral", "20", "122"],
  ["Demais Subfunções", "20", ""],
  ["Reforma Agrária", "21", "631"],
  ["Colonização", "21", "632"],
  ["Administração Geral", "21", "122"],
  ["Demais Subfunções", "21", ""],
  ["Promoção Industrial", "22", "661"],
  ["Produção Industrial", "22", "662"],
  ["Mineração", "22", "663"],
  ["Propriedade Industrial", "22", "664"],
  ["Normalização e Qualidade", "22", "665"],
  ["Administração Geral", "22", "122"],
  ["Demais Subfunções", "22", ""],
  ["Promoção Comercial", "23", "691"],
  ["Comercialização", "23", "692"],
  ["Comércio Exterior", "23", "693"],
  ["Serviços Financeiros", "23", "694"],
  ["Turismo", "23", "695"],
  ["Administração Geral", "23", "122"],
  ["Demais Subfunções", "23", ""],
  ["Comunicações Postais", "24", "721"],
  ["Telecomunicações", "24", "722"],
  ["Administração Geral", "24", "122"],
  ["Demais Subfunções", "24", ""],
  ["Conservação de Energia", "25", "751"],
  ["Energia Elétrica", "25", "752"],
  ["Combustíveis Minerais", "25", "753"],
  ["Biocombustíveis", "25", "754"],
  ["Administração Geral", "25", "122"],
  ["Demais Subfunções", "25", ""],
  ["Transporte Áereo", "26", "781"],
  ["Transporte Rodoviário", "26", "782"],
  ["Transporte Ferroviário", "26", "783"],
  ["Transporte Hidroviário", "26", "784"],
  ["Transportes Especiais", "26", "785"],
  ["Administração Geral", "26", "122"],
  ["Demais Subfunções", "26", ""],
  ["Desporto de Rendimento", "27", "811"],
  ["Desporto Comunitário", "27", "812"],
  ["Lazer", "27", "813"],
  ["Administração Geral", "27", "122"],
  ["Demais Subfunções", "27", ""],
  ["Refinanciamento da Dívida Interna", "28", "841"],
  ["Refinanciamento da Dívida Externa", "28", "842"],
  ["Serviço da Dívida Interna", "28", "843"],
  ["Serviço da Dívida Externa", "28", "844"],
  ["Transferências", "28", "845"],
  ["Outros Encargos Especiais", "28", "846"],
  ["Transferências para a Educação Básica", "28", "847"],
  ["Demais Subfunções", "28", ""],
  ["RESERVA DE CONTINGÊNCIA", "99", ""]
]

//ASSINATURAS
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = []
listaAssinaturas = utilitarios.getAssinatura(assinatura,
                                             false,
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)

fonteEntidades = Dados.suite.licenciamento.v1.entidades;
camposEntidades = "id";
criterioEntidades = "";

if(consolidado == "S" || entidadesLista == nulo){
  criterioEntidades = "id > 0 ";
}else{
  criterioEntidades = "id in ($entidadesLista)";
}

percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e ->
  listaEntidade << e.id
}

DadoscomponenteAnexo2 = componenteAnexo2.listaQuadroCompletoRelatorio(exercicio:exercicio, consolidado:consolidado, listaEntidade:listaEntidade, emissao:emissao, periodo:periodo, assinatura:assinatura, mostraLog:mostraLog);

//inserindo despesas intra-orçamentárias
listaSubFuncoes.eachWithIndex{ subF, i ->
  if(subF[0] == "Demais Subfunções"){
    dados = DadoscomponenteAnexo2.findAll{it.numeroFuncao.toString() == subF[1] && it.descricaoSubFuncao == "DEMAIS SUBFUNÇÕES" && it.ehIntra == "1"}?:[]
  }else if(subF[0] == "RESERVA DE CONTINGÊNCIA"){
    dados = DadoscomponenteAnexo2.findAll{it.numeroFuncao.toString() == subF[1] && it.descricaoSubFuncao == "RESERVA DE CONTINGÊNCIA" && it.ehIntra == "1"}?:[]
  }else{
    dados = DadoscomponenteAnexo2.findAll{
      it.numeroFuncao.toString() == subF[1] && it.numeroSubfuncao.toString() == subF[2] && it.ehIntra == "1"
    }?:[]
  }
  
  numeroFuncao = subF[1];
  descricaoFuncao = mapaFuncoes[subF[1]];
  numeroSubfuncao = subF[2];
  descricaoSubFuncao = subF[0];
  totalPrevisto = dados.sum{it.totalPrevisto}?:0
  totalAtualizacao = dados.sum{it.totalAtualizacao}?:0
  totalEmpenhadoNoPeriodo = dados.sum{it.totalEmpenhadoNoPeriodo}?:0
  totalEmpenhadoAtePeriodo = dados.sum{it.totalEmpenhadoAtePeriodo}?:0
  totalLiquidadoNoPeriodo = dados.sum{it.totalLiquidadoNoPeriodo}?:0
  totalLiquidadoAtePeriodo = dados.sum{it.totalLiquidadoAtePeriodo}?:0
  //totalEmpenho = dados.sum{it.totalEmpenho}?:0
  //totalLiquidado = dados.sum{it.totalLiquidado}?:0
  totalEmpenho = DadoscomponenteAnexo2[0]?.totalEmpenho?:0
  totalLiquidado = DadoscomponenteAnexo2[0]?.totalLiquidado?:0
  percentualEmpenhado = dados.sum{it.percentualEmpenhado}?:0
  percentualLiquidado = dados.sum{it.percentualLiquidado}?:0
  
  fonte.inserirLinha([
    numeroFuncao: numeroFuncao,
    numeroFuncaoInt: Integer.valueOf(numeroFuncao),
    descricaoFuncao: descricaoFuncao,
    numeroSubfuncao: numeroSubfuncao,
    descricaoSubFuncao: descricaoSubFuncao,
    ordem: i,
    totalPrevisto: Numeros.arredonda(totalPrevisto,2),
    totalAtualizacao: Numeros.arredonda(totalAtualizacao,2),
    totalEmpenhadoNoPeriodo: Numeros.arredonda(totalEmpenhadoNoPeriodo,2),
    totalEmpenhadoAtePeriodo: Numeros.arredonda(totalEmpenhadoAtePeriodo,2),
    totalLiquidadoNoPeriodo: Numeros.arredonda(totalLiquidadoNoPeriodo,2),
    totalLiquidadoAtePeriodo: Numeros.arredonda(totalLiquidadoAtePeriodo,2),
    totalEmpenho: Numeros.arredonda(totalEmpenho,2),
    totalLiquidado: Numeros.arredonda(totalLiquidado,2),
    percentualEmpenhado: Numeros.arredonda(percentualEmpenhado,2),
    percentualLiquidado: Numeros.arredonda(percentualLiquidado,2),
    ehIntra: "1",
    listaAssinaturas: listaAssinaturas,
    dataAtual: dataAtual
  ]);
}

//inserindo despesas intra-orçamentárias
listaSubFuncoes.eachWithIndex{ subF, i ->
  if(subF[0] == "Demais Subfunções"){
    dados = DadoscomponenteAnexo2.findAll{it.numeroFuncao.toString() == subF[1] && it.descricaoSubFuncao == "DEMAIS SUBFUNÇÕES" && it.ehIntra == "2"}?:[]
  }else if(subF[0] == "RESERVA DE CONTINGÊNCIA"){
    dados = DadoscomponenteAnexo2.findAll{it.numeroFuncao.toString() == subF[1] && it.descricaoSubFuncao == "RESERVA DE CONTINGÊNCIA" && it.ehIntra == "2"}?:[]
  }else{
    dados = DadoscomponenteAnexo2.findAll{it.numeroFuncao.toString() == subF[1] && it.numeroSubfuncao.toString() == subF[2] && it.ehIntra == "2"}?:[]
  }
  
  numeroFuncao = subF[1];
  descricaoFuncao = mapaFuncoes[subF[1]];
  numeroSubfuncao = subF[2];
  descricaoSubFuncao = subF[0];
  totalPrevisto = dados.sum{it.totalPrevisto}?:0
  totalAtualizacao = dados.sum{it.totalAtualizacao}?:0
  totalEmpenhadoNoPeriodo = dados.sum{it.totalEmpenhadoNoPeriodo}?:0
  totalEmpenhadoAtePeriodo = dados.sum{it.totalEmpenhadoAtePeriodo}?:0
  totalLiquidadoNoPeriodo = dados.sum{it.totalLiquidadoNoPeriodo}?:0
  totalLiquidadoAtePeriodo = dados.sum{it.totalLiquidadoAtePeriodo}?:0
  totalEmpenho = DadoscomponenteAnexo2[0]?.totalEmpenho?:0
  totalLiquidado = DadoscomponenteAnexo2[0]?.totalLiquidado?:0
  percentualEmpenhado = dados.sum{it.percentualEmpenhado}?:0
  percentualLiquidado = dados.sum{it.percentualLiquidado}?:0
  
  fonte.inserirLinha([
    numeroFuncao: numeroFuncao,
    numeroFuncaoInt: Integer.valueOf(numeroFuncao),
    descricaoFuncao: descricaoFuncao,
    numeroSubfuncao: numeroSubfuncao,
    descricaoSubFuncao: descricaoSubFuncao,
    ordem: i,
    totalPrevisto: Numeros.arredonda(totalPrevisto,2),
    totalAtualizacao: Numeros.arredonda(totalAtualizacao,2),
    totalEmpenhadoNoPeriodo: Numeros.arredonda(totalEmpenhadoNoPeriodo,2),
    totalEmpenhadoAtePeriodo: Numeros.arredonda(totalEmpenhadoAtePeriodo,2),
    totalLiquidadoNoPeriodo: Numeros.arredonda(totalLiquidadoNoPeriodo,2),
    totalLiquidadoAtePeriodo: Numeros.arredonda(totalLiquidadoAtePeriodo,2),
    totalEmpenho: Numeros.arredonda(totalEmpenho,2),
    totalLiquidado: Numeros.arredonda(totalLiquidado,2),
    percentualEmpenhado: Numeros.arredonda(percentualEmpenhado,2),
    percentualLiquidado: Numeros.arredonda(percentualLiquidado,2),
    ehIntra: "2",
    listaAssinaturas: listaAssinaturas,
    dataAtual: dataAtual
  ]);
}



retornar fonte;