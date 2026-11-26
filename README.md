# artefatos-betha

Agente (Claude Code) que constrói relatórios e scripts no **Studio Extensões da Betha** a partir do pedido do cliente e aprende a cada demanda. O conhecimento fica separado por sistema (contábil, compras, patrimônio, folha, tributos, procuradoria, educação, saúde) e é compartilhado entre os técnicos por este repositório.

## Instalação (uma vez por técnico)

1. Instale o [Claude Code](https://claude.com/claude-code) e a extensão **Claude in Chrome**.
2. No Chrome, entre no Studio (`relatorios.plataforma.betha.cloud`) com o seu usuário e selecione a entidade **CUSTOM INFORMATICA LTDA**.
3. Clone o repositório e instale o validador:

   ```bash
   git clone git@github.com:sigeinbr/artefatos-betha.git
   ```

   ```bash
   python -m pip install -r ferramentas/requirements.txt
   ```

## Como pedir uma demanda

Abra o Claude Code na pasta do repositório e escreva, por exemplo:

> Nova demanda: Prefeitura de Porto Real, sistema patrimônio. Pedido: "Desenvolver relatório por fornecedor ou por empenho, que demonstre o fornecedor, processo, empenho, nota fiscal e valor incorporado."

O agente:
1. cria um branch `demanda/...`;
2. constrói o artefato `[AGENTE] ...` na entidade Custom e testa executando no contexto da entidade do cliente;
3. entrega a conferência (requisitos × colunas, totais conferidos);
4. registra o que aprendeu e mostra o link para você abrir o PR.

**Você** revisa, renomeia o artefato (tira o `[AGENTE]`) e flexibiliza para o cliente. O agente nunca faz essa parte.

## Regras

Veja o [CLAUDE.md](CLAUDE.md). Antes de commitar, rode:

```bash
python ferramentas/validar_repo.py .
```
