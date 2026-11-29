utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  numeroDocumento: Esquema.caracter,
  credor: Esquema.caracter,
  dataDocumento: Esquema.data,
  valorDocumento: Esquema.numero,
  numeroLeiDocumento: Esquema.caracter,
  dataLeiDocumento: Esquema.data,
  saldoAnterior: Esquema.numero,
  emissao: Esquema.numero,
  resgate: Esquema.numero, 
  saldo: Esquema.numero,
  quebra: Esquema.inteiro,
  listaAssinaturas: Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter
  ]),
  nomesEntidades: Esquema.caracter,
  emissaoPeriodo: Esquema.caracter,
  siaficIdentificacao: Esquema.caracter
] ; 

fonte = Dados.dinamico.v2.novo(esquema);

// ENUM'S DO TIPO DA DIVIDA
/*
EMPRESTIMO
FINANCIAMENTO
DIVIDA_MOBILIARIA
RECEBIMENTO_ANTECIPADO_VALORES
ARRENDAMENTO_MERCANTIL_LEASING
ARO
CONFISSAO_DIVIDA
*/
// ENUM'S DO COMPLEMENTO DO TIPO DA DIVIDA
/*
INTERNO
EXTERNO
*/

consolidado = parametros.consolidado.selecionado.valor;
entidade = parametros.entidade?.selecionados?.valor;
entidade = Caracteres.esquerda(""+entidade,500);
entidade = Caracteres.substituir(entidade,"]", "");
entidade = Caracteres.substituir(entidade,"[", "");
exercicio = parametros.exercicio.valor;
mes = parametros.mes.valor;
codigoAssinatura = parametros.assinatura.valor;
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 
p_tipo = parametros.p_tipo?.selecionados?.valor?: null;  
p_complemento = parametros.p_complemento?.selecionado?.valor?: null;
p_descricaoDivida = parametros.p_descricaoDivida?.selecionados?.valor;
p_marcador = parametros.p_marcador?.selecionados?.valor;
p_descricaoPrecatorio = parametros.p_descricaoPrecatorio?.selecionados?.valor;
p_tipoPrecatorio = parametros.p_tipoPrecatorio?.selecionado?.valor?: null;
p_precatoriosNaoVencidos= parametros.p_precatoriosNaoVencidos?.selecionado?.valor?: 'S';

nomeMes = { valor ->
  mesNome = "";
  if(valor == 1){mesNome = "Janeiro"};
    if(valor == 2){mesNome = "Fevereiro"};
      if(valor == 3){mesNome = "Março"};
        if(valor == 4){mesNome = "Abril"};
          if(valor == 5){mesNome = "Maio"};
            if(valor == 6){mesNome = "Junho"};
              if(valor == 7){mesNome = "Julho"};
                if(valor == 8){mesNome = "Agosto"};
                  if(valor == 9){mesNome = "Setembro"};
                    if(valor == 10){mesNome = "Outubro"};
                      if(valor == 11){mesNome = "Novembro"};
                        if(valor == 12){mesNome = "Dezembro"};
                          return mesNome;
}
emissaoPeriodo = "";
emissaoPeriodo = "Janeiro a " + nomeMes(Integer.valueOf(mes));

nomesEntidades = "";
if(consolidado == "N"){
  entidades = Dados.contabilidade.v1.entidades.busca(campos:"nome",criterio: "id in ($entidade)")
  for(e in entidades){
    if(nomesEntidades != ""){
      nomesEntidades += ",";
    }
    nomesEntidades +=  e.nome;
  }
}

//ASSINATURAS
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                                             false, 
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)

