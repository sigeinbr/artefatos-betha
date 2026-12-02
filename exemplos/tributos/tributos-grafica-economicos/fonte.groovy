enumerador = importar("enumerador");
cpfcnpjFormatado = importar 'formata_cpfcnpj';
FONTE_TRIBUTOS = Dados.tributos.v2;
FONTE_ARRECADACAO = Dados.arrecadacao.v1;

checkNull = { valor ->
    checked = '';
    se(valor) {
        checked = valor;
    }
    return checked;
}

criarNovoArquivo = { fileName, firstLine ->
    arq = Arquivo.novo(fileName, 'txt', [encoding: 'iso-8859-1']);
    arq.escrever(firstLine);
    arq.novaLinha();
    return arq;
}

buscaCamposAdicionaisEconomicos = { criterio, idEconomico, ano ->
    valorCamposAdicionais = [];
    camposAdicionais = FONTE_TRIBUTOS.economico.camposAdicionais.busca(criterio: filtroCamposAdicionais, parametros: ["idEconomico": idEconomico, "ano": ano]);

    percorrer(camposAdicionais) { bce ->

        se(bce.agrupamento.descricao == infoAgrupamento) {
            se(enumerador.converter(bce.campoAdicional.tipo).valor != 'TEXTO'
                    && enumerador.converter(bce.campoAdicional.tipo).valor != 'LISTA_SELECAO'
                    && enumerador.converter(bce.campoAdicional.tipo).valor != 'MULTIPLA_SELECAO'
                    && bce.vlCampo
                    && bce.vlCampo > 0) {
                valorCamposAdicionais << [titulo: bce.campoAdicional.titulo, valor: bce.vlCampo];
            } senao {
                se((enumerador.converter(bce.campoAdicional.tipo).valor == 'LISTA_SELECAO'
                        || enumerador.converter(bce.campoAdicional.tipo).valor == 'MULTIPLA_SELECAO')
                        && bce.opcoes?.trim()) {
                    valorCamposAdicionais << [titulo: bce.campoAdicional.titulo, valor: bce.opcoes];
                }
                se(enumerador.converter(bce.campoAdicional.tipo).valor == 'TEXTO' && bce.texto?.trim()) {
                    valorCamposAdicionais << [titulo: bce.campoAdicional.titulo, valor: bce.texto];
                }
            }
            se(bce.dhCampo != null && Datas.diferencaDias(bce.dhCampo, Datas.data(1800, 1, 1)) != 0) {
                valorCamposAdicionais << [titulo: bce.campoAdicional.titulo, valor: bce.dhCampo];
            }
        }
    }
    return valorCamposAdicionais;
}

buscaCampo = { campos, criterio -> (campos.find { it.campo1 == criterio }?.campo2) }

tituloBce1 = 'Não Utilizado';
tituloBce13 = 'Não Utilizado';
tituloBce2 = 'Não Utilizado';
tituloBce14 = 'Não Utilizado';
tituloBce3 = 'Não Utilizado';
tituloBce15 = 'Não Utilizado';
tituloBce4 = 'Não Utilizado';
tituloBce16 = 'Não Utilizado';
tituloBce5 = 'Não Utilizado';
tituloBce17 = 'Não Utilizado';
tituloBce6 = 'Não Utilizado';
tituloBce18 = 'Não Utilizado';
tituloBce7 = 'Não Utilizado';
tituloBce19 = 'Não Utilizado';
tituloBce8 = 'Não Utilizado';
tituloBce20 = 'Não Utilizado';
tituloBce9 = 'Não Utilizado';
tituloBce21 = 'Não Utilizado';
tituloBce10 = 'Não Utilizado';
tituloBce22 = 'Não Utilizado';
tituloBce11 = 'Não Utilizado';
tituloBce23 = 'Não Utilizado';
tituloBce12 = 'Não Utilizado';
tituloBce24 = 'Não Utilizado';
validaLancamento = 0;

esquema = [
        quantidadeGuias     : Esquema.inteiro,
        quantidadeEconomicos: Esquema.inteiro,
];

// Versão do layout
infoVersao = Caracteres.repetir("0", 4 - ("" + 'V2.3'.subTexto(0, 4)).tamanho()) + 'V2.3'.subTexto(0, 4);

/* Busca dados da tabela auxiliar  */
buscaTabCarne = FONTE_TRIBUTOS.tabelasAuxiliares.busca(criterio: "descricao = 'Econômicos - Mensagens carnê - V 2.3'", primeiro: true);
codigoInfoCarne = buscaTabCarne.codigoTabelaAuxiliar;
se(codigoInfoCarne == null) {
    codigoInfoCarne = 0
}

buscaInfoCarne = FONTE_ARRECADACAO.registrosTabelasAuxiliares.busca(parametros: [iTabelaAuxiliar: codigoInfoCarne]);

// Informações a serem demonstradas em capa de carnês

