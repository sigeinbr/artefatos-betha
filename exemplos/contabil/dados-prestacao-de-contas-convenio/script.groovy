ConveniosPrestacaoDados = Dados.convenio.v1.conveniosRecebidos.prestacoesContas 
entidade = "" + parametros.idEntidade;
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio;
dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio;

filtro = "entidade.id = $entidade and dataPrestacao >= $dataPrimeiroEnvio";
fields = "id,valorPrestacao,dataPrestacao,convenioRecebido.convenio.numeroConvenio";
arquivoConveniosPrestacao = Arquivo.novo('cadastroprestacaoconvenios.txt', 'txt', [encoding: 'iso-8859-1' ]);
arquivoConveniosPrestacao.escrever("/");
arquivoConveniosPrestacao.novaLinha();
arquivoConveniosPrestacao.escrever('Dados_Prestacoes_Contas_Convenios');
arquivoConveniosPrestacao.novaLinha();
arquivoConveniosPrestacao.escrever('Prestacao;Convenio;DtPrestacao;Protocolo;Oficio;ValorPrestacao;Operacao');
arquivoConveniosPrestacao.novaLinha();

cadastroConveniosPrestacao = ConveniosPrestacaoDados.busca(criterio: filtro, campos: fields);

percorrer(cadastroConveniosPrestacao){item ->
  arquivoConveniosPrestacao.escrever(item.id + ";"); //Prestacao
  arquivoConveniosPrestacao.escrever(item.convenioRecebido.convenio.numeroConvenio + ";"); //Convenio
  arquivoConveniosPrestacao.escrever(item.dataPrestacao.formatar('yyy-MM-dd') + ";"); //DtPrestacao
  arquivoConveniosPrestacao.escrever("" + ";"); //Protocolo
  arquivoConveniosPrestacao.escrever("" + ";"); //Oficio
  arquivoConveniosPrestacao.escrever(item.valorPrestacao + ";"); //ValorPrestacao
  arquivoConveniosPrestacao.escrever("I"); //Operacao
  arquivoConveniosPrestacao.novaLinha();
}
Resultado.arquivo(arquivoConveniosPrestacao);

retornar arquivoConveniosPrestacao; 