// importando um componente
utilitarios = importar "utilitarios_contabil_cloud";

// Monta o objeto contendo a definição da fonte de dados
  esquema = [
  entidadeId: Esquema.caracter,
  entidadeNome: Esquema.caracter,
  numeroFuncao: Esquema.caracter,
  descricaoFuncao: Esquema.caracter,
  numeroSubfuncao: Esquema.caracter,
  descricaoSubFuncao: Esquema.caracter,
  inscritosEmExerciciosAnterioresNP: Esquema.numero,
  inscritosEm31DezembroNP: Esquema.numero,
  liquidadosNP: Esquema.numero,
  pagosNP: Esquema.numero,
  canceladosNP: Esquema.numero,
  inscritosEmExerciciosAnterioresP: Esquema.numero,
  inscritosEm31DezembroP: Esquema.numero,
  pagosP: Esquema.numero,
  canceladosP: Esquema.numero,
  numeroElemento: Esquema.caracter,
  descricaoElemento: Esquema.caracter,
  nivelElemento: Esquema.caracter,
  inscritosEmExerciciosAnterioresNPIntra: Esquema.numero,
  inscritosEm31DezembroNPIntra: Esquema.numero,
  liquidadosNPIntra: Esquema.numero,
  pagosNPIntra: Esquema.numero,
  canceladosNPintra: Esquema.numero,
  inscritosEmExerciciosAnterioresPIntra: Esquema.numero,
  inscritosEm31DezembroPIntra: Esquema.numero,
  canceladosPIntra: Esquema.numero,
  pagosPintra: Esquema.numero, 
  quebra: Esquema.caracter,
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

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

if(mostraLog){
  imprimir "PARAMETROS..."
  imprimir "p_exercicio: $p_exercicio"
  imprimir "p_consolidado: $p_consolidado"
  imprimir "p_entidadeId: $p_entidadeId"
  imprimir "codigoAssinatura: $codigoAssinatura"
}

/*  ASSINATURAS */
  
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

mapaRestosPagar = [:]

//Percorre a lista de Funções e Subfunções setando valor 0,00
percorrer(listaFuncaoSubFuncao){ funcaoSubfuncao ->
  
  chaveRestos = [
    chave: "$funcaoSubfuncao.funcao$funcaoSubfuncao.subfuncao"
  ];
  
  if(!mapaRestosPagar[chaveRestos]){
    mapaRestosPagar[chaveRestos] = [
      numeroFuncao: funcaoSubfuncao.funcao,
      descricaoFuncao: funcaoSubfuncao.descricaoFuncao,
      numeroSubfuncao: funcaoSubfuncao.subfuncao,
      descricaoSubFuncao: funcaoSubfuncao.descricaoSubFuncao,
      inscritosEmExerciciosAnterioresNP: 0.0,
      inscritosEm31DezembroNP: 0.0,
      liquidadosNP: 0.0,
      pagosNP: 0.0,
      canceladosNP: 0.0,
      inscritosEmExerciciosAnterioresP: 0.0,
      inscritosEm31DezembroP: 0.0,
      pagosP: 0.0,
      canceladosP: 0.0,      
     ];  
  }

}

  inscritosEmExerciciosAnterioresNPIntra = 0.0;
  inscritosEm31DezembroNPIntra = 0.0;
  liquidadosNPIntra = 0.0;
  pagosNPIntra = 0.0;
  canceladosNPintra = 0.0;
  inscritosEmExerciciosAnterioresPIntra = 0.0;
  inscritosEm31DezembroPIntra = 0.0;
  canceladosPIntra = 0.0;
  pagosPintra = 0.0;


// PERCORRER FONTE DE DADOS DE EMPENHOS PARA BUSCAR OS RESTOS A PAGAR DO EXERCICIO
camposEmpenho  = "exercicio.ano,entidade.id,entidade.nome,tipoRegistro,dataMovimentacao,empenho.natureza(id,numero,tipo,nivel),";
camposEmpenho += "empenho.despesa.funcao(id,numero,descricao),empenho.despesa.subfuncao(id,numero,descricao),empenho.numeroCadastro.numero,"
camposEmpenho += "empenho.exercicio.ano, anoOrigemRestosPagar,valorInscritoRestosPagarNaoProcessados,valorInscritoRestosPagarNaoProcessadosEmLiquidacao,valorInscritoRestosPagarProcessados,";
camposEmpenho += "valorCanceladoRestosPagarNaoProcessados,valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,valorCanceladoRestosPagarProcessados,valorPagoRestosPagarNaoProcessados,";
camposEmpenho += "valorPagoAnuladoRestosPagarNaoProcessados,valorPagoRestosPagarProcessados,valorPagoAnuladoRestosPagarProcessados,valorLiquidadoBruto,valorLiquidadoAnulado";


dataCriterioInicial = "$p_exercicio-01-01"; 
dataCriterioFinal = "$p_exercicio-12-31";

criterioEmpenho = "tipoRegistro = 'RESTO' and exercicio.ano = $p_exercicio and dataMovimentacao >= $dataCriterioInicial and dataMovimentacao <= $dataCriterioFinal";

if(p_entidadeId){
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor("");
  criterioEmpenho += " and entidade.id in ($p_entidadeId)";
}

ordenacaoEmpenho ="";

fonteEmpenhosRestos = Dados.contabilidade.v1.movimentacaoContabilEmpenho;

dadosEmpenhosRestos = fonteEmpenhosRestos.busca(campos: camposEmpenho,
                                                criterio: criterioEmpenho,
                                                ordenacao: ordenacaoEmpenho);

percorrer(dadosEmpenhosRestos){ restoPagar ->

  /*variaveis*/
  inscritosEmExerciciosAnterioresNP = 0.0;
  inscritosEm31DezembroNP = 0.0;
  liquidadosNP = 0.0;
  pagosNP = 0.0;
  canceladosNP = 0.0;
  inscritosEmExerciciosAnterioresP = 0.0;
  inscritosEm31DezembroP = 0.0;
  pagosP = 0.0;
  canceladosP = 0.0;
  totalinscritosEm31DezembroNP = 0.0;
   
  entidadeId = restoPagar.entidade.id;
  numeroEmpenho = restoPagar.empenho.numeroCadastro.numero;
  nivelAnalitico = restoPagar.empenho.natureza.nivel;
  numeroNaturezaAnalitica = restoPagar.empenho.natureza.numero;
  nroFuncao = restoPagar.empenho.despesa.funcao.numero;
  nroSubFuncao = restoPagar.empenho.despesa.subfuncao.numero;
 
  /*Calcula Exceto Intra*/
  if(restoPagar.empenho.natureza.numero.subTexto(2,2) != '91'){

    // Restos NÃO Processados Inscritos em Exercício Anterior
    if(restoPagar.anoOrigemRestosPagar < (restoPagar.exercicio.ano - 1)){
      inscritosEmExerciciosAnterioresNP = (Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessados,2) + Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,2));
    }
    
    // Restos NÃO Processados Inscritos em 31 Dezembro
    if(restoPagar.anoOrigemRestosPagar == (restoPagar.exercicio.ano - 1)){
      inscritosEm31DezembroNP = (Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessados,2) + Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,2));
    }
    
    // Restos NÃO Processados Liquidados
    liquidadosNP = (Numeros.arredonda(restoPagar.valorLiquidadoBruto,2) - Numeros.arredonda(restoPagar.valorLiquidadoAnulado,2));
      
    // Restos NÃO Processados Pagos
    pagosNP = (Numeros.arredonda(restoPagar.valorPagoRestosPagarNaoProcessados,2) - Numeros.arredonda(restoPagar.valorPagoAnuladoRestosPagarNaoProcessados,2));  

    // Restos NÃO Processados Cancelados  
    canceladosNP = (Numeros.arredonda(restoPagar.valorCanceladoRestosPagarNaoProcessados,2) + Numeros.arredonda(restoPagar.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,2));  
      
    // Restos PROCESSADOS Inscritos em Exercício Anterior
    if(restoPagar.anoOrigemRestosPagar < (restoPagar.exercicio.ano - 1)){
      inscritosEmExerciciosAnterioresP = Numeros.arredonda(restoPagar.valorInscritoRestosPagarProcessados,2);
    }

    // Restos PROCESSADOS Inscritos em 31 Dezembro  
    if(restoPagar.anoOrigemRestosPagar == (restoPagar.exercicio.ano - 1)){
      inscritosEm31DezembroP = Numeros.arredonda(restoPagar.valorInscritoRestosPagarProcessados,2);
    }
     
    // Restos CANCELADO Inscritos em 31 Dezembro    
    canceladosP = Numeros.arredonda(restoPagar.valorCanceladoRestosPagarProcessados,2);

    // Restos NÃO Processados Pagos  
    pagosP = (Numeros.arredonda(restoPagar.valorPagoRestosPagarProcessados,2) - Numeros.arredonda(restoPagar.valorPagoAnuladoRestosPagarProcessados,2));

  }else{

    /*Valor Total das Desepsas Intra*/
    //se(restoPagar.empenho.natureza.numero.subTexto(2,2) == '91'){
      if(restoPagar.anoOrigemRestosPagar < (restoPagar.exercicio.ano - 1)){
        inscritosEmExerciciosAnterioresNPIntra += (Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessados,2) + Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,2));
      }

      if(restoPagar.anoOrigemRestosPagar == (restoPagar.exercicio.ano - 1)){
        inscritosEm31DezembroNPIntra += (Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessados,2) + Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,2));
      }

      liquidadosNPIntra += (Numeros.arredonda(restoPagar.valorLiquidadoBruto,2) - Numeros.arredonda(restoPagar.valorLiquidadoAnulado,2));

      pagosNPIntra += (Numeros.arredonda(restoPagar.valorPagoRestosPagarNaoProcessados,2) - Numeros.arredonda(restoPagar.valorPagoAnuladoRestosPagarNaoProcessados,2));

      canceladosNPintra += (Numeros.arredonda(restoPagar.valorCanceladoRestosPagarNaoProcessados,2) + Numeros.arredonda(restoPagar.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,2));

      if(restoPagar.anoOrigemRestosPagar < (restoPagar.exercicio.ano - 1)){
        inscritosEmExerciciosAnterioresPIntra += Numeros.arredonda(restoPagar.valorInscritoRestosPagarProcessados,2);
      }

      if(restoPagar.anoOrigemRestosPagar == (restoPagar.exercicio.ano - 1)){
        inscritosEm31DezembroPIntra +=  Numeros.arredonda(restoPagar.valorInscritoRestosPagarProcessados,2);
      }

      canceladosPIntra += Numeros.arredonda(restoPagar.valorCanceladoRestosPagarProcessados,2);

      pagosPintra += (Numeros.arredonda(restoPagar.valorPagoRestosPagarProcessados,2) - Numeros.arredonda(restoPagar.valorPagoAnuladoRestosPagarProcessados,2));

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
  chaveRestos = [
    chave : "$nroFuncao$nroSubFuncao"
  ];
  
  if(mapaRestosPagar[chaveRestos]){
   mapaRestosPagar[chaveRestos] << [
    inscritosEmExerciciosAnterioresNP: mapaRestosPagar[chaveRestos].inscritosEmExerciciosAnterioresNP + inscritosEmExerciciosAnterioresNP,
    inscritosEm31DezembroNP: mapaRestosPagar[chaveRestos].inscritosEm31DezembroNP + inscritosEm31DezembroNP,
    liquidadosNP: mapaRestosPagar[chaveRestos].liquidadosNP + liquidadosNP,
    pagosNP: mapaRestosPagar[chaveRestos].pagosNP + pagosNP,
    canceladosNP: mapaRestosPagar[chaveRestos].canceladosNP + canceladosNP,
    inscritosEmExerciciosAnterioresP: mapaRestosPagar[chaveRestos].inscritosEmExerciciosAnterioresP + inscritosEmExerciciosAnterioresP,
    inscritosEm31DezembroP: mapaRestosPagar[chaveRestos].inscritosEm31DezembroP + inscritosEm31DezembroP,
    pagosP: mapaRestosPagar[chaveRestos].pagosP + pagosP,
    canceladosP: mapaRestosPagar[chaveRestos].canceladosP + canceladosP
    ]
  }else{
    //Cria Chave para atualizar o mapa com os valores das demais Subfunções
    
  chaveRestos = [
    chave : "$nroFuncao"+"999"
  ];

    if(mapaRestosPagar[chaveRestos]){
      mapaRestosPagar[chaveRestos] << [
      inscritosEmExerciciosAnterioresNP: mapaRestosPagar[chaveRestos].inscritosEmExerciciosAnterioresNP + inscritosEmExerciciosAnterioresNP,
      inscritosEm31DezembroNP: mapaRestosPagar[chaveRestos].inscritosEm31DezembroNP + inscritosEm31DezembroNP,
      liquidadosNP: mapaRestosPagar[chaveRestos].liquidadosNP + liquidadosNP,
      pagosNP: mapaRestosPagar[chaveRestos].pagosNP + pagosNP,
      canceladosNP: mapaRestosPagar[chaveRestos].canceladosNP + canceladosNP,
      inscritosEmExerciciosAnterioresP: mapaRestosPagar[chaveRestos].inscritosEmExerciciosAnterioresP + inscritosEmExerciciosAnterioresP,
      inscritosEm31DezembroP: mapaRestosPagar[chaveRestos].inscritosEm31DezembroP + inscritosEm31DezembroP,
      pagosP: mapaRestosPagar[chaveRestos].pagosP + pagosP,
      canceladosP: mapaRestosPagar[chaveRestos].canceladosP + canceladosP
      ];
    }
  }

}



