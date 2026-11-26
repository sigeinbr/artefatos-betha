//parametros
//nome:valorSuperior, tipo do dado: Valor
//nome:gerarValor, tipo do dado: Lista simples(valor:(S,N), Valor padrão:Sim)
//nome:dhUltimoEnvio, Tipo do dado: Data
//nome:tipoCarga, Tipo do dado: Lista simples(valor:(INICIAL, INCREMENTAL), Valor padrão: INICIAL)
gerarValor = parametros.gerarValor.selecionado.valor;
tipoCarga = parametros.tipoCarga.selecionado.valor;
valorSuperior = parametros.valorSuperior.valor;
dhUltimoEnvio = parametros.dhUltimoEnvio.valor;

filtroSituacoes = ['CEDIDO_EMPRESTADO', 'EM_DESUSO', 'EM_MANUTENCAO', 'EM_USO'];

bensDados = Dados.patrimonio.v1.bens.movimentos;
situacoesBemDados = Dados.patrimonio.v1.bens.historicosituacoes;
organDados = Dados.patrimonio.v1.organogramas;

utilitarios = importar('transparenciafly.utilitarios');

if(tipoCarga == 'INCREMENTAL'){
    ano = dhUltimoEnvio.ano;
    mes = dhUltimoEnvio.mes;
    dia = dhUltimoEnvio.dia;
    filtroDhMovimento = Datas.dataHora(ano, mes, dia, 0, 0);
} else {
    filtroDhMovimento = Datas.dataHora(1900, 1, 1, 0, 0);
}

//LISTA OS BENS QUE TIVERAM A SITUAÇÃO ALTERADA
fonteHistoricosituacoes = Dados.patrimonio.v1.bens.historicosituacoes;
filtroHistoricosituacoes = "dhHistorico >= '" + filtroDhMovimento.formatar('yyyy-MM-dd HH:mm:ss') + "'";
dadosHistoricosituacoes = fonteHistoricosituacoes.busca(criterio: filtroHistoricosituacoes,campos: "situacao, bem(id)");

bens = [];
listaBens = [];

idBemAnt = 0;
for(def itemSituacoes : dadosHistoricosituacoes.sort{x,y -> x.bem.id <=> y.bem.id ?: y.dhHistorico <=> x.dhHistorico}) {
	idBem = itemSituacoes.bem.id;
  	situacaoBem = itemSituacoes.situacao;
  	if(idBem != idBemAnt){
        if(situacaoBem in filtroSituacoes) {
      	    listaBens << idBem;
        }
    }
  	idBemAnt = idBem;
}


//LISTA OS BENS MOVIMENTADOS DENTRO DO PERÍODO
filtroMovimento = "dhMovimento >= '" + filtroDhMovimento.formatar('yyyy-MM-dd HH:mm:ss') + "'";
if(valorSuperior){
    filtroMovimento = filtroMovimento + " and bemValor.vlAquisicao >= " + valorSuperior;
}

buscaBens = bensDados.busca(criterio: filtroMovimento, campos: 'bem(id, situacaoBem)', parametros:[transparencia:'SIM']);
idBemMovAnt = 0;
for(def itemMovimento : buscaBens.sort{x,y -> x.bem.id <=> y.bem.id ?: y.dhMovimento <=> x.dhMovimento}) {
	situacaoMov = itemMovimento.bem.situacaoBem;
  	idBemMov = itemMovimento.bem.id;
    if(idBemMov != idBemMovAnt) {
        if(situacaoMov in filtroSituacoes) {
            listaBens << idBemMov;
        }
    }
	idBemMovAnt = idBemMov;
}

//Remove ids de bens duplicados e divide lista de 20 em 20
listaBens = listaBens.unique { x, y -> x <=> y }.collate(20);

fields = 'bem(id, numeroPlaca, descricao, dataAquisicao, situacaoBem, numeroComprovante, organograma(configuracao(id), descricao, numero), bemValores(vlAquisicaoConvertido), localizacaoFisica(descricao), tipoAquisicao(descricao, classificacao), especieBem(descricao), responsavel(pessoa(nome)), tipoComprovante(tipo, descricao))';

