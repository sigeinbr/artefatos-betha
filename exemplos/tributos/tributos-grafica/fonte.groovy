//COMPONENTES
enumerador = importar("enumerador");

protocolo = parametros?.protocolo?.valor

//FONTES
FONTE_TRIBUTOS = Dados.tributos.v2;

fonteConfiguracoesImobiliarias = FONTE_TRIBUTOS.configuracoesImobiliarias;

//FUNÇÕES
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

buscaCampo = { campos, criterio -> 
  (campos.find { it.campo1 == criterio }?.campo2)
}

buscaCamposAdicionaisImoveis = { criterio, idImovel, ano ->
  valorCamposAdicionais = [];
  camposAdicionais = FONTE_TRIBUTOS.imovel.camposAdicionais.busca(criterio: filtroCamposAdicionais, parametros: ["idImovel": idImovel, "ano": ano]);
  
  percorrer(camposAdicionais) { bci ->
    
    se(bci.agrupamento.descricao == infoAgrupamento) {
      se(enumerador.converter(bci.campoAdicional.tipo).valor != 'TEXTO'
         && enumerador.converter(bci.campoAdicional.tipo).valor != 'LISTA_SELECAO'
         && enumerador.converter(bci.campoAdicional.tipo).valor != 'MULTIPLA_SELECAO'
         && bci.vlCampo
         && bci.vlCampo > 0) {
        valorCamposAdicionais << [titulo: bci.campoAdicional.titulo, valor: bci.vlCampo];
      } senao {
        se((enumerador.converter(bci.campoAdicional.tipo).valor == 'LISTA_SELECAO'
            || enumerador.converter(bci.campoAdicional.tipo).valor == 'MULTIPLA_SELECAO')
           && bci.opcoes?.trim()) {
          valorCamposAdicionais << [titulo: bci.campoAdicional.titulo, valor: bci.opcoes];
        }
        se(enumerador.converter(bci.campoAdicional.tipo).valor == 'TEXTO' && bci.texto?.trim()) {
          valorCamposAdicionais << [titulo: bci.campoAdicional.titulo, valor: bci.texto];
        }
      }
      se(bci.dhCampo != null && Datas.diferencaDias(bci.dhCampo, Datas.data(1800, 1, 1)) != 0) {
        valorCamposAdicionais << [titulo: bci.campoAdicional.titulo, valor: bci.dhCampo];
      }
    }
  }
  return valorCamposAdicionais;
}

//Variáveis Relatório
quantidadeCarne = 0;
quantidadeImovel = 0;
montaQuantidadeId = [];
montaQuantidadeImovel = [];

//VARIAVEIS
tituloTerritorial1 = 'Não Utilizado';
tituloPredial1 = 'Não Utilizado';
tituloTerritorial2 = 'Não Utilizado';
tituloPredial2 = 'Não Utilizado';
tituloTerritorial3 = 'Não Utilizado';
tituloPredial3 = 'Não Utilizado';
tituloTerritorial4 = 'Não Utilizado';
tituloPredial4 = 'Não Utilizado';
tituloTerritorial5 = 'Não Utilizado';
tituloPredial5 = 'Não Utilizado';
tituloTerritorial6 = 'Não Utilizado';
tituloPredial6 = 'Não Utilizado';
tituloTerritorial7 = 'Não Utilizado';
tituloPredial7 = 'Não Utilizado';
tituloTerritorial8 = 'Não Utilizado';
tituloPredial8 = 'Não Utilizado';
tituloTerritorial9 = 'Não Utilizado';
tituloPredial9 = 'Não Utilizado';
tituloTerritorial10 = 'Não Utilizado';
tituloPredial10 = 'Não Utilizado';
tituloTerritorial11 = 'Não Utilizado';
tituloPredial11 = 'Não Utilizado';
tituloTerritorial12 = 'Não Utilizado';
tituloPredial12 = 'Não Utilizado';
validaLancamento = 0;

seq = 0;
listaSeq = [];
campoLivre = '';
espaco = '';
qtdRec = 0;
nomeCorrespons = '';
cpfcnpjPropri = '';
englob = 0;
linhaAtual = 0;
anoAtual = Datas.ano(Datas.hoje())

// VERSÃO DO LAYOUT
infoVersao = Caracteres.repetir("0", 4 - ("" + 'V2.2'.subTexto(0, 4)).tamanho()) + 'V2.2'.subTexto(0, 4);

/* BUSCA DADOS DA TABELA AUXILIAR  */
buscaTabCarne = FONTE_TRIBUTOS.tabelasAuxiliares.busca(criterio: "descricao = 'Mensagens carnê - V 2.2'", primeiro: true);
codigoInfoCarne = buscaTabCarne.codigoTabelaAuxiliar;
se (codigoInfoCarne == null) {
  codigoInfoCarne = 0
}

buscaInfoCarne = FONTE_TRIBUTOS.tabelaAuxiliar.registros.busca(parametros: [codigoTabelaAuxiliar: codigoInfoCarne]);

