// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()

// Gera a definição da fonte de dados dinâmica
esquema = [
  entidadeId: Esquema.caracter,
  entidadeNome: Esquema.caracter,
  tipoRegistro: Esquema.caracter,
  numeroNaturezaReceita: Esquema.caracter,
  descNaturezaReceita: Esquema.caracter,
  numeroRecurso: Esquema.caracter,
  descRecurso: Esquema.caracter,
  ehDeducao: Esquema.caracter,
  descDeducao: Esquema.caracter,
  valorRealizado: Esquema.numero,
  valorInicioPeriodo: Esquema.numero,
  valorFimPeriodo: Esquema.numero,
  valorPeriodo: Esquema.numero,
  tipoNatureza: Esquema.caracter,
  listaAssinaturas: Esquema.lista(
                                   Esquema.objeto([ nome: Esquema.caracter,
                                                    cpf: Esquema.caracter,
                                                    funcao: Esquema.caracter,
                                                    complemento: Esquema.caracter
                                  ])),
  siaficIdentificacao: Esquema.caracter,
  totalArrNoPeriodoTipo: Esquema.numero,
  totalArrAtePeriodoTipo: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema)

// Organiza os parâmetros recebidos;
p_exercicio       = parametros.p_exercicio.valor;
p_consolidado     = parametros.p_consolidado.selecionado.valor;
p_entidadeId      = parametros.p_entidadeId.selecionados.valor?:nulo;
p_tipoPeriodo     = parametros.p_tipoPeriodo.selecionado.valor;
p_periodo         = parametros.p_periodo.valor;
p_naturezaReceita = parametros.p_natureza.selecionados.valor?:nulo;
p_recurso         = parametros.p_recurso.selecionados.valor?:nulo;
p_listarNaturezasSinteticas  = parametros.p_listarNaturezasSinteticas.selecionado.valor?:"S";
p_assinantes  = parametros.p_assinantes?.selecionado?.valor?:nulo;
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null;

// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};

// pegando as formatações das mascaras de configurações do sistema
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

// ================================================================
// CON-143142 - NORMALIZAÇÃO DOS PARÂMETROS
// ================================================================
// IMPORTANTE:
// p_entidadeId pode chegar como coleção contendo um primeiro item vazio.
// Não transformar a coleção diretamente em String, pois isso produz:
// [,668,713,862,...]
// e consequentemente:
// entidade.id in (,668,713,862,...)
//
// A lista abaixo é reconstruída exclusivamente com IDs válidos.

listaEntidades = [];

se(p_entidadeId) {
  percorrer(p_entidadeId) {
    idEntidade = item;

    se(idEntidade != nulo) {
      textoId = ("" + idEntidade).trim();

      se(textoId != "") {
        listaEntidades << textoId;
      }
    }
  }
}

// Converte a lista limpa para o formato aceito pelo filtro.
// Nunca adiciona vírgula no início.
p_entidadeId = "";

percorrer(listaEntidades) {
  se(p_entidadeId == "") {
    p_entidadeId = item;
  } senao {
    p_entidadeId += "," + item;
  }
}

se(p_recurso) {
  p_recurso = ("" + p_recurso).expressao(~/[\[\]]/).substituirPor("");
}

/*
 * Se Consolidado = Sim e não veio nenhuma entidade no parâmetro,
 * busca as entidades explicitamente.
 */
se((p_consolidado == "S" || p_consolidado == "Sim") && p_entidadeId == "") {

  fonteEntidades = Dados.contabilidade.v1.entidades;

  percorrer(
    fonteEntidades.busca(
      campos: "id",
      criterio: "id is not null"
    )
  ) { entidade ->

    se(entidade?.id != nulo) {

      textoId = ("" + entidade.id).trim();

      se(textoId != "") {

        se(p_entidadeId == "") {
          p_entidadeId = textoId;
        } senao {
          p_entidadeId += "," + textoId;
        }

      }
    }
  }
}

se(mostraLog) {
  imprimir "CON-143142 - p_consolidado: $p_consolidado\n";
  imprimir "CON-143142 - entidadeId normalizado: [$p_entidadeId]\n";
}

// Lógica para calcular a vigência do período
se(p_tipoPeriodo == "M") {
  mesInicio = p_periodo;
  mesFim  = p_periodo;  
} senao {
  se(p_tipoPeriodo == "B") { auxPeriodo = 2; }
  se(p_tipoPeriodo == "T") { auxPeriodo = 3; }
  se(p_tipoPeriodo == "Q") { auxPeriodo = 4; }
  se(p_tipoPeriodo == "S") { auxPeriodo = 6; }    
  mesInicio = auxPeriodo * (p_periodo - 1) + 1;
  mesFim  = (p_periodo * auxPeriodo);  
}

