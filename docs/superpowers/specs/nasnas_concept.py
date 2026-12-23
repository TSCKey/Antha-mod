"""Concept of the Nasnas, al-jathoom and the fused form: draws nasnas_concept.png. Not part of the build.

Run it from the project folder. Needs numpy, opencv-python and Pillow. side() has the shape of one half in model pixels, 16 to
a block before scaling. It is a drawing, so use it as a guide for proportions, colors and poses, not as finished geometry.
"""
import sys,math,numpy as np,cv2
sys.path.insert(0,'tools')
from build_staffs import Canvas,rnd,tint,FIRE
from PIL import Image,ImageDraw,ImageFont
D=2
SKIN=((98,108,116),(112,122,129),(84,92,102),(128,138,143)); FLESH=((92,34,34),(112,44,40),(70,24,28),(134,60,50)); BONE=((198,188,168),(212,203,184),(176,164,143),(226,219,202))
SH=((22,19,32),(29,25,42),(15,13,22),(42,36,62)); RIM=(98,86,146); HAIR=((22,19,22),(32,27,30),(14,12,15),(44,37,40)); CLOTH=((104,30,26),(122,38,32),(82,22,22),(140,52,42)); PALE=(198,210,244)
def noisy(p,seed,h_light=True,rim=None,ribs=0,veins=0,rag=0,tex=None):
    def paint(w,h):
        c=Canvas(w,h); c.noise(p,seed)
        for i in range(w):
            c.set(i,0,tint(c.px[0][i],1.2)); c.set(i,h-1,tint(c.px[h-1][i],.72))
        for j in range(h): c.set(w-1,j,tint(c.px[j][w-1],.8))
        if ribs:
            for j in range(3,h-int(h*.35),4):
                for i in range(1,w-1):
                    y=j+(i*2//w); c.set(i,y,tint(p[2],.55)); c.set(i,y-1,tint(p[3],1.12))
        if veins:
            for v in range(veins):
                x=rnd(seed,v)*w
                for j in range(h):
                    x+= (rnd(seed,v,j)-.5)*1.6
                    if rnd(seed,v,j,'k')<.8:c.set(int(x),j,tint(p[2],.62))
        if rim:
            for i in range(w): c.set(i,0,rim)
            for j in range(h): c.set(0,j,rim)
        if rag:
            for i in range(w):
                for j in range(h-int(rnd(seed,'rag',i//2)*h*rag),h): c.set(i,j,(0,0,0,0))
        return c
    return paint
def cut(w,h):   # the open side: flesh, ribs, a glowing spine line
    c=Canvas(w,h); c.noise(FLESH,5)
    for j in range(2,h-2,4):
        for i in range(1,w-1): c.set(i,j,BONE[i%3]); c.set(i,j+1,(48,16,20))
    for j in range(h):
        x=w//2+int(math.sin(j*.7)*1.4)
        c.set(x,j,(255,190,80)); c.set(x-1,j,(214,84,26))
    for i in range(w): c.set(i,0,SKIN[2]);c.set(i,h-1,SKIN[2])
    for j in range(h): c.set(0,j,SKIN[2]);c.set(w-1,j,SKIN[2])
    return c
def headcut(w,h):
    c=Canvas(w,h); c.noise(FLESH,9)
    for j in range(h):
        for i in range(w):
            if i in(0,w-1) or j in(0,h-1): c.set(i,j,BONE[2])
            elif j<h*.5: c.set(i,j,((58,20,30),(76,28,38),(44,14,24))[int(rnd(i//2,j//2)*3)])
    for i in range(w//2,w-1): c.set(i,int(h*.72),(230,220,196) if i%2 else (40,12,14))
    for i in range(2,w-2): 
        if rnd('g',i)<.6:c.set(i,int(h*.45),(250,150,50))
    return c
def face(w,h):  # half a face; the cut is at its left
    c=noisy(SKIN,31,veins=2)(w,h)
    y=int(h*.36)
    for j in range(y-2,y+5):
        for i in range(1,8): c.set(i,j,(36,30,36))
    for j in range(y-1,y+4):
        for i in range(2,7):
            d=max(abs(i-4),abs(j-y-1)); c.set(i,j,((255,244,190),(255,176,58),(214,74,22))[d])
    c.set(4,y,(20,6,6));c.set(4,y+1,(20,6,6));c.set(4,y+2,(20,6,6))
    for i in range(0,8): c.set(i,y-3+(i>4),(52,56,62))
    c.set(0,y+5,(52,48,54));c.set(0,y+6,(52,48,54))
    m=int(h*.66)
    for i in range(0,w-1):
        up=max(0,i-4)//2
        for j in range(m-up,m+5-up): c.set(i,j,(30,8,12))
        if i%2==0: c.set(i,m-up,(222,208,176));c.set(i,m+1-up,(200,184,150));c.set(i+0,m+4-up,(214,198,164))
    return c
def shface(w,h): # no face, only a pale glow
    c=noisy(SH,33)(w,h); y=int(h*.36)
    for j in range(y-1,y+4):
        for i in range(w-7,w-2):
            d=max(abs(i-(w-5)),abs(j-y-1)); c.set(i,j,((255,255,255),PALE,(104,112,170))[d])
    return c
class Fig:
    def __init__(s): s.b=[]; s.T=[]
    def box(s,a,b,p,turns=(),alpha=1,emis=0,**faces): s.b.append((a,b,p,list(turns)+s.T,alpha,emis,faces))
def Rm(ax,g):
    g=math.radians(g);C,S=math.cos(g),math.sin(g)
    return np.array({'x':[[1,0,0],[0,C,-S],[0,S,C]],'y':[[C,0,S],[0,1,0],[-S,0,C]],'z':[[C,-S,0],[S,C,0],[0,0,1]]}[ax])
def render(fig,ry,W,H,S,cx,cy,bg,halo=None):
    img=bg.astype(float).copy(); zb=np.full((H,W),-1e9); em=np.zeros((H,W,3),np.float32)
    V=Rm('x',8)@Rm('y',ry); SHD={'south':.92,'north':.6,'west':.78,'east':.7,'up':1.08,'down':.5}
    def faces(bx):
        a,b,p,turns,al,e,fs=bx;(x0,y0,z0),(x1,y1,z1)=a,b
        F={'north':((x1,y1,z0),(x0,y1,z0),(x1,y0,z0)),'south':((x0,y1,z1),(x1,y1,z1),(x0,y0,z1)),'west':((x0,y1,z0),(x0,y1,z1),(x0,y0,z0)),'east':((x1,y1,z1),(x1,y1,z0),(x1,y0,z1)),'up':((x0,y1,z0),(x1,y1,z0),(x0,y1,z1)),'down':((x0,y0,z1),(x1,y0,z1),(x0,y0,z0))}
        for k,(P,U,Q) in F.items():
            P,U,Q=[np.array(t,float) for t in(P,U,Q)];U=U-P;Q=Q-P;lu,lq=np.linalg.norm(U),np.linalg.norm(Q)
            if lu<.01 or lq<.01: continue
            pt=fs.get(k,p); 
            if pt is None: continue
            w,h=max(1,round(lu*D)),max(1,round(lq*D)); tx=np.array(pt(w,h).px,float).reshape(h,w,4)
            nu,nv=int(lu*S*1.5)+2,int(lq*S*1.5)+2
            s,r=np.meshgrid((np.arange(nu)+.5)/nu,(np.arange(nv)+.5)/nv)
            O=P+s[...,None]*U+r[...,None]*Q
            for ax,g,o in turns: O=(O-np.array(o,float))@Rm(ax,g).T+np.array(o,float)
            O=O@V.T; col=tx[(r*h).astype(int),(s*w).astype(int)]
            X=(O[...,0]*S+cx).astype(int);Y=(cy-O[...,1]*S).astype(int)
            ok=(col[...,3]>0)&(X>=0)&(X<W)&(Y>=0)&(Y<H)
            yield X[ok],Y[ok],O[...,2][ok],col[ok],(1 if e else SHD[k])
    solid=[b for b in fig.b if b[4]==1]; tr=[b for b in fig.b if b[4]<1]
    for b in solid:
        for X,Y,Z,C,sh in faces(b):
            o=np.argsort(Z);X,Y,Z,C=X[o],Y[o],Z[o],C[o];g=Z>=zb[Y,X];X,Y,Z,C=X[g],Y[g],Z[g],C[g]
            img[Y,X]=C[:,:3]*sh; zb[Y,X]=Z
            hot=(C[:,0]>235)&(C[:,2]<200)|(C[:,2]>235); em[Y,X]=C[:,:3]*hot[:,None]
    if halo:
        body=np.zeros((H,W),np.float32); body[zb>-1e8]=1
        for b in tr:
            if b[4]>.85 and not b[5]:
                for X,Y,Z,C,sh in faces(b): body[Y,X]=1
        q=cv2.resize(body,(W//4,H//4),interpolation=cv2.INTER_AREA); g=sum(cv2.GaussianBlur(q,(0,0),k)*v for k,v in((3,.55),(9,.6),(22,.5)))
        g=cv2.resize(g,(W,H))*(1-body); img+=g[...,None]*np.array(halo)*.75
    layers=[]
    for b in tr:
        z2=np.full((H,W),-1e9);c2=np.zeros((H,W,4))
        for X,Y,Z,C,sh in faces(b):
            o=np.argsort(Z);X,Y,Z,C=X[o],Y[o],Z[o],C[o];g=Z>=z2[Y,X];X,Y,Z,C=X[g],Y[g],Z[g],C[g]
            z2[Y,X]=Z;c2[Y,X,:3]=C[:,:3]*sh;c2[Y,X,3]=C[:,3]/255*b[4]
        layers.append((z2[z2>-1e8].mean() if (z2>-1e8).any() else -1e9,z2,c2,b[5]))
    for _,z2,c2,e in sorted(layers,key=lambda t:t[0]):
        m=(z2>zb)[...,None]*c2[...,3:]; img=img*(1-m)+c2[...,:3]*m
        if e: em+= (c2[...,:3]*m*e).astype(np.float32)
        else: em*=(1-m)
    small=cv2.resize(em,(W//4,H//4),interpolation=cv2.INTER_AREA)
    for sg,k in((4,.9),(14,.9)): img+=cv2.resize(cv2.GaussianBlur(small,(0,0),sg),(W,H))*k
    return img.clip(0,255)


def smoky(seed):
    def p(w,h):
        c=noisy(SH,seed)(w,h)
        for j in range(h):
            for i in range(w):
                e=min(i,w-1-i)
                n=rnd(seed,i//2,j//3)
                if e==0 and rnd(seed,i,j//2,'e')<.5: c.set(i,j,(0,0,0,0))
                elif e<=1 and n>.55: c.set(i,j,(74,64,116))
                elif n>.9: c.set(i,j,(56,48,86))
                if j>h-3 and rnd(seed,i,'b')<.35: c.set(i,j,(0,0,0,0))
        return c
    return p
def side(f,sx,shadow=False,arm=(-38,-22),al=1,out=7,leg=0):
    """One half of him. sx=1 is the half of flesh, -1 its mirror image."""
    n=len(f.b); s=1
    P=lambda pal,seed,**k: smoky(seed) if shadow else noisy(pal,seed,**k)
    A=dict(alpha=al)
    lean=[('x',9,(0,17,0))]
    # leg: one, bent like something about to jump
    sp=[('z',leg,(1,17,0))]; k1=[('x',-26,(0,17,0))]+sp; k2=[('x',30,(0,9.6,3.3))]+sp
    f.box((.5,9,-1.9),(4.3,17.5,2),P(SKIN,1,veins=2),k1,**A)
    f.box((.9,1.2,1.7),(3.7,10,4.6),P(SKIN,2,veins=1),k2,**A)
    f.box((.4,0,-1.8),(4.2,1.5,5.2),P(SKIN,3),sp,**A)
    for i in range(4): f.box((.5+i*.95,0,5.2),(1.2+i*.95,1,6.6-i*.25),P(SKIN,4+i),sp,**A)
    # cloth
    f.box((-.0,13.8,-2.9),(5,18.4,3),P(CLOTH,8),lean,**A)
    if not shadow:
        f.box((.1,9.2,3.0),(5.0,14,3.15),noisy(CLOTH,9,rag=.7),lean); f.box((.1,9.6,-3.1),(5.0,14,-2.95),noisy(CLOTH,10,rag=.7),lean); f.box((4.95,10,-2.9),(5.1,14.2,3),noisy(CLOTH,12,rag=.7),lean)
    # trunk
    f.box((0,18,-2.6),(4.7,23,2.7),P(SKIN,13,veins=1),lean,**A,**({} if shadow else dict(west=cut)))
    f.box((0,23,-3),(5.6,31.5,3),P(SKIN,14,ribs=1),lean,**A,**({} if shadow else dict(west=cut)))
    f.box((0,31,-1.6),(2.6,33.4,1.8),P(SKIN,15),lean,**A,**({} if shadow else dict(west=cut)))
    # head, hanging forward and to the side
    hd=[('x',8,(0,33,0))]+lean
    if shadow: f.box((0,32.6,-4),(5,42,4.6),smoky(16),hd,alpha=al,south=(lambda w,h:(lambda c:(setattr(c,'px',[r[::-1] for r in c.px]),c)[1])(shface(w,h))))
    else: f.box((0,32.6,-4),(5,42,4.6),noisy(SKIN,16,veins=2),hd,west=headcut,south=face)
    f.box((5,36,-.8),(5.7,38.6,.9),P(SKIN,17),hd,**A)
    f.box((0,41.6,-4.4),(5.4,43,4.2),P(HAIR,18),hd,**A); f.box((0,33.5,-5),(5.4,42.6,-3.8),P(HAIR,19),hd,**A)
    for i in range(11):
        z=-5.2+i*.8; L=(7+rnd('h',i)*11) if i<8 else 3+rnd('h',i)*4
        f.box((5.1,42.6-L,z),(5.7,42.6,z+.7),P(HAIR,20+i),[('z',3+rnd(i)*15,(5,42.6,0)),('x',(i-5)*-1.6,(5,42.6,0))]+hd,**A)
    for i in range(12):
        x,z=.3+rnd(i,'x')*4.6,-4+i*.66
        f.box((x,42.4,z),(x+.55,44+rnd(i,'t')*3.6,z+.6),P(HAIR,40+i),[('z',(x-1)*-13,(x,42.4,z)),('x',(rnd(i,'r')-.6)*50,(x,42.4,z))]+hd,**A)
    for i in range(6):
        L=9+rnd('b',i)*9; f.box((.2+i*.88,42-L,-5.6),(.9+i*.88,42,-5.0),P(HAIR,70+i),[('x',6+rnd(i,'q')*8,(0,42,-5))]+hd,**A)
    # arm, far too long
    sh_=(6.9,30.4,0); u=[('x',arm[0],sh_),('z',out,sh_)]+lean
    f.box((5.4,18,-1.6),(8.3,31.4,1.6),P(SKIN,50,veins=2),u,**A)
    el=(6.9,18.4,0); fo=[('x',arm[1],el)]+u
    f.box((5.7,4.6,-1.3),(8.0,18.8,1.3),P(SKIN,51,veins=2),fo,**A)
    f.box((5.3,1.6,-1.0),(8.4,5,1.0),P(SKIN,52),fo,**A)
    for i in range(4):
        x=5.3+i*.82; f.box((x,-2.6,-.35),(x+.6,1.8,.4),P(SKIN,53+i),[('z',(1.5-i)*-5,(x,1.8,0))]+fo,**A)
        f.box((x+.05,-5.6,-.25),(x+.5,-2.4,.3),P(HAIR if not shadow else SH,57+i),[('x',-28,(x,-2.5,0)),('z',(1.5-i)*-5,(x,1.8,0))]+fo,**A)
    f.box((4.7,-.6,-.3),(5.3,3,.4),P(SKIN,61),[('z',-28,(5.2,3,0))]+fo,**A)
    if sx<0:   # mirror
        for i in range(n,len(f.b)):
            a,b,p,t,al_,e,fs=f.b[i]; fs=dict(fs)
            f.b[i]=((-b[0],a[1],a[2]),(-a[0],b[1],b[2]),p,[(ax,g if ax=='x' else -g,(-o[0],o[1],o[2])) for ax,g,o in t],al_,e,fs)
def tongue(cols,seed):   # ragged flame of aura
    def p(w,h):
        c=Canvas(w,h)
        for j in range(h):
            up=1-(j+.5)/h; mid=w/2+math.sin(up*6+seed)*w*.16*up; half=w/2*(1-up**1.6)*(.8+.3*rnd(seed,j//2))
            for i in range(w):
                d=abs(i+.5-mid)/max(half,.3)
                if d<1 and rnd(seed,i,j)>up*.55: c.set(i,j,(*cols[0 if d<.45 else 1 if d<.75 else 2],int(255*(1-up*.65))))
        return c
    return p
DARK=((14,11,22),(30,24,48),(92,78,150)); HOT=((40,14,14),(140,44,20),(250,140,44))
def aura(f,cx,wid,top,cols,n,seed,z=-6,al=.62,e=.25):
    for i in range(n):
        t=i/(n-1)*2-1; w=5+rnd(seed,i)*4; h=top*(1-.55*t*t)*(.75+.35*rnd(seed,i,'h')); x=cx+t*wid; zz=z-rnd(seed,i,'z')*4
        f.box((x-w/2,0,zz),(x+w/2,h,zz),tongue(cols,seed+i),alpha=al,emis=e)
def motes(f,cx,wid,top,n,seed,pal,e=1.2):
    for i in range(n):
        x,y,z=cx+(rnd(seed,i)-.5)*wid,rnd(seed,i,1)*top,(rnd(seed,i,2)-.5)*12; q=.14+rnd(seed,i,3)*.3
        f.box((x-q,y-q,z-q),(x+q,y+q,z+q),(lambda c:lambda w,h:noisy((c,)*4,1)(w,h))(pal[i%len(pal)]),[('z',45,(x,y,z))],alpha=.95,emis=e*(i%2))
def eyelight(f,x,col):
    for r,a in((5.5,.10),(3.4,.16)): f.box((x-r,37.7-r*.5,12),(x+r,37.7+r*.5,12),(lambda w,h:blob(w,h,col)),[('x',17,(0,33,0))],alpha=a,emis=1)
def blob(w,h,col):
    c=Canvas(w,h)
    for j in range(h):
        for i in range(w):
            if math.hypot((i+.5)/w*2-1,(j+.5)/h*2-1)<1:c.set(i,j,col)
    return c
def alone():
    f=Fig(); side(f,1); side(f,-1,True,arm=(-24,-18),al=.2); aura(f,0,12,52,DARK,12,3,al=.7); aura(f,-3,5,30,HOT,4,40,z=-4,al=.4,e=.5)
    for i in range(7):   # smoke pouring out of the cut
        y=16+i*3.6; L=4+rnd('s',i)*6
        f.box((-L,y-1.6,-1+i%3),(0,y+2.2,-1+i%3),(lambda sd:lambda w,h:wisp(w,h,sd))(i),alpha=.75,emis=.15)
    motes(f,-2,30,46,20,5,((250,150,50),(60,50,96),(92,78,150))); return f
def wisp(w,h,sd):
    c=Canvas(w,h)
    for i in range(w):
        u=1-(i+.5)/w; half=h/2*(1-u)**.7; mid=h/2-math.sin(u*4+sd)*h*.25
        for j in range(h):
            if abs(j+.5-mid)<half and rnd(sd,i,j)>u*.7: c.set(i,j,(*DARK[int(rnd(sd,i,j,2)*2.4)],int(255*(1-u*.6))))
    return c
def jath():
    """His whole shadow: what he was before he was cut in half."""
    f=Fig(); side(f,-1,True,arm=(-72,-14),al=.96,out=30,leg=9); side(f,1,True,arm=(-34,-46),al=.96,out=38,leg=9)
    aura(f,0,19,60,DARK,17,70,al=.75,e=.3); aura(f,0,9,6,DARK,8,200,z=8,al=.5,e=.12)
    motes(f,0,40,50,24,8,((60,50,96),(150,160,220),(92,78,150))); return f
def fused():
    f=Fig(); side(f,1,arm=(-30,-34)); side(f,-1,True,arm=(-58,-22),al=.93); aura(f,-5,4,15,DARK,4,210,z=7,al=.6,e=.15)
    seam=lambda w,h:noisy(((255,206,96),(250,150,50),(255,232,150),(214,84,26)),3)(w,h); l=[('x',9,(0,17,0))]
    f.box((-.22,14,-3.2),(.22,31.6,3.25),seam,l); f.box((-.22,31,-4.5),(.22,43.2,4.85),seam,[('x',8,(0,33,0))]+l)
    aura(f,-8,11,56,DARK,10,90,al=.75,e=.35); aura(f,8,10,48,HOT,8,120,al=.55,e=.5); motes(f,0,42,54,35,11,((250,150,50),(150,160,220),(92,78,150),(255,206,96))); return f
if __name__=='__main__':
    W,H,S=700,1000,15.5
    yy,xx=np.mgrid[0:H,0:W]; g=np.exp(-(((xx-W/2)/330)**2+((yy-520)/430)**2)); bg=np.stack([20+26*g,20+24*g,26+34*g],-1)
    floor=yy>900; bg[floor]*=.72
    ims=[render(fn(),ry,W,H,S,W//2+dx,900,bg,halo) for fn,ry,dx,halo in((alone,28,-45,(120,84,190)),(jath,-16,10,(120,96,220)),(fused,10,0,(190,120,120)))]
    Image.fromarray(np.concatenate(ims,1).astype('uint8')).save('nasnas_concept_preview.png')