for(def item : listaBens){
  idsBens = item;
  idsBens = ("" + idsBens).expressao(~/[\[\]]/).substituirPor("");
  filtro = "bem.id in ($idsBens)";
  listaBens = bensDados.busca(criterio: filtro, campos: fields, parametros:[transparencia:'SIM']);
  idBemMovAnt = 0;
  for(def itemMovimentoBem : listaBens.sort{x,y -> x.bem.id <=> y.bem.id ?: y.dhMovimento <=> x.dhMovimento}){
    idBem = itemMovimentoBem.bem.id;
    situacaoBem = itemMovimentoBem.bem.situacaoBem;
    if(idBem != idBemMovAnt){
      if(situacaoBem in filtroSituacoes) {
    	bens << itemMovimentoBem;
      }
    }
    idBemMovAnt = idBem;
  }
}

arquivoBens = Arquivo.novo('bens.txt', 'txt', [ encoding: 'iso-8859-1' ]);
arquivoBens.escrever("/");
arquivoBens.novaLinha();
arquivoBens.escrever('Bens');
arquivoBens.novaLinha();
arquivoBens.escrever('codigo_bem;placa_matricula;descricao;dt_aquisicao;centro_custo;situacao;valor_aquisicao;orgao;unidade;localizacao_fisica;tipo_aquisicao;desc_tipo_aquisicao;natur_descr;situacao_bem;responsavel;nro_documento;cod_tipo_documento;desc_tipo_documento');
arquivoBens.novaLinha();

