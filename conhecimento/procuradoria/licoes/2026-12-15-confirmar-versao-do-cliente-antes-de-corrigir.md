---
data: '2026-12-15'
sistema: procuradoria
status: validada
origem: 2026-12-15-resende-eproc-xml-vazio
tags: [eproc, versao, soap, integracao, configuracao]
---

# Confirmar o código que roda no cliente antes de corrigir a cópia da Custom

**Erro/descoberta:** a cópia corrigida falhou no cliente com `ContractFilter mismatch at the EndpointDispatcher`. É mensagem de servidor .NET; o EPROC do TJRJ é PHP (`controlador_ws.php`), então a petição foi para outro endereço.

**Causa:** a correção partiu do script da Custom, mas o cliente rodava uma versão mais nova, com a URL do EPROC, a competência e o foro ajustados no código. A cópia voltou a ler a URL de `configExecucoesFiscais`. Que a URL cadastrada é de outro sistema é a causa provável; não foi conferida.

**Correção / como usar:** número da versão e datas iguais não provam que o código é o mesmo. Antes de corrigir, pedir ao técnico o código que está no cliente e comparar com o da Custom.

**Senha no código:** deixar a variável vazia na cópia e parar com `suspender` antes do envio se ela não for preenchida. Nunca imprimir a senha, o hash nem o XML de envio.
