package com.freestyler.greenknight.criss;

import android.content.Context;
import android.util.Log;
import utils.IabHelper;
import utils.IabResult;


/**
 * @author Javad
 * Dec 20, 2016 10:23:22 PM
 */
public class IABHelper {

    public static IabHelper    helper;

    public static final String TAG           = "IAB";
    public static boolean      isHelperSetup = false;
    public static boolean      moreCare      = true;

    public static String       RSA           = "";


    public static void init(Context context) {
        if (helper == null) {
            try {
                switch (G.iabPermissionId) {
                    case 1:
                        RSA = "MIHNMA0GCSqGSIb3DQEBAQUAA4G7ADCBtwKBrwDChNgNxM9LMowQiZ1AWynr1dF+tzkGm3vM5GJzuYq5F0MVmaFVJfCb6+S+WEND59T7zNBZwgWjbuGhxQWG0sWHxkK1NQHy1KafdCDuOMj4Pj4GlO9z6ZfKWWPvpMqyrWKi0SG87MjIutqx7kYDrpAWPoqxrnsJSpaCcFVJKfJDi/QJ2B89felbSdyBDmQt++eYcFR50KZ0B982UXY2pSiv6Z27MigZ1IKpk8kcEJkCAwEAAQ==";
                        helper = new IabHelper(context, RSA, "com.farsitel.bazaar", "ir.cafebazaar.pardakht.InAppBillingService.BIND");
                        break;
                    case 2:
                        RSA = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCL3mu8VomnHdcHnozafDhM4dUO5dtgRpkyU+3lfXQCCEjkrA7kvCOAvkf+R0aFt+7IRcquSqvBFE0F3HkLl3SHXlkFZ6Hp0cu2Su6Lt5RUk3yp8AA335WbcvK4xAwplNOOwP9gUxTRMhU1q+19lCaM5z3sThDeIMtt4aw2lRw5PwIDAQAB";
                        helper = new IabHelper(context, RSA, "ir.mservices.market", "ir.mservices.market.InAppBillingService.BIND");
                        break;
                    case 3:
                        RSA = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCrzT5nvT7CGtM5uQX75Vce8PGXvgziKu5nXD2C8EkWqoc06sPe4sDIpYoApDrnWQ2myikUnxW3ZXpM3j1ECbrHd/xJd2kySyDpC4NDLUPoarLeJt5Mmto4MPRCcw+iSZBNQaM0LTiHS1qoiKa5KDGTI0rL0geYFhT3mvfCiB9flwIDAQAB";
                        helper = new IabHelper(context, RSA, "ir.tgbs.android.iranapp", "ir.tgbs.iranapps.billing.InAppBillingService.BIND");
                        break;
                    case 4:
                        RSA = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDtb1gKwJv8IhFiB5OXaqhsk7UlgQEc74yBLtOa7ym0RLeladm9PgDnLf/AruptJnu15DGu6zH7OjeUJevGJ3c70gHWpPoZiZBBCufcoynd1I4zfBdGxJf/F5BMFOhzyhxbP68aCTJfBxpg6zixUZFO4UToP7jKNRZ8mAy363+l0QIDAQAB";
                        helper = new IabHelper(context, RSA, null, "net.jhoobin.jhub.InAppBillingService.BIND");
                        break;
                    case 5:
                        RSA = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA2yQo77sa+oJbSB9fcFYCnxL1VgfMR4dwF3ptOY5jdXCDfoDUjTT5dEY8vXwuNbsc5oYMEGIxnLJlbXtrrl08OCto7UVK6BGogACnBNeKsO3RmGBcpM1kK7rQ4VX++ywXfBE0n3VYedNODLablCkKvpgFeVcnicQTdoL4tR7nJo4dh76AyUGF2sJ7Ju1q4Ns7rPjQXYdS5nGrJSKhIibadMmI3lbhmXWdI6l79OocGw5EXjBqNIbbPk3Ams+RjkxhdZpla5JBdKuUYI7206rv0Kx9Lh1lO02/"
                                + "/WnWUbihlnXu4JGx/qx7llTKofB/GLP6CilfoYeG9I0HQscr9DD2TQIDAQAB";
                        helper = new IabHelper(context, RSA, "com.hrm.android.market", "com.hrm.android.market.billing.InAppBillingService.BIND");
                        break;
                }

                helper.startSetup(new IabHelper.OnIabSetupFinishedListener() {

                    @Override
                    public void onIabSetupFinished(IabResult result) {
                        if ( !result.isSuccess()) {
                            Log.d(TAG, "Problem setting up In-app Billing: " + result);
                        } else {
                            Log.d(TAG, "setting up In-app Billing: " + result);
                            isHelperSetup = true;
                        }
                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    public static void isUserPermium(final Context context, final IabHelper.QueryInventoryFinishedListener onInventoryFinishedListener) {
        new Thread(new Runnable() {

            @Override
            public void run() {
                boolean isListenerCall = false;
                do {
                    if (helper == null) {
                        init(context);
                    }
                    if (helper != null && isHelperSetup) {
                        if (onInventoryFinishedListener != null) {

                            G.HANDLER.post(new Runnable() {

                                @Override
                                public void run() {
                                    if (moreCare) {
                                        moreCare = false;
                                        Log.i("IAB", "IAB_QUERY");
                                        helper.queryInventoryAsync(onInventoryFinishedListener);
                                    }
                                }
                            });
                            isListenerCall = true;
                        }
                    }

                    try {
                        Thread.sleep(500);
                    }
                    catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
                while (isHelperSetup && !isListenerCall);
            }
        }).start();
    }
}
