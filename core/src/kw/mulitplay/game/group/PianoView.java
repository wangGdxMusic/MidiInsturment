package kw.mulitplay.game.group;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.kw.gdx.asset.Asset;

import java.util.HashMap;

import kw.mulitplay.game.AssetLoadFile;

import kw.mulitplay.game.callback.CallBack;
import kw.mulitplay.game.constant.Constant;

public class PianoView extends Group {
    private HashMap<String,PianoKey> hashMap;
    private Label touchDownKeyLeft;
    private Label touchDownKeyRight;
    private static final Color LOW = Color.valueOf("F3CE8C");
    private static final Color HIGH = Color.valueOf("67DAC3");

    public PianoView(){
        hashMap = new HashMap<>();

    }

    public void showPianoKey(){

        initLabel();
        initKeys();
        waveLine();
    }

    private void waveLine() {

    }

    private void initKeys() {
        //        88 - 36
        int[] blackKeyArr= {
                1,0,1,1,0,1,1,1,0,1,1,0,1,1,1,0,1,1,0,1,1,1,0,1,1,0,1,1,1,0,1,1,0,1,1,1,0,1,1,0,1,1,1,0,1,1,0,1,1,1
        };
//        int arr1=0;
        int blockIndex = 0;
        int keyIndex = 1;
        for (int i = 0; i < 52; i++) {
            PianoKey whitePianoKey = getPianoKey(keyIndex,1);
            whitePianoKey.setSize(30,220);
            whitePianoKey.setX(i *31);
            hashMap.put(keyIndex +"",whitePianoKey);
            keyIndex++;
            if (blockIndex>=blackKeyArr.length)continue;
            if (blackKeyArr[blockIndex++] == 0) {
                continue;
            }

            PianoKey image1 = getPianoKey(keyIndex,2);

            hashMap.put(keyIndex+"",image1);
            keyIndex++;
            image1.setY(120);
            image1.setX(i*31+15f);
            image1.setSize(26,100);
            image1.toFront();
        }
    }

    private PianoKey getPianoKey(int keyIndex,int index) {
        PianoKey pianoKey = new PianoKey(index, keyIndex);
        pianoKey.setMode(mode);
        String path = "";
        if (keyIndex <10){
            path = "0"+ keyIndex;
        }else {
            path = keyIndex +"";
        }
        pianoKey.setLabel();
        pianoKey.setPathSound(path);
        pianoKey.setMovePanelColor(keyIndex < 40 ? LOW : HIGH);
        pianoKey.addCallBack(new CallBack() {
            @Override
            public void callBack(Object o) {
                setTouchLabel((String)o);
                Label current = keyIndex < 40 ? touchDownKeyLeft : touchDownKeyRight;
                current.setText((String)o);
                current.setPosition(keyIndex < 40 ? 403 : 1208, Constant.height-210, Align.center);
            }
        }, new CallBack() {
            @Override
            public void callBack(Object o) {
                (keyIndex < 40 ? touchDownKeyLeft : touchDownKeyRight).setText("");
            }
        },new CallBack(){
            @Override
            public void callBack(Object o) {
//                line.setFft((byte[]) o);
            }
        });
        addActor(pianoKey);
        pianoKey.toBack();
        return pianoKey;
    }

    private void initLabel() {
        touchDownKeyLeft = new Label("",new Label.LabelStyle(){
            {
                font = AssetLoadFile.getBR40();
            }
        });
        addActor(touchDownKeyLeft);
        touchDownKeyLeft.setColor(LOW);
        touchDownKeyLeft.setAlignment(Align.center);
        touchDownKeyLeft.setFontScale(1.25f);
        touchDownKeyRight = new Label("",new Label.LabelStyle(){
            {
                font = AssetLoadFile.getBR40();
            }
        });
        addActor(touchDownKeyRight);
        touchDownKeyRight.setColor(HIGH);
        touchDownKeyRight.setAlignment(Align.center);
        touchDownKeyRight.setFontScale(1.25f);

    }

    private Label touLabel;
    public void setLabel(Label touLabel){
        this.touLabel = touLabel;
    }

    StringBuilder builder = new StringBuilder();
    public void setTouchLabel(String txt){
        if (touLabel==null)return;
        builder.append(txt+" ");
        touLabel.setText(builder.toString());
    }

    public HashMap<String, PianoKey> getHashMap() {
        return hashMap;
    }

    private int mode;
    public void setMode(int down) {
        this.mode = down;
    }
}