// INFORMAÇÕES A SEREM DEMONSTRADAS EM CAPPA DE CARNÊS
infoCapa1 = checkNull(buscaCampo(buscaInfoCarne, 'Capa1'));
infoContraCapa1 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa1'));
infoCotaUnica1 = checkNull(buscaCampo(buscaInfoCarne, 'Cota única1'));
infoParcela1 = checkNull(buscaCampo(buscaInfoCarne, 'Parcela1'));
infoNotificacao1 = checkNull(buscaCampo(buscaInfoCarne, 'Notificação1'));
imagemCadastral1 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem Cadastral1'));
infoCampoInstrucao1 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução1'));
campoAdicionalTerritorial1 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem territorial1'));
campoAdicionalPredial1 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem predial1'));
infoCapa2 = checkNull(buscaCampo(buscaInfoCarne, 'Capa2'));
infoContraCapa2 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa2'));
infoCotaUnica2 = checkNull(buscaCampo(buscaInfoCarne, 'Cota única2'));
infoParcela2 = checkNull(buscaCampo(buscaInfoCarne, 'Parcela2'));
infoNotificacao2 = checkNull(buscaCampo(buscaInfoCarne, 'Notificação2'));
imagemCadastral2 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem Cadastral2'));
infoCampoInstrucao2 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução2'));
campoAdicionalTerritorial2 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem territorial2'));
campoAdicionalPredial2 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem predial2'));
infoCapa3 = checkNull(buscaCampo(buscaInfoCarne, 'Capa3'));
infoContraCapa3 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa3'));
infoCotaUnica3 = checkNull(buscaCampo(buscaInfoCarne, 'Cota única3'));
infoParcela3 = checkNull(buscaCampo(buscaInfoCarne, 'Parcela3'));
infoNotificacao3 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem Cadastral3'));
imagemCadastral3 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem Cadastral3'));
infoCampoInstrucao3 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução3'));
campoAdicionalTerritorial3 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem territorial3'));
campoAdicionalPredial3 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem predial3'));
infoContraCapa4 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa4'));
infoCotaUnica4 = checkNull(buscaCampo(buscaInfoCarne, 'Cota única4'));
infoParcela4 = checkNull(buscaCampo(buscaInfoCarne, 'Parcela4'));
infoNotificacao4 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem Cadastral4'));
imagemCadastral4 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem Cadastral4'));
infoCampoInstrucao4 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução4'));
campoAdicionalTerritorial4 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem territorial4'));
campoAdicionalPredial4 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem predial4'));
infoContraCapa5 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa5'));
infoCotaUnica5 = checkNull(buscaCampo(buscaInfoCarne, 'Cota única5'));
infoParcela5 = checkNull(buscaCampo(buscaInfoCarne, 'Parcela5'));
infoNotificacao5 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem Cadastral5'));
imagemCadastral5 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem Cadastral5'));
infoCampoInstrucao5 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução5'));
campoAdicionalTerritorial5 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem territorial5'));
campoAdicionalPredial5 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem predial5'));
infoContraCapa6 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa6'));
infoCotaUnica6 = checkNull(buscaCampo(buscaInfoCarne, 'Cota única6'));
infoParcela6 = checkNull(buscaCampo(buscaInfoCarne, 'Parcela6'));
infoCampoInstrucao6 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução6'));
campoAdicionalTerritorial6 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem territorial6'));
campoAdicionalPredial6 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem predial6'));
infoContraCapa7 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa7'));
infoCampoInstrucao7 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução7'));
campoAdicionalTerritorial7 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem territorial7'));
campoAdicionalPredial7 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem predial7'));
infoContraCapa8 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa8'));
infoCampoInstrucao8 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução8'));
campoAdicionalTerritorial8 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem territorial8'));
campoAdicionalPredial8 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem predial8'));
infoContraCapa9 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa9'));
infoCampoInstrucao9 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução9'));
campoAdicionalTerritorial9 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem territorial9'));
campoAdicionalPredial9 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem predial9'));
infoContraCapa10 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa10'));
infoCampoInstrucao10 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução10'));
campoAdicionalTerritorial10 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem territorial10'));
campoAdicionalPredial10 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem predial10'));
infoContraCapa11 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa11'));
infoCampoInstrucao11 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução11'));
campoAdicionalTerritorial11 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem territorial11'));
campoAdicionalPredial11 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem predial11'));
infoContraCapa12 = checkNull(buscaCampo(buscaInfoCarne, 'Contra capa12'));
infoCampoInstrucao12 = checkNull(buscaCampo(buscaInfoCarne, 'Instrução12'));
campoAdicionalTerritorial12 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem territorial12'));
campoAdicionalPredial12 = checkNull(buscaCampo(buscaInfoCarne, 'Imagem predial12'));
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

// ORDENAÇÃO DO CARNÊ
se(ordenacao == "Nome do contribuinte") {
  ordem = "contribuinte.nome asc";
} senao {
  ordem = "contribuinte.codigo asc";
}

// BUSCA SEQUENCIAL DO CARNÊ
buscaTabSequencial = FONTE_TRIBUTOS.tabelasAuxiliares.busca(criterio: "descricao = 'Sequencial envio arquivos gráficas - V 2.0'", primeiro: true);
codTab = buscaTabSequencial.codigoTabelaAuxiliar;
se (codTab==null) {
  codTab = 0
}

buscaSequencialArquivo = FONTE_TRIBUTOS.tabelaAuxiliar.registros.busca(parametros: [codigoTabelaAuxiliar: codTab]);
ultimo = buscaSequencialArquivo.collect { d -> d.campo2 }.max();
se (ultimo != null) {
  seq = Numeros.numero(ultimo) + 1;
}

