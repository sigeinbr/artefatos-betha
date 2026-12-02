servicoApi = 'recuperaArquivo' ;
executaServico =  importar 'executa_nexxera';
anoExercicio = 0;

//Restaura arquivo
arquivo = [parametros?.nomeArquivo?.valor];
arquivoNexxera  = arquivo;
retornoNexxera = executaServico.retornaRegistro(servicoApi,anoExercicio,arquivoNexxera);
