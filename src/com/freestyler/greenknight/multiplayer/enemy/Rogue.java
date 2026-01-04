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
 * Oct 30, 2016 03:48:09 PM
 */
public class Rogue extends AnimatedSprite {

    private int              life  = 5;
    private PhysicsConnector physicsConnector;
    private Body             body;
    private Sprite           sGun;
    // Body             bGunFire_EBody;
    private boolean          run   = true;
    private boolean          stay  = true;
    private MultiPlayerGame  activity;

    boolean                  heroX = new Random().nextBoolean();


    private void stayAnimate() {
        run = true;
        if (stay) {
            stay = false;
            this.stopAnimation(6);
            this.animate(new long[]{ 125, 125, 125, 125, 125, 125 }, 6, 11, true);
        }
    }


    private void runAnimate() {
        stay = true;
        if (run) {
            run = false;
            this.stopAnimation(2);
            this.animate(new long[]{ 200, 200, 200, 200 }, 2, 5, true);
        }
    }


    public Rogue(MultiPlayerGame pActivity, float pX, float pY, ITiledTextureRegion pTiledTextureRegion, VertexBufferObjectManager pVertexBufferObjectManager) {
        super(pX, pY, pTiledTextureRegion, pVertexBufferObjectManager);

        activity = pActivity;
        spriteAnimateOption();
        createGun();
        createPhysic();
        preparing();
        gunFireTimer((float) (Math.random() * 3) + 3);

    }


    private void spriteAnimateOption() {
        this.animate(new long[]{ 125, 125, 125, 125, 125, 125 }, 6, 11, true);
        this.setZIndex(2);
        activity.scene.sortChildren();
    }


    private void createGun() {
        sGun = new Sprite(this.getX() / 2, this.getY(), activity.rRougeGun, getVertexBufferObjectManager());
        sGun.setZIndex(3);
        activity.scene.attachChild(sGun);
    }


    private void createPhysic() {
        body = PhysicsFactory.createBoxBody(activity.myPhysicsWorld, this, BodyType.DynamicBody, activity.ENEMY_FIXTURE_DEF);
        PhysicsConnector physicsConnector = new PhysicsConnector(this, body, PhysicsConstants.PIXEL_TO_METER_RATIO_DEFAULT);
        activity.myPhysicsWorld.registerPhysicsConnector(physicsConnector);
        body.setFixedRotation(true);
        body.setUserData("enemy");
        body.setActive(false);
    }


