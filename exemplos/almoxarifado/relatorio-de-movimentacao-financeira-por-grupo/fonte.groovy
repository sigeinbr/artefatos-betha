esquema = [  
  descricaoGrupo: Esquema.caracter,
  saldoAnterior: Esquema.numero,
  entrada: Esquema.numero,
  saida: Esquema.numero,
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  
  listInconsistentes: Esquema.objeto([
    tipoMovimento: Esquema.caracter,
    numeroMovimento: Esquema.caracter,
    dataMovimento: Esquema.caracter,
  ])
]

//Fontes 
fonte = Dados.dinamico.v2.novo(esquema);
fonteEntidades = Dados.almoxarifado.v1.entidades;
fonteMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;

//Param 
pEntidade = parametros.pEntidade.selecionado.valor;
pAlmoxarifados = parametros.pAlmoxarifados?.selecionados?.valor?:nulo;
pDataIni = parametros.pDataIni.valor.format("yyyy-MM-dd'T'00:00:00");
pDataFim = parametros.pDataFim.valor?.format("yyyy-MM-dd'T'23:59:59")?:Datas.hoje().format("yyyy-MM-dd'T'23:59:59"); 
pGrupo = parametros.pGrupo.selecionados?.valor?:nulo;


pAnoMovimento = fonteMovimentoAlmoxarifado.busca(ordenacao: "dataHoraMovimento asc", campos: "dataHoraMovimento").take(1).collect{it.dataHoraMovimento.ano}[0] ?: 1800

pAnoInicial = parametros.pDataIni.valor.ano
pMesInicial = parametros.pDataIni.valor.mes

//DADOS ENTIDADE
fonteEntidades.busca(criterio:  "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = itemEntidades?.cnpj ?: "";  
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = itemEntidades?.cep ?: "";  
  entidade_telefone = itemEntidades?.telefone ?: "";
  entidade_email = itemEntidades?.email ?: "";
  entidade_site = itemEntidades?.site ?: "";
}

//Movimentos 
criterioMovimento = "dataHoraMovimento >= $pDataIni and dataHoraMovimento <= $pDataFim and entidade.id = $pEntidade"

if(pAlmoxarifados){
  criterioMovimento += " and almoxarifado.id in (${pAlmoxarifados.join(', ')})"  
}

if(pGrupo){
  criterioMovimento += " and material.grupo.id in (${pGrupo.join(', ')})"  
}

