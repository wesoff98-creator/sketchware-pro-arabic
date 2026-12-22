package a.a.a;

import static com.google.android.material.color.MaterialColors.harmonizeWithPrimary;

import android.content.Context;
import android.view.ContextThemeWrapper;

import pro.sketchware.R;
import pro.sketchware.SketchApplication;
import pro.sketchware.menu.DefaultExtraMenuBean;

public class kq {
    public static int a(String opcode, String blockType) {
        Context context = new ContextThemeWrapper(SketchApplication.getContext(), R.style.Theme_SketchwarePro);
        return a(context, opcode, blockType);
    }

    public static int a(Context context, String opcode, String blockType) {
        int viewType = harmonizeWithPrimary(context, 0xff4a6cd4);

        if (blockType.equals("h")) {
            return harmonizeWithPrimary(context, 0xffc88330);
        }

        return switch (opcode) {
            case "getResStr" -> harmonizeWithPrimary(context, 0xff7c83db);
            case "getVar" -> switch (blockType) {
                case "v" -> viewType;
                case "p" -> harmonizeWithPrimary(context, 0xff2ca5e2);
                case "l" -> harmonizeWithPrimary(context, 0xffcc5b22);
                default -> harmonizeWithPrimary(context, 0xffee7d16);
            };
            case "addListInt", "insertListInt", "deleteList", "getAtListInt", "indexListInt",
                 "lengthList", "containListInt", "clearList", "addListStr", "insertListStr",
                 "getAtListStr", "indexListStr", "containListStr", "addListMap", "insertListMap",
                 "getAtListMap", "setListMap", "containListMap", "addMapToList", "insertMapToList",
                 "getMapInList" -> harmonizeWithPrimary(context, 0xffcc5b22);
            case "setVarBoolean", "setVarInt", "increaseInt", "decreaseInt", "setVarString",
                 "mapCreateNew", "mapPut", "mapGet", "mapContainKey", "mapRemoveKey", "mapSize",
                 "mapIsEmpty", "mapClear", "mapGetAllKeys" ->
                    harmonizeWithPrimary(context, 0xffee7d16);
            case "repeat", "forever", "break", "if", "ifElse" ->
                    harmonizeWithPrimary(context, 0xffe1a92a);
            case "true", "false", "<", "=", ">", "&&", "||", "not", "+", "-", "*", "/", "%",
                 "random", "stringLength", "stringJoin", "stringIndex", "stringLastIndex",
                 "stringSub", "stringEquals", "stringContains", "stringReplace",
                 "stringReplaceFirst", "stringReplaceAll", "toNumber", "trim", "toUpperCase",
                 "toLowerCase", "toString", "toStringWithDecimal", "toStringFormat",
                 "addSourceDirectly", "strToMap", "mapToStr", "strToListMap", "listMapToStr" ->
                    harmonizeWithPrimary(context, 0xff5cb722);
            case "mathGetDip", "mathGetDisplayWidth", "mathGetDisplayHeight", "mathPi", "mathE",
                 "mathPow", "mathMin", "mathMax", "mathSqrt", "mathAbs", "mathRound", "mathCeil",
                 "mathFloor", "mathSin", "mathCos", "mathTan", "mathAsin", "mathAcos", "mathAtan",
                 "mathExp", "mathLog", "mathLog10", "mathToRadian", "mathToDegree" ->
                    harmonizeWithPrimary(context, 0xff23b9a9);
            case "viewOnClick", "isDrawerOpen", "openDrawer", "closeDrawer", "setEnable",
                 "getEnable", "setVisible", "setClickable", "setText", "setTypeface", "getText",
                 "setBgColor", "setBgResource", "setTextColor", "setImage", "setColorFilter",
                 "requestFocus", "setRotate", "getRotate", "setAlpha", "getAlpha",
                 "setTranslationX", "getTranslationX", "setTranslationY", "getTranslationY",
                 "setScaleX", "getScaleX", "setScaleY", "getScaleY", "getLocationX", "getLocationY",
                 "setChecked", "getChecked", "seekBarGetMax", "seekBarGetProgress", "seekBarSetMax",
                 "seekBarSetProgress", "setThumbResource", "setTrackResource", "listSetData",
                 "listSetCustomViewData", "listRefresh", "listSetItemChecked",
                 "listGetCheckedPosition", "listGetCheckedPositions", "listGetCheckedCount",
                 "listSmoothScrollTo", "spnSetData", "spnRefresh", "spnSetSelection",
                 "spnGetSelection", "webViewLoadUrl", "webViewGetUrl", "webViewSetCacheMode",
                 "webViewCanGoBack", "webViewCanGoForward", "webViewGoBack", "webViewGoForward",
                 "webViewClearCache", "webViewClearHistory", "webViewStopLoading", "webViewZoomIn",
                 "webViewZoomOut", "calendarViewGetDate", "calendarViewSetDate",
                 "calendarViewSetMinDate", "calnedarViewSetMaxDate", "adViewLoadAd",
                 "setImageFilePath", "setImageUrl", "setHint", "setHintTextColor",
                 "progressBarSetIndeterminate", "mapViewSetMapType", "mapViewMoveCamera",
                 "mapViewZoomTo", "mapViewZoomIn", "mapViewZoomOut", "mapViewAddMarker",
                 "mapViewSetMarkerInfo", "mapViewSetMarkerPosition", "mapViewSetMarkerColor",
                 "mapViewSetMarkerIcon", "mapViewSetMarkerVisible" -> viewType;
            case "doToast", "copyToClipboard", "setTitle", "intentSetAction", "intentSetData",
                 "intentSetScreen", "intentPutExtra", "intentSetFlags", "startActivity",
                 "intentGetString", "finishActivity", "fileGetData", "fileSetData",
                 "fileRemoveData", "calendarGetNow", "calendarAdd", "calendarSet", "calendarFormat",
                 "calendarDiff", "calendarGetTime", "calendarSetTime", "vibratorAction",
                 "timerAfter", "timerEvery", "timerCancel", "dialogSetTitle", "dialogSetMessage",
                 "dialogOkButton", "dialogCancelButton", "dialogNeutralButton", "dialogShow",
                 "dialogDismiss", "mediaplayerCreate", "mediaplayerStart", "mediaplayerPause",
                 "mediaplayerSeek", "mediaplayerGetCurrent", "mediaplayerGetDuration",
                 "mediaplayerIsPlaying", "mediaplayerSetLooping", "mediaplayerIsLooping",
                 "mediaplayerReset", "mediaplayerRelease", "soundpoolCreate", "soundpoolLoad",
                 "soundpoolStreamPlay", "soundpoolStreamStop", "objectanimatorSetTarget",
                 "objectanimatorSetProperty", "objectanimatorSetValue", "objectanimatorSetFromTo",
                 "objectanimatorSetDuration", "objectanimatorSetRepeatMode",
                 "objectanimatorSetRepeatCount", "objectanimatorSetInterpolator",
                 "objectanimatorStart", "objectanimatorCancel", "objectanimatorIsRunning",
                 "firebaseAdd", "firebaseDelete", "firebasePush", "firebaseGetPushKey",
                 "firebaseGetChildren", "firebaseauthCreateUser", "firebaseauthSignInUser",
                 "firebaseauthSignInAnonymously", "firebaseauthIsLoggedIn",
                 "firebaseauthGetCurrentUser", "firebaseauthGetUid", "firebaseauthResetPassword",
                 "firebaseauthSignOutUser", "firebaseStartListen", "firebaseStopListen",
                 "gyroscopeStartListen", "gyroscopeStopListen", "interstitialadCreate",
                 "interstitialadLoadAd", "interstitialadShow", "firebasestorageUploadFile",
                 "firebasestorageDownloadFile", "firebasestorageDelete", "camerastarttakepicture",
                 "filepickerstartpickfiles", "requestnetworkSetParams", "requestnetworkSetHeaders",
                 "requestnetworkStartRequestNetwork", "textToSpeechSetPitch",
                 "textToSpeechSetSpeechRate", "textToSpeechSpeak", "textToSpeechIsSpeaking",
                 "textToSpeechStop", "textToSpeechShutdown", "speechToTextStartListening",
                 "speechToTextStopListening", "speechToTextShutdown",
                 "bluetoothConnectReadyConnection", "bluetoothConnectReadyConnectionToUuid",
                 "bluetoothConnectStartConnection", "bluetoothConnectStartConnectionToUuid",
                 "bluetoothConnectStopConnection", "bluetoothConnectSendData",
                 "bluetoothConnectIsBluetoothEnabled", "bluetoothConnectIsBluetoothActivated",
                 "bluetoothConnectActivateBluetooth", "bluetoothConnectGetPairedDevices",
                 "bluetoothConnectGetRandomUuid", "locationManagerRequestLocationUpdates",
                 "locationManagerRemoveUpdates" -> harmonizeWithPrimary(context, 0xff2ca5e2);
            case "fileutildelete", "fileutilcopy", "fileutilwrite", "fileutilread", "fileutilmove",
                 "fileutilisexist", "fileutilmakedir", "fileutillistdir", "fileutilisdir",
                 "fileutilisfile", "fileutillength", "fileutilStartsWith", "fileutilEndsWith",
                 "fileutilGetLastSegmentPath", "getExternalStorageDir", "getPackageDataDir",
                 "getPublicDir", "resizeBitmapFileRetainRatio", "resizeBitmapFileToSquare",
                 "resizeBitmapFileToCircle", "resizeBitmapFileWithRoundedBorder",
                 "cropBitmapFileFromCenter", "rotateBitmapFile", "scaleBitmapFile",
                 "skewBitmapFile", "setBitmapFileColorFilter", "setBitmapFileBrightness",
                 "setBitmapFileContrast", "getJpegRotate" ->
                    harmonizeWithPrimary(context, 0xffa1887f);
            default -> 0xff8a55d7;
        };
    }

