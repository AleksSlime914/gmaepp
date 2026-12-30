package app.omni.hub;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import app.omni.hub.core.Module;
import app.omni.hub.core.ModuleRegistry;
import app.omni.hub.core.Theme;
import java.util.List;

public final class MainActivity extends Activity {
    private final ModuleRegistry registry=new ModuleRegistry();
    private LinearLayout root, body, navigation;
    private Module active;
    private int tab=0;
    private final String[] tabs={"Home","Games","Tools","AI"};

    @Override public void onCreate(Bundle state){
        super.onCreate(state);if(state!=null)tab=Math.max(0,Math.min(3,state.getInt("tab")));
        getWindow().setStatusBarColor(Theme.BG);getWindow().setNavigationBarColor(0xff101725);
        if(android.os.Build.VERSION.SDK_INT>=29)getWindow().setNavigationBarContrastEnforced(false);
        showHub();
    }
    private int d(float n){return Theme.dp(this,n);}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private TextView text(String s,float size,int color,boolean bold){return Theme.text(this,s,size,color,bold);}
    private void spacer(LinearLayout l,int n){l.addView(new View(this),new LinearLayout.LayoutParams(1,d(n)));}
    private void frame(){
        root=column();root.setBackgroundColor(Theme.BG);setContentView(root);
    }
    private void showHub(){
        closeModule();frame();
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setClipToPadding(false);scroll.setVerticalScrollBarEnabled(false);
        body=column();body.setPadding(d(22),d(25),d(22),d(24));scroll.addView(body,new ScrollView.LayoutParams(-1,-2));
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        showHeader();
        if(tab==0)home();else category(Module.Category.values()[tab-1]);
        navigation=new LinearLayout(this);navigation.setOrientation(LinearLayout.HORIZONTAL);navigation.setPadding(d(10),d(8),d(10),d(8));
        navigation.setBackgroundColor(0xff101725);
        View divider=new View(this);divider.setBackgroundColor(Theme.BORDER);root.addView(divider,new LinearLayout.LayoutParams(-1,d(1)));
        for(int i=0;i<tabs.length;i++){
            final int destination=i;LinearLayout item=column();item.setGravity(Gravity.CENTER);item.setPadding(0,d(5),0,d(5));
            int color=i==tab?Theme.BLUE:Theme.MUTED;
            if(i==tab)item.setBackground(Theme.ripple(this,Theme.bg(this,Theme.DARK_BLUE,15)));
            else item.setBackground(Theme.ripple(this,Theme.bg(this,0xff101725,15)));
            Icon icon=new Icon(i,color);item.addView(icon,new LinearLayout.LayoutParams(d(24),d(24)));spacer(item,5);
            item.addView(text(tabs[i],11,color,i==tab));item.setContentDescription(tabs[i]+(i==tab?", selected":""));
            item.setOnClickListener(v->{tab=destination;showHub();});
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,d(58),1);lp.leftMargin=d(3);lp.rightMargin=d(3);navigation.addView(item,lp);
        }
        root.addView(navigation,new LinearLayout.LayoutParams(-1,-2));
    }
    private void showHeader(){
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);
        Icon logo=new Icon(4,Theme.BLUE);row.addView(logo,new LinearLayout.LayoutParams(d(39),d(39)));
        TextView word=text("omni",29,Theme.TEXT,true);word.setLetterSpacing(-.04f);
        LinearLayout.LayoutParams name=new LinearLayout.LayoutParams(0,-2,1);name.leftMargin=d(9);row.addView(word,name);
        TextView version=text("0.1",12,Theme.MUTED,true);version.setPadding(d(11),d(7),d(11),d(7));version.setBackground(Theme.card(this,Theme.SURFACE,20));row.addView(version);
        body.addView(row,new LinearLayout.LayoutParams(-1,-2));spacer(body,28);
    }
    private void heading(String s,String subtitle){
        body.addView(text(s,34,Theme.TEXT,true));spacer(body,7);body.addView(text(subtitle,15,Theme.MUTED,false));spacer(body,24);
    }
    private void section(String s){body.addView(text(s,19,Theme.TEXT,true));spacer(body,12);}
    private void home(){
        heading("Your space.","Play, experiment and get things done.");
        section("Explore");
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER);
        for(int i=1;i<=3;i++){
            final int destination=i;LinearLayout tile=column();tile.setGravity(Gravity.CENTER);tile.setBackground(Theme.ripple(this,Theme.card(this,Theme.SURFACE,18)));tile.setPadding(d(4),d(16),d(4),d(14));
            Icon icon=new Icon(i,Theme.BLUE);tile.addView(icon,new LinearLayout.LayoutParams(d(28),d(28)));spacer(tile,11);tile.addView(text(tabs[i],14,Theme.TEXT,true));spacer(tile,5);
            int count=registry.byCategory(Module.Category.values()[i-1]).size();tile.addView(text(count+" "+(count==1?"item":"items"),11,Theme.MUTED,false));
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,d(116),1);if(i>1)p.leftMargin=d(9);row.addView(tile,p);
            tile.setOnClickListener(v->{tab=destination;showHub();});
        }
        body.addView(row,new LinearLayout.LayoutParams(-1,-2));spacer(body,28);
        section("Available now");
        for(Module m:registry.all())moduleCard(m);
    }
    private void category(Module.Category cat){
        String description=cat==Module.Category.GAMES?"A pocket arcade, wherever you go.":cat==Module.Category.TOOLS?"Practical utilities, all in one place.":"Experiments and intelligent utilities.";
        heading(cat.label,description);
        List<Module> modules=registry.byCategory(cat);
        if(modules.isEmpty()){
            LinearLayout empty=column();empty.setGravity(Gravity.CENTER);empty.setPadding(d(18),d(30),d(18),d(30));empty.setBackground(Theme.card(this,Theme.SURFACE,24));
            Icon icon=new Icon(tab,Theme.MUTED);empty.addView(icon,new LinearLayout.LayoutParams(d(45),d(45)));spacer(empty,18);
            empty.addView(text("Nothing here yet",20,Theme.TEXT,true));spacer(empty,8);
            TextView desc=text("New "+cat.label.toLowerCase(java.util.Locale.ROOT)+" modules will appear here.",14,Theme.MUTED,false);desc.setGravity(Gravity.CENTER);empty.addView(desc);body.addView(empty,new LinearLayout.LayoutParams(-1,-2));return;
        }
        for(Module m:modules) moduleCard(m);
    }
    private void moduleCard(Module m){
        LinearLayout card=column();card.setPadding(d(14),d(14),d(14),d(16));card.setBackground(Theme.ripple(this,Theme.gradient(this,0xff243c5a,0xff152135,23)));
        if(m.id().equals("pong")){
            PongArt art=new PongArt();card.addView(art,new LinearLayout.LayoutParams(-1,d(156)));spacer(card,16);
        }
        LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout info=column();info.addView(text(m.title(),23,Theme.TEXT,true));spacer(info,6);info.addView(text(m.description(),13,Theme.MUTED,false));
        r.addView(info,new LinearLayout.LayoutParams(0,-2,1));
        TextView play=text("Play  ›",14,Theme.BG,true);play.setGravity(Gravity.CENTER);play.setBackground(Theme.bg(this,Theme.BLUE,14));r.addView(play,new LinearLayout.LayoutParams(d(83),d(45)));
        card.addView(r,new LinearLayout.LayoutParams(-1,-2));card.setOnClickListener(v->openModule(m));card.setContentDescription("Open "+m.title());
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=d(14);body.addView(card,p);
    }
    private void openModule(Module module){
        closeModule();active=module;frame();
        LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(d(18),d(11),d(18),d(8));
        TextView back=text("‹",34,Theme.BLUE,true);back.setGravity(Gravity.CENTER);back.setBackground(Theme.ripple(this,Theme.bg(this,Theme.SURFACE,14)));back.setContentDescription("Back");back.setOnClickListener(v->showHub());
        bar.addView(back,new LinearLayout.LayoutParams(d(45),d(45)));
        TextView title=text(module.title(),23,Theme.TEXT,true);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.leftMargin=d(14);bar.addView(title,p);root.addView(bar,new LinearLayout.LayoutParams(-1,-2));
        root.addView(module.createScreen(this),new LinearLayout.LayoutParams(-1,0,1));module.onResume();
    }
    private void closeModule(){if(active!=null){active.onClose();active=null;}}
    @Override protected void onPause(){super.onPause();if(active!=null)active.onPause();}
    @Override protected void onResume(){super.onResume();if(active!=null)active.onResume();}
    @Override protected void onDestroy(){closeModule();super.onDestroy();}
    @Override protected void onSaveInstanceState(Bundle out){out.putInt("tab",tab);super.onSaveInstanceState(out);}
    @Override public void onBackPressed(){if(active!=null || tab!=0){if(active==null)tab=0;showHub();}else super.onBackPressed();}
    private final class Icon extends View {
        private final Paint p=new Paint(3);private final int kind,color;
        Icon(int kind,int color){super(MainActivity.this);this.kind=kind;this.color=color;}
        @Override protected void onDraw(Canvas c){
            c.save();c.scale(getWidth()/24f,getHeight()/24f);p.setColor(color);p.setStrokeWidth(1.7f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setStyle(Paint.Style.STROKE);
            if(kind==0){Path path=new Path();path.moveTo(3,10);path.lineTo(12,3);path.lineTo(21,10);path.lineTo(21,21);path.lineTo(15,21);path.lineTo(15,15);path.lineTo(9,15);path.lineTo(9,21);path.lineTo(3,21);path.close();c.drawPath(path,p);}
            else if(kind==1){c.drawRoundRect(2.5f,6,21.5f,18,5,5,p);c.drawLine(6,12,12,12,p);c.drawLine(9,9,9,15,p);p.setStyle(Paint.Style.FILL);c.drawCircle(16,10.5f,1,p);c.drawCircle(18.5f,13.4f,1,p);}
            else if(kind==2){c.drawLine(7,17,17,7,p);c.drawRoundRect(3,14,10,21,2,2,p);Path path=new Path();path.moveTo(13,5);path.lineTo(13,10);path.lineTo(18,10);path.lineTo(21,5);path.lineTo(18,3);path.lineTo(13,5);c.drawPath(path,p);}
            else if(kind==3){Path path=new Path();path.moveTo(11,2);path.lineTo(14,9);path.lineTo(21,12);path.lineTo(14,15);path.lineTo(11,22);path.lineTo(8,15);path.lineTo(1,12);path.lineTo(8,9);path.close();c.drawPath(path,p);c.drawLine(19,2,19,6,p);c.drawLine(17,4,21,4,p);}
            else {c.drawCircle(12,12,9.3f,p);p.setStyle(Paint.Style.FILL);Path path=new Path();path.moveTo(12,6);path.lineTo(18,12);path.lineTo(12,18);path.lineTo(6,12);path.close();c.drawPath(path,p);}
            c.restore();
        }
    }
    private final class PongArt extends View {
        private final Paint p=new Paint(3);
        PongArt(){super(MainActivity.this);}
        @Override protected void onDraw(Canvas c){
            float w=getWidth(),h=getHeight();p.setShader(new LinearGradient(0,0,w,h,0xff0a192d,0xff102b48,Shader.TileMode.CLAMP));c.drawRoundRect(0,0,w,h,d(15),d(15),p);p.setShader(null);
            p.setColor(0xff2e4965);p.setStrokeWidth(d(1));p.setStyle(Paint.Style.STROKE);c.drawRoundRect(d(11),d(11),w-d(11),h-d(11),d(10),d(10),p);
            p.setPathEffect(new DashPathEffect(new float[]{d(6),d(6)},0));c.drawLine(w/2,d(11),w/2,h-d(11),p);p.setPathEffect(null);c.drawCircle(w/2,h/2,h*.2f,p);
            p.setStyle(Paint.Style.FILL);p.setColor(0x3378b9ff);c.drawCircle(w*.61f,h*.43f,d(13),p);p.setColor(0xffd5efff);c.drawCircle(w*.61f,h*.43f,d(5),p);
            p.setColor(Theme.BLUE);c.drawRoundRect(w*.12f,h*.49f,w*.12f+d(7),h*.80f,d(4),d(4),p);
            p.setColor(0xffc7e1ff);c.drawRoundRect(w*.86f,h*.19f,w*.86f+d(7),h*.50f,d(4),d(4),p);
        }
    }
}
