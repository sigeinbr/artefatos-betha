utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()
def configuracoesUtil = importar 'bth.contabil.utilitarios.config.contabeis2026'

// Gera a definição da fonte de dados dinâmica
esquema = [
  entidadeId: Esquema.inteiro,
  entidadeNome: Esquema.caracter,
  mes : Esquema.inteiro,
  valorRealizadoReceita: Esquema.numero,
  valorRealizadoReceita: Esquema.numero,
  valorRealizadoDespesa: Esquema.numero,
  valorOrcamentario: Esquema.numero,
  tipo_ds_orcamentario: Esquema.caracter,
  valorAcumuladoOrcamentario:  Esquema.numero,
  tipo_ds_acumuladoOrcamentario: Esquema.caracter,
  valorAtivoFinanceiro: Esquema.numero,
  valorPassivoFinanceiro: Esquema.numero,
  deficitSuperavitFinanceiro: Esquema.numero,
  tipo_ds_financeiro: Esquema.caracter,
  siaficIdentificacao: Esquema.caracter,  
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                    cpf: Esquema.caracter,
                                    funcao: Esquema.caracter,
                                    complemento: Esquema.caracter ])
];

fonte = Dados.dinamico.v2.novo(esquema)

/*------PARAMETROS E VARIAVEIS------*/
// Organiza os parâmetros recebidos;
p_exercicio       =  parametros.p_exercicio.valor;
p_consolidado     = parametros.p_consolidado.selecionado.valor;
p_entidadeId      = parametros.p_entidadeId.valor?:nulo;
p_periodo_final   = parametros.p_periodo_final.selecionado?.valor?:nulo;
p_periodo_final   = Numeros.numero(p_periodo_final);
p_situacaoDespesa = parametros.p_situacaoDespesa.selecionado.valor?:"EMPENHADAS";
p_recurso         = parametros.p_recurso.valor?:nulo;
p_assinantes = parametros.p_assinantes?.valor?:nulo;

//Criar regra para alimentar lista de entidade, e posteriormente aplicá-la como filtro.
listEntidades = [];
if(p_entidadeId != nulo){
  listEntidades = p_entidadeId.split(",");
}else{
  listEntidades = Dados.contabilidade.v1.entidades.busca(campos : "id").collect{ it.id };
    }

// Configura as variáveis advindas de parâmetros de seleção múltipla
se(p_entidadeId) {
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor(""); }

se(p_recurso) {
  p_recurso= ("" + p_recurso).expressao(~/[\[\]]/).substituirPor(""); }

// Lógica para calcular a vigência do período
se(p_periodo_final) {
  mesInicio = 1;
  mesFim  = p_periodo_final;
}

despesasEmpenhadas = false;
se(p_situacaoDespesa) {
  se (p_situacaoDespesa == "EMPENHADAS"){despesasEmpenhadas = true}
}

def mapConfigSTN = utilitarios.configRecursosSTN(p_exercicio);

// Declaração de demais variáveis utilizadas na lógica
mapaComportamento = [:];

//CRIANDO O MAPA
percorrer(ate:12){
  mesMov = (""+indice);
  chaveMapa = [mes: mesMov]; 
  
  se(!mapaComportamento[chaveMapa]){
    mapaComportamento[chaveMapa] = [
      valorRealizadoReceita: 0.00,
      valorRealizadoDespesa: 0.00,
      valorAtivoFinanceiro: 0.00,
      valorPassivoFinanceiro: 0.00
    ];
  }
}
/*------FIM PARAMETROS E VARIAVEIS------*/

/*FONTE DOS ASSINANTES*/
// LISTA ASSINATURAS
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(p_assinantes)


/*----------BUSCA EXERCICIO IMPLANTAÇÃO---------------*/
exercicioImplantacao = p_exercicio
/*if(p_consolidado == 'S'){
fonteDados = Dados.contabilidade.v1.entidades.busca(campos : "id").collect{it.id};
}else{
fonteDados = [p_entidadeId];
}*/

