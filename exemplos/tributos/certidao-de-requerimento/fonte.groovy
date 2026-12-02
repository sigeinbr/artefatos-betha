esquema = [
  nomeRequerente: Esquema.caracter,
  documentoRequerente: Esquema.caracter,
  codigoRequerente: Esquema.caracter,
  numero: Esquema.caracter,
  processo:Esquema.caracter,
  dataDeferimento: Esquema.caracter,
  tipo: Esquema.caracter,
  dataVigencia: Esquema.caracter,
  situacao: Esquema.caracter,
  motivo: Esquema.caracter,
  justificativa: Esquema.caracter,
  beneficioFiscal: Esquema.caracter,
  percentual: Esquema.caracter,
  receita: Esquema.caracter,
  referente: Esquema.caracter,
]

fonte = Dados.dinamico.v2.novo(esquema);

manutencao = Dados.tributos.v2.manutencoesCalculos.busca(criterio: "idManutencoesCalculos = $parametros.codigo.valor")

percorrer (manutencao) { m ->
  
  se(m.situacao.valor != 'DEFERIDO' && m.situacao.valor != 'DEFERIDO_PARCIALMENTE'){suspender "O requerimento não está deferido."}
  se(m.abrangencia.valor == 'GERAL'){suspender "O requerimento é de abrangência geral."}
  
  dataVigencia = m.tipoVigencia.valor == "ANO" ? "$m.anoVigencia" : (m.dataIniVigencia.formatar("dd/MM/yyyy")+" - "+m.dataFimVigencia.formatar("dd/MM/yyyy"));
    
  receitaManutencao = Dados.tributos.v2.manutencoesCalculos.creditosReceitas.busca(criterio: "manutencao.id = $m.id",primeiro:true);
  
  lancamento = Dados.tributos.v2.manutencoesCalculos.lancamentos.busca(parametros:["idManutencaoCalculo":m.id],primeiro:true);
  
  linha = [
    nomeRequerente: m.requerente.nome?:"-",  
    documentoRequerente: m.requerente.cpfCnpj?:"-",
    codigoRequerente: m.requerente.codigo?:"-",
    numero: m.idManutencoesCalculos?:"-",
    processo: m.numeroProcesso?:"-",
    dataDeferimento: m.dataDeferimento.formatar("dd/MM/yyyy")?:"-",
    tipo: m.tipoSolicitacao.valor?:"-",
    dataVigencia: dataVigencia?:"-",
    situacao: m.situacao.descricao?:"-",
    motivo: m.motivo?:"-",
    justificativa: m.justificativa?:"-",
    beneficioFiscal: "$m.beneficioFiscal.tipo.descricao - $m.beneficioFiscal.descricao",
    percentual: receitaManutencao.percLancado?:"",
    receita: receitaManutencao.vinculoCreditoComReceita.creditoTributario.abreviatura +" - "+receitaManutencao.vinculoCreditoComReceita.creditoTributario.descricao,
    referente: (lancamento.referente?.tipoCadastro?:"") +" - "+ lancamento.referente.codigo
  ];
  
  imprimir linha
  fonte.inserirLinha(linha);
}
retornar fonte;