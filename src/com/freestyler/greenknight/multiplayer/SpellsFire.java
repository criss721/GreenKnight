package com.freestyler.greenknight.multiplayer;

import java.util.Random;
import org.andengine.entity.sprite.AnimatedSprite;
import org.andengine.extension.physics.box2d.PhysicsConnector;
import org.andengine.extension.physics.box2d.PhysicsFactory;
import org.andengine.extension.physics.box2d.util.constants.PhysicsConstants;
import org.andengine.opengl.texture.region.ITiledTextureRegion;
import org.andengine.opengl.texture.region.TiledTextureRegion;
import org.andengine.opengl.vbo.VertexBufferObjectManager;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef.BodyType;
import android.util.Log;


/**
 * @author Javad
 * Oct 25, 2016 9:10:03 PM
 */
public class SpellsFire extends AnimatedSprite {

    private Body                bSpellBody;
    private PhysicsConnector    physicsConnector;
    private TiledTextureRegion  mRSpellContact;
    private int                 mType;
    private float               startY;

    private MultiPlayerGame activity;


    public Body getBody() {
        return bSpellBody;
    }


    /**
     * @type
     * <pre>
     * <B> 0</B> : 8Fire
     * <B> 1</B> : 4Ice
     * <B> 2</B> : RainFire
     * 
     * @pRSpellContact
     * <pre>
     * Determine Witch Kind Of Sprite Must Animate After Fire Contact And Destroy
     * </pre>
     */
    public SpellsFire(MultiPlayerGame pActivity, float pX, float pY, float pWidth, float pHeight, ITiledTextureRegion pTiledTextureRegion, int pType, float degree,
                      TiledTextureRegion pRSpellContact,
                      VertexBufferObjectManager pVertexBufferObjectManager) {
        super(pX, pY, pWidth, pHeight, pTiledTextureRegion, pVertexBufferObjectManager);

        activity = pActivity;

        mRSpellContact = pRSpellContact;
        mType = pType;
        startY = this.getY();

        this.setRotation(degree);

        if (mType != 1) {
            this.animate(new long[]{ 75, 75, 75 }, 0, 2, true);
        }

        this.setZIndex(10);

        Log.d("LIBC", "IS CRASH 6 > " + activity.myPhysicsWorld + " " + this + " " + activity.FIRE_FIXTURE_DEF);
        // Spell "RAIN" Dont Must Contact With Walls Or Fire enemy << type = 2
        // Spell "8fire" < type = 0
        // Spell "4Ice" < type = 1
        // #---------------- THIS CLASS NEED MORE TEST AND DEBUG ----------------#
        activity.getEngine().runSafely(new Runnable() {

            @Override
            public void run() {
                bSpellBody = PhysicsFactory.createBoxBody(activity.myPhysicsWorld, SpellsFire.this, BodyType.DynamicBody, (mType == 2) ? activity.SPELL_FIXTURE_DEF : activity.FIRE_FIXTURE_DEF);
                Log.d("LIBC", "---------");
                physicsConnector = new PhysicsConnector(SpellsFire.this, bSpellBody, PhysicsConstants.PIXEL_TO_METER_RATIO_DEFAULT);
                activity.myPhysicsWorld.registerPhysicsConnector(physicsConnector);
                bSpellBody.setFixedRotation(true);
            }
        });

        if (mType == 0) {
            // bspellBody.setUserData("gunfire");
            bSpellBody.setUserData("spell");
        } else {
            // #---------------- THIS CLASS NEED MORE TEST AND DEBUG ----------------#
            // IF UserDATA Set To Spell LIBC Error Accur
            bSpellBody.setUserData("spell");
        }
    }


    @Override
    protected void onManagedUpdate(float pSecondsElapsed) {
        if (this != null) {
            String userData = (String) bSpellBody.getUserData();
            userData = "" + userData;
            if (userData.equals("nullfire") || userData.equals("nullspell")) {
                destroySpell();
            }

            if (mType == 2 && this.mY > startY + ((activity.HEIGHT / 4) * (new Random().nextBoolean() ? 3 : 4))) { // Just Rain Spell
                //if (mType == 2 && this.mY > camera.getCenterY() + ((HEIGHT / 4) * (new Random().nextBoolean() ? 1 : 2))) { // Just Rain Spell
                // destroySpell();
                bSpellBody.setUserData("nullspell");
            }
        }
        super.onManagedUpdate(pSecondsElapsed);
    }


    private void destroySpell() {
        if (mType != 1) {
            // activity.soundSpellFire.play();
        }

        switch (mType) {
            case 1:
                //  activity.soundSpellIceBreak.play();
                break;
        }
        this.setIgnoreUpdate(true);
        final AnimatedSprite sSpellContact = new AnimatedSprite(this.getX(), this.getY() - mRSpellContact.getHeight() / 2, mRSpellContact, getVertexBufferObjectManager());
        activity.scene.attachChild(sSpellContact);
        sSpellContact.animate(75, false, new IAnimationListener() {

            @Override
            public void onAnimationStarted(AnimatedSprite pAnimatedSprite, int pInitialLoopCount) {
                /*
                bspellBody.setActive(false);
                bspellBody.setUserData("spell");
                bspellBody.setTransform(new Vector2(0, (SpellsFire.this.startY) / 32), 0);
                Log.i("POS", "X :" + SpellsFire.this.getX() + "Y : " + SpellsFire.this.getY());
                */
            }


            @Override
            public void onAnimationLoopFinished(AnimatedSprite pAnimatedSprite, int pRemainingLoopCount, int pInitialLoopCount) {}


            @Override
            public void onAnimationFrameChanged(AnimatedSprite pAnimatedSprite, int pOldFrameIndex, int pNewFrameIndex) {}


            @Override
            public void onAnimationFinished(AnimatedSprite pAnimatedSprite) {
                activity.getEngine().runOnUpdateThread(new Runnable() {

                    @Override
                    public void run() {
                        activity.scene.detachChild(sSpellContact);
                        try {
                            sSpellContact.dispose();
                        }
                        catch (AlreadyDisposedException e) {}
                        System.gc();
                    }
                });
            }
        });
        activity.getEngine().runOnUpdateThread(new Runnable() {

            @Override
            public void run() {
                Log.i("LIBC", "SF_D_B_0");
                //bspellBody.setActive(false);
                activity.myPhysicsWorld.unregisterPhysicsConnector(physicsConnector);
                Log.i("LIBC", "SF_D_B_1");
                activity.myPhysicsWorld.destroyBody(bSpellBody);
                Log.i("LIBC", "SF_----");

                //scene.unregisterTouchArea(myGunFire.this);
                activity.scene.detachChild(SpellsFire.this);
                try {
                    SpellsFire.this.dispose();
                }
                catch (AlreadyDisposedException e) {}
                System.gc();
            }
        });
    }
}