mapMovimentos = [:]
listInconsistentes = [].toSet()
//cont = 0
dadosMovimentoAlmoxarifado = fonteMovimentoAlmoxarifado.busca(criterio: criterioMovimento, campos: "id, dataHoraMovimento, material(grupo(id, descricao)), valorTotalMovimento, tipoMovimento, entradaMaterial(dataEntrada, numeroEntrada, situacaoEntrada), saidaMaterial(dataSaida, numeroSaida, situacaoSaida)").each{ itemMovimentoAlmoxarifado ->
  
  imprimir itemMovimentoAlmoxarifado
  
  if((itemMovimentoAlmoxarifado.tipoMovimento.equals("ENTRADA") && itemMovimentoAlmoxarifado.entradaMaterial.situacaoEntrada != "FINALIZADA") || (itemMovimentoAlmoxarifado.tipoMovimento.equals("SAIDA") && itemMovimentoAlmoxarifado.saidaMaterial.situacaoSaida != "FINALIZADA")){
  
  //if(cont < 10){  
    //cont ++
  listInconsistentes << [
      tipoMovimento: itemMovimentoAlmoxarifado.$tipoMovimento.descricao,
      numeroMovimento: itemMovimentoAlmoxarifado.tipoMovimento.equals("ENTRADA") ? itemMovimentoAlmoxarifado.entradaMaterial.numeroEntrada : itemMovimentoAlmoxarifado.saidaMaterial.numeroSaida,
      dataMovimento: itemMovimentoAlmoxarifado.tipoMovimento.equals("ENTRADA") ? itemMovimentoAlmoxarifado.entradaMaterial.dataEntrada.format("dd/MM/yyyy") : itemMovimentoAlmoxarifado.saidaMaterial.dataSaida.format("dd/MM/yyyy")
    ]
  }
  
  
  chave = itemMovimentoAlmoxarifado.material.grupo.id
  
  if(!mapMovimentos[chave]){
    mapMovimentos[chave] = [
      descricaoGrupo: itemMovimentoAlmoxarifado.material.grupo.descricao,
      saldoAnterior: 0.0,
      entrada: itemMovimentoAlmoxarifado.tipoMovimento.equals("ENTRADA") ? itemMovimentoAlmoxarifado.valorTotalMovimento : 0.00,
      saida: itemMovimentoAlmoxarifado.tipoMovimento.equals("SAIDA") ? itemMovimentoAlmoxarifado.valorTotalMovimento : 0.00,
      entidade_cnpj: entidade_cnpj,
      entidade_bairro: entidade_bairro,
      entidade_endereco: entidade_endereco,
      entidade_cep: entidade_cep,
      entidade_numero: entidade_numero,
      entidade_telefone: entidade_telefone,
      entidade_email: entidade_email,
      entidade_site: entidade_site,
      entidade_nomeEstado: entidade_nomeEstado,
      entidade_nomeMunicipio: entidade_nomeMunicipio,
      listInconsistentes: listInconsistentes,
    ]
  }else{
    mapMovimentos[chave]['entrada'] += itemMovimentoAlmoxarifado.tipoMovimento.equals("ENTRADA") ? itemMovimentoAlmoxarifado.valorTotalMovimento : 0.00
    mapMovimentos[chave]['saida'] += itemMovimentoAlmoxarifado.tipoMovimento.equals("SAIDA") ? itemMovimentoAlmoxarifado.valorTotalMovimento : 0.00
  }
}

for(ano in pAnoMovimento..pAnoInicial){
  mapMovimentos.keySet().each{ idGrupo ->
    
    for(mes in 1..12){
      
      dataIni = Date.parse("yyyy-MM-dd", "${ano}-${mes}-01").format("yyyy-MM-dd'T'00:00:00")
      
      if(ano == pAnoInicial){
        if(mes == pMesInicial){
          dataFim = pDataIni
        }else if(mes > pMesInicial){
          return
        }else{
          dataFim = finalMes(Date.parse("yyyy-MM-dd", "${ano}-${mes}-01")).format("yyyy-MM-dd'T'23:59:59")
        }
      }else{
        dataFim = finalMes(Date.parse("yyyy-MM-dd", "${ano}-${mes}-01")).format("yyyy-MM-dd'T'23:59:59")
      }
      
      criterioMovimentoAux = "dataHoraMovimento >= $dataIni and dataHoraMovimento <= $dataFim and entidade.id = $pEntidade and material.grupo.id = $idGrupo"
      
      if(pAlmoxarifados){
        criterioMovimentoAux += " and almoxarifado.id in (${pAlmoxarifados.join(', ')})"  
      }

      dadosMovimentoAlmoxarifado = fonteMovimentoAlmoxarifado.busca(criterio: criterioMovimentoAux, campos: "id, dataHoraMovimento, material(grupo(id)), valorTotalMovimento, tipoMovimento").each{ itemMovimentoAlmoxarifado ->
        
        chave = itemMovimentoAlmoxarifado.material.grupo.id
        
        if(itemMovimentoAlmoxarifado.tipoMovimento.equals("ENTRADA")){
          mapMovimentos[chave]['saldoAnterior'] += itemMovimentoAlmoxarifado.valorTotalMovimento
        }else{
          mapMovimentos[chave]['saldoAnterior'] -= itemMovimentoAlmoxarifado.valorTotalMovimento
        }
      }                                       
    }
  }
}

def finalMes(d) {
  Calendar calendar = Calendar.getInstance();
  calendar.set(d.ano, (d.mes - 1), 1);
  calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
  return calendar.getTime()
}

mapMovimentos.each{ chave, valor ->
  imprimir 'valor: ' + valor
  fonte.inserirLinha(valor)
}

retornar fonte