for(entidades in listEntidades) {
  
  Dados.tesouraria.v1.parametroImplantacaoTesouraria.busca(campos: "dataImplantacao", criterio: "entidade.id in ($entidades)").each{ parametroImp ->
    if(Datas.ano(parametroImp.dataImplantacao) < exercicioImplantacao){
      exercicioImplantacao = Datas.ano(parametroImp.dataImplantacao)
    }
  }
  
}

/*------FIM EXERCICIO IMPLANTAÇÃO------*/

/*----------BUSCA SALDOS INICIAIS---------------*/

//Inicialização das variaveis
if(mesFim != 12){
  diaFinal = (Datas.data(p_exercicio,(mesFim+1),1) - 1.dia)
}else{
  diaFinal = Datas.data(p_exercicio,mesFim,31)
}
diaFinal = diaFinal.formatar('yyyy-MM-dd')

// buscando as configurações dos contas correntes
def contasCorrentesLotes = configuracoesUtil.getConfiguracoesContabeis();

//Busca ano implantação
fonteAnoSaldoInicialBancario = Dados.contabilidade.v1.operacoesBancarias.saldosIniciaisBancarios;
anoSaldoInicialBancario = p_exercicio;

// fonte "Saldos Iniciais Bancários"
fonteSaldoInicialBancario = Dados.contabilidade.v1.operacoesBancarias.saldosIniciaisBancarios;
camposSaldoBancario = "operacaoBancaria.id, operacaoBancaria.exercicio.ano, operacaoBancaria.valor";
criterioSaldoBancario = "(operacaoBancaria.exercicio.ano >= $exercicioImplantacao and operacaoBancaria.exercicio.ano < $p_exercicio or (operacaoBancaria.exercicio.ano = $p_exercicio and operacaoBancaria.data <= $diaFinal))";
se(p_entidadeId) {
  criterioSaldoBancario += " and operacaoBancaria.entidade.id in ($p_entidadeId)"; }

idsOperacoesBancarias = [];
percorrer(fonteSaldoInicialBancario.busca(campos: camposSaldoBancario, criterio: criterioSaldoBancario)){ saldoInicialBancario ->
  
  // Busca ids das Operações bancarias dos saldos iniciais bancarios
  idsOperacoesBancarias << saldoInicialBancario.operacaoBancaria.id;
} // fim percorrer fonte


dataIni = Datas.data(p_exercicio,mesInicio,01)
dataIni = dataIni.formatar('yyyy-MM-dd')

//CONFIGURAÇÕES DO EXERCÍCIO 
configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);

idConfiguracaoRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
  idConfigRecurso = idConfiguracaoRecurso["id"];

