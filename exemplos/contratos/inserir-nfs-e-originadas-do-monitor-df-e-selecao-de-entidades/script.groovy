contForn = 0
contNfse = 0
contForCad = 0
cpfCnpjNota =""
fornCadastrar = "";
fornCadastrarAux = "";
p_data = parametros.dataBase.valor
pNroDias = parametros.dias.valor
hoje = Datas.hoje()
comprContratos = Dados.contratos.v1.comprovantes

//carrega a data do dia anterior a informada, para garantir que notas processadas ao final do dia anterior também sejam inseridas.
ano = Datas.ano(p_data)
mes = Datas.mes(p_data)
dia = Datas.dia(p_data)

dataBase = Datas.data(ano, mes, dia - pNroDias )
imprimir "--------------------------------------------------------------------------------";
imprimir "Data do parâmetro: " + p_data.format("dd/MM/yyyy")
imprimir "Menos $pNroDias dia(s): " + dataBase.format("yyyy-MM-dd")
imprimir "Hora da execução: " + hoje.hora

dataformatada = dataBase.format("yyyy-MM-dd") + "T00:00:00"
imprimir "'$dataformatada'"

destinatarioEmail = parametros.email.valor?:"";

//Parametro de seleção de entidade
entidEnvio = parametros?.entidades?.selecionados?.valor?:null

// guardando em memoria os tokens de service layer
if(entidEnvio){
    fonte = Dados.contabilidade.v1.fonteAdicionalServiceLayerTokens;
    fonte = fonte.busca(campos: "entidadeToken, token",parametros:["exercicio":2020])
    mapToken = [:]
    percorrer(fonte){
        mapToken[Integer.valueOf(item.entidadeToken)] = [token : item.token]
    }
    imprimir mapToken
}

notaS = Dados.monitorDfe.v1.nfs.busca(campos: "situacaoTributaria, dataHoraEmissao, prestador.cpf_cnpj, tomador.cpf_cnpj", criterio: "situacao in ('NORMAL', 'GUIA_EMITIDA') and dataHoraEmissao >= '$dataformatada'", ordenacao: "dataHoraEmissao asc");

