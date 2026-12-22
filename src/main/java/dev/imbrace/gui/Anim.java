package dev.imbrace.gui;

/** Frame-rate independent exponential easing toward a target. */
public final class Anim {
    public double value;
    private long last = System.nanoTime();

    public Anim(double start) { this.value = start; }

    public double to(double target, double speed, boolean animated) {
        long now = System.nanoTime();
        double dt = Math.min(0.1, (now - last) / 1e9);
        last = now;
        if (!animated) { value = target; return value; }
        value += (target - value) * (1 - Math.exp(-speed * dt));
        if (Math.abs(target - value) < 0.0015) value = target;
        return value;
    }
}