mapaRestosPagar.each{ a, b ->
   
  fonte.inserirLinha([
    entidadeId: b.entidadeId,
  	numeroFuncao: b.numeroFuncao,
  	descricaoFuncao: b.descricaoFuncao,
  	numeroSubfuncao: b.numeroSubfuncao,
  	descricaoSubFuncao: b.descricaoSubFuncao,
    inscritosEmExerciciosAnterioresNP: b.inscritosEmExerciciosAnterioresNP,
    inscritosEm31DezembroNP: b.inscritosEm31DezembroNP,
    liquidadosNP: b.liquidadosNP,
    pagosNP: b.pagosNP,
    canceladosNP: b.canceladosNP,
    inscritosEmExerciciosAnterioresP: b.inscritosEmExerciciosAnterioresP,
    inscritosEm31DezembroP: b.inscritosEm31DezembroP,
    pagosP: b.pagosP,
    canceladosP: b.canceladosP,
    inscritosEmExerciciosAnterioresNPIntra: inscritosEmExerciciosAnterioresNPIntra,
  	inscritosEm31DezembroNPIntra: inscritosEm31DezembroNPIntra,
  	liquidadosNPIntra: liquidadosNPIntra,
  	pagosNPIntra: pagosNPIntra,
  	canceladosNPintra: canceladosNPintra,
  	inscritosEmExerciciosAnterioresPIntra: inscritosEmExerciciosAnterioresPIntra,
  	inscritosEm31DezembroPIntra: inscritosEm31DezembroPIntra,
  	canceladosPIntra: canceladosPIntra,
  	pagosPintra: pagosPintra,
    quebra: "1",
    listaAssinaturas: listaAssinaturas
   ]);

}

retornar fonte;