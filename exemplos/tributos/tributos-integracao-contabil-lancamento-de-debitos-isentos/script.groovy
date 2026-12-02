//Inicio
id = parametros.integracaoContabilId.valor;
motivo = 'Lançamentos totalmente Isentos'; 
cancelamento = importar 'cancela_lancamento';
cancelamento.enviar(id,motivo);
//Fim
