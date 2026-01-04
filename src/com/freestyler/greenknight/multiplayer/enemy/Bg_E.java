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
 * Oct 26, 2016 12:00:24 AM
 */
public class Bg_E extends AnimatedSprite {

    private int              life  = 4;
    private Body             bBg_EBody;
    private PhysicsConnector physicsConnector;
    private MultiPlayerGame  activity;

    boolean                  heroX = new Random().nextBoolean();


    public Bg_E(MultiPlayerGame pActivity, float pX, float pY, ITiledTextureRegion pTiledTextureRegion, VertexBufferObjectManager pVertexBufferObjectManager) {
        super(pX, pY, pTiledTextureRegion, pVertexBufferObjectManager);

        activity = pActivity;

        cretePhysic();
        spriteAnimateOption();
        preparing();

    }


    private void cretePhysic() {
        bBg_EBody = PhysicsFactory.createBoxBody(activity.myPhysicsWorld, this, BodyType.DynamicBody, activity.ENEMY_FIXTURE_DEF);
        physicsConnector = new PhysicsConnector(this, bBg_EBody, PhysicsConstants.PIXEL_TO_METER_RATIO_DEFAULT);
        activity.myPhysicsWorld.registerPhysicsConnector(physicsConnector);

        bBg_EBody.setFixedRotation(true);
        bBg_EBody.setUserData("enemy");
        bBg_EBody.setActive(false);
    }


    private void spriteAnimateOption() {
        this.animate(new long[]{ 125, 125, 125, 125, 125, 125 }, 0, 5, true);
        this.setZIndex(2);
        activity.scene.sortChildren();
    }


    private void preparing() {
        // To Solve LIBC Errors < We Forced To Add This In Any EnemyClass < Finally not solved Really But Let Us To Play Longer
        this.registerEntityModifier(new DelayModifier(0.75f, new IEntityModifierListener() {

            @Override
            public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {
                Bg_E.this.setAlpha(0.5f);
            }


            @Override
            public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                Bg_E.this.setAlpha(1.0f);
                bBg_EBody.setActive(true);
            }
        }));
    }


    @Override
    protected void onManagedUpdate(float pSecondsElapsed) {
        super.onManagedUpdate(pSecondsElapsed);

        String userData = "" + (String) bBg_EBody.getUserData();

        if (userData.equals("fire") || userData.equals("dead")) {
            gotHit(userData);
            if (this.life <= 0) { // DIE
                Bg_E.this.setIgnoreUpdate(true);
                createChild(destroy());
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

        bBg_EBody.setUserData("enemy");
        this.stopAnimation(6);
        this.animate(new long[]{ 150, 150, 150 }, 6, 8, false);
    }


    private AnimatedSprite destroy() {
        activity.HUD_KillCounter();
        activity.getEngine().runOnUpdateThread(new Runnable() {

            @Override
            public void run() {
                Log.i("LIBC", "B_D_B_0");
                // bBg_EBody.setActive(false);
                activity.myPhysicsWorld.unregisterPhysicsConnector(physicsConnector);
                Log.i("LIBC", "B_D_B_1");
                activity.myPhysicsWorld.destroyBody(bBg_EBody);
                Log.i("LIBC", "B_----");

                //scene.unregisterTouchArea(myGunFire.this);
                activity.scene.detachChild(Bg_E.this);
                try {
                    Bg_E.this.dispose();
                }
                catch (AlreadyDisposedException e) {}
                System.gc();
            }
        });

        AnimatedSprite dead = new AnimatedSprite(Bg_E.this.getX(), Bg_E.this.getY(), activity.rBg_E, getVertexBufferObjectManager());
        dead.animate(new long[]{ 100, 100, 100, 100, 100, 100, 100, 100, 100 }, 8, 16, false);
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

        return dead;

    }


    private void createChild(final AnimatedSprite dead) {
        DelayModifier delay = new DelayModifier(0.4f, new IEntityModifierListener() {

            @Override
            public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {}


            @Override
            public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {

                /*###############################################################################################
                 *# ---------------- WHY THIS LINES GONE US TO GET MORE CRASH FROM (SIGSEGV-LIBC) --------------#
                 *#___________________But I Fixed It With Add 0.75f Delay in Any EnemySpriteClass ! ____________#
                 *###############################################################################################
                 */

                activity.enemy_lg(dead.getX(), dead.getY());
                activity.enemy_lg(dead.getX() - 32, dead.getY());
                activity.enemy_lg(dead.getX() + 32, dead.getY() + 32);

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
        });
        dead.registerEntityModifier(delay);
    }


    private void animateAfterGotHit() {
        DelayModifier delay = new DelayModifier(0.3f, new IEntityModifierListener() {

            @Override
            public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {}


            @Override
            public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                Bg_E.this.stopAnimation(0);
                Bg_E.this.animate(new long[]{ 125, 125, 125, 125, 125, 125 }, 0, 5, true);
            }
        });
        this.registerEntityModifier(delay);
    }


    private void followHero() {
        double angle = 0;
        if (heroX) {
            angle = Math.atan2((activity.sHero1.getBody().getPosition().y * 32) - (bBg_EBody.getPosition().y * 32),
                    (activity.sHero1.getBody().getPosition().x * 32) - (bBg_EBody.getPosition().x * 32));
        } else {
            angle = Math.atan2((activity.sHero2.getBody().getPosition().y * 32) - (bBg_EBody.getPosition().y * 32),
                    (activity.sHero2.getBody().getPosition().x * 32) - (bBg_EBody.getPosition().x * 32));
        }

        double moveX = Math.cos(angle);
        double moveY = Math.sin(angle);

        float x1 = (bBg_EBody.getPosition().x * 32);

        bBg_EBody.setLinearVelocity((float) moveX, (float) moveY);

        float x2 = (heroX) ? (activity.sHero1.getBody().getPosition().x * 32) : (activity.sHero2.getBody().getPosition().x * 32);

        float Direction = x2 - x1;
        if (Direction > 0) {
            this.setFlippedHorizontal(false);
        } else {
            this.setFlippedHorizontal(true);
        }
    }
}
