package kw.mulitplay.game.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.g2d.Batch;
import kw.mulitplay.game.constant.Constant;
import kw.mulitplay.game.constant.LevelConfig;
import kw.mulitplay.game.group.PianoView;
import kw.mulitplay.game.midi.handler.*;
import kw.mulitplay.game.screen.base.BaseScreen;
import kw.mulitplay.game.time.ActorTimeLine;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;

import static kw.mulitplay.game.screen.StudioSurface.*;

public class DIMIDemoScreen extends BaseScreen {
    private final ArrayList<ActorTimeLine> notes = new ArrayList<>();
    private final ArrayList<ActorTimeLine> active = new ArrayList<>();
    private final MainScreen library;
    private StudioSurface header;
    private PianoView piano;
    private int next;
    private float time, duration;
    private boolean paused;
    private String error;

    public DIMIDemoScreen() { this(new MainScreen()); }
    DIMIDemoScreen(MainScreen library) { this.library=library; }

    @Override protected void initView() {
        header=new StudioSurface(1120,88);
        piano=new PianoView();
        piano.showPianoKey();
        stage.addActor(piano);
        resize(Gdx.graphics.getWidth(),Gdx.graphics.getHeight());
        try {
            MidiInstruments.getInstruments();
            Sheet sheet=MidiUtils.getSheet(LevelConfig.fileHandle.file());
            if(sheet.getResolution()>0) {
                for(Channel track:sheet.getChannels()) {
                    for(Note note:track.getNotes()) {
                        if(note.getKey()<0 || note.getKey()>=88) continue;
                        ActorTimeLine event=new ActorTimeLine(note,piano,sheet.getResolution(),false);
                        duration=Math.max(duration,event.getEndTime());
                        notes.add(event);
                    }
                }
            }
            notes.sort(Comparator.comparingDouble(ActorTimeLine::getStartTime));
            if(duration<=0) error="没有可演奏的钢琴音符";
        } catch(Exception e) {
            Gdx.app.error("MIDI","Playback unavailable",e);
            error="无法播放，请检查 MIDI 文件和音频设备";
        }
        drawHeader();
    }

    @Override public void resize(int w,int h) {
        piano.setScale(Constant.width/1611f,1);
    }

    private void drawHeader() {
        header.rect(0,0,1120,88,0,Color.WHITE);
        header.rect(32,21,110,42,21,MINT);
        header.text("‹   曲库",54,48,18,TEAL,true,88);
        header.text(MainScreen.title(LevelConfig.fileHandle),168,37,21,INK,true,550);
        header.text(error!=null?error:MainScreen.author(LevelConfig.fileHandle)+"    /    "+Constant.instrument.getName(),
                168,63,14,MUTED,false,550);
        if(error==null) {
            header.text("空格键控制播放",810,48,14,MUTED,false,120);
            header.rect(954,21,132,42,21,TEAL);
            header.text(time>=duration?"重新播放":paused?"继续播放":"暂停播放",986,48,16,Color.WHITE,true,90);
        }
        header.rect(0,84,1120,4,0,LINE);
        header.upload();
    }

    private void toggle() {
        if(error!=null) return;
        if(time>=duration) {
            enterScreen(new DIMIDemoScreen(library));
            return;
        }
        paused=!paused;
        if(paused) MidiInstruments.silence();
        else for(ActorTimeLine n:active) MidiInstruments.noteOn(n.getNote().getKey());
        drawHeader();
    }

    @Override protected void initListener() {
        Gdx.input.setInputProcessor(new InputMultiplexer(new InputAdapter(){
            public boolean keyDown(int key) {
                if(key==Input.Keys.ESCAPE) back();
                else if(key==Input.Keys.SPACE) toggle();
                return true;
            }
            public boolean touchDown(int x,int y,int pointer,int button) {
                float scale=Gdx.graphics.getWidth()/1120f;
                if(y>88*scale) return false;
                if(x<155*scale) back();
                else if(x>=950*scale) toggle();
                return true;
            }
        },stage));
    }

    @Override protected void initData() {}
    @Override protected void back() { enterScreen(library); }

    private void advance(float delta) {
        time+=delta;
        while(next<notes.size() && notes.get(next).getStartTime()<=time) active.add(notes.get(next++));
        for(Iterator<ActorTimeLine> it=active.iterator();it.hasNext();) {
            ActorTimeLine event=it.next();
            event.act(time);
            if(event.getStatus()==2) it.remove();
        }
        if(time>=duration) {
            MidiInstruments.silence();
            drawHeader();
        }
    }

    @Override public void render(float delta) {
        if(!paused && error==null && time<duration) advance(delta);
        if(!paused) stage.act(delta);
        Batch batch=Constant.batch;
        batch.setProjectionMatrix(Constant.viewport.getCamera().combined);
        float w=Constant.width,h=Constant.height,scale=w/1120f;
        batch.begin();
        batch.setColor(.075f,.18f,.19f,1);
        batch.draw(header.texture,0,0,w,h,0,0,1,1,false,false);
        batch.setColor(.115f,.25f,.26f,1);
        for(int i=0;i<52;i+=7) batch.draw(header.texture,w*i/52,0,2,h,0,0,1,1,false,false);
        batch.setColor(1,1,1,1);
        batch.end();
        stage.draw();
        batch.begin();
        batch.draw(header.texture,0,h-88*scale,w,88*scale);
        if(duration>0) {
            batch.setColor(.05f,.52f,.44f,1);
            batch.draw(header.texture,0,h-88*scale,w*Math.min(1,time/duration),4*scale,0,0,1,1,false,false);
            batch.setColor(1,1,1,1);
        }
        batch.end();
    }

    @Override public void hide() {
        MidiInstruments.silence();
        header.dispose();
        dispose();
    }
}
