package com.freestyler.greenknight.multiplayer.enemy;

import java.util.Random;
import org.andengine.engine.handler.timer.ITimerCallback;
import org.andengine.engine.handler.timer.TimerHandler;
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
import org.andengine.util.math.MathUtils;
import org.andengine.util.modifier.IModifier;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef.BodyType;
import com.freestyler.greenknight.multiplayer.MultiPlayerGame;
import android.util.Log;


/**
 * @author Javad
 * Oct 26, 2016 12:13:09 AM
 */
public class Skull_E extends AnimatedSprite {

    private int              life      = 3;
    private PhysicsConnector physicsConnector;
    private Body             bSkull_EBody;
    private Sprite           sSkullGun;
    // Body             bGunFire_EBody;
    private boolean          skullRun  = true;
    private boolean          skullStay = true;
    private MultiPlayerGame  activity;

    boolean                  heroX     = new Random().nextBoolean();


    private void skullStay() {
        skullRun = true;
        if (skullStay) {
            skullStay = false;
            this.stopAnimation(0);
            this.animate(new long[]{ 125, 125, 125, 125, 125, 125 }, 0, 5, true);
        }
    }


    private void skullRun() {
        skullStay = true;
        if (skullRun) {
            skullRun = false;
            this.stopAnimation(6);
            this.animate(new long[]{ 200, 200, 200, 200 }, 6, 9, true);
        }
    }


    public Skull_E(MultiPlayerGame pActivity, float pX, float pY, ITiledTextureRegion pTiledTextureRegion, VertexBufferObjectManager pVertexBufferObjectManager) {
        super(pX, pY, pTiledTextureRegion, pVertexBufferObjectManager);

        activity = pActivity;
        spriteAnimateOption();
        createGun();
        createPhysic();
        preparing();
        gunFireTimer((float) (Math.random() * 3) + 2);

    }


    private void spriteAnimateOption() {
        this.animate(new long[]{ 125, 125, 125, 125, 125, 125 }, 0, 5, true);
        this.setZIndex(2);
        activity.scene.sortChildren();
    }


    private void createGun() {
        sSkullGun = new Sprite(this.getX() / 2, this.getY(), activity.rSkullGun, getVertexBufferObjectManager());
        sSkullGun.setZIndex(3);
        activity.scene.attachChild(sSkullGun);
    }


    private void createPhysic() {
        bSkull_EBody = PhysicsFactory.createBoxBody(activity.myPhysicsWorld, this, BodyType.DynamicBody, activity.ENEMY_FIXTURE_DEF);
        PhysicsConnector physicsConnector = new PhysicsConnector(this, bSkull_EBody, PhysicsConstants.PIXEL_TO_METER_RATIO_DEFAULT);
        activity.myPhysicsWorld.registerPhysicsConnector(physicsConnector);
        bSkull_EBody.setFixedRotation(true);
        bSkull_EBody.setUserData("enemy");
        bSkull_EBody.setActive(false);
    }


