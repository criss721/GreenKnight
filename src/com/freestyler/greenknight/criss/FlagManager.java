package com.freestyler.greenknight.criss;

import java.util.ArrayList;
import org.andengine.entity.modifier.JumpModifier;
import org.andengine.entity.modifier.LoopEntityModifier;
import org.andengine.entity.sprite.AnimatedSprite;
import org.andengine.input.touch.TouchEvent;


/**
 * @author Javad
 * Nov 5, 2016 6:00:49 PM
 */
public class FlagManager {

    private BaseActivityMenu                     mActivity;
    private ArrayList<AnimatedSprite>            arrayPlace;
    public ArrayList<AnimatedSprite>             arrayFlag;
    private ArrayList<ArrayList<AnimatedSprite>> arrayStars;
    public static FlagManager                    flagmanager;


    public void crateFlagOnMenu(final BaseActivityMenu pActivity) {
        flagmanager = this;
        mActivity = pActivity;
        arrayFlag = new ArrayList<AnimatedSprite>();
        arrayPlace = new ArrayList<AnimatedSprite>();
        arrayStars = new ArrayList<ArrayList<AnimatedSprite>>();

        arrayFlag.add(new AnimatedSprite(24, 215, pActivity.rFlag, pActivity.getEngine().getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp()) {
                    pActivity.levelLoad = 1;
                    flagAnimate(this);
                }
                return true;
            };
        });

        arrayFlag.add(new AnimatedSprite(100, 250, pActivity.rFlag, pActivity.getEngine().getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp()) {
                    pActivity.levelLoad = 2;
                    flagAnimate(this);
                }
                return true;
            };
        });

        arrayFlag.add(new AnimatedSprite(195, 225, pActivity.rFlag, pActivity.getEngine().getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp()) {
                    pActivity.levelLoad = 3;
                    flagAnimate(this);
                }
                return true;
            };
        });

        arrayFlag.add(new AnimatedSprite(230, 170, pActivity.rFlag, pActivity.getEngine().getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp()) {
                    pActivity.levelLoad = 4;
                    flagAnimate(this);
                }
                return true;
            };
        });

        arrayFlag.add(new AnimatedSprite(340, 210, pActivity.rFlag, pActivity.getEngine().getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp()) {
                    pActivity.levelLoad = 5;
                    flagAnimate(this);
                }
                return true;
            };
        });

        arrayFlag.add(new AnimatedSprite(300, 285, pActivity.rFlag, pActivity.getEngine().getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp()) {
                    pActivity.levelLoad = 6;
                    flagAnimate(this);
                }
                return true;
            };
        });

        arrayFlag.add(new AnimatedSprite(445, 260, pActivity.rFlag, pActivity.getEngine().getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp()) {
                    pActivity.levelLoad = 7;
                    flagAnimate(this);
                }
                return true;
            };
        });

        arrayFlag.add(new AnimatedSprite(445, 175, pActivity.rFlag, pActivity.getEngine().getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp()) {
                    pActivity.levelLoad = 8;
                    flagAnimate(this);
                }
                return true;
            };
        });

        arrayFlag.add(new AnimatedSprite(560, 195, pActivity.rFlag, pActivity.getEngine().getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp()) {
                    pActivity.levelLoad = 9;
                    flagAnimate(this);
                }
                return true;
            };
        });

        arrayFlag.add(new AnimatedSprite(690, 180, pActivity.rFlag, pActivity.getEngine().getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp()) {
                    pActivity.levelLoad = 10;
                    flagAnimate(this);
                }
                return true;
            };
        });

        arrayFlag.add(new AnimatedSprite(665, 240, pActivity.rFlag, pActivity.getEngine().getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp()) {
                    pActivity.levelLoad = 11;
                    flagAnimate(this);
                }
                return true;
            };
        });

        arrayFlag.add(new AnimatedSprite(580, 270, pActivity.rFlag, pActivity.getEngine().getVertexBufferObjectManager()) {

            @Override
            public boolean onAreaTouched(TouchEvent pSceneTouchEvent, float X, float Y) {
                if (pSceneTouchEvent.isActionUp()) {
                    pActivity.levelLoad = 12;
                    flagAnimate(this);
                }
                return true;
            };
        });

        arrayPlace.add(new AnimatedSprite(arrayFlag.get(0).getX() + 4, arrayFlag.get(0).getY() + 40, pActivity.rFlagPlace, pActivity.getEngine().getVertexBufferObjectManager()));
        arrayPlace.add(new AnimatedSprite(arrayFlag.get(1).getX() + 4, arrayFlag.get(1).getY() + 40, pActivity.rFlagPlace, pActivity.getEngine().getVertexBufferObjectManager()));
        arrayPlace.add(new AnimatedSprite(arrayFlag.get(2).getX() + 4, arrayFlag.get(2).getY() + 40, pActivity.rFlagPlace, pActivity.getEngine().getVertexBufferObjectManager()));
        arrayPlace.add(new AnimatedSprite(arrayFlag.get(3).getX() + 4, arrayFlag.get(3).getY() + 40, pActivity.rFlagPlace, pActivity.getEngine().getVertexBufferObjectManager()));
        arrayPlace.add(new AnimatedSprite(arrayFlag.get(4).getX() + 4, arrayFlag.get(4).getY() + 40, pActivity.rFlagPlace, pActivity.getEngine().getVertexBufferObjectManager()));
        arrayPlace.add(new AnimatedSprite(arrayFlag.get(5).getX() + 4, arrayFlag.get(5).getY() + 40, pActivity.rFlagPlace, pActivity.getEngine().getVertexBufferObjectManager()));
        arrayPlace.add(new AnimatedSprite(arrayFlag.get(6).getX() + 4, arrayFlag.get(6).getY() + 40, pActivity.rFlagPlace, pActivity.getEngine().getVertexBufferObjectManager()));
        arrayPlace.add(new AnimatedSprite(arrayFlag.get(7).getX() + 4, arrayFlag.get(7).getY() + 40, pActivity.rFlagPlace, pActivity.getEngine().getVertexBufferObjectManager()));
        arrayPlace.add(new AnimatedSprite(arrayFlag.get(8).getX() + 4, arrayFlag.get(8).getY() + 40, pActivity.rFlagPlace, pActivity.getEngine().getVertexBufferObjectManager()));
        arrayPlace.add(new AnimatedSprite(arrayFlag.get(9).getX() + 4, arrayFlag.get(9).getY() + 40, pActivity.rFlagPlace, pActivity.getEngine().getVertexBufferObjectManager()));
        arrayPlace.add(new AnimatedSprite(arrayFlag.get(10).getX() + 4, arrayFlag.get(10).getY() + 40, pActivity.rFlagPlace, pActivity.getEngine().getVertexBufferObjectManager()));
        arrayPlace.add(new AnimatedSprite(arrayFlag.get(11).getX() + 4, arrayFlag.get(11).getY() + 40, pActivity.rFlagPlace, pActivity.getEngine().getVertexBufferObjectManager()));

        for (AnimatedSprite place: arrayPlace) {
            pActivity.scene.attachChild(place);
        }

        for (AnimatedSprite flag: arrayFlag) {
            pActivity.scene.attachChild(flag);
            pActivity.scene.registerTouchArea(flag);
            flag.setUserData(new float[]{ flag.getX(), flag.getY() });
            flag.stopAnimation(2);

            float y = flag.getY() + flag.getHeight();
            ArrayList<AnimatedSprite> stars = new ArrayList<AnimatedSprite>();
            stars.add(new AnimatedSprite(flag.getX() - 7, y - mActivity.rStar.getHeight() / 2, mActivity.rStar, mActivity.getEngine().getVertexBufferObjectManager()));
            stars.add(new AnimatedSprite(stars.get(0).getX() + stars.get(0).getWidth(), y, mActivity.rStar, mActivity.getEngine().getVertexBufferObjectManager()));
            stars.add(new AnimatedSprite(stars.get(0).getX() + stars.get(0).getWidth() * 2, y - stars.get(0).getHeight() / 2, mActivity.rStar, mActivity.getEngine().getVertexBufferObjectManager()));

            arrayStars.add(stars);
        }

        for (ArrayList<AnimatedSprite> array: arrayStars) {
            for (AnimatedSprite star: array) {
                star.stopAnimation(1);
                mActivity.scene.attachChild(star);
            }
        }

        //flagAnimate(arrayFlag.get(G.preferences.getInt("FLAG", 1) - 1));
        flagAnimate(arrayFlag.get(PrefSecure.getInt("FLAG", 1) - 1));
    }


    public void flagAnimate(AnimatedSprite flag) {
        if (mActivity.soundFlag != null) {
            mActivity.soundFlag.play();
        }

        for (AnimatedSprite allFlag: arrayFlag) {
            int index = arrayFlag.indexOf(allFlag) + 1;
            //int count = G.preferences.getInt("LVL_" + index, 0);
            int count = PrefSecure.getInt("LVL_" + index, 0);
            if (count == 3) {
                allFlag.stopAnimation(0);
                for (AnimatedSprite star: arrayStars.get(arrayFlag.indexOf(allFlag))) {
                    star.stopAnimation(0);
                }
            } else {
                allFlag.stopAnimation(2);
                arrayStars.get(arrayFlag.indexOf(allFlag)).get(0).stopAnimation((count == 3) ? 0 : 1);
                arrayStars.get(arrayFlag.indexOf(allFlag)).get(1).stopAnimation((count >= 2) ? 0 : 1);
                arrayStars.get(arrayFlag.indexOf(allFlag)).get(2).stopAnimation((count >= 1) ? 0 : 1);
            }

            arrayPlace.get(arrayFlag.indexOf(allFlag)).stopAnimation(0);
            allFlag.clearEntityModifiers();
            float[] x_y = (float[]) allFlag.getUserData();
            allFlag.setPosition(x_y[0], x_y[1]);
        }

        JumpModifier jump = new JumpModifier(1, flag.getX(), flag.getX(), flag.getY(), flag.getY(), 10);
        flag.registerEntityModifier(new LoopEntityModifier(jump));
        flag.stopAnimation(flag.getCurrentTileIndex() + 1);
        arrayPlace.get(arrayFlag.indexOf(flag)).stopAnimation(1);
    }
}
