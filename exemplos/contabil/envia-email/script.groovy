/*
hoje = Datas.hoje();
msg = Email.novo()
msg.de("deny.steiner@betha.com.br");
msg.para("deny.steiner@betha.com.br");
msg.assunto("Execução script Transparência - " + 
            hoje.formatar("dd/MM/yy - HH:mm:ss") + " - " + 
            parametros.assunto);
msg.mensagem("Mensagem do transparência");
msg.enviar();
*/

msg = Email.novo()
msg.de("deny.steiner@betha.com.br");
msg.para("deny.steiner@betha.com.br");
msg.assunto("Script Transparência-" + Datas.hoje().formatar("dd/MM/yy - HH:mm:ss") + " - " + parametros.assunto);
msg.mensagem(""+parametros.mensagem);
msg.enviar();
