utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();

// Monta o objeto contendo a definição da fonte de dados
esquema = [
  entidadeId: Esquema.caracter,
  entidadeNome: Esquema.caracter,
  numeroFuncao: Esquema.caracter,
  descricaoFuncao: Esquema.caracter,
  numeroSubfuncao: Esquema.caracter,
  descricaoSubFuncao: Esquema.caracter,
  valorEmpenhado: Esquema.numero,
  valorLiquidado: Esquema.numero,
  valorPago: Esquema.numero,
  restosNaoProcessados: Esquema.numero,
  restosProcessados: Esquema.numero,
  totalEmpenhado: Esquema.numero,
  totalLiquidado: Esquema.numero,
  totalPago: Esquema.numero,
  totalRestosNaoProcessados: Esquema.numero,
  totalRestosProcessados: Esquema.numero,
  totalEmpenhadoIntra: Esquema.numero,
  totalLiquidadoIntra: Esquema.numero,
  totalPagoIntra: Esquema.numero,
  totalRestosNaoProcessadosIntra: Esquema.numero,
  totalRestosProcessadosIntra: Esquema.numero,
  totalGeralEmpenhado: Esquema.numero,
  totalGeralLiquidado: Esquema.numero,
  totalGeralPago: Esquema.numero,
  totalGeralRPNaoProcessado: Esquema.numero,
  totalGeralRProcessado: Esquema.numero,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                     cpf: Esquema.caracter,
                     funcao: Esquema.caracter,
                     complemento: Esquema.caracter ])
];

// Cria a fonte dinâmica propriamente dita
fonte = Dados.dinamico.v2.novo(esquema);

// Organiza os parâmetros inseridos pelo usuário
p_exercicio   = parametros.p_exercicio.valor;
p_consolidado = parametros.p_consolidado?.selecionado.valor;
p_entidadeId  = parametros.p_entidadeId?.selecionados?.valor?:nulo;
// assinatura
codigoAssinatura = parametros.assinatura?.selecionado?.valor?:nulo;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 

criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                       						 true, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)		

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

if(mostraLog){
  imprimir "PARAMETROS..."
  imprimir "p_exercicio: $p_exercicio"
  imprimir "p_consolidado: $p_consolidado"
  imprimir "p_entidadeId: $p_entidadeId"
  imprimir "codigoAssinatura: $codigoAssinatura"
}


/*ASSINATURAS*/
  
  listaAssinaturas = [];
  // chama função utilitária que gera a assintura dos relatórios
  listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: codigoAssinatura, entidade: null)
  //if(mostraLog){ imprimir "listaAssinaturas: " + listaAssinaturas }
    
/* FIM DAS ASSINATURAS */

//Cria Lista com as Funções e Subfunções conforme SICONFI(DCA)
listaFuncaoSubFuncao = [];

