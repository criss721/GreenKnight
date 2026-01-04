package com.freestyler.greenknight.criss;

import com.badlogic.gdx.physics.box2d.Body;


/**
 * @author Javad
 * Oct 25, 2016 6:54:33 PM
 */
public class ContactListenerManager {

    public void contactManagment(Body bodyA, Body bodyB) {
        // Log.e("???", bodyA.getUserData() + " " + bodyB.getUserData());
        /* if (bodyB.getUserData() instanceof GunFire) {
            Log.i("???", "@_@");
        }*/

        if (bodyA.getUserData().equals("wall") && (bodyB.getUserData().equals("gunfire") || bodyB.getUserData().equals("enemy_f"))) {
            bodyB.setUserData("nullfire");
        }
        if (bodyA.getUserData().equals("hero") && bodyB.getUserData().equals("enemy")) {
            bodyA.setUserData("hurt");
        }
        if (bodyA.getUserData().equals("enemy") && bodyB.getUserData().equals("hero")) {
            //
            bodyB.setUserData("hurt");
        }
        if ((bodyA.getUserData().equals("hero")) && bodyB.getUserData().equals("enemy_f")) {
            bodyA.setUserData("hurt");
            bodyB.setUserData("nullfire");
        }
        if (bodyA.getUserData().equals("enemy_f") && bodyB.getUserData().equals("hero")) {
            bodyA.setUserData("nullfire");
            bodyB.setUserData("hurt");
        }
        if (bodyA.getUserData().equals("hurt") && bodyB.getUserData().equals("enemy_f")) {
            bodyB.setUserData("nullfire");
        }
        if (bodyA.getUserData().equals("enemy_f") && bodyB.getUserData().equals("hurt")) {
            bodyA.setUserData("nullfire");
        }
        if ((bodyA.getUserData().equals("enemy") || bodyA.getUserData().equals("fire")) && bodyB.getUserData().equals("gunfire")) {
            bodyA.setUserData("fire");
            bodyB.setUserData("nullfire");
        }
        //if (bodyA.getUserData().equals("fire") && bodyB.getUserData().equals("gunfire")) {
        //   bodyB.setUserData("nullfire");
        //}
        if (bodyA.getUserData().equals("gunfire") && (bodyB.getUserData().equals("fire") || bodyB.getUserData().equals("enemy"))) {
            bodyA.setUserData("nullfire");
            bodyB.setUserData("fire");
        }
        //if (bodyA.getUserData().equals("gunfire") && bodyB.getUserData().equals("fire")) {
        //    bodyA.setUserData("nullfire");
        //}
        if ((bodyA.getUserData().equals("enemy_f") || bodyA.getUserData().equals("gunfire")) && (bodyB.getUserData().equals("enemy_f") || bodyB.getUserData().equals("gunfire"))) {
            bodyA.setUserData("nullfire");
            bodyB.setUserData("nullfire");
        }
        //if (bodyA.getUserData().equals("gunfire") && bodyB.getUserData().equals("enemy_f")) {
        //    bodyA.setUserData("nullfire");
        //    bodyB.setUserData("nullfire");
        //}
        /*
        if (bodyA.getUserData().equals("nullfire") && bodyB.getUserData().equals("enemy_f")) {
            bodyB.setUserData("nullfire");
        }
        if (bodyA.getUserData().equals("enemy_f") && bodyB.getUserData().equals("nullfire")) {
            bodyA.setUserData("nullfire");
        }
        */
        if ((bodyA.getUserData().equals("hero") || bodyA.getUserData().equals("hurt")) && bodyB.getUserData().equals("coin")) {
            bodyB.setUserData("nullcoin");
        }
        if (bodyA.getUserData().equals("coin") && (bodyB.getUserData().equals("hero") || bodyB.getUserData().equals("hurt"))) {
            bodyA.setUserData("nullcoin");
        }
        if ((bodyA.getUserData().equals("hero") || bodyA.getUserData().equals("hurt")) && bodyB.getUserData().equals("cure")) {
            bodyB.setUserData("nullcure");
        }
        if (bodyA.getUserData().equals("cure") && (bodyB.getUserData().equals("hero") || bodyB.getUserData().equals("hurt"))) {
            bodyA.setUserData("nullcure");
        }
        //if (bodyA.getUserData().equals("hurt") && bodyB.getUserData().equals("coin")) {
        //    bodyB.setUserData("nullcoin");
        //}
        //if (bodyA.getUserData().equals("coin") && bodyB.getUserData().equals("hurt")) {
        //    bodyA.setUserData("nullcoin");
        //}
        if (bodyA.getUserData().equals("wall") && bodyB.getUserData().equals("spell")) {
            bodyB.setUserData("nullspell");
        }
        if (bodyA.getUserData().equals("enemy") && bodyB.getUserData().equals("spell")) {
            bodyA.setUserData("dead");
            bodyB.setUserData("nullspell");
        }
        if (bodyA.getUserData().equals("spell") && bodyB.getUserData().equals("enemy")) {
            bodyA.setUserData("nullspell");
            bodyB.setUserData("dead");
        }
        if (bodyA.getUserData().equals("dead") && bodyB.getUserData().equals("gunfire")) {
            bodyB.setUserData("nullfire");
        }
        if ((bodyA.getUserData().equals("dead") || bodyA.getUserData().equals("fire")) && bodyB.getUserData().equals("spell")) {
            bodyB.setUserData("nullspell");
        }
        if (bodyA.getUserData().equals("enemy_f") && bodyB.getUserData().equals("spell")) {
            bodyA.setUserData("nullfire");
            bodyB.setUserData("nullspell");
        }
        if (bodyA.getUserData().equals("spell") && bodyB.getUserData().equals("enemy_f")) {
            bodyA.setUserData("nullspell");
            bodyB.setUserData("nullfire");
        }
    }

}