infoCapa1 = checkNull(buscaCampo(buscaInfoCarne, 'Capa1'));
infoContraCapa1 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa1'));
infoCotaUnica1 = checkNull(buscaCampo(buscaInfoCarne, 'Cota única1'));
infoParcela1 = checkNull(buscaCampo(buscaInfoCarne, 'Parcela1'));
infoNotificacao1 = checkNull(buscaCampo(buscaInfoCarne, 'Notificação1'));
imagemCadastral1 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem Cadastral1'));
infoCampoInstrucao1 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução1'));
campoAdicionalBce1 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce1'));
campoAdicionalBce13 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce13'));
infoCapa2 = checkNull(buscaCampo(buscaInfoCarne, 'Capa2'));
infoContraCapa2 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa2'));
infoCotaUnica2 = checkNull(buscaCampo(buscaInfoCarne, 'Cota única2'));
infoParcela2 = checkNull(buscaCampo(buscaInfoCarne, 'Parcela2'));
infoNotificacao2 = checkNull(buscaCampo(buscaInfoCarne, 'Notificação2'));
imagemCadastral2 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem Cadastral2'));
infoCampoInstrucao2 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução2'));
campoAdicionalBce2 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce2'));
campoAdicionalBce14 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce14'));
infoCapa3 = checkNull(buscaCampo(buscaInfoCarne, 'Capa3'));
infoContraCapa3 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa3'));
infoCotaUnica3 = checkNull(buscaCampo(buscaInfoCarne, 'Cota única3'));
infoParcela3 = checkNull(buscaCampo(buscaInfoCarne, 'Parcela3'));
infoNotificacao3 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem Cadastral3'));
imagemCadastral3 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem Cadastral3'));
infoCampoInstrucao3 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução3'));
campoAdicionalBce3 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce3'));
campoAdicionalBce15 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce15'));
infoContraCapa4 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa4'));
infoCotaUnica4 = checkNull(buscaCampo(buscaInfoCarne, 'Cota única4'));
infoParcela4 = checkNull(buscaCampo(buscaInfoCarne, 'Parcela4'));
infoNotificacao4 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem Cadastral4'));
imagemCadastral4 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem Cadastral4'));
infoCampoInstrucao4 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução4'));
campoAdicionalBce4 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce4'));
campoAdicionalBce16 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce16'));
infoContraCapa5 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa5'));
infoCotaUnica5 = checkNull(buscaCampo(buscaInfoCarne, 'Cota única5'));
infoParcela5 = checkNull(buscaCampo(buscaInfoCarne, 'Parcela5'));
infoNotificacao5 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem Cadastral5'));
imagemCadastral5 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem Cadastral5'));
infoCampoInstrucao5 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução5'));
campoAdicionalBce5 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce5'));
campoAdicionalBce17 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce17'));
infoContraCapa6 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa6'));
infoCotaUnica6 = checkNull(buscaCampo(buscaInfoCarne, 'Cota única6'));
infoParcela6 = checkNull(buscaCampo(buscaInfoCarne, 'Parcela6'));
infoCampoInstrucao6 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução6'));
campoAdicionalBce6 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce6'));
campoAdicionalBce18 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce18'));
infoContraCapa7 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa7'));
infoCampoInstrucao7 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução7'));
campoAdicionalBce7 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce7'));
campoAdicionalBce19 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce19'));
infoContraCapa8 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa8'));
infoCampoInstrucao8 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução8'));
campoAdicionalBce8 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce8'));
campoAdicionalBce20 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce20'));
infoContraCapa9 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa9'));
infoCampoInstrucao9 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução9'));
campoAdicionalBce9 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce9'));
campoAdicionalBce21 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce21'));
infoContraCapa10 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa10'));
infoCampoInstrucao10 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução10'));
campoAdicionalBce10 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce10'));
campoAdicionalBce22 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce22'));
infoContraCapa11 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa11'));
infoCampoInstrucao11 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução11'));
campoAdicionalBce11 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce11'));
campoAdicionalBce23 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce23'));
infoContraCapa12 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa12'));
infoCampoInstrucao12 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução12'));
campoAdicionalBce12 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce12'));
campoAdicionalBce24 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem bce24'));
infoContraCapa13 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa13'));
infoCampoInstrucao13 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução13'));
infoContraCapa14 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa14'));
infoCampoInstrucao14 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução14'));
infoContraCapa15 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa15'));
infoCampoInstrucao15 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução15'));
infoContraCapa16 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa16'));
infoCampoInstrucao16 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução16'));
infoContraCapa17 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa17'));
infoCampoInstrucao17 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução17'));
infoContraCapa18 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa18'));
infoCampoInstrucao18 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução18'));
infoContraCapa19 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa19'));
infoCampoInstrucao19 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução19'));
infoContraCapa20 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa20'));
infoCampoInstrucao20 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução20'));
infoCampoInstrucao21 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução21'));
infoCampoInstrucao22 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução22'));
infoCampoInstrucao23 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução23'));
infoCampoInstrucao24 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução24'));
infoAgrupamento = checkNull(buscaCampo(buscaInfoCarne, 'Informe o agrupamento dos campos adicionais a serem demonstrados'));
nomeArquivoUsuario = checkNull(buscaCampo(buscaInfoCarne, 'Nome do arquivo'));
utilizaSequencial = checkNull(buscaCampo(buscaInfoCarne, 'Defina se o nome do arquivo conterá o sequencial demonstrado (Sim ou Não)'));
ordenacao = checkNull(buscaCampo(buscaInfoCarne, 'Defina a ordem que será inserido os dados no arquivo (Nome do contribuinte ou Código do contribuinte)'));
tituloJuntovalor = checkNull(buscaCampo(buscaInfoCarne, 'Defina se o titulo do campos adicional será inserido no arquivo  (Sim ou Não)'));
limiteLinhas = checkNull(buscaCampo(buscaInfoCarne, 'Defina o limite de linhas do arquivo'));
representaBarras = checkNull(buscaCampo(buscaInfoCarne, 'Defina se será demonstrado no arquivo o código de barras ou a representação numérica (Código de barras ou Representação numérica)'));
enderecoEntrega = checkNull(buscaCampo(buscaInfoCarne, 'Defina o endereço do carnê (Contribuinte ou Correspondência)'));

se(ordenacao == "Nome do contribuinte") {
    ordem = "contribuinte.nome asc";
} senao {
    ordem = "contribuinte.codigo asc";
}

seq = 0;
listaSeq = [];

buscaTabSequencial = FONTE_TRIBUTOS.tabelasAuxiliares.busca(criterio: "descricao = 'Econômicos - Sequencial envio arquivos gráficas - V 2.2'", primeiro: true);
codTab = buscaTabSequencial.codigoTabelaAuxiliar;

se(codTab == null) {
    codTab = 0
}

buscaSequencialArquivo = FONTE_ARRECADACAO.registrosTabelasAuxiliares.busca(parametros: [iTabelaAuxiliar: codTab]);

ultimo = buscaSequencialArquivo.collect { d -> d.campo2 }.max();

se(ultimo != null) {
    seq = Numeros.numero(ultimo) + 1;
}

sequenciaFormatada = Caracteres.repetir("0", 4 - ("" + seq.toString()).tamanho()) + seq.toString();

