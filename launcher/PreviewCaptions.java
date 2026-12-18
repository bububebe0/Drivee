package local.sever.rio;

public final class PreviewCaptions {
 private final Transitions.Captions state=new Transitions.Captions();
 private final Track first=new Track("Bluetooth","Ночной маршрут",null,"Полярный свет",null,null);
 private final Track second=new Track("Bluetooth","За горизонтом",null,"Ветер севера",null,null);
 public int time;
 public void step(int ms){
  time=ms;
  state.set(ms>=1200&&ms<3700?second:first,ms);
 }
 public void scene(int ms){
  time=ms;state.set(ms>=1850&&ms<11200?second:first,ms);
 }
 public String heading(){return state.visible(time).heading();}
 public String detail(){return state.visible(time).detail();}
 public float alpha(){return state.opacity(time);}
 public float dy(){return state.offset(time);}
}
