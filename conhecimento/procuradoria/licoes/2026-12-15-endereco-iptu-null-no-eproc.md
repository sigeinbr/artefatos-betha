---
data: '2026-12-15'
sistema: procuradoria
status: validada
origem: 2026-12-15-resende-eproc-xml-vazio
tags: [eproc, iptu, referentes, logradouros, bairros, mapa]
---

# Endereço do IPTU ia como "null" nas CDAs do EPROC

**Erro/descoberta:** as tags `IPTU_CEP`, `IPTU_Logradouro` e `IPTU_Bairro` recebiam o texto "null", sem erro na execução.

**Causa:** o script lia chaves que não existem no mapa (`dadosIptu.nomeLogradouro` em vez de `dadosIptu.IPTU_Logradouro`). No BFC, chave inexistente de mapa devolve nulo, e nulo concatenado vira "null". Além disso, o CEP era gravado em `.cep` e lido em `.cepLogradouro`, e a variável do endereço não era reiniciada: imóvel não encontrado reaproveitava o endereço anterior.

**Correção / como usar:** ler as chaves certas, iniciar o mapa a cada chamada e passar cada valor por uma função que troca nulo por vazio e tira os caracteres que quebram o XML (`limpaTextoXml`, no `script.groovy` da demanda no commit `34e1d38`; a correção foi testada e depois retirada da entrega a pedido do técnico).

**Fontes confirmadas (só leitura):** `Dados.procuradoria.v1.referentes` (`codigoReferente`, `tipoReferente` = 'I' para imóvel, `idLogradouro`, `idBairro`), `Dados.procuradoria.v2.logradouros` (`nome`, `cep`), `Dados.procuradoria.v1.bairros` e `v2.bairros` (`nome`, mesmos ids). `idBairro` = 0 significa imóvel sem bairro.

**O TJRJ recusa vazio:** CEP (8 dígitos), logradouro e bairro (1 a 250 caracteres) são obrigatórios, e também o código da localidade (número maior que zero), cuja tag ainda não conhecemos. Trocar nulo por vazio evita o "null", mas não evita a recusa.
