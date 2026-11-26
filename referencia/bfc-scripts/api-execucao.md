---
origem: https://studio.ajuda.betha.cloud/extensoes/scripts/bfc-script/api-execucao
baixado_em: '2026-11-26'
---

# API de execução

O bfc-script disponibiliza uma API para a consulta das informações relacionadas à execução.

## Consultar o protocolo da execução

```
Execucao.atual.protocolo
```

## Consultar se a execução foi cancelada pelo usuário

```
Execucao.atual.foiCancelada
```

## Exemplos

Monitorar o cancelamento e interromper a execução:

```
percorrer(...) {   // processamento da aplicação   // verifica e interompe caso a execução atual foi cancelada  se(Execucao.atual.foiCancelada){    interomper 'Execucao cancelada'  } }
```
