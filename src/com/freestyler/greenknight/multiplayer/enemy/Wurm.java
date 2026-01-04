package com.freestyler.greenknight.multiplayer.enemy;

import java.util.Random;
import org.andengine.entity.IEntity;
import org.andengine.entity.modifier.DelayModifier;
import org.andengine.entity.modifier.IEntityModifier.IEntityModifierListener;
import org.andengine.entity.sprite.AnimatedSprite;
import org.andengine.extension.physics.box2d.PhysicsConnector;
import org.andengine.extension.physics.box2d.PhysicsFactory;
import org.andengine.extension.physics.box2d.util.constants.PhysicsConstants;
import org.andengine.opengl.texture.region.ITiledTextureRegion;
import org.andengine.opengl.vbo.VertexBufferObjectManager;
import org.andengine.util.modifier.IModifier;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef.BodyType;
import com.freestyler.greenknight.multiplayer.MultiPlayerGame;
import android.util.Log;


/**
 * @author Javad
 * Oct 28, 2016 12:13:09 AM
 */
public class Wurm extends AnimatedSprite {

    private int                life  = 6;
    private PhysicsConnector   physicsConnector;
    private Body               bWurm_EBody;

    private MultiPlayerGame    activity;

    private IAnimationListener normalListener;
    private IAnimationListener hitListener;
    private IAnimationListener afterHitListener;

    boolean                    heroX = new Random().nextBoolean();


    public Wurm(MultiPlayerGame pActivity, float pX, float pY, ITiledTextureRegion pTiledTextureRegion, VertexBufferObjectManager pVertexBufferObjectManager) {
        super(pX, pY, pTiledTextureRegion, pVertexBufferObjectManager);

        activity = pActivity;
        createPhysic();
        listener();
        preparing((float) (Math.random() * 1) + 1.75f);
    }


    private void createPhysic() {
        bWurm_EBody = PhysicsFactory.createBoxBody(activity.myPhysicsWorld, this, BodyType.StaticBody, activity.ENEMY_FIXTURE_DEF);
        PhysicsConnector physicsConnector = new PhysicsConnector(this, bWurm_EBody, PhysicsConstants.PIXEL_TO_METER_RATIO_DEFAULT);
        activity.myPhysicsWorld.registerPhysicsConnector(physicsConnector);
        bWurm_EBody.setFixedRotation(true);
        bWurm_EBody.setUserData("enemy");
        bWurm_EBody.setActive(false);
    }


    private void listener() {
        normalListener = new IAnimationListener() {

            @Override
            public void onAnimationStarted(AnimatedSprite pAnimatedSprite, int pInitialLoopCount) {
                Wurm.this.setAlpha(0.5f);
            }


            @Override
            public void onAnimationLoopFinished(AnimatedSprite pAnimatedSprite, int pRemainingLoopCount, int pInitialLoopCount) {}


            @Override
            public void onAnimationFrameChanged(AnimatedSprite pAnimatedSprite, int pOldFrameIndex, int pNewFrameIndex) {
                //Log.i("FRIM", "OLD : " + pOldFrameIndex + " " + " NEW : " + pNewFrameIndex);
                switch (pNewFrameIndex) {
                    case 5:
                        Wurm.this.setAlpha(1.0f);
                        bWurm_EBody.setActive(true);
                        break;
                    case 14:
                        gunFire();
                        break;
                }
            }


            @Override
            public void onAnimationFinished(AnimatedSprite pAnimatedSprite) {
                bWurm_EBody.setActive(false);
                transform();
            }
        };

        hitListener = new IAnimationListener() {

            @Override
            public void onAnimationStarted(AnimatedSprite pAnimatedSprite, int pInitialLoopCount) {
                bWurm_EBody.setActive(false);
            }


            @Override
            public void onAnimationLoopFinished(AnimatedSprite pAnimatedSprite, int pRemainingLoopCount, int pInitialLoopCount) {}


            @Override
            public void onAnimationFrameChanged(AnimatedSprite pAnimatedSprite, int pOldFrameIndex, int pNewFrameIndex) {}


            @Override
            public void onAnimationFinished(AnimatedSprite pAnimatedSprite) {
                bWurm_EBody.setActive(true);
                animateAfterGotHit();
            }
        };

        afterHitListener = new IAnimationListener() {

            @Override
            public void onAnimationStarted(AnimatedSprite pAnimatedSprite, int pInitialLoopCount) {}


            @Override
            public void onAnimationLoopFinished(AnimatedSprite pAnimatedSprite, int pRemainingLoopCount, int pInitialLoopCount) {}


            @Override
            public void onAnimationFrameChanged(AnimatedSprite pAnimatedSprite, int pOldFrameIndex, int pNewFrameIndex) {}


            @Override
            public void onAnimationFinished(AnimatedSprite pAnimatedSprite) {
                bWurm_EBody.setActive(false);
                transform();
            }
        };
    }