listaFuncaoSubFuncao << [funcao:"01",descricaoFuncao:"Legislativa",subfuncao:"031",descricaoSubFuncao:"Ação Legislativa"];
listaFuncaoSubFuncao << [funcao:"01",descricaoFuncao:"Legislativa",subfuncao:"032",descricaoSubFuncao:"Controle Externo"];
listaFuncaoSubFuncao << [funcao:"01",descricaoFuncao:"Legislativa",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"01",descricaoFuncao:"Legislativa",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"02",descricaoFuncao:"Judiciária",subfuncao:"061",descricaoSubFuncao:"Ação Judiciária"];
listaFuncaoSubFuncao << [funcao:"02",descricaoFuncao:"Judiciária",subfuncao:"062",descricaoSubFuncao:"Defesa do Interesse Público no Processo Judiciário"];
listaFuncaoSubFuncao << [funcao:"02",descricaoFuncao:"Judiciária",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"02",descricaoFuncao:"Judiciária",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"03",descricaoFuncao:"Essencial à Justiça",subfuncao:"091",descricaoSubFuncao:"Defesa da Ordem Jurídica"];
listaFuncaoSubFuncao << [funcao:"03",descricaoFuncao:"Essencial à Justiça",subfuncao:"092",descricaoSubFuncao:"Representação Judicial e Extrajudicial"];
listaFuncaoSubFuncao << [funcao:"03",descricaoFuncao:"Essencial à Justiça",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"03",descricaoFuncao:"Essencial à Justiça",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"04",descricaoFuncao:"Administração",subfuncao:"121",descricaoSubFuncao:"Planejamento e Orçamento"];
listaFuncaoSubFuncao << [funcao:"04",descricaoFuncao:"Administração",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"04",descricaoFuncao:"Administração",subfuncao:"123",descricaoSubFuncao:"Administração Financeira"];
listaFuncaoSubFuncao << [funcao:"04",descricaoFuncao:"Administração",subfuncao:"124",descricaoSubFuncao:"Controle Interno"];
listaFuncaoSubFuncao << [funcao:"04",descricaoFuncao:"Administração",subfuncao:"125",descricaoSubFuncao:"Normatização e Fiscalização"];
listaFuncaoSubFuncao << [funcao:"04",descricaoFuncao:"Administração",subfuncao:"126",descricaoSubFuncao:"Tecnologia da Informação"];
listaFuncaoSubFuncao << [funcao:"04",descricaoFuncao:"Administração",subfuncao:"127",descricaoSubFuncao:"Ordenamento Territorial"];
listaFuncaoSubFuncao << [funcao:"04",descricaoFuncao:"Administração",subfuncao:"128",descricaoSubFuncao:"Formação de Recursos Humanos"];
listaFuncaoSubFuncao << [funcao:"04",descricaoFuncao:"Administração",subfuncao:"129",descricaoSubFuncao:"Administração de Receitas"];
listaFuncaoSubFuncao << [funcao:"04",descricaoFuncao:"Administração",subfuncao:"130",descricaoSubFuncao:"Administração de Concessões"];
listaFuncaoSubFuncao << [funcao:"04",descricaoFuncao:"Administração",subfuncao:"131",descricaoSubFuncao:"Comunicação Social"];
listaFuncaoSubFuncao << [funcao:"04",descricaoFuncao:"Administração",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"05",descricaoFuncao:"Defesa Nacional",subfuncao:"151",descricaoSubFuncao:"Defesa Área"];
listaFuncaoSubFuncao << [funcao:"05",descricaoFuncao:"Defesa Nacional",subfuncao:"152",descricaoSubFuncao:"Defesa Naval"];
listaFuncaoSubFuncao << [funcao:"05",descricaoFuncao:"Defesa Nacional",subfuncao:"153",descricaoSubFuncao:"Defesa Terrestre"];
listaFuncaoSubFuncao << [funcao:"05",descricaoFuncao:"Defesa Nacional",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"05",descricaoFuncao:"Defesa Nacional",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"06",descricaoFuncao:"Segurança Pública",subfuncao:"181",descricaoSubFuncao:"Policiamento"];
listaFuncaoSubFuncao << [funcao:"06",descricaoFuncao:"Segurança Pública",subfuncao:"182",descricaoSubFuncao:"Defesa Civil"];
listaFuncaoSubFuncao << [funcao:"06",descricaoFuncao:"Segurança Pública",subfuncao:"183",descricaoSubFuncao:"Informação e Inteligência"];
listaFuncaoSubFuncao << [funcao:"06",descricaoFuncao:"Segurança Pública",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"06",descricaoFuncao:"Segurança Pública",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"07",descricaoFuncao:"Relações Exteriores",subfuncao:"211",descricaoSubFuncao:"Relações Diplomáticas"];
listaFuncaoSubFuncao << [funcao:"07",descricaoFuncao:"Relações Exteriores",subfuncao:"212",descricaoSubFuncao:"Cooperação Internacional"];
listaFuncaoSubFuncao << [funcao:"07",descricaoFuncao:"Relações Exteriores",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"07",descricaoFuncao:"Relações Exteriores",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"08",descricaoFuncao:"Assistência Social",subfuncao:"241",descricaoSubFuncao:"Assistência ao Idoso"];
listaFuncaoSubFuncao << [funcao:"08",descricaoFuncao:"Assistência Social",subfuncao:"242",descricaoSubFuncao:"Assistência ao Portador de Deficiência"];
listaFuncaoSubFuncao << [funcao:"08",descricaoFuncao:"Assistência Social",subfuncao:"243",descricaoSubFuncao:"Assistência à Criança e ao Adolescente"];
listaFuncaoSubFuncao << [funcao:"08",descricaoFuncao:"Assistência Social",subfuncao:"244",descricaoSubFuncao:"Assistência Comunitária"];
listaFuncaoSubFuncao << [funcao:"08",descricaoFuncao:"Assistência Social",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"08",descricaoFuncao:"Assistência Social",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"09",descricaoFuncao:"Previdência Social ",subfuncao:"271",descricaoSubFuncao:"Previdência Básica"];
listaFuncaoSubFuncao << [funcao:"09",descricaoFuncao:"Previdência Social ",subfuncao:"272",descricaoSubFuncao:"Previdência do Regime Estatutário"];
listaFuncaoSubFuncao << [funcao:"09",descricaoFuncao:"Previdência Social ",subfuncao:"273",descricaoSubFuncao:"Previdência Complementar"];
listaFuncaoSubFuncao << [funcao:"09",descricaoFuncao:"Previdência Social ",subfuncao:"274",descricaoSubFuncao:"Previdência Especial"];
listaFuncaoSubFuncao << [funcao:"09",descricaoFuncao:"Previdência Social ",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"09",descricaoFuncao:"Previdência Social ",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"10",descricaoFuncao:"Saúde",subfuncao:"301",descricaoSubFuncao:"Atenção Básica"];
listaFuncaoSubFuncao << [funcao:"10",descricaoFuncao:"Saúde",subfuncao:"302",descricaoSubFuncao:"Assistência Hospitalar e Ambulatorial"];
listaFuncaoSubFuncao << [funcao:"10",descricaoFuncao:"Saúde",subfuncao:"303",descricaoSubFuncao:"Suporte Profilático e Terapêutico"];
listaFuncaoSubFuncao << [funcao:"10",descricaoFuncao:"Saúde",subfuncao:"304",descricaoSubFuncao:"Vigilância Sanitária"];
listaFuncaoSubFuncao << [funcao:"10",descricaoFuncao:"Saúde",subfuncao:"305",descricaoSubFuncao:"Vigilância Epidemiológica"];
listaFuncaoSubFuncao << [funcao:"10",descricaoFuncao:"Saúde",subfuncao:"306",descricaoSubFuncao:"Alimentação e Nutrição"];
listaFuncaoSubFuncao << [funcao:"10",descricaoFuncao:"Saúde",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"10",descricaoFuncao:"Saúde",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"11",descricaoFuncao:"Trabalho",subfuncao:"331",descricaoSubFuncao:"Proteção e Benefícios ao Trabalhador"];
listaFuncaoSubFuncao << [funcao:"11",descricaoFuncao:"Trabalho",subfuncao:"332",descricaoSubFuncao:"Relações de Trabalho"];
listaFuncaoSubFuncao << [funcao:"11",descricaoFuncao:"Trabalho",subfuncao:"333",descricaoSubFuncao:"Empregabilidade"];
listaFuncaoSubFuncao << [funcao:"11",descricaoFuncao:"Trabalho",subfuncao:"334",descricaoSubFuncao:"Fomento ao Trabalho"];
listaFuncaoSubFuncao << [funcao:"11",descricaoFuncao:"Trabalho",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"11",descricaoFuncao:"Trabalho",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"12",descricaoFuncao:"Educação",subfuncao:"361",descricaoSubFuncao:"Ensino Fundamental"];
listaFuncaoSubFuncao << [funcao:"12",descricaoFuncao:"Educação",subfuncao:"362",descricaoSubFuncao:"Ensino Médio"];
listaFuncaoSubFuncao << [funcao:"12",descricaoFuncao:"Educação",subfuncao:"363",descricaoSubFuncao:"Ensino Profissional"];
listaFuncaoSubFuncao << [funcao:"12",descricaoFuncao:"Educação",subfuncao:"364",descricaoSubFuncao:"Ensino Superior"];
listaFuncaoSubFuncao << [funcao:"12",descricaoFuncao:"Educação",subfuncao:"365",descricaoSubFuncao:"Educação Infantil"];
listaFuncaoSubFuncao << [funcao:"12",descricaoFuncao:"Educação",subfuncao:"366",descricaoSubFuncao:"Educação de Jovens e Adultos"];
listaFuncaoSubFuncao << [funcao:"12",descricaoFuncao:"Educação",subfuncao:"367",descricaoSubFuncao:"Educação Especial"];
listaFuncaoSubFuncao << [funcao:"12",descricaoFuncao:"Educação",subfuncao:"368",descricaoSubFuncao:"Educação Básica"];
listaFuncaoSubFuncao << [funcao:"12",descricaoFuncao:"Educação",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"12",descricaoFuncao:"Educação",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"13",descricaoFuncao:"Cultura",subfuncao:"391",descricaoSubFuncao:"Patrimônio Histórico, Artístico e Arqueológico"];
listaFuncaoSubFuncao << [funcao:"13",descricaoFuncao:"Cultura",subfuncao:"392",descricaoSubFuncao:"Difusão Cultural"];
listaFuncaoSubFuncao << [funcao:"13",descricaoFuncao:"Cultura",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"13",descricaoFuncao:"Cultura",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"14",descricaoFuncao:"Direitos da Cidadania",subfuncao:"421",descricaoSubFuncao:"Custódia e Reintegração Social"];
listaFuncaoSubFuncao << [funcao:"14",descricaoFuncao:"Direitos da Cidadania",subfuncao:"422",descricaoSubFuncao:"Direitos Individuais, Coletivos e Difusos"];
listaFuncaoSubFuncao << [funcao:"14",descricaoFuncao:"Direitos da Cidadania",subfuncao:"423",descricaoSubFuncao:"Assistência aos Povos Indígenas"];
listaFuncaoSubFuncao << [funcao:"14",descricaoFuncao:"Direitos da Cidadania",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"14",descricaoFuncao:"Direitos da Cidadania",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"15",descricaoFuncao:"Urbanismo",subfuncao:"451",descricaoSubFuncao:"Infraestrutura Urbana"];
listaFuncaoSubFuncao << [funcao:"15",descricaoFuncao:"Urbanismo",subfuncao:"452",descricaoSubFuncao:"Serviços Urbanos"];
listaFuncaoSubFuncao << [funcao:"15",descricaoFuncao:"Urbanismo",subfuncao:"453",descricaoSubFuncao:"Transportes Coletivos Urbanos"];
listaFuncaoSubFuncao << [funcao:"15",descricaoFuncao:"Urbanismo",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"15",descricaoFuncao:"Urbanismo",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"16",descricaoFuncao:"Habitação",subfuncao:"481",descricaoSubFuncao:"Habitação Rural"];
listaFuncaoSubFuncao << [funcao:"16",descricaoFuncao:"Habitação",subfuncao:"482",descricaoSubFuncao:"Habitação Urbana"];
listaFuncaoSubFuncao << [funcao:"16",descricaoFuncao:"Habitação",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"16",descricaoFuncao:"Habitação",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"17",descricaoFuncao:"Saneamento",subfuncao:"511",descricaoSubFuncao:"Saneamento Básico Rural"];
listaFuncaoSubFuncao << [funcao:"17",descricaoFuncao:"Saneamento",subfuncao:"512",descricaoSubFuncao:"Saneamento Básico Urbano"];
listaFuncaoSubFuncao << [funcao:"17",descricaoFuncao:"Saneamento",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"17",descricaoFuncao:"Saneamento",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"18",descricaoFuncao:"Gestão Ambiental",subfuncao:"541",descricaoSubFuncao:"Preservação e Conservação Ambiental"];
listaFuncaoSubFuncao << [funcao:"18",descricaoFuncao:"Gestão Ambiental",subfuncao:"542",descricaoSubFuncao:"Controle Ambiental"];
listaFuncaoSubFuncao << [funcao:"18",descricaoFuncao:"Gestão Ambiental",subfuncao:"543",descricaoSubFuncao:"Recuperação de Áreas Degradadas"];
listaFuncaoSubFuncao << [funcao:"18",descricaoFuncao:"Gestão Ambiental",subfuncao:"544",descricaoSubFuncao:"Recursos Hídricos"];
listaFuncaoSubFuncao << [funcao:"18",descricaoFuncao:"Gestão Ambiental",subfuncao:"545",descricaoSubFuncao:"Meteorologia"];
listaFuncaoSubFuncao << [funcao:"18",descricaoFuncao:"Gestão Ambiental",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"18",descricaoFuncao:"Gestão Ambiental",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"19",descricaoFuncao:"Ciência e Tecnologia",subfuncao:"571",descricaoSubFuncao:"Desenvolvimento Científico"];
listaFuncaoSubFuncao << [funcao:"19",descricaoFuncao:"Ciência e Tecnologia",subfuncao:"572",descricaoSubFuncao:"Desenvolvimento Tecnológico e Engenharia"];
listaFuncaoSubFuncao << [funcao:"19",descricaoFuncao:"Ciência e Tecnologia",subfuncao:"573",descricaoSubFuncao:"Difusão do Conhecimento Científico e Tecnológico"];
listaFuncaoSubFuncao << [funcao:"19",descricaoFuncao:"Ciência e Tecnologia",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"19",descricaoFuncao:"Ciência e Tecnologia",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"20",descricaoFuncao:"Agricultura",subfuncao:"605",descricaoSubFuncao:"Abastecimento"];
listaFuncaoSubFuncao << [funcao:"20",descricaoFuncao:"Agricultura",subfuncao:"606",descricaoSubFuncao:"Extensão Rural"];
listaFuncaoSubFuncao << [funcao:"20",descricaoFuncao:"Agricultura",subfuncao:"607",descricaoSubFuncao:"Irrigação"];
listaFuncaoSubFuncao << [funcao:"20",descricaoFuncao:"Agricultura",subfuncao:"608",descricaoSubFuncao:"Promoção da Produção Agropecuária"];
listaFuncaoSubFuncao << [funcao:"20",descricaoFuncao:"Agricultura",subfuncao:"609",descricaoSubFuncao:"Defesa Agropecuária"];
listaFuncaoSubFuncao << [funcao:"20",descricaoFuncao:"Agricultura",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"20",descricaoFuncao:"Agricultura",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"21",descricaoFuncao:"Organização Agrária",subfuncao:"631",descricaoSubFuncao:"Reforma Agrária"];
listaFuncaoSubFuncao << [funcao:"21",descricaoFuncao:"Organização Agrária",subfuncao:"632",descricaoSubFuncao:"Colonização"];
listaFuncaoSubFuncao << [funcao:"21",descricaoFuncao:"Organização Agrária",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"21",descricaoFuncao:"Organização Agrária",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"22",descricaoFuncao:"Indústria",subfuncao:"661",descricaoSubFuncao:"Promoção Industrial"];
listaFuncaoSubFuncao << [funcao:"22",descricaoFuncao:"Indústria",subfuncao:"662",descricaoSubFuncao:"Produção Industrial"];
listaFuncaoSubFuncao << [funcao:"22",descricaoFuncao:"Indústria",subfuncao:"663",descricaoSubFuncao:"Mineração"];
listaFuncaoSubFuncao << [funcao:"22",descricaoFuncao:"Indústria",subfuncao:"664",descricaoSubFuncao:"Propriedade Industrial"];
listaFuncaoSubFuncao << [funcao:"22",descricaoFuncao:"Indústria",subfuncao:"665",descricaoSubFuncao:"Normalização e Qualidade"];
listaFuncaoSubFuncao << [funcao:"22",descricaoFuncao:"Indústria",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"22",descricaoFuncao:"Indústria",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"23",descricaoFuncao:"Comércio e Serviços",subfuncao:"691",descricaoSubFuncao:"Promoção Comercial"];
listaFuncaoSubFuncao << [funcao:"23",descricaoFuncao:"Comércio e Serviços",subfuncao:"692",descricaoSubFuncao:"Comercialização"];
listaFuncaoSubFuncao << [funcao:"23",descricaoFuncao:"Comércio e Serviços",subfuncao:"693",descricaoSubFuncao:"Comércio Exterior"];
listaFuncaoSubFuncao << [funcao:"23",descricaoFuncao:"Comércio e Serviços",subfuncao:"694",descricaoSubFuncao:"Serviços Financeiros"];
listaFuncaoSubFuncao << [funcao:"23",descricaoFuncao:"Comércio e Serviços",subfuncao:"695",descricaoSubFuncao:"Turismo"];
listaFuncaoSubFuncao << [funcao:"23",descricaoFuncao:"Comércio e Serviços",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"23",descricaoFuncao:"Comércio e Serviços",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"24",descricaoFuncao:"Comunicações",subfuncao:"721",descricaoSubFuncao:"Comunicações Postais"];
listaFuncaoSubFuncao << [funcao:"24",descricaoFuncao:"Comunicações",subfuncao:"722",descricaoSubFuncao:"Telecomunicações"];
listaFuncaoSubFuncao << [funcao:"24",descricaoFuncao:"Comunicações",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"24",descricaoFuncao:"Comunicações",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"25",descricaoFuncao:"Energia",subfuncao:"751",descricaoSubFuncao:"Conservação de Energia"];
listaFuncaoSubFuncao << [funcao:"25",descricaoFuncao:"Energia",subfuncao:"752",descricaoSubFuncao:"Energia Elétrica"];
listaFuncaoSubFuncao << [funcao:"25",descricaoFuncao:"Energia",subfuncao:"753",descricaoSubFuncao:"Combustíveis Minerais"];
listaFuncaoSubFuncao << [funcao:"25",descricaoFuncao:"Energia",subfuncao:"754",descricaoSubFuncao:"Biocombustíveis"];
listaFuncaoSubFuncao << [funcao:"25",descricaoFuncao:"Energia",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"25",descricaoFuncao:"Energia",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"26",descricaoFuncao:"Transporte",subfuncao:"781",descricaoSubFuncao:"Transporte Aéreo"];
listaFuncaoSubFuncao << [funcao:"26",descricaoFuncao:"Transporte",subfuncao:"782",descricaoSubFuncao:"Transporte Rodoviário"];
listaFuncaoSubFuncao << [funcao:"26",descricaoFuncao:"Transporte",subfuncao:"783",descricaoSubFuncao:"Transporte Ferroviário"];
listaFuncaoSubFuncao << [funcao:"26",descricaoFuncao:"Transporte",subfuncao:"784",descricaoSubFuncao:"Transporte Hidroviário"];
listaFuncaoSubFuncao << [funcao:"26",descricaoFuncao:"Transporte",subfuncao:"785",descricaoSubFuncao:"Transportes Especiais"];
listaFuncaoSubFuncao << [funcao:"26",descricaoFuncao:"Transporte",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"26",descricaoFuncao:"Transporte",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"27",descricaoFuncao:"Desporto e Lazer",subfuncao:"811",descricaoSubFuncao:"Desporto de Rendimento"];
listaFuncaoSubFuncao << [funcao:"27",descricaoFuncao:"Desporto e Lazer",subfuncao:"812",descricaoSubFuncao:"Desporto Comunitário"];
listaFuncaoSubFuncao << [funcao:"27",descricaoFuncao:"Desporto e Lazer",subfuncao:"813",descricaoSubFuncao:"Lazer"];
listaFuncaoSubFuncao << [funcao:"27",descricaoFuncao:"Desporto e Lazer",subfuncao:"122",descricaoSubFuncao:"Administração Geral"];
listaFuncaoSubFuncao << [funcao:"27",descricaoFuncao:"Desporto e Lazer",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"28",descricaoFuncao:"Encargos Especiais",subfuncao:"841",descricaoSubFuncao:"Refinanciamento da Dívida Interna"];
listaFuncaoSubFuncao << [funcao:"28",descricaoFuncao:"Encargos Especiais",subfuncao:"842",descricaoSubFuncao:"Refinanciamento da Dívida Externa"];
listaFuncaoSubFuncao << [funcao:"28",descricaoFuncao:"Encargos Especiais",subfuncao:"843",descricaoSubFuncao:"Serviço da Dívida Interna"];
listaFuncaoSubFuncao << [funcao:"28",descricaoFuncao:"Encargos Especiais",subfuncao:"844",descricaoSubFuncao:"Serviço da Dívida Externa"];
listaFuncaoSubFuncao << [funcao:"28",descricaoFuncao:"Encargos Especiais",subfuncao:"845",descricaoSubFuncao:"Outras Transferências"];
listaFuncaoSubFuncao << [funcao:"28",descricaoFuncao:"Encargos Especiais",subfuncao:"846",descricaoSubFuncao:"Outros Encargos Especiais"];
listaFuncaoSubFuncao << [funcao:"28",descricaoFuncao:"Encargos Especiais",subfuncao:"847",descricaoSubFuncao:"Transferências para a Educação Básica"];
listaFuncaoSubFuncao << [funcao:"28",descricaoFuncao:"Encargos Especiais",subfuncao:"999",descricaoSubFuncao:"Demais Subfunções"];
listaFuncaoSubFuncao << [funcao:"99",descricaoFuncao:"Reserva de Contigência",subfuncao:"999",descricaoSubFuncao:"Reserva de Contigência"];