divida = Dados.contabilidade.v1.movimentacaoDivida;
camposDivida = "exercicio.ano,entidade.id,mes,tipoDivida,tipoRegistro,";
camposDivida += "divida.id,divida.numero,divida.data,divida.tipo.tipo,divida.valor,divida.ato.numero,divida.ato.dataSancao,"
camposDivida += "precatorio.id,precatorio.data,precatorio.valor,precatorio.numero,precatorio.ato.dataSancao,precatorio.ato.numero,precatorio.marcadores,"
camposDivida += "valorReconhecido,valorIncorporado,valorCancelado,valorArrecadadoOrc,valorArrecadadoExt,valorPago,";
camposDivida += "divida(credor(nome)), precatorio(credor(nome))"
criterioDivida = "";
if(consolidado == "S"){
  criterioDivida = "((exercicio.ano <= $exercicio and mes <= $mes) or (exercicio.ano < $exercicio))"
}else{
  if(entidade == "" || entidade == nulo){
    criterioDivida = "((exercicio.ano <= $exercicio and mes <= $mes) or (exercicio.ano < $exercicio))"
  }else{
    criterioDivida = "((exercicio.ano <= $exercicio and mes <= $mes) or (exercicio.ano < $exercicio)) and entidade.id in ($entidade)"
  }
}

if(p_complemento != nulo){
  if(p_complemento == 'INTERNO'){
    criterioDivida += " and divida.tipo.complemento = 'INTERNO'"
  }else{
    criterioDivida += " and divida.tipo.complemento = 'EXTERNO'"
  }
}  

listaTipoDivida = [];

if(p_tipo != nulo){
  p_tipo_divida = p_tipo?:['EMPRESTIMO', 'FINANCIAMENTO', 'DIVIDA_MOBILIARIA', 'RECEBIMENTO_ANTECIPADO_VALORES', 'ARRENDAMENTO_MERCANTIL_LEASING', 'ARO', 'CONFISSAO_DIVIDA']
  
  if(p_tipo_divida.contains('EMPRESTIMO')){
    listaTipoDivida << "'EMPRESTIMO'"
  }
  if(p_tipo_divida.contains('FINANCIAMENTO')){
    listaTipoDivida << "'FINANCIAMENTO'"
  }
  if(p_tipo_divida.contains('DIVIDA_MOBILIARIA')){
    listaTipoDivida << "'DIVIDA_MOBILIARIA'"
  }
  if(p_tipo_divida.contains('RECEBIMENTO_ANTECIPADO_VALORES')){
    listaTipoDivida << "'RECEBIMENTO_ANTECIPADO_VALORES'"
  }
  if(p_tipo_divida.contains('ARRENDAMENTO_MERCANTIL_LEASING')){
    listaTipoDivida << "'ARRENDAMENTO_MERCANTIL_LEASING'"
  }
  if(p_tipo_divida.contains('ARO')){
    listaTipoDivida << "'ARO'"
  }
  if(p_tipo_divida.contains('CONFISSAO_DIVIDA')){
    listaTipoDivida << "'CONFISSAO_DIVIDA'"
  }
  
  if(listaTipoDivida != []){
    criterioDivida += " and divida.tipo.tipo in (${listaTipoDivida.join(",")})"
  }
}  

if(p_descricaoDivida != []){
  criterioDivida += " and divida.tipo.descricao in ('${p_descricaoDivida.join("','")}')"  						   
}                             

if(p_tipoPrecatorio != nulo){
  if(p_tipoPrecatorio == 'ORDINARIO'){
    criterioDivida += " and precatorio.tipo.tipo = 'ORDINARIO'"
  }else{
    criterioDivida += " and precatorio.tipo.tipo = 'ESPECIAL'"
  }
} 

if(p_descricaoPrecatorio != []){
  criterioDivida += " and precatorio.tipo.descricao in ('${p_descricaoPrecatorio.join("','")}')"  						   
}                             

if(p_marcador != []){  
  criterioDivida += " and (divida.marcador.descricao in ('${p_marcador.join("','")}') or precatorio.marcador.descricao in ('${p_marcador.join("','")}'))"
}                

mapaMovimentoDivida = [:]

