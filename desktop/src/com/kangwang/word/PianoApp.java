package com.kangwang.word;

import java.nio.channels.Channel;
import java.util.ArrayList;
import java.util.List;

import javax.sound.midi.Instrument;
import javax.sound.midi.MidiChannel;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Sequence;
import javax.sound.midi.Sequencer;
import javax.sound.midi.Soundbank;
import javax.sound.midi.Synthesizer;

public class PianoApp {
    private List<Key> whiteKeys = new ArrayList();
    private static ChannelData cc;
    private static Synthesizer synthesizer;
    private static Instrument instruments[];
    private static ChannelData channels[];

    public static void main(String[] args) {
        try {
            if (synthesizer == null) {
                if ((synthesizer = MidiSystem.getSynthesizer()) == null) {
                    System.out.println("getSynthesizer() failed!");
                    return;
                }
            }
            synthesizer.open();
        } catch (Exception ex) { ex.printStackTrace(); return; }


        Soundbank sb = synthesizer.getDefaultSoundbank();
        if (sb != null) {
            instruments = sb.getInstruments();
            synthesizer.loadInstrument(instruments[0]);
        }
        MidiChannel midiChannels[] = synthesizer.getChannels();
        channels = new ChannelData[midiChannels.length];
        for (int i = 0; i < channels.length; i++) {
            channels[i] = new ChannelData(midiChannels[i], i);
        }
        cc = channels[0];

        PianoApp app = new PianoApp();
        app.data();
        Key lastkey = null;
        for (Key whiteKey : app.whiteKeys) {
            if (lastkey!=null) {
                lastkey.off();
            }
            whiteKey.on();
            lastkey = whiteKey;
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public void data(){
        for (int i = 0; i < 150; i++) {
            whiteKeys.add(new Key(i));
        }
    }

    final int OFF = 0;
    final int ON = 1;
    class Key {
        int noteState = OFF;
        int kNum;
        public Key(int num) {
            kNum = num;
        }

        public boolean isNoteOn() {
            return noteState == ON;
        }

        public void on() {
            setNoteState(ON);
            System.out.println("touch down "+kNum);
            cc.channel.noteOn(kNum, cc.velocity);
        }

        public void off() {
            setNoteState(OFF);
            cc.channel.noteOff(kNum, cc.velocity);
        }
        public void setNoteState(int state) {
            noteState = state;
        }
    }

    static class ChannelData {
        MidiChannel channel;
        int velocity;
        int num;

        public ChannelData(MidiChannel channel, int num) {
            this.channel = channel;
            this.num = num;
            velocity = 64;
        }
    }
}