totalEmpenhado = 0.0;
totalLiquidado = 0.0;
totalPago = 0.0;
totalRestosNaoProcessados = 0.0;
totalRestosProcessados = 0.0;
totalEmpenhadoIntra = 0.0;
totalLiquidadoIntra = 0.0;
totalPagoIntra = 0.0;
totalRestosNaoProcessadosIntra = 0.0;
totalRestosProcessadosIntra = 0.0;
entidadeId ="";
entidadeNome = "";

mapaFuncaoSubFuncao = [:]
mapaFuncaoFuncao = [:]
//Percorre a lista de Funções e Subfunções setando valor 0,00
percorrer(listaFuncaoSubFuncao){ funcaoSubfuncao ->
  
  chaveMapa = [
    chave: "$funcaoSubfuncao.funcao$funcaoSubfuncao.subfuncao"
  ];

  if(!mapaFuncaoSubFuncao[chaveMapa]){
    mapaFuncaoSubFuncao[chaveMapa] = [
      numeroFuncao: funcaoSubfuncao.funcao,
      descricaoFuncao: funcaoSubfuncao.descricaoFuncao,
      numeroSubfuncao: funcaoSubfuncao.subfuncao,
      descricaoSubFuncao: funcaoSubfuncao.descricaoSubFuncao,
      valorEmpenhado: 0.0,
      valorLiquidado: 0.0,
      valorPago: 0.0,
      restosNaoProcessados: 0.0,
      restosProcessados:0.0      
     ];  
  }

}


  
/*FONTE BALANCETE DA DESPESA*/