listNumeroRecurso = [];
if(p_recurso){
  criteriosRecurso = " id in ($p_recurso)";
  criteriosRecurso += " and configuracao.id = $idConfigRecurso"
  
  Dados.contabilidade.v1.recursos.busca(criterio: criteriosRecurso, campos: "numero").each{ itemRecursos ->
    listNumeroRecurso << itemRecursos.numero      
  }
}    
// ATIVO/PASSIVO FINANCEIRO
for(entidades in listEntidades){
  
  p_configPlanoContas = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id =" +entidades+ " and exercicio.ano = " + p_exercicio, campos: "configuracao.id", primeiro: true).configuracao?.id?:0; 
  
  se(p_recurso){    
    def newMapBalVerificacao = [:]
    fonteBalanceteDinamico = Dados.contabilidade.v1.balanceteDinamicoContaCorrente;
    camposBalanceteDinamico = "conta(id, mascara, mascaraFormatada, nivel), contasCorrentes(contaCorrente(descricao, componentes(posicao, propriedade, valor), lote),saldoAtual, saldoAnterior, totalDebito, totalCredito)";
    criterioBalanceteDinamico = "((conta.mascara like '1*') or (conta.mascara like '2*') or (conta.mascara like '6311*') or (conta.mascara like '63171*') or (conta.mascara like '622130*')) and componentes.propriedade = 'Núm. recurso'";
    
    for(mes in 1..mesFim) {
      
      paramsBalanceteDinamico = [ exercicio: p_exercicio,
                                 entidadeId: entidades,
                                 configuracaoPlanoContasId: p_configPlanoContas,                              
                                 dataInicial: "$p_exercicio-${String.format("%02d",mes)}-01",
                                 dataFinal: utilitarios.ultimoDiaMes(mes,p_exercicio).formatar('yyyy-MM-dd') ]
      
      dadosBalanceteDinamico = fonteBalanceteDinamico.busca(campos: camposBalanceteDinamico,
                                                            criterio: criterioBalanceteDinamico,
                                                            ordenacao: "conta.mascara asc",
                                                            parametros: paramsBalanceteDinamico)
      
      dadosBalanceteDinamico.each{ itemBalanceteDinamicoContaCorrente ->
        
        grupo = [
          mes: ""+mes
        ];
        
        for(ccContaCorrente in itemBalanceteDinamicoContaCorrente.contasCorrentes){
          if(itemBalanceteDinamicoContaCorrente.conta.mascara.subTexto(0,1) == "1" && ccContaCorrente.contaCorrente.lote in ['Gerencial','SIM-AM'] && ccContaCorrente.contaCorrente.descricao == 'Destinação de recurso'){
            if(ccContaCorrente.contaCorrente.componentes.valor[0] in listNumeroRecurso){ 
              if(mapaComportamento[grupo]) {
                mapaComportamento[grupo] << [
                  valorAtivoFinanceiro: mapaComportamento[grupo].valorAtivoFinanceiro + Numeros.arredonda((ccContaCorrente.saldoAtual),2)
                ];
              }else{
                mapaComportamento[grupo] = [
                  valorAtivoFinanceiro: Numeros.arredonda((ccContaCorrente.saldoAtual),2)
                ];
              }
            }
          }
          
          if(itemBalanceteDinamicoContaCorrente.conta.mascara.subTexto(0,2) in ["21","22"] && ccContaCorrente.contaCorrente.lote in ['Gerencial','SIM-AM'] && ccContaCorrente.contaCorrente.descricao == 'Destinação de recurso'){
            if(ccContaCorrente.contaCorrente.componentes.valor[0] in listNumeroRecurso){ 
              if(mapaComportamento[grupo]) {
                mapaComportamento[grupo] << [
                  valorPassivoFinanceiro: (mapaComportamento[grupo].valorPassivoFinanceiro + Numeros.arredonda((ccContaCorrente.saldoAtual),2) *-1)
                ];
              }else{
                mapaComportamento[grupo] = [
                  valorPassivoFinanceiro: (Numeros.arredonda((ccContaCorrente.saldoAtual),2) *-1)
                ];
              }
            }
          }
          
          if((itemBalanceteDinamicoContaCorrente.conta.mascara.subTexto(0,4) in ["6311"] && itemBalanceteDinamicoContaCorrente.conta.nivel == 4) ||
             (itemBalanceteDinamicoContaCorrente.conta.mascara.subTexto(0,5) in ["63171"] && itemBalanceteDinamicoContaCorrente.conta.nivel == 5) ||
             (itemBalanceteDinamicoContaCorrente.conta.mascara.subTexto(0,7) in ["6221301","6221305"] && itemBalanceteDinamicoContaCorrente.conta.nivel == 6) && ccContaCorrente.contaCorrente.lote in ['Gerencial','SIM-AM'] && ccContaCorrente.contaCorrente.descricao == 'Destinação de recurso'){
            if(ccContaCorrente.contaCorrente.componentes.valor[0] in listNumeroRecurso){ 
              if(mes == 1){
                saldoAtual = (ccContaCorrente.saldoAtual*-1)
              }else{
                saldoAtual = ((ccContaCorrente.saldoAtual*-1) - (ccContaCorrente.saldoAnterior*-1))
              }
              
              if(mapaComportamento[grupo]) {
                mapaComportamento[grupo] << [
                  valorPassivoFinanceiro: mapaComportamento[grupo].valorPassivoFinanceiro + Numeros.arredonda(saldoAtual,2)
                ];
              }else{
                mapaComportamento[grupo] = [
                  valorPassivoFinanceiro: Numeros.arredonda(saldoAtual,2)
                ];
              }
            }
          }          
        } 
      }	
    }
  }senao{    
    fonteBalancete = Dados.contabilidade.v1.balanceteMensalContaCorrente;
    camposBalancete = "conta(mascara),mes,valorDebito,valorCredito,contaCorrente(componentes(posicao,propriedade,valor),descricao)";
    criterioBalancete = "(((conta.mascara like '1*') or (conta.mascara like '2*') or (conta.mascara like '82111*')) and data >= $dataIni and data <= $diaFinal) and descricao = 'Indicador de superávit financeiro'";
    
    paramsBalancete = [exercicio: p_exercicio, entidadeId: entidades, configuracaoPlanoContasId: p_configPlanoContas]
    
    dadosBalancete = fonteBalancete.busca(campos: camposBalancete,
                                          criterio: criterioBalancete,
                                          ordenacao: "conta.mascara asc",
                                          parametros: paramsBalancete)
    
    dadosBalancete.each{ itemBalanceteMensalContaCorrente ->
      
      atributoContaCorrente = itemBalanceteMensalContaCorrente.contaCorrente.componentes.propriedade;
      atributoContaCorrente = (""+atributoContaCorrente).substituir("[","").substituir("]","");
      valorComponenteContaCorrente  = itemBalanceteMensalContaCorrente.contaCorrente.componentes.valor;
      valorComponenteContaCorrente  = (""+valorComponenteContaCorrente).substituir("[","").substituir("]","");  
      descricaoContaCorrente  = itemBalanceteMensalContaCorrente.contaCorrente.descricao;
      
      grupo = [
        mes: ""+itemBalanceteMensalContaCorrente.mes
      ];
      
      if(itemBalanceteMensalContaCorrente.conta.mascara.subTexto(0,1) == "1" && atributoContaCorrente == "Atributo" && descricaoContaCorrente == "Indicador de superávit financeiro" && valorComponenteContaCorrente == "F"){
        se(mapaComportamento[grupo]) {          
          mapaComportamento[grupo] << [
            valorAtivoFinanceiro: mapaComportamento[grupo].valorAtivoFinanceiro + Numeros.arredonda((itemBalanceteMensalContaCorrente.valorDebito - itemBalanceteMensalContaCorrente.valorCredito),2)
          ];
        }senao{
          mapaComportamento[grupo] = [
            valorAtivoFinanceiro: Numeros.arredonda((itemBalanceteMensalContaCorrente.valorDebito - itemBalanceteMensalContaCorrente.valorCredito),2)
          ];
        }
      }
      
      //? @CON-131095: Alterada a regra da coluna Passivo Financeiro, para que busque a partir do salds de contas, conforme é feito para o Ativo Financeiro.
      if(itemBalanceteMensalContaCorrente.conta.mascara.subTexto(0,2) in ["21","22"] && atributoContaCorrente == "Atributo" && descricaoContaCorrente == "Indicador de superávit financeiro" && valorComponenteContaCorrente == "F"){
        se(mapaComportamento[grupo]) {
          mapaComportamento[grupo] << [
            valorPassivoFinanceiro: mapaComportamento[grupo].valorPassivoFinanceiro + Numeros.arredonda((itemBalanceteMensalContaCorrente.valorCredito - itemBalanceteMensalContaCorrente.valorDebito),2)
          ];
        }senao{
          mapaComportamento[grupo] = [
            valorPassivoFinanceiro: Numeros.arredonda((itemBalanceteMensalContaCorrente.valorCredito - itemBalanceteMensalContaCorrente.valorDebito),2)
          ];
        }
      }       
    }
  }
  
  se(!p_recurso){
    fonteBalancete = Dados.contabilidade.v1.balanceteDinamico;
    camposBalancete = "contasSuperiores(id,mascara,descricao,nivel), conta(id,tipo,nivel,descricao,mascara,mascaraReduzidaFormatada), saldoAnterior, totalDebito, totalCredito, saldoAtual";
    criterioDinamicos = "conta.mascara like '6311*' or conta.mascara like '63171*' or conta.mascara like '622130*'"
    
    for(mes in 1..mesFim) {
      
      paramsBalancete = [ exercicio: p_exercicio,
                         entidadeId: entidades,
                         configuracaoPlanoContasId: p_configPlanoContas,
                         dataInicial: "$p_exercicio-${String.format("%02d",mes)}-01",
                         dataFinal: utilitarios.ultimoDiaMes(mes,p_exercicio).formatar('yyyy-MM-dd') ]
      
      dadosBalancete = fonteBalancete.busca(campos: camposBalancete,
                                            criterio: criterioDinamicos,
                                            ordenacao: "conta.mascara asc",
                                            parametros: paramsBalancete);
      
      dadosBalancete.each{ itBD ->
        
        grupo = [
          mes: ""+mes
        ];
        
        if(mes == 1){
          saldoAtual = (itBD.saldoAtual*-1)
        }else{
          saldoAtual = ((itBD.saldoAtual*-1) - (itBD.saldoAnterior*-1))
        }
        
        
        if((itBD.conta.mascara.take(4) in ["6311"] && itBD.conta.nivel == 4) ||
           (itBD.conta.mascara.take(5) in ["63171"] && itBD.conta.nivel == 5) ||
           (itBD.conta.mascara.take(7) in ["6221301","6221305"] && itBD.conta.nivel == 6)) {
          if(mapaComportamento[grupo]) {
            mapaComportamento[grupo] << [
              valorPassivoFinanceiro: mapaComportamento[grupo].valorPassivoFinanceiro + Numeros.arredonda(saldoAtual,2)
            ];
          }else{
            mapaComportamento[grupo] = [
              valorPassivoFinanceiro: Numeros.arredonda(saldoAtual,2)
            ];
          }
        }
        
      }
    }
  }  
}

