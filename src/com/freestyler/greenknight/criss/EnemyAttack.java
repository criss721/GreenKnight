package com.freestyler.greenknight.criss;

import java.util.Random;
import android.content.Intent;
import android.util.Log;


/**
 * @author Javad
 * Nov 29, 2016 11:15:59 PM
 */
public class EnemyAttack {

    /*
    2-3-5-7-11-13-17-19-23-29
    31-37-41-43-47-53-59-61-67-71
    73-79-83-89-97-101-103-107-109-113
    127-131-137-139-149-151-157-163-167-173
    179-181-191-193-197-199-211-223-227-229
    233-239-241-251-257-263-269-271-277-281
    283-293-307-311-313-317-331-337-347-349
    353-359-367-373-379-383-389-397-401-409
    419-421-431-433-439-443-449-457-461-463
    467-479-487-491-499-503-509-521-523-541
    547-557-563-569-571-577-587-593-599-601
    607-613-617-619-631-641-643-647-653-659
    661-673-677-683-691-701-709-719-727-733
    739-743-751-757-761-769-773-787-797-809
    811-821-823-827-829-839-853-857-859-863
    877-881-883-887-907-911-919-929-937-941
    947-953-967-971-977-983-991-997
    */

    /**
     * <pre>
     * int[] Key Are :
     * 0 : lg
     * 1 : bg
     * 2 : skull
     * 3 : bat
     * 4 : gobline
     * 5 : wurm
     * 6 : bomb
     * 7 : rogue
     * </pre>
     */
    public void enemyAttack(Intent intent, int level, int mode) {
        intent.putExtra("ENEMY", new int[]{ 1000, 1000, 1000, 1000, 1000, 1000, 1000, 1000 });
        intent.putExtra("KILL", (new Random().nextBoolean() ? 200 : 185));

        Log.i("FLAG", "level : " + level + " LVL_" + level + " : " + PrefSecure.getInt("LVL_" + level, 0));

        switch (mode) {
            case 1:
                gameEasy(intent, level, 0);
                break;
            case 2:
                // gameNormal(intent, level);
                break;
            case 3:
                gameHard(intent, level, 0);
                break;
        }
    }


    public void enemyAttack(Intent intent, int level, int mode, int star) {
        intent.putExtra("ENEMY", new int[]{ 1000, 1000, 1000, 1000, 1000, 1000, 1000, 1000 });
        intent.putExtra("KILL", (new Random().nextBoolean() ? 200 : 185));

        Log.i("FLAG", "level : " + level + " star : " + star + " mode : " + mode);

        switch (mode) {
            case 1:
                gameEasy(intent, level, star);
                break;
            case 2:
                // gameNormal(intent, level);
                break;
            case 3:
                gameHard(intent, level, star);
                break;
        }
    }


