"""Concept of the Nasnas Staff, "The Reaching Hand", chosen by the user on 2026-12-22. Not part of the build.

It uses the paints and the Staff class of tools/build_staffs.py. To build it for real, move this into that script in place of
nasnas(), and save it as 'nasnas_staff' instead of 'nasnas_staff_concept'.
"""
import sys

sys.path.insert(0, 'tools')
from build_staffs import *

SHADOW=((30,26,42),(38,33,54),(22,19,31),(52,45,74))
RIM=((60,52,86),(74,65,106),(20,17,28),(98,88,138))
PALE=(188,200,232)
EMBER=((255,214,110),(250,150,50),(214,84,26))
DARKBONE=((150,138,116),(136,124,104),(164,152,130),(120,108,90))
bone=plain(BONE,8); bone2=plain((BONE[2],BONE[0],(158,146,124),BONE[1]),9); shade=framed(SHADOW,RIM,3); shade2=framed(SHADOW,RIM,11); gold=plain(GOLD,2)

def grooved(w,h,f):           # carved chevrons, light upper lip and dark cut
    c=plain(BONE,21)(w,h,f)
    for j in range(h):
        for i in range(w):
            k=(j+abs(i-w/2+.5))%5
            if k<1: c.set(i,j,DARKBONE[3])
            elif k<2: c.set(i,j,BONE[3])
    return c
def runes(w,h,f):
    c=plain(BONE,22)(w,h,f)
    c.frame((BONE[2],DARKBONE[1],BONE[3],DARKBONE[3]),0,0,w,h)
    for y in range(2,h-3,5):
        x=w//2
        for dx,dy in ((0,0),(1,1),(0,2),(-1,1),(0,-0)): c.set(x+dx,y+dy,DARKBONE[3])
    return c
def seam(w,h,f):
    c=Canvas(w,h)
    for j in range(h):
        for i in range(w):
            p=.5+.5*math.sin((j/9-f/FRAMES)*math.tau)
            c.set(i,j,EMBER[0 if p>.75 else 1 if p>.3 else 2])
    return c
