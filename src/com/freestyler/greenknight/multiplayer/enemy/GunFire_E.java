package com.freestyler.greenknight.multiplayer.enemy;

import org.andengine.entity.sprite.AnimatedSprite;
import org.andengine.entity.sprite.Sprite;
import org.andengine.extension.physics.box2d.PhysicsConnector;
import org.andengine.extension.physics.box2d.PhysicsFactory;
import org.andengine.extension.physics.box2d.util.constants.PhysicsConstants;
import org.andengine.opengl.texture.region.ITextureRegion;
import org.andengine.opengl.vbo.VertexBufferObjectManager;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef.BodyType;
import com.freestyler.greenknight.multiplayer.MultiPlayerGame;
import android.util.Log;


/**
 * @author Javad
 * Oct 26, 2016 12:18:53 AM
 */
public class GunFire_E extends Sprite {

    private MultiPlayerGame activity;
    private Body                bGunFire_EBody;
    private PhysicsConnector    physicsConnector;


    public Body getBody() {
        return bGunFire_EBody;
    }


    public GunFire_E(MultiPlayerGame pActivity, float pX, float pY, float pWidth, float pHeight, ITextureRegion pTextureRegion, VertexBufferObjectManager pVertexBufferObjectManager) {
        super(pX, pY, pWidth, pHeight, pTextureRegion, pVertexBufferObjectManager);

        activity = pActivity;
        this.setZIndex(3);
        createPhysic();
    }


    private void createPhysic() {
        bGunFire_EBody = PhysicsFactory.createBoxBody(activity.myPhysicsWorld, this, BodyType.DynamicBody, activity.FIRE_E_FIXTURE_DEF);
        physicsConnector = new PhysicsConnector(this, bGunFire_EBody, PhysicsConstants.PIXEL_TO_METER_RATIO_DEFAULT);
        activity.myPhysicsWorld.registerPhysicsConnector(physicsConnector);
        bGunFire_EBody.setUserData("enemy_f");
    }


    @Override
    protected void onManagedUpdate(float pSecondsElapsed) {
        if (this != null) {
            String userData = "" + (String) bGunFire_EBody.getUserData();

            if (userData.equals("nullfire")) {
                this.setIgnoreUpdate(true);
                destroy(createContact());
            }
        }
        super.onManagedUpdate(pSecondsElapsed);
    }


    private AnimatedSprite createContact() {
        AnimatedSprite sFireContact = new AnimatedSprite(GunFire_E.this.getX(), GunFire_E.this.getY(), activity.rFireContact, getVertexBufferObjectManager());
        activity.scene.attachChild(sFireContact);
        sFireContact.animate(50, false);
        return sFireContact;
    }


    private void destroy(final AnimatedSprite sFireContact) {
        activity.getEngine().runOnUpdateThread(new Runnable() {

            @Override
            public void run() {
                Log.i("LIBC", "GE_D_B_0");
                activity.myPhysicsWorld.unregisterPhysicsConnector(physicsConnector);
                Log.i("LIBC", "GE_D_B_1");
                activity.myPhysicsWorld.destroyBody(bGunFire_EBody);
                Log.i("LIBC", "GE_----");

                activity.scene.detachChild(GunFire_E.this);
                activity.scene.detachChild(sFireContact);
                try {
                    GunFire_E.this.dispose();
                    sFireContact.dispose();
                }
                catch (AlreadyDisposedException e) {}
                System.gc();
            }
        });
    }
}
