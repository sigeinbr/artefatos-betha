arquivoBBMArquivoCompleto = Arquivo.novo('BBMArquivoCompleto.IMP', 'csv', [delimitador: '|'])

/********************************************************************************************************************************
	PARÂMETROS E VARIÁVEIS
********************************************************************************************************************************/
p_anoProcesso	 	 = parametros.p_anoProcesso.valor;
p_numeroProcesso 	 = parametros.p_numeroProcesso.valor;
p_icmsIpi 		 	 = parametros.p_icmsIpi.selecionado.valor;
p_icmsIpiDest	 	 = parametros.p_icmsIpiDest.selecionado.valor;
p_aliquotaICMS	 	 = parametros.p_aliquotaICMS.valor;
p_tipoICMS		 	 = parametros.p_tipoICMS.selecionado.valor;
p_exigeMarca	 	 = parametros.p_exigeMarca.selecionado.valor;
p_anexarArquivos 	 = parametros.p_anexarArquivos.selecionado.valor;
p_divulgarPreco		 = parametros.p_divulgarPreco.selecionado.valor;
p_quantidadeDecimais = parametros.p_quantidadeDecimais.valor;
p_variacaoMinima	 = parametros.p_variacaoMinima.valor;

delimitador 	= "|";
pularLinha		= "\r";

/********************************************************************************************************************************
	FUNÇÕES GLOBAIS
********************************************************************************************************************************/
delimitaCaracteresDescricao = { desc ->
  desc = desc.substituir("\n", "");
  desc = desc.substituir("\r","");
  desc = desc.esquerda(300);
  
  retornar desc;
}

descricaoTecnica = { desc ->
  desc = desc.substituir("\n","");
  desc = desc.substituir("\r","");
  desc = desc.substituir("\n","");
  desc = desc.substituir("\r","");
  desc = desc.substituir("\n","");
  desc = desc.substituir("\r","");
  desc = desc.substituir("\n","");
  desc = desc.substituir("\r","");
  desc = desc.substituir("\t"," ");
  
  retornar desc;
}

retornarValorBBMNET = { valor ->
  moldado = valor.toString();
  moldado = moldado.substituir(",", "");
  moldado = moldado.substituir(".", ",");
  retornar moldado;
}

