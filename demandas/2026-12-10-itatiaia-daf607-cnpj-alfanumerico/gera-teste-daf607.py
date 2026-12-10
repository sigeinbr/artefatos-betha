# Gera um arquivo DAF607 ficticio (CNPJ numerico, CNPJ alfanumerico e CPF nas posicoes 55-68 e 75-88).
# Uso: python -I gera-teste-daf607.py <saida.txt>. Os documentos sao exemplos ficticios, nao sao de contribuintes.
import sys
V={str(i):i for i in range(10)}; V.update({chr(65+i):17+i for i in range(26)})
def dv(b):
    n=len(b); s=sum(V[c]*(2+((n-1-i)%8)) for i,c in enumerate(b)); r=s%11
    return 0 if r<2 else 11-r
def cnpj(b): d1=dv(b); return b+str(d1)+str(dv(b+str(d1)))
def put(l,pos,txt): return l[:pos]+txt+l[pos+len(txt):]
W=500
h=' '*W; h=put(h,0,'1'); h=put(h,29,'20251215'); h=put(h,38,'000001'); h=put(h,78,'20251216')
casos=[('11222333000181','00000000000000'),           # CNPJ numerico em 55-68
       ('12ABC34501DE35','00000000000000'),           # CNPJ alfanumerico em 55-68
       ('00000000000000',cnpj('A1B2C3D40001')),       # CNPJ alfanumerico em 75-88
       ('              ','00052998224725'),           # CPF com zeros (campo 1 em branco)
       ('              ','   52998224725'),           # CPF com espacos
       ('00000000000000',cnpj('000AB12C0001'))]       # CNPJ alfanumerico comecando com 000
linhas=[h]
for i,(c1,c2) in enumerate(casos):
    l=' '*W; l=put(l,0,'2'); l=put(l,9,'20251210'); l=put(l,17,'20251220'); l=put(l,25,'%012d'%(i+1))
    l=put(l,54,c1); l=put(l,74,c2); l=put(l,100,'202511')
    l=put(l,106,'%017d'%10000); l=put(l,123,'%017d'%0); l=put(l,140,'%017d'%0); l=put(l,204,'%017d'%10000)
    l=put(l,461,'%017d'%(i+1)); linhas.append(l)
open(sys.argv[1] if len(sys.argv)>1 else 'teste-daf607-ficticio.txt','w',encoding='ascii',newline='\r\n').write('\n'.join(linhas)+'\n')
print([c for c in casos])
