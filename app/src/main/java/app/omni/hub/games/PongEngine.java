package app.omni.hub.games;

import java.util.Random;

/** Fixed logical court and short simulation steps, independent of display refresh rate. */
public final class PongEngine {
    public static final float W=360, H=540, PADDLE=78, PAD_H=9, R=6, TOP=24, BOTTOM=507;
    public static final int WIN=7;
    public float userX=W/2, cpuX=W/2, x=W/2,y=H/2,vx,vy;
    public int playerScore, cpuScore;
    public float serveDelay;
    public boolean finished;
    private final Random rng = new Random();
    private float cpuTarget=W/2, decision;
    public PongEngine(){ reset(); }
    public void reset(){
        playerScore=cpuScore=0; finished=false; userX=cpuX=W/2; serve(1);
    }
    public void move(float target){ userX=clamp(target,PADDLE/2,W-PADDLE/2); }
    private void serve(int direction){
        x=W/2; y=H/2; vx=(rng.nextFloat()-.5f)*140; vy=direction*235; serveDelay=.75f;
    }
    public void step(float dt){
        if(finished) return;
        if(serveDelay>0){serveDelay-=dt;return;}
        decision -= dt;
        if (decision<=0) {
            decision=.09f;
            cpuTarget=vy<0 ? x + (rng.nextFloat()-.5f)*23 : W/2;
        }
        float diff=cpuTarget-cpuX;
        cpuX=clamp(cpuX+clamp(diff,-230*dt,230*dt),PADDLE/2,W-PADDLE/2);
        float oldY=y;
        x+=vx*dt; y+=vy*dt;
        if(x<R){x=2*R-x;vx=Math.abs(vx);}
        if(x>W-R){x=2*(W-R)-x;vx=-Math.abs(vx);}
        if(vy>0 && oldY+R<=BOTTOM && y+R>=BOTTOM && Math.abs(x-userX)<=PADDLE/2+R){
            y=BOTTOM-R; rebound(userX,-1);
        } else if(vy<0 && oldY-R>=TOP+PAD_H && y-R<=TOP+PAD_H && Math.abs(x-cpuX)<=PADDLE/2+R){
            y=TOP+PAD_H+R; rebound(cpuX,1);
        }
        if(y<-R){playerScore++; if(playerScore>=WIN) finished=true; else serve(1);}
        if(y>H+R){cpuScore++; if(cpuScore>=WIN) finished=true; else serve(-1);}
    }
    private void rebound(float pad,int direction){
        float offset=clamp((x-pad)/(PADDLE/2),-1,1);
        float speed=Math.min(490,(float)Math.hypot(vx,vy)*1.07f);
        float angle=offset*1.04f;
        vx=(float)Math.sin(angle)*speed;vy=(float)Math.cos(angle)*speed*direction;
    }
    private static float clamp(float x,float low,float high){return Math.max(low,Math.min(high,x));}
}
