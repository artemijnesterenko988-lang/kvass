package gg.kvas.client.gui;

public final class Anim {
    private long last = System.nanoTime();
    private float dt;
    public void tick() {
        long now = System.nanoTime();
        dt = Math.min(0.05f, (now - last) / 1_000_000_000f);
        last = now;
    }
    public float dt() { return dt; }
    public static float approach(float current, float target, float speed, float dt) {
        return current + (target - current) * (1f - (float)Math.exp(-speed * dt));
    }
}