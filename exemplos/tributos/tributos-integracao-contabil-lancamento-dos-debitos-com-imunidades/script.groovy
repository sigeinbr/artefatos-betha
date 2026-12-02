//Inicio
id = parametros.integracaoContabilId.valor;
motivo = 'Lançamentos totalmente imunes'; 
cancelamento = importar 'cancela_lancamento';
cancelamento.enviar(id,motivo);
//Fim 