// FIM - ATIVO/PASSIVO FINANCEIRO


/*----------FONTE RECEITAS----------*/

camposReceitas = "valorRealizado, mes, entidade(id, nome)";
ordenacaoReceitas = "mes asc";

for(entidades in listEntidades){
  criteriosReceitas = "exercicio.ano = $p_exercicio" + " and mes <= $mesFim and entidade.id in ($entidades)"
  
  se(p_recurso) {
    criteriosReceitas += " and recurso.id in ($p_recurso)";
  }
  
  bReceitas = Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita.busca(criterio: criteriosReceitas, campos: camposReceitas, ordenacao: ordenacaoReceitas);
  
  percorrer(bReceitas) { bReceitas ->
    entidadeId      = bReceitas.entidade.id?:"";
    entidadeNome      = bReceitas.entidade.nome?:"";
    mes           = bReceitas.mes?:"";
    valorRealizadoReceita    = bReceitas.valorRealizado?:0.0;
    
    grupo = [
      mes: ""+mes
    ];
    
    se(mapaComportamento[grupo]) {
      mapaComportamento[grupo] << [
        entidadeId: entidadeId,
        entidadeNome: entidadeNome,
        valorRealizadoReceita: mapaComportamento[grupo].valorRealizadoReceita + valorRealizadoReceita
      ];
    }senao{
      mapaComportamento[grupo] = [
        entidadeId: entidadeId,
        entidadeNome: entidadeNome,
        valorRealizadoReceita: valorRealizadoReceita
      ];
    }
  }
}
/*----------FIM FONTE RECEITAS----------*/

