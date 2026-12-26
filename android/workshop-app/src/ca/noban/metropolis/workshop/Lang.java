package ca.noban.metropolis.workshop;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import java.util.HashMap;
import java.util.Locale;

/** 轻量多语言：界面语言跟随系统 / 简体中文 / 繁體中文 / English。 */
public final class Lang {
    private static final String FROM = "\u4e0e\u4e1a\u4e22\u4e24\u4e2a\u4e34\u4e3a\u4e3e\u4e48\u4e49\u4e89\u4e8e\u4e91\u4ea7\u4ec5\u4ece\u4ed3\u4eec\u4ef7\u4f18\u4f1a\u4f20\u4f53\u4f59\u4fa7\u507f\u50a8\u5173\u5185\u518c\u5199\u51b2\u51c6\u51d1\u51e0\u51fb\u5212\u5219\u521b\u5220\u522b\u52a1\u52a8\u52bf\u5300\u533a\u533b\u534e\u534f\u5355\u5356\u5360\u5374\u5386\u538b\u53cc\u53d1\u53d8\u53f0\u53f7\u540e\u5417\u542f\u5458\u54cd\u56f4\u56fd\u56fe\u5706\u573a\u574f\u5757\u58f0\u5904\u5907\u590d\u5934\u5939\u5b66\u5b9e\u5ba1\u5bbd\u5bf9\u5bfc\u5c06\u5c3d\u5c42\u5c5e\u5c81\u5c97\u5e26\u5e2e\u5e76\u5e7f\u5e93\u5e94\u5f00\u5f02\u5f20\u5f39\u5f3a\u5f52\u5f53\u5f55\u5f7b\u6001\u6076\u60ac\u620f\u6237\u6267\u626b\u62a4\u62a5\u62c5\u62e9\u6302\u635f\u6362\u636e\u6446\u6491\u6570\u65ad\u65e0\u65e7\u65f6\u6635\u663e\u6652\u6655\u6682\u673a\u6743\u6761\u6765\u6781\u6784\u6807\u680b\u680f\u6811\u6837\u6863\u68c0\u697c\u6a2a\u6a31\u6b22\u6c47\u6ca1\u6d45\u6d4b\u6d4f\u6d53\u6e10\u6e38\u6e83\u6ee1\u706f\u707e\u70b9\u70c1\u70ed\u7231\u72b6\u72ec\u73af\u73b0\u753b\u76d1\u76d6\u76d8\u7801\u786e\u79bb\u79cd\u79ef\u79f0\u7b51\u7b5b\u7b7e\u7b80\u7c7b\u7d27\u7ea0\u7ea6\u7ea7\u7eaf\u7eb3\u7eb7\u7eb9\u7ebf\u7ec3\u7ec4\u7ec6\u7ec8\u7ecf\u7ed3\u7ed5\u7ed8\u7ed9\u7edc\u7edd\u7edf\u7ee7\u7eed\u7eff\u7f13\u7f16\u7f18\u7f29\u7f51\u7fa4\u8054\u811a\u817e\u8282\u82f9\u8303\u836b\u83b7\u8425\u84dd\u8651\u865a\u866b\u8865\u88c5\u89c1\u89c2\u89c4\u89c6\u89c8\u89c9\u89e6\u8ba1\u8ba4\u8ba9\u8bae\u8baf\u8bb0\u8bb8\u8bba\u8bbe\u8bbf\u8bc1\u8bc6\u8bc8\u8bc9\u8bcd\u8bd1\u8bd5\u8bdd\u8be2\u8be5\u8be6\u8bed\u8bef\u8bf4\u8bf7\u8bfb\u8c03\u8c22\u8c28\u8d1f\u8d23\u8d25\u8d26\u8d28\u8d34\u8d39\u8d44\u8d54\u8d5e\u8f66\u8f6c\u8f6f\u8f7b\u8f7d\u8f83\u8f85\u8f86\u8f91\u8f93\u8f96\u8fb9\u8fbe\u8fc7\u8fd0\u8fd8\u8fd9\u8fdb\u8fdd\u9002\u9009\u903b\u90ae\u91c7\u91ca\u91cc\u94ae\u94c1\u94fa\u94fe\u9501\u9519\u952e\u957f\u95e8\u95ea\u95ed\u95ee\u95f4\u9605\u9669\u968f\u9690\u96b6\u96fe\u9759\u9875\u9876\u9879\u987a\u987b\u9884\u9891\u9897\u9898\u989c\u989d\u98ce\u9971\u9988\u9a6c\u9a8c\u9a97";
    private static final String TO = "\u8207\u696d\u4e1f\u5169\u500b\u81e8\u7232\u8209\u9ebc\u7fa9\u722d\u65bc\u96f2\u7522\u50c5\u5f9e\u5009\u5011\u50f9\u512a\u6703\u50b3\u9ad4\u9918\u5074\u511f\u5132\u95dc\u5167\u518a\u5beb\u885d\u6e96\u6e4a\u5e7e\u64ca\u5283\u5247\u5275\u522a\u5225\u52d9\u52d5\u52e2\u52fb\u5340\u91ab\u83ef\u5354\u55ae\u8ce3\u4f54\u537b\u6b77\u58d3\u96d9\u767c\u8b8a\u81fa\u865f\u5f8c\u55ce\u5553\u54e1\u97ff\u570d\u570b\u5716\u5713\u5834\u58de\u584a\u8072\u8655\u5099\u5fa9\u982d\u593e\u5b78\u5be6\u5be9\u5bec\u5c0d\u5c0e\u5c07\u76e1\u5c64\u5c6c\u6b72\u5d17\u5e36\u5e6b\u4e26\u5ee3\u5eab\u61c9\u958b\u7570\u5f35\u5f48\u5f37\u6b78\u7576\u9304\u5fb9\u614b\u60e1\u61f8\u6232\u6236\u57f7\u6383\u8b77\u5831\u64d4\u64c7\u639b\u640d\u63db\u64da\u64fa\u6490\u6578\u65b7\u7121\u820a\u6642\u66b1\u986f\u66ec\u6688\u66ab\u6a5f\u6b0a\u689d\u4f86\u6975\u69cb\u6a19\u68df\u6b04\u6a39\u6a23\u6a94\u6aa2\u6a13\u6a6b\u6afb\u6b61\u532f\u6c92\u6dfa\u6e2c\u700f\u6fc3\u6f38\u904a\u6f70\u6eff\u71c8\u707d\u9ede\u720d\u71b1\u611b\u72c0\u7368\u74b0\u73fe\u756b\u76e3\u84cb\u76e4\u78bc\u78ba\u96e2\u7a2e\u7a4d\u7a31\u7bc9\u7be9\u7c64\u7c21\u985e\u7dca\u7cfe\u7d04\u7d1a\u7d14\u7d0d\u7d1b\u7d0b\u7dda\u7df4\u7d44\u7d30\u7d42\u7d93\u7d50\u7e5e\u7e6a\u7d66\u7d61\u7d55\u7d71\u7e7c\u7e8c\u7da0\u7de9\u7de8\u7de3\u7e2e\u7db2\u7fa3\u806f\u8173\u9a30\u7bc0\u860b\u7bc4\u852d\u7372\u71df\u85cd\u616e\u865b\u87f2\u88dc\u88dd\u898b\u89c0\u898f\u8996\u89bd\u89ba\u89f8\u8a08\u8a8d\u8b93\u8b70\u8a0a\u8a18\u8a31\u8ad6\u8a2d\u8a2a\u8b49\u8b58\u8a50\u8a34\u8a5e\u8b6f\u8a66\u8a71\u8a62\u8a72\u8a73\u8a9e\u8aa4\u8aaa\u8acb\u8b80\u8abf\u8b1d\u8b39\u8ca0\u8cac\u6557\u8cec\u8cea\u8cbc\u8cbb\u8cc7\u8ce0\u8d0a\u8eca\u8f49\u8edf\u8f15\u8f09\u8f03\u8f14\u8f1b\u8f2f\u8f38\u8f44\u908a\u9054\u904e\u904b\u9084\u9019\u9032\u9055\u9069\u9078\u908f\u90f5\u63a1\u91cb\u88cf\u9215\u9435\u92ea\u93c8\u9396\u932f\u9375\u9577\u9580\u9583\u9589\u554f\u9593\u95b1\u96aa\u96a8\u96b1\u96b8\u9727\u975c\u9801\u9802\u9805\u9806\u9808\u9810\u983b\u9846\u984c\u984f\u984d\u98a8\u98fd\u994b\u99ac\u9a57\u9a19";
    private static final HashMap<String,String> EN = new HashMap<String,String>();
    static {
        EN.put("\u9996\u9875", "Home");
        EN.put("\u5de5\u574a", "Workshop");
        EN.put("\u4fe1\u606f", "Info");
        EN.put("\u6211\u7684", "Mine");
        EN.put("\u8bbe\u7f6e", "Settings");
        EN.put("\u5237\u65b0", "Refresh");
        EN.put("\u5173\u95ed", "Close");
        EN.put("\u53d6\u6d88", "Cancel");
        EN.put("\u786e\u5b9a", "OK");
        EN.put("\u77e5\u9053\u4e86", "Got it");
        EN.put("\u4fdd\u5b58", "Save");
        EN.put("\u5220\u9664", "Delete");
        EN.put("\u79fb\u9664", "Remove");
        EN.put("\u5206\u4eab", "Share");
        EN.put("\u590d\u5236", "Copy");
        EN.put("\u641c\u7d22", "Search");
        EN.put("\u6e05\u7a7a", "Clear");
        EN.put("\u5b8c\u6210", "Done");
        EN.put("\u91cd\u8bd5", "Retry");
        EN.put("\u5b89\u88c5", "Install");
        EN.put("\u4e0b\u8f7d", "Download");
        EN.put("\u6536\u85cf", "Favorite");
        EN.put("\u5df2\u6536\u85cf", "Favorited");
        EN.put("\u5f00\u542f", "On");
        EN.put("\u5f00\u542f\u4e2d", "On");
        EN.put("\u767b\u5f55", "Log in");
        EN.put("\u52a0\u8f7d\u4e2d\u2026", "Loading\u2026");
        EN.put("\u5927\u90fd\u4f1a", "Metropolis");
        EN.put("\u5927\u90fd\u4f1a METROPOLIS", "Metropolis");
        EN.put("METROPOLIS \u00b7 \u73a9\u5bb6\u793e\u533a", "METROPOLIS \u00b7 Player Community");
        EN.put("METROPOLIS \u00b7 \u521b\u610f\u5de5\u574a", "METROPOLIS \u00b7 Creative Workshop");
        EN.put("\u672c\u5e94\u7528\u63d0\u793a", "Notice");
        EN.put("\u7f51\u7edc\u4e0d\u53ef\u7528\uff0c\u70b9\u51fb\u91cd\u8bd5", "Network unavailable. Tap to retry");
        EN.put("\u73a9\u5bb6\u6652\u57ce\u5e02", "Player Cities");
        EN.put("\u70ed\u95e8\u6a21\u7ec4 \u00b7 \u8d44\u4ea7", "Popular Mods & Assets");
        EN.put("\u8fdb\u5165\u5de5\u574a \u203a", "Open Workshop \u203a");
        EN.put("\u6682\u65f6\u6ca1\u6709\u73a9\u5bb6\u57ce\u5e02", "No player cities yet");
        EN.put("\u6682\u65f6\u6ca1\u6709\u70ed\u95e8\u4f5c\u54c1", "No popular works yet");
        EN.put("\u68c0\u67e5\u6e38\u620f\u66f4\u65b0", "Check Game Update");
        EN.put("\u67e5\u770b\u516c\u544a", "Announcements");
        EN.put("\u5b98\u65b9 QQ \u7fa4", "Official QQ Group");
        EN.put("\u68c0\u67e5\u8f6f\u4ef6\u66f4\u65b0", "Check App Update");
        EN.put("\u4e0b\u8f7d\u5927\u90fd\u4f1a\u6700\u65b0\u7248", "Download Metropolis");
        EN.put("\u4e0b\u8f7d\u5927\u90fd\u4f1a\u6700\u65b0\u7248  \u00b7  v", "Download Metropolis \u00b7 v");
        EN.put("\u8bed\u8a00", "Language");
        EN.put("\u8bed\u8a00\u4e0e\u5730\u533a", "Language & Region");
        EN.put("\u754c\u9762\u8bed\u8a00", "Interface Language");
        EN.put("\u8ddf\u968f\u7cfb\u7edf", "Follow System");
        EN.put("\u5916\u89c2", "Appearance");
        EN.put("\u5916\u89c2\u4e0e\u663e\u793a", "Appearance & Display");
        EN.put("\u901a\u7528\u4e0e\u6570\u636e", "General & Data");
        EN.put("\u66f4\u65b0\u4e0e\u5173\u4e8e", "Updates & About");
        EN.put("\u534f\u8bae\u4e0e\u5f00\u6e90", "Agreements & Open Source");
        EN.put("\u754c\u9762\u6bd4\u4f8b\u5927\u5c0f", "Interface Scale");
        EN.put("\u7d27\u51d1 85%", "Compact 85%");
        EN.put("\u6807\u51c6 100%", "Standard 100%");
        EN.put("\u8212\u9002 115%", "Comfortable 115%");
        EN.put("\u5927\u53f7 130%", "Large 130%");
        EN.put("\u4e3b\u9898\u8272 \u00b7 \u7279\u6b8a UI \u6e10\u53d8 \u00b7 \u5e03\u5c40 \u00b7 \u5c4f\u5e55\u65b9\u5411 \u00b7 \u8bed\u8a00", "Theme \u00b7 Gradient UI \u00b7 Layout \u00b7 Orientation \u00b7 Language");
        EN.put("\u7f13\u5b58 \u00b7 \u4e0b\u8f7d\u5b89\u88c5\u5305 \u00b7 \u5907\u4efd\u4e0e\u6062\u590d", "Cache \u00b7 Downloads \u00b7 Backup & Restore");
        EN.put("\u66f4\u65b0\u4e0e\u5173\u4e8e", "Updates & About");
        EN.put("\u901a\u7528\u4e0e\u5b58\u50a8", "General & Storage");
        EN.put("\u66f4\u65b0", "Updates");
        EN.put("\u9690\u79c1\u4e0e\u6743\u9650", "Privacy & Permissions");
        EN.put("\u6570\u636e\u5907\u4efd", "Backup");
        EN.put("\u5173\u4e8e\u4e0e\u5e2e\u52a9", "About & Help");
        EN.put("\u6211\u7684\u5185\u5bb9", "My Content");
        EN.put("\u6536\u85cf\u4e0e\u672c\u5730\u5185\u5bb9", "Favorites & Local");
        EN.put("\u66f4\u65b0\u4e0e\u7ef4\u62a4", "Updates & Maintenance");
        EN.put("\u6388\u6743\u4e0e\u9690\u79c1", "Permissions & Privacy");
        EN.put("\u4e3b\u9898\u8272\u4e0e\u5916\u89c2", "Theme & Appearance");
        EN.put("\u7b80\u7ea6\u98ce\u754c\u9762 \u00b7 \u6d45\u8272 / \u6df1\u8272\u4e0e\u4e3b\u9898\u8272\u53ef\u81ea\u7531\u642d\u914d", "Clean interface \u00b7 light / dark mode and accent color");
        EN.put("\u6d45\u8272", "Light");
        EN.put("\u6df1\u8272", "Dark");
        EN.put("\u96fe\u84dd", "Mist Blue");
        EN.put("\u6696\u7802", "Warm Sand");
        EN.put("\u677e\u77f3", "Turquoise");
        EN.put("\u85d5\u7d2b", "Lotus Purple");
        EN.put("\u6a31\u7c89", "Sakura");
        EN.put("\u77f3\u58a8", "Graphite");
        EN.put("\u7ecf\u5178", "Classic");
        EN.put("\u7d27\u51d1", "Compact");
        EN.put("\u5217\u8868", "List");
        EN.put("\u8272\u76f8", "Hue");
        EN.put("\u9971\u548c\u5ea6", "Saturation");
        EN.put("\u81ea\u5b9a\u4e49\u914d\u8272", "Custom color");
        EN.put("\u6211\u7684\u6536\u85cf", "My Favorites");
        EN.put("\u6700\u8fd1\u6d4f\u89c8", "Recent Views");
        EN.put("\u672c\u5730 3D \u9884\u89c8", "Local 3D Preview");
        EN.put("\u672c\u5730\u8d44\u4ea7", "Local Assets");
        EN.put("\u6a21\u578b\u7f13\u5b58\u7ba1\u7406", "Model Cache");
        EN.put("\u4e0b\u8f7d\u7ba1\u7406", "Downloads");
        EN.put("\u7c98\u8d34\u94fe\u63a5\u6253\u5f00", "Open Link from Clipboard");
        EN.put("\u6e05\u7406\u56fe\u7247\u7f13\u5b58", "Clear Image Cache");
        EN.put("\u5d29\u6e83\u65e5\u5fd7", "Crash Log");
        EN.put("\u5237\u65b0\u5168\u90e8\u5185\u5bb9", "Reload Everything");
        EN.put("\u5bfc\u51fa\u5907\u4efd", "Export Backup");
        EN.put("\u5bfc\u5165\u5907\u4efd", "Import Backup");
        EN.put("\u5173\u4e8e\u90fd\u4f1a\u5de5\u574a", "About Metropolis Workshop");
        EN.put("\u8f6f\u4ef6\u66f4\u65b0\u65e5\u5fd7", "App Changelog");
        EN.put("\u5de5\u574a\u6307\u5357", "Workshop Guide");
        EN.put("\u5e38\u89c1\u95ee\u9898", "FAQ");
        EN.put("\u8054\u7cfb\u8f6f\u4ef6\u4f5c\u8005", "Contact Developer");
        EN.put("\u5b98\u65b9\u5185\u5bb9\u4e0e\u793e\u533a", "Official Content & Community");
        EN.put("\u7528\u6237\u534f\u8bae\u4e0e\u98ce\u9669\u63d0\u793a", "Terms & Risk Notice");
        EN.put("\u7528\u6237\u534f\u8bae", "Terms of Use");
        EN.put("\u9690\u79c1\u534f\u8bae", "Privacy Policy");
        EN.put("\u514d\u8d23\u58f0\u660e", "Disclaimer");
        EN.put("\u6388\u6743\u7ba1\u7406", "Permissions");
        EN.put("\u5df2\u6536\u85cf ", "Favorites: ");
        EN.put(" \u4e2a\u4f5c\u54c1\u4e0e\u57ce\u5e02", " works & cities");
        EN.put("\u6700\u8fd1\u770b\u8fc7 ", "Viewed ");
        EN.put("\u6700\u8fd1\u770b\u8fc7", "Viewed");
        EN.put("\u672c\u5730\u6a21\u578b\u7684\u7f13\u5b58", "Local model cache");
        EN.put("\u641c\u7d22\u540d\u5b57\u3001\u4f5c\u8005", "Search title or author");
        EN.put("\u5168\u90e8", "All");
        EN.put("\u5efa\u7b51", "Buildings");
        EN.put("\u9053\u8def", "Roads");
        EN.put("\u8def\u7f51\u6a21\u677f", "Templates");
        EN.put("\u6700\u65b0", "Newest");
        EN.put("\u6700\u591a\u8d5e", "Most Liked");
        EN.put("\u6700\u591a\u4e0b\u8f7d", "Most Downloaded");
        EN.put("\u2039 \u4e0a\u4e00\u9875", "\u2039 Prev");
        EN.put("\u4e0b\u4e00\u9875 \u203a", "Next \u203a");
        EN.put("\u6700\u8fd1\uff1a", "Recent:");
        EN.put("\u6b63\u5728\u52a0\u8f7d\u5de5\u574a\u2026", "Loading workshop\u2026");
        EN.put("\u52a0\u8f7d\u5931\u8d25\uff0c\u70b9\u6b64\u91cd\u8bd5", "Failed. Tap to retry");
        EN.put("\u6ca1\u6709\u627e\u5230\u4f5c\u54c1", "No works found");
        EN.put("\u7b2c 1 / 1 \u9875", "Page 1 / 1");
        EN.put("\u5171\u627e\u5230 ", "Found ");
        EN.put(" \u4e2a\u4f5c\u54c1", " works");
        EN.put("\u7b2c ", "Page ");
        EN.put(" \u9875", "");
        EN.put("\u4e0a\u4f20\u4f5c\u54c1", "Upload Work");
        EN.put("\u53d1\u5e03\u4f60\u7684\u8d44\u4ea7\u5305 \u00b7 noban.ca", "Publish your asset pack \u00b7 noban.ca");
        EN.put("\u57fa\u672c\u4fe1\u606f", "Basic Info");
        EN.put("\u4f5c\u54c1\u540d\u79f0 *", "Title *");
        EN.put("\u5185\u5bb9\u8bf4\u660e", "Description");
        EN.put("\u6635\u79f0 *", "Nickname *");
        EN.put("\u7ba1\u7406\u7801 *", "Admin Key *");
        EN.put("\u8d44\u4ea7\u6587\u4ef6\u4e0e\u622a\u56fe", "Asset File & Screenshots");
        EN.put("\u8d44\u4ea7\u5305\u6587\u4ef6\uff08zip / json\uff09*", "Asset Pack (zip / json) *");
        EN.put("\u672a\u9009\u62e9\u6587\u4ef6", "No file selected");
        EN.put("\u9009\u62e9\u6587\u4ef6", "Choose File");
        EN.put("\u9884\u89c8\u622a\u56fe\uff08\u53ef\u9009\uff0c\u6700\u591a 6 \u5f20\uff09", "Screenshots (optional, up to 6)");
        EN.put("\u672a\u9009\u62e9\u622a\u56fe", "No screenshots");
        EN.put("\u6dfb\u52a0\u56fe\u7247", "Add Images");
        EN.put("\u53d1\u5e03\u4f5c\u54c1", "Publish Work");
        EN.put("\u6b63\u5728\u4e0a\u4f20\u2026", "Uploading\u2026");
        EN.put("\u5de5\u574a\u4f5c\u54c1", "Workshop Work");
        EN.put("\u70b9\u51fb\u518d\u6b21\u67e5\u770b", "Tap to view again");
        EN.put("\u70b9\u51fb\u67e5\u770b\u8be6\u60c5", "Tap for details");
        EN.put("\u8fd8\u6ca1\u6709\u6536\u85cf\u3002", "No favorites yet.");
        EN.put("\u8fd8\u6ca1\u6709\u6d4f\u89c8\u8bb0\u5f55\u3002\u6253\u5f00\u4efb\u610f\u4f5c\u54c1\u6216\u57ce\u5e02\u8be6\u60c5\u540e\u4f1a\u81ea\u52a8\u8bb0\u5f55\u5728\u8fd9\u91cc\u3002", "No recent views yet.");
        EN.put("\u5df2\u53d1\u5e03", "Published");
        EN.put("\u53d1\u5e03\u6210\u529f", "Published");
        EN.put("\u53d1\u5e03\u6210\u529f\uff01\u4f5c\u54c1\u5df2\u51fa\u73b0\u5728\u521b\u610f\u5de5\u574a\u3002", "Published! Your work is now in the workshop.");
        EN.put("\u7559\u5728\u672c\u9875", "Stay Here");
        EN.put("\u67e5\u770b\u4f5c\u54c1", "View Work");
        EN.put("\u53d1\u5e03\u5931\u8d25\uff1a", "Publish failed: ");
        EN.put("\u7f51\u7edc\u9519\u8bef\u6216\u4e0a\u4f20\u5931\u8d25\uff0c\u8bf7\u68c0\u67e5\u7f51\u7edc\u540e\u91cd\u8bd5", "Network or upload error. Please retry.");
        EN.put("\u53d1\u73b0\u8f6f\u4ef6\u65b0\u7248\u672c", "New App Version");
        EN.put("\u5f53\u524d\u7248\u672c v", "Current v");
        EN.put("\u66f4\u65b0\u5185\u5bb9", "What's New");
        EN.put("\u7acb\u5373\u66f4\u65b0", "Update Now");
        EN.put("\u7a0d\u540e\u66f4\u65b0", "Later");
        EN.put("\u8df3\u8fc7\u6b64\u7248\u672c", "Skip This Version");
        EN.put("\u5df2\u66f4\u65b0\u5230 v", "Updated to v");
        EN.put("\u611f\u8c22\u4f7f\u7528\u90fd\u4f1a\u5de5\u574a\uff0c\u672c\u6b21\u66f4\u65b0\u5df2\u5b8c\u6210\uff0c\u6570\u636e\u4e0d\u4f1a\u4e22\u5931\u3002", "Thanks for using Metropolis Workshop. Your data is safe.");
        EN.put("\u5de5\u4f5c\u533a", "Workspace");
        EN.put("\u4f5c\u54c1\u8be6\u60c5", "Work Details");
        EN.put("\u2039 \u8fd4\u56de", "\u2039 Back");
        EN.put("\u590d\u5236\u4f5c\u54c1\u94fe\u63a5", "Copy Link");
        EN.put("\u4f5c\u54c1\u94fe\u63a5", "Work Link");
        EN.put("\u5305 id", "Pack ID");
        EN.put("\u6362\u4e00\u680b", "Next Model");
        EN.put("\u56fe\u7247\u4e0e\u6587\u4ef6\u8bbf\u95ee", "Image & File Access");
        EN.put("\u7ba1\u7406 / \u64a4\u56de", "Manage");
        EN.put("\u53bb\u6388\u6743", "Authorize");
        EN.put("\u5141\u8bb8", "Allow");
        EN.put("\u64a4\u56de", "Revoke");
        EN.put("\u7cfb\u7edf\u8bbe\u7f6e", "System Settings");
        EN.put("\u540c\u610f", "Agree");
        EN.put("\u8f93\u5165\u4f5c\u54c1\u540d", "Enter title");
        EN.put("\u8bf7\u8f93\u5165", "Please enter");
        EN.put("\u641c\u7d22\u6700\u8fd1\u6d4f\u89c8", "Search recent views");
        EN.put("\u641c\u7d22\u6536\u85cf", "Search favorites");
        EN.put("\u65b0\u5efa\u5206\u7ec4", "New Group");
        EN.put("\u5168\u90e8\u5206\u7ec4", "All Groups");
        EN.put("\u6dfb\u52a0\u5907\u6ce8", "Add Note");
        EN.put("\u79fb\u52a8\u5230\u5206\u7ec4", "Move to Group");
        EN.put("\u9ed8\u8ba4\u5206\u7ec4", "Default");
        EN.put("\u5907\u4efd\u5df2\u5bfc\u51fa", "Backup exported");
        EN.put("\u5907\u4efd\u5df2\u5bfc\u5165", "Backup imported");
        EN.put("\u6ca1\u6709\u53ef\u7528\u7684\u6587\u4ef6\u9009\u62e9\u5668", "No file picker available");
        EN.put("\u7248\u672c 1.1.0 \u6b63\u5f0f\u7248", "Version 1.1.0");
        EN.put("\u6570\u636e\u6765\u6e90 noban.ca", "Data from noban.ca");
        EN.put("\u672c\u8f6f\u4ef6\u65e0\u540e\u53f0\u670d\u52a1\u5668\uff0c\u6240\u6709\u8bbe\u7f6e\u3001\u6536\u85cf\u4e0e\u8bb0\u5f55\u4ec5\u4fdd\u5b58\u5728\u672c\u673a", "No backend server. All settings, favorites and records stay on this device.");
        EN.put("\u5b66\u4e60", "Learn");
        EN.put("\u4e0d\u652f\u6301", "Not supported");
        EN.put("\u672a\u77e5\u9519\u8bef", "Unknown error");
        EN.put("\u6587\u4ef6\u8fc7\u5927", "File too large");
        EN.put("\u9009\u62e9\u8d44\u4ea7\u5305\uff08zip / json\uff09", "Choose asset pack (zip / json)");
        EN.put("\u9009\u62e9\u9884\u89c8\u622a\u56fe\uff08\u6700\u591a 6 \u5f20\uff09", "Choose screenshots (up to 6)");
        EN.put("\u5df2\u9009\u62e9 ", "Selected ");
        EN.put(" \u5f20\u622a\u56fe", " screenshots");
        EN.put("\u6b63\u5728\u68c0\u67e5\u8d44\u4ea7\u5305\u2026", "Checking asset pack\u2026");
        EN.put("\u68c0\u67e5\u901a\u8fc7", "Check passed");
        EN.put("\u68c0\u67e5\u5b8c\u6210", "Check finished");
        EN.put("\u53d1\u5e03\u524d\u68c0\u67e5", "Pre-upload Check");
        EN.put("\u91cd\u65b0\u68c0\u67e5", "Check Again");
        EN.put("\u590d\u5236\u68c0\u67e5\u62a5\u544a", "Copy Report");
        EN.put("\u4ecd\u7136\u53d1\u5e03", "Publish Anyway");
        EN.put("\u8fd4\u56de\u4fee\u6539", "Edit");
        EN.put("\u7ee7\u7eed\u53d1\u5e03", "Continue Publishing");
        EN.put("\u4e3b\u8272", "Accent");
        EN.put("\u9ed8\u8ba4", "Default");
        EN.put("\u7cfb\u7edf", "System");
        EN.put("\u901a\u77e5", "Notifications");
        EN.put("\u5b89\u5168", "Security");
        EN.put("\u5b58\u50a8", "Storage");
        EN.put("\u6e05\u9664\u7f13\u5b58", "Clear Cache");
        EN.put("\u7f13\u5b58", "Cache");
        EN.put("\u5173\u4e8e", "About");
        EN.put("\u5e2e\u52a9", "Help");
        EN.put("\u5b98\u7f51", "Website");
        EN.put("\u9000\u51fa", "Exit");
        EN.put("\u52a0\u5165 QQ \u7fa4", "Join QQ Group");
        EN.put("\u6253\u5f00\u94fe\u63a5", "Open Link");
        EN.put("\u590d\u5236\u94fe\u63a5", "Copy Link");
        EN.put("\u6253\u5f00", "Open");
        EN.put("\u8fd4\u56de\u9876\u90e8", "Back to Top");
        EN.put("\u66f4\u591a", "More");
        EN.put("\u6536\u8d77", "Collapse");
        EN.put("\u5c55\u5f00", "Expand");
        EN.put("\u641c\u7d22\u5386\u53f2", "Search History");
        EN.put("\u6ca1\u6709\u641c\u7d22\u7ed3\u679c", "No results");
        EN.put("\u8bf7\u8f93\u5165\u5173\u952e\u8bcd", "Enter keyword");
        EN.put("\u91cd\u7f6e", "Reset");
        EN.put("\u5e94\u7528", "Apply");
        EN.put("\u786e\u8ba4", "Confirm");
        EN.put("\u63d0\u793a", "Notice");
        EN.put("\u6210\u529f", "Success");
        EN.put("\u5931\u8d25", "Failed");
        EN.put("\u6b63\u5728\u52a0\u8f7d\u2026", "Loading\u2026");
        EN.put("\u6b63\u5728\u66f4\u65b0\u2026", "Updating\u2026");
        EN.put("\u5f53\u524d\u7248\u672c\uff1a", "Current version: ");
        EN.put("\u6700\u65b0\u7248\u672c\uff1a", "Latest version: ");
        EN.put("\u4e0b\u8f7d\u5e76\u5b89\u88c5", "Download & Install");
        EN.put("\u68c0\u67e5\u66f4\u65b0", "Check for Updates");
        EN.put("\u6682\u4e0d\u66f4\u65b0", "Not Now");
        EN.put("创意工坊", "Creative Workshop");
        EN.put("发现玩家作品 · 建筑 / 道路 / 路网模板", "Discover player works · Buildings / Roads / Network templates");
        EN.put("搜索作品、作者或类型", "Search works, authors or types");
        EN.put("搜索作品、作者、建筑或道路", "Search works, authors, buildings or roads");
        EN.put("♡ 我的收藏", "♡ Favorites");
        EN.put("本页没有已收藏作品，可取消筛选或翻页", "No favorites on this page. Clear the filter or turn the page.");
        EN.put("都会工坊 · 官方下载", "Metropolis Workshop · Official Download");
        EN.put("安卓安装包 · 安装完成后自动清理安装包", "Android APK · Installer is removed after installation");
        EN.put("立即下载安装包  ↓", "Download APK now  ↓");
        EN.put("下载大都会最新版", "Download the latest Metropolis");
        EN.put("通用与存储", "General & Storage");
        EN.put("游戏下载", "Game Download");
        EN.put("历史版本", "Version History");
        EN.put("官方公告", "Official Announcements");
        EN.put("游戏官方 QQ 群", "Official Game QQ Group");
        EN.put("问题反馈（GitHub）", "Report a Bug (GitHub)");
        EN.put("清理图片缓存", "Clear Image Cache");
        EN.put("模型缓存管理", "Model Cache");
        EN.put("刷新全部内容", "Reload Everything");
        EN.put("导出备份", "Export Backup");
        EN.put("导入备份", "Import Backup");
        EN.put("粘贴链接打开", "Open Link from Clipboard");
        EN.put("发布你的资产包 · noban.ca", "Publish your asset pack · noban.ca");
        EN.put("基本信息", "Basic Info");
        EN.put("作品名称 *", "Title *");
        EN.put("内容说明", "Description");
        EN.put("昵称 *", "Nickname *");
        EN.put("管理码 *", "Admin Key *");
        EN.put("资产文件与截图", "Asset File & Screenshots");
        EN.put("选择文件", "Choose File");
        EN.put("未选择文件", "No file selected");
        EN.put("添加图片", "Add Images");
        EN.put("预览截图（可选，最多 6 张）", "Screenshots (optional, up to 6)");
        EN.put("主题色与外观", "Theme & Appearance");
        EN.put("首页 / 工坊布局", "Home / Workshop Layout");
        EN.put("自定义配色", "Custom Colors");
        EN.put("经典", "Classic");
        EN.put("紧凑", "Compact");
        EN.put("列表", "List");
        EN.put("系统设置", "System Settings");
        EN.put("检查更新授权", "Update Check Permission");
        EN.put("同意并继续", "Agree & Continue");
        EN.put("暂不同意", "Not Now");
        EN.put("不同意", "Decline");
        EN.put("允许", "Allow");
        EN.put("撤回", "Revoke");
        EN.put("去授权", "Authorize");
        EN.put("管理 / 撤回", "Manage / Revoke");
        EN.put("尚未选择 · 首次使用时询问", "Not set · Asked on first use");
        EN.put("一键导入游戏", "One-tap Import to Game");
        EN.put("本地文件", "Local File");
        EN.put("3D 预览", "3D Preview");
        EN.put("复制链接", "Copy Link");
        EN.put("本应用提示", "Notice");
        EN.put("官方内容与社区", "Official Content & Community");
        EN.put("语言、外观、更新与隐私权限", "Language, appearance, updates & privacy");
        EN.put("语言、外观、通用、权限与备份", "Language, appearance, general, permissions & backup");
        EN.put("清空缩略图与预览图缓存", "Clear thumbnail and preview caches");
        EN.put("检测都会工坊新版本并内置更新", "Check for a new Workshop version and update in-app");
        EN.put("对比已安装《大都会》与官网版本", "Compare installed Metropolis with the official version");
        EN.put("重新加载首页与工坊数据", "Reload Home and Workshop data");
        EN.put("收藏、浏览历史与设置保存为 JSON 文件", "Save favorites, history and settings to a JSON file");
        EN.put("从备份文件恢复本机收藏与设置", "Restore local favorites and settings from a backup file");
        EN.put("服务条款、使用风险与禁止行为", "Terms, risks and prohibited conduct");
        EN.put("信息收集、权限与你的权利", "Data collection, permissions and your rights");
        EN.put("非官方、内容来源与责任范围", "Unofficial status, sources and liability");
        EN.put("官方内容 · 更新日志 · 社区 · 无后台本地应用", "Official content · Changelog · Community · Local app, no backend");
        EN.put("收藏、记录与下载 · 数据仅存本机", "Favorites, history & downloads · Stored on device");
        EN.put("旧版安装包 · 对比排查问题", "Older APKs · Compare and troubleshoot");
        EN.put("游戏更新日志与配图", "Game changelog and images");
        EN.put("资产格式、上传规则与可复制示例", "Asset formats, upload rules and copyable examples");
        EN.put("大都会官方群 · 非软件作者群", "Official Metropolis group · Not the developer group");
        EN.put("BUG / 闪退 / 功能建议 · 直达 GitHub Issues", "Bugs / crashes / ideas · Opens GitHub Issues");
        EN.put("都会工坊作者 QQ：3533212525", "Workshop developer QQ: 3533212525");
        EN.put("检查不到更新、导入失败、3D 预览等", "Update checks, import issues, 3D preview and more");
        EN.put("查看、安装或删除已下载的安装包", "View, install or delete downloaded APKs");
        EN.put("识别剪贴板里的 noban.ca/p/… 链接", "Detect noban.ca/p/… links in clipboard");
        EN.put("离线预览已下载 / 已导入模型", "Preview downloaded / imported models offline");
        EN.put("语言、外观、更新与隐私权限", "Language, appearance, updates & privacy");
        EN.put("语言、外观、通用、权限与备份", "Language, appearance, general, permissions & backup");
        EN.put("最新 v", "Latest v");
        EN.put(" · 非官方客户端", " · Unofficial client");
        EN.put("各版本更新内容", "Changelog for all versions");

        EN.put("节日摆件", "Festival Ornaments");
        EN.put("节日音乐", "Festival Music");
        EN.put("♪ 节日音乐", "♪ Festival Music");
        EN.put("正在播放", "Now playing");
        EN.put("已关闭", "Off");
        EN.put("▶ 播放音乐", "▶ Play music");
        EN.put("♪ 播放中", "♪ Playing");
        EN.put("🔇 关闭音乐", "🔇 Turn off music");
        EN.put("正在播放节日音乐", "Playing festival music");
        EN.put("开始播放节日音乐", "Festival music started");
        EN.put("已关闭节日音乐", "Festival music turned off");
        EN.put("节日音乐本来就是关闭状态", "Festival music is already off");
        EN.put("音频初始化失败", "Audio failed to start");
    }
    private Lang() { }
    public static final String[] CODES = {"system","zh-CN","zh-TW","en","ja","ko","es","fr","de","pt","ru","ar","hi","id","vi","th","tr","it"};
    public static final String[] NAMES = {"跟随系统","简体中文","繁體中文","English","日本語","한국어","Español","Français","Deutsch","Português","Русский","العربية","हिन्दी","Bahasa Indonesia","Tiếng Việt","ไทย","Türkçe","Italiano"};

