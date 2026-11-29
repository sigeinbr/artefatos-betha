utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao()

// Gera a definição da fonte de dados dinâmica
esquema = [
  entidadeId: Esquema.caracter,
  entidadeNome: Esquema.caracter,
  numeroNaturezaReceita: Esquema.caracter,
  descNaturezaReceita: Esquema.caracter,
  valorFimPeriodo: Esquema.numero,
  valorPeriodo: Esquema.numero,
  tipoNatureza: Esquema.caracter,
  mesInicio : Esquema.inteiro,
  mesFim : Esquema.inteiro,
  listaAssinaturas: Esquema.lista(Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter
  ])),
  siaficIdentificacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema)

// Organiza os parâmetros recebidos;
p_exercicio     = parametros.p_exercicio.valor?:0;
p_exercicio 		= Numeros.numero(p_exercicio);
p_consolidado   = parametros.p_consolidado.valor;
p_entidadeId    = parametros.p_entidadeId.valor?:nulo;
p_periodo       = parametros.p_periodo?.valor?:nulo;
se (p_periodo) {p_periodo 		= Numeros.numero(p_periodo);}
assinatura = parametros.p_assinantes?.valor?:nulo;
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

def isParana = Dados.contabilidade.v1.entidades.busca(criterio: "id > 0", campos: "uf", primeiro : true).uf == "PR" ? true : false;

// começar pegando as configurações do cloud
configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaReceita = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_RECEITA"};
  
  // pegando as formatações das mascaras de configurações do sistema
  mascaraNaturezaReceita = utilitarios.formatacaoMascara(idNaturezaReceita);

/*ASSINATURAS*/
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(assinatura,
                      						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)	

// Configura as variáveis advindas de parâmetros de seleção múltipla
se(p_entidadeId) { 
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor(""); }

// Lógica para calcular a vigência do período
se(p_periodo) {
  mesInicio = p_periodo;
  mesFim  = p_periodo;  
} senao {
  mesInicio = 1;
  mesFim  = 12;  
}

// Declaração de demais variáveis utilizadas na lógica
mapaReceitas = [:];
objReceita = [];

// Configuração dos filtros da busca 
criteriosReceitas = "exercicio.ano = $p_exercicio" + 
  " and mes <= $mesFim";

// Configura o parâmetro opcional de entidade
se(p_entidadeId) {
  criteriosReceitas += " and entidade.id in ($p_entidadeId)"; }

// Lista os campos necessários no retorno da busca
camposReceitas = "receita.numero, receita.natureza(numero, descricao, tipo, nivel), valorRealizado, deducaoExercicio.deducaoReceita.descricao, recurso(numero, descricao), mes, entidade(id, nome)";

// Faz a ordenação do resultado da busca
ordenacaoReceitas = "receita.natureza.numero asc, deducaoExercicio.id desc, recurso.id asc";

// Realiza a busca propriamente dita nos balancetes de receitas
bReceitas = Dados.contabilidade
.v1
.movimentacaoBalanceteMensalReceita
.busca(criterio: criteriosReceitas,
       campos: camposReceitas,
       ordenacao: ordenacaoReceitas);

