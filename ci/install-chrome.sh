#!/usr/bin/env bash
set -euo pipefail

# Chrome for Testing и ChromeDriver должны иметь одну версию.
version=159.0.8154.112
export DEBIAN_FRONTEND=noninteractive
apt-get update -qq
apt-get install -y --no-install-recommends curl unzip fonts-liberation fonts-dejavu-core \
  libasound2t64 libatk-bridge2.0-0t64 libatk1.0-0t64 libcups2t64 libdbus-1-3 \
  libdrm2 libgbm1 libgtk-3-0t64 libnspr4 libnss3 libx11-xcb1 libxcomposite1 \
  libxdamage1 libxfixes3 libxkbcommon0 libxrandr2 xdg-utils

for package in chrome chromedriver; do
  archive="$package-linux64.zip"
  curl -fsSL --retry 3 "https://storage.googleapis.com/chrome-for-testing-public/$version/linux64/$archive" -o "/tmp/$archive"
  unzip -q "/tmp/$archive" -d /opt
done
ln -s /opt/chrome-linux64/chrome /usr/bin/google-chrome
ln -s /opt/chromedriver-linux64/chromedriver /usr/local/bin/chromedriver
google-chrome --version
chromedriver --version
