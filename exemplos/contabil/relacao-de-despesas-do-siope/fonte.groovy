// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();

esquema = [
		nivel : Esquema.caracter,
		mascaraNatureza : Esquema.caracter ,
		descricaoNatureza : Esquema.caracter,
        numeroRecurso: Esquema.caracter,
        descricaoRecurso: Esquema.caracter,
		numeroSubFuncaoDespesa : Esquema.caracter,
		descricaoSubFuncaoDespesa : Esquema.caracter,
		dotacaoAtualizada 		  : Esquema.numero,
		despesaEmpenhada  		  : Esquema.numero,
        despesaLiquidada  		  : Esquema.numero,
        despesaPaga 	  		  : Esquema.numero,
        despesaOrcadaAnoSeguinte  : Esquema.numero,
  listaAssinaturas: Esquema.lista(
                Esquema.objeto([
                        nome: Esquema.caracter,
                        cpf: Esquema.caracter,
                        funcao: Esquema.caracter,
                        complemento: Esquema.caracter
                ]))
];

fonte = Dados.dinamico.v2.novo(esquema);
def listaAssinaturas = [] 
listaDadosNãoClassificados = [] ;

/******************************************************************************************************
* DECLARAÇÃO DE PARÂMETROS E VARIÁVEIS UTILIZADAS NA LÓGICA
******************************************************************************************************/
GERAR_RECEITA     = false;
GERAR_DESPESA   = true;
GERAR_LOG       = false;
MSG_DEBUG_LOG     = false;

// Leitura de parâmetros e criação de variáveis
p_exercicio   = parametros.p_exercicio.valor;
p_bimestre    = Numeros.numero(parametros.p_bimestre.selecionado.valor);
p_entidades   = parametros.entidade.valor;
consolidado   = parametros.consolidado.selecionado.valor;
naturezasSinteticas = parametros.naturezasSinteticas .valor;
mesFim        = (p_bimestre * 2);
// assinatura
codigoAssinatura = parametros.assinatura?.valor?:null;

/* INICIO DAS ASSINATURAS*/
 // chama função utilitária que gera a assintura dos relatórios

listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)

/* FIM DAS ASSINATURAS */

objTraducoes  = [];

// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};

// pegando as formatações das mascaras de configurações do sistema
marcaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);


// verificando os parâmetros que representam o percentual de alunos matriculados