percorrer (notaS) { itemNotaS ->

    anoProcessamento = Numeros.numero(Caracteres.subTexto(itemNotaS.dataHoraEmissao, 0, 4))

    insereForn = 1

    //Busca o id da entidade
    cnpjDestinatario = itemNotaS.tomador.cpf_cnpj
    entidadeMonitor = Dados.contratos.v1.entidades.busca(campos: "id", criterio: "cnpj = '$cnpjDestinatario'", primeiro: true)

    se (entidadeMonitor == [:]) {
        Notificacao.nova("Não foi encontrada a liberação do sistema Monitor DF-e para a entidade com o CNPJ: $cnpjDestinatario")
                .para(usuario.id)
                .enviar()

        suspender("Não foi encontrada a liberação do sistema Monitor DF-e para a entidade com o CNPJ: $cnpjDestinatario")
    }

    //Busca pelo tipo de comprovante que tem na descrição as expressões "fiscal" e "eletr". Retornará o primeiro registro encontrado.
    tipoComprovante = Dados.contratos.v1.tiposComprovante.busca(campos: "id", criterio: "descricao like '%fiscal%' and descricao like '%servic%'", primeiro: true)


    //se não encontrar o tipo de comprovante de nota fiscal de serviço eletronica irá inserir um
    se (tipoComprovante == [:]) {

        dadosTipoComprovante = []
        descricaoTipoCompr = 'Nota fiscal de serviço eletrônica'
        // Monsta o objeto para inserção de comprovante
        dadosComprovante = [
                entidade: [
                        id: entidadeMonitor
                ],
                descricao: descricaoTipoCompr,
                tipo: "NOTA_FISCAL"

        ];

        tipoComprovante = Dados.contratos.v1.tiposComprovante.cria (conteudo: dadosComprovante)

        imprimir "--------------------------------------------------------------------------------";
        imprimir "Foi inserido um tipo de comprovante com o nome 'Nota fiscal eletrônica'"

    }

    //guarda o cpf ou cnpj para comparar com o próximo e não duplicar a mensagem.
    docAnt = cpfCnpjNota
    cpfCnpjNota = itemNotaS.prestador.cpf_cnpj;

    //Busca o id do fornecedor no sistema Contratos
    fornecedorId = Dados.contratos.v1.pessoas.fornecedores.busca(campos: "id", criterio: "pessoa.cpfCnpj = '$cpfCnpjNota'", primeiro: true)

    se (fornecedorId == [:]) {
        se(docAnt != cpfCnpjNota) {

            contForn++

            razaoSocial = itemNotaS.prestador.nome
            nomeFantasia = itemNotaS.prestador.nome_fantasia

            imprimir "--------------------------------------------------------------------------------";
            imprimir "Não foi encontrado um Fornecedor com o CPF/CNPJ: $cpfCnpjNota."

            //monta informações para mandar mensagem de e-mail
            se (Caracteres.tamanho(cpfCnpjNota) == 11) {
                tipoDocto = '<b>CPF</b>'
            } senao {
                tipoDocto = '<b>CNPJ</b>'
            }

            se (contForn == 1) {
                fornCadastrar = tipoDocto + ': ' + cpfCnpjNota + ' <br/><b>Razão social:</b> ' +  razaoSocial + '<br/><b>Nome fantasia:</b> ' + nomeFantasia+ '.'
            } senao {
                fornCadastrar = '<br/><br/>' + tipoDocto + ': ' + cpfCnpjNota + ' <br/><b>Razão social:</b> ' +  razaoSocial + '<br/><b>Nome fantasia:</b> ' + nomeFantasia+ '.'
            }

            se (fornCadastrarAux == "") {
                fornCadastrarAux = fornCadastrar
            } senao {
                fornCadastrarAux = fornCadastrarAux + fornCadastrar
            }

            //até aqui
            insereForn = 0
        } senao {
            continuar()
        }
    }

    //Busca dados de comprovantes para ver se o mesmo já existe no sistema Contratos, para que não seja feita a inserção do mesmo.

    tpCompr = tipoComprovante.id
    nroComprovante = itemNotaS.numero
    codigoValidacao = itemNotaS.codigoVerificacao


    comprRepet = comprContratos.busca(campos: "id", criterio: "tipoComprovante.id = $tpCompr and numeroComprovante = '$nroComprovante' and codigoValidacao = '$codigoValidacao'", primeiro: true)

    se (comprRepet != [:] && comprRepet.id != null) {

        imprimir "--------------------------------------------------------------------------------";
        imprimir "A NFS-e $nroComprovante com o Código de validação $codigoValidacao não foi inserida pois já está cadastrada."
        continuar ()
    }

    idFornecedor = fornecedorId.id;

    dataEmissao = Caracteres.subTexto(itemNotaS.dataHoraEmissao, 0, 10);
    finalidade = " ".concat(Caracteres.esquerda(itemNotaS.outras_informacoes, 2048));

    //imprimir "idFornecedor: $idFornecedor | tpCompr: $tpCompr | numeroComprovante: $nroComprovante | serie: $serie | Codigo de validacao: $codigoValidacao | valorBruto: $valorBruto"
		def objServicos = []
        valorBruto = 0.00;
        valorLiquido = 0.00;
      	valorDescontoComprovante = 0.00;
        if(!String.valueOf(itemNotaS.servicos).expressao(~/java.lang.Object/).encontrouPadrao()){
          for(i in 0..itemNotaS.servicos.size()-1){   
            leitura = JSON.ler(String.valueOf(itemNotaS.servicos[i]))
            valorDoServico = (leitura?.vl_servico != nulo) ? leitura?.vl_servico : nulo;
            valorDoServico = (!valorDoServico) ? leitura?.valor : valorDoServico;
            brutoLeitura = valorDoServico?:nulo
            valorIss = (leitura?.vl_iss != nulo) ? leitura?.vl_iss : nulo
            if(brutoLeitura == nulo){continue}    
            if(valorIss == nulo){continue}   
            if(itemNotaS.situacaoTributaria == 'RETENCAO'){
              valorDescontoComprovante += Numeros.trunca(Numeros.numero(""+leitura.vl_iss),2);
              valorLiquido = valorLiquido + Numeros.trunca(Numeros.numero(""+valorDoServico),2) - Numeros.trunca(Numeros.numero(""+leitura.vl_iss),2);
            }else{
              valorLiquido = valorLiquido + Numeros.trunca(Numeros.numero(""+valorDoServico),2);
            }
            valorBruto += Numeros.trunca(Numeros.numero(""+valorDoServico),2);   
          }  
        }
      imprimir 'valorBruto: '+valorBruto;
      imprimir 'valorLiquido: '+valorLiquido;
  
    dadosComprovante = []
    // Monsta o objeto para inserção de comprovante
    dadosComprovante = [
            entidade: [
                    id: entidadeMonitor
            ],
            fornecedor: [
                    id: idFornecedor
            ],
            tipoComprovante: [
                    id: tpCompr
            ],
            numeroComprovante: nroComprovante,
            dataEmissao: dataEmissao,
            valorBruto: valorBruto,
              valorDesconto: valorDescontoComprovante,
              valorLiquido: valorLiquido,
            codigoValidacao: codigoValidacao,
            finalidade: finalidade

    ];


    //somente insere para notas que tenham o fornecedor cadastrada no sistema.

    se (insereForn == 1) {
        if(!entidEnvio) {
            contNfse++
            imprimir "--------------------------------------------------------------------------------";
            imprimir "Sequencial: $contNfse"
            imprimir(dadosComprovante);
            comprContratos.cria(conteudo: dadosComprovante);
        }else{
            for(entid in entidEnvio){
                (mapToken[Integer.valueOf(entid)].token)
                contNfse++
                imprimir "--------------------------------------------------------------------------------";
                imprimir "Sequencial: $contNfse"
                imprimir(dadosComprovante);
                comprContratos.cria(conteudo: dadosComprovante);

            }
        }
    }
}

