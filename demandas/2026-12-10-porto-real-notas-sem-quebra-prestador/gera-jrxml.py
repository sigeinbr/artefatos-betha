# Gera relatorio.jrxml a partir de relatorio-original.jrxml ("Listagem de notas fiscais (Padrão)", e-Nota).
# - remove o grupo "prestador" (quebra por prestador) e os totais por prestador;
# - ordena por competência, data de emissão e número da nota (sortField);
# - estreita "Natureza da operação" em 30 e cria a coluna "Prestador" ao lado de "Tomador".
# Uso: python -I gera-jrxml.py   (na pasta da demanda)
import re
import sys
import uuid

entrada, saida = 'relatorio-original.jrxml', 'relatorio.jrxml'
s = open(entrada, encoding='utf-8').read()


def troca(antigo, novo, qtd=1):
    global s
    n = s.count(antigo)
    if n != qtd:
        sys.exit(f'esperava {qtd} ocorrência(s), achei {n}: {antigo[:80]}')
    s = s.replace(antigo, novo)


def elemento(uid):
    """Devolve (início, fim) da tag reportElement do uuid."""
    m = re.search(r'<reportElement [^>]*uuid="' + uid + r'"[^>]*/?>', s)
    if not m:
        sys.exit('uuid não encontrado: ' + uid)
    return m


def ajusta(uid, dx=0, x=None, largura=None):
    global s
    m = elemento(uid)
    tag = m.group(0)
    if x is None:
        x = int(re.search(r' x="(\d+)"', tag).group(1)) + dx
    tag = re.sub(r' x="\d+"', f' x="{x}"', tag, count=1)
    if largura is not None:
        tag = re.sub(r' width="\d+"', f' width="{largura}"', tag, count=1)
    s = s[:m.start()] + tag + s[m.end():]


# 1. Grupo e variáveis do prestador
ini = s.index('\t<group name="prestador"')
fim = s.index('</group>\n', ini) + len('</group>\n')
s = s[:ini] + s[fim:]
for nome in ['countNotasPrestador', 'vlIssPrestador', 'vlServicoPrestador', 'vlBaseCalculoPrestador']:
    ini = s.index(f'\t<variable name="{nome}"')
    fim = s.index('</variable>\n', ini) + len('</variable>\n')
    s = s[:ini] + s[fim:]

# 2. Ordenação: competência, data de emissão, número da nota
troca('\t<variable name="prestadorInscricaoFormatada"',
      '\t<sortField name="idCompetencia"/>\n\t<sortField name="dhEmissao"/>\n\t<sortField name="nroNota"/>\n'
      '\t<variable name="prestadorInscricaoFormatada"')

# 3. Colunas: Natureza 111 -> 81; Tributária, Situação da nota e o "chapéu" Situação andam 30 para a esquerda
ajusta('531882a4-7af6-43fa-a40b-326c1852f9cf', largura=81)   # cabeçalho Natureza
ajusta('abe096bd-1e4e-4a70-b9f6-303233721045', largura=81)   # detalhe Natureza
for uid in ['93a2b97e-a300-46d0-a3d0-27a1ae3da80a', '39c3c2a5-aa6e-4b47-b4af-553a6bdd8107',
            'de32efe7-f11d-44e0-84ce-4746470de4bf', 'c1a10bd1-de85-4e87-9232-b698bff1eade',
            '0f69861c-12ba-4c28-9824-8691340d4689', 'ee51cfa6-948f-4f88-9ebc-af64a843512c',
            '3227a657-e870-456b-bc02-338104b91fd4',                                          # cabeçalho
            '49c5d6de-d368-472c-9f33-7a8c43e7f33b', 'e5c66d0b-b5f3-47fb-b273-14623900d530']:  # detalhe
    ajusta(uid, dx=-30)

# Tomador: 331..511 -> 406..511; Prestador: 300..401 (4 pt de folga até o Tomador)
ajusta('50cc298f-42dd-4b2b-b2a8-9569beb10fa8', x=406, largura=105)  # cabeçalho Tomador
ajusta('0208a990-f154-4557-b62e-7f0754d88025', x=406, largura=105)  # detalhe Tomador
troca('\t\t\t<textField isBlankWhenNull="true">\n\t\t\t\t<reportElement x="406" y="0" width="105" height="13" uuid="0208a990',
      '\t\t\t<textField isStretchWithOverflow="true" isBlankWhenNull="true">\n\t\t\t\t<reportElement x="406" y="0" width="105" height="13" uuid="0208a990')

cab_prestador = f'''\t\t\t\t<staticText>
\t\t\t\t\t<reportElement x="300" y="16" width="101" height="13" uuid="{uuid.uuid5(uuid.NAMESPACE_URL, 'agente-cab-prestador')}"/>
\t\t\t\t\t<textElement verticalAlignment="Middle">
\t\t\t\t\t\t<font fontName="Arial" size="8"/>
\t\t\t\t\t</textElement>
\t\t\t\t\t<text><![CDATA[Prestador]]></text>
\t\t\t\t</staticText>
'''
det_prestador = f'''\t\t\t<textField isStretchWithOverflow="true" isBlankWhenNull="true">
\t\t\t\t<reportElement x="300" y="0" width="101" height="13" uuid="{uuid.uuid5(uuid.NAMESPACE_URL, 'agente-det-prestador')}"/>
\t\t\t\t<textElement verticalAlignment="Middle">
\t\t\t\t\t<font fontName="Arial" size="7"/>
\t\t\t\t</textElement>
\t\t\t\t<textFieldExpression><![CDATA[$F{{prestadorNome}} + " (" + $V{{prestadorInscricaoFormatada}} + ")"]]></textFieldExpression>
\t\t\t</textField>
'''
# cabeçalho: antes do rótulo Tomador; detalhe: logo no começo da primeira banda
troca('\t\t\t\t<staticText>\n\t\t\t\t\t<reportElement x="406" y="16" width="105"',
      cab_prestador + '\t\t\t\t<staticText>\n\t\t\t\t\t<reportElement x="406" y="16" width="105"')
troca('\t<detail>\n\t\t<band height="13">\n', '\t<detail>\n\t\t<band height="13">\n' + det_prestador)

# 4. Título
troca('"Relatório de Notas Fiscais - Padrão"', '"Relatório de Notas Fiscais - por data de emissão"')

open(saida, 'w', encoding='utf-8', newline='').write(s)
print('ok', len(s))
