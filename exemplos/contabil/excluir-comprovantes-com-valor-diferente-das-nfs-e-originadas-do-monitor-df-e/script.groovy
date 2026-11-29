envio = []
contForn = 0
contNfse = 0
contForCad = 0
cpfCnpjNota =""
fornCadastrar = "";
fornCadastrarAux = "";
p_data = parametros.dataBase.valor
pNroDias = parametros.dias.valor
hoje = Datas.hoje()
comprContabilidade = Dados.contabilidade.v1.comprovantes


cnpjDestinatario = Dados.contabilidade.v1.entidades.busca(campos : "cnpj" , criterio : "id = $contextoExecucao.idEntidade",primeiro: true)?.cnpj?:null
if(!cnpjDestinatario){
  Notificacao.nova("Não foi encontrada a liberação do sistema Monitor DF-e para a entidade com o CNPJ: $cnpjDestinatario")
                 .para(usuario.id)
                 .enviar()      
  suspender("Não foi encontrada a liberação do sistema Monitor DF-e para a entidade com o CNPJ: $cnpjDestinatario")
}

//carrega a data do dia anterior a informada, para garantir que notas processadas ao final do dia anterior também sejam inseridas.
ano = Datas.ano(p_data)
mes = Datas.mes(p_data)
dia = Datas.dia(p_data)

dataBase = Datas.data(ano, mes, dia)
dataBase = Datas.removeDias(dataBase, pNroDias)
imprimir "--------------------------------------------------------------------------------";
imprimir "Data do parâmetro: " + p_data.format("dd/MM/yyyy")
imprimir "Menos $pNroDias dia(s): " + dataBase.format("yyyy-MM-dd")
imprimir "Hora da execução: " + hoje.hora

dataformatada = dataBase.format("yyyy-MM-dd") + "T00:00:00" 
imprimir "'$dataformatada'"

destinatarioEmail = parametros.email.valor?:"";
idIntegracao = 0

if(Variavel.BTH_CONTABIL_CHAVE == null){
  suspender("\n[ERRO] - A variável de ambiente não está configurada para essa entidade. Entre em contato com seu Canal de Atendimento.")
}

notaS = Dados.monitorDfe.v1.nfs.busca(campos: "dataHoraEmissao, prestador.cpf_cnpj, tomador.cpf_cnpj, servicos", criterio: "(situacao = 'NORMAL' or situacao = 'GUIA_EMITIDA') and dataHoraEmissao >= '$dataformatada'", ordenacao: "dataHoraEmissao asc");