se(utilizaSequencial == "sim") {
    nomeArquivo = nomeArquivoUsuario + sequenciaFormatada + Datas.ano(Datas.hoje()) + '.txt';
} senao {
    nomeArquivo = nomeArquivoUsuario + Datas.formatar(Datas.hoje(), 'MMYYYY') + '.txt';
}

campoLivre = '';
espaco = '';
qtdRec = 0;
nomeCorrespons = '';
cpfcnpjPropri = '';
englob = 0;
linhaAtual = 0;
/*Monta o header do arquivo*/
primeiraLinha = Caracteres.repetir("0", 4 - ("" + infoVersao.subTexto(0, 4)).tamanho()) + infoVersao.subTexto(0, 4) + infoCapa1;
primeiraLinha += Caracteres.repetir(" ", 90 - ("" + infoCapa1).tamanho()) + infoCapa2 + Caracteres.repetir(" ", 90 - ("" + infoCapa2).tamanho());
primeiraLinha += infoCapa3 + Caracteres.repetir(" ", 90 - ("" + infoCapa3).tamanho()) + infoContraCapa1 + Caracteres.repetir(" ", 90 - ("" + infoContraCapa1).tamanho());
primeiraLinha += infoContraCapa2 + Caracteres.repetir(" ", 90 - ("" + infoContraCapa2).tamanho()) + infoContraCapa3 + Caracteres.repetir(" ", 90 - ("" + infoContraCapa3).tamanho());
primeiraLinha += infoContraCapa4 + Caracteres.repetir(" ", 90 - ("" + infoContraCapa4).tamanho()) + infoContraCapa5 + Caracteres.repetir(" ", 90 - ("" + infoContraCapa5).tamanho());
primeiraLinha += infoContraCapa6 + Caracteres.repetir(" ", 90 - ("" + infoContraCapa6).tamanho()) + infoContraCapa7 + Caracteres.repetir(" ", 90 - ("" + infoContraCapa7).tamanho());
primeiraLinha += infoContraCapa8 + Caracteres.repetir(" ", 90 - ("" + infoContraCapa8).tamanho()) + infoContraCapa9 + Caracteres.repetir(" ", 90 - ("" + infoContraCapa9).tamanho());
primeiraLinha += infoContraCapa10 + Caracteres.repetir(" ", 90 - ("" + infoContraCapa10).tamanho()) + infoContraCapa11 + Caracteres.repetir(" ", 90 - ("" + infoContraCapa11).tamanho());
primeiraLinha += infoContraCapa12 + Caracteres.repetir(" ", 90 - ("" + infoContraCapa12).tamanho()) + infoContraCapa13 + Caracteres.repetir(" ", 90 - ("" + infoContraCapa13).tamanho());
primeiraLinha += infoContraCapa14 + Caracteres.repetir(" ", 90 - ("" + infoContraCapa14).tamanho()) + infoContraCapa15 + Caracteres.repetir(" ", 90 - ("" + infoContraCapa15).tamanho());
primeiraLinha += infoContraCapa16 + Caracteres.repetir(" ", 90 - ("" + infoContraCapa16).tamanho()) + infoContraCapa17 + Caracteres.repetir(" ", 90 - ("" + infoContraCapa17).tamanho());
primeiraLinha += infoContraCapa18 + Caracteres.repetir(" ", 90 - ("" + infoContraCapa18).tamanho()) + infoContraCapa19 + Caracteres.repetir(" ", 90 - ("" + infoContraCapa19).tamanho());
primeiraLinha += infoContraCapa20 + Caracteres.repetir(" ", 90 - ("" + infoContraCapa20).tamanho()) + infoCotaUnica1 + Caracteres.repetir(" ", 90 - ("" + infoCotaUnica1).tamanho());
primeiraLinha += infoCotaUnica2 + Caracteres.repetir(" ", 90 - ("" + infoCotaUnica2).tamanho()) + infoCotaUnica3 + Caracteres.repetir(" ", 90 - ("" + infoCotaUnica3).tamanho());
primeiraLinha += infoCotaUnica4 + Caracteres.repetir(" ", 90 - ("" + infoCotaUnica4).tamanho()) + infoCotaUnica5 + Caracteres.repetir(" ", 90 - ("" + infoCotaUnica5).tamanho());
primeiraLinha += infoCotaUnica6 + Caracteres.repetir(" ", 90 - ("" + infoCotaUnica6).tamanho()) + infoParcela1 + Caracteres.repetir(" ", 90 - ("" + infoParcela1).tamanho());
primeiraLinha += infoParcela2 + Caracteres.repetir(" ", 90 - ("" + infoParcela2).tamanho()) + infoParcela3 + Caracteres.repetir(" ", 90 - ("" + infoParcela3).tamanho());
primeiraLinha += infoParcela4 + Caracteres.repetir(" ", 90 - ("" + infoParcela4).tamanho()) + infoParcela5 + Caracteres.repetir(" ", 90 - ("" + infoParcela5).tamanho());
primeiraLinha += infoParcela6 + Caracteres.repetir(" ", 90 - ("" + infoParcela6).tamanho()) + infoNotificacao1 + Caracteres.repetir(" ", 90 - ("" + infoNotificacao1).tamanho());
primeiraLinha += infoNotificacao2 + Caracteres.repetir(" ", 90 - ("" + infoNotificacao2).tamanho()) + infoNotificacao3 + Caracteres.repetir(" ", 90 - ("" + infoNotificacao3).tamanho());
primeiraLinha += infoNotificacao4 + Caracteres.repetir(" ", 90 - ("" + infoNotificacao4).tamanho()) + infoNotificacao5 + Caracteres.repetir(" ", 90 - ("" + infoNotificacao5).tamanho());
primeiraLinha += imagemCadastral1 + Caracteres.repetir(" ", 90 - ("" + imagemCadastral1).tamanho()) + imagemCadastral2 + Caracteres.repetir(" ", 90 - ("" + imagemCadastral2).tamanho());
primeiraLinha += imagemCadastral3 + Caracteres.repetir(" ", 90 - ("" + imagemCadastral3).tamanho()) + imagemCadastral4 + Caracteres.repetir(" ", 90 - ("" + imagemCadastral4).tamanho());
primeiraLinha += imagemCadastral5 + Caracteres.repetir(" ", 90 - ("" + imagemCadastral5).tamanho()) + infoCampoInstrucao1 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao1).tamanho());
primeiraLinha += infoCampoInstrucao2 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao2).tamanho()) + infoCampoInstrucao3 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao3).tamanho());
primeiraLinha += infoCampoInstrucao4 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao4).tamanho()) + infoCampoInstrucao5 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao5).tamanho());
primeiraLinha += infoCampoInstrucao6 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao6).tamanho()) + infoCampoInstrucao7 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao7).tamanho());
primeiraLinha += infoCampoInstrucao8 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao8).tamanho()) + infoCampoInstrucao9 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao9).tamanho());
primeiraLinha += infoCampoInstrucao10 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao10).tamanho()) + infoCampoInstrucao11 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao11).tamanho());
primeiraLinha += infoCampoInstrucao12 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao12).tamanho()) + infoCampoInstrucao13 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao13).tamanho());
primeiraLinha += infoCampoInstrucao14 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao14).tamanho()) + infoCampoInstrucao15 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao15).tamanho());
primeiraLinha += infoCampoInstrucao16 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao16).tamanho()) + infoCampoInstrucao17 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao17).tamanho());
primeiraLinha += infoCampoInstrucao18 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao18).tamanho()) + infoCampoInstrucao19 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao19).tamanho());
primeiraLinha += infoCampoInstrucao20 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao20).tamanho()) + infoCampoInstrucao21 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao21).tamanho());
primeiraLinha += infoCampoInstrucao22 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao22).tamanho()) + infoCampoInstrucao23 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao23).tamanho());
primeiraLinha += infoCampoInstrucao24 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao24).tamanho()) + campoLivre + Caracteres.repetir(" ", 1077 - ("" + campoLivre).tamanho());

