utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()

esquema = [
  entidadeDespesa: Esquema.caracter,
  numDespesa: Esquema.caracter,
  numOrganograma: Esquema.caracter,
  descOrganograma: Esquema.caracter,
  numOrganogramaPai: Esquema.caracter,
  descOrganogramaPai: Esquema.caracter,
  numFuncao: Esquema.caracter,
  descFuncao: Esquema.caracter,
  numSubFuncao: Esquema.caracter,
  descSubFuncao: Esquema.caracter,
  numPrograma: Esquema.caracter,
  descPrograma: Esquema.caracter,
  numAcao: Esquema.caracter,
  descAcao: Esquema.caracter,
  numNatureza: Esquema.caracter,
  descNatureza: Esquema.caracter,
  numRecurso: Esquema.caracter,
  descRecurso: Esquema.caracter,
  valorDespesa: Esquema.numero,
  nivel: Esquema.caracter,
  nivelDespesa: Esquema.caracter,
  listaAssinaturas: Esquema.lista(Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter
  ])), 
  siaficIdentificacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

// Organiza os parâmetros inseridos pelo usuário
p_entidadeId  = parametros.p_entidadeId?.valor?:nulo;
p_exercicio = parametros.p_exercicio.valor;
p_despesa = parametros.p_despesa.selecionado.valor;
p_recurso = parametros.p_recurso?.selecionados?.valor?:nulo; 
p_organograma = parametros.p_organograma?.selecionados.valor?:nulo;
p_funcao = parametros.p_funcao?.selecionados?.valor?:nulo;
p_subfuncao = parametros.p_subFuncao?.selecionados?.valor?:nulo;
p_programa = parametros.p_programa?.selecionados?.valor?:nulo;
p_acao = parametros.p_acao?.selecionados?.valor?:nulo;
p_marcador = parametros.p_marcador?.selecionados?.valor?:nulo;
p_loteMarcador = parametros.p_loteMarcador?.selecionados?.valor?:nulo;
codigoAssinatura = parametros.codigoAssinatura.valor?:nulo;
p_numeroDespesa = parametros.p_numeroDespesa?.valor?:nulo;
p_natureza = parametros.p_natureza?.valor?:nulo;

// LISTA ASSINATURAS
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)

//montando dados para executar o filtro do organograma corretamente
configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);

idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
      
mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
mascaraOrganograma 	   = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);
  
idOrganograma = idOrganograma.id;
se(p_organograma){
  p_organograma = p_organograma.sort{it}
}
p_organograma_aux = ""
p_recurso_aux = ""

se(p_entidadeId) { 
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor("");
}

listaEntidades = []
fonteEntidades = Dados.contabilidade.v1.entidades;
filtroEntidades = (p_entidadeId != nulo ? "id in ($p_entidadeId)" : "id != 0")
dadosEntidades = fonteEntidades.busca(campos: "id", criterio: filtroEntidades)

for(itemEntidades in dadosEntidades) {
  listaEntidades << itemEntidades.id
}

mapaBalanceteDespesa = [:];

criteriosBalDespesa = "exercicio.ano = $p_exercicio";

