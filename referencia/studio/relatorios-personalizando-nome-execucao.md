---
origem: https://studio.ajuda.betha.cloud/extensoes/relatorios/personalizando-nome-execu%C3%A7%C3%A3o
baixado_em: '2026-11-26'
---

# Personalizando nome da execução de relatórios

Para personalizar o nome do arquivo gerado por um relatório simples é necessário que se utilize no desenvolvimento a seguinte variável:

**BTH\_NOME\_ARQUIVO:**

Permite customizar o nome do arquivo gerado, não deve incluir a extensão

Esta variável pode ser utilizada para personalizar o nome como um identificador único, a fim de diferenciar os arquivos gerados de cada execução, como por exemplo utilizando o número de um empenho, número de uma solicitação de compra, juntamente com outras informações como data, id e demais dados disponíveis no contexto da execução do relatório.

Desta forma este valor permite personalizar o nome do arquivo resultante da execução, que será visualizado quando for feito download ou enviado para outro processo (por email, para ferramentas de documentos ou para o processo de assinatura).

E para relatórios particionados utilize as variáveis disponíveis no tópico [Particionamento do conteúdo na execução](https://studio.ajuda.betha.cloud/extensoes/relatorios/particionamento)
