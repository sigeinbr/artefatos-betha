/* ------------------ 
ESCRITO POR: JOSÉ VITOR -- DATA:09/05/2019
*/
// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();

//Equema do relatório
esquema = [
  numeroNatureza : Esquema.caracter,
  descricaoNatureza : Esquema.caracter,
  idEntidade : Esquema.caracter,
  nomeEntidade : Esquema.caracter,
  nivelNatureza : Esquema.caracter,
  janeiro: Esquema.numero,
  fevereiro: Esquema.numero,
  marco: Esquema.numero,
  abril: Esquema.numero,
  maio: Esquema.numero,
  junho: Esquema.numero,
  julho: Esquema.numero,
  agosto: Esquema.numero,
  setembro: Esquema.numero,
  outubro: Esquema.numero,
  novembro: Esquema.numero,
  dezembro: Esquema.numero,
  total: Esquema.numero
];
//Fonte do relatório
fonte = Dados.dinamico.v2.novo(esquema);

//Parâmetros / Variáveis / Maps / Listas
consolidado = parametros.consolidado.valor;
entidade = parametros.entidade?.valor?:nulo;
exercicio = parametros.exercicio.valor;
listarSintetica = parametros.listarSintetica.valor;
nivel = parametros.nivel.valor;
mes = parametros.mes.valor;
p_receita = parametros.p_receita?.selecionados?.valor?:null;

se(entidade){
  entidade = (""+entidade).expressao(~/[\[\]]/).substituirPor("");
}
// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaReceita = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_RECEITA"};

// pegando as formatações das mascaras de configurações do sistema
mascaraNaturezaReceita = utilitarios.formatacaoMascara(idNaturezaReceita);

janeiro = 0.0;
fevereiro = 0.0;
marco = 0.0;
abril = 0.0;
maio = 0.0;
junho = 0.0;
julho = 0.0;
agosto = 0.0;
setembro = 0.0;
outubro = 0.0;
novembro = 0.0;
dezembro = 0.0;
total = 0.0;

mapaArrecadacoes = [:];
mapaAuxiliar = [:];

//Fonte do sistema
blcReceita = Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita;
camposBlcReceita = "entidade(id, nome), receita(natureza(numero, descricao, tipo, nivel)), mes, valorRealizado, naturezaNivel1(numero, descricao), naturezaNivel2(numero, descricao), naturezaNivel3(numero, descricao), naturezaNivel4(numero, descricao), naturezaNivel5(numero, descricao), naturezaNivel6(numero, descricao), naturezaNivel7(numero, descricao), naturezaNivel8(numero, descricao), naturezaNivel9(numero, descricao), naturezaNivel10(numero, descricao)";
criterioBlcReceita = "exercicio.ano = $exercicio and mes <= $mes";