    private void preparing() {
        // To Solve LIBC Errors < We Forced To Add This In Any EnemyClass < Finally not solved Really But Let Us To Play Longer
        this.registerEntityModifier(new DelayModifier(0.75f, new IEntityModifierListener() {

            @Override
            public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {
                Rogue.this.setAlpha(0.5f);
                sGun.setAlpha(0.5f);
            }


            @Override
            public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                Rogue.this.setAlpha(1.0f);
                sGun.setAlpha(1.0f);
                body.setActive(true);
            }
        }));
    }


    private void gunFireTimer(float pTimerSeconds) {
        this.registerUpdateHandler(new TimerHandler(pTimerSeconds, true, new ITimerCallback() { // GUNFIRE

            @Override
            public void onTimePassed(TimerHandler pTimerHandler) {
                makeThreeGunFire();
            }
        }));
    }


    private void makeThreeGunFire() {
        TimerHandler time = new TimerHandler(0.5f, true, new ITimerCallback() { // GUNFIRE

            int index = 0;


            @Override
            public void onTimePassed(TimerHandler pTimerHandler) {
                index += 1;
                float[] fireCoordinate = Rogue.this.convertLocalToSceneCoordinates(Rogue.this.getWidth() / 2, Rogue.this.getHeight() / 2);

                GunFire_E sGunFire_e = new GunFire_E(activity, fireCoordinate[0], fireCoordinate[1], activity.rGunFire_E.getWidth() / 2, activity.rGunFire_E.getHeight() / 2, activity.rGunFire_E,
                        getVertexBufferObjectManager());

                activity.scene.attachChild(sGunFire_e);
                gunFire(sGunFire_e);
                if (index >= 3) {
                    Rogue.this.unregisterUpdateHandler(pTimerHandler);
                }
            }
        });
        this.registerUpdateHandler(time);
    }


    private void shotCreate() {
        float shotX = 0;
        float shotY = sGun.getY();
        if (Rogue.this.isFlippedHorizontal()) {
            shotX = sGun.getX() + sGun.getWidth() / 2;
        } else {
            shotX = sGun.getX() + sGun.getWidth() / 4;
        }
        activity.shotCreat(shotX, shotY, Rogue.this.isFlippedHorizontal());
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

        String userData = "" + (String) body.getUserData();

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
        body.setUserData("enemy");
        this.stopAnimation(0);
        this.animate(new long[]{ 125, 125 }, 0, 1, false);
    }


    private void destroy() {
        activity.getEngine().runOnUpdateThread(new Runnable() {

            @Override
            public void run() {
                Log.i("LIBC", "S_D_B_0");
                activity.myPhysicsWorld.unregisterPhysicsConnector(physicsConnector);
                Log.i("LIBC", "S_D_B_1");
                activity.myPhysicsWorld.destroyBody(body);
                Log.i("LIBC", "S_----");

                activity.scene.detachChild(Rogue.this);
                try {
                    Rogue.this.dispose();
                }
                catch (AlreadyDisposedException e) {}
                System.gc();
            }
        });
    }


    private void AnimateDeadSprite() {
        final AnimatedSprite dead = new AnimatedSprite(Rogue.this.getX(), Rogue.this.getY(), activity.rRouge, getVertexBufferObjectManager());
        activity.bloodCreate(dead.getX() - activity.rblood.getWidth() / 2, dead.getY());

        dead.stopAnimation(13);
        dead.setZIndex(1);
        activity.scene.attachChild(dead);
        //  activity.scene.sortChildren();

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
                        activity.scene.detachChild(sGun);
                        try {
                            sGun.dispose();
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
                stay = true;
                stayAnimate();
            }
        });
        this.registerEntityModifier(delay);
    }


    private void followHero() {
        float dx = (((heroX) ? (activity.sHero1.getBody().getPosition().x * 32) : (activity.sHero2.getBody().getPosition().x * 32)) - (body.getPosition().x * 32));
        float dy = (((heroX) ? (activity.sHero1.getBody().getPosition().y * 32) : (activity.sHero2.getBody().getPosition().y * 32)) - (body.getPosition().y * 32));
        float length = (float) Math.sqrt(dx * dx + dy * dy);

        double angle = 0;
        if (heroX) {
            angle = Math.atan2((activity.sHero1.getBody().getPosition().y * 32) - (body.getPosition().y * 32),
                    (activity.sHero1.getBody().getPosition().x * 32) - (body.getPosition().x * 32));
        } else {
            angle = Math.atan2((activity.sHero2.getBody().getPosition().y * 32) - (body.getPosition().y * 32),
                    (activity.sHero2.getBody().getPosition().x * 32) - (body.getPosition().x * 32));
        }

        double moveX = Math.cos(angle);
        double moveY = Math.sin(angle);

        float x1 = (body.getPosition().x * 32);

        if (length > 300) {
            runAnimate();
            body.setLinearVelocity((float) moveX, (float) moveY);
        } else if (length < 300 && length > 210) {
            runAnimate();
            body.setLinearVelocity( -(float) moveX / 10, -(float) moveY / 10);
        } else if (length < 210 && length > 200) {
            stayAnimate();
            body.setLinearVelocity(0, 0);
        } else if (length < 200) {
            runAnimate();
            body.setLinearVelocity( -(float) moveX, -(float) moveY);
        }

        float x2 = (heroX) ? (activity.sHero1.getBody().getPosition().x * 32) : (activity.sHero2.getBody().getPosition().x * 32);
        float Direction = x2 - x1;
        if (Direction > 0) {
            this.setFlippedHorizontal(false);
            sGun.setFlippedHorizontal(false);
        } else {
            this.setFlippedHorizontal(true);
            sGun.setFlippedHorizontal(true);
        }

        if (this.isFlippedHorizontal()) {
            float[] GunCoordinate = this.convertLocalToSceneCoordinates(0, 37);
            sGun.setPosition(GunCoordinate[0], GunCoordinate[1]);
            sGun.setRotationCenter(sGun.getWidth() - 10, sGun.getHeight() / 2);
            sGun.setRotation(MathUtils.radToDeg( -(float) Math.sin(angle)));
        } else {
            float[] GunCoordinate = this.convertLocalToSceneCoordinates(14, 37);
            sGun.setPosition(GunCoordinate[0], GunCoordinate[1]);
            sGun.setRotationCenter(10, sGun.getHeight() / 2);
            sGun.setRotation(MathUtils.radToDeg((float) Math.sin(angle)));
        }
    }
}
