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
public class Gobline_E extends AnimatedSprite {

    private int              life        = 5;
    private PhysicsConnector physicsConnector;
    private Body             bGobline_EBody;
    private Sprite           sGoblineGun;

    private boolean          goblineRun  = true;
    private boolean          goblineStay = true;
    private MultiPlayerGame  activity;

    boolean                  heroX       = new Random().nextBoolean();


    private void goblineStay() {
        goblineRun = true;
        if (goblineStay) {
            goblineStay = false;
            this.stopAnimation(3);
            this.animate(new long[]{ 125, 125, 125, 125, 125, 125 }, 3, 8, true);
        }
    }


    private void goblineRun() {
        goblineStay = true;
        if (goblineRun) {
            goblineRun = false;
            this.stopAnimation(9);
            this.animate(new long[]{ 200, 200, 200, 200 }, 9, 12, true);
        }
    }


    public Gobline_E(MultiPlayerGame pActivity, float pX, float pY, ITiledTextureRegion pTiledTextureRegion, VertexBufferObjectManager pVertexBufferObjectManager) {
        super(pX, pY, pTiledTextureRegion, pVertexBufferObjectManager);

        activity = pActivity;
        spriteAnimateOption();
        createGun();
        createPhysic();
        preparing();
        gunFireTimer((float) (Math.random() * 3) + 2);

    }


    private void spriteAnimateOption() {
        this.animate(new long[]{ 125, 125, 125, 125, 125, 125 }, 3, 8, true);
        this.setZIndex(2);
        activity.scene.sortChildren();
    }


    private void createGun() {
        sGoblineGun = new Sprite(this.getX() / 2, this.getY(), activity.rGoblineGun, getVertexBufferObjectManager());
        sGoblineGun.setZIndex(3);
        activity.scene.attachChild(sGoblineGun);
    }


    private void createPhysic() {
        bGobline_EBody = PhysicsFactory.createBoxBody(activity.myPhysicsWorld, this, BodyType.DynamicBody, activity.ENEMY_FIXTURE_DEF);
        PhysicsConnector physicsConnector = new PhysicsConnector(this, bGobline_EBody, PhysicsConstants.PIXEL_TO_METER_RATIO_DEFAULT);
        activity.myPhysicsWorld.registerPhysicsConnector(physicsConnector);
        bGobline_EBody.setFixedRotation(true);
        bGobline_EBody.setUserData("enemy");
        bGobline_EBody.setActive(false);
    }


