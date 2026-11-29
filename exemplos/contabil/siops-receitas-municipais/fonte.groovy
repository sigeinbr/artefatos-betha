// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar(); // TODO : Retirar isso quando for para produção

// Gera a definição da fonte de dados dinâmica
esquema = [
  numeroNaturezaReceita: Esquema.caracter,
  descNaturezaReceita: Esquema.caracter,   
  valorPrevisto: Esquema.numero,
  valorAtualizado: Esquema.numero,
  valorRealizado: Esquema.numero,
  valorDeducao: Esquema.numero,
  valorDeducaoFundeb: Esquema.numero,
  naturezaSIOPS: Esquema.caracter,
  descricaoTipoPeriodo: Esquema.caracter,
  listaAssinaturas: Esquema.lista(
                Esquema.objeto([
                        nome: Esquema.caracter,
                        cpf: Esquema.caracter,
                        funcao: Esquema.caracter,
                        complemento: Esquema.caracter
                ]))  
];

fonte = Dados.dinamico.v2.novo(esquema)

// Organiza os parâmetros recebidos;
p_exercicio       = parametros.p_exercicio.valor;
p_consolidado     = parametros.p_consolidado.selecionado.valor;
p_entidadeId      = parametros.p_entidadeId?.selecionados?.valor?:nulo;
p_tipoPeriodo     = parametros.p_tipoPeriodo.selecionado.valor;
p_periodo         = parametros.p_periodo.valor?:nulo;
codigoAssinatura  = parametros.assinatura?.valor?:null;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 

configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);
idNaturezaReceita = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_RECEITA"};
mascaraNaturezaReceita = utilitarios.formatacaoMascara(idNaturezaReceita);

/* INICIO DAS ASSINATURAS*/
 // chama função utilitária que gera a assintura dos relatórios
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                       						 false, 
    										 ordemAcertividadeAssinatura,
                                             criterioRegex)											   
/* FIM DAS ASSINATURAS */

// Configura as variáveis advindas de parâmetros de seleção múltipla
se(p_entidadeId) { 
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor(""); }

// Lógica para calcular a vigência do período
mesParametro = "";
// mensal
se(p_tipoPeriodo == "M" && (p_periodo >= 1 || p_periodo < 12)) {
  mesParametro = p_periodo;
}
se (p_tipoPeriodo == "M" && p_periodo >= 12) {
  mesParametro = 12;
}
// bimestral 
se(p_tipoPeriodo == "B" && (p_periodo == 1 || p_periodo == 2 || p_periodo == 3 || p_periodo == 4 || p_periodo == 5 || p_periodo == 6)) {
  mesParametro = (p_periodo*2);
}
se(p_tipoPeriodo == "B" && p_periodo > 6) {
  mesParametro = 12;
}
// trimestral
se(p_tipoPeriodo == "T" && (p_periodo == 1 || p_periodo == 2 || p_periodo == 3 || p_periodo == 4)) {
  mesParametro = (p_periodo*3);
}
se (p_tipoPeriodo == "T" && p_periodo > 4) {
  mesParametro = 12;
}
// quadrimestral
se(p_tipoPeriodo == "Q" && (p_periodo == 1 || p_periodo == 2 || p_periodo == 3)) {
  mesParametro = (p_periodo*4);
}
se (p_tipoPeriodo == "Q" && p_periodo > 3) {
  mesParametro = 12;
}
//semestral
se(p_tipoPeriodo == "S" && (p_periodo == 1 || p_periodo == 2)) {
  mesParametro = (p_periodo*6);
}
se (p_tipoPeriodo == "S" && p_periodo > 2) {
  mesParametro = 12;
}

/********************************
DEFINIÇÃO DA DESCRIÇÃO DO PERÍODO
********************************/
se(p_tipoPeriodo == "M") {
  descricaoTipoPeriodo = "Mês";
}
se(p_tipoPeriodo == "B") {
  descricaoTipoPeriodo = "Bimestre";
}
se(p_tipoPeriodo == "T") {
  descricaoTipoPeriodo = "Trimestre";
}
se(p_tipoPeriodo == "Q") {
  descricaoTipoPeriodo = "Quadrimestre";
}
se(p_tipoPeriodo == "S") {
  descricaoTipoPeriodo = "Semestre";
}

// Declaração de demais variáveis utilizadas na lógica
mapaReceitas = [:];
objReceita = [];

// Configuração dos filtros da busca 
criteriosReceitas = "exercicio.ano = $p_exercicio" + 
  " and mes <= $mesParametro";// and mes >= $mesInicio

// Configura o parâmetro opcional de entidade
se(p_entidadeId) {
  criteriosReceitas += " and entidade.id in ($p_entidadeId)"; }

// Configura o parâmetro opcional de natureza da receita
/*se(p_naturezaReceita) {
criteriosReceitas += " and (";

p_naturezaReceita = Caracteres.dividir(p_naturezaReceita, ~/\,/) 

percorrer(p_naturezaReceita) {

n = ( "" + item).expressao(~/(0+$)/).substituirPor("");

se(indice == 0){
criteriosReceitas += "receita.natureza.numero like '$n%'"; 
} senao {
criteriosReceitas +=" or receita.natureza.numero like '$n%'"; 
}    
}
criteriosReceitas += ")";
}*/

imprimir criteriosReceitas

// Lista os campos necessários no retorno da busca
camposReceitas = "receita.numero,receita.natureza(numero, descricao, tipo, nivel), valorPrevisto, valorAlteracao, valorRealizado, deducaoExercicio.deducaoReceita(descricao,tipo), recurso(numero, descricao), mes, entidade(id, nome), naturezaNivel1(numero, descricao, tipo), naturezaNivel2(numero, descricao, tipo), naturezaNivel3(numero, descricao, tipo), naturezaNivel4(numero, descricao, tipo), naturezaNivel5(numero, descricao, tipo), naturezaNivel6(numero, descricao, tipo), naturezaNivel7(numero, descricao, tipo), naturezaNivel8(numero, descricao, tipo), naturezaNivel9(numero, descricao, tipo), naturezaNivel10(numero, descricao, tipo)";

// Faz a ordenação do resultado da busca
ordenacaoReceitas = "receita.natureza.numero asc";

// Realiza a busca propriamente dita nos balancetes de receitas
bReceitas = Dados.contabilidade
.v1
.movimentacaoBalanceteMensalReceita
.busca(criterio: criteriosReceitas,
       campos: camposReceitas,
       ordenacao: ordenacaoReceitas);

