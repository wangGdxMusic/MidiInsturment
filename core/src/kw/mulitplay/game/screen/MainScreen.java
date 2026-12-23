package kw.mulitplay.game.screen;

import com.badlogic.gdx.*;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.Batch;
import kw.mulitplay.game.constant.Constant;
import kw.mulitplay.game.constant.LevelConfig;
import kw.mulitplay.game.midi.handler.MidiInstruments;

import javax.sound.midi.Instrument;
import javax.sound.midi.MidiUnavailableException;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;

import static kw.mulitplay.game.screen.StudioSurface.*;

public class MainScreen extends ScreenAdapter {
    private static final int W=1120, ROW=56, LEFT=44;
    private static final int SONGS=-2, SOUNDS=-3, SEARCH=-4, FEATURE=-5, CLEAR=-6, OPEN=-7;
    private final ArrayList<FileHandle> songs = new ArrayList<>();
    private final ArrayList<Integer> matches = new ArrayList<>();
    private FileHandle featured;
    private Instrument[] sounds;
    private boolean instruments, editing, dirty=true;
    private int offset, height, hover=-1;
    private String query="", error="";
    private StudioSurface ui;
    private float preview;
    private boolean choosing;

    private void openMidi() {
        if (choosing) return;
        choosing=true;
        java.awt.EventQueue.invokeLater(() -> {
            java.awt.FileDialog dialog=new java.awt.FileDialog((java.awt.Frame)null,"打开 MIDI 文件");
            dialog.setFile("*.mid;*.midi");
            dialog.setVisible(true);
            java.io.File[] files=dialog.getFiles();
            dialog.dispose();
            Gdx.app.postRunnable(() -> {
                choosing=false;
                if (files.length==0 || Constant.game.getScreen()!=this) return;
                FileHandle selected=new FileHandle(files[0]);
                if (!selected.extension().matches("(?i)midi?")) {
                    error="请选择 .mid 或 .midi 文件";
                    dirty=true;
                    return;
                }
                tab(false);
                playSong(selected);
            });
        });
    }

    public MainScreen() {
        FileHandle[] files=Gdx.files.internal("midi").list();
        Arrays.sort(files, Comparator.comparing(FileHandle::name, String.CASE_INSENSITIVE_ORDER));
        for (FileHandle f : files) {
            if (!f.extension().matches("(?i)midi?")) continue;
            songs.add(f);
            if (f.name().equals("Beethoven__Fur_Elise.mid")) featured=f;
        }
        if (featured==null && !songs.isEmpty()) featured=songs.get(0);
        filter();
    }

    static String title(FileHandle f) {
        String[] parts=f.nameWithoutExtension().split("__",2);
        return parts[parts.length-1].replace('_',' ');
    }

    static String author(FileHandle f) {
        String[] parts=f.nameWithoutExtension().split("__",2);
        return parts.length==2 ? parts[0].replace('_',' ') : "本地 MIDI";
    }

    private String name(int index) {
        return instruments ? sounds[index].getName().trim() : title(songs.get(index));
    }

    private String detail(int index) {
        return instruments ? "音色编号  "+(sounds[index].getPatch().getProgram()+1) : author(songs.get(index));
    }

