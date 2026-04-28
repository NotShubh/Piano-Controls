package com.example.pianocontrols;

/**
 * Movement command produced from detected pitch.
 */
public record PianoCommand(boolean forward, boolean backward, boolean left, boolean right, boolean jump) {
    public static final PianoCommand IDLE = new PianoCommand(false, false, false, false, false);

    public static PianoCommand fromFrequency(double frequencyHz) {
        if (frequencyHz <= 0.0) {
            return IDLE;
        }

        if (frequencyHz < 120.0) {
            return new PianoCommand(false, true, false, false, false); // A2-ish = backward
        }
        if (frequencyHz < 220.0) {
            return new PianoCommand(true, false, false, false, false); // A3-ish = forward
        }
        if (frequencyHz < 330.0) {
            return new PianoCommand(false, false, true, false, false); // E4-ish = left
        }
        if (frequencyHz < 500.0) {
            return new PianoCommand(false, false, false, true, false); // B4-ish = right
        }
        return new PianoCommand(false, false, false, false, true); // high notes jump
    }
}
