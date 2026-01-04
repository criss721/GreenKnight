package com.freestyler.greenknight.criss;

import org.andengine.entity.IEntity;
import org.andengine.entity.modifier.AlphaModifier;
import org.andengine.entity.modifier.LoopEntityModifier;
import org.andengine.entity.modifier.SequenceEntityModifier;
import org.andengine.entity.sprite.AnimatedSprite;
import org.andengine.extension.physics.box2d.PhysicsConnector;
import org.andengine.extension.physics.box2d.PhysicsFactory;
import org.andengine.extension.physics.box2d.util.constants.PhysicsConstants;
import org.andengine.opengl.texture.region.ITiledTextureRegion;
import org.andengine.opengl.vbo.VertexBufferObjectManager;
import org.andengine.util.modifier.IModifier;
import org.andengine.util.modifier.IModifier.IModifierListener;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef.BodyType;
import android.util.Log;


/**
 * @author Javad
 * Oct 25, 2016 12:20:22 AM
 */
public class Hero extends AnimatedSprite {

    public float             speed      = 10f;        // max 10.0f  < 2.5f
    public float             fireTime   = 0.25f;      // max 0.25f  < 1.25f
    public int               gunPower   = 1;
    public int               spellPower = 5;
    public int               life       = 10;
    public int               reLifeTime = 250;        // max 300 < 3000
    public int               grab       = 175;        // max 175 < 25
    private boolean          hurt       = true;
    private boolean          heroStay, heroRun = true;
    private Body             bHeroBody;
    private BaseActivityGame activity;


    public void heroStay() {
        heroRun = true;
        if (heroStay) {
            heroStay = false;
            this.stopAnimation(4);
            this.animate(new long[]{ 125, 125, 125, 125 }, 4, 7, true);
        }
    }


    public void heroRun() {
        heroStay = true;
        if (heroRun) {
            heroRun = false;
            this.stopAnimation(0);
            this.animate(new long[]{ 125, 125, 125, 125 }, 0, 3, true);
        }
    }


    public Body getBody() {
        return bHeroBody;
    }


    private void setOptions() {
        //speed = (2.5f + G.preferences.getFloat("G_SPEED", G.DEFULT_SPEED) * 0.75f);
        //fireTime = (1.25f - G.preferences.getFloat("G_GUN", G.DEFULT_GUN) * 0.1f);
        //reLifeTime = (3000 - (int) (G.preferences.getFloat("G_RELIFE", G.DEFULT_RELIFE) * 180));
        //grab = (25 + (int) (G.preferences.getFloat("G_GRAB", G.DEFULT_GRAB) * 10));
        speed = (2.5f + PrefSecure.getFloat("G_SPEED", G.DEFULT_SPEED) * 0.75f);
        fireTime = (1.25f - PrefSecure.getFloat("G_GUN", G.DEFULT_GUN) * 0.1f);
        reLifeTime = (3000 - (int) (PrefSecure.getFloat("G_RELIFE", G.DEFULT_RELIFE) * 180));
        grab = (25 + (int) (PrefSecure.getFloat("G_GRAB", G.DEFULT_GRAB) * 10));
    }


    /*########################################################################################################
     *# ---------------- FROM HERE TO THE END , ALL CRASS NEED TO CLEAR AND BE MORE READABLE ----------------#
     *########################################################################################################
     */

    public Hero(BaseActivityGame pActivity, float pX, float pY, ITiledTextureRegion pTiledTextureRegion, VertexBufferObjectManager pVertexBufferObjectManager) {
        super(pX, pY, pTiledTextureRegion, pVertexBufferObjectManager);

        activity = pActivity;

        spriteAnimateOption();
        cretePhysic();
        setOptions();
    }


    private void spriteAnimateOption() {
        this.animate(new long[]{ 125, 125, 125, 125, }, 4, 7, true);
        this.setZIndex(10);
    }


