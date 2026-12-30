import app.omni.hub.games.PongEngine;
public class EngineCheck {
 public static void main(String[] args) {
  PongEngine e=new PongEngine();
  e.move(-100);if(e.userX!=PongEngine.PADDLE/2)throw new AssertionError("left clamp");
  e.move(900);if(e.userX!=PongEngine.W-PongEngine.PADDLE/2)throw new AssertionError("right clamp");
  e.serveDelay=0;e.x=e.userX;e.y=PongEngine.BOTTOM-PongEngine.R-1;e.vy=300;e.vx=0;e.step(.008f);
  if(e.vy>=0)throw new AssertionError("paddle");
  e.x=100;e.y=-8;e.vy=-250;e.step(.008f);if(e.playerScore!=1)throw new AssertionError("score");
  e.playerScore=6;e.serveDelay=0;e.y=-8;e.step(.008f);if(!e.finished||e.playerScore!=7)throw new AssertionError("win");
  e.reset();if(e.finished||e.playerScore!=0||e.cpuScore!=0)throw new AssertionError("reset");
  System.out.println("Pong engine checks passed");
 }
}
