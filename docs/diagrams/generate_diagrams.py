"""Generate the original documentation diagrams (Pillow + Noto Sans CJK).
Run from any directory with python3; outputs are next to docs/diagrams.
"""
from pathlib import Path
from math import atan2, cos, sin, pi
from PIL import Image, ImageDraw, ImageFont

OUT = Path(__file__).resolve().parent.parent / "images"
OUT.mkdir(exist_ok=True)
REG = "/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc"
BOLD = "/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc"
INK = "#12253e"
MUTED = "#52647b"
BLUE = "#2463eb"
LINE = "#a4b5cc"
PALE = "#e8effa"
GREEN = "#087f5b"
ORANGE = "#b9610b"

def font(size, bold=False): return ImageFont.truetype(BOLD if bold else REG, size, index=1)
def txt(d, x, y, s, size=25, color=INK, bold=False, anchor="la"):
    d.text((x,y), s, fill=color, font=font(size,bold), anchor=anchor)
def box(d, rect, fill="white", stroke=LINE, radius=23, width=2):
    d.rounded_rectangle(rect,radius,fill,stroke,width)
def arrow(d, points, color=BLUE, width=5, dashed=False):
    for a,b in zip(points,points[1:]):
        if dashed:
            length=((b[0]-a[0])**2+(b[1]-a[1])**2)**.5
            if not length: continue
            for i in range(0,int(length),18):
                j=min(i+10,length)
                d.line([(a[0]+(b[0]-a[0])*i/length,a[1]+(b[1]-a[1])*i/length),(a[0]+(b[0]-a[0])*j/length,a[1]+(b[1]-a[1])*j/length)], fill=color,width=width)
        else: d.line([a,b],fill=color,width=width,joint="curve")
    a,b=points[-2:]; ang=atan2(b[1]-a[1],b[0]-a[0])
    d.polygon([b,(b[0]-16*cos(ang-.48),b[1]-16*sin(ang-.48)),(b[0]-16*cos(ang+.48),b[1]-16*sin(ang+.48))],fill=color)
def chip(d,x,y,s,col=BLUE):
    f=font(19,True); w=int(d.textlength(s,font=f))+27
    box(d,(x,y,x+w,y+37),fill="#ffffff",stroke=col,radius=18,width=2)
    txt(d,x+w/2,y+18,s,19,col,True,"mm")
def icon(d,x,y,kind,c):
    # compact original line icons
    if kind=="browser":
        d.rounded_rectangle((x,y,x+59,y+45),7,outline=c,width=4)
        d.line((x,y+12,x+59,y+12),fill=c,width=3)
        for a in range(3): d.ellipse((x+6+a*7,y+5,x+10+a*7,y+9),fill=c)
        d.line((x+29,y+46,x+29,y+54),fill=c,width=4)
        d.line((x+12,y+54,x+46,y+54),fill=c,width=4)
    elif kind=="db":
        d.ellipse((x,y,x+54,y+20),outline=c,width=4)
        d.line((x,y+10,x,y+44),fill=c,width=4)
        d.line((x+54,y+10,x+54,y+44),fill=c,width=4)
        for off in [19,34]: d.arc((x,y+off,x+54,y+off+20),0,180,fill=c,width=4)
    elif kind=="code":
        d.line([(x+13,y+8),(x,y+25),(x+13,y+42)],fill=c,width=4)
        d.line([(x+43,y+8),(x+56,y+25),(x+43,y+42)],fill=c,width=4)
        d.line((x+34,y+3,x+22,y+47),fill=c,width=4)
    elif kind=="server":
        for i in range(2):
            d.rounded_rectangle((x,y+i*25,x+58,y+i*25+20),4,outline=c,width=3)
            d.ellipse((x+7,y+i*25+7,x+13,y+i*25+13),fill=c)
            d.line((x+22,y+i*25+10,x+49,y+i*25+10),fill=c,width=3)
    elif kind=="layers":
        for i in range(3):
            yy=y+i*13
            d.line([(x,yy+10),(x+27,yy),(x+54,yy+10),(x+27,yy+21),(x,yy+10)],fill=c,width=3)

