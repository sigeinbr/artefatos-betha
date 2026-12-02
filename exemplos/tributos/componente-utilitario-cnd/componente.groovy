//Característica: https://desenv.betha.com.br/browse/TRIB-9072
//Exemplo de uso: possuiPendencia(4648555, 121, "IMOVEL", Datas.formatar(Datas.hoje(),"yyyy-MM-dd"))
FONTE_TRIBUTOS = Dados.tributos.v2;

possuiPendencia = {contribuinte, referente, tipoReferente, dataBase ->
  
  tipo = [
    "IMOVEL" : "idImovel", 
    "ECONOMICO" : "idEconomico"
  ]
  
  totalPendencias = 0
  
  //Débitos
  respostaDebito = FONTE_TRIBUTOS.debitos.busca(criterio: "situacao = 'ABERTO' and unica = 'NAO' and idContribuinte = $contribuinte and ${tipo[tipoReferente]} = $referente", primeiro: true)
  totalPendencias += respostaDebito.size();
  
  //Dívidas
  respostaDivida = FONTE_TRIBUTOS.dividas.busca(criterio: "situacaoDivida in ('ABERTO','SUSPENSA') and contribuinte.id = $contribuinte and ${tipo[tipoReferente]} = $referente", primeiro: true)
  totalPendencias += respostaDivida.size();
  
  //Parcelamentos
  respostaParcelasParcelamentos = FONTE_TRIBUTOS.parcelamentos.parcelas.busca(criterio: "situacao = 'ABERTO' and parcelamento.contribuinte.id = $contribuinte and parcelamento.${tipo[tipoReferente]} = $referente", primeiro: true)
  totalPendencias += respostaParcelasParcelamentos.size();
  return totalPendencias > 0
}

Scripts.exportar(
  possuiPendencia: possuiPendencia
)