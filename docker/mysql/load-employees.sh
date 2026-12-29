#!/usr/bin/env bash
# Chạy bên trong container mysql; gọi qua scripts/load-employees.ps1 hoặc scripts/load-employees.sh.
set -euo pipefail

COMMIT=56a76a99ec409d70764319a97fa426f7ecaa1ffe
export MYSQL_PWD="$MYSQL_ROOT_PASSWORD"

exists=$(mysql -uroot -N -e "SELECT COUNT(*) FROM information_schema.schemata WHERE schema_name = 'employees'")
if [ "$exists" != "0" ] && [ "${1:-}" != "--force" ]; then
  echo "Database employees đã tồn tại. Muốn xóa và nạp lại từ đầu, hãy chạy lại với tùy chọn force (xem README)." >&2
  exit 1
fi

work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT

echo "Đang tải datacharmer/test_db..."
curl -fsSL --retry 3 -o "$work/test_db.tar.gz" "https://codeload.github.com/datacharmer/test_db/tar.gz/$COMMIT"
tar -xzf "$work/test_db.tar.gz" -C "$work" --strip-components=1

echo "Đang nạp dữ liệu, có thể mất vài phút..."
cd "$work"
mysql -uroot < employees.sql
mysql -uroot -e "GRANT ALL PRIVILEGES ON employees.* TO '$MYSQL_USER'@'%'"

echo "Xong. Số nhân viên: $(mysql -uroot -N -e 'SELECT COUNT(*) FROM employees.employees') (đúng phải là 300024)"
