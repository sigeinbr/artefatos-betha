// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar(); // TODO : Retirar isso quando for para produção
def siaficIdentificacao = utilitarios.siaficIdentificacao()
// criando esquema
def esquema = [
        idEmpenho: Esquema.inteiro,
        idPag: Esquema.inteiro,
        numero : Esquema.caracter,
        data : Esquema.data,
        valor : Esquema.numero,
        naturezaEmpenho : Esquema.caracter,
        descNatureza : Esquema.caracter,
        recurso : Esquema.caracter,
        especificacao : Esquema.caracter,
        acao : Esquema.caracter,
        descAcao : Esquema.caracter,
        enderecoCredor: Esquema.caracter,
        cidadeCredor: Esquema.caracter,
        nomeCredor: Esquema.caracter,
        cpfCnpjCredor: Esquema.caracter,
        descNaturezaDespesa: Esquema.caracter,
        entidade: Esquema.caracter,
        naturezaDespesa: Esquema.caracter,
        cep: Esquema.caracter,
        nomeResponsavel: Esquema.caracter,
        cpfResponsavel: Esquema.caracter,
        descRecurso: Esquema.caracter,
        tipo: Esquema.caracter,
        ordenador: Esquema.caracter,
        siaficIdentificacao: Esquema.caracter,
        identificador: Esquema.caracter,
        observacao: Esquema.caracter,
        listaAnlEmp: Esquema.lista(Esquema.objeto([
                valorAnlEmp: Esquema.numero,
                numeroAnlEmp: Esquema.caracter,
                dataAnlEmp: Esquema.data,
                motivoAnlEmp: Esquema.caracter
        ])),
        somaAnlEmp: Esquema.numero,

        listaPagto: Esquema.lista(Esquema.objeto([
                numeroPag: Esquema.caracter,
                valorPag: Esquema.numero,
                AnlvalorPagLista: Esquema.numero,
                listaComprov: Esquema.lista(Esquema.objeto([
                        numeroComprovante: Esquema.caracter,
                        valorComprovante: Esquema.numero,
                        tipoComprovante: Esquema.caracter,
                        descComprovante: Esquema.caracter,
                        saldo: Esquema.numero,
                        saldoComprov: Esquema.numero
                ])),
        ])),
        somaPagto : Esquema.numero,
        somaAnlPagto : Esquema.numero,
        AnlvalorPag: Esquema.numero,
        numeroAnulacao: Esquema.caracter,
        dataAnulacao: Esquema.data,
        dataPrestacao: Esquema.data,
        somaComprov : Esquema.numero,
        somaSaldoComprovar : Esquema.numero,

        listaPrestacoes: Esquema.lista(Esquema.objeto([
                numeroPrestacao: Esquema.caracter,
                valorPrestacao: Esquema.numero,
                dataPrestacaoContas: Esquema.data
        ])),
        somaPrestacao: Esquema.numero,
        listaAssinaturas: Esquema.lista(
                      Esquema.objeto([
                              nome: Esquema.caracter,
                              cpf: Esquema.caracter,
                              funcao: Esquema.caracter,
                              complemento: Esquema.caracter
                      ]))

];

// criando fonte dinamica
def fonte = Dados.dinamico.v2.novo(esquema);

// TODO : Remover quando colar na produção

p_entidade  = parametros.p_entidade.selecionado.valor;
p_exercicio = parametros.p_exercicio.valor;
p_empenho   =  parametros.p_empenho.valor;
p_mostrar   =  parametros.p_mostrar.selecionado.valor;
observacao  = parametros.observacao.valor?:'';
// assinatura
codigoAssinatura = parametros.assinatura?.valor?:null;


/* INICIO DAS ASSINATURAS*/
 // chama função utilitária que gera a assintura dos relatórios
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)
/* FIM DAS ASSINATURAS */

