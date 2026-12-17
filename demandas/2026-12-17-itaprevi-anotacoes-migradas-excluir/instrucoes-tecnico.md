# Instruções ao técnico: excluir movimentações migradas a mais (ticket 71535)

## O que foi gerado
- `consulta-ids.sql`: lista (só leitura) as 4529 movimentações a excluir. Já rodada na `FPG_ITAPREV_FIVE`; o resultado está em `C:\Users\Neemias\Downloads\itaprevi_movimentacoes_a_excluir.csv` (colunas `id;chave;ano_ref`).
- `script.groovy`: script do cloud que lê essa planilha e faz `DELETE .../movimentacao-pessoal` em lotes de 300.

## Script no Studio (Custom, Folha)
`[AGENTE] Excluir movimentacoes pessoais migradas em lote` (script 9395047), versão 1, **publicado e não executado**. Compila ("Script compilado com sucesso."). Parâmetros já criados: `arquivo` (Arquivo), `ignorarCabecalho` (Sim/Não, padrão Sim), `delimitador` (padrão `;`), `EXECUTAR` (Sim/Não, **padrão Não**), `pular` e `quantidade` (inteiros, padrão 0). Token: `Variavel.TOKEN_FOLHA` cadastrado na entidade.

## Como executar
1. Abra o script 9395047, EXECUTAR, ligue "Executar no contexto de outra entidade" e escolha o Instituto de Previdência de Itaguaí (ITAPREVI). Anexe o CSV e rode com `EXECUTAR = Não`: deve dizer 4529 ids e devolver `SIMULACAO`.
2. Teste primeiro com `EXECUTAR = Sim`, `quantidade = 5`, e confira no Folha que as 5 sumiram (e que o Histórico da mesma matrícula continua).
3. Depois rode o resto, em partes se o Studio estourar o tempo: `pular = 5`, `quantidade = 1000`, depois `pular = 1005`, etc. Rodar de novo o mesmo trecho dá `ERRO` nos já excluídos (não repete dano).
4. Guarde o `retorno_exclusao_movimentacao.csv` (`EXCLUIDO`, `ERRO`, `PROCESSANDO`, `SEM_RETORNO`).

## Pontos a conferir
- **Só os ids da migração:** a planilha tem apenas ids da tabela de migração (`cloud_movimentacao_pessoal`) ligados a uma anotação da base legada. O script não busca por critério no cloud, então o que foi lançado direto no cloud não é tocado.
- O script **não foi executado** (grava dados), só compilado. Regra do agente: ele nunca executa no cliente um script que grava. O endpoint e o corpo `[{idIntegracao, idGerado, conteudo:{id}}]` seguem o padrão confirmado em `/rescisao`; `/movimentacao-pessoal` é o que o migrador usa no POST.
- Não há desfazer automático. Para recriar, corrija o `POST_movimentacao_pessoal` (filtrar só anotações `ano_ref = 'Histórico'`) antes de migrar de novo; as 1614 em erro e as já excluídas voltariam a ser enviadas se o filtro não existir.
- A movimentação sem anotação ligada (`-51510539-2021-01-04`, id 17066471) ficou de fora.

## Depois
Revise, renomeie (tire o `[AGENTE]`) e flexibilize se for usar em outro cliente. Essa parte é sua.