/******************************************************************************************************
* BUSCA PADRÃO NA FONTE DE DESPESAS
******************************************************************************************************/
buscaBalanceteDespesa = {

  // Cria o mapa que ficarão salvos os dados a serem inseridos
  mapaDespesas = [:];
  
  // Configuração dos filtros da busca 
  for(newMes in 1..mesFim){
    criteriosDespesas = "exercicio.ano = $p_exercicio" + 
      " and  despesa.funcao.numero = 12" + 
      " and despesa.natureza.numero not like '__71%' and despesa.natureza.numero not like '__73%' and despesa.natureza.numero not like '__74%'";
    se(consolidado == "N"){ criteriosDespesas += " and entidade.id in ($p_entidades)" }
    // Cria variável organizando a ordenação da busca na fonte de balancete de despesa
    ordenacaoBalDespesa = "entidade.id, despesa.organograma.numero, despesa.funcao.numero, despesa.subfuncao.numero, despesa.programa.numero, despesa.acao.numero, despesa.natureza.numero,  recurso.numero asc";
    
    // Campos que serão lidos do balancete de despesas
    camposBalDespesa = "entidade.nome,empenho.numeroCadastro.numero,despesa.numero, despesa.organograma(numero, descricao), despesa.funcao(numero, descricao), despesa.subfuncao(numero, descricao), despesa.programa(numero, descricao), despesa.acao(numero, descricao), despesa.natureza(numero, descricao), recurso(numero, descricao), valorPrevisto, valorAlteracao, valorBloqueado, valorEmpenhado, valorEmLiquidado, valorLiquidado, valorPago, mes, tipoRegistro, despesa.natureza.nivel, naturezaNivel1(id,numero, nivel, descricao),naturezaNivel2(id,numero, nivel, descricao), naturezaNivel3(id,numero, nivel, descricao), naturezaNivel4(id,numero, nivel, descricao), naturezaNivel5(id,numero, nivel, descricao), naturezaNivel6(id,numero, nivel, descricao), naturezaNivel7(id,numero, nivel, descricao), naturezaNivel8(id,numero, nivel, descricao), naturezaNivel9(id,numero, nivel, descricao), naturezaNivel10(id,numero, nivel, descricao), empenho.marcadores, recurso.marcadores, despesa.marcadores, empenho.natureza(numero,nivel), empenho.entidade.nome, empenho.exercicio.ano, empenho(data, valor, numero)";
     
    criteriosDespesas += " and mes = $newMes"
    // Objeto de busca na fonte de balancetes de despesa
    movimentacaoDespesa = Dados.contabilidade
    .v1
    .movimentacaoBalanceteMensalDespesa
    .busca(criterio: criteriosDespesas, 
           campos: camposBalDespesa,
           ordenacao: ordenacaoBalDespesa);
    
    percorrer(movimentacaoDespesa){ mD ->
      
      // Busca os marcadores, priorizendo os do empenho, recurso e despesa, nessa ordem
      marcadoresDespesa = mD.empenho.marcadores?:"";
      se(marcadoresDespesa == "") { marcadoresDespesa = mD.recurso.marcadores?:""; }
      se(marcadoresDespesa == "") { marcadoresDespesa = mD.despesa.marcadores?:""; }
      
      numeroRecurso = mD.recurso.numero;
      descricaoRecurso = mD.recurso.descricao;
      numeroSubfuncao = mD.despesa.subfuncao.numero;   
      descricaoSubfuncao = mD.despesa.subfuncao.descricao;   
      valorDotacao = (mD.valorPrevisto + mD.valorAlteracao)?:0.0; 
      valorEmpenhado = mD.valorEmpenhado?:0.0;
      valorLiquidado = mD.valorLiquidado?:0.0;
      valorPago = mD.valorPago?:0.0;
      valorOrcadoAnoSeguinte = 0.0;
      
      // Descobre qual o nível mais analítico da despesa
      nivelAnalitico = 1; 
      se(mD.naturezaNivel1.numero != ""){ nivelAnalitico = 1;}
      se(mD.naturezaNivel2.numero != ""){ nivelAnalitico = 2;}
      se(mD.naturezaNivel3.numero != ""){ nivelAnalitico = 3;}
      se(mD.naturezaNivel4.numero != ""){ nivelAnalitico = 4;}
      se(mD.naturezaNivel5.numero != ""){ nivelAnalitico = 5;}
      se(mD.naturezaNivel6.numero != ""){ nivelAnalitico = 6;}
      se(mD.naturezaNivel7.numero != ""){ nivelAnalitico = 7;}
      se(mD.naturezaNivel8.numero != ""){ nivelAnalitico = 8;}
      se(mD.naturezaNivel9.numero != ""){ nivelAnalitico = 9;}
      se(mD.naturezaNivel10.numero != ""){ nivelAnalitico = 10;}
  
      // Feito dessa maneira para possibilitar gerar os níveis sintéticos para analise.
      
      percorrer(de: 1, ate: nivelAnalitico){ i ->
      // tratativa para não gerar naturezas sinteticas quando o parametro tiver marcado;
      se(naturezasSinteticas == "N" && i != nivelAnalitico ){continuar();}
      
        se(i == 1) {
          numeroNatureza = mD.naturezaNivel1.numero;
          se(naturezasSinteticas == "N"){descNatureza = mD.naturezaNivel1.descricao;}senao{descNatureza   = " " + mD.naturezaNivel1.descricao;}
        }
        se(i == 2) {
          numeroNatureza = mD.naturezaNivel2.numero;
          se(naturezasSinteticas == "N"){descNatureza = mD.naturezaNivel2.descricao;}senao{descNatureza   = "  " + mD.naturezaNivel2.descricao; }
        }
        se(i == 3) {
          numeroNatureza = mD.naturezaNivel3.numero;
          se(naturezasSinteticas == "N"){descNatureza = mD.naturezaNivel3.descricao;}senao{descNatureza   = "   " + mD.naturezaNivel3.descricao; }
        }
        se(i == 4) {
          numeroNatureza = mD.naturezaNivel4.numero;
          se(naturezasSinteticas == "N"){descNatureza = mD.naturezaNivel4.descricao;}senao{descNatureza   = "    " + mD.naturezaNivel4.descricao; } 
        }
        se(i == 5) {
          numeroNatureza = mD.naturezaNivel5.numero;
          se(naturezasSinteticas == "N"){descNatureza = mD.naturezaNivel5.descricao;}senao{descNatureza   = "     " + mD.naturezaNivel5.descricao; }
        }
        se(i == 6) {
          numeroNatureza = mD.naturezaNivel6.numero;
          se(naturezasSinteticas == "N"){descNatureza = mD.naturezaNivel6.descricao;}senao{descNatureza   = "      " + mD.naturezaNivel6.descricao; }
        }
        se(i == 7) {
          numeroNatureza = mD.naturezaNivel7.numero;
          se(naturezasSinteticas == "N"){descNatureza = mD.naturezaNivel7.descricao;}senao{descNatureza   = "       " + mD.naturezaNivel7.descricao; }
        }
        se(i == 8) {
          numeroNatureza = mD.naturezaNivel8.numero;
          se(naturezasSinteticas == "N"){descNatureza = mD.naturezaNivel8.descricao;}senao{descNatureza   = "        " + mD.naturezaNivel8.descricao; }
        }
        se(i == 9) {
          numeroNatureza = mD.naturezaNivel9.numero;
          se(naturezasSinteticas == "N"){descNatureza = mD.naturezaNivel9.descricao;}senao{descNatureza   = "         " + mD.naturezaNivel9.descricao; } 
        }
        se(i == 10) {
          numeroNatureza = mD.naturezaNivel10.numero;
          se(naturezasSinteticas == "N"){descNatureza = mD.naturezaNivel10.descricao;}senao{descNatureza   = "          " + mD.naturezaNivel10.descricao; }
        }
     
      
        grupo = [
          // mascaraNatureza : t.numeroNatureza,
          // descricaoNatureza : t.descNatureza,
          codigo : i,
          mascaraNatureza : utilitarios.formatarCampo(marcaraNaturezaDespesa,numeroNatureza),
          descricaoNatureza : descNatureza,
          numeroSubFuncaoDespesa : numeroSubfuncao,
          descricaoSubFuncaoDespesa : descricaoSubfuncao,
          numeroRecurso: numeroRecurso,
          descricaoRecurso: descricaoRecurso,  
        ];
          // Atribui o valor e incremenda os dados do grupo
          se(mapaDespesas[grupo]){
            mapaDespesas[grupo] = [
              dotacaoAtualizada: mapaDespesas[grupo].dotacaoAtualizada + valorDotacao,
              despesasEmpenhadas: mapaDespesas[grupo].despesasEmpenhadas + valorEmpenhado,
              despesasLiquidadas: mapaDespesas[grupo].despesasLiquidadas + valorLiquidado,
              despesasPagas: mapaDespesas[grupo].despesasPagas + valorPago,
              despOrcadaAnoSeguinte: mapaDespesas[grupo].despOrcadaAnoSeguinte + valorOrcadoAnoSeguinte
            ];     
          }senao{
            mapaDespesas[grupo] = [
              dotacaoAtualizada: valorDotacao,
              despesasEmpenhadas: valorEmpenhado,
              despesasLiquidadas:  valorLiquidado,
              despesasPagas: valorPago,
              despOrcadaAnoSeguinte: valorOrcadoAnoSeguinte
            ];
          }   
        }
      }
  }


  // Percorre os dados gerados e adiciona-os ao CSV
  mapaDespesas.each{ k, v ->  
	imprimir "$k >> $v"
	fonte.inserirLinha([
      nivel : (""+k.codigo),
      mascaraNatureza : k.mascaraNatureza,
      descricaoNatureza : k.descricaoNatureza,
      numeroSubFuncaoDespesa : k.numeroSubFuncaoDespesa,
      descricaoSubFuncaoDespesa : k.descricaoSubFuncaoDespesa,
      numeroRecurso: k.numeroRecurso,
      descricaoRecurso: k.descricaoRecurso,
      dotacaoAtualizada 		  : Numeros.arredonda(v.dotacaoAtualizada,2),
      despesaEmpenhada  		  : Numeros.arredonda(v.despesasEmpenhadas,2),
      despesaLiquidada  		  : Numeros.arredonda(v.despesasLiquidadas,2),
      despesaPaga 	  		  : Numeros.arredonda(v.despesasPagas,2),
      despesaOrcadaAnoSeguinte  : Numeros.arredonda(v.despOrcadaAnoSeguinte,2),
      listaAssinaturas: listaAssinaturas
	]);
  }
} // fim da closure que gera os dados para o SIOPE;  


/******************************************************************************************************
* GERAR DESPESAS
******************************************************************************************************/
// Despesas Próprias Custeadas com Impostos e Transferências
se(GERAR_DESPESA){
  buscaBalanceteDespesa(); 
}


retornar fonte