/*----------FONTE DESPESAS----------*/

camposDespesas = "valorEmpenhado, valorLiquidado, mes, entidade(id, nome)";

ordenacaoDespesas = "mes asc";

for(entidades in listEntidades){
  
  criteriosDespesas = "exercicio.ano = $p_exercicio" + " and mes <= $mesFim and entidade.id in ($entidades)"
  
  se(p_recurso) {
    criteriosDespesas += " and recurso.id in ($p_recurso)";
  }
  
  bDespesas = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa.busca(criterio: criteriosDespesas, campos: camposDespesas, ordenacao: ordenacaoDespesas);
  
  percorrer(bDespesas) { bDespesas ->
    entidadeId            = bDespesas.entidade.id?:"";
    entidadeNome          = bDespesas.entidade.nome?:"";
    mes                   = bDespesas.mes?:"";
    valorRealizadoDespesa = despesasEmpenhadas ? (bDespesas.valorEmpenhado?:0.0) : (bDespesas.valorLiquidado?:0.0);
      
      grupo = [
        mes: ""+mes
      ];
    
    se(mapaComportamento[grupo]) {
      mapaComportamento[grupo] << [
        valorRealizadoDespesa: mapaComportamento[grupo].valorRealizadoDespesa + valorRealizadoDespesa
      ];
    }senao{
      mapaComportamento[grupo] = [
        valorRealizadoDespesa: valorRealizadoDespesa
      ];
    }
  }
}
/*----------FIM FONTE DESPESAS----------*/