// Declaração de demais variáveis utilizadas na lógica
mapaReceitas = [:];
objReceita = [];
tipoRegistro = "";

/*LISTA ASSINATURAS*/
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = []
listaAssinaturas = utilitarios.getAssinatura(p_assinantes,
                                             false,
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)

/* BUSCANDO A FONTE DE DADOS DO BALANCETE MENSAL DISPONIBILIDADE */

/* CON-143142 - correção do timeout.
   Medições no gerenciador de scripts (exercício 2026, mês 1, todas as entidades):
     - leitura sem filtro de relacionamento .... 1516 linhas em 28s
     - com o filtro (receita extra OU retenção) . 205 linhas em menos de 1s
   Ou seja, o critério original já era eficiente. O custo estava na lista de
   campos: "exercicio.ano", "valorDespesaExtra" e "receita(id, numero)" eram
   lidos e NUNCA usados no laço abaixo - e "receita" traz um join a mais.
   A busca também foi separada em duas para não carregar os campos de retenção
   nas linhas de receita extra e vice-versa. */

fonteDisponibilidade = Dados.contabilidade.v1.balanceteMensalDisponibilidade;

// Somente os campos usados no laço
camposReceitaExtra = "mes, valorArrecadacaoExtraorcamentaria, entidade(id, nome)," +
                     " receitaExtraExercicio.receitaExtra(id, tipo, descricao)";

camposRetencao = "mes, valorRetido, entidade(id, nome)," +
                 " retencaoExercicio.retencao(id, tipo, descricao, pagamentoAntecipado)," +
                 " receitaExtraExercicio.receitaExtra.id";

// A lista já foi reconstruída somente com IDs válidos.
// Não usar enquanto(): essa função não existe neste ambiente BFC.
criterioBase = "exercicio.ano = $p_exercicio and mes <= $mesFim";
if(p_entidadeId){ criterioBase += " and entidade.id in ($p_entidadeId)" }

// Acumula o valor no mapa de receitas
acumularExtraorcamentario = { grupoExtra, vFimPeriodo, vNoPeriodo ->
  if (mapaReceitas[grupoExtra]) {
    mapaReceitas[grupoExtra] << [
      valorFimPeriodo: mapaReceitas[grupoExtra].valorFimPeriodo + vFimPeriodo,
      valorPeriodo:    mapaReceitas[grupoExtra].valorPeriodo + vNoPeriodo
    ];
  } else {
    mapaReceitas[grupoExtra] = [
      valorFimPeriodo:    vFimPeriodo,
      valorPeriodo:       vNoPeriodo,
      valorRealizado:     0.0,
      valorInicioPeriodo: 0.0,
      tipoNatureza:       "A"
    ];
  }
};


/* ---------------- RECEITAS EXTRAORÇAMENTÁRIAS ---------------- */

criterioExtra = criterioBase + " and receitaExtra.id is not null";

if(mostraLog){ imprimir "criterioExtra: $criterioExtra\n" }

percorrer(fonteDisponibilidade.busca(campos: camposReceitaExtra,
                                     criterio: criterioExtra)) { bd ->

  tipoReceitaExtra = bd?.receitaExtraExercicio?.receitaExtra?.tipo;

  if (tipoReceitaExtra == "ARO" || tipoReceitaExtra == "DEPOSITO" ||
      tipoReceitaExtra == "CONSIGNACAO" || tipoReceitaExtra == "OUTROS") {

    grupo = [ entidadeId:            bd.entidade.id,
              entidadeNome:          bd.entidade.nome,
              tipoRegistro:          "2_EXT",
              numeroNaturezaReceita: "",
              descNaturezaReceita:   bd.receitaExtraExercicio.receitaExtra.descricao,
              nivelNaturezaReceita:  0,
              numeroRecurso:         "",
              descRecurso:           "",
              ehDeducao:             "N",
              descDeducao:           "" ];

    valorFimPeriodo = bd.valorArrecadacaoExtraorcamentaria ?: 0.0;
    valorPeriodo    = (bd.mes >= mesInicio && bd.mes <= mesFim) ? valorFimPeriodo : 0.0;

    acumularExtraorcamentario(grupo, valorFimPeriodo, valorPeriodo);
  }
}


/* ---------------------------- RETENÇÕES ---------------------------- */

criterioRetencao = criterioBase + " and retencao.id is not null";

