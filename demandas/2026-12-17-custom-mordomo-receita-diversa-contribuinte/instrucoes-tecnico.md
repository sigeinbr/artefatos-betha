# Instruções ao técnico: Mordomo de API do Maia (Tributos), contribuinte da receita diversa

## Artefato no Studio (Custom, Tributos)
- `[AGENTE] Mordomo de API do Maia` (script 9393997), versão 4 publicada, **nunca executado**.
  https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/9393997

## O que o script faz
1. Lê as dívidas que têm receita diversa e agrupa pela receita diversa (várias parcelas geram um envio só).
2. Compara o contribuinte da dívida com o do cadastro da receita diversa.
3. Se forem diferentes, imprime `DIVERGENTE` com o de/para e faz `PATCH https://tributos.betha.cloud/service-layer-tributos/api/receitasDiversas`:
   ```json
   {"idIntegracao": "<id>", "receitasDiversas": {"idGerado": {"id": <id>}, "idPessoa": <contribuinte da dívida>}}
   ```
4. Imprime `envio => código => conteúdo`, ou `ERRO => ...` fora de 200..205, e um resumo no fim. Não consulta o lote.

A dívida não é alterada. Se as dívidas da mesma receita diversa estiverem em nome de pessoas diferentes, imprime `CONFLITO` e não envia.

## Parâmetro
- `idReceitaDiversa` (Inteiro, opcional): corrige só essa receita diversa. **Vazio corrige todas as divergentes da entidade.**
- A entidade precisa da variável de ambiente `token`.

## Como executar (você)
1. EXECUTAR, ligar "Executar no contexto de outra entidade" e escolher o cliente.
2. Primeira vez: `idReceitaDiversa` = 176338563. Se sair "Dividas lidas: 0", o número pode ser o código da tela, e não o id.
3. Conferir o cadastro no Tributos e, se estiver certo, rodar com o parâmetro vazio.

## Pontos de atenção
- A documentação marca `dtReceitaDiversa` como obrigatório mesmo no PATCH. O corpo segue o seu padrão (só `idGerado` e o campo). Se o lote voltar com erro de campo obrigatório, será preciso mandar também a data.
- Código 200 só diz que o lote entrou na fila. Para ver o resultado: `GET .../receitasDiversas/<idLote>`.
- Rodar de novo antes de a fila terminar reenvia os mesmos registros (com o mesmo valor).

## Como desfazer
Guarde o log: cada linha `DIVERGENTE` traz o id do contribuinte anterior (`de:`). Desfazer é um PATCH com esse `idPessoa`.