listaOrgan = [:];
listaUnidade = [:];
for(def item : bens) {

    configOrgan = item.bem.organograma.configuracao.id;
    nroOrgao = Caracteres.esquerda(item.bem.organograma.numero, 2);
    nroUnidade = Caracteres.esquerda(item.bem.organograma.numero, 5);

    chaveMapaOrgao = [
            nroOrgan: nroOrgao
    ];

    filtroOrgao = "configuracao.id = " + configOrgan + " and nivel = 1 and numero like '" + nroOrgao +"%'";
    descricaoOrgao = "";

    if (listaOrgan[chaveMapaOrgao]) {
        descricaoOrgao = listaOrgan[chaveMapaOrgao].descricaoOrgao;
    } else {
        descricaoOrgaoList = organDados.busca(criterio: filtroOrgao, campos: "descricao");
        for(def descOrgao : descricaoOrgaoList) {
            descricaoOrgao = descOrgao.descricao;
            listaOrgan[chaveMapaOrgao] = [
                    nroOrgan: nroOrgao,
                    descricaoOrgao: utilitarios.removerCaracteresEspeciais(descOrgao.descricao)
            ];
        }
    }

    chaveMapaUnidade = [
            nroUnid: nroUnidade
    ];
    filtroUnidade = "configuracao.id = " + configOrgan + " and nivel = 2 and numero like '" + nroUnidade +"%'";
    descricaoUnidade = "";

    if(listaUnidade[chaveMapaUnidade]) {
        descricaoUnidade = listaUnidade[chaveMapaUnidade].descricaoUnidade;
    } else {
        descricaoUnidadeList = organDados.busca(criterio: filtroUnidade, campos: "descricao");
        for(def descUnidade : descricaoUnidadeList) {
            descricaoUnidade = descUnidade.descricao;
            listaUnidade[chaveMapaUnidade] = [
                    nroUnid: nroUnidade,
                    descricaoUnidade: utilitarios.removerCaracteresEspeciais(descUnidade.descricao)
            ];
        }
    }

    arquivoBens.escrever(item.bem.id + ";");
    arquivoBens.escrever(item.bem.numeroPlaca + ";");

    descricaoLista = item.bem.descricao.expressao(~/\n+/).dividir();
    descricao = ' ';
    percorrer(descricaoLista ){valor, posicao->
        descricao = descricao + ' ' + Caracteres.removeEspacos(valor);
    }
  	descricao = utilitarios.removerCaracteresEspeciais(descricao);

    arquivoBens.escrever(descricao.substituir(';', ',')  + ";");
    arquivoBens.escrever(item.bem.dataAquisicao.formatar('yyyy-MM-dd') + ";");
    arquivoBens.escrever(item.bem.organograma.descricao.replaceAll("–","-").replaceAll("“","\"").replaceAll("”","\"").replaceAll(";",".") + ";");
    if(item.bem.situacaoBem == "EM_USO"){
        arquivoBens.escrever("S;");
    }
    if(item.bem.situacaoBem == "EM_DESUSO"){
        arquivoBens.escrever("N;");
    }
    if(item.bem.situacaoBem == "CEDIDO_EMPRESTADO" || item.bem.situacaoBem == "EM_MANUTENCAO"){
        situacoesBem = situacoesBemDados.busca(criterio: "bem.id = " + item.bem.id, campos: "situacao", ordenacao:"dhHistorico desc");
        for(def item2 : situacoesBem){
            if(item2.situacao == "EM_USO"){
                arquivoBens.escrever("S;");
                break;
            }
            if(item2.situacao == "EM_DESUSO"){
                arquivoBens.escrever("N;");
                break;
            }
        }
    }
    if(gerarValor){
        arquivoBens.escrever(item.bem.bemValores.vlAquisicaoConvertido + ";");
    }else{
        arquivoBens.escrever(";");
    }

    arquivoBens.escrever(descricaoOrgao.replaceAll("–","-").replaceAll("“","\"").replaceAll("”","\"").substituir(';', ',').esquerda(50) + ";");
    arquivoBens.escrever(descricaoUnidade.replaceAll("–","-").replaceAll("“","\"").replaceAll("”","\"").substituir(';', ',') + ";");
    arquivoBens.escrever(item.bem.localizacaoFisica.descricao.replaceAll("–","-").replaceAll("“","\"").replaceAll("”","\"").substituir(';', ',') + ";");

    if(item.bem.tipoAquisicao.classificacao == "DOACAO_PAGAMENTO"){
        arquivoBens.escrever("A;");
    }
    if(item.bem.tipoAquisicao.classificacao == "DESMEMBRAMENTO"){
        arquivoBens.escrever("B;");
    }
    if(item.bem.tipoAquisicao.classificacao == "COMODATO"){
        arquivoBens.escrever("C;");
    }
    if(item.bem.tipoAquisicao.classificacao == "DOACAO"){
        arquivoBens.escrever("D;");
    }
    if(item.bem.tipoAquisicao.classificacao == "PRODUCAO_PROPRIA"){
        arquivoBens.escrever("F;");
    }
    if(item.bem.tipoAquisicao.classificacao == "OUTRAS_INCORPORACOES"){
        arquivoBens.escrever("I;");
    }
    if(item.bem.tipoAquisicao.classificacao == "LOCACAO"){
        arquivoBens.escrever("L;");
    }
    if(item.bem.tipoAquisicao.classificacao == "COMPRAS"){
        arquivoBens.escrever("M;");
    }
    if(item.bem.tipoAquisicao.classificacao == "PERMUTA"){
        arquivoBens.escrever("P;");
    }
    if(item.bem.tipoAquisicao.classificacao == "DESAPROPRIACAO"){
        arquivoBens.escrever("S;");
    }
    if(item.bem.tipoAquisicao.classificacao == "USUCAPIAO"){
        arquivoBens.escrever("U;");
    }

    arquivoBens.escrever(item.bem.tipoAquisicao.descricao.replaceAll("–","-").replaceAll("“","\"").replaceAll("”","\"").substituir(';', ',') + ";");
    arquivoBens.escrever(item.bem.especieBem.descricao.replaceAll("–","-").replaceAll("“","\"").replaceAll("”","\"").substituir(';', ',') + ";");
    if(item.bem.situacaoBem == "CEDIDO_EMPRESTADO"){
        arquivoBens.escrever("cedido;");
    }else{
        arquivoBens.escrever("Ativo;");
    }

    arquivoBens.escrever(item.bem.responsavel.pessoa.nome+';');
  	
  	arquivoBens.escrever(((item.bem.numeroComprovante).esquerda(20)?:'')+';');
  
  	codTipo = '';
    if(item.bem.tipoComprovante.tipo){
        switch(item.bem.tipoComprovante.tipo) {
            case 'NOTA_FISCAL': codTipo = '1'; break;
            case 'SENTENCA_JUDICIAL': codTipo = '2'; break;
            case 'GUIA_RECOLHIMENTO': codTipo = '3'; break;
            case 'OUTROS': codTipo = '4'; break;
            case 'RECIBO': codTipo = '5'; break;
            case 'FATURA': codTipo = '6'; break;
            case 'BILHETE_PASSAGEM': codTipo = '7'; break;
            case 'CUPOM_FISCAL': codTipo = '8'; break;
            case 'CONHECIMENTO': codTipo = '9'; break;
            default: codTipo = ''
        }
    }  	
    arquivoBens.escrever(codTipo+';');

    arquivoBens.escrever((item.bem.tipoComprovante?.descricao?:'').removeEspacos().esquerda(50));
    arquivoBens.novaLinha();
}

