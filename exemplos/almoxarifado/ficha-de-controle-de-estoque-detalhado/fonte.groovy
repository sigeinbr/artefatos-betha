esquema = [
    codMaterial: Esquema.inteiro,
    descrMaterial: Esquema.caracter,
    unidMedida: Esquema.caracter,
    idEspecif: Esquema.inteiro,
  	codEspecif: Esquema.inteiro,
    descrEspecif: Esquema.caracter,
    saldoFisicoInicial: Esquema.numero,
    saldoFinancInicial: Esquema.numero,
    saldoFisicoFinal: Esquema.numero,
    saldoFinancFinal: Esquema.numero,
    dataMov: Esquema.data,
    codMov: Esquema.inteiro,
    tipoMov: Esquema.caracter,
    natureza: Esquema.caracter,
    documento: Esquema.caracter,
    fornecedor: Esquema.caracter,
    codOrganograma: Esquema.caracter,
    qtdMovimento: Esquema.numero,
    vlrUnitMovimento: Esquema.numero,
    totalMovimento: Esquema.numero,
    saldoFisico: Esquema.numero,
    saldoFinanc: Esquema.numero,
    precoMedio: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema);

p_almoxarifado = parametros.p_almoxarifado?.selecionados?.valor?:nulo;
p_dataIni = parametros.p_dataini?.valor?:nulo;
p_dataFin = parametros.p_datafin?.valor?:nulo;
p_material = parametros.p_material?.selecionado?.valor?:nulo;
p_especificacao = parametros.p_especificacao?.selecionado?.valor?:nulo;

fMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;

criterioMovimento = '';

hoje = Datas.hoje();

if(p_almoxarifado){
    p_almoxarifado = ("" + p_almoxarifado).expressao(~/[\[\]]/).substituirPor("");
    criterioMovimento += "almoxarifado.id in ($p_almoxarifado) and ";
}


if(p_material){
    criterioMovimento += "material.id in ($p_material) and ";
}

if(p_especificacao){
    criterioMovimento += "materialEspecificacao.id in ($p_especificacao) and ";
}

criterioMovimentoAnt = '';
criterioMovimentoFin = '';
criterioMovimentoAnt = criterioMovimento;
criterioMovimentoFin = criterioMovimento;

if(p_dataFin) { 
  parametroDhFinal= Datas.dataHora(p_dataFin.ano, p_dataFin.mes, p_dataFin.dia, 23, 59);  
  criterioMovimento += " dataHoraMovimento <= '" + parametroDhFinal.formatar('yyyy-MM-dd HH:mm:ss') + "'";  
  parametroDhFinal = Datas.dataHora(hoje.ano, 12, 31, 23, 59);
  criterioMovimentoFin += " dataHoraMovimento <= '" + parametroDhFinal.formatar('yyyy-MM-dd HH:mm:ss') + "'";
} else {    
    parametroDhFinal = Datas.dataHora(hoje.ano, hoje.mes, hoje.dia, 23, 59);
    criterioMovimento += "dataHoraMovimento <= '"+parametroDhFinal.formatar('yyyy-MM-dd HH:mm:ss')+"'";
    criterioMovimentoFin += "dataHoraMovimento <= '"+parametroDhFinal.formatar('yyyy-MM-dd HH:mm:ss')+"'";
}

if(p_dataIni) {         
  parametroDhInicial= Datas.dataHora(p_dataIni.ano, p_dataIni.mes, p_dataIni.dia, 0, 0);
  criterioMovimento += " and dataHoraMovimento >= '" + parametroDhInicial.formatar('yyyy-MM-dd HH:mm:ss') + "'";
  criterioMovimentoAnt += "dataHoraMovimento < '" + parametroDhInicial.formatar('yyyy-MM-dd HH:mm:ss') + "'";
} else {    
    criterioMovimento += " and dataHoraMovimento >= '1900-01-01 00:00:00'";
    criterioMovimentoAnt += "dataHoraMovimento < '1900-01-01 00:00:00'";
}

camposMovimento = 'material(codigoMaterial, id, descricao, unidadeMedida(simbolo)), materialEspecificacao(id, descricao, codigoEspecificacao), ';
camposMovimento += 'tipoMovimento, dataHoraMovimento, quantidadeMovimento, valorUnitarioMovimento, valorTotalMovimento, precoMedio, ';
camposMovimento += 'entradaMaterial(numeroEntrada, naturezaMovimentacao(descricao), numeroComprovante, serie, fornecedor(pessoa(nome))), ';
camposMovimento += 'saidaMaterial(numeroSaida, naturezaMovimentacao(descricao)), organograma(numero)';

ordenacaoMovimento = 'material.descricao, material.id, materialEspecificacao.id, dataHoraMovimento';

vSaldoFisico = 0;   
vSaldoFinanceiro = 0;
idEspecificAnt = 0;

buscaMovimento = fMovimentoAlmoxarifado.busca(campos: camposMovimento, criterio: criterioMovimento, ordenacao: ordenacaoMovimento);