sequenciaFormatada = Caracteres.repetir("0", 4 - ("" + seq.toString()).tamanho()) + seq.toString();
se(utilizaSequencial == "Sim") {
  nomeArquivo = nomeArquivoUsuario + sequenciaFormatada + Datas.ano(Datas.hoje()) + '.txt';
} senao {
  nomeArquivo = nomeArquivoUsuario + Datas.formatar(Datas.hoje(), 'MMYYYY') + '.txt';
}

//* MONTAGEM DO ARQUIVO *//
//						//
//*** 	 LINHA 1    ***//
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
primeiraLinha += infoCampoInstrucao24 + Caracteres.repetir(" ", 90 - ("" + infoCampoInstrucao24).tamanho()) + campoLivre + Caracteres.repetir(" ", 1416 - ("" + campoLivre).tamanho());

iptuGraf = criarNovoArquivo(nomeArquivo, primeiraLinha);

// BUSCA TODOS OS LANÇAMENTOS DO ANO DE ACORDO COM O CRÉDITO ESCOLHIDO NO PARAMETRO //
inicioLancamentos = Datas.hoje()
listaContribuintes = [:]

fonteContribuintes = FONTE_TRIBUTOS.emissaoGuias.contribuintes;

dadosContribuintes = fonteContribuintes.busca(campos: "contribuinte(id)",parametros:["protocoloEmissao":protocolo], ordenacao: "contribuinte.nome asc")
listaContribuintes = []

dadosContribuintes.each{itemContribuintes->
  listaContribuintes << itemContribuintes.contribuinte.id
}