percorrer (notaS) { itemNotaS ->

  idIntegracao++
    
  se(itemNotaS.tomador.cpf_cnpj != cnpjDestinatario ){
    continuar()
  }
  
  anoProcessamento = Numeros.numero(Caracteres.subTexto(itemNotaS.dataHoraEmissao, 0, 4))
 
  insereForn = 1
    
  tipoComprovante = [id:nulo];
  
  //Busca pelo tipo de comprovante que tem na descrição as expressões "fiscal" e "eletr". Retornará o primeiro registro encontrado.
  dadosTipoComprovante = Dados.contabilidade.v1.tipoComprovante.busca(campos: "descricao")
  
  percorrer(dadosTipoComprovante) { itemTipoComprovante -> 
    se (itemTipoComprovante.descricao == "Nota fiscal de serviço eletrônica") {
      tipoComprovante = itemTipoComprovante;
      continuar();
    }
  }  
  
  //se não encontrar o tipo de comprovante de nota fiscal de serviço eletronica irá inserir um
  se (tipoComprovante.id == null){
    
    dadosTipoComprovante = []
    descricaoTipoCompr = 'Nota fiscal de serviço eletrônica'
    // Monsta o objeto para inserção de comprovante
    dadosTipoComprovante = [
      idIntegracao: "80f31b2fbb7c888c28a56fed",
      content : [
          descricao: descricaoTipoCompr,
          tipoPadrao: "NOTA_FISCAL"
        ]
    ];
    
    servico = Http.servico('https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/tipos-comprovantes')
    servico.chaveIntegracao(Variavel.BTH_CONTABIL_CHAVE)
    servico.cabecalho('Content-Type', 'application/json')
    resposta = servico.POST(dadosTipoComprovante, Http.JSON);
      
    imprimir "--------------------------------------------------------------------------------";
    imprimir "Foi inserido um tipo de comprovante com o nome 'Nota fiscal de serviço eletrônica'"
    
  }

  //guarda o cpf ou cnpj para comparar com o próximo e não duplicar a mensagem. 
  docAnt = cpfCnpjNota
  cpfCnpjNota = itemNotaS.prestador.cpf_cnpj;
  
  filtroContabil = ((cpfCnpjNota.size() == 11) ? "credorFisica.pessoaFisica.cpf = '$cpfCnpjNota'" : "credorJuridica.pessoaJuridica.cnpj = '$cpfCnpjNota'")
  imprimir filtroContabil
  //Busca o id do fornecedor no sistema Contábil
  fornecedorId = Dados.contabilidade.v1.credores.busca(campos: "id", criterio: filtroContabil, primeiro: true)
  
    se (fornecedorId.id == null){
    
      se(docAnt != cpfCnpjNota){
        
        contForn++
          
        razaoSocial = itemNotaS.prestador.nome
        nomeFantasia = itemNotaS.prestador.nome_fantasia
        
        imprimir "--------------------------------------------------------------------------------";
        imprimir "Não foi encontrado um Fornecedor com o CPF/CNPJ: $cpfCnpjNota."
        
        //monta informações para mandar mensagem de e-mail  
        se (Caracteres.tamanho(cpfCnpjNota) == 11){
           tipoDocto = '<b>CPF</b>'
        }senao{
          tipoDocto = '<b>CNPJ</b>'
        }
        
        se (contForn ==1){
            fornCadastrar = tipoDocto + ': ' + cpfCnpjNota + ' <br/><b>Razão social:</b> ' +  razaoSocial + '<br/><b>Nome fantasia:</b> ' + nomeFantasia+ '.' 
        }senao{
            fornCadastrar = '<br/><br/>' + tipoDocto + ': ' + cpfCnpjNota + ' <br/><b>Razão social:</b> ' +  razaoSocial + '<br/><b>Nome fantasia:</b> ' + nomeFantasia+ '.'
        }
          
        se (fornCadastrarAux ==""){
            fornCadastrarAux = fornCadastrar        
        }senao{
            fornCadastrarAux = fornCadastrarAux + fornCadastrar 
        }
                  
        //até aqui
        insereForn = 0

      }senao{
        continuar()
      }
    } 
  
    imprimir "insereForn: " + insereForn
    
    //Busca dados de comprovantes para ver se o mesmo já existe no sistema Contratos, para que não seja feita a inserção do mesmo.
    
    tpCompr = tipoComprovante.id
    nroComprovante = itemNotaS.numero
    codigoValidacao = itemNotaS.codigoVerificacao
  
    valorContabil = 0.00
    idComprovanteContabil = 0
    comprRepet = [id:nulo]
    imprimir "Criterio Compovante -> " + "tipo.id = $tpCompr and numero = $nroComprovante" // Número do comprovante é string, temos que passar o texto 
    comprovantesRepet = comprContabilidade.busca(campos: "codigoValidacao,valor,id", criterio: "tipo.id = $tpCompr and numero = '$nroComprovante'")
  
    percorrer(comprovantesRepet) { itemcomprovantesRepet -> 
      se (itemcomprovantesRepet.codigoValidacao == codigoValidacao) {
        comprRepet = itemcomprovantesRepet.codigoValidacao;
        valorContabil = itemcomprovantesRepet.valor;
        idComprovanteContabil = itemcomprovantesRepet.id;
        continuar() ;
      }
    }
    imprimir "comprRepet: $comprRepet" 
  
    idFornecedor = fornecedorId.id;
    dataEmissao = Caracteres.subTexto(itemNotaS.dataHoraEmissao, 0, 10);
    leitura = JSON.ler(String.valueOf(itemNotaS.servicos[0]))
    valorBruto = Numeros.trunca(itemNotaS.valor,2)
    //valorBruto = Numeros.trunca(Numeros.numero(""+leitura.vl_servico),2)
    //valorBruto = Numeros.trunca(Numeros.numero(itemNotae.totais.icms.valorTotalNfe),2) + valorDesconto
    
    finalidade = " ".concat(Caracteres.esquerda(itemNotaS.outras_informacoes, 2048));      
  
    imprimir "idFornecedor: $idFornecedor | tpCompr: $tpCompr | numeroComprovante: $nroComprovante | Codigo de validacao: $codigoValidacao | valorBruto: $valorBruto"
    imprimir "$valorBruto != $valorContabil"
    if(valorBruto != valorContabil){  
    imprimir "Valores diferentes"

 
    dadosComprovante = []
    // Monsta o objeto para inserção de comprovante
    dadosComprovante = [
      idIntegracao: "${idIntegracao}",
      idGerado : [
              id: idComprovanteContabil
            ],
      content : [
      exercicio: anoProcessamento          
     ]
    ];

    se (insereForn == 1 && idComprovanteContabil != 0){
        envio.add(dadosComprovante)
    }

    //somente insere para notas que tenham o fornecedor cadastrada no sistema.
    imprimir "nroComprovante: $nroComprovante"
    }

}

