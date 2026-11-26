---
origem: https://studio.ajuda.betha.cloud/extensoes/relatorios/editando-relatorios
baixado_em: '2026-11-26'
---

# Editando relatórios

Para editar um relatório e realizar as configurações necessárias, é preciso selecionar um relatório e logo clicar no botão **EDITAR**.

| relatórios |
| --- |

Relatórios flexibilizados por outra entidade através da ferramenta Orquestrador por exemplo ficam com o botão desabilitado, podendo realizar a edição apenas na base criada. Relatórios criados direto na base ficam com o botão habilitado, também fica visível nas informações do artefato a entidade flexibilizada.

| relatórios |
| --- |

Ao clicar no botão **EDITAR** é aberta a tela de rascunho do relatório, através desse ambiente será criado filtros, será inserido parâmetros, realizado o upload do arquivo configurado no Jasper entre outras.

Mas para que serve um rascunho?

A partir do momento que um usuário clica no botão Editar, é criado um rascunho baseado na última versão. Assim, a ferramenta cria uma versão temporária para o relatório, ou seja, tudo que for mudado não influenciará a versão original. A partir do momento que clicar no botão **PUBLICAR** a ferramenta grava as alterações realizadas e daí sim será gerado uma nova versão para o relatório.
Quando um usuário realizar qualquer alteração, aparecerá apenas para ele, só ficará visível para os demais usuários da entidade quando publicado as alterações.

| relatórios |
| --- |

A direita da tela é exibido data, hora e a versão do relatório, esse recurso serve para orientar o desenvolvedor, ou seja, assim que algo for modificado e publicado irá subscrever as informações. Observe nas imagens abaixo:

| relatórios |
| --- |

| relatórios |
| --- |

Na tela abaixo são apresentados recursos para que o usuário possa configurá-los. Veja os detalhes abaixo:

| relatórios |
| --- |

No centro da página são exibidas informações do relatório principal, onde são mostrados a fonte, origem e natureza. Nos dois botões do lado esquerdo, o usuário desenvolvedor consegue inserir sub-relatórios e configurar a fonte.

| relatórios |
| --- |

---

## Projeto

Quando gerado um relatório, automaticamente a ferramenta cria um arquivo e fica disponível no item **PROJETO**. Nele existem as configurações de parâmetros, propriedades, metadados, que estão dentro do banco de dados e ao serem incorporados em um relatório vai sendo adicionado no projeto existente. Portanto, quando um relatório é executado ele consome informações de todas essas fontes e interpreta o arquivo como um único documento.
Perceba que existem dois itens em ações disponíveis: **Baixar** e **Gerar dados pré-visualização**.

| relatórios |
| --- |

Ao clicar em **Baixar**, é realizado o download para que seja possível editar os arquivos JRXML no J**aspersoft**, é neste software que será construído o *layout* do relatório.
Ainda nesta tela, há uma mensagem informando que os dados para pré-visualização não estão prontos. Aqui, a ferramenta informa que ao desenvolver um relatório não se tem os dados locais, ou seja, não dá pra testar no local, por isso o desenvolvedor precisa realizar o upload do projeto e testar novamente no ambiente da ferramenta.

| relatórios |
| --- |

Realizando o upload do arquivo com o novo layout é possível gerar a pré-visualização do relatório em **PROJETO > Gerar dados pré-visualização**.

| relatórios |
| --- |

Informe a quantidade de registros (10, 15, 100, 200) que deve aparecer ao gerar na pré-visualização e pressione o botão **GERAR**.

| relatórios |
| --- |

A tela de pré-visualização de dados será exibida também clicando em **gerar os dados**.

| relatórios |
| --- |

Geradas as informações, baixe o arquivo e visualize no Jaspersoft.

| relatórios |
| --- |

## Propriedades

**PROPRIEDADES** são configurações iniciais realizadas ao construir um relatório, onde é possível visualizá-las e editá-las informações inseridas na primeira etapa dos relatórios e ainda, inserir outras informações como descrição, natureza e documentação. Após qualquer alteração clique em **SALVAR** para gravar as informações.