// PERCORRE TODOS OS CONTRIBUINTES ENCONTRADOS E INICIA A MONTAGEM DO ARQUIVO
inicioArquivo = Datas.hoje()
listaContribuintes.unique().each{k->
  idContribuinteResponsavel = k
  enderecoDescritivo = '';
  complEndContrib = '';
  blocoContrib = '';
  condominioEnderecoDescritivo = '';
  apartamentoContrib = '';
  bairroContrib = '';
  cidadeContrib = '';
  estadoContrib = '';
  cepContrib = '';
  mapaDebitos = [:];
  
  mapaGuiasEmitidas = [:]
  //FONTE_TRIBUTOS.guiasEmitidas.busca(criterio: "protocoloEmissao = '$protocolo' and contribuinte.id = $k").each{guiasEmitidas->
  FONTE_TRIBUTOS.emissaoGuias.busca(parametros:["protocoloEmissao":protocolo], criterio: "contribuinte.id = $k").each{guiasEmitidas->
    chaveMapaGuias = [
      idImovel     : guiasEmitidas.debito?.idImovel,
      ano          : guiasEmitidas.debito?.ano,
      tipoReferente: guiasEmitidas.debito?.referente?.$tipo?.valor
    ]
    
    if(!mapaGuiasEmitidas.containsKey(chaveMapaGuias)){
      mapaGuiasEmitidas[chaveMapaGuias] = []
    }    
    mapaGuiasEmitidas[chaveMapaGuias] << guiasEmitidas
  }  
  
  //imprimir mapaGuiasEmitidas
  
  mapaGuiasEmitidas.each { referente, guias ->
  
    contador = 0;
    quadra = '';
    lote = '';
    loteamento = '';
    endImo = '';
    complImo = '';
    bairroImo = '';
    blocoImo = '';
    apartamentoImo = '';
    cepImo = '';
    cpfCnpj = "";
    descLoteamento = "";
    ano = referente.ano;
    idImovel = referente.idImovel;
    codImovel = null;
    criterioEndereco = "classificacao = 'CONTRIBUINTE' and id = $idContribuinteResponsavel";
    inscricaoImobiliaria = '';
    campoTerritorial1 = '';
    campoTerritorial2 = '';
    campoTerritorial3 = '';
    campoTerritorial4 = '';
    campoTerritorial5 = '';
    campoTerritorial6 = '';
    campoTerritorial7 = '';
    campoTerritorial8 = '';
    campoTerritorial9 = '';
    campoTerritorial10 = '';
    campoTerritorial11 = '';
    campoTerritorial12 = '';
    campoPredial1 = '';
    campoPredial2 = '';
    campoPredial3 = '';
    campoPredial4 = '';
    campoPredial5 = '';
    campoPredial6 = '';
    campoPredial7 = '';
    campoPredial8 = '';
    campoPredial9 = '';
    campoPredial10 = '';
    campoPredial11 = '';
    campoPredial12 = '';
    listaEnglobados = '';
    listaAnosUnicosDividas = '';
    valorCamposAdicionais = [];
    condominioEnderecoDescritivo = '';
    
    se(referente.tipoReferente == 'IMOVEIS') {
      imovel = FONTE_TRIBUTOS.imoveis.busca(criterio: "id = $idImovel", primeiro: true);
      inscricaoImobiliaria = "";
      codImovel = imovel.codigo;
      inscricaoImobiliaria = imovel.inscricaoImobiliariaFormatada;
      quadra = checkNull(imovel.quadra);
      lote = checkNull(imovel.lote);
      loteamento = checkNull(imovel.loteamento?.nome);
      endImo = imovel.enderecoFormatado;
      complImo = checkNull(imovel.complemento);
      bairroImo = checkNull(imovel.bairro?.nome);
      cepImo = checkNull(imovel.cep);
      descLoteamento = checkNull(imovel.loteamento?.nome);
      blocoImo = checkNull(imovel.bloco);
      apartamentoImo = checkNull(imovel.apartamento);
      nomeCorrespons = checkNull(imovel.corresponsavel.nome);
      cpfcnpjPropri = checkNull(imovel.responsavel.cpfCnpj);
      criterioEndereco = "classificacao = 'IMOVEIS' and id = $idImovel";
      se(imovel.englobado) {
        listaEnglobados = FONTE_TRIBUTOS.imovel.englobados.busca(parametros: ["idImovel": "$idImovel"]).collect { d -> d.codigo }.join(',');
      }
      listaAnosUnicosDividas = FONTE_TRIBUTOS.dividas.busca(criterio: "idImovel = $idImovel and situacaoDivida = 'ABERTO'", campos: "ano").collect { d -> d.ano }.unique().join(',')
      filtroCamposAdicionais = "campoAdicional.titulo in('$campoAdicionalTerritorial1','$campoAdicionalTerritorial2', '$campoAdicionalTerritorial3', '$campoAdicionalTerritorial4','$campoAdicionalTerritorial5','$campoAdicionalTerritorial6'," +
        "'$campoAdicionalTerritorial7','$campoAdicionalTerritorial8','$campoAdicionalTerritorial9', '$campoAdicionalTerritorial10', '$campoAdicionalTerritorial11','$campoAdicionalTerritorial12', " +
        "'$campoAdicionalPredial1','$campoAdicionalPredial2', '$campoAdicionalPredial3','$campoAdicionalPredial4','$campoAdicionalPredial5', '$campoAdicionalPredial6', '$campoAdicionalPredial7', '$campoAdicionalPredial8', " +
        "'$campoAdicionalPredial9', '$campoAdicionalPredial10', '$campoAdicionalPredial11', '$campoAdicionalPredial12')";
      
      valorCamposAdicionais = buscaCamposAdicionaisImoveis(filtroCamposAdicionais, idImovel, ano);
      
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
        
        se(buscaCamposAdicionais.titulo == campoAdicionalTerritorial1) {
          campoTerritorial1 = criterioMostraTitulo;
          tituloTerritorial1 = checkNull(buscaCamposAdicionais.titulo);
        }
        
        se(buscaCamposAdicionais.titulo == campoAdicionalTerritorial2) {
          campoTerritorial2 = criterioMostraTitulo;
          tituloTerritorial2 = checkNull(buscaCamposAdicionais.titulo);
        }
        
        se(buscaCamposAdicionais.titulo == campoAdicionalTerritorial3) {
          campoTerritorial3 = criterioMostraTitulo;
          tituloTerritorial3 = checkNull(buscaCamposAdicionais.titulo);
        }
        
        se(buscaCamposAdicionais.titulo == campoAdicionalTerritorial4) {
          campoTerritorial4 = criterioMostraTitulo;
          tituloTerritorial4 = checkNull(buscaCamposAdicionais.titulo);
        }
        
        se(buscaCamposAdicionais.titulo == campoAdicionalTerritorial5) {
          campoTerritorial5 = criterioMostraTitulo;
          tituloTerritorial5 = checkNull(buscaCamposAdicionais.titulo);
        }
        
        se(buscaCamposAdicionais.titulo == campoAdicionalTerritorial6) {
          campoTerritorial6 = criterioMostraTitulo;
          tituloTerritorial6 = checkNull(buscaCamposAdicionais.titulo);
        }
        se(buscaCamposAdicionais.titulo == campoAdicionalTerritorial7) {
          campoTerritorial7 = criterioMostraTitulo;
          tituloTerritorial7 = buscaCamposAdicionais.titulo;
        }
        se(buscaCamposAdicionais.titulo == campoAdicionalTerritorial8) {
          campoTerritorial8 = criterioMostraTitulo;
          tituloTerritorial8 = checkNull(buscaCamposAdicionais.titulo);
        }
        se(buscaCamposAdicionais.titulo == campoAdicionalTerritorial9) {
          campoTerritorial9 = criterioMostraTitulo;
          tituloTerritorial9 = checkNull(buscaCamposAdicionais.titulo);
        }
        se(buscaCamposAdicionais.titulo == campoAdicionalTerritorial10) {
          campoTerritorial10 = criterioMostraTitulo;
          tituloTerritorial10 = checkNull(buscaCamposAdicionais.titulo);
        }
        se(buscaCamposAdicionais.titulo == campoAdicionalTerritorial11) {
          campoTerritorial11 = criterioMostraTitulo;
          tituloTerritorial11 = checkNull(buscaCamposAdicionais.titulo);
        }
        se(buscaCamposAdicionais.titulo == campoAdicionalTerritorial12) {
          campoTerritorial12 = criterioMostraTitulo;
          tituloTerritorial12 = checkNull(buscaCamposAdicionais.titulo);
        }
        se(buscaCamposAdicionais.titulo == campoAdicionalPredial1) {
          campoPredial1 = criterioMostraTitulo;
          tituloPredial1 = checkNull(buscaCamposAdicionais.titulo);
        }
        se(buscaCamposAdicionais.titulo == campoAdicionalPredial2) {
          campoPredial2 = criterioMostraTitulo;
          tituloPredial2 = checkNull(buscaCamposAdicionais.titulo);
        }
        
        se(buscaCamposAdicionais.titulo == campoAdicionalPredial3) {
          campoPredial3 = criterioMostraTitulo;
          tituloPredial3 = checkNull(buscaCamposAdicionais.titulo);
        }
        se(buscaCamposAdicionais.titulo == campoAdicionalPredial4) {
          campoPredial4 = criterioMostraTitulo;
          tituloPredial4 = checkNull(buscaCamposAdicionais.titulo);
          
        }
        se(buscaCamposAdicionais.titulo == campoAdicionalPredial5) {
          campoPredial5 = criterioMostraTitulo;
          tituloPredial5 = checkNull(buscaCamposAdicionais.titulo);
        }
        se(buscaCamposAdicionais.titulo == campoAdicionalPredial6) {
          campoPredial6 = criterioMostraTitulo;
          tituloPredial6 = checkNull(buscaCamposAdicionais.titulo);
          
        }
        se(buscaCamposAdicionais.titulo == campoAdicionalPredial7) {
          campoPredial7 = criterioMostraTitulo;
          tituloPredial7 = checkNull(buscaCamposAdicionais.titulo);
        }
        se(buscaCamposAdicionais.titulo == campoAdicionalPredial8) {
          campoPredial8 = criterioMostraTitulo;
          tituloPredial8 = checkNull(buscaCamposAdicionais.titulo);
        }
        se(buscaCamposAdicionais.titulo == campoAdicionalPredial9) {
          campoPredial9 = criterioMostraTitulo;
          tituloPredial9 = checkNull(buscaCamposAdicionais.titulo);
        }
        se(buscaCamposAdicionais.titulo == campoAdicionalPredial10) {
          campoPredial10 = criterioMostraTitulo;
          tituloPredial10 = checkNull(buscaCamposAdicionais.titulo);
        }
        se(buscaCamposAdicionais.titulo == campoAdicionalPredial11) {
          campoPredial11 = criterioMostraTitulo;
          tituloPredial11 = checkNull(buscaCamposAdicionais.titulo);
        }
        se(buscaCamposAdicionais.titulo == campoAdicionalPredial12) {
          campoPredial12 = criterioMostraTitulo;
          tituloPredial12 = checkNull(buscaCamposAdicionais.titulo);
        }
      }
    }
    
    se(enderecoEntrega != 'Contribuinte') {
      enderecoCarne = FONTE_TRIBUTOS.enderecoCorrespondencia.busca(criterio: criterioEndereco, primeiro: true);
      enderecoDescritivo = '';
      
      se(enderecoCarne.condominio?.nome != null) {
        condominioEnderecoDescritivo = ', Cond: ' + enderecoCarne.condominio?.nome + ' - ';
      }
      
      se(enderecoCarne?.logradouro != null && enderecoCarne?.logradouro != '') {
        enderecoDescritivo = enderecoCarne.logradouro?.tipoLogradouroDescricao + ' ' +
          enderecoCarne.logradouro?.nome + ', Nº ' + enderecoCarne.numero + ' - ' +
          condominioEnderecoDescritivo +
          enderecoCarne.bairro?.nome + '  - ' + enderecoCarne.logradouro?.municipio?.nome +
          "(" + enderecoCarne.logradouro?.municipio?.estado?.uf + ")" + "(" + enderecoCarne.cep + ")";
        complEndContrib = checkNull(enderecoCarne.complemento);
        blocoContrib = checkNull(enderecoCarne.bloco);
        apartamentoContrib = checkNull(enderecoCarne.apartamento);
        bairroContrib = checkNull(enderecoCarne.bairro?.nome);
        cidadeContrib = checkNull(enderecoCarne.logradouro.municipio.nome);
        estadoContrib = checkNull(enderecoCarne.logradouro.municipio.estado.uf);
        cepContrib = checkNull(enderecoCarne.cep);
      }
    }
    
    guias.sort { a,b -> b.debito.unica.valor <=> a.debito.unica.valor ?: a.debito.dtVencimento <=> b.debito.dtVencimento }.each { guia ->      
      montaQuantidadeId << guia.debito.idLancamento;
      montaQuantidadeImovel << guia.debito.idImovel;
      
      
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
      
      se(enderecoEntrega == 'Contribuinte' && enderecoContribuinte) {
        
        enderecoDescritivo = checkNull(enderecoContribuinte.logradouro?.tipoLogradouroDescricao) + ' ' +
          checkNull(enderecoContribuinte.logradouro?.nome) + ', Nº ' + enderecoContribuinte.numero + ' - ' +
          condominioEnderecoDescritivo +
          enderecoContribuinte.bairro?.nome + '  - ' + enderecoContribuinte.municipio?.nome +
          "(" + enderecoContribuinte.municipio?.estado?.uf + ")" + "(" + enderecoContribuinte.cep + ")";
        complEndContrib = checkNull(enderecoContribuinte.complemento);
        blocoContrib = checkNull(enderecoContribuinte.bloco);
        apartamentoContrib = checkNull(enderecoContribuinte.apartamento);
        bairroContrib = checkNull(enderecoContribuinte.bairro?.nome);
        cidadeContrib = checkNull(enderecoContribuinte.municipio.nome);
        estadoContrib = checkNull(enderecoContribuinte.municipio.estado.uf);
        cepContrib = checkNull(enderecoContribuinte.cep);
        se(enderecoContribuinte.condominio?.nome) {
          condominioEnderecoDescritivo = ', Cond: ' + enderecoContribuinte.condominio?.nome + ' - ';
        }
      }
      
      se(guia.$classificacao.valor == "DEBITO") {
        nroParcela = guia.debito.nroParcela;
        parcelaUnica = enumerador.converter(guia.debito.unica).valor;
        idContribuinteResponsavel = guia.debito.contribuinte.id;
        codContrib = guia.debito.contribuinte.codigo;
        nomeContribuinte = guia.debito.contribuinte.nome;
        ano = '' + guia.debito.ano;
        tipoCadastro = enumerador.converter(guia.debito.tipoCadastro).valor;
        descricaoCredito = guia.debito.descricaoCredito;
        dataVencimentoOriginal = Datas.formatar(guia.debito.dtVencimento, 'ddMMyyyy');
        quantidadeParcelas = guia.debito.qtdParcelas;
        referente = guia.debito.referente.descricao;
        cpfCnpj = guia.debito.contribuinte.cpfCnpj;
        lote = lote;
        quadra = quadra;
        loteamento = loteamento;
        situacaoDebito = guia.debito.situacao;
        lancamento = guia.debito.idLancamento;
        
        se(representaBarras == "Código de barras") {
          barrasCod = guia.codigoBarras;
        } senao {
          barrasCod = guia.represNumerica;
        }
      }
      
      //imprimir 'ano -------->' + ano + ' ---- ' + 'nroParcela -------->' + nroParcela + ' ---- ' + 'barrasCod ' + barrasCod + 'parcelaUnica -------->' + parcelaUnica + ' ---- ' + 'lancamento ------------->' + lancamento + "situacaoDebito ------------->" + situacaoDebito;
      dtVencimento = Datas.dataHora(guia.dataVcto?.ano, guia.dataVcto?.mes, guia.dataVcto?.dia, 12, 00); //resolve datas no horário de verão
      
      vcto = '';
      codigoContribuinte = 0;
      codigoImovel = 0;
      anoDebito = 0;
      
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
      
      se(lancamento != validaLancamento) {
        se(codContrib != codigoContribuinte && codImovel != codigoImovel) {
          numeroCarne = lancamento;
          codImovel = codImovel.toString().padLeft(9, '0');
          codContrib = guia.debito.contribuinte.codigo.toString().padLeft(9, '0');
          inscImo = inscricaoImobiliaria;
          nomeContrib = guia.debito.contribuinte.nome;
          endContrib = enderecoDescritivo;
        }
        
        iptuGraf.escrever(numeroCarne.toString().subTexto(0, 8) + Caracteres.repetir(" ", 8 - ("" + numeroCarne.toString().subTexto(0, 8)).tamanho()) +
                          codImovel.toString().subTexto(0, 9) + Caracteres.repetir(" ", 9 - ("" + codImovel.toString().subTexto(0, 9)).tamanho()) +
                          codContrib.toString().subTexto(0, 9) + Caracteres.repetir(" ", 9 - ("" + codContrib.toString().subTexto(0, 9)).tamanho()) +
                          inscImo.subTexto(0, 25) + Caracteres.repetir(" ", 25 - ("" + inscImo.subTexto(0, 25)).tamanho()) +
                          nomeContrib.subTexto(0, 60) + Caracteres.repetir(" ", 60 - ("" + nomeContrib.subTexto(0, 60)).tamanho()) +
                          endContrib.subTexto(0, 100) + Caracteres.repetir(" ", 100 - ("" + endContrib.subTexto(0, 100)).tamanho()) +
                          complEndContrib.subTexto(0, 50) + Caracteres.repetir(" ", 50 - ("" + complEndContrib.subTexto(0, 50)).tamanho()) +
                          blocoContrib.subTexto(0, 6) + Caracteres.repetir(" ", 6 - ("" + blocoContrib.subTexto(0, 6)).tamanho()) +
                          apartamentoContrib.subTexto(0, 8) + Caracteres.repetir(" ", 8 - ("" + apartamentoContrib.subTexto(0, 8)).tamanho()) +
                          bairroContrib.subTexto(0, 50) + Caracteres.repetir(" ", 50 - ("" + bairroContrib.subTexto(0, 50)).tamanho()) +
                          cidadeContrib.subTexto(0, 50) + Caracteres.repetir(" ", 50 - ("" + cidadeContrib.subTexto(0, 50)).tamanho()) +
                          estadoContrib.subTexto(0, 2) + Caracteres.repetir(" ", 2 - ("" + estadoContrib.subTexto(0, 2)).tamanho()) +
                          cepContrib.subTexto(0, 8) + Caracteres.repetir(" ", 8 - ("" + cepContrib.subTexto(0, 8)).tamanho()) +
                          endImo.subTexto(0, 100) + Caracteres.repetir(" ", 100 - ("" + endImo.subTexto(0, 100)).tamanho()) +
                          complImo.subTexto(0, 50) + Caracteres.repetir(" ", 50 - ("" + complImo.subTexto(0, 50)).tamanho()) +
                          bairroImo.subTexto(0, 50) + Caracteres.repetir(" ", 50 - ("" + bairroImo.subTexto(0, 50)).tamanho()) +
                          cepImo.subTexto(0, 8) + Caracteres.repetir(" ", 8 - ("" + cepImo.subTexto(0, 8)).tamanho()) +
                          loteamento.subTexto(0, 6) + Caracteres.repetir(" ", 6 - ("" + loteamento.subTexto(0, 6)).tamanho()) +
                          descLoteamento.subTexto(0, 50) + Caracteres.repetir(" ", 50 - ("" + descLoteamento.subTexto(0, 50)).tamanho()) +
                          blocoImo.subTexto(0, 6) + Caracteres.repetir(" ", 6 - ("" + blocoImo.subTexto(0, 6)).tamanho()) +
                          apartamentoImo.subTexto(0, 8) + Caracteres.repetir(" ", 8 - ("" + apartamentoImo.subTexto(0, 8)).tamanho()) +
                          quadra.subTexto(0, 12) + Caracteres.repetir(" ", 12 - ("" + quadra.subTexto(0, 12)).tamanho()) +
                          lote.subTexto(0, 12) + Caracteres.repetir(" ", 12 - ("" + lote.subTexto(0, 12)).tamanho()) +
                          campoTerritorial1.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoTerritorial1.toString().subTexto(0, 30)).tamanho()) +
                          campoTerritorial2.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoTerritorial2.toString().subTexto(0, 30)).tamanho()) +
                          campoTerritorial3.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoTerritorial3.toString().subTexto(0, 30)).tamanho()) +
                          campoTerritorial4.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoTerritorial4.toString().subTexto(0, 30)).tamanho()) +
                          campoTerritorial5.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoTerritorial5.toString().subTexto(0, 30)).tamanho()) +
                          campoTerritorial6.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoTerritorial6.toString().subTexto(0, 30)).tamanho()) +
                          campoTerritorial7.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoTerritorial7.toString().subTexto(0, 30)).tamanho()) +
                          campoTerritorial8.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoTerritorial8.toString().subTexto(0, 30)).tamanho()) +
                          campoTerritorial9.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoTerritorial9.toString().subTexto(0, 30)).tamanho()) +
                          campoTerritorial10.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoTerritorial10.toString().subTexto(0, 30)).tamanho()) +
                          campoTerritorial11.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoTerritorial11.toString().subTexto(0, 30)).tamanho()) +
                          campoTerritorial12.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoTerritorial12.toString().subTexto(0, 30)).tamanho()) +
                          campoPredial1.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoPredial1.toString().subTexto(0, 30)).tamanho()) +
                          campoPredial2.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoPredial2.toString().subTexto(0, 30)).tamanho()) +
                          campoPredial3.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoPredial3.toString().subTexto(0, 30)).tamanho()) +
                          campoPredial4.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoPredial4.toString().subTexto(0, 30)).tamanho()) +
                          campoPredial5.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoPredial5.toString().subTexto(0, 30)).tamanho()) +
                          campoPredial6.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoPredial6.toString().subTexto(0, 30)).tamanho()) +
                          campoPredial7.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoPredial7.toString().subTexto(0, 30)).tamanho()) +
                          campoPredial8.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoPredial8.toString().subTexto(0, 30)).tamanho()) +
                          campoPredial9.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoPredial9.toString().subTexto(0, 30)).tamanho()) +
                          campoPredial10.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoPredial10.toString().subTexto(0, 30)).tamanho()) +
                          campoPredial11.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoPredial11.toString().subTexto(0, 30)).tamanho()) +
                          campoPredial12.toString().subTexto(0, 30) + Caracteres.repetir(" ", 30 - ("" + campoPredial12.toString().subTexto(0, 30)).tamanho()));
        validaLancamento = lancamento;
      }
      
      parcela1 = nroParcela;
      se(parcelaUnica == 'SIM') {
        flagUnica = 'S';
      } senao {
        flagUnica = 'N';
      }
      
      vcto = dataVencimentoOriginal;
      valor1 = Caracteres.substituir(valorDocumento.toString(), '.', ',');
      cb1 = barrasCod;
      
      iptuGraf.escrever(
        Caracteres.repetir("0", 2 - ("" + parcela1.toString().subTexto(0, 2)).tamanho()) + parcela1.toString().subTexto(0, 2) +
        flagUnica.subTexto(0, 1) + Caracteres.repetir(" ", 1 - ("" + flagUnica.subTexto(0, 1)).tamanho()) +
        vcto.subTexto(0, 8) + Caracteres.repetir(" ", 8 - ("" + vcto.subTexto(0, 8)).tamanho()) +
        Caracteres.repetir("0", 12 - ("" + valor1.toString().subTexto(0, 12)).tamanho()) + valor1.toString().subTexto(0, 12) +
        cb1.subTexto(0, 48) + Caracteres.repetir(" ", 48 - ("" + cb1.subTexto(0, 48)).tamanho()));
      
      
      percorrer(guia.receitas.sort{it.receita.descricao}) { r ->
        
        receitas << [descricao: r.receita.descricao, abreviatura: r.receita.abreviatura, valor: r.valorTotal];
        nomeRec = r.receita.descricao;
        vl_devido1 = ((r.valorTotal) + r.valorDesconto) + 0.00;
        vl_devido1 = Caracteres.substituir(vl_devido1.toString(), '.', ',');
        vlDevDesc = r.valorTotal + 0.00;
        vlDevDesc = Caracteres.substituir(vlDevDesc.toString(), '.', ',');
        
        
        iptuGraf.escrever(
          nomeRec.subTexto(0, 25) + Caracteres.repetir(" ", 25 - ("" + nomeRec.subTexto(0, 25)).tamanho()) +
          Caracteres.repetir("0", 12 - ("" + vl_devido1.toString().subTexto(0, 12)).tamanho()) + vl_devido1.toString().subTexto(0, 12) +
          Caracteres.repetir("0", 12 - ("" + vlDevDesc.toString().subTexto(0, 12)).tamanho()) + vlDevDesc.toString().subTexto(0, 12));
      }
      
      codigoContribuinte = guia.debito.contribuinte.codigo;
      codigoImovel = guia.debito.idImovel;
      
      qtdRec = guia.receitas.size();
      
      se(qtdRec < 8) {
        iptuGraf.escrever(Caracteres.repetir(" ", ((8 - qtdRec) * 49) - ("" + espaco).tamanho()));
      }
    }
    
    se(contador <= 13) {
      iptuGraf.escrever(Caracteres.repetir(" ", ((13 - contador) * 463) - ("" + espaco).tamanho()));
    }
    
    iptuGraf.escrever(
      Caracteres.repetir(" ", 40 - ("" + listaAnosUnicosDividas.toString().subTexto(0, 40)).tamanho()) + listaAnosUnicosDividas.toString().subTexto(0, 40) +
      Caracteres.repetir(" ", 40 - ("" + nomeCorrespons.subTexto(0, 40)).tamanho()) + nomeCorrespons.subTexto(0, 40));
    
    iptuGraf.escrever(
      Caracteres.repetir(" ", 110 - ("" + listaEnglobados.toString().subTexto(0, 110)).tamanho()) + listaEnglobados.toString().subTexto(0, 110) +
      Caracteres.repetir(" ", 14 - ("" + cpfcnpjPropri.subTexto(0, 14)).tamanho()) + cpfcnpjPropri.subTexto(0, 14));
    
    linhaAtual = linhaAtual + 1;
    
    se(linhaAtual == Numeros.numero(limiteLinhas)) {
      Resultado.arquivo(iptuGraf);
      iptuGraf = criarNovoArquivo(nomeArquivo, primeiraLinha);
      linhaAtual = 0;
    } senao {
      iptuGraf.novaLinha();
    }
    //remove o referente do mapa
    //mapaGuiasEmitidas.remove(referente)
  }
}

