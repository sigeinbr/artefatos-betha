fonteBaixasAutomaticas = Dados.tributosServices.v1.baixasAutomaticas;
fonteConvenios = Dados.tributos.v2.convenios;
servicoApi = 'buscaBaixa' ;
arquivoNexxera  = '';
executaServico =  importar 'executa_nexxera';
anoExercicio = Datas.formatar(parametros?.anoExercicio?.valor, 'yyyy');
retornoNexxera = executaServico.retornaRegistro(servicoApi,anoExercicio,arquivoNexxera);
nroLinha = 0;
buscaArquivoNexxera = retornoNexxera.registro.find{it.in_mailbox == true};
contador = 0;
nroLinha = 0;
anoExercicio = '' ;
padrao = '' ;
se(buscaArquivoNexxera){
servicoApi = 'leArquivo' ;
arquivoNexxera  = buscaArquivoNexxera.filename;
retornoNexxera = executaServico.retornaRegistro(servicoApi,anoExercicio,arquivoNexxera);
arquivo = Arquivo.ler(retornoNexxera.registro, 'txt')
percorrer(enquanto: { arquivo.contemProximaLinha() }) {
    nroLinha = nroLinha + 1;
    linha = arquivo.lerLinha();
    se (linha.tamanho() == 240  ){
        padrao = 'CNAB';
        se (linha.subTexto(7, 1) == '0') {
            dataArquivo = linha.subTexto(147,4) + '-' + linha.subTexto(145,2) + '-' + linha.subTexto(143,2);
            nroArquivo = linha.subTexto(157,6);
            convenioNumero =linha.subTexto(32,6);
            convenioNumero =  convenioNumero.toInteger();
            filtroConvenios = "nroConvenio = '$convenioNumero' and disponivel = 'SIM' "
            dadosConvenios = fonteConvenios.busca(criterio: filtroConvenios,primeiro:true)
            se(!dadosConvenios){
                Notificacao.nova('Número de convenio ' + convenioNumero + ' não encontrado, por favor verifique os dados do cadastro de convênios!')
                        .para(usuario.id)
                        .enviar()
                suspender("Número de convenio "+ convenioNumero + " não encontrado, por favor verifique os dados do cadastro de convênios!")
            }
            dadosBaixaAutomatica = [
                    dataArquivo: dataArquivo,
                    nomeArquivoReduzido: buscaArquivoNexxera.filename,
                    situacao: 0,
                    nroArquivo: nroArquivo,
                    convenioId: dadosConvenios.id, //deve ser um convenio valido - possuir ou nao a homologacao automatica
                    protocoloExecucao: Execucao.atual.protocolo //resgata o protocolo de execucao atual
            ];
            imprimir 'dadosBaixaAutomatica: ' + dadosBaixaAutomatica;
            baixaAutomatica = fonteBaixasAutomaticas.cria(conteudo: dadosBaixaAutomatica);
        } senao {
            se ((linha.subTexto(13,1) == 'T') && (linha.subTexto(15,2) == '06' || linha.subTexto(15, 2) == '09') &&  padrao == 'CNAB') {
                nroBaixa = linha.subTexto(47,9);
                nroBaixa = Numeros.numero(nroBaixa);
            } senao {
                se ((linha.subTexto(13,1) == 'U') && (linha.subTexto(15,2) == '06' || linha.subTexto(15, 2) == '09') &&  padrao == 'CNAB') {
                    dataPagamento = linha.subTexto(137,8);
                    dataCredito = linha.subTexto(145,8);
                    dataPagamento = dataPagamento.subTexto(4,4) + '-' + dataPagamento.subTexto(2,2) + '-' + dataPagamento.subTexto(0,2);
                    dataCredito = dataCredito.subTexto(4,4) + '-' + dataCredito.subTexto(2,2) + '-' + dataCredito.subTexto(0,2);
                    valorPago = linha.subTexto(77,15);
                    valorPago = Numeros.numero(valorPago)/100;
                    dadosBaixa = [
                            nroLinha: nroLinha-1,
                            nroBaixa: nroBaixa,
                            dataCredito: dataCredito,
                            dataPagamento: dataPagamento,
                            nroArquivo: nroArquivo,
                            dataArquivo: dataArquivo,
                            valorPago: valorPago
                    ];
                    imprimir 'Dados da Baixa: ' + dadosBaixa;
                    Dados.arrecadacao.v1.baixaAutomaticaPagamentos.cria(parametros: [baixaAutomaticaId:baixaAutomatica.id], conteudo: dadosBaixa);
                }
            }
        }
    }senao{ //Final 240
        se(linha.tamanho() == 150){
            padrao = 'FEBRABAN';
            se (linha.subTexto(0, 1) == 'A') { //Verifica o primeiro caracter da linha.
                dataArquivo = linha.subTexto(65,8);
                nroArquivo = linha.subTexto(73,6);
                dataArquivo = dataArquivo.subTexto(0,4) + '-' + dataArquivo.subTexto(4,2) + '-' +  dataArquivo.subTexto(6,2);
                convenioNumero =linha.subTexto(2,20);
                convenioNumero = convenioNumero.trim();
                filtroConvenios = "nroConvenio = '$convenioNumero' and disponivel = 'SIM' "
                dadosConvenios = fonteConvenios.busca(criterio: filtroConvenios,primeiro:true)
                dadosBaixaAutomatica = [
                        dataArquivo: dataArquivo,
                        nomeArquivoReduzido: buscaArquivoNexxera.filename,
                        situacao: 0,
                        nroArquivo: nroArquivo,
                        convenioId: dadosConvenios.id, //deve ser um convenio valido - possuir ou nao a homologacao automatica
                        protocoloExecucao: Execucao.atual.protocolo //resgata o protocolo de execucao atual
                ];
                imprimir 'dadosBaixaAutomatica: ' + dadosBaixaAutomatica;
                baixaAutomatica = fonteBaixasAutomaticas.cria(conteudo: dadosBaixaAutomatica);
            } senao {
                se (linha.subTexto(0, 1) == 'G' && padrao == 'FEBRABAN') {
                    NroSegmento = linha.subTexto(38,1);
                    se (NroSegmento == '1'){
                        dataPagamento = linha.subTexto(21,8);
                        dataPagamento = dataPagamento.subTexto(0,4) + '-' + dataPagamento.subTexto(4,2) + '-' + 			  dataPagamento.subTexto(6,2);
                        dataCredito   = linha.subTexto(29,8);
                        dataCredito   = dataCredito.subTexto(0,4) + '-' + dataCredito.subTexto(4,2) + '-' + dataCredito.subTexto(6,2);
                        valorPago     = linha.subTexto(81,12);
                        valorPago     = Numeros.numero(valorPago)/100;
                        codBarras     = linha.subTexto(37, 44);
                        nroBaixa      = codBarras.subTexto(27,9);
                        nroBaixa      = Numeros.numero(nroBaixa);
                    }
                    se (NroSegmento == '5' && padrao == 'FEBRABAN') {
                        dataPagamento = linha.subTexto(21,8);
                        dataPagamento = dataPagamento.subTexto(0,4) + '-' + dataPagamento.subTexto(4,2) + '-' + 			  dataPagamento.subTexto(6,2);
                        dataCredito   = linha.subTexto(29,8);
                        dataCredito   = dataCredito.subTexto(0,4) + '-' + dataCredito.subTexto(4,2) + '-' + dataCredito.subTexto(6,2);
                        valorPago     = linha.subTexto(81,12);
                        valorPago     = Numeros.numero(valorPago)/100;
                        codBarras     = linha.subTexto(37, 44);
                        nroBaixa      = codBarras.subTexto(33,8);
                        nroBaixa      = Numeros.numero(nroBaixa);
                    }

                    se  (NroSegmento == '6' && padrao == 'FEBRABAN'){
                        dataPagamento = linha.subTexto(21,8);
                        dataPagamento = dataPagamento.subTexto(0,4) + '-' + dataPagamento.subTexto(4,2) + '-' + 			  dataPagamento.subTexto(6,2);
                        dataCredito   = linha.subTexto(29,8);
                        dataCredito   = dataCredito.subTexto(0,4) + '-' + dataCredito.subTexto(4,2) + '-' + dataCredito.subTexto(6,2);
                        valorPago     = linha.subTexto(81,12);
                        valorPago     = Numeros.numero(valorPago)/100;
                        codBarras     = linha.subTexto(37, 44);
                        nroBaixa      = codBarras.subTexto(35,9);
                        nroBaixa      = Numeros.numero(nroBaixa);
                    }

                    dadosBaixa = [
                            dataArquivo: dataArquivo,
                            dataCredito: dataCredito,
                            dataPagamento: dataPagamento,
                            nroArquivo: nroArquivo,
                            nroBaixa: nroBaixa,
                            nroLinha: nroLinha,
                            valorPago: valorPago
                    ];
                    imprimir dadosBaixa;
                    Dados.arrecadacao.v1.baixaAutomaticaPagamentos.cria(parametros: [baixaAutomaticaId:baixaAutomatica.id], conteudo: dadosBaixa);

                }
            }
        }
    }//fechaarquivos

 }
}  
   

