---
data: '2026-12-11'
sistema: tributos
status: validada
origem: 2026-12-10-porto-real-empresas-sem-nfse
tags: [tributos, e-nota, nota-eletronica, monitorDfe, nfs, fontes, sistema-58, sistema-122]
---

# Script do Tributos não lê as NFS-e do e-Nota (e o Monitor DF-e não funciona em script)

**Contexto:** o técnico pediu uma cópia, no Tributos (sistema 58), do script do e-Nota que lista empresas sem NFS-e emitida no período.

**Descoberta 1, as fontes do e-Nota não existem no Tributos:** a lista de fontes de um script do Tributos (`/dados/api/sistemas/@current/fontes/com-ativos`, rodada com o Tributos aberto) não tem `notaEletronica` nem `notaEletronicaParc`. O contrário funciona: o e-Nota (122) enxerga `Dados.tributos.v2`. Por isso, **relatório ou script que cruza nota emitida com cadastro do Tributos fica no e-Nota**.

**Descoberta 2, `Dados.monitorDfe.v1.nfs` (a única fonte de NFS-e no Tributos) não roda em script.** Em Porto Real, todas as tentativas deram erro, até com `primeiro: true` e sem critério:
- critério `dataHoraEmissao >= 2026-11-01 and dataHoraEmissao < 2026-12-01` → "Erro interno do servidor";
- `campos: "situacao"` → "O campo 'situacao' não existe em 'nfs'" (no tipo o nome é `situacaoNfs`; `situacao` só aparece nas expressões de filtro);
- `id, dataHoraEmissao, situacaoNfs, prestador(...)` e `chaveAcesso, codigoVerificacao` → `java.lang.Number.valueOf(java.lang.String)`;
- `id, prestador(cpf_cnpj)` → "O tipo 'Object' não existe";
- `id, numero, dataHoraEmissao` → "Não há um valor padrão definido para o tipo java.lang.Number".

As outras fontes com "nota" no Tributos são de **nota avulsa** (`tributos.v2.notasAvulsas`) e de **declaração de ISS** (`arrecadacao2.v1.declaracoes`), que não são a NFS-e emitida no e-Nota.

**Como usar:** pedido de "empresas que (não) emitiram nota" → faça no e-Nota (ver `2026-12-10-enota-notas-emitidas-e-empresas-ativas.md`). Se o técnico quiser no Tributos, explique que lá não há as notas.
