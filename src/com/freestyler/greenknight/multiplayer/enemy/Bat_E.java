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
 * Oct 26, 2016 1:07:31 AM
 */
public class Bat_E extends AnimatedSprite {

    private int              life  = 3;
    private int              speed = 2;
    private Body             bBat_EBody;
    private PhysicsConnector physicsConnector;
    private MultiPlayerGame  activity;

    boolean                  heroX = new Random().nextBoolean();


    public Bat_E(MultiPlayerGame pActvity, float pX, float pY, ITiledTextureRegion pTiledTextureRegion, VertexBufferObjectManager pVertexBufferObjectManager) {
        super(pX, pY, pTiledTextureRegion, pVertexBufferObjectManager);

        activity = pActvity;

        cretePhysic();
        spriteAnimateOption();
        preparing();
    }


    private void cretePhysic() {
        bBat_EBody = PhysicsFactory.createBoxBody(activity.myPhysicsWorld, this, BodyType.DynamicBody, activity.ENEMY_FLY_FIXTURE_DEF);
        physicsConnector = new PhysicsConnector(this, bBat_EBody, PhysicsConstants.PIXEL_TO_METER_RATIO_DEFAULT);
        activity.myPhysicsWorld.registerPhysicsConnector(physicsConnector);
        bBat_EBody.setFixedRotation(true);
        bBat_EBody.setUserData("enemy");
        bBat_EBody.setActive(false);
    }


    private void spriteAnimateOption() {
        this.animate(new long[]{ 75, 75, 75, 75, 75, 75 }, 0, 5, true);
        this.setZIndex(4);
        activity.scene.sortChildren();
    }


    private void preparing() {
        // To Solve LIBC Errors < We Forced To Add This In Any EnemyClass < Finally not solved Really But Let Us To Play Longer
        this.registerEntityModifier(new DelayModifier(0.75f, new IEntityModifierListener() {

            @Override
            public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {
                Bat_E.this.setAlpha(0.5f);
            }


            @Override
            public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                Bat_E.this.setAlpha(1.0f);
                bBat_EBody.setActive(true);
            }
        }));
    }


    @Override
    protected void onManagedUpdate(float pSecondsElapsed) {
        super.onManagedUpdate(pSecondsElapsed);

        String userData = "" + (String) bBat_EBody.getUserData();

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
        activity.arrayEnemyHit.get(new Random().nextInt(3 - 2 + 1) + 2).play();
        if (userData.equals("fire")) {
            this.life = this.life - activity.sHero1.gunPower;
        } else if (userData.equals("dead")) {
            this.life = this.life - activity.sHero1.spellPower;
        }
        bBat_EBody.setUserData("enemy");
        this.stopAnimation(8);
        this.animate(new long[]{ 150, 150 }, 8, 9, false);
    }


    private void destroy() {
        this.stopAnimation(7);
        activity.getEngine().runOnUpdateThread(new Runnable() {

            @Override
            public void run() {
                Log.i("LIBC", "L_D_B_0");
                bBat_EBody.setActive(false);

                //myPhysicsWorld.unregisterPhysicsConnector(facePhysicsConnector);
                activity.myPhysicsWorld.unregisterPhysicsConnector(physicsConnector);
                Log.i("LIBC", "L_D_B_1");
                //myPhysicsWorld.destroyBody(facePhysicsConnector.getBody());
                activity.myPhysicsWorld.destroyBody(bBat_EBody);
                Log.i("LIBC", "L_----");

                //scene.unregisterTouchArea(myGunFire.this);
                activity.scene.detachChild(Bat_E.this);
                try {
                    Bat_E.this.dispose();
                }
                catch (AlreadyDisposedException e) {}
                System.gc();
            }
        });
    }


    private void AnimateDeadSprite() {
        final AnimatedSprite dead = new AnimatedSprite(Bat_E.this.getX(), Bat_E.this.getY(), activity.rBat_E, getVertexBufferObjectManager());
        activity.bloodCreate(dead.getX() - activity.rblood.getWidth() / 2, dead.getY() - activity.rblood.getHeight() / 2);
        dead.stopAnimation(7);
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


    private void animateAfterGotHit() {
        DelayModifier delay = new DelayModifier(0.3f, new IEntityModifierListener() { // after hot hit and animate , need to continue Animate again

            @Override
            public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {}


            @Override
            public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                Bat_E.this.stopAnimation(0);
                Bat_E.this.animate(new long[]{ 75, 75, 75, 75, 75, 75 }, 0, 5, true);
            }
        });
        this.registerEntityModifier(delay);
    }


    private void followHero() {
        double angle = 0;
        if (heroX) {
            angle = Math.atan2((activity.sHero1.getBody().getPosition().y * 32) - (bBat_EBody.getPosition().y * 32),
                    (activity.sHero1.getBody().getPosition().x * 32) - (bBat_EBody.getPosition().x * 32));
        } else {
            angle = Math.atan2((activity.sHero2.getBody().getPosition().y * 32) - (bBat_EBody.getPosition().y * 32),
                    (activity.sHero2.getBody().getPosition().x * 32) - (bBat_EBody.getPosition().x * 32));
        }

        double moveX = Math.cos(angle);
        double moveY = Math.sin(angle);

        float x1 = (bBat_EBody.getPosition().x * 32);

        bBat_EBody.setLinearVelocity((float) (moveX * Bat_E.this.speed), (float) (moveY * Bat_E.this.speed));

        float x2 = (heroX) ? (activity.sHero1.getBody().getPosition().x * 32) : (activity.sHero2.getBody().getPosition().x * 32);

        float Direction = x2 - x1;
        if (Direction > 0) {
            this.setFlippedHorizontal(false);
        } else {
            this.setFlippedHorizontal(true);
        }
    }
}
