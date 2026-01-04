package com.freestyler.greenknight.criss;

import org.andengine.entity.IEntity;
import org.andengine.entity.modifier.AlphaModifier;
import org.andengine.entity.modifier.DelayModifier;
import org.andengine.entity.modifier.IEntityModifier.IEntityModifierListener;
import org.andengine.entity.modifier.LoopEntityModifier;
import org.andengine.entity.modifier.SequenceEntityModifier;
import org.andengine.entity.sprite.AnimatedSprite;
import org.andengine.extension.physics.box2d.PhysicsConnector;
import org.andengine.extension.physics.box2d.PhysicsFactory;
import org.andengine.extension.physics.box2d.util.constants.PhysicsConstants;
import org.andengine.opengl.texture.region.ITiledTextureRegion;
import org.andengine.opengl.vbo.VertexBufferObjectManager;
import org.andengine.util.modifier.IModifier;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef.BodyType;
import android.util.Log;


/**
 * @author Javad
 * Oct 26, 2016 12:23:00 AM
 */
public class Coin extends AnimatedSprite {

    private Body             bCoin;
    private PhysicsConnector physicsConnector;
    private BaseActivityGame activity;
    private float            destroyTime = 10.0f;


    public void setOption(float pDestroyTime) {
        destroyTime = pDestroyTime;
    }


    public Coin(BaseActivityGame pActivity, float pX, float pY, ITiledTextureRegion pTiledTextureRegion, VertexBufferObjectManager pVertexBufferObjectManager) {
        super(pX, pY, pTiledTextureRegion, pVertexBufferObjectManager);

        activity = pActivity;
        cretePhysic();
        spriteAnimateOption();
        setDestroyLifeTime(destroyTime);
    }


    private void cretePhysic() {
        bCoin = PhysicsFactory.createBoxBody(activity.myPhysicsWorld, this, BodyType.DynamicBody, activity.COIN_FIXTURE_DEF);
        physicsConnector = new PhysicsConnector(this, bCoin, PhysicsConstants.PIXEL_TO_METER_RATIO_DEFAULT);
        activity.myPhysicsWorld.registerPhysicsConnector(physicsConnector);
        bCoin.setFixedRotation(true);
        bCoin.setUserData("coin");
    }


    private void spriteAnimateOption() {
        this.animate(new long[]{ 1500, 125, 125, 125, 125, 125, 125, 125 }, 0, 7, true);
        this.setZIndex(1);
        this.sortChildren();
    }


    private void setDestroyLifeTime(float time) {
        Coin.this.registerEntityModifier(new DelayModifier(time, new IEntityModifierListener() {

            @Override
            public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {}


            @Override
            public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                beforeDestroyAnimate();
            }
        }));
    }


    private void beforeDestroyAnimate() {
        Coin.this.registerEntityModifier(new DelayModifier(5.0f, new IEntityModifierListener() {

            @Override
            public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {
                SequenceEntityModifier sequence = new SequenceEntityModifier(new AlphaModifier(0.25f, 0.9f, 0.3f), new AlphaModifier(0.25f, 0.3f, 0.9f));
                LoopEntityModifier loop = new LoopEntityModifier(sequence, 9);
                loop.setAutoUnregisterWhenFinished(true);
                Coin.this.registerEntityModifier(loop);
            }


            @Override
            public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                destroy(true);
            }
        }));
    }


    @Override
    protected void onManagedUpdate(float pSecondsElapsed) {
        if (this != null) {
            String userData = "" + (String) bCoin.getUserData();
            if (userData.equals("nullcoin")) {
                this.setIgnoreUpdate(true);
                destroy(false);
            } else {
                attachToHero();
            }
        }
        super.onManagedUpdate(pSecondsElapsed);
    }


    private void destroy(final boolean isSelfDestroy) {
        activity.getEngine().runOnUpdateThread(new Runnable() {

            @Override
            public void run() {
                Log.i("LIBC", "C_D_B_0");
                activity.myPhysicsWorld.unregisterPhysicsConnector(physicsConnector);
                Log.i("LIBC", "C_D_B_1");
                activity.myPhysicsWorld.destroyBody(bCoin);
                Log.i("LIBC", "C_----");

                activity.scene.detachChild(Coin.this);
                try {
                    if ( !isSelfDestroy) {
                        calculateCion();
                    }
                    Coin.this.dispose();
                }
                catch (AlreadyDisposedException e) {}
                System.gc();
            }
        });
    }


    private void calculateCion() {
        activity.soundCoin.play();
        activity.money++;
        int mony = ((Integer) activity.sCoinCount.getUserData()) + 1;
        activity.sCoinCount.setUserData(mony);
        //activity.editor.putInt("COIN", mony);
        //activity.editor.putInt("MONY", G.preferences.getInt("MONY", 0) + 1);
        //activity.editor.commit();
        PrefSecure.put(activity.editor, "COIN", mony);
        PrefSecure.put(activity.editor, "MONY", PrefSecure.getInt("MONY", 0) + 1);
        activity.HUDManager(activity.sHero.life, mony, ((Integer) activity.sKillCount.getUserData()));
    }


    private void attachToHero() {
        float dx = (activity.sHero.getBody().getPosition().x * 32) - (bCoin.getPosition().x * 32);
        float dy = (activity.sHero.getBody().getPosition().y * 32) - (bCoin.getPosition().y * 32);
        float length = (float) Math.sqrt(dx * dx + dy * dy);

        double angle = Math.atan2((activity.sHero.getBody().getPosition().y * 32) - (bCoin.getPosition().y * 32),
                (activity.sHero.getBody().getPosition().x * 32) - (bCoin.getPosition().x * 32));

        double moveX = Math.cos(angle);
        double moveY = Math.sin(angle);

        if (length < activity.sHero.grab) {
            bCoin.setLinearVelocity((float) moveX * 20, (float) moveY * 20);
        }
    }
}
