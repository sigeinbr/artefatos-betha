Fonte_Tributos = Dados.tributos.v2 ;
fonteTabelasAuxiliares = Fonte_Tributos.tabelasAuxiliares;
filtroTabelasAuxiliares = "descricao = 'Configurações REDESIM (Empreendedor Digital)'"
dadosTabelasAuxiliares = fonteTabelasAuxiliares.busca(criterio: filtroTabelasAuxiliares, primeiro:true )

buscaTabela= { NOME_TABELA ->
  buscaTabAux = Fonte_Tributos.tabelasAuxiliares.busca(criterio: "descricao = '$NOME_TABELA'", primeiro: true);
  codTab = buscaTabAux.codigoTabelaAuxiliar; 
  return codTab ;   
} 



se (!dadosTabelasAuxiliares.codigoTabelaAuxiliar) {
  
  /*Cria tabela de autenticação*/  
  
  NOME_TABELA = "Configurações REDESIM (Empreendedor Digital)";
  tabelaIntegracao = [
    descricao: NOME_TABELA,
    campos   : [
      
      [
        descricao: "Url (lote)",
        index    :  0,
        exibe    :  true,
        tamanho  :  100,
        tipo     :  "TEXTO"
      ],
      
      [
        descricao: "accessKeyId",
        index    :  1,
        exibe    :  true,
        tamanho  :  20,
        tipo     :  "TEXTO"
      ], 
      
      [
        descricao: "secretAccessKey",
        index    :  2,
        exibe    :  true,
        tamanho  :  40,
        tipo     :  "TEXTO"
      ],
      
      [
        descricao: "Url (individual)",
        index    :  3,
        exibe    :  true,
        tamanho  :  100,
        tipo     :  "TEXTO"
      ],
      
      [
        descricao: "Token Betha Sistemas",
        index    :  4,
        exibe    :  true,
        tamanho  :  100,
        tipo     :  "TEXTO"
      ],
      
      [
        descricao: "Link Cidadão Web",
        index    :  5,
        exibe    :  true,
        tamanho  :  150,
        tipo     :  "TEXTO"
      ],
      [
        descricao: "Emite Alvará Cidadão Web (Sim/Não)",
        index    :  6,
        exibe    :  true,
        tamanho  :  3,
        tipo     :  "TEXTO"
      ],
      [
        descricao: "Usuários a serem notificados (inconsistências)",
        index    :  7,
        exibe    :  true,
        tamanho  :  500,
        tipo     :  "TEXTO"
      ],
      [
        descricao: "Quantidade de empresas por busca",
        index    :  8,
        exibe    :  true,
        tipo     :  "NUMERO"
      ],
    ]
  ]
  
  retorno = Fonte_Tributos.tabelasAuxiliares.cria(conteudo: tabelaIntegracao);
  
  /*Cria tabela de eventos*/   
  NOME_TABELA = "Informações complementares REDESIM(Empreendedor Digital)";
  tabelaIntegracao = [
    descricao: NOME_TABELA,
    campos   : [
      [
        descricao: "Código",
        index    :  0,
        exibe    : false,
        tamanho  :  3,
        tipo     :  "TEXTO"
      ],
      
      [
        descricao: "Dado complementar",
        index    :  1,
        exibe    :  true,
        tamanho  :  100,
        tipo     :  "TEXTO"
      ],
      
      [
        descricao: "Descrição",
        index    :  2,
        exibe    :  true,
        tamanho  :  500,
        tipo     :  "TEXTO"
      ],
      
      
      
      [
        descricao: "Sequencial",
        index    :  3,
        exibe    :  false,
        tamanho  :  9,
        tipo     :  "TEXTO"
      ]
      
    ]
  ]
  retorno = Fonte_Tributos.tabelasAuxiliares.cria(conteudo: tabelaIntegracao);
  
  //Preenche dados na tabela de eventos
  dadosTabela=[];
  dadosTabela << [campo1:'001', campo3: 'ENTRADA DE SÓCIO/ADMINISTRADOR', campo2: 'Evento']
  dadosTabela << [campo1:'002', campo3: 'ALTERAÇÃO DA DATA DE INCLUSÃO', campo2: 'Evento']
  dadosTabela << [campo1:'003', campo3: 'ALTERAÇÃO DE DADOS DO SÓCIO/ADMINISTRADOR', campo2: 'Evento']
  dadosTabela << [campo1:'005', campo3: 'SAÍDA DE SÓCIO/ADMINISTRADOR', campo2: 'Evento']
  dadosTabela << [campo1:'006', campo3: 'ALTERAÇÃO DA DATA DE EXCLUSÃO', campo2: 'Evento']
  dadosTabela << [campo1:'007', campo3: 'ALTERAÇÃO DA DATA DE INCLUSÃO DE SÓCIO/ADMINISTRADOR EXCLUÍDO', campo2: 'Evento']
  dadosTabela << [campo1:'008', campo3: 'EXCLUSÃO DE REGISTRO DE SÓCIO/ADMINISTRADOR', campo2: 'Evento']
  dadosTabela << [campo1:'010', campo3: 'INFORMAÇÃO DE SÓCIO PARA CONFERÊNCIA COM A BASE CNPJ', campo2: 'Evento']
  dadosTabela << [campo1:'011', campo3: 'ENTRADA DO BENEFICIÁRIO FINAL', campo2: 'Evento']
  dadosTabela << [campo1:'012', campo3: 'ALTERAÇÃO DE DADOS DO BENEFICIÁRIO FINAL', campo2: 'Evento']
  dadosTabela << [campo1:'013', campo3: 'SAÍDA DO BENEFICIÁRIO FINAL', campo2: 'Evento']
  dadosTabela << [campo1:'052', campo3: 'REATIVAÇÃO - ARTIGO 60 LEI 8.934/94', campo2: 'Evento']
  dadosTabela << [campo1:'101', campo3: 'INSCRIÇÃO DE PRIMEIRO ESTABELECIMENTO', campo2: 'Evento']
  dadosTabela << [campo1:'102', campo3: 'INSCRIÇÃO DOS DEMAIS ESTABELECIMENTOS', campo2: 'Evento']
  dadosTabela << [campo1:'103', campo3: 'INSCRIÇÃO DE ESTABELECIMENTO FILIAL DE EMPRESA BRASILEIRA NO EXTERIOR', campo2: 'Evento']
  dadosTabela << [campo1:'105', campo3: 'INSCRIÇÃO DE EMBAIXADA/CONSULADO/REPRESENTAÇÕES DO GOVERNO NO EXTERIOR', campo2: 'Evento']
  dadosTabela << [campo1:'106', campo3: 'INSCRIÇÃO DE MISSÕES DIPL./REPART. CONSUL./REPRES. DE ÓRGÃOS INTERNACIONAIS', campo2: 'Evento']
  dadosTabela << [campo1:'107', campo3: 'INSCRIÇÃO DE PESSOA JURÍDICA DOMICILIADA NO EXTERIOR', campo2: 'Evento']
  dadosTabela << [campo1:'109', campo3: 'INSCRIÇÃO DE INCORPORAÇÃO IMOBILIÁRIA (PATRIMÔNIO DE AFETAÇÃO)', campo2: 'Evento']
  dadosTabela << [campo1:'110', campo3: 'INSCRIÇÃO DE PRODUTOR RURAL (PRIMEIRO ESTABELECIMENTO)', campo2: 'Evento']
  dadosTabela << [campo1:'111', campo3: 'INSCRIÇÃO DE PRODUTOR RURAL (DEMAIS ESTABELECIMENTOS)', campo2: 'Evento']
  dadosTabela << [campo1:'150', campo3: 'PROTEÇÃO DE NOME EMPRESARIAL', campo2: 'Evento']
  dadosTabela << [campo1:'202', campo3: 'ALTERAÇÃO DA PESSOA FÍSICA RESPONSÁVEL PERANTE O CNPJ', campo2: 'Evento']
  dadosTabela << [campo1:'203', campo3: 'EXCLUSÃO DO TÍTULO DO ESTABELECIMENTO (NOME DE FANTASIA)', campo2: 'Evento']
  dadosTabela << [campo1:'204', campo3: 'CISÃO PARCIAL (ESPECÍFICO PARA A SUCEDIDA)', campo2: 'Evento']
  dadosTabela << [campo1:'206', campo3: 'DESCLASSIFICAÇÃO COMO ESTABELECIMENTO UNIFICADOR', campo2: 'Evento']
  dadosTabela << [campo1:'209', campo3: 'ALTERAÇÃO DE ENDEREÇO ENTRE MUNICÍPIOS DENTRO DO MESMO ESTADO', campo2: 'Evento']
  dadosTabela << [campo1:'210', campo3: 'ALTERAÇÃO DE ENDEREÇO ENTRE ESTADOS', campo2: 'Evento']
  dadosTabela << [campo1:'211', campo3: 'ALTERAÇÃO DE ENDEREÇO DENTRO DO MESMO MUNICÍPIO', campo2: 'Evento']
  dadosTabela << [campo1:'214', campo3: 'ALTERAÇÃO DE TELEFONE (DDD/TELEFONE)', campo2: 'Evento']
  dadosTabela << [campo1:'215', campo3: 'EXCLUSÃO DE TELEFONE (DDD/TELEFONE)', campo2: 'Evento']
  dadosTabela << [campo1:'216', campo3: 'ALTERAÇÃO DE FAX (DDD/FAX)', campo2: 'Evento']
  dadosTabela << [campo1:'217', campo3: 'EXCLUSÃO DE FAX (DDD/FAX)', campo2: 'Evento']
  dadosTabela << [campo1:'218', campo3: 'ALTERAÇÃO DE CORREIO ELETRÔNICO', campo2: 'Evento']
  dadosTabela << [campo1:'219', campo3: 'EXCLUSÃO DE CORREIO ELETRÔNICO', campo2: 'Evento']
  dadosTabela << [campo1:'220', campo3: 'ALTERAÇÃO DO NOME EMPRESARIAL  (FIRMA OU DENOMINAÇÃO)', campo2: 'Evento']
  dadosTabela << [campo1:'221', campo3: 'ALTERAÇÃO DO TÍTULO DO ESTABELECIMENTO (NOME DE FANTASIA)', campo2: 'Evento']
  dadosTabela << [campo1:'222', campo3: 'ENQUADRAMENTO / REENQUADRAMENTO / DESENQUADRAMENTO DE ME/EPP', campo2: 'Evento']
  dadosTabela << [campo1:'224', campo3: 'ALTERAÇÃO DO CONTABILISTA RESPONSÁVEL PELA ORGANIZAÇÃO CONTÁBIL PERANTE O CRC', campo2: 'Evento']
  dadosTabela << [campo1:'225', campo3: 'ALTERAÇÃO DA NATUREZA JURÍDICA', campo2: 'Evento']
  dadosTabela << [campo1:'230', campo3: 'ALTERAÇÃO DA QUALIFICAÇÃO DA PESSOA FÍSICA RESPONSÁVEL PERANTE O CNPJ', campo2: 'Evento']
  dadosTabela << [campo1:'232', campo3: 'ALTERAÇÃO DO CONTABILISTA OU DA EMPRESA DE CONTABILIDADE', campo2: 'Evento']
  dadosTabela << [campo1:'233', campo3: 'EXCLUSÃO DO CONTABILISTA OU DA EMPRESA DE CONTABILIDADE', campo2: 'Evento']
  dadosTabela << [campo1:'235', campo3: 'ALTERAÇÃO DO ADMINISTRADOR DE EMPRESAS (FUNDOS/CLUBES E EQUIPARADAS)', campo2: 'Evento']
  dadosTabela << [campo1:'237', campo3: 'INDICAÇÃO DE PREPOSTO', campo2: 'Evento']
  dadosTabela << [campo1:'238', campo3: 'SUBSTITUIÇÃO DE PREPOSTO', campo2: 'Evento']
  dadosTabela << [campo1:'239', campo3: 'EXCLUSÃO DO PREPOSTO', campo2: 'Evento']
  dadosTabela << [campo1:'240', campo3: 'RENÚNCIA DO PREPOSTO', campo2: 'Evento']
  dadosTabela << [campo1:'241', campo3: 'EQUIPARAÇÃO, POR OPÇÃO, A ESTABELECIMENTO INDUSTRIAL', campo2: 'Evento']
  dadosTabela << [campo1:'242', campo3: 'DESISTÊNCIA DA EQUIPARAÇÃO, POR OPÇÃO, A ESTABELECIMENTO INDUSTRIAL', campo2: 'Evento']
  dadosTabela << [campo1:'243', campo3: 'ALTERAÇÃO DE ENDEREÇO DE PESSOA JURÍDICA DOMICILIADA NO EXTERIOR', campo2: 'Evento']
  dadosTabela << [campo1:'244', campo3: 'ALTERAÇÃO DE ATIVIDADES ECONOMICAS (PRINCIPAL E SECUNDÁRIAS)', campo2: 'Evento']
  dadosTabela << [campo1:'246', campo3: 'INDICAÇÃO DE ESTABELECIMENTO MATRIZ', campo2: 'Evento']
  dadosTabela << [campo1:'247', campo3: 'ALTERAÇÃO DE CAPITAL SOCIAL', campo2: 'Evento']
  dadosTabela << [campo1:'248', campo3: 'ALTERAÇÃO DO TIPO DE UNIDADE', campo2: 'Evento']
  dadosTabela << [campo1:'249', campo3: 'ALTERAÇÃO DA FORMA DE ATUAÇÃO', campo2: 'Evento']
  dadosTabela << [campo1:'250', campo3: 'ALTERAÇÃO DO VÍNCULO COM O IMÓVEL', campo2: 'Evento']
  dadosTabela << [campo1:'251', campo3: 'ALTERAÇÃO DA DATA DE VALIDADE DA INSCRIÇÃO', campo2: 'Evento']
  dadosTabela << [campo1:'252', campo3: 'ALTERAÇÃO DO NIRF', campo2: 'Evento']
  dadosTabela << [campo1:'253', campo3: 'ALTERAÇÃO DO PROPRIETÁRIO', campo2: 'Evento']
  dadosTabela << [campo1:'254', campo3: 'ALTERAÇÃO DO NOME EMPRESARIAL (ESPECÍFICO PARA PRODUTOR RURAL)', campo2: 'Evento']
  dadosTabela << [campo1:'255', campo3: 'EXCLUSÃO DE NIRE', campo2: 'Evento']
  dadosTabela << [campo1:'256', campo3: 'ALTERAÇÃO DA INSCRIÇÃO ESTADUAL ANTERIOR', campo2: 'Evento']
  dadosTabela << [campo1:'257', campo3: 'ALTERAÇÃO DO NÚMERO DE REGISTRO NO ÓRGÃO COMPETENTE', campo2: 'Evento']
  dadosTabela << [campo1:'260', campo3: 'ALTERAÇÃO/INCLUSÃO DE ENTE FEDERATIVO RESPONSÁVEL', campo2: 'Evento']
  dadosTabela << [campo1:'261', campo3: 'EXCLUSÃO DO NÚMERO DE REGISTRO NO ÓRGÃO COMPETENTE', campo2: 'Evento']
  dadosTabela << [campo1:'262', campo3: 'ALTERAÇÃO DA DEPENDÊNCIA ORÇAMENTÁRIA', campo2: 'Evento']
  dadosTabela << [campo1:'263', campo3: 'ALTERAÇÃO DO RESPONSÁVEL - PRODUTOR RURAL', campo2: 'Evento']
  dadosTabela << [campo1:'264', campo3: 'ALTERAÇÃO DE TIPO DE PRODUTOR RURAL (INDIVIDUAL OU SOCIEDADE)', campo2: 'Evento']
  dadosTabela << [campo1:'265', campo3: 'RENÚNCIA/ EXCLUSÃO DO REPRESENTANTE', campo2: 'Evento']
  dadosTabela << [campo1:'266', campo3: 'ATUALIZAÇÃO DE CEP DA PESSOA JURÍDICA', campo2: 'Evento']
  dadosTabela << [campo1:'267', campo3: 'INFORMAÇÕES DE BENEFICIÁRIO FINAL', campo2: 'Evento']
  dadosTabela << [campo1:'268', campo3: 'ALTERAÇÃO DO ENDEREÇO DE CORRESPONDÊNCIA', campo2: 'Evento']
  dadosTabela << [campo1:'303', campo3: 'EXCLUSÃO SIMPLES FEDERAL POR DÉBITO P/ COM FAZENDA NACIONAL OU PREVIDÊNCIA  SOCIAL', campo2: 'Evento']
  dadosTabela << [campo1:'304', campo3: 'EXCLUSÃO DO SIMPLES FEDERAL POR  ULTRAPASSAR OS LIMITES DE RECEITA BRUTA', campo2: 'Evento']
  dadosTabela << [campo1:'305', campo3: 'EXCLUSÃO DO SIMPLES FEDERAL POR TRANSFORMAÇÃO PARA A FORMA DE SOCIEDADE POR AÇÕES', campo2: 'Evento']
  dadosTabela << [campo1:'306', campo3: 'EXCLUSÃO DO SIMPLES FEDERAL POR EXERCÍCIO DE ATIVIDADE ECONÔMICA VEDADA', campo2: 'Evento']
  dadosTabela << [campo1:'307', campo3: 'EXCLUSÃO DO SIMPLES FEDERAL POR INGRESSO DE SÓCIO ESTRANGEIRO RESIDENTE NO EXTERIOR', campo2: 'Evento']
  dadosTabela << [campo1:'308', campo3: 'EXCLUSÃO SIMPLES FEDERAL POR TRANSF. FILIAL,SUC.,AG. OU REPRES. DE PJ COM SEDE NO EXTERIOR', campo2: 'Evento']
  dadosTabela << [campo1:'309', campo3: 'EXCLUSÃO DO SIMPLES FEDERAL POR PARTICIPAÇÃO NO CAPITAL DE OUTRA PESSOA JURÍDICA', campo2: 'Evento']
  dadosTabela << [campo1:'310', campo3: 'EXCLUSÃO SIMPLES FEDERAL POR EXIST. TITULAR/SÓCIO REALIZE GASTOS INCOMP. COM  RENDIMENTOS DECLARADOS', campo2: 'Evento']
  dadosTabela << [campo1:'311', campo3: 'EXCLUSÃO SIMPLES FEDERAL POR PARTICIPAÇÃO DO TITULAR OU SÓCIO NO CAPITAL DE OUTRA EMPRESA', campo2: 'Evento']
  dadosTabela << [campo1:'312', campo3: 'EXCLUSÃO SIMPLES FEDERAL POR PARTICIPAÇÃO DE OUTRA PESSOA JURÍDICA NO CAPITAL DA EMPRESA', campo2: 'Evento']
  dadosTabela << [campo1:'313', campo3: 'EXCLUSÃO DO SIMPLES FEDERAL POR RECEITA DE VENDA DE BENS IMPORTADOS SUPERIOR AO LIMITE', campo2: 'Evento']
  dadosTabela << [campo1:'314', campo3: 'EXCLUSÃO DO SIMPLES FEDERAL POR PRÁTICA DE EMBARAÇO OU RESISTÊNCIA À FISCALIZAÇÃO', campo2: 'Evento']
  dadosTabela << [campo1:'315', campo3: 'EXCLUSÃO DO SIMPLES FEDERAL RETROATIVA À DATA DA OPÇÃO / ABERTURA', campo2: 'Evento']
  dadosTabela << [campo1:'316', campo3: 'ALTERAÇÃO DE TRIBUTOS DO SIMPLES FEDERAL', campo2: 'Evento']
  dadosTabela << [campo1:'317', campo3: 'DESFAZ EXCLUSÃO INDEVIDA', campo2: 'Evento']
  dadosTabela << [campo1:'318', campo3: 'DESFAZ INCLUSÃO INDEVIDA', campo2: 'Evento']
  dadosTabela << [campo1:'319', campo3: 'INCLUSÃO NO SIMPLES FEDERAL POR DECISÃO ADMINISTRATIVA', campo2: 'Evento']
  dadosTabela << [campo1:'320', campo3: 'INCLUSÃO NO SIMPLES FEDERAL POR MANDADO JUDICIAL', campo2: 'Evento']
  dadosTabela << [campo1:'321', campo3: 'EXCLUSÃO DO SIMPLES FEDERAL POR DECISÃO ADMINISTRATIVA', campo2: 'Evento']
  dadosTabela << [campo1:'322', campo3: 'EXCLUSÃO SIMPLES FEDERAL EMPRESA RESULTANTE CISÃO OU QUALQUER FORMA DE DESMEMBRAMENTO', campo2: 'Evento']
  dadosTabela << [campo1:'325', campo3: 'EXCLUSÃO DO SIMPLES FEDERAL POR INDUSTRIALIZAR BEBIDAS OU CIGARROS', campo2: 'Evento']
  dadosTabela << [campo1:'327', campo3: 'EVENTO DE ALTERAÇÃO DE PERÍODO DO SIMPLES NACIONAL', campo2: 'Evento']
  dadosTabela << [campo1:'405', campo3: 'DECRETAÇÃO DE FALÊNCIA', campo2: 'Evento']
  dadosTabela << [campo1:'406', campo3: 'REABILITAÇÃO DE FALÊNCIA', campo2: 'Evento']
  dadosTabela << [campo1:'407', campo3: 'ESPÓLIO DE EMPRESÁRIO, EMPRESA INDIVIDUAL IMOBILIÁRIA, EIRELI OU TITULAR DE EMPRESA UNIPESSOAL DE ADVOCACIA', campo2: 'Evento']
  dadosTabela << [campo1:'408', campo3: 'TÉRMINO DE LIQUIDAÇÃO', campo2: 'Evento']
  dadosTabela << [campo1:'410', campo3: 'INÍCIO DA INTERVENÇÃO', campo2: 'Evento']
  dadosTabela << [campo1:'411', campo3: 'ENCERRAMENTO DA INTERVENÇÃO', campo2: 'Evento']
  dadosTabela << [campo1:'412', campo3: 'INTERRUPÇÃO TEMPORÁRIA DE ATIVIDADES', campo2: 'Evento']
  dadosTabela << [campo1:'413', campo3: 'REINÍCIO DAS ATIVIDADES INTERROMPIDAS TEMPORARIAMENTE', campo2: 'Evento']
  dadosTabela << [campo1:'414', campo3: 'RESTABELECIMENTO DE INSCRIÇÃO DA ENTIDADE', campo2: 'Evento']
  dadosTabela << [campo1:'415', campo3: 'RESTABELECIMENTO DE INSCRIÇÃO DE FILIAL', campo2: 'Evento']
  dadosTabela << [campo1:'416', campo3: 'INÍCIO DE LIQUIDAÇÃO JUDICIAL', campo2: 'Evento']
  dadosTabela << [campo1:'417', campo3: 'INÍCIO DE LIQUIDAÇÃO EXTRAJUDICIAL', campo2: 'Evento']
  dadosTabela << [campo1:'418', campo3: 'RECUPERAÇÃO JUDICIAL', campo2: 'Evento']
  dadosTabela << [campo1:'419', campo3: 'ENCERRAMENTO DE RECUPERAÇÃO JUDICIAL', campo2: 'Evento']
  dadosTabela << [campo1:'510', campo3: 'EXTINÇÃO POR DETERMINAÇÃO JUDICIAL', campo2: 'Evento']
  dadosTabela << [campo1:'514', campo3: 'ANULAÇÃO DE INSCRIÇÃO INDEVIDA', campo2: 'Evento']
  dadosTabela << [campo1:'516', campo3: 'ANULAÇÃO POR VÍCIO', campo2: 'Evento']
  dadosTabela << [campo1:'517', campo3: 'PEDIDO DE BAIXA', campo2: 'Evento']
  dadosTabela << [campo1:'518', campo3: 'BAIXA - OMISSÃO CONTUMAZ', campo2: 'Evento']
  dadosTabela << [campo1:'519', campo3: 'BAIXA - INEXISTÊNCIA DE FATO', campo2: 'Evento']
  dadosTabela << [campo1:'522', campo3: 'BAIXA - INAPTIDÃO', campo2: 'Evento']
  dadosTabela << [campo1:'523', campo3: 'BAIXA - REGISTRO CANCELADO', campo2: 'Evento']
  dadosTabela << [campo1:'601', campo3: 'INSCRIÇÃO NO ESTADO', campo2: 'Evento']
  dadosTabela << [campo1:'602', campo3: 'INSCRIÇÃO DE SUBSTITUTO TRIBUTÁRIO NO ESTADO', campo2: 'Evento']
  dadosTabela << [campo1:'603', campo3: 'REATIVAÇÃO DA INSCRIÇÃO NO ESTADO', campo2: 'Evento']
  dadosTabela << [campo1:'604', campo3: 'PEDIDO DE BAIXA EXCLUSIVAMENTE NO ESTADO', campo2: 'Evento']
  dadosTabela << [campo1:'605', campo3: 'ALTERAÇÃO DO ENDEREÇO DE CORRESPONDÊNCIA', campo2: 'Evento']
  dadosTabela << [campo1:'606', campo3: 'INSCRIÇÃO NO ESTADO PARA ESTABELECIMENTO QUE ESTÁ LOCALIZADO EM OUTRO ESTADO, EXCETO SUBST. TRIB.', campo2: 'Evento']
  dadosTabela << [campo1:'607', campo3: 'PEDIDO DE BAIXA DE SUBSTITUTO TRIBUTÁRIO', campo2: 'Evento']
  dadosTabela << [campo1:'608', campo3: 'REATIVAÇÃO DE SUBSTITUTO TRIBUTÁRIO NO ESTADO', campo2: 'Evento']
  dadosTabela << [campo1:'611', campo3: 'ALTERAÇÃO DO REGIME DE APURAÇÃO NO ESTADO', campo2: 'Evento']
  dadosTabela << [campo1:'612', campo3: 'ALTERAÇÃO DE DADOS DA LICENÇA AMBIENTAL', campo2: 'Evento']
  dadosTabela << [campo1:'613', campo3: 'ALTERAÇÃO DA CONDIÇÃO DE SUBSTITUTO TRIBUTÁRIO', campo2: 'Evento']
  dadosTabela << [campo1:'621', campo3: 'ALTERAÇÃO DE CONDIÇÃO / REGIME DE APURAÇÃO', campo2: 'Evento']
  dadosTabela << [campo1:'624', campo3: 'ALTERAÇÃO DA LOCALIZAÇÃO', campo2: 'Evento']
  dadosTabela << [campo1:'625', campo3: 'OPÇÃO OU EXCLUSÃO DA INSCRIÇÃO ÚNICA', campo2: 'Evento']
  dadosTabela << [campo1:'626', campo3: 'INCLUSÃO DE ESTABELECIMENTO DA INSCRIÇÃO ÚNICA', campo2: 'Evento']
  dadosTabela << [campo1:'627', campo3: 'EXCLUSÃO DE ESTABELECIMENTO DA INSCRIÇÃO ÚNICA', campo2: 'Evento']
  dadosTabela << [campo1:'628', campo3: 'ALTERAÇÃO DO TIPO DE CONTRIBUINTE', campo2: 'Evento']
  dadosTabela << [campo1:'629', campo3: 'ALTERAÇÃO DA OPÇÃO POR LIVROS/DOCUMENTOS ELETRÔNICOS', campo2: 'Evento']
  dadosTabela << [campo1:'630', campo3: 'ALTERAÇÃO DA PERMANÊNCIA DE LIVROS FISCAIS', campo2: 'Evento']
  dadosTabela << [campo1:'632', campo3: 'ALTERAÇÃO DO TIPO DE CONVÊNIO / PROTOCOLO DE SUBSTITUIÇÃO TRIBUTÁRIA', campo2: 'Evento']
  dadosTabela << [campo1:'633', campo3: 'ALTERAÇÃO DO PROCURADOR NO ESTADO', campo2: 'Evento']
  dadosTabela << [campo1:'701', campo3: 'ALTERAÇÃO DO ENDEREÇO RESIDENCIAL (EVENTO EXCLUSIVO DO MEI)', campo2: 'Evento']
  dadosTabela << [campo1:'702', campo3: 'ALTERAÇÃO DO REGISTRO DE IDENTIDADE (EVENTO EXCLUSIVO DO MEI)', campo2: 'Evento']
  dadosTabela << [campo1:'703', campo3: 'ALTERAÇÃO DO CÓDIGO DE OCUPAÇÃO (PRINCIPAL E SECUNDÁRIO) (EVENTO EXCLUSIVO DO MEI)', campo2: 'Evento']
  dadosTabela << [campo1:'801', campo3: 'INSCRIÇÃO NO MUNICÍPIO', campo2: 'Evento']
  dadosTabela << [campo1:'802', campo3: 'INSCRIÇÃO MUNICIPAL VINCULADA A CNPJ JÁ CADASTRADO PARA OUTRO ESTABELECIMENTO', campo2: 'Evento']
  dadosTabela << [campo1:'803', campo3: 'INSCRIÇÃO PARA ESTABELECIMENTO SEDIADO EM OUTRO MUNICÍPIO', campo2: 'Evento']
  dadosTabela << [campo1:'804', campo3: 'PEDIDO DE BAIXA EXCLUSIVAMENTE NO MUNICÍPIO', campo2: 'Evento']
  dadosTabela << [campo1:'805', campo3: 'CORREÇÃO DO NÚMERO DE INSCRIÇÃO IMOBILIÁRIA', campo2: 'Evento']
  dadosTabela << [campo1:'806', campo3: 'ALTERAÇÃO DE ÁREA', campo2: 'Evento']
  dadosTabela << [campo1:'808', campo3: 'RENOVAÇÃO DO TVL (ALVARÁ)', campo2: 'Evento']
  dadosTabela << [campo1:'809', campo3: 'INFORMAÇÃO DE CÓDIGO DE ANÚNCIO', campo2: 'Evento']
  dadosTabela << [campo1:'810', campo3: 'INSCRIÇÃO NO MUNICÍPIO DE SÃO PAULO PARA ESTABELECIMENTO SEDIADO EM OUTRO MUNICÍPIO', campo2: 'Evento']
  dadosTabela << [campo1:'811', campo3: 'INFORMAÇÃO DO NÚMERO CCM CENTRALIZADOR', campo2: 'Evento']
  dadosTabela << [campo1:'812', campo3: 'ALTERAÇÃO DO ENDEREÇO DO ESTABELECIMENTO VINCULADO', campo2: 'Evento']
  dadosTabela << [campo1:'813', campo3: 'ALTERAÇÃO DO TELEFONE DO ESTABELECIMENTO VINCULADO', campo2: 'Evento']
  dadosTabela << [campo1:'814', campo3: 'ALTERAÇÃO DO REGIME DE TRIBUTAÇÃO', campo2: 'Evento']
  dadosTabela << [campo1:'850', campo3: 'ALVARÁ MUNICIPAL', campo2: 'Evento']
  dadosTabela << [campo1:'851', campo3: 'ALVARÁ SANITÁRIO MUNICIPAL', campo2: 'Evento']
  dadosTabela << [campo1:'852', campo3: 'ALVARÁ DO MEIO AMBIENTE MUNICIPAL', campo2: 'Evento']
  dadosTabela << [campo1:'853', campo3: 'LICENCIAMENTO DE TRANSPORTES', campo2: 'Evento']
  dadosTabela << [campo1:'901', campo3: 'INCLUSÃO DE CNPJ - MATRIZ OU FILIAL', campo2: 'Evento']
  dadosTabela << [campo1:'902', campo3: 'INSCRIÇÃO DE ESTABELECIMENTO POR DETERMINAÇÃO JUDICIAL', campo2: 'Evento']
  dadosTabela << [campo1:'906', campo3: 'ANULAÇÃO POR MULTIPLICIDADE DE INSCRIÇÃO', campo2: 'Evento']
  dadosTabela << [campo1:'909', campo3: 'RESTAURAÇÃO DA SITUAÇÃO CADASTRAL ANTERIOR', campo2: 'Evento']
  dadosTabela << [campo1:'910', campo3: 'ALTERAÇÃO DE DATA DE ABERTURA', campo2: 'Evento']
  dadosTabela << [campo1:'912', campo3: 'SUSPENSÃO - BAIXA RECEPCIONADA (EM ANÁLISE)', campo2: 'Evento']
  dadosTabela << [campo1:'913', campo3: 'SUSPENSÃO - BAIXA INDEFERIDA', campo2: 'Evento']
  dadosTabela << [campo1:'915', campo3: 'SUSPENSÃO - INEXISTÊNCIA DE FATO', campo2: 'Evento']
  dadosTabela << [campo1:'916', campo3: 'INAPTIDÃO - INEXISTÊNCIA DE FATO', campo2: 'Evento']
  dadosTabela << [campo1:'922', campo3: 'DESFAZ INAPTIDÃO POR DETERMINAÇÃO JUDICIAL', campo2: 'Evento']
  dadosTabela << [campo1:'923', campo3: 'ALTERAÇÃO DE DATA DE PUBLICAÇÃO / DATA DE EFEITO', campo2: 'Evento']
  dadosTabela << [campo1:'924', campo3: 'CORREÇÃO DA DATA DE BAIXA', campo2: 'Evento']
  dadosTabela << [campo1:'926', campo3: 'DESFAZ CISÃO PARCIAL', campo2: 'Evento']
  dadosTabela << [campo1:'927', campo3: 'SUSPENSÃO - INDÍCIO DE INTERPOSIÇÃO FRAUDULENTA', campo2: 'Evento']
  dadosTabela << [campo1:'928', campo3: 'SUSPENSÃO - FALTA DE PLURALIDADE DE SÓCIOS', campo2: 'Evento']
  dadosTabela << [campo1:'929', campo3: 'CORREÇÃO DA DATA DE RESPONSABILIDADE', campo2: 'Evento']
  dadosTabela << [campo1:'938', campo3: 'SUSPENSÃO - DETERMINAÇÃO JUDICIAL', campo2: 'Evento']
  dadosTabela << [campo1:'939', campo3: 'INAPTIDÃO - OMISSÃO DE DECLARAÇÕES', campo2: 'Evento']
  dadosTabela << [campo1:'940', campo3: 'INAPTIDÃO - LOCALIZAÇÃO DESCONHECIDA', campo2: 'Evento']
  dadosTabela << [campo1:'941', campo3: 'SUBSTITUIÇÃO/ELIMINAÇÃO DO REGISTRO DE RESPONSABILIDADE', campo2: 'Evento']
  dadosTabela << [campo1:'942', campo3: 'SUSPENSÃO – INCONSISTÊNCIA CADASTRAL', campo2: 'Evento']
  dadosTabela << [campo1:'990', campo3: 'CORREÇÃO DE DADOS CADASTRAIS NO ÓRGÃO DE REGISTRO', campo2: 'Evento']
  dadosTabela << [campo1:'996', campo3: 'INSCRIÇÃO MEIO AMBIENTE', campo2: 'Evento']
  dadosTabela << [campo1:'997', campo3: 'INSCRIÇÃO BOMBEIROS', campo2: 'Evento']
  dadosTabela << [campo1:'998', campo3: 'INSCRIÇÃO VIGILÂNCIA SANITÁRIA', campo2: 'Evento']
  dadosTabela << [campo1:'999', campo3: 'LICENCIAMENTO DE ESTABELECIMENTO ANTERIORMENTE REGISTRADO (LEGADO)', campo2: 'Evento']
  dadosTabela << [campo1:'998', campo3: 'INSCRIÇÃO VIGILÂNCIA SANITÁRIA', campo2: 'Evento']
  dadosTabela << [campo1:'999', campo3: 'LICENCIAMENTO DE ESTABELECIMENTO ANTERIORMENTE REGISTRADO (LEGADO)', campo2: 'Evento']
  
  //Preenche dados na tabela de tipos de logradouros
  
  dadosTabela << [campo1:'1 AT', campo3: '1O ALTO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'1 AV', campo3: '1A AVENIDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'1 BC', campo3: '1O BECO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'1 LD', campo3: '1A LADEIRA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'1 TV', campo3: '1A TRAVESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'1 VL', campo3: '1A VILA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'10 R', campo3: '10A RUA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'10AV', campo3: '10A AVENIDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'10TV', campo3: '10A TRAVESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'11 R', campo3: '11A RUA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'11AV', campo3: '11A AVENIDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'11TV', campo3: '11A TRAVESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'12 R', campo3: '12A RUA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'12TV', campo3: '12A TRAVESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'13TV', campo3: '13A TRAVESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'14TV', campo3: '14A TRAVESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'15TV', campo3: '15A TRAVESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'16TV', campo3: '16A TRAVESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'17TV', campo3: '17A TRAVESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'18TV', campo3: '18A TRAVESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'19TV', campo3: '19A TRAVESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'1A R', campo3: '1A RUA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'1PAR', campo3: '1A PARALELA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'1PRQ', campo3: '1O PARQUE', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'1SUB', campo3: '1A SUBIDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'1TVR', campo3: '1A TRAV. DA RODOVIA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'2 AT', campo3: '2O ALTO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'2 AV', campo3: '2A AVENIDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'2 BC', campo3: '2O BECO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'2 LD', campo3: '2A LADEIRA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'2 TV', campo3: '2A TRAVESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'2 VL', campo3: '2A VILA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'20TV', campo3: '20A TRAVESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'21TV', campo3: '21A TRAVESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'22TV', campo3: '22A TRAVESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'2A',   campo3: '2A ALAMEDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'2A R', campo3: '2A RUA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'2PAR', campo3: '2A PARALELA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'2PRQ', campo3: '2O PARQUE', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'2SUB', campo3: '2A SUBIDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'2TVR', campo3: '2A TRAV. DA RODOVIA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'3 AT', campo3: '3O ALTO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'3 AV', campo3: '3A AVENIDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'3 BC', campo3: '3O BECO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'3 LD', campo3: '3A LADEIRA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'3 TV', campo3: '3A TRAVESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'3 VL', campo3: '3A VILA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'3A R', campo3: '3A RUA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'3PAR', campo3: '3A PARALELA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'3PRQ', campo3: '3O PARQUE', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'3SUB', campo3: '3A SUBIDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'4 AT', campo3: '4O ALTO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'4 AV', campo3: '4A AVENIDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'4 BC', campo3: '4O BECO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'4 LD', campo3: '4A LADEIRA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'4 TV', campo3: '4A TRAVESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'4 VL', campo3: '4A VILA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'4A R', campo3: '4A RUA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'4PAR', campo3: '4A PARALELA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'4SUB', campo3: '4A SUBIDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'5 AT', campo3: '5O ALTO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'5 AV', campo3: '5A AVENIDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'5 BC', campo3: '5O BECO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'5 LD', campo3: '5A LADEIRA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'5 TV', campo3: '5A TRAVESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'5 VL', campo3: '5A VILA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'5A R', campo3: '5A RUA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'5PAR', campo3: '5A PARALELA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'5SUB', campo3: '5A SUBIDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'6 AV', campo3: '6A AVENIDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'6 TV', campo3: '6A TRAVESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'6A R', campo3: '6A RUA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'6SUB', campo3: '6A SUBIDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'7 AV', campo3: '7A AVENIDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'7 TV', campo3: '7A TRAVESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'7A R', campo3: '7A RUA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'8 AV', campo3: '8A AVENIDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'8 TV', campo3: '8A TRAVESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'8A R', campo3: '8A RUA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'9 TV', campo3: '9A TRAVESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'9A R', campo3: '9A RUA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'A', campo3: 'AREA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'AC', campo3: 'ACESSO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'AC E', campo3: 'ACESSO ESTADUAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'AC L', campo3: 'ACESSO LOCAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ACAM', campo3: 'ACAMPAMENTO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'AD', campo3: 'ADRO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'AE', campo3: 'AREA ESPECIAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'AER', campo3: 'AEROPORTO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'AL', campo3: 'ALAMEDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ALCA', campo3: 'ALCA DE ACESSO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ANTE', campo3: 'ANTIGA ESTRADA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ANTS', campo3: 'ANTIGA ESTACAO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ANVR', campo3: 'ANEL VIARIO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ART', campo3: 'ARTERIA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'AT', campo3: 'ALTO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ATL', campo3: 'ATALHO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'AV', campo3: 'AVENIDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'AV C', campo3: 'AVENIDA CONTORNO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'AV I', campo3: 'AVENIDA INTEGRACAO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'AV M', campo3: 'AVENIDA MARGINAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'AV P', campo3: 'AVENIDA PERIMETRAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'AV V', campo3: 'AVENIDA VELHA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'AVDE', campo3: 'AREA VERDE', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'AVJ', campo3: 'AV.PROJETADA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'AVMD', campo3: 'AV.MARGINAL DIREITA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'AVME', campo3: 'AV.MARGINAL ESQUERDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'AVMN', campo3: 'AV.MARGINAL NORTE', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'BALN', campo3: 'BALNEARIO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'BC', campo3: 'BECO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'BC1', campo3: 'BECO 1', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'BC2', campo3: 'BECO 2', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'BC3', campo3: 'BECO 3', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'BCO', campo3: 'BURACO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'BELV', campo3: 'BELVEDERE', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'BL', campo3: 'BLOCO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'BLO', campo3: 'BALAO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'BLR', campo3: 'BALAO RETORNO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'BLS', campo3: 'BLOCOS', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'BLV', campo3: 'BULEVAR', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'BSQ', campo3: 'BOSQUE', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'BVD', campo3: 'BOULEVARD', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'BX', campo3: 'BAIXA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'C', campo3: 'CAIS', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'CALC', campo3: 'CALCADA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'CALD', campo3: 'CALCADAO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'CAM', campo3: 'CAMINHO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'CAMS', campo3: 'CAMINHO DE SERVIDAO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'CAN', campo3: 'CANAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'CH', campo3: 'CHACARA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'CHAP', campo3: 'CHAPADAO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'CICL', campo3: 'CICLOVIA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'CIRC', campo3: 'CIRCULAR', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'CJ', campo3: 'CONJUNTO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'CJ H', campo3: 'CONJ. HABITACIONAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'CJ M', campo3: 'CONJUNTO MUTIRAO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'CJRE', campo3: 'CONJUNTO RESIDENCIAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'CLN', campo3: 'COLINA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'CMP', campo3: 'CAMINHO PART', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'CMPV', campo3: 'COMPLEXO VIARIO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'COL', campo3: 'COLONIA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'COM', campo3: 'COMUNIDADE', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'COND', campo3: 'CONDOMINIO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'CONT', campo3: 'CONTORNO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'COR', campo3: 'CORREDOR', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'CP', campo3: 'CAMINHO PEDEST', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'CPO', campo3: 'CAMPO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'CPUS', campo3: 'CAMPUS', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'CRES', campo3: 'COND. RESIDENCIAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'CRG', campo3: 'CORREGO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'DIV', campo3: 'DIVISA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'DSC', campo3: 'DESCIDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'DSV', campo3: 'DESVIO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'DT', campo3: 'DISTRITO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'EB', campo3: 'ENTRE BLOCO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ED', campo3: 'EDIFICIO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'EL', campo3: 'ESPACO LIVRE', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ENS', campo3: 'ENSEADA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ENT', campo3: 'ENTRADA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ENTP', campo3: 'ENTRADA PARTICULAR', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'EQ', campo3: 'ENTRE QUADRA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ER', campo3: 'EST. DE RODAGEM', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ESC', campo3: 'ESCADA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ESCD', campo3: 'ESCADARIA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ESCP', campo3: 'ESCADA DE PEDRA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ESJ', campo3: 'ES. PROJETADA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ESP', campo3: 'ESPLANADA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'EST', campo3: 'ESTRADA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ESTA', campo3: 'ESTRADA ANTIGA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ESTC', campo3: 'ESTACIONAMENTO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ESTE', campo3: 'ESTRADA ESTADUAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ESTF', campo3: 'ESTRADA DE FERRO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ESTI', campo3: 'EST. INTERMUNICIPAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ESTL', campo3: 'ESTRADA DE LIGACAO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ESTM', campo3: 'ESTRADA MUNICIPAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ESTN', campo3: 'ESTRADA NOVA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ESTP', campo3: 'ESTRADA PARTICULAR', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ESTS', campo3: 'ESTRADA DE SERVIDAO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ESTT', campo3: 'ESTRADA ECOTURISTICA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ESTV', campo3: 'ESTRADA VELHA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ESVC', campo3: 'ESTRADA VICINAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ESVM', campo3: 'EST. VIC. MUNICIPAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ETC', campo3: 'ESTACAO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ETD', campo3: 'ESTADIO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ETN', campo3: 'ESTANCIA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'EVD', campo3: 'ELEVADA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'EVGL', campo3: 'EVANGELICA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'EX', campo3: 'EIXO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'EX I', campo3: 'EIXO INDUSTRIAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'EX P', campo3: 'EIXO PRINCIPAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'FAV', campo3: 'FAVELA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'FAZ', campo3: 'FAZENDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'FER', campo3: 'FERROVIA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'FNT', campo3: 'FONTE', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'FRA', campo3: 'FEIRA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'FTE', campo3: 'FORTE', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'GAL', campo3: 'GALERIA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'GJA', campo3: 'GRANJA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'GLB', campo3: 'GLEBA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'HAB', campo3: 'HABITACIONAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'IA', campo3: 'ILHA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'IOA', campo3: 'ILHOTA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'JD', campo3: 'JARDIM', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'JD R', campo3: 'JARDIM RESIDENCIAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'JDE', campo3: 'JARDINETE', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'LD', campo3: 'LADEIRA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'LG', campo3: 'LAGO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'LGA', campo3: 'LAGOA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'LOT', campo3: 'LOTEAMENTO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'LRG', campo3: 'LARGO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'MARG', campo3: 'MARGINAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'MERC', campo3: 'MERCADO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'MNA', campo3: 'MARINA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'MOD', campo3: 'MODULO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'MODC', campo3: 'MODULO COMERCIAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'MRG', campo3: 'MARGEM', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'MRO', campo3: 'MORRO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'MTE', campo3: 'MONTE', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'N AV', campo3: 'NOVA AVENIDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'NUC', campo3: 'NUCLEO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'NUCH', campo3: 'NUCLEO HABITACIONAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'NUCR', campo3: 'NUCLEO RURAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'OUT', campo3: 'OUTEIRO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PAR', campo3: 'PARALELA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PAS', campo3: 'PASSEIO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PASP', campo3: 'PASSEIO PUBLICO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PAT', campo3: 'PATIO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PC', campo3: 'PRACA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PC E', campo3: 'PRACA DE ESPORTES', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PCJ', campo3: 'PRACA PROJETADA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PCM', campo3: 'PRACA MANOBRA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PCR', campo3: 'PRACA RETORNO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PDA', campo3: 'PARADA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PDO', campo3: 'PARADOURO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PME', campo3: 'PQM.ECOLOGICO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PML', campo3: 'PQ.MUN. LAJEADO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PNT', campo3: 'PONTA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PQE', campo3: 'PQ. ECOLOGICO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PR', campo3: 'PRAIA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PRL', campo3: 'PROLONGAMENTO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PROJ', campo3: 'PROJECAO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PRQ', campo3: 'PARQUE', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PRQM', campo3: 'PARQUE MUNICIPAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PRQR', campo3: 'PARQUE RESIDENCIAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PSA', campo3: 'PASSARELA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PSG', campo3: 'PASSAGEM', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PSGP', campo3: 'PASSAGEM DE PEDESTRE', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PSGS', campo3: 'PASSAGEM SUBTERRANEA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PSJ', campo3: 'PS PROJETADA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PSP', campo3: 'PASSAGEM PART', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PTAL', campo3: 'PISTA LATERAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PTE', campo3: 'PONTE', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PTL', campo3: 'PONTILHAO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'PTO', campo3: 'PORTO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'Q', campo3: 'QUADRA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'QTA', campo3: 'QUINTA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'QTAS', campo3: 'QUINTAS', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'R', campo3: 'RUA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'R IN', campo3: 'RUA INTEGRACAO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'R LI', campo3: 'RUA DE LIGACAO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'R PA', campo3: 'RUA PARTICULAR', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'R PC', campo3: 'RUA PRINCIPAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'R PE', campo3: 'RUA DE PEDESTRE', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'R PJ', campo3: 'RUA PROJETADA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'R VE', campo3: 'RUA VELHA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'RAM', campo3: 'RAMAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'RCR', campo3: 'RECREIO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'REC', campo3: 'RECANTO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'RER', campo3: 'RETIRO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'RES', campo3: 'RESIDENCIAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'RET', campo3: 'RETA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'RLA', campo3: 'RUELA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'RMP', campo3: 'RAMPA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ROD', campo3: 'RODOVIA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'RODA', campo3: 'RODO ANEL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'RODM', campo3: 'RODOVIA MUNICIPAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ROT', campo3: 'ROTULA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'RTN', campo3: 'RETORNO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'RTT', campo3: 'ROTATORIA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'RVIC', campo3: 'RUA VICINAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'S AV', campo3: 'SEGUNDA AVENIDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'SIT', campo3: 'SITIO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'SRV', campo3: 'SERVIDAO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'SRVP', campo3: 'SERVIDAO DE PASSAGEM', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ST', campo3: 'SETOR', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'SUB', campo3: 'SUBIDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'T AV', campo3: 'TERCEIRA AVENIDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'TCH', campo3: 'TRINCHEIRA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'TER', campo3: 'TERMINAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'TPJ', campo3: 'TV PROJETADA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'TR', campo3: 'TRECHO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'TRV', campo3: 'TREVO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'TUN', campo3: 'TUNEL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'TV', campo3: 'TRAVESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'TV P', campo3: 'TRAVESSA PARTICULAR', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'TV V', campo3: 'TRAVESSA VELHA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'UNID', campo3: 'UNIDADE', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'V', campo3: 'VIA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'V AC', campo3: 'VIA DE ACESSO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'V EL', campo3: 'VIA ELEVADO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'V EX', campo3: 'VIA EXPRESSA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'V LA', campo3: 'VIA LATERAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'V LI', campo3: 'VIA LITORANEA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'V LO', campo3: 'VIA LOCAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'V MG', campo3: 'VIA MARGINAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'V PE', campo3: 'VIA PEDESTRE', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'V PR', campo3: 'VIA PRINCIPAL', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'V PS', campo3: 'VIA DE PEDESTRES', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'VAL', campo3: 'VALA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'VCOL', campo3: 'VIA COLETORA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'VCOS', campo3: 'VIA COSTEIRA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'VCP', campo3: 'VIA CIRC PEDEST', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'VD', campo3: 'VIADUTO', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'VDPE', campo3: 'VIA DE PEDESTRE', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'VEJ', campo3: 'VIELA PROJETADA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'VEL', campo3: 'VIA ELEVADA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'VEP', campo3: 'VIELA PART', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'VER', campo3: 'VEREDA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'VES', campo3: 'VIELA SANITARIA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'VL', campo3: 'VILA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'VLA', campo3: 'VIELA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'VLE', campo3: 'VALE', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'VLP', campo3: 'VILA PARTICULAR', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'VRT', campo3: 'VARIANTE', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'VRTE', campo3: 'VARIANTE DA ESTRADA', campo2: 'Tipo de Logradouro']
  dadosTabela << [campo1:'ZIGZ', campo3: 'ZIGUE-ZAGUE', campo2: 'Tipo de Logradouro']
  
  //Preenche dados na tabela de eventos da viabilidade
  
  dadosTabela << [campo1:'052', campo3: 'REATIVAÇÃO - ARTIGO 60 LEI 8.934/94', campo2: 'Evento Viabilidade']
  dadosTabela << [campo1:'101', campo3: 'INSCRIÇÃO DE PRIMEIRO ESTABELECIMENTO', campo2: 'Evento Viabilidade']
  dadosTabela << [campo1:'102', campo3: 'INSCRIÇÃO DOS DEMAIS ESTABELECIMENTOS', campo2: 'Evento Viabilidade']
  dadosTabela << [campo1:'106', campo3: 'INSCRIÇÃO DE MISSÕES DIPL./REPART. CONSUL./REPRES. DE ÓRGÃOS INTERNACIONAIS', campo2: 'Evento Viabilidade']
  dadosTabela << [campo1:'150', campo3: 'PROTEÇÃO DE NOME EMPRESARIAL', campo2: 'Evento Viabilidade']
  dadosTabela << [campo1:'209', campo3: 'ALTERAÇÃO DE ENDEREÇO ENTRE MUNICÍPIOS DENTRO DO MESMO ESTADO', campo2: 'Evento Viabilidade']
  dadosTabela << [campo1:'210', campo3: 'ALTERAÇÃO DE ENDEREÇO ENTRE ESTADOS', campo2: 'Evento Viabilidade']
  dadosTabela << [campo1:'211', campo3: 'ALTERAÇÃO DE ENDEREÇO DENTRO DO MESMO MUNICÍPIO', campo2: 'Evento Viabilidade']
  dadosTabela << [campo1:'220', campo3: 'ALTERAÇÃO DO NOME EMPRESARIAL  (FIRMA OU DENOMINAÇÃO)', campo2: 'Evento Viabilidade']
  dadosTabela << [campo1:'225', campo3: 'ALTERAÇÃO DA NATUREZA JURÍDICA', campo2: 'Evento Viabilidade']
  dadosTabela << [campo1:'244', campo3: 'ALTERAÇÃO DE ATIVIDADES ECONOMICAS (PRINCIPAL E SECUNDÁRIAS)', campo2: 'Evento Viabilidade']
  dadosTabela << [campo1:'248', campo3: 'ALTERAÇÃO DO TIPO DE UNIDADE', campo2: 'Evento Viabilidade']
  dadosTabela << [campo1:'249', campo3: 'ALTERAÇÃO DA FORMA DE ATUAÇÃO', campo2: 'Evento Viabilidade']
  dadosTabela << [campo1:'801', campo3: 'INSCRIÇÃO NO MUNICÍPIO', campo2: 'Evento Viabilidade']
  dadosTabela << [campo1:'802', campo3: 'INSCRIÇÃO MUNICIPAL VINCULADA A CNPJ JÁ CADASTRADO PARA OUTRO ESTABELECIMENTO', campo2: 'Evento Viabilidade']
  dadosTabela << [campo1:'805', campo3: 'CORREÇÃO DO NÚMERO DE INSCRIÇÃO IMOBILIÁRIA', campo2: 'Evento Viabilidade']
  dadosTabela << [campo1:'807', campo3: 'DESDOBRAMENTO DE ATIVIDADES ECONÔMICAS (PRINCIPAL E SECUNDÁRIAS)', campo2: 'Evento Viabilidade']
  dadosTabela << [campo1:'812', campo3: 'ALTERAÇÃO DO ENDEREÇO DO ESTABELECIMENTO VINCULADO', campo2: 'Evento Viabilidade']
  dadosTabela << [campo1:'999', campo3: 'LICENCIAMENTO DE ESTABELECIMENTO ANTERIORMENTE REGISTRADO (LEGADO)', campo2: 'Evento Viabilidade']
  
  //Preenche dados na tabela de tipo de unidade
  
  dadosTabela << [campo1:'00', campo3: 'UNIDADE PRODUTIVA', campo2: 'Tipo de Unidade']
  dadosTabela << [campo1:'01', campo3: 'SEDE', campo2: 'Tipo de Unidade']
  dadosTabela << [campo1:'02', campo3: 'ESCRITÓRIO ADMINISTRATIVO', campo2: 'Tipo de Unidade']
  dadosTabela << [campo1:'03', campo3: 'DEPÓSITO FECHADO', campo2: 'Tipo de Unidade']
  dadosTabela << [campo1:'04', campo3: 'ALMOXARIFADO', campo2: 'Tipo de Unidade']
  dadosTabela << [campo1:'05', campo3: 'OFICINA DE REPARAÇÃO', campo2: 'Tipo de Unidade']
  dadosTabela << [campo1:'06', campo3: 'GARAGEM', campo2: 'Tipo de Unidade']
  dadosTabela << [campo1:'07', campo3: 'UNIDADE DE ABASTECIMENTO DE COMBUSTÍVEIS', campo2: 'Tipo de Unidade']
  dadosTabela << [campo1:'08', campo3: 'PONTO DE EXPOSIÇÃO', campo2: 'Tipo de Unidade']
  dadosTabela << [campo1:'09', campo3: 'CENTRO DE TREINAMENTO', campo2: 'Tipo de Unidade']
  dadosTabela << [campo1:'10', campo3: 'CENTRO DE PROCESSAMENTO DE DADOS', campo2: 'Tipo de Unidade']
  dadosTabela << [campo1:'11', campo3: 'FILIAL', campo2: 'Tipo de Unidade']
  dadosTabela << [campo1:'12', campo3: 'SUCURSAL', campo2: 'Tipo de Unidade']
  dadosTabela << [campo1:'13', campo3: 'POSTO DE SERVIÇO', campo2: 'Tipo de Unidade']
  dadosTabela << [campo1:'14', campo3: 'POSTO DE COLETA', campo2: 'Tipo de Unidade']
  
  //Preenche dados na tabela de forma atuação
  
  dadosTabela << [campo1:'01', campo3: 'ESTABELECIMENTO FIXO', campo2: 'Forma Atuação']
  dadosTabela << [campo1:'02', campo3: 'INTERNET', campo2: 'Forma Atuação']
  dadosTabela << [campo1:'03', campo3: 'EM LOCAL FIXO FORA DE LOJA', campo2: 'Forma Atuação']
  dadosTabela << [campo1:'04', campo3: 'CORREIO', campo2: 'Forma Atuação']
  dadosTabela << [campo1:'05', campo3: 'PORTA A PORTA, POSTOS MÓVEIS OU POR AMBULANTES', campo2: 'Forma Atuação']
  dadosTabela << [campo1:'06', campo3: 'TELEVENDAS', campo2: 'Forma Atuação']
  dadosTabela << [campo1:'07', campo3: 'MÁQUINAS AUTOMÁTICAS', campo2: 'Forma Atuação']
  dadosTabela << [campo1:'08', campo3: 'ATIVIDADE DESENVOLVIDA FORA DO ESTABELECIMENTO', campo2: 'Forma Atuação']
  
  //Preenche dados na tabela de código de classificação CRC
  
  dadosTabela << [campo1:'1', campo3: 'PROFISSIONAL', campo2: 'Codigo Classificação CRC']
  dadosTabela << [campo1:'2', campo3: 'ESCRITÓRIO SOCIEDADE', campo2: 'Codigo Classificação CRC']
  dadosTabela << [campo1:'3', campo3: 'ESCRITÓRIO INDIVIDUAL', campo2: 'Codigo Classificação CRC']
  
  //Preenche dados na tabela de tipo de classificação CRC
  
  dadosTabela << [campo1:'F', campo3: 'FILIAIS', campo2: 'Tipo Classificação CRC']
  dadosTabela << [campo1:'O', campo3: 'ORIGINÁRIO', campo2: 'Tipo Classificação CRC']
  dadosTabela << [campo1:'P', campo3: 'PROVISÓRIO', campo2: 'Tipo Classificação CRC']
  dadosTabela << [campo1:'S', campo3: 'SECUNDÁRIO', campo2: 'Tipo Classificação CRC']
  dadosTabela << [campo1:'T', campo3: 'TRANSFERIDO', campo2: 'Tipo Classificação CRC']
  
  //Preenche dados na tabela situação cadastral RFB
  
  dadosTabela << [campo1:'1', campo3: 'NULA', campo2: 'Situação Cadastral RFB']
  dadosTabela << [campo1:'2', campo3: 'ATIVA REGULAR', campo2: 'Situação Cadastral RFB']
  dadosTabela << [campo1:'3', campo3: 'SUSPENSA', campo2: 'Situação Cadastral RFB']
  dadosTabela << [campo1:'4', campo3: 'INAPTA', campo2: 'Situação Cadastral RFB']
  dadosTabela << [campo1:'5', campo3: 'ATIVA NÃO REGULAR', campo2: 'Situação Cadastral RFB']
  dadosTabela << [campo1:'8', campo3: 'BAIXADA', campo2: 'Situação Cadastral RFB']
  
  //Preenche dados na tabela situação cadastral junta
  
  dadosTabela << [campo1:'1', campo3: 'FALIDA', campo2: 'Situação Cadastral Junta']
  dadosTabela << [campo1:'2', campo3: 'CANCELADA-ART.60 LEI 8934/94', campo2: 'Situação Cadastral Junta']
  dadosTabela << [campo1:'3', campo3: 'EXTINTA', campo2: 'Situação Cadastral Junta']
  dadosTabela << [campo1:'4', campo3: 'CONVERTIDA SOC.CIVIL/SIMPLES', campo2: 'Situação Cadastral Junta']
  dadosTabela << [campo1:'5', campo3: 'TRANSFERIDA PARA OUTRA UF', campo2: 'Situação Cadastral Junta']
  dadosTabela << [campo1:'6', campo3: 'ATIVA', campo2: 'Situação Cadastral Junta']
  dadosTabela << [campo1:'7', campo3: 'REGISTRO ATIVO PROVISORIO', campo2: 'Situação Cadastral Junta']
  dadosTabela << [campo1:'8', campo3: 'CANCELADA-MEI', campo2: 'Situação Cadastral Junta']
  dadosTabela << [campo1:'9', campo3: 'CANCELADA', campo2: 'Situação Cadastral Junta']
  dadosTabela << [campo1:'10', campo3: 'SUSPENSAO POR DECISAO JUDICIAL', campo2: 'Situação Cadastral Junta']
  dadosTabela << [campo1:'11', campo3: 'PARALISADA TEMPORARIAMENTE', campo2: 'Situação Cadastral Junta']
  
  //Preenche dados na tabela tipo órgão registro
  
  dadosTabela << [campo1:'1', campo3: 'JUNTA COMERCIAL', campo2: 'Tipo Órgão Registro']
  dadosTabela << [campo1:'2', campo3: 'CARTÓRIO DE REGISTRO DE PJ', campo2: 'Tipo Órgão Registro']
  dadosTabela << [campo1:'3', campo3: 'OAB', campo2: 'Tipo Órgão Registro']
  dadosTabela << [campo1:'4', campo3: 'LEI / DECRETO', campo2: 'Tipo Órgão Registro']
  
  //Preenche dados na tabela qualificação sócios
  
  dadosTabela << [campo1:'5', campo3: 'ADMINISTRADOR', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'8', campo3: 'CONSELHEIRO DE ADMINISTRAÇÃO', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'10', campo3: 'DIRETOR', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'16', campo3: 'PRESIDENTE', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'17', campo3: 'PROCURADOR', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'18', campo3: 'SECRETÁRIO', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'20', campo3: 'SOCIEDADE CONSORCIADA', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'21', campo3: 'SOCIEDADE FILIADA', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'22', campo3: 'SÓCIO', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'23', campo3: 'SÓCIO CAPITALISTA', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'24', campo3: 'SÓCIO COMANDITADO', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'25', campo3: 'SÓCIO COMANDITÁRIO', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'26', campo3: 'SÓCIO DE INDÚSTRIA', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'28', campo3: 'SÓCIO-GERENTE', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'29', campo3: 'SÓCIO INCAPAZ OU RELAT.INCAPAZ (EXCETO MENOR)', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'30', campo3: 'SÓCIO MENOR (ASSISTIDO/REPRESENTADO)', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'31', campo3: 'SÓCIO OSTENSIVO', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'33', campo3: 'TESOUREIRO', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'37', campo3: 'SÓCIO PESSOA JURÍDICA DOMICILIADO NO EXTERIOR', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'38', campo3: 'SÓCIO PESSOA FÍSICA RESIDENTE NO EXTERIOR', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'47', campo3: 'SÓCIO PESSOA FÍSICA RESIDENTE NO BRASIL', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'48', campo3: 'SÓCIO PESSOA JURÍDICA DOMICILIADO NO BRASIL', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'49', campo3: 'SÓCIO-ADMINISTRADOR', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'52', campo3: 'SÓCIO COM CAPITAL', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'53', campo3: 'SÓCIO SEM CAPITAL', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'54', campo3: 'FUNDADOR', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'55', campo3: 'SÓCIO COMANDITADO RESIDENTE NO EXTERIOR', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'56', campo3: 'SÓCIO COMANDITÁRIO PESSOA FÍSICA RESIDENTE NO EXTERIOR', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'57', campo3: 'SÓCIO COMANDITÁRIO PESSOA JURÍDICA DOMICILIADO NO EXTERIOR', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'58', campo3: 'SÓCIO COMANDITÁRIO INCAPAZ', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'59', campo3: 'PRODUTOR RURAL', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'63', campo3: 'COTAS EM TESOURARIA', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'64', campo3: 'ADMINISTRADOR JUDICIAL', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'65', campo3: 'TITULAR PESSOA FÍSICA RESIDENTE OU DOMICILIADO NO BRASIL', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'66', campo3: 'TITULAR PESSOA FÍSICA RESIDENTE OU DOMICILIADO NO EXTERIOR', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'67', campo3: 'TITULAR PESSOA FÍSICA INCAPAZ OU RELATIVAMENTE INCAPAZ (EXCETO MENOR)', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'68', campo3: 'TITULAR PESSOA FÍSICA MENOR (ASSISTIDO/REPRESENTADO)', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'70', campo3: 'ADMINISTRADOR RESIDENTE OU DOMICILIADO NO EXTERIOR', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'71', campo3: 'CONSELHEIRO DE ADMINISTRAÇÃO RESIDENTE OU DOMICILIADO NO EXTERIOR', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'72', campo3: 'DIRETOR RESIDENTE OU DOMICILIADO NO EXTERIOR', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'73', campo3: 'PRESIDENTE RESIDENTE OU DOMICILIADO NO EXTERIOR', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'74', campo3: 'SÓCIO-ADMINISTRADOR RESIDENTE OU DOMICILIADO NO EXTERIOR', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'75', campo3: 'FUNDADOR RESIDENTE OU DOMICILIADO NO EXTERIOR', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'76', campo3: 'PROTETOR', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'77', campo3: 'VICE-PRESIDENTE', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'78', campo3: 'TITULAR PESSOA JURÍDICA DOMICILIADA NO BRASIL', campo2: 'Qualificação Sócios']
  dadosTabela << [campo1:'79', campo3: 'TITULAR PESSOA JURÍDICA DOMICILIADA NO EXTERIOR', campo2: 'Qualificação Sócios']
  
  //Preenche dados na tabela qualificação representante legal
  
  dadosTabela << [campo1:'05', campo3: 'ADMINISTRADOR', campo2: 'Qualificação Representante Legal']
  dadosTabela << [campo1:'09', campo3: 'CURADOR', campo2: 'Qualificação Representante Legal']
  dadosTabela << [campo1:'11', campo3: 'INTERVENTOR', campo2: 'Qualificação Representante Legal']
  dadosTabela << [campo1:'12', campo3: 'INVENTARIANTE', campo2: 'Qualificação Representante Legal']
  dadosTabela << [campo1:'13', campo3: 'LIQUIDANTE', campo2: 'Qualificação Representante Legal']
  dadosTabela << [campo1:'14', campo3: 'MAE', campo2: 'Qualificação Representante Legal']
  dadosTabela << [campo1:'15', campo3: 'PAI', campo2: 'Qualificação Representante Legal']
  dadosTabela << [campo1:'17', campo3: 'PROCURADOR', campo2: 'Qualificação Representante Legal']
  dadosTabela << [campo1:'35', campo3: 'TUTOR', campo2: 'Qualificação Representante Legal']
  
  //Preenche dados na tabela qualificação responsável
  
  dadosTabela << [campo1:'05', campo3: 'ADMINISTRADOR', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'10', campo3: 'DIRETOR', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'11', campo3: 'INTERVENTOR', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'12', campo3: 'INVENTARIANTE', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'13', campo3: 'LIQUIDANTE', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'16', campo3: 'PRESIDENTE', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'17', campo3: 'PROCURADOR', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'18', campo3: 'SECRETÁRIO', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'19', campo3: 'SÍNDICO (CONDOMÍNIO)', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'23', campo3: 'SÓCIO CAPITALISTA', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'24', campo3: 'SÓCIO COMANDITADO', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'31', campo3: 'SÓCIO OSTENSIVO', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'32', campo3: 'TABELIÃO', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'33', campo3: 'TESOUREIRO', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'34', campo3: 'TITULAR DE EMPRESA INDIVIDUAL IMOBILIÁRIA', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'39', campo3: 'DIPLOMATA', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'40', campo3: 'CÔNSUL', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'41', campo3: 'REPRESENTANTE DE ORGANIZAÇÃO INTERNACIONAL', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'42', campo3: 'OFICIAL DE REGISTRO', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'43', campo3: 'RESPONSÁVEL', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'46', campo3: 'MINISTRO DE ESTADO DAS RELAÇÕES EXTERIORES', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'49', campo3: 'SÓCIO-ADMINISTRADOR', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'50', campo3: 'EMPRESÁRIO', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'51', campo3: 'CANDIDATO A CARGO POLÍTICO ELETIVO', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'54', campo3: 'FUNDADOR', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'59', campo3: 'PRODUTOR RURAL', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'60', campo3: 'CÔNSUL HONORÁRIO', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'61', campo3: 'RESPONSÁVEL INDÍGENA', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'62', campo3: 'REPRESENTANTE DA INSTITUIÇÃO EXTRATERRITORIAL', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'64', campo3: 'ADMINISTRADOR JUDICIAL', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'65', campo3: 'TITULAR PESSOA FÍSICA RESIDENTE OU DOMICILIADO NO BRASIL', campo2: 'Qualificação Responsável']
  dadosTabela << [campo1:'77', campo3: 'VICE-PRESIDENTE', campo2: 'Qualificação Responsável']
  
  //Preenche dados na tabela situação licenciamento
  
  dadosTabela << [campo1:'1', campo3: 'PROTOCOLADO', campo2: 'Situação Licenciamento']
  dadosTabela << [campo1:'2', campo3: 'EM ESTUDO', campo2: 'Situação Licenciamento']
  dadosTabela << [campo1:'3', campo3: 'CONCLUÍDO', campo2: 'Situação Licenciamento']
  dadosTabela << [campo1:'4', campo3: 'EM EXIGÊNCIA', campo2: 'Situação Licenciamento']
  dadosTabela << [campo1:'5', campo3: 'EM ESTUDO (RETORNO DE EXIGÊNCIA)', campo2: 'Situação Licenciamento']
  dadosTabela << [campo1:'9', campo3: 'SUSPENSO', campo2: 'Situação Licenciamento']
  dadosTabela << [campo1:'10', campo3: 'PARCIALMENTE CONCLUÍDO', campo2: 'Situação Licenciamento']
  dadosTabela << [campo1:'11', campo3: 'PENDENTE DE DECLARAÇÃO', campo2: 'Situação Licenciamento']
  dadosTabela << [campo1:'12', campo3: 'AGUARDANDO SOLICITAÇÃO  DO USUÁRIO', campo2: 'Situação Licenciamento']
  dadosTabela << [campo1:'13', campo3: 'NÃO LICENCIADO', campo2: 'Situação Licenciamento']
  dadosTabela << [campo1:'14', campo3: 'LICENÇA CASSADA', campo2: 'Situação Licenciamento']
  dadosTabela << [campo1:'15', campo3: 'DISPENSADO', campo2: 'Situação Licenciamento']
  dadosTabela << [campo1:'16', campo3: 'BAIXADO (ESTABELECIMENTO EXTINTO)', campo2: 'Situação Licenciamento']
  
  //Preenche dados na tabela de classificação de risco
  
  dadosTabela << [campo1:'A', campo3: 'Alto Risco', campo2: 'Classificação Risco']
  dadosTabela << [campo1:'B', campo3: 'Baixo Risco', campo2: 'Classificação Risco']
  dadosTabela << [campo1:'I', campo3: 'Indeterminado', campo2: 'Classificação Risco']
  dadosTabela << [campo1:'N', campo3: 'Não Passível de Licenciamento', campo2: 'Classificação Risco']
  dadosTabela << [campo1:'G', campo3: 'Dependente de Avaliação do Órgão', campo2: 'Classificação Risco']
  
  //Preenche dados na tabela situação pendencia
  
  dadosTabela << [campo1:'1', campo3: 'ABERTA', campo2: 'Situação Pendência']
  dadosTabela << [campo1:'2', campo3: 'ACEITA', campo2: 'Situação Pendência']
  dadosTabela << [campo1:'3', campo3: 'REJEITADA', campo2: 'Situação Pendência']
  dadosTabela << [campo1:'4', campo3: 'EXCLUIDA', campo2: 'Situação Pendência']
  
  
  //Preenche dados na tabela situação parecer
  
  dadosTabela << [campo1:'1', campo3: 'APROVADO', campo2: 'Situação Parecer']
  dadosTabela << [campo1:'2', campo3: 'REPROVADO', campo2: 'Situação Parecer']
  dadosTabela << [campo1:'3', campo3: 'EM EXIGENCIA', campo2: 'Situação Parecer']
  dadosTabela << [campo1:'4', campo3: 'EM ESTUDO', campo2: 'Situação Parecer']
  
  //Preenche dados na tabela motivos baixas RFB
  
  dadosTabela << [campo1:'01', campo3: 'EXTINÇÃO, PELO ENCERRAMENTO DA LIQUIDAÇÃO VOLUNTÁRIA', campo2: 'Motivos Baixas RFB']
  dadosTabela << [campo1:'02', campo3: 'INCORPORAÇÃO', campo2: 'Motivos Baixas RFB']
  dadosTabela << [campo1:'03', campo3: 'FUSÃO', campo2: 'Motivos Baixas RFB']
  dadosTabela << [campo1:'04', campo3: 'CISÃO TOTAL', campo2: 'Motivos Baixas RFB']
  dadosTabela << [campo1:'05', campo3: 'ENCERRAMENTO DO PROCESSO DE FALÊNCIA', campo2: 'Motivos Baixas RFB']
  dadosTabela << [campo1:'06', campo3: 'ENCERRAMENTO DO PROCESSO DE LIQUIDAÇÃO EXTRAJUDICIAL', campo2: 'Motivos Baixas RFB']
  dadosTabela << [campo1:'07', campo3: 'EXTINÇÃO, POR UNIFICAÇÃO DA INSCRIÇÃO DA FILIAL', campo2: 'Motivos Baixas RFB']
  dadosTabela << [campo1:'13', campo3: 'OMISSA E NÃO LOCALIZADA', campo2: 'Motivos Baixas RFB']
  dadosTabela << [campo1:'14', campo3: 'OMISSA CONTUMAZ', campo2: 'Motivos Baixas RFB']
  dadosTabela << [campo1:'15', campo3: 'INEXISTENTE DE FATO', campo2: 'Motivos Baixas RFB']
  dadosTabela << [campo1:'28', campo3: 'TRANSFORMAÇÃO DO ÓRGÃO REGIONAL À CONDIÇÃO DE MATRIZ', campo2: 'Motivos Baixas RFB']
  dadosTabela << [campo1:'31', campo3: 'ELEVAÇÃO DE FILIAL À CONDIÇÃO DE MATRIZ', campo2: 'Motivos Baixas RFB']
  dadosTabela << [campo1:'33', campo3: 'TRANSFORMAÇÃO DO ÓRGÃO LOCAL À CONDIÇÃO DE FILIAL DO ÓRGÃO REGIONAL', campo2: 'Motivos Baixas RFB']
  dadosTabela << [campo1:'37', campo3: 'BAIXA DE PRODUTOR RURAL', campo2: 'Motivos Baixas RFB']
  dadosTabela << [campo1:'54', campo3: 'EXTINÇÃO - TRATAMENTO DIFERENCIADO DADO ÀS ME E EPP (LEI COMPLEMENTAR Nº 123/2006)', campo2: 'Motivos Baixas RFB']
  
  //Preenche dados na tabela evento especifico
  
  dadosTabela << [campo1:'601', campo3: 'INSCRIÇÃO, REATIVAÇÃO OU ATUALIZAÇÃO EXCLUSIVA NO ESTADO', campo2: 'Evento Especifico']
  dadosTabela << [campo1:'604', campo3: 'BAIXA EXCLUSIVA NO ESTADO', campo2: 'Evento Especifico']
  dadosTabela << [campo1:'801', campo3: 'INSCRIÇÃO OU ALTERAÇÃO EXCLUSIVA NO MUNICÍPIO', campo2: 'Evento Especifico']
  dadosTabela << [campo1:'804', campo3: 'BAIXA EXCLUSIVA NO MUNICÍPIO', campo2: 'Evento Especifico']
  
  //Preenche dados na tabela de complemento
  
  dadosTabela << [campo1:'ANDAR', campo3: 'ANDAR', campo2: 'Complemento']
  dadosTabela << [campo1:'ANEXO', campo3: 'ANEXO', campo2: 'Complemento']
  dadosTabela << [campo1:'APT', campo3: 'APARTAMENTO', campo2: 'Complemento']
  dadosTabela << [campo1:'ARMZ', campo3: 'ARMAZEM', campo2: 'Complemento']
  dadosTabela << [campo1:'BANCA', campo3: 'BANCA', campo2: 'Complemento']
  dadosTabela << [campo1:'BLOCO', campo3: 'BLOCO', campo2: 'Complemento']
  dadosTabela << [campo1:'BOX', campo3: 'BOX', campo2: 'Complemento']
  dadosTabela << [campo1:'BRCAO', campo3: 'BARRACÃO', campo2: 'Complemento']
  dadosTabela << [campo1:'CAIS', campo3: 'CAIS', campo2: 'Complemento']
  dadosTabela << [campo1:'CASA', campo3: 'CASA', campo2: 'Complemento']
  dadosTabela << [campo1:'COND', campo3: 'CONDOMINIO', campo2: 'Complemento']
  dadosTabela << [campo1:'CONJ', campo3: 'CONJUNTO', campo2: 'Complemento']
  dadosTabela << [campo1:'CXPST', campo3: 'CAIXA POSTAL', campo2: 'Complemento']
  dadosTabela << [campo1:'EDIF', campo3: 'EDIFICIO', campo2: 'Complemento']
  dadosTabela << [campo1:'FUNDOS', campo3: 'FUNDOS', campo2: 'Complemento']
  dadosTabela << [campo1:'GALPAO', campo3: 'GALPAO', campo2: 'Complemento']
  dadosTabela << [campo1:'GARAGE', campo3: 'GARAGEM', campo2: 'Complemento']
  dadosTabela << [campo1:'KM', campo3: 'QUILOMETRO', campo2: 'Complemento']
  dadosTabela << [campo1:'LETRA', campo3: 'LETRA', campo2: 'Complemento']
  dadosTabela << [campo1:'LOJA', campo3: 'LOJA', campo2: 'Complemento']
  dadosTabela << [campo1:'LOTE', campo3: 'LOTE', campo2: 'Complemento']
  dadosTabela << [campo1:'MZNINO', campo3: 'MEZANINO', campo2: 'Complemento']
  dadosTabela << [campo1:'NIVEL', campo3: 'NIVEL', campo2: 'Complemento']
  dadosTabela << [campo1:'PAVLH', campo3: 'PAVILHAO', campo2: 'Complemento']
  dadosTabela << [campo1:'PAVMTO', campo3: 'PAVIMENTO', campo2: 'Complemento']
  dadosTabela << [campo1:'PLTIS', campo3: 'PILOTIS', campo2: 'Complemento']
  dadosTabela << [campo1:'QUADRA', campo3: 'QUADRA', campo2: 'Complemento']
  dadosTabela << [campo1:'QUIOSQ', campo3: 'QUIOSQUE', campo2: 'Complemento']
  dadosTabela << [campo1:'SALA', campo3: 'SALA', campo2: 'Complemento']
  dadosTabela << [campo1:'SETOR', campo3: 'SETOR', campo2: 'Complemento']
  dadosTabela << [campo1:'SLJ', campo3: 'SOBRELOJA', campo2: 'Complemento']
  dadosTabela << [campo1:'STAND', campo3: 'STAND', campo2: 'Complemento']
  dadosTabela << [campo1:'SUBSL', campo3: 'SUBSOLO', campo2: 'Complemento']
  dadosTabela << [campo1:'TERREO', campo3: 'TERREO', campo2: 'Complemento']
  
   codTabela = buscaTabela(NOME_TABELA); 
   sequencial = 1;
   percorrer (dadosTabela)  { tabelaAnexosRedesim -> 
    resposta = Fonte_Tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTabela], conteudo: [campo1: tabelaAnexosRedesim.campo1, campo2 : tabelaAnexosRedesim.campo2, campo3 : tabelaAnexosRedesim.campo3, campo4 : sequencial]) 
    sequencial++; 
   }
  
}