    private void preparing() {
        // To Solve LIBC Errors < We Forced To Add This In Any EnemyClass < Finally not solved Really But Let Us To Play Longer
        this.registerEntityModifier(new DelayModifier(0.75f, new IEntityModifierListener() {

            @Override
            public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {
                Gobline_E.this.setAlpha(0.5f);
                sGoblineGun.setAlpha(0.5f);
            }


            @Override
            public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                Gobline_E.this.setAlpha(1.0f);
                sGoblineGun.setAlpha(1.0f);
                bGobline_EBody.setActive(true);
            }
        }));
    }


    private void gunFireTimer(float pTimerSeconds) {
        this.registerUpdateHandler(new TimerHandler(pTimerSeconds, true, new ITimerCallback() { // GUNFIRE

            @Override
            public void onTimePassed(TimerHandler pTimerHandler) {
                float[] fireCoordinate = Gobline_E.this.convertLocalToSceneCoordinates(Gobline_E.this.getWidth() / 2, Gobline_E.this.getHeight() / 2);

                float x = fireCoordinate[0];
                float y = fireCoordinate[1];

                GunFire_E sGunFire_e1 = new GunFire_E(activity, x, y, activity.rGunFire_E.getWidth() / 2, activity.rGunFire_E.getHeight() / 2, activity.rGunFire_E, getVertexBufferObjectManager());
                GunFire_E sGunFire_e2 = new GunFire_E(activity, x, y, activity.rGunFire_E.getWidth() / 2, activity.rGunFire_E.getHeight() / 2, activity.rGunFire_E, getVertexBufferObjectManager());
                GunFire_E sGunFire_e3 = new GunFire_E(activity, x, y, activity.rGunFire_E.getWidth() / 2, activity.rGunFire_E.getHeight() / 2, activity.rGunFire_E, getVertexBufferObjectManager());

                activity.scene.attachChild(sGunFire_e1);
                activity.scene.attachChild(sGunFire_e2);
                activity.scene.attachChild(sGunFire_e3);
                gunFire(sGunFire_e1, sGunFire_e2, sGunFire_e3);
            }
        }));
    }


    private void shotCreate() {
        float shotX = 0;
        float shotY = sGoblineGun.getY();
        if (Gobline_E.this.isFlippedHorizontal()) {
            shotX = sGoblineGun.getX() + sGoblineGun.getWidth() / 2;
        } else {
            shotX = sGoblineGun.getX() + sGoblineGun.getWidth() / 4;
        }
        activity.shotCreat(shotX, shotY, Gobline_E.this.isFlippedHorizontal());
    }


    private void gunFire(GunFire_E sGunFire_e1, GunFire_E sGunFire_e2, GunFire_E sGunFire_e3) {
        double angle = 0;
        if (heroX) {
            angle = Math.atan2((activity.sHero1.getBody().getPosition().y * 32) - (sGunFire_e1.getBody().getPosition().y * 32),
                    (activity.sHero1.getBody().getPosition().x * 32) - (sGunFire_e1.getBody().getPosition().x * 32));
        } else {
            angle = Math.atan2((activity.sHero2.getBody().getPosition().y * 32) - (sGunFire_e1.getBody().getPosition().y * 32),
                    (activity.sHero2.getBody().getPosition().x * 32) - (sGunFire_e1.getBody().getPosition().x * 32));

        }

        double moveX1 = Math.cos(angle);
        double moveY1 = Math.sin(angle);

        double moveX2 = Math.cos(angle + 0.25d);
        double moveY2 = Math.sin(angle + 0.25d);

        double moveX3 = Math.cos(angle - 0.25d);
        double moveY3 = Math.sin(angle - 0.25d);

        activity.arrayEnemyGunFire.get(new Random().nextInt(3)).play();

        sGunFire_e1.getBody().setLinearVelocity((float) (moveX1 * 5), (float) (moveY1 * 5));
        sGunFire_e2.getBody().setLinearVelocity((float) (moveX2 * 5), (float) (moveY2 * 5));
        sGunFire_e3.getBody().setLinearVelocity((float) (moveX3 * 5), (float) (moveY3 * 5));
        shotCreate();
    }


    @Override
    protected void onManagedUpdate(float pSecondsElapsed) {
        super.onManagedUpdate(pSecondsElapsed);

        String userData = "" + (String) bGobline_EBody.getUserData();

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
        bGobline_EBody.setUserData("enemy");
        this.stopAnimation(0);
        this.animate(new long[]{ 100, 100, 100 }, 0, 2, false);
    }


    private void destroy() {
        activity.getEngine().runOnUpdateThread(new Runnable() {

            @Override
            public void run() {
                Log.i("LIBC", "S_D_B_0");
                activity.myPhysicsWorld.unregisterPhysicsConnector(physicsConnector);
                Log.i("LIBC", "S_D_B_1");
                activity.myPhysicsWorld.destroyBody(bGobline_EBody);
                Log.i("LIBC", "S_----");

                activity.scene.detachChild(Gobline_E.this);
                try {
                    Gobline_E.this.dispose();
                }
                catch (AlreadyDisposedException e) {}
                System.gc();
            }
        });
    }


    private void AnimateDeadSprite() {
        final AnimatedSprite dead = new AnimatedSprite(Gobline_E.this.getX(), Gobline_E.this.getY(), activity.rGobline_E, getVertexBufferObjectManager());
        activity.bloodCreate(dead.getX() - activity.rblood.getWidth() / 2, dead.getY());

        dead.stopAnimation(13);
        dead.setZIndex(1);
        activity.scene.attachChild(dead);
        //activity.scene.sortChildren();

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
                        activity.scene.detachChild(sGoblineGun);
                        try {
                            sGoblineGun.dispose();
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
                goblineStay = true;
                goblineStay();
            }
        });
        this.registerEntityModifier(delay);
    }


    private void followHero() {
        float dx = (((heroX) ? (activity.sHero1.getBody().getPosition().x * 32) : (activity.sHero2.getBody().getPosition().x * 32)) - (bGobline_EBody.getPosition().x * 32));
        float dy = (((heroX) ? (activity.sHero1.getBody().getPosition().y * 32) : (activity.sHero2.getBody().getPosition().y * 32)) - (bGobline_EBody.getPosition().y * 32));
        float length = (float) Math.sqrt(dx * dx + dy * dy);

        double angle = 0;
        if (heroX) {
            angle = Math.atan2((activity.sHero1.getBody().getPosition().y * 32) - (bGobline_EBody.getPosition().y * 32),
                    (activity.sHero1.getBody().getPosition().x * 32) - (bGobline_EBody.getPosition().x * 32));
        } else {
            angle = Math.atan2((activity.sHero2.getBody().getPosition().y * 32) - (bGobline_EBody.getPosition().y * 32),
                    (activity.sHero2.getBody().getPosition().x * 32) - (bGobline_EBody.getPosition().x * 32));
        }

        double moveX = Math.cos(angle);
        double moveY = Math.sin(angle);

        float x1 = (bGobline_EBody.getPosition().x * 32);

        if (length > 300) {
            goblineRun();
            bGobline_EBody.setLinearVelocity((float) moveX, (float) moveY);
        } else if (length < 300 && length > 210) {
            goblineRun();
            bGobline_EBody.setLinearVelocity( -(float) moveX / 10, -(float) moveY / 10);
        } else if (length < 210 && length > 200) {
            goblineStay();
            bGobline_EBody.setLinearVelocity(0, 0);
        } else if (length < 200) {
            goblineRun();
            bGobline_EBody.setLinearVelocity( -(float) moveX, -(float) moveY);
        }

        float x2 = (heroX) ? (activity.sHero1.getBody().getPosition().x * 32) : (activity.sHero2.getBody().getPosition().x * 32);
        float Direction = x2 - x1;
        if (Direction > 0) {
            this.setFlippedHorizontal(false);
            sGoblineGun.setFlippedHorizontal(false);
        } else {
            this.setFlippedHorizontal(true);
            sGoblineGun.setFlippedHorizontal(true);
        }

        if (this.isFlippedHorizontal()) {
            float[] GunCoordinate = this.convertLocalToSceneCoordinates(0, 47);
            sGoblineGun.setPosition(GunCoordinate[0], GunCoordinate[1]);
            sGoblineGun.setRotationCenter(sGoblineGun.getWidth() - 10, sGoblineGun.getHeight() / 2);
            sGoblineGun.setRotation(MathUtils.radToDeg( -(float) Math.sin(angle)));
        } else {
            float[] GunCoordinate = this.convertLocalToSceneCoordinates(30, 47);
            sGoblineGun.setPosition(GunCoordinate[0], GunCoordinate[1]);
            sGoblineGun.setRotationCenter(10, sGoblineGun.getHeight() / 2);
            sGoblineGun.setRotation(MathUtils.radToDeg((float) Math.sin(angle)));
        }
    }
}