retornaIDUnidadeBBMNET = { unidadeMedida ->
  
  codigoUnidade = 0;
  
  unidadeMedida = unidadeMedida.maiusculo();
  
  se((unidadeMedida == "ADESIVO") || (unidadeMedida == "ADESIVOS")){
    codigoUnidade = 111;
  }
  
  se((unidadeMedida == "ALMOTOLIA") || (unidadeMedida == "ALMOTOLIAS")){
    codigoUnidade = 244;
  }
  
  se((unidadeMedida == "AMARRADO") || (unidadeMedida == "AMARRADOS")){
    codigoUnidade = 112;
  }
  
  se((unidadeMedida == "AMPOLA") || (unidadeMedida == "AMPOLAS")){
    codigoUnidade = 31;
  }
  
  se(unidadeMedida == "ANUAL"){
    codigoUnidade = 77;
  }
  
  se((unidadeMedida == "ARROBA") || (unidadeMedida == "ARROBAS")){
    codigoUnidade = 11;
  }
  
  se(unidadeMedida == "BALDE"){
    codigoUnidade = 60;
  }
  
  se(unidadeMedida == "BALDES"){
    codigoUnidade = 114;
  }
  
  se((unidadeMedida == "BANDEJA") || (unidadeMedida == "BANDEJAS")){
    codigoUnidade = 71;
  }
  
  se((unidadeMedida == "BARRA") || (unidadeMedida == "BARRAS")){
    codigoUnidade = 116;
  }
  
  se((unidadeMedida == "BARRICA") || (unidadeMedida == "BARRICAS")){
    codigoUnidade = 125;
  }
  
  se(unidadeMedida == "BASTAO"){
    codigoUnidade = 117;
  }
  
  se((unidadeMedida == "BISNAGA") || (unidadeMedida == "BISNAGAS")){
    codigoUnidade = 118;
  }
  
  se(unidadeMedida == "BLISTER"){
    codigoUnidade = 229;
  }
  
  se(unidadeMedida == "BLOCO"){
    codigoUnidade = 41;
  }
  
  se(unidadeMedida == "BLOCOS"){
    codigoUnidade = 119;
  }
  
  se((unidadeMedida == "BOBINA") || (unidadeMedida == "BOBINAS")){
    codigoUnidade = 121;
  }
  
  se(unidadeMedida == "BOLA"){
    codigoUnidade = 122;
  }
  
  se((unidadeMedida == "BOLSA") || (unidadeMedida == "BOLSAS")){
    codigoUnidade = 52;
  }
  
  se(unidadeMedida == "BOLSA/FRASCO"){
    codigoUnidade = 242;
  }
  
  se((unidadeMedida == "BOMBONA") || (unidadeMedida == "BOMBONAS")){
    codigoUnidade = 123;
  }
  
  se(unidadeMedida == "BOTIJAO"){
    codigoUnidade = 124;
  }
  
  se((unidadeMedida == "CADERNO") || (unidadeMedida == "CADERNOS")){
    codigoUnidade = 126;
  }
  
  se((unidadeMedida == "CAIXA") || (unidadeMedida == "CAIXAS")){
    codigoUnidade = 6;
  }
  
  se((unidadeMedida == "CANETA") || (unidadeMedida == "CANETAS")){
    codigoUnidade = 127;
  }
  
  se((unidadeMedida == "CAPSULA") || (unidadeMedida == "CAPSULAS")){
    codigoUnidade = 128;
  }
  
  se((unidadeMedida == "CÁPSULA") || (unidadeMedida == "CÁPSULAS")){
    codigoUnidade = 219;
  }
  
  se((unidadeMedida == "CARGA") || (unidadeMedida == "CARGAS")){
    codigoUnidade = 131;
  }
  
  se(unidadeMedida == "CARPULE"){
    codigoUnidade = 141;
  }
  
  se(unidadeMedida == "CARRETEL"){
    codigoUnidade = 140;
  }
  
  se(unidadeMedida == "CARTAO"){
    codigoUnidade = 129;
  }
  
  se((unidadeMedida == "CARTEIRA") || (unidadeMedida == "CARTEIRAS")){
    codigoUnidade = 144;
  }
  
  se((unidadeMedida == "CARTELA") || (unidadeMedida == "CARTELAS")){
    codigoUnidade = 9;
  }
  
  se((unidadeMedida == "CATÁLOGO") || (unidadeMedida == "CATÁLOGOS")){
    codigoUnidade = 239;
  }
  
  se(unidadeMedida == "CENT.CUBI"){
    codigoUnidade = 135;
  }
  
  se(unidadeMedida == "CENTIGRAMA"){
    codigoUnidade = 85;
  }
  
  se((unidadeMedida == "CENTÍMETRO") || (unidadeMedida == "CENTÍMETROS")){
    codigoUnidade = 65;
  }
  
  se((unidadeMedida == "CAIXA") || (unidadeMedida == "CAIXAS")){
    codigoUnidade = 6;
  }
  
  se(unidadeMedida == "CENTO"){
    codigoUnidade = 76;
  }
  
  se(unidadeMedida == "CENT.QUADR"){
    codigoUnidade = 134;
  }
  
  se(unidadeMedida == "CENTRIMETRO"){
    codigoUnidade = 136;
  }
  
  se((unidadeMedida == "CILINDRO") || (unidadeMedida == "CILINDROS")){
    codigoUnidade = 132;
  }
  
  se((unidadeMedida == "CINTA") || (unidadeMedida == "CINTAS")){
    codigoUnidade = 133;
  }
  
  se(unidadeMedida == "COLECAO"){
    codigoUnidade = 137;
  }
  
  se((unidadeMedida == "COMPRIMIDO") || (unidadeMedida == "COMPRIMIDOS")){
    codigoUnidade = 138;
  }
  
  se((unidadeMedida == "CONJUNTO") || (unidadeMedida == "CONJUNTOS")){
    codigoUnidade = 35;
  }
  
   se((unidadeMedida == "CÓPIA") || (unidadeMedida == "CÓPIAS")){
    codigoUnidade = 225;
  }
  
  se((unidadeMedida == "COPO") || (unidadeMedida == "COPOS")){
    codigoUnidade = 139;
  }
  
  se(unidadeMedida == "DECAGRAMA"){
    codigoUnidade = 145;
  }
  
  se(unidadeMedida == "DECALITRO"){
    codigoUnidade = 146;
  }
  
  se(unidadeMedida == "DECAMETRO"){
    codigoUnidade = 147;
  }
  
  se(unidadeMedida == "DECIGRAMA"){
    codigoUnidade = 150;
  }
  
  se(unidadeMedida == "DECIMETRO"){
    codigoUnidade = 152;
  }
  
  se((unidadeMedida == "DEZENA") || (unidadeMedida == "DEZENAS")){
    codigoUnidade = 153;
  }
    
  se((unidadeMedida == "DIA") || (unidadeMedida == "DIAS")){
    codigoUnidade = 70;
  } 
    
  se((unidadeMedida == "DIÁRIA") || (unidadeMedida == "DIÁRIAS")){
    codigoUnidade = 69;
  }
  
  se((unidadeMedida == "dose") || (unidadeMedida == "DOSE")){
   codigoUnidade = 216;
  }
  
  se((unidadeMedida == "Dragea") || (unidadeMedida == "DRAGEA")){
   codigoUnidade = 86; 
  }
  
  se((unidadeMedida == "Drágea") || (unidadeMedida == "DRÁGEA")){
   codigoUnidade = 30;
  }
  
  se((unidadeMedida == "DÚZIA") || (unidadeMedida == "DUZIA")){
    codigoUnidade = 33;
  }
  
  se(unidadeMedida == "EMBALAGEM"){
    codigoUnidade = 49;
  }
  
  se(unidadeMedida == "ENGRADADO"){
    codigoUnidade = 154;
  }
  
  se((unidadeMedida == "ENVELOPE") || (unidadeMedida == "ENVELOPES")){
    codigoUnidade = 23;
  }
  
  se((unidadeMedida == "ESTOJO") || (unidadeMedida == "ESTOJOS")){
    codigoUnidade = 72;
  }
  
  se((unidadeMedida == "Estola") || (unidadeMedida == "ESTOLA")){
    codigoUnidade = 157;
  }
  
  se((unidadeMedida == "EVENTO") || (unidadeMedida == "EVENTOS")){
    codigoUnidade = 82;
  }
  
  se((unidadeMedida == "FARDO") || (unidadeMedida == "FARDOS")){
    codigoUnidade = 18;
  }
  
  se((unidadeMedida == "Ficha") || (unidadeMedida == "FICHA")){
    codigoUnidade = 158;
  }
  
  se((unidadeMedida == "Fita") || (unidadeMedida == "FITA")){
    codigoUnidade = 160;
  }
  
  se((unidadeMedida == "Flaconete") || (unidadeMedida == "FLACONETE")){
    codigoUnidade = 161;
  }
  
  se((unidadeMedida == "Fração") || (unidadeMedida == "FRAÇÃO")){
    codigoUnidade = 67;
  }
  
  se((unidadeMedida == "Frasco/Ampola") || (unidadeMedida == "FRASCO/AMPOLA" || (unidadeMedida == "FRASCO - AMPOLA") || (unidadeMedida == "Frasco - Ampola"))){
    codigoUnidade = 36;
  }
  
  se(unidadeMedida == "FOLHA"){
    codigoUnidade = 46;
  }
  
  se(unidadeMedida == "FOLHAS"){
    codigoUnidade = 162;
  }
  
  se(unidadeMedida == "FRASCO"){
    codigoUnidade = 14;
  }
     
  se(unidadeMedida == "FRASCOS"){
    codigoUnidade = 162;
  }
  
  se((unidadeMedida == "GALÃO") || (unidadeMedida == "GALAO")){
    codigoUnidade = 164;
  }
  
  se((unidadeMedida == "GARRAFA") || (unidadeMedida == "GARRAFAS")){
    codigoUnidade = 59;
  }
  
  se((unidadeMedida == "Garrafao") || (unidadeMedida == "GARRAFAO")){
    codigoUnidade = 165;
  }
  
  se(unidadeMedida == "GIGABYTE"){
    codigoUnidade = 240;
  }
  
  se(unidadeMedida == "GRAMA"){
    codigoUnidade = 45;
  }
  
  se(unidadeMedida == "GRAMAS"){
    codigoUnidade = 167;
  }
  
  se((unidadeMedida == "Grosa") || (unidadeMedida == "GROSA")){
    codigoUnidade = 166;
  }
  
  se((unidadeMedida == "Hectare") || (unidadeMedida == "HECTARE")){
    codigoUnidade = 68;
  }
  
  se((unidadeMedida == "Hectolitro") || (unidadeMedida == "HECTOLITRO")){
    codigoUnidade = 88;
  }
  
  se((unidadeMedida == "Hectometro") || (unidadeMedida == "HECTOMETRO")){
    codigoUnidade = 89;
  }
  
  se((unidadeMedida == "HORA") || (unidadeMedida == "HORAS")){
    codigoUnidade = 168;
  }
  
  se((unidadeMedida == "HoraMaquina") || (unidadeMedida == "HORAMAQUINA")){
    codigoUnidade = 74;
  }
  
  se((unidadeMedida == "Injetavel") || (unidadeMedida == "INJETAVEL")){
    codigoUnidade = 38;
  }
  
  se((unidadeMedida == "Jarda") || (unidadeMedida == "JARDA")){
    codigoUnidade = 169;
  }
  
  se((unidadeMedida == "JardaCubi") || (unidadeMedida == "JARDACUBI")){
    codigoUnidade = 171;
  }
  
  se((unidadeMedida == "JardaQuad") || (unidadeMedida == "JARDAQUAD")){
    codigoUnidade = 170;
  }
  
  se((unidadeMedida == "Jogo") || (unidadeMedida == "JOGO")){
    codigoUnidade = 90;
  }
  
  se((unidadeMedida == "Jogos") || (unidadeMedida == "JOGOS")){
    codigoUnidade = 22;
  }
  
  se((unidadeMedida == "Jogos") || (unidadeMedida == "JOGOS")){
    codigoUnidade = 22;
  }
  
  se(unidadeMedida == "KIT"){
   codigoUnidade = 172; 
  }
  
  se(unidadeMedida == "Kit"){
   codigoUnidade = 21; 
  }
  
  se((unidadeMedida == "KILOGRAMA") || (unidadeMedida == "KILOGRAMAS")){
    codigoUnidade = 91;
  }
  
  se((unidadeMedida == "Kilolitro") || (unidadeMedida == "KILOLITRO")){
    codigoUnidade = 92;
  }
  
  se((unidadeMedida == "KILOGRAMA") || (unidadeMedida == "KILOGRAMAS")){
    codigoUnidade = 91;
  }
  
  se((unidadeMedida == "Lata") || (unidadeMedida == "LATA")){
    codigoUnidade = 28;
  }
  
  se((unidadeMedida == "Latas") || (unidadeMedida == "LATAS")){
    codigoUnidade = 174;
  }
  
  se((unidadeMedida == "Libra") || (unidadeMedida == "LIBRA")){
    codigoUnidade = 94;
  }
  
  se((unidadeMedida == "Lingote") || (unidadeMedida == "LINGOTE")){
    codigoUnidade = 173;
  }
  
  se((unidadeMedida == "Lingote") || (unidadeMedida == "LINGOTE")){
    codigoUnidade = 173;
  }
  
  se((unidadeMedida == "LITRO") || (unidadeMedida == "LITROS")){
    codigoUnidade = 1;
  }
  
  se((unidadeMedida == "Livro") || (unidadeMedida == "LIVRO")){
    codigoUnidade = 175;
  }
  
  se((unidadeMedida == "Lugar/Dia") || (unidadeMedida == "LUGAR/DIA")){
    codigoUnidade = 230;
  }
  
  se((unidadeMedida == "Maço") || (unidadeMedida == "MAÇO")){
    codigoUnidade = 44;
  }
  
  se((unidadeMedida == "Macos") || (unidadeMedida == "MACOS")){
    codigoUnidade = 176;
  }
  
  se((unidadeMedida == "Meada") || (unidadeMedida == "MEADA")){
    codigoUnidade = 98;
  }
  
  se((unidadeMedida == "Meadas") || (unidadeMedida == "MEADAS")){
    codigoUnidade = 177;
  }
  
  se((unidadeMedida == "Megabyte") || (unidadeMedida == "MEGABYTE")){
    codigoUnidade = 234;
  }
  
  se((unidadeMedida == "Megawatt-Hora") || (unidadeMedida == "MEGAWATT-HORA")){
    codigoUnidade = 223;
  }
  
  se((unidadeMedida == "Mês") || (unidadeMedida == "MÊS")){
    codigoUnidade = 34;
  }
  
  se((unidadeMedida == "METRO") || (unidadeMedida == "METROS")){
    codigoUnidade = 2;
  }
  
  se((unidadeMedida == "MetroBorrido") || (unidadeMedida == "METROCORRIDO")){
    codigoUnidade = 66;
  }
  
  se((unidadeMedida == "MetroCub") || (unidadeMedida == "METROCUB")){
    codigoUnidade = 97;
  }
  
  se((unidadeMedida == "MetroCubico") || (unidadeMedida == "METROCUBICO")){
    codigoUnidade = 73;
  }
  
  se(unidadeMedida == "Metro cúbico"){
    codigoUnidade = 217;
  }
  
  se((unidadeMedida == "MetroCúbico") || (unidadeMedida == "METROCÚBICO")){
    codigoUnidade = 53;
  }
  
  se((unidadeMedida == "MetroCubicoporKilometro") || (unidadeMedida == "METROCUBICOPORKILOMETRO")){
    codigoUnidade = 211;
  }
  
  se(unidadeMedida == "MetroCubicoporMês"){
    codigoUnidade = 212;
  }
  
  se((unidadeMedida == "MetroLinear") || (unidadeMedida == "METROLINEAR")){
    codigoUnidade = 63;
  }
  
  se(unidadeMedida == "Metro Linear/Dia"){
    codigoUnidade = 232;
  }
  
  se((unidadeMedida == "MetroQua") || (unidadeMedida == "METROQUA")){
    codigoUnidade = 96;
  }
  
  se((unidadeMedida == "MetroQuadrado") || (unidadeMedida == "METROQUADRADO")){
    codigoUnidade = 47;
  }
  
  se(unidadeMedida == "Metro Quadrado/Dia"){
    codigoUnidade = 231;
  }
  
  se((unidadeMedida == "metrosestéreos") || (unidadeMedida == "METROESTÉREOS")){
    codigoUnidade = 61;
  }
  
  se(unidadeMedida == "milheiro"){
    codigoUnidade = 20;
  }
  
  se(unidadeMedida == "Milheiro"){
    codigoUnidade = 178;
  }
  
  se((unidadeMedida == "Miligrama") || (unidadeMedida == "Miligramas")){
    codigoUnidade = 99;
  }
  
  se((unidadeMedida == "Mililitro") || (unidadeMedida == "MILILITRO")){
    codigoUnidade = 58;
  }
  
  se((unidadeMedida == "Mililitros") || (unidadeMedida == "MILILITROS")){
    codigoUnidade = 100;
  }
  
  se((unidadeMedida == "Milimetros") || (unidadeMedida == "MILIMETROS")){
    codigoUnidade = 101;
  }
  
  se((unidadeMedida == "Minuto") || (unidadeMedida == "MINUTO")){
    codigoUnidade = 83;
  }
  
  se((unidadeMedida == "Molho") || (unidadeMedida == "MOLHO")){
    codigoUnidade = 102;
  }
  
  se(unidadeMedida == "MT.LINEAR"){
    codigoUnidade = 179;
  }
  
  se((unidadeMedida == "Muda") || (unidadeMedida == "MUDA")){
    codigoUnidade = 79;
  }
  
  se((unidadeMedida == "Novelo") || (unidadeMedida == "NOVELO")){
    codigoUnidade = 180;
  }
  
  se((unidadeMedida == "Onca") || (unidadeMedida == "ONCA")){
    codigoUnidade = 103;
  }
  
  se(unidadeMedida == "Ordem de Serviço"){
    codigoUnidade = 248;
  }
  
  se((unidadeMedida == "Ovulo") || (unidadeMedida == "OVULO")){
    codigoUnidade = 104;
  }
  
  se((unidadeMedida == "Pack") || (unidadeMedida == "PACK")){
    codigoUnidade = 236;
  }
  
  se(unidadeMedida == "PACOTE"){
    codigoUnidade = 17;
  }
  
  se(unidadeMedida == "PACOTES"){
    codigoUnidade = 183;
  }
  
  se((unidadeMedida == "Par") || (unidadeMedida == "PAR")){
    codigoUnidade = 13;
  }
  
  se(unidadeMedida == "Pares"){
    codigoUnidade = 220;
  }
  
  se(unidadeMedida == "PARES"){
    codigoUnidade = 181;
  }
  
  se((unidadeMedida == "Pastilha") || (unidadeMedida == "PASTILHA")){
    codigoUnidade = 182;
  }
  
  se(unidadeMedida == "PE"){
    codigoUnidade = 106;
  }
  
  se(unidadeMedida == "Peca"){
    codigoUnidade = 105;
  }
  
  se(unidadeMedida == "Peça"){
    codigoUnidade = 7;
  }
  
  se(unidadeMedida == "PECUBICO"){
    codigoUnidade = 185;
  }
  
  se(unidadeMedida == "PEQUADRAD"){
    codigoUnidade = 184;
  }
  
  se((unidadeMedida == "Percentual") || (unidadeMedida == "PERCENTUAL")){
    codigoUnidade = 43;
  }
  
  se((unidadeMedida == "Percurso") || (unidadeMedida == "PERCURSO")){
    codigoUnidade = 233;
  }
  
  se((unidadeMedida == "Pessoa") || (unidadeMedida == "PESSOA")){
    codigoUnidade = 238;
  }
  
  se((unidadeMedida == "Pessoas") || (unidadeMedida == "PESSOAS")){
    codigoUnidade = 241;
  }
  
  se(unidadeMedida == "PET"){
    codigoUnidade = 186;
  }
  
  se((unidadeMedida == "Pinta") || (unidadeMedida == "PINTA")){
    codigoUnidade = 192;
  }
  
  se((unidadeMedida == "Placa") || (unidadeMedida == "PLACA")){
    codigoUnidade = 188;
  }
  
  se(unidadeMedida == "POL.CUBICA"){
    codigoUnidade = 190;
  }
  
  se((unidadeMedida == "Polegads") || (unidadeMedida == "POLEGADS")){
    codigoUnidade = 191;
  }
  
  se((unidadeMedida == "POTE") || (unidadeMedida == "POTES")){
    codigoUnidade = 192;
  }
  
  se((unidadeMedida == "Pontos") || (unidadeMedida == "PONTOS")){
    codigoUnidade = 78;
  }
  
  se((unidadeMedida == "Pote") || (unidadeMedida == "POTE")){
    codigoUnidade = 78;
  }
    
  se((unidadeMedida == "POTE") || (unidadeMedida == "POTES")){
    codigoUnidade = 192;
  }
  
  se((unidadeMedida == "Projeto") || (unidadeMedida == "PROJETO")){
    codigoUnidade = 215;
  }
  
  se(unidadeMedida == "Quilocalorias"){
    codigoUnidade = 235;
  }
  
  se((unidadeMedida == "Quilograma") || (unidadeMedida == "Quilogramas")){
    codigoUnidade = 3;
  }
  
  se((unidadeMedida == "QUILOGRAMA") || (unidadeMedida == "QUILOGRAMAS")){
    codigoUnidade = 3;
  }
  
  se((unidadeMedida == "Quilometro") || (unidadeMedida == "QUILOMETRO")){
    codigoUnidade = 54;
  }
  
  se((unidadeMedida == "Racao") || (unidadeMedida == "RACAO")){
    codigoUnidade = 193;
  }
  
  se((unidadeMedida == "Recarga") || (unidadeMedida == "RECARGA")){
    codigoUnidade = 222;
  }
  
  se(unidadeMedida == "Refil"){
    codigoUnidade = 50;
  }
  
  se(unidadeMedida == "REFIL"){
    codigoUnidade = 194;
  }
  
  se((unidadeMedida == "Resma") || (unidadeMedida == "RESMA")){
    codigoUnidade = 8;
  }
  
  se((unidadeMedida == "Rolo") || (unidadeMedida == "Rolos")){
    codigoUnidade = 19;
  }
  
  se((unidadeMedida == "ROLO") || (unidadeMedida == "ROLOS")){
    codigoUnidade = 195;
  }
  
  se((unidadeMedida == "Saca") || (unidadeMedida == "SACA")){
    codigoUnidade = 10;
  }
  
  se((unidadeMedida == "Sachê") || (unidadeMedida == "SACHÊ")){
    codigoUnidade = 29;
  }
  
  se((unidadeMedida == "Saches") || (unidadeMedida == "SACHES")){
    codigoUnidade = 197;
  }
  
  se(unidadeMedida == "SACOS"){
    codigoUnidade = 37;
  }
  
  se((unidadeMedida == "Semana") || (unidadeMedida == "SEMANA")){
    codigoUnidade = 80;
  }
  
  se((unidadeMedida == "Seringa") || (unidadeMedida == "Seringas")){
    codigoUnidade = 42;
  }
  
  se((unidadeMedida == "SERINGA") || (unidadeMedida == "SERINGAS")){
    codigoUnidade = 198;
  }
  
  se((unidadeMedida == "Sessão") || (unidadeMedida == "SESSÃO")){
    codigoUnidade = 221;
  }
    
  se((unidadeMedida == "SERVIÇO") || (unidadeMedida == "Serviço")){
    codigoUnidade = 64;
  }
  
  se((unidadeMedida == "Tablete") || (unidadeMedida == "TABLETE")){
    codigoUnidade = 201;
  }
  
  se(unidadeMedida == "TALAO"){
    codigoUnidade = 200;
  }
  
  se((unidadeMedida == "Tambor") || (unidadeMedida == "TAMBOR")){
    codigoUnidade = 55;
  }
  
  se((unidadeMedida == "Taxa") || (unidadeMedida == "TAXA")){
    codigoUnidade = 214;
  }
  
  se((unidadeMedida == "Testes") || (unidadeMedida == "TESTES")){
    codigoUnidade = 40;
  }
  
  se((unidadeMedida == "Toco") || (unidadeMedida == "TOCO")){
    codigoUnidade = 109;
  }
  
  se(unidadeMedida == "TONEL"){
    codigoUnidade = 202;
  }
  
  se((unidadeMedida == "TONELADA") || (unidadeMedida == "TONELADAS")){
    codigoUnidade = 4;
  }
  
  se(unidadeMedida == "TORRAO"){
    codigoUnidade = 203;
  }
  
  se((unidadeMedida == "Tubete") || (unidadeMedida == "TUBETE")){
    codigoUnidade = 110;
  }
  
  se(unidadeMedida == "Tubo"){
    codigoUnidade = 16;
  }
  
  se(unidadeMedida == "TUBO"){
    codigoUnidade = 204;
  }
  
  se(unidadeMedida == "TURNO"){
    codigoUnidade = 205;
  }
  
  se((unidadeMedida == "UNIDADE") || (unidadeMedida == "Unidade")){
    codigoUnidade = 5;
  }
  
  se(unidadeMedida == "Unidade x Dia"){
    codigoUnidade = 226;
  }
  
  se(unidadeMedida == "Unidade x Mês"){
    codigoUnidade = 224;
  }
  
  se(unidadeMedida == "Unidade x Quizena"){
    codigoUnidade = 228;
  }
  
  se(unidadeMedida == "Unidade x Semana"){
    codigoUnidade = 227;
  }
  
  se(unidadeMedida == "VEICULO"){
    codigoUnidade = 213;
  }
  
  se(unidadeMedida == "Viagem"){
    codigoUnidade = 237;
  }
  
  se(unidadeMedida == "Vidro"){
    codigoUnidade = 57;
  }
  
  se(unidadeMedida == "VIDRO"){
    codigoUnidade = 206;
  }
  
  se(unidadeMedida == "VIDROS"){
    codigoUnidade = 207;
  }
  
  se(unidadeMedida == "VLGlobal"){
    codigoUnidade = 87;
  }
  
  se(unidadeMedida == "VOLUME"){
    codigoUnidade = 208;
  }
  
  retornar codigoUnidade;
}

