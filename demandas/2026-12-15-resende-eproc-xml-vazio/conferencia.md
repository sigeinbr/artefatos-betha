---
demanda: 2026-12-15-resende-eproc-xml-vazio
veredito: aprovado
conferido_em: 2026-12-15
entidade_contexto: PREFEITURA MUNICIPAL DE RESENDE (endereço do IPTU, só leitura); leitura do retorno testada em memória na Custom
---

# Conferência: leitura do retorno do EPROC (TJRJ)

O script envia petição ao TJRJ e grava na Procuradoria, por isso **não foi executado**. O trecho corrigido foi testado em memória, com respostas fictícias, em `teste-leitura-retorno.groovy` (`so_leitura`).

## Requisitos × entrega

| # | Requisito | Onde é atendido | Atendido? |
|---|---|---|---|
| 1 | Não falhar com XML vazio | `extraiEnvelope` e `trataAdvertencia` | sim (em memória) |
| 2 | Cópia na Custom | script 9394188, versão 5, compilado; código lido de volta igual ao `script.groovy`; parâmetro `idExecucaoFiscal` presente | sim |
| 3 | Envio e gravações iguais | diff com `script-original.groovy`: mudam o trecho depois do `.executar()`, as funções auxiliares e os pontos do requisito 5 | sim |
| 4 | Endereço do IPTU | desfeito a pedido do técnico; trecho igual ao do `script-original.groovy` | cancelado |
| 5 | Junção com a versão de 2026-12-14 | URL e usuário de produção do EPROC, competência 11, foro pela descrição da comarca, logradouro v2 com tipo, IPTU só quando `tipo_refer` não é "P" | sim (por diff; envio não testado) |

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

## Endereço do IPTU em Resende (30 imóveis, só contagens)

Teste da correção que foi **desfeita** na versão 5 (estava nas versões 3 e 4; código no commit `34e1d38`).

| Medida | Resultado |
|---|---|
| CEP preenchido | 30 |
| Logradouro preenchido | 30 |
| Bairro preenchido | 14 |
| Imóveis com `idBairro` = 0 (sem bairro no cadastro) | 16 |
| Campos com "null" | 0 |
| Imóvel não encontrado | campos vazios, sem reaproveitar o anterior |

Consulta independente dos bairros (`teste-bairro-v1-v2.groovy`): as fontes v1 e v2 devolvem os mesmos 14 nomes.

## Execuções

- `[AGENTE] Teste em memória - leitura do retorno EPROC` versão 2: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/126/script/9394186 (termina em ERRO de propósito: `suspender` mostra o resultado). Versões 4 e 5 no contexto de Resende: `teste-endereco-iptu.groovy` e `teste-bairro-v1-v2.groovy`
- `[AGENTE] Integração com Tribunal de Justiça - EPROC - TJRJ (ajuste)` versão 5: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/126/script/9394188, não executado pelo agente

## Observações para o técnico

- Teste do técnico com a versão 3: a resposta veio de um servidor que não parece ser o EPROC (erro SOAP de .NET). `extraiEnvelope` e a parada sem `<sucesso>` funcionaram com essa resposta real. Corrigido na versão 4.
- Teste do técnico com a versão de 2026-12-14: o EPROC recusou por CEP, logradouro, bairro e código da localidade. Os três iam vazios; na versão 5 vão com o texto "null". Não se sabe se o EPROC aceita; o CEP exige 8 dígitos.
- **Pendente:** nenhuma versão envia o código da localidade do IPTU. Faltam o nome da tag e a tabela de códigos do TJRJ; até lá, a recusa deve continuar.
- Se uma CDA de IPTU tiver imóvel não encontrado, ela pode levar inscrição e número da CDA anterior (comportamento do original).
- A resposta que causou o erro original não foi vista. O mesmo erro podia nascer em dois pontos (retorno ou advertência); os dois foram corrigidos, mas não se sabe qual ocorreu.
- A interrupção por resposta sem XML foi conferida pela condição, não executada no script completo.
