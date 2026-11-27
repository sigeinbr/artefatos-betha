esquema = [
    idMaterial: Esquema.inteiro,
    codMaterial: Esquema.inteiro,
    descMaterial: Esquema.caracter,
    idEspecif: Esquema.inteiro,
    codEspecif: Esquema.inteiro,
    descEspecif: Esquema.caracter,
    dhMovimento: Esquema.caracter,
    tipoMovimento: Esquema.caracter,
    quantidade: Esquema.numero,
    saldoFisico: Esquema.numero,
    valorUnitario: Esquema.numero,
    codigoCentroCusto: Esquema.caracter,
    descCentroCusto: Esquema.caracter,
    nroLanc: Esquema.inteiro,
    saldoAnt: Esquema.numero,
    ehPrimeiro: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

p_almoxarifado = parametros.p_almoxarifado.selecionados?.valor?:nulo;
p_material = parametros.p_material.selecionado.valor;
p_especificacao = parametros.p_especificacao.selecionado?.valor?:nulo;
p_dataIni = parametros.p_dataini.valor?:nulo;
p_dataFin = parametros.p_datafin.valor?:nulo;
p_demonstraEspecif = parametros.p_demonstraEspecif.selecionado?.valor?:'NAO';

if (p_especificacao) {
    agrupaEspecificacao = false
} else {
    agrupaEspecificacao = (p_demonstraEspecif == 'NAO') ? false : true;    
}

fMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;

criterioMovimento = '';

if(p_almoxarifado){
    p_almoxarifado = ("" + p_almoxarifado).expressao(~/[\[\]]/).substituirPor("");
    criterioMovimento += "almoxarifado.id in ($p_almoxarifado) and ";
}

criterioMovimento += "material.id = $p_material";

if(p_especificacao){
    criterioMovimento += " and materialEspecificacao.id = $p_especificacao";
}

criterioMovimentoAnt = criterioMovimento;

if(p_dataIni) { 
  parametroDhInicial= Datas.dataHora(p_dataIni.ano, p_dataIni.mes, p_dataIni.dia, 0, 0);
  criterioMovimento += " and dataHoraMovimento >= '" + parametroDhInicial.formatar('yyyy-MM-dd HH:mm:ss') + "'";
  criterioMovimentoAnt += " and dataHoraMovimento < '" + parametroDhInicial.formatar('yyyy-MM-dd HH:mm:ss') + "'";
} else {
    criterioMovimentoAnt += " and dataHoraMovimento < '1900-01-01 00:00:00'";
}

if(p_dataFin) { 
  parametroDhFinal= Datas.dataHora(p_dataFin.ano, p_dataFin.mes, p_dataFin.dia, 23, 59);  
  criterioMovimento += " and dataHoraMovimento <= '" + parametroDhFinal.formatar('yyyy-MM-dd HH:mm:ss') + "'";
}

camposMovimento = 'organograma(numero, descricao), dataHoraMovimento, tipoMovimento, quantidadeMovimento, valorUnitarioMovimento,';
camposMovimento += ' entradaMaterial.numeroEntrada, saidaMaterial.numeroSaida, material(id, descricao, codigoMaterial),';
camposMovimento += ' materialEspecificacao(id, codigoEspecificacao, descricao)';

ordenacaoMovimento = agrupaEspecificacao ? 'materialEspecificacao.id, dataHoraMovimento' : 'dataHoraMovimento';

buscaMovimento = fMovimentoAlmoxarifado.busca(campos: camposMovimento, criterio: criterioMovimento, ordenacao: ordenacaoMovimento);

saldoMatAnt = 0;
saldoMat = 0;
ehPrimeiro = true;
codMovto = 0;
especificacaoLinha = 0;
camposMovimentoAnt = 'tipoMovimento, quantidadeMovimento';

for(itemMovimento in buscaMovimento) {
    if (agrupaEspecificacao && (especificacaoLinha != itemMovimento.materialEspecificacao.id)) {
        

        especificacaoLinha = itemMovimento.materialEspecificacao.id;
        ehPrimeiro = true;
        saldoMatAnt = 0;  

        buscaMovimentoAnt = fMovimentoAlmoxarifado.busca(campos: camposMovimentoAnt, criterio: criterioMovimentoAnt+" and materialEspecificacao.id = $itemMovimento.materialEspecificacao.id");

        for(itemMovimentoAnterior in buscaMovimentoAnt) {
            saldoMatAnt = itemMovimentoAnterior.tipoMovimento == 'ENTRADA' ? saldoMatAnt+itemMovimentoAnterior.quantidadeMovimento : saldoMatAnt-itemMovimentoAnterior.quantidadeMovimento;
        }
        
    } else if(ehPrimeiro) {
        buscaMovimentoAnt = fMovimentoAlmoxarifado.busca(campos: camposMovimentoAnt, criterio: criterioMovimentoAnt);

        for(itemMovimentoAnterior in buscaMovimentoAnt) {
            saldoMatAnt = itemMovimentoAnterior.tipoMovimento == 'ENTRADA' ? saldoMatAnt+itemMovimentoAnterior.quantidadeMovimento : saldoMatAnt-itemMovimentoAnterior.quantidadeMovimento;
        }
    }
    
    if (ehPrimeiro) {
        saldoMat = saldoMatAnt;          
    }

    if (itemMovimento.tipoMovimento == 'ENTRADA') {
        tpMovto = 'E';
        codMovto = itemMovimento.entradaMaterial.numeroEntrada;
        saldoMat += itemMovimento.quantidadeMovimento;
    } else {
        tpMovto = 'S';
        codMovto = itemMovimento.saidaMaterial.numeroSaida;
        saldoMat -= itemMovimento.quantidadeMovimento;
    }

    dataHrMovimento = itemMovimento.dataHoraMovimento
    dhMovString = Datas.dataHora(dataHrMovimento.ano, dataHrMovimento.mes, dataHrMovimento.dia, dataHrMovimento.hora, dataHrMovimento.minuto).formatar('dd/MM/yyyy HH:mm');

    fonte.inserirLinha([
        idMaterial: itemMovimento.material.id,
        codMaterial: itemMovimento.material.codigoMaterial,
        descMaterial: itemMovimento.material.descricao,
        idEspecif: itemMovimento.materialEspecificacao.id,
        codEspecif: itemMovimento.materialEspecificacao.codigoEspecificacao,
        descEspecif: itemMovimento.materialEspecificacao.descricao,
        dhMovimento: dhMovString,
        tipoMovimento: tpMovto,
        quantidade: itemMovimento.quantidadeMovimento,
        valorUnitario: itemMovimento.valorUnitarioMovimento,
        saldoFisico: saldoMat,
        codigoCentroCusto: itemMovimento.organograma.numero,
        descCentroCusto: itemMovimento.organograma.descricao,
        nroLanc: codMovto,
        saldoAnt: saldoMatAnt,
        ehPrimeiro: ehPrimeiro ? 'S' : 'N'
        ]);

    ehPrimeiro = false;

}

retornar fonte;