Resultado.arquivo(iptuGraf);

Notificacao.nova('Arquivo para gráfica gerado pela fonte de dados!')
.para(usuario.id)
.enviar()

if (codTab > 0) {
  retorno = FONTE_TRIBUTOS.tabelaAuxiliar.registros.cria(
    parametros: [codigoTabelaAuxiliar: codTab],
    conteudo: [
      campo1: nomeArquivo,
      campo2: seq,
      campo3: Datas.formatar(Datas.hoje(), 'yyyy-MM-dd HH:mm:ss'),
    ]
  );
}

esquema = [
        quantidadeGuias    : Esquema.inteiro,
        tituloTerritorial1 : Esquema.caracter,
        tituloPredial1     : Esquema.caracter,
        tituloTerritorial2 : Esquema.caracter,
        tituloPredial2     : Esquema.caracter,
        tituloTerritorial3 : Esquema.caracter,
        tituloPredial3     : Esquema.caracter,
        tituloTerritorial4 : Esquema.caracter,
        tituloPredial4     : Esquema.caracter,
        tituloTerritorial5 : Esquema.caracter,
        tituloPredial5     : Esquema.caracter,
        tituloTerritorial6 : Esquema.caracter,
        tituloPredial6     : Esquema.caracter,
        tituloTerritorial7 : Esquema.caracter,
        tituloPredial7     : Esquema.caracter,
        tituloTerritorial8 : Esquema.caracter,
        tituloPredial8     : Esquema.caracter,
        tituloTerritorial9 : Esquema.caracter,
        tituloPredial9     : Esquema.caracter,
        tituloTerritorial10: Esquema.caracter,
        tituloPredial10    : Esquema.caracter,
        tituloTerritorial11: Esquema.caracter,
        tituloPredial11    : Esquema.caracter,
        tituloTerritorial12: Esquema.caracter,
        tituloPredial12    : Esquema.caracter,
        quantidadeImoveis  : Esquema.inteiro,
];

