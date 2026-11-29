idEntidade = "" + parametros.idEntidade + ""
dataHora = "" + parametros.dataHoraControleEnvio + ""
data =  "" + parametros.dataPrimeiroEnvio + ""
params = [dataHoraControleEnvio: dataHora, idEntidade: idEntidade, dataPrimeiroEnvio: data]

// cria o arquivo do transparencia zip e txt
ano = Caracteres.esquerda(dataHora,4);
nomeArquivoZip = "flytransparencia_entid_"+idEntidade+"_ano_"+ano+".zip";
nomeArquivoTxt = "flytransparencia_entid_"+idEntidade+"_ano_"+ano+".txt"
arquivo = Arquivo.novo(nomeArquivoZip, 'zip')
arquivoTransparencia = Arquivo.novo(nomeArquivoTxt, 'txt', [encoding: 'iso-8859-1' ]);

// função interna do Script que escreve no arquivo os resultados 
escreverConteudo = {
  arquivo -> percorrer(enquanto: {arquivo.contemProximaLinha()}) {
  	arquivoTransparencia.escrever(arquivo.lerLinha().substituir("—","-"));
    arquivoTransparencia.novaLinha();
  }
};

// Dados de documentos diárias 
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.documentos.diarias.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

// Dados Arrecadacao Diario Lancamento
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.arr.diario.lanc.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

// Dados Lancamentos de Retenções
escreverConteudo(Arquivo.ler(Scripts.ctb.transparencia.fly.dados.lancamentos.retencoes.executar(params).valor,'txt', [encoding: 'iso-8859-1']));

// GERA O ARQUIVO PARA O TRANSPARENCIA
arquivo.adicionar(arquivoTransparencia);
Resultado.arquivo(arquivo);
retornar arquivo;
