# -*- coding: utf-8 -*-
import os,sys,struct
BASE=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0,os.path.join(BASE,'tools'))
from zjh_game_client import GameSession, CHANNEL, DEFAULT_HOST, DEFAULT_PORT, auth_login, sstr, R
USER,PWD,ACC,ROLE='tongtong','guo200173',1131608296,1131608296
auth_login(DEFAULT_HOST,DEFAULT_PORT,USER,PWD)
s=GameSession(DEFAULT_HOST,DEFAULT_PORT,verbose=False).connect()
s.send(277,struct.pack('>h',-1)+bytes([1,9,0,64])+sstr(CHANNEL)+struct.pack('>i',ACC)+sstr(PWD))
s.wait_for(277,10); s.send(20); s.wait_for(20,8)
s.send(6,bytes([1,9,0,0x61])+sstr(CHANNEL)+struct.pack('>i',ACC)+sstr(PWD)+struct.pack('>i',ROLE))
fr=s.pump(3.0)
for f in fr:
    if f['cmd']==7:
        r=R(f['payload'])
        res=r.u8(); job=r.u8(); sex=r.u8(); obj=r.i16()
        name=r.s(); title=r.s()
        clan=r.i32(); gang=r.i32(); nick=r.s()
        hp=r.i32(); mp=r.i32(); pet=r.i32()
        mhp=r.i32(); mmp=r.i32()
        spd=r.u8(); aspd=r.u8(); dbl=r.u8(); cd=r.u8()
        xw=r.i64(); mxw=r.i64(); dt=r.i64()
        grade=r.u8()
        if grade<=30:
            mark=r.i32()
            if mark<262143:
                r.s(); r.s(); r.s()
        exp=r.i64(); nex=r.i64(); money=r.i64()
        print('name',name,'grade',grade,'hp',hp,'/',mhp,'mp',mp,'/',mmp)
        print('exp',exp,'next',nex,'ratio %.3f'%(exp/nex if nex else 0),'money',money,'left',r.left())
s.close()