for(div in divida.busca(campos: camposDivida,criterio: criterioDivida)){ 
  
  auxSaldoAnterior = 0.0;
  auxEmissao = 0.0;
  auxResgate = 0.0;
  auxSaldo = 0.0;
  idDocumento = "";
  numeroDocumento = "";
  dataDocumento = "";
  valorDocumento = "";
  numeroLeiDocumento = "";
  dataLeiDocumento = "";
  credor = "";
  quebra = 0;
  
  //Desconsiderar Precatórios Não Vencidos - Lógica copiada de Anexo 2 da RGF - PRECATÓRIOS POSTERIORES A 05/05/2000 (Não incluídos na DCL)²
  if(p_precatoriosNaoVencidos == 'N' &&
     (div.precatorio.marcadores.expressao(~/DC: Precatório Posterior 05\/05\/2000 \(Não Vencido\)/).encontrouPadrao()  == true  &&
      div.precatorio.marcadores.expressao(~/DC: Precatório Posterior 05\/05\/2000 \(Vencido\)/).encontrouPadrao()      == false &&
      div.precatorio.marcadores.expressao(~/DC: Precatório Anterior 05\/05\/2000/).encontrouPadrao()                   == false)){
    continue
  }
  
  if(div.divida.id != 0){
    idDocumento = div.divida.id;
    numeroDocumento = div.divida.numero;
    dataDocumento = div.divida.data;
    valorDocumento = Numeros.arredonda(div.divida.valor,2);
    numeroLeiDocumento = div.divida.ato.numero;
    dataLeiDocumento = div.divida.ato.dataSancao;
    credor = div.divida.credor.nome;
    quebra = 1;
    
  }else{
    idDocumento = div.precatorio.id;
    numeroDocumento = div.precatorio.numero;
    dataDocumento = div.precatorio.data;
    valorDocumento = Numeros.arredonda(div.precatorio.valor,2);
    numeroLeiDocumento = div.precatorio.ato.numero;
    dataLeiDocumento = div.precatorio.ato.dataSancao;
    credor = div.precatorio.credor.nome;
    quebra = 2;
  }
  
  chaveDivida = [
    chave: "$div.tipoDivida$idDocumento$numeroDocumento$dataDocumento"
  ];
  
  if(div.tipoDivida == "DIV"){
    
    if(div.exercicio.ano < exercicio){
      
      if(div.divida.tipo.tipo != "EMPRESTIMO" && div.divida.tipo.tipo != "DIVIDA_MOBILIARIA" &&  div.divida.tipo.tipo != "ARO"){
        auxSaldoAnterior = ((div.valorReconhecido  + div.valorIncorporado) - (div.valorCancelado + div.valorPago));
      }
      if(div.divida.tipo.tipo == "EMPRESTIMO" || div.divida.tipo.tipo == "DIVIDA_MOBILIARIA"){
        vlJuros = ((div.tipoRegistro in ["JUR","ENC"]) ? div.valorReconhecido : 0.00);
        auxSaldoAnterior = ((div.valorArrecadadoOrc + div.valorIncorporado + vlJuros) - (div.valorCancelado + div.valorPago));  
      }
      if(div.divida.tipo.tipo == "ARO"){
        auxSaldoAnterior = ((div.valorArrecadadoExt + div.valorIncorporado ) - (div.valorCancelado));
      }			
      auxSaldo = auxSaldoAnterior;
      
    }else{
      if(div.exercicio.ano == exercicio){
        
        // VALOR EMISSAO DA DIVIDA
        if(div.divida.tipo.tipo != "EMPRESTIMO" && div.divida.tipo.tipo != "DIVIDA_MOBILIARIA" &&  div.divida.tipo.tipo != "ARO"){
          auxEmissao = (div.valorReconhecido + div.valorIncorporado);
        }
        if(div.divida.tipo.tipo == "EMPRESTIMO" || div.divida.tipo.tipo == "DIVIDA_MOBILIARIA"){
          vlJuros = ((div.tipoRegistro in ["JUR","ENC"]) ? div.valorReconhecido : 0.00);
          auxEmissao =  (div.valorArrecadadoOrc + div.valorIncorporado + vlJuros);
        }
        if(div.tipoDivida == "DIV" && div.divida.tipo.tipo == "ARO"){
          auxEmissao =  (div.valorArrecadadoExt + div.valorIncorporado);
        }
        // VALOR DO RESGATE 
        auxResgate = (div.valorCancelado + div.valorPago);
        // VALOR DO SALDO
        auxSaldo = ((auxSaldoAnterior + auxEmissao) - (auxResgate)); 
      }
    }		
  }else{
    if(div.exercicio.ano < exercicio){
      // VALOR DO SALDO ANTERIOR
      auxSaldoAnterior = ((div.valorReconhecido + div.valorIncorporado) - (div.valorCancelado + div.valorPago));
      // VALO DE EMISSÃO DO PRECATÓRIO
      auxEmissao = 0.0;
      // VALOR DO RESGATE 
      auxResgate = 0.0;
      //VALOR DO SALDO
      auxSaldo =auxSaldoAnterior ;
    }else{
      if(div.exercicio.ano == exercicio){
        // VALOR DO SALDO ANTERIOR
        auxSaldoAnterior = 0.0;
        // VALO DE EMISSÃO DO PRECATÓRIO
        auxEmissao = (div.valorReconhecido + div.valorIncorporado);
        // VALOR DO RESGATE 
        auxResgate = (div.valorCancelado + div.valorPago);
        //VALOR DO SALDO
        auxSaldo = ((auxSaldoAnterior + auxEmissao) - (auxResgate)); 
      }
    }
  }
  
  // MONTA O AGRUPAMENTO DOS DADOS DO RELATÓRIO;
  if(mapaMovimentoDivida[chaveDivida]){
    mapaMovimentoDivida[chaveDivida] = [
      numeroDocumento: numeroDocumento,
      credor: credor,
      dataDocumento: dataDocumento,
      valorDocumento: valorDocumento,
      numeroLeiDocumento: numeroLeiDocumento,
      dataLeiDocumento: dataLeiDocumento,
      saldoAnterior: mapaMovimentoDivida[chaveDivida].saldoAnterior + auxSaldoAnterior,
      emissao: mapaMovimentoDivida[chaveDivida].emissao + auxEmissao,
      resgate: mapaMovimentoDivida[chaveDivida].resgate + auxResgate, 
      saldo: mapaMovimentoDivida[chaveDivida].saldo + auxSaldo
    ] ;
  }else{
    mapaMovimentoDivida[chaveDivida] = [
      numeroDocumento: numeroDocumento,
      credor: credor,
      dataDocumento: dataDocumento,
      valorDocumento: valorDocumento,
      numeroLeiDocumento: numeroLeiDocumento,
      dataLeiDocumento: dataLeiDocumento,
      saldoAnterior: auxSaldoAnterior,
      emissao: auxEmissao ,
      resgate: auxResgate, 
      saldo: auxSaldo,
      quebra: quebra
    ];
  }
  
}// FIM DO PERCORRER DOS DADOS DA FONTE DA DIVIDA 