ecoGraf = criarNovoArquivo(nomeArquivo, primeiraLinha);

relatorio = Dados.dinamico.v2.novo(esquema);

contribuintes = FONTE_TRIBUTOS.emissaoGuias.contribuintes.busca(parametros: [protocoloEmissao: parametros.protocolo?.valor], ordenacao: ordem);

percorrer(contribuintes) { dadosContribuinte ->

    idContribuinteResponsavel = dadosContribuinte.contribuinte.id;
    enderecoDescritivo = '';
    complEndContrib = '';
    blocoContrib = '';
    condominioEnderecoDescritivo = '';
    apartamentoContrib = '';
    bairroContrib = '';
    cidadeContrib = '';
    estadoContrib = '';
    cepContrib = '';

    guiasEmitidas = FONTE_TRIBUTOS.emissaoGuias.busca(parametros: [protocoloEmissao: dadosContribuinte.protocoloEmissao], criterio: "contribuinte.id = $dadosContribuinte.contribuinte.id");

    agrp = guiasEmitidas.groupBy {
        [
                idEconomico  : it.debito?.idEconomico,
                ano          : it.debito?.ano,
                tipoReferente: it.debito?.referente?.$tipo?.valor
        ]
    }
    //imprimir debito?.codigo;

    agrp.each { referente, guias ->

        contador = 0;
        cpfCnpj = "";
        ano = referente.ano;
        idEconomico = referente.idEconomico;
        idEco = referente.idEconomico;
        codEconomico = null;

        criterioEndereco = "classificacao = 'CONTRIBUINTE' and id = $idContribuinteResponsavel";
        campoBce1 = '';
        campoBce2 = '';
        campoBce3 = '';
        campoBce4 = '';
        campoBce5 = '';
        campoBce6 = '';
        campoBce7 = '';
        campoBce8 = '';
        campoBce9 = '';
        campoBce10 = '';
        campoBce11 = '';
        campoBce12 = '';
        campoBce13 = '';
        campoBce14 = '';
        campoBce15 = '';
        campoBce16 = '';
        campoBce17 = '';
        campoBce18 = '';
        campoBce19 = '';
        campoBce20 = '';
        campoBce21 = '';
        campoBce22 = '';
        campoBce23 = '';
        campoBce24 = '';
        listaAnosUnicosDividas = '';
        valorCamposAdicionais = [];
        imprimir "referente: $referente";
        imprimir "idEconomico: $idEconomico";


        se(referente.tipoReferente == 'ECONOMICOS') {
            /*Retorna dados do cadastro econômico*/
            fonteEconomicos = Dados.tributos.v2.economicos;
            filtroEconomicos = "id = $idEconomico"
            dadosEconomicos = fonteEconomicos.busca(criterio: filtroEconomicos, primeiro: true);
            contadorEconomico = checkNull(dadosEconomicos.idContador);
            codEconomico = dadosEconomicos.codigo;
            idContribuinteEconomico = dadosEconomicos.contribuinte.id;
            logradouroEconomico = dadosEconomicos.logradouro?.tipoLogradouroDescricao + ' ' + dadosEconomicos.logradouro?.nome + ' , ' + dadosEconomicos.numero;
            complementoEconomico = checkNull(dadosEconomicos.complemento);
            bairroEconomico = checkNull(dadosEconomicos.bairro?.nome);
            cepEconomico = checkNull(dadosEconomicos.cep);
            cpfcnpjPropri = checkNull(dadosEconomicos.contribuinte.cpfCnpj);
          
            /*Verifica atividade principal do econômico*/
            fonteAtividades = Dados.tributos.v2.economicos.atividades;
            filtroAtividades = "principal = 'SIM' and idEconomico = $idEco"
            dadosAtividades = fonteAtividades.busca(criterio: filtroAtividades, primeiro: true);
            cnaeAtividade = dadosAtividades.atividade.codigoCnae;
            descricaoAtividade = dadosAtividades.atividade.descricao;
            
            /*Verifica dados do contador vinculado ao econômico*/
            fonteContadores = Dados.tributos.v2.contadores;
            filtroContadores = "id = $contadorEconomico"
            dadosContadores = fonteContadores.busca(criterio: filtroContadores, primeiro: true);
            nomeContadorEconomico = dadosContadores.contribuinte.nome;
            
            /*Retorna dados do contribuinte vinculado ao econômico*/
            fonteContribuintes = Dados.tributos.v2.contribuintes;
            filtroContribuintes = "id = $idContribuinteEconomico"
            dadosContribuintes = fonteContribuintes.busca(criterio: filtroContribuintes, primeiro: true);
            responsavelEconomico = checkNull(dadosContribuintes.pessoaJuridica.responsavel.nome);
                
            
             
            /*Verifica se o econômico possui dividas e retorna os anos das dividas em aberto*/ 
            listaAnosUnicosDividas = FONTE_TRIBUTOS.dividas.busca(criterio: "idEconomico = $idEco and situacaoDivida = 'ABERTO'", campos: "ano").collect { d -> d.ano }.unique().join(',')

            filtroCamposAdicionais = "campoAdicional.titulo in('$campoAdicionalBce1','$campoAdicionalBce2', '$campoAdicionalBce3', '$campoAdicionalBce4','$campoAdicionalBce5','$campoAdicionalBce6'," +
                    "'$campoAdicionalBce7','$campoAdicionalBce8','$campoAdicionalBce9', '$campoAdicionalBce10', '$campoAdicionalBce11','$campoAdicionalBce12', " +
                    "'$campoAdicionalBce13','$campoAdicionalBce14', '$campoAdicionalBce15','$campoAdicionalBce16','$campoAdicionalBce17', '$campoAdicionalBce18', '$campoAdicionalBce19', '$campoAdicionalBce20', " +
                    "'$campoAdicionalBce21', '$campoAdicionalBce22', '$campoAdicionalBce23', '$campoAdicionalBce24')";

            valorCamposAdicionais = buscaCamposAdicionaisEconomicos(filtroCamposAdicionais, idEco, ano);
            imprimir "cpfcnpjPropri: $cpfcnpjPropri";

            percorrer(valorCamposAdicionais) { buscaCamposAdicionais ->

                valorCampo = '';
                titulo = '';

                valorCampo = buscaCamposAdicionais.valor;
                titulo = buscaCamposAdicionais.titulo;

                se(tituloJuntovalor == 'Sim') {
                    criterioMostraTitulo = checkNull(titulo + ' ' + valorCampo);
                } senao {
                    criterioMostraTitulo = checkNull(valorCampo);
                }

                se(buscaCamposAdicionais.titulo == campoAdicionalBce1) {
                    campoBce1 = criterioMostraTitulo;
                    tituloBce1 = checkNull(buscaCamposAdicionais.titulo);
                }

                se(buscaCamposAdicionais.titulo == campoAdicionalBce2) {
                    campoBce2 = criterioMostraTitulo;
                    tituloBce2 = checkNull(buscaCamposAdicionais.titulo);
                }

                se(buscaCamposAdicionais.titulo == campoAdicionalBce3) {
                    campoBce3 = criterioMostraTitulo;
                    tituloBce3 = checkNull(buscaCamposAdicionais.titulo);
                }

                se(buscaCamposAdicionais.titulo == campoAdicionalBce4) {
                    campoBce4 = criterioMostraTitulo;
                    tituloBce4 = checkNull(buscaCamposAdicionais.titulo);
                }

                se(buscaCamposAdicionais.titulo == campoAdicionalBce5) {
                    campoBce5 = criterioMostraTitulo;
                    tituloBce5 = checkNull(buscaCamposAdicionais.titulo);
                }

                se(buscaCamposAdicionais.titulo == campoAdicionalBce6) {
                    campoBce6 = criterioMostraTitulo;
                    tituloBce6 = checkNull(buscaCamposAdicionais.titulo);
                }
                se(buscaCamposAdicionais.titulo == campoAdicionalBce7) {
                    campoBce7 = criterioMostraTitulo;
                    tituloBce7 = buscaCamposAdicionais.titulo;
                }
                se(buscaCamposAdicionais.titulo == campoAdicionalBce8) {
                    campoBce8 = criterioMostraTitulo;
                    tituloBce8 = checkNull(buscaCamposAdicionais.titulo);
                }
                se(buscaCamposAdicionais.titulo == campoAdicionalBce9) {
                    campoBce9 = criterioMostraTitulo;
                    tituloBce9 = checkNull(buscaCamposAdicionais.titulo);
                }
                se(buscaCamposAdicionais.titulo == campoAdicionalBce10) {
                    campoBce10 = criterioMostraTitulo;
                    tituloBce10 = checkNull(buscaCamposAdicionais.titulo);
                }
                se(buscaCamposAdicionais.titulo == campoAdicionalBce11) {
                    campoBce11 = criterioMostraTitulo;
                    tituloBce11 = checkNull(buscaCamposAdicionais.titulo);
                }
                se(buscaCamposAdicionais.titulo == campoAdicionalBce12) {
                    campoBce12 = criterioMostraTitulo;
                    tituloBce12 = checkNull(buscaCamposAdicionais.titulo);
                }
                se(buscaCamposAdicionais.titulo == campoAdicionalBce13) {
                    campoBce13 = criterioMostraTitulo;
                    tituloBce13 = checkNull(buscaCamposAdicionais.titulo);
                }
                se(buscaCamposAdicionais.titulo == campoAdicionalBce14) {
                    campoBce14 = criterioMostraTitulo;
                    tituloBce14 = checkNull(buscaCamposAdicionais.titulo);
                }

                se(buscaCamposAdicionais.titulo == campoAdicionalBce15) {
                    campoBce15 = criterioMostraTitulo;
                    tituloBce15 = checkNull(buscaCamposAdicionais.titulo);
                }
                se(buscaCamposAdicionais.titulo == campoAdicionalBce16) {
                    campoBce16 = criterioMostraTitulo;
                    tituloBce16 = checkNull(buscaCamposAdicionais.titulo);

                }
                se(buscaCamposAdicionais.titulo == campoAdicionalBce17) {
                    campoBce17 = criterioMostraTitulo;
                    tituloBce17 = checkNull(buscaCamposAdicionais.titulo);
                }
                se(buscaCamposAdicionais.titulo == campoAdicionalBce18) {
                    campoBce18 = criterioMostraTitulo;
                    tituloBce18 = checkNull(buscaCamposAdicionais.titulo);

                }
                se(buscaCamposAdicionais.titulo == campoAdicionalBce19) {
                    campoBce19 = criterioMostraTitulo;
                    tituloBce19 = checkNull(buscaCamposAdicionais.titulo);
                }
                se(buscaCamposAdicionais.titulo == campoAdicionalBce20) {
                    campoBce20 = criterioMostraTitulo;
                    tituloBce20 = checkNull(buscaCamposAdicionais.titulo);
                }
                se(buscaCamposAdicionais.titulo == campoAdicionalBce21) {
                    campoBce21 = criterioMostraTitulo;
                    tituloBce21 = checkNull(buscaCamposAdicionais.titulo);
                }
                se(buscaCamposAdicionais.titulo == campoAdicionalBce22) {
                    campoBce22 = criterioMostraTitulo;
                    tituloBce22 = checkNull(buscaCamposAdicionais.titulo);
                }
                se(buscaCamposAdicionais.titulo == campoAdicionalBce23) {
                    campoBce23 = criterioMostraTitulo;
                    tituloBce23 = checkNull(buscaCamposAdicionais.titulo);
                }
                se(buscaCamposAdicionais.titulo == campoAdicionalBce24) {
                    campoBce24 = criterioMostraTitulo;
                    tituloBce24 = checkNull(buscaCamposAdicionais.titulo);
                }
            }
        }
      
        /*Retorna endereço de correspondência do econômico*/
        criterioEndereco = "classificacao = 'ECONOMICOS' and id = $idEco";
        enderecoCarne = FONTE_TRIBUTOS.enderecoCorrespondencia.busca(criterio: criterioEndereco, primeiro: true);
      //  imprimir enderecoCarne;
        logradouroCorrespondencia = enderecoCarne.logradouro?.tipoLogradouroDescricao + ' ' + enderecoCarne.logradouro?.nome + ' , ' + enderecoCarne.numero;
        complementoCorrespondencia = checkNull(enderecoCarne.complemento);
        condominioCorrespondencia = checkNull(enderecoCarne.condominio.nome);
        blocoCorrespondencia = checkNull(enderecoCarne.bloco);
        aptoCorrespondencia = checkNull(enderecoCarne.apartamento);
        bairroCorrespondencia = checkNull(enderecoCarne.bairro?.nome);
        loteamentoCorrespondencia = checkNull(enderecoCarne.loteamento.nome);
        cidadeCorrespondencia = checkNull(enderecoCarne.logradouro.municipio.nome);
        ufCorrespondencia = checkNull(enderecoCarne.logradouro.municipio.estado.uf);
        cepCorrespondencia = checkNull(enderecoCarne.cep);


        imprimir 'guias.represNumerica -----> ' + guias.represNumerica + " -------------- contador ---- " + contador;

        guias.sort { it.debito.contribuinte.id + it.debito.nroParcela }.each { guia ->
            contador = contador + 1;
            nroParcela = null;
            parcelaUnica = 'NAO';
            idContribuinteResponsavel = null;
            nomeContribuinte = null;
            ano = '';
            tipoCadastro = null;
            receitas = [];
            valorTaxas = 0;
            valorDesconto = 0;
            valorBeneficio = 0;
            quantidadeParcelas = 0;
            descricaoServico = null;
            observacao = null;
            descricaoCredito = null;
            codigoContribuinte = null;
            valorMulta = 0;
            valorJuro = 0;
            valorCorrecao = 0;
            valorTributo = 0;
            count = 1;
            situacaoDebito = '';

            enderecoContribuinte = guia.debito.contribuinte.endereco;

            se(guia.$classificacao.valor == "DEBITO") {
                idTransferenciaImoveis = guia.debito.idTransferenciaImoveis;
                idReceitaDiversa = guia.debito.idReceitaDiversa;
                idProjeto = guia.debito.idObra;
                nroParcela = guia.debito.nroParcela;
                parcelaUnica = enumerador.converter(guia.debito.unica).valor;
                idContribuinteResponsavel = guia.debito.contribuinte.id;
                codContrib = guia.debito.contribuinte.codigo;
                nomeContribuinte = guia.debito.contribuinte.nome;
                idContribuicoes = guia.debito.idContribuicao;
                idEconomico = guia.debito.idEconomico;
                ano = '' + guia.debito.ano;
                tipoCadastro = enumerador.converter(guia.debito.tipoCadastro).valor;
                descricaoServico = guia.debito.descricaoTipoServico;
                observacao = guia.debito.comentarioReceitaDiversa;
                descricaoCredito = guia.debito.descricaoCredito;
                dataVencimentoOriginal = Datas.formatar(guia.debito.dtVencimento, 'ddMMyyyy');
                quantidadeParcelas = guia.debito.qtdParcelas;
                referente = guia.debito.referente.codigo;
                cpfCnpj = guia.debito.contribuinte.cpfCnpj;
                situacaoDebito = guia.debito.situacao;
                lancamento = guia.debito.idLancamento;
                imprimir 'representaBarras ----->' + representaBarras;
                imprimir 'cpfCnpj ----->' + cpfCnpj;
                se(representaBarras == "Código de barras") {
                    barrasCod = guia.codigoBarras;
                } senao {
                    barrasCod = guia.represNumerica;
                }
            }

            imprimir 'ano -------->' + ano + ' ---- ' + 'nroParcela -------->' + nroParcela + ' ---- ' + 'barrasCod ' + barrasCod + 'parcelaUnica -------->' + parcelaUnica + ' ---- ' + 'lancamento ------------->' + lancamento;
            imprimir "Economico" + referente;

            dtVencimento = Datas.dataHora(guia.dataVcto?.ano, guia.dataVcto?.mes, guia.dataVcto?.dia, 12, 00); //resolve datas no horário de verão

            vcto = '';
            codigoContribuinte = 0;
            codigoImovel = 0;
            anoDebito = 0;
            codigoEconomico = 0;

            valorDocumento = guia.valorTotal + 0.00;
            nossoNumero = guia.nossoNumero;
            nroBaixa = guia.numeroBaixa;
            se(situacaoDebito == "ISENTA") {
                codigoBarras = 'Imóvel isento';
            } senao {
                codigoBarras = barrasCod;
            }
            valorDevido = guia.valorDevido + 0.00;
            valorDesconto = guia.debito.vlDesconto + 0.00;
            imprimir 'validaLancamento: ' + validaLancamento;
            se(lancamento != validaLancamento) {
                se(codContrib != codigoContribuinte && codEconomico != codigoEconomico) {
                    numeroCarne = lancamento;
                    codEconomico = referente.toString().padLeft(9, '0');
                    codContrib = guia.debito.contribuinte.codigo.toString().padLeft(9, '0');
                    nomeContrib = guia.debito.contribuinte.nome;
                  }

              //  imprimir ' contadorEconomico :  ' + contadorEconomico;

                ecoGraf.escrever(numeroCarne.toString().subTexto(0, 8) + Caracteres.repetir(" ", 8 - ("" + numeroCarne.toString().subTexto(0, 8)).tamanho()) +
                        codEconomico.toString().subTexto(0, 9) + Caracteres.repetir(" ", 9 - ("" + codEconomico.toString().subTexto(0, 9)).tamanho()) +
                        codContrib.toString().subTexto(0, 9) + Caracteres.repetir(" ", 9 - ("" + codContrib.toString().subTexto(0, 9)).tamanho()) +
                        Caracteres.repetir("0", 9 - ("" + contadorEconomico.toString().subTexto(0, 9)).tamanho()) + contadorEconomico.toString().subTexto(0, 9) +
                        Caracteres.repetir("0", 9 - ("" + cnaeAtividade.subTexto(0, 9)).tamanho()) + cnaeAtividade.subTexto(0, 9) +
                        nomeContrib.subTexto(0, 60) + Caracteres.repetir(" ", 60 - ("" + nomeContrib.subTexto(0, 60)).tamanho()) +
                        nomeContadorEconomico.subTexto(0, 60) + Caracteres.repetir(" ", 60 - ("" + nomeContadorEconomico.subTexto(0, 60)).tamanho()) +
                        descricaoAtividade.subTexto(0, 60) + Caracteres.repetir(" ", 60 - ("" + descricaoAtividade.subTexto(0, 60)).tamanho()) +
                        logradouroCorrespondencia.subTexto(0, 100) + Caracteres.repetir(" ", 100 - ("" + logradouroCorrespondencia.subTexto(0, 100)).tamanho()) +
                        complementoCorrespondencia.subTexto(0, 50) + Caracteres.repetir(" ", 50 - ("" + complementoCorrespondencia.subTexto(0, 50)).tamanho()) +
                        condominioCorrespondencia.subTexto(0, 50) + Caracteres.repetir(" ", 50 - ("" + condominioCorrespondencia.subTexto(0, 50)).tamanho()) +
                        blocoCorrespondencia.subTexto(0, 6) + Caracteres.repetir(" ", 6 - ("" + blocoCorrespondencia.subTexto(0, 6)).tamanho()) +
                        aptoCorrespondencia.subTexto(0, 8) + Caracteres.repetir(" ", 8 - ("" + aptoCorrespondencia.subTexto(0, 8)).tamanho()) +
                        bairroCorrespondencia.subTexto(0, 50) + Caracteres.repetir(" ", 50 - ("" + bairroCorrespondencia.subTexto(0, 50)).tamanho()) +
                        loteamentoCorrespondencia.subTexto(0, 50) + Caracteres.repetir(" ", 50 - ("" + loteamentoCorrespondencia.subTexto(0, 50)).tamanho()) +
                        cidadeCorrespondencia.subTexto(0, 50) + Caracteres.repetir(" ", 50 - ("" + cidadeCorrespondencia.subTexto(0, 50)).tamanho()) +
                        ufCorrespondencia.subTexto(0, 2) + Caracteres.repetir(" ", 2 - ("" + ufCorrespondencia.subTexto(0, 2)).tamanho()) +
                        cepCorrespondencia.subTexto(0, 8) + Caracteres.repetir(" ", 8 - ("" + cepCorrespondencia.subTexto(0, 8)).tamanho()) +
                        logradouroEconomico.subTexto(0, 100) + Caracteres.repetir(" ", 100 - ("" + logradouroEconomico.subTexto(0, 100)).tamanho()) +
                        complementoEconomico.subTexto(0, 50) + Caracteres.repetir(" ", 50 - ("" + complementoEconomico.subTexto(0, 50)).tamanho()) +
                        bairroEconomico.subTexto(0, 50) + Caracteres.repetir(" ", 50 - ("" + bairroEconomico.subTexto(0, 50)).tamanho()) +
                        cepEconomico.subTexto(0, 8) + Caracteres.repetir(" ", 8 - ("" + cepEconomico.subTexto(0, 8)).tamanho()) +
                        campoBce1.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce1.toString().subTexto(0, 30)).tamanho()) +
                        campoBce2.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce2.toString().subTexto(0, 30)).tamanho()) +
                        campoBce3.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce3.toString().subTexto(0, 30)).tamanho()) +
                        campoBce4.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce4.toString().subTexto(0, 30)).tamanho()) +
                        campoBce5.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce5.toString().subTexto(0, 30)).tamanho()) +
                        campoBce6.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce6.toString().subTexto(0, 30)).tamanho()) +
                        campoBce7.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce7.toString().subTexto(0, 30)).tamanho()) +
                        campoBce8.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce8.toString().subTexto(0, 30)).tamanho()) +
                        campoBce9.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce9.toString().subTexto(0, 30)).tamanho()) +
                        campoBce10.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce10.toString().subTexto(0, 30)).tamanho()) +
                        campoBce11.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce11.toString().subTexto(0, 30)).tamanho()) +
                        campoBce12.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce12.toString().subTexto(0, 30)).tamanho()) +
                        campoBce13.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce13.toString().subTexto(0, 30)).tamanho()) +
                        campoBce14.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce14.toString().subTexto(0, 30)).tamanho()) +
                        campoBce15.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce15.toString().subTexto(0, 30)).tamanho()) +
                        campoBce16.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce16.toString().subTexto(0, 30)).tamanho()) +
                        campoBce17.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce17.toString().subTexto(0, 30)).tamanho()) +
                        campoBce18.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce18.toString().subTexto(0, 30)).tamanho()) +
                        campoBce19.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce19.toString().subTexto(0, 30)).tamanho()) +
                        campoBce20.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce20.toString().subTexto(0, 30)).tamanho()) +
                        campoBce21.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce21.toString().subTexto(0, 30)).tamanho()) +
                        campoBce22.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce22.toString().subTexto(0, 30)).tamanho()) +
                        campoBce23.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce23.toString().subTexto(0, 30)).tamanho()) +
                        campoBce24.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoBce24.toString().subTexto(0, 30)).tamanho()));
                validaLancamento = lancamento;
            }

            parcela1 = nroParcela;
            se(parcelaUnica == 'SIM') {
                flagUnica = 'S';
            } senao {
                flagUnica = 'N';
            };

            vcto = dataVencimentoOriginal;
            valor1 = Caracteres.substituir(valorDocumento.toString(), '.', ',');
            cb1 = barrasCod;

            ecoGraf.escrever(
                    Caracteres.repetir("0", 2 - ("" + parcela1.toString().subTexto(0, 2)).tamanho()) + parcela1.toString().subTexto(0, 2) +
                            //flagUnica.subTexto(0, 1) + Caracteres.repetir(" ", 1 - ("" + flagUnica.subTexto(0, 1)).tamanho()) +
                            vcto.subTexto(0, 8) + Caracteres.repetir(" ", 8 - ("" + vcto.subTexto(0, 8)).tamanho()) +
                            Caracteres.repetir("0", 12 - ("" + valor1.toString().subTexto(0, 12)).tamanho()) + valor1.toString().subTexto(0, 12) +
                            cb1.subTexto(0, 48) + Caracteres.repetir(" ", 48 - ("" + cb1.subTexto(0, 48)).tamanho()));


            percorrer(guia.receitas) { r ->

                receitas << [descricao: r.receita.descricao, abreviatura: r.receita.abreviatura, valor: r.valorTotal];
                nomeRec = r.receita.descricao;
                vl_devido1 = ((r.valorTotal) +r.valorDesconto) + 0.00;
                vl_devido1 = Caracteres.substituir(vl_devido1.toString(), '.', ',');
                vlDevDesc = r.valorTotal + 0.00;
                vlDevDesc = Caracteres.substituir(vlDevDesc.toString(), '.', ',');
                vlAliquota = 0 + 0.00;
                vlAliquota = Caracteres.substituir(vlAliquota.toString(), '.', ',');


                ecoGraf.escrever(
                        nomeRec.subTexto(0, 25) + Caracteres.repetir(" ", 25 - ("" + nomeRec.subTexto(0, 25)).tamanho()) +
                                Caracteres.repetir("0", 12 - ("" + vl_devido1.toString().subTexto(0, 12)).tamanho()) + vl_devido1.toString().subTexto(0, 12) +
                                Caracteres.repetir("0", 12 - ("" + vlDevDesc.toString().subTexto(0, 12)).tamanho()) + vlDevDesc.toString().subTexto(0, 12) +
                                Caracteres.repetir("0", 12 - ("" + vlAliquota.toString().subTexto(0, 12)).tamanho()) + vlAliquota.toString().subTexto(0, 12));
            }

            codigoContribuinte = guia.debito.contribuinte.codigo;
            codigoEconomico = guia.debito.idEconomico;
            qtdRec = guia.receitas.size();
            imprimir 'qtdRec  : ' + qtdRec;

            se(qtdRec < 8) {
                ecoGraf.escrever(Caracteres.repetir(" ", ((8 - qtdRec) * 61) - ("" + espaco).tamanho()));
            }
        }

        imprimir 'contador : ' + contador;
        se(contador <= 13) {
            ecoGraf.escrever(Caracteres.repetir(" ", ((13 - contador) * 558) - ("" + espaco).tamanho()));
        }

        ecoGraf.escrever(
                listaAnosUnicosDividas.toString().subTexto(0, 40) + Caracteres.repetir(" ", 40 - ("" + listaAnosUnicosDividas.toString().subTexto(0, 40)).tamanho()) +
                        responsavelEconomico.subTexto(0, 40) + Caracteres.repetir(" ", 40 - ("" + responsavelEconomico.subTexto(0, 40)).tamanho()));

        cpfCnpj = cpfcnpjFormatado.retorno(cpfCnpj);
        ecoGraf.escrever(cpfCnpj.subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + cpfCnpj.subTexto(0, 30)).tamanho()));



        linhaAtual = linhaAtual + 1;

        se(linhaAtual == Numeros.numero(limiteLinhas)) {
            Resultado.arquivo(ecoGraf);
            ecoGraf = criarNovoArquivo(nomeArquivo, primeiraLinha);
            linhaAtual = 0;
        } senao {
            ecoGraf.novaLinha();
        }
    }
}

