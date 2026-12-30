package app.omni.hub.games;

import android.content.Context;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import app.omni.hub.core.Theme;

public final class PongView extends LinearLayout {
    private final PongEngine engine=new PongEngine();
    private final Court court;
    private final TextView you, cpu, status, action;
    private boolean running;
    public PongView(Context c){
        super(c);setOrientation(VERTICAL);setPadding(d(18),d(8),d(18),d(18));
        LinearLayout scores=new LinearLayout(c);scores.setGravity(Gravity.CENTER);
        LinearLayout player=scorePanel(c,"YOU"); you=Theme.text(c,"0",35,Theme.BLUE,true); player.addView(you);
        LinearLayout opponent=scorePanel(c,"CPU"); cpu=Theme.text(c,"0",35,Theme.TEXT,true);opponent.addView(cpu);
        scores.addView(player,new LayoutParams(0,d(80),1)); TextView vs=Theme.text(c,"FIRST TO 7",11,Theme.MUTED,true);scores.addView(vs);
        scores.addView(opponent,new LayoutParams(0,d(80),1));addView(scores,new LayoutParams(-1,-2));
        court=new Court(c);LayoutParams courtParams=new LayoutParams(-1,0,1);courtParams.topMargin=d(9);courtParams.bottomMargin=d(14);addView(court,courtParams);
        status=Theme.text(c,"Drag horizontally to move your paddle.",13,Theme.MUTED,false);status.setGravity(Gravity.CENTER);addView(status,new LayoutParams(-1,d(32)));
        LinearLayout buttons=new LinearLayout(c);buttons.setGravity(Gravity.CENTER);
        action=button(c,"Start match",Theme.BLUE,Theme.BG);action.setOnClickListener(v->toggle());
        TextView restart=button(c,"Restart",Theme.SURFACE,Theme.TEXT);restart.setOnClickListener(v->{engine.reset();running=false;court.last=0;refresh();court.invalidate();});
        LayoutParams a=new LayoutParams(0,d(52),2);a.rightMargin=d(10);buttons.addView(action,a);buttons.addView(restart,new LayoutParams(0,d(52),1));
        addView(buttons,new LayoutParams(-1,-2));
    }
    private int d(float n){return Theme.dp(getContext(),n);}
    private LinearLayout scorePanel(Context c,String label){
        LinearLayout p=new LinearLayout(c);p.setOrientation(VERTICAL);p.setGravity(Gravity.CENTER);
        TextView caption=Theme.text(c,label,11,Theme.MUTED,true);caption.setLetterSpacing(.15f);p.addView(caption);return p;
    }
    private TextView button(Context c,String label,int color,int textColor){
        TextView t=Theme.text(c,label,15,textColor,true);t.setGravity(Gravity.CENTER);t.setBackground(Theme.ripple(c,Theme.bg(c,color,16)));return t;
    }
    private void toggle(){
        if(engine.finished) engine.reset();
        running=!running;court.last=0;refresh();court.invalidate();
    }
    public void suspend(){running=false;court.last=0;refresh();court.invalidate();}
    private void refresh(){
        you.setText(String.valueOf(engine.playerScore));cpu.setText(String.valueOf(engine.cpuScore));
        if(engine.finished){running=false;status.setText(engine.playerScore>=PongEngine.WIN?"You win!":"Computer wins.");action.setText("Play again");}
        else {status.setText(running?"Drag horizontally to move your paddle.":"Drag to move • first to seven wins");action.setText(running?"Pause":(engine.playerScore+engine.cpuScore>0 || engine.serveDelay<.75f?"Resume":"Start match"));}
    }
    private final class Court extends View {
        private final Paint p=new Paint(3);
        private final RectF rect=new RectF();
        private float scale=1,ox,oy;private long last;
        Court(Context c){super(c);setContentDescription("Pong arena. Drag horizontally to move the bottom paddle.");}
        @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){
            scale=Math.max(.001f,Math.min((float)w/PongEngine.W,(float)h/PongEngine.H));
            ox=(w-PongEngine.W*scale)/2;oy=(h-PongEngine.H*scale)/2;
        }
        @Override protected void onDraw(Canvas canvas){
            super.onDraw(canvas);
            if(running){
                long now=System.nanoTime();
                float dt=last==0?0:Math.min(.05f,(now-last)/1e9f);last=now;
                for(;dt>0;){float step=Math.min(dt,1f/120);engine.step(step);dt-=step;}
                if(engine.finished || !you.getText().toString().equals(String.valueOf(engine.playerScore)) || !cpu.getText().toString().equals(String.valueOf(engine.cpuScore))) refresh();
            }
            canvas.save();canvas.translate(ox,oy);canvas.scale(scale,scale);
            p.setStyle(Paint.Style.FILL);p.setShader(new LinearGradient(0,0,PongEngine.W,PongEngine.H,0xff14263f,0xff0c1525,Shader.TileMode.CLAMP));
            rect.set(0,0,PongEngine.W,PongEngine.H);canvas.drawRoundRect(rect,17,17,p);p.setShader(null);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.3f);p.setColor(0xff30445d);canvas.drawRoundRect(rect,17,17,p);
            p.setPathEffect(new DashPathEffect(new float[]{6,8},0));canvas.drawLine(13,PongEngine.H/2,PongEngine.W-13,PongEngine.H/2,p);p.setPathEffect(null);canvas.drawCircle(PongEngine.W/2,PongEngine.H/2,46,p);
            p.setStyle(Paint.Style.FILL);
            paddle(canvas,engine.cpuX,PongEngine.TOP,0xffd0dbef);
            paddle(canvas,engine.userX,PongEngine.BOTTOM,Theme.BLUE);
            p.setColor(0x3378b9ff);canvas.drawCircle(engine.x,engine.y,14,p);p.setColor(0xffe6f4ff);canvas.drawCircle(engine.x,engine.y,PongEngine.R,p);
            if(!running){
                p.setColor(0xb510192a);rect.set(57,229,303,311);canvas.drawRoundRect(rect,16,16,p);
                p.setColor(Theme.TEXT);p.setTypeface(Typeface.create("sans-serif-medium",0));p.setTextAlign(Paint.Align.CENTER);p.setTextSize(21);
                canvas.drawText(engine.finished?(engine.playerScore>=PongEngine.WIN?"Victory":"Defeat"):"PONG",180,264,p);
                p.setColor(Theme.MUTED);p.setTextSize(12);canvas.drawText(engine.finished?"Start another match":"Start or resume below",180,286,p);
            }
            canvas.restore();if(running)postInvalidateOnAnimation();
        }
        private void paddle(Canvas c,float x,float y,int color){
            float half=PongEngine.PADDLE/2;
            rect.set(x-half-4,y-4,x+half+4,y+PongEngine.PAD_H+4);p.setColor(0x2278b9ff);c.drawRoundRect(rect,8,8,p);
            rect.set(x-half,y,x+half,y+PongEngine.PAD_H);p.setColor(color);c.drawRoundRect(rect,5,5,p);
        }
        @Override public boolean onTouchEvent(android.view.MotionEvent e){
            int a=e.getActionMasked();
            if(a==MotionEvent.ACTION_DOWN || a==MotionEvent.ACTION_MOVE){engine.move((e.getX()-ox)/scale);invalidate();return true;}
            if(a==MotionEvent.ACTION_UP){performClick();return true;}
            return true;
        }
        @Override public boolean performClick(){super.performClick();return true;}
    }
}
