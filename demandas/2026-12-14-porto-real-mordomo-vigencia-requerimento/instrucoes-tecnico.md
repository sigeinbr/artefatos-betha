# Instruções ao técnico: Mordomo de API do Maia (Tributos), PATCH de vigência

Ticket de origem: Movidesk 70947 (Porto Real, requerimento de isenção deferido com vigência até 2060).

## Artefato no Studio (Custom, Tributos)
- `[AGENTE] Mordomo de API do Maia` (script 9393997), versão 1 publicada, **nunca executado**.
  https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/9393997

## O que o script faz
1. Monta um lote de 1 registro:
   ```json
   [{"idIntegracao": "VIGENCIA<idGerado>",
     "manutencoesCalculos": {"idGerado": {"id": <idGerado>}, "dtFimVigencia": "aaaa-mm-dd"}}]
   ```
2. Faz `PATCH https://tributos.betha.cloud/service-layer-tributos/api/manutencoesCalculos` com `Authorization: Bearer <token>`.
3. Consulta `GET .../manutencoesCalculos/<idLote>` a cada 5 s, até 2 min, enquanto o `statusLote` for `NAO_PROCESSADO` ou `EM_PROCESSAMENTO`.
4. Imprime o status do lote e o retorno de cada registro. Termina com OK se o lote ficar `PROCESSADO`; caso contrário, para com o status.

## Parâmetros
- `token` (Senha, obrigatório): token de integração do Service Layer da entidade.
- `idGerado` (Inteiro, obrigatório): id do requerimento (`manutencoesCalculos`).
- `dtFimVigencia` (Data, obrigatório): nova data final de vigência.

## Pontos de atenção (da documentação OpenAPI do Service Layer)
- O schema `manutencoesCalculosUpdate` marca como obrigatórios `idGerado`, `abrangencia`, `idManutencoesCalculos`, `tipoRequerimento`, `tipoSolicitacao` e `dtRequerimento`, mesmo no PATCH. O corpo segue o pedido (só `idGerado` + campo). Se o lote voltar com erro de campo obrigatório, será preciso mandar esses campos também.
- `idIntegracao` aceita só letras e números (`^[a-zA-Z0-9]*$`, até 64), por isso é `VIGENCIA<id>`, sem espaço.
- `tipoVigencia` pode ser `ANO` ou `PERIODO`. Se o requerimento for por ANO, talvez seja preciso mudar `anoVigencia` em vez de `dtFimVigencia`.
- O número que a cliente cita (1852825) pode não ser o `idGerado`. Confira antes.

## Como executar (você)
1. EXECUTAR no detalhe, ligar "Executar no contexto de outra entidade" e escolher a Prefeitura de Porto Real.
2. Informar token, idGerado e a data.
3. Conferir no Tributos o fim de vigência do requerimento e se a situação continua Deferido.

## Como desfazer
Rodar de novo com a data final anterior (no exemplo do ticket, 31/12/2060).