arquivoBens.escrever("/");
arquivoBens.novaLinha();
arquivoBens.escrever("Bens_Baixados");
arquivoBens.novaLinha();
arquivoBens.escrever("codigo_bem;placa;descricao;dt_aquisicao;dt_baixadas;motivo;historico;natur_descr;responsavel");
arquivoBens.novaLinha();

fieldsBaixado = "bem.id, bem.numeroPlaca, bem.descricao, bem.dataAquisicao, baixa.dhBaixa, baixa.motivo, baixa.observacao, bem.especieBem.descricao, bem.responsavel.pessoa.nome";

filtroBaixado = "bem.situacaoBem = 'BAIXADO' and baixa.id is not null and estornoBaixa.id is null";

if(valorSuperior){
    filtroBaixado = filtroBaixado + " and bemValor.vlAquisicao >= " + valorSuperior;
}

filtroBaixado = filtroBaixado + " and dhMovimento >= '" + filtroDhMovimento.formatar('yyyy-MM-dd HH:mm:ss') + "'";

bensBaixados = bensDados.busca(criterio: filtroBaixado, campos: fieldsBaixado);

for(def item : bensBaixados) {
    arquivoBens.escrever(item.bem.id + ";");
    arquivoBens.escrever(item.bem.numeroPlaca + ";");

    descricaoLista = item.bem.descricao.expressao(~/\n+/).dividir();
    descricao = ' ';
    percorrer(descricaoLista ){valor, posicao->
        descricao = descricao + ' ' + Caracteres.removeEspacos(valor);
    }
  	descricao = utilitarios.removerCaracteresEspeciais(descricao);

    arquivoBens.escrever(descricao.replaceAll("–","-").replaceAll("“","\"").replaceAll("”","\"").substituir(';', ',') + ";");
    arquivoBens.escrever(item.bem.dataAquisicao.formatar('yyyy-MM-dd') + ";");
    arquivoBens.escrever(item.baixa.dhBaixa.formatar('yyyy-MM-dd kk:mm:ss') + ";");

    motivoLista = item.baixa.motivo.expressao(~/\n+/).dividir();
    motivo = ' ';
    percorrer(motivoLista ){valor, posicao->
        motivo = motivo + ' ' + Caracteres.removeEspacos(valor);
    }
  	motivo = utilitarios.removerCaracteresEspeciais(motivo);

    observacaoLista = item.baixa.observacao.expressao(~/\n+/).dividir();
    observacao = ' ';
    percorrer(observacaoLista ){valor, posicao->
        observacao = observacao + ' ' + Caracteres.removeEspacos(valor);
    }
  	observacao = utilitarios.removerCaracteresEspeciais(observacao);

    arquivoBens.escrever(motivo.replaceAll("–","-").replaceAll("“","\"").replaceAll("”","\"").substituir(';', ',') + ";");
    arquivoBens.escrever(observacao.replaceAll("–","-").replaceAll("“","\"").replaceAll("”","\"").substituir(';', ',') + ";");
    arquivoBens.escrever(item.bem.especieBem.descricao.replaceAll("–","-").replaceAll("“","\"").replaceAll("”","\"").substituir(';', ',') + ";");
    arquivoBens.escrever(item.bem.responsavel.pessoa.nome.replaceAll("–","-").replaceAll("“","\"").replaceAll("”","\"").substituir(';', ','));
    arquivoBens.novaLinha();
}
retornar arquivoBens;