Resultado.arquivo(ecoGraf);

Notificacao.nova('Arquivo de econômicos para gráfica gerado pela fonte de dados!')
        .para(usuario.id)
        .enviar()

se(codTab > 0) {
    retorno = FONTE_TRIBUTOS.tabelaAuxiliar.registros.cria(
            parametros: [codigoTabelaAuxiliar: codTab],
            conteudo: [
                    campo1: nomeArquivo,
                    campo2: seq,
                    campo3: Datas.formatar(Datas.hoje(), 'yyyy-MM-dd HH:mm:ss'),
            ]
    );
}

emitirRelatorio = FONTE_TRIBUTOS.emissaoGuias.busca(parametros: [protocoloEmissao: parametros.protocolo?.valor], ordenacao: ordem);

quantidadeCarne = 0;
quantidadeEconomico = 0;
montaQuantidadeId = [];
montaQuantidadeEconomico = [];

percorrer(emitirRelatorio) { quantidade ->
    montaQuantidadeId << quantidade.debito.idLancamento;
    montaQuantidadeEconomico << quantidade.debito.idEconomico;
}

quantidadeCarne = montaQuantidadeId.unique();
quantidadeCarne = quantidadeCarne.size();
quantidadeEconomico = montaQuantidadeEconomico.unique();
quantidadeEconomico = quantidadeEconomico.size();

linha = [
        quantidadeGuias     : quantidadeCarne,
        quantidadeEconomicos: quantidadeEconomico,
];
cpfCnpj

relatorio.inserirLinha(linha);

retornar relatorio;
