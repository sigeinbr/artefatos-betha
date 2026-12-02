//Inicio
id = parametros.integracaoContabilId.valor;
motivo = 'Lançamentos totalmente remidos'; 
cancelamento = importar 'cancela_lancamento';
cancelamento.enviar(id,motivo);
//Fim