def AnlvalorPag = 0.0;
def numeroAnulacao = 0;
def valorPag = 0.0;
def numeroPag = 0;
def numeroPrestacao = 0;
def valorPrestacao = 0;
def dataPrestacao = null;
def dataAnulacao = null;
def dataPrestacaoContas = null;
def saldo = 0.0;
def saldoComprov = 0.0;
def somaSaldoComprovar = 0;


/*BUSCA EMPENHOS DO TIPO DIÁRIA, ADIANTAMENTO E CONVÊNIOS*/
def fonteEmpenhos = Dados.contabilidade.v1.empenhos;
def camposEmpenhos  = "id,entidade(id,nome),exercicio.ano,valor,data,especificacao,tipo,identificador,";
camposEmpenhos += "numeroCadastro.numero,natureza(numero,descricao),despesa.acao(numero,descricao),";
camposEmpenhos += "despesa.programa(numero,descricao),despesa.acao(numero,descricao),despesa.organograma(id,numero,descricao),despesa.natureza(numero,descricao),";
camposEmpenhos += "despesa.organograma.organogramaPai(id,numero,descricao),despesa.funcao(numero,descricao),despesa.subfuncao(numero,descricao),";
camposEmpenhos += "recursoVinculo.recurso(numero,descricao,tipo),despesa.id, ";
camposEmpenhos += "credor(id,nome,tipo,inscricaoEstadual),credor.credorFisica.pessoaFisica(rg,cpf),credor.credorJuridica.pessoaJuridica.cnpj,";
camposEmpenhos += "precatorio.credor(id,nome,tipo,inscricaoEstadual),precatorio.credor.credorFisica.pessoaFisica(rg,cpf),precatorio.credor.credorJuridica.pessoaJuridica.cnpj,";
camposEmpenhos += "divida.credor(id,nome,tipo,inscricaoEstadual),divida.credor.credorFisica.pessoaFisica(rg,cpf),divida.credor.credorJuridica.pessoaJuridica.cnpj,"
camposEmpenhos += "diaria.credor(id,nome,tipo,inscricaoEstadual),diaria.credor.credorFisica.pessoaFisica(rg,cpf),diaria.credor.credorJuridica.pessoaJuridica.cnpj,";
camposEmpenhos += "processoAdministrativo(id,processoId,numeroProcesso,anoProcesso,formaContratacao,numeroContratacao,numeroChamadaPublicaContratacao,anoContratacao,tipoContratacao,modalidade),";
camposEmpenhos += "processoAdministrativo.contrato(numeroContratacao,anoContratacao),";
camposEmpenhos += "contrato(id,contratacaoId,numeroContratacao,anoContratacao,codigoObra,descricaoObra,idTipoObjeto,tipoObjeto,descricaoTipoObjeto),";
camposEmpenhos += "credor.credorJuridica.responsavel.nome,credor.credorJuridica.responsavel.pessoaFisica.cpf,";
camposEmpenhos += "divida.credor.credorJuridica.responsavel.nome,divida.credor.credorJuridica.responsavel.pessoaFisica.cpf,";
camposEmpenhos += "diaria.credor.credorJuridica.responsavel.nome,diaria.credor.credorJuridica.responsavel.pessoaFisica.cpf,";
camposEmpenhos += "precatorio.credor.credorJuridica.responsavel.nome,precatorio.credor.credorJuridica.responsavel.pessoaFisica.cpf";

//p_empenho = ("" + p_empenho).expressao(~/[\[\]]/).substituirPor("");

def criterioEmpenhos = "exercicio.ano = $p_exercicio and entidade.id = $p_entidade and numeroCadastro.numero in ($p_empenho)";

def dadosEmp = fonteEmpenhos.busca(criterio: criterioEmpenhos,
                                   campos: camposEmpenhos);