se(p_numeroDespesa) {
  p_numeroDespesa = ("" + p_numeroDespesa).expressao(~/[\[\]\"]/).substituirPor("");
  criteriosBalDespesa += " and despesa.numero in ($p_numeroDespesa)";    
}

se(p_despesa == "E") {
  criteriosBalDespesa += " and tipoRegistro = 'EXECUCAO'";    
}

se(p_recurso) {   
  percorrer(p_recurso){
    se(p_recurso_aux != ""){p_recurso_aux += ","}
    p_recurso_aux += "'$item'"
  }
  p_recurso = ("" + p_recurso_aux).expressao(~/[\[\]]/).substituirPor("");
  criteriosBalDespesa += " and recurso.numero in ($p_recurso)"; 
}

se(p_organograma){
  criteriosBalDespesa += " and (";
  percorrer(p_organograma){
    se(p_organograma_aux != ""){p_organograma_aux += ","}
    p_organograma_aux += "'$item'"
  }
  
  fonteConfigOrganograma = Dados.contabilidade.v1.organogramas;
  camposConfigOrganograma = "configuracao.id,nivel,numero,descricao,numeroFormatado,numeroFormatadoReduzido";
  criterioConfigOrganograma = "configuracao.id = $idOrganograma and numero in ($p_organograma_aux)"    
  
  //percorre a fonte de organogramas para identificar o numero formatado 
  percorrer(fonteConfigOrganograma.busca(campos:camposConfigOrganograma,criterio:criterioConfigOrganograma,ordenacao:"numero asc")){ configOrganograma ->
    percorrer(p_organograma){
      se(configOrganograma.numero == item){
        numOrganograma = configOrganograma.numeroFormatadoReduzido;
        o =  Caracteres.substituir(numOrganograma,".", "");
        se(indice == 0){
          criteriosBalDespesa += "despesa.organograma.numero like '$o%'"; 
        } senao {
          criteriosBalDespesa +=" or despesa.organograma.numero like '$o%'"; 
        }  
        parar();
      }
    }
  }
  criteriosBalDespesa += ")";
}  

se(p_funcao) {
  p_funcao = ("" + p_funcao).expressao(~/[\[\]]/).substituirPor("");
  criteriosBalDespesa += " and despesa.funcao.id in ($p_funcao)";  
}

se(p_subfuncao) {
  p_subfuncao = ("" + p_subfuncao).expressao(~/[\[\]]/).substituirPor("");
  criteriosBalDespesa += " and despesa.subfuncao.id in ($p_subfuncao)";    
}

se(p_programa) {
  p_programa = ("" + p_programa).expressao(~/[\[\]]/).substituirPor("");
  criteriosBalDespesa += " and despesa.programa.id in ($p_programa)";    
}

se(p_acao) {
  p_acao = ("" + p_acao).expressao(~/[\[\]]/).substituirPor("");
  criteriosBalDespesa += " and despesa.acao.id in ($p_acao)";    
}

se(p_natureza) {
  natureza = p_natureza.dividir(~/,/);
  criteriosBalDespesa += " and (";
  percorrer(natureza) {
    se(indice == 0){
      criteriosBalDespesa += "despesa.natureza.numero like '$item%'"; 
    } senao {
      criteriosBalDespesa +=" or despesa.natureza.numero like '$item%'"; 
    }    
  }
  criteriosBalDespesa += ")";
}

camposBalDespesa = "empenho.natureza(numero, descricao, nivel), entidade.nome, despesa.organograma(numero, descricao), despesa.organograma.organogramaPai(numero, descricao), despesa.funcao(numero, descricao), despesa.subfuncao(numero, descricao), despesa.programa(numero, descricao), despesa.acao(numero, descricao), despesa.natureza(numero, descricao, nivel), "
camposBalDespesa += "despesa.numero,recurso(numero, descricao, marcadores),despesa(marcadores,lotesMarcadores),empenho(marcadores,lotesMarcadores), valorPrevisto, valorAlteracao, valorBloqueado, valorEmpenhado, valorEmLiquidado, valorLiquidado, valorPago, mes, tipoRegistro, despesa.natureza.nivel, "
camposBalDespesa += "naturezaNivel3(numero, nivel, descricao), naturezaNivel4(numero, nivel, descricao), naturezaNivel5(numero, nivel, descricao), naturezaNivel6(numero, nivel, descricao), naturezaNivel7(numero, nivel, descricao), naturezaNivel8(numero, nivel, descricao)";

for(entidade in listaEntidades) {

  criteriosBalDespesaEntidade = criteriosBalDespesa.concat(" and entidade.id in ($entidade)")

  for(mes in 1..12) {

    criteriosBalDespesaEntidadeMes = criteriosBalDespesaEntidade.concat(" and mes = $mes")

    movimentacaoDespesa = Dados.contabilidade
    .v1
    .movimentacaoBalanceteMensalDespesa
    .busca(criterio: criteriosBalDespesaEntidadeMes, 
            campos: camposBalDespesa);

    percorrer(movimentacaoDespesa) { bDespesa ->
      
      mes             = bDespesa.mes;    
      nivelDespesa    = bDespesa.despesa.natureza.nivel;
      entidadeDespesa = bDespesa.entidade.nome;
      numDespesa      = bDespesa.despesa.numero;
      numOrganograma  = bDespesa.despesa.organograma.numero;
      descOrganograma = bDespesa.despesa.organograma.descricao;
      numOrganogramaPai  = bDespesa.despesa.organograma.organogramaPai.numero;
      descOrganogramaPai	= bDespesa.despesa.organograma.organogramaPai.descricao;
      numFuncao       = bDespesa.despesa.funcao.numero;
      descFuncao      = bDespesa.despesa.funcao.descricao;
      numSubFuncao    = bDespesa.despesa.subfuncao.numero;
      descSubFuncao   = bDespesa.despesa.subfuncao.descricao;
      numPrograma     = bDespesa.despesa.programa.numero;
      descPrograma    = bDespesa.despesa.programa.descricao;
      numAcao         = bDespesa.despesa.acao.numero;
      descAcao        = bDespesa.despesa.acao.descricao;
      numRecurso      = bDespesa.recurso.numero;
      descRecurso     = bDespesa.recurso.descricao;  
      valorPrevisto   = bDespesa.valorPrevisto?:0.0;
      valorAlteracao  = bDespesa.valorAlteracao?:0.0;
      valorBloqueado  = bDespesa.valorBloqueado?:0.0;
      valorEmpenhado  = bDespesa.valorEmpenhado?:0.0;
      valorEmLiquidado  = bDespesa.valorEmLiquidado?:0.0;

      if (p_despesa == "E" && bDespesa.tipoRegistro == "EXECUCAO"){
        nivel = bDespesa.empenho.natureza.nivel;
        numNatureza = bDespesa.empenho.natureza.numero;
        descNatureza  = bDespesa.empenho.natureza.descricao;
      }else if (p_despesa != "E"){
        nivel = bDespesa.despesa.natureza.nivel;
        numNatureza = bDespesa.despesa.natureza.numero;
        descNatureza  = bDespesa.despesa.natureza.descricao;
      }
    
      existeMarcador = "false";
      existeLote = "false";
         
      // pega marcador do da despesa ou do recurso  
      // fazer a alteração para pegar da despesa o marcador ou do recurso.
      se(p_despesa != "E"){
        marcadoresRegistro = bDespesa.despesa.marcadores?:"";
        lotesRegistro = bDespesa.despesa.lotesMarcadores?:"";
        se(marcadoresRegistro == "") { marcadoresRegistro = bDespesa.recurso.marcadores?:""; }
        se(lotesRegistro == "") { lotesRegistro = bDespesa.recurso.lotesMarcadores?:""; }
      }senao{ 
        marcadoresRegistro = bDespesa.empenho.marcadores?:"";
        lotesRegistro = bDespesa.empenho.lotesMarcadores?:"";
      }

      // marcador 
      se(marcadoresRegistro == "" && p_marcador != nulo){
         continuar();
      }senao{
        se(marcadoresRegistro != "" && p_marcador != nulo){
          percorrer(p_marcador){ item2 ->
            se(marcadoresRegistro.expressao(~/$item2/).encontrouPadrao() == true){
               existeMarcador = "true"; parar();
            }    
          }
        }
         
        se(p_marcador != nulo && existeMarcador == "false"){continuar();}
      }

      // lote
      se(lotesRegistro == "" && p_loteMarcador != nulo){
         continuar();
      }senao{
        se(lotesRegistro != "" && p_loteMarcador != nulo){
          percorrer(p_loteMarcador){ item2 ->
            se(lotesRegistro.expressao(~/$item2/).encontrouPadrao() == true){
               existeLote = "true"; parar();
            }    
          }
        }
         
        se(p_loteMarcador != nulo && existeLote == "false"){continuar();}
      }

      switch(p_despesa){
        case "O": valorDespesa = valorPrevisto; break;
        case "OA": valorDespesa = valorPrevisto + valorAlteracao; break;
        case "B": valorDespesa = valorBloqueado; break;
        case "SA": valorDespesa = (valorPrevisto + valorAlteracao - valorBloqueado) - valorEmpenhado; break;
        case "E": valorDespesa = valorEmpenhado; break;
      }

      grupo = [
        entidadeDespesa: entidadeDespesa,
        numOrganograma: numOrganograma,
        descOrganograma: descOrganograma,
        numOrganogramaPai: numOrganogramaPai,
        descOrganogramaPai: descOrganogramaPai,
        numFuncao: numFuncao,
        descFuncao: descFuncao,
        numSubFuncao: numSubFuncao,
        descSubFuncao: descSubFuncao,    
        numPrograma: numPrograma,
        descPrograma: descPrograma,
        numAcao: numAcao,
        descAcao: descAcao,
        numNatureza: numNatureza,
        descNatureza: descNatureza,
        numRecurso: numRecurso,
        descRecurso: descRecurso,
        nivel: nivel,
        nivelDespesa: nivelDespesa,
        numDespesa: numDespesa
      ];
      
      se(mapaBalanceteDespesa[grupo]) {
        mapaBalanceteDespesa[grupo] = [
          valorDespesa: mapaBalanceteDespesa[grupo].valorDespesa + valorDespesa
        ];    
      } senao {
        mapaBalanceteDespesa[grupo] = [
          valorDespesa: valorDespesa
        ];
      }
      
    }

  } // FIM DO FOR NOS MESES

} // FIM DO FOR NA LISTA DE ENTIDADES

mapaBalanceteDespesa = mapaBalanceteDespesa.sort{a, b -> a.key.get('entidadeDespesa') <=> b.key.get('entidadeDespesa') ?: a.key.get('numOrganograma') <=> b.key.get('numOrganograma') ?: a.key.get('numPrograma') <=> b.key.get('numPrograma') ?: a.key.get('numFuncao') <=> b.key.get('numFuncao') ?: a.key.get('numSubFuncao') <=> b.key.get('numSubFuncao') ?: a.key.get('numAcao') <=> b.key.get('numAcao') ?: a.key.get('numDespesa') <=> b.key.get('numDespesa') ?: a.key.get('numRecurso') <=> b.key.get('numRecurso')}

mapaBalanceteDespesa.each{ k, v ->
  fonte.inserirLinha([
    entidadeDespesa: k.entidadeDespesa,
    numOrganograma: utilitarios.formatarCampo(mascaraOrganograma,k.numOrganograma),
    descOrganograma: k.descOrganograma,
    numOrganogramaPai: utilitarios.formatarCampo(mascaraOrganograma,k.numOrganogramaPai),
    descOrganogramaPai: k.descOrganogramaPai,
    numFuncao: k.numFuncao,
    descFuncao: k.descFuncao,
    numSubFuncao: k.numSubFuncao,
    descSubFuncao: k.descSubFuncao,
    numPrograma: k.numPrograma,
    descPrograma: k.descPrograma,
    numAcao: k.numAcao,
    descAcao: k.descAcao,
    numNatureza: utilitarios.formatarCampo(mascaraNaturezaDespesa,k.numNatureza),
    descNatureza: k.descNatureza,
    numRecurso: utilitarios.formatarCampo(mascaraRecurso,k.numRecurso),
    descRecurso: k.descRecurso,
    valorDespesa: v.valorDespesa,
    nivel: k.nivel,
    nivelDespesa: k.nivelDespesa,
    numDespesa: k.numDespesa,
    listaAssinaturas: listaAssinaturas, 
    siaficIdentificacao: siaficIdentificacao
  ]);
}

retornar fonte;