if(mostraLog){ imprimir "criterioRetencao: $criterioRetencao\n" }

percorrer(fonteDisponibilidade.busca(campos: camposRetencao,
                                     criterio: criterioRetencao)) { bd ->

  // Preserva o if/else do código original: linha que também tem receita extra
  // já foi contabilizada na busca anterior e não pode entrar duas vezes.
  if ((bd?.receitaExtraExercicio?.receitaExtra?.id ?: nulo) == nulo &&
      bd?.retencaoExercicio?.retencao?.pagamentoAntecipado == false &&
      bd?.retencaoExercicio?.retencao?.tipo == "EXTRAORCAMENTARIA") {

    grupo = [ entidadeId:            bd.entidade.id,
              entidadeNome:          bd.entidade.nome,
              tipoRegistro:          "2_EXT",
              numeroNaturezaReceita: "",
              descNaturezaReceita:   bd.retencaoExercicio.retencao.descricao,
              nivelNaturezaReceita:  0,
              numeroRecurso:         "",
              descRecurso:           "",
              ehDeducao:             "N",
              descDeducao:           "" ];

    valorFimPeriodo = bd.valorRetido ?: 0.0;
    valorPeriodo    = (bd.mes >= mesInicio && bd.mes <= mesFim) ? valorFimPeriodo : 0.0;

    acumularExtraorcamentario(grupo, valorFimPeriodo, valorPeriodo);
  }
}
/* FIM DA BUSCA NO BALANCETE MENSAL DISPONIBILIDADE */

// Configuração dos filtros da busca 
criteriosReceitas = "exercicio.ano = $p_exercicio and mes <= $mesFim";

// Configura o parâmetro opcional de entidade
se(p_entidadeId) { 
    criteriosReceitas += " and entidade.id in ($p_entidadeId)"; }

// Configura o parâmetro opcional de natureza da receita
se(p_naturezaReceita) {
  criteriosReceitas += " and (";
  percorrer(p_naturezaReceita) {
    n = ( "" + item).expressao(~/(0+$)/).substituirPor("");
    se(indice == 0){
      criteriosReceitas += "receita.natureza.numero like '$n%'"; 
    } senao {
      criteriosReceitas +=" or receita.natureza.numero like '$n%'"; 
    }    
  }
  criteriosReceitas += ")";
}

// Configura o parâmetro opcional de recurso da receita
se(p_recurso) {
    criteriosReceitas += " and recurso.id in ($p_recurso)"; }

// Lista os campos necessários no retorno da busca
camposReceitas = "receita.natureza(numero, descricao, tipo, nivel), valorPrevisto, valorAlteracao, valorRealizado, deducaoExercicio.deducaoReceita.descricao, recurso(numero, descricao), mes, entidade(id, nome), naturezaNivel1(numero, descricao, tipo), naturezaNivel2(numero, descricao, tipo), naturezaNivel3(numero, descricao, tipo), naturezaNivel4(numero, descricao, tipo), naturezaNivel5(numero, descricao, tipo), naturezaNivel6(numero, descricao, tipo), naturezaNivel7(numero, descricao, tipo), naturezaNivel8(numero, descricao, tipo), naturezaNivel9(numero, descricao, tipo), naturezaNivel10(numero, descricao, tipo)";

// Faz a ordenação do resultado da busca
ordenacaoReceitas = "receita.natureza.numero asc, deducaoExercicio.id desc, recurso.id asc";

// Realiza a busca propriamente dita nos balancetes de receitas
bReceitas = Dados.contabilidade
                  .v1
                  .movimentacaoBalanceteMensalReceita
                  .busca(criterio: criteriosReceitas,
                         campos: camposReceitas,
                         ordenacao: ordenacaoReceitas);

totalArrNoPeriodoTipo = 0;
totalArrAtePeriodoTipo = 0;

