#!/bin/bash
# 都会工坊 构建脚本（开源版，不含任何密钥或本机路径）
# 用法：
#   WORKSHOP_TOOLCHAIN=/path/to/toolchain KEYSTORE=keystore.jks KEYSTORE_PASS=你的密码 ./build.sh <versionCode> <versionName>
set -e
cd "$(dirname "$0")"
VC=${1:-1}; VN=${2:-1.0}

TOOLS=${WORKSHOP_TOOLCHAIN:?请设置 WORKSHOP_TOOLCHAIN 为工具链目录（需含 android-14/aapt2、android-34/android.jar、ecj.jar）}
A="$TOOLS/android-14"
JAR="$TOOLS/android-34/android.jar"
ECJ="${ECJ_JAR:-$TOOLS/ecj.jar}"
KS="${KEYSTORE:-keystore.jks}"
KEY_ALIAS="${KEY_ALIAS:-workshop}"
: "${KEYSTORE_PASS:?请通过环境变量 KEYSTORE_PASS 提供签名密码（不要写进脚本）}"

rm -rf build/classes build/gen build/dex build/res.zip build/*.apk build/*.idsig
mkdir -p build/classes build/gen build/dex dist

"$A/aapt2" compile --dir res -o build/res.zip
"$A/aapt2" link -o build/unsigned.apk -I "$JAR" --manifest AndroidManifest.xml -R build/res.zip \
  --java build/gen --min-sdk-version 24 --target-sdk-version 34 \
  --version-code "$VC" --version-name "$VN" --auto-add-overlay

java -jar "$ECJ" -8 -nowarn -bootclasspath "$JAR" -d build/classes $(find src build/gen -name '*.java')

"$A/d8" --min-api 24 --lib "$JAR" --output build/dex $(find build/classes -name '*.class')

python3 - <<'PY'
import zipfile
src='build/unsigned.apk'; dst='build/withdex.apk'
zin=zipfile.ZipFile(src); zout=zipfile.ZipFile(dst,'w',zipfile.ZIP_DEFLATED)
for it in zin.infolist():
    if it.filename.startswith('META-INF/') and it.filename.endswith(('.SF','.RSA','.MF')): continue
    if it.filename=='classes.dex': continue
    zout.writestr(it, zin.read(it.filename))
zout.write('build/dex/classes.dex','classes.dex'); zout.close()
PY

"$A/zipalign" -f 4 build/withdex.apk build/aligned.apk
"$A/apksigner" sign --ks "$KS" --ks-pass env:KEYSTORE_PASS --key-pass env:KEYSTORE_PASS \
  --ks-key-alias "$KEY_ALIAS" --out build/app-signed.apk build/aligned.apk
cp build/app-signed.apk "dist/都会工坊-${VN}-${VC}.apk"
ls -la "dist/都会工坊-${VN}-${VC}.apk"