for(mesLoop in 1..12){

criteriosbalancete = "exercicio.ano = $p_exercicio and mes = $mesLoop";

if(p_entidadeId){
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor(""); 
  criteriosbalancete += " and entidade.id in ($p_entidadeId)";
}

fonteBalancete = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;

ordenacaobalancete = "despesa.funcao.id asc, despesa.subfuncao.id asc";
camposbalancete = "exercicio.ano, entidade(id,nome), despesa.funcao(id,numero,descricao), despesa.subfuncao(id,numero,descricao), empenho.natureza(descricao,nivel,numero),valorEmpenhado, valorLiquidado, valorPago  ";

dadosBalancete = fonteBalancete.busca(criterio: criteriosbalancete, campos: camposbalancete,ordenacao: ordenacaobalancete);

for(balancete in dadosBalancete){

  entidadeId = balancete.entidade.id;
  entidadeNome = balancete.entidade.nome;
  nroNaturezaEmpenho = balancete.empenho.natureza.numero;
  nroFuncao = balancete.despesa.funcao.numero;
  nroSubFuncao = balancete.despesa.subfuncao.numero;

  if(balancete.empenho.natureza.numero.subTexto(2,2) != '91'){
    empenhado = Numeros.arredonda(balancete.valorEmpenhado,2);
    totalEmpenhado = totalEmpenhado + empenhado;
    liquidado = Numeros.arredonda(balancete.valorLiquidado,2);   
    totalLiquidado = totalLiquidado + liquidado;
    pago = Numeros.arredonda(balancete.valorPago,2);  
    totalPago = totalPago + pago;
    totalRestosNaoProcessados = totalEmpenhado - totalLiquidado;
    totalRestosProcessados = totalLiquidado - totalPago;  
   }else { 
  //if(balancete.empenho.natureza.numero.subTexto(2,2) == '91'){
    empenhado = Numeros.arredonda(balancete.valorEmpenhado,2);   
    totalEmpenhadoIntra = totalEmpenhadoIntra + empenhado;
    liquidado = Numeros.arredonda(balancete.valorLiquidado,2);     
    totalLiquidadoIntra = totalLiquidadoIntra + liquidado;
    pago = Numeros.arredonda(balancete.valorPago,2);     
    totalPagoIntra = totalPagoIntra + pago;
    totalRestosNaoProcessadosIntra = totalEmpenhadoIntra - totalLiquidadoIntra;
    totalRestosProcessadosIntra = totalLiquidadoIntra - totalPagoIntra;
  }

  //ajusta número da Função para 2 digitos
  if(nroFuncao > 0 && nroFuncao < 10){
      nroFuncao = "0"+ nroFuncao
  }
    
  //ajusta número da Subfunção para 3 digitos  
  if(nroSubFuncao > 9 && nroSubFuncao < 100){
      nroSubFuncao = "0" + nroSubFuncao;
  }
      
  //Cria Chave para atualizar o MAPA  
    
  if(balancete.empenho.natureza.numero.subTexto(2,2) != '91'){

      chaveMapa = [
      chave : "$nroFuncao$nroSubFuncao"
    ];
    
    if(mapaFuncaoSubFuncao[chaveMapa]){
      mapaFuncaoSubFuncao[chaveMapa] << [
        valorEmpenhado: mapaFuncaoSubFuncao[chaveMapa].valorEmpenhado + balancete.valorEmpenhado,
        valorLiquidado: mapaFuncaoSubFuncao[chaveMapa].valorLiquidado + balancete.valorLiquidado,
        valorPago: mapaFuncaoSubFuncao[chaveMapa].valorPago + balancete.valorPago,
        //restosNaoProcessados: mapaFuncaoSubFuncao[chaveMapa].valorEmpenhado - mapaFuncaoSubFuncao[chaveMapa].valorLiquidado,
        //restosProcessados: mapaFuncaoSubFuncao[chaveMapa].valorLiquidado - mapaFuncaoSubFuncao[chaveMapa].valorPago
      ];
    }else{
      //Cria Chave para atualizar o mapa com os valores das demais Subfunções
      
      chaveMapa = [
      chave : "$nroFuncao"+"999"
    ];

      if(mapaFuncaoSubFuncao[chaveMapa]){
        mapaFuncaoSubFuncao[chaveMapa] << [
          valorEmpenhado: mapaFuncaoSubFuncao[chaveMapa].valorEmpenhado + balancete.valorEmpenhado,
          valorLiquidado: mapaFuncaoSubFuncao[chaveMapa].valorLiquidado + balancete.valorLiquidado,
          valorPago: mapaFuncaoSubFuncao[chaveMapa].valorPago + balancete.valorPago,
          //restosNaoProcessados: mapaFuncaoSubFuncao[chaveMapa].valorEmpenhado - mapaFuncaoSubFuncao[chaveMapa].valorLiquidado,
          //restosProcessados: mapaFuncaoSubFuncao[chaveMapa].valorLiquidado - mapaFuncaoSubFuncao[chaveMapa].valorPago
        ];
      }
    }
  }

  } // FIM DO FOR NA FONTE
} // FIM DO FOR MESES

