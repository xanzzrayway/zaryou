#!/data/data/com.termux/files/usr/bin/bash
set -e
gh auth status >/dev/null 2>&1 || gh auth login -h github.com -p https -w
gh auth setup-git
U=$(gh api user -q .login); I=$(gh api user -q .id)
[ -d .git ] || git init -q -b main
git config user.name "$U"; git config user.email "$I+$U@users.noreply.github.com"
git add -A; git commit -qm "Arsip: versi awal" || true
gh repo create arsip-material3 --private --source=. --remote=origin --push
echo "Menunggu GitHub Actions..."
ID=""; while [ -z "$ID" ]; do sleep 5; ID=$(gh run list -L1 --json databaseId -q '.[0].databaseId'); done
gh run watch "$ID" --exit-status
gh run download "$ID" -n Arsip-apk -D "$HOME/storage/downloads/arsip-build"
echo "Selesai: folder Download/arsip-build/Arsip.apk"
