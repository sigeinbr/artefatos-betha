# Instruções ao técnico: excluir movimentações migradas a mais (ticket 71535)

## O que foi gerado
- `consulta-ids.sql`: lista (só leitura) as 4529 movimentações a excluir. Já rodada na `FPG_ITAPREV_FIVE`; o resultado está em `C:\Users\Neemias\Downloads\itaprevi_movimentacoes_a_excluir.csv` (colunas `id;chave;ano_ref`).
- `script.groovy`: script do cloud que lê essa planilha e faz `DELETE .../movimentacao-pessoal` em lotes de 300.

## Script no Studio (Custom, Folha)
`[AGENTE] Excluir movimentacoes pessoais migradas em lote` (script 9395047), versão 1, **publicado e não executado**. Compila ("Script compilado com sucesso."). Parâmetros já criados: `arquivo` (Arquivo), `ignorarCabecalho` (Sim/Não, padrão Sim), `delimitador` (padrão `;`), `EXECUTAR` (Sim/Não, **padrão Não**), `pular` e `quantidade` (inteiros, padrão 0). Token: `Variavel.TOKEN_FOLHA` cadastrado na entidade.

## Como executar
1. Abra o script 9395047, EXECUTAR, ligue "Executar no contexto de outra entidade" e escolha o Instituto de Previdência de Itaguaí (ITAPREVI). Anexe o CSV.
2. **Pode rodar de novo quantas vezes quiser:** antes de cada lote o script consulta `Dados.pessoal.v2.movimentacao` (`id in (...)`) e **pula quem não existe mais** (`JA_EXCLUIDO`); só envia ao DELETE quem ainda existe.
3. Rode primeiro com `EXECUTAR = Não`: o log mostra por lote "N existem, M já excluídos". Se vier 0 existentes em todos os lotes antes de qualquer exclusão, o `id` da fonte não bate com o id gerado: pare e avise.
4. Rode com `EXECUTAR = Sim`. O script **envia todos os lotes de uma vez** (o envio é rápido; a demora é a execução no servidor) e depois espera 5 s e consulta o status de todos os lotes juntos, repetindo até terminarem. Se passar de ~8 min de espera (o Studio mata o script em 10 min de `esperar`), ele grava o retorno com os itens ainda sem resposta como `PROCESSANDO` e o **id do lote** na coluna Lote: você pode consultar o lote à mão (`.../pessoa/lotes/<id>`) ou rodar de novo com os mesmos parâmetros (quem já foi excluído é pulado).
5. Guarde o `retorno_exclusao_movimentacao.csv` (`EXCLUIDO`, `JA_EXCLUIDO`, `ERRO`, `PROCESSANDO`, `SEM_RETORNO`, .

## Pontos a conferir
- **Só os ids da migração:** a planilha tem apenas ids da tabela de migração (`cloud_movimentacao_pessoal`) ligados a uma anotação da base legada. O script não busca por critério no cloud, então o que foi lançado direto no cloud não é tocado.
- O script **não foi executado** (grava dados), só compilado. Regra do agente: ele nunca executa no cliente um script que grava. O endpoint e o corpo `[{idIntegracao, idGerado, conteudo:{id}}]` seguem o padrão confirmado em `/rescisao`; `/movimentacao-pessoal` é o que o migrador usa no POST.
- Não há desfazer automático. Para recriar, corrija o `POST_movimentacao_pessoal` (filtrar só anotações `ano_ref = 'Histórico'`) antes de migrar de novo; as 1614 em erro e as já excluídas voltariam a ser enviadas se o filtro não existir.
- A movimentação sem anotação ligada (`-51510539-2021-01-04`, id 17066471) ficou de fora.

## Depois
Revise, renomeie (tire o `[AGENTE]`) e flexibilize se for usar em outro cliente. Essa parte é sua.

## Consulta manual de um lote
O lote de movimentação pessoal se consulta em `https://pessoal.betha.cloud/service-layer/v1/api/matriculas/lotes/<idDoLote>` (o mesmo endereço que o migrador usa para o grupo de cadastros). Em `pessoa/lotes/<id>` o lote **não existe** (404). O id de cada lote está na coluna Lote do retorno e no log ("Enviando lote ...").
