enumerador = importar "enumerador";
valores = importar "valores";

DadosPrincipal = Dados.tributos.v2;
FonteDebitos = DadosPrincipal.debitos;
FonteContribuintes = DadosPrincipal.contribuintes;

esquema = [
  referente: Esquema.objeto([
    codigo: Esquema.caracter,
    descricao: Esquema.caracter
  ]),
  contribuinte: Esquema.objeto([
    codigo: Esquema.inteiro,
    descricao: Esquema.caracter
  ]),
  formaPagto: Esquema.objeto([
    codigo: Esquema.inteiro,
    descricao: Esquema.caracter
  ]),
  complementar: enumerador.esquema,
  ano: Esquema.inteiro,
  descricao: Esquema.caracter,
  moeda: Esquema.caracter,
  situacao: enumerador.esquema,
  dataVencimento: Esquema.data,
  nroParcela: Esquema.inteiro,
  idLancamento: Esquema.inteiro,
  idDebito: Esquema.inteiro,
  vlLancado: Esquema.numero,
  vlDesconto: Esquema.numero,
  vlLancamento: Esquema.numero,
  vlBeneficio: Esquema.numero,
  vlBeneficioTotal: Esquema.numero,
  vlDescontoLancamento: Esquema.numero,
  vlParaTotalReferente: Esquema.numero
]
fonte = Dados.dinamico.v2.novo(esquema);

if (!parametros.situacao?.valor) {
  suspender "A situação é obrigatória!";
}

if (!parametros.creditos?.valor) {
  suspender 'O crédito tributário é obrigatório!';
}

situacao = parametros.situacao.valor.split(',').collect{item -> "'$item'"}.join(',');

criterios = [
  "debito.situacao in ($situacao)",
  "debito.idCredito in ($parametros.creditos.valor)"
];

if (parametros.ano?.valor) {
  criterios += "debito.ano = $parametros.ano.valor";
}

if (parametros.receita?.valor) {
  criterios << "debito.idReceita in ($parametros.receita.valor)";
}

criterioBase = criterios.join(' and ');

criterioContribuinte = '';
if (parametros.contribuinte?.valor) {
  criterioContribuinte = "id in ($parametros.contribuinte.valor) ";
}

contribuintes = FonteContribuintes.busca(campos: 'id, nome', criterio: criterioContribuinte);

// Cache de data e mapa de nomes para evitar chamadas repetidas
def hoje = Datas.hoje();
def contribuintesMap = [:];
contribuintes.each { contribuintesMap[it.id] = it; }

// Processar em lotes de 100 contribuintes para reduzir de ~5000 chamadas para ~50
contribuintes.collate(100).each { lote ->
  def idsLote = lote.collect { it.id }.join(',');
  criterioLote = criterioBase + " and debito.idContribuinte in ($idsLote)";

  def receitasLote = FonteDebitos.receitas.busca(
    campos: "debito(id, idLancamento, idContribuinte, unica, referente(identificador, tipo), ano, dtVencimento, nroParcela, siglaIndexador, situacao, idConfigParcelamento, descricaoParcelamento, complementar, referente), vlLancado, vlDesconto, vlBeneficio, descricao",
    criterio: criterioLote
  );

  // Agrupar receitas por contribuinte em memória (mesmo comportamento anterior)
  def receitasPorContribuinte = receitasLote.groupBy { it.debito.idContribuinte };

  receitasPorContribuinte.each { idContribuinte, receitasTodas ->
    def contribuinte = contribuintesMap[idContribuinte];

    def receitasComValorBase = receitasTodas.collect { receita ->
      def valoresAtualizados = valores.receita(receita, hoje, receitasTodas)
      def valorBase = (valoresAtualizados.vlLancamento != null && valoresAtualizados.vlLancamento.compareTo(BigDecimal.ZERO) > 0) ? valoresAtualizados.vlLancamento : receita.vlLancado
      return [receita: receita, valorBase: valorBase, valoresAtualizados: valoresAtualizados]
    }

    def temParceladoComValor = receitasComValorBase.any {
      it.receita.debito.descricaoParcelamento == 'Parcelado' && it.valorBase.compareTo(BigDecimal.ZERO) > 0
    }

    receitasComValorBase.each { dadosReceita ->
      def receita = dadosReceita.receita
      def valoresAtualizados = dadosReceita.valoresAtualizados
      def valorBase = dadosReceita.valorBase

      def valorParaReferente = BigDecimal.ZERO;
      if (temParceladoComValor) {
        if (receita.debito.descricaoParcelamento == 'Parcelado') {
          valorParaReferente = valorBase;
        }
      } else {
        valorParaReferente = valorBase;
      }

      linha = [
        idDebito: receita.debito.id,
        idLancamento: receita.debito.idLancamento,
        referente: [
          codigo: receita.debito.referente?.identificador,
          descricao: receita.debito.referente?.descricao
        ],
        contribuinte: [
          codigo: contribuinte?.id,
          descricao: contribuinte?.nome
        ],
        formaPagto: [
          codigo: receita.debito.idConfigParcelamento,
          descricao: receita.debito.descricaoParcelamento
        ],
        ano: receita.debito.ano,
        descricao: receita.descricao,
        complementar: enumerador.converter(receita.debito?.complementar),
        nroParcela: receita.debito.nroParcela,
        moeda: receita.debito.siglaIndexador,
        situacao: enumerador.converter(receita.debito?.situacao),
        dataVencimento: receita.debito.dtVencimento,
        vlLancado: receita.vlLancado,
        vlDesconto: receita.vlDesconto,
        vlBeneficio: receita.vlBeneficio,
        vlBeneficioTotal: receita.debito.unica.valor == "SIM" ? 0 : receita.vlBeneficio,
        vlLancamento: valoresAtualizados.vlLancamento,
        vlDescontoLancamento: valoresAtualizados.vlDescontoLancamento,
        vlParaTotalReferente: valorParaReferente
      ];
      fonte.inserirLinha(linha);
    }
  }
}

retornar fonte;