    public static boolean isSupported(String code) {
        if (code == null) return false;
        for (String c : CODES) if (c.equals(code)) return true;
        return false;
    }

    public static String displayName(String code) {
        for (int i = 0; i < CODES.length; i++) if (CODES[i].equals(code)) return NAMES[i];
        return NAMES[0];
    }

    public static String mode(Context c) {
        if (c == null) return "zh-CN";
        try {
            SharedPreferences p = c.getSharedPreferences("workshop_app", Context.MODE_PRIVATE);
            String m = p.getString("lang", "system");
            if (isSupported(m) && !"system".equals(m)) return m;
        } catch (Exception ignored) { }
        Locale l = Locale.getDefault();
        String lang = l == null ? "zh" : l.getLanguage();
        String country = l == null ? "" : l.getCountry();
        if ("zh".equals(lang)) {
            if ("TW".equals(country) || "HK".equals(country) || "MO".equals(country)) return "zh-TW";
            return "zh-CN";
        }
        if ("in".equals(lang)) lang = "id";
        for (String code : I18n.NEW_CODES) if (code.equals(lang)) return code;
        return "en";
    }
    public static String tr(Context c, CharSequence cs) {
        if (cs == null) return null;
        String s = cs.toString();
        String m = mode(c);
        if ("zh-CN".equals(m)) return s;
        if ("zh-TW".equals(m)) return toTraditional(s);
        if ("en".equals(m)) return toEnglish(s);
        String hit = I18n.tr(m, s);
        if (hit != null) return hit;
        if ("ja".equals(m)) {
            String dyn = I18n.dynamicJa(s);
            if (dyn != null) return dyn;
        }
        // 未覆盖的长文先回退英文，再回退原文
        String en = toEnglish(s);
        if (!en.equals(s) || EN.containsKey(s)) return en;
        return s;
    }
    private static String toTraditional(String s) {
        StringBuilder sb = null;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            int idx = FROM.indexOf(ch);
            if (idx >= 0) {
                if (sb == null) sb = new StringBuilder(s);
                sb.setCharAt(i, TO.charAt(idx));
            }
        }
        return sb == null ? s : sb.toString();
    }
    private static String toEnglish(String s) {
        String hit = EN.get(s);
        if (hit != null) return hit;
        // 常见动态句子的轻量替换，未命中部分保持原文
        String out = s;
        String[][] phrases = {
            {"已收藏 ", "Favorites: "}, {"（本页）", " (this page)"}, {" 个作品与城市", " works & cities"}, {"最近看过 ", "Viewed "},
            {"下载大都会最新版  v", "Download latest Metropolis  v"}, {"下载大都会最新版", "Download latest Metropolis"},
            {"下载大都会最新版  ·  v", "Download Metropolis · v"}, {"下载大都会最新版 · v", "Download Metropolis · v"}, {"共找到 ", "Found "}, {" 个作品", " works"},
            {"第 ", "Page "}, {" 页", ""}, {"已选择 ", "Selected "}, {" 张截图", " screenshots"},
            {"版本 1.1.0 正式版", "Version 1.1.0"}, {"个模型 · ", " models · "}, {"当前版本 v", "Current v"},
            {"最新版本 v", "Latest v"}, {"已更新到 v", "Updated to v"}, {"已跳过 v", "Skipped v"},
            {"‹ 返回", "‹ Back"}, {"返回", "Back"}, {" 个", ""}, {"版本 ", "Version "},
            {" · 数据来源 noban.ca", " · Data from noban.ca"},
            {"本软件无后台服务器，所有设置、收藏与记录仅保存在本机", "No backend server. All settings, favorites and records stay on this device."}
        };
        for (String[] p : phrases) {
            if (out.contains(p[0])) out = out.replace(p[0], p[1]);
        }
        // 常见后缀按钮
        if (out.startsWith("检查软件更新")) out = out.replace("检查软件更新", "Check App Update");
        return out;
    }
}
