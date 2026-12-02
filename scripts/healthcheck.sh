#!/usr/bin/env bash
# ---------------------------------------------------------------
# 部署后一键验证脚本（实验七加固点 2）
# 用法：
#   ./scripts/healthcheck.sh http://127.0.0.1:8080/lab7-deploy
#   ./scripts/healthcheck.sh http://8.136.145.223:8080/lab5-deploy
# 退出码：0 全部通过 / 1 有失败项（可挂到 CI 或 systemd ExecStartPost）
# ---------------------------------------------------------------
set -u
BASE="${1:-http://127.0.0.1:8080/lab7-deploy}"
BASE="${BASE%/}"
PASS=0
FAIL=0
ok()  { PASS=$((PASS+1)); printf '  [PASS] %-26s %s\n' "$1" "$2"; }
bad() { FAIL=$((FAIL+1)); printf '  [FAIL] %-26s %s\n' "$1" "$2"; }

echo "== 1/5 健康检查 =="
BODY=$(curl -s -m 10 "$BASE/health?format=text")
CODE=$(curl -s -o /dev/null -w '%{http_code}' -m 10 "$BASE/health")
echo "$BODY" | sed 's/^/    /'
if [ "$CODE" = "200" ] && echo "$BODY" | grep -q '^status=UP'; then
  ok "GET /health" "HTTP $CODE, status=UP"
else
  bad "GET /health" "HTTP $CODE；见上方 reason 行"
fi

echo "== 2/5 数据库表 =="
for t in tb_user tb_equipment tb_borrow_request tb_operation_log; do
  line=$(echo "$BODY" | grep "^table:$t ")
  if echo "$line" | grep -q ' OK '; then ok "table:$t" "${line#*OK  }"; else bad "table:$t" "$line"; fi
done

echo "== 3/5 页面可达 =="
for p in "/" "/login" "/health"; do
  c=$(curl -s -o /dev/null -w '%{http_code}' -m 10 "$BASE$p")
  if [ "$c" = "200" ] || [ "$c" = "302" ]; then ok "GET $p" "HTTP $c"; else bad "GET $p" "HTTP $c"; fi
done

echo "== 4/5 登录与受保护页面 =="
JAR=$(mktemp)
curl -s -c "$JAR" -b "$JAR" -o /dev/null "$BASE/login"
curl -s -c "$JAR" -b "$JAR" -o /dev/null -d 'username=teacher&password=123456' "$BASE/login"
for p in "/equipment/list" "/borrow/list" "/borrow/apply"; do
  c=$(curl -s -c "$JAR" -b "$JAR" -o /dev/null -w '%{http_code}' -m 10 "$BASE$p")
  if [ "$c" = "200" ]; then ok "teacher GET $p" "HTTP $c"; else bad "teacher GET $p" "HTTP $c"; fi
done

echo "== 5/5 未登录拦截 =="
c=$(curl -s -o /dev/null -w '%{http_code}' -m 10 "$BASE/equipment/list")
if [ "$c" = "302" ]; then ok "匿名访问被拦截" "HTTP 302 -> login"; else bad "匿名访问被拦截" "HTTP $c（期望 302）"; fi

echo
echo "结果：PASS=$PASS FAIL=$FAIL"
if [ "$FAIL" -eq 0 ]; then echo "部署验证通过"; else echo "部署验证未通过"; exit 1; fi
