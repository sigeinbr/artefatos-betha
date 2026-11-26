from pathlib import Path
import xml.etree.ElementTree as ET

MODELO = Path(__file__).resolve().parent.parent / ".claude/skills/montar-jrxml/modelo-custom.jrxml"
NS = {"j": "http://jasperreports.sourceforge.net/jasperreports"}


def test_modelo_jrxml_bem_formado():
    raiz = ET.parse(MODELO).getroot()
    assert raiz.tag.endswith("jasperReport")
    for banda in ("pageHeader", "columnHeader", "detail", "pageFooter", "summary"):
        assert raiz.find(f"j:{banda}", NS) is not None, banda
    expressoes = [e.text or "" for e in raiz.iter(f"{{{NS['j']}}}textFieldExpression")]
    assert any("REPORT_COUNT" in e for e in expressoes)


def test_modelo_tem_marcadores_para_preencher():
    texto = MODELO.read_text(encoding="utf-8")
    for marcador in ("<!-- CAMPOS:", "<!-- COLUNAS:", "<!-- DETALHE:", "<!-- TOTAIS:", "<!-- GRUPOS:", "<!-- PARAMETROS:"):
        assert marcador in texto
