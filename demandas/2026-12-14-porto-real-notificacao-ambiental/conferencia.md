---
demanda: 2026-12-14-porto-real-notificacao-ambiental
veredito: aprovado
conferido_em: 2026-12-14
entidade_contexto: PREFEITURA MUNICIPAL DE PORTO REAL
---

# Conferência: Notificação de Controle e Fiscalização Ambiental

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido (coluna/filtro/grupo) | Atendido? |
|---|---|---|---|
| 1 | Cópia do modelo 2682312 | COPIAR → relatório 3193395, natureza e parâmetro `idNotificacaoFiscal` do original | sim |
| 2 | Adequar conforme o PDF | `relatorio.jrxml`: mesmas caixas e rótulos, página 2 com Data/Assinatura e vias, rodapé com endereço | sim |
| 3 | Descrição do auto no espaço grande do centro | `descricaoAuto` ← `autoInfracao.descricao` | sim |
| 4 | Dispositivo legal = nome da infração | `dispositivoLegal` ← `autoInfracao.infracoes[].infracao.descricao` | sim |
| 5 | Técnico e campos à direita = fiscal autuante | `fiscalNome`, `fiscalMatricula` ← `autoInfracao.autoridadesFiscais[].fiscal`; Cargo "FISCAL AMBIENTAL" fixo | sim |
| 7 | Ajuste 1: Processo do auto, tudo em uma página, título "Descrição:" | `processo` ← `auto.processoAdministrativo` (em branco no auto testado, que não tem processo); PDF com 1 página; rótulo DESCRIÇÃO: | sim |
| 6 | Demais campos do PDF (processo, nº, empresa, CNPJ, atividade, endereço, data) | `processo`, `numeroNotificacao`, `nomeContribuinte`, `cpfCnpj`, `atividadePrincipal`, `codigoAtividade`, `endereco`, `dataAuto` | sim (atividade sai em branco quando o contribuinte não tem CNAE/serviço, caso da notificação testada) |

## Totais

| Medida | Relatório | Consulta independente | Diferença |
|---|---|---|---|
| Notificações impressas para o id 113858 | 1 (nº 6/2026) | 1 notificação, ligada ao auto FMMA-4/2026 | 0 |
| Infrações no dispositivo legal | 1 linha | 1 infração no auto | 0 |
| Fiscais autuantes | 1 nome / 1 matrícula | 1 autoridade fiscal no auto | 0 |
| Tamanho da descrição do auto | texto de 47 caracteres no quadro | 47 caracteres | 0 |
| Notificações da entidade (todas com auto) | — | 6 de 6 | — |

Consulta independente: `[AGENTE] Conferência - notificação ambiental` (script 9393903), execução de 2026-12-14 em Porto Real, saída por `suspender`: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/125/script/9393903 . Rota: percorre **todas** as notificações da entidade (sem filtrar por id), pega a de maior id com auto e conta infrações e autoridades direto dos temas do auto.

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Identificador da Notificação Fiscal | 113858 |

## Execuções

- Fonte `[AGENTE] Fonte - Notificação - Controle e Fiscalização Ambiental` versão 1: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/125/script/9393902 , Concluído (pela execução do relatório)
- Relatório `[AGENTE] Notificação - Controle e Fiscalização Ambiental` versão 3 (ajuste 1): Concluído em Porto Real (2,3 s), PDF de **1 página**
- Relatório versão 2: https://relatorios.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/125/relatorio/3193395 , Concluído em Porto Real, PDF de 2 páginas

## Observações para o técnico

- A conferência usou um script próprio (`[AGENTE] Conferência - notificação ambiental`) em vez do `[AGENTE] Conferência - gestao-fiscal` (9393872), porque este estava em uso por outra demanda no mesmo momento.
- Os sub-relatórios do modelo (autos e autoridades fiscais) foram excluídos da cópia: o layout novo lê tudo da fonte dinâmica.
- Topo da página: brasão + nome da entidade (o PDF tem esse espaço vazio). Tire se o cliente imprimir em papel timbrado.
- Contato/Cargo e Local ficam em branco (não existem no cadastro). O quadro da descrição tem altura fixa: descrições muito longas (mais de ~20 linhas) são cortadas.
- A aparição do modelo na tela de emissão da notificação foi conferida só pela natureza e pelo parâmetro, iguais aos do original; abrir a tela no Gestão Fiscal é com o técnico.
