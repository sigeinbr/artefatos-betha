# Mapa do Studio Extensões (observado em 2026-11-26)

## Entidades

O `<id>` da URL é o base64 de `database:N,entity:M`.

| Entidade | Conteúdo (decodificado) | `<id>` na URL |
|---|---|---|
| **CUSTOM INFORMATICA LTDA** (onde o agente trabalha) | `database:7,entity:15` | `ZGF0YWJhc2U6NyxlbnRpdHk6MTU=` |
| CAMARA MUNICIPAL DE PORTO REAL (cliente, **não usar para criar nada**) | `database:296,entity:555` | `ZGF0YWJhc2U6Mjk2LGVudGl0eTo1NTU=` |
| PREFEITURA MUNICIPAL DE PORTO REAL (cliente) | `database:296,entity:2904` | `ZGF0YWJhc2U6Mjk2LGVudGl0eToyOTA0` |
| PREFEITURA MUNICIPAL DE PIRAI (cliente) | `database:6812,entity:7183` | `ZGF0YWJhc2U6NjgxMixlbnRpdHk6NzE4Mw==` |
| ITAPREVI - INSTITUTO DE PREVIDENCIA DE ITAGUAI (cliente, "ITAPREVI" com I no fim) | só pelo seletor "Executar no contexto de outra entidade" | — |
| PREFEITURA MUNICIPAL DE ENGENHEIRO PAULO FRONTIN (cliente, "PM Frontin", sigla PMEPF) | só pelo seletor "Executar no contexto de outra entidade" | — |

Para conferir em qual entidade você está, olhe o primeiro botão do topo (abaixo da barra preta): ele mostra o nome da entidade. Se não for "CUSTOM INFORMATICA LTDA", pare.

## Sistemas (id na URL)

| Sistema | Pasta | id |
|---|---|---|
| Patrimônio | `patrimonio` | 32 |
| Almoxarifado | `almoxarifado` | 40 |
| Compras | `compras` | 56 |
| Contábil | `contabil` | 68 |
| Contratos | `contratos` | 103 |
| Folha | `folha` | 33 |
| RH | `rh` | 75 |
| Tesouraria | `tesouraria` | 67 |
| Tributos | `tributos` | 58 |
| Gestão Fiscal Cloud (Fiscalização do ISS) | `tributos` | 125 |
| Nota Fiscal Eletrônica (e-Nota) | `tributos` | 122 |
| Procuradoria | `procuradoria` | 126 |

Quando abrir outro sistema pela primeira vez (seletor de sistema no topo, ao lado da entidade), anote aqui o id que aparece na URL (`/sistemas/<id>/`).

## URLs

- Lista de relatórios: `https://relatorios.plataforma.betha.cloud/#/entidades/<id>/sistemas/<sistema>/listRelatorios?standalone=true`
- Relatório: `https://relatorios.plataforma.betha.cloud/#/entidades/<id>/sistemas/<sistema>/relatorio/<n>`
- Rascunho de relatório (editor): `.../sistemas/<sistema>/rascunho/<n>?standalone=true`
- Lista de scripts: `https://scripts.plataforma.betha.cloud/#/entidades/<id>/sistemas/<sistema>/listScripts?visao=scripts`
- Lista de fontes dinâmicas: `...listScripts?visao=fontes-dinamicas` (as outras abas são Componentes e Críticas)
- Script: `https://scripts.plataforma.betha.cloud/#/entidades/<id>/sistemas/<sistema>/script/<n>`

## Telas

### Lista (relatórios ou scripts)
- Filtros à esquerda: Todos, Favoritos, **Flexibilizados** (artefatos que **outra organização**, por exemplo a Betha, flexibilizou **para** a Custom), Lixeira, Naturezas, Tags. Scripts também têm **Rascunhos**.
- A busca (caixa "Pesquisar" + Enter) filtra pelo título. Pegue a posição da caixa pelo `getBoundingClientRect` (escala `1568/innerWidth`) antes de clicar: os ícones à esquerda dela abrem os diálogos "Importar"/"Exportar", que ficam por cima da lista. Preencher a caixa só por JS não dispara a busca; clique, digite e tecle Enter (visto em 2026-11-30). Os títulos `[AGENTE] ...` ficam no fim da ordem alfabética, então use a busca por `AGENTE`.
- 20 itens por página, com os botões ANTERIOR/PRÓXIMA.
- Cada busca vira um "chip" de filtro abaixo da caixa (ex.: `Vales ×` `PMP ×`), e os chips **se acumulam** entre buscas, mesmo trocando de entidade. Antes de concluir que um artefato não existe, remova os chips pelo × ou clique em LIMPAR (visto em 2026-12-01).
- Relatórios: colunas Título (com descrição), Origem (`Dinâmica v2` ou `Padrão`), Versão, Criação, Última alteração.

### Detalhe de relatório
- Botões: **EXECUTAR**, **EDITAR** (⚠ cria um rascunho na hora), **COPIAR**, **EXCLUIR**.
- Painel esquerdo: Origem da fonte (link para o script da fonte), Natureza, Tags, Criado em/por, Versão atual, Atualizado em/por, **Flexibilizado por** (só aparece em artefatos que vieram de outra organização), Licença, Identificador público, Permite acesso externo.
- Abas EXECUÇÕES (status, data, duração, por, versão, botões ABRIR/ERRO) e ATUALIZAÇÕES.

