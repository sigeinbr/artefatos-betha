enumerador = importar "enumerador";

esquema = [
  requerenteid				: Esquema.inteiro,
  requerentecodigo			: Esquema.inteiro,
  requerentenome 			: Esquema.caracter,
  requerentecnpj			: Esquema.caracter,
  numeroProcesso			: Esquema.caracter,
  observacao				: Esquema.caracter,
  justificativa				: Esquema.caracter,
  motivo					: Esquema.caracter,
  idManutencoesCalculo 		: Esquema.inteiro,
  dataDeferimento 			: Esquema.data,
  datarequerimento  		: Esquema.data,
  nomereceita 				: Esquema.caracter,
  abreviaturareceita		: Esquema.caracter,
  valorreceita 				: Esquema.numero,
  lancamentocadastro		: Esquema.caracter,
  lancamentotipocadastro 	: Esquema.caracter,
  usuarioMovtoDeferimento	: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

///============== Inicio ================================================================
// Busca dados
fonteManutencoesCalculos = Dados.tributos.v2.manutencoesCalculos;
fonteLancamentos = Dados.tributos.v2.manutencoesCalculos.lancamentos.v2;
fonteCreditosReceitas = Dados.tributos.v2.manutencoesCalculos.creditosReceitas;

camposManutencao = "id,requerente.id";
filtroManutencoesCalculos = "tipoSolicitacao = 'CANCELAMENTO' ";

se(parametros.requerenteid?.valor) {
    idRequerente = parametros.requerenteid?.valor;
    filtroManutencoesCalculos += " and requerente.id in ($idRequerente)";
};

se(parametros.dataDeferimentoinicial?.valor) {
    filtroManutencoesCalculos += " and dataDeferimento >= '${parametros.dataDeferimentoinicial.valor.formatar('yyyy-MM-dd')}'";
};

se(parametros.dataDeferimentofinal?.valor) {
    filtroManutencoesCalculos += " and dataDeferimento <= '${parametros.dataDeferimentofinal.valor.formatar('yyyy-MM-dd')}'";
};

se (parametros.creditoTributarioid?.valor) {
    creditoTributarioid = parametros.creditoTributarioid.valor;
    filtroManutencoesCalculos += " and creditoTributario.id in (${creditoTributarioid})";
};

se (parametros.economico?.valor) {
    filtroManutencoesCalculos += " and referente.id in ($parametros.economico)";
};

se (parametros.imovel?.valor) {
    filtroManutencoesCalculos += " and referente.id in ($parametros.imovel)";
};

imprimir filtroManutencoesCalculos;

lancamentos = [];
creditosReceitas = [];

dadosManutencoesCalculos = fonteManutencoesCalculos.busca(campos: camposManutencao, criterio: filtroManutencoesCalculos)

percorrer(dadosManutencoesCalculos) { manutencao ->
    dadosLancamentos = fonteLancamentos.busca(campos: "referente(tipoCadastro, codigo)", parametros: ["idManutencaoCalculo": manutencao.id])
    percorrer(dadosLancamentos) { lancamento ->
        lancamentos = [
                lancamentocadastro    : lancamento.referente.codigo,
                lancamentotipocadastro: lancamento.referente.tipoCadastro,
                idLancamento          : lancamento.idLancamento
        ];
    };
    dadosCreditosReceitas = fonteCreditosReceitas.busca(campos: "vinculoCreditoComReceita(receita(descricao, abreviatura)), valorLancado", parametros: ["idManutencaoCalculo": manutencao.id])
    valorCancelado = 0
    percorrer(dadosCreditosReceitas) { creditoReceita ->
        creditosReceitas = [
                nomeReceita       : creditoReceita.vinculoCreditoComReceita.receita.descricao,
                abreviaturaReceita: creditoReceita.vinculoCreditoComReceita.receita.abreviatura,
                valorReceita      : creditoReceita.valorLancado
        ];
        valorCancelado += creditosReceitas.valorReceita

        se (creditosReceitas == []) {
            creditosReceitas = [
                    nomeReceita       : 0,
                    abreviaturaReceita: 0,
                    valorReceita      : 0
            ]
        }
    };

    linha = [
            idManutencao           : manutencao.id,
            usuarioMovtoDeferimento: manutencao.usuarioMovtoDeferimento,
            requerenteid           : manutencao.requerente.id,
            requerentecodigo       : manutencao.requerente.codigo,
            requerentenome         : manutencao.requerente.nome,
            requerentecnpj         : manutencao.requerente.cpfCnpj,
            numeroProcesso         : manutencao.numeroProcesso,
            observacao             : manutencao.observacao,
            justificativa          : manutencao.justificativa,
            motivo                 : manutencao.motivo,
            datarequerimento       : manutencao.dataRequerimento,
            dataDeferimento        : manutencao.dataDeferimento,
            idManutencoesCalculo   : manutencao.idManutencoesCalculos,
            nomereceita            : creditosReceitas.nomeReceita,
            abreviaturareceita     : creditosReceitas.abreviaturaReceita,
            valorreceita           : valorCancelado,
            idLancamento           : lancamentos.idLancamento,
            lancamentocadastro     : lancamentos.lancamentocadastro ?: "",
            lancamentotipocadastro : lancamentos.lancamentotipocadastro?.descricao ?: ""
    ];
    fonte.inserirLinha(linha);

    imprimir linha
    imprimir '================================================================== '
};
retornar fonte;