Cadastrando uma documentação que possui as opções, nenhuma, link ou arquivo a informação será exibido no Assistente F4 dos produtos ao serem executados. Mas essa informação aparecerá somente após a publicação do relatório.

* **Documentação cadastrada no Gerenciador de Relatórios**

| relatórios |
| --- |

* **Informação exibida no Assistente F4**

| relatórios |
| --- |

IMPORTANTE!

Neste recurso é necessário ter um pouco de cuidado ao editar o campo Fonte, pois o relatório criado busca determinados campos e ao trocá-lo não encontrará mais as informações. O desenvolvedor responsável pela mudança deve atentar-se aos impactos dessa ação e ajustar os problemas causados.

## Parâmetros

A ferramenta permite que parâmetros sejam adicionados para que sejam informados dados para execução dos relatórios. Muitos desenvolvedores se confundem com parâmetros e filtros, a diferença é:

* **Filtro:** onde pega-se o parâmetro ou um dado fixo e configurar para buscar determinadas informações da fonte;
* **Parâmetro:** utilizado para passar os dados para o filtro como também passar internamente uma configuração pessoal de organização ou afins.
  Para adicionar um parâmetro, pressione o botão **+PARÂMETROS**.

| relatórios |
| --- |

O nome deve seguir as regras de nomenclatura de variáveis da linguagem [BFCScript](https://docs.plataforma.betha.cloud/docs/extensoes/bfc-script/apresentacao-bfc-script), sendo que não podem existir parâmetros com o mesmo nome.
Insira uma descrição e se necessário uma dica de preenchimento (auxilia no preenchimento do campo), essa informação é exibida ao passar o mouse em cima do campo.

| relatórios |
| --- |

Logo abaixo há o campo **Tipo do dado**, que é referente a um padrão do parâmetro. Aqui, a ferramenta dispõe de nove opções, acompanhe abaixo os detalhes de cada uma delas:

| relatórios |
| --- |

* **Arquivo:** realiza upload de um arquivo e exibe no relatório o layout de um arquivo com extensão TXT, CSV e XML;

| relatórios |
| --- |

* **Caracter:** permite informar um dado do tipo texto, ou seja, é possível digitar uma frase, números, símbolos.

| relatórios |
| --- |

* **Data:** define um valor padrão como uma data específica, exemplo: 30/09/2021 ou variáveis: primeiro dia do mês;

| relatórios |
| --- |

* **Data e hora:** semelhante a opção Data, porém exibe a hora quando selecionado a opção data específica;

| relatórios |
| --- |

* **Inteiro:** permite informar um número do tipo inteiro (sem casas decimais);

| relatórios |
| --- |

* **Lista múltipla:** apresenta um campo chamado **Opção da lista** contendo as seguintes opções: **Dinâmica** (listagem onde a origem entrega dados a serem alimentados em uma lista dinâmica e exibe informações das fontes de dados proveniente dos sistemas. Permitindo configurá-la e selecioná-las várias opções para que as informações desejadas sejam exibidas no relatório), **Estática** (permite selecionar várias opções) e **Indefinida** (fica a critério do usuário preencher com informações que desejar, formando valores indefinidos);

**Opção da lista - Dinâmica**

| relatórios |
| --- |

**Opção da lista - Estática**

| relatórios |
| --- |

**Opção da lista - Indefinida**

| relatórios |
| --- |

* **Lista simples:** possui as mesmas opções da listas **Dinâmica**, a única diferença é que permite selecionar apenas uma opção e **Estática** permite selecionar apenas um item criado pelo usuário desenvolvedor;

**Opção da lista - Dinâmica**

| relatórios |
| --- |

**Opção da lista - Estática**

| relatórios |
| --- |

* **Mês/Ano:** define um valor padrão como mês/ano específico (09/2021) ou variáveis (próximo mês);

| relatórios |
| --- |

* **Valor:** exibe um número fracionário de casas decimais.

| relatórios |
| --- |

É possível definir se o parâmetro será de preenchimento obrigatório ou opcional, também inserir mais de um parâmetro para o mesmo relatório.

Pode-se especificar um valor padrão, ou seja, ao abrir a tela já vem com o campo do parâmetro cadastrado preenchido quando os campos **Visível** e **Habilitado** estiverem marcados como **SIM**.

Preencha as informações do formulário e ao final, clique em **SALVAR**, **SALVAR NOVO** ou **CANCELAR**.

| relatórios |
| --- |

Todos os itens criados ficam na tela de definição de parâmetros, podendo editá-los ou excluí-los.

| relatórios |
| --- |

Ao executar o relatório, perceba que os dois parâmetros cadastrados mostrados na imagem anterior aparecem nesta tela.

| relatórios |
| --- |

* **Senha:** é possível criar parâmetros com o tipo “Senha”, das quais possuem um comportamento semelhante aos parâmetros do tipo caracter, porém os mesmos não tem seu valor armazenado após a execução, ou exibidos no detalhamento de execuções após a finalização.

| relatórios |
| --- |

| relatórios |
| --- |

Detalhamentos sobre esse tipo de parâmetro:

* Não é possível atribuir um valor padrão para parâmetros do tipo “Senha”;
* O valor do parâmetro não é preenchido na reexecução;
* Parâmetros do tipo senha não são convertidos para marcadores automaticamente;
* Parâmetros do tipo senha não são exibidos na consulta de execuções.

ATENÇÃO!

Em tempo de execução, esse tipo de parâmetro se comporta de forma idêntica a parâmetros do tipo **caracter**, de forma que o desenvolvedor tem liberdade na utilização do mesmo, porém, sugere-se atenção na hora de exportar o valor do parâmetro no log ou impressão do relatório, a fim de evitar o vazamento de informações sensíveis.

### Definindo layout dos parâmetros nos relatórios

Ao cadastrar os parâmetros é possível definir o layout de forma avançada, ou seja, melhorando o preenchimento no momento da execução, possibilitando também a estilização como posição e tamanho dos parâmetros. Após a criação dos parâmetros, acesse **Editar > Parâmetros > Definir layout**, logo, realize as mudanças desejadas. Quando o usuário realizar a execução do relatório no **Gerenciador de Relatórios** ou no **F4** aparecerá todos os parâmetros com o *layout* previamente configurados desde que as alterações estejam publicadas.

| relatórios |
| --- |

É permitido ainda definir o tamanho da janela dos parâmetros. As opções são: **Padrão**, **Média** ou **Grande**.

| relatórios |
| --- |

Consequentemente, a configuração estabelecida ficará disponível no **Assistente F4**.

* **Padrão**

| relatórios |
| --- |

* **Média**

| relatórios |
| --- |

* **Grande**

| relatórios |
| --- |

### Visualizando marcadores

É possível definir um parâmetro como um marcador, assim o valor utilizado neste parâmetro será utilizado para identificar as execuções realizadas em um Relatório ou Script na tela de execuções das ferramentas. Ao clicar em uma extensão sendo um relatório ou script é possível visualizar os marcadores na tela da listagem das execuções dos artefatos, porém só aparecem quando preenchidos na hora da execução e que sejam habilitados na tela de parâmetros.

| relatórios |
| --- |

Para visualizar os marcadores na listagem de execuções, clique no ícone representado por um olho e selecione a opção **Marcadores**.

**Observação:** A última seleção do usuário é mantida ao retornar para a listagem de execuções.

| relatórios |
| --- |

Para que os marcadores sejam apresentados como mencionado anteriormente, é necessário habilitar a opção **Utilizar como marcador** onde pode-se adicionar e/ou editar um parâmetro. Porém, quando nenhum marcador for selecionado, os três primeiros parâmetros serão utilizados como marcadores. Observa-se, ainda, que parâmetros do tipo “arquivo” não suportam marcadores.

| relatórios |
| --- |

Habilitando o parâmetro mostrado no parágrafo anterior, na tela de definição dos parâmetros é apresentado um ícone em forma de lista antes do nome.

| relatórios |
| --- |

### Recursos importantes da lista Dinâmica

Os parâmetros dinâmicos consistem nos parâmetros do tipo **Lista simples** ou **Lista múltipla**, que filtram informações de acordo com uma fonte de dados pré-definidos, a única diferença entre esses tipos é que: a simples aceita apenas uma opção e a múltipla permite selecionar várias, como mostrado anteriormente.

A listagem dinâmica é uma origem que entrega dados a serem alimentados dinamicamente, as informações apresentadas vêm dos catálogos de dados fornecidos pelos sistemas.

É necessário selecionar a categoria da fonte para que as fontes sejam exibidas.

| relatórios |
| --- |

A fonte de dados é uma API e possui diversos campos/atributos como uma tabela no banco de dados, portanto, ao selecionar uma API para ser a origem da listagem é necessário fornecer algumas informações, pois quando selecionado o valor da listagem essa seleção retorna um dado, com essa informação será enviado para a execução do relatório.

O campo **Valor** será considerado quando selecionar o valor da listagem, para isso, se faz necessário definir o atributo da fonte de dados que representará o valor para filtrar o relatório.

No campo **Descrição** deve ser informado o que aparecerá como descrição na listagem. Abaixo desse campo a ferramenta traz alguns dados, isso acontece porque nem tudo que se pode visualizar poderá ser filtrado. Neste item é possível inserir mais de uma informação.

No campo **Filtro** a ferramenta sugere o que pode ser filtrado, deixa inserir mais de uma informação e será apresentado apenas o que foi informado.

| relatórios |
| --- |

Veja abaixo como aparecem as informações inseridas anteriormente.

| relatórios |
| --- |

Quando inserido o nome do banco irá trazer a informação, pois foi especificado para filtrar esse parâmetro.

| relatórios |
| --- |

Na mesma linha da **Descrição** tem o nível, esse recurso mostra a quantidade de níveis da fonte de dados para compor a descrição, ou seja, as fontes tem uma espécie de hierarquia. Exemplo: dentro da fonte agências bancárias tem objetos, na expressão bairro.municipio.codigoibge possui 3 níveis, porém podem ter expressões contendo vários níveis.

A ferramenta suporta dados de grande complexidade, porém é o usuário desenvolvedor que informa a quantidade de níveis através dos símbolos de - e + que serão exibidos neste campo. Dessa forma a ferramenta vai adentrar na hierarquia dos dados dessa fonte.

| relatórios |
| --- |

Na tela **Definindo parâmetros** encontra-se a ordenação das informações disponíveis através dos pontos do lado esquerdo, apenas arraste para a posição que desejar.

| relatórios |
| --- |

Nessa tela estão presentes também os recursos de edição e exclusão dos parâmetros criados. Para dar início à ação desejada, pressione em um dos dois ícones mostrados na imagem abaixo.

| relatórios |
| --- |

Os campos serão visualizados na **DEFINIR LAYOUT** a partir da ordem estabelecida na tela de definição de parâmetros.

| relatórios |
| --- |

#### Ordenação

Definir a ordem das colunas através do botão **ORDENAÇÃO**.

| relatórios |
| --- |

Pressionando o botão mencionado anteriormente, uma tela é aberta para que sejam definidas as colunas. Ao marcar os itens, elas aparecem no lado direito em forma de colunas facilitando a visualização. Na coluna **Classificação** o usuário pode optar por apresentar as informações de forma crescente ou decrescente.

| relatórios |
| --- |

#### Filtros avançados

Filtros avançados é uma ferramenta que permite com que o usuário filtre informações de acordo com critérios. Para realizar esses filtros é necessário clicar no botão **FILTROS AVANÇADOS**.

| relatórios |
| --- |

Uma nova janela é aberta onde é possível editar (parte central da tela) os filtros de maneira codificada através do BFC-Script, possibilitando um nível mais avançado de filtragem de dados. No canto superior direito exibe os critérios através da expressão **Como utilizar**.

| relatórios |
| --- |

Clicando em **Como utilizar**, a ferramenta possibilita customizar e detalhar os filtros.

| relatórios |
| --- |

## Metadados

Metadados, são dados que facilitam o entendimento dos relacionamentos e a utilidade das informações dos dados. Todos os dados descritivos em um documento, físico ou digital, sobre autor, data de criação, local de criação, conteúdo, forma, dimensões são metadados.

A ferramenta de Relatórios apresenta a necessidade de agrupar relatórios emitidos a partir de determinadas configurações, portanto, o intuito deste recurso é possibilitar que outras aplicações consigam identificar se um determinado relatório foi gerado e possam utilizá-los como resultado para outra finalidade.

Sua configuração pode ser por meio de um parâmetro criado no relatório ou ainda, determinar um valor desejado. Esse recurso é utilizado em relatórios com extensão PDF, utilizadas por exemplo nas assinaturas digitais possibilitando e ficando armazenado internamente como metadado.
Para definir um novo metadado, pressione o botão **+METADADO**.

| relatórios |
| --- |

| relatórios |
| --- |

### Adicionando metadados e marcadores customizados nos relatórios

Ao desenvolver um relatório é possível criar variáveis que serão adicionadas como metadados customizados do arquivo PDF, e também propagadas como marcadores para as demais ferramentas.

Todas as variáveis que tiverem o prefixo **BTH*METADADO*** serão tratadas como um metadado customizado e um marcador.

A coleta desses valores acontece ao término de impressão de cada página do relatório, portanto para relatórios particionados é possível ter metadados customizados com valores diferentes para cada arquivo PDF gerado. Por esse motivo é importante se atentar para a correta configuração das propriedades da variável, pois impactam diretamente em como e quando o valor vai ser computado, para mais informações técnicas, favor consultar a [documentação de variáveis do jasper](https://community.jaspersoft.com/wiki/variables).

Os valores dos marcadores serão coletados na impressão da última página do relatório, pois são globais para a execução, não importando se o relatório é particionado.

IMPORTANTE!

Caso o desenvolvedor do relatório crie algum marcador que conflite com os que são enviados pelos sistemas quando iniciam a execução, os mesmos serão ignorados, ficando com o valor fornecido pelo sistema.

A seguir temos um exemplo de criação de um metadado customizado.

**Imagem1:** Definição da variável com o prefixo necessário

| relatórios |
| --- |

**Imagem 2:** Verificando os metadados customizados no arquivo PDF gerado

| relatórios |
| --- |

## Relatórios

Relatórios são conjuntos de informações utilizados para reportar resultados parciais ou totais de uma determinada atividade.

Na ferramenta de **Relatórios** é necessário realizar o download do arquivo contendo as informações cadastradas e levá-la para a ferramenta **Jaspersoft** para que seja feito todo o layout proporcionando um relatório amigável, organizado e fácil de ler.

Ao clicar em **RELATÓRIO**, uma nova tela é aberta para que o usuário possa baixar os arquivos com todas as informações e levar até o **Jaspersoft**. Após estruturá-lo, realize o upload do arquivo.

| relatórios |
| --- |

| relatórios |
| --- |

## Configuração da fonte

Neste recurso são apresentadas as configurações da fonte, pois nas propriedades do relatório é inserido a fonte que se vai trabalhar. Nesse ambiente são apresentadas as seguintes ações disponíveis: **Colunas**, **Filtros** e **Ordenação**. Esse recurso está presente apenas para relatórios com **Origem da fonte Padrão**.

| relatórios |
| --- |

### Colunas

Exibe as colunas do ativo da fonte para que possam ser consultados e configurados, ao lado são mostrados apenas os campos selecionados.

* **Disponíveis**

| relatórios |
| --- |

* **Selecionadas**

| relatórios |
| --- |

### Filtros

Os filtros têm por objetivo configurar a sessão da fonte. Para montar uma expressão e realizar a filtragem pressione o botão **+LINHA**. A ferramenta permite criar várias linhas contendo critérios de buscas para os relatórios.

| relatórios |
| --- |

Para que seja apresentado algo no campo **Valor**, é necessário que os parâmetros sejam cadastrados e no campo **Tipo do valor** precisa ser selecionado a opção **Parâmetro**. Realizando esses passos é criado uma espécie de "cola" entre os parâmetros e as opções de filtros dos ativos que a ferramenta oferece. No campo **Filtro** a ferramenta exibe a expressão criada inseridas nos campos de cima.

| relatórios |
| --- |

Ao executar esse relatório a opção **Nome** é exibida como um campo de busca. Neste exemplo, ao digitar Central e executar o relatório, serão apresentadas todas as informações com o nome **CENTRAL**.

| relatórios |
| --- |

| relatórios |
| --- |

Ainda na tela de definição dos filtros existe o botão **+GRUPO**. Basicamente indicam a ordem de execução da operação booleana do filtro, de forma semelhante aos parênteses em cálculos matemáticos.

| relatórios |
| --- |

Para inserir uma nova linha é necessário inserir uma junção que pode ser **E** ou **OU**. Perceba que a expressão no campo Filtro tem bastante informações, devido a quantidades de dados inseridos.

| relatórios |
| --- |

No item **AVANÇADO**, o usuário desenvolvedor pode criar filtros como na aba Básico, porém usando códigos fornecidos por cada fonte de dados ou adicionando scripts. Este recurso é igual ao utilizado nos filtros avançados dos **Parâmetros**.

| relatórios |
| --- |

Para visualizar os critérios clique na opção **Como utilizar** e na sequência é aberta a tela de critérios.

| relatórios |
| --- |

Para que não haja erros na execução dos filtros com lista múltipla é necessário testar com campo vazio, com um item e dois ou mais itens. Se não apresentar erros pode publicar e ficar segura que também não apresentará erro para os clientes.

### Ordenação

Possibilita realizar a ordenação dos campos da fonte e escolher se serão apresentadas em ordem crescente ou decrescente.

| relatórios |
| --- |

Através dos pontos localizados ao lado esquerdo, a ferramenta deixa mover as informações. Para isso basta segurar, arrastar e soltar na posição que desejar.

| relatórios |
| --- |

## Sub-relatório

OOs Sub-relatórios são relatórios auxiliares que são embutidos em outros relatórios. Geralmente os sub-relatórios são utilizados para detalhar informações de outro contexto, porém, se relaciona de alguma forma com a fonte de dados do relatório principal.

O processamento das fontes de dados dos sub-relatórios deve acontecer à medida que a fonte de dados do relatório principal é atualizada.

Os sub-relatórios possuem as seguintes informações: **Título**, **Descrição**, **Categoria**, **Fonte de dados**, **Colunas**, **Ordenação**, **Filtros**, **Sub-relatórios** e **Layout**.

Para adicionar um novo, deve-se primeiro ter um relatório já desenvolvido e a seguir pressionar o botão **+SUB-RELATÓRIO**. Este recurso está disponível nos relatórios de **Origem Padrão** e/ou **Nenhuma**.

| relatórios |
| --- |

IMPORTANTE!

Ao construir um relatório e perceber que existe a necessidade de utilizar muitos sub-relatórios, avalie a possibilidade de fazer através de fonte dinâmica para facilitar manutenções futuras.

Quando são adicionados sub-relatórios é preciso informar se a origem do relatório é do tipo **Padrão** (consome informações da fonte inserida no relatório) ou **Nenhuma** (é um sub-relatório que não possui nenhuma fonte de dados).

| relatórios |
| --- |

Quando escolhida a opção Padrão, a ferramenta apresenta os campos **Categoria da fonte** e **Fonte**, que vão detalhar neste exemplo a fonte listagem de logradouro da agência.

| relatórios |
| --- |

Salvando o sub-relatório, os dados ficam disponíveis na tela que contém as informações da fonte principal cadastrada.

| relatórios |
| --- |

Os relatórios podem possuir diversos sub-relatórios, assim como os sub-relatórios também podem ter outros sub-relatórios e assim sucessivamente, criando uma árvore de sub-relatórios.

Em ações disponíveis de um sub-relatório é muito parecido com a cessão principal, com características muito semelhantes.

| relatórios |
| --- |

### Colunas

Exibe as colunas do ativo da fonte escolhida, é necessário selecionar quais colunas aparecerão no relatório. Na aba ao lado são apresentados todos os itens selecionados.

| relatórios |
| --- |

### Filtros

Neste ambiente são relacionados a fonte do sub-relatório com a fonte principal, através de linhas e grupos de forma semelhante com as informações inseridas nos filtros da fonte principal.

| relatórios |
| --- |

Uma das diferenças desse filtro são os dados exibidos no campo **Valor**. Aqui, são apresentadas colunas referente às da fonte principal, permitindo relacioná-las.

| relatórios |
| --- |

Inserindo dados nos campos da linha, a expressão é exibida logo abaixo em **Filtro**.

| relatórios |
| --- |

Com isso, o usuário desenvolvedor consegue construir um relatório que irá consumir dados de uma única fonte de dados, mas também consegue construir relatórios mais complexos onde irão interagir com dados de várias fontes. Veja abaixo como são exibidos os sub-relatórios na ferramenta **Gerenciador de Relatórios**.

| relatórios |
| --- |

### Ordenação

Possibilita realizar a ordenação dos campos da fonte e escolher se serão apresentadas em ordem crescente ou decrescente.

| relatórios |
| --- |

Através dos pontos localizados ao lado esquerdo, a ferramenta deixa mover as informações. Para isso basta segurar, arrastar e soltar na posição que desejar.

| relatórios |
| --- |

## Fonte dinâmica

Essa funcionalidade é apresentada apenas nos relatórios de **Origem fonte Dinâmica v2**.

| relatórios |
| --- |

Quando criado um parâmetro em um relatório de origem fonte dinâmica no Gerenciador de relatórios, é necessário criar um parâmetro no script também. No exemplo a seguir será mostrado como criar nas duas ferramentas e relacioná-los.

Neste primeiro momento será inserido um parâmetro no Gerenciador de relatórios, e para que o Script receba esse parâmetro e forneça os dados necessários no relatório é preciso criar um parâmetro no Editor de Scripts. Após preencher os campos é necessário pressionar o botão **SALVAR**.

| relatórios |
| --- |

Agora será inserido um parâmetro igual no Gerenciador de Scripts, com o mesmo nome e com o mesmo tipo de dados (*Caracter*), após preencher as informações é necessário salvar e publicar o Script.

| relatórios |
| --- |

Clicando no botão **FONTE DINÂMICA** é aberto a tela para vincular os dois parâmetros.

| relatórios |
| --- |

Perceba que o parâmetro criado no Script aparece e já pode ser vinculado com o parâmetro do relatório, às ferramentas permitem a criação de vários parâmetros que tem por objetivo criar filtros para os relatórios.

| relatórios |
| --- |

Aqui o desenvolvedor está informando que, quando executado o relatório com o parâmetro "X" o script receba esse parâmetro possibilitando a criação de filtros eficazes. Quando criado os dois parâmetros com o mesmo nome é mais fácil realizar essa relação.

| relatórios |
| --- |

É possível visualizar a fonte dinâmica no Gerenciador de Scripts quando a origem for **Dinâmica v2** clicando no link disponível em três lugares:

* **Origem da fonte na tela de detalhamento do relatório**

| relatórios |
| --- |

* **Na tela de edição**

| relatórios |
| --- |

* **Nas propriedades da fonte**

| relatórios |
| --- |

## Executando um relatório

Clicando no botão **EXECUTAR**, a ferramenta executa a última versão do rascunho. Não há necessidade de publicar para depois executar o relatório.

| relatórios |
| --- |

## Publicando relatórios

Qualquer alteração realizada em um relatório ficará armazenada como um arquivo. Este artefato aparecerá para o cliente quando for publicada e flexibilizada na ferramenta Oquestrador, caso contrário continuará sendo apenas um rascunho na base do usuário desenvolvedor.
Para fazer uso de um artefato sem ser flexibilizado, é necessário que o usuário crie um artefato na base da entidade. Assim, apenas as pessoas que tiverem acesso à entidade e ao sistema terão acesso ao relatório.

| relatórios |
| --- |

## Descartando um relatório

Pressionando o botão **DESCARTAR**, o usuário exclui o rascunho relacionado a última versão do relatório.

| relatórios |
| --- |

Mas, antes da ferramenta excluir definitivamente esse rascunho, uma mensagem é apresentada na tela questionando se deseja continuar com a ação, ao clicar em SIM somente o rascunho do relatório é excluído e da próxima vez que o usuário abrir o modo de edição será carregada a última versão publicada em modo de rascunho , clicando em NÃO a ação é cancelada.

| relatórios |
| --- |

## Acesso ao contexto da aplicação nos filtros avançados

Para melhorar a usabilidade das extensões evitando que o usuário precise informar um valor que já está no contexto da aplicação, foi disponibilizado o acesso programático a essas informações.

Nos filtros avançados de parâmetros os valores do contexto da aplicação estão disponíveis no objeto **contextoAplicacao**.

Exemplo utilizando o contexto do sistema educação:

| relatórios |
| --- |

| relatórios |
| --- |

Exemplo de filtro avançado na fonte de estabelecimentos utilizando o contexto da aplicação:

```
retornar Criterio.onde('id').igual(Long.valueOf(contextoAplicacao.estabelecimento.value))
```

IMPORTANTE!

As informações só estarão disponíveis quando a extensão for executada por dentro do sistema que possui o contexto de aplicação, caso for executada através de outro meio, por exemplo, via gerenciador de scripts/relatórios, o objeto que contém a informação estará vazia.

## Compartilhamento de relatórios entre sistemas

Ao criar um novo relatório (ou gerar uma nova revisão de relatório existente), torna-se possível configurar os sistemas com os quais ele será compatível.

Passos:

1. Acessar a interface de criação ou revisão de relatório.
2. Localizar a opção para configuração de compatibilidade.
3. Selecionar um ou mais sistemas como compatíveis com o relatório.
4. Uma vez configurada e publicada a revisão, o relatório estará disponível na entidade onde foi criado/revisado, porém, acessível/visível apenas quando o acesso for feito através dos sistemas configurados como compatíveis.

| relatórios |
| --- |

**Exemplo:**
Um relatório criado originalmente para o Tributos na entidade "Prefeitura Municipal de Criciúma" é configurado como compatível com os sistemas Contábil e Tesouraria. Após salvar a revisão, este relatório estará disponível para os usuários da Prefeitura de Criciúma apenas quando eles acessarem o sistema através das interfaces do Contábil,Tesouraria ou Tributos. Se acessarem por outro sistema não configurado, o relatório não será visível ou utilizável.

### Flexibilização

A configuração de compatibilidade por sistema na entidade de origem estará disponível no processo de flexibilização para outras entidades.

**Como funciona:**

1. Um relatório (já configurado com sua compatibilidade de sistemas) é flexibilizado para uma ou mais entidades de destino.
2. Após a flexibilização, o relatório se torna disponível nas entidades de destino.
3. Nas entidades de destino, a disponibilidade do relatório dentro de cada sistema respeita a configuração original de compatibilidade definida para o relatório. Ou seja, o relatório estará disponível na entidade flexibilizada, mas somente quando acessado pelos sistemas configurados como compatíveis na sua configuração principal.

LEMBRE-SE

A edição e exclusão do relatório só podem ser realizadas pelo sistema de origem; sistemas compatíveis terão permissão apenas para listar e executar o relatório, não para editá-lo.

LEMBRE-SE

A flexibilização disponibiliza o relatório na entidade, e a configuração do próprio relatório determina em quais sistemas dentro dessa entidade ele aparecerá.

**Fontes dinâmicas e compatibilidade**

Relatórios que utilizam fontes de dados dinâmicas e são configurados com compatibilidade para sistemas específicos terão suas fontes dinâmicas funcionando automaticamente nos sistemas compatíveis.

* Não é necessário ou possível configurar a compatibilidade individualmente para a fonte dinâmica.
* A compatibilidade configurada no relatório é suficiente para garantir o funcionamento da fonte dinâmica dentro dos sistemas permitidos.

IMPORTANTE!

Sensibilidade dos Dados: em relatórios que utilizam fontes dinâmicas, é crucial que o usuário responsável pelo desenvolvimento atente para dados sensíveis ou demais características. Ainda, no processo de flexibilização, serão observadas questões de permissionamento padrão ou demais configurações das entidades de destino, conforme regras pré-existentes.
