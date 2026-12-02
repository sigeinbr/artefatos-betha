 
removerAcentos = {a ->
    return a.expressao(~/[à|á|ã|â]/).substituirPor("a")
                .expressao(~/[Á|Ã|À|Â]/).substituirPor("A")
                .expressao(~/[é|ê]/).substituirPor("e")
                .expressao(~/[É|É]/).substituirPor("E")
                .expressao(~/[í|î]/).substituirPor("i")  
                .expressao(~/[Í|Î]/).substituirPor("I")  
                .expressao(~/[õ|ó|ô]/).substituirPor("o")  
                .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
                .expressao(~/[ü|ú|û]/).substituirPor("u")
                .expressao(~/[Ú|Ü|Û]/).substituirPor("U")
                .expressao(~/[ç]/).substituirPor("c")
                .expressao(~/[Ç]/).substituirPor("C")
                .expressao(~/  /).substituirPor(" ")
                .expressao(~/[,|\\n\|\/\|-|_||.|!|@|#|$|%|¨|&||^|´|.||:|;|)|(|%|\-|]/).substituirPor("")              
}

//campo = removerAcentos(campo)

// LENDO O CONTEÚDO ARQUIVO LIDO//
arquivoLido = Arquivo.ler(parametros.arquivoLido.valor, 'csv', [delimitador: '|', encoding: 'utf-8']);
opcoesLista = []
// PERCORRENDO AS LINHAS DO ARQUIVO LIDO //
percorrer(enquanto: { arquivoLido.contemProximaLinha() }){
  
  linha = arquivoLido.lerLinha();
  composicao = Caracteres.dividir(linha, ~/\|/);  
  titulo = composicao[0]+" - "+composicao[2]
  
  opcoesLista << [
       titulo: removerAcentos(titulo),
       ordem: null,
       tipo: "ITEM_SELECAO",
       cadastro: "ECONOMICOS",
       codTCE: null    
    ]
}

conteudo = [
   id:1822249,
   opcoes: opcoesLista  
 ];

imprimir conteudo

url = "https://tributos.betha.cloud/tributos/v1/api/cadastros/cadastros-auxiliares/campos-adicionais/1822249"
requisicao = Http.servico(url);
requisicao.cabecalho('Authorization', 'Bearer <REDIGIDO>');
requisicao.cabecalho('User-Access', '<REDIGIDO>');
requisicao.cabecalho('Content-Type', "application/json");
requisicao = requisicao.PUT(conteudo , Http.JSON);

imprimir "envio => ${requisicao.codigo()} => ${requisicao.conteudo()}"
se(!(requisicao.codigo() in 200..205)){
  imprimir "ERRO => ${requisicao.codigo()} => ${requisicao.conteudo()}"
} 