    private void preparing() {
        // To Solve LIBC Errors < We Forced To Add This In Any EnemyClass < Finally not solved Really But Let Us To Play Longer
        this.registerEntityModifier(new DelayModifier(0.75f, new IEntityModifierListener() {

            @Override
            public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {
                Skull_E.this.setAlpha(0.5f);
                sSkullGun.setAlpha(0.5f);
            }


            @Override
            public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                Skull_E.this.setAlpha(1.0f);
                sSkullGun.setAlpha(1.0f);
                bSkull_EBody.setActive(true);
            }
        }));
    }


    private void gunFireTimer(float pTimerSeconds) {
        this.registerUpdateHandler(new TimerHandler(pTimerSeconds, true, new ITimerCallback() { // GUNFIRE

            @Override
            public void onTimePassed(TimerHandler pTimerHandler) {
                float[] fireCoordinate = Skull_E.this.convertLocalToSceneCoordinates(Skull_E.this.getWidth() / 2, Skull_E.this.getHeight() / 2);

                GunFire_E sGunFire_e = new GunFire_E(activity, fireCoordinate[0], fireCoordinate[1], activity.rGunFire_E.getWidth() / 2, activity.rGunFire_E.getHeight() / 2, activity.rGunFire_E,
                        getVertexBufferObjectManager());

                activity.scene.attachChild(sGunFire_e);
                gunFire(sGunFire_e);
            }
        }));
    }


    private void shotCreate() {
        float shotX = 0;
        float shotY = sSkullGun.getY();
        if (Skull_E.this.isFlippedHorizontal()) {
            shotX = sSkullGun.getX() + sSkullGun.getWidth() / 2;
        } else {
            shotX = sSkullGun.getX() + sSkullGun.getWidth() / 4;
        }
        activity.shotCreat(shotX, shotY, Skull_E.this.isFlippedHorizontal());
    }


    private void gunFire(GunFire_E sGunFire_e) {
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

        activity.arrayEnemyGunFire.get(new Random().nextInt(3)).play();

        sGunFire_e.getBody().setLinearVelocity((float) (moveX * 5), (float) (moveY * 5));
        shotCreate();
    }


    @Override
    protected void onManagedUpdate(float pSecondsElapsed) {
        super.onManagedUpdate(pSecondsElapsed);

        String userData = "" + (String) bSkull_EBody.getUserData();

        if (userData.equals("fire") || userData.equals("dead")) {
            gotHit(userData);

            if (this.life <= 0) { // DIE
                this.setIgnoreUpdate(true);
                destroy();
                AnimateDeadSprite();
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
        bSkull_EBody.setUserData("enemy");
        this.stopAnimation(10);
        this.animate(new long[]{ 125, 125 }, 10, 11, false);
    }


    private void destroy() {
        activity.getEngine().runOnUpdateThread(new Runnable() {

            @Override
            public void run() {
                Log.i("LIBC", "S_D_B_0");
                activity.myPhysicsWorld.unregisterPhysicsConnector(physicsConnector);
                Log.i("LIBC", "S_D_B_1");
                activity.myPhysicsWorld.destroyBody(bSkull_EBody);
                Log.i("LIBC", "S_----");

                activity.scene.detachChild(Skull_E.this);
                try {
                    Skull_E.this.dispose();
                }
                catch (AlreadyDisposedException e) {}
                System.gc();
            }
        });
    }


    private void AnimateDeadSprite() {
        final AnimatedSprite dead = new AnimatedSprite(Skull_E.this.getX(), Skull_E.this.getY(), activity.rSkull_E, getVertexBufferObjectManager());
        activity.bloodCreate(dead.getX() - activity.rblood.getWidth() / 2, dead.getY());

        dead.stopAnimation(12);
        dead.setZIndex(1);
        activity.scene.attachChild(dead);
        // activity.scene.sortChildren();

        float x1 = dead.getX();
        float x2 = (heroX) ? activity.sHero1.getX() : activity.sHero2.getX();

        float Direction = x2 - x1;
        if (Direction > 0) {
            dead.setFlippedHorizontal(false);
        } else {
            dead.setFlippedHorizontal(true);
        }

        dead.registerEntityModifier(new DelayModifier(5.0f, new IEntityModifierListener() {

            @Override
            public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {
                activity.runOnUpdateThread(new Runnable() {

                    @Override
                    public void run() {
                        activity.scene.detachChild(sSkullGun);
                        try {
                            sSkullGun.dispose();
                        }
                        catch (AlreadyDisposedException e) {}
                        System.gc();
                    }
                });
            }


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


    private void animateAfterGotHit() {
        DelayModifier delay = new DelayModifier(0.3f, new IEntityModifierListener() {

            @Override
            public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {}


            @Override
            public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                skullStay = true;
                skullStay();
            }
        });
        this.registerEntityModifier(delay);
    }


    private void followHero() {
        float dx = (((heroX) ? (activity.sHero1.getBody().getPosition().x * 32) : (activity.sHero2.getBody().getPosition().x * 32)) - (bSkull_EBody.getPosition().x * 32));
        float dy = (((heroX) ? (activity.sHero1.getBody().getPosition().y * 32) : (activity.sHero2.getBody().getPosition().y * 32)) - (bSkull_EBody.getPosition().y * 32));
        float length = (float) Math.sqrt(dx * dx + dy * dy);

        double angle = 0;
        if (heroX) {
            angle = Math.atan2((activity.sHero1.getBody().getPosition().y * 32) - (bSkull_EBody.getPosition().y * 32),
                    (activity.sHero1.getBody().getPosition().x * 32) - (bSkull_EBody.getPosition().x * 32));
        } else {
            angle = Math.atan2((activity.sHero2.getBody().getPosition().y * 32) - (bSkull_EBody.getPosition().y * 32),
                    (activity.sHero2.getBody().getPosition().x * 32) - (bSkull_EBody.getPosition().x * 32));
        }

        double moveX = Math.cos(angle);
        double moveY = Math.sin(angle);

        float x1 = (bSkull_EBody.getPosition().x * 32);

        if (length > 300) {
            skullRun();
            bSkull_EBody.setLinearVelocity((float) moveX, (float) moveY);
        } else if (length < 300 && length > 210) {
            skullRun();
            bSkull_EBody.setLinearVelocity( -(float) moveX / 10, -(float) moveY / 10);
        } else if (length < 210 && length > 200) {
            skullStay();
            bSkull_EBody.setLinearVelocity(0, 0);
        } else if (length < 200) {
            skullRun();
            bSkull_EBody.setLinearVelocity( -(float) moveX, -(float) moveY);
        }

        float x2 = (heroX) ? (activity.sHero1.getBody().getPosition().x * 32) : (activity.sHero2.getBody().getPosition().x * 32);
        float Direction = x2 - x1;
        if (Direction > 0) {
            this.setFlippedHorizontal(false);
            sSkullGun.setFlippedHorizontal(false);
        } else {
            this.setFlippedHorizontal(true);
            sSkullGun.setFlippedHorizontal(true);
        }

        if (this.isFlippedHorizontal()) {
            float[] GunCoordinate = this.convertLocalToSceneCoordinates(0, 37);
            sSkullGun.setPosition(GunCoordinate[0], GunCoordinate[1]);
            sSkullGun.setRotationCenter(sSkullGun.getWidth() - 10, sSkullGun.getHeight() / 2);
            sSkullGun.setRotation(MathUtils.radToDeg( -(float) Math.sin(angle)));
        } else {
            float[] GunCoordinate = this.convertLocalToSceneCoordinates(14, 37);
            sSkullGun.setPosition(GunCoordinate[0], GunCoordinate[1]);
            sSkullGun.setRotationCenter(10, sSkullGun.getHeight() / 2);
            sSkullGun.setRotation(MathUtils.radToDeg((float) Math.sin(angle)));
        }
    }
}
