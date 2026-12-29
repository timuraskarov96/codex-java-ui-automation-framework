#!/usr/bin/env bash
set -euo pipefail

results=build/allure-results
if ! compgen -G "$results/*-result.json" >/dev/null; then
  echo "Нет результатов текущего запуска. Сохраняем предыдущий отчёт Pages." >&2
  exit 1
fi

version=2.46.2
archive="allure-commandline-$version.tgz"
curl -fsSL --retry 3 "https://repo.maven.apache.org/maven2/io/qameta/allure/allure-commandline/$version/$archive" -o "$archive"
echo "83021e2c02e9a3487df249ef7bbf51c1b9f23b722bd288c6d1785609303e0df8  $archive" | sha256sum -c -
tar -xzf "$archive"
printf '{"name":"GitLab CI","type":"gitlab","buildOrder":%s,"buildName":"Pipeline #%s (%s)","buildUrl":"%s"}\n' \
  "$CI_PIPELINE_ID" "$CI_PIPELINE_ID" "$CI_COMMIT_SHORT_SHA" "$CI_PIPELINE_URL" > "$results/executor.json"
"allure-$version/bin/allure" generate "$results" -o public
test -s public/index.html
test -s public/widgets/summary.json
echo "Allure Report: $CI_PAGES_URL"
