/**********************************************************************************************************************************************************************************************************************************************************************************************************
Este script foi desenvolvido para ajustar a classificação de eventos em folhas de pagamento, com foco na regularização de deduções de moléstia grave e parcelas isentas. 
Ele foi projetado para corrigir o cálculo para clientes que não utilizam a fórmula padrão e que precisam ajustar informações em folhas de pagamento já calculadas e fechadas.

// Regras principais:
// A alteração deve ser aplicada apenas às folhas com data de pagamento entre 01/01/2025 e 31/12/2025.
// Somente devem ser alteradas as classificações de evento das folhas que:
//             Possuam os eventos selecionados no campo Eventos.
//             Contenham ao menos um evento com classificação “Parcela isenta IRRF - PARCISENIRRF” ou “Parcela isenta IRRF 13º salário - PARCISENIRRF13SAL”.
// A alteração da classificação será feita apenas para os eventos selecionados que não possuam classificação previamente informada.
// Ao selecionar o tipo de matricula Aposentado e processamento Mensal a classificação dos eventos selecionados deverá ser atualizada para BENEFICIOAPOSENT
// Ao selecionar o tipo de matricula Aposentado e processamento Décimo Terceiro a classificação deverá ser atualizada para INTEG13SALAPOSENT
// Ao selecionar o tipo de matricula Pensionista e processamento Mensal a classificação dos eventos selecionados deverá ser atualizada para BENEFICIOPENSAO
// Ao selecionar o tipo de matricula Pensionista e processamento Décimo Terceiro a classificação deverá ser atualizada para INTEG13SALPENS

É importante ressaltar que essa fonte de dados deve ser utilizada exclusivamente pelo script, não sendo recomendada para outros processos. Isso garante que as modificações sejam aplicadas de forma controlada e segura, sem interferir em outros processos do sistema.

O script recebe os parâmetros necessários, e via fonte de dados realiza as alterações diretamente na base executada. 

Tanto o script quanto a fonte de dados foram desenvolvidos especificamente para este chamado, FOL-76061. Caso seja necessário, consulte este chamado para mais detalhes sobre a implementação e funcionamento.
/**********************************************************************************************************************************************************************************************************************************************************************************************************///

pTipoMatricula = parametros.tipoMatricula.selecionado?.valor
pEventos = parametros.eventos.selecionados?.valor?.join(',')

dadosRemuneracoes = Dados.folha.v2.remuneracoes.alterarClassificacaoLegado(parametros:["eventoIds":pEventos,"tipoMatricula":pTipoMatricula])

imprimir dadosRemuneracoes