existeLinha = "false";
mapaMovimentoDivida.each{a,b ->
  if(b.saldo > 0 || b.saldoAnterior > 0 || b.resgate > 0 || b.emissao > 0){
    existeLinha = "true"
    fonte.inserirLinha([
      numeroDocumento: b.numeroDocumento,
      credor: b.credor,
      dataDocumento: b.dataDocumento,
      valorDocumento: b.valorDocumento,
      numeroLeiDocumento: b.numeroLeiDocumento,
      dataLeiDocumento: b.dataLeiDocumento,
      saldoAnterior: b.saldoAnterior,
      emissao: b.emissao,
      resgate: b.resgate, 
      saldo: b.saldo,
      quebra: quebra,
      listaAssinaturas: listaAssinaturas,
      nomesEntidades: nomesEntidades,
      emissaoPeriodo: emissaoPeriodo,
      siaficIdentificacao: siaficIdentificacao
    ]);
  }
}

if(existeLinha == "false"){
  fonte.inserirLinha([
    numeroDocumento: "SEM_DADOS_EMITIR",
    credor: "",
    dataDocumento: Datas.hoje(),
    valorDocumento: 0.0,
    numeroLeiDocumento: "",
    dataLeiDocumento: Datas.hoje(),
    saldoAnterior: 0.0,
    emissao: 0.0,
    resgate: 0.0, 
    saldo: 0.0,
    quebra: Integer.valueOf(0),
    listaAssinaturas: listaAssinaturas,
    nomesEntidades: nomesEntidades,
    emissaoPeriodo: emissaoPeriodo,
    siaficIdentificacao: siaficIdentificacao
  ]);
}

retornar fonte;