# Instruções ao técnico: Mordomo de API do Maia (Tributos), PATCH de vigência

Ticket de origem: Movidesk 70947 (Porto Real, requerimento de isenção deferido com vigência até 2060).

## Artefato no Studio (Custom, Tributos)
- `[AGENTE] Mordomo de API do Maia` (script 9393997), versão 2 publicada, **nunca executado**.
  https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/9393997

## O que o script faz (versão 2, padrão do técnico)
1. Lê o token da variável de ambiente `Variavel.token` (chave de integração da entidade).
2. Monta um registro só (objeto, não lista):
   ```json
   {"idIntegracao": "<idGerado>",
    "manutencoesCalculos": {"idGerado": {"id": <idGerado>}, "dtFimVigencia": "aaaa-mm-dd"}}
   ```
3. Faz `PATCH https://tributos.betha.cloud/service-layer-tributos/api/manutencoesCalculos` com `.chaveIntegracao(Variavel.token)` e `JSON.escrever(conteudo)`.
4. Imprime o JSON enviado e `envio => <código> => <conteúdo>`. Se o código ficar fora de 200..205, imprime `ERRO => ...`. Não consulta o lote.

## Parâmetros
- `idGerado` (Inteiro, obrigatório): id do requerimento (`manutencoesCalculos`).
- `dtFimVigencia` (Data, obrigatório): nova data final de vigência.
- A entidade precisa da variável de ambiente `token`.

## Pontos de atenção (da documentação OpenAPI do Service Layer)
- O schema `manutencoesCalculosUpdate` marca como obrigatórios `idGerado`, `abrangencia`, `idManutencoesCalculos`, `tipoRequerimento`, `tipoSolicitacao` e `dtRequerimento`, mesmo no PATCH. O corpo segue o pedido (só `idGerado` + campo). Se o lote voltar com erro de campo obrigatório, será preciso mandar esses campos também.
- `idIntegracao` aceita só letras e números (`^[a-zA-Z0-9]*$`, até 64): o id puro atende.
- A documentação descreve o corpo como **lista** de 1 a 50 registros; o padrão do técnico manda um objeto só (o mesmo que funciona em `guias`).
- Para ver se o processamento deu certo, consulte `GET .../manutencoesCalculos/<idLote>` com o `idLote` devolvido no envio.
- `tipoVigencia` pode ser `ANO` ou `PERIODO`. Se o requerimento for por ANO, talvez seja preciso mudar `anoVigencia` em vez de `dtFimVigencia`.
- O número que a cliente cita (1852825) pode não ser o `idGerado`. Confira antes.

## Como executar (você)
1. EXECUTAR no detalhe, ligar "Executar no contexto de outra entidade" e escolher a Prefeitura de Porto Real.
2. Conferir que a entidade tem a variável de ambiente `token` e informar idGerado e a data.
3. Conferir no Tributos o fim de vigência do requerimento e se a situação continua Deferido.

## Como desfazer
Rodar de novo com a data final anterior (no exemplo do ticket, 31/12/2060).
