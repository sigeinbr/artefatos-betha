enumerador = importar "enumerador";
esquema = [
  nome: Esquema.caracter,
  cpfCnpj: Esquema.caracter,
  dataValidade: Esquema.data,
  dataEmissao : Esquema.data,
  classificacaoCertidao: Esquema.caracter,
  tipoCertidao : Esquema.caracter,
  finalidade : Esquema.caracter,
  comprovacao :  Esquema.caracter,
  ressalva : Esquema.caracter,
  nomeRequerente : Esquema.caracter,
  
  referentes: Esquema.lista(Esquema.objeto([
    codigo: Esquema.inteiro,
    nome_econo : Esquema.caracter,
    apartamento: Esquema.caracter,
    bloco: Esquema.caracter,
    cep: Esquema.caracter,
    complemento: Esquema.caracter,
    numero: Esquema.caracter,
    bairro: Esquema.objeto([
      nome: Esquema.caracter
    ]),
    condominio: Esquema.objeto([
      tipoCondominio: Esquema.caracter,
      nome: Esquema.caracter
    ]),
    distrito: Esquema.objeto([
      nome: Esquema.caracter
    ]),
    logradouro: Esquema.objeto([
      nome: Esquema.caracter,
      tipoLogradouroDescricao: Esquema.caracter
    ]),
    loteamento: Esquema.objeto([
      nome: Esquema.caracter
    ]),
    quadra: Esquema.caracter,
    lote: Esquema.caracter,
    matricula: Esquema.caracter,
    municipio: Esquema.objeto([
      nome: Esquema.caracter,
      estado: Esquema.objeto([
        uf: Esquema.caracter
      ])
    ])
]))
  ];


fonte = Dados.dinamico.v2.novo(esquema);
resposta = Dados.tributos.v2.certidaoNegativa.busca(parametros: [nroDocumento: parametros.nroDocumento, ano: parametros.ano?.valor, tipoCertidao: parametros.tipo?.valor], primeiro: true);

//Verifica a situação da CND
fonteTributos = Dados.tributos.v2;
dataBase = Datas.hoje().formatar("yyyy-MM-dd");
idContribuinte = resposta.contribuinte.id;
idImovel = resposta.imovel.id;
idEconomico = resposta.economico.id;
referentes = [];

respostaEconomicos = Dados.tributos.v2.economicos.busca(criterio: "id = " + resposta.economico.id, ordenacao: "codigo");

percorrer (respostaEconomicos) {
  referente = [
    codigo: item.codigo,
    nome_econo : item.contribuinte.nome,
    apartamento: item.apartamento,
    bloco: item.bloco,
    cep: item.cep,
    complemento: item.complemento,
    numero: item.numero,
    bairro: item.bairro,
    condominio: item.condominio,
    distrito: item.distrito,
    logradouro: [
      nome: item.logradouro?.nome,
      tipoLogradouroDescricao: item.logradouro?.tipoLogradouroDescricao
    ],
    loteamento: item.loteamento,
   ];
  referentes << referente;
}

se (enumerador.converter(resposta.tipoCertidaoNegativa).valor == 'CERTIDAO_NEGATIVA_ECONOMICOS'){
nome = resposta.contribuinte.nome;
  cpfCnpj = resposta.contribuinte.cpfCnpj;
  tipoCertidao = enumerador.converter(resposta.tipoCertidaoNegativa).valor;
 
  //Débitos
respostaDebitoVencer = fonteTributos.debitos.metadados(criterio: "abreviaturaCredito != 'SIMPLE' and situacao = 'ABERTO' and  dtVencimento >= '" + dataBase + "' and idEconomico = " + idEconomico, primeiro: true);
imprimir "Débitos a vencer: " + respostaDebitoVencer.quantidade;

respostaDebitoVencido = fonteTributos.debitos.metadados(criterio: "abreviaturaCredito != 'SIMPLE' and situacao = 'ABERTO' and  dtVencimento < '" + dataBase + "' and idEconomico = " + idEconomico, primeiro: true);
imprimir "Débitos abertos vencidos: " + respostaDebitoVencido.quantidade;

//Dívidas
respostaDividaVencida = fonteTributos.dividas.metadados(criterio: "creditoTributario.abreviatura != 'SIMPLE' and situacaoDivida = 'ABERTO' and dataVencimento < '" + dataBase + "' and  idEconomico = " + idEconomico, primeiro: true);
imprimir "Dívidas abertas: " + respostaDividaVencida.quantidade;

//Conforme solicitado pela Dra. Ana DAs suspensas a CND tem que sair como POSITIVA COM EFEITO NEGATIVO  
respostaDividaSuspensa = fonteTributos.dividas.metadados(criterio: "creditoTributario.abreviatura != 'SIMPLE' and situacaoDivida = 'SUSPENSA' and dataVencimento < '" + dataBase + "' and idEconomico = " + idEconomico, primeiro: true);
imprimir "Dívidas Suspensas: " + respostaDividaSuspensa.quantidade;    
  
//Parcelamentos
respostaParcelasVencidasParcelamentos = fonteTributos.parcelamentos.parcelas.metadados(criterio: "situacao = 'ABERTO' and dtVencimento < '" + dataBase + "' and parcelamento.idEconomico = " + idEconomico, primeiro: true);
imprimir "Parcelas Abertas de Parcelamentos: " + respostaParcelasVencidasParcelamentos.quantidade;

respostaParcelasVencerParcelamentos = fonteTributos.parcelamentos.parcelas.metadados(criterio: "situacao = 'ABERTO' and dtVencimento >= '" + dataBase + "' and parcelamento.idEconomico = " + idEconomico, primeiro: true);
imprimir "Parcelas Vencer de Parcelamentos: " + respostaParcelasVencerParcelamentos.quantidade;

se(respostaDebitoVencido.quantidade > 0 || respostaDividaVencida.quantidade > 0 || respostaParcelasVencidasParcelamentos.quantidade > 0){
	classificacaoCertidao = "CERTIDAO_POSITIVA"
}senao{
   se(respostaDebitoVencer.quantidade > 0 || respostaParcelasVencerParcelamentos.quantidade > 0){
  		classificacaoCertidao = "CERTIDAO_POSITIVA_COM_EFEITO_NEGATIVO"
			}senao{
                se(respostaDividaSuspensa.quantidade > 0){
  		                 classificacaoCertidao = "CERTIDAO_POSITIVA_COM_EFEITO_NEGATIVO_SUSPENSO"         
                }senao{
  				classificacaoCertidao = "CERTIDAO_NEGATIVA"}
   }
}
} 
  

pagina = [
  nome: nome,
  cpfCnpj: cpfCnpj,
  dataValidade: /*resposta.dataValidade*/Datas.adicionaDias(Datas.hoje(), 60),
  dataEmissao : resposta.dataEmissao,
  classificacaoCertidao: classificacaoCertidao,
  tipoCertidao : tipoCertidao,
  finalidade : resposta.finalidade,
  comprovacao :  resposta.comprovacao,
  ressalva : resposta.ressalva,
  nomeRequerente : resposta.ressalva,
 referentes : referentes
]

imprimir pagina;

fonte.inserirLinha(pagina);

retornar fonte;