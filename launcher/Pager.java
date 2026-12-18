package local.sever.rio;

import android.animation.*;
import android.graphics.Color;
import android.graphics.drawable.*;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;
import java.util.ArrayList;
import java.util.concurrent.*;

final class Pager extends FrameLayout {
 private final Dashboard host;
 private final View home;
 private final LinearLayout sheet,header;
 private final TextView label,empty;
 private final HomeButton back;
 private static final String ORDER="apps.order";
 private ArrayList<Dashboard.Entry> deferred;
 private final SortGrid grid;
 private final Apps adapter=new Apps();
 private final ExecutorService loader=Executors.newSingleThreadExecutor();
 private volatile int generation;
 private int iconSize,textSize,gap;
 private float position;
 private boolean apps,dragging,blocked,prepared;
 private final int slop;
 private float x,y;
 private long down;
 private int axis;
 private ValueAnimator settle;

 Pager(Dashboard activity,View panel){
  super(activity);
  host=activity;
  home=panel;
  slop=ViewConfiguration.get(activity).getScaledTouchSlop();
  sheet=new LinearLayout(activity);
  sheet.setOrientation(LinearLayout.VERTICAL);
  header=new LinearLayout(activity);
  header.setGravity(Gravity.CENTER_VERTICAL);
  label=text("Все приложения",Gravity.CENTER_VERTICAL);
  label.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
  back=new HomeButton(activity);
  back.setOnClickListener(v->show(false));
  back.setFocusable(true);
  header.addView(label,new LinearLayout.LayoutParams(0,-1,1));
  header.addView(back,new LinearLayout.LayoutParams(-2,-1));
  sheet.addView(header,new LinearLayout.LayoutParams(-1,-2));
  grid=new SortGrid(activity);
  grid.setNumColumns(6);
  grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
  grid.setGravity(Gravity.CENTER);
  grid.setVerticalScrollBarEnabled(true);
  grid.setDrawSelectorOnTop(true);
  grid.setAdapter(adapter);
  grid.setOnItemClickListener((parent,view,index,id)->{
   if(index>=0&&index<adapter.getCount())host.launch(adapter.getItem(index).cn,false);
  });
  empty=text("Загрузка приложений…",Gravity.CENTER);
  sheet.addView(grid,new LinearLayout.LayoutParams(-1,0,1));
  sheet.addView(empty,new LinearLayout.LayoutParams(-1,0,1));
  grid.setEmptyView(empty);
  addView(sheet,new FrameLayout.LayoutParams(-1,-1));
  addView(home,new FrameLayout.LayoutParams(-1,-1));
  move(0);
 }
 private static final class HomeButton extends Button {
  private final android.graphics.Paint brush=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
  private final android.graphics.Path house=new android.graphics.Path();
  private boolean warm,down;
  HomeButton(Dashboard context){
   super(context,null,0);
   setText("На главную");setAllCaps(false);setSingleLine();setGravity(Gravity.CENTER);
   setIncludeFontPadding(false);setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
   setMinWidth(0);setMinHeight(0);setFocusable(true);
   house.moveTo(20,33);house.lineTo(34,21);house.lineTo(48,33);
   house.lineTo(46,35);house.lineTo(46,45);house.quadTo(46,48,43,48);
   house.lineTo(37,48);house.lineTo(37,38);house.lineTo(31,38);
   house.lineTo(31,48);house.lineTo(25,48);house.quadTo(22,48,22,45);
   house.lineTo(22,35);house.close();
   tint(context.red());
  }
  void tint(boolean red){
   warm=red;
   GradientDrawable pill=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
      red?new int[]{0xffffa096,0xffff7469}:new int[]{0xffa0f4e3,0xff60dac7});
   pill.setCornerRadius(1000);
   setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x55ffffff),pill,null));
   setTextColor(red?0xff2a1118:0xff09262b);invalidate();
  }
  void size(float s){
   getLayoutParams().width=Math.round(248*s);
   setTextSize(TypedValue.COMPLEX_UNIT_PX,25*s);
   setPadding(Math.round(9*s),0,Math.round(13*s),0);
   setCompoundDrawablePadding(Math.round(7*s));
   int side=Math.round(58*s);
   badge.setBounds(0,0,side,side);setCompoundDrawables(badge,null,null,null);
  }
  private final android.graphics.drawable.Drawable badge=new android.graphics.drawable.Drawable(){
   @Override public void draw(android.graphics.Canvas c){
   android.graphics.Rect r=getBounds();
   c.save();c.translate(r.left,r.top);c.scale(r.width()/69f,r.height()/69f);
   brush.setColor(warm?0xff30161b:0xff0a2b31);c.drawCircle(34,34.5f,25,brush);
   brush.setColor(warm?0xffffa096:0xffa0f4e3);c.drawPath(house,brush);
   c.restore();
   }
   public void setAlpha(int alpha){brush.setAlpha(alpha);}
   public void setColorFilter(android.graphics.ColorFilter f){brush.setColorFilter(f);}
   public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}
  };
  @Override protected void drawableStateChanged(){
   super.drawableStateChanged();
   if(down==isPressed())return;
   down=isPressed();
   float scale=down?.95f:1;
   animate().scaleX(scale).scaleY(scale).setDuration(down?80:145)
     .setInterpolator(new DecelerateInterpolator()).start();
  }
 }
 private TextView text(String title,int gravity){
  TextView v=new TextView(host);
  v.setText(title);v.setTextColor(0xfff2f7fa);v.setGravity(gravity);
  v.setEllipsize(TextUtils.TruncateAt.END);v.setSingleLine();
  return v;
 }
 private GradientDrawable rounded(int color){
  GradientDrawable d=new GradientDrawable();
  d.setColor(color);d.setCornerRadius(gap*1.35f);return d;
 }
 @Override protected void onMeasure(int ws,int hs){
  int w=MeasureSpec.getSize(ws),h=MeasureSpec.getSize(hs);
  if(w!=getMeasuredWidth()||h!=getMeasuredHeight()){
   float s=Math.min(w/1280f,h/660f);
   iconSize=Math.max(1,Math.round(76*s));textSize=Math.max(1,Math.round(22*s));gap=Math.max(1,Math.round(14*s));
   sheet.setPadding(2*gap,gap,2*gap,0);
   header.getLayoutParams().height=Math.round(76*s);
   header.setPadding(gap,0,0,gap/2);
   label.setTextSize(TypedValue.COMPLEX_UNIT_PX,34*s);
   back.size(s);
   empty.setTextSize(TypedValue.COMPLEX_UNIT_PX,25*s);
   grid.setHorizontalSpacing(gap);grid.setVerticalSpacing(gap);
   grid.setSelector(rounded(0x33ffffff));
   grid.setPadding(0,gap/2,0,gap);
   adapter.notifyDataSetChanged();
  }
  super.onMeasure(ws,hs);
 }
 @Override protected void onSizeChanged(int w,int h,int oldW,int oldH){
  super.onSizeChanged(w,h,oldW,oldH);move(position);
 }
 private void move(float fraction){
  position=Math.min(1,Math.max(0,fraction));
  sheet.setTranslationX((1-position)*getWidth());
  home.setTranslationX(-position*getWidth());
  sheet.setVisibility(position==0?INVISIBLE:VISIBLE);
  home.setVisibility(position==1?INVISIBLE:VISIBLE);
 }
 private void prepare(){
  boolean red=host.red();
  sheet.setBackgroundColor(red?0xff100f15:0xff091119);
  back.tint(red);
  grid.setSelection(0);
  refresh();
 }
 void refresh(){
  deferred=null;
  final int ticket=++generation;
  if(adapter.getCount()==0)empty.setText("Загрузка приложений…");
  loader.execute(()->{
   ArrayList<Dashboard.Entry> list=host.entries(-1);
   post(()->{
    if(ticket!=generation)return;
    if(grid.sorting())deferred=list;
    else applyList(list);
   });
  });
 }
 private void applyList(ArrayList<Dashboard.Entry> list){
  deferred=null;
  AppOrder.restore(list,host.prefs.getString(ORDER,""));
  adapter.list=list;
  empty.setText("Список приложений недоступен");
  adapter.notifyDataSetChanged();
 }
 void pause(){grid.finishSort(false);}
 void resume(){if(apps)refresh();}
 void destroy(){
  pause();generation++;loader.shutdownNow();
  if(settle!=null)settle.cancel();
 }
 boolean back(){
  if(grid.sorting()){pause();return true;}
  if(!apps&&position==0&&!dragging)return false;
  dragging=false;axis=-1;show(false);return true;
 }
 void show(boolean target){
  if(settle!=null)settle.cancel();
  if(target&&position==0)prepare();
  apps=target;
  float end=target?1:0;
  if(position==end)return;
  settle=ValueAnimator.ofFloat(position,end);
  settle.setDuration(110+Math.round(155*Math.abs(end-position)));
  settle.setInterpolator(new DecelerateInterpolator());
  settle.addUpdateListener(a->move((Float)a.getAnimatedValue()));
  settle.start();
 }
 @Override public boolean onInterceptTouchEvent(MotionEvent e){
  if(grid.sorting())return false;
  switch(e.getActionMasked()){
   case MotionEvent.ACTION_DOWN:
    x=e.getX();y=e.getY();down=e.getEventTime();axis=0;dragging=false;prepared=false;
    blocked=settle!=null&&settle.isRunning();
    return blocked;
   case MotionEvent.ACTION_POINTER_DOWN:axis=-1;break;
   case MotionEvent.ACTION_MOVE:return drag(e);
  }
  return false;
 }
 private boolean drag(MotionEvent e){
  float dx=e.getX()-x;
  if(axis==0)axis=Transitions.axis(dx,e.getY()-y,slop);
  if(axis!=1||getWidth()<=0)return false;
  if(!dragging){
   dragging=true;
   getParent().requestDisallowInterceptTouchEvent(true);
  }
  if(!apps&&dx<0&&!prepared){prepare();prepared=true;}
  move((apps?1:0)-dx/getWidth());
  return true;
 }
 @Override public boolean onTouchEvent(MotionEvent e){
  if(blocked)return true;
  switch(e.getActionMasked()){
   case MotionEvent.ACTION_MOVE:drag(e);break;
   case MotionEvent.ACTION_UP:
   case MotionEvent.ACTION_CANCEL:
   case MotionEvent.ACTION_POINTER_DOWN:
    if(dragging){
     boolean flip=e.getActionMasked()==MotionEvent.ACTION_UP&&
       Transitions.switchPage(apps,e.getX()-x,getWidth(),e.getEventTime()-down,slop);
     dragging=false;show(flip?!apps:apps);
    }
    axis=-1;break;
  }
  return true;
 }

 @Override protected void dispatchDraw(android.graphics.Canvas c){
  super.dispatchDraw(c);grid.overlay(c);
 }
 private final class SortGrid extends GridView {
  private final android.graphics.Paint ink=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG|android.graphics.Paint.FILTER_BITMAP_FLAG);
  private android.graphics.Bitmap ghost;
  private int source=-1,destination=-1;
  private float fingerX,fingerY,startX,startY;
  private boolean moved,cancelClick;
  private long lastFrame;
  SortGrid(Dashboard context){
   super(context);
   setOnItemLongClickListener((parent,child,index,id)->begin(child,index));
  }
  boolean sorting(){return source>=0;}
  private boolean begin(View child,int index){
   if(!apps||position<1||sorting()||index<0||index>=adapter.getCount()||
     child.getTag()!=adapter.getItem(index)||child.getWidth()==0||child.getHeight()==0)return false;
   source=destination=index;cancelClick=true;moved=false;
   requestDisallowInterceptTouchEvent(true);
   setPressed(false);child.setPressed(false);
   ghost=android.graphics.Bitmap.createBitmap(child.getWidth(),child.getHeight(),android.graphics.Bitmap.Config.ARGB_8888);
   child.draw(new android.graphics.Canvas(ghost));
   label.setText("←  К левому краю, чтобы добавить на главную");
   Pager.this.invalidate();
   invalidate();return true;
  }
  @Override public boolean dispatchTouchEvent(MotionEvent e){
   int action=e.getActionMasked();
   if(!sorting()){
    if(action==MotionEvent.ACTION_DOWN){
     startX=fingerX=e.getX();startY=fingerY=e.getY();
    }
    return super.dispatchTouchEvent(e);
   }
   // End the normal GridView press, keeping the rest of the gesture local.
   if(cancelClick){
    cancelClick=false;
    MotionEvent cancel=MotionEvent.obtain(e);
    cancel.setAction(MotionEvent.ACTION_CANCEL);
    super.dispatchTouchEvent(cancel);cancel.recycle();
    requestDisallowInterceptTouchEvent(true);
   }
   if(action==MotionEvent.ACTION_CANCEL||action==MotionEvent.ACTION_POINTER_DOWN||e.getPointerCount()!=1){
    finishSort(false);return true;
   }
   fingerX=e.getX();fingerY=e.getY();
   if(!moved&&Math.max(Math.abs(fingerX-startX),Math.abs(fingerY-startY))>slop){
    moved=true;lastFrame=android.os.SystemClock.uptimeMillis();postOnAnimation(scrollEdge);
   }
   if(moved)updateDrag();
   if(action==MotionEvent.ACTION_UP)finishSort(moved);
   return true;
  }
  private boolean atDock,waiting;
  private int slot=-1;
  private float pageX(){return getLeft()+fingerX;}
  private float pageY(){return getTop()+fingerY;}
  private boolean overEdge(){
   return Dock.atEdge(pageX(),pageY(),Pager.this.getWidth(),Pager.this.getHeight());
  }
  private int slotHere(){
   Dashboard.Panel p=host.panel;
   return Dock.slotAt(pageX(),pageY(),p.sx,p.sy,p.dy);
  }
  private final Runnable revealHome=()->{
   waiting=false;
   if(!sorting()||!moved||!overEdge()||atDock)return;
   atDock=true;destination=-1;slot=slotHere();
   removeCallbacks(this.scrollEdge);
   // Leave the grid in place as the touch target for this entire gesture.
   home.setVisibility(VISIBLE);
   home.animate().translationX(0).setDuration(185).setInterpolator(new DecelerateInterpolator()).start();
   performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
   Pager.this.invalidate();
  };
  private void updateDrag(){
   if(atDock){
    slot=slotHere();Pager.this.invalidate();return;
   }
   if(overEdge()!=waiting){
    waiting=!waiting;
    if(waiting)postDelayed(revealHome,Dock.HOLD);else removeCallbacks(revealHome);
    Pager.this.invalidate();
   }
   if(waiting){destination=-1;invalidate();}else locate();
  }
  private void overlay(android.graphics.Canvas c){
   if(!sorting()||ghost==null)return;
   final int accent=host.red()?0xffff857b:0xff76e6d3;
   ink.setStyle(android.graphics.Paint.Style.FILL);
   if(!atDock){
    ink.setColor(accent);ink.setAlpha(waiting?255:145);
    c.drawRoundRect(0,getTop(),waiting?gap:gap*.48f,Pager.this.getHeight()-gap,gap/3f,gap/3f,ink);
    return;
   }
   Dashboard.Panel p=host.panel;
   c.save();c.translate(p.getTranslationX(),p.dy);c.scale(p.sx,p.sy);
   ink.setColor(0x9a080b11);c.drawRect(0,0,1280,494,ink);
   ink.setColor(host.red()?0xff211f27:0xff15232e);
   c.drawRoundRect(150,191,1130,318,30,30,ink);
   ink.setTextAlign(android.graphics.Paint.Align.CENTER);
   ink.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);ink.setTextSize(34);
   ink.setColor(0xfff2f7fa);c.drawText("Отпустите на одной из пяти кнопок",640,244,ink);
   ink.setTypeface(android.graphics.Typeface.DEFAULT);ink.setTextSize(23);
   ink.setColor(0xffc7d8e1);c.drawText("Чтобы отменить, отпустите выше нижнего ряда",640,284,ink);
   ink.setStyle(android.graphics.Paint.Style.STROKE);
   for(int i=0;i<Dock.COUNT;i++){
    int x=Dock.left(i);
    ink.setColor(accent);ink.setAlpha(slot==i?255:120);
    ink.setStrokeWidth(slot==i?6:2);
    c.drawRoundRect(x,Dock.TOP,x+Dock.WIDTH,Dock.TOP+Dock.HEIGHT,22,22,ink);
   }
   c.restore();
   float w=ghost.getWidth(),h=ghost.getHeight();
   c.save();
   c.translate(Math.max(.4f*w,Math.min(Pager.this.getWidth()-.4f*w,pageX())),
     Math.max(.4f*h,pageY()-.82f*h));
   c.scale(.75f,.75f);
   ink.setStyle(android.graphics.Paint.Style.FILL);ink.setColor(0xffffffff);
   c.drawBitmap(ghost,-w/2,-h/2,ink);
   ink.setStyle(android.graphics.Paint.Style.STROKE);ink.setColor(accent);ink.setStrokeWidth(3);
   c.drawRoundRect(-w/2,-h/2,w/2,h/2,gap*1.35f,gap*1.35f,ink);
   c.restore();
  }
  private void locate(){
   View first=getChildAt(0);
   if(first==null||fingerY<0||fingerY>=getHeight()||fingerX<0||fingerX>=getWidth())destination=-1;
   else {
    int cols=Math.max(1,getNumColumns());
    destination=AppOrder.target(getFirstVisiblePosition(),adapter.getCount(),cols,
      (getChildCount()+cols-1)/cols,first.getWidth()+gap,first.getHeight()+gap,
      fingerX-first.getLeft()+gap/2f,fingerY-first.getTop()+gap/2f);
   }
   invalidate();
  }
  private final Runnable scrollEdge=new Runnable(){
   public void run(){
    if(!sorting()||!moved||atDock)return;
    long now=android.os.SystemClock.uptimeMillis();
    float speed=AppOrder.scroll(fingerY,getHeight(),iconSize);
    if(!waiting&&speed!=0&&canScrollVertically(speed<0?-1:1)){
     int pixels=Math.round(speed*getHeight()*Math.min(40,now-lastFrame)/800f);
     scrollListBy(pixels);locate();
    }
    lastFrame=now;postOnAnimation(this);
   }
  };
  void finishSort(boolean commit){
   if(!sorting())return;
   removeCallbacks(scrollEdge);requestDisallowInterceptTouchEvent(false);
   removeCallbacks(revealHome);waiting=false;
   int from=source,to=destination;
   boolean onHome=atDock;
   int selected=Dock.drop(commit&&Math.abs(home.getTranslationX())<1,onHome,slot);
   atDock=false;slot=-1;
   source=destination=-1;ghost=null;label.setText("Все приложения");
   Pager.this.invalidate();
   if(onHome){
    home.animate().cancel();
    if(selected>=0)host.panel.pin(selected,adapter.getItem(from));
    apps=selected<0;
    move(apps?1:0);
   }else if(commit&&AppOrder.move(adapter.list,from,to)){
    host.prefs.edit().putString(ORDER,AppOrder.encode(adapter.list)).apply();
    adapter.notifyDataSetChanged();
   }
   invalidate();
   if(deferred!=null)applyList(deferred);
  }
  @Override protected void dispatchDraw(android.graphics.Canvas c){
   super.dispatchDraw(c);
   if(!sorting()||ghost==null||atDock)return;
   int accent=host.red()?0xffff857b:0xff76e6d3;
   View original=getChildAt(source-getFirstVisiblePosition());
   ink.setStyle(android.graphics.Paint.Style.FILL);ink.setColor(0xbb101018);
   if(original!=null)c.drawRoundRect(original.getLeft(),original.getTop(),original.getRight(),original.getBottom(),gap,gap,ink);
   View target=getChildAt(destination-getFirstVisiblePosition());
   if(target!=null){
    ink.setStyle(android.graphics.Paint.Style.STROKE);ink.setStrokeWidth(Math.max(2,gap*.3f));ink.setColor(accent);
    c.drawRoundRect(target.getLeft()+2,target.getTop()+2,target.getRight()-2,target.getBottom()-2,gap,gap,ink);
   }
   float w=ghost.getWidth(),h=ghost.getHeight();
   float cx=Math.max(.4f*w,Math.min(getWidth()-.4f*w,fingerX));
   float cy=Math.max(.4f*h,Math.min(getHeight()-.4f*h,fingerY-gap*2));
   c.save();c.translate(cx,cy);c.scale(.79f,.79f);
   ink.setStyle(android.graphics.Paint.Style.FILL);ink.setColor(0x66000000);
   c.drawRoundRect(-w/2-5,-h/2-2,w/2+5,h/2+10,gap*1.6f,gap*1.6f,ink);
   ink.setColor(0xedffffff);c.drawBitmap(ghost,-w/2,-h/2,ink);
   ink.setStyle(android.graphics.Paint.Style.STROKE);ink.setColor(accent);ink.setStrokeWidth(3);
   c.drawRoundRect(-w/2,-h/2,w/2,h/2,gap*1.35f,gap*1.35f,ink);
   c.restore();
  }
 }

 private final class Apps extends BaseAdapter {
  ArrayList<Dashboard.Entry> list=new ArrayList<>();
  public int getCount(){return list.size();}
  public Dashboard.Entry getItem(int i){return list.get(i);}
  public long getItemId(int i){return i;}
  public View getView(int i,View recycled,ViewGroup parent){
   Dashboard.Entry item=getItem(i);
   TextView v=recycled instanceof TextView?(TextView)recycled:text("",Gravity.CENTER);
   v.setTag(item);v.setText(item.title);
   v.setSingleLine(false);v.setLines(2);v.setEllipsize(TextUtils.TruncateAt.END);
   v.setTextSize(TypedValue.COMPLEX_UNIT_PX,textSize);
   v.setBackground(rounded(host.red()?0xff22202d:0xff152533));
   v.setPadding(gap/2,gap,gap/2,gap);v.setCompoundDrawablePadding(gap);
   icon(v,item.icon);
   if(!item.requested){
    item.requested=true;
    int ticket=generation;
    loader.execute(()->{
     if(ticket!=generation)return;
     Drawable result;
     try{result=item.info.loadIcon(host.getPackageManager());}
     catch(RuntimeException ignored){result=host.getPackageManager().getDefaultActivityIcon();}
     final Drawable image=result;
     Pager.this.post(()->{
      if(ticket!=generation)return;
      item.icon=image;
      if(v.getTag()==item)icon(v,image);
      else notifyDataSetChanged();
     });
    });
   }
   return v;
  }
  private void icon(TextView v,Drawable d){
   if(d==null)d=new ColorDrawable(Color.TRANSPARENT);
   d.setBounds(0,0,iconSize,iconSize);
   v.setCompoundDrawables(null,d,null,null);
  }
 }
}
