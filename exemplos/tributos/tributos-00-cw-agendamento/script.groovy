/**
Script que executará os outros scripts de integração com o CW;
Todo script deve ter um identificador e ser adicionado à função executarScripts para ser adicionado nesta execução;
Por compatibilização com a versão anterior, ainda é esperado um argumento de tempo de espera. Orienta-se que
o mesmo seja informado como zero e o script agendado a cada 30 minutos ou mais, conforme necessidade da entidade.

Ainda por compatilidade com a versão anterior, o serviço 21 ainda é possível de ser ativado por este script, mas
recomendamos que ele tenha um agendamento proprio diferente deste script.
*/

chaveControleExecucao = "tributos_00_cw_agendamento";
token = Execucao.atual.protocolo;

Cache.adicionar(chaveControleExecucao, token);

imprimir "Iniciando agendamentos (intervalo de ${parametros.tempoEsperaMinutos.valor} minutos) ignorando o serviço 21 ${parametros.ignorar21?.selecionado?.valor?.toString() == "S"}";

executarScripts();

def executarScripts() {
  imprimir "Executando script 32";
  Scripts.tributos_32_cw_guias_emissoes.executar();
  imprimir "Executando script 01";
  Scripts.tributos_01_cw_configuracoes.executar();
  imprimir "Executando script 02";
  Scripts.tributos_02_cw_motivos.executar();
  imprimir "Executando script 03";
  Scripts.tributos_03_cw_horarios.executar();
  imprimir "Executando script 04";
  Scripts.tributos_04_cw_bci.executar();
  imprimir "Executando script 05";
  Scripts.tributos_05_cw_bcls.executar();
  imprimir "Executando script 06";
  Scripts.tributos_06_cw_bces.executar();
  imprimir "Executando script 07";
  Scripts.tributos_07_cw_bcas.executar();
  imprimir "Executando script 10";
  Scripts.tributos_10_cw_receitas.executar();
  imprimir "Executando script 13";
  Scripts.tributos_13_cw_contribuintes.executar();
  imprimir "Executando script 14";
  Scripts.tributos_14_cw_imoveis.executar();
  imprimir "Executando script 15";
  Scripts.tributos_15_cw_economicos.executar();
  imprimir "Executando script 16";
  Scripts.tributos_16_cw_solicitacao_servicos.executar();
  imprimir "Executando script 18";
  Scripts.tributos_18_cw_itbis.executar();   
  if(parametros.ignorar21?.selecionado?.valor?.toString() != "S"){
    imprimir "Executando script 21";
    Scripts.tributos_21_cw_debitos.executar();
  }
  imprimir "Executando script 78";
  Scripts.tributos_78_cw_atos.executar();
  imprimir "Executando script 22";
  Scripts.tributos_22_cw_dividas.executar();
  imprimir "Executando script 24";
  Scripts.tributos_24_cw_parcelamentos.executar();
  imprimir "Executando script 28";
  Scripts.tributos_28_cw_secoes.executar();
  imprimir "Executando script 29";
  Scripts.tributos_29_cw_moedas.executar();
  imprimir "Executando script 44";
  Scripts.tributos_44_cw_indexadores.executar();
  imprimir "Executando script 65";
  Scripts.tributos_65_cw_feriados.executar();
  imprimir "Executando script 76";
  Scripts.tributos_76_cw_parcelas.executar();
  imprimir "Executando script 85";
  Scripts.tributos_85_cw_prepostos.executar();
  imprimir "Executando script 86";
  Scripts.tributos_86_cw_contadores.executar();
  
  se (parametros.tempoEsperaMinutos.valor > 0 && parametros.ignorar21?.selecionado?.valor?.toString() != "S") {
    imprimir "Aguardando tempo de espera (intervalo de ${parametros.tempoEsperaMinutos.valor} minutos)";
    aguardar(parametros.tempoEsperaMinutos.valor);
    
    se(Cache.recuperar(chaveControleExecucao, "") == token) {
      imprimir "Reiniciando execuções";
      executarScripts();
    } senao {
      imprimir "Interrompendo execução";
    }
  } senao {
    imprimir "Execução finalizada com sucesso";
  }
}

/**
O tempo máximo de espera permitido por comando esperar é de 60 segundos.
*/
def aguardar(minutos) {
  imprimir "Aguardando ${minutos} minutos";
  percorrer(ate: minutos) {
    esperar 1.minuto;
  }
}
