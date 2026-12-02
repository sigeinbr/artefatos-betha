FonteTributos = Dados.tributos.v2;
nomeArquivo = parametros.arquivo.valor;
arquivo = Arquivo.novo('consulta.html', 'txt');

def hashEntidade = { database, entidade ->
  return BaseCodec.padrao64().codifica("database:$database,entity:$entidade").texto();
}

retorno = FonteTributos.loteEnvioSisobra.busca(criterio: "assinadorMessage.nomeArquivo = '${nomeArquivo}'");

arquivo.escrever('<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd"><html xmlns="http://www.w3.org/1999/xhtml"><head>    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8"/>    <title>Consulta de lotes - Sisobra</title>    <meta name="viewport" content="width=device-width, initial-scale=1.0"/></head><body style="margin: 0; padding: 0; font-family: Tahoma;"><table align="center" border="0" cellpadding="0" cellspacing="0" width="60%"       style="min-width: 650px; margin-top: 20px; color: #222; font-size: 14px;">    <tr>        <td colspan="2" style="padding: 40px 20px 0px 20px;">Segue abaixo a relação dos retornos correspondentes a cada registro enviado ao Sisobra no lote  '+ nomeArquivo +'<br></td>')
arquivo.escrever('<tr><td colspan="2" bgcolor="#ffffff" style="padding: 20px 20px 40px 20px;"><table border="1" bordercolor="#888888" cellpadding="8" cellspacing="0" width="100%"><tr><th align="left">Documento</th><th align="left">Obra</th><th align="left">Código erro</th><th align="left">Descrição</th><th align="left">Arquivo Xml</th></tr>')

retorno.collect{ret -> ret}.each{retPadrao ->
  se(retPadrao.retornoLote.codRetorno && retPadrao.retornoLote.descricao){
    arquivo.escrever('<tr><td>' + '#' + '</td><td width="60" align="center">' + '#' + '</td><td>' + "${retPadrao.retornoLote.codRetorno}" +'</td>    <td>' + "${retPadrao.retornoLote.descricao}" + '</td><td>' + "${retPadrao.nomeDoArquivo}" + '</td></tr>');
  }

  retPadrao.retornoLote.alvaras.each{alv ->
    tamanhoAlvara = Caracteres.tamanho(alv.numeroAlvara);
    se(tamanhoAlvara > 0){

      def encodeEntidade = hashEntidade(retPadrao.database, retPadrao.entidade);

      numeroAlvara = Caracteres.esquerda(alv.numeroAlvara, tamanhoAlvara - 5);
      anoAlvara = Caracteres.direita(alv.numeroAlvara, 4);
      alvObra = FonteTributos.documentos.busca(criterio: "natureza = 'ALVARA_OBRA' and nroDocumento = ${numeroAlvara} and anoDocumento = ${anoAlvara}", primeiro: true);
      obra = FonteTributos.obras.busca(criterio: "id = ${alvObra.idObra}", primeiro: true);
      arquivo.escrever('<tr><td>' + "${alv.numeroAlvara}" + '</td><td width="60" align="center"><a target="_blank" href="https://tributos.betha.cloud/#/entidades/' + encodeEntidade +'/modulos/I/administrando/obras/'+ alvObra.idObra +'?view=Cards">'+ obra.codigo +'</a></td><td>' + "${alv.codRetorno}" +'</td>    <td>' + "${alv.descricao}" + '</td><td>' + "${retPadrao.nomeDoArquivo}" + '</td></tr>');
    }
  }

  retPadrao.retornoLote.habiteses.each{hab ->
    tamanhoHabitese = Caracteres.tamanho(hab.numeroHabitese);
    se(tamanhoHabitese > 0){

      def encodeEntidade = hashEntidade(retPadrao.database, retPadrao.entidade);

      numeroHabitese = Caracteres.esquerda(hab.numeroHabitese, tamanhoHabitese - 5);
      anoHabitese = Caracteres.direita(hab.numeroHabitese, 4);
      habObra = FonteTributos.documentos.busca(criterio: "natureza = 'HABITE_SE' and nroDocumento = ${numeroHabitese} and anoDocumento = ${anoHabitese}", primeiro: true);
      obra = FonteTributos.obras.busca(criterio: "id = ${habObra.idObra}", primeiro: true);
      arquivo.escrever('<tr><td>' + "${hab.numeroHabitese}" + '</td><td width="60" align="center"><a target="_blank" href="https://tributos.betha.cloud/#/entidades/' + encodeEntidade +'/modulos/I/administrando/obras/'+ habObra.idObra +'?view=Cards">'+ obra.codigo +'</a></td><td>' + "${hab.codRetorno}" +'</td>    <td>' + "${hab.descricao}" + '</td><td>' + "${retPadrao.nomeDoArquivo}" + '</td></tr>');
    }
  }

  retPadrao.retornoLote.alteracoesSituacao.each{alt ->
    tamanho = Caracteres.tamanho(alt.numeroDocumento);
    se(tamanho > 0){

      def encodeEntidade = hashEntidade(retPadrao.database, retPadrao.entidade);

      numeroDocumento = Caracteres.esquerda(alt.numeroDocumento, tamanho - 5);
      anoDocumento = Caracteres.direita(alt.numeroDocumento, 4);
      se(alt.tipoDocumento == 'alvara'){
      	natureza = 'ALVARA_OBRA';
      }
      se(alt.tipoDocumento == 'habitese'){
      	natureza = 'HABITE_SE';
      }

      altObra = FonteTributos.documentos.busca(criterio: "natureza = '${natureza}' and nroDocumento = ${numeroDocumento} and anoDocumento = ${anoDocumento}", primeiro: true);
      obra = FonteTributos.obras.busca(criterio: "id = ${altObra.idObra}", primeiro: true);
      arquivo.escrever('<tr><td>' + "${alt.numeroDocumento}" + '</td><td width="60" align="center"><a target="_blank" href="https://tributos.betha.cloud/#/entidades/' + encodeEntidade +'/modulos/I/administrando/obras/'+ altObra.idObra +'?view=Cards">'+ obra.codigo +'</a></td><td>' + "${alt.codRetorno}" +'</td>    <td>' + "${alt.descricao}" + '</td><td>' + "${retPadrao.nomeDoArquivo}" + '</td></tr>');
    }
  }
}

nomeArquivo = 'consulta-' + nomeArquivo;

Resultado.nome(nomeArquivo);
Resultado.arquivo(arquivo);