se (contNfse == 0) {
    imprimir "--------------------------------------------------------------------------------";
    imprimir "Não foram inseridas Notas Fiscais."

} senao {
    se (contNfse == 1) {
        imprimir "--------------------------------------------------------------------------------";
        imprimir "Foi inserida 1 Nota Fiscal."
    } senao {
        imprimir "--------------------------------------------------------------------------------";
        imprimir "Foram inseridas $contNfse Notas Fiscais."
    }
}

//mostra uma notificação ao usuário caso existam fornecedores com os CPFs ou CNPJs provindos dos emitentes das notas
se (contForn > 0 && destinatarioEmail != ""){

    mgs = 'Olá! <br/><br/> O processo que realiza a inserção de Notas Fiscais de Serviço Eletrônicas oriundas do sistema Monitor DF-e não conseguiu inserir algumas notas porque o fornecedor não está cadastrado no sistema Contratos. <br/><br/>De acordo com os documentos relacionados abaixo, realize o cadastro para  que na próxima execução do processo estas notas possam ser inseridas automaticamente:  <br/><br/>'
    msgFinal = '<br/><br/><b>Observações</b>:<br/><br/>1- Para mais informações sobre os dados cadastrais deste(s) fornecedor(es), consulte por notas fiscaisde serviço eletrônicas desse(s) no sistema Monitor DF-e. <br/>2- Este e-mail será enviado a cada execução do processo, conforme agendamento feito pelo seu canal de atendimento. <br/> 3- Caso não queira mais recebê-lo ou alterar a frequência, entre em contato com o seu canal de suporte.'

    se (hoje.hora < 10){ //realiza o envio de e-mails apenas em horário menor que o estimado aqui, para não encher a caixa de e-mail do cliente.
        email = Email.novo()
                .de('betha@betha.com.br','Betha Sistemas')
                .para (destinatarioEmail)
                .assunto ('Inserção de NFS-e - Cadastrar Fornecedor')
                .mensagemHtml (mgs + fornCadastrarAux + msgFinal)
        email.enviar()
    }

}