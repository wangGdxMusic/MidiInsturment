package kw.mulitplay.game.screen;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.nio.ByteOrder;
import java.nio.IntBuffer;

/** A cached desktop UI texture. Redraw only on input or layout changes. */
final class StudioSurface implements Disposable {
    static final Color PAPER = new Color(0xf6f7f4), INK = new Color(0x162f32),
            MUTED = new Color(0x617575), TEAL = new Color(0x08796e),
            MINT = new Color(0xdff2eb), GOLD = new Color(0xf6d89b), LINE = new Color(0xe0e7e3);
    private final BufferedImage image;
    private final Pixmap pixels;
    private final IntBuffer buffer;
    final Texture texture;
    final Graphics2D g;

    StudioSurface(int w, int h) {
        image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        pixels = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        buffer = pixels.getPixels().order(ByteOrder.BIG_ENDIAN).asIntBuffer();
        texture = new Texture(pixels);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    }

    void upload() {
        int[] data = ((DataBufferInt)image.getRaster().getDataBuffer()).getData();
        buffer.clear();
        for (int argb : data) buffer.put(Integer.rotateLeft(argb, 8));
        texture.draw(pixels, 0, 0);
    }

    void rect(int x, int y, int w, int h, int radius, Color color) {
        g.setColor(color);
        g.fillRoundRect(x, y, w, h, radius*2, radius*2);
    }

    void text(String value, int x, int baseline, int size, Color color, boolean bold, int width) {
        g.setFont(new Font("Microsoft YaHei", bold ? Font.BOLD : Font.PLAIN, size));
        g.setColor(color);
        FontMetrics metrics = g.getFontMetrics();
        if (metrics.stringWidth(value) > width) {
            int n = value.length();
            while (n > 0 && metrics.stringWidth(value.substring(0,n) + "…") > width) n--;
            value = value.substring(0,n) + "…";
        }
        g.drawString(value, x, baseline);
    }

    void play(int x, int y, Color color) {
        g.setColor(color);
        g.fillPolygon(new int[]{x-4,x-4,x+7}, new int[]{y-7,y+7,y},3);
    }

    void logo(int x, int y) {
        rect(x,y,36,36,10,TEAL);
        for (int i=0;i<4;i++) rect(x+7+i*6,y+10-(i%3)*2,4,15+(i%3)*4,2,i==2?GOLD:Color.WHITE);
    }

    void banner(int x, int y, int w, int h) {
        Graphics2D a = (Graphics2D)g.create();
        a.translate(x,y);
        a.clip(new RoundRectangle2D.Double(0,0,w,h,36,36));
        a.setPaint(new GradientPaint(0,0,new Color(0x113538),w,h,new Color(0x138576)));
        a.fillRect(0,0,w,h);
        a.setStroke(new BasicStroke(1f));
        for(int i=0;i<21;i++) {
            a.setColor(new Color(247,220,160,45+i*4));
            a.draw(new CubicCurve2D.Float(270,h+30+i*3,450,-110+i*7,540,300-i*5,800,-35+i*2));
        }
        a.setColor(GOLD);
        for (int[] dot : new int[][]{{433,54,4},{620,37,6},{535,134,3},{670,91,3},{395,118,3}}) {
            int u=dot[0],v=dot[1],r=dot[2];
            a.fillPolygon(new int[]{u-r,u-1,u,u+1,u+r,u+1,u,u-1},
                    new int[]{v,v-1,v-2*r,v-1,v,v+1,v+2*r,v+1},8);
        }
        a.translate(w-350,135);
        a.rotate(-.29);
        a.shear(-.34,0);
        a.setColor(new Color(0x112729));
        a.fillRoundRect(-12,-12,550,220,14,14);
        for(int i=0;i<14;i++){
            a.setPaint(new GradientPaint(0,0,new Color(0xcadbd3),0,95,new Color(0xfffbec)));
            a.fillRoundRect(i*40,0,38,166,6,6);
        }
        for(int i=1;i<14;i++) if(i%7!=3 && i%7!=0) {
            a.setColor(new Color(0,0,0,55));
            a.fillRoundRect(i*40-8,0,25,105,6,6);
            a.setColor(new Color(0x102428));
            a.fillRoundRect(i*40-13,0,24,100,5,5);
            a.setColor(new Color(0x294448));
            a.fillRoundRect(i*40-11,0,20,91,4,4);
        }
        a.dispose();
    }

    public void dispose() {
        g.dispose();
        pixels.dispose();
        texture.dispose();
    }
}
