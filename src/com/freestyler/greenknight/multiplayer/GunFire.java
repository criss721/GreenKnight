package com.freestyler.greenknight.multiplayer;

import org.andengine.entity.sprite.AnimatedSprite;
import org.andengine.entity.sprite.Sprite;
import org.andengine.extension.physics.box2d.PhysicsConnector;
import org.andengine.extension.physics.box2d.PhysicsFactory;
import org.andengine.extension.physics.box2d.util.constants.PhysicsConstants;
import org.andengine.opengl.texture.region.ITextureRegion;
import org.andengine.opengl.vbo.VertexBufferObjectManager;
import org.andengine.util.math.MathUtils;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef.BodyType;
import android.util.Log;


/**
 * @author Javad
 * Oct 25, 2016 12:41:38 AM
 */
public class GunFire extends Sprite {

    public int                  speed = 25;
    public Body                 bGunFireBody;
    private PhysicsConnector    physicsConnector;

    private MultiPlayerGame activity;


    public Body getBody() {
        return bGunFireBody;
    }


    /**
     * 
     * <pre>
     * isFlip , x , y : <B> Help To setRotation </B>
     * </pre>
     * 
     */
    public GunFire(MultiPlayerGame pActivity, float pX, float pY, float pWidth, float pHeight, ITextureRegion pTextureRegion, boolean isFlip, float x, float y,
                   VertexBufferObjectManager pVertexBufferObjectManager) {
        super(pX, pY, pWidth, pHeight, pTextureRegion, pVertexBufferObjectManager);

        activity = pActivity;
        spriteAnimateOption(isFlip, x, y);
        cretePhysic();
    }


    private void spriteAnimateOption(boolean isFlip, float x, float y) {
        this.setRotationCenter(this.getWidth() / 4, this.getHeight() / 4);
        this.setZIndex(1);
        this.setFlippedHorizontal(isFlip);

        if (isFlip) {
            this.setRotation(MathUtils.radToDeg((float) Math.atan2(x, -y)) + 90);
        } else {
            this.setRotation(MathUtils.radToDeg((float) Math.atan2(x, -y)) - 90);
        }
    }


    private void cretePhysic() {
        Log.d("LIBC", "IS CRASH 5 > " + activity.myPhysicsWorld + " " + this + " " + activity.FIRE_FIXTURE_DEF);

        if (activity.myPhysicsWorld.isLocked()) {
            Log.e("CRASH", "LOCK");
            cretePhysic();
            return;
        } else {
            activity.getEngine().runSafely(new Runnable() {

                @Override
                public void run() {
                    try {
                        Log.e("CRASH", "RUN0");
                        bGunFireBody = PhysicsFactory.createBoxBody(activity.myPhysicsWorld, GunFire.this, BodyType.DynamicBody, activity.FIRE_FIXTURE_DEF);
                        Log.e("CRASH", "RUN1");
                        Log.d("LIBC", "---------");
                        physicsConnector = new PhysicsConnector(GunFire.this, bGunFireBody, PhysicsConstants.PIXEL_TO_METER_RATIO_DEFAULT);
                        activity.myPhysicsWorld.registerPhysicsConnector(physicsConnector);
                        bGunFireBody.setFixedRotation(true);
                        bGunFireBody.setUserData("gunfire");
                    }
                    catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
        }
    }


    @Override
    protected void onManagedUpdate(float pSecondsElapsed) {
        if (this != null) {
            String userData = "" + (String) bGunFireBody.getUserData();
            if (userData.equals("nullfire")) {
                this.setIgnoreUpdate(true);
                destroy(createContact());
            }
        }
        super.onManagedUpdate(pSecondsElapsed);
    }


    private AnimatedSprite createContact() {
        AnimatedSprite sFireContact = new AnimatedSprite(GunFire.this.getX(), GunFire.this.getY(), activity.rFireContact, getVertexBufferObjectManager());
        activity.scene.attachChild(sFireContact);
        sFireContact.animate(50, false);
        return sFireContact;
    }


    private void destroy(final AnimatedSprite sFireContact) {
        activity.getEngine().runOnUpdateThread(new Runnable() {

            @Override
            public void run() {
                Log.i("LIBC", "GF_D_B_0");
                //  bGunFireBody.setActive(false);
                activity.myPhysicsWorld.unregisterPhysicsConnector(physicsConnector);
                Log.i("LIBC", "GF_D_B_1");
                activity.myPhysicsWorld.destroyBody(bGunFireBody);
                Log.i("LIBC", "GF_----");

                //scene.unregisterTouchArea(myGunFire.this);
                activity.scene.detachChild(GunFire.this);
                activity.scene.detachChild(sFireContact);
                try {
                    GunFire.this.dispose();
                    sFireContact.dispose();
                }
                catch (AlreadyDisposedException e) {}
                System.gc();
            }
        });
    }
}