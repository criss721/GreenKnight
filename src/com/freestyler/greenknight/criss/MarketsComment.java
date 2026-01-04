package com.freestyler.greenknight.criss;

import android.content.Intent;
import android.net.Uri;


/**
 * @author Javad
 * Dec 27, 2016 9:13:36 PM
 */
public class MarketsComment {

    public static void comment() {
        switch (G.iabPermissionId) {
            case 1:
                comment("com.farsitel.bazaar", "bazaar://details?id=", "https://cafebazaar.ir/app/", Intent.ACTION_EDIT);
                break;
            case 2:
                comment("ir.mservices.market", "myket://comment?id=", "https://myket.ir/app/", Intent.ACTION_VIEW);
                break;
            case 3:
                comment("ir.tgbs.android.iranapp", "iranapps://app/", "http://iranapps.ir/app/", Intent.ACTION_VIEW);
                break;
            case 4:
                comment("net.jhoobin.jhub", "parshub://search?q=", "http://www.parshub.com/push/GAME/930503884&", Intent.ACTION_EDIT); //jhoobin
                break;
            default:
                G.toast("سیستم نظر دهی برای این مارکت وجود ندارد !", true);
                break;
        }
    }


    private static void comment(String pack, String marketAPI, String marketURL, String action) {
        G.toast(" نظرت راجب برنامه چیه؟ ", false);
        try {
            Intent intent = new Intent(action);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.setPackage(pack);
            intent.setData(Uri.parse(marketAPI + G.pInfo.packageName));
            G.context.startActivity(intent);
        }
        catch (Exception e) {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.setPackage(null);
            intent.setData(Uri.parse(marketURL + G.pInfo.packageName));
            G.context.startActivity(intent);
        }
    }
}
