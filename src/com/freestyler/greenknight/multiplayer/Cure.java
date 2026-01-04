package com.freestyler.greenknight.multiplayer;

import java.util.Random;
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
 * Oct 26, 2016 12:25:53 AM
 */
public class Cure extends AnimatedSprite {

    private Body                bCure;
    private PhysicsConnector    physicsConnector;
    private MultiPlayerGame activity;
    private float               destroyTime = 15.0f;

    boolean                     heroX       = new Random().nextBoolean();


    public void setOption(float pDestroyTime) {
        destroyTime = pDestroyTime;
    }


    public Cure(MultiPlayerGame pActivity, float pX, float pY, ITiledTextureRegion pTiledTextureRegion, VertexBufferObjectManager pVertexBufferObjectManager) {
        super(pX, pY, pTiledTextureRegion, pVertexBufferObjectManager);

        activity = pActivity;

        cretePhysic();
        spriteAnimateOption();
        setDestroyLifeTime(destroyTime);
    }


    private void cretePhysic() {
        bCure = PhysicsFactory.createBoxBody(activity.myPhysicsWorld, this, BodyType.DynamicBody, activity.COIN_FIXTURE_DEF);
        physicsConnector = new PhysicsConnector(this, bCure, PhysicsConstants.PIXEL_TO_METER_RATIO_DEFAULT);
        activity.myPhysicsWorld.registerPhysicsConnector(physicsConnector);
        bCure.setFixedRotation(true);
        bCure.setUserData("cure");
    }


    private void spriteAnimateOption() {
        this.animate(new long[]{ 1500, 125, 125, 125, 125, 125, 125, 125 }, 0, 7, true);
        this.setZIndex(1);
        this.sortChildren();
    }


    private void setDestroyLifeTime(float time) {
        Cure.this.registerEntityModifier(new DelayModifier(time, new IEntityModifierListener() {

            @Override
            public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {}


            @Override
            public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                beforeDestroyAnimate();

            }
        }));
    }


    private void beforeDestroyAnimate() {
        Cure.this.registerEntityModifier(new DelayModifier(5.0f, new IEntityModifierListener() {

            @Override
            public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {
                SequenceEntityModifier sequence = new SequenceEntityModifier(new AlphaModifier(0.25f, 0.9f, 0.3f), new AlphaModifier(0.25f, 0.3f, 0.9f));
                LoopEntityModifier loop = new LoopEntityModifier(sequence, 9);
                loop.setAutoUnregisterWhenFinished(true);
                Cure.this.registerEntityModifier(loop);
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
            String userData = "" + (String) bCure.getUserData();
            if (userData.equals("nullcure")) {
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
                Log.i("LIBC", "CR_D_B_0");
                activity.myPhysicsWorld.unregisterPhysicsConnector(physicsConnector);
                Log.i("LIBC", "CR_D_B_1");
                activity.myPhysicsWorld.destroyBody(bCure);
                Log.i("LIBC", "CR_----");

                activity.scene.detachChild(Cure.this);
                try {
                    if ( !isSelfDestroy) {
                        calculateHealth();
                    }
                    Cure.this.dispose();
                }
                catch (AlreadyDisposedException e) {}
                System.gc();
            }
        });
    }


    private void calculateHealth() {
        if (activity.mServer != null) {
            if (activity.mClient != null) {
                activity.soundCure.play();
                int healthCount = ((int) (Math.random() * 6) + 1);
                if ((activity.sHero1.life + healthCount) <= 10) {
                    activity.sHero1.life = activity.sHero1.life + healthCount;
                    activity.HUD_HpAnimate(healthCount - 1); // -1 = index of Tiled
                    activity.HUDManager(activity.sHero1.life, (Integer) activity.sCoinCount.getUserData(), ((Integer) activity.sKillCount.getUserData()));
                } else if ((activity.sHero1.life + healthCount) > 10) {
                    activity.sHero1.life = 10;
                    activity.HUD_HpAnimate(healthCount - 1); // -1 = index of Tiled
                    activity.HUDManager(activity.sHero1.life, (Integer) activity.sCoinCount.getUserData(), ((Integer) activity.sKillCount.getUserData()));
                }
            }
        } else if (activity.mClient != null) {
            activity.soundCure.play();
            int healthCount = ((int) (Math.random() * 6) + 1);
            if ((activity.sHero2.life + healthCount) <= 10) {
                activity.sHero2.life = activity.sHero2.life + healthCount;
                activity.HUD_HpAnimate(healthCount - 1); // -1 = index of Tiled
                activity.HUDManager(activity.sHero2.life, (Integer) activity.sCoinCount.getUserData(), ((Integer) activity.sKillCount.getUserData()));
            } else if ((activity.sHero2.life + healthCount) > 10) {
                activity.sHero2.life = 10;
                activity.HUD_HpAnimate(healthCount - 1); // -1 = index of Tiled
                activity.HUDManager(activity.sHero2.life, (Integer) activity.sCoinCount.getUserData(), ((Integer) activity.sKillCount.getUserData()));
            }
        }
    }


    private void attachToHero() {
        float dx = (((heroX) ? (activity.sHero1.getBody().getPosition().x * 32) : (activity.sHero2.getBody().getPosition().x * 32)) - (bCure.getPosition().x * 32));
        float dy = (((heroX) ? (activity.sHero1.getBody().getPosition().y * 32) : (activity.sHero2.getBody().getPosition().y * 32)) - (bCure.getPosition().y * 32));
        float length = (float) Math.sqrt(dx * dx + dy * dy);

        double angle = 0;
        if (heroX) {
            angle = Math.atan2((activity.sHero1.getBody().getPosition().y * 32) - (bCure.getPosition().y * 32),
                    (activity.sHero1.getBody().getPosition().x * 32) - (bCure.getPosition().x * 32));
        } else {
            angle = Math.atan2((activity.sHero2.getBody().getPosition().y * 32) - (bCure.getPosition().y * 32),
                    (activity.sHero2.getBody().getPosition().x * 32) - (bCure.getPosition().x * 32));
        }

        double moveX = Math.cos(angle);
        double moveY = Math.sin(angle);

        int grab = (heroX) ? activity.sHero1.grab : activity.sHero2.grab;
        if (length < (grab / 2)) {
            bCure.setLinearVelocity((float) moveX * 20, (float) moveY * 20);
        }
    }
}