relatorio = Dados.dinamico.v2.novo(esquema);

quantidadeCarne = montaQuantidadeId.unique();
quantidadeCarne = quantidadeCarne.size();
quantidadeImovel = montaQuantidadeImovel.unique();
quantidadeImovel = quantidadeImovel.size();

linha = [
  quantidadeGuias    : quantidadeCarne,
  tituloTerritorial1 : campoAdicionalTerritorial1,
  tituloPredial1     : campoAdicionalPredial1,
  tituloTerritorial2 : campoAdicionalTerritorial2,
  tituloPredial2     : campoAdicionalPredial2,
  tituloTerritorial3 : campoAdicionalTerritorial3,
  tituloPredial3     : campoAdicionalPredial3,
  tituloTerritorial4 : campoAdicionalTerritorial4,
  tituloPredial4     : campoAdicionalPredial4,
  tituloTerritorial5 : campoAdicionalTerritorial5,
  tituloPredial5     : campoAdicionalPredial5,
  tituloTerritorial6 : campoAdicionalTerritorial6,
  tituloPredial6     : campoAdicionalPredial6,
  tituloTerritorial7 : campoAdicionalTerritorial7,
  tituloPredial7     : campoAdicionalPredial7,
  tituloTerritorial8 : campoAdicionalTerritorial8,
  tituloPredial8     : campoAdicionalPredial8,
  tituloTerritorial9 : campoAdicionalTerritorial9,
  tituloPredial9     : campoAdicionalPredial9,
  tituloTerritorial10: campoAdicionalTerritorial10,
  tituloPredial10    : campoAdicionalPredial10,
  tituloTerritorial11: campoAdicionalTerritorial11,
  tituloPredial11    : campoAdicionalPredial11,
  tituloTerritorial12: campoAdicionalTerritorial12,
  tituloPredial12    : campoAdicionalPredial12,
  quantidadeImoveis  : quantidadeImovel,
];

relatorio.inserirLinha(linha);

retornar relatorio;