package com.freestyler.greenknight.multiplayer.enemy;

import java.util.Random;
import org.andengine.entity.IEntity;
import org.andengine.entity.modifier.DelayModifier;
import org.andengine.entity.modifier.IEntityModifier.IEntityModifierListener;
import org.andengine.entity.sprite.AnimatedSprite;
import org.andengine.entity.sprite.Sprite;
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
 * Oct 29, 2016 11:22:35 PM
 */
public class Bomb extends AnimatedSprite {

    private int              life  = 8;
    private int              speed = 3;
    private Body             bBombBody;
    private PhysicsConnector physicsConnector;
    private MultiPlayerGame  activity;

    boolean                  heroX = new Random().nextBoolean();


    public Bomb(MultiPlayerGame pActivity, float pX, float pY, ITiledTextureRegion pTiledTextureRegion, VertexBufferObjectManager pVertexBufferObjectManager) {
        super(pX, pY, pTiledTextureRegion, pVertexBufferObjectManager);

        activity = pActivity;

        cretePhysic();
        spriteAnimateOption();
        preparing();
    }


    private void cretePhysic() {
        bBombBody = PhysicsFactory.createBoxBody(activity.myPhysicsWorld, this, BodyType.DynamicBody, activity.ENEMY_FLY_FIXTURE_DEF);
        physicsConnector = new PhysicsConnector(this, bBombBody, PhysicsConstants.PIXEL_TO_METER_RATIO_DEFAULT);
        activity.myPhysicsWorld.registerPhysicsConnector(physicsConnector);
        bBombBody.setFixedRotation(true);
        bBombBody.setUserData("enemy");
        bBombBody.setActive(false);
    }


    private void spriteAnimateOption() {
        this.animate(new long[]{ 100, 100, 100, 100, 100, 100 }, 0, 5, true);
        this.setZIndex(4);
        activity.scene.sortChildren();
    }