// Loop dos dados retornados
percorrer(bReceitas) { bReceitas ->
  se (
    (isParana && p_exercicio >= 2022 && p_consolidado == "N" && (bReceitas.receita.natureza.numero.subTexto(0,4) in ["7711"] || bReceitas.receita.natureza.numero.subTexto(0,3) in ["772"])) ||
    (p_exercicio >= 2022 && (bReceitas.receita.natureza.numero.subTexto(0,4) in ["1711"] || bReceitas.receita.natureza.numero.subTexto(0,3) in ["172"])) ||
    (p_exercicio >= 2018 && ((isParana && p_exercicio < 2022) || !isParana) && p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,4) in ["1718","1728","7718","7728"]) ||
    (p_exercicio >= 2018 && ((isParana && p_exercicio < 2022) || !isParana) && p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,4) in ["1718","1728"]) ||
    (p_exercicio < 2018 && p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,4) in ["1721","1722","7721","7722"]) ||
    (p_exercicio < 2018 && p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,4) in ["1721","1722"]))
  {
    //Organiza variáveis e trata resultados
    entidadeId           = bReceitas.entidade.id?:"";
    entidadeNome         = bReceitas.entidade.nome?:"";
    mes           	   = bReceitas.mes;
    valorFimPeriodo = 0.0;
    valorPeriodo    = 0.0;
    
    se (
      (isParana && p_exercicio >= 2022 && p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,4) in ["7711"]) ||
      (p_exercicio >= 2022 && bReceitas.receita.natureza.numero.subTexto(0,4) in ["1711"]) ||
      (p_exercicio >= 2018 && ((isParana && p_exercicio < 2022) || !isParana) && p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,4) in ["1718","7718"]) ||
      (p_exercicio >= 2018 && ((isParana && p_exercicio < 2022) || !isParana) && p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,4) in ["1718"]) ||
      (p_exercicio < 2018 && p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,4) in ["1721","7721"]) ||
      (p_exercicio < 2018 && p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,4) in ["1721"]))
    {
      valorFimPeriodo = bReceitas.valorRealizado;
      tipoNatureza = "U";
      se(mes >= mesInicio && mes <= mesFim){
        valorPeriodo = bReceitas.valorRealizado;
      }
    }
    se (
      (isParana && p_exercicio >= 2022 && p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,3) in ["772"]) ||
      (p_exercicio >= 2022 && bReceitas.receita.natureza.numero.subTexto(0,3) in ["172"]) ||
      (p_exercicio >= 2018 && ((isParana && p_exercicio < 2022) || !isParana) && p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,4) in ["1728","7728"]) ||
      (p_exercicio >= 2018 && ((isParana && p_exercicio < 2022) || !isParana) && p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,4) in ["1728"]) ||
      (p_exercicio < 2018 && p_consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,4) in ["1722","7722"]) ||
      (p_exercicio < 2018 && p_consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,4) in ["1722"]))
    {
      valorFimPeriodo = bReceitas.valorRealizado;
      tipoNatureza = "E";
      se(mes >= mesInicio && mes <= mesFim){
        valorPeriodo = bReceitas.valorRealizado;
      }
    }
    
    grupo = [
      entidadeId: entidadeId,
      entidadeNome: entidadeNome,
      numeroNaturezaReceita: bReceitas.receita.natureza.numero,
      descNaturezaReceita: bReceitas.receita.natureza.descricao,
      tipoNatureza: tipoNatureza
    ];
    
    se(mapaReceitas[grupo]) {
      mapaReceitas[grupo] = [
        valorFimPeriodo: mapaReceitas[grupo].valorFimPeriodo + valorFimPeriodo,
        valorPeriodo: mapaReceitas[grupo].valorPeriodo + valorPeriodo,
        tipoNatureza: tipoNatureza
      ];
    } senao {
      mapaReceitas[grupo] = [
        valorFimPeriodo: valorFimPeriodo,
        valorPeriodo: valorPeriodo,
        tipoNatureza: tipoNatureza
      ];    
    }
  }
}

mapaReceitas.each { k, v ->
  se (v.valorFimPeriodo != 0){
    fonte.inserirLinha([
      entidadeId: k.entidadeId,
      entidadeNome: k.entidadeNome,
      numeroNaturezaReceita: utilitarios.formatarCampo(mascaraNaturezaReceita,k.numeroNaturezaReceita),
      descNaturezaReceita: k.descNaturezaReceita,
      valorFimPeriodo: v.valorFimPeriodo,
      valorPeriodo: v.valorPeriodo,
      tipoNatureza: v.tipoNatureza,
      mesInicio: "" + mesInicio,
      mesFim: "" + mesFim, 
      listaAssinaturas: listaAssinaturas ,
      siaficIdentificacao: siaficIdentificacao
    ]);
  }
  //imprimir mapaReceitas;
}

retornar fonte;