// Loop dos dados retornados
percorrer(bReceitas) { bReceitas ->
  //Organiza variáveis e trata resultados
  entidadeId   = bReceitas.entidade.id?:"";
  entidadeNome = bReceitas.entidade.nome?:"";
  tipoRegistro = "1_ORC"
  mes          = bReceitas.mes;
  valorRealizado     = bReceitas.valorRealizado?:0.0;
  valorInicioPeriodo = 0.0;
  valorFimPeriodo    = 0.0;
  valorPeriodo       = 0.0;
  descDeducao        = bReceitas.deducaoExercicio?.deducaoReceita?.descricao?:"nulo";

  // Calcula o valor arrecadado no inicio do periodo
  se(mes < mesFim) {
    valorInicioPeriodo += valorRealizado;
  }
  
  // Calcula o valor arrecadado até o fim do periodo
  se(mes <= mesFim ) {
    valorFimPeriodo += valorRealizado;
  }

  // Calcula o valor total arrecadado no período informado
  se(mes >= mesInicio & mes <= mesFim) {
    valorPeriodo += valorRealizado;
  }
  
  // Caso o parâmetro perido for 1, garante que os valores no período sejam
  // iguais ao do final
  se(p_periodo == 1) { 
    valorInicioPeriodo = valorFimPeriodo;
    valorPeriodo = valorFimPeriodo;
  }
  

  
  // Gera flag indicadora de dedução para simplificar lógica no jasper
  se(descDeducao != "nulo") {
    ehDeducao = "S"; 
  } senao {
    ehDeducao = "N"; 
  }
    
  grupo = [
    entidadeId: entidadeId,
    entidadeNome: entidadeNome,
    tipoRegistro: tipoRegistro,
    numeroNaturezaReceita: bReceitas.receita.natureza.numero,
    descNaturezaReceita: bReceitas.receita.natureza.descricao,
    nivelNaturezaReceita: bReceitas.receita.natureza.nivel,
    numeroRecurso: bReceitas.recurso.numero,
    descRecurso: bReceitas.recurso.descricao,
    ehDeducao: ehDeducao,
    descDeducao: descDeducao
  ];
  
  se(mapaReceitas[grupo]) {
    mapaReceitas[grupo] = [
      valorRealizado: mapaReceitas[grupo].valorRealizado + valorRealizado,
      valorInicioPeriodo: mapaReceitas[grupo].valorInicioPeriodo + valorInicioPeriodo,
      valorFimPeriodo: mapaReceitas[grupo].valorFimPeriodo + valorFimPeriodo,
      valorPeriodo: mapaReceitas[grupo].valorPeriodo + valorPeriodo,
      tipoNatureza: "A",
      geraMovimentacaoAnalitica : "S"
    ];
  } senao {
    mapaReceitas[grupo] = [
      valorRealizado: valorRealizado,
      valorInicioPeriodo: valorInicioPeriodo,
      valorFimPeriodo: valorFimPeriodo,
      valorPeriodo:  valorPeriodo,
      tipoNatureza: "A",
      geraMovimentacaoAnalitica : "S"
    ];    
  }

  // FAZ AS VERIFICAÇÕES DE NATUREZAS SINTÉTICAS
  se(p_listarNaturezasSinteticas == "S") {
    nivelMaxNatureza = bReceitas.receita.natureza.nivel;
    percorrer(de: 1, ate: (nivelMaxNatureza - 1)) { i ->
      numeroNaturezaAtual   = "";
      descNaturezaAtual   = "";      
      // Deduz de qual campo será lido as informações da natureza
      se(i == 1) {
        numeroNaturezaAtual = bReceitas.naturezaNivel1.numero;
        descNaturezaAtual = bReceitas.naturezaNivel1.descricao; }
      se(i == 2) {
        numeroNaturezaAtual = bReceitas.naturezaNivel2.numero;
        descNaturezaAtual = bReceitas.naturezaNivel2.descricao; }
      se(i == 3) {
        numeroNaturezaAtual = bReceitas.naturezaNivel3.numero;
        descNaturezaAtual = bReceitas.naturezaNivel3.descricao; }
      se(i == 4) {
        numeroNaturezaAtual = bReceitas.naturezaNivel4.numero;
        descNaturezaAtual = bReceitas.naturezaNivel4.descricao; }
      se(i == 5) {
        numeroNaturezaAtual = bReceitas.naturezaNivel5.numero;
        descNaturezaAtual = bReceitas.naturezaNivel5.descricao; }
      se(i == 6) {
        numeroNaturezaAtual = bReceitas.naturezaNivel6.numero;
        descNaturezaAtual = bReceitas.naturezaNivel6.descricao; }
      se(i == 7) {
        numeroNaturezaAtual = bReceitas.naturezaNivel7.numero;
        descNaturezaAtual = bReceitas.naturezaNivel7.descricao; }
      se(i == 8) {
        numeroNaturezaAtual = bReceitas.naturezaNivel8.numero;
        descNaturezaAtual = bReceitas.naturezaNivel8.descricao; }
      se(i == 9) {
        numeroNaturezaAtual = bReceitas.naturezaNivel9.numero;
        descNaturezaAtual = bReceitas.naturezaNivel9.descricao; }
      se(i == 10) {
        numeroNaturezaAtual = bReceitas.naturezaNivel10.numero;
        descNaturezaAtual = bReceitas.naturezaNivel10.descricao; } 
      
     se(numeroNaturezaAtual == "" ||descNaturezaAtual == "") { continuar(); }
      
     grupo = [
        entidadeId: entidadeId,
        entidadeNome: entidadeNome,
        tipoRegistro: tipoRegistro,
        numeroNaturezaReceita: numeroNaturezaAtual,
        descNaturezaReceita: descNaturezaAtual,
        nivelNaturezaReceita: i,
        numeroRecurso: bReceitas.recurso.numero,
        descRecurso: bReceitas.recurso.descricao,
        ehDeducao: ehDeducao,
        descDeducao: descDeducao
      ];
      
      se(mapaReceitas[grupo]) {
        mapaReceitas[grupo] = [
          valorRealizado: mapaReceitas[grupo].valorRealizado + valorRealizado,
          valorInicioPeriodo: mapaReceitas[grupo].valorInicioPeriodo + valorInicioPeriodo,
          valorFimPeriodo: mapaReceitas[grupo].valorFimPeriodo + valorFimPeriodo,
          valorPeriodo: mapaReceitas[grupo].valorPeriodo + valorPeriodo,
          tipoNatureza: "S"
        ];
      } senao {
        mapaReceitas[grupo] = [
          valorRealizado: valorRealizado,
          valorInicioPeriodo: valorInicioPeriodo,
          valorFimPeriodo: valorFimPeriodo,
          valorPeriodo: valorPeriodo,
          tipoNatureza: "S"
        ];    
      } 
    } // Fim PercorrerNivel
  }  // Fim SeListarNatureza
}