se(p_receita){
  p_receita = p_receita.toString().expressao(~/[\[\]\"]/).substituirPor("");
  criterioBlcReceita += " and receita.natureza.numero in ($p_receita)";
}


se ((consolidado == 'S') || ((consolidado == 'N') && (entidade == nulo))) {
  criterioBlcReceita += " and entidade.id > 0"
}senao{
  criterioBlcReceita += " and entidade.id in ($entidade)"
}
se(consolidado == "S"){
  ordenacaoBlcReceita = "receita.natureza.numero asc, entidade.id asc";
}senao{
  ordenacaoBlcReceita = "entidade.id asc, receita.natureza.numero asc";
}
blcReceita = blcReceita.busca(campos: camposBlcReceita, criterio: criterioBlcReceita, ordenacao: ordenacaoBlcReceita)

//Buscar dados da fonte do sistema
percorrer (blcReceita) { itemBlcReceita ->
  
  se(listarSintetica == "S") {
    nivelMaxNatureza = itemBlcReceita.receita.natureza.nivel;
    se(nivelMaxNatureza >= nivel){
      nivelMaxNatureza = nivel;
    }
    percorrer(de: 1, ate: (nivelMaxNatureza - 1)) { i ->
      numeroNaturezaAtual   = "";
      descNaturezaAtual   = ""; 
      // Deduz de qual campo será lido as informações da natureza
      se(i == 1) {
        numeroNaturezaAtual = itemBlcReceita.naturezaNivel1.numero;
        descNaturezaAtual = itemBlcReceita.naturezaNivel1.descricao; 
      }
      se(i == 2) {
        numeroNaturezaAtual = itemBlcReceita.naturezaNivel2.numero;
        descNaturezaAtual = itemBlcReceita.naturezaNivel2.descricao; 
      }
      se(i == 3) {
        numeroNaturezaAtual = itemBlcReceita.naturezaNivel3.numero;
        descNaturezaAtual = itemBlcReceita.naturezaNivel3.descricao; 
      }
      se(i == 4) {
        numeroNaturezaAtual = itemBlcReceita.naturezaNivel4.numero;
        descNaturezaAtual = itemBlcReceita.naturezaNivel4.descricao; 
      }
      se(i == 5) {
        numeroNaturezaAtual = itemBlcReceita.naturezaNivel5.numero;
        descNaturezaAtual = itemBlcReceita.naturezaNivel5.descricao; 
      }
      se(i == 6) {
        numeroNaturezaAtual = itemBlcReceita.naturezaNivel6.numero;
        descNaturezaAtual = itemBlcReceita.naturezaNivel6.descricao; 
      }
      se(i == 7) {
        numeroNaturezaAtual = itemBlcReceita.naturezaNivel7.numero;
        descNaturezaAtual = itemBlcReceita.naturezaNivel7.descricao; 
      }
      se(i == 8) {
        numeroNaturezaAtual = itemBlcReceita.naturezaNivel8.numero;
        descNaturezaAtual = itemBlcReceita.naturezaNivel8.descricao; 
      }
      se(i == 9) {
        numeroNaturezaAtual = itemBlcReceita.naturezaNivel9.numero;
        descNaturezaAtual = itemBlcReceita.naturezaNivel9.descricao; 
      }
      se(i == 10) {
        numeroNaturezaAtual = itemBlcReceita.naturezaNivel10.numero;
        descNaturezaAtual = itemBlcReceita.naturezaNivel10.descricao; 
      } 
      
      se(numeroNaturezaAtual == "" ||descNaturezaAtual == "") { continuar(); }
      
      chaveMapaAuxiliar = [
        numeroNatureza:numeroNaturezaAtual,
        mes: itemBlcReceita.mes
      ];
      se(mapaAuxiliar[chaveMapaAuxiliar]){
        mapaAuxiliar[chaveMapaAuxiliar].valor += itemBlcReceita.valorRealizado;
      }senao{
        mapaAuxiliar[chaveMapaAuxiliar] = [
          idEntidade: itemBlcReceita.entidade.id,
          nomeEntidade: itemBlcReceita.entidade.nome,
          numeroNatureza: numeroNaturezaAtual,
          descricaoNatureza: descNaturezaAtual,
          nivelNatureza : i,
          valor: itemBlcReceita.valorRealizado
        ];
      }
    }
  }
  se(itemBlcReceita.receita.natureza.nivel <= nivel){
    chaveMapaAuxiliar = [
      numeroNatureza:itemBlcReceita.receita.natureza.numero,
      mes: itemBlcReceita.mes
    ];
    se(mapaAuxiliar[chaveMapaAuxiliar]){
      mapaAuxiliar[chaveMapaAuxiliar].valor += itemBlcReceita.valorRealizado;
    }senao{
      mapaAuxiliar[chaveMapaAuxiliar] = [
        idEntidade: itemBlcReceita.entidade.id,
        nomeEntidade: itemBlcReceita.entidade.nome,
        numeroNatureza: itemBlcReceita.receita.natureza.numero,
        descricaoNatureza: itemBlcReceita.receita.natureza.descricao,
        nivelNatureza: itemBlcReceita.receita.natureza.nivel,
        valor: itemBlcReceita.valorRealizado
      ];
    }
  }
}

//Reordenar Mapa de arrecadações
mapaAuxiliar.each{k, v->
  total += v.valor;
  se(k.mes == 1){
    janeiro += v.valor;
  }
  se(k.mes == 2){
    fevereiro += v.valor;
  }
  se(k.mes == 3){
    marco += v.valor;
  }  
  se(k.mes == 4){
    abril += v.valor;
  }  
  se(k.mes == 5){
    maio += v.valor;
  }  
  se(k.mes == 6){
    junho += v.valor;
  }
  se(k.mes == 7){
    julho += v.valor;
  }
  se(k.mes == 8){
    agosto += v.valor;
  }
  se(k.mes == 9){
    setembro += v.valor;
  }
  se(k.mes == 10){
    outubro += v.valor;
  }
  se(k.mes == 11){
    novembro += v.valor;
  }
  se(k.mes == 12){
    dezembro += v.valor;
  }
  
  chaveMapaArrecadacoes = [
    numeroNatureza: k.numeroNatureza,
  ];
  se(mapaArrecadacoes[chaveMapaArrecadacoes]){
    mapaArrecadacoes[chaveMapaArrecadacoes].janeiro += janeiro;
    mapaArrecadacoes[chaveMapaArrecadacoes].fevereiro += fevereiro;
    mapaArrecadacoes[chaveMapaArrecadacoes].marco += marco;
    mapaArrecadacoes[chaveMapaArrecadacoes].abril += abril;
    mapaArrecadacoes[chaveMapaArrecadacoes].maio += maio;
    mapaArrecadacoes[chaveMapaArrecadacoes].junho += junho;
    mapaArrecadacoes[chaveMapaArrecadacoes].julho += julho;
    mapaArrecadacoes[chaveMapaArrecadacoes].agosto += agosto;
    mapaArrecadacoes[chaveMapaArrecadacoes].setembro += setembro;
    mapaArrecadacoes[chaveMapaArrecadacoes].outubro += outubro;
    mapaArrecadacoes[chaveMapaArrecadacoes].novembro += novembro;
    mapaArrecadacoes[chaveMapaArrecadacoes].dezembro += dezembro;
    mapaArrecadacoes[chaveMapaArrecadacoes].total += total;
  }senao{
    mapaArrecadacoes[chaveMapaArrecadacoes] = [
      idEntidade: v.idEntidade,
      nomeEntidade: v.nomeEntidade,
      descricaoNatureza: v.descricaoNatureza,
      nivelNatureza : v.nivelNatureza,
      janeiro: janeiro,
      fevereiro: fevereiro,
      marco: marco,
      abril: abril,
      maio: maio,
      junho: junho,
      julho: julho,
      agosto: agosto,
      setembro: setembro,
      outubro: outubro,
      novembro: novembro,
      dezembro: dezembro,
      total: total
    ];
  }
  janeiro = 0.0;
  fevereiro = 0.0;
  marco = 0.0;
  abril = 0.0;
  maio = 0.0;
  junho = 0.0;
  julho = 0.0;
  agosto = 0.0;
  setembro = 0.0;
  outubro = 0.0;
  novembro = 0.0;
  dezembro = 0.0;
  total = 0.0;
}

//Preencher a fonte do relatório
mapaArrecadacoes.each{k, v->
  fonte.inserirLinha([
    idEntidade: v.idEntidade,
    nomeEntidade: v.nomeEntidade,
    numeroNatureza : utilitarios.formatarCampo(mascaraNaturezaReceita,k.numeroNatureza),
    descricaoNatureza : v.descricaoNatureza,
    nivelNatureza : v.nivelNatureza,
    janeiro: v.janeiro,
    fevereiro: v.fevereiro,
    marco: v.marco,
    abril: v.abril,
    maio: v.maio,
    junho: v.junho,
    julho: v.julho,
    agosto: v.agosto,
    setembro: v.setembro,
    outubro: v.outubro,
    novembro: v.novembro,
    dezembro: v.dezembro,
    total : v.total
  ])
}
retornar fonte