def architecture():
    im=Image.new("RGB",(1700,900),"#f4f7fc"); d=ImageDraw.Draw(im)
    txt(d,56,40,"SYSTEM ARCHITECTURE",40,INK,True)
    txt(d,58,95,"Mini Shop  /  AWS EC2 · Docker Compose · SSH tunnel",23,MUTED)
    box(d,(505,150,1640,786),"#e9f0fb","#a4b9da",32,3)
    txt(d,540,175,"AWS EC2",31,INK,True); txt(d,706,182,"Ubuntu 24.04 LTS",23,MUTED)
    box(d,(540,245,1604,748),"#f8fbff","#b3c6e4",24,2)
    txt(d,568,267,"Docker Compose  •  내부 네트워크",23,INK,True)
    # github deploy, browser left
    box(d,(58,182,420,322),"white",LINE)
    icon(d,78,205,"code",MUTED)
    txt(d,150,196,"GitHub",29,INK,True)
    txt(d,150,240,"소스 코드 · Deploy key",21,MUTED)
    txt(d,150,274,"git clone / pull",19,MUTED)
    arrow(d,[(420,252),(468,252),(468,210),(505,210)],MUTED,4,True)
    box(d,(58,387,420,618),"white","#9ab4ed")
    icon(d,82,414,"browser",BLUE)
    txt(d,154,408,"Windows PC",27,INK,True)
    txt(d,83,482,"웹 브라우저",24,INK)
    txt(d,83,521,"localhost · 포트 포워딩",21,MUTED)
    chip(d,82,564,"SSH 인증")
    # containers
    box(d,(568,387,845,618),"white","#92b4f4")
    icon(d,588,411,"server",BLUE)
    txt(d,665,407,"Nginx",30,INK,True)
    txt(d,589,481,"React 빌드 제공",23,INK)
    txt(d,589,521,"/api 리버스 프록시",21,MUTED)
    chip(d,589,564,"80 / loopback 8081")
    box(d,(925,387,1217,618),"white","#8cc8b5")
    icon(d,945,411,"code",GREEN)
    txt(d,1012,407,"Spring Boot",28,INK,True)
    txt(d,946,479,"REST API · JWT",23,INK)
    txt(d,946,521,"JPA · MyBatis · JDBC",20,MUTED)
    chip(d,946,564,"8080 · 내부",GREEN)
    box(d,(1310,316,1575,480),"white","#e3b586")
    icon(d,1328,338,"db",ORANGE)
    txt(d,1396,330,"MySQL",28,INK,True)
    txt(d,1329,400,"영속 데이터 · 3306",20,MUTED)
    txt(d,1329,434,"Docker volume",20,ORANGE)
    box(d,(1310,544,1575,708),"white","#e3a3ad")
    icon(d,1328,564,"layers","#b6334a")
    txt(d,1396,558,"Redis",28,INK,True)
    txt(d,1329,628,"캐시 · 토큰 차단",20,MUTED)
    txt(d,1329,661,"6379 · 내부",20,"#b6334a")
    # lines
    arrow(d,[(420,501),(568,501)],BLUE)
    txt(d,474,459,"SSH",19,BLUE,True,"mt")
    txt(d,474,482,"tunnel",17,BLUE,False,"mt")
    arrow(d,[(845,501),(925,501)],BLUE)
    txt(d,884,464,"/api",19,BLUE,True,"mt")
    arrow(d,[(1217,449),(1260,449),(1260,398),(1310,398)],GREEN)
    arrow(d,[(1217,556),(1260,556),(1260,626),(1310,626)],GREEN)
    txt(d,58,804,"━━  요청 흐름",22,BLUE,True); txt(d,292,804,"┄┄  코드 배포",22,MUTED,True)
    txt(d,625,804,"MySQL · Redis는 외부 포트를 공개하지 않는 내부 서비스",22,MUTED)
    im.save(OUT/"architecture.png",optimize=True)

def erd():
    im=Image.new("RGB",(1700,1210),"#f4f7fc"); d=ImageDraw.Draw(im)
    txt(d,58,36,"DATABASE ERD",40,INK,True)
    txt(d,60,92,"MySQL · 6개 테이블  /  PK 기본 키 · FK 외래 키 · UK 고유 키",23,MUTED)
    # row cards, fixed dimensions
    cards={
      "members":(58,164,477,512,["PK  id","UK  email","password_hash","name · role","created_at"],BLUE),
      "orders":(640,164,1059,512,["PK  id","FK  member_id","total_amount","status","created_at · canceled_at"],GREEN),
      "products":(1222,164,1641,512,["PK  id","name · price","stock_quantity","description","version"],ORANGE),
      "refresh_tokens":(58,752,477,1102,["PK  id","FK  member_id","UK  token_hash","expires_at","created_at"],BLUE),
      "order_requests":(640,752,1059,1102,["PK/FK  member_id","PK  request_key","request_payload","FK/UK  order_id (NULL 허용)","created_at"],GREEN),
      "order_items":(1222,752,1641,1102,["PK  id","FK  order_id","FK  product_id","product_name","quantity · unit_price"],ORANGE),
    }
    # connectors in the open corridors, endpoints labels.
    def relation(points,label,tx,ty):
        arrow(d,points,"#647e9e",4)
        w=int(d.textlength(label,font=font(20,True)))+20
        d.rounded_rectangle((tx-w//2,ty-17,tx+w//2,ty+17),radius=9,fill="#f4f7fc")
        txt(d,tx,ty,label,20,MUTED,True,"mm")
    relation([(477,325),(640,325)],"1 : N",558,299)
    relation([(269,512),(269,752)],"1 : N",269,620)
    relation([(447,512),(447,584),(655,584),(655,752)],"1 : N",550,560)
    relation([(850,512),(850,752)],"0..1 : 0..1",850,620)
    relation([(1059,425),(1137,425),(1137,690),(1260,690),(1260,752)],"1 : N",1142,575)
    relation([(1425,512),(1425,752)],"1 : N",1425,620)
    for name,(x1,y1,x2,y2,fields,col) in cards.items():
        box(d,(x1,y1,x2,y2),"white","#bdc9dc",20)
        d.rounded_rectangle((x1,y1,x2,y1+82),20,fill=col)
        d.rectangle((x1,y1+49,x2,y1+82),fill=col)
        txt(d,x1+23,y1+21,name,29,"white",True)
        for i,f in enumerate(fields):
            yy=y1+103+i*46
            txt(d,x1+22,yy,f,22,INK, f.startswith(("PK","FK","UK")))
            if i<len(fields)-1:d.line((x1+20,yy+37,x2-20,yy+37),fill="#e5eaf2",width=1)
    txt(d,58,1140,"order_requests: 회원별 요청 키로 중복을 제어하고 주문 ID를 선택적으로 참조",23,MUTED)
    im.save(OUT/"erd.png",optimize=True)
if __name__=="__main__":
    architecture(); erd()