tipoParticipacao = { tipoPart -> 
  se(tipoPart == "LIVRE"){
  	tipoPart = "Ampla Participação";
  }senao{
    se(tipoPart == "RESERVADA_MPES"){
      tipoPart = "Diferenciado Para ME/EPP/COOP (cota 25%)";
    }senao{
      se(tipoPart = "EXCLUSIVA_MPES"){
        tipoPart = "Participação Exclusiva ME/EPP/COOP"
      }senao{
        tipoPart = "ND";
      }
    }
  }
  
  retornar codigoUnidade;
}

tipoParticipacao = { tipoPart -> 
  se(tipoPart == "LIVRE"){
  	tipoPart = "Ampla Participação";
  }senao{
    se(tipoPart == "RESERVADA_MPES"){
      tipoPart = "Diferenciado Para ME/EPP/COOP (cota 25%)";
    }senao{
      se(tipoPart = "EXCLUSIVA_MPES"){
        tipoPart = "Participação Exclusiva ME/EPP/COOP"
      }senao{
        tipoPart = "ND";
      }
    }
  }
  
  retornar tipoPart;
}

/********************************************************************************************************************************
	BUSCANDO INFORMAÇÕES/MONTANDO ARQUIVO
********************************************************************************************************************************/

fonteItens = Dados.compras.v1.processosAdministrativos.itens;

