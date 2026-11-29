// parâmetros
idEntidade = "" + parametros.idEntidade + ""
dataHora = "" + parametros.dataHoraControleEnvio + ""
data =  "" + parametros.dataPrimeiroEnvio + ""

// cria o arquivo do transparencia zip e txt
ano = Caracteres.esquerda(dataHora,4);
nomeArquivoZip = "flytransparencia_entid_"+idEntidade+"_ano_"+ano+".zip";
nomeArquivoTxt = "flytransparencia_entid_"+idEntidade+"_ano_"+ano+".txt"
arquivo = Arquivo.novo(nomeArquivoZip, 'zip')
arquivoTransparencia = Arquivo.novo(nomeArquivoTxt, 'txt', [encoding: 'iso-8859-1' ]);
def params = [dataHoraControleEnvio: dataHora, idEntidade: idEntidade, dataPrimeiroEnvio: data]


// função interna do Script que escreve no arquivo os resultados 
escreverConteudo = {
  arquivo -> percorrer(enquanto: {arquivo.contemProximaLinha()}) {
  	arquivoTransparencia.escrever(arquivo.lerLinha().substituir("—","-"));
    arquivoTransparencia.novaLinha();
  }
};


//Dados_parametros
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.parametros.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.parametros.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

//Orgão  
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.orgao.executar(params).valor, 'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.orgao.executar(params).valor, 'txt', [encoding: 'iso-8859-1']));
//Unidade
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.unidades.executar(params).valor, 'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.unidades.executar(params).valor, 'txt', [encoding: 'iso-8859-1']));
//Funções
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.funcoes.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.funcoes.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.funcoes.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
//SubFunção
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.subs.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.subs.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.subs.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
//Programas
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.programas.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.programas.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.programas.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
//Elementos
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.elementos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.elementos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.elementos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
//Rubricas
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.rubricas.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.rubricas.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.rubricas.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
//Unidade de Medida
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.unidades_medida.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.unidades_medida.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.unidades_medida.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
//Contratos
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.contratos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.contratos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.contratos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
//Convenios
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.convenio.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.convenio.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.convenio.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
//Recursos
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.recursos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.recursos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.recursos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
//Especificação TCE
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.especificacao_tce.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.recursos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.especificacao_tce.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
//Credores
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.credor.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.credor.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.credor.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

//Dados Contas
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.contas.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.contas.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.contas.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

/*
* Antigas chamadas
*/

// //Dados de Orgão
// escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.movimento.orgao.executar(params_e_arquivo).valor,'txt', [encoding: 'iso-8859-1']));
// //Dados de Unidade
// escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.movimento.unidade.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
// //Dados de Função
// escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.movimento.funcoes.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
// //Dados de Programa
// escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.movimento.programas.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
// //Dados de Projeto Atividade
// escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.projeto_atividade.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
// //Dados de Elemento
// escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.movimento.elemento.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

/*
* Novas chamadas
*/

def arquivo_params_zip = Scripts.ctb.transp.fly.movimentacao.despesa.natureza.executar(params).valor
def params_e_arquivo = [dataHoraControleEnvio: dataHora, idEntidade: idEntidade, dataPrimeiroEnvio: data , arquivoConsolida : arquivo_params_zip]

//Dados de Orgão
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transp.fly.dados.movimento.orgao.novo.executar(params_e_arquivo).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transp.fly.dados.movimento.orgao.novo.executar(params_e_arquivo).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transp.fly.dados.movimento.orgao.novo.executar(params_e_arquivo).valor,'txt', [encoding: 'iso-8859-1']));
//Dados de Unidade
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transp.fly.dados.movimento.unidade.novo.executar(params_e_arquivo).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transp.fly.dados.movimento.unidade.novo.executar(params_e_arquivo).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transp.fly.dados.movimento.unidade.novo.executar(params_e_arquivo).valor,'txt', [encoding: 'iso-8859-1']));
//Dados de Função
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transp.fly.dados.movimento.funcoes.novo.executar(params_e_arquivo).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transp.fly.dados.movimento.funcoes.novo.executar(params_e_arquivo).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transp.fly.dados.movimento.funcoes.novo.executar(params_e_arquivo).valor,'txt', [encoding: 'iso-8859-1']));
//Dados de Programa
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transp.fly.dados.movimento.programas.novo.executar(params_e_arquivo).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transp.fly.dados.movimento.programas.novo.executar(params_e_arquivo).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transp.fly.dados.movimento.programas.novo.executar(params_e_arquivo).valor,'txt', [encoding: 'iso-8859-1']));
//Dados de Projeto Atividade
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transp.fly.dados.projeto_atividade.novo.executar(params_e_arquivo).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transp.fly.dados.projeto_atividade.novo.executar(params_e_arquivo).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transp.fly.dados.projeto_atividade.novo.executar(params_e_arquivo).valor,'txt', [encoding: 'iso-8859-1']));
//Dados de Elemento
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transp.fly.dados.movimento.elemento.novo.executar(params_e_arquivo).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transp.fly.dados.movimento.elemento.novo.executar(params_e_arquivo).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transp.fly.dados.movimento.elemento.novo.executar(params_e_arquivo).valor,'txt', [encoding: 'iso-8859-1']));


