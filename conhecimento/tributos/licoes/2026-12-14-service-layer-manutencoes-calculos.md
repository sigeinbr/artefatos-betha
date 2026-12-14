---
data: '2026-12-14'
sistema: tributos
status: nao_validada
origem: 2026-12-14-porto-real-mordomo-vigencia-requerimento
tags: [service-layer, patch, manutencoesCalculos, requerimento, vigencia, openapi]
---

# Service Layer do Tributos: documentação OpenAPI e o recurso `manutencoesCalculos`

**Descoberta:** a página "API Service layer" da central de ajuda (`arrecadacao.ajuda.betha.cloud/tributos/conteudostecnicos/migracao/`) só embute o Swagger. A especificação completa (OpenAPI 3, ~6 MB) sai direto de `https://tributos.betha.cloud/service-layer-tributos/docs`, sem login. Lendo o JSON com Python dá para listar recursos e schemas sem abrir o Swagger.

**Requerimentos (isenção, imunidade, revogação...)** = recurso `manutencoesCalculos` (`GET /{idLote}`, `POST`, `PUT`, `PATCH`, `DELETE`). Schema `manutencoesCalculosUpdate`:
- `idIntegracao`: só letras e números (`^[a-zA-Z0-9]*$`, 1 a 64). "PATCH 123", com espaço, foge do padrão.
- `manutencoesCalculos.idGerado.id`: id do requerimento.
- Vigência: `tipoVigencia` (`ANO`|`PERIODO`), `anoVigencia`, `dtIniVigencia`, `dtFimVigencia` (`aaaa-mm-dd`).
- Outros: `situacao` (`DEFERIDO`, `DEFERIDO_PARCIALMENTE`, `EM_ANALISE`, `INDEFERIDO`, `PENDENTE`), `tipoSolicitacao` (`CANCELAMENTO`, `IMUNIDADE`, `INCENTIVO`, `ISENCAO`, `REMISSAO`, `REVISAO_CALCULO`, `REVOGACAO_BENEFICIO`), `justificativa`, `observacao`, `nroProcesso`, `idBeneficioFiscal`.
- O schema marca `idGerado`, `abrangencia`, `idManutencoesCalculos`, `tipoRequerimento`, `tipoSolicitacao` e `dtRequerimento` como obrigatórios mesmo no PATCH. Ainda não se sabe se o servidor exige esses campos no PATCH.
- Lote de 1 a 50 registros. A resposta é `{idLote}`, e o `GET /manutencoesCalculos/{idLote}` dá `statusLote` (`NAO_PROCESSADO`, `EM_PROCESSAMENTO`, `PROCESSADO`, `PROCESSADO_COM_ERRO`, `NAO_ENFILEIRADO`) e `retorno[]` com `status` (`SUCESSO`|`ERRO`).

**Como usar:**
```groovy
lote = [[ idIntegracao: "VIGENCIA${id}",
          manutencoesCalculos: [ idGerado: [id: id], dtFimVigencia: data.formatar('yyyy-MM-dd') ] ]]
Http.servico("https://tributos.betha.cloud/service-layer-tributos/api/manutencoesCalculos")
    .cabecalho('Authorization', 'Bearer ' + token).PATCH(lote, Http.JSON)
```
Script `[AGENTE] Mordomo de API do Maia` (Custom/Tributos, 9393997). Não executado: validar com o técnico.
