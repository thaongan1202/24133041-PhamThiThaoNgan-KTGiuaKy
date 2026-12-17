#!/bin/bash
set -eu
cd "$(dirname "$0")/quylop03"
echo "Sổ Quỹ • Phạm Thị Thảo Ngân • Đề 03"
echo "Mở http://127.0.0.1:18095/ sau khi ứng dụng sẵn sàng."
if curl -fsS --max-time 4 http://127.0.0.1:18095/ 2>/dev/null | grep -q 'Sổ Quỹ'; then
  echo "Ứng dụng đang chạy."
  exit 0
fi
if [ ! -f target/quylop03.war ]; then
  if ! command -v mvn >/dev/null && [ -x "$HOME/.sdkman/candidates/maven/current/bin/mvn" ]; then
    export PATH="$HOME/.sdkman/candidates/maven/current/bin:$PATH"
  fi
  mvn clean verify
fi
exec java -jar target/quylop03.war
