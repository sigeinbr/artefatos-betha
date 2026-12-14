---
cliente: Prefeitura de Porto Real
entidade: PREFEITURA MUNICIPAL DE PORTO REAL
sistema: tributos (Gestão Fiscal Cloud, id 125 no Studio)
tipo: relatorio
recebido_em: 2026-12-14
tecnico: gabriel.maia
---

# Notificação de Controle e Fiscalização Ambiental (cópia do modelo de notificação fiscal)

## Pedido do cliente (texto original)

> pegue o modelo https://relatorios.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/125/relatorio/2682312 e adeque uma copia conforme o PDF, a descrição do auto vai no espaço grande vazio no centro, dispositivo legal é o nome da infração, nos campos de técnico e os logo a direita dele são as infos do fiscal autuante

(Veio com o PDF "Modelo notificacao": formulário em branco "NOTIFICAÇÃO – CONTROLE E FISCALIZAÇÃO AMBIENTAL", com Processo, Nº, Empresa/Nome, CNPJ/CPF, Atividade principal, Código da atividade, Endereço, Contato/Cargo, Local, quadro grande vazio, Dispositivo legal, Técnico, Cargo "FISCAL AMBIENTAL", Matrícula, Data/Assinatura, Nome/Cargo, e na página 2 Data/Assinatura com a linha das vias. O PDF não tem dados de terceiros.)

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Partir do modelo 2682312 ("Emissão da Notificação Fiscal - Auto de Infração", Betha) | origem | COPIAR → 3193395; natureza **Notificações Fiscais - Auto de Infração** e parâmetro `idNotificacaoFiscal` (Inteiro) vêm da cópia, então o modelo aparece no mesmo lugar da tela |
| 2 | Layout do PDF | layout | caixas, rótulos e posições do PDF; rodapé com o endereço do PDF nas duas páginas |
| 3 | PROCESSO | coluna | `processo` = "Nº processo administrativo" do auto (tela Visualizando auto de infração); sem processo, em branco |
| 4 | Nº | coluna | `numeroNotificacao` = número/ano da notificação |
| 5 | Empresa/Nome, CNPJ/CPF, Endereço | coluna | contribuinte do auto (sem auto: da ação fiscal ou da guia); endereço principal |
| 6 | Atividade principal e código | coluna | CNAE (ou serviço) de menor ordem do contribuinte |
| 7 | **Quadro grande = descrição do auto** | coluna | `descricaoAuto` = `autoInfracao.descricao`; texto padrão "Descrição da Auto de Infração" vira vazio |
| 8 | **Dispositivo legal = nome da infração** | coluna | `dispositivoLegal` = `infracao.descricao` das infrações do auto (sem auto: as da notificação) |
| 9 | **Técnico / Cargo / Matrícula = fiscal autuante** | coluna | `fiscalNome`, `fiscalMatricula` das autoridades fiscais do auto; Cargo fixo "FISCAL AMBIENTAL" (como no PDF; o cadastro do fiscal não tem cargo) |
| 10 | Data | coluna | `dataAuto` = data do auto |
| 11 | Contato/Cargo, Local, Assinatura, Nome/Cargo (recebedor), Data/Assinatura do recebimento | layout | em branco, para preencher à mão |
| 12 | Tudo numa página só (ajuste 1) | layout | o quadro Data/Assinatura e a linha das vias, que estavam na página 2, foram para o fim da página 1 |
| 13 | Título "Descrição:" no quadro grande (ajuste 1) | layout | rótulo "DESCRIÇÃO:" no canto do quadro, como os outros campos |

## Decisões sobre ambiguidades

- (do agente) O modelo é de origem Padrão com dois sub-relatórios (autos e autoridades fiscais). A cópia passou a usar a fonte dinâmica `[AGENTE] Fonte - Notificação - Controle e Fiscalização Ambiental` com o mesmo parâmetro `idNotificacaoFiscal`, e os sub-relatórios foram removidos da cópia.
- (do agente) O topo do PDF é vazio (papel timbrado?). Pus o brasão e o nome da entidade ali; se o cliente imprime em papel timbrado, basta tirar.
- (do agente) Cargo do técnico fica fixo "FISCAL AMBIENTAL", como no PDF.
- (do agente) Rodapé com o endereço fixo do PDF (Av. Renato Monteiro, nº 2000...).
- (do agente) O quadro da descrição tem altura fixa (cerca de 20 linhas em fonte 10); texto maior é cortado.
- (técnico, 2026-12-14, ajuste 1) "o PROCESSO vem daqui [Nº processo administrativo do auto], caso não tenha é em branco mesmo, e aqueles campos de data e assinatura no final, traz pra primeira pagina, melhorar o espaço tudo numa pagina só, e na parte da descrição [...] bota um titulo antes ali 'Descrição:'" → Processo já vinha de `auto.processoAdministrativo` (sem mudança na fonte); Data/Assinatura e vias na página 1 (caixas de Data/Assinatura e Nome/Cargo um pouco mais baixas); rótulo DESCRIÇÃO: no quadro.