/*************** FIM FONTE RECEITA-EXTRA A DESENVOLVER *******************/  
mapaReceitas.each { k, v ->
  se (v.valorRealizado != 0 || v.valorInicioPeriodo != 0 || v.valorFimPeriodo != 0 || v.valorPeriodo != 0){
    if (k.numeroNaturezaReceita && k.numeroNaturezaReceita.substring(1,4) == "000") {
      totalArrNoPeriodoTipo += v.valorPeriodo;
      totalArrAtePeriodoTipo += v.valorFimPeriodo;
    }
  }
}

mapaReceitas.each { k, v ->

  se (v.valorRealizado != 0 || v.valorInicioPeriodo != 0 || v.valorFimPeriodo != 0 || v.valorPeriodo != 0){

    if(mostraLog){ imprimir "mapaReceitas depois: $k - $v" }

    // Imprime os dados para fim de debug (gerenciador de scripts)
    /* 
imprimir k.numeroNaturezaReceita + ";" +    
k.descNaturezaReceita + ";" +
k.numeroRecurso + ";" +
k.descRecurso + ";" +
k.ehDeducao + ";" +
k.descDeducao + ";" + 
v.valorPrevisto + ";" +
v.valorAlteracao + ";" +
v.valorRealizado + ";" + 
v.valorInicioPeriodo + ";" + 
v.valorFimPeriodo + ";";
*/
    def result = mapaReceitas.findAll{it.key.numeroNaturezaReceita == k.numeroNaturezaReceita && it.value.geraMovimentacaoAnalitica == "S" && it.key.entidadeId == v.entidadeId}
    def tipoNatureza = (result.size() == 0) ? v.tipoNatureza : "A"

    def linha = [ 
        entidadeId: k.entidadeId,
        entidadeNome: k.entidadeNome,
        tipoRegistro: k.tipoRegistro,
        numeroNaturezaReceita: k.numeroNaturezaReceita,
        descNaturezaReceita: k.descNaturezaReceita,
        numeroRecurso: utilitarios.formatarCampo(mascaraRecurso,k.numeroRecurso),
        descRecurso: k.descRecurso,
        ehDeducao: k.ehDeducao,
        descDeducao:  k.descDeducao,   
        valorRealizado: v.valorRealizado,
        valorInicioPeriodo: v.valorInicioPeriodo,
        valorFimPeriodo: v.valorFimPeriodo,
        valorPeriodo: v.valorPeriodo,
        tipoNatureza: tipoNatureza,
        listaAssinaturas: listaAssinaturas,
        siaficIdentificacao: siaficIdentificacao,
        totalArrNoPeriodoTipo: totalArrNoPeriodoTipo,
        totalArrAtePeriodoTipo: totalArrAtePeriodoTipo
    ];
    //if(k.tipoRegistro == "1_ORC") imprimir linha;
    fonte.inserirLinha(linha);
  }
}

retornar fonte;