    private void preparing() {
        // To Solve LIBC Errors < We Forced To Add This In Any EnemyClass < Finally not solved Really But Let Us To Play Longer
        this.registerEntityModifier(new DelayModifier(0.75f, new IEntityModifierListener() {

            @Override
            public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {
                Bomb.this.setAlpha(0.5f);
            }


            @Override
            public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                Bomb.this.setAlpha(1.0f);
                bBombBody.setActive(true);
            }
        }));
    }


    @Override
    protected void onManagedUpdate(float pSecondsElapsed) {
        super.onManagedUpdate(pSecondsElapsed);

        String userData = "" + (String) bBombBody.getUserData();

        if (userData.equals("fire") || userData.equals("dead")) {
            gotHit(userData);
            if (this.life <= 0) { // DIE
                this.setIgnoreUpdate(true);
                destroy();
                bombExplosion();
                AnimateAfterExplosion();
                killCounterAndMakeCoinOrCure();
            } else { //Not Die Can Continue
                animateAfterGotHit();
            }
        }

        if (this.life > 0) { // Follow Hero 
            followHero();
        }
    }


    private void gotHit(String userData) {
        activity.arrayEnemyHit.get(new Random().nextInt(2)).play();
        if (userData.equals("fire")) {
            this.life = this.life - activity.sHero1.gunPower;
        } else if (userData.equals("dead")) {
            this.life = this.life - activity.sHero1.spellPower;
        }
        bBombBody.setUserData("enemy");

        this.stopAnimation(7);
        this.animate(new long[]{ 150, 150 }, 7, 8, false);
    }


    private void destroy() {
        this.stopAnimation(6);
        activity.getEngine().runOnUpdateThread(new Runnable() {

            @Override
            public void run() {
                Log.i("LIBC", "L_D_B_0");
                bBombBody.setActive(false);

                activity.myPhysicsWorld.unregisterPhysicsConnector(physicsConnector);
                Log.i("LIBC", "L_D_B_1");
                activity.myPhysicsWorld.destroyBody(bBombBody);
                Log.i("LIBC", "L_----");

                activity.scene.detachChild(Bomb.this);
                try {
                    Bomb.this.dispose();
                }
                catch (AlreadyDisposedException e) {}
                System.gc();
            }
        });
    }


    private void AnimateAfterExplosion() {
        activity.soundSpellRain.play();
        final Sprite burnArea = new Sprite(Bomb.this.getX() - activity.rBurn.getWidth() / 4, Bomb.this.getY() + activity.rBurn.getHeight() / 6, activity.rBurn, getVertexBufferObjectManager());
        final AnimatedSprite explosion = new AnimatedSprite(Bomb.this.getX(), Bomb.this.getY() - activity.rBomb.getHeight(), activity.rSpellRain_c, getVertexBufferObjectManager());

        burnArea.setZIndex(0);
        activity.scene.attachChild(burnArea);
        activity.scene.attachChild(explosion);
        //activity.scene.sortChildren();
        explosion.animate(75, false, new IAnimationListener() {

            @Override
            public void onAnimationStarted(AnimatedSprite pAnimatedSprite, int pInitialLoopCount) {}


            @Override
            public void onAnimationLoopFinished(AnimatedSprite pAnimatedSprite, int pRemainingLoopCount, int pInitialLoopCount) {}


            @Override
            public void onAnimationFrameChanged(AnimatedSprite pAnimatedSprite, int pOldFrameIndex, int pNewFrameIndex) {}


            @Override
            public void onAnimationFinished(AnimatedSprite pAnimatedSprite) {
                activity.getEngine().runOnUpdateThread(new Runnable() {

                    @Override
                    public void run() {
                        activity.scene.detachChild(explosion);
                        try {
                            explosion.dispose();
                        }
                        catch (AlreadyDisposedException e) {}
                        System.gc();
                    }
                });
            }
        });

        burnArea.registerEntityModifier(new DelayModifier(5.0f, new IEntityModifierListener() {

            @Override
            public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {}


            @Override
            public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                activity.getEngine().runOnUpdateThread(new Runnable() {

                    @Override
                    public void run() {
                        activity.scene.detachChild(burnArea);
                        try {
                            burnArea.dispose();
                        }
                        catch (AlreadyDisposedException e) {}
                        System.gc();
                    }
                });
            }
        }));
    }


    private void bombExplosion() {
        float[] fireCoordinate = Bomb.this.convertLocalToSceneCoordinates(Bomb.this.getWidth() / 2, Bomb.this.getHeight() / 2);
        float x = fireCoordinate[0];
        float y = fireCoordinate[1];

        GunFire_E sGunFire_e1 = new GunFire_E(activity, x, y, activity.rGunFire_E.getWidth(), activity.rGunFire_E.getHeight(), activity.rGunFire_E,
                getVertexBufferObjectManager());
        GunFire_E sGunFire_e2 = new GunFire_E(activity, x, y, activity.rGunFire_E.getWidth(), activity.rGunFire_E.getHeight(), activity.rGunFire_E,
                getVertexBufferObjectManager());
        GunFire_E sGunFire_e3 = new GunFire_E(activity, x, y, activity.rGunFire_E.getWidth(), activity.rGunFire_E.getHeight(), activity.rGunFire_E,
                getVertexBufferObjectManager());
        GunFire_E sGunFire_e4 = new GunFire_E(activity, x, y, activity.rGunFire_E.getWidth(), activity.rGunFire_E.getHeight(), activity.rGunFire_E,
                getVertexBufferObjectManager());
        GunFire_E sGunFire_e5 = new GunFire_E(activity, x, y, activity.rGunFire_E.getWidth(), activity.rGunFire_E.getHeight(), activity.rGunFire_E,
                getVertexBufferObjectManager());
        GunFire_E sGunFire_e6 = new GunFire_E(activity, x, y, activity.rGunFire_E.getWidth(), activity.rGunFire_E.getHeight(), activity.rGunFire_E,
                getVertexBufferObjectManager());
        GunFire_E sGunFire_e7 = new GunFire_E(activity, x, y, activity.rGunFire_E.getWidth(), activity.rGunFire_E.getHeight(), activity.rGunFire_E,
                getVertexBufferObjectManager());
        GunFire_E sGunFire_e8 = new GunFire_E(activity, x, y, activity.rGunFire_E.getWidth(), activity.rGunFire_E.getHeight(), activity.rGunFire_E,
                getVertexBufferObjectManager());

        activity.scene.attachChild(sGunFire_e1);
        activity.scene.attachChild(sGunFire_e2);
        activity.scene.attachChild(sGunFire_e3);
        activity.scene.attachChild(sGunFire_e4);
        activity.scene.attachChild(sGunFire_e5);
        activity.scene.attachChild(sGunFire_e6);
        activity.scene.attachChild(sGunFire_e7);
        activity.scene.attachChild(sGunFire_e8);

        sGunFire_e1.getBody().setLinearVelocity( -7.5f, 0);
        sGunFire_e2.getBody().setLinearVelocity(0, -7.5f);
        sGunFire_e3.getBody().setLinearVelocity(7.5f, 0);
        sGunFire_e4.getBody().setLinearVelocity(0, 7.5f);
        sGunFire_e5.getBody().setLinearVelocity( -5, -5);
        sGunFire_e6.getBody().setLinearVelocity(5, -5);
        sGunFire_e7.getBody().setLinearVelocity(5, 5);
        sGunFire_e8.getBody().setLinearVelocity( -5, 5);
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


    private void animateAfterGotHit() {
        DelayModifier delay = new DelayModifier(0.3f, new IEntityModifierListener() {

            @Override
            public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {}


            @Override
            public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                Bomb.this.stopAnimation(0);
                Bomb.this.animate(new long[]{ 100, 100, 100, 100, 100, 100 }, 0, 5, true);
            }
        });
        this.registerEntityModifier(delay);
    }


    private void followHero() {
        double angle = 0;
        if (heroX) {
            angle = Math.atan2((activity.sHero1.getBody().getPosition().y * 32) - (bBombBody.getPosition().y * 32),
                    (activity.sHero1.getBody().getPosition().x * 32) - (bBombBody.getPosition().x * 32));
        } else {
            angle = Math.atan2((activity.sHero2.getBody().getPosition().y * 32) - (bBombBody.getPosition().y * 32),
                    (activity.sHero2.getBody().getPosition().x * 32) - (bBombBody.getPosition().x * 32));
        }

        double moveX = Math.cos(angle);
        double moveY = Math.sin(angle);

        float x1 = (bBombBody.getPosition().x * 32);

        bBombBody.setLinearVelocity((float) moveX * Bomb.this.speed, (float) moveY * Bomb.this.speed);

        float x2 = (heroX) ? (activity.sHero1.getBody().getPosition().x * 32) : (activity.sHero2.getBody().getPosition().x * 32);

        float Direction = x2 - x1;
        if (Direction > 0) {
            this.setFlippedHorizontal(false);
        } else {
            this.setFlippedHorizontal(true);
        }
    }
}