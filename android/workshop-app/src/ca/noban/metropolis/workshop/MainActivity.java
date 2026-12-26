package ca.noban.metropolis.workshop;

import android.app.Activity;
import android.app.DownloadManager;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.MediaPlayer;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.provider.OpenableColumns;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Surface;
import android.view.TextureView;
import android.graphics.SurfaceTexture;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.webkit.MimeTypeMap;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** 都会工坊原生客户端：原生首页 / 工坊 / 上传 / 信息 / 我的 / 作品详情，简约风 UI。 */
public class MainActivity extends Activity {

    private int INK = 0xFF17181B;
    private int SUB = 0xFF7E828B;
    private int RED = 0xFFD84A36;
    private int TXT_BODY = 0xFF2C2F36;
    private int TXT_MUTED = 0xFF565A62;
    private int TXT_SECONDARY = 0xFF666B76;
    private int TXT_HINT = 0xFF9CA0A8;
    private int PH_COLOR = 0x14000000;
    private int darkMode = 0;   // 0 跟随系统 1 浅色 2 深色
    private boolean dark = false;
    private String latestDate = "", latestSize = "";
    private static final int REQ_LOCAL_GLB = 4098;
    private static final String APP_UPDATE_RELEASE_API = "https://api.github.com/repos/Linxin-lx/duhui-workshop/releases/latest";
    private static final String APP_UPDATE_RELEASES_API = "https://api.github.com/repos/Linxin-lx/duhui-workshop/releases?per_page=20";
    private static final String APP_UPDATE_RELEASES_PAGE = "https://github.com/Linxin-lx/duhui-workshop/releases/latest";
    private static final String APP_FEEDBACK_URL = "https://github.com/Linxin-lx/duhui-workshop/issues";
    private Dialog modelDialog = null;
    private ModelView localModelView = null;
    private boolean appCheckedThisSession = false;
    private int appUpdatePromptedSession = 0;
    private String pendingAppUpdateUrl = null;
    private Runnable pendingMediaAction = null;
    private Runnable pendingAllFilesAction = null;
    private Runnable pendingInstallAction = null;
    private static final int REQ_MEDIA = 5301;
    private static final int REQ_INSTALL_ONBOARD = 5302;
    private long appUpdateDownloadId = -1L;
    private boolean gameAutoChecked = false;
    private TextView favChip = null;
    private String curDetailTitle = "", curDetailCity = "0";
    private boolean externalHandled = false;
    private ScrollView wsScrollView = null;
    /** 首页 / 工坊布局预设：0 经典，1 紧凑三列，2 单列列表 */
    private int layoutPreset = 0;
    private static final String[] LAYOUT_NAMES = {"经典", "紧凑", "列表"};
    private android.content.BroadcastReceiver dlReceiver = null;
    private TextView quickDlBtn = null;
    private GlassDrawable navGlass = null;
    private Bitmap navBlurBmp = null, navBlurBmp2 = null;
    private boolean navBufFlip = false;
    private AmbientBackgroundView ambientView = null;
    private final Runnable backdropTicker = new Runnable() {
        @Override public void run() {
            refreshNavBackdrop();
            ui.postDelayed(this, 80);
        }
    };

    private static final String[] PRESET_NAMES = {"雾蓝", "暖砂", "松石", "藕紫", "樱粉", "石墨"};
    private static final int[] PRESET_HUE = {216, 26, 170, 268, 338, 220};
    private static final int[] PRESET_SAT = {48, 34, 36, 34, 38, 6};
    private int themeIdx = 0;          // -1 = 自定义
    private int hue = 216, sat = 48, bgIntensity = 46;
    private boolean holidayAuto = true;
    private HolidayTheme.Festival activeHoliday = null;
    private int accent = 0xFF2F66D8;
    private int bgBaseColor = 0xFFF5F7FB;
    // 特殊 UI：可自定义渐变
    private float uiScale = 1f;
    private boolean uiGradient = false;
    private boolean gradFollowAccent = true;
    private int gradDir = 0;          // 0 上→下  1 左→右  2 斜向
    private int gradStrength = 55;    // 0-100
    private int gradStartColor = 0xFF5491EB;
    private int gradEndColor = 0xFF243B6B;
    private int accentOverride = 0;   // 非 0 时直接使用渐变预设主色
    private static final int[] GRAD_COLORS = {0xFF5491EB, 0xFF5AC8FA, 0xFF39C5BB, 0xFF4ADE80, 0xFFF2B84B, 0xFFF97316, 0xFFEC6AA6, 0xFF9B7BF0};
    private int[] blobColors = new int[5];
    private static android.graphics.Bitmap frostBmp = null;
    private String latestVersion = "1.0.4";

    // 高度自定义：自定义背景图片/视频、遮罩、卡片不透明度、屏幕方向
    private String customBgType = "none"; // none / image / video
    private String customBgPath = "";
    private int bgDimPct = 35;          // 0-80 背景遮罩强度
    private int uiOpacity = 100;        // 30-100 卡片不透明度
    private String orientationPref = "auto"; // auto / portrait / landscape
    private ImageView customBgImage = null;
    private BackgroundVideoView customBgVideo = null;
    private View customBgDim = null;

    private Parsers.Detail pendingImport = null;
    private TextView detailDlBtn = null;
    private boolean importing = false;
    private AutoImporter.Pack pendingTreePack = null;
    private Parsers.Detail pendingTreeDetail = null;
    private TextView pendingTreeBtn = null;

    // 3D 预览
    private ModelView modelView = null;
    private Glb.Model currentModel = null;
    private AutoImporter.Pack previewPack = null;
    private List<File> previewGlbs = null;
    private int previewIdx = 0;
    private FrameLayout previewBox = null;
    private TextView previewHint = null;
    private TextView previewSwitch = null;
    private String previewDetailId = null;

    private static int withAlpha(int color, int alpha) { return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24); }

    private static int blendColor(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int aa = Color.alpha(a), ba = Color.alpha(b);
        int r = Math.round(Color.red(a) * (1 - t) + Color.red(b) * t);
        int g = Math.round(Color.green(a) * (1 - t) + Color.green(b) * t);
        int bl = Math.round(Color.blue(a) * (1 - t) + Color.blue(b) * t);
        int al = Math.round(aa * (1 - t) + ba * t);
        return Color.argb(al, r, g, bl);
    }

    private static int hsv(int h, int s, int v) {
        return Color.HSVToColor(new float[]{((h % 360) + 360) % 360, Math.max(0, Math.min(100, s)) / 100f, Math.max(0, Math.min(100, v)) / 100f});
    }

    /** 根据色相/饱和度/背景浓度推导主色、底色与 5 个低饱和光晕色。 */
    private void applyThemeColors() {
        int[] off = {0, 34, -30, 68, -64};
        float k = Math.max(0f, Math.min(1f, bgIntensity / 100f));
        if (dark) {
            accent = accentOverride != 0 ? accentOverride : hsv(hue, 48 + sat / 3, 92);
            bgBaseColor = 0xFF0F1115;
        } else {
            accent = accentOverride != 0 ? accentOverride : hsv(hue, 54 + sat / 3, 78);
            bgBaseColor = 0xFFF5F6F8;
        }
        activeHoliday = HolidayTheme.current(new java.util.Date());
        // 特殊 UI 渐变：默认跟随主题色生成；关闭跟随时使用用户自定义起止色
        if (gradFollowAccent) {
            gradStartColor = accent;
            gradEndColor = blendColor(accent, dark ? 0xFF0A0D14 : 0xFFFFFFFF, dark ? 0.62f : 0.46f);
        }
        // 用户选择的主题色 / 预设优先，不再被节日配色强制覆盖成红色
        for (int i = 0; i < 5; i++) blobColors[i] = 0x00000000;
    }

    private static final int REQ_PACK = 5201;
    private static final int REQ_SHOTS = 5202;
    private static final int REQ_BACKUP = 5203;
    private static final int REQ_MODS_TREE = 5204;
    private static final int REQ_EDIT_PACK = 5211;
    private static final int REQ_EDIT_SHOT = 5212;
    private static final int REQ_BG_IMAGE = 5231;
    private static final int REQ_BG_VIDEO = 5232;

    private SharedPreferences prefs;
    private boolean glass = true;
    private boolean navVertical = false;

    private FrameLayout root;
    private FrameLayout contentHost;
    private LinearLayout navPill;
    private final java.util.HashMap<String, FrameLayout> navItems = new java.util.HashMap<String, FrameLayout>();
    private final java.util.HashMap<String, TextView> navLabels = new java.util.HashMap<String, TextView>();
    private final java.util.HashMap<String, NavIconView> navIcons = new java.util.HashMap<String, NavIconView>();
    private final java.util.HashMap<String, View> navDots = new java.util.HashMap<String, View>();
    private String activeTab = "home";

    private final ExecutorService bg = Executors.newCachedThreadPool();
    private final Handler ui = new Handler(Looper.getMainLooper());

    // 首页
    private ScrollView pageHome;
    private LinearLayout homeList;
    private boolean homeLoaded = false;

    // 工坊
    private LinearLayout pageWorkshop;
    private LinearLayout wsGrid;
    private LinearLayout wsTypeChips, wsSortChips;
    private EditText wsSearch;
    private TextView wsStatus, wsPageInfo;
    private String wsType = "", wsSort = "new", wsQuery = "";
    private boolean wsFavOnly = false;
    private HorizontalScrollView wsHistoryHs = null;
    private int wsPage = 1, wsMaxPage = 1;
    private boolean wsLoaded = false, wsLoading = false;

    // 上传
    private ScrollView pageUpload;
    private EditText upTitle, upBody, upNick, upKey;
    private TextView upPackName, upShotsInfo, upSubmit, upStatus;
    private ProgressBar upProgress;
    private Uri packUri = null;
    private final List<Uri> shotUris = new ArrayList<Uri>();
    private boolean uploading = false;
    // 修改已发布作品（管理码验证后的编辑表单）
    private String editWorkId = null, editWorkKey = null;
    private Uri editPackUri = null, editShotUri = null;
    private TextView editPackLabel = null, editShotLabel = null;
    private AutoImporter.Inspection uploadCheckResult = null;
    private String uploadCheckedKey = "";
    private String uploadWarnConfirmedFor = "";

    // 信息 / 我的
    private ScrollView pageInfo, pageMine;
    private LinearLayout infoList, mineList;

    // 详情浮层
    private FrameLayout detailOverlay = null;
    private FrameLayout settingsOverlay = null;
    private String detailId = null;

    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density * uiScale); }
    private Typeface sansBold() { return Typeface.create("sans-serif", Typeface.BOLD); }
    private Typeface sansMedium() { return Typeface.create("sans-serif-medium", Typeface.NORMAL); }
    private Typeface sansBlack() { return Typeface.create("sans-serif-black", Typeface.NORMAL); }

    // ============================================================ 生命周期
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        installCrashLogger();
        prefs = getSharedPreferences("workshop_app", MODE_PRIVATE);
        glass = prefs.getBoolean("glass", true);
        themeIdx = prefs.getInt("theme", 0);
        if (themeIdx < -1 || themeIdx >= PRESET_NAMES.length) themeIdx = 0;
        hue = prefs.getInt("hue", PRESET_HUE[Math.max(0, themeIdx)]);
        sat = prefs.getInt("sat", PRESET_SAT[Math.max(0, themeIdx)]);
        uiScale = Math.max(0.75f, Math.min(1.4f, prefs.getInt("uiScale", 100) / 100f));
        accentOverride = prefs.getInt("accentOverride", 0);
        uiGradient = prefs.getBoolean("uiGradient", false);
        gradFollowAccent = prefs.getBoolean("gradFollow", true);
        gradDir = prefs.getInt("gradDir", 0);
        gradStrength = prefs.getInt("gradStrength", 55);
        gradStartColor = prefs.getInt("gradStartColor", 0xFF5491EB);
        gradEndColor = prefs.getInt("gradEndColor", 0xFF243B6B);
        bgIntensity = prefs.getInt("bgIntensity", 46);
        darkMode = prefs.getInt("darkMode", 0);
        customBgType = prefs.getString("customBgType", "none");
        customBgPath = prefs.getString("customBgPath", "");
        bgDimPct = prefs.getInt("bgDimPct", 35);
        uiOpacity = prefs.getInt("uiOpacity", 100);
        if (uiOpacity < 30 || uiOpacity > 100) uiOpacity = 100;
        orientationPref = prefs.getString("orientation", "auto");
        holidayAuto = true;
        latestVersion = prefs.getString("latestVersion", latestVersion);
        applyPalette();
        // 节日期间自动默认启用该节日的限定渐变主题（例如圣诞节红绿渐变）。
        // 同一节日里用户若手动切换过其他主题，本次节日内不再强制覆盖；下一个节日会重新自动切换。
        HolidayTheme.Festival autoFest = HolidayTheme.current(new java.util.Date());
        if (autoFest != null) {
            String dismissed = prefs.getString("holidayThemeDismissed", "");
            String applied = prefs.getString("holidayThemeApplied", "");
            if (!autoFest.id.equals(dismissed) && !autoFest.id.equals(applied)) {
                uiGradient = true;
                gradFollowAccent = false;
                gradDir = 2;
                gradStrength = 56;
                boolean isXmas = "xmas".equals(autoFest.id) || "xmasEve".equals(autoFest.id);
                gradStartColor = isXmas ? (dark ? 0xFFB95C68 : 0xFFC96A72) : autoFest.accent(dark);
                gradEndColor = isXmas ? (dark ? 0xFF4F8F6B : 0xFF6FA98A) : HolidayTheme.secondary(autoFest, dark);
                accentOverride = gradStartColor;
                prefs.edit().putString("holidayThemeApplied", autoFest.id).apply();
                persistTheme();
            }
        }
        applyThemeColors();
        if (savedInstanceState != null) {
            String t = savedInstanceState.getString("tab");
            if (t != null) activeTab = t;
        layoutPreset = prefs.getInt("layoutPreset", 0);
        if (layoutPreset < 0 || layoutPreset > 2) layoutPreset = 0;
        }
        Window w = getWindow();
        // 边到边：状态栏/导航栏透明，背景直接铺到最顶，不再出现顶部白条
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 29) {
            w.setStatusBarContrastEnforced(false);
            w.setNavigationBarContrastEnforced(false);
        }
        if (Build.VERSION.SDK_INT >= 21) w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        applySystemBarIcons();
        appUpdateDownloadId = prefs.getLong("appDlId", -1L);
        registerDownloadReceiver();
        cleanupInstalledApks();
        applyOrientationPreference();
        buildUi();
        if (!prefs.getBoolean("agreed_terms", false)) {
            ui.post(new Runnable() { @Override public void run() { showFirstRunAgreement(); } });
            return;
        }
        handleExternalIntent(getIntent());
        handleShortcutIntent(getIntent());
        final boolean hadLastRun = prefs.contains("lastRunVersionCode");
        final int lastRunCode = prefs.getInt("lastRunVersionCode", 0);
        prefs.edit().putInt("lastRunVersionCode", ownVersionCode()).apply();
        if (hadLastRun && lastRunCode != ownVersionCode()) {
            ui.postDelayed(new Runnable() { @Override public void run() {
                if (isFinishing() || isDestroyed()) return;
                showSimpleDialog("已更新到 v" + ownVersionName(), whatsNewText() + "\n\n感谢使用都会工坊，本次更新已完成，数据不会丢失。", "知道了", null);
            } }, 500);
        }
        if (!gameAutoChecked) { gameAutoChecked = true; ui.postDelayed(new Runnable() { @Override public void run() { autoCheckGameUpdate(); } }, 900); }
        if (!appCheckedThisSession) { appCheckedThisSession = true; ui.postDelayed(new Runnable() { @Override public void run() { checkAppUpdate(true); } }, 1600); }
        registerPackageReceiver();
    }

    /** 各版本「更新后首次进入」展示的新内容。 */
    private String whatsNewText() {
        String v = ownVersionName();
        String out = "";
        if (v.startsWith("1.1.3")) {
            out = "【1.1.3 新内容】\n"
                    + "· 设置页全面更新：新增屏幕方向、自定义背景、界面透明度、开源与协议入口\n"
                    + "· 新增自定义背景：可自由导入本机图片或视频作为整个软件背景，视频静音循环播放；支持背景遮罩调节\n"
                    + "· 新增界面不透明度调节：卡片背景可自由变通透，配合自定义背景打造专属界面\n"
                    + "· 设置中可切换竖屏 / 横屏 / 跟随系统；平板与横屏大屏自动居中内容、限制阅读宽度，工坊自动 4 列显示\n"
                    + "· 工坊翻页栏与翻页按钮完全透明，不再有胶囊底色遮挡\n"
                    + "· 横屏专属 UI：左侧竖向导航栏、扁平横向页头、横屏首页横向搜索栏、工坊 4/5 列；平板自动居中适配\n"
                    + "· 自定义背景导入处醒目标注推荐比例（竖屏 9:16 / 横屏 16:9 / 平板 4:3），并显示当前背景实际分辨率与比例\n"
                    + "· 新增 MIT 开源许可、版权与内容授权、第三方服务说明，以及 GitHub 仓库、Releases、官网地址入口（设置页与信息页同步更新）\n";
        } else if (v.startsWith("1.1.2")) {
            out = "【1.1.2 新内容】\n"
                    + "· 全界面 UI 重做：所有页面顶部改为紧凑细条页头，整体更矮、更不挡视野；全局卡片改为清爽扁平风格\n"
                    + "· 工坊页重构：页头、搜索栏、分类与排序筛选全部并入滚动区域，向上滑动自动让出屏幕视野\n"
                    + "· 首页提示条压成单行紧凑样式，列表卡片与图标缩小留白，同屏可看更多内容\n"
                    + "· 新增「软件历史版本」：在信息 / 我的页直接查看并下载都会工坊 1.1.1、1.1.0 旧版安装包\n"
                    + "· 新增「修改已发布作品」：输入作品编号与正确管理码验证后，可修改标题、说明并可选更换资产包或封面\n"
                    + "· 新增开源与协议：开源许可协议（MIT）、版权与内容授权、第三方服务说明；信息页新增 GitHub 仓库、Releases、官网地址与官网协议入口\n"
                    + "· 修复下载管理中点击安装后安装包不自动删除的问题：记录安装任务并在安装完成 / 启动 / 返回时统一清理，旧残留安装包也会自动清理\n"
                    + "· 保留三列工坊、收藏筛选、每版本独立可复制更新日志等全部功能\n";        } else if (v.startsWith("1.1.1")) {
            out = "【1.1.1 新内容】\n"
                    + "· 界面修整：顶部渐变头改为通栏贴边、只保留底部圆角，操作按钮改为圆形图标（⚙ / ↻），不再像悬浮大卡片\n"
                    + "· 底部导航去掉大块选中背景，改为图标 + 文字 + 主题色小圆点指示；卡片内容按圆角裁切更整齐\n"
                    + "· 首页新增快捷搜索条：输入作品名、作者或类型，直达工坊搜索结果\n"
                    + "· 工坊新增「♡ 我的收藏」筛选，可只看本页已收藏作品；长按任意作品卡可快速收藏 / 取消收藏\n"
                    + "· 优化顶部与列表留白、卡片边框与按钮层级，修复部分页面按钮、标签对齐不齐";
        } else if (v.startsWith("1.1.0")) {
            out = "【1.1.0-building2 新内容】\n"
                    + "· UI 2.0：各页面顶部改为主题色渐变 Hero 卡（白色大标题 + 装饰圆），不再是白底平铺标题\n"
                    + "· 底部导航全面升级：首页 / 工坊 / 信息 / 我的加入线性图标，选中项主题色胶囊高亮，中间 + 号改为渐变大圆钮\n"
                    + "· 首页下载区改为渐变主卡：大号版本标题 + 白底主按钮 + 半透明快捷入口\n"
                    + "· 全局卡片改为柔光渐变 + 主题色细边框，圆角加大；按钮改为主题色渐变，分区标题加粗放大\n"
                    + "· 全新界面：固定底部导航、纯色卡片与统一圆角，去掉悬浮胶囊和渐变特效\n"
                    + "· 独立设置页：首页右上角「设置」进入，不再把设置、授权、清理堆在「我的」\n"
                    + "· 工坊指南改为 9 章分区，只看当前章节，示例与 AI 提示词跟着对应章节\n"
                    + "· 上传前本地包体检查：有错误阻止提交，可复制检查报告\n"
                    + "· 收藏支持搜索、分组、备注；最近浏览支持搜索与单条删除\n"
                    + "· 新增本地资产页、备份导出与恢复（JSON，本机操作不上传）\n"
                    + "· 多语言：默认跟随系统语言，支持简体中文、繁體中文、English、日本語、한국어、Español、Français、Deutsch、Português、Русский、العربية、हिन्दी、Bahasa Indonesia、Tiếng Việt、ไทย、Türkçe、Italiano\n"
                    + "· BUG 反馈直达 GitHub Issues，不用加 QQ 也能提交问题\n"
                    + "· 授权顺序统一：先在软件内说明并同意，再到系统弹窗 / 系统设置；所有文件访问入口补上软件内确认\n"
                    + "· 导入改为检查通过后才申请写入权限；道路包改走系统下载目录，不需要所有文件访问权限\n"
                    + "· 授权管理新增所有文件访问状态与「刷新权限状态」；GitHub 反馈首次打开提醒不要提交个人信息\n"
                    + "· 隐私协议同步多语言、备份、崩溃日志、GitHub 与权限说明\n"
                    +
            "· 修复长更新日志弹窗无法滚动、按钮看不到的问题（正文区域可滚动，按钮固定在底部）\n" +
            "· 修复安装后安装包未自动删除（路径记录 + 启动补删）；更新检查支持补丁版本与预发布 Release\n" + "· 修复 3D 模型预览闪退：限制超大模型、降低解析内存占用\n"
                    + "· 修复「已更新到 v1.1.0」提示弹窗过长时无法滚动、按钮被挤出屏幕的问题\n"
                    + "· 修复安装完成后安装包未自动删除：记录安装包路径、安装广播直接删文件，并在下次启动按安装时间补删\n"
                    + "· 修复补丁版本（如 1.1.0-building）不提示更新：更新检查改为遍历 Releases，并支持补丁后缀版本比较\n"
                    + "· 修复单文件 roads.json 下载失败；道路 / 模板类不再写入 Mods，改为保存到 下载/都会工坊/\n"
                    + "· 修复与体验优化，版本 1.1.0";
        } else if (v.startsWith("1.0.4")) {
            out = "【1.0.4 新内容】\n"
                    + "· 导入前自动检查：包 id、建筑/道路 id、占地、高度、模型文件、数值范围，有错误会阻止导入\n"
                    + "· 下载管理增强：进度条、百分比、取消、失败重试、删除已下载文件\n"
                    + "· 新增崩溃日志：闪退后重新打开可查看并复制上次异常信息（仅存本机）\n"
                    + "· 更新软件后首次进入会显示本次更新内容\n"
                    + "· 修复自动检查更新弹窗偶不出现的问题：未跳过的版本每次启动都会提醒\n"
                    + "· 在软件内下载并更新游戏后，自动删除已安装的安装包";
        } else if (v.startsWith("1.0.3")) {
            out = "【1.0.3 新内容】\n· 软件更新弹窗改版：立即更新 / 稍后更新 / 跳过此版本\n· 修复更新弹窗被撑长、没有下载按钮的问题\n· 首页快捷面板新增「检查软件更新」入口";
        } else if (v.startsWith("1.0.2")) {
            out = "【1.0.2 新内容】\n· 工坊指南按官网教程重写并大幅完善，新增 tuning.json 示例与 4 条 AI 提示词\n· 界面升级：分组标题、菜单卡片、城市与工坊卡片、底部导航选中样式";
        } else if (v.startsWith("1.0.1")) {
            out = "【1.0.1 新内容】\n· 软件更新改为读取 GitHub Releases\n· 修复授权管理闪退";
        } else {
            out = "当前版本：v" + ownVersionName() + "，" + CHANGELOG_TEXT;
        }
        return out;
    }

    // ---------------- 安装完成自动清理安装包 ----------------
    private android.content.BroadcastReceiver pkgReceiver = null;
    /** 安装完成后清理残留安装包：即使应用进程被系统杀掉，下次启动也会按安装时间补删。 */
    /** 把 content:// 或 file:// 的下载地址还原为本机文件路径。 */
    private String uriPathOf(String uriStr) {
        if (uriStr == null || uriStr.isEmpty()) return "";
        try {
            Uri u = Uri.parse(uriStr);
            String p = u.getPath();
            return p == null ? "" : p;
        } catch (Exception e) { return ""; }
    }

    /** 清理所有「都会工坊」已完成安装包任务；cutoff>0 时只删除修改时间不晚于 cutoff 的旧包。 */
    private int purgeCompletedAppDownloads(long cutoff) {
        int removed = 0;
        try {
            DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
            if (dm == null) return 0;
            android.database.Cursor c = null;
            try {
                c = dm.query(new DownloadManager.Query());
                while (c != null && c.moveToNext()) {
                    long id = -1L, lastMod = 0L;
                    String title = null, local = null, uri = null;
                    int st = -1;
                    try { id = c.getLong(c.getColumnIndex(DownloadManager.COLUMN_ID)); } catch (Exception ignored) { }
                    try { title = c.getString(c.getColumnIndex(DownloadManager.COLUMN_TITLE)); } catch (Exception ignored) { }
                    try { local = c.getString(c.getColumnIndex(DownloadManager.COLUMN_LOCAL_URI)); } catch (Exception ignored) { }
                    try { uri = c.getString(c.getColumnIndex(DownloadManager.COLUMN_URI)); } catch (Exception ignored) { }
                    try { st = c.getInt(c.getColumnIndex(DownloadManager.COLUMN_STATUS)); } catch (Exception ignored) { }
                    try { int lmi = c.getColumnIndex("last_modified_timestamp"); if (lmi >= 0) lastMod = c.getLong(lmi); } catch (Exception ignored) { }
                    if (st != DownloadManager.STATUS_SUCCESSFUL) continue;
                    boolean mine = title != null && title.contains("都会工坊") && !title.contains("大都会");
                    if (!mine && title != null) continue;
                    if (title == null && uri != null && uri.contains("noban.ca")) mine = true;
                    if (!mine) continue;
                    String path = uriPathOf(local);
                    File f = path.isEmpty() ? null : new File(path);
                    long lm = lastMod > 0 ? lastMod : (f != null && f.isFile() ? f.lastModified() : 0L);
                    if (cutoff > 0 && lm > cutoff) continue;
                    if (f != null && f.isFile()) { try { f.delete(); } catch (Exception ignored) { } }
                    try { dm.remove(id); } catch (Exception ignored) { }
                    removed++;
                }
            } finally { if (c != null) try { c.close(); } catch (Exception ignored) { } }
        } catch (Exception ignored) { }
        return removed;
    }

    private void cleanupInstalledApks() {
        boolean cleaned = false;
        try {
            android.content.pm.PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            long updateAt = pi.lastUpdateTime;
            String[] paths = { prefs.getString("appApkPath", ""), prefs.getString("lastInstallPath", "") };
            for (String ap : paths) {
                if (ap == null || ap.isEmpty()) continue;
                File f = new File(ap);
                if (f.isFile() && f.lastModified() <= updateAt) {
                    if (f.delete()) cleaned = true;
                }
            }
            long pendingAt = prefs.getLong("pendingInstallAt", 0L);
            if (pendingAt > 0 && updateAt >= pendingAt) {
                try {
                    DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
                    long id = prefs.getLong("appDlId", -1L);
                    long id2 = prefs.getLong("lastInstallDlId", -1L);
                    if (dm != null && id > 0) dm.remove(id);
                    if (dm != null && id2 > 0 && id2 != id) dm.remove(id2);
                } catch (Exception ignored) { }
                cleaned = true;
            }
            if (purgeCompletedAppDownloads(updateAt) > 0) cleaned = true;
            if (cleaned) {
                prefs.edit().remove("appDlId").remove("appApkPath").remove("lastInstallDlId")
                        .remove("lastInstallPath").remove("pendingInstallAt").apply();
                toast("安装包已自动删除");
            }
        } catch (Exception ignored) { }
        try {
            String gp = prefs.getString("gameApkPath", "");
            if (!gp.isEmpty()) {
                File f = new File(gp);
                if (f.isFile()) {
                    android.content.pm.PackageInfo gi = getPackageManager().getPackageInfo(AutoImporter.GAME_PKG, 0);
                    if (gi.lastUpdateTime > f.lastModified()) {
                        f.delete();
                        DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
                        long id = prefs.getLong("gameDlId", -1L);
                        if (dm != null && id > 0) dm.remove(id);
                        prefs.edit().remove("gameDlId").remove("gameApkPath").apply();
                        toast("游戏更新完成，安装包已自动删除");
                    }
                }
            }
        } catch (Exception ignored) { }
    }

    private void registerPackageReceiver() {
        if (pkgReceiver != null) return;
        pkgReceiver = new android.content.BroadcastReceiver() {
            @Override public void onReceive(Context context, Intent intent) {
                if (intent == null || intent.getData() == null) return;
                String pkg = intent.getData().getSchemeSpecificPart();
                String action = intent.getAction();
                if (!Intent.ACTION_PACKAGE_ADDED.equals(action) && !Intent.ACTION_PACKAGE_REPLACED.equals(action)) return;
                try {
                    DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
                    if (dm == null) return;
                    if (AutoImporter.GAME_PKG.equals(pkg)) {
                        long id = prefs.getLong("gameDlId", -1L);
                        long id2 = prefs.getLong("lastInstallDlId", -1L);
                        String path = prefs.getString("gameApkPath", "");
                        if (!path.isEmpty()) { try { new File(path).delete(); } catch (Exception ignored) { } }
                        if (id > 0) { dm.remove(id); }
                        if (id2 > 0) { dm.remove(id2); }
                        prefs.edit().remove("gameDlId").remove("lastInstallDlId").remove("gameApkPath").apply();
                        toast("游戏已更新，安装包已自动删除");
                    } else if (getPackageName().equals(pkg)) {
                        long id = prefs.getLong("appDlId", -1L);
                        long id2 = prefs.getLong("lastInstallDlId", -1L);
                        String path = prefs.getString("appApkPath", "");
                        String path2 = prefs.getString("lastInstallPath", "");
                        if (!path.isEmpty()) { try { new File(path).delete(); } catch (Exception ignored) { } }
                        if (!path2.isEmpty() && !path2.equals(path)) { try { new File(path2).delete(); } catch (Exception ignored) { } }
                        if (id > 0) { dm.remove(id); }
                        if (id2 > 0 && id2 != id) { dm.remove(id2); }
                        purgeCompletedAppDownloads(0);
                        prefs.edit().remove("appDlId").remove("appApkPath").remove("lastInstallDlId")
                                .remove("lastInstallPath").remove("pendingInstallAt").apply();
                        toast("新版本已安装，安装包已自动删除");
                    }
                } catch (Exception ignored) { }
            }
        };
        IntentFilter f = new IntentFilter();
        f.addAction(Intent.ACTION_PACKAGE_ADDED);
        f.addAction(Intent.ACTION_PACKAGE_REPLACED);
        f.addDataScheme("package");
        try {
            if (Build.VERSION.SDK_INT >= 33) registerReceiver(pkgReceiver, f, Context.RECEIVER_EXPORTED);
            else registerReceiver(pkgReceiver, f);
        } catch (Exception ignored) { }
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleExternalIntent(intent);
        handleShortcutIntent(intent);
    }

    /** 处理桌面长按图标的快捷方式：进入工坊 / 本地 3D 预览。 */
    private void handleShortcutIntent(Intent it) {
        if (it == null) return;
        final String sc = it.getStringExtra("shortcut");
        if (sc == null) return;
        it.removeExtra("shortcut");
        if ("workshop".equals(sc)) {
            showTab("workshop");
        } else if ("models".equals(sc)) {
            ui.post(new Runnable() { @Override public void run() { openLocalModelsDialog(); } });
        }
    }

    /** 接收从 MT 管理器、系统文件管理器等“用其他应用打开/分享”过来的 GLB、ZIP、APK。 */
    private void handleExternalIntent(Intent it) {
        if (it == null) return;
        String act = it.getAction();
        if (!Intent.ACTION_VIEW.equals(act) && !Intent.ACTION_SEND.equals(act)) return;
        Uri uri = it.getData();
        if (uri == null && Intent.ACTION_SEND.equals(act)) {
            Object extra = it.getParcelableExtra(Intent.EXTRA_STREAM);
            if (extra instanceof Uri) uri = (Uri) extra;
        }
        if (uri == null) return;
        // 避免旋转屏幕/重复回调时重复处理同一个 intent
        String key = uri.toString();
        if (externalHandled && key.equals(prefs.getString("lastExtUri", ""))) return;
        externalHandled = true;
        prefs.edit().putString("lastExtUri", key).apply();
        handleExternalUri(uri);
    }

    private void handleExternalUri(final Uri uri) {
        ensureFileConsent(new Runnable() { @Override public void run() { handleExternalUriGranted(uri); } });
    }

    private void handleExternalUriGranted(final Uri uri) {
        toast("正在读取外部文件…");
        final String qname = queryName(uri);
        runBg(new Runnable() {
            @Override public void run() {
                try {
                    InputStream is = getContentResolver().openInputStream(uri);
                    if (is == null) throw new IOException("无法读取文件");
                    byte[] data = Net.readAll(is);
                    is.close();
                    if (data.length < 4) throw new IOException("文件为空");
                    boolean isZip = data[0] == 'P' && data[1] == 'K';
                    boolean isGlb = data[0] == 'g' && data[1] == 'l' && data[2] == 'T' && data[3] == 'F';
                    String lower = qname == null ? "" : qname.toLowerCase();
                    if (isGlb || (lower.endsWith(".glb"))) {
                        File dir = new File(getCacheDir(), "local_models");
                        if (!dir.exists()) dir.mkdirs();
                        File f = new File(dir, "glb_" + System.currentTimeMillis() + ".glb");
                        FileOutputStream fos = new FileOutputStream(f);
                        fos.write(data); fos.close();
                        ui.post(new Runnable() { @Override public void run() { openModelViewer(f, qname == null || qname.isEmpty() ? "外部模型" : qname); } });
                    } else if (isZip) {
                        File base = new File(new File(getCacheDir(), "packs"), "import_" + System.currentTimeMillis());
                        AutoImporter.unzip(data, base);
                        final AutoImporter.Pack p = AutoImporter.inspectDir(base);
                        ui.post(new Runnable() { @Override public void run() { showImportedZipDialog(p, qname == null || qname.isEmpty() ? "外部资产包.zip" : qname); } });
                    } else if (lower.endsWith(".apk")) {
                        File dir = new File(getCacheDir(), "imports");
                        if (!dir.exists()) dir.mkdirs();
                        File f = new File(dir, "imported_" + System.currentTimeMillis() + ".apk");
                        FileOutputStream fos = new FileOutputStream(f);
                        fos.write(data); fos.close();
                        ui.post(new Runnable() { @Override public void run() {
                            showSimpleDialog("打开安装包", "已接收：" + (qname == null ? "APK" : qname) + "\n\n是否调用系统安装器安装？", "去安装", new Runnable() {
                                @Override public void run() { installApk(FileShareProvider.uriFor(f)); }
                            });
                        } });
                    } else {
                        ui.post(new Runnable() { @Override public void run() { toast("暂不支持这种文件，支持 GLB 模型、ZIP 资产包和 APK"); } });
                    }
                } catch (final Exception e) {
                    ui.post(new Runnable() { @Override public void run() { toast("读取失败：" + (e.getMessage() == null ? "文件无效" : e.getMessage())); } });
                }
            }
        }, null, null);
    }

    private void showImportedZipDialog(final AutoImporter.Pack p, final String name) {
        String info = "文件名：" + name + "\n模型数量：" + p.glbs.size() + " 个" + (p.guessedId.isEmpty() ? "" : ("\n包 id：" + p.guessedId));
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(18));
        box.setBackground(glassBg(18));
        TextView t = new LTextView(this);
        t.setText("已导入资产包");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20); t.setTypeface(sansBlack());
        box.addView(t);
        TextView d = new LTextView(this);
        d.setText(info + "\n\n可以直接一键导入到《大都会》的游戏 Mods 目录，也可以先做本地 3D 预览。");
        d.setTextColor(TXT_BODY); d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        d.setLineSpacing(dp(4), 1.02f);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = dp(10);
        box.addView(d, dlp);
        TextView imp = new LTextView(this);
        imp.setText("一键导入游戏");
        imp.setTextColor(Color.WHITE); imp.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f); imp.setTypeface(sansBold());
        imp.setGravity(Gravity.CENTER); imp.setPadding(0, dp(11), 0, dp(11));
        imp.setBackground(pressable(accentPill(20)));
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ilp.topMargin = dp(16);
        imp.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                dlg.dismiss();
                ensureAllFilesConsent("一键导入游戏", new Runnable() {
                    @Override public void run() { importImportedPackNow(p); }
                });
            }
        });
        box.addView(imp, ilp);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(10);
        TextView pv = glassChip("3D 预览", false, new View.OnClickListener() {
            @Override public void onClick(View v) {
                dlg.dismiss();
                if (p.glbs.isEmpty()) { toast("这个资产包里没有 GLB 模型"); return; }
                openModelViewer(p.glbs.get(0), name);
            }
        });
        pv.setGravity(Gravity.CENTER); pv.setPadding(0, dp(11), 0, dp(11));
        row.addView(pv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView cl = glassChip("关闭", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } });
        cl.setGravity(Gravity.CENTER); cl.setPadding(0, dp(11), 0, dp(11));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        clp.leftMargin = dp(10);
        row.addView(cl, clp);
        box.addView(row, rlp);
        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.88f);
            w2.setAttributes(lp);
        }
    }

    /** 用其他应用打开（MT 管理器、文件管理器等），通过 FileShareProvider 授权只读访问。 */
    private void openWithOtherApp(final File f) {
        if (f == null || !f.isFile()) { toast("文件不存在"); return; }
        try {
            Uri uri = FileShareProvider.uriFor(f);
            String n = f.getName().toLowerCase();
            String mime = n.endsWith(".glb") ? "model/gltf-binary" : (n.endsWith(".zip") ? "application/zip" : (n.endsWith(".apk") ? "application/vnd.android.package-archive" : "application/octet-stream"));
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setDataAndType(uri, mime);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(Intent.createChooser(i, "用其他应用打开 " + f.getName()));
        } catch (Exception e) {
            toast("没有可以打开这个文件的应用");
        }
    }

    private void deleteLocalModelFile(final File f) {
        if (f == null) return;
        try {
            File parent = f.getParentFile();
            boolean ok = f.delete();
            // 如果是缓存包目录里的模型，顺带清理空目录
            if (parent != null && parent.getName().equals("models")) parent = parent.getParentFile();
            if (parent != null && parent.exists() && parent.getName().startsWith("import_")) AutoImporter.deleteRec(parent);
            toast(ok ? "已删除模型文件" : "删除失败（文件可能被游戏占用）");
        } catch (Exception e) {
            toast("删除失败");
        }
    }

    private void registerDownloadReceiver() {
        if (dlReceiver != null) return;
        dlReceiver = new android.content.BroadcastReceiver() {
            @Override public void onReceive(Context context, Intent intent) {
                if (intent == null || !DownloadManager.ACTION_DOWNLOAD_COMPLETE.equals(intent.getAction())) return;
                long id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L);
                if (appUpdateDownloadId > 0 && id == appUpdateDownloadId) handleAppUpdateDownloaded(id);
            }
        };
        IntentFilter f = new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
        try {
            if (Build.VERSION.SDK_INT >= 33) registerReceiver(dlReceiver, f, Context.RECEIVER_EXPORTED);
            else registerReceiver(dlReceiver, f);
        } catch (Exception ignored) { }
    }

    private void handleAppUpdateDownloaded(long id) {
        try {
            DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
            if (dm == null) return;
            android.database.Cursor c = dm.query(new DownloadManager.Query().setFilterById(id));
            boolean ok = false;
            if (c != null) {
                if (c.moveToFirst()) {
                    int idx = c.getColumnIndex(DownloadManager.COLUMN_STATUS);
                    if (idx >= 0 && c.getInt(idx) == DownloadManager.STATUS_SUCCESSFUL) ok = true;
                }
                c.close();
            }
            if (ok) {
                Uri uri = dm.getUriForDownloadedFile(id);
                if (uri != null) installApk(uri);
            } else {
                toast("软件更新包下载失败，请重试");
            }
        } catch (Exception e) {
            toast("下载完成，请到通知栏点击安装");
        }
        appUpdateDownloadId = -1L;
        prefs.edit().remove("appDlId").apply();
    }

    /** 下载 / 安装 APK 前的应用内许可弹窗；同意后再交由系统「安装未知应用」弹窗确认。 */
    private void proceedInstall(final Runnable onGranted) {
        if (!canInstallPackages()) {
            pendingInstallAction = onGranted;
            toast("请在系统设置中允许「安装未知应用」，返回后自动继续");
            try {
                startActivityForResult(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + getPackageName())), REQ_INSTALL_ONBOARD);
            } catch (Exception e) {
                try { startActivity(new Intent(Settings.ACTION_SECURITY_SETTINGS)); } catch (Exception ignored) { }
            }
            return;
        }
        onGranted.run();
    }

    private void ensureInstallConsent(final String what, final Runnable onGranted) {
        if (prefs.getInt("install_consent", 0) == 1) { proceedInstall(onGranted); return; }
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(16));
        box.setBackground(glassBg(18));
        TextView t = new LTextView(this);
        t.setText("下载并安装应用");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19); t.setTypeface(sansBlack());
        box.addView(t);
        TextView d = new LTextView(this);
        d.setText("即将下载：" + what + "\n\n下载完成后需要调用手机系统安装器安装 APK。安装前系统还会弹出「安装未知应用」确认，是否允许继续？\n\n请确认文件来源可信；因安装第三方安装包导致的设备异常、数据丢失或账号风险由你自行承担。");
        d.setTextColor(TXT_BODY); d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        d.setLineSpacing(dp(4), 1.05f);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = dp(10);
        box.addView(d, dlp);
        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(16);
        TextView deny = new LTextView(this);
        deny.setText("不同意");
        deny.setTextColor(TXT_MUTED); deny.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f); deny.setTypeface(sansMedium());
        deny.setGravity(Gravity.CENTER); deny.setPadding(dp(10), dp(13), dp(10), dp(13));
        deny.setBackground(pressable(glassBg(16)));
        btns.addView(deny, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView allow = new LTextView(this);
        allow.setText("同意并继续");
        allow.setTextColor(Color.WHITE); allow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f); allow.setTypeface(sansBold());
        allow.setGravity(Gravity.CENTER); allow.setPadding(dp(10), dp(13), dp(10), dp(13));
        allow.setBackground(pressable(accentPill(16)));
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        alp.leftMargin = dp(10);
        btns.addView(allow, alp);
        box.addView(btns, blp);
        allow.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                prefs.edit().putInt("install_consent", 1).putLong("install_consent_at", System.currentTimeMillis()).apply();
                dlg.dismiss();
                proceedInstall(onGranted);
            }
        });
        deny.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); toast("已取消下载 / 安装"); }
        });
        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
            w2.setAttributes(lp);
        }
    }

    private void installApk(final Uri uri) {
        ensureInstallConsent("都会工坊 / 外部应用安装包", new Runnable() {
            @Override public void run() {
                try {
                    Intent i = new Intent(Intent.ACTION_VIEW);
                    i.setDataAndType(uri, "application/vnd.android.package-archive");
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivity(i);
                } catch (Exception e) {
                    toast("下载完成，请到通知栏点击安装新版本");
                }
            }
        });
    }

    private boolean canInstallPackages() {
        if (Build.VERSION.SDK_INT < 26) return true;
        try { return getPackageManager().canRequestPackageInstalls(); } catch (Exception e) { return true; }
    }

    private void downloadAppUpdate(final String url) {
        ensureInstallConsent("都会工坊新版本（软件更新）", new Runnable() {
            @Override public void run() { downloadAppUpdateGranted(url); }
        });
    }

    private void downloadAppUpdateGranted(final String url) {
        try {
            DownloadManager.Request req = new DownloadManager.Request(Uri.parse(url));
            req.setTitle("都会工坊 新版本");
            req.setDescription("正在下载软件更新");
            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            File out = new File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "workshop_update.apk");
            req.setDestinationInExternalFilesDir(this, Environment.DIRECTORY_DOWNLOADS, "workshop_update.apk");
            DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
            if (dm == null) { toast("系统下载服务不可用"); return; }
            appUpdateDownloadId = dm.enqueue(req);
            prefs.edit().putLong("appDlId", appUpdateDownloadId).putString("appApkPath", out.getAbsolutePath()).apply();
            toast("开始下载新版本，完成后会自动弹出安装");
        } catch (Exception e) {
            toast("下载失败：" + (e.getMessage() == null ? "请稍后重试" : e.getMessage()));
        }
    }

    private int ownVersionCode() {
        try {
            android.content.pm.PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            return pi.versionCode;
        } catch (Exception e) { return 0; }
    }

    private String ownVersionName() {
        try {
            android.content.pm.PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            String vn = pi.versionName == null ? "" : pi.versionName;
            if (vn.endsWith("-beta")) vn = vn.substring(0, vn.length() - 5) + " 测试版";
            return vn;
        } catch (Exception e) { return ""; }
    }

    /** 检测都会工坊自身更新（silent=true 时只在有新版本才弹窗）。 */
    private void checkAppUpdate(final boolean silent) {
        if (silent) {
            if (prefs.getInt("update_consent", 0) != 1) return;
            checkAppUpdateGranted(true);
        } else {
            ensureUpdateConsent("检查软件更新", new Runnable() { @Override public void run() { checkAppUpdateGranted(false); } });
        }
    }

    private void checkAppUpdateGranted(final boolean silent) {
        if (!silent) toast("正在检查软件更新…");
        final org.json.JSONObject[] obj = new org.json.JSONObject[1];
        runBg(new Runnable() {
            @Override public void run() {
                org.json.JSONObject best = null;
                String bestVer = "";
                boolean bestHasApk = false;
                try {
                    org.json.JSONArray arr = new org.json.JSONArray(Net.getText(APP_UPDATE_RELEASES_API));
                    for (int i = 0; i < arr.length(); i++) {
                        org.json.JSONObject r = arr.optJSONObject(i);
                        if (r == null || r.optBoolean("draft", false)) continue;
                        String tag = r.optString("tag_name", "").trim();
                        String ver = tag.startsWith("v") || tag.startsWith("V") ? tag.substring(1) : tag;
                        if (ver.isEmpty()) continue;
                        boolean hasApk = false;
                        org.json.JSONArray as = r.optJSONArray("assets");
                        if (as != null) for (int j = 0; j < as.length(); j++) {
                            org.json.JSONObject a = as.optJSONObject(j);
                            if (a != null && a.optString("name", "").toLowerCase().endsWith(".apk")) { hasApk = true; break; }
                        }
                        int cmp = best == null ? 1 : compareVersion(ver, bestVer);
                        if (cmp > 0 || (cmp == 0 && hasApk && !bestHasApk)) { best = r; bestVer = ver; bestHasApk = hasApk; }
                    }
                } catch (Exception ignored) { }
                if (best == null) {
                    try { best = new org.json.JSONObject(Net.getText(APP_UPDATE_RELEASE_API)); } catch (Exception ignored) { best = null; }
                }
                obj[0] = best;
            }
        }, new Runnable() {
            @Override public void run() {
                runOnUiThread(new Runnable() { @Override public void run() {
                    org.json.JSONObject o = obj[0];
                    if (o == null) {
                        if (!silent) {
                            showSimpleDialog("检查软件更新", "暂时无法检查更新：没有访问到 GitHub 发布页（可能仓库还没有发布版本，或当前网络无法访问 GitHub）。\n\n可以点「打开发布页」手动查看。", "打开发布页", new Runnable() {
                                @Override public void run() { openExternalUrl(APP_UPDATE_RELEASES_PAGE); }
                            });
                        }
                        return;
                    }
                    String tag = o.optString("tag_name", "").trim();
                    String ver = tag.startsWith("v") || tag.startsWith("V") ? tag.substring(1) : tag;
                    String notes = o.optString("body", "");
                    String url = "";
                    org.json.JSONArray assets = o.optJSONArray("assets");
                    if (assets != null) {
                        for (int i = 0; i < assets.length(); i++) {
                            org.json.JSONObject a = assets.optJSONObject(i);
                            if (a == null) continue;
                            String nm = a.optString("name", "");
                            if (nm.toLowerCase().endsWith(".apk")) { url = a.optString("browser_download_url", ""); break; }
                        }
                    }
                    final String apkUrl = url;
                    final String fver = ver;
                    boolean newer = compareVersion(ver, ownVersionName()) > 0;
                    if (newer && apkUrl != null && !apkUrl.isEmpty()) {
                        if (silent) {
                            if (fver.equals(prefs.getString("appSkippedVersion", ""))) return;
                            if (appUpdatePromptedSession == fver.hashCode()) return;
                            appUpdatePromptedSession = fver.hashCode();
                        }
                        showAppUpdateDialog(fver, notes, apkUrl);
                    } else if (newer) {
                        if (silent) return;
                        showSimpleDialog("发现软件新版本", "最新版本 v" + fver + " 还没有上传 APK 附件，请前往发布页手动下载。", "打开发布页", new Runnable() {
                            @Override public void run() { openExternalUrl(APP_UPDATE_RELEASES_PAGE); }
                        });
                    } else if (!silent) {
                        showSimpleDialog("检查软件更新", "当前已是最新版本 v" + ownVersionName() + "，无需更新。", null, null);
                    }
                }});
            }
        }, new Runnable() {
            @Override public void run() {
                if (!silent) toast("检查软件更新失败，请检查网络后重试");
            }
        });
    }

    /** 比较版本号（支持 1.0 / 1.0.1 / 1.1.0-building 等补丁后缀），返回 a 相对 b 的大小。 */
    private static int compareVersion(String a, String b) {
        java.util.List<Integer> pa = versionNumbers(a), pb = versionNumbers(b);
        int n = Math.max(pa.size(), pb.size());
        for (int i = 0; i < n; i++) {
            int x = i < pa.size() ? pa.get(i) : 0;
            int y = i < pb.size() ? pb.get(i) : 0;
            if (x != y) return x > y ? 1 : -1;
        }
        String sa = versionSuffix(a), sb = versionSuffix(b);
        if (sa.isEmpty() && sb.isEmpty()) return 0;
        if (sa.isEmpty()) return -1;
        if (sb.isEmpty()) return 1;
        return sa.compareTo(sb);
    }
    private static java.util.List<Integer> versionNumbers(String v) {
        java.util.List<Integer> out = new java.util.ArrayList<Integer>();
        if (v == null) return out;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\d+").matcher(v);
        while (m.find()) { try { out.add(Integer.parseInt(m.group())); } catch (Exception ignored) { } }
        return out;
    }
    private static String versionSuffix(String v) {
        if (v == null) return "";
        String t = v.toLowerCase();
        int i = 0;
        while (i < t.length() && (t.charAt(i) == 'v' || t.charAt(i) == ' ')) i++;
        t = t.substring(i).replaceAll("[0-9.\\-+_ ]+", "");
        return t;
    }

    /** 首次打开 GitHub Issues 前提醒这是公开页面，避免误发个人信息。 */
    private void openGitHubFeedback() {
        if (prefs.getBoolean("gh_feedback_notice", false)) { openExternalUrl(APP_FEEDBACK_URL); return; }
        showSimpleDialog("前往 GitHub 反馈", "GitHub Issues 是公开页面，其他人可以看到你提交的内容。\n\n请只写软件名称与版本、问题现象、复现步骤、手机型号 / 系统版本和必要截图；不要填写 QQ 号、手机号、真实姓名、住址或游戏账号密码。\n\n点击「继续前往」即表示了解并同意遵守 GitHub 社区规则。", "继续前往", new Runnable() {
            @Override public void run() {
                prefs.edit().putBoolean("gh_feedback_notice", true).apply();
                openExternalUrl(APP_FEEDBACK_URL);
            }
        });
    }

    private void openExternalUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) { toast("无法打开浏览器"); }
    }

    /** 启动时静默检查游戏版本；有新版本且未提醒过则弹窗。 */
    private void autoCheckGameUpdate() {
        if (prefs.getInt("update_consent", 0) != 1) return;
        final Parsers.Release[] relRef = new Parsers.Release[1];
        runBg(new Runnable() {
            @Override public void run() {
                try {
                    java.util.List<Parsers.Release> list = Parsers.parseReleases(Net.getText(Net.BASE + "/versions"));
                    if (!list.isEmpty()) relRef[0] = list.get(0);
                } catch (Exception ignored) { }
            }
        }, new Runnable() {
            @Override public void run() {
                Parsers.Release r = relRef[0];
                if (r == null || r.version.isEmpty()) return;
                latestVersion = r.version; latestDate = r.date; latestSize = r.size;
                prefs.edit().putString("latestVersion", latestVersion).apply();
                String installed = getInstalledGameVersion();
                if (quickDlBtn != null) {
                    boolean canUpdate = !installed.isEmpty() && compareVer(installed, latestVersion) < 0;
                    quickDlBtn.setText("下载大都会最新版  ·  v" + latestVersion + (canUpdate ? "  （可更新）" : ""));
                }
                if (!installed.isEmpty() && compareVer(installed, latestVersion) < 0) {
                    if (prefs.getString("gameNotifiedVer", "").equals(latestVersion)) return;
                    prefs.edit().putString("gameNotifiedVer", latestVersion).apply();
                    StringBuilder body = new StringBuilder();
                    body.append("已安装版本：v").append(installed).append("\n");
                    body.append("最新版本：v").append(latestVersion).append("\n");
                    if (!latestDate.isEmpty()) body.append("发布时间：").append(latestDate).append("\n");
                    if (!latestSize.isEmpty()) body.append("安装包大小：").append(latestSize).append("\n");
                    body.append("\n《大都会》有新版本可用，点击下方按钮下载安装包（覆盖安装即可，存档不受影响）。");
                    final String latest = latestVersion;
                    showSimpleDialog("游戏有新版本", body.toString(), "立即下载 v" + latest, new Runnable() {
                        @Override public void run() { downloadRelease(latest); }
                    });
                }
            }
        }, null);
    }

    private void applySystemBarIcons() {
        int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
        if (!dark) {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= 26) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        getWindow().getDecorView().setSystemUiVisibility(flags);
    }

    @Override public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        boolean settingsWasOpen = settingsOverlay != null;
        String tab = activeTab;
        applyPalette();
        applyThemeColors();
        applySystemBarIcons();
        if (root != null) {
            buildUi();
            showTab(tab);
            if (settingsWasOpen) openSettingsPage();
        }
    }

    /** 是否平板 / 大屏设备（最小宽度 ≥ 600dp）。 */
    private boolean isLargeScreen() {
        Configuration c = getResources().getConfiguration();
        return c.smallestScreenWidthDp >= 600;
    }

    /** 当前是否横屏独立 UI。 */
    private boolean isLandscapeUi() {
        Configuration c = getResources().getConfiguration();
        return c.orientation == Configuration.ORIENTATION_LANDSCAPE && c.screenWidthDp > c.screenHeightDp;
    }

    /** 页面底部留白：竖屏给底部导航让位，横屏使用侧边导航栏无需留白。 */
    private int pageBottomPad(int portraitDp) {
        return isLandscapeUi() ? dp(16) + navBarHeight() : dp(portraitDp) + navBarHeight();
    }

    /** 大屏 / 横屏时居中内容，限制最大阅读宽度，避免横向拉伸太散。 */
    private int contentSidePaddingDp() {
        Configuration c = getResources().getConfiguration();
        int rail = isLandscapeUi() ? 78 : 0;
        int maxW = isLandscapeUi() ? (isLargeScreen() ? 1100 : 900) : (isLargeScreen() ? 900 : 760);
        return Math.max(0, (c.screenWidthDp - rail - maxW) / 2);
    }

    /** 工坊作品列数：平板 / 宽屏 4 列，普通竖屏 3 列。 */
    private int wsColumnCount() {
        Configuration c = getResources().getConfiguration();
        if (layoutPreset == 2) return 1;
        if (isLandscapeUi()) return isLargeScreen() ? 5 : 4;
        return (isLargeScreen() || c.screenWidthDp >= 700) ? 4 : 3;
    }

    private void applyOrientationPreference() {
        String o = prefs.getString("orientation", "auto");
        orientationPref = o;
        try {
            if ("portrait".equals(o)) setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
            else if ("landscape".equals(o)) setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
            else setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        } catch (Exception ignored) { }
    }

    private void applyPalette() {
        boolean d;
        if (darkMode == 2) d = true;
        else if (darkMode == 1) d = false;
        else d = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        dark = d;
        if (dark) {
            INK = 0xFFF3F5F8; SUB = 0xFF9AA3B2; RED = 0xFFFF6B6B;
            TXT_BODY = 0xFFD7DCE5; TXT_MUTED = 0xFFB0B8C4; TXT_SECONDARY = 0xFF9CA5B4; TXT_HINT = 0xFF6F7A8A;
            PH_COLOR = 0x1AFFFFFF;
        } else {
            INK = 0xFF111418; SUB = 0xFF6B7280; RED = 0xFFD14343;
            TXT_BODY = 0xFF2C3038; TXT_MUTED = 0xFF4B5563; TXT_SECONDARY = 0xFF5B6573; TXT_HINT = 0xFF98A0AD;
            PH_COLOR = 0x12000000;
        }
    }

    private void buildUi() {
        settingsOverlay = null;
        if (detailOverlay != null) closeDetail();
        homeLoaded = false;
        wsLoaded = false;
        root = new FrameLayout(this);
        root.setBackgroundColor(bgBaseColor);

        AmbientBackgroundView bgv = new AmbientBackgroundView(this);
        ambientView = bgv;
        root.addView(bgv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // 自定义背景层：图片 / 视频 + 可调暗化遮罩
        customBgImage = new ImageView(this);
        customBgImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        customBgImage.setVisibility(View.GONE);
        customBgImage.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        root.addView(customBgImage, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        customBgVideo = new BackgroundVideoView(this);
        customBgVideo.setVisibility(View.GONE);
        customBgVideo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        root.addView(customBgVideo, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        customBgDim = new View(this);
        customBgDim.setBackgroundColor(0xFF000000);
        customBgDim.setVisibility(View.GONE);
        customBgDim.setClickable(false);
        customBgDim.setFocusable(false);
        customBgDim.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        root.addView(customBgDim, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        contentHost = new FrameLayout(this);
        FrameLayout.LayoutParams chp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        chp.bottomMargin = 0;
        int railPad = isLandscapeUi() ? 78 : 0;
        contentHost.setPadding(dp(railPad + contentSidePaddingDp()), statusBarHeight(), dp(contentSidePaddingDp()), isLandscapeUi() ? navBarHeight() : 0);
        root.addView(contentHost, chp);

        buildHomePage();
        buildWorkshopPage();
        buildUploadPage();
        buildInfoPage();
        buildMinePage();
        contentHost.addView(pageHome);
        contentHost.addView(pageWorkshop);
        contentHost.addView(pageUpload);
        contentHost.addView(pageInfo);
        contentHost.addView(pageMine);

        // 已移除满屏飘落雪花小圆点特效，避免干扰阅读与点击
        if (isLandscapeUi()) {
            // 横屏专属：左侧竖向导航栏
            navPill = buildNavRail();
            FrameLayout.LayoutParams rlp = new FrameLayout.LayoutParams(dp(78), ViewGroup.LayoutParams.MATCH_PARENT, Gravity.START);
            root.addView(navPill, rlp);
        } else {
            navVertical = false;
            navPill = buildNav();
            // 分页栏底边按底部导航实际测量高度动态让位，避免又被导航遮挡或留出过大空白
            navPill.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int orr, int ob) {
                    int h = navPill.getHeight();
                    if (!isLandscapeUi() && pageWorkshop != null && h > 0) {
                        int pad = h + dp(10);
                        if (pageWorkshop.getPaddingBottom() != pad) pageWorkshop.setPadding(0, 0, 0, pad);
                    }
                }
            });
            int navW = isLargeScreen() ? Math.min(dp(560), getResources().getDisplayMetrics().widthPixels - dp(24)) : ViewGroup.LayoutParams.MATCH_PARENT;
            FrameLayout.LayoutParams nlp = new FrameLayout.LayoutParams(navW, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            nlp.bottomMargin = 0;
            root.addView(navPill, nlp);
        }

        setContentView(root);
        refreshCustomBackground();
        showTab(activeTab);
        ui.removeCallbacks(backdropTicker);
        ui.postDelayed(backdropTicker, 60);
        ui.postDelayed(new Runnable() { @Override public void run() { refreshNavBackdrop(); } }, 60);
    }

    // ---------------- 实时液态玻璃：采样底部导航后方的真实画面（含环境背景）并做动态模糊 ----------------
    private void refreshNavBackdrop() {
        if (navGlass == null || navPill == null || contentHost == null) return;
        if (!navPill.isShown() || !navPill.isAttachedToWindow()) return;
        int w = navPill.getWidth(), h = navPill.getHeight();
        if (w <= 0 || h <= 0 || contentHost.getWidth() <= 0) return;
        int[] loc = new int[2];
        navPill.getLocationInWindow(loc);
        int nx = loc[0], ny = loc[1];
        contentHost.getLocationInWindow(loc);
        int cx = loc[0], cy = loc[1];
        int scale = 3;
        int bw = Math.max(16, w / scale), bh = Math.max(10, h / scale);
        try {
            // 双缓冲：写入另一张位图后再切换，避免 GPU 正在绘制的位图被原地改写导致闪烁/花屏
            Bitmap buf = navBufFlip ? navBlurBmp : navBlurBmp2;
            if (buf == null || buf.getWidth() != bw || buf.getHeight() != bh) {
                buf = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
                if (navBufFlip) navBlurBmp = buf; else navBlurBmp2 = buf;
            }
            navBufFlip = !navBufFlip;
            Canvas c = new Canvas(buf);
            c.drawColor(bgBaseColor);
            c.clipRect(0, 0, bw, bh);
            float sx = bw / (float) w, sy = bh / (float) h;
            c.save();
            c.scale(sx, sy);
            c.translate(cx - nx, cy - ny);
            // 先画彩色光晕背景（真正位于导航后方的底），再画页面内容
            if (ambientView != null) {
                int[] al = new int[2];
                ambientView.getLocationInWindow(al);
                c.save();
                c.translate(cx - al[0], cy - al[1]);
                ambientView.draw(c);
                c.restore();
            }
            contentHost.draw(c);
            c.restore();
            blurBitmap(buf, 1, 1);
            navGlass.backdrop = buf;
            navPill.invalidate();
        } catch (Exception ignored) { }
    }

    /** 小尺寸位图上的多次盒式模糊，放大后即为柔和的毛玻璃效果。 */
    private static void blurBitmap(Bitmap bmp, int radius, int passes) {
        int w = bmp.getWidth(), h = bmp.getHeight();
        if (w <= 0 || h <= 0) return;
        int[] px = new int[w * h];
        bmp.getPixels(px, 0, w, 0, 0, w, h);
        int[] tmp = new int[px.length];
        for (int pass = 0; pass < passes; pass++) {
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int r = 0, g = 0, b = 0, a = 0, n = 0;
                    for (int k = -radius; k <= radius; k++) {
                        int xx = x + k; if (xx < 0) xx = 0; if (xx >= w) xx = w - 1;
                        int q = px[y * w + xx];
                        r += (q >> 16) & 255; g += (q >> 8) & 255; b += q & 255; a += q >>> 24; n++;
                    }
                    tmp[y * w + x] = ((a / n) << 24) | ((r / n) << 16) | ((g / n) << 8) | (b / n);
                }
            }
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int r = 0, g = 0, b = 0, a = 0, n = 0;
                    for (int k = -radius; k <= radius; k++) {
                        int yy = y + k; if (yy < 0) yy = 0; if (yy >= h) yy = h - 1;
                        int q = tmp[yy * w + x];
                        r += (q >> 16) & 255; g += (q >> 8) & 255; b += q & 255; a += q >>> 24; n++;
                    }
                    px[y * w + x] = ((a / n) << 24) | ((r / n) << 16) | ((g / n) << 8) | (b / n);
                }
            }
        }
        bmp.setPixels(px, 0, w, 0, 0, w, h);
    }

    private int statusBarHeight() {
        int id = getResources().getIdentifier("status_bar_height", "dimen", "android");
        int h = id > 0 ? getResources().getDimensionPixelSize(id) : dp(24);
        int resid = getResources().getIdentifier("status_bar_height", "dimen", "android");
        return h;
    }

    private int navBarHeight() {
        int id = getResources().getIdentifier("navigation_bar_height", "dimen", "android");
        int h = id > 0 ? getResources().getDimensionPixelSize(id) : 0;
        // 仅在有实体/手势导航栏时预留；视觉上最多多留 8dp
        return Math.max(0, h - dp(4));
    }

    private int shade(int color, float factor) {
        float[] h = new float[3];
        Color.colorToHSV(color, h);
        h[2] = Math.max(0f, Math.min(1f, h[2] * factor));
        h[1] = Math.min(1f, h[1] * 1.05f);
        return Color.HSVToColor(h);
    }

    private Drawable pressableBg(Drawable d, int rippleColor) {
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), d, null);
    }

    /** 渐变 Hero 头部背景：圆角渐变 + 半透明装饰圆，替代旧版白底标题。 */
    private class HeroDrawable extends Drawable {
        int c1, c2; float radiusPx, topPx;
        HeroDrawable(int c1, int c2, float radiusDp) { this(c1, c2, radiusDp, radiusDp); }
        HeroDrawable(int c1, int c2, float topDp, float bottomDp) { this.c1 = c1; this.c2 = c2; this.topPx = dp(topDp); this.radiusPx = dp(bottomDp); }
        @Override public void draw(Canvas c) {
            RectF b = new RectF(getBounds());
            if (b.width() <= 0 || b.height() <= 0) return;
            Path clip = new Path();
            float[] rr = {topPx, topPx, topPx, topPx, radiusPx, radiusPx, radiusPx, radiusPx};
            clip.addRoundRect(b, rr, Path.Direction.CW);
            c.save();
            c.clipPath(clip);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setShader(new LinearGradient(b.left, b.top, b.right, b.bottom, c1, c2, android.graphics.Shader.TileMode.CLAMP));
            c.drawRect(b, p);
            p.setShader(null);
            p.setColor(0x22FFFFFF);
            c.drawCircle(b.right - b.width() * 0.12f, b.top + b.height() * 0.10f, b.width() * 0.26f, p);
            p.setColor(0x16FFFFFF);
            c.drawCircle(b.left + b.width() * 0.15f, b.bottom + b.height() * 0.15f, b.width() * 0.30f, p);
            p.setColor(0x14FFFFFF);
            c.drawCircle(b.right - b.width() * 0.32f, b.bottom + b.height() * 0.05f, b.width() * 0.16f, p);
            c.restore();
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp(1f));
            p.setColor(0x30FFFFFF);
            c.drawPath(clip, p);
        }
        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(android.graphics.ColorFilter cf) { }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    /** 底部导航矢量图标：首页 / 工坊 / 信息 / 我的，统一线性风格。 */
    private class NavIconView extends View {
        String key; int iconColor = 0xFF7A8494;
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        NavIconView(Context c, String key) {
            super(c); this.key = key;
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
            p.setStrokeWidth(dp(1.9f));
        }
        void setIconColor(int c) { if (iconColor != c) { iconColor = c; invalidate(); } }
        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight();
            float s = Math.min(w, h);
            float ox = (w - s) / 2f, oy = (h - s) / 2f;
            p.setColor(iconColor);
            c.save(); c.translate(ox, oy);
            if ("home".equals(key)) {
                Path roof = new Path();
                roof.moveTo(s * 0.14f, s * 0.46f); roof.lineTo(s * 0.50f, s * 0.16f); roof.lineTo(s * 0.86f, s * 0.46f);
                c.drawPath(roof, p);
                Path body = new Path();
                body.moveTo(s * 0.23f, s * 0.43f); body.lineTo(s * 0.23f, s * 0.84f); body.lineTo(s * 0.77f, s * 0.84f); body.lineTo(s * 0.77f, s * 0.43f);
                c.drawPath(body, p);
                c.drawLine(s * 0.43f, s * 0.84f, s * 0.43f, s * 0.61f, p);
                c.drawLine(s * 0.57f, s * 0.84f, s * 0.57f, s * 0.61f, p);
            } else if ("workshop".equals(key)) {
                float g = s * 0.055f, r = s * 0.17f;
                for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) {
                    float l = s * (0.16f + i * 0.37f), t = s * (0.16f + j * 0.37f);
                    RectF rr = new RectF(l, t, l + s * 0.29f, t + s * 0.29f);
                    c.drawRoundRect(rr, r, r, p);
                }
            } else if ("info".equals(key)) {
                c.drawCircle(s * 0.5f, s * 0.5f, s * 0.35f, p);
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(s * 0.5f, s * 0.33f, s * 0.045f, p);
                p.setStyle(Paint.Style.STROKE);
                c.drawLine(s * 0.5f, s * 0.46f, s * 0.5f, s * 0.68f, p);
            } else {
                c.drawCircle(s * 0.5f, s * 0.34f, s * 0.17f, p);
                RectF arc = new RectF(s * 0.18f, s * 0.52f, s * 0.82f, s * 1.06f);
                c.drawArc(arc, 190, 160, false, p);
            }
            c.restore();
        }
    }

    private Drawable heroBg(int c1, int c2, float radiusDp) { return new HeroDrawable(c1, c2, radiusDp); }
    private Drawable heroBottomBg(int c1, int c2, float bottomDp) { return new HeroDrawable(c1, c2, 0f, bottomDp); }

    private void styleHeaderAction(View v) {
        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            CharSequence raw = tv.getText();
            String cd = tv.getContentDescription() == null ? "" : tv.getContentDescription().toString();
            boolean isIcon = "设置".contentEquals(raw) || "刷新".contentEquals(raw) || "↻".contentEquals(raw) || "⚙\uFE0E".contentEquals(raw)
                    || "设置".equals(cd) || "刷新".equals(cd);
            if (isIcon) {
                if ("设置".contentEquals(raw)) { tv.setContentDescription("设置"); tv.setText("⚙\uFE0E"); }
                else if ("刷新".contentEquals(raw)) { tv.setContentDescription("刷新"); tv.setText("↻"); }
                tv.setTextColor(Color.WHITE);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
                tv.setTypeface(sansMedium());
                tv.setGravity(Gravity.CENTER);
                tv.setIncludeFontPadding(false);
                tv.setPadding(0, 0, 0, 0);
                tv.setBackground(pressableBg(solidPill(0x24FFFFFF, 20), 0x33FFFFFF));
                if (tv.getParent() instanceof LinearLayout) {
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(34), dp(34));
                    lp.leftMargin = dp(6);
                    tv.setLayoutParams(lp);
                }
            } else {
                // 文字按钮（例如「修改作品」）：半透明胶囊
                tv.setTextColor(Color.WHITE);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                tv.setTypeface(sansBold());
                tv.setGravity(Gravity.CENTER);
                tv.setIncludeFontPadding(false);
                tv.setPadding(dp(11), dp(7), dp(11), dp(7));
                tv.setBackground(pressableBg(solidPill(0x2EFFFFFF, 16), 0x44FFFFFF));
                if (tv.getParent() instanceof LinearLayout) {
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    lp.leftMargin = dp(6);
                    tv.setLayoutParams(lp);
                }
            }
        } else if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) styleHeaderAction(g.getChildAt(i));
        }
    }

    // ============================================================ 液态玻璃视觉
    private class GlassDrawable extends Drawable {
        float radiusPx;
        boolean strong;
        Bitmap backdrop = null;
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        GlassDrawable(float radiusDp, boolean strong) {
            this.radiusPx = dp(radiusDp + 2f);
            this.strong = strong;
        }

        @Override public void draw(Canvas c) {
            RectF b = new RectF(getBounds());
            if (b.width() <= 0 || b.height() <= 0) return;
            Path path = new Path();
            path.addRoundRect(b, radiusPx, radiusPx, Path.Direction.CW);
            int alpha = Math.round(255f * Math.max(0, Math.min(100, uiOpacity)) / 100f);
            p.setStyle(Paint.Style.FILL);
            p.setAlpha(alpha);
            // 卡片保持干净稳定的表面色，不跟随背景渐变染色，保证封面和文字清晰
            int cardTop = dark ? 0xFF1D212A : 0xFFFFFFFF;
            int cardBottom = dark ? 0xFF171B22 : 0xFFF7F8FB;
            int cardStroke = dark ? 0x1FFFFFFF : 0xFFEAECF0;
            p.setShader(new LinearGradient(b.left, b.top, b.left, b.bottom,
                    cardTop, cardBottom, android.graphics.Shader.TileMode.CLAMP));
            c.drawPath(path, p);
            p.setShader(null);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp(1.0f));
            p.setColor(cardStroke);
            c.drawPath(path, p);
            p.setAlpha(255);
        }

        @Override public void getOutline(android.graphics.Outline outline) {
            android.graphics.Rect b = getBounds();
            if (b.width() > 0 && b.height() > 0) outline.setRoundRect(b, radiusPx);
        }
        @Override public void setAlpha(int alpha) { p.setAlpha(alpha); }
        @Override public void setColorFilter(android.graphics.ColorFilter cf) { p.setColorFilter(cf); }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    /** 64x64 磨砂颗粒纹理，平铺后形成毛玻璃的细雾质感。 */
    private static android.graphics.Bitmap frostBitmap() {
        if (frostBmp != null) return frostBmp;
        int size = 72;
        android.graphics.Bitmap bm = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888);
        java.util.Random rnd = new java.util.Random(7);
        int[] px = new int[size * size];
        for (int i = 0; i < px.length; i++) {
            int n = rnd.nextInt(4);
            if (n == 0) px[i] = 0x20FFFFFF;
            else if (n == 1) px[i] = 0x12FFFFFF;
            else if (n == 2) px[i] = 0x0C000000;
            else px[i] = 0x00000000;
        }
        bm.setPixels(px, 0, size, 0, 0, size, size);
        frostBmp = bm;
        return frostBmp;
    }

    private Drawable glassBg(float radiusDp) { return new GlassDrawable(radiusDp, false); }
    private Drawable glassBgStrong(float radiusDp) { return new GlassDrawable(radiusDp, true); }

    private Drawable pressable(Drawable d) {
        return new RippleDrawable(ColorStateList.valueOf(dark ? 0x33FFFFFF : 0x1A000000), d, null);
    }

    private Drawable solidPill(int color, float radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    private Drawable solidPillGlass(int color, float radiusDp) {
        if (!glass) return solidPill(color, radiusDp);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{ (color & 0x00FFFFFF) | 0xE6000000, (color & 0x00FFFFFF) | 0xC0000000 });
        g.setCornerRadius(dp(radiusDp));
        g.setStroke(dp(1.2f), 0xE6FFFFFF);
        return g;
    }

    /** 主题色渐变按钮底。 */
    private Drawable accentPill(float radiusDp) {
        int a = accent & 0x00FFFFFF;
        if (!glass) {
            GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xFF000000 | a, 0xFF000000 | a});
            g.setCornerRadius(dp(radiusDp));
            g.setStroke(dp(1.4f), 0xFF000000);
            return g;
        }
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xFF000000 | a, shade(0xFF000000 | a, 0.78f)});
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    /** 自定义背景视频：TextureView 居中裁切播放，静音循环。 */
    private class BackgroundVideoView extends TextureView implements TextureView.SurfaceTextureListener {
        private MediaPlayer mp = null;
        private String sourcePath = null;
        private boolean prepared = false;
        private int vw = 0, vh = 0;

        BackgroundVideoView(Context c) {
            super(c);
            setSurfaceTextureListener(this);
        }

        void setSource(String path) {
            sourcePath = path;
            if (isAvailable()) openSource();
        }

        private void openSource() {
            releasePlayer();
            if (sourcePath == null || sourcePath.isEmpty()) return;
            try {
                mp = new MediaPlayer();
                mp.setDataSource(sourcePath);
                mp.setLooping(true);
                mp.setVolume(0f, 0f);
                mp.setSurface(new Surface(getSurfaceTexture()));
                mp.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                    @Override public void onPrepared(MediaPlayer m) {
                        prepared = true;
                        vw = m.getVideoWidth();
                        vh = m.getVideoHeight();
                        updateCropMatrix();
                        try { m.start(); } catch (Exception ignored) { }
                    }
                });
                mp.prepareAsync();
            } catch (Exception ignored) { releasePlayer(); }
        }

        private void updateCropMatrix() {
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0 || vw <= 0 || vh <= 0) return;
            float scale = Math.max(w / (float) vw, h / (float) vh);
            Matrix m = new Matrix();
            m.setScale(scale, scale);
            m.postTranslate((w - vw * scale) * 0.5f, (h - vh * scale) * 0.5f);
            setTransform(m);
        }

        void pausePlayback() {
            try { if (mp != null && prepared && mp.isPlaying()) mp.pause(); } catch (Exception ignored) { }
        }

        void resumePlayback() {
            try {
                if (mp != null && prepared && !mp.isPlaying()) mp.start();
                else if (sourcePath != null && !sourcePath.isEmpty() && isAvailable() && mp == null) openSource();
            } catch (Exception ignored) { }
        }

        void stopPlayback() {
            releasePlayer();
            sourcePath = null;
        }

        private void releasePlayer() {
            prepared = false;
            if (mp != null) {
                try { mp.stop(); } catch (Exception ignored) { }
                try { mp.release(); } catch (Exception ignored) { }
                mp = null;
            }
        }

        @Override public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) { openSource(); }
        @Override public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) { updateCropMatrix(); }
        @Override public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) { releasePlayer(); return true; }
        @Override public void onSurfaceTextureUpdated(SurfaceTexture surface) { }
    }

    /** 应用自定义背景：图片 / 视频 / 无。 */
    private void refreshCustomBackground() {
        if (customBgImage == null || customBgVideo == null || customBgDim == null) return;
        try { customBgVideo.stopPlayback(); } catch (Exception ignored) { }
        customBgImage.setImageBitmap(null);
        File f = new File(customBgPath == null ? "" : customBgPath);
        if ("image".equals(customBgType) && f.isFile()) {
            customBgImage.setVisibility(View.VISIBLE);
            customBgVideo.setVisibility(View.GONE);
            customBgDim.setVisibility(View.VISIBLE);
            customBgDim.setAlpha(Math.max(0, Math.min(80, bgDimPct)) / 100f);
            if (ambientView != null) ambientView.setAlpha(0.15f);
            try {
                Bitmap bm = decodeBackgroundBitmap(f);
                if (bm != null) customBgImage.setImageBitmap(bm);
                else { customBgType = "none"; customBgImage.setVisibility(View.GONE); customBgDim.setVisibility(View.GONE); if (ambientView != null) ambientView.setAlpha(1f); }
            } catch (Exception ignored) { }
        } else if ("video".equals(customBgType) && f.isFile()) {
            customBgImage.setVisibility(View.GONE);
            customBgVideo.setVisibility(View.VISIBLE);
            customBgDim.setVisibility(View.VISIBLE);
            customBgDim.setAlpha(Math.max(0, Math.min(80, bgDimPct)) / 100f);
            if (ambientView != null) ambientView.setAlpha(0.15f);
            customBgVideo.setSource(customBgPath);
        } else {
            customBgImage.setVisibility(View.GONE);
            customBgVideo.setVisibility(View.GONE);
            customBgDim.setVisibility(View.GONE);
            if (ambientView != null) ambientView.setAlpha(1f);
        }
    }

    private Bitmap decodeBackgroundBitmap(File f) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(f.getAbsolutePath(), o);
        int sw = Math.max(1, getResources().getDisplayMetrics().widthPixels);
        int sh = Math.max(1, getResources().getDisplayMetrics().heightPixels);
        int sample = 1;
        while (o.outWidth / sample > sw * 2 && o.outHeight / sample > sh * 2 && sample < 16) sample *= 2;
        BitmapFactory.Options o2 = new BitmapFactory.Options();
        o2.inSampleSize = sample;
        return BitmapFactory.decodeFile(f.getAbsolutePath(), o2);
    }

    private static int parseIntSafe(String v) { try { return Integer.parseInt(v.trim()); } catch (Exception e) { return 0; } }

    private static int gcdInt(int a, int b) { while (b != 0) { int t = a % b; a = b; b = t; } return Math.max(1, a); }

    /** 根据像素宽高给出易读比例标注（9:16 竖屏 / 16:9 横屏 / 4:3 等）。 */
    private static String ratioLabel(int w, int h) {
        if (w <= 0 || h <= 0) return "比例未知";
        boolean land = w >= h;
        double r = (double) Math.max(w, h) / Math.min(w, h);
        if (Math.abs(r - 1.0) < 0.04) return "1:1 方形";
        if (Math.abs(r - 16.0 / 9.0) < 0.07) return land ? "16:9 横屏" : "9:16 竖屏";
        if (Math.abs(r - 18.0 / 9.0) < 0.08) return land ? "18:9 全面屏横屏" : "9:18 全面屏竖屏";
        if (Math.abs(r - 21.0 / 9.0) < 0.10) return land ? "21:9 宽屏" : "9:21 竖屏";
        if (Math.abs(r - 4.0 / 3.0) < 0.07) return land ? "4:3 横屏" : "3:4 竖屏";
        if (Math.abs(r - 3.0 / 2.0) < 0.05) return land ? "3:2 横屏" : "2:3 竖屏";
        int g = gcdInt(w, h);
        return (w / g) + ":" + (h / g);
    }

    private void copyUriToInternalBg(final Uri uri, final boolean video) {
        runBg(new Runnable() {
            @Override public void run() {
                try {
                    File dir = new File(getFilesDir(), "custom_bg");
                    if (!dir.exists()) dir.mkdirs();
                    String name = video ? ("bg_video_" + System.currentTimeMillis() + ".mp4") : ("bg_image_" + System.currentTimeMillis() + ".img");
                    File dst = new File(dir, name);
                    InputStream is = getContentResolver().openInputStream(uri);
                    if (is == null) throw new IOException("无法读取所选文件");
                    FileOutputStream os = new FileOutputStream(dst);
                    byte[] buf = new byte[32768];
                    long total = 0;
                    long limit = video ? 400L * 1024 * 1024 : 40L * 1024 * 1024;
                    int n;
                    while ((n = is.read(buf)) > 0) {
                        total += n;
                        if (total > limit) { os.close(); is.close(); dst.delete(); throw new IOException("文件过大（视频限制 400MB，图片限制 40MB）"); }
                        os.write(buf, 0, n);
                    }
                    os.close(); is.close();
                    int bw = 0, bh = 0;
                    try {
                        if (video) {
                            android.media.MediaMetadataRetriever mmr = new android.media.MediaMetadataRetriever();
                            mmr.setDataSource(dst.getAbsolutePath());
                            bw = parseIntSafe(mmr.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH));
                            bh = parseIntSafe(mmr.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));
                            try { mmr.release(); } catch (Exception ignored) { }
                        } else {
                            BitmapFactory.Options bo = new BitmapFactory.Options();
                            bo.inJustDecodeBounds = true;
                            BitmapFactory.decodeFile(dst.getAbsolutePath(), bo);
                            bw = bo.outWidth; bh = bo.outHeight;
                        }
                    } catch (Exception ignored) { }
                    final int fw = bw, fh = bh;
                    final String ratio = ratioLabel(bw, bh);
                    String old = prefs.getString("customBgPath", "");
                    if (!old.isEmpty() && !old.equals(dst.getAbsolutePath())) { try { new File(old).delete(); } catch (Exception ignored) { } }
                    customBgType = video ? "video" : "image";
                    customBgPath = dst.getAbsolutePath();
                    prefs.edit().putString("customBgType", customBgType).putString("customBgPath", customBgPath)
                            .putInt("customBgW", bw).putInt("customBgH", bh).apply();
                    ui.post(new Runnable() { @Override public void run() {
                        refreshCustomBackground();
                        toast((video ? "已设置背景视频" : "已设置背景图片") + (fw > 0 ? " · " + fw + "×" + fh + "（" + ratio + "）" : ""));
                        rebuildSettingsKeepOpen();
                    } });
                } catch (final Exception e) {
                    ui.post(new Runnable() { @Override public void run() { toast("导入背景失败：" + (e.getMessage() == null ? "无法读取文件" : e.getMessage())); } });
                }
            }
        }, null);
    }

    private void clearCustomBackground() {
        if (customBgVideo != null) { try { customBgVideo.stopPlayback(); } catch (Exception ignored) { } }
        String old = prefs.getString("customBgPath", "");
        if (!old.isEmpty()) { try { new File(old).delete(); } catch (Exception ignored) { } }
        customBgType = "none"; customBgPath = "";
        prefs.edit().remove("customBgType").remove("customBgPath").remove("customBgW").remove("customBgH").apply();
        refreshCustomBackground();
        toast("已恢复默认背景");
        rebuildSettingsKeepOpen();
    }

    private void rebuildSettingsKeepOpen() {
        if (settingsOverlay == null) return;
        String tab = activeTab;
        buildUi();
        showTab(tab);
        openSettingsPage();
    }

    private void invalidateAllViews(View v) {
        if (v == null) return;
        v.invalidate();
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) invalidateAllViews(g.getChildAt(i));
        }
    }

    private Drawable ambientGradientBg() {
        if (!uiGradient) return null;
        float k = 0.16f + 0.42f * Math.max(0f, Math.min(1f, gradStrength / 100f));
        int c1 = blendColor(bgBaseColor, gradStartColor, Math.min(0.88f, k + 0.08f));
        int c2 = blendColor(bgBaseColor, gradEndColor, k);
        GradientDrawable.Orientation o = gradDir == 1 ? GradientDrawable.Orientation.LEFT_RIGHT
                : gradDir == 2 ? GradientDrawable.Orientation.TL_BR : GradientDrawable.Orientation.TOP_BOTTOM;
        GradientDrawable gd = new GradientDrawable(o, new int[]{c1, c2, bgBaseColor, bgBaseColor});
        gd.setColors(new int[]{c1, c2, bgBaseColor, bgBaseColor}, new float[]{0f, 0.36f, 0.86f, 1f});
        return gd;
    }

    private class AmbientBackgroundView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float[][] blobs = {
                {0.86f, 0.06f, 0.72f},
                {0.00f, 0.30f, 0.66f},
                {0.88f, 0.56f, 0.70f},
                {0.10f, 0.88f, 0.68f},
                {0.50f, 0.42f, 0.52f}
        };
        AmbientBackgroundView(Context c) { super(c); }

        @Override protected void onDraw(Canvas canvas) {
            canvas.drawColor(bgBaseColor);
            if (!uiGradient || getWidth() <= 0 || getHeight() <= 0) return;
            float k = 0.16f + 0.42f * Math.max(0f, Math.min(1f, gradStrength / 100f));
            int c1 = blendColor(bgBaseColor, gradStartColor, Math.min(0.88f, k + 0.08f));
            int c2 = blendColor(bgBaseColor, gradEndColor, k);
            float x0 = 0, y0 = 0, x1 = 0, y1 = getHeight();
            if (gradDir == 1) { x0 = 0; y0 = 0; x1 = getWidth(); y1 = 0; }
            else if (gradDir == 2) { x0 = 0; y0 = 0; x1 = getWidth(); y1 = getHeight(); }
            // 渐变只做顶部氛围，中下部柔和回到中性底色，不再整屏拉成两块颜色
            paint.setShader(new LinearGradient(x0, y0, x1, y1,
                    new int[]{c1, c2, bgBaseColor, bgBaseColor},
                    new float[]{0f, 0.36f, 0.86f, 1f}, android.graphics.Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
            paint.setShader(null);
        }
    }

    private void runBg(final Runnable work, final Runnable onUi) {
        runBg(work, onUi, null);
    }

    private void runBg(final Runnable work, final Runnable onUi, final Runnable onError) {
        bg.execute(new Runnable() {
            @Override public void run() {
                try {
                    work.run();
                    if (onUi != null) ui.post(onUi);
                } catch (final Throwable e) {
                    if (onError != null) ui.post(new Runnable() { @Override public void run() { onError.run(); } });
                    else ui.post(new Runnable() { @Override public void run() {
                        Toast.makeText(MainActivity.this, "加载失败：" + (e.getMessage() == null ? "内存不足或模型损坏" : e.getMessage()), Toast.LENGTH_SHORT).show();
                    }});
                }
            }
        });
    }

    // ============================================================ 底部导航
    private LinearLayout buildNavRail() {
        navVertical = true;
        navItems.clear(); navLabels.clear(); navIcons.clear(); navDots.clear();
        navGlass = null;
        LinearLayout rail = new LinearLayout(this);
        rail.setOrientation(LinearLayout.VERTICAL);
        rail.setGravity(Gravity.CENTER_HORIZONTAL);
        int railBase = dark ? 0xFF12151B : 0xFFF7F8FA;
        GradientDrawable rb;
        if (uiGradient) {
            float t = dark ? 0.28f : 0.20f;
            GradientDrawable.Orientation ro = gradDir == 1 ? GradientDrawable.Orientation.LEFT_RIGHT : GradientDrawable.Orientation.TOP_BOTTOM;
            rb = new GradientDrawable(ro,
                    new int[]{blendColor(railBase, gradStartColor, t), blendColor(railBase, gradEndColor, t)});
        } else {
            rb = new GradientDrawable();
            rb.setColor(railBase);
        }
        rb.setCornerRadius(0);
        rail.setBackground(rb);
        rail.setElevation(dp(12));
        int top = statusBarHeight() + dp(4);
        int bottom = dp(6);
        rail.setPadding(dp(4), top, dp(4), bottom);
        rail.addView(new View(this), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 0.12f));
        rail.addView(makeNavItem("home", "首页"));
        rail.addView(makeNavItem("workshop", "工坊"));
        rail.addView(makePlusButton());
        rail.addView(makeNavItem("info", "信息"));
        rail.addView(makeNavItem("mine", "我的"));
        rail.addView(new View(this), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 0.12f));
        return rail;
    }

    private LinearLayout buildNav() {
        navItems.clear(); navLabels.clear(); navIcons.clear(); navDots.clear();
        LinearLayout pill = new LinearLayout(this);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        navGlass = null;
        // 新 UI：固定式底部导航，图标 + 文字，激活项主题色胶囊
        int navBase = dark ? 0xFF12151B : 0xFFF7F8FA;
        GradientDrawable navBg;
        if (uiGradient) {
            // 底部导航带柔和渐变，方向与背景渐变一致，避免左右颜色和页面拧着来
            float t = dark ? 0.28f : 0.20f;
            GradientDrawable.Orientation no = gradDir == 0 ? GradientDrawable.Orientation.TOP_BOTTOM : GradientDrawable.Orientation.LEFT_RIGHT;
            navBg = new GradientDrawable(no,
                    new int[]{blendColor(navBase, gradStartColor, t), blendColor(navBase, gradEndColor, t)});
        } else {
            navBg = new GradientDrawable();
            navBg.setColor(navBase);
        }
        navBg.setCornerRadius(0);
        pill.setBackground(navBg);
        pill.setElevation(dp(14));
        pill.setPadding(dp(8), dp(8), dp(8), dp(10));
        pill.addView(makeNavItem("home", "首页"));
        pill.addView(makeNavItem("workshop", "工坊"));
        pill.addView(makePlusButton());
        pill.addView(makeNavItem("info", "信息"));
        pill.addView(makeNavItem("mine", "我的"));
        return pill;
    }

    private FrameLayout makeNavItem(final String key, String label) {
        FrameLayout box = new FrameLayout(this);
        LinearLayout.LayoutParams blp;
        if (navVertical) {
            blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(50));
            blp.topMargin = dp(2);
        } else {
            blp = new LinearLayout.LayoutParams(0, dp(54), 1f);
            blp.leftMargin = dp(2); blp.rightMargin = dp(2);
        }
        box.setLayoutParams(blp);
        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setGravity(Gravity.CENTER);
        NavIconView icon = new NavIconView(this, key);
        inner.addView(icon, new LinearLayout.LayoutParams(dp(24), dp(24)));
        TextView tv = new LTextView(this);
        tv.setText(label);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        tv.setTypeface(sansMedium());
        tv.setGravity(Gravity.CENTER);
        tv.setTextColor(dark ? 0xFFB8C0CC : 0xFF7A8494);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(2);
        inner.addView(tv, tlp);
        View dot = new View(this);
        GradientDrawable dg = new GradientDrawable();
        dg.setShape(GradientDrawable.OVAL);
        dg.setColor(accent);
        dot.setBackground(dg);
        LinearLayout.LayoutParams dotlp = new LinearLayout.LayoutParams(dp(4), dp(4));
        dotlp.topMargin = dp(3);
        inner.addView(dot, dotlp);
        box.addView(inner, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        box.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
            if (key.equals(activeTab)) scrollToTop(key); else showTab(key);
        } });
        navItems.put(key, box);
        navLabels.put(key, tv);
        navIcons.put(key, icon);
        navDots.put(key, dot);
        return box;
    }

    private FrameLayout makePlusButton() {
        FrameLayout wrap = new FrameLayout(this);
        if (navVertical) {
            LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54));
            wlp.topMargin = dp(4);
            wrap.setLayoutParams(wlp);
        } else {
            wrap.setLayoutParams(new LinearLayout.LayoutParams(0, dp(50), 1f));
        }
        TextView plus = new LTextView(this);
        plus.setText("+");
        plus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28);
        plus.setTypeface(sansBold());
        plus.setGravity(Gravity.CENTER);
        plus.setTextColor(Color.WHITE);
        plus.setIncludeFontPadding(false);
        GradientDrawable pg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{accent, shade(accent, 0.72f)});
        pg.setShape(GradientDrawable.OVAL);
        pg.setStroke(dp(2f), dark ? 0xFF12151B : 0xFFFFFFFF);
        plus.setBackground(pressableBg(pg, 0x33FFFFFF));
        plus.setElevation(dp(6));
        wrap.addView(plus, new FrameLayout.LayoutParams(dp(50), dp(50), Gravity.CENTER));
        plus.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { showTab("upload"); } });
        return wrap;
    }

    private void scrollToTop(String key) {
        if ("home".equals(key) && pageHome != null) pageHome.smoothScrollTo(0, 0);
        else if ("workshop".equals(key) && wsScrollView != null) wsScrollView.smoothScrollTo(0, 0);
        else if ("info".equals(key) && pageInfo != null) pageInfo.smoothScrollTo(0, 0);
        else if ("mine".equals(key) && pageMine != null) pageMine.smoothScrollTo(0, 0);
    }

    private void updateNav() {
        for (String key : navItems.keySet()) {
            FrameLayout box = navItems.get(key);
            TextView tv = navLabels.get(key);
            boolean active = key.equals(activeTab);
            NavIconView icon = navIcons.get(key);
            View dot = navDots.get(key);
            box.setBackgroundColor(Color.TRANSPARENT);
            if (active) {
                tv.setTextColor(accent);
                tv.setTypeface(sansBold());
                if (icon != null) icon.setIconColor(accent);
                if (dot != null) dot.setVisibility(View.VISIBLE);
            } else {
                tv.setTextColor(dark ? 0xFFB8C0CC : 0xFF7A8494);
                tv.setTypeface(sansMedium());
                if (icon != null) icon.setIconColor(dark ? 0xFFB8C0CC : 0xFF7A8494);
                if (dot != null) dot.setVisibility(View.INVISIBLE);
            }
        }
    }

    /** 图片 / 文件访问前先询问用户是否同意，不默认授权、不静默读取。 */
    private void ensureFileConsent(final Runnable onGranted) {
        int st = prefs.getInt("media_consent", 0);
        if (st == 1) { onGranted.run(); return; }
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(16));
        box.setBackground(glassBg(18));
        TextView t = new LTextView(this);
        t.setText(st == 2 ? "是否允许访问图片与文件？" : "访问图片与文件");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19); t.setTypeface(sansBlack());
        box.addView(t);
        TextView d = new LTextView(this);
        d.setText("接下来需要读取你选择的文件或图片，只有你同意后本应用才会访问：\n\n"
                + "· 上传作品时：读取你主动选择的资产包（zip/json）与预览截图；\n"
                + "· 本地 3D 预览：读取你已下载或从其他应用导入的 GLB / ZIP 模型；\n"
                + "· 收到其他应用分享的文件：读取该文件用于预览或导入；\n"
                + "· 一键导入游戏：把模型写入游戏 Mods 目录（需系统「所有文件访问权限」）。\n\n"
                + "本应用不会扫描、上传或向第三方提供你的其他图片和文件，可随时在「设置 → 授权管理」撤回。");
        d.setTextColor(TXT_BODY); d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        d.setLineSpacing(dp(4), 1.05f);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = dp(10);
        box.addView(d, dlp);

        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(16);
        TextView deny = new LTextView(this);
        deny.setText("暂不同意");
        deny.setTextColor(TXT_MUTED); deny.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f); deny.setTypeface(sansMedium());
        deny.setGravity(Gravity.CENTER); deny.setPadding(dp(10), dp(13), dp(10), dp(13));
        deny.setBackground(pressable(glassBg(16)));
        btns.addView(deny, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView allow = new LTextView(this);
        allow.setText("同意并继续");
        allow.setTextColor(Color.WHITE); allow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f); allow.setTypeface(sansBold());
        allow.setGravity(Gravity.CENTER); allow.setPadding(dp(10), dp(13), dp(10), dp(13));
        allow.setBackground(pressable(accentPill(16)));
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        alp.leftMargin = dp(10);
        btns.addView(allow, alp);
        box.addView(btns, blp);

        allow.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                prefs.edit().putInt("media_consent", 1).putLong("media_consent_at", System.currentTimeMillis()).apply();
                dlg.dismiss();
                pendingMediaAction = onGranted;
                // 应用内同意后，再调起手机系统的权限弹窗让用户确认
                String perm = Build.VERSION.SDK_INT >= 33 ? android.Manifest.permission.READ_MEDIA_IMAGES : android.Manifest.permission.READ_EXTERNAL_STORAGE;
                if (checkSelfPermission(perm) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{ perm }, REQ_MEDIA);
                } else {
                    afterSystemMediaPrompt(true);
                }
            }
        });
        deny.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                prefs.edit().putInt("media_consent", 2).apply();
                dlg.dismiss();
                toast("已拒绝访问图片与文件，相关功能暂不可用");
            }
        });
        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
            w2.setAttributes(lp);
        }
    }

    /** 系统媒体权限弹窗返回后：执行原操作，并再询问是否开启「所有文件访问」。 */
    private void afterSystemMediaPrompt(boolean granted) {
        Runnable act = pendingMediaAction;
        pendingMediaAction = null;
        if (act != null) act.run();
        if (!granted) toast("系统未授予媒体权限：仍可选择单个文件，但无法浏览相册图片");
        if (Build.VERSION.SDK_INT >= 30 && !hasAllFilesAccess()) {
            ensureAllFilesConsent("读取本地模型 / 一键导入游戏", null);
        }
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_MEDIA) {
            boolean ok = grantResults != null && grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED;
            afterSystemMediaPrompt(ok);
        }
    }

    private String mediaConsentStatusText() {
        int st = prefs.getInt("media_consent", 0);
        if (st == 1) return "已同意 · 点击可撤回或管理";
        if (st == 2) return "未同意 · 点击可重新选择";
        return "尚未选择 · 首次使用时询问";
    }

    private String permissionSummaryText() {
        int m = prefs.getInt("media_consent", 0), u = prefs.getInt("update_consent", 0), i = prefs.getInt("install_consent", 0);
        int on = (m == 1 ? 1 : 0) + (u == 1 ? 1 : 0) + (i == 1 ? 1 : 0);
        return "已允许 " + on + "/3 项 · 图片文件 / 检查更新 / 下载安装";
    }

    /** 授权管理：集中查看与开关 图片与文件、检查更新、下载安装、协议同意。 */
    private void showPermissionManagerDialog() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(18), dp(20), dp(14));
        box.setBackground(glassBg(18));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new LTextView(this);
        title.setText("授权管理");
        title.setTextColor(INK); title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20); title.setTypeface(sansBlack());
        top.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(glassChip("关闭", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } }));
        box.addView(top);
        TextView tip = new LTextView(this);
        tip.setText("这里统一管理本应用所有授权。撤回后，下次使用对应功能会重新弹窗询问；系统级权限（相册/存储/安装未知应用/所有文件访问）仍以手机系统设置为准。");
        tip.setTextColor(SUB); tip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tip.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(6);
        box.addView(tip, tlp);
        TextView refreshPerm = glassChip("刷新权限状态", false, new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); showPermissionManagerDialog(); toast("权限状态已刷新"); }
        });
        LinearLayout.LayoutParams rplp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rplp.topMargin = dp(8);
        box.addView(refreshPerm, rplp);

        int mc = prefs.getInt("media_consent", 0), uc = prefs.getInt("update_consent", 0), ic = prefs.getInt("install_consent", 0);
        boolean agreed = prefs.getBoolean("agreed_terms", false);

        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = dp(8);
        box.addView(list, llp);

        list.addView(makePermRow("图片与文件访问", mc == 1 ? "已允许 · 仅读取你选择的文件与图片" : (mc == 2 ? "已拒绝 · 相关功能暂不可用" : "尚未选择 · 首次使用时询问"), mc == 1 ? "管理 / 撤回" : "去授权", new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); showMediaConsentSettings(); }
        }));
        list.addView(makePermRow("检查更新", uc == 1 ? "已允许 · 读取已安装游戏版本号并与官网对比" : "未允许 · 检查前会先弹窗询问", uc == 1 ? "管理 / 撤回" : "去授权", new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); showUpdateConsentSettings(); }
        }));
        list.addView(makePermRow("下载并安装应用", ic == 1 ? "已允许 · 安装前不再每次重复询问（系统安装确认仍会弹出）" : "每次下载/安装前都会先弹窗询问", ic == 1 ? "撤回" : "允许", new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (ic == 1) { prefs.edit().putInt("install_consent", 0).apply(); toast("已撤回下载安装授权，下次会重新询问"); }
                else { prefs.edit().putInt("install_consent", 1).putLong("install_consent_at", System.currentTimeMillis()).apply(); toast("已允许下载并安装应用（仍需系统安装确认）"); }
                dlg.dismiss();
                showPermissionManagerDialog();
            }
        }));
        if (Build.VERSION.SDK_INT >= 30) {
            list.addView(makePermRow("所有文件访问（系统设置）", hasAllFilesAccess() ? "系统已开启 · 仅用于写入游戏目录 / 读取本地模型；道路包改用系统下载目录，不需要此权限" : "未开启 · 可选；写入 Mods 前会先软件内确认再进系统设置", hasAllFilesAccess() ? "管理" : "去开启", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    dlg.dismiss();
                    ensureAllFilesConsent("管理所有文件访问", new Runnable() { @Override public void run() { requestAllFilesAccess(); } });
                }
            }));
        }
        list.addView(makePermRow("用户协议、隐私协议与免责声明", agreed ? "已同意 · 首次启动时确认" : "尚未同意", "查看", new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); showTermsDialog(); }
        }));

        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.93f);
            w2.setAttributes(lp);
        }
    }

    private View makePermRow(String title, String desc, String action, View.OnClickListener onAction) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(12), dp(12), dp(12));
        row.setBackground(glassBg(14));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = dp(8);
        row.setLayoutParams(rlp);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = new LTextView(this);
        t.setText(title);
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f); t.setTypeface(sansBold());
        texts.addView(t);
        TextView s = new LTextView(this);
        s.setText(desc);
        s.setTextColor(SUB); s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        s.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(3);
        texts.addView(s, slp);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView act = new LTextView(this);
        act.setText(action);
        act.setTextColor(accent); act.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f); act.setTypeface(sansBold());
        act.setPadding(dp(10), dp(6), dp(4), dp(6));
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.leftMargin = dp(6);
        row.addView(act, alp);
        row.setOnClickListener(onAction);
        act.setOnClickListener(onAction);
        return row;
    }

    private void showMediaConsentSettings() {
        final int st = prefs.getInt("media_consent", 0);
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(16));
        box.setBackground(glassBg(18));
        TextView t = new LTextView(this);
        t.setText("图片与文件授权");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19); t.setTypeface(sansBlack());
        box.addView(t);
        TextView d = new LTextView(this);
        StringBuilder sb = new StringBuilder();
        sb.append("当前状态：").append(st == 1 ? "已同意" : (st == 2 ? "未同意" : "尚未选择（首次使用时会询问）")).append("\n\n");
        sb.append("已同意时，本应用仅在你主动上传作品、打开本地 3D 预览、接收其他应用分享的文件或使用一键导入时，读取你选择的图片与文件，不会扫描或上传其他内容。\n\n");
        if (Build.VERSION.SDK_INT >= 30) {
            sb.append("系统「所有文件访问权限」：").append(hasAllFilesAccess() ? "已开启（用于导入 Mods 目录）" : "未开启（一键导入 / 读取 Mods 需开启）").append("\n");
        }
        d.setText(sb.toString());
        d.setTextColor(TXT_BODY); d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        d.setLineSpacing(dp(4), 1.05f);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = dp(10);
        box.addView(d, dlp);

        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(16);
        TextView revoke = new LTextView(this);
        revoke.setText(st == 1 ? "撤回授权" : "同意");
        revoke.setTextColor(st == 1 ? RED : Color.WHITE);
        revoke.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f); revoke.setTypeface(sansBold());
        revoke.setGravity(Gravity.CENTER); revoke.setPadding(dp(10), dp(13), dp(10), dp(13));
        if (st == 1) revoke.setBackground(pressable(glassBg(16))); else revoke.setBackground(pressable(accentPill(16)));
        btns.addView(revoke, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView extra = new LTextView(this);
        extra.setText("系统设置");
        extra.setTextColor(TXT_MUTED); extra.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f); extra.setTypeface(sansMedium());
        extra.setGravity(Gravity.CENTER); extra.setPadding(dp(10), dp(13), dp(10), dp(13));
        extra.setBackground(pressable(glassBg(16)));
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        elp.leftMargin = dp(10);
        btns.addView(extra, elp);
        box.addView(btns, blp);
        TextView gh = new LTextView(this);
        gh.setText("GitHub Issues 反馈");
        gh.setTextColor(Color.WHITE); gh.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14); gh.setTypeface(sansBold());
        gh.setGravity(Gravity.CENTER); gh.setPadding(0, dp(12), 0, dp(12));
        gh.setBackground(pressable(accentPill(16)));
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        glp.topMargin = dp(10);
        box.addView(gh, glp);
        gh.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { openGitHubFeedback(); } });
        TextView close = new LTextView(this);
        close.setText("关闭");
        close.setTextColor(SUB); close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        close.setGravity(Gravity.CENTER); close.setPadding(0, dp(12), 0, dp(2));
        box.addView(close);

        revoke.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (st == 1) {
                    prefs.edit().putInt("media_consent", 2).apply();
                    toast("已撤回图片与文件访问授权，下次使用会重新询问");
                } else {
                    prefs.edit().putInt("media_consent", 1).putLong("media_consent_at", System.currentTimeMillis()).apply();
                    toast("已同意图片与文件访问");
                }
                dlg.dismiss();
            }
        });
        extra.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); requestAllFilesAccess(); }
        });
        close.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } });
        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
            w2.setAttributes(lp);
        }
    }

    private void showFirstRunAgreement() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dlg.setCancelable(false);
        dlg.setCanceledOnTouchOutside(false);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(18), dp(20), dp(14));
        box.setBackground(glassBg(18));

        TextView title = new LTextView(this);
        title.setText("用户协议与风险提示");
        title.setTextColor(INK); title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20); title.setTypeface(sansBlack());
        box.addView(title);
        TextView hint = new LTextView(this);
        hint.setText("首次使用都会工坊前，请完整阅读并确认同意以下条款。图片与文件权限不会默认开启，将在首次使用时单独询问你是否同意。");
        hint.setTextColor(SUB); hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = dp(6);
        box.addView(hint, hlp);

        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        TextView body = new LTextView(this);
        body.setText(TERMS_TEXT);
        body.setTextColor(TXT_BODY);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        body.setLineSpacing(dp(4), 1.08f);
        body.setPadding(dp(2), dp(12), dp(2), dp(8));
        sv.addView(body, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        slp.topMargin = dp(4);
        box.addView(sv, slp);

        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(10);
        TextView disagree = new LTextView(this);
        disagree.setText("不同意并退出");
        disagree.setTextColor(TXT_MUTED);
        disagree.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        disagree.setTypeface(sansMedium());
        disagree.setGravity(Gravity.CENTER);
        disagree.setPadding(dp(12), dp(13), dp(12), dp(13));
        disagree.setBackground(pressable(glassBg(16)));
        btns.addView(disagree, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView agree = new LTextView(this);
        agree.setText("同意并继续");
        agree.setTextColor(Color.WHITE);
        agree.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        agree.setTypeface(sansBold());
        agree.setGravity(Gravity.CENTER);
        agree.setPadding(dp(12), dp(13), dp(12), dp(13));
        agree.setBackground(pressable(accentPill(16)));
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        alp.leftMargin = dp(10);
        btns.addView(agree, alp);
        box.addView(btns, blp);

        agree.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                prefs.edit().putBoolean("agreed_terms", true).putLong("agreed_at", System.currentTimeMillis()).apply();
                dlg.dismiss();
                handleExternalIntent(getIntent());
                handleShortcutIntent(getIntent());
                if (!gameAutoChecked) { gameAutoChecked = true; ui.postDelayed(new Runnable() { @Override public void run() { autoCheckGameUpdate(); } }, 600); }
                if (!appCheckedThisSession) { appCheckedThisSession = true; ui.postDelayed(new Runnable() { @Override public void run() { checkAppUpdate(true); } }, 1200); }
            }
        });
        disagree.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                dlg.dismiss();
                finishAndRemoveTask();
            }
        });

        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
            lp.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.8f);
            w2.setAttributes(lp);
        }
    }

    private void showTermsDialog() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(18), dp(20), dp(14));
        box.setBackground(glassBg(18));
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new LTextView(this);
        title.setText("用户协议与风险提示");
        title.setTextColor(INK); title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20); title.setTypeface(sansBlack());
        top.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(glassChip("复制", false, new View.OnClickListener() {
            @Override public void onClick(View v) { copyText("用户协议", TERMS_TEXT); }
        }));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.leftMargin = dp(6);
        top.addView(glassChip("关闭", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } }), clp);
        box.addView(top);
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        TextView body = new LTextView(this);
        body.setText(TERMS_TEXT);
        body.setTextColor(TXT_BODY);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        body.setLineSpacing(dp(4), 1.08f);
        body.setPadding(dp(2), dp(12), dp(2), dp(8));
        sv.addView(body, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        slp.topMargin = dp(6);
        box.addView(sv, slp);
        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
            lp.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.78f);
            w2.setAttributes(lp);
        }
    }

    private static final String TERMS_TEXT = "都会工坊用户协议与风险提示\n" +
            "更新日期：2026-12-26　适用版本：1.1.1\n\n" +
            "欢迎使用都会工坊。请在使用前完整阅读本协议，点击「同意并继续」即表示你已理解并接受全部条款；如不同意，请点击「不同意并退出」并停止使用。\n\n" +
            "一、服务说明与非官方声明\n" +
            "1. 都会工坊是第三方爱好者独立开发的《大都会 METROPOLIS》辅助工具，提供工坊浏览、游戏与软件更新、本地 3D 模型预览、资产包导入及作品上传等辅助功能。\n" +
            "2. 本应用与游戏开发商、发行商及 noban.ca 站点运营方无任何隶属、代理、授权或合作关系，不代表游戏官方立场。\n" +
            "3. 本应用按「现状」提供，可能因官网改版、接口变化、网络环境等原因出现内容缺失、加载失败或功能暂时不可用。\n\n" +
            "二、使用风险自担\n" +
            "1. 第三方内容：工坊作品、资产包、GLB / ZIP 文件均由玩家上传，本应用不保证其真实性、安全性、兼容性与合法性；因使用第三方内容导致的游戏崩溃、存档损坏、设备异常等由你自行承担。\n" +
            "2. 安装包：应用内提供的游戏安装包、历史版本与更新包均来自公开渠道或官网链接，安装前请核对来源与版本；请勿安装来源不明的 APK。\n" +
            "3. 数据备份：导入、清理缓存、卸载应用、管理码丢失或误删都可能导致本地模型、记录或作品管理权限丢失，请提前备份并牢记管理码。\n" +
            "4. 防诈骗：本应用完全免费，不提供充值、付费下载、代练、账号交易或代充。任何以本应用或作者名义索要账号、密码、验证码、管理码或要求转账的行为均属诈骗，请立即拒绝。\n" +
            "5. 上传责任：你上传的作品、图片与文字须为本人原创或已获得合法授权，不得含有违法违规、侵权、冒充他人、恶意程序或虚假信息，由此引发的纠纷与责任由上传者承担。\n\n" +
            "三、使用规范与禁止行为\n" +
            "1. 禁止对本应用反编译、反汇编、二次打包、注入恶意代码、去除签名校验或商业转售。\n" +
            "2. 禁止利用本应用对 noban.ca 或任何第三方发起爬虫、批量下载、高频请求、压力测试或攻击，禁止绕过访问限制、验证机制或内容审核。\n" +
            "3. 禁止上传含病毒、木马、恶意脚本、侵权素材、虚假信息、广告引流或违法内容的资产包、图片与文字。\n" +
            "4. 违反上述规范的后果（封号、下架、删除内容、赔偿或法律责任）由你自行承担，本应用有权停止相关功能或拒绝服务。\n\n" +
            "四、内容管理与举报\n" +
            "1. 本应用不对玩家上传的作品进行事先审核，不保证其准确、完整、合法或持续可用；下架、修改与删除由上传者或站点运营方处理。\n" +
            "2. 如认为某作品、图片、链接或文字侵犯你的权益或存在违规内容，请通过作者 QQ 3533212525 举报（附链接与理由），我们会尽快核实并协助转达或处理。\n\n" +
            "五、第三方链接与群聊\n" +
            "应用内展示的官网、TestFlight、QQ 群、其他应用（如 MT 管理器、文件管理器）等均适用对应平台的协议与隐私政策；群聊中他人发布的文件、链接与言论不代表本应用立场，请自行甄别并谨防木马与诈骗。\n\n" +
            "六、责任限制、服务变更与不可抗力\n" +
            "1. 在法律允许的最大范围内，开发者不对因使用或无法使用本应用造成的直接或间接损失（包括数据丢失、设备损坏、游戏封禁、收益损失）承担责任，亦不提供账号找回、存档修复或官方售后担保。\n" +
            "2. 本应用可能因版本更新、功能调整、官网接口变化而变更、暂停或终止部分功能；因网络故障、运营商限制、系统升级、第三方服务中断、黑客攻击、自然灾害、政策调整等不可抗力造成的服务中断或损失不承担责任。\n" +
            "3. 请自行备份重要作品、模型与管理码，本应用不对备份完整性作出保证。\n\n" +
            "七、知识产权\n" +
            "本应用的界面设计、图标与原创代码归开发者所有；游戏本体、商标、作品、模型与图片的知识产权归各自权利人所有，本应用不主张任何权利。\n\n" +
            "八、隐私与权限\n" +
            "本应用不设账号体系，具体的信息处理方式见《隐私协议》。图片与文件权限、安装应用许可均会在首次使用时单独弹窗询问，你可随时在「设置 → 授权管理」或系统设置中撤回。\n\n" +
            "九、未成年人保护\n" +
            "未满 14 周岁的未成年人应在监护人陪同下阅读本协议，并在取得监护人同意后使用本应用。\n\n" +
            "十、上传内容与许可\n" +
            "1. 你上传的作品、图片与文字仍归你或原权利人所有，本应用不主张所有权。\n" +
            "2. 你上传即表示授予本应用及 noban.ca 在展示、下载、预览目的内使用该内容的非独占许可；你可通过管理码修改或下架自己的作品。\n" +
            "3. 你通过 QQ 或私信向作者提出的建议、反馈与创意，作者可无偿用于本应用的改进，无需另行通知或补偿。\n\n" +
            "十一、安全与漏洞报告\n" +
            "如发现本应用存在安全漏洞或被人冒用、篡改，请勿公开传播或恶意利用，请第一时间通过作者 QQ 3533212525 私下告知，我们会尽快修复并致谢。\n\n" +
            "十二、协议变更、法律适用与其他\n" +
            "1. 本协议更新将在应用内公布，自公布之日起生效；不同意更新后的条款应停止使用，继续使用即视为接受。\n" +
            "2. 本协议适用中华人民共和国法律（不含冲突法规则）；争议应先友好协商，协商不成的提交开发者所在地有管辖权的人民法院处理；任何条款无效不影响其余条款效力。\n" +
            "3. 本协议与《隐私协议》《免责声明》共同构成完整约定。如有疑问，可通过官方 QQ 群或作者 QQ 3533212525 联系我们。";

    private void showPrivacyPolicy() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(18), dp(20), dp(14));
        box.setBackground(glassBg(18));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new LTextView(this);
        title.setText("隐私协议");
        title.setTextColor(INK); title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20); title.setTypeface(sansBlack());
        top.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(glassChip("复制", false, new View.OnClickListener() {
            @Override public void onClick(View v) { copyText("隐私协议", PRIVACY_TEXT); }
        }));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.leftMargin = dp(6);
        top.addView(glassChip("关闭", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } }), clp);
        box.addView(top);

        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        TextView body = new LTextView(this);
        body.setText(PRIVACY_TEXT);
        body.setTextColor(TXT_BODY);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        body.setLineSpacing(dp(4), 1.08f);
        body.setPadding(dp(2), dp(12), dp(2), dp(8));
        sv.addView(body, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        slp.topMargin = dp(6);
        box.addView(sv, slp);

        TextView tail = new LTextView(this);
        tail.setText("继续使用都会工坊即表示你已阅读并同意本协议。");
        tail.setTextColor(SUB); tail.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tail.setPadding(0, dp(8), 0, 0);
        box.addView(tail);

        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
            lp.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.78f);
            w2.setAttributes(lp);
        }
    }

    private static final String PRIVACY_TEXT = "都会工坊隐私协议\n" +
            "更新日期：2026-12-26　适用版本：1.1.1\n\n" +
            "一、我们收集的信息\n" +
            "1. 本应用没有账号体系，不要求注册登录，不收集你的姓名、手机号、邮箱、精确位置、通讯录等个人身份信息。\n" +
            "2. 应用仅在本机保存必要设置：主题色、深浅模式、界面语言、布局预设、已安装游戏版本记录、收藏与最近浏览、搜索历史、授权与同意状态、下载记录、崩溃日志等，存放在应用私有目录，不会上传到任何服务器。你主动导出的备份 JSON 保存在本机你选择的目录，由你自行保管。\n" +
            "3. 你主动上传作品时填写的名称、说明、昵称、资产包与截图会按你的操作提交到 noban.ca 创意工坊供其他玩家浏览；管理码由你自行设置并仅用于更新或下架作品。\n" +
            "4. 本应用无后台服务器，没有账号系统与云同步，开发者不会接收或存储你的任何个人数据。\n\n" +
            "二、权限与使用场景（均会先询问你是否同意）\n" +
            "1. 网络：加载首页、工坊、公告、下载与检查更新。\n" +
            "2. 图片 / 文件：上传作品时读取你主动选择的资产包与截图；本地 3D 预览读取已下载或由其他应用分享的 GLB / ZIP；接收外部文件用于预览或导入。\n" +
            "3. 所有文件访问（系统设置，完全可选）：仅在把数值 / 建筑内容包写入《大都会》Mods 目录或读取已下载模型时使用；道路与路网模板改为通过系统下载目录保存，不需要此权限。所有授权均先软件内说明并同意，再进入系统设置；不开启仍可正常浏览与选择单个文件。\n" +
            "4. 安装未知应用：下载并安装官方游戏安装包或本应用更新时使用，安装前系统还会再次确认。\n" +
            "5. 检查更新授权：仅读取已安装《大都会》的包名与版本号（不读取游戏存档或其他应用数据），并联网比对官网最新版本；可在「设置 → 授权管理」随时撤回。\n" +
            "上述权限仅在你主动触发对应功能时使用，可随时在「设置 → 授权管理」或系统设置中撤回。\n\n" +
            "三、网络请求与第三方\n" +
            "1. 应用会访问 noban.ca 及公开信息源获取城市、工坊、公告、版本与安装包；图片与模型同样来自该站点。\n" +
            "2. 本应用为第三方非官方客户端；你在工坊发布的内容同时受该站点规则约束。\n" +
            "3. 检查本应用更新时会访问 GitHub 的 Releases / API；点击 GitHub Issues 反馈会跳转 GitHub 公开页面，你在该页面提交的内容由 GitHub 按其隐私政策处理并公开可见，请勿填写个人信息。\n4. QQ 群与 QQ 会话由腾讯按自身隐私政策处理，本应用无法控制；其他应用（MT 管理器、文件管理器、浏览器等）适用其自身协议。\n\n" +
            "四、如何使用与共享\n" +
            "1. 你的本机设置与记录只用于提供对应功能，不会被出售、出租或共享给任何第三方，也不用于广告画像。\n" +
            "2. 本应用未集成任何第三方广告、统计、推送或支付 SDK；除 Android 系统组件外不含第三方代码库。\n" +
            "3. 你主动上传的作品内容展示在 noban.ca 公开工坊，属于你主动公开的信息；除此之外不向任何网站或服务传输你的数据。\n\n" +
            "五、你的权利\n" +
            "1. 查询与删除：本机所有记录均可在应用内直接查看、清空或卸载清除。\n" +
            "2. 撤回同意：图片与文件授权、检查更新授权可在「设置 → 授权管理」中随时撤回；所有文件访问与安装未知应用需在手机系统设置中关闭。撤回后不影响此前已进行的合法处理。\n" +
            "3. 投诉与举报：可通过官方 QQ 群或作者 QQ 3533212525 行使权利，我们会在收到后 7 个工作日内响应。\n\n" +
            "六、存储期限与安全\n" +
            "本机数据保存至你删除对应内容或卸载应用为止；应用不设服务器，不存在云端留存。请妥善保管设备锁屏与管理码，因设备丢失或被他人操作导致的数据泄露由你自行承担。\n\n" +
            "七、数据删除\n" +
            "1. 在「设置 → 模型缓存管理」删除已下载 / 导入的 3D 模型；在「最近浏览 / 我的收藏」清空记录；在「下载管理」或系统下载目录删除已保存文件；删除你导出的备份 JSON；「清理图片缓存」清除缩略图缓存；崩溃日志可在应用内清空。\n" +
            "2. 卸载本应用会清除全部本机设置与记录；已上传至 noban.ca 的作品需通过管理码或联系站点处理。\n\n" +
            "八、未成年人保护\n" +
            "如你是未满 14 周岁的未成年人，请在监护人陪同下阅读本协议并取得同意后使用。\n\n" +
            "九、更新与联系方式\n" +
            "本协议可能随功能变化更新并在应用内公布。如有疑问或权利主张，可通过官方 QQ 群或作者 QQ 3533212525 联系我们。";

    // ============================================================ 通用小组件
    private TextView pageTitle(String text) {
        TextView tv = new LTextView(this);
        tv.setText(text);
        tv.setTextColor(INK);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28);
        tv.setTypeface(sansBold());
        tv.setIncludeFontPadding(false);
        return tv;
    }

    private TextView pageSub(String text) {
        TextView tv = new LTextView(this);
        tv.setText(text);
        tv.setTextColor(SUB);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setLetterSpacing(0.03f);
        return tv;
    }

    private TextView filterChip(String text, boolean active, View.OnClickListener l) {
        TextView tv = new LTextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTypeface(active ? sansBold() : sansMedium());
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(dp(14), dp(7), dp(14), dp(7));
        if (active) {
            GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                    new int[]{accent, shade(accent, 0.80f)});
            g.setCornerRadius(dp(17));
            tv.setTextColor(Color.WHITE);
            tv.setBackground(pressableBg(g, 0x33FFFFFF));
        } else {
            tv.setTextColor(SUB);
            tv.setBackground(pressableBg(solidPill(dark ? 0x14FFFFFF : 0x0C000000, 17), dark ? 0x22FFFFFF : 0x18000000));
        }
        tv.setOnClickListener(l);
        return tv;
    }

    private TextView iconButton(String glyph, View.OnClickListener l) {
        TextView tv = new LTextView(this);
        tv.setText(glyph);
        tv.setTextColor(INK);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        tv.setTypeface(sansMedium());
        tv.setGravity(Gravity.CENTER);
        tv.setIncludeFontPadding(false);
        tv.setBackground(pressable(glassBg(22)));
        tv.setOnClickListener(l);
        return tv;
    }

    private View pageHeader(String title, String sub, View rightView) {
        if (isLandscapeUi()) {
            LinearLayout bar = new LinearLayout(this);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            bar.setPadding(dp(20), dp(10), dp(14), dp(8));
            View accentBar = new View(this);
            GradientDrawable ag = new GradientDrawable();
            ag.setColor(accent);
            ag.setCornerRadius(dp(3));
            accentBar.setBackground(ag);
            LinearLayout.LayoutParams al = new LinearLayout.LayoutParams(dp(4), dp(30));
            al.rightMargin = dp(12);
            bar.addView(accentBar, al);
            TextView tv = pageTitle(title);
            tv.setTextColor(INK);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
            tv.setTypeface(sansBlack());
            bar.addView(tv);
            TextView st = pageSub(sub);
            st.setTextColor(SUB);
            st.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            st.setMaxLines(1);
            st.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            slp.leftMargin = dp(12);
            bar.addView(st, slp);
            // 横屏专属页头也保留节日限定装饰（圣诞树 / 雪人 / 礼盒等）
            if (holidayAuto && activeHoliday != null) {
                HolidayPropsView lprops = new HolidayPropsView(this, activeHoliday.id, true, 1);
                lprops.setClickable(false);
                lprops.setFocusable(false);
                lprops.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(80), dp(40));
                dlp.rightMargin = dp(8);
                bar.addView(lprops, dlp);
            }
            if (rightView != null) { styleHeaderAction(rightView); bar.addView(rightView); }
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.leftMargin = dp(10); blp.rightMargin = dp(12); blp.topMargin = dp(2); blp.bottomMargin = dp(0);
            bar.setLayoutParams(blp);
            return bar;
        }
        FrameLayout box = new FrameLayout(this);
        box.setClipChildren(false);
        box.setClipToPadding(false);
        box.setBackground(pressableBg(heroBg(accent, shade(accent, dark ? 0.48f : 0.72f), 18), 0x22FFFFFF));

        if (holidayAuto && activeHoliday != null) {
            HolidayPropsView props = new HolidayPropsView(this, activeHoliday.id, true, 1);
            props.setClickable(false);
            props.setFocusable(false);
            props.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(50), Gravity.BOTTOM | Gravity.END);
            dlp.leftMargin = dp(4); dlp.rightMargin = dp(4); dlp.bottomMargin = dp(1);
            box.addView(props, dlp);
        }

        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.HORIZONTAL);
        wrap.setGravity(Gravity.CENTER_VERTICAL);
        wrap.setPadding(dp(16), dp(8), dp(10), dp(8));
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        TextView tv = pageTitle(title);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        tv.setTypeface(sansBlack());
        col.addView(tv);
        TextView st = pageSub(sub);
        st.setTextColor(0xD9FFFFFF);
        st.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        st.setMaxLines(1);
        st.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(1);
        col.addView(st, slp);
        wrap.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (rightView != null) { styleHeaderAction(rightView); wrap.addView(rightView); }
        FrameLayout.LayoutParams clp2 = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER_VERTICAL);
        box.addView(wrap, clp2);

        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wlp.leftMargin = dp(12); wlp.rightMargin = dp(12); wlp.topMargin = dp(6); wlp.bottomMargin = dp(6);
        box.setLayoutParams(wlp);
        return box;
    }

    /** 让装饰层叠在原控件上但不占布局高度，并允许摆件越出边界（树顶、礼盒等探出）。 */
    private View overlayWrap(View base, final View decor, final ViewGroup.LayoutParams outerLp) {
        FrameLayout box = new FrameLayout(this) {
            @Override protected void onMeasure(int wSpec, int hSpec) {
                int wMode = MeasureSpec.getMode(wSpec);
                int wSize = MeasureSpec.getSize(wSpec);
                int cw = (wMode == MeasureSpec.UNSPECIFIED)
                        ? MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
                        : MeasureSpec.makeMeasureSpec(wSize, MeasureSpec.EXACTLY);
                View b = getChildAt(0);
                b.measure(cw, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                int bw = b.getMeasuredWidth(), bh = b.getMeasuredHeight();
                for (int i = 1; i < getChildCount(); i++) {
                    getChildAt(i).measure(MeasureSpec.makeMeasureSpec(bw, MeasureSpec.EXACTLY),
                            MeasureSpec.makeMeasureSpec(bh, MeasureSpec.EXACTLY));
                }
                int tw = (wMode == MeasureSpec.UNSPECIFIED) ? bw : wSize;
                setMeasuredDimension(tw, bh);
            }
            @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
                View baseView = getChildAt(0);
                int bw = baseView.getMeasuredWidth(), bh = baseView.getMeasuredHeight();
                baseView.layout(0, 0, bw, bh);
                for (int i = 1; i < getChildCount(); i++) getChildAt(i).layout(0, 0, bw, bh);
            }
        };
        box.setClipChildren(false);
        box.setClipToPadding(false);
        if (outerLp != null) box.setLayoutParams(outerLp);
        base.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        box.addView(base);
        if (decor != null) {
            box.addView(decor, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        return box;
    }

    private TextView glassChip(String text, boolean active, View.OnClickListener l) {
        TextView tv = new LTextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        tv.setTypeface(active ? sansBold() : sansMedium());
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(dp(16), dp(8), dp(16), dp(8));
        if (active) {
            GradientDrawable g = new GradientDrawable();
            g.setColor(withAlpha(accent, dark ? 0x38 : 0x22));
            g.setCornerRadius(dp(18));
            g.setStroke(dp(1.0f), withAlpha(accent, 0x88));
            tv.setTextColor(accent);
            tv.setBackground(pressable(g));
        } else {
            tv.setTextColor(TXT_MUTED);
            tv.setBackground(pressable(glassBg(18)));
        }
        tv.setOnClickListener(l);
        return tv;
    }

    private TextView labelSmall(String text) {
        TextView tv = new LTextView(this);
        tv.setText(text);
        tv.setTextColor(TXT_MUTED);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTypeface(sansBold());
        return tv;
    }

    private EditText glassInput(String hint) {
        EditText et = new LEditText(this);
        et.setHint(Lang.tr(this, hint));
        et.setHintTextColor(TXT_HINT);
        et.setTextColor(INK);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        et.setBackground(glassBg(14));
        et.setPadding(dp(14), dp(11), dp(14), dp(11));
        et.setSingleLine(true);
        return et;
    }

    private View spacer(int h) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(h)));
        return v;
    }

    // ============================================================ 首页：玩家晒城市 + 热门模组
    private void buildHomePage() {
        pageHome = new ScrollView(this);
        pageHome.setVerticalScrollBarEnabled(false);
        pageHome.setClipToPadding(false);
        pageHome.setClipChildren(false);
        homeList = new LinearLayout(this);
        homeList.setOrientation(LinearLayout.VERTICAL);
        homeList.setClipChildren(false);
        homeList.setClipToPadding(false);
        homeList.setPadding(0, 0, 0, pageBottomPad(112));
        pageHome.addView(homeList, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        TextView refresh = glassChip("刷新", false, new View.OnClickListener() {
            @Override public void onClick(View v) { loadHome(true); }
        });
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.leftMargin = dp(8);
        actions.addView(refresh, rlp);
        if (isLandscapeUi()) {
            // 横屏专属首页：标题、搜索、刷新横向排布，内容区更宽更高
            LinearLayout topRow = new LinearLayout(this);
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);
            topRow.setPadding(dp(22), dp(10), dp(16), dp(4));
            LinearLayout brand = new LinearLayout(this);
            brand.setOrientation(LinearLayout.VERTICAL);
            TextView bt = pageTitle("大都会");
            bt.setTextColor(INK); bt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24); bt.setTypeface(sansBlack());
            brand.addView(bt);
            TextView bs = pageSub("METROPOLIS · 玩家社区");
            bs.setTextColor(SUB); bs.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            brand.addView(bs);
            topRow.addView(brand);
            View search = makeHomeSearchBar();
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            slp.leftMargin = dp(20);
            topRow.addView(search, slp);
            TextView refreshTop = glassChip("刷新", false, new View.OnClickListener() {
                @Override public void onClick(View v) { loadHome(true); }
            });
            LinearLayout.LayoutParams rlp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp2.leftMargin = dp(10);
            topRow.addView(refreshTop, rlp2);
            homeList.addView(topRow);
            homeList.addView(makeAppNoticeBar());
            if (holidayAuto && activeHoliday != null) homeList.addView(makeHolidayMusicBar());
        } else {
            LinearLayout homeTop = new LinearLayout(this);
            homeTop.setOrientation(LinearLayout.VERTICAL);
            homeTop.addView(pageHeader("大都会", "METROPOLIS · 玩家社区", actions));
            homeTop.addView(makeHomeSearchBar());
            homeTop.addView(makeAppNoticeBar());
            if (holidayAuto && activeHoliday != null) {
                homeTop.addView(makeHolidayMusicBar());
            }
            homeList.addView(homeTop);
        }
        loadHome(false);
    }

    /** 首页快捷搜索条：回车或点按钮直达工坊搜索结果。 */
    private View makeHomeSearchBar() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(4), dp(16), dp(8));
        final EditText et = glassInput("搜索作品、作者、建筑或道路");
        et.setSingleLine(true);
        et.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        et.setInputType(InputType.TYPE_CLASS_TEXT);
        row.addView(et, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView go = new LTextView(this);
        go.setText("搜索");
        go.setTextColor(Color.WHITE);
        go.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        go.setTypeface(sansBold());
        go.setGravity(Gravity.CENTER);
        go.setPadding(dp(16), dp(11), dp(16), dp(11));
        go.setBackground(pressable(accentPill(16)));
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        glp.leftMargin = dp(8);
        row.addView(go, glp);
        Runnable doSearch = new Runnable() {
            @Override public void run() {
                String q = et.getText().toString().trim();
                if (q.isEmpty()) { toast("请输入作品名、作者或类型"); return; }
                wsQuery = q;
                saveSearchHistory(q);
                showTab("workshop");
                if (wsSearch != null) wsSearch.setText(q);
                wsFavOnly = false;
                renderWsChips();
                loadWorkshop(1);
            }
        };
        go.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { doSearch.run(); } });
        et.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override public boolean onEditorAction(TextView v, int actionId, android.view.KeyEvent event) {
                doSearch.run();
                return true;
            }
        });
        return row;
    }

    /** 首页顶部「本应用提示」条：非官方、免费、无后台、防诈骗，点击查看免责声明。 */
    private View makeAppNoticeBar() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(8), dp(14), dp(8));
        card.setBackground(pressable(glassBg(14)));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.leftMargin = dp(18); clp.rightMargin = dp(18); clp.topMargin = dp(2); clp.bottomMargin = dp(4);
        card.setLayoutParams(clp);
        TextView t = new LTextView(this);
        t.setText("本应用提示");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f); t.setTypeface(sansBold());
        card.addView(t);
        TextView b = new LTextView(this);
        b.setText("都会工坊是第三方非官方工具，免费、无后台服务器、无账号。谨防任何索要账号密码、验证码、管理码或要求转账的冒充诈骗；使用风险自担。点击查看免责声明 ›");
        b.setTextColor(SUB); b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        b.setMaxLines(1); b.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(3);
        card.addView(b, blp);
        card.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { showDisclaimerDialog(); } });
        return card;
    }

    private void loadHome(final boolean force) {
        if (homeLoaded && !force) return;
        homeLoaded = true;
        homeList.removeViews(1, Math.max(0, homeList.getChildCount() - 1));
        LinearLayout loading = new LinearLayout(this);
        loading.setGravity(Gravity.CENTER);
        loading.setPadding(0, dp(40), 0, dp(20));
        loading.addView(new LoadingView(this, accent), new LinearLayout.LayoutParams(dp(30), dp(30)));
        homeList.addView(loading);

        final List<Parsers.CityCard>[] citiesRef = new List[]{null};
        final List<Parsers.WsCard>[] hotRef = new List[]{null};
        runBg(new Runnable() {
            @Override public void run() {
                try {
                    String h1 = Net.getText(Net.BASE + "/cities?sort=hot");
                    citiesRef[0] = Parsers.parseCities(h1);
                } catch (Exception ignored) { }
                try {
                    String h2 = Net.getText(Net.BASE + "/workshop?tab=asset&sort=hot");
                    hotRef[0] = Parsers.parseWorkshop(h2);
                } catch (Exception ignored) { }
            }
        }, new Runnable() {
            @Override public void run() {
                renderHome(citiesRef[0], hotRef[0]);
            }
        }, new Runnable() {
            @Override public void run() {
                if (homeList.getChildCount() > 1) homeList.removeViews(1, homeList.getChildCount() - 1);
                homeLoaded = false;
                TextView err = new LTextView(MainActivity.this);
                err.setText("网络不可用，点击重试");
                err.setTextColor(accent);
                err.setPadding(dp(24), dp(40), dp(24), dp(20));
                err.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { loadHome(true); } });
                homeList.addView(err);
            }
        });
    }

    private void renderHome(List<Parsers.CityCard> cities, List<Parsers.WsCard> hot) {
        if (homeList.getChildCount() > 1) homeList.removeViews(1, homeList.getChildCount() - 1);
        homeList.addView(makeHomeQuickPanel());

        // ---- 玩家晒城市
        LinearLayout sec1 = new LinearLayout(this);
        sec1.setOrientation(LinearLayout.HORIZONTAL);
        sec1.setGravity(Gravity.CENTER_VERTICAL);
        sec1.setPadding(dp(24), dp(10), dp(22), dp(10));
        TextView t1 = new LTextView(this);
        t1.setText("玩家晒城市");
        t1.setTextColor(INK); t1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17.5f); t1.setTypeface(sansBold());
        sec1.addView(t1, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView more = new LTextView(this);
        more.setText(cities == null ? "" : "共 " + cities.size() + " 个");
        more.setTextColor(SUB); more.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        sec1.addView(more);
        homeList.addView(sec1);

        if (cities == null || cities.isEmpty()) {
            TextView empty = new LTextView(this);
            empty.setText("暂时没有玩家城市");
            empty.setTextColor(SUB); empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            empty.setPadding(dp(24), dp(6), dp(24), dp(14));
            homeList.addView(empty);
        } else {
            HorizontalScrollView hs = new HorizontalScrollView(this);
            hs.setHorizontalScrollBarEnabled(false);
            hs.setClipToPadding(false);
            hs.setPadding(dp(18), dp(2), dp(18), dp(8));
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            int n = Math.min(layoutPreset == 2 ? 4 : 8, cities.size());
            int cw = layoutPreset == 1 ? 184 : (layoutPreset == 2 ? 280 : 232);
            for (int i = 0; i < n; i++) {
                View card = makeCityCard(cities.get(i), true);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(cw), ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.rightMargin = dp(12);
                row.addView(card, lp);
            }
            hs.addView(row, new HorizontalScrollView.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            homeList.addView(hs);
        }

        // ---- 热门模组 / 资产
        LinearLayout sec2 = new LinearLayout(this);
        sec2.setOrientation(LinearLayout.HORIZONTAL);
        sec2.setGravity(Gravity.CENTER_VERTICAL);
        sec2.setPadding(dp(24), dp(18), dp(22), dp(10));
        TextView t2 = new LTextView(this);
        t2.setText("热门模组 · 资产");
        t2.setTextColor(INK); t2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17.5f); t2.setTypeface(sansBold());
        sec2.addView(t2, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView all = new LTextView(this);
        all.setText("进入工坊 ›");
        all.setTextColor(accent); all.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f); all.setTypeface(sansBold());
        all.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { showTab("workshop"); } });
        sec2.addView(all);
        homeList.addView(sec2);

        if (hot == null || hot.isEmpty()) {
            TextView empty = new LTextView(this);
            empty.setText("暂时没有热门作品");
            empty.setTextColor(SUB); empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            empty.setPadding(dp(24), dp(6), dp(24), dp(14));
            homeList.addView(empty);
        } else {
            LinearLayout grid = new LinearLayout(this);
            grid.setOrientation(LinearLayout.VERTICAL);
            grid.setPadding(dp(14), 0, dp(14), 0);
            if (layoutPreset == 2) {
                int n2 = Math.min(5, hot.size());
                for (int i = 0; i < n2; i++) {
                    View card = makeWsRowCard(hot.get(i));
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    lp.topMargin = dp(10);
                    grid.addView(card, lp);
                }
                homeList.addView(grid);
                return;
            }
            if (layoutPreset == 1) {
                int n1 = Math.min(9, hot.size());
                for (int i = 0; i < n1; i += 3) {
                    LinearLayout row = new LinearLayout(this);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    rlp.topMargin = dp(8);
                    for (int j = 0; j < 3; j++) {
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                        if (j == 0) lp.rightMargin = dp(4); else if (j == 2) lp.leftMargin = dp(4); else { lp.leftMargin = dp(4); lp.rightMargin = dp(4); }
                        if (i + j < n1) row.addView(makeWsCardCompact(hot.get(i + j)), lp);
                        else row.addView(new View(this), lp);
                    }
                    grid.addView(row, rlp);
                }
                homeList.addView(grid);
                return;
            }
            int n = Math.min(6, hot.size());
            for (int i = 0; i < n; i += 2) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlp.topMargin = dp(10);
                for (int j = 0; j < 2; j++) {
                    if (i + j < n) {
                        View card = makeWsCard(hot.get(i + j));
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                        if (j == 0) lp.rightMargin = dp(6); else lp.leftMargin = dp(6);
                        row.addView(card, lp);
                    } else {
                        View blank = new View(this);
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, 1, 1f);
                        if (j == 0) lp.rightMargin = dp(6); else lp.leftMargin = dp(6);
                        row.addView(blank, lp);
                    }
                }
                grid.addView(row, rlp);
            }
            homeList.addView(grid);
        }
    }

    /** 首页快捷面板：主题色渐变主卡 + 白底主按钮 + 半透明快捷入口。 */
    private View makeHomeQuickPanel() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(12));
        card.setBackground(pressableBg(heroBg(accent, shade(accent, dark ? 0.46f : 0.70f), 24), 0x22FFFFFF));
        card.setClipToOutline(true);
        card.setElevation(dp(2));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.leftMargin = dp(16); clp.rightMargin = dp(16); clp.topMargin = dp(8); clp.bottomMargin = dp(2);
        card.setLayoutParams(clp);

        TextView eyebrow = new LTextView(this);
        eyebrow.setText("都会工坊 · 官方下载");
        eyebrow.setTextColor(0xBFFFFFFF);
        eyebrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        eyebrow.setTypeface(sansMedium());
        eyebrow.setLetterSpacing(0.06f);
        card.addView(eyebrow);

        TextView dl = new LTextView(this);
        dl.setText("下载大都会最新版  v" + latestVersion);
        quickDlBtn = dl;
        dl.setTextColor(Color.WHITE);
        dl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        dl.setTypeface(sansBlack());
        dl.setIncludeFontPadding(false);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = dp(7);
        card.addView(dl, dlp);

        TextView sub = new LTextView(this);
        sub.setText("安卓安装包 · 安装完成后自动清理安装包");
        sub.setTextColor(0xBFFFFFFF);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(4); slp.bottomMargin = dp(12);
        card.addView(sub, slp);

        TextView go = new LTextView(this);
        go.setText("立即下载安装包  ↓");
        go.setTextColor(accent);
        go.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        go.setTypeface(sansBold());
        go.setGravity(Gravity.CENTER);
        go.setPadding(0, dp(13), 0, dp(13));
        GradientDrawable wg = new GradientDrawable();
        wg.setColor(Color.WHITE);
        wg.setCornerRadius(dp(18));
        go.setBackground(pressableBg(wg, withAlpha(accent, 0x33)));
        go.setElevation(dp(1));
        go.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { downloadGame(); } });
        card.addView(go, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(10);
        addQuickLink(row, "检查游戏更新", new View.OnClickListener() {
            @Override public void onClick(View v) { checkUpdate(); }
        });
        addQuickLink(row, "查看公告", new View.OnClickListener() {
            @Override public void onClick(View v) { showAnnouncement(); }
        });
        card.addView(row, rlp);
        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r2lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r2lp.topMargin = dp(8);
        addQuickLink(row2, "官方 QQ 群", new View.OnClickListener() {
            @Override public void onClick(View v) { openQqDialog(); }
        });
        addQuickLink(row2, "检查软件更新", new View.OnClickListener() {
            @Override public void onClick(View v) { checkAppUpdate(false); }
        });
        card.addView(row2, r2lp);
        View cardDecor = null;
        if (holidayAuto && activeHoliday != null) {
            HolidayPropsView props = new HolidayPropsView(this, activeHoliday.id, true, 2);
            props.setClickable(false);
            props.setFocusable(false);
            props.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            cardDecor = props;
        }
        return overlayWrap(card, cardDecor, clp);
    }

    private void addQuickLink(LinearLayout row, String label, View.OnClickListener l) {
        TextView tv = new LTextView(this);
        tv.setText(label);
        tv.setTextColor(0xF2FFFFFF);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTypeface(sansMedium());
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(dp(6), dp(9), dp(6), dp(9));
        tv.setBackground(pressableBg(solidPill(0x26FFFFFF, 14), 0x33FFFFFF));
        tv.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = dp(3); lp.rightMargin = dp(3);
        row.addView(tv, lp);
    }

    private void downloadGame() { downloadRelease(latestVersion); }

    /** 读取手机里已安装的《大都会》版本号；未安装返回空串。 */
    private String getInstalledGameVersion() {
        try {
            android.content.pm.PackageInfo pi = getPackageManager().getPackageInfo(AutoImporter.GAME_PKG, 0);
            return pi.versionName == null ? "" : pi.versionName.trim();
        } catch (Exception e) {
            return "";
        }
    }

    private static String normVer(String v) {
        if (v == null) return "";
        v = v.trim();
        if (v.startsWith("v") || v.startsWith("V")) v = v.substring(1);
        return v;
    }

    private static int[] verNums(String v) {
        String[] p = normVer(v).split("[^0-9]+");
        java.util.List<Integer> list = new java.util.ArrayList<Integer>();
        for (String x : p) { if (!x.isEmpty()) { try { list.add(Integer.parseInt(x)); } catch (Exception ignored) { } } }
        int[] a = new int[Math.max(3, list.size())];
        for (int i = 0; i < list.size(); i++) a[i] = list.get(i);
        return a;
    }

    private static int compareVer(String a, String b) {
        int[] x = verNums(a), y = verNums(b);
        for (int i = 0; i < Math.min(x.length, y.length); i++) {
            if (x[i] != y[i]) return x[i] < y[i] ? -1 : 1;
        }
        return 0;
    }

    private void downloadRelease(final String ver) {
        ensureInstallConsent("大都会 METROPOLIS " + ver + ".apk（游戏安装包）", new Runnable() {
            @Override public void run() { downloadReleaseGranted(ver); }
        });
    }

    private void downloadReleaseGranted(String ver) {
        try {
            DownloadManager.Request req = new DownloadManager.Request(Uri.parse(Net.BASE + "/download/" + ver + "?mirror=origin"));
            req.setTitle("大都会 METROPOLIS " + ver + ".apk");
            req.setDescription("大都会游戏安装包 v" + ver);
            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            String fname = "metropolis_" + ver + ".apk";
            req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fname);
            DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
            if (dm != null) {
                long dlId = dm.enqueue(req);
                File gfile = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fname);
                prefs.edit().putLong("gameDlId", dlId).putString("gameApkPath", gfile.getAbsolutePath()).apply();
                toast("开始下载大都会 v" + ver + "，安装完成后安装包会自动删除");
            }
        } catch (Exception e) {
            toast("下载失败，请稍后重试");
        }
    }

    /** 检查更新前先取得用户授权：会读取已安装《大都会》的包名与版本号，并联网比对官网版本。 */
    private void ensureUpdateConsent(final String what, final Runnable onGranted) {
        if (prefs.getInt("update_consent", 0) == 1) { onGranted.run(); return; }
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(16));
        box.setBackground(glassBg(18));
        TextView t = new LTextView(this);
        t.setText("检查更新授权");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19); t.setTypeface(sansBlack());
        box.addView(t);
        TextView d = new LTextView(this);
        d.setText("「" + what + "」需要：\n\n"
                + "· 读取手机里已安装的《大都会》版本号（仅查询包名 com.metropolisdev.metropolis 的版本名称，不读取游戏数据或其他应用信息）；\n"
                + "· 联网访问 noban.ca 获取官网最新版本，或读取软件更新清单进行对比。\n\n"
                + "系统层面说明：Android 标准系统对「按指定包名查询版本」不要求额外权限，不会弹出系统授权窗口；若你的手机系统（部分国产 ROM）限制了读取已安装应用，检查时会提示前往系统设置允许。\n\n"
                + "本应用没有后台服务器，不会上传你的任何数据；对比只在本机进行。授权后可在「设置 → 授权管理」随时撤回。");
        d.setTextColor(TXT_BODY); d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        d.setLineSpacing(dp(4), 1.05f);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = dp(10);
        box.addView(d, dlp);
        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(16);
        TextView deny = new LTextView(this);
        deny.setText("不同意");
        deny.setTextColor(TXT_MUTED); deny.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f); deny.setTypeface(sansMedium());
        deny.setGravity(Gravity.CENTER); deny.setPadding(dp(10), dp(13), dp(10), dp(13));
        deny.setBackground(pressable(glassBg(16)));
        btns.addView(deny, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView allow = new LTextView(this);
        allow.setText("同意并检查");
        allow.setTextColor(Color.WHITE); allow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f); allow.setTypeface(sansBold());
        allow.setGravity(Gravity.CENTER); allow.setPadding(dp(10), dp(13), dp(10), dp(13));
        allow.setBackground(pressable(accentPill(16)));
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        alp.leftMargin = dp(10);
        btns.addView(allow, alp);
        box.addView(btns, blp);
        allow.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                prefs.edit().putInt("update_consent", 1).putLong("update_consent_at", System.currentTimeMillis()).apply();
                dlg.dismiss();
                onGranted.run();
            }
        });
        deny.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); toast("未授权检查更新"); }
        });
        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
            w2.setAttributes(lp);
        }
    }

    private void showUpdateConsentSettings() {
        final int st = prefs.getInt("update_consent", 0);
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(16));
        box.setBackground(glassBg(18));
        TextView t = new LTextView(this);
        t.setText("检查更新授权");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19); t.setTypeface(sansBlack());
        box.addView(t);
        String installed = getInstalledGameVersion();
        TextView d = new LTextView(this);
        String sysState;
        try { getPackageManager().getPackageInfo(AutoImporter.GAME_PKG, 0); sysState = "可正常读取"; }
        catch (android.content.pm.PackageManager.NameNotFoundException e) { sysState = "未检测到游戏（或系统限制读取已安装应用）"; }
        catch (Exception e) { sysState = "系统限制，可能需在应用设置中允许读取已安装应用"; }
        d.setText("当前状态：" + (st == 1 ? "已允许" : "未允许") + "\n"
                + "系统读取权限：" + sysState + "\n"
                + "本机《大都会》版本：" + (installed.isEmpty() ? "未检测到安装" : "v" + installed) + "\n"
                + "官网最新版本：v" + latestVersion + "\n\n"
                + "授权后，本应用只读取已安装游戏的版本号并与官网版本对比，用于提醒你更新；同时允许启动时的静默更新检查。不会读取游戏存档、账号或其他应用数据，也不会向任何服务器上传信息。");
        d.setTextColor(TXT_BODY); d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        d.setLineSpacing(dp(4), 1.05f);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = dp(10);
        box.addView(d, dlp);
        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(16);
        TextView main = new LTextView(this);
        main.setText(st == 1 ? "撤回授权" : "允许检查更新");
        main.setTextColor(st == 1 ? RED : Color.WHITE); main.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f); main.setTypeface(sansBold());
        main.setGravity(Gravity.CENTER); main.setPadding(dp(10), dp(13), dp(10), dp(13));
        if (st == 1) main.setBackground(pressable(glassBg(16))); else main.setBackground(pressable(accentPill(16)));
        btns.addView(main, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView close = new LTextView(this);
        close.setText("关闭");
        close.setTextColor(TXT_MUTED); close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f); close.setTypeface(sansMedium());
        close.setGravity(Gravity.CENTER); close.setPadding(dp(10), dp(13), dp(10), dp(13));
        close.setBackground(pressable(glassBg(16)));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        clp.leftMargin = dp(10);
        btns.addView(close, clp);
        box.addView(btns, blp);
        main.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (st == 1) { prefs.edit().putInt("update_consent", 0).apply(); toast("已撤回检查更新授权"); }
                else { prefs.edit().putInt("update_consent", 1).putLong("update_consent_at", System.currentTimeMillis()).apply(); toast("已允许检查更新"); }
                dlg.dismiss();
            }
        });
        close.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } });
        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
            w2.setAttributes(lp);
        }
    }

    private void checkUpdate() {
        ensureUpdateConsent("检查游戏更新", new Runnable() { @Override public void run() { checkUpdateGranted(); } });
    }

    private void checkUpdateGranted() {
        toast("正在检查更新…");
        final Parsers.Release[] relRef = new Parsers.Release[1];
        runBg(new Runnable() {
            @Override public void run() {
                try {
                    java.util.List<Parsers.Release> list = Parsers.parseReleases(Net.getText(Net.BASE + "/versions"));
                    if (list.isEmpty()) throw new RuntimeException("empty");
                    relRef[0] = list.get(0);
                } catch (Exception e) {
                    throw new RuntimeException(e.getMessage());
                }
            }
        }, new Runnable() {
            @Override public void run() {
                Parsers.Release r = relRef[0];
                if (r == null) return;
                latestVersion = r.version; latestDate = r.date; latestSize = r.size;
                prefs.edit().putString("latestVersion", latestVersion).apply();
                if (quickDlBtn != null) quickDlBtn.setText("下载大都会最新版  ·  v" + latestVersion);
                String installed = getInstalledGameVersion();
                StringBuilder body = new StringBuilder();
                if (!installed.isEmpty()) body.append("当前已安装：v").append(installed).append("\n");
                body.append("官网最新版本：v").append(latestVersion).append("\n");
                if (!latestDate.isEmpty()) body.append("发布时间：").append(latestDate).append("\n");
                if (!latestSize.isEmpty()) body.append("安装包大小：").append(latestSize).append("\n");
                if (!installed.isEmpty() && compareVer(installed, latestVersion) >= 0) {
                    body.append("\n你已经是最新版本，无需更新。");
                    showSimpleDialog("已是最新版本", body.toString(), null, null);
                } else {
                    if (installed.isEmpty()) {
                        body.append("\n未检测到已安装的《大都会》：可能尚未安装，或手机系统限制了读取已安装应用。\n若已安装却被提示未检测到，请点「应用设置」，在系统权限中允许「读取已安装应用 / 应用列表」后重试；也可以直接下载最新版覆盖安装。");
                        body.append("\n需要旧版本可在「信息 → 历史版本」中下载。");
                        showInstalledNotFoundDialog(body.toString(), latestVersion);
                        return;
                    }
                    else body.append("\n有新版本可用，点击下方按钮下载更新；直接覆盖安装即可，存档不受影响。");
                    body.append("\n需要旧版本可在「信息 → 历史版本」中下载。");
                    showSimpleDialog("发现新版本", body.toString(), "立即下载 v" + latestVersion, new Runnable() {
                        @Override public void run() { downloadGame(); }
                    });
                }
            }
        }, new Runnable() {
            @Override public void run() { toast("检查更新失败，请检查网络后重试"); }
        });
    }

    private void copyText(String label, String value) {
        try {
            android.content.ClipboardManager cm = (android.content.ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(android.content.ClipData.newPlainText(label, value));
            toast("已复制" + (label.isEmpty() ? "" : "：" + label) + "  " + value);
        } catch (Exception e) {
            toast("复制失败");
        }
    }

    private String parseDevlog(String html) {
        StringBuilder sb = new StringBuilder();
        java.util.regex.Matcher sec = java.util.regex.Pattern.compile("(?s)<section class=\"panel devlog\"[^>]*>(.*?)</section>").matcher(html);
        int n = 0;
        while (sec.find() && n < 2) {
            String b = sec.group(1);
            java.util.regex.Matcher hm = java.util.regex.Pattern.compile("(?s)<h2[^>]*>(.*?)</h2>").matcher(b);
            String title = hm.find() ? android.text.Html.fromHtml(hm.group(1), android.text.Html.FROM_HTML_MODE_LEGACY).toString().replaceAll("\\s+", " ").trim() : "";
            java.util.regex.Matcher nm = java.util.regex.Pattern.compile("(?s)<div class=\"notes\"[^>]*>(.*?)</div>").matcher(b);
            String notes = nm.find() ? android.text.Html.fromHtml(nm.group(1), android.text.Html.FROM_HTML_MODE_LEGACY).toString().replaceAll("[ \\t]+", " ").replaceAll("\\n\\s*\\n+", "\n").trim() : "";
            if (notes.length() > 900) notes = notes.substring(0, 900) + "…";
            if (sb.length() > 0) sb.append("\n\n────────────\n\n");
            sb.append("▍").append(title).append("\n\n").append(notes);
            n++;
        }
        return sb.length() == 0 ? "暂时没有公告。" : sb.toString();
    }

    private void showAnnouncement() {
        runBg(new Runnable() {
            @Override public void run() {
                try {
                    final java.util.List<Object[]> secs = parseDevlogRich(Net.getText(Net.BASE + "/devlog"));
                    ui.post(new Runnable() { @Override public void run() { openAnnouncementDialog(secs); } });
                } catch (IOException e) {
                    throw new RuntimeException(e.getMessage());
                }
            }
        }, null, new Runnable() {
            @Override public void run() { toast("公告加载失败，请检查网络"); }
        });
    }

    /** 解析开发日志：每节 = { title, List<Object[]{type,text}> }，type 0 段落 / 1 小标题 / 2 列表 / 3 图片。 */
    private java.util.List<Object[]> parseDevlogRich(String html) {
        java.util.List<Object[]> secs = new java.util.ArrayList<Object[]>();
        java.util.regex.Matcher sec = java.util.regex.Pattern.compile("(?s)<section class=\"panel devlog\"[^>]*>(.*?)</section>").matcher(html);
        int n = 0;
        while (sec.find() && n < 3) {
            String bd = sec.group(1);
            java.util.regex.Matcher hm = java.util.regex.Pattern.compile("(?s)<h2[^>]*>(.*?)</h2>").matcher(bd);
            String title = hm.find() ? android.text.Html.fromHtml(hm.group(1), android.text.Html.FROM_HTML_MODE_LEGACY).toString().replaceAll("\\s+", " ").trim() : "";
            java.util.regex.Matcher nm = java.util.regex.Pattern.compile("(?s)<div class=\"notes\"[^>]*>(.*?)</div>").matcher(bd);
            String notes = nm.find() ? nm.group(1) : "";
            java.util.List<Object[]> blocks = new java.util.ArrayList<Object[]>();
            java.util.regex.Matcher tk = java.util.regex.Pattern.compile("(?s)<img[^>]+src=[\"']([^\"']+)[\"'][^>]*>|<li[^>]*>(.*?)</li>|<p[^>]*>(.*?)</p>").matcher(notes);
            while (tk.find()) {
                if (tk.group(1) != null) {
                    blocks.add(new Object[]{3, absUrl(tk.group(1))});
                } else if (tk.group(2) != null) {
                    String t = cleanHtml(tk.group(2));
                    if (!t.isEmpty()) blocks.add(new Object[]{2, t});
                } else if (tk.group(3) != null) {
                    String raw = tk.group(3);
                    if (raw.contains("<img")) {
                        java.util.regex.Matcher im = java.util.regex.Pattern.compile("<img[^>]+src=[\"']([^\"']+)[\"']").matcher(raw);
                        while (im.find()) blocks.add(new Object[]{3, absUrl(im.group(1))});
                        String rest = cleanHtml(raw);
                        if (!rest.isEmpty()) blocks.add(new Object[]{0, rest});
                        continue;
                    }
                    String t = cleanHtml(raw);
                    if (t.isEmpty()) continue;
                    boolean headingOnly = raw.trim().matches("(?s)<strong[^>]*>.*?</strong>");
                    blocks.add(new Object[]{headingOnly ? 1 : 0, t});
                }
            }
            secs.add(new Object[]{title, blocks});
            n++;
        }
        return secs;
    }

    private static String cleanHtml(String h) {
        String t = android.text.Html.fromHtml(h, android.text.Html.FROM_HTML_MODE_LEGACY).toString();
        return t.replace('\u00a0', ' ').replaceAll("[ \\t]+", " ").replaceAll("\\n\\s*\\n+", "\n").trim();
    }

    private static String absUrl(String u) {
        if (u == null) return "";
        u = u.trim();
        if (u.startsWith("http://") || u.startsWith("https://")) return u;
        if (u.startsWith("//")) return "https:" + u;
        if (u.startsWith("/")) return Net.BASE + u;
        return Net.BASE + "/" + u;
    }

    private void openAnnouncementDialog(final java.util.List<Object[]> secs) {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(16), dp(16), dp(12));
        box.setBackground(glassBg(18));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView titleV = new LTextView(this);
        titleV.setText("游戏更新公告");
        titleV.setTextColor(INK); titleV.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19.5f); titleV.setTypeface(sansBlack());
        top.addView(titleV, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(glassChip("刷新", false, new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); showAnnouncement(); }
        }));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.leftMargin = dp(6);
        top.addView(glassChip("关闭", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } }), clp);
        box.addView(top);

        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(2), dp(6), dp(2), dp(10));
        sv.addView(content, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        slp.topMargin = dp(6);
        box.addView(sv, slp);

        if (secs == null || secs.isEmpty()) {
            TextView empty = new LTextView(this);
            empty.setText("暂时没有公告。");
            empty.setTextColor(SUB); empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            empty.setPadding(dp(8), dp(30), dp(8), dp(30));
            content.addView(empty);
        } else {
            for (int si = 0; si < secs.size(); si++) {
                Object[] sec = secs.get(si);
                String stitle = (String) sec[0];
                @SuppressWarnings("unchecked") java.util.List<Object[]> blocks = (java.util.List<Object[]>) sec[1];
                if (si > 0) {
                    View div = new View(this);
                    div.setBackgroundColor(dark ? 0x1FFFFFFF : 0x14000000);
                    LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
                    dlp.topMargin = dp(18); dlp.bottomMargin = dp(14);
                    content.addView(div, dlp);
                }
                TextView ht = new LTextView(this);
                ht.setText(stitle);
                ht.setTextColor(INK); ht.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f); ht.setTypeface(sansBold());
                ht.setLineSpacing(dp(3), 1.05f);
                LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                hlp.bottomMargin = dp(8);
                content.addView(ht, hlp);
                for (int bi = 0; bi < blocks.size(); bi++) {
                    Object[] bk = blocks.get(bi);
                    int tp = (Integer) bk[0];
                    String val = (String) bk[1];
                    if (tp == 3) {
                        final ImageView iv = new ImageView(this);
                        iv.setAdjustViewBounds(true);
                        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                        iv.setBackgroundColor(dark ? 0xFF1B1F27 : 0xFFEDEFF2);
                        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        ilp.topMargin = dp(4); ilp.bottomMargin = dp(10);
                        content.addView(iv, ilp);
                        final int pos = bi;
                        ImageLoader.get(this).load(val, iv, new Runnable() {
                            @Override public void run() {
                                // 加载失败：换成可点击重试的文字占位
                                iv.setVisibility(View.GONE);
                            }
                        });
                    } else if (tp == 1) {
                        TextView st = new LTextView(this);
                        st.setText(val);
                        st.setTextColor(INK); st.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f); st.setTypeface(sansBold());
                        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        plp.topMargin = dp(10); plp.bottomMargin = dp(4);
                        content.addView(st, plp);
                    } else {
                        TextView pt = new LTextView(this);
                        pt.setText(tp == 2 ? "· " + val : val);
                        pt.setTextColor(TXT_BODY); pt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                        pt.setLineSpacing(dp(4), 1.05f);
                        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        if (tp == 2) plp.leftMargin = dp(4);
                        plp.bottomMargin = dp(6);
                        content.addView(pt, plp);
                    }
                }
            }
        }

        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.94f);
            lp.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.82f);
            w2.setAttributes(lp);
        }
    }

    private void showSimpleDialog(String title, String body, String primary, final Runnable onPrimary) {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(22), dp(22), dp(18));
        box.setBackground(glassBg(18));
        TextView t = new LTextView(this);
        t.setText(title);
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20); t.setTypeface(sansBlack());
        box.addView(t);
        TextView d = new LTextView(this);
        d.setText(body);
        d.setTextColor(TXT_BODY); d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        d.setLineSpacing(dp(4), 1.02f);
        ScrollView bodyScroll = new ScrollView(this);
        bodyScroll.setVerticalScrollBarEnabled(true);
        bodyScroll.setScrollbarFadingEnabled(false);
        bodyScroll.addView(d, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = dp(10);
        String bodyStr = body == null ? "" : body;
        if (bodyStr.length() > 220 || bodyStr.split("\n").length > 10) {
            dlp.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.52f);
        }
        box.addView(bodyScroll, dlp);
        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(12);
        TextView close = glassChip("关闭", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } });
        close.setGravity(Gravity.CENTER);
        close.setPadding(dp(14), dp(11), dp(14), dp(11));
        btns.addView(close, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (primary != null) {
            TextView ok = new LTextView(this);
            ok.setText(primary);
            ok.setTextColor(Color.WHITE);
            ok.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
            ok.setTypeface(sansBold());
            ok.setGravity(Gravity.CENTER);
            ok.setPadding(dp(14), dp(11), dp(14), dp(11));
            ok.setBackground(pressable(accentPill(20)));
            LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            olp.leftMargin = dp(10);
            ok.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { dlg.dismiss(); if (onPrimary != null) onPrimary.run(); }
            });
            btns.addView(ok, olp);
        }
        box.addView(btns, blp);
        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.86f);
            w2.setAttributes(lp);
        }
    }

    /** 软件更新弹窗：立即更新 / 稍后更新 / 跳过此版本。 */
    private void showAppUpdateDialog(final String ver, final String notes, final String apkUrl) {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(22), dp(22), dp(18));
        box.setBackground(glassBg(20));

        TextView t = new LTextView(this);
        t.setText("发现软件新版本");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21); t.setTypeface(sansBlack());
        box.addView(t);

        TextView verTv = new LTextView(this);
        verTv.setText("当前版本 v" + ownVersionName() + "　→　最新版本 v" + ver);
        verTv.setTextColor(SUB); verTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        vlp.topMargin = dp(8);
        box.addView(verTv, vlp);

        String body = notes == null ? "" : notes.trim();
        if (!body.isEmpty()) {
            TextView lbl = new LTextView(this);
            lbl.setText("更新内容");
            lbl.setTextColor(INK); lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f); lbl.setTypeface(sansMedium());
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            llp.topMargin = dp(14);
            box.addView(lbl, llp);

            int maxH = (int) (getResources().getDisplayMetrics().heightPixels * 0.34f);
            int minH = (int) (getResources().getDisplayMetrics().heightPixels * 0.08f);
            ScrollView sv = new ScrollView(this);
            sv.setVerticalScrollBarEnabled(false);
            TextView d = new LTextView(this);
            d.setText(body);
            d.setTextColor(TXT_BODY); d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            d.setLineSpacing(dp(4), 1.04f);
            d.setTextIsSelectable(true);
            sv.addView(d, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, maxH);
            slp.topMargin = dp(6);
            box.addView(sv, slp);
        }

        TextView update = new LTextView(this);
        update.setText("立即更新");
        update.setTextColor(Color.WHITE);
        update.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        update.setTypeface(sansBold());
        update.setGravity(Gravity.CENTER);
        update.setPadding(dp(14), dp(13), dp(14), dp(13));
        update.setBackground(pressable(accentPill(20)));
        LinearLayout.LayoutParams ulp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ulp.topMargin = dp(16);
        update.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); downloadAppUpdate(apkUrl); }
        });
        box.addView(update, ulp);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(10);

        TextView later = glassChip("稍后更新", false, null);
        later.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        later.setGravity(Gravity.CENTER);
        later.setPadding(dp(12), dp(11), dp(12), dp(11));
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        later.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                dlg.dismiss();
                toast("已选择稍后更新，下次启动或手动检查时会再提醒");
            }
        });
        row.addView(later, lp1);

        TextView skip = glassChip("跳过此版本", false, null);
        skip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        skip.setGravity(Gravity.CENTER);
        skip.setPadding(dp(12), dp(11), dp(12), dp(11));
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp2.leftMargin = dp(10);
        skip.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                prefs.edit().putString("appSkippedVersion", ver).apply();
                dlg.dismiss();
                toast("已跳过 v" + ver + "，可在首页「检查软件更新」重新查看");
            }
        });
        row.addView(skip, lp2);
        box.addView(row, rlp);

        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.90f);
            w2.setAttributes(lp);
        }
    }

    private View makeCityCard(final Parsers.CityCard c, boolean horizontalCard) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(pressable(glassBg(16)));
        card.setClipToOutline(true);
        card.setElevation(dp(0));

        ImageView iv = new ImageView(this);
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        iv.setBackgroundColor(PH_COLOR);
        card.addView(iv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(128)));
        final GlyphDrawable cityFallback = new GlyphDrawable(GlyphDrawable.CITY, accent, INK, dark);
        if (c.img == null || c.img.trim().isEmpty()) {
            iv.setImageDrawable(cityFallback);
        } else {
            ImageLoader.get(this).load(c.img, iv, new Runnable() {
                @Override public void run() { iv.setImageDrawable(cityFallback); }
            });
        }

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(13), dp(11), dp(13), dp(13));
        TextView t = new LTextView(this);
        t.setText(c.title);
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f); t.setTypeface(sansBold());
        t.setMaxLines(1); t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        body.addView(t);
        TextView m = new LTextView(this);
        m.setText(c.authorText());
        m.setTextColor(SUB); m.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        m.setMaxLines(1); m.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.topMargin = dp(4);
        body.addView(m, mlp);
        TextView l = new LTextView(this);
        l.setText("♡ " + c.likes + (c.count.isEmpty() ? "" : "   ·   " + c.count));
        l.setTextColor(SUB); l.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = dp(4);
        body.addView(l, llp);
        card.addView(body);

        card.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openDetail(c.id, true); }
        });
        return card;
    }

    /** 长按作品卡快速收藏 / 取消收藏。 */
    private void bindWsLongPress(View card, final Parsers.WsCard c) {
        card.setOnLongClickListener(new View.OnLongClickListener() {
            @Override public boolean onLongClick(View v) {
                v.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                toggleFav(c.id, c.title, false);
                return true;
            }
        });
    }

    private String wsTypeLabel(Parsers.WsCard c) {
        int t = wsGlyphType(c);
        if (t == GlyphDrawable.ROAD) return "道路";
        if (t == GlyphDrawable.TEMPLATE) return "路网模板";
        return "建筑";
    }

    private View makeWsCard(final Parsers.WsCard c) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(pressable(glassBg(18)));
        card.setClipToOutline(true);
        card.setElevation(dp(0));

        FrameLayout imgWrap = new FrameLayout(this);
        ImageView iv = new ImageView(this);
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        iv.setBackgroundColor(PH_COLOR);
        imgWrap.addView(iv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        final GlyphDrawable wsFallback = new GlyphDrawable(wsGlyphType(c), accent, INK, dark);
        if (c.img == null || c.img.trim().isEmpty()) {
            iv.setScaleType(ImageView.ScaleType.FIT_XY);
            iv.setImageDrawable(wsFallback);
        } else {
            ImageLoader.get(this).load(c.img, iv, new Runnable() {
                @Override public void run() { iv.setScaleType(ImageView.ScaleType.FIT_XY); iv.setImageDrawable(wsFallback); }
            });
        }
        TextView typeTag = new LTextView(this);
        typeTag.setText(wsTypeLabel(c));
        typeTag.setTextColor(Color.WHITE);
        typeTag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        typeTag.setTypeface(sansMedium());
        typeTag.setPadding(dp(9), dp(4), dp(9), dp(4));
        typeTag.setBackground(solidPill(0x99000000, 10));
        FrameLayout.LayoutParams tglp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START);
        tglp.leftMargin = dp(8); tglp.topMargin = dp(8);
        imgWrap.addView(typeTag, tglp);
        if (isFav(c.id)) {
            TextView heart = new LTextView(this);
            heart.setText("♥");
            heart.setTextColor(Color.WHITE);
            heart.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            heart.setGravity(Gravity.CENTER);
            heart.setBackground(pressable(solidPill(accent, 14)));
            FrameLayout.LayoutParams hlp = new FrameLayout.LayoutParams(dp(28), dp(28), Gravity.TOP | Gravity.END);
            hlp.rightMargin = dp(8); hlp.topMargin = dp(8);
            imgWrap.addView(heart, hlp);
        }
        card.addView(imgWrap, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(132)));

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(14), dp(12), dp(14), dp(14));
        TextView t = new LTextView(this);
        t.setText(c.title);
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f); t.setTypeface(sansBold());
        t.setMinLines(2); t.setMaxLines(2); t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        t.setLineSpacing(dp(1), 1.02f);
        body.addView(t);
        TextView m = new LTextView(this);
        m.setText(c.meta);
        m.setTextColor(SUB); m.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        m.setMaxLines(1); m.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.topMargin = dp(5);
        body.addView(m, mlp);
        TextView foot = new LTextView(this);
        foot.setText("↓ " + c.downloads + "    ♡ " + c.likes + (c.countText.isEmpty() ? "" : "    ·    " + c.countText));
        foot.setTextColor(SUB); foot.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        foot.setMaxLines(1); foot.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = dp(8);
        body.addView(foot, flp);
        card.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(116)));

        card.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openDetail(c.id, false); }
        });
        bindWsLongPress(card, c);
        return card;
    }

    /** 紧凑三列小卡 */
    private View makeWsCardCompact(final Parsers.WsCard c) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(pressable(glassBg(12)));
        card.setClipToOutline(true);
        ImageView iv = new ImageView(this);
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        iv.setBackgroundColor(PH_COLOR);
        card.addView(iv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(86)));
        final GlyphDrawable fb = new GlyphDrawable(wsGlyphType(c), accent, INK, dark);
        if (c.img == null || c.img.trim().isEmpty()) {
            iv.setScaleType(ImageView.ScaleType.FIT_XY); iv.setImageDrawable(fb);
        } else {
            ImageLoader.get(this).load(c.img, iv, new Runnable() { @Override public void run() { iv.setScaleType(ImageView.ScaleType.FIT_XY); iv.setImageDrawable(fb); } });
        }
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(9), dp(8), dp(9), dp(9));
        TextView t = new LTextView(this);
        t.setText(c.title); t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f); t.setTypeface(sansBold());
        t.setMinLines(2); t.setMaxLines(2); t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        body.addView(t);
        TextView m = new LTextView(this);
        m.setText("↓ " + c.downloads + " · ♡ " + c.likes);
        m.setTextColor(SUB); m.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        m.setMaxLines(1); m.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.topMargin = dp(4);
        body.addView(m, mlp);
        card.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(74)));
        card.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { openDetail(c.id, false); } });
        bindWsLongPress(card, c);
        return card;
    }

    /** 单列横向列表卡：左图右文 */
    private View makeWsRowCard(final Parsers.WsCard c) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(10), dp(10), dp(12), dp(10));
        card.setBackground(pressable(glassBg(14)));
        ImageView iv = new ImageView(this);
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        iv.setBackgroundColor(PH_COLOR);
        iv.setClipToOutline(true);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(96), dp(74));
        ilp.rightMargin = dp(12);
        card.addView(iv, ilp);
        final GlyphDrawable fb = new GlyphDrawable(wsGlyphType(c), accent, INK, dark);
        if (c.img == null || c.img.trim().isEmpty()) {
            iv.setScaleType(ImageView.ScaleType.FIT_XY); iv.setImageDrawable(fb);
        } else {
            ImageLoader.get(this).load(c.img, iv, new Runnable() { @Override public void run() { iv.setScaleType(ImageView.ScaleType.FIT_XY); iv.setImageDrawable(fb); } });
        }
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        TextView t = new LTextView(this);
        t.setText(c.title); t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f); t.setTypeface(sansBold());
        t.setMinLines(2); t.setMaxLines(2); t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        body.addView(t);
        TextView m = new LTextView(this);
        m.setText(c.meta); m.setTextColor(SUB); m.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        m.setMaxLines(1); m.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.topMargin = dp(4);
        body.addView(m, mlp);
        TextView foot = new LTextView(this);
        foot.setText("↓ " + c.downloads + "    ♡ " + c.likes + (c.countText.isEmpty() ? "" : "    " + c.countText));
        foot.setTextColor(SUB); foot.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        foot.setMaxLines(1); foot.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = dp(5);
        body.addView(foot, flp);
        card.addView(body, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { openDetail(c.id, false); } });
        bindWsLongPress(card, c);
        return card;
    }

    /** 首页 / 工坊布局预设选择卡 */
    private View makeLayoutPickerCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(16));
        card.setBackground(glassBg(18));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.leftMargin = dp(18); clp.rightMargin = dp(18); clp.bottomMargin = dp(12);
        card.setLayoutParams(clp);
        TextView t = new LTextView(this);
        t.setText("首页 / 工坊布局");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f); t.setTypeface(sansBold());
        card.addView(t);
        TextView sub = new LTextView(this);
        sub.setText("经典：双列大图 · 紧凑：三列小卡一屏看更多 · 列表：左图右文单列");
        sub.setTextColor(SUB); sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        sub.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(4);
        card.addView(sub, slp);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(12);
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            TextView chip = glassChip(LAYOUT_NAMES[i], layoutPreset == i, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (layoutPreset == idx) return;
                    layoutPreset = idx;
                    prefs.edit().putInt("layoutPreset", idx).apply();
                    buildUi();
                    showTab(activeTab);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) lp.leftMargin = dp(8);
            row.addView(chip, lp);
        }
        card.addView(row, rlp);
        return card;
    }

    /** 根据资源信息推断替补图标类型：道路 / 建筑 / 模板。 */
    private int wsGlyphType(Parsers.WsCard c) {
        String ct = c.countText == null ? "" : c.countText;
        String title = c.title == null ? "" : c.title;
        if (ct.contains("道路") || ct.contains("条路") || title.contains("道路") || title.contains("大道") || title.contains("高速") || title.contains("公路")) return GlyphDrawable.ROAD;
        if (ct.contains("模板") || title.contains("模板") || title.contains("立交")) return GlyphDrawable.TEMPLATE;
        if (ct.contains("建筑") || ct.contains("楼房") || ct.contains("栋")) return GlyphDrawable.BUILDING;
        return GlyphDrawable.BUILDING;
    }

    /** 翻页按钮：完全透明底，不遮挡背景与作品区。 */
    private TextView makeTransparentPagerBtn(String text, View.OnClickListener l) {
        TextView tv = new LTextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tv.setTypeface(sansMedium());
        tv.setGravity(Gravity.CENTER);
        tv.setTextColor(INK);
        tv.setPadding(dp(16), dp(8), dp(16), dp(8));
        tv.setBackground(pressableBg(new ColorDrawable(0x00000000), dark ? 0x22FFFFFF : 0x14000000));
        tv.setOnClickListener(l);
        return tv;
    }

    // ============================================================ 工坊浏览
    private void buildWorkshopPage() {
        pageWorkshop = new LinearLayout(this);
        pageWorkshop.setOrientation(LinearLayout.VERTICAL);
        pageWorkshop.setPadding(0, 0, 0, isLandscapeUi() ? dp(4) : dp(82));

        // 新版：页头、搜索、筛选都放进同一个滚动区域，向上滑动时自动让出视野
        ScrollView wsOuter = new ScrollView(this);
        wsOuter.setVerticalScrollBarEnabled(false);
        wsOuter.setClipToPadding(false);
        wsOuter.setClipChildren(true);
        LinearLayout wsContent = new LinearLayout(this);
        wsContent.setOrientation(LinearLayout.VERTICAL);
        wsOuter.addView(wsContent, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        wsScrollView = wsOuter;
        pageWorkshop.addView(wsOuter, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView refreshBtn = iconButton("↻", new View.OnClickListener() {
            @Override public void onClick(View v) { loadWorkshop(wsPage); }
        });
        refreshBtn.setContentDescription("刷新");
        // 工坊页直接提供「修改作品」入口：输入管理码后修改自己已发布的作品
        LinearLayout wsActions = new LinearLayout(this);
        wsActions.setOrientation(LinearLayout.HORIZONTAL);
        wsActions.setGravity(Gravity.CENTER_VERTICAL);
        TextView editMineBtn = new LTextView(this);
        editMineBtn.setText("修改作品");
        editMineBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openEditWorkDialog(); }
        });
        wsActions.addView(editMineBtn);
        wsActions.addView(refreshBtn);
        wsContent.addView(pageHeader("创意工坊", "发现玩家作品 · 建筑 / 道路 / 路网模板", wsActions));

        // 一体化搜索栏：左侧放大镜 + 透明输入框 + 内嵌搜索按钮
        LinearLayout searchBox = new LinearLayout(this);
        searchBox.setOrientation(LinearLayout.HORIZONTAL);
        searchBox.setGravity(Gravity.CENTER_VERTICAL);
        searchBox.setPadding(dp(14), dp(2), dp(4), dp(2));
        searchBox.setBackground(pressable(glassBg(24)));
        final boolean wsLand = isLandscapeUi();
        LinearLayout.LayoutParams sblp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, wsLand ? dp(44) : dp(56));
        sblp.leftMargin = dp(16); sblp.rightMargin = dp(16); sblp.topMargin = wsLand ? dp(2) : dp(6);
        searchBox.setLayoutParams(sblp);
        TextView lens = new LTextView(this);
        lens.setText("⌕");
        lens.setTextColor(SUB);
        lens.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        lens.setGravity(Gravity.CENTER);
        searchBox.addView(lens, new LinearLayout.LayoutParams(dp(28), ViewGroup.LayoutParams.MATCH_PARENT));
        wsSearch = new LEditText(this);
        wsSearch.setHint(Lang.tr(this, "搜索作品、作者或类型"));
        wsSearch.setHintTextColor(TXT_HINT);
        wsSearch.setTextColor(INK);
        wsSearch.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        wsSearch.setBackground(null);
        wsSearch.setSingleLine(true);
        wsSearch.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        wsSearch.setInputType(InputType.TYPE_CLASS_TEXT);
        searchBox.addView(wsSearch, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        final Runnable wsDoSearch = new Runnable() {
            @Override public void run() {
                wsQuery = wsSearch.getText().toString().trim();
                saveSearchHistory(wsQuery);
                loadWorkshop(1);
            }
        };
        wsSearch.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override public boolean onEditorAction(TextView v, int actionId, android.view.KeyEvent event) {
                wsDoSearch.run();
                return true;
            }
        });
        TextView searchBtn = new LTextView(this);
        searchBtn.setText("搜索");
        searchBtn.setTextColor(Color.WHITE);
        searchBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        searchBtn.setTypeface(sansBold());
        searchBtn.setGravity(Gravity.CENTER);
        searchBtn.setPadding(dp(16), dp(9), dp(16), dp(9));
        searchBtn.setBackground(pressable(accentPill(18)));
        searchBtn.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { wsDoSearch.run(); } });
        searchBox.addView(searchBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        wsContent.addView(searchBox);

        // 分类筛选：紧凑填充式胶囊
        HorizontalScrollView hs1 = new HorizontalScrollView(this);
        hs1.setHorizontalScrollBarEnabled(false);
        wsTypeChips = new LinearLayout(this);
        wsTypeChips.setOrientation(LinearLayout.HORIZONTAL);
        wsTypeChips.setPadding(dp(16), wsLand ? dp(5) : dp(10), dp(10), dp(0));
        hs1.addView(wsTypeChips);

        // 排序筛选
        HorizontalScrollView hs2 = new HorizontalScrollView(this);
        hs2.setHorizontalScrollBarEnabled(false);
        wsSortChips = new LinearLayout(this);
        wsSortChips.setOrientation(LinearLayout.HORIZONTAL);
        wsSortChips.setPadding(wsLand ? dp(6) : dp(16), wsLand ? dp(5) : dp(8), dp(16), dp(0));
        hs2.addView(wsSortChips);

        if (wsLand) {
            LinearLayout filterRow = new LinearLayout(this);
            filterRow.setOrientation(LinearLayout.HORIZONTAL);
            filterRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams fl1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.5f);
            LinearLayout.LayoutParams fl2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            filterRow.addView(hs1, fl1);
            filterRow.addView(hs2, fl2);
            wsContent.addView(filterRow);
        } else {
            wsContent.addView(hs1);
            wsContent.addView(hs2);
        }

        // 最近搜索
        wsHistoryHs = new HorizontalScrollView(this);
        wsHistoryHs.setHorizontalScrollBarEnabled(false);
        wsHistoryHs.setVisibility(View.GONE);
        wsContent.addView(wsHistoryHs);

        wsStatus = new LTextView(this);
        wsStatus.setTextColor(SUB);
        wsStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        wsStatus.setPadding(dp(20), wsLand ? dp(5) : dp(12), dp(20), dp(2));
        wsContent.addView(wsStatus);

        wsGrid = new LinearLayout(this);
        wsGrid.setOrientation(LinearLayout.VERTICAL);
        wsGrid.setPadding(dp(14), dp(6), dp(14), dp(18));
        wsContent.addView(wsGrid, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // 分页
        LinearLayout pager = new LinearLayout(this);
        pager.setOrientation(LinearLayout.HORIZONTAL);
        pager.setGravity(Gravity.CENTER_VERTICAL);
        pager.setPadding(dp(10), wsLand ? dp(4) : dp(6), dp(10), wsLand ? dp(4) : dp(6));
        pager.setBackground(glassBg(14));
        pager.setElevation(0f);
        TextView prev = makeTransparentPagerBtn("‹ 上一页", new View.OnClickListener() {
            @Override public void onClick(View v) { if (wsPage > 1) loadWorkshop(wsPage - 1); }
        });
        TextView next = makeTransparentPagerBtn("下一页 ›", new View.OnClickListener() {
            @Override public void onClick(View v) { if (wsPage < wsMaxPage) loadWorkshop(wsPage + 1); }
        });
        wsPageInfo = new LTextView(this);
        wsPageInfo.setTextColor(SUB);
        wsPageInfo.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        wsPageInfo.setTypeface(sansMedium());
        wsPageInfo.setGravity(Gravity.CENTER);
        pager.addView(prev);
        LinearLayout.LayoutParams pilp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        pager.addView(wsPageInfo, pilp);
        pager.addView(next);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        plp.leftMargin = dp(14); plp.rightMargin = dp(14); plp.topMargin = dp(2); plp.bottomMargin = dp(2);
        if (wsLand) wsContent.addView(pager, plp);
        else pageWorkshop.addView(pager, plp);

        renderWsChips();
    }

    private java.util.List<String> loadSearchHistory() {
        java.util.List<String> out = new java.util.ArrayList<String>();
        try {
            org.json.JSONArray a = new org.json.JSONArray(prefs.getString("wsHistory", "[]"));
            for (int i = 0; i < a.length(); i++) {
                String v = a.optString(i, "");
                if (!v.isEmpty()) out.add(v);
            }
        } catch (Exception ignored) { }
        return out;
    }

    private void saveSearchHistory(String q) {
        if (q == null) return;
        q = q.trim();
        if (q.isEmpty()) return;
        java.util.List<String> list = loadSearchHistory();
        list.remove(q);
        list.add(0, q);
        while (list.size() > 8) list.remove(list.size() - 1);
        org.json.JSONArray a = new org.json.JSONArray();
        for (String v : list) a.put(v);
        prefs.edit().putString("wsHistory", a.toString()).apply();
        renderWsHistory();
    }

    private void renderWsHistory() {
        if (wsHistoryHs == null) return;
        wsHistoryHs.removeAllViews();
        java.util.List<String> list = loadSearchHistory();
        if (list.isEmpty()) { wsHistoryHs.setVisibility(View.GONE); return; }
        wsHistoryHs.setVisibility(View.VISIBLE);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(18), dp(2), dp(18), dp(2));
        TextView lb = new LTextView(this);
        lb.setText("最近：");
        lb.setTextColor(SUB); lb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        row.addView(lb);
        for (final String q : list) {
            TextView chip = filterChip(q, false, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    wsQuery = q;
                    if (wsSearch != null) wsSearch.setText(q);
                    saveSearchHistory(q);
                    loadWorkshop(1);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.leftMargin = dp(6);
            row.addView(chip, lp);
        }
        TextView clear = new LTextView(this);
        clear.setText("清空");
        clear.setTextColor(SUB); clear.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        clear.setPadding(dp(10), dp(6), dp(10), dp(6));
        clear.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { prefs.edit().remove("wsHistory").apply(); renderWsHistory(); }
        });
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.leftMargin = dp(8);
        row.addView(clear, clp);
        wsHistoryHs.addView(row, new HorizontalScrollView.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void renderWsChips() {
        wsTypeChips.removeAllViews();
        String[][] types = {{"", "全部"}, {"building", "建筑"}, {"road", "道路"}, {"template", "路网模板"}, {"__fav", "♡ 我的收藏"}};
        for (final String[] t : types) {
            boolean sel = "__fav".equals(t[0]) ? wsFavOnly : (wsType.equals(t[0]) && !wsFavOnly);
            TextView c = filterChip(t[1], sel, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if ("__fav".equals(t[0])) {
                        wsFavOnly = !wsFavOnly;
                    } else {
                        wsFavOnly = false;
                        wsType = t[0];
                    }
                    renderWsChips();
                    loadWorkshop(1);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(8);
            wsTypeChips.addView(c, lp);
        }
        wsSortChips.removeAllViews();
        String[][] sorts = {{"new", "最新"}, {"hot", "最多赞"}, {"downloads", "最多下载"}};
        for (final String[] s : sorts) {
            TextView c = filterChip(s[1], wsSort.equals(s[0]), new View.OnClickListener() {
                @Override public void onClick(View v) {
                    wsSort = s[0];
                    renderWsChips();
                    loadWorkshop(1);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(8);
            wsSortChips.addView(c, lp);
        }
    }

    private void loadWorkshop(final int page) {
        wsLoading = true;
        wsPage = Math.max(1, page);
        wsStatus.setText("正在加载工坊…");
        wsStatus.setTextColor(SUB);
        wsGrid.removeAllViews();
        LinearLayout loading = new LinearLayout(this);
        loading.setGravity(Gravity.CENTER);
        loading.setPadding(0, dp(46), 0, dp(30));
        loading.addView(new LoadingView(this, accent), new LinearLayout.LayoutParams(dp(30), dp(30)));
        wsGrid.addView(loading);

        final String q = wsQuery;
        final String type = wsType;
        final String sort = wsSort;
        final List<Parsers.WsCard>[] result = new List[]{null};
        final int[] maxp = new int[]{1};
        runBg(new Runnable() {
            @Override public void run() {
                try {
                    StringBuilder u = new StringBuilder(Net.BASE + "/workshop?tab=asset&sort=" + sort + "&page=" + wsPage);
                    if (!type.isEmpty()) u.append("&type=").append(type);
                    if (!q.isEmpty()) u.append("&q=").append(URLEncoder.encode(q, "UTF-8"));
                    String html = Net.getText(u.toString());
                    result[0] = Parsers.parseWorkshop(html);
                    maxp[0] = Parsers.maxPage(html);
                } catch (IOException e) {
                    throw new RuntimeException(e.getMessage());
                }
            }
        }, new Runnable() {
            @Override public void run() {
                wsLoading = false;
                wsLoaded = true;
                wsMaxPage = Math.max(wsPage, maxp[0]);
                renderWorkshop(result[0]);
            }
        }, new Runnable() {
            @Override public void run() {
                wsLoading = false;
                wsGrid.removeAllViews();
                wsStatus.setText("加载失败，点此重试");
                wsStatus.setTextColor(RED);
                wsStatus.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        wsStatus.setOnClickListener(null);
                        loadWorkshop(wsPage);
                    }
                });
            }
        });
    }

    private void renderWorkshop(List<Parsers.WsCard> cards) {
        wsGrid.removeAllViews();
        wsStatus.setOnClickListener(null);
        renderWsHistory();
        if (wsFavOnly && cards != null) {
            List<Parsers.WsCard> favCards = new ArrayList<Parsers.WsCard>();
            for (Parsers.WsCard c : cards) if (isFav(c.id)) favCards.add(c);
            cards = favCards;
        }
        if (cards == null || cards.isEmpty()) {
            wsStatus.setText(wsFavOnly ? "本页没有已收藏作品，可取消筛选或翻页" : "没有找到作品");
            wsStatus.setTextColor(SUB);
            wsPageInfo.setText("第 " + wsPage + " / " + Math.max(1, wsMaxPage) + " 页");
            return;
        }
        wsStatus.setText((wsFavOnly ? "已收藏 " + cards.size() + " 个（本页）" : "共找到 " + cards.size() + " 个作品") + (wsQuery.isEmpty() ? "" : " · “" + wsQuery + "”"));
        wsPageInfo.setText("第 " + wsPage + " / " + wsMaxPage + " 页");
        if (layoutPreset == 2) {
            for (int i = 0; i < cards.size(); i++) {
                View card = makeWsRowCard(cards.get(i));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.topMargin = dp(10);
                wsGrid.addView(card, lp);
            }
            return;
        }
        if (layoutPreset != 2) {
            final int cols = wsColumnCount();
            for (int i = 0; i < cards.size(); i += cols) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlp.topMargin = dp(8);
                for (int j = 0; j < cols; j++) {
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    lp.leftMargin = dp(4); lp.rightMargin = dp(4);
                    if (i + j < cards.size()) row.addView(makeWsCardCompact(cards.get(i + j)), lp);
                    else row.addView(new View(this), lp);
                }
                wsGrid.addView(row, rlp);
            }
            return;
        }
        for (int i = 0; i < cards.size(); i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.topMargin = dp(12);
            for (int j = 0; j < 2; j++) {
                if (i + j < cards.size()) {
                    View card = makeWsCard(cards.get(i + j));
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    if (j == 0) lp.rightMargin = dp(7); else lp.leftMargin = dp(7);
                    row.addView(card, lp);
                } else {
                    View blank = new View(this);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, 1, 1f);
                    if (j == 0) lp.rightMargin = dp(6); else lp.leftMargin = dp(6);
                    row.addView(blank, lp);
                }
            }
            wsGrid.addView(row, rlp);
        }
    }

    // ============================================================ 原生上传页
    private void buildUploadPage() {
        pageUpload = new ScrollView(this);
        pageUpload.setVerticalScrollBarEnabled(false);
        pageUpload.setClipToPadding(false);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(0, 0, 0, pageBottomPad(120));
        pageUpload.addView(col, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        col.addView(pageHeader("上传作品", "发布你的资产包 · noban.ca", null));

        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.leftMargin = dp(16); clp.rightMargin = dp(16); clp.bottomMargin = dp(12);

        // ---- 卡片一：基本信息
        LinearLayout card1 = new LinearLayout(this);
        card1.setOrientation(LinearLayout.VERTICAL);
        card1.setPadding(dp(18), dp(14), dp(18), dp(16));
        card1.setBackground(glassBg(18));
        col.addView(card1, clp);
        TextView sec1 = new LTextView(this);
        sec1.setText("基本信息");
        sec1.setTextColor(INK); sec1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f); sec1.setTypeface(sansBold());
        card1.addView(sec1);

        card1.addView(spacer(12));
        card1.addView(labelSmall("作品名称 *"));
        card1.addView(spacer(6));
        upTitle = glassInput("例如：北美林荫大道合集");
        upTitle.setFilters(new android.text.InputFilter[]{ new android.text.InputFilter.LengthFilter(60) });
        card1.addView(upTitle);

        card1.addView(spacer(12));
        card1.addView(labelSmall("内容说明"));
        card1.addView(spacer(6));
        upBody = glassInput("内容、适用场景与使用方法");
        upBody.setSingleLine(false);
        upBody.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        upBody.setGravity(Gravity.TOP);
        upBody.setMinLines(3);
        upBody.setFilters(new android.text.InputFilter[]{ new android.text.InputFilter.LengthFilter(5000) });
        card1.addView(upBody);

        // 昵称 + 管理码并排一行
        card1.addView(spacer(12));
        LinearLayout twoCol = new LinearLayout(this);
        twoCol.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout cLeft = new LinearLayout(this);
        cLeft.setOrientation(LinearLayout.VERTICAL);
        cLeft.addView(labelSmall("昵称 *"));
        cLeft.addView(spacer(6));
        upNick = glassInput("作者名");
        upNick.setFilters(new android.text.InputFilter[]{ new android.text.InputFilter.LengthFilter(20) });
        cLeft.addView(upNick);
        // 草稿：自动保存并恢复已填的作品名称 / 说明 / 昵称
        upTitle.setText(prefs.getString("draft_title", ""));
        upBody.setText(prefs.getString("draft_body", ""));
        upNick.setText(prefs.getString("draft_nick", ""));
        android.text.TextWatcher draftWatcher = new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence c, int a, int b, int d) { }
            @Override public void onTextChanged(CharSequence c, int a, int b, int d) { }
            @Override public void afterTextChanged(android.text.Editable e) {
                prefs.edit().putString("draft_title", upTitle.getText().toString())
                        .putString("draft_body", upBody.getText().toString())
                        .putString("draft_nick", upNick.getText().toString()).apply();
            }
        };
        upTitle.addTextChangedListener(draftWatcher);
        upBody.addTextChangedListener(draftWatcher);
        upNick.addTextChangedListener(draftWatcher);
        LinearLayout cRight = new LinearLayout(this);
        cRight.setOrientation(LinearLayout.VERTICAL);
        cRight.addView(labelSmall("管理码 *"));
        cRight.addView(spacer(6));
        upKey = glassInput("6–20 位字母数字");
        upKey.setFilters(new android.text.InputFilter[]{ new android.text.InputFilter.LengthFilter(20) });
        cRight.addView(upKey);
        LinearLayout.LayoutParams tcl = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tcl.rightMargin = dp(8);
        twoCol.addView(cLeft, tcl);
        LinearLayout.LayoutParams tcr = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tcr.leftMargin = dp(8);
        twoCol.addView(cRight, tcr);
        card1.addView(twoCol);

        // ---- 卡片二：资产文件
        LinearLayout card2 = new LinearLayout(this);
        card2.setOrientation(LinearLayout.VERTICAL);
        card2.setPadding(dp(18), dp(14), dp(18), dp(16));
        card2.setBackground(glassBg(18));
        col.addView(card2, clp);
        TextView sec2 = new LTextView(this);
        sec2.setText("资产文件与截图");
        sec2.setTextColor(INK); sec2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f); sec2.setTypeface(sansBold());
        card2.addView(sec2);

        card2.addView(spacer(12));
        card2.addView(labelSmall("资产包文件（zip / json）*"));
        card2.addView(spacer(6));
        LinearLayout packRow = new LinearLayout(this);
        packRow.setOrientation(LinearLayout.HORIZONTAL);
        packRow.setGravity(Gravity.CENTER_VERTICAL);
        upPackName = new LTextView(this);
        upPackName.setText("未选择文件");
        upPackName.setTextColor(SUB);
        upPackName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        upPackName.setSingleLine(true);
        upPackName.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        packRow.addView(upPackName, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView pick = glassChip("选择文件", false, new View.OnClickListener() {
            @Override public void onClick(View v) { pickPack(); }
        });
        packRow.addView(pick);
        card2.addView(packRow);
        TextView upCheckBtn = glassChip("检查资产包", false, new View.OnClickListener() {
            @Override public void onClick(View v) { checkUploadPack(false); }
        });
        LinearLayout.LayoutParams cblp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cblp.topMargin = dp(10);
        card2.addView(upCheckBtn, cblp);

        card2.addView(spacer(12));
        card2.addView(labelSmall("预览截图（可选，最多 6 张）"));
        card2.addView(spacer(6));
        LinearLayout shotRow = new LinearLayout(this);
        shotRow.setOrientation(LinearLayout.HORIZONTAL);
        shotRow.setGravity(Gravity.CENTER_VERTICAL);
        upShotsInfo = new LTextView(this);
        upShotsInfo.setText("未选择截图");
        upShotsInfo.setTextColor(SUB);
        upShotsInfo.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        shotRow.addView(upShotsInfo, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView addShot = glassChip("添加图片", false, new View.OnClickListener() {
            @Override public void onClick(View v) { pickShots(); }
        });
        shotRow.addView(addShot);
        card2.addView(shotRow);

        TextView note = new LTextView(this);
        note.setText("上传后网站会按大都会 0.9.9 规则自动检查你的包；不符合规则的内容无法发布。管理码用于更新或下架作品，请牢记。本软件无后台，上传直接提交到 noban.ca 官网，本地设置不会离开手机。");
        note.setTextColor(SUB);
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        note.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = dp(12);
        card2.addView(note, nlp);

        // ---- 发布按钮（独立吸底外观）
        upSubmit = new LTextView(this);
        upSubmit.setText("发布作品");
        upSubmit.setTextColor(Color.WHITE);
        upSubmit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        upSubmit.setTypeface(sansBold());
        upSubmit.setGravity(Gravity.CENTER);
        upSubmit.setPadding(0, dp(14), 0, dp(14));
        upSubmit.setBackground(pressable(accentPill(18)));
        upSubmit.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { submitUpload(); }
        });
        col.addView(upSubmit, clp);

        upProgress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        upProgress.setMax(100);
        upProgress.setVisibility(View.GONE);
        upProgress.setProgressTintList(ColorStateList.valueOf(accent));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(4));
        plp.topMargin = dp(10);
        col.addView(upProgress, plp);

        upStatus = new LTextView(this);
        upStatus.setText("");
        upStatus.setTextColor(SUB);
        upStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        upStatus.setPadding(0, dp(10), 0, 0);
        upStatus.setVisibility(View.GONE);
        col.addView(upStatus);
    }

    /** 上传前在手机本地检查 ZIP / JSON，不上传任何内容。 */
    private void checkUploadPack(final boolean fromPublish) {
        if (uploading) return;
        if (packUri == null) { toast("请选择资产包文件（zip / json）"); return; }
        final Uri uri = packUri;
        final String keyNow = uri.toString();
        final String name = queryName(uri);
        uploading = true;
        upSubmit.setAlpha(0.55f);
        upStatus.setVisibility(View.VISIBLE);
        upStatus.setTextColor(SUB);
        upStatus.setText("正在检查资产包…（本地检查，不会上传）");
        final AutoImporter.Inspection[] ref = new AutoImporter.Inspection[1];
        final String[] errRef = new String[1];
        runBg(new Runnable() {
            @Override public void run() {
                AutoImporter.Inspection ins = new AutoImporter.Inspection();
                try {
                    byte[] bytes = readUri(uri, 30 * 1024 * 1024);
                    String lower = name == null ? "" : name.toLowerCase();
                    boolean zip = lower.endsWith(".zip") || (bytes.length > 4 && bytes[0] == 'P' && bytes[1] == 'K');
                    if (zip) {
                        File tmp = new File(getCacheDir(), "upload_check");
                        AutoImporter.deleteRec(tmp);
                        if (!tmp.mkdirs() && !tmp.isDirectory()) throw new IOException("无法创建临时检查目录");
                        AutoImporter.unzip(bytes, tmp);
                        File root = AutoImporter.findPackRoot(tmp);
                        ins = AutoImporter.inspectPack(root);
                        // 额外检查无关文件
                        if (ins != null) {
                            String[] all = root.list();
                            if (all != null) for (String fn : all) {
                                String f = fn.toLowerCase();
                                if (f.endsWith(".apk") || f.endsWith(".jks") || f.endsWith(".keystore") || f.endsWith(".class") || f.endsWith(".dex")) ins.warn("包含与工坊资产无关的文件：" + fn + "（APK / 签名 / 编译产物不应上传）");
                                if (f.startsWith(".") || f.endsWith(".tmp") || f.endsWith(".bak")) ins.warn("包含临时或隐藏文件：" + fn);
                            }
                        }
                    } else if (lower.endsWith(".json")) {
                        String txt = new String(bytes, "UTF-8");
                        if (txt.startsWith("\uFEFF")) txt = txt.substring(1);
                        try {
                            new org.json.JSONObject(txt);
                            ins.ok("JSON 格式正确");
                            ins.warn("当前选择的是单独的 JSON 配置，不是完整资产包；工坊上传通常需要包含 pack.json 等文件的 ZIP");
                        } catch (Exception je) {
                            ins.err("JSON 解析失败：" + (je.getMessage() == null ? "格式错误" : je.getMessage()) + "（检查中文标点、多余逗号或注释）");
                        }
                    } else {
                        ins.err("不支持的资产包格式，请选择 .zip 或 .json");
                    }
                    if (bytes.length > 30 * 1024 * 1024) ins.warn("压缩包本身体积超过 30 MB，可能被官网退回");
                } catch (Exception e) {
                    String em = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
                    if ("文件过大".equals(em)) ins.err("文件超过 30 MB 上限，可能被官网退回");
                    else ins.err("无法读取或解析资产包：" + em);
                }
                ref[0] = ins;
            }
        }, new Runnable() {
            @Override public void run() {
                uploading = false;
                upSubmit.setAlpha(1f);
                uploadCheckResult = ref[0];
                uploadCheckedKey = keyNow;
                AutoImporter.Inspection r = uploadCheckResult;
                if (r == null) {
                    upStatus.setTextColor(RED);
                    upStatus.setText("检查失败，请重试");
                    return;
                }
                if (r.hasError) {
                    upStatus.setTextColor(RED);
                    upStatus.setText("检查未通过：" + r.errors + " 个错误，请修改后再上传");
                    if (fromPublish) showUploadCheckResult(true);
                } else if (r.hasWarn) {
                    upStatus.setTextColor(0xFFB26A00);
                    upStatus.setText("检查通过，但有 " + r.warns + " 个警告");
                    if (fromPublish) showUploadCheckResult(true);
                } else {
                    upStatus.setTextColor(0xFF1E8A54);
                    upStatus.setText("检查通过，可以发布");
                    if (fromPublish) submitUpload();
                }
            }
        }, new Runnable() {
            @Override public void run() {
                uploading = false;
                upSubmit.setAlpha(1f);
                upStatus.setTextColor(RED);
                upStatus.setText("检查失败，请重试");
            }
        });
    }

    private void showUploadCheckResult(final boolean fromPublish) {
        final AutoImporter.Inspection r = uploadCheckResult;
        if (r == null) return;
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(18), dp(20), dp(14));
        box.setBackground(glassBg(20));
        TextView t = new LTextView(this);
        t.setText(r.hasError ? "上传前检查未通过" : (r.hasWarn ? "上传前检查：有警告" : "上传前检查通过"));
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20); t.setTypeface(sansBlack());
        box.addView(t);
        TextView sub = new LTextView(this);
        sub.setText(r.hasError ? "存在错误，已阻止提交。请按下面提示修改资产包后重新检查。" : (r.hasWarn ? "以下只是建议项，可以返回修改，也可以仍然提交。" : "本地检查已通过，可以继续发布。"));
        sub.setTextColor(SUB); sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); slp.topMargin = dp(6); box.addView(sub, slp);
        ScrollView sv = new ScrollView(this);
        TextView body = new LTextView(this);
        body.setText(r.summary());
        body.setTextColor(TXT_BODY); body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        body.setLineSpacing(dp(3), 1.04f);
        body.setTextIsSelectable(true);
        sv.addView(body, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams svlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (getResources().getDisplayMetrics().heightPixels * 0.42f)); svlp.topMargin = dp(10); box.addView(sv, svlp);

        LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); rlp.topMargin = dp(12);
        TextView copy = glassChip("复制报告", false, new View.OnClickListener() { @Override public void onClick(View v) { copyText("上传前检查报告", r.summary()); } });
        copy.setGravity(Gravity.CENTER); copy.setPadding(dp(10), dp(11), dp(10), dp(11));
        row.addView(copy, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView primary = new LTextView(this);
        if (r.hasError) {
            primary.setText("返回修改");
            primary.setBackground(pressable(glassBg(18))); primary.setTextColor(INK);
            primary.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } });
        } else if (r.hasWarn) {
            primary.setText("仍然发布");
            primary.setBackground(pressable(accentPill(18))); primary.setTextColor(Color.WHITE);
            primary.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
                dlg.dismiss();
                uploadWarnConfirmedFor = uploadCheckedKey;
                submitUpload();
            } });
        } else {
            primary.setText("继续发布");
            primary.setBackground(pressable(accentPill(18))); primary.setTextColor(Color.WHITE);
            primary.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); submitUpload(); } });
        }
        primary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f); primary.setTypeface(sansBold()); primary.setGravity(Gravity.CENTER); primary.setPadding(dp(10), dp(11), dp(10), dp(11));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f); plp.leftMargin = dp(10);
        row.addView(primary, plp);
        box.addView(row, rlp);

        dlg.setContentView(box);
        Window dw = dlg.getWindow(); if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow(); if (w2 != null) { WindowManager.LayoutParams lp = w2.getAttributes(); lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f); w2.setAttributes(lp); }
    }

    private void pickPack() {
        ensureFileConsent(new Runnable() { @Override public void run() { pickPackNow(); } });
    }

    private void pickPackNow() {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        try {
            startActivityForResult(Intent.createChooser(i, "选择资产包（zip / json）"), REQ_PACK);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "没有可用的文件选择器", Toast.LENGTH_SHORT).show();
        }
    }

    private void pickShots() {
        ensureFileConsent(new Runnable() { @Override public void run() { pickShotsNow(); } });
    }

    private void pickShotsNow() {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("image/*");
        i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        try {
            startActivityForResult(Intent.createChooser(i, "选择预览截图（最多 6 张）"), REQ_SHOTS);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "没有可用的图片选择器", Toast.LENGTH_SHORT).show();
        }
    }

    private String queryName(Uri u) {
        String name = null;
        try (Cursor c = getContentResolver().query(u, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) name = c.getString(0);
        } catch (Exception ignored) { }
        if (name == null) {
            String p = u.getLastPathSegment();
            name = p == null ? ("file_" + System.currentTimeMillis()) : p.substring(p.lastIndexOf('/') + 1);
        }
        return name;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQ_MODS_TREE) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                Uri tree = data.getData();
                int flags = data.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                try { getContentResolver().takePersistableUriPermission(tree, flags); } catch (Exception ignored) { }
                prefs.edit().putString("modsTreeUri", tree.toString()).apply();
                toast("已记住 Mods 文件夹授权");
                if (pendingTreePack != null) {
                    AutoImporter.Pack pp = pendingTreePack;
                    Parsers.Detail dd = pendingTreeDetail;
                    TextView bb = pendingTreeBtn;
                    pendingTreePack = null; pendingTreeDetail = null; pendingTreeBtn = null;
                    doTreeImport(dd, pp, bb, tree);
                }
            }
            return;
        }
        if (requestCode == REQ_BACKUP) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null) importBackupFrom(data.getData());
            return;
        }
        if (requestCode == REQ_LOCAL_GLB) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null) handleExternalUri(data.getData());
            return;
        }
        if (requestCode == REQ_BG_IMAGE) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null) copyUriToInternalBg(data.getData(), false);
            return;
        }
        if (requestCode == REQ_BG_VIDEO) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null) copyUriToInternalBg(data.getData(), true);
            return;
        }
        if (requestCode == REQ_EDIT_PACK) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                editPackUri = data.getData();
                if (editPackLabel != null) {
                    editPackLabel.setText("资产包：已选择 " + queryName(editPackUri));
                    editPackLabel.setTextColor(INK);
                }
            }
            return;
        }
        if (requestCode == REQ_EDIT_SHOT) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                editShotUri = data.getData();
                if (editShotLabel != null) {
                    editShotLabel.setText("封面：已选择 " + queryName(editShotUri));
                    editShotLabel.setTextColor(INK);
                }
            }
            return;
        }
        if (!uploading) {
            if (requestCode == REQ_PACK && resultCode == RESULT_OK && data != null && data.getData() != null) {
                packUri = data.getData();
                upPackName.setText(queryName(packUri));
                upPackName.setTextColor(INK);
                uploadCheckResult = null; uploadCheckedKey = ""; uploadWarnConfirmedFor = "";
                if (upStatus != null) upStatus.setVisibility(View.GONE);
                checkUploadPack(false);
                return;
            }
            if (requestCode == REQ_SHOTS && resultCode == RESULT_OK && data != null) {
                List<Uri> picked = new ArrayList<Uri>();
                if (data.getClipData() != null) {
                    for (int i = 0; i < data.getClipData().getItemCount(); i++) picked.add(data.getClipData().getItemAt(i).getUri());
                } else if (data.getData() != null) {
                    picked.add(data.getData());
                }
                shotUris.clear();
                for (Uri u : picked) {
                    if (shotUris.size() >= 6) break;
                    shotUris.add(u);
                }
                upShotsInfo.setText(shotUris.isEmpty() ? "未选择截图" : ("已选择 " + shotUris.size() + " 张截图"));
                upShotsInfo.setTextColor(shotUris.isEmpty() ? SUB : INK);
                return;
            }
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    private byte[] readUri(Uri u, int maxBytes) throws IOException {
        InputStream is = getContentResolver().openInputStream(u);
        if (is == null) throw new IOException("无法读取文件");
        byte[] data = Net.readAll(is);
        if (data.length > maxBytes) throw new IOException("文件过大");
        return data;
    }

    private void submitUpload() {
        if (uploading) return;
        final String title = upTitle.getText().toString().trim();
        final String body = upBody.getText().toString().trim();
        final String nick = upNick.getText().toString().trim();
        final String key = upKey.getText().toString().trim();
        if (title.isEmpty()) { toast("请填写作品名称"); return; }
        if (packUri == null) { toast("请选择资产包文件（zip / json）"); return; }
        if (nick.isEmpty()) { toast("请填写昵称"); return; }
        if (!key.matches("[0-9A-Za-z]{6,20}")) { toast("管理码需为 6–20 位字母或数字"); return; }
        if (body.length() > 5000) { toast("内容说明过长"); return; }
        String keyNow = packUri.toString();
        if (uploadCheckResult == null || !keyNow.equals(uploadCheckedKey)) { checkUploadPack(true); return; }
        if (uploadCheckResult.hasError) { showUploadCheckResult(true); return; }
        if (uploadCheckResult.hasWarn && !keyNow.equals(uploadWarnConfirmedFor)) { showUploadCheckResult(true); return; }

        final String packName = queryName(packUri);
        final String packMime = guessMime(packName, packUri);
        final List<Uri> shotsCopy = new ArrayList<Uri>(shotUris);

        uploading = true;
        upSubmit.setAlpha(0.55f);
        upSubmit.setText("正在上传…");
        upProgress.setVisibility(View.VISIBLE);
        upProgress.setIndeterminate(true);
        upStatus.setVisibility(View.VISIBLE);
        upStatus.setTextColor(SUB);
        upStatus.setText("正在读取文件并上传，请稍候…");

        final Net.Resp[] respRef = new Net.Resp[1];
        runBg(new Runnable() {
            @Override public void run() {
                try {
                    byte[] packBytes = readUri(packUri, 30 * 1024 * 1024);
                    String page = Net.getText(Net.BASE + "/workshop/new");
                    String csrf = "";
                    java.util.regex.Matcher m = java.util.regex.Pattern.compile("name=\"csrf\"\\s+value=\"([^\"]+)\"").matcher(page);
                    if (m.find()) csrf = m.group(1);
                    if (csrf.isEmpty()) throw new IOException("无法获取上传会话，请重试");

                    Map<String, String> fields = new LinkedHashMap<String, String>();
                    fields.put("csrf", csrf);
                    fields.put("kind", "asset");
                    fields.put("website", "");
                    fields.put("title", title);
                    fields.put("body", body);
                    fields.put("nickname", nick);
                    fields.put("editkey", key);

                    List<Net.Part> parts = new ArrayList<Net.Part>();
                    parts.add(new Net.Part("pack", packName, packMime, packBytes));
                    for (int i = 0; i < shotsCopy.size(); i++) {
                        Uri su = shotsCopy.get(i);
                        String sn = queryName(su);
                        byte[] sb = readUri(su, 10 * 1024 * 1024);
                        parts.add(new Net.Part("images", sn, guessMime(sn, su), sb));
                    }
                    respRef[0] = Net.postMultipart(Net.BASE + "/workshop/new", fields, parts);
                } catch (IOException e) {
                    throw new RuntimeException(e.getMessage());
                }
            }
        }, new Runnable() {
            @Override public void run() {
                uploading = false;
                upProgress.setVisibility(View.GONE);
                upSubmit.setAlpha(1f);
                upSubmit.setText("发布作品");
                Net.Resp r = respRef[0];
                String pid = null;
                if (r != null) {
                    java.util.regex.Matcher m = java.util.regex.Pattern.compile("/p/(\\d+)").matcher(r.url + " " + (r.body == null ? "" : r.body));
                    if (m.find()) pid = m.group(1);
                }
                boolean ok = r != null && r.code < 400 && (pid != null && (r.url.contains("/p/") || r.body.contains("已发布") || r.body.contains("发布成功") || r.body.contains("下载")));
                if (ok) {
                    upStatus.setTextColor(0xFF1E8A54);
                    upStatus.setText("发布成功！作品已出现在创意工坊。");
                    prefs.edit().remove("draft_title").remove("draft_body").remove("draft_nick").apply();
                    packUri = null; shotUris.clear(); uploadCheckResult = null; uploadCheckedKey = ""; uploadWarnConfirmedFor = "";
                    upPackName.setText("未选择文件"); upPackName.setTextColor(SUB);
                    upStatus.setVisibility(View.GONE);
                    upShotsInfo.setText("未选择截图"); upShotsInfo.setTextColor(SUB);
                    upTitle.setText(""); upBody.setText(""); upNick.setText(""); upKey.setText("");
                    homeLoaded = false;
                    showSuccessDialog(pid);
                } else {
                    String msg = extractError(r == null ? "" : r.body, r == null ? 0 : r.code);
                    upStatus.setTextColor(RED);
                    upStatus.setText("发布失败：" + msg);
                }
            }
        }, new Runnable() {
            @Override public void run() {
                uploading = false;
                upProgress.setVisibility(View.GONE);
                upSubmit.setAlpha(1f);
                upSubmit.setText("发布作品");
                upStatus.setVisibility(View.VISIBLE);
                upStatus.setTextColor(RED);
                upStatus.setText("网络错误或上传失败，请检查网络后重试");
            }
        });
    }

    private String guessMime(String name, Uri u) {
        String mime = getContentResolver().getType(u);
        if (mime != null && !mime.isEmpty()) return mime;
        String ext = MimeTypeMap.getFileExtensionFromUrl(name);
        if (ext != null) {
            String m = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext.toLowerCase());
            if (m != null) return m;
        }
        if (name.toLowerCase().endsWith(".zip")) return "application/zip";
        if (name.toLowerCase().endsWith(".json")) return "application/json";
        return "application/octet-stream";
    }

    private String extractError(String body, int code) {
        if (body != null && !body.isEmpty()) {
            String b = body;
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?is)<(?:div|p)[^>]*class=\"[^\"]*(?:err|error|flash|alert)[^\"]*\"[^>]*>(.*?)</(?:div|p)>").matcher(b);
            if (m.find()) {
                String t = android.text.Html.fromHtml(m.group(1), android.text.Html.FROM_HTML_MODE_LEGACY).toString().trim();
                if (!t.isEmpty()) return t.length() > 180 ? t.substring(0, 180) : t;
            }
            String txt = android.text.Html.fromHtml(b, android.text.Html.FROM_HTML_MODE_LEGACY).toString();
            txt = txt.replaceAll("\\s+", " ").trim();
            if (txt.length() > 0) return ("HTTP " + code + " · " + txt.substring(0, Math.min(140, txt.length())));
        }
        return "HTTP " + code;
    }

    private void showSuccessDialog(final String pid) {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(22), dp(22), dp(18));
        box.setBackground(glassBg(18));
        TextView t = new LTextView(this);
        t.setText("发布成功");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20); t.setTypeface(sansBlack());
        box.addView(t);
        TextView d = new LTextView(this);
        d.setText("你的作品已上传到大都会创意工坊，其他玩家现在可以在工坊里看到并下载它。");
        d.setTextColor(TXT_MUTED); d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        d.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = dp(8);
        box.addView(d, dlp);
        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(16);
        TextView stay = glassChip("留在本页", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } });
        stay.setPadding(dp(16), dp(11), dp(16), dp(11));
        btns.addView(stay, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView view = new LTextView(this);
        view.setText("查看作品");
        view.setTextColor(Color.WHITE);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        view.setTypeface(sansBold());
        view.setGravity(Gravity.CENTER);
        view.setPadding(dp(16), dp(11), dp(16), dp(11));
        view.setBackground(pressable(solidPill(INK, 18)));
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        vlp.leftMargin = dp(8);
        view.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                dlg.dismiss();
                if (pid != null) openDetail(pid, false);
                else showTab("workshop");
            }
        });
        btns.addView(view, vlp);
        box.addView(btns, blp);
        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.86f);
            w2.setAttributes(lp);
        }
    }

    // ============================================================ 信息页
    private void buildInfoPage() {
        pageInfo = new ScrollView(this);
        pageInfo.setVerticalScrollBarEnabled(false);
        pageInfo.setClipToPadding(false);
        infoList = new LinearLayout(this);
        infoList.setOrientation(LinearLayout.VERTICAL);
        infoList.setPadding(0, 0, 0, pageBottomPad(112));
        pageInfo.addView(infoList, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView infoSettings = glassChip("设置", false, new View.OnClickListener() {
            @Override public void onClick(View v) { openSettingsPage(); }
        });
        infoList.addView(pageHeader("信息", "官方内容 · 更新日志 · 社区 · 无后台本地应用", infoSettings));
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(dp(18), dp(2), dp(18), 0);
        infoList.addView(wrap);

        wrap.addView(makeInfoHeroCard());

        // 官方内容
        addSectionTitle(wrap, "官方内容");
        wrap.addView(makeListCard("游戏下载", "最新 v" + latestVersion + " · 安卓 / 苹果", "⬇️", new View.OnClickListener() {
            @Override public void onClick(View v) { openDownloadOverlay(); }
        }));
        wrap.addView(makeListCard("游戏历史版本", "大都会旧版安装包 · 对比排查问题", "🕘", new View.OnClickListener() {
            @Override public void onClick(View v) { openVersionsDialog(); }
        }));
        wrap.addView(makeListCard("软件历史版本", "下载都会工坊 1.1.2 / 1.1.1 / 1.1.0 旧版安装包", "🗂️", new View.OnClickListener() {
            @Override public void onClick(View v) { openAppVersionsDialog(); }
        }));
        wrap.addView(makeListCard("官方公告", "游戏更新日志与配图", "📢", new View.OnClickListener() {
            @Override public void onClick(View v) { showAnnouncement(); }
        }));
        wrap.addView(makeListCard("工坊指南", "资产格式、上传规则与可复制示例", "📘", new View.OnClickListener() {
            @Override public void onClick(View v) { openGuideDialog(); }
        }));

        // 社区与帮助
        addSectionTitle(wrap, "社区与帮助");
        wrap.addView(makeListCard("游戏官方 QQ 群", "大都会官方群 · 非软件作者群", "💬", new View.OnClickListener() {
            @Override public void onClick(View v) { openQqDialog(); }
        }));
        wrap.addView(makeListCard("问题反馈（GitHub）", "BUG / 闪退 / 功能建议 · 直达 GitHub Issues", "🐞", new View.OnClickListener() {
            @Override public void onClick(View v) { openGitHubFeedback(); }
        }));
        wrap.addView(makeListCard("联系软件作者", "都会工坊作者 QQ：3533212525", "✉️", new View.OnClickListener() {
            @Override public void onClick(View v) { showContactAuthorDialog(); }
        }));
        wrap.addView(makeListCard("软件更新日志", "都会工坊 " + ownVersionName() + " · 各版本更新内容", "🗒️", new View.OnClickListener() {
            @Override public void onClick(View v) { showChangelogDialog(); }
        }));
        wrap.addView(makeListCard("常见问题", "检查不到更新、导入失败、3D 预览等", "❓", new View.OnClickListener() {
            @Override public void onClick(View v) { showFaqDialog(); }
        }));
        wrap.addView(makeListCard("关于都会工坊", "版本 " + ownVersionName() + " · 非官方客户端", "ℹ️", new View.OnClickListener() {
            @Override public void onClick(View v) { showAbout(); }
        }));

        // 协议与条款
        addSectionTitle(wrap, "协议与条款");
        wrap.addView(makeListCard("用户协议", "服务条款、使用风险与禁止行为", "📄", new View.OnClickListener() {
            @Override public void onClick(View v) { showTermsDialog(); }
        }));
        wrap.addView(makeListCard("隐私协议", "信息收集、权限与你的权利", "🔒", new View.OnClickListener() {
            @Override public void onClick(View v) { showPrivacyPolicy(); }
        }));
        wrap.addView(makeListCard("免责声明", "非官方、内容来源与责任范围", "⚠️", new View.OnClickListener() {
            @Override public void onClick(View v) { showDisclaimerDialog(); }
        }));
        wrap.addView(makeListCard("开源许可协议", "MIT License · 源码使用与分发规则", "⚖️", new View.OnClickListener() {
            @Override public void onClick(View v) { showAgreementDialog("开源许可协议", OPEN_SOURCE_TEXT); }
        }));
        wrap.addView(makeListCard("版权与内容授权", "作品归属、平台许可与侵权处理", "©️", new View.OnClickListener() {
            @Override public void onClick(View v) { showAgreementDialog("版权与内容授权声明", COPYRIGHT_TEXT); }
        }));
        wrap.addView(makeListCard("第三方服务说明", "noban.ca、GitHub 与外部链接", "🧩", new View.OnClickListener() {
            @Override public void onClick(View v) { showAgreementDialog("第三方服务说明", THIRD_PARTY_TEXT); }
        }));

        // 开源与地址
        addSectionTitle(wrap, "开源与地址");
        wrap.addView(makeListCard("GitHub 开源仓库", "Linxin-lx/duhui-workshop · MIT 开源", "🐙", new View.OnClickListener() {
            @Override public void onClick(View v) { openExternalUrl(GITHUB_REPO_URL); }
        }));
        wrap.addView(makeListCard("GitHub Releases", "源码发布版与历史版本安装包", "📦", new View.OnClickListener() {
            @Override public void onClick(View v) { openExternalUrl(GITHUB_RELEASES_URL); }
        }));
        wrap.addView(makeListCard("大都会官网", SITE_HOME_URL + " · 游戏与工坊官网", "🏠", new View.OnClickListener() {
            @Override public void onClick(View v) { openExternalUrl(SITE_HOME_URL); }
        }));
        wrap.addView(makeListCard("官网作品条款", "创意工坊投稿与授权规则", "📜", new View.OnClickListener() {
            @Override public void onClick(View v) { openExternalUrl(SITE_TERMS_URL); }
        }));
        wrap.addView(makeListCard("官网隐私政策", "大都会官网隐私说明", "🔐", new View.OnClickListener() {
            @Override public void onClick(View v) { openExternalUrl(SITE_PRIVACY_URL); }
        }));
    }

    private void buildMinePage() {
        pageMine = new ScrollView(this);
        pageMine.setVerticalScrollBarEnabled(false);
        pageMine.setClipToPadding(false);
        mineList = new LinearLayout(this);
        mineList.setOrientation(LinearLayout.VERTICAL);
        mineList.setPadding(0, 0, 0, pageBottomPad(112));
        pageMine.addView(mineList, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        rebuildMine();
    }

    private void rebuildMine() {
        mineList.removeAllViews();
        TextView mineSettings = glassChip("设置", false, new View.OnClickListener() {
            @Override public void onClick(View v) { openSettingsPage(); }
        });
        mineList.addView(pageHeader("我的", "收藏、记录与下载 · 数据仅存本机", mineSettings));
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(dp(18), dp(2), dp(18), 0);
        mineList.addView(wrap);

        wrap.addView(makeMineHeroCard());

        addSectionTitle(wrap, "作品管理");
        wrap.addView(makeListCard("修改已发布作品", "输入管理码，更新标题、说明、资产包或封面", "✏️", new View.OnClickListener() {
            @Override public void onClick(View v) { openEditWorkDialog(); }
        }));

        addSectionTitle(wrap, "我的内容");
        wrap.addView(makeListCard("我的收藏", "已收藏 " + getFavs().length() + " 个作品与城市", "⭐", new View.OnClickListener() {
            @Override public void onClick(View v) { openFavoritesDialog(); }
        }));
        wrap.addView(makeListCard("最近浏览", "最近看过 " + getHistory().length() + " 个作品与城市", "🕘", new View.OnClickListener() {
            @Override public void onClick(View v) { openHistoryDialog(); }
        }));
        wrap.addView(makeListCard("本地 3D 预览", "离线预览已下载 / 已导入模型", "🧊", new View.OnClickListener() {
            @Override public void onClick(View v) { openLocalModelsDialog(); }
        }));
        wrap.addView(makeListCard("本地资产", modelCacheSummary() + " · 扫描 ZIP / GLB", "📦", new View.OnClickListener() {
            @Override public void onClick(View v) { openLocalAssetsDialog(); }
        }));
        wrap.addView(makeListCard("下载管理", "查看、安装或删除已下载的安装包", "⬇️", new View.OnClickListener() {
            @Override public void onClick(View v) { openDownloadManagerDialog(); }
        }));
        wrap.addView(makeListCard("软件历史版本", "下载都会工坊旧版本安装包", "🕘", new View.OnClickListener() {
            @Override public void onClick(View v) { openAppVersionsDialog(); }
        }));
        wrap.addView(makeListCard("粘贴链接打开", "识别剪贴板里的 noban.ca/p/… 链接", "🔗", new View.OnClickListener() {
            @Override public void onClick(View v) { openLinkFromClipboard(); }
        }));

        TextView foot = new LTextView(this);
        foot.setText("版本 " + ownVersionName() + "  ·  数据来源 noban.ca\n本软件无后台服务器，所有设置、收藏与记录仅保存在本机");
        foot.setTextColor(SUB);
        foot.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        foot.setGravity(Gravity.CENTER);
        foot.setLineSpacing(dp(3), 1.05f);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.leftMargin = dp(4); flp.topMargin = dp(14); flp.bottomMargin = dp(10);
        wrap.addView(foot, flp);
    }

    // ============================================================ 独立设置页（不塞进「我的」）
    private void closeSettingsPage() {
        if (settingsOverlay != null) {
            try { root.removeView(settingsOverlay); } catch (Exception ignored) { }
            settingsOverlay = null;
        }
    }

    private void openSettingsPage() {
        closeSettingsPage();
        final FrameLayout overlay = new FrameLayout(this);
        settingsOverlay = overlay;
        if ("none".equals(customBgType) && uiGradient) {
            Drawable ag = ambientGradientBg();
            if (ag != null) overlay.setBackground(ag); else overlay.setBackgroundColor(bgBaseColor);
        } else {
            overlay.setBackgroundColor(withAlpha(bgBaseColor, "none".equals(customBgType) ? 0xFF : 0xE6));
        }
        overlay.setClickable(true);
        overlay.setElevation(dp(20));
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        overlay.addView(col, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(14 + contentSidePaddingDp()), dp(6), dp(16 + contentSidePaddingDp()), dp(4));
        TextView back = glassChip("‹ 返回", false, new View.OnClickListener() {
            @Override public void onClick(View v) { closeSettingsPage(); }
        });
        top.addView(back);
        TextView title = new LTextView(this);
        title.setText("设置");
        title.setTextColor(INK); title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24); title.setTypeface(sansBold());
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = dp(12);
        top.addView(title, tlp);
        col.addView(top);

        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        sv.setClipToPadding(false);
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(dp(18 + contentSidePaddingDp()), dp(4), dp(18 + contentSidePaddingDp()), dp(24));
        sv.addView(wrap, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        col.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // 语言
        addSectionTitle(wrap, "语言与地区");
        wrap.addView(makeLanguageCard());

        // 屏幕与自定义
        addSectionTitle(wrap, "屏幕与自定义");
        wrap.addView(makeOrientationCard());
        wrap.addView(makeCustomBackgroundCard());

        // 外观
        addSectionTitle(wrap, "外观");
        wrap.addView(makeLayoutPickerCard());
        wrap.addView(makeThemePickerCard());
        wrap.addView(makeSpecialUiGradientCard());
        wrap.addView(makeUiScaleCard());

        // 通用与存储
        addSectionTitle(wrap, "通用与存储");
        java.util.List<View> g1 = new java.util.ArrayList<View>();
        g1.add(makeGridCard("清理图片缓存", "清空缩略图与预览图缓存", new View.OnClickListener() {
            @Override public void onClick(View v) {
                ImageLoader.get(MainActivity.this).clearDisk();
                toast("图片缓存已清除");
            }
        }));
        g1.add(makeGridCard("模型缓存管理", modelCacheSummary(), new View.OnClickListener() {
            @Override public void onClick(View v) { openModelCacheDialog(); }
        }));
        g1.add(makeGridCard("崩溃日志", crashLogSummary(), new View.OnClickListener() {
            @Override public void onClick(View v) { openCrashLogDialog(); }
        }));
        g1.add(makeGridCard("刷新全部内容", "重新加载首页与工坊数据", new View.OnClickListener() {
            @Override public void onClick(View v) {
                homeLoaded = false; wsLoaded = false; wsPage = 1;
                loadHome(true); loadWorkshop(1);
                toast("已刷新首页与工坊");
            }
        }));
        addMenuGrid(wrap, g1);

        // 更新
        addSectionTitle(wrap, "更新");
        java.util.List<View> g2 = new java.util.ArrayList<View>();
        g2.add(makeGridCard("检查软件更新", "检测都会工坊新版本并内置更新", new View.OnClickListener() {
            @Override public void onClick(View v) { checkAppUpdate(false); }
        }));
        g2.add(makeGridCard("检查游戏更新", "对比已安装《大都会》与官网版本", new View.OnClickListener() {
            @Override public void onClick(View v) { checkUpdate(); }
        }));
        addMenuGrid(wrap, g2);

        // 隐私与权限
        addSectionTitle(wrap, "隐私与权限");
        java.util.List<View> g3 = new java.util.ArrayList<View>();
        g3.add(makeGridCard("授权管理", permissionSummaryText(), new View.OnClickListener() {
            @Override public void onClick(View v) { showPermissionManagerDialog(); }
        }));
        g3.add(makeGridCard("用户协议与风险提示", "服务条款、使用风险与禁止行为", new View.OnClickListener() {
            @Override public void onClick(View v) { showTermsDialog(); }
        }));
        g3.add(makeGridCard("隐私协议", "信息收集、权限与你的权利", new View.OnClickListener() {
            @Override public void onClick(View v) { showPrivacyPolicy(); }
        }));
        g3.add(makeGridCard("免责声明", "非官方、内容来源与责任范围", new View.OnClickListener() {
            @Override public void onClick(View v) { showDisclaimerDialog(); }
        }));
        g3.add(makeGridCard("开源许可协议", "MIT License · 源码使用与分发规则", new View.OnClickListener() {
            @Override public void onClick(View v) { showAgreementDialog("开源许可协议", OPEN_SOURCE_TEXT); }
        }));
        g3.add(makeGridCard("版权与内容授权", "作品归属、平台许可与侵权处理", new View.OnClickListener() {
            @Override public void onClick(View v) { showAgreementDialog("版权与内容授权声明", COPYRIGHT_TEXT); }
        }));
        g3.add(makeGridCard("第三方服务说明", "noban.ca、GitHub 与外部链接", new View.OnClickListener() {
            @Override public void onClick(View v) { showAgreementDialog("第三方服务说明", THIRD_PARTY_TEXT); }
        }));
        addMenuGrid(wrap, g3);

        // 开源与地址
        addSectionTitle(wrap, "开源与地址");
        java.util.List<View> g3b = new java.util.ArrayList<View>();
        g3b.add(makeGridCard("GitHub 开源仓库", "Linxin-lx/duhui-workshop · MIT 开源", new View.OnClickListener() {
            @Override public void onClick(View v) { openExternalUrl(GITHUB_REPO_URL); }
        }));
        g3b.add(makeGridCard("GitHub Releases", "源码发布版与历史版本安装包", new View.OnClickListener() {
            @Override public void onClick(View v) { openExternalUrl(GITHUB_RELEASES_URL); }
        }));
        g3b.add(makeGridCard("大都会官网", "noban.ca · 游戏与工坊官网", new View.OnClickListener() {
            @Override public void onClick(View v) { openExternalUrl(SITE_HOME_URL); }
        }));
        g3b.add(makeGridCard("官网作品条款", "创意工坊投稿与授权规则", new View.OnClickListener() {
            @Override public void onClick(View v) { openExternalUrl(SITE_TERMS_URL); }
        }));
        g3b.add(makeGridCard("官网隐私政策", "大都会官网隐私说明", new View.OnClickListener() {
            @Override public void onClick(View v) { openExternalUrl(SITE_PRIVACY_URL); }
        }));
        addMenuGrid(wrap, g3b);

        // 数据
        addSectionTitle(wrap, "数据备份");
        java.util.List<View> g4 = new java.util.ArrayList<View>();
        g4.add(makeGridCard("导出备份", "收藏、浏览历史与设置保存为 JSON 文件", new View.OnClickListener() {
            @Override public void onClick(View v) { exportBackup(); }
        }));
        g4.add(makeGridCard("导入备份", "从备份文件恢复本机收藏与设置", new View.OnClickListener() {
            @Override public void onClick(View v) { chooseBackup(); }
        }));
        addMenuGrid(wrap, g4);

        // 关于与帮助
        addSectionTitle(wrap, "关于与帮助");
        java.util.List<View> g5 = new java.util.ArrayList<View>();
        g5.add(makeGridCard("关于都会工坊", "版本 " + ownVersionName() + " · 非官方客户端", new View.OnClickListener() {
            @Override public void onClick(View v) { showAbout(); }
        }));
        g5.add(makeGridCard("软件更新日志", "查看各版本更新内容", new View.OnClickListener() {
            @Override public void onClick(View v) { showChangelogDialog(); }
        }));
        g5.add(makeGridCard("工坊指南", "资产格式、上传规则与可复制示例", new View.OnClickListener() {
            @Override public void onClick(View v) { openGuideDialog(); }
        }));
        g5.add(makeGridCard("常见问题", "检查不到更新、导入失败、3D 预览等", new View.OnClickListener() {
            @Override public void onClick(View v) { showFaqDialog(); }
        }));
        g5.add(makeGridCard("问题反馈（GitHub）", "BUG / 闪退 / 功能建议 · 直达 GitHub Issues", new View.OnClickListener() {
            @Override public void onClick(View v) { openGitHubFeedback(); }
        }));
        g5.add(makeGridCard("联系软件作者", "都会工坊作者 QQ：" + AUTHOR_QQ, new View.OnClickListener() {
            @Override public void onClick(View v) { showContactAuthorDialog(); }
        }));
        g5.add(makeGridCard("官方内容与社区", "游戏下载、公告、官方 QQ 群", new View.OnClickListener() {
            @Override public void onClick(View v) { closeSettingsPage(); showTab("info"); }
        }));
        addMenuGrid(wrap, g5);
        collapseSettingsSections(wrap);

        FrameLayout.LayoutParams olp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        if (isLandscapeUi()) { olp.leftMargin = dp(78); olp.bottomMargin = navBarHeight(); }
        olp.topMargin = statusBarHeight();
        root.addView(overlay, olp);
    }

    /** 将设置页的 9 个小分区归并为 4 个可展开的大分类，避免一打开就是一长串内容。 */
    private void collapseSettingsSections(LinearLayout wrap) {
        final String[] allTitles = {"语言与地区", "屏幕与自定义", "外观", "通用与存储", "数据备份", "更新", "关于与帮助", "隐私与权限", "开源与地址"};
        int n = wrap.getChildCount();
        java.util.List<String> titles = new java.util.ArrayList<String>();
        java.util.List<java.util.List<View>> blocks = new java.util.ArrayList<java.util.List<View>>();
        java.util.List<View> cur = null;
        for (int i = 0; i < n; i++) {
            View v = wrap.getChildAt(i);
            String sec = sectionRowTitle(v, allTitles);
            if (sec != null) {
                if (cur != null) blocks.add(cur);
                cur = new java.util.ArrayList<View>();
                titles.add(sec);
            }
            if (cur != null) cur.add(v);
        }
        if (cur != null) blocks.add(cur);
        wrap.removeAllViews();

        final String[][] cats = {
                {"外观与显示", "主题色 · 特殊 UI 渐变 · 布局 · 屏幕方向 · 语言", "语言与地区", "屏幕与自定义", "外观"},
                {"通用与数据", "缓存 · 下载安装包 · 备份与恢复", "通用与存储", "数据备份"},
                {"更新与关于", "软件/游戏更新 · 更新日志 · 工坊指南 · FAQ", "更新", "关于与帮助"},
                {"协议与开源", "隐私权限 · 协议条款 · GitHub 与官网", "隐私与权限", "开源与地址"}
        };
        for (int ci = 0; ci < cats.length; ci++) {
            final LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(glassBg(16));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.bottomMargin = dp(12);
            card.setLayoutParams(clp);

            final LinearLayout body = new LinearLayout(this);
            body.setOrientation(LinearLayout.VERTICAL);
            body.setPadding(0, 0, 0, dp(4));
            final TextView arrow = new LTextView(this);
            arrow.setText("▸");
            arrow.setTextColor(SUB);
            arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            arrow.setGravity(Gravity.CENTER);

            LinearLayout head = new LinearLayout(this);
            head.setOrientation(LinearLayout.HORIZONTAL);
            head.setGravity(Gravity.CENTER_VERTICAL);
            head.setPadding(dp(16), dp(14), dp(16), dp(14));
            LinearLayout hcol = new LinearLayout(this);
            hcol.setOrientation(LinearLayout.VERTICAL);
            TextView ht = new LTextView(this);
            ht.setText(cats[ci][0]);
            ht.setTextColor(INK); ht.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f); ht.setTypeface(sansBold());
            hcol.addView(ht);
            TextView hs = new LTextView(this);
            hs.setText(cats[ci][1]);
            hs.setTextColor(SUB); hs.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            hs.setMaxLines(1); hs.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams hslp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hslp.topMargin = dp(3);
            hcol.addView(hs, hslp);
            head.addView(hcol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(dp(28), dp(28));
            alp.leftMargin = dp(8);
            head.addView(arrow, alp);

            // 把属于该分类的原有分区与卡片装入展开内容
            for (int ti = 0; ti < titles.size(); ti++) {
                boolean belongs = false;
                for (int k = 2; k < cats[ci].length; k++) if (cats[ci][k].equals(titles.get(ti))) { belongs = true; break; }
                if (!belongs) continue;
                java.util.List<View> blk = blocks.get(ti);
                for (int bi = 0; bi < blk.size(); bi++) {
                    View v = blk.get(bi);
                    android.view.ViewParent vp = v.getParent();
                    if (vp instanceof ViewGroup) ((ViewGroup) vp).removeView(v);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    lp.topMargin = bi == 0 ? dp(2) : (v instanceof LinearLayout && sectionRowTitle(v, allTitles) != null ? dp(8) : 0);
                    lp.bottomMargin = (v instanceof LinearLayout && sectionRowTitle(v, allTitles) != null) ? 0 : dp(10);
                    body.addView(v, lp);
                }
            }
            boolean openFirst = ci == 0;
            body.setVisibility(openFirst ? View.VISIBLE : View.GONE);
            arrow.setText(openFirst ? "▾" : "▸");
            head.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    boolean show = body.getVisibility() != View.VISIBLE;
                    body.setVisibility(show ? View.VISIBLE : View.GONE);
                    arrow.setText(show ? "▾" : "▸");
                }
            });
            card.addView(head);
            card.addView(body);
            wrap.addView(card);
        }
    }

    private String sectionRowTitle(View v, String[] allTitles) {
        // 优先读取创建时写入的原始中文标签，避免切换繁体/英文后被翻译文案导致匹配失败
        if (v != null && v.getTag() instanceof String) {
            String tag = (String) v.getTag();
            for (String t : allTitles) if (t.equals(tag)) return tag;
        }
        if (!(v instanceof LinearLayout)) return null;
        LinearLayout row = (LinearLayout) v;
        if (row.getChildCount() != 2) return null;
        View tv = row.getChildAt(1);
        if (!(tv instanceof TextView)) return null;
        String txt = ((TextView) tv).getText().toString();
        for (String t : allTitles) if (t.equals(txt)) return txt;
        return null;
    }

    private View makeOrientationCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(16));
        card.setBackground(glassBg(16));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = dp(12);
        card.setLayoutParams(clp);
        TextView t = new LTextView(this);
        t.setText("屏幕方向与平板适配");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f); t.setTypeface(sansBold());
        card.addView(t);
        TextView sub = new LTextView(this);
        sub.setText("竖屏与横屏可随时切换；平板和横屏大屏会自动居中内容、限制最大宽度，工坊自动扩展到 4 列。");
        sub.setTextColor(SUB); sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        sub.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(4);
        card.addView(sub, slp);
        final String[] vals = {"auto", "portrait", "landscape"};
        final String[] names = {"跟随系统", "竖屏", "横屏"};
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(12);
        for (int i = 0; i < vals.length; i++) {
            final String v = vals[i];
            TextView chip = glassChip(names[i], orientationPref.equals(v), new View.OnClickListener() {
                @Override public void onClick(View vv) {
                    if (orientationPref.equals(v)) return;
                    orientationPref = v;
                    prefs.edit().putString("orientation", v).apply();
                    applyOrientationPreference();
                    toast("屏幕方向：" + ("auto".equals(v) ? "跟随系统" : ("portrait".equals(v) ? "竖屏" : "横屏")));
                    rebuildSettingsKeepOpen();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) lp.leftMargin = dp(8);
            row.addView(chip, lp);
        }
        card.addView(row, rlp);
        return card;
    }

    private View makeCustomBackgroundCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(16));
        card.setBackground(glassBg(16));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = dp(12);
        card.setLayoutParams(clp);
        TextView t = new LTextView(this);
        t.setText("自定义背景与界面透明度");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f); t.setTypeface(sansBold());
        card.addView(t);
        TextView sub = new LTextView(this);
        sub.setText("自由导入自己的图片或视频作为整个软件的背景，并调节背景遮罩和卡片不透明度；视频会静音循环播放，仅保存在本机。");
        sub.setTextColor(SUB); sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        sub.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(4);
        card.addView(sub, slp);

        // 醒目标注推荐比例
        TextView ratioTip = new LTextView(this);
        ratioTip.setText("推荐图片 / 视频比例：\n· 手机竖屏：9:16（如 1080×1920）  · 手机横屏：16:9（如 1920×1080）\n· 平板横屏：4:3 / 16:10  · 其他比例也可导入，会自动居中裁切铺满");
        ratioTip.setTextColor(INK);
        ratioTip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        ratioTip.setLineSpacing(dp(3), 1.05f);
        GradientDrawable rtg = new GradientDrawable();
        rtg.setColor(withAlpha(accent, dark ? 0x2A : 0x16));
        rtg.setCornerRadius(dp(12));
        rtg.setStroke(dp(1f), withAlpha(accent, 0x66));
        ratioTip.setBackground(rtg);
        ratioTip.setPadding(dp(12), dp(9), dp(12), dp(9));
        LinearLayout.LayoutParams rtplp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rtplp.topMargin = dp(10);
        card.addView(ratioTip, rtplp);

        int savedW = prefs.getInt("customBgW", 0), savedH = prefs.getInt("customBgH", 0);
        String dimTxt = (savedW > 0 && savedH > 0) ? (" · " + savedW + "×" + savedH + "（" + ratioLabel(savedW, savedH) + "）") : "";
        String curTxt = "image".equals(customBgType) ? ("当前背景：自定义图片" + dimTxt) : ("video".equals(customBgType) ? ("当前背景：自定义视频" + dimTxt) : "当前背景：默认纯色背景");
        TextView cur = new LTextView(this);
        cur.setText(curTxt);
        cur.setTextColor(accent); cur.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f); cur.setTypeface(sansMedium());
        LinearLayout.LayoutParams curlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        curlp.topMargin = dp(8);
        card.addView(cur, curlp);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams brlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        brlp.topMargin = dp(10);
        TextView pickImg = glassChip("选择背景图片", false, new View.OnClickListener() {
            @Override public void onClick(View v) { pickBackgroundFile(false); }
        });
        btnRow.addView(pickImg, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView pickVid = glassChip("选择背景视频", false, new View.OnClickListener() {
            @Override public void onClick(View v) { pickBackgroundFile(true); }
        });
        LinearLayout.LayoutParams vpl = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        vpl.leftMargin = dp(8);
        btnRow.addView(pickVid, vpl);
        card.addView(btnRow, brlp);

        TextView clear = glassChip("清除自定义背景，恢复默认纯色", false, new View.OnClickListener() {
            @Override public void onClick(View v) { clearCustomBackground(); }
        });
        clear.setTextColor(RED);
        LinearLayout.LayoutParams clrp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clrp.topMargin = dp(8);
        card.addView(clear, clrp);

        // 背景遮罩
        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams r1lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r1lp.topMargin = dp(14);
        TextView l1 = new LTextView(this);
        l1.setText("背景遮罩");
        l1.setTextColor(TXT_MUTED); l1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f); l1.setTypeface(sansMedium());
        row1.addView(l1, new LinearLayout.LayoutParams(dp(76), ViewGroup.LayoutParams.WRAP_CONTENT));
        SeekBar sb1 = new SeekBar(this);
        sb1.setMax(80); sb1.setProgress(Math.max(0, Math.min(80, bgDimPct)));
        sb1.setProgressTintList(ColorStateList.valueOf(accent));
        sb1.setThumbTintList(ColorStateList.valueOf(accent));
        sb1.setPadding(dp(8), 0, dp(8), 0);
        row1.addView(sb1, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView v1 = new LTextView(this);
        v1.setText(bgDimPct + "%"); v1.setTextColor(SUB); v1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f); v1.setGravity(Gravity.END);
        row1.addView(v1, new LinearLayout.LayoutParams(dp(46), ViewGroup.LayoutParams.WRAP_CONTENT));
        sb1.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!fromUser) return;
                bgDimPct = progress;
                v1.setText(progress + "%");
                prefs.edit().putInt("bgDimPct", progress).apply();
                if (customBgDim != null && customBgDim.getVisibility() == View.VISIBLE) customBgDim.setAlpha(progress / 100f);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });
        card.addView(row1, r1lp);

        // 卡片不透明度
        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        row2.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams r2lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r2lp.topMargin = dp(4);
        TextView l2 = new LTextView(this);
        l2.setText("界面不透明");
        l2.setTextColor(TXT_MUTED); l2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f); l2.setTypeface(sansMedium());
        row2.addView(l2, new LinearLayout.LayoutParams(dp(76), ViewGroup.LayoutParams.WRAP_CONTENT));
        SeekBar sb2 = new SeekBar(this);
        sb2.setMax(70); sb2.setProgress(Math.max(0, Math.min(70, uiOpacity - 30)));
        sb2.setProgressTintList(ColorStateList.valueOf(accent));
        sb2.setThumbTintList(ColorStateList.valueOf(accent));
        sb2.setPadding(dp(8), 0, dp(8), 0);
        row2.addView(sb2, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView v2 = new LTextView(this);
        v2.setText(uiOpacity + "%"); v2.setTextColor(SUB); v2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f); v2.setGravity(Gravity.END);
        row2.addView(v2, new LinearLayout.LayoutParams(dp(46), ViewGroup.LayoutParams.WRAP_CONTENT));
        sb2.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!fromUser) return;
                uiOpacity = progress + 30;
                v2.setText(uiOpacity + "%");
                prefs.edit().putInt("uiOpacity", uiOpacity).apply();
                invalidateAllViews(root);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { toast("界面不透明度：" + uiOpacity + "%"); }
        });
        card.addView(row2, r2lp);
        return card;
    }

    private void pickBackgroundFile(boolean video) {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType(video ? "video/*" : "image/*");
            String pickTitle = video ? "选择背景视频（推荐 9:16 竖屏 / 16:9 横屏）" : "选择背景图片（推荐 9:16 竖屏 / 16:9 横屏）";
            startActivityForResult(Intent.createChooser(i, pickTitle), video ? REQ_BG_VIDEO : REQ_BG_IMAGE);
        } catch (Exception e) { toast("无法打开文件选择器"); }
    }

    private View makeLanguageCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(16));
        card.setBackground(glassBg(16));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = dp(12);
        card.setLayoutParams(clp);
        TextView t = new LTextView(this);
        t.setText("界面语言");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f); t.setTypeface(sansBold());
        card.addView(t);
        TextView sub = new LTextView(this);
        sub.setText("默认跟随系统语言；切换后立即生效，不用重新安装；用户作品与官网页面保持原文");
        sub.setTextColor(SUB); sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(4);
        card.addView(sub, slp);
        String cur = prefs.getString("lang", "system");
        LinearLayout row = null;
        for (int i = 0; i < Lang.CODES.length; i++) {
            if (i % 3 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlp.topMargin = i == 0 ? dp(12) : dp(6);
                card.addView(row, rlp);
            }
            final String lk = Lang.CODES[i];
            TextView chip = glassChip(Lang.NAMES[i], cur.equals(lk), new View.OnClickListener() {
                @Override public void onClick(View v) { setAppLanguage(lk); }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i % 3 > 0) lp.leftMargin = dp(5);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            chip.setSingleLine(true);
            chip.setPadding(dp(4), dp(8), dp(4), dp(8));
            row.addView(chip, lp);
        }
        return card;
    }

    private void persistTheme() {
        prefs.edit().putInt("theme", themeIdx).putInt("hue", hue).putInt("sat", sat).putInt("bgIntensity", bgIntensity).putInt("darkMode", darkMode)
                .putBoolean("uiGradient", uiGradient).putBoolean("gradFollow", gradFollowAccent)
                .putInt("gradDir", gradDir).putInt("gradStrength", gradStrength)
                .putInt("gradStartColor", gradStartColor).putInt("gradEndColor", gradEndColor)
                .putInt("uiScale", Math.round(uiScale * 100f)).putInt("accentOverride", accentOverride).apply();
    }

    private Drawable softSwatch(int color, float radiusDp) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{withAlpha(color, 0xFF), withAlpha(color, 0x88)});
        g.setCornerRadius(dp(radiusDp));
        g.setStroke(dp(1.2f), 0xD9FFFFFF);
        return g;
    }

    private void applyThemeAndRebuild(String msg) {
        boolean reopenSettings = settingsOverlay != null;
        applyThemeColors();
        persistTheme();
        String tab = activeTab;
        buildUi();
        showTab(tab);
        if (reopenSettings) openSettingsPage();
        if (msg != null) toast(msg);
    }

    // ============================================================ 节日限定主题
    /** 首页节日音乐控制：只在节日主题开放时显示，可播放 / 关闭当前节日音乐。 */
    private TextView holidayPlayBtn = null, holidayStopBtn = null, holidayMusicState = null;

    private View makeHolidayMusicBar() {
        final HolidayTheme.Festival f = activeHoliday;
        if (f == null) return new View(this);
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(14), dp(9), dp(10), dp(9));
        bar.setBackground(glassBg(18));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.leftMargin = dp(16); blp.rightMargin = dp(16); blp.bottomMargin = dp(8);
        bar.setLayoutParams(blp);

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        TextView title = new LTextView(this);
        title.setText("♪ 节日音乐");
        title.setTextColor(INK); title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f); title.setTypeface(sansBold());
        info.addView(title);
        holidayMusicState = new LTextView(this);
        holidayMusicState.setText(HolidayMusic.isPlaying() ? "正在播放" : "已关闭");
        holidayMusicState.setTextColor(SUB); holidayMusicState.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(2);
        info.addView(holidayMusicState, slp);
        bar.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        holidayPlayBtn = new LTextView(this);
        holidayPlayBtn.setText("▶ 播放音乐");
        holidayPlayBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        holidayPlayBtn.setTypeface(sansBold());
        holidayPlayBtn.setGravity(Gravity.CENTER);
        holidayPlayBtn.setPadding(dp(11), dp(7), dp(11), dp(7));
        holidayPlayBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (HolidayMusic.isPlaying() && f.id.equals(HolidayMusic.playingId())) {
                    toast("正在播放节日音乐");
                    refreshHolidayMusicUi();
                    return;
                }
                boolean ok = HolidayMusic.play(f.id);
                refreshHolidayMusicUi();
                toast(ok ? "开始播放节日音乐" : "音频初始化失败");
            }
        });
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        plp.leftMargin = dp(6);
        bar.addView(holidayPlayBtn, plp);

        holidayStopBtn = new LTextView(this);
        holidayStopBtn.setText("🔇 关闭音乐");
        holidayStopBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        holidayStopBtn.setTypeface(sansBold());
        holidayStopBtn.setGravity(Gravity.CENTER);
        holidayStopBtn.setPadding(dp(11), dp(7), dp(11), dp(7));
        holidayStopBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                boolean was = HolidayMusic.isPlaying();
                HolidayMusic.stop();
                refreshHolidayMusicUi();
                toast(was ? "已关闭节日音乐" : "节日音乐本来就是关闭状态");
            }
        });
        LinearLayout.LayoutParams stlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stlp.leftMargin = dp(6);
        bar.addView(holidayStopBtn, stlp);
        refreshHolidayMusicUi();
        return bar;
    }

    private void refreshHolidayMusicUi() {
        boolean playing = HolidayMusic.isPlaying();
        if (holidayMusicState != null) {
            holidayMusicState.setText(playing ? "正在播放" : "已关闭");
            holidayMusicState.setTextColor(playing ? accent : SUB);
        }
        if (holidayPlayBtn != null) {
            holidayPlayBtn.setText(playing ? "♪ 播放中" : "▶ 播放音乐");
            if (playing) {
                GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{accent, shade(accent, 0.72f)});
                g.setCornerRadius(dp(14));
                holidayPlayBtn.setTextColor(Color.WHITE);
                holidayPlayBtn.setBackground(pressableBg(g, 0x33FFFFFF));
            } else {
                holidayPlayBtn.setTextColor(accent);
                holidayPlayBtn.setBackground(pressable(glassBg(14)));
            }
        }
        if (holidayStopBtn != null) {
            holidayStopBtn.setTextColor(playing ? RED : SUB);
            holidayStopBtn.setBackground(pressable(glassBg(14)));
        }
    }

    /** 外观自定义：低饱和预设 + 色相 / 饱和度 / 背景浓度滑块。 */
    private View makeThemePickerCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(12));
        card.setBackground(glassBg(16));
        card.setElevation(dp(0));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = dp(12);
        card.setLayoutParams(clp);

        TextView t = new LTextView(this);
        t.setText("主题色与外观");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f); t.setTypeface(sansBold());
        card.addView(t);
        TextView sub = new LTextView(this);
        sub.setText("简约风界面 · 浅色 / 深色与主题色可自由搭配");
        sub.setTextColor(SUB); sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(4);
        card.addView(sub, slp);

        // 深浅色模式
        LinearLayout modeRow = new LinearLayout(this);
        modeRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams mrlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mrlp.topMargin = dp(12);
        final String[] modeNames = {"跟随系统", "浅色", "深色"};
        final int[] modeVals = {0, 1, 2};
        for (int i = 0; i < 3; i++) {
            final int mv = modeVals[i];
            TextView chip = glassChip(modeNames[i], darkMode == mv, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    darkMode = mv;
                    prefs.edit().putInt("darkMode", darkMode).apply();
                    applyPalette();
                    applyThemeColors();
                    applySystemBarIcons();
                    String tab = activeTab;
                    buildUi();
                    showTab(tab);
                    toast("外观模式：" + modeNames[mv]);
                }
            });
            LinearLayout.LayoutParams clp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) clp2.leftMargin = dp(8);
            modeRow.addView(chip, clp2);
        }
        card.addView(modeRow, mrlp);

        // 预设：迷你界面预览卡（背景 + 卡片 + 按钮），不再使用大椭圆 + 小圆点
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(12);
        for (int i = 0; i < PRESET_NAMES.length; i++) {
            final int idx = i;
            final boolean selected = idx == themeIdx;
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER_HORIZONTAL);
            FrameLayout preview = new FrameLayout(this);
            preview.setClipToOutline(true);
            GradientDrawable pbg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                    new int[]{hsv(PRESET_HUE[idx], PRESET_SAT[idx] + 8, 82), hsv(PRESET_HUE[idx], PRESET_SAT[idx] + 18, 52)});
            pbg.setCornerRadius(dp(10));
            pbg.setStroke(dp(selected ? 2f : 1f), selected ? accent : 0x33FFFFFF);
            preview.setBackground(pbg);
            // 迷你卡片
            View miniCard = new View(this);
            GradientDrawable mcg = new GradientDrawable();
            mcg.setColor(0xCCFFFFFF);
            mcg.setCornerRadius(dp(3));
            preview.addView(miniCard, new FrameLayout.LayoutParams(dp(26), dp(15), Gravity.TOP | Gravity.START));
            FrameLayout.LayoutParams mclp = (FrameLayout.LayoutParams) miniCard.getLayoutParams();
            mclp.leftMargin = dp(6); mclp.topMargin = dp(6);
            // 迷你按钮
            View miniBtn = new View(this);
            GradientDrawable mbg = new GradientDrawable();
            mbg.setColor(hsv(PRESET_HUE[idx], PRESET_SAT[idx] + 14, 96));
            mbg.setCornerRadius(dp(4));
            miniBtn.setBackground(mbg);
            FrameLayout.LayoutParams mblp = new FrameLayout.LayoutParams(dp(20), dp(6), Gravity.BOTTOM | Gravity.END);
            mblp.rightMargin = dp(6); mblp.bottomMargin = dp(6);
            preview.addView(miniBtn, mblp);
            if (selected) {
                TextView tick = new LTextView(this);
                tick.setText("✓");
                tick.setTextColor(Color.WHITE);
                tick.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
                tick.setTypeface(sansBold());
                tick.setGravity(Gravity.CENTER);
                GradientDrawable tg = new GradientDrawable();
                tg.setShape(GradientDrawable.OVAL);
                tg.setColor(accent);
                tick.setBackground(tg);
                FrameLayout.LayoutParams tlp = new FrameLayout.LayoutParams(dp(14), dp(14), Gravity.TOP | Gravity.END);
                tlp.topMargin = dp(3); tlp.rightMargin = dp(3);
                preview.addView(tick, tlp);
            }
            item.addView(preview, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(42)));
            TextView nm = new LTextView(this);
            nm.setText(PRESET_NAMES[idx]);
            nm.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            nm.setTypeface(selected ? sansBold() : sansMedium());
            nm.setTextColor(selected ? accent : TXT_MUTED);
            nm.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            nlp.topMargin = dp(5);
            item.addView(nm, nlp);
            item.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    hue = PRESET_HUE[idx]; sat = PRESET_SAT[idx]; themeIdx = idx; accentOverride = 0;
                    if (activeHoliday != null) prefs.edit().putString("holidayThemeDismissed", activeHoliday.id).apply();
                    applyThemeColors();
                    applyThemeAndRebuild("已切换：" + PRESET_NAMES[idx]);
                }
            });
            LinearLayout.LayoutParams itlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) itlp.leftMargin = dp(5);
            row.addView(item, itlp);
        }
        card.addView(row, rlp);

        // 预览
        LinearLayout prevRow = new LinearLayout(this);
        prevRow.setOrientation(LinearLayout.HORIZONTAL);
        prevRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        plp.topMargin = dp(14);
        View sw = new View(this);
        sw.setBackground(softSwatch(accent, 13));
        prevRow.addView(sw, new LinearLayout.LayoutParams(dp(38), dp(38)));
        LinearLayout pcol = new LinearLayout(this);
        pcol.setOrientation(LinearLayout.VERTICAL);
        TextView pl = new LTextView(this);
        pl.setText(themeIdx >= 0 ? ("预设 · " + PRESET_NAMES[themeIdx]) : "自定义配色");
        pl.setTextColor(INK); pl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f); pl.setTypeface(sansBold());
        pcol.addView(pl);
        TextView hex = new LTextView(this);
        hex.setText(String.format("#%06X", accent & 0xFFFFFF));
        hex.setTextColor(SUB); hex.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        hex.setTypeface(Typeface.MONOSPACE);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = dp(2);
        pcol.addView(hex, hlp);
        LinearLayout.LayoutParams pclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        pclp.leftMargin = dp(10);
        prevRow.addView(pcol, pclp);
        card.addView(prevRow, plp);

        addThemeSlider(card, "色相", 0, 359, hue, pl, hex, sw);
        addThemeSlider(card, "饱和度", 1, 80, Math.max(0, sat - 8), pl, hex, sw);
        return card;
    }

    /** 特殊 UI：渐变外观（可开关、方向、强度、跟随主题色或自定义起止色）。 */
    private View makeSpecialUiGradientCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(14));
        card.setBackground(glassBg(16));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = dp(12);
        card.setLayoutParams(clp);

        TextView title = new LTextView(this);
        title.setText("特殊 UI · 渐变");
        title.setTextColor(INK); title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f); title.setTypeface(sansBold());
        card.addView(title);
        TextView sub = new LTextView(this);
        sub.setText("默认简约纯色；开启后背景与卡片使用柔和渐变，可自定义颜色与方向");
        sub.setTextColor(SUB); sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(4);
        card.addView(sub, slp);

        LinearLayout styleRow = new LinearLayout(this);
        styleRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams styleLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        styleLp.topMargin = dp(12);
        final String[] styleNames = {"简约纯色", "特殊渐变"};
        for (int i = 0; i < 2; i++) {
            final boolean on = (i == 1) == uiGradient;
            TextView chip = glassChip(styleNames[i], on, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    uiGradient = !uiGradient;
                    if (!uiGradient && activeHoliday != null) prefs.edit().putString("holidayThemeDismissed", activeHoliday.id).apply();
                    applyThemeAndRebuild(uiGradient ? "已开启特殊 UI 渐变" : "已恢复简约纯色");
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i == 1) lp.leftMargin = dp(8);
            styleRow.addView(chip, lp);
        }
        card.addView(styleRow, styleLp);

        // 渐变预设：经典主题渐变 + 当前节日限定渐变（如圣诞红绿）
        TextView presetLabel = new LTextView(this);
        presetLabel.setText("渐变预设");
        presetLabel.setTextColor(TXT_MUTED); presetLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f); presetLabel.setTypeface(sansMedium());
        LinearLayout.LayoutParams plblp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        plblp.topMargin = dp(12);
        card.addView(presetLabel, plblp);

        java.util.List<String[]> gPresets = new java.util.ArrayList<String[]>();
        gPresets.add(new String[]{"雾蓝渐变", "0", String.valueOf(0xFF9BB8F0), String.valueOf(0xFF5B7CC4)});
        gPresets.add(new String[]{"暖砂渐变", "1", String.valueOf(0xFFF0D0AE), String.valueOf(0xFFC28F6E)});
        gPresets.add(new String[]{"松石渐变", "2", String.valueOf(0xFF9DDFD5), String.valueOf(0xFF4E9A92)});
        gPresets.add(new String[]{"藕紫渐变", "3", String.valueOf(0xFFD2C2F0), String.valueOf(0xFF8A78B8)});
        gPresets.add(new String[]{"樱粉渐变", "4", String.valueOf(0xFFF4C3D3), String.valueOf(0xFFC27C96)});
        gPresets.add(new String[]{"石墨渐变", "5", String.valueOf(0xFFC3CCD8), String.valueOf(0xFF606B7C)});
        if (activeHoliday != null) {
            boolean isXmas = "xmas".equals(activeHoliday.id) || "xmasEve".equals(activeHoliday.id);
            int hc1 = isXmas ? (dark ? 0xFFB95C68 : 0xFFC96A72) : activeHoliday.accent(dark);
            int hc2 = isXmas ? (dark ? 0xFF4F8F6B : 0xFF6FA98A) : HolidayTheme.secondary(activeHoliday, dark);
            String hn = isXmas ? "圣诞红绿渐变" : activeHoliday.name + "限定渐变";
            gPresets.add(new String[]{"★ " + hn, "holiday", String.valueOf(hc1), String.valueOf(hc2)});
        }
        HorizontalScrollView gHs = new HorizontalScrollView(this);
        gHs.setHorizontalScrollBarEnabled(false);
        LinearLayout gRow = new LinearLayout(this);
        gRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams ghlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ghlp.topMargin = dp(6);
        for (int gi = 0; gi < gPresets.size(); gi++) {
            final String[] gp = gPresets.get(gi);
            final int gc1 = Integer.parseInt(gp[2]);
            final int gc2 = Integer.parseInt(gp[3]);
            boolean gsel = uiGradient && !gradFollowAccent && gradStartColor == gc1 && gradEndColor == gc2;
            LinearLayout gitem = new LinearLayout(this);
            gitem.setOrientation(LinearLayout.VERTICAL);
            gitem.setGravity(Gravity.CENTER_HORIZONTAL);
            View gpv = new View(this);
            GradientDrawable gdg = new GradientDrawable(gradDirection(gradDir), new int[]{gc1, gc2});
            gdg.setCornerRadius(dp(10));
            gdg.setStroke(dp(gsel ? 2.2f : 1f), gsel ? INK : 0x33FFFFFF);
            gpv.setBackground(gdg);
            gitem.addView(gpv, new LinearLayout.LayoutParams(dp(96), dp(46)));
            TextView gn = new LTextView(this);
            gn.setText(gp[0]);
            gn.setTextColor(gsel ? accent : SUB);
            gn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            gn.setTypeface(gsel ? sansBold() : sansMedium());
            gn.setSingleLine(true);
            gn.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams gnlp = new LinearLayout.LayoutParams(dp(104), ViewGroup.LayoutParams.WRAP_CONTENT);
            gnlp.topMargin = dp(4);
            gitem.addView(gn, gnlp);
            gitem.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    uiGradient = true;
                    gradFollowAccent = false;
                    gradStartColor = gc1;
                    gradEndColor = gc2;
                    gradDir = 2;
                    gradStrength = 56;
                    accentOverride = gc1;
                    themeIdx = -1;
                    if (activeHoliday != null && !"holiday".equals(gp[1])) prefs.edit().putString("holidayThemeDismissed", activeHoliday.id).apply();
                    applyThemeAndRebuild("已应用渐变：" + gp[0]);
                }
            });
            LinearLayout.LayoutParams gilp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (gi > 0) gilp.leftMargin = dp(8);
            gRow.addView(gitem, gilp);
        }
        gHs.addView(gRow);
        card.addView(gHs, ghlp);

        // 实时预览条
        View preview = new View(this);
        int pc1 = uiGradient ? gradStartColor : accent;
        int pc2 = uiGradient ? gradEndColor : shade(accent, 0.72f);
        GradientDrawable pg = new GradientDrawable(gradDirection(gradDir), new int[]{pc1, pc2});
        pg.setCornerRadius(dp(12));
        pg.setStroke(dp(1f), dark ? 0x33FFFFFF : 0x22000000);
        preview.setBackground(pg);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54));
        plp.topMargin = dp(12);
        card.addView(preview, plp);

        // 渐变方向
        LinearLayout dirRow = new LinearLayout(this);
        dirRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams drlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        drlp.topMargin = dp(10);
        final String[] dirNames = {"上→下", "左→右", "斜向"};
        for (int i = 0; i < 3; i++) {
            final int dv = i;
            TextView chip = glassChip(dirNames[i], gradDir == i, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    gradDir = dv;
                    persistTheme();
                    applyThemeAndRebuild("渐变方向：" + dirNames[dv]);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) lp.leftMargin = dp(8);
            dirRow.addView(chip, lp);
        }
        card.addView(dirRow, drlp);

        // 跟随主题色 / 自定义
        LinearLayout srcRow = new LinearLayout(this);
        srcRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams srlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        srlp.topMargin = dp(10);
        TextView follow = glassChip("跟随主题色", gradFollowAccent, new View.OnClickListener() {
            @Override public void onClick(View v) {
                gradFollowAccent = true;
                applyThemeAndRebuild("渐变跟随当前主题色");
            }
        });
        TextView custom = glassChip("自定义颜色", !gradFollowAccent, new View.OnClickListener() {
            @Override public void onClick(View v) {
                gradFollowAccent = false;
                applyThemeAndRebuild("已切换到自定义渐变颜色，可在下方选择起止色");
            }
        });
        srcRow.addView(follow, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams clp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        clp2.leftMargin = dp(8);
        srcRow.addView(custom, clp2);
        card.addView(srcRow, srlp);

        addGradientSwatchRow(card, "起始色", true);
        addGradientSwatchRow(card, "结束色", false);

        // 强度
        LinearLayout strRow = new LinearLayout(this);
        strRow.setOrientation(LinearLayout.HORIZONTAL);
        strRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams strlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        strlp.topMargin = dp(8);
        TextView sl = new LTextView(this);
        sl.setText("渐变强度");
        sl.setTextColor(TXT_MUTED); sl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f); sl.setTypeface(sansMedium());
        strRow.addView(sl, new LinearLayout.LayoutParams(dp(74), ViewGroup.LayoutParams.WRAP_CONTENT));
        final SeekBar sb = new SeekBar(this);
        sb.setMax(100);
        sb.setProgress(gradStrength);
        sb.setProgressTintList(ColorStateList.valueOf(accent));
        sb.setThumbTintList(ColorStateList.valueOf(accent));
        final TextView val = new LTextView(this);
        val.setText(String.valueOf(gradStrength));
        val.setTextColor(SUB); val.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        val.setGravity(Gravity.END);
        strRow.addView(sb, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        strRow.addView(val, new LinearLayout.LayoutParams(dp(36), ViewGroup.LayoutParams.WRAP_CONTENT));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                gradStrength = progress;
                val.setText(String.valueOf(progress));
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) {
                persistTheme();
                applyThemeAndRebuild("渐变强度：" + gradStrength);
            }
        });
        card.addView(strRow, strlp);
        return card;
    }

    private GradientDrawable.Orientation gradDirection(int d) {
        if (d == 1) return GradientDrawable.Orientation.LEFT_RIGHT;
        if (d == 2) return GradientDrawable.Orientation.TL_BR;
        return GradientDrawable.Orientation.TOP_BOTTOM;
    }

    private void addGradientSwatchRow(LinearLayout parent, final String label, final boolean isStart) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(8);
        TextView l = new LTextView(this);
        l.setText(label);
        l.setTextColor(TXT_MUTED); l.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f); l.setTypeface(sansMedium());
        row.addView(l, new LinearLayout.LayoutParams(dp(56), ViewGroup.LayoutParams.WRAP_CONTENT));
        for (int i = 0; i < GRAD_COLORS.length; i++) {
            final int c = GRAD_COLORS[i];
            boolean sel = (isStart ? gradStartColor : gradEndColor) == c;
            FrameLayout sw = new FrameLayout(this);
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            g.setColor(c);
            g.setStroke(dp(sel ? 2.4f : 1f), sel ? INK : 0x44FFFFFF);
            sw.setBackground(g);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(24), 1f);
            if (i > 0) lp.leftMargin = dp(4);
            sw.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    gradFollowAccent = false;
                    if (isStart) gradStartColor = c; else gradEndColor = c;
                    applyThemeAndRebuild(label + "已更新");
                }
            });
            row.addView(sw, lp);
        }
        parent.addView(row, rlp);
    }

    /** 界面比例大小：缩放整体间距、字号外的控件与卡片尺寸，横屏/竖屏立即生效。 */
    private View makeUiScaleCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(16), dp(16));
        card.setBackground(glassBg(16));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = dp(12);
        card.setLayoutParams(clp);
        TextView t = new LTextView(this);
        t.setText("界面比例大小");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f); t.setTypeface(sansBold());
        card.addView(t);
        TextView sub = new LTextView(this);
        sub.setText("调整整体控件尺寸与间距；横屏手机、平板都适用，立即生效");
        sub.setTextColor(SUB); sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(4);
        card.addView(sub, slp);
        final String[] names = {"紧凑 85%", "标准 100%", "舒适 115%", "大号 130%"};
        final int[] vals = {85, 100, 115, 130};
        int cur = Math.round(uiScale * 100f);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(12);
        for (int i = 0; i < vals.length; i++) {
            final int v = vals[i];
            boolean sel = Math.abs(cur - v) < 3;
            TextView chip = glassChip(names[i], sel, new View.OnClickListener() {
                @Override public void onClick(View view) {
                    uiScale = v / 100f;
                    applyThemeAndRebuild("界面比例：" + v + "%");
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) lp.leftMargin = dp(6);
            row.addView(chip, lp);
        }
        card.addView(row, rlp);
        return card;
    }

    private void addThemeSlider(LinearLayout parent, String label, final int key, final int max, int value,
                                final TextView pl, final TextView hex, final View sw) {
        final int init = key == 1 ? value + 8 : value;
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(6);
        TextView l = new LTextView(this);
        l.setText(label);
        l.setTextColor(TXT_MUTED);
        l.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        l.setTypeface(sansMedium());
        row.addView(l, new LinearLayout.LayoutParams(dp(62), ViewGroup.LayoutParams.WRAP_CONTENT));
        final SeekBar sb = new SeekBar(this);
        sb.setMax(max);
        sb.setProgress(Math.min(max, init));
        sb.setProgressTintList(ColorStateList.valueOf(accent));
        sb.setThumbTintList(ColorStateList.valueOf(accent));
        sb.setPadding(dp(8), 0, dp(8), 0);
        row.addView(sb, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView val = new LTextView(this);
        val.setText(key == 2 ? (init + "%") : String.valueOf(init));
        val.setTextColor(SUB);
        val.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        val.setGravity(Gravity.END);
        row.addView(val, new LinearLayout.LayoutParams(dp(42), ViewGroup.LayoutParams.WRAP_CONTENT));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!fromUser) return;
                val.setText(key == 2 ? (progress + "%") : String.valueOf(progress));
                if (key == 0) { hue = progress; themeIdx = -1; }
                else if (key == 1) { sat = progress + 8; themeIdx = -1; }
                else { bgIntensity = progress; }
                applyThemeColors();
                sw.setBackground(softSwatch(accent, 13));
                hex.setText(String.format("#%06X", accent & 0xFFFFFF));
                pl.setText(themeIdx >= 0 ? ("预设 · " + PRESET_NAMES[themeIdx]) : "自定义配色");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) {
                applyThemeAndRebuild(null);
            }
        });
        parent.addView(row, rlp);
    }

    /** 我的页顶部个人主卡：头像 + 本机数据统计。 */
    private View makeMineHeroCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        boolean landMine = isLandscapeUi();
        card.setPadding(dp(landMine ? 12 : 16), dp(landMine ? 10 : 16), dp(landMine ? 12 : 16), dp(landMine ? 8 : 12));
        card.setBackground(glassBg(22));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = landMine ? dp(8) : dp(14);
        card.setLayoutParams(clp);

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView avatar = new LTextView(this);
        avatar.setText("M");
        avatar.setTextColor(Color.WHITE);
        avatar.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21f);
        avatar.setTypeface(sansBlack());
        avatar.setGravity(Gravity.CENTER);
        GradientDrawable ag = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{accent, shade(accent, 0.68f)});
        ag.setShape(GradientDrawable.OVAL);
        avatar.setBackground(ag);
        avatar.setElevation(dp(1));
        int avSize = landMine ? 38 : 50;
        top.addView(avatar, new LinearLayout.LayoutParams(dp(avSize), dp(avSize)));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        hlp.leftMargin = dp(12);
        TextView t = new LTextView(this);
        t.setText("我的");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f); t.setTypeface(sansBold());
        head.addView(t);
        TextView sub = new LTextView(this);
        sub.setText("收藏、记录与下载 · 数据仅存本机");
        sub.setTextColor(SUB); sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(3);
        head.addView(sub, slp);
        top.addView(head, hlp);
        card.addView(top);

        View divider = new View(this);
        divider.setBackgroundColor(dark ? 0x18FFFFFF : 0x12000000);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        dlp.topMargin = landMine ? dp(7) : dp(12); dlp.bottomMargin = landMine ? dp(2) : dp(4);
        card.addView(divider, dlp);

        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.HORIZONTAL);
        stats.addView(makeStatCell(String.valueOf(getFavs().length()), "我的收藏", new View.OnClickListener() {
            @Override public void onClick(View v) { openFavoritesDialog(); }
        }), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        stats.addView(makeStatDivider());
        stats.addView(makeStatCell(String.valueOf(getHistory().length()), "最近浏览", new View.OnClickListener() {
            @Override public void onClick(View v) { openHistoryDialog(); }
        }), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        stats.addView(makeStatDivider());
        stats.addView(makeStatCell("v" + ownVersionName(), "都会工坊", new View.OnClickListener() {
            @Override public void onClick(View v) { showAbout(); }
        }), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(stats);
        return card;
    }

    private View makeStatCell(String value, String label, View.OnClickListener l) {
        LinearLayout cell = new LinearLayout(this);
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setGravity(Gravity.CENTER);
        cell.setPadding(dp(4), dp(8), dp(4), dp(8));
        cell.setBackground(pressable(glassBg(12)));
        cell.setOnClickListener(l);
        TextView v = new LTextView(this);
        v.setText(value);
        v.setTextColor(accent); v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f); v.setTypeface(sansBlack());
        v.setGravity(Gravity.CENTER);
        cell.addView(v);
        TextView lb = new LTextView(this);
        lb.setText(label);
        lb.setTextColor(SUB); lb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        lb.setGravity(Gravity.CENTER);
        lb.setMaxLines(1); lb.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(2);
        cell.addView(lb, lp);
        return cell;
    }

    private View makeStatDivider() {
        View v = new View(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(8), dp(1));
        v.setLayoutParams(lp);
        return v;
    }

    /** 信息页顶部官方主卡：版本徽标 + 常用入口。 */
    private View makeInfoHeroCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(16));
        card.setBackground(heroBg(accent, shade(accent, dark ? 0.46f : 0.70f), 22));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = isLandscapeUi() ? dp(10) : dp(16);
        card.setLayoutParams(clp);
        if (isLandscapeUi()) card.setPadding(dp(18), dp(10), dp(18), dp(10));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        TextView t = new LTextView(this);
        t.setText("都会工坊");
        t.setTextColor(Color.WHITE); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f); t.setTypeface(sansBlack());
        titleCol.addView(t);
        TextView sub = new LTextView(this);
        sub.setText("官方内容 · 更新日志 · 社区 · 无后台本地应用");
        sub.setTextColor(0xD9FFFFFF); sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(4);
        titleCol.addView(sub, slp);
        row.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView badge = new LTextView(this);
        badge.setText("v" + ownVersionName());
        badge.setTextColor(accent); badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f); badge.setTypeface(sansBold());
        badge.setGravity(Gravity.CENTER);
        badge.setPadding(dp(11), dp(5), dp(11), dp(5));
        GradientDrawable bg = new GradientDrawable(); bg.setColor(Color.WHITE); bg.setCornerRadius(dp(14));
        badge.setBackground(bg);
        TextView dl = heroQuickChip("⬇  游戏下载", new View.OnClickListener() {
            @Override public void onClick(View v) { openDownloadOverlay(); }
        });
        TextView ch = heroQuickChip("🗒  软件更新日志", new View.OnClickListener() {
            @Override public void onClick(View v) { showChangelogDialog(); }
        });
        if (isLandscapeUi()) {
            // 横屏：标题 / 快捷按钮 / 版本号压成一行，避免横向卡片被拉得又宽又高
            dl.setPadding(dp(12), dp(7), dp(12), dp(7));
            ch.setPadding(dp(12), dp(7), dp(12), dp(7));
            LinearLayout.LayoutParams c1 = new LinearLayout.LayoutParams(dp(132), ViewGroup.LayoutParams.WRAP_CONTENT);
            LinearLayout.LayoutParams c2 = new LinearLayout.LayoutParams(dp(156), ViewGroup.LayoutParams.WRAP_CONTENT);
            c1.leftMargin = dp(10); c2.leftMargin = dp(8);
            row.addView(dl, c1);
            row.addView(ch, c2);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.leftMargin = dp(10);
            row.addView(badge, blp);
            card.addView(row);
            return card;
        }
        row.addView(badge);
        card.addView(row);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.topMargin = dp(14);
        LinearLayout.LayoutParams c1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        LinearLayout.LayoutParams c2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        c2.leftMargin = dp(10);
        actions.addView(dl, c1);
        actions.addView(ch, c2);
        card.addView(actions, alp);
        return card;
    }

    private TextView heroQuickChip(String label, View.OnClickListener l) {
        TextView tv = new LTextView(this);
        tv.setText(label);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tv.setTypeface(sansBold());
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(dp(8), dp(10), dp(8), dp(10));
        tv.setBackground(pressableBg(solidPill(0x26FFFFFF, 15), 0x38FFFFFF));
        tv.setOnClickListener(l);
        return tv;
    }

    /** 单列图标卡片：左侧彩色图标块 + 标题/说明 + 圆形箭头。 */
    private View makeListCard(String title, String subtitle, String glyph, View.OnClickListener l) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(10), dp(10), dp(10), dp(10));
        card.setBackground(pressable(glassBg(16)));
        card.setMinimumHeight(dp(64));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        card.setLayoutParams(lp);

        TextView icon = new LTextView(this);
        icon.setText(glyph);
        icon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        icon.setGravity(Gravity.CENTER);
        icon.setIncludeFontPadding(false);
        GradientDrawable ig = new GradientDrawable();
        ig.setColor(withAlpha(accent, dark ? 0x30 : 0x1C));
        ig.setCornerRadius(dp(14));
        icon.setBackground(ig);
        card.addView(icon, new LinearLayout.LayoutParams(dp(38), dp(38)));

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = dp(12); tlp.rightMargin = dp(8);
        TextView t = new LTextView(this);
        t.setText(title);
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f); t.setTypeface(sansBold());
        t.setMaxLines(1); t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        texts.addView(t);
        TextView s = new LTextView(this);
        s.setText(subtitle);
        s.setTextColor(SUB); s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        s.setMaxLines(2); s.setEllipsize(android.text.TextUtils.TruncateAt.END);
        s.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(4);
        texts.addView(s, slp);
        card.addView(texts, tlp);

        TextView arrow = new LTextView(this);
        arrow.setText("›");
        arrow.setTextColor(accent);
        arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        arrow.setTypeface(sansBold());
        arrow.setGravity(Gravity.CENTER);
        arrow.setIncludeFontPadding(false);
        GradientDrawable ag = new GradientDrawable();
        ag.setColor(dark ? 0x14FFFFFF : 0x0D000000);
        ag.setShape(GradientDrawable.OVAL);
        arrow.setBackground(ag);
        card.addView(arrow, new LinearLayout.LayoutParams(dp(28), dp(28)));
        card.setOnClickListener(l);
        return card;
    }

    private View makeGridCard(String title, String subtitle, View.OnClickListener l) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(16), dp(14), dp(12), dp(14));
        card.setBackground(pressable(glassBg(16)));
        card.setMinimumHeight(dp(86));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = new LTextView(this);
        t.setText(title);
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f); t.setTypeface(sansBold());
        t.setMaxLines(1); t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        texts.addView(t);
        TextView s = new LTextView(this);
        s.setText(subtitle);
        s.setTextColor(SUB); s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        s.setMaxLines(2); s.setEllipsize(android.text.TextUtils.TruncateAt.END);
        s.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(6);
        texts.addView(s, slp);
        card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView arrow = new LTextView(this);
        arrow.setText("›");
        arrow.setTextColor(SUB);
        arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        arrow.setGravity(Gravity.CENTER);
        arrow.setIncludeFontPadding(false);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(dp(22), ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.leftMargin = dp(4);
        card.addView(arrow, alp);
        card.setOnClickListener(l);
        return card;
    }

    private void addSectionTitle(LinearLayout parent, String title) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setTag(title);
        View bar = new View(this);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(accent); bg.setCornerRadius(dp(2));
        bar.setBackground(bg);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(4), dp(16));
        row.addView(bar, blp);
        TextView t = new LTextView(this);
        t.setText(title);
        t.setTextColor(INK);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        t.setTypeface(sansBold());
        t.setLetterSpacing(0.02f);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.leftMargin = dp(8);
        row.addView(t, tlp);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(2); lp.topMargin = dp(16); lp.bottomMargin = dp(10);
        parent.addView(row, lp);
    }

    private void addMenuGrid(LinearLayout parent, java.util.List<View> cards) {
        int n = cards.size();
        for (int i = 0; i < n; i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = dp(10);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            LinearLayout.LayoutParams clp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            clp2.leftMargin = dp(10);
            row.addView(cards.get(i), clp);
            if (i + 1 < n) row.addView(cards.get(i + 1), clp2);
            else {
                View ph = new View(this);
                row.addView(ph, clp2);
            }
            parent.addView(row, rlp);
        }
    }

    private View makeMenuCard(String title, String subtitle, View.OnClickListener l) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(19), dp(15), dp(15), dp(15));
        card.setBackground(pressable(glassBg(16)));
        card.setElevation(dp(0));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(12);
        card.setLayoutParams(lp);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = new LTextView(this);
        t.setText(title);
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17); t.setTypeface(sansBold());
        texts.addView(t);
        TextView s = new LTextView(this);
        s.setText(subtitle);
        s.setTextColor(SUB); s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(4);
        texts.addView(s, slp);
        card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView arrow = new LTextView(this);
        arrow.setText("›");
        arrow.setTextColor(SUB);
        arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        card.addView(arrow);
        card.setOnClickListener(l);
        return card;
    }

    // ============================================================ 作品详情浮层
    private void openDetail(final String id, final boolean city) {
        closeDetail();
        detailId = id;
        curDetailTitle = ""; curDetailCity = city ? "1" : "0";
        detailOverlay = new FrameLayout(this);
        // 高于底部导航，避免导航栏盖住详情页底部按钮；有自定义背景时半透明保留背景氛围
        detailOverlay.setElevation(dp(40));
        if ("none".equals(customBgType) && uiGradient) {
            Drawable ag2 = ambientGradientBg();
            if (ag2 != null) detailOverlay.setBackground(ag2); else detailOverlay.setBackgroundColor(bgBaseColor);
        } else {
            detailOverlay.setBackgroundColor(withAlpha(bgBaseColor, "none".equals(customBgType) ? 0xFF : 0xE6));
        }
        final LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        detailOverlay.addView(col, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // 顶栏
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        int detailLeftPad = 16 + contentSidePaddingDp() + (isLandscapeUi() ? 78 : 0);
        int detailRightPad = 16 + contentSidePaddingDp();
        top.setPadding(dp(detailLeftPad), dp(12) + statusBarHeight(), dp(detailRightPad), dp(8));
        TextView back = glassChip("‹ 返回", false, new View.OnClickListener() {
            @Override public void onClick(View v) { closeDetail(); }
        });
        back.setPadding(dp(14), dp(9), dp(16), dp(9));
        top.addView(back);
        TextView title = new LTextView(this);
        title.setText("作品详情");
        title.setTextColor(INK); title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18); title.setTypeface(sansBlack());
        title.setGravity(Gravity.CENTER);
        top.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        // 右侧：管理当前作品（管理码验证）+ 收藏
        TextView manageChip = glassChip("管理", false, new View.OnClickListener() {
            @Override public void onClick(View v) { openEditWorkDialog(id); }
        });
        manageChip.setPadding(dp(12), dp(9), dp(12), dp(9));
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.rightMargin = dp(6);
        top.addView(manageChip, mlp);
        favChip = glassChip("收藏", false, new View.OnClickListener() {
            @Override public void onClick(View v) { toggleFav(detailId, curDetailTitle, "1".equals(curDetailCity)); }
        });
        favChip.setPadding(dp(12), dp(9), dp(12), dp(9));
        top.addView(favChip);
        col.addView(top);

        final ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        final LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(detailLeftPad), dp(4), dp(detailRightPad), dp(28));
        scroll.addView(content, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        col.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // 初始 loading
        LinearLayout loading = new LinearLayout(this);
        loading.setGravity(Gravity.CENTER);
        loading.setPadding(0, dp(80), 0, 0);
        loading.setOrientation(LinearLayout.VERTICAL);
        loading.addView(new LoadingView(this, accent), new LinearLayout.LayoutParams(dp(34), dp(34)));
        TextView lt = new LTextView(this);
        lt.setText("正在加载作品…");
        lt.setTextColor(SUB); lt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        LinearLayout.LayoutParams ltlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ltlp.topMargin = dp(10);
        loading.addView(lt, ltlp);
        content.addView(loading);

        root.addView(detailOverlay, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        detailOverlay.setClickable(true);

        final Parsers.Detail[] res = new Parsers.Detail[1];
        runBg(new Runnable() {
            @Override public void run() {
                try {
                    String html = Net.getText(Net.BASE + "/p/" + id);
                    res[0] = Parsers.parseDetail(html, id);
                } catch (IOException e) {
                    throw new RuntimeException(e.getMessage());
                }
            }
        }, new Runnable() {
            @Override public void run() {
                if (detailOverlay == null || !id.equals(detailId)) return;
                renderDetail(col, content, res[0]);
            }
        }, new Runnable() {
            @Override public void run() {
                if (detailOverlay == null || !id.equals(detailId)) return;
                content.removeAllViews();
                TextView err = new LTextView(MainActivity.this);
                err.setText("加载失败，点击返回重试");
                err.setTextColor(RED);
                err.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                err.setPadding(0, dp(80), 0, 0);
                err.setGravity(Gravity.CENTER);
                err.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) { openDetail(id, city); }
                });
                content.addView(err);
            }
        });
    }

    private void renderDetail(final LinearLayout col, LinearLayout content, final Parsers.Detail d) {
        content.removeAllViews();
        previewBox = null; previewHint = null; previewSwitch = null;
        previewPack = null; previewGlbs = null; previewIdx = 0; previewDetailId = d.id;
        curDetailTitle = d.title == null ? "" : d.title;
        refreshFavChip();
        recordVisit(d.id, curDetailTitle, "1".equals(curDetailCity));
        if (!d.title.isEmpty()) {
            TextView title = new LTextView(this);
            title.setText(d.title);
            title.setTextColor(INK);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
            title.setTypeface(sansBlack());
            title.setLineSpacing(dp(2), 1f);
            content.addView(title);
        }
        StringBuilder meta = new StringBuilder();
        if (!d.author.isEmpty()) meta.append(d.author);
        if (!d.ver.isEmpty()) meta.append(meta.length() > 0 ? "  ·  " : "").append(d.ver);
        if (!d.time.isEmpty()) meta.append(meta.length() > 0 ? "  ·  " : "").append(d.time);
        if (!d.downloads.isEmpty()) meta.append(meta.length() > 0 ? "  ·  " : "").append(d.downloads);
        TextView metaTv = new LTextView(this);
        metaTv.setText(meta.toString());
        metaTv.setTextColor(TXT_SECONDARY);
        metaTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.topMargin = dp(8);
        content.addView(metaTv, mlp);

        LinearLayout actRow = new LinearLayout(this);
        actRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams arlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        arlp.topMargin = dp(10);
        final String shareUrl = Net.BASE + "/p/" + d.id;
        TextView share = glassChip("复制作品链接", false, new View.OnClickListener() {
            @Override public void onClick(View v) { copyText("作品链接", shareUrl); }
        });
        actRow.addView(share);
        TextView sysShare = glassChip("分享", false, new View.OnClickListener() {
            @Override public void onClick(View v) { systemShare(curDetailTitle, shareUrl); }
        });
        LinearLayout.LayoutParams sslp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sslp.leftMargin = dp(8);
        actRow.addView(sysShare, sslp);
        content.addView(actRow, arlp);

        if (!d.packageId.isEmpty()) {
            TextView pkg = new LTextView(this);
            pkg.setText("包 id  " + d.packageId);
            pkg.setTextColor(TXT_SECONDARY);
            pkg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            pkg.setTypeface(Typeface.MONOSPACE);
            pkg.setPadding(dp(12), dp(7), dp(12), dp(7));
            pkg.setBackground(pressable(glassBg(12)));
            final String pkgId = d.packageId;
            pkg.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { copyText("包 id", pkgId); }
            });
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            plp.topMargin = dp(10);
            content.addView(pkg, plp);
        }

        // 图片
        if (!d.images.isEmpty()) {
            for (int i = 0; i < d.images.size(); i++) {
                final String imgUrl = d.images.get(i);
                FrameLayout imgCard = new FrameLayout(this);
                imgCard.setBackground(glassBg(14));
                imgCard.setClipToOutline(true);
                imgCard.setElevation(dp(0));
                ImageView iv = new ImageView(this);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                iv.setBackgroundColor(PH_COLOR);
                imgCard.addView(iv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                ImageLoader.get(this).load(imgUrl, iv);
                LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(i == 0 ? 218 : 168));
                ilp.topMargin = dp(14);
                content.addView(imgCard, ilp);
            }
        }

        // 原生 3D 预览（资产作品）
        if (d.downloadUrl != null) {
            LinearLayout head = new LinearLayout(this);
            head.setOrientation(LinearLayout.HORIZONTAL);
            head.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hlp.topMargin = dp(18);
            LinearLayout hcol = new LinearLayout(this);
            hcol.setOrientation(LinearLayout.VERTICAL);
            TextView ht = new LTextView(this);
            ht.setText("3D 预览");
            ht.setTextColor(INK); ht.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17); ht.setTypeface(sansBlack());
            hcol.addView(ht);
            TextView hs = new LTextView(this);
            hs.setText("原生实时渲染 · 拖动旋转 · 双指缩放");
            hs.setTextColor(SUB); hs.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            LinearLayout.LayoutParams hslp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hslp.topMargin = dp(2);
            hcol.addView(hs, hslp);
            head.addView(hcol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            previewSwitch = new LTextView(this);
            previewSwitch.setText("换一栋");
            previewSwitch.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            previewSwitch.setTypeface(sansBold());
            previewSwitch.setTextColor(accent);
            previewSwitch.setPadding(dp(12), dp(7), dp(12), dp(7));
            previewSwitch.setBackground(pressable(glassBg(16)));
            previewSwitch.setVisibility(View.GONE);
            previewSwitch.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { switchPreviewModel(); }
            });
            head.addView(previewSwitch);
            content.addView(head, hlp);

            previewBox = new FrameLayout(this);
            previewBox.setBackground(glassBg(16));
            previewBox.setClipToOutline(true);
            previewBox.setElevation(dp(0));
            previewHint = new LTextView(this);
            boolean cachedGlb = !AutoImporter.listGlbs(AutoImporter.cachePackDir(this, d.id)).isEmpty();
            previewHint.setText(cachedGlb ? "◈\n\n本地已缓存 3D 模型\n点击即可离线预览 · 拖动旋转" : "◈\n\n点击加载 3D 模型\n拖动旋转 · 双指缩放\n下载后保存在本地，可离线预览");
            previewHint.setTextColor(TXT_MUTED);
            previewHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            previewHint.setGravity(Gravity.CENTER);
            previewHint.setLineSpacing(dp(3), 1f);
            previewBox.addView(previewHint, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            previewBox.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { start3dPreview(d); }
            });
            LinearLayout.LayoutParams pblp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(300));
            pblp.topMargin = dp(10);
            content.addView(previewBox, pblp);
        }

        if (!d.desc.isEmpty()) {
            TextView desc = new LTextView(this);
            desc.setText(d.desc);
            desc.setTextColor(TXT_BODY);
            desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
            desc.setLineSpacing(dp(4), 1.05f);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dlp.topMargin = dp(16);
            content.addView(desc, dlp);
        }

        // 建筑信息
        if (!d.buildings.isEmpty()) {
            TextView sh = new LTextView(this);
            sh.setText("包含建筑 " + d.buildings.size() + " 种");
            sh.setTextColor(INK); sh.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17); sh.setTypeface(sansBlack());
            LinearLayout.LayoutParams shlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            shlp.topMargin = dp(20);
            content.addView(sh, shlp);
            for (int i = 0; i < d.buildings.size(); i++) {
                Parsers.BldInfo b = d.buildings.get(i);
                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(dp(16), dp(13), dp(16), dp(13));
                card.setBackground(glassBg(14));
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                clp.topMargin = dp(10);
                TextView n = new LTextView(this);
                n.setText(b.name);
                n.setTextColor(INK); n.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15); n.setTypeface(sansBold());
                card.addView(n);
                addDetailLine(card, b.place);
                addDetailLine(card, b.spec);
                addDetailLine(card, b.model);
                if (!b.code.isEmpty()) addDetailLine(card, b.code);
                content.addView(card, clp);
            }
        }

        // 安装方法（资产）
        if (d.downloadUrl != null) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(16), dp(14), dp(16), dp(16));
            card.setBackground(glassBg(14));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.topMargin = dp(18);
            TextView h = new LTextView(this);
            h.setText("安装方法");
            h.setTextColor(INK); h.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16); h.setTypeface(sansBlack());
            card.addView(h);
            TextView body = new LTextView(this);
            body.setText("一键导入：点击下方「一键导入游戏」，客户端会先下载并检查资产包。\n· 数值 / 建筑内容包：写入 Android/data/com.metropolisdev.metropolis/files/Mods/<包 id>/，重启游戏即可生效。\n· 道路 / 路网模板：不会写入 Mods，而是保存到 下载/都会工坊/，请在游戏内对应的道路导入或创意工坊入口选择该文件。\n\n首次使用需允许「访问所有文件」；Android 11 以上若系统限制写入游戏目录，会改为调用系统文件夹授权。模型同时保存在本地，可离线做 3D 预览。新建筑可在游戏「服务 → 内容包」中手动摆放。");
            body.setTextColor(TXT_BODY); body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            body.setLineSpacing(dp(3), 1f);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.topMargin = dp(8);
            card.addView(body, blp);
            content.addView(card, clp);
        }

        // 底部操作条：下载并自动导入 + 仅存 ZIP
        if (d.downloadUrl != null) {
            FrameLayout bottomWrap = new FrameLayout(this);
            int bLeft = 16 + contentSidePaddingDp() + (isLandscapeUi() ? 78 : 0);
            int bRight = 16 + contentSidePaddingDp();
            bottomWrap.setPadding(dp(bLeft), dp(0), dp(bRight), dp(14) + navBarHeight());
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            TextView dl = new LTextView(this);
            dl.setText(importing ? "正在下载并导入…" : "一键导入游戏");
            dl.setTextColor(Color.WHITE);
            dl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            dl.setTypeface(sansBold());
            dl.setGravity(Gravity.CENTER);
            dl.setPadding(0, dp(14), 0, dp(14));
            dl.setBackground(pressable(accentPill(24)));
            dl.setElevation(dp(6));
            dl.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { autoImport(d); }
            });
            detailDlBtn = dl;
            row.addView(dl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView zip = glassChip("仅存 ZIP", false, new View.OnClickListener() {
                @Override public void onClick(View v) { startDownload(d); }
            });
            zip.setPadding(dp(14), dp(13), dp(14), dp(13));
            LinearLayout.LayoutParams zlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            zlp.leftMargin = dp(10);
            row.addView(zip, zlp);
            bottomWrap.addView(row, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            col.addView(bottomWrap);
        }
    }

    // ---------------- 3D 预览逻辑 ----------------
    private void start3dPreview(final Parsers.Detail d) {
        if (d.downloadUrl == null || previewBox == null) return;
        if (previewBox.getChildCount() > 0 && previewBox.getChildAt(0) instanceof ModelView) return; // 已加载
        if (previewHint != null) previewHint.setText("◈\n\n正在准备 3D 模型…\n已下载过会直接从本地读取，无需联网");
        final String wsId = d.id;
        final Object[] res = new Object[3];
        runBg(new Runnable() {
            @Override public void run() {
                try {
                    AutoImporter.Pack p = AutoImporter.ensurePack(MainActivity.this, wsId, d.downloadUrl, false);
                    res[0] = p;
                    if (p.glbs.isEmpty()) return;
                    for (int i = 0; i < p.glbs.size(); i++) {
                        try {
                            java.io.File gf = p.glbs.get(i);
                            if (gf.length() > 48L * 1024 * 1024) continue;
                            Glb.Model m = Glb.parse(Net.readAll(new FileInputStream(gf)), gf.getName());
                            res[0] = p; res[1] = m; res[2] = i;
                            break;
                        } catch (Throwable ignored) { }
                    }
                    if (res[1] == null) throw new RuntimeException("模型解析失败");
                } catch (Throwable e) {
                    throw new RuntimeException(e.getMessage() == null ? "模型解析失败" : e.getMessage());
                }
            }
        }, new Runnable() {
            @Override public void run() {
                if (!wsId.equals(detailId) || previewBox == null || res[1] == null) return;
                previewPack = (AutoImporter.Pack) res[0];
                previewGlbs = previewPack.glbs;
                previewIdx = (Integer) res[2];
                previewBox.setOnClickListener(null);
                previewBox.removeAllViews();
                modelView = new ModelView(MainActivity.this);
                previewBox.addView(modelView, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                modelView.setModel((Glb.Model) res[1]);
                try { modelView.onResume(); } catch (Exception ignored) { }
                if (previewSwitch != null && previewGlbs.size() > 1) {
                    previewSwitch.setText("换一栋 " + (previewIdx + 1) + "/" + previewGlbs.size());
                    previewSwitch.setVisibility(View.VISIBLE);
                }
            }
        }, new Runnable() {
            @Override public void run() {
                if (!wsId.equals(detailId)) return;
                AutoImporter.Pack p = (AutoImporter.Pack) res[0];
                if (p != null && p.glbs.isEmpty()) {
                    if (previewHint != null) previewHint.setText("◈\n\n此资产没有 3D 模型\n道路 / 数值 / 模板类资产无需 3D 预览");
                    if (previewBox != null) previewBox.setOnClickListener(null);
                    return;
                }
                if (previewHint != null) previewHint.setText("◈\n\n3D 预览加载失败，点击重试\n（首次加载需要联网下载资产包）");
            }
        });
    }

    private void switchPreviewModel() {
        if (previewGlbs == null || previewGlbs.size() <= 1 || modelView == null) return;
        final int next = (previewIdx + 1) % previewGlbs.size();
        final File f = previewGlbs.get(next);
        if (previewSwitch != null) previewSwitch.setText("解析中…");
        runBg(new Runnable() {
            @Override public void run() {
                try {
                    if (f.length() > 48L * 1024 * 1024) throw new IOException("模型文件超过 48MB");
                    final Glb.Model m = Glb.parse(Net.readAll(new FileInputStream(f)), f.getName());
                    ui.post(new Runnable() {
                        @Override public void run() {
                            if (modelView == null) return;
                            previewIdx = next;
                            modelView.setModel(m);
                            if (previewSwitch != null) previewSwitch.setText("换一栋 " + (next + 1) + "/" + previewGlbs.size());
                        }
                    });
                } catch (Throwable e) {
                    ui.post(new Runnable() {
                        @Override public void run() {
                            toast("这个模型解析失败，换下一个试试");
                            if (previewSwitch != null) previewSwitch.setText("换一栋 " + (previewIdx + 1) + "/" + previewGlbs.size());
                        }
                    });
                }
            }
        }, null, null);
    }

    // ---------------- 下载并真正自动导入游戏 Mods 目录 ----------------
    private boolean hasAllFilesAccess() {
        return Build.VERSION.SDK_INT < 30 || Environment.isExternalStorageManager();
    }

    /** 所有文件访问：也遵循「软件内先说明并同意 → 再进系统设置授权」。 */
    private void ensureAllFilesConsent(final String what, final Runnable onGranted) {
        if (hasAllFilesAccess()) { if (onGranted != null) onGranted.run(); return; }
        if (Build.VERSION.SDK_INT < 30) { if (onGranted != null) onGranted.run(); return; }
        if (prefs.getInt("allfiles_consent", 0) == 1) {
            pendingAllFilesAction = onGranted;
            requestAllFilesAccess();
            return;
        }
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(16));
        box.setBackground(glassBg(18));
        TextView t = new LTextView(this);
        t.setText("允许访问所有文件？");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19); t.setTypeface(sansBlack());
        box.addView(t);
        TextView d = new LTextView(this);
        d.setText("「" + what + "」需要读取已下载的本地模型，或把资产写入游戏目录。\n\n点「同意并继续」后，手机会再打开系统设置页面，请在那里手动开启「所有文件访问权限」。本应用不会扫描或上传你的其他文件，可随时在系统设置或「设置 → 授权管理」关闭。\n\n不开启也能正常浏览、搜索和选择单个文件。");
        d.setTextColor(TXT_BODY); d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        d.setLineSpacing(dp(4), 1.05f);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = dp(10);
        box.addView(d, dlp);
        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(16);
        TextView deny = new LTextView(this);
        deny.setText("暂不同意"); deny.setTextColor(TXT_MUTED); deny.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f); deny.setTypeface(sansMedium());
        deny.setGravity(Gravity.CENTER); deny.setPadding(dp(10), dp(13), dp(10), dp(13)); deny.setBackground(pressable(glassBg(16)));
        btns.addView(deny, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView allow = new LTextView(this);
        allow.setText("同意并继续"); allow.setTextColor(Color.WHITE); allow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f); allow.setTypeface(sansBold());
        allow.setGravity(Gravity.CENTER); allow.setPadding(dp(10), dp(13), dp(10), dp(13)); allow.setBackground(pressable(accentPill(16)));
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        alp.leftMargin = dp(10);
        btns.addView(allow, alp);
        box.addView(btns, blp);
        allow.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                prefs.edit().putInt("allfiles_consent", 1).putLong("allfiles_consent_at", System.currentTimeMillis()).apply();
                dlg.dismiss();
                pendingAllFilesAction = onGranted;
                requestAllFilesAccess();
            }
        });
        deny.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); toast("未开启所有文件访问权限，相关功能暂不可用"); }
        });
        dlg.setContentView(box);
        Window dw = dlg.getWindow(); if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) { WindowManager.LayoutParams lp = w2.getAttributes(); lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f); w2.setAttributes(lp); }
    }

    private void requestAllFilesAccess() {
        if (Build.VERSION.SDK_INT < 30) return;
        try {
            startActivity(new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:" + getPackageName())));
        } catch (Exception e) {
            try { startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)); } catch (Exception ignored) { }
        }
    }

    private void importImportedPackNow(final AutoImporter.Pack p) {
        if (p != null && p.hasRoads) {
            toast("正在保存道路包…");
            final AutoImporter.ImportResult[] rr = new AutoImporter.ImportResult[1];
            runBg(new Runnable() { @Override public void run() { rr[0] = AutoImporter.saveForGameImport(MainActivity.this, p, p.guessedId); } }, new Runnable() {
                @Override public void run() {
                    if (rr[0] != null && rr[0].ok) showSimpleDialog("道路包已保存", rr[0].message, "知道了", null);
                    else showSimpleDialog("保存失败", rr[0] == null ? "未知错误" : rr[0].message, null, null);
                }
            }, null);
            return;
        }
        if (!hasAllFilesAccess()) {
            ensureAllFilesConsent("将内容包写入游戏目录", new Runnable() { @Override public void run() { importImportedPackNow(p); } });
            return;
        }
        toast("正在导入到游戏…");
        final AutoImporter.ImportResult[] res = new AutoImporter.ImportResult[1];
        runBg(new Runnable() { @Override public void run() { res[0] = AutoImporter.importToGame(p, p.guessedId); } }, new Runnable() {
            @Override public void run() {
                AutoImporter.ImportResult r = res[0];
                if (r != null && r.ok) {
                    boolean installed = isGameInstalled();
                    showSimpleDialog("一键导入成功", r.message + "\n\n" + (installed ? "重启《大都会》后即可在游戏里使用新内容。" : "未检测到已安装的《大都会》，安装游戏后即可生效。"), installed ? "打开游戏" : "完成", installed ? new Runnable() { @Override public void run() { launchGame(); } } : null);
                } else {
                    showSimpleDialog("一键导入失败", r == null ? "未知错误" : r.message, null, null);
                }
            }
        }, null);
    }

    private void autoImport(final Parsers.Detail d) {
        if (importing) return;
        // 先下载并完成包体检查；真正写入游戏前再申请权限
        doAutoImport(d);
    }

    private void doAutoImport(final Parsers.Detail d) {
        importing = true;
        final TextView btn = detailDlBtn;
        if (btn != null) { btn.setAlpha(0.75f); btn.setText("正在下载并检查…"); }
        final AutoImporter.Inspection[] insRef = new AutoImporter.Inspection[1];
        final AutoImporter.Pack[] packRef = new AutoImporter.Pack[1];
        runBg(new Runnable() {
            @Override public void run() {
                try {
                    AutoImporter.Pack p = AutoImporter.ensurePack(MainActivity.this, d.id, d.downloadUrl, true);
                    packRef[0] = p;
                    insRef[0] = AutoImporter.inspectPack(p.packRoot);
                } catch (IOException e) {
                    throw new RuntimeException(e.getMessage());
                }
            }
        }, new Runnable() {
            @Override public void run() {
                final AutoImporter.Inspection ins = insRef[0];
                final AutoImporter.Pack p = packRef[0];
                if (ins == null || p == null) {
                    importing = false;
                    if (btn != null) { btn.setAlpha(1f); btn.setText("一键导入游戏"); }
                    showSimpleDialog("一键导入失败", "下载或解压资产包时出错，请检查网络后重试。", "重试", new Runnable() {
                        @Override public void run() { doAutoImport(d); }
                    });
                    return;
                }
                if (ins.hasError) {
                    importing = false;
                    if (btn != null) { btn.setAlpha(1f); btn.setText("一键导入游戏"); }
                    showSimpleDialog("导入前检查未通过", ins.summary() + "\n已阻止导入，请按上面提示修改资产包后重试。", "仅存 ZIP", new Runnable() {
                        @Override public void run() { startDownload(d); }
                    });
                    return;
                }
                if (ins.hasWarn) {
                    confirmImportWarnings(ins.summary(), new Runnable() {
                        @Override public void run() { doImportPack(d, p, btn); }
                    }, new Runnable() {
                        @Override public void run() {
                            importing = false;
                            if (btn != null) { btn.setAlpha(1f); btn.setText("一键导入游戏"); }
                        }
                    });
                    return;
                }
                doImportPack(d, p, btn);
            }
        }, new Runnable() {
            @Override public void run() {
                importing = false;
                if (btn != null) { btn.setAlpha(1f); btn.setText("一键导入游戏"); }
                showSimpleDialog("一键导入失败", "下载或解压资产包时出错，请检查网络后重试。", "重试", new Runnable() {
                    @Override public void run() { doAutoImport(d); }
                });
            }
        });
    }

    /** 检查只有警告时，让用户确认是否继续导入。 */
    private void confirmImportWarnings(String summary, final Runnable onContinue, final Runnable onCancel) {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(16));
        box.setBackground(glassBg(20));
        TextView t = new LTextView(this);
        t.setText("导入前检查：有警告");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20); t.setTypeface(sansBlack());
        box.addView(t);
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        TextView body = new LTextView(this);
        body.setText(summary);
        body.setTextColor(TXT_BODY); body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        body.setLineSpacing(dp(4), 1.03f);
        sv.addView(body, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (getResources().getDisplayMetrics().heightPixels * 0.32f));
        slp.topMargin = dp(10);
        box.addView(sv, slp);
        TextView tip = new LTextView(this);
        tip.setText("以上只是建议项，不影响继续导入。");
        tip.setTextColor(SUB); tip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(6);
        box.addView(tip, tlp);
        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(14);
        TextView cancel = miniBtn("取消", false);
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); if (onCancel != null) onCancel.run(); }
        });
        btns.addView(cancel, btnLp(0));
        TextView go = miniBtn("仍然导入", true);
        go.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); if (onContinue != null) onContinue.run(); }
        });
        btns.addView(go, btnLp(1));
        box.addView(btns, blp);
        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.90f);
            w2.setAttributes(lp);
        }
    }

    /** 检查通过后真正写入 Mods 目录；Android 11+ 直接写失败时自动改用系统文件夹授权。 */
    private void doImportPack(final Parsers.Detail d, final AutoImporter.Pack p, final TextView btn) {
        if (p != null && p.hasRoads) {
            // 道路不是放在 Mods：单独保存到公共下载目录，由游戏内对应入口导入
            final AutoImporter.ImportResult[] rr = new AutoImporter.ImportResult[1];
            runBg(new Runnable() {
                @Override public void run() { rr[0] = AutoImporter.saveForGameImport(MainActivity.this, p, d.packageId); }
            }, new Runnable() {
                @Override public void run() {
                    importing = false;
                    if (rr[0] != null && rr[0].ok) {
                        if (btn != null) { btn.setAlpha(1f); btn.setText("已保存 · 重新保存"); }
                        showSimpleDialog("道路包已保存", rr[0].message, "知道了", null);
                    } else {
                        if (btn != null) { btn.setAlpha(1f); btn.setText("一键导入游戏"); }
                        showSimpleDialog("保存失败", rr[0] == null ? "未知错误" : rr[0].message, "重试", new Runnable() {
                            @Override public void run() { doAutoImport(d); }
                        });
                    }
                }
            }, new Runnable() {
                @Override public void run() {
                    importing = false;
                    if (btn != null) { btn.setAlpha(1f); btn.setText("一键导入游戏"); }
                    showSimpleDialog("保存失败", "写入下载目录时出错，请确认已开启「所有文件访问权限」后重试。", "重试", new Runnable() {
                        @Override public void run() { doAutoImport(d); }
                    });
                }
            });
            return;
        }
        if (!hasAllFilesAccess()) {
            importing = false;
            if (btn != null) { btn.setAlpha(1f); btn.setText("一键导入游戏"); }
            ensureAllFilesConsent("将内容包写入游戏目录", new Runnable() {
                @Override public void run() { doImportPack(d, p, btn); }
            });
            return;
        }
        final AutoImporter.ImportResult[] res = new AutoImporter.ImportResult[1];
        runBg(new Runnable() {
            @Override public void run() {
                res[0] = AutoImporter.importToGame(p, d.packageId);
            }
        }, new Runnable() {
            @Override public void run() {
                onImportResult(d, p, btn, res[0], false);
            }
        }, new Runnable() {
            @Override public void run() {
                importing = false;
                if (btn != null) { btn.setAlpha(1f); btn.setText("一键导入游戏"); }
                showSimpleDialog("一键导入失败", "写入游戏 Mods 目录时出错，请确认已开启「所有文件访问权限」后重试。", "重试", new Runnable() {
                    @Override public void run() { doImportPack(d, p, btn); }
                });
            }
        });
    }

    private void onImportResult(final Parsers.Detail d, final AutoImporter.Pack p, final TextView btn, final AutoImporter.ImportResult r, boolean viaTree) {
        importing = false;
        if (btn != null) { btn.setAlpha(1f); btn.setText("已导入 · 重新导入"); }
        if (r != null && r.ok) {
            boolean installed = isGameInstalled();
            showSimpleDialog("一键导入成功", r.message + "\n\n导入前检查已通过。" + (installed ? "重启《大都会》后即可在游戏里使用新内容；模型也已保存在本地，可在「我的 → 本地 3D 预览」离线查看。" : "未检测到已安装的《大都会》，安装游戏后即可生效；模型已保存在本地，可离线 3D 预览。") + "\n\n目录：" + AutoImporter.modsDir().getAbsolutePath() + (viaTree ? "\n（通过系统文件夹授权写入）" : ""), installed ? "打开游戏" : "完成", installed ? new Runnable() {
                @Override public void run() { launchGame(); }
            } : null);
            return;
        }
        String msg = r == null ? "未知错误" : r.message;
        if (!viaTree && Build.VERSION.SDK_INT >= 30) {
            // 先尝试之前已经授权过的 Mods 文件夹
            String savedTree = prefs.getString("modsTreeUri", null);
            if (savedTree != null && !savedTree.isEmpty()) {
                try { doTreeImport(d, p, btn, Uri.parse(savedTree)); return; } catch (Exception ignored) { }
            }
            pendingTreePack = p; pendingTreeDetail = d; pendingTreeBtn = btn;
            showSafFolderGuide(msg);
            return;
        }
        if (viaTree) {
            showSimpleDialog("一键导入失败", msg + "\n\n请确认授权的是 Mods 文件夹，或取消后直接点页面底部「仅存 ZIP」手动解压。", "重新选择文件夹", new Runnable() {
                @Override public void run() { launchModsTreePicker(); }
            });
        }
    }

    private void showSafFolderGuide(String reason) {
        showSimpleDialog("需要授权 Mods 文件夹",
                "检测到已经开启「所有文件访问权限」，但 Android 11 及以上系统仍可能限制应用直接写入其他应用的 Android/data 目录。\n\n请点下面的按钮，在系统文件选择器中进入：\nAndroid/data/com.metropolisdev.metropolis/files/Mods\n然后点「使用此文件夹 / 允许」。也可以直接选择它的上一级 files 文件夹，应用会自动找 Mods。只需授权一次。\n\n原因：" + reason,
                "选择 Mods 文件夹", new Runnable() {
                    @Override public void run() { launchModsTreePicker(); }
                });
    }

    private void launchModsTreePicker() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            try {
                i.putExtra("android.content.extra.INITIAL_URI", Uri.parse("content://com.android.externalstorage.documents/document/primary%3AAndroid%2Fdata%2Fcom.metropolisdev.metropolis%2Ffiles%2FMods"));
            } catch (Exception ignored) { }
            startActivityForResult(i, REQ_MODS_TREE);
        } catch (Exception e) {
            toast("无法打开系统文件夹选择器：" + e.getMessage());
        }
    }

    private void doTreeImport(final Parsers.Detail d, final AutoImporter.Pack p, final TextView btn, final Uri treeUri) {
        importing = true;
        if (btn != null) { btn.setAlpha(0.75f); btn.setText("正在写入 Mods…"); }
        final AutoImporter.ImportResult[] res = new AutoImporter.ImportResult[1];
        runBg(new Runnable() {
            @Override public void run() {
                res[0] = AutoImporter.importToTree(MainActivity.this, p, d == null ? p.guessedId : d.packageId, treeUri);
            }
        }, new Runnable() {
            @Override public void run() {
                onImportResult(d, p, btn, res[0], true);
            }
        }, new Runnable() {
            @Override public void run() {
                onImportResult(d, p, btn, null, true);
            }
        });
    }

    private boolean isGameInstalled() {
        try {
            getPackageManager().getPackageInfo(AutoImporter.GAME_PKG, 0);
            return true;
        } catch (Exception e) { return false; }
    }

    private void launchGame() {
        Intent i = getPackageManager().getLaunchIntentForPackage(AutoImporter.GAME_PKG);
        if (i != null) {
            try { startActivity(i); } catch (Exception e) { toast("无法启动游戏"); }
        } else {
            toast("未检测到已安装的《大都会》");
        }
    }

    private void addDetailLine(LinearLayout card, String text) {
        if (text == null || text.isEmpty()) return;
        TextView tv = new LTextView(this);
        tv.setText(text);
        tv.setTextColor(TXT_SECONDARY);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(4);
        card.addView(tv, lp);
    }

    private void startDownload(final Parsers.Detail d) {
        try {
            String url = Net.BASE + d.downloadUrl;
            DownloadManager.Request req = new DownloadManager.Request(Uri.parse(url));
            req.setTitle((d.title.isEmpty() ? "工坊资产" : d.title) + ".zip");
            req.setDescription("都会工坊下载");
            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "metropolis_" + d.id + ".zip");
            DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
            if (dm != null) {
                dm.enqueue(req);
                toast("开始下载：" + (d.title.isEmpty() ? ("作品 " + d.id) : d.title));
            }
        } catch (Exception e) {
            toast("下载失败：" + e.getMessage());
        }
    }

    private void closeDetail() {
        if (modelView != null) {
            try { modelView.onPause(); } catch (Exception ignored) { }
            modelView = null;
        }
        previewBox = null; previewHint = null; previewSwitch = null;
        previewPack = null; previewGlbs = null; previewDetailId = null;
        detailDlBtn = null; favChip = null;
        if (detailOverlay != null) {
            root.removeView(detailOverlay);
            detailOverlay = null;
        }
        detailId = null;
    }

    // ============================================================ 文本 / 下载 / 关于 浮层
    private void openTextOverlay(String title, String body) {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(18), dp(20), dp(16));
        box.setBackground(glassBg(18));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView t = new LTextView(this);
        t.setText(title);
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20); t.setTypeface(sansBlack());
        top.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView close = glassChip("关闭", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } });
        top.addView(close);
        box.addView(top);

        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        TextView tv = new LTextView(this);
        tv.setText(body);
        tv.setTextColor(TXT_BODY);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        tv.setLineSpacing(dp(4), 1.02f);
        tv.setPadding(0, dp(12), 0, dp(6));
        sv.addView(tv);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        slp.topMargin = dp(6);
        box.addView(sv, slp);

        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.9f);
            lp.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.72f);
            w2.setAttributes(lp);
        }
    }

    private void openQqDialog() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(18), dp(20), dp(16));
        box.setBackground(glassBg(18));
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView t = new LTextView(this);
        t.setText("官方玩家 QQ 群");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20); t.setTypeface(sansBlack());
        top.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(glassChip("关闭", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } }));
        box.addView(top);
        TextView sub = new LTextView(this);
        sub.setText("官方共三个玩家群。官网目前只公布三群群号，一群、二群已满且群号未公开。");
        sub.setTextColor(SUB); sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        sub.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(6);
        box.addView(sub, slp);

        String[] names = {"官方一群", "官方二群", "官方三群"};
        String[] nums = {null, null, "361043728"};
        String[] status = {"已满", "已满", "可加入"};
        for (int i = 0; i < 3; i++) {
            final String num = nums[i];
            final String nm = names[i];
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(15), dp(13), dp(12), dp(13));
            card.setBackground(glassBg(18));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.topMargin = dp(10);
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            LinearLayout nameRow = new LinearLayout(this);
            nameRow.setOrientation(LinearLayout.HORIZONTAL);
            nameRow.setGravity(Gravity.CENTER_VERTICAL);
            TextView nt = new LTextView(this);
            nt.setText(names[i]);
            nt.setTextColor(INK); nt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f); nt.setTypeface(sansBold());
            nameRow.addView(nt);
            TextView badge = new LTextView(this);
            badge.setText(status[i]);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f); badge.setTypeface(sansBold());
            badge.setPadding(dp(7), dp(2), dp(7), dp(2));
            GradientDrawable bgd = new GradientDrawable();
            bgd.setCornerRadius(dp(8));
            if (num != null) { badge.setTextColor(accent); bgd.setColor(withAlpha(accent, 0x2E)); }
            else { badge.setTextColor(RED); bgd.setColor(withAlpha(RED, 0x26)); }
            badge.setBackground(bgd);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.leftMargin = dp(8);
            nameRow.addView(badge, blp);
            texts.addView(nameRow);
            TextView numTv = new LTextView(this);
            if (num != null) {
                numTv.setText(num);
                numTv.setTextColor(TXT_BODY); numTv.setTypeface(Typeface.MONOSPACE);
            } else {
                numTv.setText("群号未公开（官网仅展示三群）");
                numTv.setTextColor(SUB); numTv.setTypeface(sansMedium());
            }
            numTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            nlp.topMargin = dp(5);
            texts.addView(numTv, nlp);
            card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (num != null) {
                TextView cp = glassChip("复制群号", false, new View.OnClickListener() {
                    @Override public void onClick(View v) { copyText(nm + "群号", num); }
                });
                LinearLayout.LayoutParams cplp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                cplp.leftMargin = dp(8);
                card.addView(cp, cplp);
                card.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) { copyText(nm + "群号", num); }
                });
            } else {
                TextView full = new LTextView(this);
                full.setText("已满");
                full.setTextColor(SUB); full.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                card.addView(full);
            }
            box.addView(card, clp);
        }
        TextView foot = new LTextView(this);
        foot.setText("群状态与群号以官网 noban.ca 为准；如官方公布一群、二群群号，这里会同步更新。");
        foot.setTextColor(SUB); foot.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        foot.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = dp(12);
        box.addView(foot, flp);

        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.9f);
            w2.setAttributes(lp);
        }
    }

    private void openDownloadOverlay() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(16));
        box.setBackground(glassBg(18));
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView t = new LTextView(this);
        t.setText("游戏下载");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20); t.setTypeface(sansBlack());
        top.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(glassChip("关闭", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } }));
        box.addView(top);

        // 安卓区
        TextView aLabel = new LTextView(this);
        aLabel.setText("安卓版 · Android APK");
        aLabel.setTextColor(INK); aLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f); aLabel.setTypeface(sansBold());
        LinearLayout.LayoutParams alap = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alap.topMargin = dp(14);
        box.addView(aLabel, alap);
        TextView aSub = new LTextView(this);
        StringBuilder sb = new StringBuilder("最新版本 v").append(latestVersion);
        if (!latestDate.isEmpty()) sb.append(" · ").append(latestDate);
        if (!latestSize.isEmpty()) sb.append(" · ").append(latestSize);
        aSub.setText(sb.toString());
        aSub.setTextColor(SUB); aSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        LinearLayout.LayoutParams aslp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        aslp.topMargin = dp(3);
        box.addView(aSub, aslp);
        TextView androidBtn = new LTextView(this);
        androidBtn.setText("下载最新版  ·  v" + latestVersion);
        androidBtn.setTextColor(Color.WHITE);
        androidBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        androidBtn.setTypeface(sansBold());
        androidBtn.setGravity(Gravity.CENTER);
        androidBtn.setPadding(0, dp(13), 0, dp(13));
        androidBtn.setBackground(pressable(accentPill(22)));
        androidBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); downloadGame(); }
        });
        LinearLayout.LayoutParams ablp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ablp.topMargin = dp(10);
        box.addView(androidBtn, ablp);

        final Parsers.Release[][] relHolder = new Parsers.Release[1][];
        final int[] oldCount = {0};
        TextView oldBtn = new LTextView(this);
        oldBtn.setText("安卓历史版本 · 旧版 APK" + (oldCount[0] > 0 ? ("（" + oldCount[0] + " 个）") : ""));
        oldBtn.setTextColor(accent);
        oldBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        oldBtn.setTypeface(sansBold());
        oldBtn.setGravity(Gravity.CENTER);
        oldBtn.setPadding(0, dp(12), 0, dp(12));
        GradientDrawable obg = new GradientDrawable();
        obg.setCornerRadius(dp(22));
        obg.setColor(withAlpha(accent, 0x1C));
        obg.setStroke(dp(1.3f), withAlpha(accent, 0x99));
        oldBtn.setBackground(pressable(obg));
        oldBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); openVersionsDialog(); }
        });
        LinearLayout.LayoutParams oblp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        oblp.topMargin = dp(8);
        box.addView(oldBtn, oblp);

        // 苹果区
        TextView iLabel = new LTextView(this);
        iLabel.setText("苹果版 · iOS");
        iLabel.setTextColor(INK); iLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f); iLabel.setTypeface(sansBold());
        LinearLayout.LayoutParams ilab = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ilab.topMargin = dp(18);
        box.addView(iLabel, ilab);
        TextView iSub = new LTextView(this);
        iSub.setText("通过 TestFlight 安装；iOS 官方不提供历史版本安装包。");
        iSub.setTextColor(SUB); iSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        LinearLayout.LayoutParams islp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        islp.topMargin = dp(3);
        box.addView(iSub, islp);
        TextView iosBtn = new LTextView(this);
        iosBtn.setText("打开 TestFlight 下载 iOS 版");
        iosBtn.setTextColor(INK);
        iosBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        iosBtn.setTypeface(sansBold());
        iosBtn.setGravity(Gravity.CENTER);
        iosBtn.setPadding(0, dp(12), 0, dp(12));
        iosBtn.setBackground(pressable(glassBg(16)));
        iosBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://testflight.apple.com/join/2JW1v8gC")));
                } catch (Exception e) { toast("无法打开浏览器"); }
            }
        });
        LinearLayout.LayoutParams iolp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        iolp.topMargin = dp(10);
        box.addView(iosBtn, iolp);

        // 预取旧版数量更新按钮文案
        runBg(new Runnable() {
            @Override public void run() {
                try {
                    java.util.List<Parsers.Release> rs = Parsers.parseReleases(Net.getText(Net.BASE + "/versions"));
                    relHolder[0] = rs.toArray(new Parsers.Release[0]);
                    int n = 0;
                    for (Parsers.Release x : rs) if (!x.version.equals(latestVersion)) n++;
                    final int cnt = n;
                    ui.post(new Runnable() {
                        @Override public void run() {
                            oldBtn.setText("安卓历史版本 · 旧版 APK（" + cnt + " 个）›");
                        }
                    });
                } catch (Exception ignored) { }
            }
        }, null, null);

        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.88f);
            w2.setAttributes(lp);
        }
    }

    // ---------------- 历史版本列表（官方 /versions） ----------------
    // ============================================================ 软件历史版本
    private void openAppVersionsDialog() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(18), dp(20), dp(14));
        box.setBackground(glassBg(18));
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new LTextView(this);
        title.setText("都会工坊历史版本");
        title.setTextColor(INK); title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20); title.setTypeface(sansBlack());
        top.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(glassChip("关闭", false, new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); }
        }));
        box.addView(top);
        TextView tip = new LTextView(this);
        tip.setText("这里可以下载都会工坊旧版本安装包。旧版本仅供排查问题或对比界面使用；安装旧版前可能需要先卸载当前新版（安卓系统会阻止版本降级）。安装完成后安装包会自动删除。");
        tip.setTextColor(SUB); tip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tip.setLineSpacing(dp(2), 1.05f);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(8);
        box.addView(tip, tlp);

        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, dp(10), 0, dp(4));
        sv.addView(list, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final String[][] vers = {
                { "1.1.3", "当前版本", "", "自定义背景 / 横屏 / 平板适配 · 正在使用" },
                { "1.1.2", "历史版本", "https://aka.doubaocdn.com/s/8O5B7cDQyg", "上一版安装包 · 约 310 KB" },
                { "1.1.1", "历史版本", "https://aka.doubaocdn.com/s/jOzsD5uNXu", "旧版安装包 · 约 245 KB" },
                { "1.1.0", "历史版本", "https://aka.doubaocdn.com/s/9qSkhCcKBh", "早期安装包 · 约 237 KB" }
        };
        for (int i = 0; i < vers.length; i++) {
            final String ver = vers[i][0];
            final String url = vers[i][2];
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(14), dp(12), dp(14), dp(12));
            card.setBackground(glassBg(16));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.bottomMargin = dp(10);
            list.addView(card, clp);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            TextView tv = new LTextView(this);
            tv.setText("都会工坊 v" + ver + " · " + vers[i][1]);
            tv.setTextColor(INK); tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f); tv.setTypeface(sansBold());
            texts.addView(tv);
            TextView sub = new LTextView(this);
            sub.setText(vers[i][3]);
            sub.setTextColor(SUB); sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.topMargin = dp(2);
            texts.addView(sub, slp);
            row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (url.isEmpty()) {
                TextView cur = glassChip("当前版本", false, null);
                cur.setTextColor(SUB);
                row.addView(cur);
            } else {
                TextView dl = glassChip("下载", true, new View.OnClickListener() {
                    @Override public void onClick(View v) { dlg.dismiss(); downloadAppVersion(ver, url); }
                });
                row.addView(dl);
            }
            card.addView(row);
        }
        LinearLayout.LayoutParams slp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        slp2.topMargin = dp(4);
        box.addView(sv, slp2);
        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
            lp.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.62f);
            w2.setAttributes(lp);
        }
    }

    private void downloadAppVersion(final String ver, final String url) {
        ensureInstallConsent("都会工坊 v" + ver + " 历史版本安装包", new Runnable() {
            @Override public void run() {
                try {
                    String fn = "workshop_history_" + ver + "_" + System.currentTimeMillis() + ".apk";
                    File out = new File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fn);
                    DownloadManager.Request req = new DownloadManager.Request(Uri.parse(url));
                    req.setTitle("都会工坊 v" + ver + " 历史版本");
                    req.setDescription("都会工坊历史版本安装包");
                    req.setMimeType("application/vnd.android.package-archive");
                    req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                    req.setDestinationInExternalFilesDir(MainActivity.this, Environment.DIRECTORY_DOWNLOADS, fn);
                    DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
                    long id = dm.enqueue(req);
                    prefs.edit().putLong("appDlId", id).putString("appApkPath", out.getAbsolutePath()).apply();
                    toast("已开始下载 v" + ver + "，完成后请到「我的 → 下载管理」安装");
                } catch (Exception e) {
                    toast("开始下载失败：" + e.getMessage());
                }
            }
        });
    }

    // ============================================================ 修改已发布作品（管理码）
    private void openEditWorkDialog() { openEditWorkDialog(null); }

    private void openEditWorkDialog(String prefillId) {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(18), dp(20), dp(16));
        box.setBackground(glassBg(18));
        TextView title = new LTextView(this);
        title.setText("修改已发布作品");
        title.setTextColor(INK); title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20); title.setTypeface(sansBlack());
        box.addView(title);
        TextView tip = new LTextView(this);
        tip.setText("与官网一致：先输入作品链接或编号，再填写发布时设置的管理码。验证通过后即可修改标题、说明，并可选更换资产包或封面。管理码仅用于本次验证，不会保存在本机。");
        tip.setTextColor(SUB); tip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tip.setLineSpacing(dp(2), 1.05f);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(8);
        box.addView(tip, tlp);

        TextView l1 = new LTextView(this);
        l1.setText("作品链接或编号"); l1.setTextColor(INK); l1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f); l1.setTypeface(sansMedium());
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); lp1.topMargin = dp(14);
        box.addView(l1, lp1);
        final LEditText etId = new LEditText(this);
        etId.setHint("例如 1771 或 https://noban.ca/p/1771");
        if (prefillId != null && !prefillId.isEmpty()) etId.setText(prefillId);
        etId.setHintTextColor(TXT_HINT); etId.setTextColor(INK); etId.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        etId.setSingleLine(true); etId.setPadding(dp(12), dp(11), dp(12), dp(11));
        etId.setBackground(glassBg(12));
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); ilp.topMargin = dp(6);
        box.addView(etId, ilp);

        TextView l2 = new LTextView(this);
        l2.setText("管理码"); l2.setTextColor(INK); l2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f); l2.setTypeface(sansMedium());
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); lp2.topMargin = dp(12);
        box.addView(l2, lp2);
        final LEditText etKey = new LEditText(this);
        etKey.setHint("发布作品时设置的管理码（6-20 位）");
        etKey.setHintTextColor(TXT_HINT); etKey.setTextColor(INK); etKey.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        etKey.setSingleLine(true); etKey.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        etKey.setPadding(dp(12), dp(11), dp(12), dp(11));
        etKey.setBackground(glassBg(12));
        LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); klp.topMargin = dp(6);
        box.addView(etKey, klp);

        final TextView status = new LTextView(this);
        status.setTextColor(SUB); status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        status.setLineSpacing(dp(2), 1.05f);
        LinearLayout.LayoutParams stlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); stlp.topMargin = dp(8);
        box.addView(status, stlp);

        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(12);
        TextView cancel = glassChip("取消", false, new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); }
        });
        btns.addView(cancel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView verify = new LTextView(this);
        verify.setText("验证管理码");
        verify.setTextColor(Color.WHITE); verify.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f); verify.setTypeface(sansBold());
        verify.setGravity(Gravity.CENTER); verify.setPadding(dp(10), dp(12), dp(10), dp(12));
        verify.setBackground(pressable(accentPill(16)));
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.4f);
        vlp.leftMargin = dp(10);
        btns.addView(verify, vlp);
        box.addView(btns, blp);
        verify.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String raw = etId.getText().toString().trim();
                final String key = etKey.getText().toString().trim();
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)").matcher(raw);
                if (!m.find()) { status.setTextColor(RED); status.setText("请输入正确的作品链接或数字编号"); return; }
                if (key.isEmpty()) { status.setTextColor(RED); status.setText("请输入管理码"); return; }
                final String pid = m.group(1);
                status.setTextColor(SUB); status.setText("正在验证管理码，请稍候…");
                verify.setEnabled(false);
                final String[] out = new String[4];
                final String[] err = new String[1];
                runBg(new Runnable() {
                    @Override public void run() {
                        try {
                            Net.Resp page = Net.get(Net.BASE + "/p/" + pid);
                            if (page == null || page.code >= 400) throw new IOException("作品不存在或已下架");
                            String csrf = extractCsrf(page.body);
                            if (csrf.isEmpty()) throw new IOException("无法获取作品校验会话，请重试");
                            Map<String, String> f = new LinkedHashMap<String, String>();
                            f.put("csrf", csrf);
                            f.put("key", key);
                            Net.Resp kr = Net.postForm(Net.BASE + "/w/" + pid + "/key", f);
                            if (kr == null || kr.code >= 400 || (kr.body != null && (kr.body.contains("管理码错误") || kr.body.contains("页面已过期")))) {
                                throw new IOException("管理码错误，请检查后重试");
                            }
                            String html = kr.body == null ? "" : kr.body;
                            if (extractWorkTitle(html).isEmpty()) {
                                try { html = Net.getText(Net.BASE + "/p/" + pid); } catch (Exception ignored) { }
                            }
                            out[0] = extractWorkTitle(html);
                            out[1] = extractWorkBody(html);
                            out[2] = extractWorkKind(html);
                            out[3] = pid;
                        } catch (Exception e) {
                            err[0] = e.getMessage() == null ? "验证失败" : e.getMessage();
                        }
                    }
                }, new Runnable() {
                    @Override public void run() {
                        if (err[0] != null || out[3] == null) {
                            verify.setEnabled(true);
                            status.setTextColor(RED);
                            status.setText("验证失败：" + (err[0] == null ? "请重试" : err[0]));
                            return;
                        }
                        dlg.dismiss();
                        editWorkId = out[3];
                        editWorkKey = key;
                        showEditWorkForm(out[0], out[1], out[2]);
                    }
                });
            }
        });
        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
            lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            w2.setAttributes(lp);
        }
    }

    private static String htmlUnescape(String s) {
        if (s == null) return "";
        return s.replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">")
                .replace("&quot;", "\"").replace("&#39;", "'").replace("&#x27;", "'")
                .replace("&apos;", "'").replace("&nbsp;", " ").trim();
    }

    private static String extractCsrf(String html) {
        if (html == null) return "";
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("name=\"csrf\"\\s+value=\"([^\"]+)\"").matcher(html);
        if (m.find()) return m.group(1);
        java.util.regex.Matcher m2 = java.util.regex.Pattern.compile("name=\"csrf\"[^>]*value=\"([^\"]+)\"").matcher(html);
        return m2.find() ? m2.group(1) : "";
    }

    private static String extractWorkTitle(String html) {
        if (html == null) return "";
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?is)<textarea[^>]*name=\"title\"[^>]*>(.*?)</textarea>").matcher(html);
        if (m.find()) return htmlUnescape(m.group(1));
        java.util.regex.Matcher mi = java.util.regex.Pattern.compile("(?is)<input[^>]*name=\"title\"[^>]*value=\"([^\"]*)\"").matcher(html);
        if (mi.find()) return htmlUnescape(mi.group(1));
        java.util.regex.Matcher h = java.util.regex.Pattern.compile("(?is)<h1[^>]*>(.*?)</h1>").matcher(html);
        if (h.find()) return htmlUnescape(h.group(1).replaceAll("<[^>]+>", ""));
        return "";
    }

    private static String extractWorkBody(String html) {
        if (html == null) return "";
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?is)<textarea[^>]*name=\"body\"[^>]*>(.*?)</textarea>").matcher(html);
        if (m.find()) return htmlUnescape(m.group(1));
        return "";
    }

    private static String extractWorkKind(String html) {
        if (html == null) return "asset";
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?is)<input[^>]*name=\"kind\"[^>]*value=\"([^\"]+)\"").matcher(html);
        if (m.find()) return m.group(1);
        java.util.regex.Matcher m2 = java.util.regex.Pattern.compile("(?is)<input[^>]*value=\"(asset|mod)\"[^>]*name=\"kind\"").matcher(html);
        if (m2.find()) return m2.group(1);
        return "asset";
    }

    private void showEditWorkForm(String oldTitle, String oldBody, String kind) {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(18), dp(20), dp(16));
        box.setBackground(glassBg(18));
        TextView title = new LTextView(this);
        title.setText("修改作品 #" + editWorkId);
        title.setTextColor(INK); title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20); title.setTypeface(sansBlack());
        box.addView(title);
        TextView tip = new LTextView(this);
        tip.setText("管理码已验证，可以直接修改并保存到 noban.ca。");
        tip.setTextColor(SUB); tip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); tlp.topMargin = dp(4);
        box.addView(tip, tlp);

        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        sv.addView(form, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        slp.topMargin = dp(8);
        box.addView(sv, slp);

        TextView l1 = new LTextView(this);
        l1.setText("标题"); l1.setTextColor(INK); l1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f); l1.setTypeface(sansMedium());
        form.addView(l1);
        final LEditText etTitle = new LEditText(this);
        etTitle.setText(oldTitle == null ? "" : oldTitle);
        etTitle.setTextColor(INK); etTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        etTitle.setHint("作品标题"); etTitle.setHintTextColor(TXT_HINT);
        etTitle.setPadding(dp(12), dp(11), dp(12), dp(11));
        etTitle.setBackground(glassBg(12));
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); ilp.topMargin = dp(6);
        form.addView(etTitle, ilp);

        TextView l2 = new LTextView(this);
        l2.setText("说明（留空则保持原说明）"); l2.setTextColor(INK); l2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f); l2.setTypeface(sansMedium());
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); lp2.topMargin = dp(12);
        form.addView(l2, lp2);
        final LEditText etBody = new LEditText(this);
        etBody.setText(oldBody == null ? "" : oldBody);
        etBody.setTextColor(INK); etBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        etBody.setHint("作品说明"); etBody.setHintTextColor(TXT_HINT);
        etBody.setGravity(Gravity.TOP | Gravity.START);
        etBody.setMinLines(3); etBody.setMaxLines(8);
        etBody.setPadding(dp(12), dp(11), dp(12), dp(11));
        etBody.setBackground(glassBg(12));
        LinearLayout.LayoutParams blp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); blp2.topMargin = dp(6);
        form.addView(etBody, blp2);

        editPackUri = null; editShotUri = null;
        editPackLabel = new LTextView(this);
        editPackLabel.setText("资产包：不更换（保持原资产包）");
        editPackLabel.setTextColor(SUB); editPackLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); plp.topMargin = dp(12);
        form.addView(editPackLabel, plp);
        TextView pickPack = glassChip("选择新资产包（可选）", false, new View.OnClickListener() {
            @Override public void onClick(View v) { pickEditFile(REQ_EDIT_PACK, "选择新资产包（zip / json）", "*/*"); }
        });
        LinearLayout.LayoutParams pklp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT); pklp.topMargin = dp(6);
        form.addView(pickPack, pklp);

        editShotLabel = new LTextView(this);
        editShotLabel.setText("封面：不更换（保持原封面）");
        editShotLabel.setTextColor(SUB); editShotLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams slp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); slp2.topMargin = dp(12);
        form.addView(editShotLabel, slp2);
        TextView pickShot = glassChip("选择新封面（可选）", false, new View.OnClickListener() {
            @Override public void onClick(View v) { pickEditFile(REQ_EDIT_SHOT, "选择新封面图片", "image/*"); }
        });
        LinearLayout.LayoutParams pslp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT); pslp.topMargin = dp(6);
        form.addView(pickShot, pslp);

        final TextView status = new LTextView(this);
        status.setTextColor(SUB); status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        status.setLineSpacing(dp(2), 1.05f);
        LinearLayout.LayoutParams stlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); stlp.topMargin = dp(8);
        form.addView(status, stlp);

        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams btblp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btblp.topMargin = dp(10);
        btns.addView(glassChip("取消", false, new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); }
        }), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView save = new LTextView(this);
        save.setText("保存修改");
        save.setTextColor(Color.WHITE); save.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f); save.setTypeface(sansBold());
        save.setGravity(Gravity.CENTER); save.setPadding(dp(10), dp(12), dp(10), dp(12));
        save.setBackground(pressable(accentPill(16)));
        LinearLayout.LayoutParams savlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.4f);
        savlp.leftMargin = dp(10);
        btns.addView(save, savlp);
        box.addView(btns, btblp);
        save.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                final String nt = etTitle.getText().toString().trim();
                final String nb = etBody.getText().toString().trim();
                if (nt.isEmpty()) { status.setTextColor(RED); status.setText("标题不能为空"); return; }
                final String pid = editWorkId;
                final Uri pu = editPackUri, su = editShotUri;
                status.setTextColor(SUB); status.setText("正在保存修改，请稍候…");
                save.setEnabled(false);
                final String[] err = new String[1];
                final int[] ok = new int[1];
                runBg(new Runnable() {
                    @Override public void run() {
                        try {
                            Net.Resp page = Net.get(Net.BASE + "/p/" + pid);
                            String csrf = extractCsrf(page == null ? "" : page.body);
                            if (csrf.isEmpty()) throw new IOException("会话已失效，请重新验证管理码");
                            Map<String, String> fields = new LinkedHashMap<String, String>();
                            fields.put("csrf", csrf);
                            fields.put("title", nt);
                            fields.put("kind", kind == null || kind.isEmpty() ? "asset" : kind);
                            fields.put("website", "");
                            if (!nb.isEmpty()) fields.put("body", nb);
                            List<Net.Part> parts = new ArrayList<Net.Part>();
                            if (pu != null) {
                                byte[] pb = readUri(pu, 30 * 1024 * 1024);
                                String pn = queryName(pu);
                                parts.add(new Net.Part("pack", pn, guessMime(pn, pu), pb));
                            }
                            if (su != null) {
                                byte[] sb = readUri(su, 10 * 1024 * 1024);
                                String sn = queryName(su);
                                parts.add(new Net.Part("images", sn, guessMime(sn, su), sb));
                            }
                            Net.Resp r = Net.postMultipart(Net.BASE + "/w/" + pid + "/update", fields, parts);
                            if (r == null) throw new IOException("服务器无响应");
                            if (r.code >= 400 || (r.body != null && (r.body.contains("页面已过期") || r.body.contains("管理码错误") || r.body.contains("页面出错")))) {
                                String msg = extractError(r.body == null ? "" : r.body, r.code);
                                throw new IOException(msg == null || msg.isEmpty() ? ("HTTP " + r.code) : msg);
                            }
                            ok[0] = 1;
                        } catch (Exception e) {
                            err[0] = e.getMessage() == null ? "保存失败" : e.getMessage();
                        }
                    }
                }, new Runnable() {
                    @Override public void run() {
                        if (ok[0] != 1) {
                            save.setEnabled(true);
                            status.setTextColor(RED);
                            status.setText("保存失败：" + (err[0] == null ? "请稍后重试" : err[0]));
                            return;
                        }
                        dlg.dismiss();
                        toast("作品已修改并保存");
                        showSimpleDialog("修改成功", "作品 #" + pid + " 已更新，稍等片刻即可在工坊看到新内容。", "好的", null);
                    }
                });
            }
        });
        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
            lp.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.78f);
            w2.setAttributes(lp);
        }
    }

    private void pickEditFile(int reqCode, String title, String mime) {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType(mime);
            if ("*/*".equals(mime)) i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/zip", "application/json", "application/octet-stream", "*/*"});
            startActivityForResult(Intent.createChooser(i, title), reqCode);
        } catch (Exception e) { toast("无法打开文件选择器"); }
    }

    // ============================================================ 协议与开源文本
    private void showAgreementDialog(final String titleStr, final String text) {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(18), dp(20), dp(14));
        box.setBackground(glassBg(18));
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new LTextView(this);
        title.setText(titleStr);
        title.setTextColor(INK); title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19); title.setTypeface(sansBlack());
        top.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(glassChip("复制", false, new View.OnClickListener() {
            @Override public void onClick(View v) { copyText(titleStr, text); }
        }));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.leftMargin = dp(6);
        top.addView(glassChip("关闭", false, new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); }
        }), clp);
        box.addView(top);
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        TextView body = new LTextView(this);
        body.setText(text);
        body.setTextColor(TXT_BODY); body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        body.setLineSpacing(dp(4), 1.08f);
        body.setPadding(dp(2), dp(12), dp(2), dp(8));
        sv.addView(body, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        slp.topMargin = dp(6);
        box.addView(sv, slp);
        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
            lp.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.72f);
            w2.setAttributes(lp);
        }
    }

    private static final String GITHUB_REPO_URL = "https://github.com/Linxin-lx/duhui-workshop";
    private static final String GITHUB_RELEASES_URL = "https://github.com/Linxin-lx/duhui-workshop/releases";
    private static final String SITE_HOME_URL = "https://noban.ca";
    private static final String SITE_TERMS_URL = "https://noban.ca/workshop/terms";
    private static final String SITE_PRIVACY_URL = "https://noban.ca/privacy";

    private static final String OPEN_SOURCE_TEXT = "都会工坊开源许可协议（MIT License）\n\n"
            + "一、开源声明\n"
            + "都会工坊（Android 客户端）源代码以 MIT License 发布，托管于 GitHub：" + GITHUB_REPO_URL + "\n"
            + "Copyright (c) 2026 都会工坊作者\n\n"
            + "二、MIT 许可要点\n"
            + "1. 任何人可以免费获取、使用、复制、修改、合并、发布、分发、再许可或销售本软件副本。\n"
            + "2. 上述权利的前提是：在所有副本或重要部分中保留版权声明与许可声明。\n"
            + "3. 本软件按“现状”提供，不附带任何明示或默示担保，包括但不限于适销性、特定用途适用性与非侵权保证。\n"
            + "4. 因使用本软件或与其他软件组合产生的任何索赔、损害或其他责任，作者不承担责任。\n\n"
            + "三、分发与二次开发\n"
            + "1. 欢迎学习、二次开发与提交 Pull Request，但不得冒充官方版本、不得删除署名与许可声明。\n"
            + "2. 修改版应自行更换应用名、包名与签名，避免与官方版本混淆或覆盖安装冲突。\n"
            + "3. 修改版产生的任何问题由修改者自行承担，与原作者无关。\n\n"
            + "四、第三方开源组件\n"
            + "本应用基于 Android 系统 API 与 Android 开源项目（Apache License 2.0）构建；应用内展示的第三方内容、游戏素材与官网数据版权归原权利人所有，不在 MIT 许可范围内。\n\n"
            + "五、源代码与安装包\n"
            + "GitHub 仓库： " + GITHUB_REPO_URL + "\n"
            + "Release 发布页： " + GITHUB_RELEASES_URL + "\n"
            + "如需获取对应版本源码，可在上述仓库查看提交记录或从「信息 → 开源与地址」进入。";

    private static final String COPYRIGHT_TEXT = "作品版权与内容授权声明\n\n"
            + "一、作品归属\n"
            + "1. 玩家上传的资产包、模型、贴图、截图与文字作品，版权仍归上传者或原权利人所有。\n"
            + "2. 上传即表示你确认拥有作品版权或已取得合法授权，未侵犯第三方商标、著作权、肖像权或其他权益。\n\n"
            + "二、平台使用许可\n"
            + "1. 你上传作品即授予 noban.ca 与都会工坊客户端在展示、下载、预览、缓存和介绍作品目的内使用该内容的非独占、免费许可。\n"
            + "2. 你保留作品的著作权，并可通过管理码在「我的 → 修改已发布作品」或官网随时修改或下架自己的作品。\n\n"
            + "三、禁止内容\n"
            + "1. 禁止上传违法违规、色情低俗、暴力恐怖、侵权盗版、虚假宣传、诈骗引流或恶意代码内容。\n"
            + "2. 禁止冒充官方或他人身份发布作品，禁止在标题、说明与截图中填写违法或侵权信息。\n\n"
            + "四、侵权处理\n"
            + "如你认为某作品侵犯你的合法权益，可通过官网反馈渠道或联系作者提交权属证明，我们将协助处理或下架相关内容。\n\n"
            + "五、免责\n"
            + "本应用不进行事先审核，不对玩家作品的合法性、安全性、完整性作出保证；下载与使用第三方作品的风险由你自行判断和承担。";

    private static final String THIRD_PARTY_TEXT = "第三方服务与外部链接说明\n\n"
            + "一、涉及的服务\n"
            + "1. noban.ca：大都会官网、创意工坊作品展示、作品下载与页面浏览。\n"
            + "2. GitHub：应用开源仓库、Releases 更新检查与 Issues 问题反馈。\n"
            + "3. 下载服务/浏览器/系统安装器：用于下载历史版本安装包与安装应用。\n\n"
            + "二、数据处理\n"
            + "1. 访问 noban.ca 会按照其网站规则记录必要的访问日志；上传或修改作品会提交你主动填写的内容。\n"
            + "2. 访问 GitHub 会适用 GitHub 的隐私政策与服务条款，在 Issues 提交的内容公开可见，请勿填写个人信息。\n"
            + "3. 本应用自身不设账号系统、不做行为统计、不向第三方出售任何个人信息。\n\n"
            + "三、外部链接\n"
            + "应用内点击「官网」「GitHub」「Releases」等按钮会跳转到对应站点。第三方站点内容与本应用无关，请自行判断并遵守其规则。\n\n"
            + "四、联系方式\n"
            + "开源仓库：" + GITHUB_REPO_URL + "\n"
            + "官网地址：" + SITE_HOME_URL + "\n"
            + "官网作品条款：" + SITE_TERMS_URL + "\n"
            + "官网隐私政策：" + SITE_PRIVACY_URL + "\n"
            + "作者 QQ：3533212525";

    private void openVersionsDialog() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(18), dp(20), dp(14));
        box.setBackground(glassBg(18));
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView t = new LTextView(this);
        t.setText("历史版本 · 安卓 APK");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19); t.setTypeface(sansBlack());
        top.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(glassChip("关闭", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } }));
        box.addView(top);
        TextView sub = new LTextView(this);
        sub.setText("安卓全部官方历史版本（APK），旧版可用于对比排查问题。iOS 仅提供 TestFlight，无历史版本安装包。");
        sub.setTextColor(SUB); sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(6);
        box.addView(sub, slp);

        final ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        final LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, dp(4), 0, dp(4));
        sv.addView(list, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        llp.topMargin = dp(8);
        box.addView(sv, llp);
        TextView loading = new LTextView(this);
        loading.setText("正在加载版本列表…");
        loading.setTextColor(SUB); loading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        loading.setGravity(Gravity.CENTER);
        loading.setPadding(0, dp(36), 0, dp(36));
        list.addView(loading);

        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
            lp.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.82f);
            w2.setAttributes(lp);
        }

        final Parsers.Release[][] holder = new Parsers.Release[1][];
        runBg(new Runnable() {
            @Override public void run() {
                try {
                    java.util.List<Parsers.Release> rels = Parsers.parseReleases(Net.getText(Net.BASE + "/versions"));
                    holder[0] = rels.toArray(new Parsers.Release[0]);
                } catch (IOException e) {
                    throw new RuntimeException(e.getMessage());
                }
            }
        }, new Runnable() {
            @Override public void run() {
                Parsers.Release[] rels = holder[0];
                list.removeAllViews();
                if (rels == null || rels.length == 0) {
                    TextView empty = new LTextView(MainActivity.this);
                    empty.setText("没有获取到版本列表，请稍后重试");
                    empty.setTextColor(SUB); empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                    empty.setGravity(Gravity.CENTER);
                    empty.setPadding(0, dp(36), 0, dp(36));
                    list.addView(empty);
                    return;
                }
                if (rels[0] != null) {
                    latestVersion = rels[0].version; latestDate = rels[0].date; latestSize = rels[0].size;
                    prefs.edit().putString("latestVersion", latestVersion).apply();
                    if (quickDlBtn != null) quickDlBtn.setText("下载大都会最新版  ·  v" + latestVersion);
                }
                for (Parsers.Release r : rels) addReleaseRow(list, r);
            }
        }, new Runnable() {
            @Override public void run() {
                list.removeAllViews();
                TextView err = new LTextView(MainActivity.this);
                err.setText("版本列表加载失败，请检查网络后重试");
                err.setTextColor(SUB); err.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                err.setGravity(Gravity.CENTER);
                err.setPadding(0, dp(36), 0, dp(36));
                list.addView(err);
            }
        });
    }

    private void addReleaseRow(LinearLayout parent, final Parsers.Release r) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(15), dp(13), dp(15), dp(13));
        card.setBackground(glassBg(18));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = dp(10);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView ver = new LTextView(this);
        ver.setText("v" + r.version);
        ver.setTextColor(INK); ver.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f); ver.setTypeface(sansBold());
        head.addView(ver);
        if (r.latest || r.version.equals(latestVersion)) {
            TextView badge = new LTextView(this);
            badge.setText("最新版");
            badge.setTextColor(accent); badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f); badge.setTypeface(sansBold());
            badge.setPadding(dp(7), dp(2), dp(7), dp(2));
            GradientDrawable bgd = new GradientDrawable();
            bgd.setCornerRadius(dp(8));
            bgd.setColor(withAlpha(accent, 0x26));
            badge.setBackground(bgd);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.leftMargin = dp(8);
            head.addView(badge, blp);
        }
        card.addView(head);

        StringBuilder meta = new StringBuilder();
        if (!r.date.isEmpty()) meta.append(r.date);
        if (!r.size.isEmpty()) { if (meta.length() > 0) meta.append(" · "); meta.append(r.size); }
        if (!r.downloads.isEmpty()) { if (meta.length() > 0) meta.append(" · "); meta.append(r.downloads); }
        if (meta.length() > 0) {
            TextView m = new LTextView(this);
            m.setText(meta.toString());
            m.setTextColor(SUB); m.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            mlp.topMargin = dp(4);
            card.addView(m, mlp);
        }
        if (r.notes != null && !r.notes.isEmpty()) {
            TextView n = new LTextView(this);
            n.setText(r.notes);
            n.setTextColor(TXT_MUTED); n.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            n.setMaxLines(2); n.setEllipsize(android.text.TextUtils.TruncateAt.END);
            n.setLineSpacing(dp(2), 1f);
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            nlp.topMargin = dp(5);
            card.addView(n, nlp);
        }
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(10);
        TextView dl = new LTextView(this);
        dl.setText("下载 v" + r.version);
        dl.setTextColor(Color.WHITE);
        dl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        dl.setTypeface(sansBold());
        dl.setGravity(Gravity.CENTER);
        dl.setPadding(0, dp(9), 0, dp(9));
        dl.setBackground(pressable(accentPill(16)));
        dl.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { downloadRelease(r.version); }
        });
        row.addView(dl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView cp = glassChip("复制链接", false, new View.OnClickListener() {
            @Override public void onClick(View v) { copyText("v" + r.version + " 下载链接", Net.BASE + r.downloadPath); }
        });
        LinearLayout.LayoutParams cplp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cplp.leftMargin = dp(8);
        row.addView(cp, cplp);
        card.addView(row, rlp);
        parent.addView(card, clp);
    }


    // ============================================================ 语言、备份与本地资产
    private void setAppLanguage(String code) {
        boolean reopenSettings = settingsOverlay != null;
        prefs.edit().putString("lang", code).apply();
        String label = Lang.displayName(code);
        closeSettingsPage();
        String tab = activeTab;
        buildUi();
        showTab(tab);
        if (reopenSettings) openSettingsPage();
        toast("界面语言：" + label);
    }

    private void exportBackup() {
        try {
            org.json.JSONObject root = new org.json.JSONObject();
            root.put("app", "都会工坊");
            root.put("format", 1);
            root.put("exportedAt", System.currentTimeMillis());
            org.json.JSONObject data = new org.json.JSONObject();
            String[] keys = {"favs", "favGroups", "history", "wsHistory", "theme", "hue", "sat", "bgIntensity", "darkMode", "layoutPreset", "lang", "appSkippedVersion", "uiGradient", "gradFollow", "gradDir", "gradStrength", "gradStartColor", "gradEndColor", "uiScale", "accentOverride"};
            for (String k : keys) {
                if (prefs.contains(k)) {
                    Object v = prefs.getAll().get(k);
                    if (v instanceof String) data.put(k, (String) v);
                    else if (v instanceof Integer) data.put(k, (Integer) v);
                    else if (v instanceof Boolean) data.put(k, (Boolean) v);
                    else if (v instanceof Long) data.put(k, (Long) v);
                }
            }
            root.put("data", data);
            File dir = getExternalFilesDir(null);
            if (dir == null) dir = getCacheDir();
            if (!dir.exists()) dir.mkdirs();
            java.text.SimpleDateFormat fmt = new java.text.SimpleDateFormat("yyyyMMdd-HHmm", java.util.Locale.US);
            File out = new File(dir, "都会工坊-备份-" + fmt.format(new java.util.Date()) + ".json");
            FileOutputStream fos = new FileOutputStream(out);
            fos.write(root.toString(2).getBytes("UTF-8"));
            fos.close();
            toast("备份已导出：" + out.getName());
            android.net.Uri uri = FileShareProvider.uriFor(out);
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("application/json");
            i.putExtra(Intent.EXTRA_STREAM, uri);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(i, "保存或分享备份文件"));
        } catch (Exception e) {
            toast("导出备份失败：" + e.getMessage());
        }
    }

    private void chooseBackup() {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        try {
            startActivityForResult(Intent.createChooser(i, "选择备份文件（.json）"), REQ_BACKUP);
        } catch (ActivityNotFoundException e) {
            toast("没有可用的文件选择器");
        }
    }

    private void importBackupFrom(final Uri uri) {
        try {
            byte[] raw = readUri(uri, 8 * 1024 * 1024);
            org.json.JSONObject root = new org.json.JSONObject(new String(raw, "UTF-8"));
            if (!"都会工坊".equals(root.optString("app"))) {
                showSimpleDialog("导入失败", "这不是都会工坊导出的备份文件。", "知道了", null);
                return;
            }
            final org.json.JSONObject data = root.optJSONObject("data");
            if (data == null) {
                showSimpleDialog("导入失败", "备份文件内容不完整。", "知道了", null);
                return;
            }
            final Dialog dlg = new Dialog(this);
            dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(dp(22), dp(20), dp(22), dp(16));
            box.setBackground(glassBg(20));
            TextView t = new LTextView(this); t.setText("导入备份"); t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20); t.setTypeface(sansBlack());
            box.addView(t);
            TextView d = new LTextView(this); d.setText("将用备份覆盖当前的收藏、浏览记录、搜索记录、主题与语言设置。当前数据无法恢复，确定要导入吗？"); d.setTextColor(TXT_BODY); d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f); d.setLineSpacing(dp(4), 1.02f);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); dlp.topMargin = dp(10); box.addView(d, dlp);
            LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); rlp.topMargin = dp(16);
            TextView cancel = glassChip("取消", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } });
            cancel.setGravity(Gravity.CENTER); cancel.setPadding(dp(12), dp(11), dp(12), dp(11));
            row.addView(cancel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView ok = new LTextView(this); ok.setText("覆盖导入"); ok.setTextColor(Color.WHITE); ok.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f); ok.setTypeface(sansBold()); ok.setGravity(Gravity.CENTER); ok.setPadding(dp(12), dp(11), dp(12), dp(11)); ok.setBackground(pressable(accentPill(18)));
            ok.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
                dlg.dismiss();
                doImportBackup(data);
            } });
            LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f); olp.leftMargin = dp(10);
            row.addView(ok, olp);
            box.addView(row, rlp);
            dlg.setContentView(box);
            Window dw = dlg.getWindow(); if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
            dlg.show();
            Window w2 = dlg.getWindow(); if (w2 != null) { WindowManager.LayoutParams lp = w2.getAttributes(); lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.88f); w2.setAttributes(lp); }
        } catch (Exception e) {
            showSimpleDialog("导入失败", "备份文件无法读取：" + e.getMessage(), "知道了", null);
        }
    }

    private void doImportBackup(org.json.JSONObject data) {
        SharedPreferences.Editor ed = prefs.edit();
        java.util.Iterator<String> it = data.keys();
        while (it.hasNext()) {
            String k = it.next();
            if ("lang".equals(k) || "theme".equals(k) || "hue".equals(k) || "sat".equals(k) || "bgIntensity".equals(k) || "darkMode".equals(k) || "layoutPreset".equals(k)) {
                if (!data.isNull(k)) ed.putString(k, data.optString(k));
            }
        }
        // 数值/字符串类型逐项恢复
        String[] ints = {"theme", "hue", "sat", "bgIntensity", "darkMode", "layoutPreset", "gradDir", "gradStrength", "gradStartColor", "gradEndColor", "uiScale", "accentOverride"};
        for (String k : ints) if (data.has(k)) ed.putInt(k, data.optInt(k));
        String[] bools = {"uiGradient", "gradFollow"};
        for (String k : bools) if (data.has(k)) ed.putBoolean(k, data.optBoolean(k));
        String[] strs = {"favs", "favGroups", "history", "wsHistory", "lang", "appSkippedVersion"};
        for (String k : strs) if (data.has(k)) ed.putString(k, data.optString(k));
        ed.apply();
        themeIdx = prefs.getInt("theme", 0);
        if (themeIdx < -1 || themeIdx >= PRESET_NAMES.length) themeIdx = 0;
        hue = prefs.getInt("hue", PRESET_HUE[Math.max(0, themeIdx)]);
        sat = prefs.getInt("sat", PRESET_SAT[Math.max(0, themeIdx)]);
        bgIntensity = prefs.getInt("bgIntensity", 46);
        darkMode = prefs.getInt("darkMode", 0);
        layoutPreset = prefs.getInt("layoutPreset", 0);
        uiScale = Math.max(0.75f, Math.min(1.4f, prefs.getInt("uiScale", 100) / 100f));
        accentOverride = prefs.getInt("accentOverride", 0);
        uiGradient = prefs.getBoolean("uiGradient", false);
        gradFollowAccent = prefs.getBoolean("gradFollow", true);
        gradDir = prefs.getInt("gradDir", 0);
        gradStrength = prefs.getInt("gradStrength", 55);
        gradStartColor = prefs.getInt("gradStartColor", 0xFF5491EB);
        gradEndColor = prefs.getInt("gradEndColor", 0xFF243B6B);
        applyPalette(); applyThemeColors();
        closeSettingsPage();
        String tab = activeTab;
        buildUi(); showTab(tab);
        toast("备份已导入");
    }

    /** 本地资产：按资产包汇总本地 ZIP / GLB（缓存、Mods、本地模型）。 */
    private void openLocalAssetsDialog() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(18), dp(20), dp(14));
        box.setBackground(glassBg(20));
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView t = new LTextView(this); t.setText("本地资产"); t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21); t.setTypeface(sansBlack());
        top.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(glassChip("关闭", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } }));
        box.addView(top);
        TextView sub = new LTextView(this);
        sub.setText("扫描本机已下载 / 已导入的模型与缓存资产（" + modelCacheSummary() + "）");
        sub.setTextColor(SUB); sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); slp.topMargin = dp(6); box.addView(sub, slp);

        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, dp(8), 0, dp(4));
        sv.addView(list, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        box.addView(sv, llp);

        java.util.List<AutoImporter.LocalModel> models = AutoImporter.listLocalModels(this);
        if (models.isEmpty()) {
            TextView empty = new LTextView(this);
            empty.setText("还没有本地资产。\n从作品详情下载 / 导入资产包，或用其他应用打开 GLB、ZIP 后会缓存到这里。");
            empty.setTextColor(SUB); empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13); empty.setGravity(Gravity.CENTER); empty.setLineSpacing(dp(4), 1f); empty.setPadding(dp(10), dp(42), dp(10), dp(42));
            list.addView(empty);
        } else {
            for (int i = 0; i < models.size(); i++) {
                final AutoImporter.LocalModel m = models.get(i);
                long sz = m.glb == null ? 0 : m.glb.length();
                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.HORIZONTAL);
                card.setGravity(Gravity.CENTER_VERTICAL);
                card.setPadding(dp(15), dp(12), dp(10), dp(12));
                card.setBackground(glassBg(16));
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); clp.bottomMargin = dp(8);
                LinearLayout texts = new LinearLayout(this); texts.setOrientation(LinearLayout.VERTICAL);
                TextView n = new LTextView(this); n.setText(m.name == null || m.name.isEmpty() ? "GLB 模型" : m.name); n.setTextColor(INK); n.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f); n.setTypeface(sansBold()); n.setMaxLines(1); n.setEllipsize(android.text.TextUtils.TruncateAt.END);
                texts.addView(n);
                TextView s = new LTextView(this); s.setText((m.fromMods ? "已导入 Mods" : ("本地文件".equals(m.packId) ? "本地文件" : "已下载缓存")) + " · " + fmtBytes(sz)); s.setTextColor(SUB); s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                LinearLayout.LayoutParams s2lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); s2lp.topMargin = dp(4); texts.addView(s, s2lp);
                card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                TextView del = glassChip("删除", false, new View.OnClickListener() { @Override public void onClick(View v) { deleteLocalModelFile(m.glb); dlg.dismiss(); openLocalAssetsDialog(); } });
                card.addView(del);
                card.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); openModelViewer(m.glb, m.name); } });
                list.addView(card, clp);
            }
        }
        dlg.setContentView(box);
        Window dw = dlg.getWindow(); if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow(); if (w2 != null) { WindowManager.LayoutParams lp = w2.getAttributes(); lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f); lp.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.76f); w2.setAttributes(lp); }
    }

    // ---------------- 工坊指南（含可复制示例） ----------------
    private void addCodeExample(LinearLayout parent, final String title, final String code) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(15), dp(13), dp(15), dp(13));
        card.setBackground(pressable(glassBg(16)));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(10);
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = new LTextView(this);
        name.setText(title);
        name.setTextColor(INK); name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f); name.setTypeface(sansBold());
        head.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView cp = glassChip("复制", false, new View.OnClickListener() {
            @Override public void onClick(View v) { copyText(title, code); }
        });
        head.addView(cp);
        card.addView(head);
        TextView tv = new LTextView(this);
        tv.setText(code);
        tv.setTypeface(Typeface.MONOSPACE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tv.setTextColor(TXT_BODY);
        tv.setLineSpacing(dp(3), 1.05f);
        tv.setTextIsSelectable(true);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(8);
        card.addView(tv, tlp);
        parent.addView(card, clp);
    }

    private void openGuideDialog() {
        final String tree = "someone.corner_cafe/\n├─ pack.json\n├─ buildings.json\n├─ roads.json          （可选）\n├─ tuning.json         （可选）\n├─ templates/xxx.json  （可选）\n└─ models/\n   └─ corner_cafe.glb";
        final String packJson = "{\n  \"format\": 1,\n  \"id\": \"someone.corner_cafe\",\n  \"name\": \"街角咖啡店\",\n  \"author\": \"你的名字\",\n  \"version\": \"1.0.0\",\n  \"minGame\": \"0.9.9\"\n}";
        final String tuningJson = "{\n  \"format\": 1,\n  \"id\": \"someone.fast_city\",\n  \"name\": \"快节奏城市\",\n  \"author\": \"你的名字\",\n  \"version\": \"1.0\",\n  \"numbers\": {\n    \"traffic.speed_scale\": 1.2,\n    \"economy.build_cost_scale\": 0.8,\n    \"services.capacity_scale\": 1.2\n  }\n}";
        final String buildingsJson = "{\n  \"format\": 1,\n  \"id\": \"someone.corner_cafe\",\n  \"name\": \"街角咖啡店\",\n  \"author\": \"你的名字\",\n  \"version\": \"1.0.0\",\n  \"buildings\": [\n    {\n      \"id\": \"someone.corner_cafe.shop\",\n      \"name\": \"街角咖啡店\",\n      \"zone\": \"com-low\",\n      \"look\": \"com-low/1\",\n      \"grow\": true,\n      \"modelLevel\": 1,\n      \"footprints\": [ { \"width\": 2, \"depth\": 2 } ],\n      \"heightL1\": 7,\n      \"heightL5\": 9,\n      \"jobsPerPlot\": 4,\n      \"model\": \"models/corner_cafe.glb\"\n    }\n  ]\n}";
        final String roadsJson = "{\n  \"format\": 1,\n  \"id\": \"someone.boulevard\",\n  \"roads\": [\n    {\n      \"id\": \"someone.boulevard.avenue\",\n      \"tier\": \"large\",\n      \"order\": 10,\n      \"name\": \"双幅林荫大道\",\n      \"shortName\": \"林荫大道\",\n      \"lanesForward\": 2,\n      \"lanesBackward\": 2,\n      \"laneWidth\": 3.5,\n      \"median\": 3,\n      \"sidewalk\": 3,\n      \"speedKmh\": 60,\n      \"busLanes\": [0, 2]\n    }\n  ]\n}";
        final String promptTuning = "请阅读我发给你的《大都会内容包格式说明》，帮我做一个数值 Mod。包 id 用 xiaoming.fast_city，名称是「快节奏城市」，作者是小明。我想要：造价便宜两成，车开得快一些，医院和学校能容纳更多人。请给出 pack.json 和 tuning.json 的完整内容，并说明每个数值改了什么。";
        final String promptRoads = "请阅读我发给你的《大都会内容包格式说明》，帮我做一个道路包，包 id 用 xiaoming.roads。我想要两种路：双向六车道、中央有 4 米绿化带、限速 60 的大道；单行两车道、人行道 5 米宽、限速 30 的商业街。请给出完整的 roads.json。";
        final String promptBuildings = "请阅读我发给你的《大都会内容包格式说明》，帮我做一个建筑包，包 id 用 xiaoming.oldtown。我想要三种联排住宅，临街 2 格、深 4 到 6 格，高度 10 到 15 米，借用游戏自带的外观。请给出完整的 buildings.json。";
        final String promptFix = "网站检查我的包时提示了下面的问题。请按格式说明修改，并把修改后的完整文件发给我：（粘贴网站提示和文件内容）";

        // 按九个章节切分，不再把整篇长文堆在一起
        String full = guideText();
        final String[] heads = {"一、现在能做什么", "二、包结构与命名", "三、数值 Mod（tuning.json）", "四、道路（roads.json）", "五、建筑与 3D 模型", "六、立交模板", "七、上传与审核", "八、常见问题", "九、用 AI 帮忙写"};
        final String[] shortTitles = {"能做什么", "包结构", "数值 Mod", "道路", "建筑与 3D", "立交模板", "上传审核", "常见问题", "用 AI 写"};
        final String[] chapters = new String[heads.length];
        int[] pos = new int[heads.length];
        for (int i = 0; i < heads.length; i++) { pos[i] = full.indexOf(heads[i]); if (pos[i] < 0) pos[i] = 0; }
        for (int i = 0; i < heads.length; i++) {
            int a = pos[i];
            int b = i + 1 < heads.length ? pos[i + 1] : full.length();
            if (b < a) b = full.length();
            chapters[i] = full.substring(a, b).trim();
        }

        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(16), dp(18), dp(12));
        box.setBackground(glassBg(20));
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        TextView t = new LTextView(this);
        t.setText("工坊指南");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21); t.setTypeface(sansBlack());
        titles.addView(t);
        TextView sub = new LTextView(this);
        sub.setText("共 9 章 · 点章节切换，只看需要的内容");
        sub.setTextColor(SUB); sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        LinearLayout.LayoutParams stlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stlp.topMargin = dp(3);
        titles.addView(sub, stlp);
        top.addView(titles, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(glassChip("关闭", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } }));
        box.addView(top);

        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        final LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.setPadding(0, dp(10), 0, dp(2));
        hs.addView(chips);
        box.addView(hs);

        final ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        final LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(0, dp(6), 0, dp(8));
        sv.addView(body, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        box.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        final int[] cur = {0};
        final Runnable[] render = new Runnable[1];
        render[0] = new Runnable() {
            @Override public void run() {
                chips.removeAllViews();
                for (int i = 0; i < shortTitles.length; i++) {
                    final int idx = i;
                    TextView chip = glassChip(shortTitles[i], cur[0] == i, new View.OnClickListener() {
                        @Override public void onClick(View v) { cur[0] = idx; render[0].run(); sv.scrollTo(0, 0); }
                    });
                    chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    lp.rightMargin = dp(6);
                    chips.addView(chip, lp);
                }
                body.removeAllViews();
                TextView content = new LTextView(MainActivity.this);
                content.setText(chapters[cur[0]]);
                content.setTextColor(TXT_BODY); content.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                content.setLineSpacing(dp(5), 1.05f);
                body.addView(content);
                if (cur[0] == 1) {
                    addGuideExamples(body, "二、包结构示例", new String[]{"目录结构", "pack.json"}, new String[]{tree, packJson});
                } else if (cur[0] == 2) {
                    addGuideExamples(body, "三、数值 Mod 示例与 AI 提示词", new String[]{"tuning.json", "数值 Mod 提示词"}, new String[]{tuningJson, promptTuning});
                } else if (cur[0] == 3) {
                    addGuideExamples(body, "四、道路示例与 AI 提示词", new String[]{"roads.json", "道路提示词"}, new String[]{roadsJson, promptRoads});
                } else if (cur[0] == 4) {
                    addGuideExamples(body, "五、建筑示例与 AI 提示词", new String[]{"buildings.json", "建筑提示词"}, new String[]{buildingsJson, promptBuildings});
                } else if (cur[0] == 8) {
                    addGuideExamples(body, "九、AI 提示词", new String[]{"让 AI 检查报错"}, new String[]{promptFix});
                    TextView tip = new LTextView(MainActivity.this);
                    tip.setText("提示：示例里的包 id、名称、作者请换成自己的；把 zip 在「上传作品」页上传，上传前可先用应用内包体检查。");
                    tip.setTextColor(SUB); tip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                    tip.setLineSpacing(dp(3), 1f);
                    LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    tlp.topMargin = dp(12);
                    body.addView(tip, tlp);
                }
                LinearLayout nav = new LinearLayout(MainActivity.this);
                nav.setOrientation(LinearLayout.HORIZONTAL);
                nav.setGravity(Gravity.CENTER_VERTICAL);
                LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                nlp.topMargin = dp(14);
                TextView prev = glassChip("‹ 上一章", false, new View.OnClickListener() { @Override public void onClick(View v) { if (cur[0] > 0) { cur[0]--; render[0].run(); sv.scrollTo(0, 0); } } });
                if (cur[0] == 0) prev.setAlpha(0.35f);
                nav.addView(prev);
                TextView num = new LTextView(MainActivity.this);
                num.setText("  " + (cur[0] + 1) + " / " + chapters.length + "  ");
                num.setTextColor(SUB); num.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                num.setGravity(Gravity.CENTER);
                nav.addView(num, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                TextView next = glassChip("下一章 ›", false, new View.OnClickListener() { @Override public void onClick(View v) { if (cur[0] < chapters.length - 1) { cur[0]++; render[0].run(); sv.scrollTo(0, 0); } } });
                if (cur[0] == chapters.length - 1) next.setAlpha(0.35f);
                nav.addView(next);
                body.addView(nav, nlp);
            }
        };
        render[0].run();

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(8);
        TextView copyAll = glassChip("复制全部示例", false, new View.OnClickListener() {
            @Override public void onClick(View v) {
                copyText("全部示例", "【包结构】\n" + tree + "\n\n【pack.json】\n" + packJson + "\n\n【tuning.json】\n" + tuningJson + "\n\n【roads.json】\n" + roadsJson + "\n\n【buildings.json】\n" + buildingsJson);
            }
        });
        copyAll.setGravity(Gravity.CENTER); copyAll.setPadding(dp(10), dp(11), dp(10), dp(11));
        bottom.addView(copyAll, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView copyChapter = glassChip("复制当前章节", false, new View.OnClickListener() {
            @Override public void onClick(View v) { copyText("工坊指南 · " + shortTitles[cur[0]], chapters[cur[0]]); }
        });
        copyChapter.setGravity(Gravity.CENTER); copyChapter.setPadding(dp(10), dp(11), dp(10), dp(11));
        LinearLayout.LayoutParams cclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f); cclp.leftMargin = dp(8);
        bottom.addView(copyChapter, cclp);
        box.addView(bottom, blp);

        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.94f);
            lp.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.88f);
            w2.setAttributes(lp);
        }
    }

    private void addGuideExamples(LinearLayout parent, String heading, String[] names, String[] codes) {
        TextView exTitle = new LTextView(this);
        exTitle.setText(heading);
        exTitle.setTextColor(INK); exTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f); exTitle.setTypeface(sansBold());
        LinearLayout.LayoutParams etlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        etlp.topMargin = dp(18);
        parent.addView(exTitle, etlp);
        for (int i = 0; i < names.length && i < codes.length; i++) addCodeExample(parent, names[i], codes[i]);
    }

    private void systemShare(String title, String url) {
        try {
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/plain");
            i.putExtra(Intent.EXTRA_SUBJECT, title == null ? "都会工坊作品" : title);
            i.putExtra(Intent.EXTRA_TEXT, (title == null || title.isEmpty() ? "大都会创意工坊作品" : title) + "\n" + url + "\n—— 来自都会工坊");
            startActivity(Intent.createChooser(i, "分享到"));
        } catch (Exception e) {
            toast("没有可以分享的应用");
        }
    }

    private org.json.JSONArray getHistory() {
        try { return new org.json.JSONArray(prefs.getString("history", "[]")); }
        catch (Exception e) { return new org.json.JSONArray(); }
    }

    private void recordVisit(String id, String title, boolean city) {
        if (id == null || id.isEmpty()) return;
        try {
            org.json.JSONArray old = getHistory();
            org.json.JSONArray out = new org.json.JSONArray();
            org.json.JSONObject first = new org.json.JSONObject();
            first.put("id", id); first.put("title", title == null ? "" : title);
            first.put("city", city ? 1 : 0); first.put("t", System.currentTimeMillis());
            out.put(first);
            for (int i = 0; i < old.length() && out.length() < 30; i++) {
                org.json.JSONObject o = old.optJSONObject(i);
                if (o == null || id.equals(o.optString("id"))) continue;
                out.put(o);
            }
            prefs.edit().putString("history", out.toString()).apply();
        } catch (Exception ignored) { }
    }

    private void openHistoryDialog() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(16), dp(18), dp(12));
        box.setBackground(glassBg(20));
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView t = new LTextView(this);
        t.setText("最近浏览");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21); t.setTypeface(sansBlack());
        top.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (getHistory().length() > 0) {
            top.addView(glassChip("清空", false, new View.OnClickListener() {
                @Override public void onClick(View v) { prefs.edit().remove("history").apply(); dlg.dismiss(); openHistoryDialog(); }
            }));
            LinearLayout.LayoutParams llp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            llp2.leftMargin = dp(6);
            top.addView(glassChip("关闭", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } }), llp2);
        } else {
            top.addView(glassChip("关闭", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } }));
        }
        box.addView(top);

        final LEditText search = new LEditText(this);
        search.setHint(Lang.tr(this, "搜索最近浏览"));
        search.setTextColor(INK); search.setHintTextColor(TXT_HINT); search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        search.setBackground(glassBg(14)); search.setPadding(dp(14), dp(10), dp(14), dp(10)); search.setSingleLine(true);
        LinearLayout.LayoutParams splp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        splp.topMargin = dp(10);
        box.addView(search, splp);

        final ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        final LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, dp(8), 0, dp(4));
        sv.addView(list, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        box.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        final Runnable[] render = new Runnable[1];
        render[0] = new Runnable() {
            @Override public void run() {
                list.removeAllViews();
                String q = search.getText().toString().trim().toLowerCase();
                final org.json.JSONArray arr = getHistory();
                int shown = 0;
                if (arr.length() == 0) {
                    TextView empty = new LTextView(MainActivity.this);
                    empty.setText("还没有浏览记录。打开任意作品或城市详情后会自动记录在这里。");
                    empty.setTextColor(SUB); empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13); empty.setGravity(Gravity.CENTER); empty.setLineSpacing(dp(4), 1f); empty.setPadding(dp(10), dp(40), dp(10), dp(40));
                    list.addView(empty);
                    return;
                }
                for (int i = 0; i < arr.length(); i++) {
                    final org.json.JSONObject o = arr.optJSONObject(i);
                    if (o == null) continue;
                    final String hid = o.optString("id");
                    final boolean hcity = o.optInt("city", 0) == 1;
                    String htitle = o.optString("title", "");
                    if (htitle.isEmpty()) htitle = (hcity ? "城市 #" : "作品 #") + hid;
                    if (!q.isEmpty() && !htitle.toLowerCase().contains(q) && !hid.contains(q)) continue;
                    shown++;
                    LinearLayout card = new LinearLayout(MainActivity.this);
                    card.setOrientation(LinearLayout.HORIZONTAL);
                    card.setGravity(Gravity.CENTER_VERTICAL);
                    card.setPadding(dp(15), dp(12), dp(8), dp(12));
                    card.setBackground(pressable(glassBg(14)));
                    LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); clp.bottomMargin = dp(8);
                    LinearLayout texts = new LinearLayout(MainActivity.this); texts.setOrientation(LinearLayout.VERTICAL);
                    TextView n = new LTextView(MainActivity.this);
                    n.setText(htitle); n.setTextColor(INK); n.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f); n.setTypeface(sansBold()); n.setMaxLines(1); n.setEllipsize(android.text.TextUtils.TruncateAt.END);
                    texts.addView(n);
                    TextView sub = new LTextView(MainActivity.this);
                    sub.setText((hcity ? "玩家晒城市" : "工坊作品") + " · 点击再次查看"); sub.setTextColor(SUB); sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                    LinearLayout.LayoutParams slp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); slp2.topMargin = dp(4); texts.addView(sub, slp2);
                    card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    TextView del = glassChip("删除", false, new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            try {
                                org.json.JSONArray old = getHistory(); org.json.JSONArray out = new org.json.JSONArray();
                                for (int k = 0; k < old.length(); k++) { org.json.JSONObject x = old.optJSONObject(k); if (x != null && !hid.equals(x.optString("id"))) out.put(x); }
                                prefs.edit().putString("history", out.toString()).apply();
                            } catch (Exception ignored) { }
                            render[0].run();
                        }
                    });
                    card.addView(del);
                    card.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); openDetail(hid, hcity); } });
                    list.addView(card, clp);
                }
                if (shown == 0) {
                    TextView empty = new LTextView(MainActivity.this);
                    empty.setText("没有找到相关浏览记录");
                    empty.setTextColor(SUB); empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13); empty.setGravity(Gravity.CENTER); empty.setPadding(dp(10), dp(40), dp(10), dp(40));
                    list.addView(empty);
                }
            }
        };
        search.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence c, int a, int b, int d) { }
            @Override public void onTextChanged(CharSequence c, int a, int b, int d) { }
            @Override public void afterTextChanged(android.text.Editable e) { render[0].run(); }
        });
        render[0].run();
        dlg.setContentView(box);
        Window dw = dlg.getWindow(); if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow(); if (w2 != null) { WindowManager.LayoutParams lp = w2.getAttributes(); lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f); lp.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.78f); w2.setAttributes(lp); }
    }

    private void openLinkFromClipboard() {
        try {
            android.content.ClipboardManager cm = (android.content.ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip() || cm.getPrimaryClip() == null || cm.getPrimaryClip().getItemCount() == 0) {
                toast("剪贴板是空的，先复制一个 noban.ca 作品链接");
                return;
            }
            String s = cm.getPrimaryClip().getItemAt(0).coerceToText(this).toString().trim();
            String id = null;
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?:noban\\.ca)?/p/(\\d{2,7})").matcher(s);
            if (m.find()) id = m.group(1);
            else if (s.matches("\\d{2,7}")) id = s;
            if (id == null) {
                toast("剪贴板里没有识别到作品链接（例如 https://noban.ca/p/1234）");
                return;
            }
            openDetail(id, false);
        } catch (Exception e) {
            toast("读取剪贴板失败");
        }
    }

    // ---------------- 收藏 / 模型缓存管理 ----------------
    private org.json.JSONArray getFavs() {
        try { return new org.json.JSONArray(prefs.getString("favs", "[]")); }
        catch (Exception e) { return new org.json.JSONArray(); }
    }

    private boolean isFav(String id) {
        if (id == null) return false;
        org.json.JSONArray a = getFavs();
        for (int i = 0; i < a.length(); i++) {
            org.json.JSONObject o = a.optJSONObject(i);
            if (o != null && id.equals(o.optString("id"))) return true;
        }
        return false;
    }

    private void toggleFav(String id, String title, boolean city) {
        if (id == null) return;
        org.json.JSONArray old = getFavs();
        org.json.JSONArray out = new org.json.JSONArray();
        boolean removed = false;
        for (int i = 0; i < old.length(); i++) {
            org.json.JSONObject o = old.optJSONObject(i);
            if (o == null) continue;
            if (id.equals(o.optString("id"))) { removed = true; continue; }
            out.put(o);
        }
        if (!removed) {
            try {
                org.json.JSONObject o = new org.json.JSONObject();
                o.put("id", id); o.put("title", title == null ? "" : title);
                o.put("city", city ? 1 : 0); o.put("t", System.currentTimeMillis());
                out.put(o);
            } catch (Exception ignored) { }
            toast("已收藏，可在「我的 → 我的收藏」查看、分组和备注");
        } else {
            toast("已取消收藏");
        }
        prefs.edit().putString("favs", out.toString()).apply();
        refreshFavChip();
    }

    private void refreshFavChip() {
        if (favChip == null || detailId == null) return;
        boolean f = isFav(detailId);
        favChip.setText(f ? "已收藏" : "收藏");
        favChip.setTextColor(f ? accent : TXT_MUTED);
    }

    private org.json.JSONArray getFavGroups() {
        java.util.List<String> out = new java.util.ArrayList<String>();
        try {
            org.json.JSONArray a = new org.json.JSONArray(prefs.getString("favGroups", "[]"));
            for (int i = 0; i < a.length(); i++) { String g = a.optString(i, ""); if (!g.isEmpty() && !out.contains(g)) out.add(g); }
        } catch (Exception ignored) { }
        if (!out.contains("默认分组")) out.add(0, "默认分组");
        org.json.JSONArray ja = new org.json.JSONArray();
        for (String g : out) ja.put(g);
        return ja;
    }

    private void saveFavGroups(org.json.JSONArray groups) { prefs.edit().putString("favGroups", groups.toString()).apply(); }

    private void updateFavFields(String id, String group, String note) {
        try {
            org.json.JSONArray old = getFavs(); org.json.JSONArray out = new org.json.JSONArray();
            for (int i = 0; i < old.length(); i++) {
                org.json.JSONObject o = old.optJSONObject(i);
                if (o == null) continue;
                if (id.equals(o.optString("id"))) {
                    if (group != null) o.put("group", group);
                    if (note != null) o.put("note", note);
                }
                out.put(o);
            }
            prefs.edit().putString("favs", out.toString()).apply();
        } catch (Exception ignored) { }
    }

    private void promptInput(final String title, final String hint, final String initial, final OnTextDone done) {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(16));
        box.setBackground(glassBg(20));
        TextView t = new LTextView(this); t.setText(title); t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19); t.setTypeface(sansBlack());
        box.addView(t);
        final LEditText input = new LEditText(this);
        input.setHint(Lang.tr(this, hint)); input.setText(initial == null ? "" : initial); input.setSingleLine(true);
        input.setTextColor(INK); input.setHintTextColor(TXT_HINT); input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        input.setBackground(glassBg(14)); input.setPadding(dp(14), dp(11), dp(14), dp(11));
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); ilp.topMargin = dp(12); box.addView(input, ilp);
        LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); rlp.topMargin = dp(14);
        TextView cancel = glassChip("取消", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } });
        cancel.setGravity(Gravity.CENTER); cancel.setPadding(dp(10), dp(11), dp(10), dp(11));
        row.addView(cancel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView ok = new LTextView(this); ok.setText("确定"); ok.setTextColor(Color.WHITE); ok.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f); ok.setTypeface(sansBold()); ok.setGravity(Gravity.CENTER); ok.setPadding(dp(10), dp(11), dp(10), dp(11)); ok.setBackground(pressable(accentPill(18)));
        ok.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { String val = input.getText().toString().trim(); dlg.dismiss(); done.onDone(val); } });
        LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f); olp.leftMargin = dp(10);
        row.addView(ok, olp);
        box.addView(row, rlp);
        dlg.setContentView(box);
        Window dw = dlg.getWindow(); if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow(); if (w2 != null) { WindowManager.LayoutParams lp = w2.getAttributes(); lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.86f); w2.setAttributes(lp); }
    }

    private interface OnTextDone { void onDone(String value); }

    private void openFavoritesDialog() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(16), dp(18), dp(12));
        box.setBackground(glassBg(20));
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView t = new LTextView(this);
        t.setText("我的收藏");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21); t.setTypeface(sansBlack());
        top.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(glassChip("关闭", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } }));
        box.addView(top);

        final LEditText search = new LEditText(this);
        search.setHint(Lang.tr(this, "搜索收藏"));
        search.setTextColor(INK); search.setHintTextColor(TXT_HINT); search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        search.setBackground(glassBg(14)); search.setPadding(dp(14), dp(10), dp(14), dp(10)); search.setSingleLine(true);
        LinearLayout.LayoutParams splp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        splp.topMargin = dp(10);
        box.addView(search, splp);

        final HorizontalScrollView ghs = new HorizontalScrollView(this);
        ghs.setHorizontalScrollBarEnabled(false);
        final LinearLayout groupChips = new LinearLayout(this);
        groupChips.setOrientation(LinearLayout.HORIZONTAL);
        groupChips.setPadding(0, dp(10), 0, dp(2));
        ghs.addView(groupChips);
        box.addView(ghs);

        final ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        final LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, dp(8), 0, dp(4));
        sv.addView(list, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        box.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        final String[] curGroup = {"全部"};
        final Runnable[] render = new Runnable[1];
        render[0] = new Runnable() {
            @Override public void run() {
                // 分组 chips
                groupChips.removeAllViews();
                TextView allChip = glassChip("全部", "全部".equals(curGroup[0]), new View.OnClickListener() { @Override public void onClick(View v) { curGroup[0] = "全部"; render[0].run(); } });
                allChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                LinearLayout.LayoutParams lp0 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT); lp0.rightMargin = dp(6); groupChips.addView(allChip, lp0);
                org.json.JSONArray groups = getFavGroups();
                for (int i = 0; i < groups.length(); i++) {
                    final String g = groups.optString(i, "");
                    if (g.isEmpty()) continue;
                    TextView gc = glassChip(g, g.equals(curGroup[0]), new View.OnClickListener() { @Override public void onClick(View v) { curGroup[0] = g; render[0].run(); } });
                    gc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT); lp.rightMargin = dp(6); groupChips.addView(gc, lp);
                }
                TextView addG = glassChip("+ 新建分组", false, new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        promptInput("新建收藏分组", "分组名称", "", new OnTextDone() {
                            @Override public void onDone(String val) {
                                if (val == null || val.trim().isEmpty()) return;
                                val = val.trim();
                                org.json.JSONArray gs = getFavGroups();
                                boolean has = false;
                                for (int i = 0; i < gs.length(); i++) if (val.equals(gs.optString(i))) has = true;
                                if (!has) { gs.put(val); saveFavGroups(gs); }
                                curGroup[0] = val;
                                render[0].run();
                            }
                        });
                    }
                });
                addG.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                groupChips.addView(addG);

                list.removeAllViews();
                final org.json.JSONArray arr = getFavs();
                String q = search.getText().toString().trim().toLowerCase();
                int shown = 0;
                if (arr.length() == 0) {
                    TextView empty = new LTextView(MainActivity.this);
                    empty.setText("还没有收藏。\n在作品或城市详情页点右上角「收藏」，就会出现在这里。");
                    empty.setTextColor(SUB); empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13); empty.setGravity(Gravity.CENTER); empty.setLineSpacing(dp(4), 1f); empty.setPadding(dp(10), dp(40), dp(10), dp(40));
                    list.addView(empty);
                    return;
                }
                for (int i = arr.length() - 1; i >= 0; i--) {
                    final org.json.JSONObject o = arr.optJSONObject(i);
                    if (o == null) continue;
                    final String fid = o.optString("id");
                    final boolean fcity = o.optInt("city", 0) == 1;
                    String ftitle = o.optString("title", "");
                    if (ftitle.isEmpty()) ftitle = (fcity ? "城市 #" : "作品 #") + fid;
                    String fg = o.optString("group", "默认分组");
                    if (fg == null || fg.isEmpty()) fg = "默认分组";
                    final String fnote = o.optString("note", "");
                    if (!"全部".equals(curGroup[0]) && !curGroup[0].equals(fg)) continue;
                    if (!q.isEmpty() && !ftitle.toLowerCase().contains(q) && !fnote.toLowerCase().contains(q) && !fid.contains(q)) continue;
                    shown++;
                    LinearLayout card = new LinearLayout(MainActivity.this);
                    card.setOrientation(LinearLayout.VERTICAL);
                    card.setPadding(dp(15), dp(12), dp(12), dp(10));
                    card.setBackground(glassBg(16));
                    LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); clp.bottomMargin = dp(9);
                    LinearLayout texts = new LinearLayout(MainActivity.this); texts.setOrientation(LinearLayout.VERTICAL);
                    TextView n = new LTextView(MainActivity.this);
                    n.setText(ftitle); n.setTextColor(INK); n.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f); n.setTypeface(sansBold()); n.setMaxLines(1); n.setEllipsize(android.text.TextUtils.TruncateAt.END);
                    texts.addView(n);
                    TextView sub = new LTextView(MainActivity.this);
                    sub.setText((fcity ? "玩家晒城市" : "工坊作品") + " · " + fg + (fnote.isEmpty() ? "" : " · 备注：" + fnote));
                    sub.setTextColor(SUB); sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f); sub.setMaxLines(2);
                    LinearLayout.LayoutParams slp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); slp2.topMargin = dp(4); texts.addView(sub, slp2);
                    card.addView(texts);
                    LinearLayout row = new LinearLayout(MainActivity.this); row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(Gravity.CENTER_VERTICAL);
                    LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); rlp.topMargin = dp(8);
                    TextView moveBtn = glassChip("分组", false, new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            final org.json.JSONArray gs = getFavGroups();
                            final String[] names = new String[gs.length()];
                            int checked = 0;
                            for (int k = 0; k < gs.length(); k++) { names[k] = gs.optString(k); if (names[k].equals(o.optString("group", "默认分组"))) checked = k; }
                            new android.app.AlertDialog.Builder(MainActivity.this).setTitle("移动到分组").setSingleChoiceItems(names, checked, new android.content.DialogInterface.OnClickListener() {
                                @Override public void onClick(android.content.DialogInterface d, int which) {
                                    updateFavFields(fid, names[which], null);
                                    d.dismiss();
                                    render[0].run();
                                    toast("已移动到分组：" + names[which]);
                                }
                            }).setNegativeButton("取消", null).show();
                        }
                    });
                    moveBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                    row.addView(moveBtn);
                    TextView noteBtn = glassChip("备注", false, new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            promptInput("收藏备注", "写点备注，方便以后查找", fnote, new OnTextDone() {
                                @Override public void onDone(String val) { updateFavFields(fid, null, val == null ? "" : val); render[0].run(); }
                            });
                        }
                    });
                    noteBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                    LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT); nlp.leftMargin = dp(6); row.addView(noteBtn, nlp);
                    TextView viewBtn = glassChip("查看", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); openDetail(fid, fcity); } });
                    viewBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                    LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT); vlp.leftMargin = dp(6); row.addView(viewBtn, vlp);
                    TextView un = glassChip("移除", false, new View.OnClickListener() { @Override public void onClick(View v) { toggleFav(fid, "", fcity); dlg.dismiss(); openFavoritesDialog(); } });
                    un.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                    LinearLayout.LayoutParams ulp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT); ulp.leftMargin = dp(6); row.addView(un, ulp);
                    card.addView(row, rlp);
                    card.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); openDetail(fid, fcity); } });
                    list.addView(card, clp);
                }
                if (shown == 0) {
                    TextView empty = new LTextView(MainActivity.this);
                    empty.setText("这个分组还没有收藏，或没有匹配的搜索结果");
                    empty.setTextColor(SUB); empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13); empty.setGravity(Gravity.CENTER); empty.setPadding(dp(10), dp(40), dp(10), dp(40));
                    list.addView(empty);
                }
            }
        };
        search.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence c, int a, int b, int d) { }
            @Override public void onTextChanged(CharSequence c, int a, int b, int d) { }
            @Override public void afterTextChanged(android.text.Editable e) { render[0].run(); }
        });
        render[0].run();
        dlg.setContentView(box);
        Window dw = dlg.getWindow(); if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow(); if (w2 != null) { WindowManager.LayoutParams lp = w2.getAttributes(); lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.93f); lp.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.80f); w2.setAttributes(lp); }
    }

    private long dirSize(File f) {
        if (f == null || !f.exists()) return 0;
        if (f.isFile()) return f.length();
        long n = 0;
        File[] fs = f.listFiles();
        if (fs != null) for (File x : fs) n += dirSize(x);
        return n;
    }

    private String modelCacheSummary() {
        File packs = new File(getCacheDir(), "packs");
        File local = new File(getCacheDir(), "local_models");
        int count = AutoImporter.listGlbs(packs).size() + AutoImporter.listGlbs(local).size();
        long bytes = dirSize(packs) + dirSize(local);
        String sz = bytes >= 1024 * 1024 ? String.format("%.1f MB", bytes / 1048576f) : (Math.max(1, bytes / 1024) + " KB");
        return count + " 个模型 · " + sz;
    }

    private void openModelCacheDialog() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(18));
        box.setBackground(glassBg(18));
        TextView t = new LTextView(this);
        t.setText("模型缓存管理");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20); t.setTypeface(sansBlack());
        box.addView(t);
        TextView d = new LTextView(this);
        d.setText("已下载的 3D 预览模型与资产包缓存：" + modelCacheSummary() + "\n\n清理缓存只删除离线预览副本，不会影响已导入到游戏 Mods 目录的内容。");
        d.setTextColor(TXT_BODY); d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        d.setLineSpacing(dp(4), 1.02f);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = dp(10);
        box.addView(d, dlp);
        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(16);
        TextView close = glassChip("关闭", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } });
        close.setGravity(Gravity.CENTER); close.setPadding(dp(14), dp(11), dp(14), dp(11));
        btns.addView(close, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView clear = new LTextView(this);
        clear.setText("清理模型缓存");
        clear.setTextColor(Color.WHITE); clear.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f); clear.setTypeface(sansBold());
        clear.setGravity(Gravity.CENTER); clear.setPadding(dp(14), dp(11), dp(14), dp(11));
        clear.setBackground(pressable(accentPill(20)));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        clp.leftMargin = dp(10);
        clear.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                AutoImporter.deleteRec(new File(getCacheDir(), "packs"));
                AutoImporter.deleteRec(new File(getCacheDir(), "local_models"));
                dlg.dismiss();
                toast("模型缓存已清理");
                String tab = activeTab; buildUi(); showTab(tab);
            }
        });
        btns.addView(clear, clp);
        box.addView(btns, blp);
        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.86f);
            w2.setAttributes(lp);
        }
    }

    // ---------------- 本地 3D 预览：已下载 / 已导入 / 手动选择的 GLB ----------------
    private void openLocalModelsDialog() {
        ensureFileConsent(new Runnable() { @Override public void run() { openLocalModelsDialogGranted(); } });
    }

    private void openLocalModelsDialogGranted() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(18), dp(20), dp(14));
        box.setBackground(glassBg(18));
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView t = new LTextView(this);
        t.setText("本地 3D 预览");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19.5f); t.setTypeface(sansBlack());
        top.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(glassChip("关闭", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } }));
        box.addView(top);
        TextView sub = new LTextView(this);
        sub.setText("已下载 / 已导入到游戏的模型，离线也能旋转查看，不再消耗流量。");
        sub.setTextColor(SUB); sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        sub.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(6);
        box.addView(sub, slp);

        LinearLayout tools = new LinearLayout(this);
        tools.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(10);
        TextView pick = glassChip("＋ 从其他应用 / 文件导入 GLB、ZIP", false, new View.OnClickListener() {
            @Override public void onClick(View v) { pickLocalGlb(); }
        });
        pick.setGravity(Gravity.CENTER);
        pick.setPadding(dp(10), dp(10), dp(10), dp(10));
        tools.addView(pick, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        box.addView(tools, tlp);

        final ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        final LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, dp(4), 0, dp(4));
        sv.addView(list, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        llp.topMargin = dp(8);
        box.addView(sv, llp);
        TextView loading = new LTextView(this);
        loading.setText("正在查找本地模型…");
        loading.setTextColor(SUB); loading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        loading.setGravity(Gravity.CENTER);
        loading.setPadding(0, dp(30), 0, dp(30));
        list.addView(loading);

        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
            lp.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.8f);
            w2.setAttributes(lp);
        }

        final java.util.List<AutoImporter.LocalModel>[] holder = new java.util.List[1];
        runBg(new Runnable() {
            @Override public void run() {
                holder[0] = AutoImporter.listLocalModels(MainActivity.this);
            }
        }, new Runnable() {
            @Override public void run() {
                list.removeAllViews();
                java.util.List<AutoImporter.LocalModel> models = holder[0];
                if (models == null || models.isEmpty()) {
                    TextView empty = new LTextView(MainActivity.this);
                    empty.setText("还没有本地模型。\n在作品详情页点「3D 预览」或「一键导入游戏」后，模型会缓存到这里；也可以点上方按钮从手机里选一个 GLB 文件。");
                    empty.setTextColor(SUB); empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                    empty.setGravity(Gravity.CENTER);
                    empty.setLineSpacing(dp(4), 1f);
                    empty.setPadding(dp(10), dp(30), dp(10), dp(30));
                    list.addView(empty);
                    return;
                }
                java.util.Map<String, Integer> counts = new java.util.HashMap<String, Integer>();
                for (AutoImporter.LocalModel m : models) {
                    Integer c = counts.get(m.packId);
                    counts.put(m.packId, c == null ? 1 : c + 1);
                }
                for (final AutoImporter.LocalModel m : models) {
                    LinearLayout card = new LinearLayout(MainActivity.this);
                    card.setOrientation(LinearLayout.VERTICAL);
                    card.setPadding(dp(15), dp(12), dp(15), dp(10));
                    card.setBackground(glassBg(18));
                    LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    clp.bottomMargin = dp(9);
                    LinearLayout topRow = new LinearLayout(MainActivity.this);
                    topRow.setOrientation(LinearLayout.HORIZONTAL);
                    topRow.setGravity(Gravity.CENTER_VERTICAL);
                    LinearLayout texts = new LinearLayout(MainActivity.this);
                    texts.setOrientation(LinearLayout.VERTICAL);
                    TextView n = new LTextView(MainActivity.this);
                    n.setText(m.name);
                    n.setTextColor(INK); n.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f); n.setTypeface(sansBold());
                    n.setMaxLines(1); n.setEllipsize(android.text.TextUtils.TruncateAt.END);
                    texts.addView(n);
                    TextView s = new LTextView(MainActivity.this);
                    long kb = Math.max(1, m.glb.length() / 1024);
                    Integer cnt = counts.get(m.packId);
                    String src = m.fromMods ? "已导入 Mods" : ("本地文件".equals(m.packId) ? "本地文件" : (m.packId.startsWith("import_") ? "外部导入" : "已下载缓存"));
                    s.setText(src + " · " + m.packId + (cnt != null && cnt > 1 ? (" · " + cnt + " 个模型") : "") + " · " + (kb >= 1024 ? String.format("%.1f MB", kb / 1024f) : (kb + " KB")));
                    s.setTextColor(SUB); s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                    s.setMaxLines(1); s.setEllipsize(android.text.TextUtils.TruncateAt.END);
                    LinearLayout.LayoutParams slp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    slp2.topMargin = dp(4);
                    texts.addView(s, slp2);
                    topRow.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    card.addView(topRow);
                    topRow.setOnClickListener(new View.OnClickListener() {
                        @Override public void onClick(View v) { openModelViewer(m.glb, m.name); }
                    });

                    LinearLayout acts = new LinearLayout(MainActivity.this);
                    acts.setOrientation(LinearLayout.HORIZONTAL);
                    LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    alp.topMargin = dp(9);
                    TextView b1 = glassChip("3D 预览", false, new View.OnClickListener() {
                        @Override public void onClick(View v) { openModelViewer(m.glb, m.name); }
                    });
                    b1.setGravity(Gravity.CENTER);
                    acts.addView(b1, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    TextView b2 = glassChip("用其他应用打开", false, new View.OnClickListener() {
                        @Override public void onClick(View v) { openWithOtherApp(m.glb); }
                    });
                    b2.setGravity(Gravity.CENTER);
                    LinearLayout.LayoutParams b2lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.25f);
                    b2lp.leftMargin = dp(6);
                    acts.addView(b2, b2lp);
                    TextView b3 = glassChip("删除", false, new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            deleteLocalModelFile(m.glb);
                            dlg.dismiss();
                            openLocalModelsDialog();
                        }
                    });
                    b3.setTextColor(RED);
                    b3.setGravity(Gravity.CENTER);
                    LinearLayout.LayoutParams b3lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.7f);
                    b3lp.leftMargin = dp(6);
                    acts.addView(b3, b3lp);
                    card.addView(acts, alp);
                    list.addView(card, clp);
                }
            }
        }, new Runnable() {
            @Override public void run() {
                list.removeAllViews();
                TextView err = new LTextView(MainActivity.this);
                err.setText("读取本地模型失败");
                err.setTextColor(SUB); err.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                err.setGravity(Gravity.CENTER);
                err.setPadding(0, dp(30), 0, dp(30));
                list.addView(err);
            }
        });
    }

    private void pickLocalGlb() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"model/gltf-binary", "application/zip", "application/octet-stream", "*/*"});
            startActivityForResult(i, REQ_LOCAL_GLB);
        } catch (Exception e) {
            toast("无法打开文件选择器");
        }
    }

    private void pickLocalGlbFrom(final Uri uri) {
        toast("正在读取本地模型…");
        final File[] out = new File[1];
        runBg(new Runnable() {
            @Override public void run() {
                try {
                    InputStream is = getContentResolver().openInputStream(uri);
                    if (is == null) throw new IOException("无法读取文件");
                    byte[] data = Net.readAll(is);
                    is.close();
                    if (data.length < 12 || data.length > 32 * 1024 * 1024) throw new IOException("不是有效的 GLB 文件或文件过大（>32MB）");
                    File dir = new File(getCacheDir(), "local_models");
                    if (!dir.exists()) dir.mkdirs();
                    File f = new File(dir, "glb_" + System.currentTimeMillis() + ".glb");
                    FileOutputStream fos = new FileOutputStream(f);
                    fos.write(data);
                    fos.close();
                    out[0] = f;
                    Glb.Model m = Glb.parse(data, f.getName());
                    final String nm = queryName(uri);
                    ui.post(new Runnable() {
                        @Override public void run() {
                            openModelViewer(f, nm == null || nm.isEmpty() ? "本地模型" : nm);
                        }
                    });
                } catch (final Exception e) {
                    ui.post(new Runnable() {
                        @Override public void run() { toast("读取失败：" + (e.getMessage() == null ? "文件无效" : e.getMessage())); }
                    });
                }
            }
        }, null, null);
    }

    private void openModelViewer(final File glb, final String title) {
        toast("正在解析模型…");
        runBg(new Runnable() {
            @Override public void run() {
                try {
                    if (glb.length() > 48L * 1024 * 1024) throw new IOException("模型文件超过 48MB");
                    final Glb.Model m = Glb.parse(Net.readAll(new FileInputStream(glb)), glb.getName());
                    ui.post(new Runnable() {
                        @Override public void run() {
                            try { showModelDialog(m, title); }
                            catch (final Throwable t) { toast("3D 预览启动失败，已切换为普通预览"); }
                        }
                    });
                } catch (final Throwable e) {
                    ui.post(new Runnable() {
                        @Override public void run() { toast("这个模型无法预览：" + (e.getMessage() == null ? "可能不是标准 GLB 或模型太大" : e.getMessage())); }
                    });
                }
            }
        }, null, null);
    }

    private void showModelDialog(Glb.Model m, String title) {
        if (modelDialog != null) {
            try { modelDialog.dismiss(); } catch (Exception ignored) { }
        }
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(16), dp(16), dp(14));
        box.setBackground(glassBg(18));
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView t = new LTextView(this);
        t.setText("本地 3D 预览 · " + title);
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f); t.setTypeface(sansBold());
        t.setMaxLines(1); t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        top.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(glassChip("关闭", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } }));
        box.addView(top);

        FrameLayout stage = new FrameLayout(this);
        GradientDrawable sgb = new GradientDrawable();
        sgb.setCornerRadius(dp(18));
        sgb.setColor(dark ? 0xFF141821 : 0xFFEBEEF3);
        stage.setBackground(sgb);
        stage.setClipToOutline(true);
        int stageH = (int) (getResources().getDisplayMetrics().heightPixels * 0.52f);
        LinearLayout.LayoutParams stlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, stageH);
        stlp.topMargin = dp(12);
        final ModelView mv;
        try { mv = new ModelView(this); }
        catch (Throwable glErr) { toast("当前设备无法启动 3D 预览（OpenGL 不可用）"); return; }
        localModelView = mv;
        modelView = mv;
        stage.addView(mv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        box.addView(stage, stlp);
        mv.setModel(m);
        try { mv.onResume(); } catch (Exception ignored) { }

        TextView hint = new LTextView(this);
        hint.setText("单指旋转 · 双指缩放 · 三角面 " + m.triangles + " · 离线预览");
        hint.setTextColor(SUB); hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        hint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = dp(9);
        box.addView(hint, hlp);

        LinearLayout ctrl = new LinearLayout(this);
        ctrl.setOrientation(LinearLayout.HORIZONTAL);
        ctrl.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(8);
        final boolean[] auto = {true};
        TextView autoBtn = glassChip("自动旋转：开", true, null);
        autoBtn.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
            auto[0] = !auto[0];
            mv.setAutoRotate(auto[0]);
            ((TextView) v).setText(auto[0] ? "自动旋转：开" : "自动旋转：关");
        } });
        ctrl.addView(autoBtn);
        TextView resetBtn = glassChip("重置视角", false, new View.OnClickListener() { @Override public void onClick(View v) { mv.resetView(); } });
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.leftMargin = dp(8);
        ctrl.addView(resetBtn, rlp);
        box.addView(ctrl, clp);

        dlg.setOnDismissListener(new android.content.DialogInterface.OnDismissListener() {
            @Override public void onDismiss(android.content.DialogInterface dialogInterface) {
                try { mv.onPause(); } catch (Exception ignored) { }
                if (modelView == mv) modelView = null;
                if (localModelView == mv) localModelView = null;
                modelDialog = null;
            }
        });
        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.94f);
            w2.setAttributes(lp);
        }
        modelDialog = dlg;
    }

    /** 下载任务管理：列出本应用通过系统下载服务下载的安装包等文件，可安装 / 取消 / 删除。 */
    private void openDownloadManagerDialog() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(18), dp(20), dp(14));
        box.setBackground(glassBg(18));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new LTextView(this);
        title.setText("下载管理");
        title.setTextColor(INK); title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20); title.setTypeface(sansBlack());
        top.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(glassChip("刷新", false, new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); openDownloadManagerDialog(); }
        }));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.leftMargin = dp(6);
        top.addView(glassChip("关闭", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } }), clp);
        box.addView(top);

        TextView tip = new LTextView(this);
        tip.setText("列出本应用发起的下载任务：下载中显示进度，可取消；失败可重试；完成后可安装或删除文件。");
        tip.setTextColor(SUB); tip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tip.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(6);
        box.addView(tip, tlp);

        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        final LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, dp(6), 0, dp(4));
        sv.addView(list, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        slp.topMargin = dp(4);
        box.addView(sv, slp);

        final DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
        boolean any = false;
        if (dm != null) {
            android.database.Cursor c = null;
            try {
                c = dm.query(new DownloadManager.Query());
                if (c != null && c.moveToFirst()) {
                    do {
                        final long id = c.getLong(c.getColumnIndex(DownloadManager.COLUMN_ID));
                        String titleStr = null, uriStr = null, localUri = null, mediaType = null;
                        int st = DownloadManager.STATUS_PENDING;
                        long done = 0, total = -1;
                        try { titleStr = c.getString(c.getColumnIndex(DownloadManager.COLUMN_TITLE)); } catch (Exception ignored) { }
                        try { uriStr = c.getString(c.getColumnIndex(DownloadManager.COLUMN_URI)); } catch (Exception ignored) { }
                        try { localUri = c.getString(c.getColumnIndex(DownloadManager.COLUMN_LOCAL_URI)); } catch (Exception ignored) { }
                        try { mediaType = c.getString(c.getColumnIndex(DownloadManager.COLUMN_MEDIA_TYPE)); } catch (Exception ignored) { }
                        try { st = c.getInt(c.getColumnIndex(DownloadManager.COLUMN_STATUS)); } catch (Exception ignored) { }
                        try { done = c.getLong(c.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)); } catch (Exception ignored) { }
                        try { total = c.getLong(c.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)); } catch (Exception ignored) { }
                        boolean mine = (titleStr != null && (titleStr.contains("都会工坊") || titleStr.contains("大都会")))
                                || (uriStr != null && uriStr.contains("noban.ca"));
                        if (!mine) continue;
                        any = true;
                        if (titleStr == null || titleStr.trim().isEmpty()) titleStr = "下载任务 #" + id;
                        final String fTitle = titleStr, fUri = uriStr, fLocal = localUri, fType = mediaType;

                        LinearLayout card = new LinearLayout(this);
                        card.setOrientation(LinearLayout.VERTICAL);
                        card.setPadding(dp(15), dp(13), dp(15), dp(11));
                        card.setBackground(glassBg(16));
                        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        cardLp.bottomMargin = dp(10);
                        list.addView(card, cardLp);

                        TextView nm = new LTextView(this);
                        nm.setText(fTitle);
                        nm.setTextColor(INK); nm.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f); nm.setTypeface(sansBold());
                        nm.setMaxLines(2); nm.setEllipsize(android.text.TextUtils.TruncateAt.END);
                        card.addView(nm);

                        TextView stv = new LTextView(this);
                        stv.setTextColor(SUB); stv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                        LinearLayout.LayoutParams stlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        stlp.topMargin = dp(5);
                        card.addView(stv, stlp);

                        if (st == DownloadManager.STATUS_RUNNING || st == DownloadManager.STATUS_PAUSED || st == DownloadManager.STATUS_PENDING) {
                            int pct = total > 0 ? (int) Math.min(100, done * 100 / total) : -1;
                            stv.setTextColor(accent);
                            stv.setText((st == DownloadManager.STATUS_PENDING ? "准备下载…" : (st == DownloadManager.STATUS_PAUSED ? "已暂停" : "下载中"))
                                    + (pct >= 0 ? " " + pct + "%" : "") + " · " + fmtBytes(Math.max(0, done)) + (total > 0 ? " / " + fmtBytes(total) : ""));
                            ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
                            pb.setMax(100);
                            if (pct >= 0) pb.setProgress(pct); else pb.setIndeterminate(true);
                            pb.setProgressTintList(ColorStateList.valueOf(accent));
                            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(6));
                            plp.topMargin = dp(8);
                            card.addView(pb, plp);
                        } else if (st == DownloadManager.STATUS_SUCCESSFUL) {
                            stv.setTextColor(SUB);
                            stv.setText("已完成 · " + (total > 0 ? fmtBytes(total) : "文件已保存") + " · 可安装或删除");
                        } else {
                            stv.setTextColor(RED);
                            stv.setText("下载失败或已取消");
                        }

                        LinearLayout btns = new LinearLayout(this);
                        btns.setOrientation(LinearLayout.HORIZONTAL);
                        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        blp.topMargin = dp(10);
                        int first = 0;
                        if (st == DownloadManager.STATUS_SUCCESSFUL) {
                            TextView install = miniBtn("安装", true);
                            install.setOnClickListener(new View.OnClickListener() {
                                @Override public void onClick(View v) {
                                    if (dm == null) return;
                                    Uri u = dm.getUriForDownloadedFile(id);
                                    if (u == null) { toast("文件已被删除或无法读取"); return; }
                                    String lp = uriPathOf(fLocal);
                                    android.content.SharedPreferences.Editor ed = prefs.edit()
                                            .putLong("lastInstallDlId", id)
                                            .putLong("appDlId", id)
                                            .putLong("pendingInstallAt", System.currentTimeMillis())
                                            .putString("lastInstallPath", lp);
                                    if (!lp.isEmpty()) ed.putString("appApkPath", lp);
                                    ed.apply();
                                    dlg.dismiss();
                                    installApk(u);
                                }
                            });
                            btns.addView(install, btnLp(first++));
                            TextView del = miniBtn("删除文件", false);
                            del.setTextColor(RED);
                            del.setOnClickListener(new View.OnClickListener() {
                                @Override public void onClick(View v) {
                                    try { if (dm != null) dm.remove(id); } catch (Exception ignored) { }
                                    toast("已删除下载的文件与记录");
                                    dlg.dismiss();
                                    openDownloadManagerDialog();
                                }
                            });
                            btns.addView(del, btnLp(first++));
                        } else {
                            TextView cancel = miniBtn("取消下载", false);
                            cancel.setOnClickListener(new View.OnClickListener() {
                                @Override public void onClick(View v) {
                                    try { if (dm != null) dm.remove(id); } catch (Exception ignored) { }
                                    toast("已取消并移除该下载任务");
                                    dlg.dismiss();
                                    openDownloadManagerDialog();
                                }
                            });
                            btns.addView(cancel, btnLp(first++));
                            if (st != DownloadManager.STATUS_RUNNING && st != DownloadManager.STATUS_PENDING && fUri != null) {
                                TextView retry = miniBtn("重试", true);
                                retry.setOnClickListener(new View.OnClickListener() {
                                    @Override public void onClick(View v) {
                                        try {
                                            if (dm == null) return;
                                            DownloadManager.Request req = new DownloadManager.Request(Uri.parse(fUri));
                                            req.setTitle(fTitle);
                                            req.setDescription("都会工坊下载（重试）");
                                            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                                            req.setDestinationInExternalFilesDir(MainActivity.this, Environment.DIRECTORY_DOWNLOADS, "retry_" + System.currentTimeMillis() + ".apk");
                                            dm.enqueue(req);
                                            toast("已重新开始下载");
                                            dlg.dismiss();
                                            openDownloadManagerDialog();
                                        } catch (Exception e) { toast("重试失败：" + e.getMessage()); }
                                    }
                                });
                                btns.addView(retry, btnLp(first++));
                            }
                        }
                        card.addView(btns, blp);
                    } while (c.moveToNext());
                }
            } catch (Exception ignored) {
            } finally {
                if (c != null) try { c.close(); } catch (Exception ignored) { }
            }
        }
        if (!any) {
            TextView empty = new LTextView(this);
            empty.setText("暂无下载任务。\n\n在游戏下载、历史版本或软件更新里点下载后，任务会出现在这里。");
            empty.setTextColor(SUB); empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            empty.setGravity(Gravity.CENTER);
            empty.setLineSpacing(dp(4), 1f);
            empty.setPadding(dp(10), dp(40), dp(10), dp(40));
            list.addView(empty);
        }

        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
            lp.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.78f);
            w2.setAttributes(lp);
        }
    }

    private TextView miniBtn(String text, boolean primary) {
        TextView tv = new LTextView(this);
        tv.setText(text);
        tv.setTextColor(primary ? Color.WHITE : TXT_MUTED);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tv.setTypeface(primary ? sansBold() : sansMedium());
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(0, dp(9), 0, dp(9));
        tv.setBackground(pressable(primary ? accentPill(12) : glassBg(12)));
        return tv;
    }

    private LinearLayout.LayoutParams btnLp(int index) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (index > 0) lp.leftMargin = dp(10);
        return lp;
    }

    private static String fmtBytes(long b) {
        if (b <= 0) return "未知大小";
        if (b < 1024) return b + " B";
        double kb = b / 1024.0;
        if (kb < 1024) return String.format(java.util.Locale.US, "%.0f KB", kb);
        double mb = kb / 1024.0;
        if (mb < 1024) return String.format(java.util.Locale.US, "%.1f MB", mb);
        return String.format(java.util.Locale.US, "%.2f GB", mb / 1024.0);
    }

    /** 未检测到已安装游戏：既可能是未安装，也可能是系统限制读取应用列表，提供应用设置入口。 */
    private void showInstalledNotFoundDialog(String body, final String ver) {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(16));
        box.setBackground(glassBg(18));
        TextView t = new LTextView(this);
        t.setText("未检测到已安装的《大都会》");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18); t.setTypeface(sansBlack());
        box.addView(t);
        TextView d = new LTextView(this);
        d.setText(body);
        d.setTextColor(TXT_BODY); d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        d.setLineSpacing(dp(4), 1.05f);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = dp(10);
        box.addView(d, dlp);
        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(14);
        TextView set = new LTextView(this);
        set.setText("应用设置");
        set.setTextColor(INK); set.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f); set.setTypeface(sansBold());
        set.setGravity(Gravity.CENTER); set.setPadding(dp(8), dp(12), dp(8), dp(12));
        set.setBackground(pressable(glassBg(16)));
        btns.addView(set, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView dl = new LTextView(this);
        dl.setText("下载 v" + ver);
        dl.setTextColor(Color.WHITE); dl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f); dl.setTypeface(sansBold());
        dl.setGravity(Gravity.CENTER); dl.setPadding(dp(8), dp(12), dp(8), dp(12));
        dl.setBackground(pressable(accentPill(16)));
        LinearLayout.LayoutParams dllp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        dllp.leftMargin = dp(10);
        btns.addView(dl, dllp);
        box.addView(btns, blp);
        TextView gh = new LTextView(this);
        gh.setText("GitHub Issues 反馈");
        gh.setTextColor(Color.WHITE); gh.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14); gh.setTypeface(sansBold());
        gh.setGravity(Gravity.CENTER); gh.setPadding(0, dp(12), 0, dp(12));
        gh.setBackground(pressable(accentPill(16)));
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        glp.topMargin = dp(10);
        box.addView(gh, glp);
        gh.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { openGitHubFeedback(); } });
        TextView close = new LTextView(this);
        close.setText("关闭");
        close.setTextColor(SUB); close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        close.setGravity(Gravity.CENTER); close.setPadding(0, dp(12), 0, dp(2));
        box.addView(close);
        set.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                dlg.dismiss();
                try {
                    startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName())));
                } catch (Exception e) { toast("请手动到系统设置 → 应用管理 → 都会工坊 中查看权限"); }
            }
        });
        dl.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); downloadRelease(ver); } });
        close.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } });
        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
            w2.setAttributes(lp);
        }
    }

    private void showFaqDialog() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(18), dp(20), dp(14));
        box.setBackground(glassBg(18));
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new LTextView(this);
        title.setText("常见问题");
        title.setTextColor(INK); title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20); title.setTypeface(sansBlack());
        top.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(glassChip("复制", false, new View.OnClickListener() {
            @Override public void onClick(View v) { copyText("常见问题", FAQ_TEXT); }
        }));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.leftMargin = dp(6);
        top.addView(glassChip("关闭", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } }), clp);
        box.addView(top);
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        TextView body = new LTextView(this);
        body.setText(FAQ_TEXT);
        body.setTextColor(TXT_BODY); body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        body.setLineSpacing(dp(4), 1.08f);
        body.setPadding(dp(2), dp(12), dp(2), dp(8));
        sv.addView(body, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        slp.topMargin = dp(6);
        box.addView(sv, slp);
        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
            lp.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.78f);
            w2.setAttributes(lp);
        }
    }

    private static final String FAQ_TEXT =
            "都会工坊 · 常见问题\n\n" +
            "Q1：为什么点「检查游戏更新」要先授权？会不会弹系统权限窗？\n" +
            "A：检查更新需要读取已安装《大都会》的版本号并联网对比官网版本，所以先弹出应用内授权说明；Android 标准系统对该查询不弹系统窗口，若部分手机系统限制了「读取已安装应用」，会提示你去「应用设置」里开启后再试。\n\n" +
            "Q2：提示「未检测到已安装的《大都会》」，但我明明装了？\n" +
            "A：可能是手机系统限制了应用读取应用列表。点「我的 → 检查游戏更新」弹窗里的「应用设置」，在权限中允许读取已安装应用 / 应用列表后重试；或先在系统里打开一次游戏再检查。\n\n" +
            "Q3：下载完安装包为什么还要点好几次确认？\n" +
            "A：安全考虑：首次下载 / 安装会先弹出应用内「下载并安装应用」许可；同意后可在「设置 → 授权管理」里保留或撤回这项允许（允许后应用内不再每次重复问）。之后仍会进入系统「允许安装未知应用」设置，最后是 Android 系统安装确认界面。\n\n" +
            "Q4：本地 3D 预览里没有模型？\n" +
            "A：先到「我的 → 本地 3D 预览」查看已下载 / 已导入的模型；也可以在 MT 管理器、文件管理器里选一个 GLB 或 ZIP，用「其他应用打开」选择都会工坊导入。\n\n" +
            "Q5：一键导入失败 / 提示没有权限？\n" +
            "A：先确认已开启「所有文件访问权限」；Android 11 及以上仍可能限制直接写入游戏目录，系统弹出文件夹选择时请选择游戏对应的内容包目录并允许。道路包不会放进 Mods 文件夹，导入时会按资产类型区分处理。\n\n" +
            "Q6：为什么没有软件内反馈？\n" +
            "A：本应用没有后台服务器。软件问题可直接点「信息 → 问题反馈（GitHub）」进入 GitHub Issues 提交，也可以联系作者 QQ 3533212525；游戏账号 / 存档 / 充值问题请找游戏官方。\n\n" +
            "Q7：为什么应用底部写了「无后台」？\n" +
            "A：意思是本应用不设账号、没有服务器数据库，所有设置、收藏、浏览记录和授权状态都只存在你的手机里，卸载即清除，不会上传任何个人数据。\n\n" +
            "Q8：检查软件更新发现新版本，安装后数据会丢吗？\n" +
            "A：不会。覆盖安装会保留原有设置、收藏与授权状态。\n\n" +
            "Q9：怎么反馈 bug 或侵权内容？\n" +
            "A：软件 BUG 请到「信息 → 问题反馈（GitHub）」提交 Issues（附版本号、复现步骤和截图）；也可以联系作者 QQ 3533212525。侵权内容请附作品链接，核实后会协助转达站点或下架展示。";

    private void showChangelogDialog() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(18), dp(20), dp(14));
        box.setBackground(glassBg(18));
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new LTextView(this);
        title.setText("软件更新日志");
        title.setTextColor(INK); title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20); title.setTypeface(sansBlack());
        top.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(glassChip("复制", false, new View.OnClickListener() {
            @Override public void onClick(View v) { copyText("软件更新日志", CHANGELOG_TEXT); }
        }));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.leftMargin = dp(6);
        top.addView(glassChip("关闭", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } }), clp);
        box.addView(top);
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        sv.setClipToPadding(false);
        LinearLayout cards = new LinearLayout(this);
        cards.setOrientation(LinearLayout.VERTICAL);
        cards.setPadding(dp(2), dp(12), dp(2), dp(8));
        renderChangelogCards(cards);
        sv.addView(cards, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        slp.topMargin = dp(6);
        box.addView(sv, slp);
        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
            lp.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.78f);
            w2.setAttributes(lp);
        }
    }

    /** 把完整更新日志按版本拆成独立专栏卡片，每版一块、可单独复制。 */
    private void renderChangelogCards(LinearLayout parent) {
        String text = CHANGELOG_TEXT;
        int idx = text.indexOf("【");
        while (idx >= 0) {
            int next = text.indexOf("【", idx + 1);
            String block = next > 0 ? text.substring(idx, next).trim() : text.substring(idx).trim();
            int nl = block.indexOf('\n');
            String header = nl > 0 ? block.substring(0, nl).trim() : block.trim();
            String bodyText = nl > 0 ? block.substring(nl + 1).trim() : "";
            int rb = header.indexOf('】');
            String rawVer = (header.startsWith("【") && rb > 1) ? header.substring(1, rb).trim() : header;
            boolean current = header.contains("当前版本") || rawVer.equals(ownVersionName());
            final String copyBlock = block;

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(14), dp(12), dp(14), dp(12));
            card.setBackground(glassBg(16));
            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cardLp.bottomMargin = dp(10);
            card.setLayoutParams(cardLp);

            LinearLayout head = new LinearLayout(this);
            head.setOrientation(LinearLayout.HORIZONTAL);
            head.setGravity(Gravity.CENTER_VERTICAL);
            TextView tvVer = new LTextView(this);
            tvVer.setText(rawVer.startsWith("v") || rawVer.startsWith("V") ? rawVer : "v" + rawVer);
            tvVer.setTextColor(current ? accent : INK);
            tvVer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
            tvVer.setTypeface(sansBlack());
            head.addView(tvVer, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (current) {
                TextView badge = new LTextView(this);
                badge.setText("当前版本");
                badge.setTextColor(Color.WHITE);
                badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
                badge.setTypeface(sansBold());
                badge.setPadding(dp(8), dp(3), dp(8), dp(3));
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(accent); bg.setCornerRadius(dp(10));
                badge.setBackground(bg);
                LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                blp.rightMargin = dp(8);
                head.addView(badge, blp);
            }
            TextView cp = new LTextView(this);
            cp.setText("复制");
            cp.setTextColor(accent);
            cp.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            cp.setTypeface(sansBold());
            cp.setPadding(dp(8), dp(4), dp(8), dp(4));
            cp.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { copyText("更新日志", copyBlock); }
            });
            head.addView(cp);
            card.addView(head);

            if (!bodyText.isEmpty()) {
                TextView body = new LTextView(this);
                body.setText(bodyText.replace("· ", "•  "));
                body.setTextColor(TXT_BODY);
                body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.8f);
                body.setLineSpacing(dp(4), 1.08f);
                LinearLayout.LayoutParams blp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                blp2.topMargin = dp(9);
                card.addView(body, blp2);
            }
            parent.addView(card);
            if (next > 0 && text.startsWith("说明：", next)) {
                TextView note = new LTextView(this);
                note.setText(text.substring(next).trim());
                note.setTextColor(SUB);
                note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                note.setLineSpacing(dp(3), 1.06f);
                LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                nlp.topMargin = dp(4); nlp.bottomMargin = dp(4);
                parent.addView(note, nlp);
                break;
            }
            idx = next;
        }
    }

    private static final String CHANGELOG_TEXT =
            "都会工坊 1.1.3 · 软件更新日志\n\n" +
            "【1.1.3】当前版本\n" +
            "· 设置页全面更新：屏幕方向、自定义背景、界面透明度、开源与协议、GitHub 地址等入口全部上线\n" +
            "· 自定义背景：自由导入本机图片或视频作为整个软件背景，视频静音循环播放；支持调节背景遮罩\n" +
            "· 界面不透明度：卡片背景可在 30%–100% 之间调节，配合自定义背景高度自定义界面\n" +
            "· 横竖屏切换：设置中可选择跟随系统 / 竖屏 / 横屏；平板与横屏大屏自动居中内容并增加工坊列数（4 列）\n" +
            "· 工坊翻页栏及上一页 / 下一页按钮完全透明，不再遮挡作品区域\n" +
            "· 横屏专属 UI：侧边竖向导航、横向扁平页头、横屏首页独立排布、工坊 4–5 列布局\n" +
            "· 自定义背景导入处醒目提示推荐比例，并显示已导入图片 / 视频的尺寸与实际比例\n" +
            "· 修复作品详情页底部「一键导入游戏 / 仅存 ZIP」被底部导航遮挡的问题；详情页支持自定义背景透出\n" +
            "· 工坊页顶部新增「修改作品」按钮，作品详情页顶部新增「管理」按钮，输入管理码即可修改自己已发布的作品\n" +
            "· 修复主题预设被节日配色强制覆盖：雾蓝等预设现在真正全局生效\n" +
            "· 修复工坊翻页栏下方多余大块空白，翻页栏紧贴底部导航上方\n" +
            "· 移除满屏散落的雪花小圆点，界面更干净\n" +
            "· 横屏工坊重新排布：页头/搜索/分类与排序合并紧凑显示，作品列表直接可见，分页并入列表底部，去掉底部多余空白\n" +
            "· 横屏页头补上节日限定装饰摆件\n" +
            "· 设置新增「特殊 UI · 渐变」：可开关、选择方向与强度、跟随主题色或自定义起止色，实时预览并全局生效\n" +
            "· 重做主题预设选择器：改为迷你界面预览卡，带选中对勾，雾蓝/暖砂/松石/藕紫/樱粉/石墨效果一眼可见\n" +
            "· 修复横屏设置页与状态栏重叠/左侧空一条的问题，设置页现在与内容区对齐并保留左侧导航\n" +
            "· 信息页横屏主卡片压缩为单行：标题、快捷按钮与版本号并排，首屏可看到更多官方内容\n" +
            "· 在设置里切换主题/渐变后保持停留在设置页，不再被弹回上一个页面；横屏标题栏节日摆件与设置按钮留出间距\n" +
            "· 设置页重新归类为「外观与显示 / 通用与数据 / 更新与关于 / 协议与开源」四个可展开分类，默认展开第一项，点击标题展开或收起，不再一屏堆满\n" +
            "· 竖屏工坊分页栏改为按底部导航实际高度动态让位：既不遮挡文字，也不再多出一大片空白\n" +
            "· 横屏侧边栏压缩高度并重新留白，首页/工坊/+/信息/我的五个入口完整显示，不再漏掉「我的」\n" +
            "· 我的页和信息页横屏卡片更紧凑；设置新增「界面比例大小」（85% / 100% / 115% / 130%）即时生效\n" +
            "· 修复设置分类在切换语言后无法展开/内容消失的问题：分区识别改用原始标签，不再依赖被翻译后的文字\n" +
            "· 切换语言后自动留在设置页，可继续修改语言或其他设置\n" +
            "· 特殊 UI 渐变新增渐变预设：雾蓝 / 暖砂 / 松石 / 藕紫 / 樱粉 / 石墨渐变（重新调色更柔和），点击即整套切换主色与渐变\n" +
            "· 特殊 UI 渐变浓度重新调校：色彩更通透不刺眼，渐变范围更自然；底部导航与背景同向渐变，整体更协调\n" +
            "· 卡片恢复稳定统一的表面色，不再跟随渐变变色；底部导航与横屏侧栏恢复柔和渐变表面，与背景氛围呼应\n" +
            "· 修复设置页顶部发白，以及工坊分页栏后面露出下一排卡片、被遮挡的问题\n" +
            "· 工坊卡片封面对齐、标题固定两行、底部数据对齐，同一排卡片强制等高，不再一大一小\n" +
            "· 节日期间自动默认启用该节日专属渐变主题（圣诞节为红→绿渐变）；同一节日手动切换其他主题后本次节日内尊重你的选择，下个节日会再次自动切换\n" +
            "· 设置页新增开源许可协议、版权与内容授权、第三方服务说明与 GitHub / 官网地址入口\n" +
            "【1.1.2】\n" +
            "· 全界面 UI 重做：所有页面顶部改为紧凑细条页头，更矮、更不挡视野；全局卡片改为清爽扁平风格\n" +
            "· 工坊页重构：页头、搜索栏、分类与排序筛选全部并入滚动区域，向上滑动自动让出视野\n" +
            "· 首页提示条压成单行紧凑条，列表卡片更紧凑，同屏展示更多内容\n" +
            "· 新增「软件历史版本」：应用内直接下载都会工坊 1.1.1、1.1.0 旧版安装包\n" +
            "· 新增「修改已发布作品」：输入作品编号与正确管理码后，可修改标题、说明，并可选更换资产包或封面\n" +
            "· 新增开源与协议：MIT 开源许可协议、版权与内容授权、第三方服务说明；新增 GitHub 仓库、Releases、官网与官网协议入口\n" +
            "· 修复下载管理中点击安装后安装包不自动删除的问题，并自动清理历史残留安装包\n" +
            "· 保留三列工坊卡片、收藏筛选、更新日志按版本独立复制等功能\n" +
            "【1.1.0】\n" +
            "· 全新界面：固定底部导航、纯色背景与卡片、统一圆角按钮，移除悬浮导航与渐变特效\n" +
            "· 独立设置页：首页右上角设置按钮进入；我的页面只保留收藏、浏览、下载等个人内容\n" +
            "· 工坊指南改为 9 章分区浏览，上一章 / 下一章切换，示例与 AI 提示词归入对应章节\n" +
            "· 上传前本地包体检查：ZIP / JSON 结构、ID、数值、模型、体积与无关文件检查；错误阻止提交、警告可继续；可复制报告\n" +
            "· 收藏新增搜索、自定义分组、备注、移动到分组\n" +
            "· 最近浏览新增搜索与单条删除\n" +
            "· 新增本地资产页：汇总本地模型与缓存大小，可预览或删除\n" +
            "· 新增备份导出与导入（JSON 文件，收藏、分组、浏览历史、搜索记录与主题语言设置）\n" +
            "· 多语言：默认跟随系统语言，支持简体中文、繁體中文、English、日本語、한국어、Español、Français、Deutsch、Português、Русский、العربية、हिन्दी、Bahasa Indonesia、Tiếng Việt、ไทย、Türkçe、Italiano\n" +
            "· 信息页、设置页与联系作者弹窗新增 GitHub Issues 反馈入口，可直达提交 BUG\n" +
            "· 修复 3D 预览闪退（超大模型保护、解析内存优化、大内存模式）；修复单文件 JSON 资产无法下载\n" +
            "· 道路 / 路网模板不再写入 Mods，改为保存到 下载/都会工坊/ 供游戏内入口导入\n" +
            "· 授权顺序统一：先软件内说明同意再到系统弹窗 / 设置；所有文件访问入口不再直接跳系统设置\n" +
            "· 导入流程调整：先下载并完成包体检查，通过后再申请写入权限；道路包通过系统 MediaStore 保存到下载目录，不申请所有文件权限\n" +
            "· 授权管理新增所有文件访问状态与刷新按钮；GitHub 反馈首次打开提醒勿填个人信息；隐私协议同步更新\n\n" +
            "【1.0.4】\n" +
            "· 导入前自动检查、下载管理增强、崩溃日志、更新后首次进入显示更新内容\n" +
            "· 修复自动检查更新弹窗不出现；安装完成后自动删除安装包\n\n" +
            "【1.0.3】\n" +
            "· 软件更新弹窗改版（立即更新 / 稍后更新 / 跳过此版本）；修复更新弹窗没有下载按钮\n\n" +
            "【1.0.2】\n" +
            "· 工坊指南完善；界面分组标题、菜单卡片、卡片圆角与底栏选中态升级\n\n" +
            "【1.0.1】\n" +
            "· 软件更新改为读取 GitHub Releases；修复授权管理闪退\n\n" +
            "【1.0 正式版】\n" +
            "· 游戏更新公告支持配图，按官网图文顺序完整展示最近 3 篇\n" +
            "· 首页快捷条加回官方 QQ 交流群入口\n" +
            "· 我的页新增下载管理：查看进度、安装、取消、删除下载\n" +
            "· 信息页新增免责声明、软件更新日志；新增联系软件作者（QQ 3533212525）\n" +
            "· 检查更新前先询问授权：读取已安装游戏版本号并联网比对，可随时撤回\n" +
            "· 图片 / 文件访问采用应用内同意 + 系统权限双重弹窗，可在我的页撤回\n" +
            "· 下载 / 安装安装包前先弹出应用内许可，再走系统未知来源确认\n" +
            "· 全新极简几何应用图标；加载动画改为主题色圆弧\n" +
            "· 精简重复入口，重写并优化用户协议、隐私协议与免责声明\n" +
            "· 移除无后台的软件反馈功能，统一改由作者 QQ 与官方 QQ 群反馈\n· 首页新增「本应用提示」（非官方 / 免费 / 无后台 / 防诈骗）；修复检查更新读不到已装游戏版本、新增常见问题与上传草稿自动保存\n· 1.0 正式版发布\n\n" +
            "【0.5.1】\n" +
            "· 首次启动必须确认同意《用户协议与风险提示》，同意后才加载内容\n" +
            "· 新增使用规范与禁止行为、内容举报、不可抗力、法律适用等风险条款\n\n" +
            "【0.5】\n" +
            "· 清理信息页 / 我的页 / 首页重复入口：信息页只放官方内容，我的页只放个人工具与设置\n" +
            "· 版本号改为 0.5 系列\n\n" +
            "【2.4.0】\n" +
            "· 首页 / 工坊新增三套布局预设：经典、紧凑、列表（我的 → 首页 / 工坊布局）\n" +
            "· 上传页重新分区为「基本信息」与「资产文件与截图」，昵称与管理码并排\n\n" +
            "【2.3.x】\n" +
            "· 彻底删除液态玻璃，改为简约纯色卡片与中性背景；导航栏全透明\n" +
            "· 信息页、我的页菜单改为两列网格，一屏可见更多功能\n" +
            "· 新增系统分享、最近浏览、粘贴链接打开、双击当前 Tab 回顶\n\n" +
            "【2.2.0 及更早】\n" +
            "· 自更新（内置下载安装）、游戏版本检查、收藏、模型缓存管理\n" +
            "· 本地模型支持用其他应用打开 / 删除 / 外部导入 GLB、ZIP、APK\n" +
            "· 一键导入游戏 Mods 目录、本地 3D 预览、工坊指南示例复制\n" +
            "· 无图资源自动替补图标、安卓 / 苹果历史版本分区、官方 QQ 群状态弹窗\n" +
            "· 原生客户端重写：首页玩家晒城市与热门模组、工坊搜索筛选、上传作品、深色模式与主题色自定义\n\n" +
            "说明：本应用无后台服务器，所有更新均通过应用内检查与直接安装 APK 完成。";

    private void showDisclaimerDialog() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(18), dp(20), dp(14));
        box.setBackground(glassBg(18));
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new LTextView(this);
        title.setText("免责声明");
        title.setTextColor(INK); title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20); title.setTypeface(sansBlack());
        top.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(glassChip("复制", false, new View.OnClickListener() {
            @Override public void onClick(View v) { copyText("免责声明", DISCLAIMER_TEXT); }
        }));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.leftMargin = dp(6);
        top.addView(glassChip("关闭", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } }), clp);
        box.addView(top);
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        TextView body = new LTextView(this);
        body.setText(DISCLAIMER_TEXT);
        body.setTextColor(TXT_BODY); body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        body.setLineSpacing(dp(4), 1.08f);
        body.setPadding(dp(2), dp(12), dp(2), dp(8));
        sv.addView(body, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        slp.topMargin = dp(6);
        box.addView(sv, slp);
        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
            lp.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.78f);
            w2.setAttributes(lp);
        }
    }

    private static final String AUTHOR_QQ = "3533212525";

    private void showContactAuthorDialog() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(16));
        box.setBackground(glassBg(18));
        TextView t = new LTextView(this);
        t.setText("联系软件作者");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19); t.setTypeface(sansBlack());
        box.addView(t);
        TextView who = new LTextView(this);
        who.setText("都会工坊（本应用）开发者 · 不是《大都会》游戏官方 · 本软件无后台服务器");
        who.setTextColor(SUB); who.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wlp.topMargin = dp(4);
        box.addView(who, wlp);
        TextView qq = new LTextView(this);
        qq.setText(AUTHOR_QQ);
        qq.setTextColor(accent); qq.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30); qq.setTypeface(sansBlack());
        qq.setGravity(Gravity.CENTER);
        qq.setPadding(0, dp(14), 0, dp(4));
        box.addView(qq, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView lb = new LTextView(this);
        lb.setText("作者 QQ（点击上方号码可复制）");
        lb.setTextColor(SUB); lb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        lb.setGravity(Gravity.CENTER);
        box.addView(lb);
        TextView d = new LTextView(this);
        d.setText("\n· 软件本身的 BUG 可以直接点下方「GitHub Issues 反馈」，附上问题描述与截图即可；\n· 也可以联系作者 QQ 反馈软件问题、功能建议与内容侵权；\n· 游戏本体问题（账号、充值、存档、玩法、封号）请找《大都会》游戏官方，作者无法处理；\n· 作者不会以任何名义索要账号密码、验证码、管理码或要求转账，谨防冒充诈骗。");
        d.setTextColor(TXT_BODY); d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        d.setLineSpacing(dp(3), 1.05f);
        box.addView(d);
        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(14);
        TextView copy = new LTextView(this);
        copy.setText("复制 QQ 号");
        copy.setTextColor(INK); copy.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14); copy.setTypeface(sansBold());
        copy.setGravity(Gravity.CENTER); copy.setPadding(0, dp(12), 0, dp(12));
        copy.setBackground(pressable(glassBg(16)));
        btns.addView(copy, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView openQq = new LTextView(this);
        openQq.setText("打开 QQ 添加");
        openQq.setTextColor(Color.WHITE); openQq.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14); openQq.setTypeface(sansBold());
        openQq.setGravity(Gravity.CENTER); openQq.setPadding(0, dp(12), 0, dp(12));
        openQq.setBackground(pressable(accentPill(16)));
        LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        olp.leftMargin = dp(10);
        btns.addView(openQq, olp);
        box.addView(btns, blp);
        TextView gh = new LTextView(this);
        gh.setText("GitHub Issues 反馈");
        gh.setTextColor(Color.WHITE); gh.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14); gh.setTypeface(sansBold());
        gh.setGravity(Gravity.CENTER); gh.setPadding(0, dp(12), 0, dp(12));
        gh.setBackground(pressable(accentPill(16)));
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        glp.topMargin = dp(10);
        box.addView(gh, glp);
        gh.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { openGitHubFeedback(); } });
        TextView close = new LTextView(this);
        close.setText("关闭");
        close.setTextColor(SUB); close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        close.setGravity(Gravity.CENTER); close.setPadding(0, dp(12), 0, dp(2));
        box.addView(close);
        qq.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { copyText("作者 QQ", AUTHOR_QQ); } });
        copy.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { copyText("作者 QQ", AUTHOR_QQ); } });
        openQq.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    copyText("作者 QQ", AUTHOR_QQ);
                    android.content.Intent i = new android.content.Intent(android.content.Intent.ACTION_VIEW, Uri.parse("mqqwpa://im/chat?chat_type=wpa&uin=" + AUTHOR_QQ + "&version=1"));
                    startActivity(i);
                } catch (Exception e) {
                    toast("已复制作者 QQ，请打开 QQ 手动搜索添加");
                }
            }
        });
        close.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } });
        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.9f);
            w2.setAttributes(lp);
        }
    }

    private static final String DISCLAIMER_TEXT = "都会工坊免责声明\n" +
            "更新日期：2026-12-26　适用版本：1.1.1\n\n" +
            "1. 非官方性质\n" +
            "都会工坊是第三方爱好者独立开发的辅助工具，与《大都会 METROPOLIS》游戏开发商、发行商、noban.ca 运营方及腾讯 QQ 均无隶属、代理、授权或合作关系，不代表任何官方立场。\n\n" +
            "2. 内容来源与版权\n" +
            "应用内展示的玩家城市、工坊作品、公告、版本信息、下载链接、QQ 群号等均来自公开渠道或第三方网站，仅作展示与转载，不对其真实性、完整性、时效性、合法性或安全性作任何保证。游戏本体及素材、商标、模型、图片的版权归各自权利人所有；如有侵权，权利人可通过作者 QQ 3533212525 或联系作者 QQ 3533212525，我们将第一时间核实并协助处理或下架展示。\n\n" +
            "3. 使用自负其责\n" +
            "你通过本应用下载、安装、导入或预览的第三方安装包、资产包、GLB / ZIP 文件应自行判断风险。因使用第三方内容或本应用导致的游戏崩溃、存档损坏、封号、设备异常、数据丢失、流量消耗等后果由你自行承担，开发者不承担直接或间接责任。\n\n" +
            "4. 免费、非商业与无后台\n" +
            "本应用没有后台服务器，不设账号系统，开发者不收集、不存储、不出售任何用户数据，也不存在任何付费会员或运营方收益。\n" +
            "本应用完全免费，不售卖商品、会员、激活码或下载次数，不提供代充、代练、账号交易、外挂或破解服务。任何以本应用名义收费、索要账号密码、验证码、管理码或要求转账的行为均与开发者无关，请立即拒绝并举报。\n\n" +
            "5. 服务可用性\n" +
            "本应用按「现状」提供，可能因官网改版、接口变化、系统升级、网络故障、不可抗力等出现内容缺失、加载失败或功能暂停，开发者不保证持续可用，也不承担由此产生的损失。\n\n" +
            "6. 第三方平台\n" +
            "应用内指向的官网、TestFlight、QQ 群及其他应用适用其自身协议与隐私政策，本应用无法控制其内容与安全性，不对其行为负责。\n\n" +
            "7. 通知与适用\n" +
            "本声明的更新将在应用内「信息 → 免责声明」公布，自公布之日起生效；本声明适用中华人民共和国法律（不含冲突法规则）。如任何条款被认定无效，不影响其余条款效力。\n\n" +
            "8. 解释与联系\n" +
            "本声明为《用户协议与风险提示》《隐私协议》的组成部分，如有不一致，以更有利于保护用户合法权益及遵守法律法规的约定为准。举报、更正或合作请联系作者 QQ 3533212525。";

    private void showAbout() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(22), dp(22), dp(18));
        box.setBackground(glassBg(18));
        TextView t = new LTextView(this);
        t.setText("都会工坊");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20); t.setTypeface(sansBlack());
        box.addView(t);
        TextView d = new LTextView(this);
        d.setText("版本 " + ownVersionName() + "\n都会工坊 " + ownVersionName() + " · 原生大都会创意工坊客户端：玩家晒城市、热门模组、在线与本地 3D 模型预览、一键导入游戏 Mods 目录、上传作品；简约风界面与主题色自定义，支持深色模式、安卓 / 苹果下载与安卓历史版本、工坊指南示例复制、无图资源自动替补图标、收藏、外部应用导入与打开、游戏版本更新检查与软件内置自更新。\n\n数据来源 noban.ca，非官方客户端。\n本软件无后台服务器：不设账号、不收集和上传个人数据，设置与记录只保存在本机。\n作者 QQ：'" + AUTHOR_QQ + "'");
        d.setTextColor(TXT_BODY); d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        d.setLineSpacing(dp(4), 1.02f);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = dp(10);
        box.addView(d, dlp);
        TextView close = new LTextView(this);
        close.setText("知道了");
        close.setTextColor(Color.WHITE);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        close.setTypeface(sansBold());
        close.setGravity(Gravity.CENTER);
        close.setPadding(0, dp(12), 0, dp(12));
        close.setBackground(pressable(accentPill(22)));
        close.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } });
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(16);
        box.addView(close, clp);
        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.86f);
            w2.setAttributes(lp);
        }
    }

    private String guideText() {
        return "《大都会》创意工坊 · 工坊指南\n（按官网教程整理，适合新手照着做）\n\n" +
                "一、现在能做什么\n" +
                "· 数值 Mod：tuning.json，改造价、服务容量、覆盖范围、车速、跟车、起步加速度（入门）\n" +
                "· 道路 / 铁路：roads.json，改车道、宽度、中央带、人行道、限速、公交道等（入门）\n" +
                "· 借用外观的建筑：buildings.json，不建模，用游戏自带外观\n" +
                "· 自制模型的建筑：buildings.json + models/*.glb（需要建模）\n" +
                "· 区划风格：一整套建筑一起在区划里生长\n" +
                "· 立交模板：在游戏里修好立交后保存分享\n" +
                "暂未开放：车辆、树木、街道道具、公共服务功能、里程碑、科技树、政策，以及带代码的 Mod。\n\n" +
                "二、包结构与命名\n" +
                "一个包就是一个文件夹，压缩成 zip 上传：\n" +
                "  <包id>/pack.json\n  <包id>/buildings.json\n  <包id>/roads.json（可选）\n  <包id>/tuning.json（可选）\n  <包id>/templates/*.json（可选）\n  <包id>/models/*.glb\n" +
                "规则：\n" +
                "· 文件夹名、pack.json 里的 id 以及各文件里的 id 必须完全一致\n" +
                "· 包 id 只能使用小写字母、数字、_ - .\n" +
                "· 子项 id 必须以「包 id + 点」开头，例如 xiaoming.roads.avenue\n" +
                "· JSON 不能写注释，不能出现中文引号、中文逗号，最后一项后面不能多逗号\n\n" +
                "三、数值 Mod（tuning.json）\n" +
                "需要游戏 1.0.3 及以上；安装后重启游戏才生效；多个 Mod 改同一项时按文件夹名排序，排在后面的生效；不影响存档，删除后数值恢复默认。\n" +
                "目前可改六项，都是倍数（1 = 游戏默认）：\n" +
                "· traffic.speed_scale　车速（相对限速）　0.6–1.4\n" +
                "· economy.build_cost_scale　建造造价　0.25–4\n" +
                "· services.capacity_scale　服务容量　0.5–2\n" +
                "· services.range_scale　覆盖范围　0.5–2\n" +
                "· traffic.headway_scale　跟车时距　0.6–1.6\n" +
                "· traffic.acceleration_scale　起步加速度　0.6–1.6\n\n" +
                "四、道路（roads.json）\n" +
                "每条道路可填：\n" +
                "· tier：small / medium / large / highway\n" +
                "· lanesForward 1–6，lanesBackward 0–6（反向为 0 是单行道）\n" +
                "· laneWidth 2.5–5 米；median 0–12 米（单行道必须为 0）\n" +
                "· sidewalk 0 或 1–8 米；speedKmh 10–160\n" +
                "· busLanes 写车道编号，如 [0, 2]，每个方向至少给普通车留一条\n" +
                "路面、标线、护栏、路灯和行道树由游戏按这些数字自动生成，不需要图片或模型。\n\n" +
                "五、建筑与 3D 模型\n" +
                "· 不建模：用 look 借用自带外观（如 res-row/0），再设置占地、高度、住户数或岗位数\n" +
                "· 自制模型：仅收 glTF 2.0 二进制 .glb，贴图打包在文件内\n" +
                "· 单位米；原点在正门一侧地面的中点，正门朝 +Z；占地每格 4 米，模型不能超出占地\n" +
                "· 近景模型不超过 10,000 个三角形、2 个材质、3 张贴图\n" +
                "· 夜间亮窗：在自发光贴图中把窗户画成白色，其余画成黑色\n" +
                "· 在区划里生长：写 \"grow\": true 和 \"modelLevel\": 1，并使用带贴图的自制模型；整套风格用 styles 声明名称，建筑用 styleSet 指向它\n" +
                "· 安装后，在游戏的「地标 → 内容包」中手动放置\n\n" +
                "六、立交模板\n" +
                "主菜单打开资产编辑器 → 修建一座立交 → 点「存为立交模板」→ 从立交中心按住向外拖动圈选要保存的道路 → 命名。安装后在道路面板的「立交」中使用。\n\n" +
                "七、上传与审核\n" +
                "在「上传作品」填写名称、说明、选择 zip 资产包和预览截图，类型选「资产」（数值 Mod 也选资产），并设置 6–20 位管理码（更新或下架作品时要用）。网站会按游戏规则逐项检查，不合规会列出需要修改的位置。仅上传本人制作的内容，不要用其他游戏的模型、贴图、名称或商标。\n\n" +
                "八、常见问题\n" +
                "· 提示 id 不正确 → 检查文件夹名与所有文件里的 id 是否一致，是否只用了小写字母、数字、_ - .\n" +
                "· 提示不是有效的 JSON → 检查中文标点、最后一项后多余的逗号、文件里写了注释\n" +
                "· 安装后数值没变化 → 重启游戏，确认游戏版本 1.0.3 及以上\n" +
                "· 建筑没有在区划里生长 → 看作品页写明的原因：grow / modelLevel、模型贴图、占地是否过大\n" +
                "· 删除作品后城市 → 可以照常打开，相关道路和区划建筑由相近的自带内容代替\n\n" +
                "九、用 AI 帮忙写\n" +
                "把官网「给 AI 的说明」全文和一个相近的示例发给 AI，再说明想要的效果；下面有可直接复制的提示词。AI 写出的文件请以网站检查的结果为准。";
    }

    // ============================================================ 页面切换
    private void showTab(String tab) {
        if (settingsOverlay != null) closeSettingsPage();
        activeTab = tab;
        pageHome.setVisibility("home".equals(tab) ? View.VISIBLE : View.GONE);
        pageWorkshop.setVisibility("workshop".equals(tab) ? View.VISIBLE : View.GONE);
        pageUpload.setVisibility("upload".equals(tab) ? View.VISIBLE : View.GONE);
        pageInfo.setVisibility("info".equals(tab) ? View.VISIBLE : View.GONE);
        pageMine.setVisibility("mine".equals(tab) ? View.VISIBLE : View.GONE);
        if ("workshop".equals(tab) && !wsLoaded && !wsLoading) loadWorkshop(1);
        if ("home".equals(tab) && !homeLoaded) loadHome(false);
        updateNav();
        ui.post(new Runnable() { @Override public void run() { refreshNavBackdrop(); } });
    }

    // ---------------- 崩溃日志（仅保存在本机，不自动上传） ----------------
    private static boolean crashLoggerInstalled = false;
    private void installCrashLogger() {
        if (crashLoggerInstalled) return;
        crashLoggerInstalled = true;
        final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override public void uncaughtException(Thread th, Throwable ex) {
                try {
                    java.io.StringWriter sw = new java.io.StringWriter();
                    java.io.PrintWriter pw = new java.io.PrintWriter(sw);
                    pw.println("时间：" + new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.CHINA).format(new java.util.Date()));
                    pw.println("版本：" + ownVersionName() + " (" + ownVersionCode() + ")");
                    pw.println("系统：Android " + android.os.Build.VERSION.RELEASE + " / " + android.os.Build.MODEL);
                    pw.println("线程：" + th.getName());
                    pw.println();
                    ex.printStackTrace(pw);
                    pw.flush();
                    java.io.File f = new java.io.File(getFilesDir(), "last_crash.txt");
                    java.io.FileOutputStream fo = new java.io.FileOutputStream(f);
                    fo.write(sw.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
                    fo.close();
                } catch (Throwable ignored) { }
                if (prev != null) prev.uncaughtException(th, ex);
            }
        });
    }

    private File crashLogFile() { return new File(getFilesDir(), "last_crash.txt"); }

    private String crashLogSummary() {
        File f = crashLogFile();
        if (f.isFile() && f.length() > 0) {
            long t = f.lastModified();
            return "上次异常已记录 · " + new java.text.SimpleDateFormat("MM-dd HH:mm", java.util.Locale.CHINA).format(new java.util.Date(t)) + " · 点击查看或复制";
        }
        return "暂无崩溃记录 · 出错时可复制发给作者";
    }

    private void openCrashLogDialog() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(18), dp(20), dp(14));
        box.setBackground(glassBg(18));
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView t = new LTextView(this);
        t.setText("崩溃日志");
        t.setTextColor(INK); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20); t.setTypeface(sansBlack());
        top.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(glassChip("关闭", false, new View.OnClickListener() { @Override public void onClick(View v) { dlg.dismiss(); } }));
        box.addView(top);

        String content = "";
        File f = crashLogFile();
        if (f.isFile()) { try { content = AutoImporter.readTextPublic(f); } catch (Exception ignored) { } }
        if (content.trim().isEmpty()) content = "暂无崩溃记录。\n\n如果应用闪退，重新打开后这里会记录上次异常信息，可复制后发给作者 QQ 3533212525（不会自动上传）。";

        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        TextView body = new LTextView(this);
        body.setText(content);
        body.setTextColor(TXT_BODY); body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        body.setTypeface(Typeface.MONOSPACE);
        body.setLineSpacing(dp(3), 1.02f);
        sv.addView(body, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        slp.topMargin = dp(10);
        box.addView(sv, slp);

        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(12);
        final String copyContent = content;
        TextView copy = glassChip("复制日志", false, null);
        copy.setGravity(Gravity.CENTER); copy.setPadding(dp(10), dp(11), dp(10), dp(11));
        copy.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { copyText("崩溃日志", copyContent); }
        });
        btns.addView(copy, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView clear = glassChip("清空日志", false, null);
        clear.setGravity(Gravity.CENTER); clear.setPadding(dp(10), dp(11), dp(10), dp(11));
        clear.setTextColor(RED);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        clp.leftMargin = dp(10);
        clear.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try { crashLogFile().delete(); } catch (Exception ignored) { }
                dlg.dismiss();
                toast("已清空崩溃日志");
                rebuildMine();
            }
        });
        btns.addView(clear, clp);
        box.addView(btns, blp);

        dlg.setContentView(box);
        Window dw = dlg.getWindow();
        if (dw != null) dw.setBackgroundDrawable(new ColorDrawable(0));
        dlg.show();
        Window w2 = dlg.getWindow();
        if (w2 != null) {
            WindowManager.LayoutParams lp = w2.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92f);
            lp.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.78f);
            w2.setAttributes(lp);
        }
    }

    private void toast(String s) { Toast.makeText(this, Lang.tr(this, s), Toast.LENGTH_SHORT).show(); }

    @Override protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("tab", activeTab);
    }

    @Override public void onBackPressed() {
        if (settingsOverlay != null) { closeSettingsPage(); return; }
        if (detailOverlay != null) {
            closeDetail();
            return;
        }
        if (!"home".equals(activeTab)) {
            showTab("home");
            return;
        }
        super.onBackPressed();
    }

    @Override protected void onResume() {
        super.onResume();
        ui.removeCallbacks(backdropTicker);
        ui.postDelayed(backdropTicker, 120);
        if (customBgVideo != null) customBgVideo.resumePlayback();
        cleanupInstalledApks();
        if (modelView != null) {
            try { modelView.onResume(); } catch (Exception ignored) { }
        }
        if (pendingInstallAction != null && canInstallPackages()) {
            Runnable r = pendingInstallAction;
            pendingInstallAction = null;
            r.run();
        }
        if (pendingAppUpdateUrl != null && canInstallPackages()) {
            String u = pendingAppUpdateUrl;
            pendingAppUpdateUrl = null;
            downloadAppUpdate(u);
        }
        if (pendingAllFilesAction != null) {
            Runnable r = pendingAllFilesAction;
            pendingAllFilesAction = null;
            if (hasAllFilesAccess()) r.run();
            else toast("未开启「所有文件访问权限」，相关功能暂不可用");
        }
        if (root != null) {
            HolidayTheme.Festival now = HolidayTheme.current(new java.util.Date());
            String nowKey = (holidayAuto && now != null) ? now.id : "";
            String curKey = (holidayAuto && activeHoliday != null) ? activeHoliday.id : "";
            if (!nowKey.equals(curKey)) {
                HolidayMusic.stop();
                applyThemeColors();
                String tab = activeTab;
                buildUi();
                showTab(tab);

            } else {
                refreshHolidayMusicUi();
            }
        }
    }

    @Override protected void onPause() {
        ui.removeCallbacks(backdropTicker);
        if (customBgVideo != null) customBgVideo.pausePlayback();
        HolidayMusic.stop();
        refreshHolidayMusicUi();
        if (modelView != null) {
            try { modelView.onPause(); } catch (Exception ignored) { }
        }
        super.onPause();
    }

    @Override protected void onDestroy() {
        if (customBgVideo != null) { try { customBgVideo.stopPlayback(); } catch (Exception ignored) { } }
        if (dlReceiver != null) { try { unregisterReceiver(dlReceiver); } catch (Exception ignored) { } dlReceiver = null; }
        if (pkgReceiver != null) { try { unregisterReceiver(pkgReceiver); } catch (Exception ignored) { } pkgReceiver = null; }
        if (modelDialog != null) { try { modelDialog.dismiss(); } catch (Exception ignored) { } }
        closeDetail();
        bg.shutdownNow();
        super.onDestroy();
    }
}