### Editor de relatório (rascunho)
- Menu PROJETO (Baixar o projeto, Gerar dados de pré-visualização), PROPRIEDADES, PARÂMETROS, METADADOS, RELATÓRIO.
- **RELATÓRIO**: diálogo "Editando relatório" com o campo Arquivo (`.jrxml`), um botão de upload e um de **download**. O download vai para a pasta Downloads do Windows (o Chrome pode deixar o arquivo como `.tmp` até ser confirmado; o conteúdo já é o .jrxml completo).
- **FONTE DINÂMICA** (botão no cartão): diálogo "Definindo parâmetros da fonte dinâmica" com o mapeamento entre o parâmetro do script (`p_entidade`) e o parâmetro do relatório (`Entidade`).
- Botões no topo: EXECUTAR, PUBLICAR, **DESCARTAR** (descarta o rascunho).

### Detalhe de script
- Botões: **EXECUTAR**, **EDITAR**, **VISUALIZAR** (abre o código só para leitura, **sem** criar rascunho) e uma engrenagem.
- Painel: Tipo (`Fonte dinâmica`, `Script`, `Componente`, `Crítica`), Versão atual, Identificador público...
- Abas EXECUÇÕES (com a entidade de contexto abaixo do status), ATUALIZAÇÕES e AGENDAMENTOS. **O botão RESULTADO de uma execução de script baixa o arquivo na hora** (zip com os arquivos do `Resultado`, para a pasta Downloads, sem perguntar; visto em 2026-12-01). Só clique quando for conferir o resultado; conte linhas/colunas sem exibir dados e apague o arquivo depois. "Log execução" no menu da execução também só tem "Baixar". A engrenagem de cada execução tem Reexecutar, Visualizar, Parâmetros, Métricas, Log execução e Protocolo.

### Criar script
- Botão **+SCRIPT** abre o diálogo "Adicionando script": Título*, Tipo* (Script | Componente | Fonte dinâmica | Crítica), Descrição. SALVAR abre o editor.

### Editor de script (CodeMirror)
- Ler o código: `document.querySelector('.CodeMirror').CodeMirror.getValue()`.
- Escrever o código: `...CodeMirror.setValue(codigo)`. **Depois disso, digite um caractere de verdade no editor** (clique na última linha e use `type`), senão o Studio não percebe a mudança e o Salvar continua desabilitado. Um comentário `// <data>` no fim serve.
- Os botões da barra têm atributo `title`: Editar o script, Desfazer, Refazer, Localizar, Localizar e substituir, Formatar script, Tela cheia, **Descartar rascunho**, **Salvar**, **Publicar**, **Executar rascunho** (fica escondido em fontes dinâmicas na Custom; forçar dá erro 500), Editar parâmetros, Configurações, Editar dependências, Modo escuro.
- **Explorar fontes de dados** (ícone de banco no canto direito): é o catálogo de `Dados.*` disponíveis.
- Abas inferiores CONSOLE e EXECUÇÕES. Ao **Publicar**, o console mostra "Script compilado com sucesso." ou o erro de compilação.
- Para fechar, use o × no canto superior direito do editor. Pegue o `ref` dele com `find` ("close × button of the script editor"): clicar por coordenada perto do canto (1490,22) às vezes abre o menu do usuário (visto em 2026-12-02; feche com Escape).

### Executar (relatório ou script)
- Diálogo "Executando relatório/script". No topo fica o interruptor **Executar no contexto de outra entidade**. Ao ligar, aparece "Selecione um entidade" (select2).
- A busca digitada no select2 **não funciona** pelo `type`. Abra a lista com um clique, localize a opção por JS (`.select2-drop .select2-result-label` com o texto exato), faça `scrollIntoView` e clique nas coordenadas dela.
- Abaixo vêm os parâmetros do artefato. Em relatórios, "Entidade" é obrigatório e "Data inicial/final" usa o modo "Data específica".
- No rodapé ficam OPÇÕES (não altere "Pública" nem "Enviar por e-mail"), EXECUTAR e CANCELAR.
- Depois de executar, a lista EXECUÇÕES mostra o status ("Concluído", com ou sem ⚠ ERRO) e a entidade de contexto.
- **Lista que não fecha** (visto em 2026-12-03): depois de escolher numa lista múltipla longa, a lista "Entidades" abriu sozinha e não fechou com cliques no título nem nos rótulos. Fechou sem escolher nada com `jQuery(container).siblings('input,select').first().select2('close')` para cada `.select2-dropdown-open, .select2-container-active`. Nunca use Escape.
- Lista dinâmica longa (ex.: naturezas da despesa): a busca digitada não filtra. Role `.select2-results` até o fim em laço (com espera de 0,8 s) até a opção aparecer e escolha com `__sel(regex, true)`.
- **Busca digitada numa lista dinâmica de parâmetro** (visto em 2026-12-04): o texto vai ao servidor e só procura nas colunas do campo "Filtro" do parâmetro (só colunas de texto). Para ver o que a lista devolve, chame `https://plataforma-relatorios.betha.cloud/relatorios-parametros/v1/api/rascunhos/<rascunho>/parametros/<id>/itens?parametros={...}&contexto={"entity":"<n>","database":"<n>"}&filter=%25texto%25` pelo `angular.element(document.body).injector().get('$http')`. Ver `conhecimento/_geral/licoes/2026-12-04-busca-digitada-em-lista-dinamica.md`.
- No editor de script, depois de "Editar o script" + `setValue`, o rascunho pode se salvar sozinho: o botão Salvar fica desabilitado e Publicar já publica o código novo. Confira depois com `getValue()` ou com o hash do código (visto em 2026-12-04).
- Relatório sem linhas sai como PDF em branco (1 página, sem cabeçalho). Antes de suspeitar do jrxml, conte os registros com a conferência (visto com um exercício sem bloqueios).