//Dados de Despesa
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.despesas.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.despesas.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.despesas.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
//Dados de Suplementação
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.suplementacao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.suplementacao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.suplementacao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
//Dados de Empenho
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.empenho.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.empenho.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.empenho.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
//Dados_Liquidacao
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.liquidacoes.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.liquidacoes.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.liquidacoes.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
//Dados_Pagamento
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.pagamento.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.pagamento.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.pagamento.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

//Dados Arrecadações
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.movimento.arrecadacao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.movimento.arrecadacao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.movimento.arrecadacao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
//Dados_receita_diario
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.receita_diario.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.receita_diario.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.receita_diario.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
// Dados Arrecadações Diário
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.arrecadacoes.diario.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.arrecadacoes.diario.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.arrecadacoes.diario.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
//Dados Anulacoes Arrecadações
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anulacao_arrecadacao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anulacao_arrecadacao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anulacao_arrecadacao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

//Dados_anl_empenhos
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl_de_empenhos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl_de_empenhos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl_de_empenhos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
//Dados_Anl_Liquidacoes
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl_de_liquidacoes.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl_de_liquidacoes.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl_de_liquidacoes.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

//Dados_Prestacoes_Cartao
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.prestacao.cartao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.prestacao.cartao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.prestacao.cartao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

//Anulação de Pagamentos de Cartão
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl_de_pgtos_cartao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl_de_pgtos_cartao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl_de_pgtos_cartao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
//Dados_Pgtos_Cartao
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.pagamento_cartao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.pagamento_cartao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.pagamento_cartao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
//Dados_receitas_lancadas
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.receitas_lancadas.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.receitas_lancadas.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.receitas_lancadas.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
//Dados_anl_receitas_lancadas
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl_receitas_lancadas.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl_receitas_lancadas.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl_receitas_lancadas.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
//Pagamento Diária
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.pagamento_diaria.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.pagamento_diaria.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.pagamento_diaria.executar(params).valor,'txt', [encoding: 'iso-8859-1']));
//Anulação de Pagamentos de Diária
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl_de_pgtos_diaria.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl_de_pgtos_diaria.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl_de_pgtos_diaria.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

//Anulação de Pagamentos 
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl_de_pgtos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl_de_pgtos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl_de_pgtos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

//Retenções
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.retencao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.retencao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.retencao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

//Dados de Prestacao de Contas de Convênio
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.prestacao_convenio.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.prestacao_convenio.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.prestacao_convenio.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

//Dados comprovantes cartão suprimento
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.comprov.cartao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.comprov.cartao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.comprov.cartao.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

//Dados documentos fiscais
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.documentos.fiscais.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.documentos.fiscais.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.documentos.fiscais.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

//Dados de transferências
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.transferencia.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.transferencia.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.transferencia.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

/********************************************************************************/
/** Novos arquivos referente a Restos a Pagar **/
/********************************************************************************/
  
//Empenhos Anteriores
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.empenhos.ant.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.empenhos.ant.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.empenhos.ant.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

//Restos a pagar
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.restos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.restos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.restos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

//Anulação de Restos a pagar
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl.restos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl.restos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl.restos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

//Liquidação de Empenhos Anteriores
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.liquidacoes.anteriores.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.liquidacoes.anteriores.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.liquidacoes.anteriores.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

//Anulação de Liquidações Anteriores
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl.liq.ant.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl.liq.ant.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.anl.liq.ant.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

//Cancelamento de Restos
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.canc.restos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.canc.restos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.canc.restos.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

//Retenção Liquidação Anterior
imprimir "escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.retencao_liq_ant.executar(params).valor,'txt', [encoding: 'iso-8859-1']));escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.retencao_liq_ant.executar(params).valor,'txt', [encoding: 'iso-8859-1']));"
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.retencao_liq_ant.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

// GERA O ARQUIVO PARA O TRANSPARENCIA
arquivo.adicionar(arquivoTransparencia);
Resultado.arquivo(arquivo);
retornar arquivo