for(empenho in dadosEmp) {

    def idPag = 0;
    numeroPag = 0;
    numeroPrestacao = 0;
    valorPrestacao = 0;
    def somaComprov = 0;
    def somaPrestacao = 0;
    AnlvalorPag = 0;
    def listaComprov = [];
    def listaAnlEmp = [];
    def listaPagto = [];
    def listaPrestacoes = [];
    def totalComprov = 0;
    //pegando os parametros orçamentários do exercicio
    configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);

    //pegando os ids das configurações do exercicio retornada pelo componente
    def idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
    def idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};

    //pegando as formatações das mascaras de configurações do sistema
    def mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
    def mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);
    idEmpenho = empenho.id;
    entidade = empenho.entidade.nome;
    numero = empenho.numeroCadastro.numero;
    data = empenho.data;
    valor = empenho.valor;
    naturezaDespesa = utilitarios.formatarCampo(mascaraNaturezaDespesa,empenho.despesa.natureza.numero);
    descNaturezaDespesa = empenho.despesa.natureza.descricao;
    naturezaEmpenho = utilitarios.formatarCampo(mascaraNaturezaDespesa,empenho.natureza.numero);
    descNatureza = empenho.natureza.descricao;
    recurso = utilitarios.formatarCampo(mascaraRecurso,empenho.recursoVinculo.recurso.numero);
    descRecurso = empenho.recursoVinculo.recurso.descricao;
    especificacao = empenho.especificacao;
    acao = empenho.despesa.acao.numero;
    descAcao = empenho.despesa.acao.descricao;
    tipo = "";
    identificador = empenho.identificador;
    /*FIM DOS COMPONENTES*/
    nomeResponsavel = "";
    idCredor = "";
    cpfCnpjCredor = "";
    cpfResponsavel = "";

    ehConvenio = "N";
    if(empenho.identificador in ["CONVENIO"]){ehConvenio = "S";}

    if(empenho.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO"]){
        idCredor   = empenho.credor.id;
        nomeCredor = empenho.credor.nome;
        if(empenho.credor.tipo == "FISICA"){
            cpfCnpjCredor = empenho.credor.credorFisica.pessoaFisica.cpf;
            cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
            tipo = "F";
        }else{
            nomeResponsavel = empenho.credor.credorJuridica.responsavel.nome;
            cpfResponsavel = empenho.credor.credorJuridica.responsavel.pessoaFisica.cpf;
            cpfResponsavel = utilitarios.formatacoesUtilitarias("CPF",cpfResponsavel);
            cpfCnpjCredor = empenho.credor.credorJuridica.pessoaJuridica.cnpj;
            cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
            tipo = "J";
        }
    }else{
        if(empenho.identificador in ["DIARIA"]){
            idCredor   = empenho.diaria.credor.id;
            nomeCredor = empenho.diaria.credor.nome;
            if(empenho.diaria.credor.tipo == "FISICA"){
                cpfCnpjCredor = empenho.diaria.credor.credorFisica.pessoaFisica.cpf;
                cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
                tipo = "F";
            }else{
                nomeResponsavel = empenho.diaria.credor.credorJuridica.responsavel.nome;
                cpfResponsavel = empenho.diaria.credor.credorJuridica.responsavel.pessoaFisica.cpf;
                cpfResponsavel = utilitarios.formatacoesUtilitarias("CPF",cpfResponsavel);
                cpfCnpjCredor = empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj;
                cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
                tipo = "J";
            }
        }else{
            if(empenho.identificador in ["PRECATORIO"]){
                idCredor   = empenho.precatorio.credor.id;
                nomeCredor = empenho.precatorio.credor.nome;
                if(empenho.precatorio.credor.tipo == "FISICA"){
                    cpfCnpjCredor = empenho.precatorio.credor.credorFisica.pessoaFisica.cpf;
                    cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
                    tipo = "F";
                }else{
                    nomeResponsavel = empenho.precatorio.credor.credorJuridica.responsavel.nome;
                    cpfResponsavel = empenho.precatorio.credor.credorJuridica.responsavel.pessoaFisica.cpf;
                    cpfResponsavel = utilitarios.formatacoesUtilitarias("CPF",cpfResponsavel);
                    cpfCnpjCredor = empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj;
                    cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
                    tipo = "J";
                }
            }else{
                if(empenho.identificador in ["DIVIDA"]){
                    idCredor   = empenho.divida.credor.id;
                    nomeCredor = empenho.divida.credor.nome;
                    if(empenho.divida.credor.tipo == "FISICA"){
                        cpfCnpjCredor = empenho.divida.credor.credorFisica.pessoaFisica.cpf;
                        cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
                        tipo = "F";
                    }else{
                        nomeResponsavel = empenho.divida.credor.credorJuridica.responsavel.nome;
                        cpfResponsavel = empenho.divida.credor.credorJuridica.responsavel.pessoaFisica.cpf;
                        cpfResponsavel = utilitarios.formatacoesUtilitarias("CPF",cpfResponsavel);
                        cpfCnpjCredor = empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj;
                        cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
                        tipo = "J";
                    }
                }
            }
        }
    }

    enderecoCredor = "";
    cidadeCredor = "";
    ufCredor = "";
    cep = "";
    //ENDERECO DO CREDOR
    fonteEndereco    = Dados.contabilidade.v1.enderecos;
    camposEndereco   = "municipio(nome),logradouro(nome,cep),numero,municipio.estado(nome,uf)"
    criterioEndereco = "credor.id = $idCredor"
    //imprimir camposEndereco;
    //imprimir criterioEndereco;

    fonteEndereco = fonteEndereco.busca(campos:camposEndereco,criterio: criterioEndereco);
    for(enderecos in fonteEndereco){
        enderecoCredor = (enderecos.logradouro.nome + " - " + enderecos.numero);
        cidadeCredor   = enderecos.municipio.nome;
        ufCredor       = enderecos.municipio.estado.uf;
        cep = enderecos.logradouro.cep;
        break;
    }

    
    //ORDENADOR DA DESPESA
    def ordenador = "";
    dtEmp = empenho.data.formatar('yyyy-MM-dd')
    def fonteOrdenador    = Dados.contabilidade.v1.ordenadoresDespesas.organogramas.periodos;
    def camposOrdenador   = "organogramaOrdenador.organograma.id, organogramaOrdenador.ordenador.nome, organogramaOrdenador.ordenador.cpf, dataInicial, dataFinal, motivo"
    criterioOrdenador = "(organogramaOrdenador.organograma.id = $empenho.despesa.organograma.id or organogramaOrdenador.organograma.id = $empenho.despesa.organograma.organogramaPai.id)"
    criterioOrdenador += " and dataInicial <= $dtEmp"    
    
    fonteOrdenador = fonteOrdenador.busca(campos:camposOrdenador, criterio: criterioOrdenador);
    for(ordena in fonteOrdenador){
    	dataFinal = ordena.dataFinal.formatar('yyyy-MM-dd')      
        if(ordena.motivo?:"" != "" && dataFinal < dtEmp){continue}     
        ordenador = ordena.organogramaOrdenador.ordenador.nome?:null;
        break;
    }

    //ANULAÇÃO DE EMPENHOS
    def valorAnlEmp = 0;
    def numeroAnlEmp = "";
    def motivoAnlEmp = "";

    def fonteAnlEmpenhos    = Dados.contabilidade.v1.anulacoes.empenhos;
    def camposAnlEmpenhos   = "empenho.id,numeroCadastro.numero, anulacao(valor, data), anulacao.motivo"
    def criterioAnlEmpenhos = "empenho.id = $idEmpenho"

    fonteAnlEmpenhos = fonteAnlEmpenhos.busca(campos:camposAnlEmpenhos,criterio: criterioAnlEmpenhos);
    for(anlEmp in fonteAnlEmpenhos){
        //listaAnlEmp = [];
        valorAnlEmp = anlEmp.anulacao.valor;
        numeroAnlEmp = anlEmp.numeroCadastro.numero;
        dataAnlEmp = anlEmp.anulacao.data;
        motivoAnlEmp = anlEmp.anulacao.motivo;

        listaAnlEmp << [valorAnlEmp: valorAnlEmp,
                        numeroAnlEmp: numeroAnlEmp,
                        dataAnlEmp: dataAnlEmp,
                        motivoAnlEmp: motivoAnlEmp];
    }

    def somaAnlEmp = 0;

    for(item in listaAnlEmp){
        somaAnlEmp = somaAnlEmp + item.valorAnlEmp;
    }


    //PAGAMENTOS DOS EMPENHOS
    fontePagamentos    = Dados.contabilidade.v1.pagamentosEmpenhos;
    camposPagamento   = "id,empenho.id,numeroCadastro.numero,valorTotalPagamento"
    criterioPagamento = "empenho.id = $idEmpenho"
    //imprimir "criterioPagamento >> " + criterioPagamento;
    listaPagto = [];
    listaIds = [];

    fontePagamentos = fontePagamentos.busca(campos:camposPagamento,criterio: criterioPagamento);
    for(pag in fontePagamentos){
        listaComprov = [];
        //listaPrestacoes = [];
        //listaAnlEmp = [];
        //listaPagto = [];
        idPag = 0;
        numeroPag = 0;
        valorPag = 0;
        AnlvalorPag = 0;
        numeroAnulacao = 0;
        AnlvalorPagLista = 0;


        idPag = pag.id;
        //imprimir "idPag>> $idPag"

        listaIds << [idPag];
        //imprimir "listaIds>> $listaIds"

        //ANULAÇÃO DE PAGAMENTOS DOS EMPENHOS
        fonteAnlPagamentos    = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;
        camposAnlPagamento   = "pagamento.id,numeroCadastro.numero,valorAnulacaoBaixa, anulacao.data"
        criterioAnlPagamento = "pagamento.id = $idPag"
        //imprimir "ANULACAO >> " + criterioAnlPagamento

        fonteAnlPagamentos = fonteAnlPagamentos.busca(campos:camposAnlPagamento,criterio: criterioAnlPagamento);
        for(Anlpag in fonteAnlPagamentos){
            AnlvalorPag = 0.00 // Anlpag.valorAnulacaoBaixa;
            numeroAnulacao = null //Anlpag.numeroCadastro.numero;
            dataAnulacao = null //Anlpag.anulacao.data;
            //imprimir "AnlvalorPag >> " + AnlvalorPag
            //imprimir "numeroAnulacao >> " + numeroAnulacao
            //imprimir "dataAnulacao >> " + dataAnulacao
            AnlvalorPagLista = AnlvalorPagLista + Anlpag.valorAnulacaoBaixa;        
        }
        
        fonteComprovantes = Dados.contabilidade.v1.comprovantes.prestacoesContas;
        camposComprovantes = "prestacaoContas.adiantamentoDiaria.pagamento.id,comprovanteVinculo.comprovante.numero,comprovanteVinculo.valor,"
        camposComprovantes +="comprovanteVinculo.comprovante(valor,tipo(tipoPadrao,descricao)),prestacaoContas.dataPrestacao,"
        camposComprovantes +="prestacaoContas.adiantamentoDiaria.pagamento.valorTotalPagamento";
        criterioComprovantes = "prestacaoContas.adiantamentoDiaria.pagamento.id = $idPag";
        //imprimir "COMPROVANTES >> " + criterioComprovantes;

        fonteComprovantes = fonteComprovantes.busca(campos:camposComprovantes,criterio:criterioComprovantes)

        if (ehConvenio == "N"){
            def count = 0
            for(comprov in fonteComprovantes){
                count++
                if (count == 1){
                    saldo = comprov.prestacaoContas.adiantamentoDiaria.pagamento.valorTotalPagamento - comprov.comprovanteVinculo.valor - AnlvalorPagLista;
                }else{
                    saldo = saldo - comprov.comprovanteVinculo.valor;
                }

                if (count == 1){
                    totalComprov = comprov.comprovanteVinculo.valor;
                }else{
                    totalComprov = totalComprov + comprov.comprovanteVinculo.valor;
                }

                listaComprov << [numeroComprovante: comprov.comprovanteVinculo.comprovante.numero,
                                 valorComprovante: comprov.comprovanteVinculo.valor,
                                 tipoComprovante: comprov.comprovanteVinculo.comprovante.tipo.tipoPadrao,
                                 descComprovante: comprov.comprovanteVinculo.comprovante.tipo.descricao,
                                 saldo: saldo,
                                 totalComprov: totalComprov];
            } // FIM PERCORRER COMPROVANTES

            somaSaldoComprovar = 0;

            for (item in listaComprov){
                somaComprov = item.totalComprov;
                somaSaldoComprovar = item.saldo;
            }
        }

        aux = somaComprov;
        def fonteComprovantesConvenios = Dados.convenio.v1.comprovantesConveniosRepassadoPrestacaoContas;
        def camposComprovantesConvenios = "entidade(id), prestacaoContas(dataPrestacao, valorPrestacao, id, pagamentoConvenioRepassado(id, idPagamentoContabil, numero, valor, situacaoPrestacaoConta, valorPrestacoes, data)), comprovante(numero, valorLiquido, serie, tipo(descricao,tipoPadrao)), valor"
        def filtroComprovantesConvenios = "entidade.id = $p_entidade and prestacaoContas.pagamentoConvenioRepassado.idPagamentoContabil = $idPag"
        imprimir "filtroComprovantesConvenios >> " + filtroComprovantesConvenios
       def dadosComprovantesConvenios = fonteComprovantesConvenios.busca(criterio: filtroComprovantesConvenios,campos: camposComprovantesConvenios)

        if (ehConvenio == "S"){
            def count = 0
            for(comprovConvenios in dadosComprovantesConvenios){
                count++
                //if (comprovConvenios.prestacaoContas.pagamentoConvenioRepassado.idPagamentoContabil == idPag){
                if (count == 1){
                    saldo = comprovConvenios.prestacaoContas.pagamentoConvenioRepassado.valor - comprovConvenios.valor;
                }else{
                    saldo = saldo - comprovConvenios.valor;
                }

                if (count == 1){
                    totalComprov = comprovConvenios.valor;
                }else{
                    totalComprov = totalComprov + comprovConvenios.valor;
                }

                listaComprov << [numeroComprovante: comprovConvenios.comprovante.numero,
                                 valorComprovante: comprovConvenios.valor,
                                 tipoComprovante: comprovConvenios.comprovante.tipo.tipoPadrao,
                                 descComprovante: comprovConvenios.comprovante.tipo.descricao,
                                 saldo: saldo,
                                 totalComprov: totalComprov];

                //}
            }

            somaComprov = 0;
            somaSaldoComprovar = 0;

            for(item in listaComprov){
                somaComprov = item.totalComprov;
                somaSaldoComprovar = item.saldo;
            }

        } // FIM PERCORRER COMPROVANTES CONVÊNIOS

        aux = somaComprov;

        listaPagto << [AnlvalorPagLista: AnlvalorPagLista,
                       numeroPag: pag.numeroCadastro.numero,
                       valorPag: pag.valorTotalPagamento,
                       listaComprov: listaComprov,
                       aux: aux];
    }/*FIM DA BUSCA PAGAMENTOS*/

    somaPagto = 0;
    somaAnlPagto = 0;
    somaComprov = 0;
    for (item in listaPagto){
        somaPagto = somaPagto + item.valorPag;
        somaAnlPagto = somaAnlPagto + item.AnlvalorPagLista;
        somaComprov = somaComprov + item.aux;
    }

    listaIds = ("" + listaIds).expressao(~/[\[\]]/).substituirPor("");

    somaPrestacao = 0;


    fontePrestacoes = Dados.contabilidade.v1.prestacoesContasAdiantamentos;
    camposPrestacoes = "entidade.id, adiantamento.pagamento.id, adiantamento.entidade.id,"
    camposPrestacoes +="dataPrestacao, valor, numeroCadastro.numero, adiantamento.pagamento.valorTotalPagamento"
    criterioPrestacoes = "adiantamento.pagamento.empenho.id = $idEmpenho";
    //imprimir "Prestacoes >> " + criterioPrestacoes;

    fontePrestacoes = fontePrestacoes.busca(campos:camposPrestacoes,criterio:criterioPrestacoes)

    if (ehConvenio == "N"){
        for(prestacoes in fontePrestacoes){

            listaPrestacoes << [
                    numeroPrestacao : prestacoes.numeroCadastro.numero,
                    valorPrestacao : prestacoes.valor,
                    dataPrestacaoContas : prestacoes.dataPrestacao
            ];
        }

        somaPrestacao = 0;
        for (item in listaPrestacoes){
            somaPrestacao = somaPrestacao + item.valorPrestacao;
        }
    }

    def fonteConveniosRepassadoPrestacaoContas = Dados.convenio.v1.conveniosRepassadoPrestacaoContas;
    def camposPrestacaoConv = "entidade.id, valorPrestacao, dataPrestacao, pagamentoConvenioRepassado.numero, pagamentoConvenioRepassado.idPagamentoContabil, pagamentoConvenioRepassado.convenioRepassado.convenio.numeroConvenio"
    def criteriosPrestacaoConv = "entidade.id = $p_entidade"
    if(listaIds) {
      criteriosPrestacaoConv += " and pagamentoConvenioRepassado.idPagamentoContabil in ($listaIds)";
    }else{
      criteriosPrestacaoConv += " and pagamentoConvenioRepassado.idPagamentoContabil in (0)";
    }

    dadosConveniosRepassadoPrestacaoContas = fonteConveniosRepassadoPrestacaoContas.busca(campos: camposPrestacaoConv, criterio: criteriosPrestacaoConv)

    if (ehConvenio == "S"){
        for(itemConveniosRepassadoPrestacaoContas in  dadosConveniosRepassadoPrestacaoContas) {

            listaPrestacoes << [
                    numeroPrestacao : itemConveniosRepassadoPrestacaoContas.pagamentoConvenioRepassado.convenioRepassado.convenio.numeroConvenio,
                    valorPrestacao : itemConveniosRepassadoPrestacaoContas.valorPrestacao,
                    dataPrestacaoContas : itemConveniosRepassadoPrestacaoContas.dataPrestacao
            ];
        }

        for (item in listaPrestacoes){
            somaPrestacao = somaPrestacao + item.valorPrestacao;
        }
    }

    fonte.inserirLinha([
            numero : numero,
            data : data,
            valor : valor,
            naturezaEmpenho : naturezaEmpenho,
            descNatureza : descNatureza,
            recurso : recurso,
            especificacao : especificacao,
            acao : acao,
            descAcao : descAcao,
            enderecoCredor:enderecoCredor,
            cidadeCredor: cidadeCredor,
            nomeCredor: nomeCredor,
            cpfCnpjCredor: cpfCnpjCredor,
            descNaturezaDespesa: descNaturezaDespesa,
            entidade: entidade,
            naturezaDespesa: naturezaDespesa,
            cep: utilitarios.formatacoesUtilitarias("CEP",cep),
            nomeResponsavel: nomeResponsavel,
            cpfResponsavel: cpfResponsavel,
            descRecurso: descRecurso,
            tipo: tipo,
            ordenador: ordenador,
            identificador: identificador,
            listaAnlEmp: listaAnlEmp,
            somaAnlEmp: somaAnlEmp,
            listaPagto: listaPagto,
            somaPagto: somaPagto,
            somaAnlPagto: somaAnlPagto,
            somaComprov : somaComprov,
            somaSaldoComprovar: somaSaldoComprovar,
            listaPrestacoes: listaPrestacoes,
            somaPrestacao: somaPrestacao,
            AnlvalorPag: AnlvalorPag,
            numeroAnulacao: numeroAnulacao,
            dataAnulacao: dataAnulacao,
            idPag: idPag,
            idEmpenho: idEmpenho,
            dataPrestacao: dataPrestacao,
    		listaAssinaturas: listaAssinaturas,
            siaficIdentificacao: siaficIdentificacao,
            observacao: observacao
    ]);
}
// retornar fonte de dados
retornar fonte