for(env in envio.collate(50)){
    contNfse += env.size()
    imprimir "JSON : ${JSON.escrever(env)}"
    servico = Http.servico('https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/comprovantes')
    servico.chaveIntegracao(Variavel.BTH_CONTABIL_CHAVE)
    servico.cabecalho('Content-Type', 'application/json')
    resposta = servico.DELETE(JSON.escrever(env), Http.JSON);
    imprimir "Resposta Comprovante: "
    resposta.imprimir()
}


se (contNfse == 0){
  imprimir "--------------------------------------------------------------------------------";
  imprimir "Não foram excluídas Notas Fiscais de serviço eletrônicas."
}senao{
  se (contNfse == 1){
    imprimir "--------------------------------------------------------------------------------";
    imprimir "Foi excluída 1 Nota Fiscal."
  }senao{
    imprimir "--------------------------------------------------------------------------------";
    imprimir "Foram excluídas $contNfse Notas Fiscais."  
  }
}

//mostra uma notificação ao usuário caso existam fornecedores com os CPFs ou CNPJs provindos dos emitentes das notas
se (contForn > 0 && destinatarioEmail != ""){
  
    mgs = 'Olá! <br/><br/> O processo que realiza a inserção de Notas Fiscais de Serviços Eletrônicas oriundas do sistema Monitor DF-e não conseguiu inserir algumas notas porque o fornecedor não está cadastrado no sistema Contábil. <br/><br/>De acordo com os documentos relacionados abaixo, realize o cadastro para  que na próxima execução do processo estas notas possam ser inseridas automaticamente:  <br/><br/>'
    msgFinal = '<br/><br/><b>Observações</b>:<br/><br/>1- Para mais informações sobre os dados cadastrais deste(s) fornecedor(es), consulte por notas fiscais de serviço eletrônicas desse(s) no sistema Monitor DF-e. <br/>2- Este e-mail será enviado a cada execução do processo, conforme agendamento feito pelo seu canal de atendimento. <br/> 3- Caso não queira mais recebê-lo ou alterar a frequência, entre em contato com o seu canal de suporte.'
  
    imprimir "mgs: $mgs"
    imprimir "msgFinal: $msgFinal"

}