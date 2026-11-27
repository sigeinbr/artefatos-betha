/*
Importação de arquivo de coletora, contendo o seguinte layout:

1 a 8 (8)= não identificado, colocar ZEROS (00000000)
9 a 21 (13) = id da especificação do material (0000000000000)
22 a 27 (6) = quantidade inventário (000000)
*/

executaSaldoMaterial = importar("saldo.material.almoxarifado");
executaInsereAjusteItem = importar("coletor_insereajusteitem");
executaInsereAjusteItemOrganograma = importar("coletor_insereajusteitemorganograma");

p_arquivo = parametros.p_arquivo.valor;
p_idInventario = parametros.p_idInventario.selecionado.valor;
p_contagem = parametros.p_contagem.selecionado.valor;
p_organograma = parametros.p_organograma.selecionado.valor;
p_configOrganograma = parametros.p_configOrganograma?.selecionado?.valor?:null;

contagemParametro = 0;
contagemInventario = 0;
idEntidade = 0;
vEspecificacao = 0;
vQuantidade = 0;
possuiItem = false;
hoje = Datas.hoje();

fonteInventarioItem = Dados.almoxarifado.v1.inventarioItem;

camposInventario = 'numeroInventario, contagem, situacao, dataAbertura, entidade(id), almoxarifado(id)';
criterioInventario = "id = $p_idInventario";

buscaInventario = Dados.almoxarifado.v1.inventarios.busca(campos: camposInventario, criterio: criterioInventario);

for(item in buscaInventario) {
	contagemFonteInventario = item.contagem;
  	inventario = item.numeroInventario;
    idEntidade = item.entidade.id;
    idAlmoxarifado = item.almoxarifado.id;
    situacaoInventario = item.situacao;
    anoInventario = item.dataAbertura.ano;
}

if(p_configOrganograma){
    camposParametro = 'configOrgan(id, descricao)';
    criterioParametro = "exercicio = ${anoInventario}";

    buscaParametro = Dados.almoxarifado.v1.parametrosExercicios.busca(campos: camposParametro, criterio: criterioParametro);

    for (itemParametro in buscaParametro) {
        idConfiguracaoOrganograma = itemParametro.configOrgan.id;
        descricaoConfiguracaoOrganograma = itemParametro.configOrgan.descricao;
    }

    if((p_configOrganograma != idConfiguracaoOrganograma.toString())) {
        suspender "A configuração de organograma selecionado difere da configuração do organograma em uso no exercício. Selecione nos parâmetros do script a configuração de organograma '${descricaoConfiguracaoOrganograma}'";
    }
    
}

if(situacaoInventario == 'ENCERRADO'){
    suspender "O inventário ${inventario} já está encerrado!";
}

contagemParametro = p_contagem == 'UM' ? 1 : p_contagem == 'DOIS' ? 2 : 3;
contagemInventario  = contagemFonteInventario == 'UM' ? 1 : contagemFonteInventario == 'DOIS' ? 2 : 3;

if(contagemParametro > contagemInventario) {
	suspender "A contagem informada nos parâmetros ($contagemParametro) é maior que a quantidade de contagem informada no inventário $inventario ($contagemInventario)";
}


mapa = [:];
linhasValidas = false;

arquivo = Arquivo.ler(p_arquivo, 'txt');

percorrer(enquanto: { arquivo.contemProximaLinha() }) {
    linha = arquivo.lerLinha().trim();
  	if(linha.length() == 27) { 
      	linhasValidas = true;
    	idEspecificacao = linha.substring(8,21).toLong();
  		quantidade = linha.substring(21,27).toInteger();  
      
      if(mapa[idEspecificacao]){
        	mapa[idEspecificacao] += quantidade;
      } else {
        mapa[idEspecificacao] = quantidade;      
		}
	}
}

if(!linhasValidas) {
	suspender "Conteúdo do arquivo inválido ou vazio!";  	
}

