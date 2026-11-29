dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio
entidade = "" + parametros.idEntidade
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio 
ano = Caracteres.esquerda(dataPrimeiroEnvio,4);



//------------------------------------------------
//Busca a configuração do transparência
//------------------------------------------------
fieldsCfgTransparencia = "entidade.id, entidade.cnpj, entidade.nome, dataHoraUltimoEnvio, emailRetorno, chaveAcesso, cnpj, dataPrimeiroEnvioCloud"
filtroCfgTransparencia = "entidade.id = " + entidade + ""
def dataPrimeiroEnvioFonte = Dados.contabilidade.v1.parametroTransparencia.busca(criterio: filtroCfgTransparencia, campos: fieldsCfgTransparencia,primeiro:true)?.dataPrimeiroEnvioCloud.formatar('yyyy-MM-dd')?:ano
ano = Numeros.numero(Caracteres.esquerda(dataPrimeiroEnvioFonte,4))


fields = "entidade,exercicio,conta.id,conta.mascara,identificacao,tipo,data,valor";
filtro = "entidade.id = $entidade and data >= $dataPrimeiroEnvio and "+
  "(conta.mascara like '1135*' or conta.mascara like '1138*' or conta.mascara like '2188*')";

arquivo = Arquivo.novo('dados_retencao_lanc.txt', 'txt', [encoding: 'iso-8859-1' ]);
arquivo.escrever("/");
arquivo.novaLinha();
arquivo.escrever('dados_lancamento_retencao');
arquivo.novaLinha();
arquivo.escrever('Exercicio;Lançamento;Conta;LancInicial;TipoLançamento;Valor;DataLancamento;Credor;Processo;DataControle;Operacao;');
arquivo.novaLinha();

consultaParametros = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id ="+ entidade + " and exercicio.ano >= " + ano, 
                                                                        campos: "configuracao.id,exercicio.ano",ordenacao:"exercicio.ano" );
mapaDados = [:];

configPlanoConta = "";
contaLanc = 0;
percorrer(consultaParametros) { itemParametro -> 
  //imprimir("--->>> "+itemParametro);
  configPlanoConta = itemParametro.configuracao.id
  anoParametro = itemParametro.exercicio.ano
  registrosContabeis = Dados.contabilidade.v1.registroContabil;
  registros = registrosContabeis.busca(parametros: [exercicio: anoParametro, entidadeId: entidade, configuracaoPlanoContasId: configPlanoConta], criterio: filtro, campos: fields)
  
  percorrer(registros){itemLanc ->
    //imprimir("   "+itemLanc);
    identific = "";
    se (itemLanc.identificacao == "I"){
      identific = "*";
    }
    chave = [
      ano: anoParametro,
      conta: itemLanc.conta.id+1000000,
      lancInicial: identific,
      tipoLancamento: itemLanc.tipo,
      data: item.data.formatar('yyyy-MM-01')
    ];
    //imprimir chave;
    se(!mapaDados[chave]) {
      mapaDados[chave] = [
        valor: 0
      ]
    }
    wValor = mapaDados[chave].valor + Numeros.arredonda(item.valor ,2);
    mapaDados[chave] = [
      valor: wValor
    ]
    contaLanc++;
  }
}
cont = 0

for(it in mapaDados.groupBy{it.key.ano}){
  for(contador in 1..(mapaDados.size())){
  	//imprimir "${it.key} - ${it.value.size()}"
    arquivo.escrever("${it.key.ano.toString().replace(' anos','')};$contador;;;;;;;;;D");
 	arquivo.novaLinha();
  }
}


mapaDados.each{ k,j ->
  cont++;
  arquivo.escrever("$k.ano;$cont;$k.conta;$k.lancInicial;$k.tipoLancamento;$j.valor;$k.data;;;$dataPrimeiroEnvio;I");
  arquivo.novaLinha();
}
imprimir "Total de lanctos: "+contaLanc;
imprimir "Total de linhas geradas: "+cont;

//Exercicio;Lançamento;Conta;LancInicial;TipoLançamento;Valor;DataLancamento;Credor;Processo;Operacao
Resultado.arquivo(arquivo);
retornar arquivo;
