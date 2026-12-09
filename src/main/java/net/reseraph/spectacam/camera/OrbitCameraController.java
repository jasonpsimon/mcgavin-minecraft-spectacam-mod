package net.reseraph.spectacam.camera;

//? if >=26 {
/*import net.minecraft.world.entity.player.Player;*/
/*import net.minecraft.world.phys.Vec3;*/
//?} else {
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
//?}

/**
 * Continuously orbits around the target player in a slow circle.
 * Radius and speed are configurable.
 */
public class OrbitCameraController {

    private float angle = 0f;      // Current orbit angle in degrees
    private float radius;
    private final float height = 3.0f;

    //? if >=26 {
    /*private Vec3 pos = Vec3.ZERO;*/
    //?} else {
    private Vec3d pos = Vec3d.ZERO;
    //?}
    private float pitch = 15f;
    private float yaw = 0f;

    public OrbitCameraController(float initialRadius) {
        this.radius = Math.max(3f, Math.min(30f, Float.isFinite(initialRadius) ? initialRadius : 8f));
    }

    /**
     * Tick the orbit — advances the angle and recomputes camera pos/rotation.
     *
     * @param target     The player being orbited.
     * @param orbitSpeed Degrees to advance per tick (from config).
     */
    //? if >=26 {
    /*public void tick(Player target, float orbitSpeed) {*/
    //?} else {
    public void tick(PlayerEntity target, float orbitSpeed) {
    //?}
        angle = (angle + orbitSpeed) % 360f;

        //? if >=26 {
        /*Vec3 center = new Vec3(target.getX(), target.getY() + target.getBbHeight() * 0.5 + 0.5, target.getZ());*/
        //?} else {
        Vec3d center = new Vec3d(target.getX(), target.getY() + target.getHeight() * 0.5 + 0.5, target.getZ());
        //?}

        double rad = Math.toRadians(angle);
        double camX = center.x + Math.sin(rad) * radius;
        double camZ = center.z + Math.cos(rad) * radius;
        double camY = center.y + height;

        //? if >=26 {
        /*pos = new Vec3(camX, camY, camZ);*/
        //?} else {
        pos = new Vec3d(camX, camY, camZ);
        //?}

        // Compute yaw/pitch so the camera always faces the target center
        double dx = center.x - camX;
        double dy = center.y - camY;
        double dz = center.z - camZ;
        double horizDist = Math.sqrt(dx * dx + dz * dz);

        yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        pitch = (float) -Math.toDegrees(Math.atan2(dy, horizDist));
    }

    public void reset() {
        angle = 0f;
    }

    public void adjustRadius(float delta) {
        radius = Math.max(3f, Math.min(30f, radius + delta));
    }

    public float getRadius() { return radius; }
    //? if >=26 {
    /*public Vec3 getPos()    { return pos; }*/
    //?} else {
    public Vec3d getPos()    { return pos; }
    //?}
    public float getPitch()  { return pitch; }
    public float getYaw()    { return yaw; }
}