// TOTALIZADOR GERAL
totalGeralEmpenhado = (totalEmpenhado + totalEmpenhadoIntra);
totalGeralLiquidado = (totalLiquidado + totalLiquidadoIntra);
totalGeralPago = (totalPago + totalPagoIntra);
totalGeralRPNaoProcessado = (totalRestosNaoProcessados + totalRestosNaoProcessadosIntra);
totalGeralRProcessado = (totalRestosProcessados + totalRestosProcessadosIntra);

mapaFuncaoSubFuncao.each{ a, b ->

restosNaoProcessados = (b.valorEmpenhado - b.valorLiquidado);
restosProcessados = (b.valorLiquidado - b.valorPago);

  fonte.inserirLinha([
    entidadeId: entidadeId,
    entidadeNome: entidadeNome,
    numeroFuncao: b.numeroFuncao,
    descricaoFuncao: b.descricaoFuncao,
    numeroSubfuncao: b.numeroSubfuncao,
    descricaoSubFuncao: b.descricaoSubFuncao,
    valorEmpenhado: b.valorEmpenhado,
    valorLiquidado: b.valorLiquidado,
    valorPago: b.valorPago,
    restosNaoProcessados: restosNaoProcessados,
    restosProcessados: restosProcessados,
    totalEmpenhado: totalEmpenhado,
    totalLiquidado: totalLiquidado,
    totalPago: totalPago,
    totalRestosNaoProcessados: totalRestosNaoProcessados,
    totalRestosProcessados: totalRestosProcessados,
    totalEmpenhadoIntra: totalEmpenhadoIntra,
    totalLiquidadoIntra: totalLiquidadoIntra,
    totalPagoIntra: totalPagoIntra,
    totalRestosNaoProcessadosIntra: totalRestosNaoProcessadosIntra,
    totalRestosProcessadosIntra: totalRestosProcessadosIntra,
    totalGeralEmpenhado: totalGeralEmpenhado,
    totalGeralLiquidado: totalGeralLiquidado,
    totalGeralPago: totalGeralPago,
    totalGeralRPNaoProcessado: totalGeralRPNaoProcessado,
    totalGeralRProcessado: totalGeralRProcessado,
    listaAssinaturas: listaAssinaturas
  ]);

}

retornar fonte;