criterioProcessoID  = " configuracao.processoAdministrativo.numeroProcesso = "+parametros.p_numeroProcesso.valor;
criterioProcessoID += " and configuracao.processoAdministrativo.parametroExercicio.exercicio = "+parametros.p_anoProcesso.valor;
criterioProcessoID += " and entidade.id = "+parametros.entidade.selecionado.valor;

camposItensProcesso = "quantidade, total, numero, tipoParticipacao, material.codigoMaterial, materialEspecificacao(descricaoCompleta, unidadeMedida(nome, simbolo)), loteItem(id(processoAdministrativoLote(numeroLote)))";

dadosItens = fonteItens.busca(campos: camposItensProcesso, criterio: criterioProcessoID)

percorrer (dadosItens) { itemItens ->

  numeroLote   = itemItens.loteItem.id.processoAdministrativoLote.numeroLote;
  numeroItem   = itemItens.numero;
  imprimir numeroItem
  codigo       = "00000";
  codigoEntida = itemItens.material.codigoMaterial;
  descricao    = delimitaCaracteresDescricao(itemItens.materialEspecificacao.descricaoCompleta);
  descricaoTec = descricaoTecnica(itemItens.materialEspecificacao.descricaoCompleta);
  quantidade   = retornarValorBBMNET(itemItens.quantidade);
  unidadeDesc  = itemItens.materialEspecificacao.unidadeMedida.nome;
  codUnidade   = retornaIDUnidadeBBMNET(unidadeDesc);
  valorTotal   = retornarValorBBMNET(itemItens.total);
  precoRef     = Numeros.arredonda((itemItens.total/itemItens.quantidade), 4)
  imprimir precoRef
  precoRef	   = retornarValorBBMNET(precoRef);
  imprimir precoRef
  tipoPartici  = tipoParticipacao(itemItens.tipoParticipacao);
  observacao   = "ND"; 
  
  //arquivoBBMArquivoCompleto.escrever(numeroLote);
  arquivoBBMArquivoCompleto.escrever(numeroItem);
  arquivoBBMArquivoCompleto.escrever(numeroItem);
  arquivoBBMArquivoCompleto.escrever(codigo);
  arquivoBBMArquivoCompleto.escrever(codigoEntida);
  arquivoBBMArquivoCompleto.escrever(descricao);
  arquivoBBMArquivoCompleto.escrever(descricaoTec);
  arquivoBBMArquivoCompleto.escrever(quantidade);
  arquivoBBMArquivoCompleto.escrever(unidadeDesc);
  arquivoBBMArquivoCompleto.escrever(codUnidade);
  arquivoBBMArquivoCompleto.escrever(precoRef);
  arquivoBBMArquivoCompleto.escrever(valorTotal);
  arquivoBBMArquivoCompleto.escrever(observacao);
  arquivoBBMArquivoCompleto.escrever(p_icmsIpi);
  arquivoBBMArquivoCompleto.escrever(p_icmsIpiDest);
  arquivoBBMArquivoCompleto.escrever(p_aliquotaICMS);
  arquivoBBMArquivoCompleto.escrever(p_tipoICMS);
  arquivoBBMArquivoCompleto.escrever(p_exigeMarca);
  arquivoBBMArquivoCompleto.escrever(p_anexarArquivos);
  arquivoBBMArquivoCompleto.escrever(p_divulgarPreco);
  arquivoBBMArquivoCompleto.escrever(p_quantidadeDecimais);
  arquivoBBMArquivoCompleto.escrever(retornarValorBBMNET(p_variacaoMinima));
  arquivoBBMArquivoCompleto.escrever(tipoPartici);
  arquivoBBMArquivoCompleto.novaLinha();
  
}

Resultado.arquivo(arquivoBBMArquivoCompleto);