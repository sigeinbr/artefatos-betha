# Conferência: [Itaguaí] Relatório da Ficha Cadastral (ticket 67984)

Veredito: **não conferido, aguardando execução pelo técnico.** A cópia foi criada e publicada, mas NÃO foi executada por mim: `classificar.py` marca `grava` tanto a fonte original quanto a alterada (falso positivo provável em `pessoaFisica.formatar()/toString()`), e na dúvida o script é tratado como "grava dados".

## Artefatos [AGENTE] na Custom/Folha
- Relatório `[AGENTE] Relatório da Ficha Cadastral (ajuste)` (id 3193528, versão 2), cópia do relatório 3180438 (`[Itaguai] Relatório da Ficha Cadastral`, criado por outra pessoa da Custom, sem `[AGENTE]`; só pode ser copiado).
- Fonte `[AGENTE] Fonte - Relatório da Ficha Cadastral (ajuste)` (script 9394281), cópia do script 9362994. Fonte trocada em PROPRIEDADES da cópia.
- Nada flexibilizado; "Permite acesso externo" continua em Não.

## O que mudou
- Fonte: função `buscarDataRetroativa`; `rescisao(id,data,motivoRescisao(id))`; campo `dataRetroativaRecisaoContrato` no esquema e no mapa.
- Layout: a caixa "Data de desligamento / Motivos de rescisão" ganhou uma terceira linha "Deslig. retroativo eSocial: dd/mm/aaaa", só quando há valor.

## Para conferir (técnico)
Executar a cópia em PREFEITURA MUNICIPAL DE ITAGUAI com a matrícula 39232 e ver se a linha mostra a retroativa 01/12/2025 junto da data de desligamento 01/04/2026; e uma matrícula sem retroativa, que não deve mostrar a linha.