    public static String a(int listType) {
        return switch (listType) {
            case 1 -> "قائمة أرقام";
            case 2 -> "قائمة نصوص";
            case 3 -> "قائمة عناصر";
            default -> "";
        };
    }

    public static String a(String blockName) {
        return switch (blockName) {
            case "spinner", "adview", "textview", "switch", "imageview", "calendarview", "view",
                 "progressbar", "webview", "listview", "checkbox", "edittext", "mapview" -> "v";
            case "soundpool", "requestnetwork", "objectanimator", "dialog", "texttospeech",
                 "intent", "locationmanager", "firebase", "speechtotext", "calendar", "file",
                 "firebaseauth", "timer", "gyroscope", "mediaplayer", "bluetoothconnect",
                 "vibrator", "firebasestorage", "phoneauth",
                 "googlelogin", "cloudmessage" -> "p";
            case "varMap" -> "a";
            case "listInt", "listMap", "listStr" -> "l";
            default -> "v";
        };
    }

    public static String b(int var0) {
        return var0 == 3 ? "Map" : "";
    }

    /**
     * @return The placeholder name for block menu from its type name
     */
    public static String b(String typeName) {
        return switch (typeName) {
            case "spinner" -> "قائمة منسدلة";
            case "tablayout" -> "تبويبات";
            case "soundpool" -> "مؤثرات صوتية";
            case "requestnetwork" -> "طلب شبكة";
            case "filepicker" -> "اختيار ملف";
            case "patternview" -> "نمط قفل";
            case "objectanimator" -> "محرك حركة";
            case "viewpager" -> "صفحات متحركة";
            case "adview" -> "إعلان بانر";
            case "progressdialog" -> "نافذة تحميل";
            case "camera" -> "كاميرا";
            case "dialog" -> "نافذة";
            case "datepickerdialog" -> "اختيار تاريخ";
            case "texttospeech" -> "نطق النص";
            case "intent" -> "نقل بين الشاشات";
            case "textview" -> "نص";
            case "locationmanager" -> "خدمة الموقع";
            case "switch" -> "مفتاح تشغيل";
            case "imageview" -> "صورة";
            case "varInt" -> "رقم";
            case "varMap" -> "خريطة قيم";
            case "varStr" -> "نص";
            case "searchview" -> "بحث";
            case "firebase" -> "قاعدة Firebase";
            case "bottomnavigation" -> "شريط سفلي";
            case "calendarview" -> "تقويم";
            case "speechtotext" -> "تحويل الكلام لنص";
            case "calendar" -> "تقويم";
            case "actv" -> "اقتراحات تلقائية";
            case "file" -> "إعدادات محفوظة";
            case "list" -> "قائمة";
            case "view" -> "عنصر";
            case "radiobutton" -> "زر اختيار";
            case "firebaseauth" -> "تسجيل Firebase";
            case "mactv" -> "اقتراحات متعددة";
            case "timer" -> "مؤقت";
            case "listInt" -> "قائمة أرقام";
            case "listMap" -> "قائمة عناصر";
            case "listStr" -> "قائمة نصوص";
            case "varBool" -> "منطقي";
            case "gridview" -> "شبكة";
            case "gyroscope" -> "حساس الدوران";
            case "ratingbar" -> "تقييم نجوم";
            case "videoad" -> "إعلان فيديو";
            case "mediaplayer" -> "مشغّل صوت";
            case "notification" -> "إشعار";
            case "bluetoothconnect" -> "بلوتوث";
            case "mapview" -> "خريطة";
            case "vibrator" -> "اهتزاز";
            case "progressbar" -> "شريط تقدم";
            case "webview" -> "صفحة ويب";
            case "interstitialad" -> "إعلان بيني";
            case "videoview" -> "فيديو";
            case "listBool" -> "قائمة منطقية";
            case "listview" -> "قائمة";
            case "checkbox" -> "مربع اختيار";
            case "edittext" -> "خانة كتابة";
            case "firebasestorage" -> "تخزين Firebase";
            case "timepickerdialog" -> "اختيار وقت";
            case "seekbar" -> "شريط تمرير";
            case "sidebar" -> "شريط حروف";
            case "badgeview" -> "شارة";
            case "circleimageview" -> "صورة دايرة";
            case "customViews" -> "عنصر مخصص";
            case "asynctask" -> "مهمة خلفية";
            case "activity" -> "سياق الشاشة";
            case "otpview" -> "خانات كود التحقق";
            case "lottie" -> "أنيميشن Lottie";
            case "phoneauth" -> "تحقق برقم الهاتف";
            case "codeview" -> "عارض كود";
            case "recyclerview" -> "قائمة متقدمة";
            case "resource" -> "صورة";
            case "googlelogin" -> "دخول بجوجل";
            case "youtubeview" -> "مشغّل يوتيوب";
            case "cardview" -> "كارت";
            case "radiogroup" -> "مجموعة اختيار";
            case "color" -> "لون";
            case "textinputlayout" -> "صندوق كتابة";
            case "collapsingtoolbar" -> "شريط يختفي";
            case "cloudmessage" -> "إشعارات Firebase";
            case "resource_bg" -> "صورة خلفية";
            case "datepicker" -> "اختيار تاريخ";
            case "timepicker" -> "اختيار وقت";
            case "swiperefreshlayout" -> "سحب للتحديث";
            case "signinbutton" -> "زر تسجيل دخول";
            case "materialButton" -> "زر";
            case "fragmentAdapter" -> "محوّل الشاشات";
            default -> DefaultExtraMenuBean.getName(typeName);
        };
    }
}