def spliteye(w,h,f):         # burning on the bone side, pale on the shadow side
    a=eye(w,h,f)
    for j in range(h):
        for i in range(w//2):
            r,g,b,_=a.px[j][i]; l=(r+g+b)/3/200
            a.set(i,j,tuple(min(255,round(p*l*.9+10)) for p in PALE))
    return a
def spliteye_n(w,h,f):
    a=spliteye(w,h,f); a.px=[r[::-1] for r in a.px]; return a
def ghost(w,h,f):
    c=Canvas(w,h)
    for j in range(h):
        for i in range(w):
            d=math.hypot((i+.5)/w*2-1,(j+.5)/h*2-1)
            c.set(i,j,PALE if d<.6 else (96,104,140) if d<1 else SHADOW[1])
    return c
smoke=motes((SHADOW[3],SHADOW[1],(66,58,90),SHADOW[0]),7,16)

def broken(s,side,reach,y,offset,segs,keep=.74):
    """A chain whose pieces float apart."""
    for a,l,t,w,p in segs:
        dx,dy=math.cos(math.radians(a)),math.sin(math.radians(a)); g=l*(1-keep)/2
        s.chain(side,reach+dx*g,y+dy*g,offset,((a,l*keep,t,w,p),))
        reach+=dx*l;y+=dy*l

def shaft(s,arm=False):
    s.box((-.16,-SHAFT,-1.22),(.16,SHAFT,1.22),seam,moving=True,both=False)
    # bone: a spine of carved pieces, narrow at the grip
    for sign in (1,-1):
        y=3.4
        for n,(l,out,deep,p) in enumerate(((.5,1.62,1.45,bone),(1.5,1.2,1.05,grooved),(.45,1.5,1.35,bone),(1.5,1.2,1.05,runes),(.45,1.5,1.35,bone),(1.5,1.25,1.1,grooved),(.7,1.65,1.5,bone))):
            a,b=sorted((sign*y,sign*(y+l))); s.box((.16,a,-deep),(out,b,deep),p,both=False); y+=l
        y=3.4
        for n,(l,out,deep) in enumerate(((.8,1.5,1.4),(1.1,1.1,1.0),(.7,1.45,1.2),(1.2,1.05,1.05),(.6,1.6,1.3),(1.0,1.15,1.0),(1.2,1.45,1.25))):
            a,b=sorted((sign*y,sign*(y+l))); s.box((-out,a,-deep),(-.16,b,deep),shade if n%2 else shade2,both=False); y+=l
        # splinters of shadow that came loose
        for x,yy,q in ((-1.95,4.6,.22),(-2.2,6.9,.3),(-1.9,8.6,.18)):
            s.box((x-q,sign*yy-q,-q),(x+q,sign*yy+q,q),shade,turn=('z',45,(x,sign*yy,0)),both=False)
        a,b=sorted((sign*3.0,sign*3.4)); s.box((-1.35,a,-1.35),(1.35,b,1.35),framed(GOLD,GOLD,5),both=False)
    s.box((.16,-3,-.92),(1.0,3,.92),wrap_b,both=False); s.box((-1.0,-3,-.92),(-.16,3,.92),wrap_s,both=False)
def wrap_b(w,h,f):
    c=Canvas(w,h)
    for j in range(h):
        for i in range(w): c.set(i,j,tint(WOOD[(j+i//2)%4//2],1.25 if (j+i//2)%4==0 else .95))
    return c
def wrap_s(w,h,f):
    c=Canvas(w,h)
    for j in range(h):
        for i in range(w): c.set(i,j,SHADOW[3 if (j+i//2)%4==0 else 0])
    return c
def base(s):
    s.box((0,0,-1.75),(1.75,.8,1.75),framed(GOLD,GOLD,5)); s.box((-1.75,0,-1.75),(0,.8,1.75),shade)
    s.box((0,.8,-1.3),(1.35,1.5,1.3),bone); s.box((-1.35,.8,-1.3),(0,1.5,1.3),shade2)

def hand():
    s=Staff('nasnas_staff_concept'); shaft(s); base(s)
    s.box((-.16,1.5,-1.5),(.16,4.6,1.5),seam,moving=True)
    s.box((.16,1.5,-.95),(1.3,2.6,.95),bone); s.box((-1.3,1.5,-.95),(-.16,2.6,.95),shade)
    s.box((.16,2.5,-1.2),(2.3,4.6,1.2),runes); s.box((-2.3,2.5,-1.2),(-.16,4.6,1.2),shade2)
    s.box((1.2,1.45,-1.3),(1.6,2.55,1.3),gold)
    f=lambda a,b,k=1:((67.5,1.7*k,.85,.85,a),(90,.45,1.05,1.05,b),(90,1.7*k,.75,.75,a),(112.5,.4,.95,.95,b),(112.5,1.6*k,.62,.62,a),(135,1.5*k,.4,.4,b))
    for z in (-.85,.85):
        s.chain('x+',1.7,4.3,z,f(bone,bone2)); broken(s,'x-',1.7,4.3,z,f(shade,shade2),.8)
    s.chain('x+',2.1,3.2,0,((22.5,1.2,.8,.8,bone),(67.5,1.5,.65,.65,bone2),(90,1.1,.4,.4,bone)))
    broken(s,'x-',2.1,3.2,0,((22.5,1.2,.8,.8,shade),(67.5,1.5,.65,.65,shade2),(90,1.1,.4,.4,shade)),.8)
    e={'south':spliteye,'north':spliteye_n,'east':eye,'west':ghost,'all':plain(((104,30,18),(130,44,20),(84,24,16),(150,60,24)),5)}
    s.box((-1.5,6.2,-1.5),(1.5,9.2,1.5),e,moving=True)
    s.cross((0,8.6,0),7,8,motes((EMBER[1],SHADOW[3],SHADOW[0]),4,10)); s.plane((-3.2,8,0),4,9,smoke)
    s.save()


if __name__ == '__main__':
    hand()
