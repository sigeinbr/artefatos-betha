---
demanda: 2026-12-15-resende-eproc-xml-vazio
veredito: aprovado
conferido_em: 2026-12-15
entidade_contexto: CUSTOM INFORMATICA LTDA (teste em memória, sem dados do cliente)
---

# Conferência: leitura do retorno do EPROC (TJRJ)

O script envia petição ao TJRJ e grava na Procuradoria, por isso **não foi executado**. O trecho corrigido foi testado em memória, com respostas fictícias, em `teste-leitura-retorno.groovy` (`so_leitura`).

## Requisitos × entrega

| # | Requisito | Onde é atendido | Atendido? |
|---|---|---|---|
| 1 | Não falhar com XML vazio | `extraiEnvelope` e `trataAdvertencia` | sim (em memória) |
| 2 | Cópia na Custom | script 9394188, versão 2, compilado; código lido de volta igual ao `script.groovy`; parâmetro `idExecucaoFiscal` presente | sim |
| 3 | Envio e gravações iguais | diff com `script-original.groovy`: só muda o trecho depois do `.executar()` e entram três funções no fim | sim |

## Casos testados

| Resposta simulada | Resultado |
|---|---|
| multipart com cabeçalhos | lida, sucesso Sim, mensagem de duas linhas inteira |
| XML em uma linha só, com advertência | lida, advertência extraída |
| advertência vazia | lida, sem erro |
| advertência em texto puro | lida, texto mantido |
| recusa (sucesso false) | lida, sucesso Não |
| erro SOAP (faultstring) | sem resultado, mensagem do erro capturada |
| resposta vazia | reconhecida como sem XML |
| página HTML | reconhecida como sem XML |

## Execuções

- `[AGENTE] Teste em memória - leitura do retorno EPROC` versão 2: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/126/script/9394186 (termina em ERRO de propósito: `suspender` mostra o resultado)
- `[AGENTE] Integração com Tribunal de Justiça - EPROC - TJRJ (ajuste)` versão 2: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/126/script/9394188, não executado

## Observações para o técnico

- A resposta real do EPROC em Resende não foi vista. O mesmo erro podia nascer em dois pontos (retorno ou advertência); os dois foram corrigidos, mas não se sabe qual ocorreu.
- As duas interrupções novas (resposta sem XML e resposta sem `<sucesso>`) foram conferidas pela condição, não executadas no script completo.