    private void preparing(float time) {
        // To Solve LIBC Errors < We Forced To Add This In Any EnemyClass < Finally not solved Really But Let Us To Play Longer
        this.registerEntityModifier(new DelayModifier(time, new IEntityModifierListener() {

            @Override
            public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {
                Wurm.this.setAlpha(0.5f);
            }


            @Override
            public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                spriteAnimateOption(normalListener);
            }
        }));
    }


    private void transform() {
        final float x = ((int) (Math.random() * (activity.MAP_AREA[0] / 64))) * 64;
        final float y = ((int) (Math.random() * (activity.MAP_AREA[1] / 64))) * 64;

        DelayModifier delay = new DelayModifier((float) (Math.random() * 4) + 1.75f, new IEntityModifierListener() {

            @Override
            public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {
                bWurm_EBody.setTransform(x / 32, y / 32, 0);
            }


            @Override
            public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                spriteAnimateOption(normalListener);
            }
        });
        this.registerEntityModifier(delay);
    }


    private void spriteAnimateOption(IAnimationListener listener) {
        this.setZIndex(2);
        activity.scene.sortChildren();
        long[] duration = new long[]{ 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125 };
        this.stopAnimation(30);
        this.animate(duration, 0, 30, false, listener);
    }


    private void gunFire() {
        float[] fireCoordinate = Wurm.this.convertLocalToSceneCoordinates(10, 15);

        GunFire_E sGunFire_e = new GunFire_E(activity, fireCoordinate[0], fireCoordinate[1], activity.rGunFire_E.getWidth() / 2, activity.rGunFire_E.getHeight() / 2, activity.rGunFire_E,
                getVertexBufferObjectManager());

        activity.scene.attachChild(sGunFire_e);

        double angle = 0;
        if (heroX) {
            angle = Math.atan2((activity.sHero1.getBody().getPosition().y * 32) - (sGunFire_e.getBody().getPosition().y * 32),
                    (activity.sHero1.getBody().getPosition().x * 32) - (sGunFire_e.getBody().getPosition().x * 32));
        } else {
            angle = Math.atan2((activity.sHero2.getBody().getPosition().y * 32) - (sGunFire_e.getBody().getPosition().y * 32),
                    (activity.sHero2.getBody().getPosition().x * 32) - (sGunFire_e.getBody().getPosition().x * 32));

        }
        double moveX = Math.cos(angle);
        double moveY = Math.sin(angle);

        sGunFire_e.getBody().setLinearVelocity((float) (moveX * 5), (float) (moveY * 5));
    }


    @Override
    protected void onManagedUpdate(float pSecondsElapsed) {
        super.onManagedUpdate(pSecondsElapsed);

        String userData = "" + (String) bWurm_EBody.getUserData();

        if (userData.equals("fire") || userData.equals("dead")) {
            gotHit(userData);
            if (this.life <= 0) { // DIE
                this.setIgnoreUpdate(true);
                destroy();
                AnimateDeadSprite();
                killCounterAndMakeCoinOrCure();
            }
        }
    }


    private void animateAfterGotHit() {
        DelayModifier delay = new DelayModifier(0.3f, new IEntityModifierListener() {

            @Override
            public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {}


            @Override
            public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                Wurm.this.stopAnimation(25);
                Wurm.this.animate(new long[]{ 100, 100, 100, 100, 100, 100 }, 25, 30, false, afterHitListener);
            }
        });
        this.registerEntityModifier(delay);
    }


    private void gotHit(String userData) {
        activity.arrayEnemyHit.get(new Random().nextInt(2)).play();
        if (userData.equals("fire")) {
            this.life = this.life - activity.sHero1.gunPower;
        } else if (userData.equals("dead")) {
            this.life = this.life - activity.sHero1.spellPower;
        }

        bWurm_EBody.setUserData("enemy");
        this.stopAnimation(31);
        this.animate(new long[]{ 100, 100, 100 }, 31, 33, false, hitListener);
    }


    private void destroy() {
        activity.getEngine().runOnUpdateThread(new Runnable() {

            @Override
            public void run() {
                Log.i("LIBC", "S_D_B_0");
                activity.myPhysicsWorld.unregisterPhysicsConnector(physicsConnector);
                Log.i("LIBC", "S_D_B_1");
                activity.myPhysicsWorld.destroyBody(bWurm_EBody);
                Log.i("LIBC", "S_----");

                activity.scene.detachChild(Wurm.this);
                try {
                    Wurm.this.dispose();
                }
                catch (AlreadyDisposedException e) {}
                System.gc();
            }
        });
    }


    private void AnimateDeadSprite() {
        final AnimatedSprite dead = new AnimatedSprite(Wurm.this.getX(), Wurm.this.getY(), activity.rWurm_E, getVertexBufferObjectManager());
        activity.bloodCreate(dead.getX() - activity.rblood.getWidth() / 2, dead.getY());

        dead.stopAnimation(3);
        dead.setZIndex(1);
        activity.scene.attachChild(dead);
        // activity.scene.sortChildren();

        dead.registerEntityModifier(new DelayModifier(5.0f, new IEntityModifierListener() {

            @Override
            public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {}


            @Override
            public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                activity.getEngine().runOnUpdateThread(new Runnable() {

                    @Override
                    public void run() {
                        activity.scene.detachChild(dead);
                        try {
                            dead.dispose();
                        }
                        catch (AlreadyDisposedException e) {}
                        System.gc();
                    }
                });
            }
        }));
    }


    private void killCounterAndMakeCoinOrCure() {
        activity.HUD_KillCounter();
        if (new Random().nextBoolean() || new Random().nextBoolean()) {
            activity.coinCreate(this.getX(), this.getY());
        } else {
            if ((activity.sHero1.life <= 3 || activity.sHero2.life <= 3) && new Random().nextBoolean() && new Random().nextBoolean() && new Random().nextBoolean()) {
                activity.cureCreate(this.getX(), this.getY());
            }
        }
    }
}