acumuladoRecOrcamentario = 0.0;
acumuladoDespOrcamentario = 0.0;
acumuladoAtivoFin = 0.0;
acumuladoPassivoFin = 0.0;

mapaComportamento.each { k, v ->
  valorOrcamentario = v.valorRealizadoReceita - v.valorRealizadoDespesa;
  acumuladoRecOrcamentario = acumuladoRecOrcamentario + v.valorRealizadoReceita;
  acumuladoDespOrcamentario = acumuladoDespOrcamentario + v.valorRealizadoDespesa;
  valorAcumuladoOrcamentario = acumuladoRecOrcamentario - acumuladoDespOrcamentario;
  
  if(k.mes == "1"){
    acumuladoAtivoFin = acumuladoAtivoFin + v.valorAtivoFinanceiro;
    acumuladoPassivoFin = acumuladoPassivoFin + v.valorPassivoFinanceiro;
  }else{
    acumuladoAtivoFin = acumuladoAtivoFin + v.valorAtivoFinanceiro;
    acumuladoPassivoFin = acumuladoPassivoFin + v.valorPassivoFinanceiro;
  }
  
  acumuladoDeficitSuperavitFinanceiro = acumuladoAtivoFin - acumuladoPassivoFin;
  
  fonte.inserirLinha([
    mes: k.mes,    
    entidadeId: v.entidadeId,
    entidadeNome: v.entidadeNome,
    valorRealizadoReceita: v.valorRealizadoReceita,
    valorRealizadoDespesa: v.valorRealizadoDespesa,
    valorOrcamentario: Math.abs(valorOrcamentario),
    tipo_ds_orcamentario: ((valorOrcamentario >= 0) ? "S" : "D"),
    valorAcumuladoOrcamentario: Math.abs(valorAcumuladoOrcamentario),
    tipo_ds_acumuladoOrcamentario: ((valorAcumuladoOrcamentario >= 0) ? "S" : "D"),
    valorAtivoFinanceiro: (!p_recurso ? acumuladoAtivoFin : v.valorAtivoFinanceiro),
    valorPassivoFinanceiro: (!p_recurso ? acumuladoPassivoFin : v.valorPassivoFinanceiro),
    deficitSuperavitFinanceiro: Math.abs(acumuladoDeficitSuperavitFinanceiro),
    tipo_ds_financeiro: ((acumuladoDeficitSuperavitFinanceiro >= 0) ? "S" : "D"),
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao
  ]);
}

retornar fonte;