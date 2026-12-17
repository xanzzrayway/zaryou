set -e
J=/usr/lib/android-sdk/platforms/android-23/android.jar
L=$(for n in commons-compress commons-io commons-codec commons-lang3 xz; do [ -f /usr/share/java/$n.jar ] && echo /usr/share/java/$n.jar; done)
CP=$J:$(echo $L|tr ' ' :)
mkdir -p lib; S=""; for j in $L; do cp $j lib/; zip -qd lib/$(basename $j) "META-INF/versions/*" module-info.class || true; S="$S lib/$(basename $j)"; done; L=$S
rm -rf obj/* *.apk classes*.dex
javac -nowarn --release 8 -encoding utf8 -cp $CP -d obj src/id/arsip/*.java
dalvik-exchange --dex --min-sdk-version=26 --multi-dex --output=. obj $L
aapt package -f -M AndroidManifest.xml -S res -I $J -F u.apk
zip -qj u.apk classes*.dex
zipalign -f 4 u.apk a.apk
[ -f k.jks ] || keytool -genkeypair -keystore k.jks -storepass android -keypass android -alias k -keyalg RSA -validity 10000 -dname CN=Arsip
mkdir -p out
apksigner sign --ks k.jks --ks-pass pass:android --out out/Arsip.apk a.apk
apksigner verify out/Arsip.apk && ls -la out
