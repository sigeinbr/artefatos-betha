enumerador = importar "enumerador"  
esquema = [
    codigo: Esquema.caracter,
    requerente: Esquema.caracter,
    codRequerente: Esquema.caracter,
    docRequerente: Esquema.caracter,
    tipoBeneficio: Esquema.caracter,
    descBeneficio: Esquema.caracter,
    vigencia: Esquema.caracter,
    dtDeferimento: Esquema.caracter,
    processo: Esquema.caracter,
    referente: Esquema.caracter,
    observacao: Esquema.caracter
  ];
fonte = Dados.dinamico.v2.novo(esquema);

p_situacao = parametros?.situacao?.selecionado?.valor?:"";
p_ano = parametros?.ano?.valor?:"";
p_tipoRef = parametros.tipoRef?.selecionado?.valor?:""
p_requerente = parametros.requerente?.selecionado?.valor?:"";
p_codigo = parametros.codigoManutencao?.valor?:"";
p_tipoSolicita = parametros.tipoSolicita?.selecionado?.valor?:""

criterio = "beneficioFiscal.tipo is not null"
se(p_situacao!=""){criterio += " and situacao in ('$p_situacao')"}
se(p_ano != ""){criterio += " and (dataIniVigencia >= '$p_ano-01-01' or dataFimVigencia <= '$p_ano-12-31' or anoVigencia = $p_ano)"}
se(p_requerente!=""){criterio += " and requerente.id in ($p_requerente)"}
se(p_codigo!=""){criterio += " and idManutencoesCalculos in ($p_codigo)"}
se(p_tipoSolicita!=""){criterio += " and tipoSolicitacao = '$p_tipoSolicita'"}

listaVerifica = []

manutencao = Dados.tributos.v2.manutencoesCalculos.busca(criterio:criterio, ordenacao: "dataDeferimento asc")
percorrer (manutencao) { m ->
  criterioLanc = ""
  se(p_tipoRef != ""){criterioLanc = "referente.tipo = '$p_tipoRef'"}
  lancamento = Dados.tributos.v2.manutencoesCalculos.lancamentos.busca(criterio: criterioLanc,parametros:["idManutencaoCalculo":"$m.id"]) 
  percorrer (lancamento){ l ->
    tipo = enumerador.converter(l.referente.tipoCadastro)
    vigencia = m.anoVigencia
    inicioVigencia = m.dataIniVigencia.formatar("dd/MM/yyyy")
    finalVigencia = m.dataFimVigencia.formatar("dd/MM/yyyy")
    se(m.anoVigencia<=1900){vigencia = "$inicioVigencia - $finalVigencia" }
    referente = "$l.referente.descricao"
    se(tipo.valor == 'IMOVEIS'){
      inscImob = Dados.tributos.v2.imoveis.busca(criterio: "codigo = $l.referente.codigo",primeiro:true).inscricaoImobiliariaFormatada?:""
      referente += " - $inscImob"
    }  
    
    se(m.idManutencoesCalculos in listaVerifica){continuar()}
    
    listaVerifica <<  m.idManutencoesCalculos
    
    linha=[
      codigo: m.idManutencoesCalculos?:"",
      requerente: m.requerente.nome?:"",
      codRequerente: m.requerente.codigo?:"",
      docRequerente: m.requerente.cpfCnpj?:"",
      tipoBeneficio: m.beneficioFiscal.tipo.valor?:"",
      descBeneficio: m.beneficioFiscal.descricao?:"",
      vigencia: "$vigencia",
      dtDeferimento: m.dataDeferimento.formatar("dd/MM/yyyy")?:"",
      processo: m.numeroProcesso?:"",
      referente: referente?:"",
      observacao: m.observacao?:""
    ]
    fonte.inserirLinha(linha)
    imprimir linha
  }
}
retornar fonte