mapa.each { k, v ->
    
    vEspecificacao = k;
    vQuantidade = v;

    possuiItem = false;

    saldoMaterial = executaSaldoMaterial.calculaSaldoAlmoxarifado(idAlmoxarifado, vEspecificacao, hoje).saldoFisico;
    diferenca = vQuantidade - saldoMaterial;

    if(saldoMaterial == 0){

        camposEspecificacao = 'material(codigoMaterial, descricao), codigoEspecificacao';
        criterioEspecificacao = "id = ${vEspecificacao}";

        buscaEspecificacao = Dados.almoxarifado.v1.materiais.especificacoes.busca(campos: camposEspecificacao, criterio: criterioEspecificacao);

        existeMaterial = false;
        for (itemEspecificacao in buscaEspecificacao) {
            existeMaterial = true;
            fCodigoMaterial = itemEspecificacao.material.codigoMaterial;
            fDescricaoMaterial = itemEspecificacao.material.descricao;
            fCodigoEspecificacao = itemEspecificacao.codigoEspecificacao;            
        }

        if(existeMaterial){
            imprimir "O material ${fCodigoMaterial} - ${fDescricaoMaterial} com a especificação ${fCodigoEspecificacao} possui saldo zero, por este motivo não poderá entrar no inventário.";
        } else {
            imprimir "Não existe nenhum material com o identificador da especificação ${vEspecificacao}";
        }
        
        return
    }

    camposInventarioItem = 'id, numeroItem, quantidade, material(id), primeiraContagem, segundaContagem, terceiraContagem, diferenca';
    criterioInventarioItem = "inventario.id = ${p_idInventario} and materialEspecificacao.id = ${vEspecificacao}";    

    buscaInventarioItem = fonteInventarioItem.busca(campos: camposInventarioItem, criterio: criterioInventarioItem);

    for (itemInventarioItem in buscaInventarioItem) {

        possuiItem = true;
        primeiraContagem = null;
        segundaContagem = null;
        terceiraContagem = null;

        idItem = itemInventarioItem.id;
        numeroItem = itemInventarioItem.numeroItem;
        quantidadeItem = itemInventarioItem.quantidade;
        materialIdItem = itemInventarioItem.material.id;

        if(itemInventarioItem.primeiraContagem) {
            primeiraContagem = itemInventarioItem.primeiraContagem;
        };
        if(itemInventarioItem.segundaContagem) {
            segundaContagem = itemInventarioItem.segundaContagem;
        };
        if(itemInventarioItem.terceiraContagem) {
            terceiraContagem = itemInventarioItem.terceiraContagem;
        };
        
        diferencaItem = itemInventarioItem.diferenca;

        if(p_contagem == 'UM'){
            itemInventario = [
                id: idItem,
                inventario : [id: p_idInventario],
                material : [id: materialIdItem],
                materialEspecificacao: [id: vEspecificacao],
                numeroItem: numeroItem,
                primeiraContagem: vQuantidade,
                segundaContagem: segundaContagem,
                terceiraContagem: terceiraContagem,
                quantidade: quantidadeItem,
                possuiOrganograma: "false"              	
            ];
        } else if(p_contagem == 'DOIS'){
            itemInventario = [
                id: idItem,
                inventario : [id: p_idInventario],
                material : [id: materialIdItem],
                materialEspecificacao: [id: vEspecificacao],
                numeroItem: numeroItem,
                primeiraContagem: primeiraContagem,
                segundaContagem: vQuantidade,
                terceiraContagem: terceiraContagem,
                quantidade: quantidadeItem,
                possuiOrganograma: "false"
            ];            
        } else {
            itemInventario = [
                id: idItem,
                inventario : [id: p_idInventario],
                material : [id: materialIdItem],
                materialEspecificacao: [id: vEspecificacao],
                numeroItem: numeroItem,
                primeiraContagem: primeiraContagem,
                segundaContagem: segundaContagem,
                terceiraContagem: vQuantidade,
                quantidade: quantidadeItem,
                possuiOrganograma: "false"       
            ];            
        }

        if(contagemInventario == contagemParametro){
                  itemInventario << [diferenca : (vQuantidade - saldoMaterial)];
        }

        atualizaInventarioItem = fonteInventarioItem.atualiza(conteudo: itemInventario);
        
    }

    if(!possuiItem){

        if(p_contagem == 'UM'){
            itemInventario = [
                inventario : [id: p_idInventario],                
                materialEspecificacao: [id: vEspecificacao],                
                primeiraContagem: vQuantidade
            ]
        } else if(p_contagem == 'DOIS'){
            itemInventario = [
                inventario : [id: p_idInventario],                
                materialEspecificacao: [id: vEspecificacao],                
                segundaContagem: vQuantidade                
            ]
        } else {
            itemInventario = [
                inventario : [id: p_idInventario],                
                materialEspecificacao: [id: vEspecificacao],                
                terceiraContagem: vQuantidade
            ]
        }

        criaInventarioItem = fonteInventarioItem.cria(conteudo: itemInventario);
        
    }

    if(diferenca != 0 && (contagemParametro == contagemInventario)) {
        idInventarioItemAjuste = executaInsereAjusteItem.insereDadosInventarioItem(idEntidade, p_idInventario, vEspecificacao, p_organograma, diferenca);
        executaInsereAjusteItemOrganograma.insereDadosInventarioItemOrganograma(idEntidade, p_organograma, idInventarioItemAjuste, diferenca);
    }

}