for (itemMovimento in buscaMovimento) {
    vCodMaterial = itemMovimento.material.codigoMaterial;
    vIdMaterial = itemMovimento.material.id;
    vDescrMaterial = itemMovimento.material.descricao;
    vUnidMedida = itemMovimento.material.unidadeMedida.simbolo;
    vIdEspecificacao = itemMovimento.materialEspecificacao.id;
    vDescrEspecificacao = itemMovimento.materialEspecificacao.descricao;
    vCodEspecificacao = itemMovimento.materialEspecificacao.codigoEspecificacao;
    vTipoMovimento = itemMovimento.tipoMovimento;
    vDataHoraMovimento = itemMovimento.dataHoraMovimento;
    vQtdMovimento = itemMovimento.quantidadeMovimento;
    vVlrUnitario = itemMovimento.valorUnitarioMovimento;
    vNroMovimento = itemMovimento?.entradaMaterial?.numeroEntrada?:itemMovimento.saidaMaterial.numeroSaida;
    vNatureza = itemMovimento.entradaMaterial?.naturezaMovimentacao?.descricao?:itemMovimento.saidaMaterial.naturezaMovimentacao.descricao;    
  	vFornecedor = itemMovimento.entradaMaterial?.fornecedor?.pessoa.nome?:'';
    vOrganograma = itemMovimento.organograma.numero;
    vPrecoMedio = itemMovimento.precoMedio;  
  
    if(itemMovimento.entradaMaterial.numeroComprovante){
        vDocumento = itemMovimento.entradaMaterial.numeroComprovante;
        if(itemMovimento.entradaMaterial.serie) {
            vDocumento += '/'+itemMovimento.entradaMaterial.serie;
        }
    } else {
        vDocumento = ''    
    }
  
	//O saldo inicial e final ficarão iguais em todas as linhas (rodapé do relatório)
    if(idEspecificAnt != vIdEspecificacao) {
        vSaldoFisicoAnt = 0;
        vSaldoFinanceiroAnt = 0;        

        camposMovimentoAntFin = 'tipoMovimento, quantidadeMovimento, valorTotalMovimento';
        
        //Calculando saldo anterior do material      
        vSaldoFisicoAnt = 0;
        vSaldoFinanceiroAnt = 0;
        
        buscaMovimentoAnt = fMovimentoAlmoxarifado.busca(campos: camposMovimentoAntFin, criterio: criterioMovimentoAnt);

        for (itemAnt in buscaMovimentoAnt) {

            if(itemAnt.tipoMovimento == 'ENTRADA'){
                vSaldoFisicoAnt += itemAnt.quantidadeMovimento;
                vSaldoFinanceiroAnt += itemAnt.valorTotalMovimento;
            } else {
                vSaldoFisicoAnt -= itemAnt.quantidadeMovimento;
                vSaldoFinanceiroAnt -= itemAnt.valorTotalMovimento;
            }
        }

        vSaldoFisico = vSaldoFisicoAnt;   
        vSaldoFinanceiro = vSaldoFinanceiroAnt;

        //Calculando saldo final do material
        vSaldoFisicoFin = 0;
        vSaldoFinanceiroFin = 0;
        
        buscaMovimentoFin = fMovimentoAlmoxarifado.busca(campos: camposMovimentoAntFin, criterio: criterioMovimentoFin);

        for (itemFin in buscaMovimentoFin) {

            if(itemFin.tipoMovimento == 'ENTRADA'){
                vSaldoFisicoFin += itemFin.quantidadeMovimento;
                vSaldoFinanceiroFin += itemFin.valorTotalMovimento;
            } else {
                vSaldoFisicoFin -= itemFin.quantidadeMovimento;
                vSaldoFinanceiroFin -= itemFin.valorTotalMovimento;
            }
        }
    }

    if(itemMovimento.tipoMovimento == 'ENTRADA'){
        vSaldoFisico += itemMovimento.quantidadeMovimento;
        vSaldoFinanceiro += itemMovimento.valorTotalMovimento;
    } else {
        vSaldoFisico -= itemMovimento.quantidadeMovimento;
        vSaldoFinanceiro -= itemMovimento.valorTotalMovimento;
    }    
  
  	vSaldoFinanceiro = Numeros.arredonda(vSaldoFinanceiro,2);

    fonte.inserirLinha([
        codMaterial: vCodMaterial,
        descrMaterial: vDescrMaterial,
        unidMedida: vUnidMedida,
      	idEspecif: vIdEspecificacao,
        codEspecif: vCodEspecificacao,
        descrEspecif: vDescrEspecificacao,
		saldoFisicoInicial: vSaldoFisicoAnt,
		saldoFinancInicial: vSaldoFinanceiroAnt,
		saldoFisicoFinal: vSaldoFisicoFin,
		saldoFinancFinal: vSaldoFinanceiroFin,
        dataMov: vDataHoraMovimento,
        codMov: vNroMovimento,
        tipoMov: vTipoMovimento,
        natureza: vNatureza,
        documento: vDocumento,
        fornecedor: vFornecedor,
        codOrganograma: vOrganograma,
        qtdMovimento: vQtdMovimento,
        vlrUnitMovimento: vVlrUnitario,
        totalMovimento: (vQtdMovimento*vVlrUnitario),
        saldoFisico: vSaldoFisico,
        saldoFinanc: vSaldoFinanceiro,
        precoMedio: vPrecoMedio
    ]);

    idEspecificAnt = vIdEspecificacao;
}

retornar fonte;