    private void filter() {
        matches.clear();
        int count=instruments ? sounds.length : songs.size();
        for(int i=0;i<count;i++)
            if ((name(i)+" "+detail(i)).toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))) matches.add(i);
        offset=0;
        dirty=true;
    }

    private void tab(boolean sound) {
        error="";
        if(sound && sounds==null) {
            try {
                sounds=MidiInstruments.getInstruments();
            } catch (MidiUnavailableException ex) {
                error="无法打开系统 MIDI 合成器";
                dirty=true;
                return;
            }
        }
        instruments=sound;
        editing=false;
        query="";
        filter();
    }

    private boolean banner() { return !instruments && featured!=null && height>=620 && query.isEmpty(); }
    private int heading() { return banner()?286:90; }
    private int top() { return heading()+94; }
    private int visible() { return Math.max(1,(height-top()-12)/ROW); }
    private int maxOffset() { return Math.max(0,matches.size()-visible()); }

    private int hit(int x,int y) {
        if(y<70) {
            if(x>=680 && x<824) return OPEN;
            if(x>=220 && x<320) return SONGS;
            if((x>=320 && x<420)||x>=840) return SOUNDS;
        }
        if(banner() && x>=LEFT && x<W-LEFT && y>=92 && y<264) return FEATURE;
        if(x>=766 && x<=1076 && y>=heading() && y<heading()+42)
            return x>1034 && !query.isEmpty()?CLEAR:SEARCH;
        int i=offset+(y-top())/ROW;
        if(y>=top() && y<height && x>=LEFT && x<W-LEFT && i<matches.size()) return matches.get(i);
        return -1;
    }

    private void playSong(FileHandle f) {
        LevelConfig.fileHandle=f;
        Constant.game.setScreen(new DIMIDemoScreen(this));
    }

    private void click(int target) {
        editing=target==SEARCH || target==CLEAR;
        dirty=true;
        if(target==OPEN) openMidi();
        else if(target==SONGS || target==SOUNDS) tab(target==SOUNDS);
        else if(target==CLEAR) { query=""; filter(); }
        else if(target==FEATURE) playSong(featured);
        else if(target>=0) {
            if(!instruments) playSong(songs.get(target));
            else {
                MidiInstruments.silence();
                MidiInstruments.selectInstrument(sounds[target]);
                MidiInstruments.noteOn(39);
                preview=.65f;
            }
        }
    }

    private int target(int x,int y) {
        return hit(x*W/Math.max(1,Gdx.graphics.getWidth()), y*height/Math.max(1,Gdx.graphics.getHeight()));
    }

    @Override public void show() {
        resize(Gdx.graphics.getWidth(),Gdx.graphics.getHeight());
        Gdx.input.setInputProcessor(new InputAdapter(){
            public boolean touchDown(int x,int y,int pointer,int button) {
                if(button==Input.Buttons.LEFT) click(target(x,y));
                return true;
            }
            public boolean scrolled(int amount) {
                offset=Math.max(0,Math.min(maxOffset(),offset+amount*3));
                dirty=true;
                return true;
            }
            public boolean keyDown(int key) {
                if(key==Input.Keys.ESCAPE) {
                    if(editing || !query.isEmpty()) { editing=false; query=""; filter(); }
                    else if(instruments) tab(false);
                } else if(key==Input.Keys.ENTER && editing && !matches.isEmpty()) click(matches.get(offset));
                else if(key==Input.Keys.BACKSPACE && editing && !query.isEmpty()) {
                    query=query.substring(0,query.length()-1);
                    filter();
                } else if(key==Input.Keys.DOWN || key==Input.Keys.UP) scrolled(key==Input.Keys.DOWN?1:-1);
                return true;
            }
            public boolean keyTyped(char c) {
                if(editing && !Character.isISOControl(c) && query.length()<36) { query+=c; filter(); }
                return true;
            }
        });
    }

    @Override public void resize(int width,int h) {
        if(width<=0 || h<=0) return;
        height=Math.max(480,Math.min(1600,W*h/width));
        if(ui!=null) ui.dispose();
        ui=new StudioSurface(W,height);
        offset=Math.min(offset,maxOffset());
        dirty=true;
    }

    @Override public void render(float delta) {
        if(preview>0 && (preview-=delta)<=0) MidiInstruments.silence();
        int current=target(Gdx.input.getX(),Gdx.input.getY());
        if(current!=hover) { hover=current; dirty=true; }
        if(dirty) { paint(); ui.upload(); dirty=false; }
        Batch batch=Constant.batch;
        batch.setProjectionMatrix(Constant.viewport.getCamera().combined);
        batch.begin();
        batch.draw(ui.texture,0,0,Constant.width,Constant.height);
        batch.end();
    }

    private void paint() {
        ui.rect(0,0,W,height,0,PAPER);
        ui.rect(0,0,W,69,0,Color.WHITE);
        ui.rect(0,69,W,1,0,LINE);
        ui.logo(44,17);
        ui.text("听谱  MIDI",92,43,21,INK,true,140);
        ui.text("曲库",249,42,17,!instruments||hover==SONGS?TEAL:MUTED,true,70);
        ui.text("乐器",349,42,17,instruments||hover==SOUNDS?TEAL:MUTED,true,70);
        ui.rect(instruments?348:248,66,37,3,1,TEAL);
        ui.rect(680,16,144,38,19,hover==OPEN?INK:TEAL);
        ui.text("＋  打开 MIDI",699,41,15,Color.WHITE,true,120);
        ui.rect(840,16,236,38,19,hover==SOUNDS?MINT:PAPER);
        ui.text("音色",858,40,13,MUTED,false,45);
        ui.text(Constant.instrument==null?"默认钢琴":Constant.instrument.getName().trim(),902,41,15,INK,true,141);
        Graphics2D g=ui.g;
        g.setColor(TEAL);
        g.drawLine(1050,33,1055,38);
        g.drawLine(1055,38,1060,33);
        if(banner()) {
            ui.banner(44,92,1032,172);
            ui.text("精 选 曲 目    /    "+author(featured),75,129,14,GOLD,true,350);
            ui.text(title(featured),73,178,36,Color.WHITE,true,360);
            ui.rect(75,199,130,40,20,hover==FEATURE?Color.WHITE:GOLD);
            ui.play(99,219,INK);
            ui.text("立即播放",116,225,15,INK,true,82);
        }
        int y=heading();
        ui.text(instruments?"选择乐器":"全部曲目",44,y+29,23,INK,true,110);
        ui.text(matches.size()+(instruments?" 种音色  ·  点击试听并选用":" 首"),160,y+28,14,MUTED,false,230);
        ui.text(error,390,y+28,15,new Color(0xab4330),false,360);
        ui.rect(766,y,310,42,21,editing?TEAL:LINE);
        ui.rect(767,y+1,308,40,20,Color.WHITE);
        g.setColor(MUTED);
        g.drawOval(784,y+13,13,13);
        g.drawLine(796,y+25,801,y+30);
        ui.text(query.isEmpty()&&!editing?(instruments?"搜索乐器名称":"搜索曲名或作曲家"):query+(editing?"|":""),
                814,y+27,15,query.isEmpty()?MUTED:INK,false,219);
        if(!query.isEmpty()) ui.text("×",1046,y+28,19,MUTED,false,24);
        ui.text("#",67,y+78,14,MUTED,false,30);
        ui.text(instruments?"乐器名称":"曲名",126,y+78,14,MUTED,false,100);
        ui.text(instruments?"MIDI":"作曲家",708,y+78,14,MUTED,false,100);
        ui.text(instruments?"试听":"播放",1008,y+78,14,MUTED,false,56);
        if(matches.isEmpty()) ui.text("没有找到匹配项",470,top()+60,18,MUTED,false,220);
        for(int i=offset;i<matches.size() && top()+(i-offset)*ROW<height;i++) {
            drawRow(matches.get(i),i,top()+(i-offset)*ROW);
        }
        if(maxOffset()>0) {
            int track=height-top()-10, thumb=Math.max(28,track*visible()/matches.size());
            ui.rect(1090,top()+offset*(track-thumb)/maxOffset(),5,thumb,3,new Color(0xb8cbc5));
        }
    }

    private void drawRow(int index,int pos,int y) {
        boolean selected=instruments && sounds[index]==Constant.instrument;
        boolean active=hover==index || selected;
        ui.rect(44,y,1032,ROW,0,active?MINT:Color.WHITE);
        ui.rect(60,y+ROW-1,998,1,0,LINE);
        ui.text(pos<9?"0"+(pos+1):String.valueOf(pos+1),65,y+34,14,MUTED,false,48);
        ui.text(name(index),126,y+34,17,active?TEAL:INK,true,548);
        ui.text(detail(index),708,y+34,15,MUTED,false,220);
        if(selected) ui.text("已选用",937,y+33,14,TEAL,true,60);
        ui.rect(1007,y+12,32,32,16,active?TEAL:MINT);
        ui.play(1023,y+28,active?Color.WHITE:TEAL);
    }

    @Override public void hide() {
        if(preview>0) MidiInstruments.silence();
        preview=0;
        dispose();
    }

    @Override public void dispose() {
        if(ui!=null) ui.dispose();
        ui=null;
    }
}
