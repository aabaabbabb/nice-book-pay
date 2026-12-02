#!/bin/bash
# nice-book-pay 部署/自动重启 一键脚本
# 用法: sudo bash setup.sh
set -e

JAR_DIR=/opt/nice-book-pay
LOG_DIR=/var/log/nice-book-pay

# 1. 创建目录
mkdir -p "$JAR_DIR" "$LOG_DIR"

# 2. 如果 app.jar 不在 /opt/nice-book-pay，先手动拷贝:
#    scp target/app.jar root@服务器:/opt/nice-book-pay/

# 3. 安装 systemd 服务
cp nice-book-pay.service /etc/systemd/system/nice-book-pay.service

# 4. 重载并启动
systemctl daemon-reload
systemctl enable nice-book-pay
systemctl restart nice-book-pay

# 5. 查看状态
sleep 3
systemctl status nice-book-pay --no-pager
echo
echo "查看实时日志: journalctl -u nice-book-pay -f"
