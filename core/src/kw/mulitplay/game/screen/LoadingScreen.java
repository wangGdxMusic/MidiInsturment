package kw.mulitplay.game.screen;

import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.kw.gdx.asset.Asset;
import kw.mulitplay.game.AssetLoadFile;
import kw.mulitplay.game.constant.Constant;

public class LoadingScreen extends ScreenAdapter {
    private StudioSurface splash;

    @Override public void show() {
        splash=new StudioSurface(360,112);
        splash.rect(0,0,360,112,0,StudioSurface.INK);
        splash.logo(90,20);
        splash.text("听谱  MIDI",142,48,24,StudioSurface.PAPER,true,200);
        splash.text("正在加载钢琴音色…",108,87,15,StudioSurface.MINT,false,220);
        splash.upload();
        Asset.getAsset(); // Initializes the shared asset manager.
        AssetLoadFile.loadSound();
        AssetLoadFile.loadFile();
    }

    @Override public void render(float delta) {
        Batch batch=Constant.batch;
        batch.setProjectionMatrix(Constant.viewport.getCamera().combined);
        batch.begin();
        batch.draw(splash.texture,0,0,Constant.width,Constant.height,0,0,1,1,false,false);
        batch.draw(splash.texture,(Constant.width-504)/2,(Constant.height-157)/2,504,157);
        batch.end();
        if (Asset.assetManager.update()) Constant.game.setScreen(new MainScreen());
    }

    @Override public void hide() { splash.dispose(); }
}