    private void cretePhysic() {
        Log.d("LIBC", "IS CRASH 1");
        bHeroBody = PhysicsFactory.createBoxBody(activity.myPhysicsWorld, this, BodyType.DynamicBody, activity.HERO_FIXTURE_DEF);
        Log.d("LIBC", "---------");
        PhysicsConnector physicsConnector = new PhysicsConnector(this, bHeroBody, PhysicsConstants.PIXEL_TO_METER_RATIO_DEFAULT);
        activity.myPhysicsWorld.registerPhysicsConnector(physicsConnector);
        bHeroBody.setFixedRotation(true);
        bHeroBody.setUserData("hero");
    }


    @Override
    protected void onManagedUpdate(float pSecondsElapsed) {
        super.onManagedUpdate(pSecondsElapsed);

        String userData = "" + (String) bHeroBody.getUserData();

        if (userData.equals("hurt") && hurt && this.life > 0) {

            hurt = false;
            SequenceEntityModifier sequence = new SequenceEntityModifier(new AlphaModifier(0.25f, 0.9f, 0.3f), new AlphaModifier(0.25f, 0.3f, 0.9f));
            LoopEntityModifier loop = new LoopEntityModifier(sequence, 9);
            loop.setAutoUnregisterWhenFinished(true);

            final AnimatedSprite hurtSprite = new AnimatedSprite(this.getX(), this.getY(), activity.rHero, getVertexBufferObjectManager());
            hurtSprite.stopAnimation(10);
            if (this.isFlippedHorizontal()) {
                hurtSprite.setFlippedHorizontal(true);
            } else {
                hurtSprite.setFlippedHorizontal(false);
            }
            activity.scene.attachChild(hurtSprite);

            hurtSprite.registerEntityModifier(loop);
            this.registerEntityModifier(loop);
            activity.sHeroGun.registerEntityModifier(loop);

            loop.addModifierListener(new IModifierListener<IEntity>() {

                @Override
                public void onModifierStarted(IModifier<IEntity> pModifier, IEntity pItem) {
                    G.vibre.vibrate(45);
                    activity.soundHeroHit.play();
                    activity.gotHit++;
                    //activity.editor.putInt("HURT", G.preferences.getInt("HURT", 0) + 1);
                    //activity.editor.commit();
                    PrefSecure.put(activity.editor, "HURT", PrefSecure.getInt("HURT", 0) + 1);
                    Hero.this.life = Hero.this.life - 1;
                    activity.HUDManager(Hero.this.life, ((Integer) activity.sCoinCount.getUserData()), ((Integer) activity.sKillCount.getUserData()));
                }


                @Override
                public void onModifierFinished(IModifier<IEntity> pModifier, IEntity pItem) {
                    Hero.this.setAlpha(1);
                    //facePhysicsConnector.getBody().setUserData("hero");
                    bHeroBody.setUserData("hero");
                    hurt = true;
                    activity.getEngine().runOnUpdateThread(new Runnable() {

                        @Override
                        public void run() {
                            activity.scene.detachChild(hurtSprite);
                            try {
                                hurtSprite.dispose();
                            }
                            catch (AlreadyDisposedException e) {}
                            System.gc();
                        }
                    });
                    if (Hero.this.life == 0) {
                        activity.soundHeroDie.play();
                        activity.HUD.setChildScene(activity.pauseScene(0), false, true, true);
                        activity.scene.setChildScene(activity.pauseScene(2), false, true, true);
                    }
                }
            });
        }

        if (this.life <= 0) {
            this.setAlpha(1);
            this.stopAnimation(11);
        }

        if (this.isFlippedHorizontal()) {
            float[] GunCoordinate = this.convertLocalToSceneCoordinates((activity.sHero.getWidth() - 22) - activity.sHeroGun.getWidth(), 44);
            activity.sHeroGun.setPosition(GunCoordinate[0], GunCoordinate[1]);
            activity.sHeroGun.setRotationCenter(activity.sHeroGun.getWidth() - 10, activity.sHeroGun.getHeight() / 2);
        } else {
            float[] GunCoordinate = this.convertLocalToSceneCoordinates(22, 44);
            activity.sHeroGun.setPosition(GunCoordinate[0], GunCoordinate[1]);
            activity.sHeroGun.setRotationCenter(10, activity.sHeroGun.getHeight() / 2);
        }
    }
}