// Loop dos dados retornados
percorrer(bReceitas) { bReceitas ->
  
  //variaveis
  valorRealizado = 0.0;
  valorPrevisto = 0.0;
  valorAlteracao = 0.0;
  valorAtualizado = 0.0;
  valorDeducaoFundeb= 0.0;
  valorDeducao = 0.0;
  //Organiza variáveis e trata resultados
  naturezaReceita = bReceitas.receita.natureza.numero;
  entidadeId      = bReceitas.entidade.id?:"";
  entidadeNome      = bReceitas.entidade.nome?:"";
  mes           = bReceitas.mes;  
  tipoDeducao       = bReceitas.deducaoExercicio.deducaoReceita.tipo;  
  descDeducao = bReceitas.deducaoExercicio?.deducaoReceita?.descricao?:"nulo";

  // Gera flag indicadora de dedução para simplificar lógica no jasper
  se(descDeducao != "nulo") {
    ehDeducao = "S"; 
  } senao {
    ehDeducao = "N";     
  }
 
  se (ehDeducao != ""){
    se(ehDeducao == "N"){
      valorRealizado = bReceitas.valorRealizado;
      valorPrevisto = bReceitas.valorPrevisto;
      valorAlteracao = bReceitas.valorAlteracao;
      valorAtualizado = valorPrevisto + valorAlteracao;
    }senao{
      valorRealizado = 0.0;
      valorPrevisto = 0.0;
      valorAlteracao = 0.0;
      valorAtualizado = 0.0;
      se (tipoDeducao == "FUNDEB"){
        valorDeducaoFundeb = bReceitas.valorRealizado;
      }senao{  
        valorDeducao = bReceitas.valorRealizado;    
      }
    } 
  }
  
//imprimir "$naturezaReceita >> $valorPrevisto >> $valorRealizado >> $valorDeducao >> $valorDeducaoFundeb"
    
  se(naturezaReceita.subTexto(0,1) in ["1","2","7","8"] && p_exercicio < 2024 /*&& bReceitas.receita.natureza.tipo == "ANALITICO"*/) {      
    switch(naturezaReceita.subTexto(0,1) in ["1","2", "7","8"]) {
      case (naturezaReceita.subTexto(0,6) == "111201") : naturezaSIOPS = "1.1.1.2.01.0.0"
      break
      case (naturezaReceita.subTexto(0,8) == "11125001") : naturezaSIOPS = "1.1.1.8.01.1.1"
      break
      case (naturezaReceita.subTexto(0,8) == "11125002") : naturezaSIOPS = "1.1.1.8.01.1.2"
      break
      case (naturezaReceita.subTexto(0,8) == "11125003") : naturezaSIOPS = "1.1.1.8.01.1.3"
      break
      case (naturezaReceita.subTexto(0,8) == "11125004") : naturezaSIOPS = "1.1.1.8.01.1.4"
      break
      case (naturezaReceita.subTexto(0,8) == "11125005") : naturezaSIOPS = "1.1.1.8.01.1.5"
      break
      case (naturezaReceita.subTexto(0,8) == "11125006") : naturezaSIOPS = "1.1.1.8.01.1.6"
      break
      case (naturezaReceita.subTexto(0,8) == "11125007") : naturezaSIOPS = "1.1.1.8.01.1.7"
      break
      case (naturezaReceita.subTexto(0,8) == "11125008") : naturezaSIOPS = "1.1.1.8.01.1.8"
      break
      case (naturezaReceita.subTexto(0,8) == "11125101") : naturezaSIOPS = "1.1.1.8.01.2.1"
      break
      case (naturezaReceita.subTexto(0,8) == "11125102") : naturezaSIOPS = "1.1.1.8.01.2.2"
      break
      case (naturezaReceita.subTexto(0,8) == "11125103") : naturezaSIOPS = "1.1.1.8.01.2.3"
      break
      case (naturezaReceita.subTexto(0,8) == "11125104") : naturezaSIOPS = "1.1.1.8.01.2.4"
      break
      case (naturezaReceita.subTexto(0,8) == "11125105") : naturezaSIOPS = "1.1.1.8.01.2.5"
      break
      case (naturezaReceita.subTexto(0,8) == "11125106") : naturezaSIOPS = "1.1.1.8.01.2.6"
      break
      case (naturezaReceita.subTexto(0,8) == "11125107") : naturezaSIOPS = "1.1.1.8.01.2.7"
      break
      case (naturezaReceita.subTexto(0,8) == "11125108") : naturezaSIOPS = "1.1.1.8.01.2.8"
      break
      case (naturezaReceita.subTexto(0,8) == "11125201") : naturezaSIOPS = "1.1.1.8.01.3.1"
      break
      case (naturezaReceita.subTexto(0,8) == "11125202") : naturezaSIOPS = "1.1.1.8.01.3.2"
      break
      case (naturezaReceita.subTexto(0,8) == "11125203") : naturezaSIOPS = "1.1.1.8.01.3.3"
      break
      case (naturezaReceita.subTexto(0,8) == "11125204") : naturezaSIOPS = "1.1.1.8.01.3.4"
      break
      case (naturezaReceita.subTexto(0,8) == "11125205") : naturezaSIOPS = "1.1.1.8.01.3.5"
      break
      case (naturezaReceita.subTexto(0,8) == "11125206") : naturezaSIOPS = "1.1.1.8.01.3.6"
      break
      case (naturezaReceita.subTexto(0,8) == "11125207") : naturezaSIOPS = "1.1.1.8.01.3.7"
      break
      case (naturezaReceita.subTexto(0,8) == "11125208") : naturezaSIOPS = "1.1.1.8.01.3.8"
      break
      case (naturezaReceita.subTexto(0,8) == "11125301") : naturezaSIOPS = "1.1.1.8.01.4.1"
      break
      case (naturezaReceita.subTexto(0,8) == "11125302") : naturezaSIOPS = "1.1.1.8.01.4.2"
      break
      case (naturezaReceita.subTexto(0,8) == "11125303") : naturezaSIOPS = "1.1.1.8.01.4.3"
      break
      case (naturezaReceita.subTexto(0,8) == "11125304") : naturezaSIOPS = "1.1.1.8.01.4.4"
      break
      case (naturezaReceita.subTexto(0,8) == "11125305") : naturezaSIOPS = "1.1.1.8.01.4.5"
      break
      case (naturezaReceita.subTexto(0,8) == "11125306") : naturezaSIOPS = "1.1.1.8.01.4.6"
      break
      case (naturezaReceita.subTexto(0,8) == "11125307") : naturezaSIOPS = "1.1.1.8.01.4.7"
      break
      case (naturezaReceita.subTexto(0,8) == "11125308") : naturezaSIOPS = "1.1.1.8.01.4.8"
      break  
      case (naturezaReceita.subTexto(0,4) == "1113") : naturezaSIOPS = "1.1.1.3.00.0.0"
      break
      case (naturezaReceita.subTexto(0,8) == "11145011") : naturezaSIOPS = "1.1.1.8.02.1.1"
      break
      case (naturezaReceita.subTexto(0,8) == "11145012") : naturezaSIOPS = "1.1.1.8.02.1.2"
      break
      case (naturezaReceita.subTexto(0,8) == "11145013") : naturezaSIOPS = "1.1.1.8.02.1.3"
      break
      case (naturezaReceita.subTexto(0,8) == "11145014") : naturezaSIOPS = "1.1.1.8.02.1.4"
      break
      case (naturezaReceita.subTexto(0,8) == "11145015") : naturezaSIOPS = "1.1.1.8.02.1.5"
      break
      case (naturezaReceita.subTexto(0,8) == "11145016") : naturezaSIOPS = "1.1.1.8.02.1.6"
      break
      case (naturezaReceita.subTexto(0,8) == "11145017") : naturezaSIOPS = "1.1.1.8.02.1.7"
      break
      case (naturezaReceita.subTexto(0,8) == "11145018") : naturezaSIOPS = "1.1.1.8.02.1.8"
      break
      case (naturezaReceita.subTexto(0,8) == "11145020") : naturezaSIOPS = "1.1.1.8.02.2.0"
      break
      case (naturezaReceita.subTexto(0,8) == "11145111") : naturezaSIOPS = "1.1.1.8.02.3.1"
      break
      case (naturezaReceita.subTexto(0,8) == "11145112") : naturezaSIOPS = "1.1.1.8.02.3.2"
      break
      case (naturezaReceita.subTexto(0,8) == "11145113") : naturezaSIOPS = "1.1.1.8.02.3.3"
      break
      case (naturezaReceita.subTexto(0,8) == "11145114") : naturezaSIOPS = "1.1.1.8.02.3.4"
      break
      case (naturezaReceita.subTexto(0,8) == "11145115") : naturezaSIOPS = "1.1.1.8.02.3.5"
      break
      case (naturezaReceita.subTexto(0,8) == "11145116") : naturezaSIOPS = "1.1.1.8.02.3.6"
      break
      case (naturezaReceita.subTexto(0,8) == "11145117") : naturezaSIOPS = "1.1.1.8.02.3.7"
      break
      case (naturezaReceita.subTexto(0,8) == "11145118") : naturezaSIOPS = "1.1.1.8.02.3.8"
      break
      case (naturezaReceita.subTexto(0,8) == "11145121") : naturezaSIOPS = "1.1.1.8.02.4.1"
      break
      case (naturezaReceita.subTexto(0,8) == "11145122") : naturezaSIOPS = "1.1.1.8.02.4.2"
      break
      case (naturezaReceita.subTexto(0,8) == "11145123") : naturezaSIOPS = "1.1.1.8.02.4.3"
      break
      case (naturezaReceita.subTexto(0,8) == "11145124") : naturezaSIOPS = "1.1.1.8.02.4.4"
      break
      case (naturezaReceita.subTexto(0,8) == "11145125") : naturezaSIOPS = "1.1.1.8.02.4.5"
      break
      case (naturezaReceita.subTexto(0,8) == "11145126") : naturezaSIOPS = "1.1.1.8.02.4.6"
      break
      case (naturezaReceita.subTexto(0,8) == "11145127") : naturezaSIOPS = "1.1.1.8.02.4.7"
      break
      case (naturezaReceita.subTexto(0,8) == "11145128") : naturezaSIOPS = "1.1.1.8.02.4.8"
      break
      case (naturezaReceita.subTexto(0,6) == "111452") : naturezaSIOPS = "1.1.1.8.02.5.0"
      break
      case (naturezaReceita.subTexto(0,4) == "1119") : naturezaSIOPS = "1.1.1.9.00.0.0"
      break
      case (naturezaReceita.subTexto(0,6) in ["112101","112102", "112103", "112104", "112105", "112106", "112107"]) : naturezaSIOPS = "1.1.2.1.00.0.0"
      break   
      case (naturezaReceita.subTexto(0,6) == "112150") : naturezaSIOPS = "1.1.2.8.01.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "112151") : naturezaSIOPS = "1.1.2.8.01.2.0"
      break
      case (naturezaReceita.subTexto(0,4) == "1122" ) : naturezaSIOPS = "1.1.2.8.02.0.0"
      break
      case (naturezaReceita.subTexto(0,3) == "113" ) : naturezaSIOPS = "1.1.3.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,3) == "121" ) : naturezaSIOPS = "1.2.1.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,3) == "122" ) : naturezaSIOPS = "1.2.2.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,3) == "123" ) : naturezaSIOPS = "1.2.3.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,3) == "124" ) : naturezaSIOPS = "1.2.4.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,3) == "131" ) : naturezaSIOPS = "1.3.1.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "132101" ) : naturezaSIOPS = "1.3.2.1.00.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "132102" ) : naturezaSIOPS = "1.3.2.1.00.2.0"
      break
      case (naturezaReceita.subTexto(0,6) == "132103" ) : naturezaSIOPS = "1.3.2.1.00.3.0"
      break
      case (naturezaReceita.subTexto(0,6) == "132104" ) : naturezaSIOPS = "1.3.2.1.00.4.0"
      break
      case (naturezaReceita.subTexto(0,6) == "132105" ) : naturezaSIOPS = "1.3.2.1.00.5.0"
      break
      case (naturezaReceita.subTexto(0,6) == "132106" ) : naturezaSIOPS = "1.3.2.1.00.6.0"
      break
      case (naturezaReceita.subTexto(0,4) == "1322" ) : naturezaSIOPS = "1.3.2.2.00.0.0"
      break
      case (naturezaReceita.subTexto(0,4) == "1323" ) : naturezaSIOPS = "1.3.2.3.00.0.0"
      break
      case (naturezaReceita.subTexto(0,4) == "1329" ) : naturezaSIOPS = "1.3.2.9.00.0.0"
      break
      case (naturezaReceita.subTexto(0,3) == "133" ) : naturezaSIOPS = "1.3.3.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,4) == "1341" ) : naturezaSIOPS = "1.3.4.1.00.0.0"
      break
      case (naturezaReceita.subTexto(0,4) == "1342" ) : naturezaSIOPS = "1.3.4.2.00.0.0"
      break
      case (naturezaReceita.subTexto(0,4) == "1343" ) : naturezaSIOPS = "1.3.4.3.00.0.0"
      break
      case (naturezaReceita.subTexto(0,4) == "1344" ) : naturezaSIOPS = "1.3.4.4.00.0.0"
      break
      case (naturezaReceita.subTexto(0,4) == "1345" ) : naturezaSIOPS = "1.3.4.5.00.0.0"
      break
      case (naturezaReceita.subTexto(0,4) == "1346" ) : naturezaSIOPS = "1.3.4.6.00.0.0"
      break
      case (naturezaReceita.subTexto(0,4) == "1349" ) : naturezaSIOPS = "1.3.4.9.00.0.0"
      break
      case (naturezaReceita.subTexto(0,3) == "135" ) : naturezaSIOPS = "1.3.5.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,3) == "136" ) : naturezaSIOPS = "1.3.6.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,3) == "139" ) : naturezaSIOPS = "1.3.9.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,2) == "14" ) : naturezaSIOPS = "1.4.0.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,2) == "15" ) : naturezaSIOPS = "1.5.0.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,3) == "161" ) : naturezaSIOPS = "1.6.1.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,3) == "162" ) : naturezaSIOPS = "1.6.2.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "163101" ) : naturezaSIOPS = "1.6.3.0.01.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "163150" ) : naturezaSIOPS = "1.6.3.8.01.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "163151" ) : naturezaSIOPS = "1.6.3.8.01.2.0"
      break
      case (naturezaReceita.subTexto(0,6) == "163152" ) : naturezaSIOPS = "1.6.3.8.01.3.0"
      break
      case (naturezaReceita.subTexto(0,6) == "163153" ) : naturezaSIOPS = "1.6.3.8.01.4.0"
      break
      case (naturezaReceita.subTexto(0,6) == "163199" ) : naturezaSIOPS = "1.6.3.8.01.9.0"
      break
      case (naturezaReceita.subTexto(0,6) == "163201" ) : naturezaSIOPS = "1.6.3.0.02.1.0"
      break
      case (naturezaReceita.subTexto(0,3) == "164" ) : naturezaSIOPS = "1.6.4.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,3) == "169" ) : naturezaSIOPS = "1.6.9.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "171150" ) : naturezaSIOPS = "1.7.1.8.01.1.0"
      break
      case (naturezaReceita.subTexto(0,7) == "1711511" ) : naturezaSIOPS = "1.7.1.8.01.2.0"
      break
      case (naturezaReceita.subTexto(0,7) == "1711512" ) : naturezaSIOPS = "1.7.1.8.01.3.0"
      break
      case (naturezaReceita.subTexto(0,6) == "171152" ) : naturezaSIOPS = "1.7.1.8.01.5.0"
      break
      case (naturezaReceita.subTexto(0,6) == "171153" ) : naturezaSIOPS = "1.7.1.8.01.6.0"
      break
      case (naturezaReceita.subTexto(0,6) == "171154" ) : naturezaSIOPS = "1.7.1.8.01.7.0"
      break
      case (naturezaReceita.subTexto(0,6) == "171155" ) : naturezaSIOPS = "1.7.1.8.01.8.0"
      break
      case (naturezaReceita.subTexto(0,6) == "171198" ) : naturezaSIOPS = "1.7.1.8.99.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "171250" ) : naturezaSIOPS = "1.7.1.8.02.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "171251" ) : naturezaSIOPS = "1.7.1.8.02.2.0"
      break
      case (naturezaReceita.subTexto(0,7) == "1712521" ) : naturezaSIOPS = "1.7.1.8.02.3.0"
      break
      case (naturezaReceita.subTexto(0,7) == "1712522" ) : naturezaSIOPS = "1.7.1.8.02.4.0"
      break
      case (naturezaReceita.subTexto(0,7) == "1712523" ) : naturezaSIOPS = "1.7.1.8.02.5.0"
      break
      case (naturezaReceita.subTexto(0,7) == "1712524" ) : naturezaSIOPS = "1.7.1.8.02.6.0"
      break
      case (naturezaReceita.subTexto(0,6) in ["171253","171299"]) : naturezaSIOPS = "1.7.1.8.02.9.0"
      break
      case (naturezaReceita.subTexto(0,7) == "1713501" ) : naturezaSIOPS = "1.7.1.8.03.1.0"
      break
      case (naturezaReceita.subTexto(0,7) == "1713502" ) : naturezaSIOPS = "1.7.1.8.03.2.0"
      break
      case (naturezaReceita.subTexto(0,7) == "1713503" ) : naturezaSIOPS = "1.7.1.8.03.3.0"
      break
      case (naturezaReceita.subTexto(0,7) == "1713504" ) : naturezaSIOPS = "1.7.1.8.03.4.0"
      break
      case (naturezaReceita.subTexto(0,7) == "1713505" ) : naturezaSIOPS = "1.7.1.8.03.5.0"
      break
      case (naturezaReceita.subTexto(0,7) == "1713509" ) : naturezaSIOPS = "1.7.1.8.03.9.0"
      break
      case (naturezaReceita.subTexto(0,7) == "1713511" ) : naturezaSIOPS = "1.7.1.8.04.1.0"
      break
      case (naturezaReceita.subTexto(0,7) == "1713512" ) : naturezaSIOPS = "1.7.1.8.04.2.0"
      break
      case (naturezaReceita.subTexto(0,7) == "1713513" ) : naturezaSIOPS = "1.7.1.8.04.3.0"
      break
      case (naturezaReceita.subTexto(0,7) == "1713514" ) : naturezaSIOPS = "2.4.1.8.04.4.0"
      break
      case (naturezaReceita.subTexto(0,7) == "1713515" ) : naturezaSIOPS = "1.7.1.8.04.5.0"
      break
      case (naturezaReceita.subTexto(0,7) == "1713519" ) : naturezaSIOPS = "1.7.1.8.04.9.0"
      break
      case (naturezaReceita.subTexto(0,6) == "171399" ) : naturezaSIOPS = "1.7.1.8.04.9.0"
      break
      case (naturezaReceita.subTexto(0,4) == "1714" ) : naturezaSIOPS = "1.7.1.8.05.0.0"
      break
      case (naturezaReceita.subTexto(0,4) == "1715" ) : naturezaSIOPS = "1.7.1.8.09.0.0"
      break
      case (naturezaReceita.subTexto(0,4) == "1716" ) : naturezaSIOPS = "1.7.1.8.12.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "171750" ) : naturezaSIOPS = "1.7.1.8.10.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "171751" ) : naturezaSIOPS = "1.7.1.8.10.2.0"
      break
      case (naturezaReceita.subTexto(0,6) == "171752" ) : naturezaSIOPS = "1.7.1.8.10.3.0"
      break
      case (naturezaReceita.subTexto(0,6) == "171753" ) : naturezaSIOPS = "1.7.1.8.10.4.0"
      break
      case (naturezaReceita.subTexto(0,6) == "171754" ) : naturezaSIOPS = "1.7.1.8.10.5.0"
      break
      case (naturezaReceita.subTexto(0,6) == "171799" ) : naturezaSIOPS = "1.7.1.8.10.9.0"
      break
      case (naturezaReceita.subTexto(0,6) in ["171952", "171953", "171954", "171955"] ) : naturezaSIOPS = "1.7.1.8.07.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "171956" ) : naturezaSIOPS = "1.7.1.8.13.0.0"
      break
      case (naturezaReceita.subTexto(0,6) in ["171957", "171958", "171959", "171960", "171961", "171962", "171963", "171999"] ) : naturezaSIOPS = "1.7.1.8.99.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "172150" ) : naturezaSIOPS = "1.7.2.8.01.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "172151" ) : naturezaSIOPS = "1.7.2.8.01.2.0"
      break
      case (naturezaReceita.subTexto(0,6) == "172152" ) : naturezaSIOPS = "1.7.2.8.01.3.0"
      break
      case (naturezaReceita.subTexto(0,6) == "172153" ) : naturezaSIOPS = "1.7.2.8.01.4.0"
      break
      case (naturezaReceita.subTexto(0,6) == "172198" ) : naturezaSIOPS = "1.7.2.8.01.5.0"
      break
      case (naturezaReceita.subTexto(0,6) == "172250" ) : naturezaSIOPS = "1.7.2.8.02.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "172251" ) : naturezaSIOPS = "1.7.2.8.02.2.0"
      break
      case (naturezaReceita.subTexto(0,6) == "172252" ) : naturezaSIOPS = "1.7.2.8.02.3.0"
      break
      case (naturezaReceita.subTexto(0,6) == "172253" ) : naturezaSIOPS = "1.7.2.8.02.9.0"
      break
      case (naturezaReceita.subTexto(0,4) == "1723" ) : naturezaSIOPS = "1.7.2.8.03.0.0"
      break
      case (naturezaReceita.subTexto(0,6) in ["172401", "172450"] ) : naturezaSIOPS = "1.7.2.8.10.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "172451" ) : naturezaSIOPS = "1.7.2.8.10.2.0"
      break
      case (naturezaReceita.subTexto(0,6) == "172499" ) : naturezaSIOPS = "1.7.2.8.10.9.0"
      break
      case (naturezaReceita.subTexto(0,6) == "172950" ) : naturezaSIOPS = "1.7.2.8.04.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "172951" ) : naturezaSIOPS = "1.7.2.8.07.0.0"
      break
      case (naturezaReceita.subTexto(0,6) in ["172952", "172999"] ) : naturezaSIOPS = "1.7.2.8.99.0.0"
      break
      case (naturezaReceita.subTexto(0,4) == "1731" ) : naturezaSIOPS = "1.7.3.8.01.0.0"
      break
      case (naturezaReceita.subTexto(0,6) in ["173201", "173250"] ) : naturezaSIOPS = "1.7.3.8.10.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "173251" ) : naturezaSIOPS = "1.7.3.8.10.2.0"
      break
      case (naturezaReceita.subTexto(0,6) == "173299" ) : naturezaSIOPS = "1.7.3.8.10.9.0"
      break
      case (naturezaReceita.subTexto(0,6) == "173950" ) : naturezaSIOPS = "1.7.3.8.02.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "173999" ) : naturezaSIOPS = "1.7.3.8.99.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "174101" ) : naturezaSIOPS = "1.7.4.1.01.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "174150" ) : naturezaSIOPS = "1.7.4.8.01.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "174151" ) : naturezaSIOPS = "1.7.4.8.01.2.0"
      break
      case (naturezaReceita.subTexto(0,6) == "174199" ) : naturezaSIOPS = "1.7.4.8.01.9.0"
      break
      case (naturezaReceita.subTexto(0,6) == "175150" ) : naturezaSIOPS = "1.7.5.8.01.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "175999" ) : naturezaSIOPS = "1.7.5.8.99.0.0"
      break
      case (naturezaReceita.subTexto(0,6) in ["176101", "176150"] ) : naturezaSIOPS = "1.7.6.8.01.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "176151" ) : naturezaSIOPS = "1.7.6.8.01.2.0"
      break
      case (naturezaReceita.subTexto(0,6) == "176199" ) : naturezaSIOPS = "1.7.6.8.01.9.0"
      break
      case (naturezaReceita.subTexto(0,6) == "179101" ) : naturezaSIOPS = "1.7.7.0.00.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "179150" ) : naturezaSIOPS = "1.7.7.8.01.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "179151" ) : naturezaSIOPS = "1.7.7.8.01.2.0"
      break
      case (naturezaReceita.subTexto(0,6) == "179199" ) : naturezaSIOPS = "1.7.7.8.01.9.0"
      break
      case (naturezaReceita.subTexto(0,4) == "1792" ) : naturezaSIOPS = "1.7.8.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "1799" ) : naturezaSIOPS = "1.7.7.8.01.9.0"
      break
      case (naturezaReceita.subTexto(0,4) == "1911" ) : naturezaSIOPS = "1.9.1.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,4) == "1921" ) : naturezaSIOPS = "1.9.2.8.01.0.0"
      break
      case (naturezaReceita.subTexto(0,4) == "1922" ) : naturezaSIOPS = "1.9.2.8.02.0.0"
      break
      case (naturezaReceita.subTexto(0,4) == "1923" ) : naturezaSIOPS = "1.9.2.8.03.0.0"
      break
      case (naturezaReceita.subTexto(0,3) == "193" ) : naturezaSIOPS = "1.9.3.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,3) == "194" ) : naturezaSIOPS = "1.9.9.0.99.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "199901" ) : naturezaSIOPS = "1.9.9.0.01.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "199902" ) : naturezaSIOPS = "1.9.9.0.02.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "199903" ) : naturezaSIOPS = "1.9.9.0.03.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "199904" ) : naturezaSIOPS = "1.9.9.0.04.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "199905" ) : naturezaSIOPS = "1.9.9.0.05.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "199906" ) : naturezaSIOPS = "1.9.9.0.06.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "199907" ) : naturezaSIOPS = "1.9.9.0.07.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "199908" ) : naturezaSIOPS = "1.9.9.0.08.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "199909" ) : naturezaSIOPS = "1.9.9.0.09.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "199910" ) : naturezaSIOPS = "1.9.9.0.10.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "199911" ) : naturezaSIOPS = "1.9.9.0.11.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "199912" ) : naturezaSIOPS = "1.9.9.0.12.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "199913" ) : naturezaSIOPS = "1.9.9.0.13.0.0"
      break
      case (naturezaReceita.subTexto(0,6) in ["199915", "199916","199917", "199918", "199919", "199920", "199921" ] ) : naturezaSIOPS = "1.9.9.0.99.0.0"
      break
      case (naturezaReceita.subTexto(0,7) in ["1999991", "1999992","1999993" ] ) : naturezaSIOPS = "1.9.9.0.14.0.0"
      break
      case (naturezaReceita.subTexto(0,4) == "2111" ) : naturezaSIOPS = "2.1.1.1.00.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "211201" ) : naturezaSIOPS = "2.1.1.2.00.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "211250" ) : naturezaSIOPS = "2.1.1.8.01.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "211251" ) : naturezaSIOPS = "2.1.1.8.01.2.0"
      break
      case (naturezaReceita.subTexto(0,6) == "211252" ) : naturezaSIOPS = "2.1.1.8.01.3.0"
      break
      case (naturezaReceita.subTexto(0,6) == "211253" ) : naturezaSIOPS = "2.1.1.8.01.4.0"
      break
      case (naturezaReceita.subTexto(0,6) == "211254" ) : naturezaSIOPS = "2.1.1.8.01.5.0"
      break
      case (naturezaReceita.subTexto(0,6) == "211255" ) : naturezaSIOPS = "2.1.1.8.01.6.0"
      break
      case (naturezaReceita.subTexto(0,6) == "211256" ) : naturezaSIOPS = "2.1.1.8.01.7.0"
      break
      case (naturezaReceita.subTexto(0,4) == "2113" ) : naturezaSIOPS = "2.1.1.3.00.0.0"
      break
      case (naturezaReceita.subTexto(0,4) == "2119" ) : naturezaSIOPS = "2.1.1.9.00.0.0"
      break
      case (naturezaReceita.subTexto(0,4) == "2121" ) : naturezaSIOPS = "2.1.2.1.00.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "212201" ) : naturezaSIOPS = "2.1.2.2.00.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "212250" ) : naturezaSIOPS = "2.1.2.8.01.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "212251" ) : naturezaSIOPS = "2.1.2.8.01.2.0"
      break
      case (naturezaReceita.subTexto(0,6) == "212252" ) : naturezaSIOPS = "2.1.2.8.01.3.0"
      break
      case (naturezaReceita.subTexto(0,6) == "212253" ) : naturezaSIOPS = "2.1.2.8.01.4.0"
      break
      case (naturezaReceita.subTexto(0,6) == "212254" ) : naturezaSIOPS = "2.1.2.8.01.5.0"
      break
      case (naturezaReceita.subTexto(0,6) == "212255" ) : naturezaSIOPS = "2.1.2.8.01.6.0"
      break
      case (naturezaReceita.subTexto(0,4) == "2129" ) : naturezaSIOPS = "2.1.2.9.00.0.0"
      break
      case (naturezaReceita.subTexto(0,3) == "221" ) : naturezaSIOPS = "2.2.1.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,3) == "222" ) : naturezaSIOPS = "2.2.2.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,3) == "223" ) : naturezaSIOPS = "2.2.3.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,2) == "23" ) : naturezaSIOPS = "2.3.0.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,7) == "2411501" ) : naturezaSIOPS = "2.4.1.8.03.1.0"
      break
      case (naturezaReceita.subTexto(0,7) == "2411502" ) : naturezaSIOPS = "2.4.1.8.03.2.0"
      break
      case (naturezaReceita.subTexto(0,7) == "2411503" ) : naturezaSIOPS = "2.4.1.8.03.3.0"
      break
      case (naturezaReceita.subTexto(0,7) == "2411504" ) : naturezaSIOPS = "2.4.1.8.03.4.0"
      break
      case (naturezaReceita.subTexto(0,7) == "2411505" ) : naturezaSIOPS = "2.4.1.8.03.5.0"
      break
      case (naturezaReceita.subTexto(0,7) == "2411509" ) : naturezaSIOPS = "2.4.1.8.03.9.0"
      break
      case (naturezaReceita.subTexto(0,7) == "2411511" ) : naturezaSIOPS = "2.4.1.8.04.1.0"
      break
      case (naturezaReceita.subTexto(0,7) == "2411512" ) : naturezaSIOPS = "2.4.1.8.04.2.0"
      break
      case (naturezaReceita.subTexto(0,7) == "2411513" ) : naturezaSIOPS = "2.4.1.8.04.4.0"
      break
      case (naturezaReceita.subTexto(0,7) == "2411514" ) : naturezaSIOPS = "2.4.1.8.04.3.0"
      break
      case (naturezaReceita.subTexto(0,7) == "2411515" ) : naturezaSIOPS = "2.4.1.8.04.5.0"
      break
      case (naturezaReceita.subTexto(0,7) == "2411519" ) : naturezaSIOPS = "2.4.1.8.04.9.0"
      break
      case (naturezaReceita.subTexto(0,6) == "241199" ) : naturezaSIOPS = "2.4.1.8.04.9.0"
      break
      case (naturezaReceita.subTexto(0,4) == "2412" ) : naturezaSIOPS = "2.4.1.8.05.0.0"
      break
      case (naturezaReceita.subTexto(0,4) == "2413" ) : naturezaSIOPS = "2.4.1.8.12.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "241450" ) : naturezaSIOPS = "2.4.1.8.10.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "241451" ) : naturezaSIOPS = "2.4.1.8.10.2.0"
      break
      case (naturezaReceita.subTexto(0,6) == "241452" ) : naturezaSIOPS = "2.4.1.8.10.5.0"
      break
      case (naturezaReceita.subTexto(0,6) == "241453" ) : naturezaSIOPS = "2.4.1.8.10.6.0"
      break
      case (naturezaReceita.subTexto(0,6) == "241454" ) : naturezaSIOPS = "2.4.1.8.10.7.0"
      break
      case (naturezaReceita.subTexto(0,6) == "241499" ) : naturezaSIOPS = "2.4.1.8.10.9.0"
      break
      case (naturezaReceita.subTexto(0,6) == "241950" ) : naturezaSIOPS = "2.4.1.8.01.1.0"
      break
      case (naturezaReceita.subTexto(0,6) in ["241951","241953", "241954", "241959", "241999"] ) : naturezaSIOPS = "2.4.1.8.99.0.0"
      break
      case (naturezaReceita.subTexto(0,4) == "2421" ) : naturezaSIOPS = "2.4.2.8.03.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "242150" ) : naturezaSIOPS = "2.4.2.8.03.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "242201" ) : naturezaSIOPS = "2.4.2.8.10.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "242250" ) : naturezaSIOPS = "2.4.2.8.10.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "242251" ) : naturezaSIOPS = "2.4.2.8.10.2.0"
      break
      case (naturezaReceita.subTexto(0,6) == "242252" ) : naturezaSIOPS = "2.4.2.8.10.5.0"
      break
      case (naturezaReceita.subTexto(0,6) == "242253" ) : naturezaSIOPS = "2.4.2.8.10.6.0"
      break
      case (naturezaReceita.subTexto(0,6) == "242254" ) : naturezaSIOPS = "2.4.2.8.10.7.0"
      break
      case (naturezaReceita.subTexto(0,6) == "242299" ) : naturezaSIOPS = "2.4.2.8.10.9.0"
      break
      case (naturezaReceita.subTexto(0,6) == "242950" ) : naturezaSIOPS = "2.4.2.8.01.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "242951" ) : naturezaSIOPS = "2.4.2.8.05.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "242999" ) : naturezaSIOPS = "2.4.2.8.99.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "243150" ) : naturezaSIOPS = "2.4.3.0.00.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "243201" ) : naturezaSIOPS = "2.4.3.8.10.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "243250" ) : naturezaSIOPS = "2.4.3.8.10.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "243251" ) : naturezaSIOPS = "2.4.3.8.10.2.0"
      break
      case (naturezaReceita.subTexto(0,6) == "243252" ) : naturezaSIOPS = "2.4.3.8.10.3.0"
      break
      case (naturezaReceita.subTexto(0,6) == "243299" ) : naturezaSIOPS = "2.4.3.8.10.9.0"
      break
      case (naturezaReceita.subTexto(0,6) == "243950" ) : naturezaSIOPS = "2.4.3.8.01.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "243999" ) : naturezaSIOPS = "2.4.3.8.99.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "244101" ) : naturezaSIOPS = "2.4.4.8.01.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "244150" ) : naturezaSIOPS = "2.4.4.8.01.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "244151" ) : naturezaSIOPS = "2.4.4.8.01.2.0"
      break
      case (naturezaReceita.subTexto(0,6) == "244199" ) : naturezaSIOPS = "2.4.4.8.01.9.0"
      break
      case (naturezaReceita.subTexto(0,6) == "245101" ) : naturezaSIOPS = "2.4.5.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "246101" ) : naturezaSIOPS = "2.4.6.8.01.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "246150" ) : naturezaSIOPS = "2.4.6.8.01.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "246151" ) : naturezaSIOPS = "2.4.6.8.10.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "246199" ) : naturezaSIOPS = "2.4.6.8.10.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "249101" ) : naturezaSIOPS = "2.4.7.8.01.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "249150" ) : naturezaSIOPS = "2.4.7.8.01.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "249151" ) : naturezaSIOPS = "2.4.7.8.01.2.0"
      break
      case (naturezaReceita.subTexto(0,6) == "249199" ) : naturezaSIOPS = "2.4.7.8.01.9.0"
      break
      case (naturezaReceita.subTexto(0,4) == "2492" ) : naturezaSIOPS = "2.4.8.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,4) == "2499" ) : naturezaSIOPS = "2.4.8.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,2) == "29" ) : naturezaSIOPS = "2.9.0.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,8) == "71125001") : naturezaSIOPS = "7.1.1.8.01.1.1"
      break
      case (naturezaReceita.subTexto(0,8) == "71125002") : naturezaSIOPS = "7.1.1.8.01.1.2"
      break
      case (naturezaReceita.subTexto(0,8) == "71125003") : naturezaSIOPS = "7.1.1.8.01.1.3"
      break
      case (naturezaReceita.subTexto(0,8) == "71125004") : naturezaSIOPS = "7.1.1.8.01.1.4"
      break
      case (naturezaReceita.subTexto(0,8) == "71125005") : naturezaSIOPS = "7.1.1.8.01.1.5"
      break
      case (naturezaReceita.subTexto(0,8) == "71125006") : naturezaSIOPS = "7.1.1.8.01.1.6"
      break
      case (naturezaReceita.subTexto(0,8) == "71125007") : naturezaSIOPS = "7.1.1.8.01.1.7"
      break
	  case (naturezaReceita.subTexto(0,8) == "71125008") : naturezaSIOPS = "7.1.1.8.01.1.8"
      break
      case (naturezaReceita.subTexto(0,8) == "71125301") : naturezaSIOPS = "7.1.1.8.01.4.1"
      break
      case (naturezaReceita.subTexto(0,8) == "71125302") : naturezaSIOPS = "7.1.1.8.01.4.2"
      break
      case (naturezaReceita.subTexto(0,8) == "71125303") : naturezaSIOPS = "7.1.1.8.01.4.3"
      break
      case (naturezaReceita.subTexto(0,8) == "71125304") : naturezaSIOPS = "7.1.1.8.01.4.4"
      break
      case (naturezaReceita.subTexto(0,8) == "71125305") : naturezaSIOPS = "7.1.1.8.01.4.5"
      break
      case (naturezaReceita.subTexto(0,8) == "71125306") : naturezaSIOPS = "7.1.1.8.01.4.6"
      break
      case (naturezaReceita.subTexto(0,8) == "71125307") : naturezaSIOPS = "7.1.1.8.01.4.7"
      break
      case (naturezaReceita.subTexto(0,8) == "71125308") : naturezaSIOPS = "7.1.1.8.01.4.8"
      break 
      case (naturezaReceita.subTexto(0,4) == "7113") : naturezaSIOPS = "7.1.1.3.00.0.0"
      break
      case (naturezaReceita.subTexto(0,8) == "71145111") : naturezaSIOPS = "7.1.1.8.02.3.1"
      break
      case (naturezaReceita.subTexto(0,8) == "71145112") : naturezaSIOPS = "7.1.1.8.02.3.2"
      break
      case (naturezaReceita.subTexto(0,8) == "71145113") : naturezaSIOPS = "7.1.1.8.02.3.3"
      break
      case (naturezaReceita.subTexto(0,8) == "71145114") : naturezaSIOPS = "7.1.1.8.02.3.4"
      break
      case (naturezaReceita.subTexto(0,8) == "71145115") : naturezaSIOPS = "7.1.1.8.02.3.5"
      break
      case (naturezaReceita.subTexto(0,8) == "71145116") : naturezaSIOPS = "7.1.1.8.02.3.6"
      break
      case (naturezaReceita.subTexto(0,8) == "71145117") : naturezaSIOPS = "7.1.1.8.02.3.7"
      break
      case (naturezaReceita.subTexto(0,8) == "71145118") : naturezaSIOPS = "7.1.1.8.02.3.8"
      break
      case (naturezaReceita.subTexto(0,8) == "71145121") : naturezaSIOPS = "7.1.1.8.02.4.1"
      break
      case (naturezaReceita.subTexto(0,8) == "71145122") : naturezaSIOPS = "7.1.1.8.02.4.2"
      break
      case (naturezaReceita.subTexto(0,8) == "71145123") : naturezaSIOPS = "7.1.1.8.02.4.3"
      break
      case (naturezaReceita.subTexto(0,8) == "71145124") : naturezaSIOPS = "7.1.1.8.02.4.4"
      break
      case (naturezaReceita.subTexto(0,8) == "71145125") : naturezaSIOPS = "7.1.1.8.02.4.5"
      break
      case (naturezaReceita.subTexto(0,8) == "71145126") : naturezaSIOPS = "7.1.1.8.02.4.6"
      break
      case (naturezaReceita.subTexto(0,8) == "71145127") : naturezaSIOPS = "7.1.1.8.02.4.7"
      break
      case (naturezaReceita.subTexto(0,8) == "71145128") : naturezaSIOPS = "7.1.1.8.02.4.8"
      break
      case (naturezaReceita.subTexto(0,6) == "711452") : naturezaSIOPS = "7.1.1.8.02.5.0"
      break
      case (naturezaReceita.subTexto(0,4) == "7119") : naturezaSIOPS = "7.1.1.9.00.0.0"
      break
      case (naturezaReceita.subTexto(0,6) in ["712101","712102", "712103", "712104", "712105", "712106", "712107"]) : naturezaSIOPS = "7.1.2.1.00.0.0"
      break   
      case (naturezaReceita.subTexto(0,6) == "712150") : naturezaSIOPS = "7.1.2.8.01.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "712151") : naturezaSIOPS = "7.1.2.8.01.2.0"
      break
      case (naturezaReceita.subTexto(0,4) == "7122" ) : naturezaSIOPS = "7.1.2.8.02.0.0"
      break
      case (naturezaReceita.subTexto(0,3) == "713" ) : naturezaSIOPS = "7.1.3.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,2) == "72" ) : naturezaSIOPS = "7.2.0.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,2) == "73" ) : naturezaSIOPS = "7.3.0.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,2) == "74" ) : naturezaSIOPS = "7.4.0.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,2) == "75" ) : naturezaSIOPS = "7.5.0.0.00.0.0"
      break
       case (naturezaReceita.subTexto(0,3) == "761" ) : naturezaSIOPS = "7.6.1.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,3) == "762" ) : naturezaSIOPS = "7.6.2.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,6) == "763101" ) : naturezaSIOPS = "7.6.3.0.01.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "763150" ) : naturezaSIOPS = "7.6.3.8.01.1.0"
      break
      case (naturezaReceita.subTexto(0,6) == "763151" ) : naturezaSIOPS = "7.6.3.8.01.2.0"
      break
      case (naturezaReceita.subTexto(0,6) == "763152" ) : naturezaSIOPS = "7.6.3.8.01.3.0"
      break
      case (naturezaReceita.subTexto(0,6) == "763153" ) : naturezaSIOPS = "7.6.3.8.01.4.0"
      break
      case (naturezaReceita.subTexto(0,6) == "763199" ) : naturezaSIOPS = "7.6.3.8.01.9.0"
      break
      case (naturezaReceita.subTexto(0,6) == "763201" ) : naturezaSIOPS = "7.6.3.0.02.1.0"
      break
      case (naturezaReceita.subTexto(0,3) == "764" ) : naturezaSIOPS = "7.6.4.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,3) == "769" ) : naturezaSIOPS = "7.6.9.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,2) == "79" ) : naturezaSIOPS = "7.9.0.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,1) == "8" ) : naturezaSIOPS = "8.0.0.0.00.0.0"
      break
      case (naturezaReceita.subTexto(0,8) in ["11180112","11180115","11180116"]) : naturezaSIOPS = "1.9.11.38.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "11180142") : naturezaSIOPS = "1.9.11.39.00.00"
      break
      case (naturezaReceita.subTexto(0,8) in ["11180232","11180235","11180236"]) : naturezaSIOPS = "1.9.11.40.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "11180212") : naturezaSIOPS = "1.9.11.44.00.00"
      break
      case (naturezaReceita.subTexto(0,8) in ["11180114","11180117","11180118"]) : naturezaSIOPS = "1.9.13.11.00.00"
      break
      case (naturezaReceita.subTexto(0,8) in ["11180144","11180147","11180148"]) : naturezaSIOPS = "1.9.13.12.00.00"
      break
      case (naturezaReceita.subTexto(0,8) in ["11180234","11180237","11180238"]) : naturezaSIOPS = "1.9.13.13.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "11180214") : naturezaSIOPS = "1.9.13.25.00.00"
      break   
      case (naturezaReceita.subTexto(0,8) == "11180113") : naturezaSIOPS = "1.9.31.11.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "11180143") : naturezaSIOPS = "1.9.31.12.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "11180233") : naturezaSIOPS = "1.9.31.13.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "11180213") : naturezaSIOPS = "1.9.31.21.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "12100411") : naturezaSIOPS = "1.2.10.29.01.00"
      break
      case (naturezaReceita.subTexto(0,8) == "12180211") : naturezaSIOPS = "1.2.10.29.02.00"
      break
      case (naturezaReceita.subTexto(0,8) in ["12100421","12180411"]) : naturezaSIOPS = "1.2.10.29.07.00"
      break
      case (naturezaReceita.subTexto(0,8) == "12180221") : naturezaSIOPS = "1.2.10.29.08.00"
      break
      case (naturezaReceita.subTexto(0,8) in ["12100431","12180421"]) : naturezaSIOPS = "1.2.10.29.09.00"
      break
      case (naturezaReceita.subTexto(0,8) == "12180231") : naturezaSIOPS = "1.2.10.29.10.00"
      break
      case (naturezaReceita.subTexto(0,8) == "12100441") : naturezaSIOPS = "1.2.10.29.11.00"
      break
      case (naturezaReceita.subTexto(0,8) == "12180241") : naturezaSIOPS = "1.2.10.29.12.00"
      break
      case (naturezaReceita.subTexto(0,8) == "12180111") : naturezaSIOPS = "1.2.10.29.13.00"
      break
      case (naturezaReceita.subTexto(0,8) == "12100451") : naturezaSIOPS = "1.2.10.29.16.00"
      break
      case (naturezaReceita.subTexto(0,8) == "12100461") : naturezaSIOPS = "1.2.10.29.17.00"
      break
      case (naturezaReceita.subTexto(0,8) == "12100471") : naturezaSIOPS = "1.2.10.29.18.00"
      break
      case (naturezaReceita.subTexto(0,8) == "12100481") : naturezaSIOPS = "1.2.10.29.19.00"
      break
      case (naturezaReceita.subTexto(0,8) in ["12109911","12209911"]) : naturezaSIOPS = "1.2.10.99.00.00"
      break
      case (naturezaReceita.subTexto(0,3) == "124")     : naturezaSIOPS = "1.2.10.99.00.00"
      break
      case (naturezaReceita.subTexto(0,8) in ["12100412","12100422"]): naturezaSIOPS = "1.9.12.29.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "12100312") : naturezaSIOPS = "1.9.12.30.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "12209916") : naturezaSIOPS = "1.9.12.99.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "12100314") : naturezaSIOPS = "1.9.14.04.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "12209913") : naturezaSIOPS = "1.9.14.99.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "12100313") : naturezaSIOPS = "1.9.32.01.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "12200414") : naturezaSIOPS = "1.9.15.00.00.00"                              
      break
      case (naturezaReceita.subTexto(0,3) == "131")     : naturezaSIOPS = "1.3.10.00.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "13210051") : naturezaSIOPS = "1.3.21.00.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "13210011") : naturezaSIOPS = "1.3.25.01.03.00"
      break
      case (naturezaReceita.subTexto(0,8) == "13210041") : naturezaSIOPS = "1.3.25.01.99.00"
      break
      case (naturezaReceita.subTexto(0,8) == "13290011") : naturezaSIOPS = "1.3.29.00.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "19900311") : naturezaSIOPS = "1.3.40.00.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "13900011") : naturezaSIOPS = "1.3.90.00.00.00"
      break
      case (naturezaReceita.subTexto(0,8) in ["13330014","13330034","13330044","13330054","13330064","13330094","13440114","13440214","13450114","13450324"]) : naturezaSIOPS = "1.9.15.00.00.00"
      break
      case (naturezaReceita.subTexto(0,8) in ["13100112","13100122","13100212","13220012","13230012","13330012","13330032","13330042","13330052",
                                              "13330062","13330092","13440112","13440212","13460112","16100312","19100112","19100212","19101012",
                                              "19210212","19220912","19230412","19300212","19900512","19909912","11210412","16100112"]) : naturezaSIOPS = "1.9.18.00.00.00"    
      break
      case (naturezaReceita.subTexto(0,8) == "14000011") : naturezaSIOPS = "1.4.00.00.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "15000011") : naturezaSIOPS = "1.5.00.00.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "16100211") : naturezaSIOPS = "1.6.00.99.00.00"
      break
      case (naturezaReceita.subTexto(0,8) in ["16100111","16200211"]) : naturezaSIOPS = "1.1.22.00.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "16100311") : naturezaSIOPS = "1.6.00.05.02.00"
      break
      case (naturezaReceita.subTexto(0,8) == "16300211") : naturezaSIOPS = "1.6.00.05.05.00"
      break
      case (naturezaReceita.subTexto(0,8) == "16300111") : naturezaSIOPS = "1.6.00.05.99.00"
      break
      case (naturezaReceita.subTexto(0,7) == "1690991") : naturezaSIOPS = "1.6.00.99.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "16100314") : naturezaSIOPS = "1.9.15.00.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "16300221") : naturezaSIOPS = "1.9.90.00.00.00"             
      break
      case (naturezaReceita.subTexto(0,8) == "17180121") : naturezaSIOPS = "1.7.21.01.02.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17180131") : naturezaSIOPS = "1.7.21.01.03.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17180141") : naturezaSIOPS = "1.7.21.01.04.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17180151") : naturezaSIOPS = "1.7.21.01.05.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17180171") : naturezaSIOPS = "1.7.21.01.13.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17180181") : naturezaSIOPS = "1.7.21.01.32.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17180211") : naturezaSIOPS = "1.7.21.22.11.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17180221") : naturezaSIOPS = "1.7.21.22.20.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17180231") : naturezaSIOPS = "1.7.21.22.30.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17180241") : naturezaSIOPS = "1.7.21.22.40.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17180251") : naturezaSIOPS = "1.7.21.22.50.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17180261") : naturezaSIOPS = "1.7.21.22.70.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17180291") : naturezaSIOPS = "1.7.21.22.90.00"
      break
      case (naturezaReceita.subTexto(0,7) == "1718031") : naturezaSIOPS = "1.7.21.33.11.00"
      break
      case (naturezaReceita.subTexto(0,7) == "1718039") : naturezaSIOPS = "1.7.21.33.99.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17180411") : naturezaSIOPS = "1.7.21.34.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17180511") : naturezaSIOPS = "1.7.21.35.01.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17180521") : naturezaSIOPS = "1.7.21.35.02.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17180531") : naturezaSIOPS = "1.7.21.35.03.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17180541") : naturezaSIOPS = "1.7.21.35.04.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17180591") : naturezaSIOPS = "1.7.21.35.99.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17180611") : naturezaSIOPS = "1.7.21.36.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17180711") : naturezaSIOPS = "1.7.21.37.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17180811") : naturezaSIOPS = "1.7.21.38.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17189911") : naturezaSIOPS = "1.7.21.99.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17280111") : naturezaSIOPS = "1.7.22.01.01.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17280121") : naturezaSIOPS = "1.7.22.01.02.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17280131") : naturezaSIOPS = "1.7.22.01.04.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17280141") : naturezaSIOPS = "1.7.22.01.13.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17280151") : naturezaSIOPS = "1.7.22.01.99.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17280191") : naturezaSIOPS = "1.7.22.01.99.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17280211") : naturezaSIOPS = "1.7.22.22.11.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17280221") : naturezaSIOPS = "1.7.22.22.20.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17280231") : naturezaSIOPS = "1.7.22.22.30.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17280291") : naturezaSIOPS = "1.7.22.22.90.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17280311") : naturezaSIOPS = "1.7.22.33.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17280411") : naturezaSIOPS = "1.7.22.37.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17289911") : naturezaSIOPS = "1.7.22.99.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17380111") : naturezaSIOPS = "1.7.23.01.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17380211") : naturezaSIOPS = "1.7.23.37.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17389911") : naturezaSIOPS = "1.7.23.99.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17580111") : naturezaSIOPS = "1.7.24.01.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17580121") : naturezaSIOPS = "1.7.24.02.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17589911") : naturezaSIOPS = "1.7.24.99.00.00"
      break
      case (naturezaReceita.subTexto(0,3) == "174")     : naturezaSIOPS = "1.7.30.10.00.00"
      break
      case (naturezaReceita.subTexto(0,3) == "176")     : naturezaSIOPS = "1.7.40.10.00.00"
      break
      case (naturezaReceita.subTexto(0,3) == "177")     : naturezaSIOPS = "1.7.50.10.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17181011") : naturezaSIOPS = "1.7.61.01.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17181021") : naturezaSIOPS = "1.7.61.02.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17181051") : naturezaSIOPS = "1.7.61.05.99.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17181091") : naturezaSIOPS = "1.7.61.99.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17281011") : naturezaSIOPS = "1.7.62.01.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17281021") : naturezaSIOPS = "1.7.62.02.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17281091") : naturezaSIOPS = "1.7.62.99.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17381011") : naturezaSIOPS = "1.7.63.01.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17381021") : naturezaSIOPS = "1.7.63.02.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17381091") : naturezaSIOPS = "1.7.63.99.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17481011") : naturezaSIOPS = "1.7.64.00.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "17681011") : naturezaSIOPS = "1.7.65.00.00.00"
      break
      case (naturezaReceita.subTexto(0,4) == "1921")     : naturezaSIOPS = "1.9.21.00.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "19229911") : naturezaSIOPS = "1.9.22.00.00.99"
      break
      case (naturezaReceita.subTexto(0,8) == "19230113") : naturezaSIOPS = "1.9.32.40.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "19909913") : naturezaSIOPS = "1.9.32.99.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "19900111") : naturezaSIOPS = "1.9.40.00.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "19900211") : naturezaSIOPS = "1.9.50.00.00.00"
      break
      case (naturezaReceita.subTexto(0,8) in ["19100114","19100214","19100514","19101014","19221024","19900314","19909914"]) : naturezaSIOPS = "1.9.15.00.00.00"
      break
      case (naturezaReceita.subTexto(0,8) in ["19100111","19100211","19100311","12100314","19100411","19100511","19100600",                                    "19100611","19100621","19100711","19100811","19100911","19101011","19101111","19909912"]) : naturezaSIOPS = "1.9.19.00.00.00"
      break      
      case (naturezaReceita.subTexto(0,8) in ["19210311","19221011","19221021","19230311","19300111","19300211","19300221","19300311",
                                              "19900411","19900511","19900611","19900711","19900811","19900911","19901011","19901111",
                                              "19901211","19901221","19909911","19909921"]) : naturezaSIOPS = "1.9.90.00.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "21180111") : naturezaSIOPS = "2.1.14.01.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "21180121") : naturezaSIOPS = "2.1.14.02.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "21180131") : naturezaSIOPS = "2.1.14.03.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "21120011") : naturezaSIOPS = "2.1.14.99.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "21190011") : naturezaSIOPS = "2.1.19.00.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "21280111") : naturezaSIOPS = "2.1.23.01.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "21280121") : naturezaSIOPS = "2.1.23.02.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "21280131") : naturezaSIOPS = "2.1.23.03.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "21220011") : naturezaSIOPS = "2.1.23.99.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "21290011") : naturezaSIOPS = "2.1.29.00.00.00"
      break
      case (naturezaReceita.subTexto(0,2) == "22") : naturezaSIOPS = "2.2.00.00.00.00"
      break
      case (naturezaReceita.subTexto(0,2) == "23") : naturezaSIOPS = "2.3.00.00.00.00"
      break
      case (naturezaReceita.subTexto(0,7) == "2418031") : naturezaSIOPS = "2.4.21.01.01.01"
      break
      case (naturezaReceita.subTexto(0,7) == "2418051") : naturezaSIOPS = "2.4.21.02.00.00"
      break
      case (naturezaReceita.subTexto(0,7) == "2418011") : naturezaSIOPS = "2.4.21.37.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "24180811") : naturezaSIOPS = "2.4.21.38.00.00"
      break
      case (naturezaReceita.subTexto(0,7) == "2418991") : naturezaSIOPS = "2.4.21.99.00.00"
      break
      case (naturezaReceita.subTexto(0,7) == "2428031") : naturezaSIOPS = "2.4.22.01.00.00"
      break
      case (naturezaReceita.subTexto(0,7) == "2428051") : naturezaSIOPS = "2.4.22.02.00.00"
      break
      case (naturezaReceita.subTexto(0,7) == "2428011") : naturezaSIOPS = "2.4.22.37.00.00"
      break
      case (naturezaReceita.subTexto(0,7) == "2428991") : naturezaSIOPS = "2.4.22.99.00.00"
      break
      case (naturezaReceita.subTexto(0,7) == "2438011") : naturezaSIOPS = "2.4.23.37.00.00"
      break
      case (naturezaReceita.subTexto(0,7) == "2438991") : naturezaSIOPS = "2.4.23.99.00.00"
      break
      case (naturezaReceita.subTexto(0,3) == "244") : naturezaSIOPS = "2.4.30.01.00.00"
      break
      case (naturezaReceita.subTexto(0,3) == "246") : naturezaSIOPS = "2.4.40.01.00.00"
      break
      case (naturezaReceita.subTexto(0,3) == "247")  : naturezaSIOPS = "2.4.50.01.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "24181011") : naturezaSIOPS = "2.4.71.01.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "24181021") : naturezaSIOPS = "2.4.71.02.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "24181051") : naturezaSIOPS = "2.4.71.03.99.00"
      break
      case (naturezaReceita.subTexto(0,8) in ["24181061","24181071","24181091"]) : naturezaSIOPS = "2.4.71.99.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "24281011") : naturezaSIOPS = "2.4.72.01.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "24281021") : naturezaSIOPS = "2.4.72.02.00.00"
      break
      case (naturezaReceita.subTexto(0,8) in ["24281051","24281051"]) : naturezaSIOPS = "2.4.72.03.00.00"
      break
      case (naturezaReceita.subTexto(0,8) in ["24281061","24281071","24281081","24281091"]) : naturezaSIOPS = "2.4.72.99.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "24381011") : naturezaSIOPS = "2.4.73.01.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "24381021") : naturezaSIOPS = "2.4.73.02.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "24381091") : naturezaSIOPS = "2.4.73.99.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "2448101") : naturezaSIOPS = "2.4.74.00.00.00"
      break
      case (naturezaReceita.subTexto(0,2) == "29")     : naturezaSIOPS = "2.5.00.00.00.00"
      break
      case (naturezaReceita.subTexto(0,6) == "711201")  : naturezaSIOPS = "7.1.12.01.00.00"
      break
      case (naturezaReceita.subTexto(0,4) == "7113") : naturezaSIOPS = "7.1.12.04.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "71180231") : naturezaSIOPS = "7.1.13.06.00.00"
      break
      case (naturezaReceita.subTexto(0,6) == "712117")  : naturezaSIOPS = "7.1.21.17.00.00"
      break
      case (naturezaReceita.subTexto(0,6) == "712120")  : naturezaSIOPS = "7.1.21.20.00.00"
      break
      case (naturezaReceita.subTexto(0,6) == "712122")  : naturezaSIOPS = "7.1.21.22.00.00"
      break
      case (naturezaReceita.subTexto(0,6) == "712129")  : naturezaSIOPS = "7.1.21.29.00.00"
      break
      case (naturezaReceita.subTexto(0,8) in ["72102901","72180311"]) : naturezaSIOPS = "7.2.10.29.01.00"
      break
      case (naturezaReceita.subTexto(0,8) == "72102902") : naturezaSIOPS = "7.2.10.29.02.00"
      break
      case (naturezaReceita.subTexto(0,8) == "72102903") : naturezaSIOPS = "7.2.10.29.03.00"
      break
      case (naturezaReceita.subTexto(0,8) == "72102904") : naturezaSIOPS = "7.2.10.29.04.00"
      break
      case (naturezaReceita.subTexto(0,8) == "72102905") : naturezaSIOPS = "7.2.10.29.05.00"
      break
      case (naturezaReceita.subTexto(0,8) == "72102906") : naturezaSIOPS = "7.2.10.29.06.00"
      break
      case (naturezaReceita.subTexto(0,8) == "72102907") : naturezaSIOPS = "7.2.10.29.07.00"
      break
      case (naturezaReceita.subTexto(0,8) == "72102908") : naturezaSIOPS = "7.2.10.29.08.00"
      break
      case (naturezaReceita.subTexto(0,8) == "72102909") : naturezaSIOPS = "7.2.10.29.09.00"
      break
      case (naturezaReceita.subTexto(0,8) == "72102910") : naturezaSIOPS = "7.2.10.29.10.00"
      break
      case (naturezaReceita.subTexto(0,8) == "72102911") : naturezaSIOPS = "7.2.10.29.11.00"
      break
      case (naturezaReceita.subTexto(0,8) == "72102912") : naturezaSIOPS = "7.2.10.29.12.00"
      break
      case (naturezaReceita.subTexto(0,8) == "72102913") : naturezaSIOPS = "7.2.10.29.13.00"
      break
      case (naturezaReceita.subTexto(0,8) == "72102915") : naturezaSIOPS = "7.2.10.29.15.00"
      break
      case (naturezaReceita.subTexto(0,8) == "72102916") : naturezaSIOPS = "7.2.10.29.16.00"
      break
      case (naturezaReceita.subTexto(0,8) == "72102916") : naturezaSIOPS = "7.2.10.29.17.00"
      break
      case (naturezaReceita.subTexto(0,8) == "72102917") : naturezaSIOPS = "7.2.10.29.18.00"
      break
      case (naturezaReceita.subTexto(0,8) == "72102919") : naturezaSIOPS = "7.2.10.29.19.00"
      break
      case (naturezaReceita.subTexto(0,8) == "72102999") : naturezaSIOPS = "7.2.10.29.99.00" 
      break
      case (naturezaReceita.subTexto(0,6) in ["721004","721801"])  : naturezaSIOPS = "7.2.10.29.99.00" 
      break
      case (naturezaReceita.subTexto(0,5) == "72103")   : naturezaSIOPS = "7.2.10.30.00.00"
      break
      case (naturezaReceita.subTexto(0,6) == "721099")  : naturezaSIOPS = "7.2.10.99.00.00"
      break
      case (naturezaReceita.subTexto(0,2) == "73")      : naturezaSIOPS = "7.3.00.00.00.00"
      break
      case (naturezaReceita.subTexto(0,6) == "733199")    : naturezaSIOPS = "7.9.31.99.00.00"
      break
      case (naturezaReceita.subTexto(0,2) == "75")      : naturezaSIOPS = "7.5.00.00.00.00"
      break
      case (naturezaReceita.subTexto(0,8) == "76300111") : naturezaSIOPS = "7.6.00.05.01.00"
      break
      case (naturezaReceita.subTexto(0,6) == "760099")  : naturezaSIOPS = "7.6.00.99.00.00"
      break
      case (naturezaReceita.subTexto(0,3) == "791")     : naturezaSIOPS = "7.9.10.00.00.00"
      break
      case (naturezaReceita.subTexto(0,3) == "792")     : naturezaSIOPS = "7.9.20.00.00.00"
      break
      case (naturezaReceita.subTexto(0,4) == "7931")  : naturezaSIOPS = "7.9.31.00.00.00"
      break
      case (naturezaReceita.subTexto(0,3) == "799")     : naturezaSIOPS = "7.9.90.00.00.00"
      break
      case (naturezaReceita.subTexto(0,1) == "8")       : naturezaSIOPS = "8.0.00.00.00.00"
      break
      default:
        naturezaSIOPS = "SEM NATUREZA CORRESPONDENTE"     
    }
  }senao{
    naturezaSIOPS = utilitarios.formatarCampo(mascaraNaturezaReceita, naturezaReceita);
    naturezaSIOPS = naturezaSIOPS.subTexto(0,14);
  }

    grupo = [
      naturezaSIOPS: naturezaSIOPS,
      numeroNaturezaReceita: bReceitas.receita.natureza.numero,
      descNaturezaReceita: bReceitas.receita.natureza.descricao     
    ];
    
    se(mapaReceitas[grupo]) {
      mapaReceitas[grupo] = [
        valorPrevisto: mapaReceitas[grupo].valorPrevisto + valorPrevisto,
        valorAtualizado: mapaReceitas[grupo].valorAtualizado + valorAtualizado,
        valorRealizado: mapaReceitas[grupo].valorRealizado + valorRealizado,        
        valorDeducao: mapaReceitas[grupo].valorDeducao + valorDeducao,
        valorDeducaoFundeb: mapaReceitas[grupo].valorDeducaoFundeb + valorDeducaoFundeb
      ];
    } senao {
      mapaReceitas[grupo] = [
        valorPrevisto: valorPrevisto,
        valorAtualizado: valorAtualizado,
        valorRealizado: valorRealizado,
        valorDeducao: valorDeducao,
        valorDeducaoFundeb: valorDeducaoFundeb
      ];    
    }
  }

mapaReceitas.each { k, v ->
  // Imprime os dados para fim de debug (gerenciador de scripts)
  
/* imprimir "MAPA >>" + k.naturezaSIOPS + ";" + k.numeroNaturezaReceita + ";" +    
    k.descNaturezaReceita + ";" +
    v.valorPrevisto + ";" +
    v.valorAtualizado + ";" +
    v.valorRealizado + ";" + 
    v.valorDeducao + ";" + 
    v.valorDeducaoFundeb;   */
  
  fonte.inserirLinha([
    naturezaSIOPS: k.naturezaSIOPS,
    numeroNaturezaReceita: k.numeroNaturezaReceita,
    descNaturezaReceita: k.descNaturezaReceita,
    valorPrevisto: v.valorPrevisto,
    valorAtualizado: v.valorAtualizado,
    valorRealizado: v.valorRealizado,
    valorDeducao: v.valorDeducao,
    valorDeducaoFundeb: v.valorDeducaoFundeb,
    descricaoTipoPeriodo: descricaoTipoPeriodo,
    listaAssinaturas: listaAssinaturas
  ]);
}
retornar fonte;