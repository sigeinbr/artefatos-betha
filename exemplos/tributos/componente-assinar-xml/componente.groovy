/*
tipo: tipo de envio ao sisobra (DSM ou LOTE)
*/
montarAssinatura = { nome, tag, uriTagName, zip, tipo, lote, user -> 

opcoes = [
    nome: nome, // nome do arquivo enviado por parâmetro para o script de callback
    tipo: 'xml',
  	lote: lote, // indica se a assinatura será realizada em lotes
    tagAssinatura: tag, // nome da tag do xml que deve ser assinada
    algoritmo: 'SHA1_INCLUSIVE',
  	uriRefElementTagName: uriTagName,
  	assinantes: [
      incluirUsuarioCorrente: false,
      usuarios: [ // lista de assinantes
            user
        ]
    ],
 	retorno: [
        script: 'callback_assinatura',  // identificador do script de callback que deve ser executado após assinar o documento/lote
        parametro: 'assinado', // nome do parâmetro do tipo arquivo no script de callback que recebe o arquivo assinado  
        notificacao: true
    ],
    parametros: [
        original: zip,
      	tipo: tipo
    ]
  ];
  
  Assinador.assinar(zip, opcoes);
}

Scripts.exportar(montarAssinatura: montarAssinatura);