    private void gameEasy(Intent intent, int level, int star) {
        intent.putExtra("TIMER", new float[]{ 14.0f, 26.0f, 74.0f, 34.0f, 82.0f, 94.0f, 106.0f, 86.0f });
        if (star == 0) {
            star = PrefSecure.getInt("LVL_" + level, 0);
        }
        switch (level) {
            case 1:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 22.0f, 48.0f,
                                46.0f, 34.0f,
                                398.0f, 554.0f,
                                640.0f, 800.0f });
                        intent.putExtra("KILL", 50);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 14.0f, 48.0f,
                                818.0f, 34.0f,
                                398.0f, 502.0f,
                                362.0f, 46.0f });
                        intent.putExtra("KILL", 75);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 22.0f, 34.0f,
                                840.0f, 26.0f,
                                46.0f, 500.0f,
                                360.0f, 398.0f });
                        intent.putExtra("KILL", 100);
                        break;
                }
                break;
            case 2:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 10.0f, 26.0f,
                                34.0f, 14.0f,
                                614.0f, 634.0f,
                                698.0f, 706.0f });
                        intent.putExtra("KILL", 100);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 14.0f, 26.0f,
                                298.0f, 22.0f,
                                34.0f, 614.0f,
                                58.0f, 662.0f });
                        intent.putExtra("KILL", 125);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 10.0f, 26.0f,
                                298.0f, 16.0f,
                                566.0f, 614.0f,
                                362.0f, 34.0f });
                        intent.putExtra("KILL", 150);
                        break;
                }
                break;
            case 3:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 22.0f, 46.0f,
                                46.0f, 34.0f,
                                502.0f, 74.0f,
                                360.0f, 398.0f });
                        intent.putExtra("KILL", 150);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 22.0f, 48.0f,
                                840.0f, 34.0f,
                                586.0f, 74.0f,
                                94.0f, 26.0f });
                        intent.putExtra("KILL", 175);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 22.0f, 34.0f,
                                362.0f, 34.0f,
                                586.0f, 53.0f,
                                82.0f, 614.0f });
                        intent.putExtra("KILL", 200);
                        break;
                }
                break;
            case 4:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 362.0f, 298.0f,
                                46.0f, 22.0f,
                                74.0f, 106.0f,
                                86.0f, 58.0f });
                        intent.putExtra("KILL", 200);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 106.0f, 118.0f,
                                22.0f, 14.0f,
                                58.0f, 106.0f,
                                74.0f, 82.0f });
                        intent.putExtra("KILL", 225);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 62.0f, 106.0f,
                                14.0f, 22.0f,
                                74.0f, 106.0f,
                                26.0f, 48.0f });
                        intent.putExtra("KILL", 250);
                        break;
                }
                break;
            case 5:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 86.0f, 118.0f,
                                22.0f, 38.0f,
                                38.0f, 118.0f,
                                46.0f, 26.0f });
                        intent.putExtra("KILL", 250);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 86.0f, 118.0f,
                                34.0f, 97.0f,
                                46.0f, 362.0f,
                                38.0f, 26.0f });
                        intent.putExtra("KILL", 275);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 82.0f, 122.0f,
                                34.0f, 94.0f,
                                86.0f, 362.0f,
                                22.0f, 118.0f });
                        intent.putExtra("KILL", 300);
                        break;
                }
                break;
            case 6:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 86.0f, 118.0f,
                                22.0f, 38.0f,
                                38.0f, 118.0f,
                                46.0f, 26.0f });
                        intent.putExtra("KILL", 300);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 362.0f, 298.0f,
                                46.0f, 22.0f,
                                74.0f, 106.0f,
                                86.0f, 58.0f });
                        intent.putExtra("KILL", 325);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 22.0f, 38.0f,
                                46.0f, 26.0f,
                                38.0f, 58.0f,
                                74.0f, 62.0f });
                        intent.putExtra("KILL", 350);
                        break;
                }
                break;
            case 7:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 38.0f, 22.0f,
                                58.0f, 34.0f,
                                46.0f, 62.0f,
                                82.0f, 74.0f });
                        intent.putExtra("KILL", 350);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 22.0f, 38.0f,
                                46.0f, 26.0f,
                                38.0f, 58.0f,
                                74.0f, 62.0f });
                        intent.putExtra("KILL", 375);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 22.0f, 46.0f,
                                46.0f, 26.0f,
                                34.0f, 38.0f,
                                58.0f, 62.0f });
                        intent.putExtra("KILL", 400);
                        break;
                }
                break;
            case 8:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 38.0f, 58.0f,
                                74.0f, 94.0f,
                                86.0f, 82.0f,
                                62.0f, 46.0f });
                        intent.putExtra("KILL", 400);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 34.0f, 46.0f,
                                62.0f, 86.0f,
                                82.0f, 74.0f,
                                58.0f, 38.0f });
                        intent.putExtra("KILL", 425);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 26.0f, 38.0f,
                                58.0f, 82.0f,
                                74.0f, 62.0f,
                                46.0f, 34.0f });
                        intent.putExtra("KILL", 450);
                        break;
                }
                break;
            case 9:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 22.0f, 34.0f,
                                26.0f, 74.0f,
                                62.0f, 58.0f,
                                38.0f, 26.0f });
                        intent.putExtra("KILL", 450);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 14.0f, 26.0f,
                                38.0f, 62.0f,
                                58.0f, 46.0f,
                                34.0f, 22.0f });
                        intent.putExtra("KILL", 475);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 10.0f, 22.0f,
                                34.0f, 58.0f,
                                46.0f, 38.0f,
                                26.0f, 11.0f });
                        intent.putExtra("KILL", 500);
                        break;
                }
                break;
            case 10:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 74.0f, 62.0f,
                                58.0f, 26.0f,
                                38.0f, 34.0f,
                                26.0f, 22.0f });
                        intent.putExtra("KILL", 500);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 62.0f, 58.0f,
                                46.0f, 38.0f,
                                34.0f, 26.0f,
                                22.0f, 14.0f });
                        intent.putExtra("KILL", 525);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 58.0f, 46.0f,
                                38.0f, 34.0f,
                                26.0f, 22.0f,
                                14.0f, 10.0f });
                        intent.putExtra("KILL", 550);
                        break;
                }
                break;
            case 11:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 26.0f, 22.0f,
                                58.0f, 34.0f,
                                26.0f, 86.0f,
                                74.0f, 82.0f });
                        intent.putExtra("KILL", 550);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 22.0f, 14.0f,
                                38.0f, 26.0f,
                                74.0f, 58.0f,
                                82.0f, 62.0f });
                        intent.putExtra("KILL", 575);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 22.0f, 26.0f,
                                38.0f, 34.0f,
                                58.0f, 82.0f,
                                62.0f, 74.0f });
                        intent.putExtra("KILL", 600);
                        break;
                }
                break;
            case 12:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 22.0f, 26.0f,
                                34.0f, 38.0f,
                                46.0f, 58.0f,
                                62.0f, 74.0f });
                        intent.putExtra("KILL", 600);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 14.0f, 22.0f,
                                26.0f, 34.0f,
                                38.0f, 26.0f,
                                58.0f, 62.0f });
                        intent.putExtra("KILL", 625);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 10.0f, 14.0f,
                                22.0f, 26.0f,
                                34.0f, 38.0f,
                                46.0f, 58.0f });
                        intent.putExtra("KILL", 650);
                        break;
                }
                break;
        }
    }


    private void gameNormal(Intent intent, int level) {
        //
    }


    private void gameHard(Intent intent, int level, int star) {
        intent.putExtra("TIMER", new float[]{ 7.0f, 43.0f, 37.0f, 17.0f, 41.0f, 47.0f, 53.0f, 13.0f });
        if (star == 0) {
            star = PrefSecure.getInt("LVL_" + level, 0);
        }
        switch (level) {
            case 1:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 11.0f, 19.0f,
                                23.0f, 17.0f,
                                199.0f, 277.0f,
                                320.0f, 400.0f });
                        intent.putExtra("KILL", 100);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 7.0f, 19.0f,
                                409.0f, 17.0f,
                                199.0f, 251.0f,
                                181.0f, 23.0f });
                        intent.putExtra("KILL", 150);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 11.0f, 17.0f,
                                420.0f, 13.0f,
                                23.0f, 250.0f,
                                180.0f, 199.0f });
                        intent.putExtra("KILL", 200);
                        break;
                }
                break;
            case 2:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 5.0f, 13.0f,
                                17.0f, 7.0f,
                                307.0f, 317.0f,
                                349.0f, 353.0f });
                        intent.putExtra("KILL", 200);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 7.0f, 13.0f,
                                149.0f, 11.0f,
                                17.0f, 307.0f,
                                29.0f, 331.0f });
                        intent.putExtra("KILL", 250);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 5.0f, 13.0f,
                                149.0f, 8.0f,
                                283.0f, 307.0f,
                                181.0f, 17.0f });
                        intent.putExtra("KILL", 300);
                        break;
                }
                break;
            case 3:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 11.0f, 23.0f,
                                23.0f, 17.0f,
                                251.0f, 37.0f,
                                180.0f, 199.0f });
                        intent.putExtra("KILL", 300);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 11.0f, 19.0f,
                                420.0f, 17.0f,
                                293.0f, 37.0f,
                                47.0f, 23.0f });
                        intent.putExtra("KILL", 350);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 11.0f, 17.0f,
                                181.0f, 17.0f,
                                293.0f, 53.0f,
                                41.0f, 307.0f });
                        intent.putExtra("KILL", 400);
                        break;
                }
                break;
            case 4:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 181.0f, 149.0f,
                                23.0f, 11.0f,
                                37.0f, 53.0f,
                                43.0f, 29.0f });
                        intent.putExtra("KILL", 400);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 53.0f, 59.0f,
                                11.0f, 7.0f,
                                29.0f, 53.0f,
                                37.0f, 41.0f });
                        intent.putExtra("KILL", 450);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 31.0f, 53.0f,
                                7.0f, 11.0f,
                                37.0f, 53.0f,
                                13.0f, 19.0f });
                        intent.putExtra("KILL", 500);
                        break;
                }
                break;
            case 5:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 43.0f, 59.0f,
                                11.0f, 19.0f,
                                19.0f, 59.0f,
                                23.0f, 13.0f });
                        intent.putExtra("KILL", 500);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 43.0f, 59.0f,
                                17.0f, 47.0f,
                                23.0f, 181.0f,
                                19.0f, 13.0f });
                        intent.putExtra("KILL", 550);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 41.0f, 61.0f,
                                17.0f, 47.0f,
                                43.0f, 181.0f,
                                11.0f, 59.0f });
                        intent.putExtra("KILL", 600);
                        break;
                }
                break;
            case 6:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 43.0f, 59.0f,
                                11.0f, 19.0f,
                                19.0f, 59.0f,
                                23.0f, 13.0f });
                        intent.putExtra("KILL", 600);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 181.0f, 149.0f,
                                23.0f, 11.0f,
                                37.0f, 53.0f,
                                43.0f, 29.0f });
                        intent.putExtra("KILL", 650);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 11.0f, 19.0f,
                                23.0f, 13.0f,
                                19.0f, 29.0f,
                                37.0f, 31.0f });
                        intent.putExtra("KILL", 700);
                        break;
                }
                break;
            case 7:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 19.0f, 11.0f,
                                29.0f, 17.0f,
                                23.0f, 31.0f,
                                41.0f, 37.0f });
                        intent.putExtra("KILL", 700);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 11.0f, 19.0f,
                                23.0f, 13.0f,
                                19.0f, 29.0f,
                                37.0f, 31.0f });
                        intent.putExtra("KILL", 750);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 11.0f, 23.0f,
                                23.0f, 13.0f,
                                17.0f, 19.0f,
                                29.0f, 31.0f });
                        intent.putExtra("KILL", 800);
                        break;
                }
                break;
            case 8:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 19.0f, 29.0f,
                                37.0f, 47.0f,
                                43.0f, 41.0f,
                                31.0f, 23.0f });
                        intent.putExtra("KILL", 800);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 17.0f, 23.0f,
                                31.0f, 43.0f,
                                41.0f, 37.0f,
                                29.0f, 19.0f });
                        intent.putExtra("KILL", 850);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 13.0f, 19.0f,
                                29.0f, 41.0f,
                                37.0f, 31.0f,
                                23.0f, 17.0f });
                        intent.putExtra("KILL", 900);
                        break;
                }
                break;
            case 9:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 11.0f, 17.0f,
                                23.0f, 37.0f,
                                31.0f, 29.0f,
                                19.0f, 13.0f });
                        intent.putExtra("KILL", 900);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 7.0f, 13.0f,
                                19.0f, 31.0f,
                                29.0f, 23.0f,
                                17.0f, 11.0f });
                        intent.putExtra("KILL", 950);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 5.0f, 11.0f,
                                17.0f, 29.0f,
                                23.0f, 19.0f,
                                13.0f, 7.0f });
                        intent.putExtra("KILL", 1000);
                        break;
                }
                break;
            case 10:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 37.0f, 31.0f,
                                29.0f, 23.0f,
                                19.0f, 17.0f,
                                13.0f, 11.0f });
                        intent.putExtra("KILL", 1000);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 31.0f, 29.0f,
                                23.0f, 19.0f,
                                17.0f, 13.0f,
                                11.0f, 7.0f });
                        intent.putExtra("KILL", 1050);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 29.0f, 23.0f,
                                19.0f, 17.0f,
                                13.0f, 11.0f,
                                7.0f, 5.0f });
                        intent.putExtra("KILL", 1100);
                        break;
                }
                break;
            case 11:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 13.0f, 11.0f,
                                29.0f, 17.0f,
                                23.0f, 43.0f,
                                37.0f, 41.0f });
                        intent.putExtra("KILL", 1100);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 11.0f, 7.0f,
                                19.0f, 13.0f,
                                37.0f, 29.0f,
                                41.0f, 31.0f });
                        intent.putExtra("KILL", 1150);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 11.0f, 13.0f,
                                19.0f, 17.0f,
                                29.0f, 41.0f,
                                31.0f, 37.0f });
                        intent.putExtra("KILL", 1200);
                        break;
                }
                break;
            case 12:
                switch (star) {
                    case 1:
                        intent.putExtra("TIMER", new float[]{ 11.0f, 13.0f,
                                17.0f, 19.0f,
                                23.0f, 29.0f,
                                31.0f, 37.0f });
                        intent.putExtra("KILL", 1200);
                        break;
                    case 2:
                        intent.putExtra("TIMER", new float[]{ 7.0f, 11.0f,
                                13.0f, 17.0f,
                                19.0f, 23.0f,
                                29.0f, 31.0f });
                        intent.putExtra("KILL", 1250);
                        break;
                    case 3:
                        intent.putExtra("TIMER", new float[]{ 5.0f, 7.0f,
                                11.0f, 13.0f,
                                17.0f, 19.0f,
                                23.0f, 29.0f });
                        intent.putExtra("KILL", 1300);
                        break;
                }
                break;
        }
    }

}
