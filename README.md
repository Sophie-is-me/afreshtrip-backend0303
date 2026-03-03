2025-10-18增加账户表和交易记录表
功能说明：
1.审核通过后，自动在 accounts 表中为该接单员创建一条记录。
2.每次接单完成后，根据订单金额在 transaction_logs 中插入一条收入记录，并更新 accounts.balance。
3.提现时，先插入一条提现申请（可选），审核通过后在 transaction_logs 中插入一条负金额的提现记录，并扣减余额。
4.查看账单时，查询 transaction_logs 中该接单员的所有记录。
5.查看余额时，查询 accounts 表中的 balance 字段。


20260223
在 users.client_acc 中添加 is_deleted 字段

20260224
在 finance.orders 中加入 order_no 订单号字段
在 social.blog_articles 中加入 view_count 查看数量 字段 like_count 点赞数量 字段

20260225
加入数据库表 public.t_upload_file
nginx配置文件
/etc/nginx/sites-available


20260302
上线服务器
java运行存放地址：
/root/java/
启动命令：
nohup java -jar -Xms256m -Xmx256m -XX:+UseG1GC -Dspring.profiles.active=prod -Dfile.encoding=UTF-8 publish-1.0-SNAPSHOT.jar > app.log 2>&1 &


前端运行地址：
/home/dist

nginx配置文件
/etc/nginx/conf.d/default

配置内容：
##
# 注释部分保留你的原有注释，仅修改核心配置
##

# Default server configuration
server {
# 只保留具体域名，删除多余的 server_name _;
server_name afreshtrip.cn;

    # 根目录指向 Vue 静态文件（删除重复的 root 定义）
    root /home/dist;
    index index.html index.htm;


    # SSL 核心配置（Certbot 自动生成的保留）
    listen 443 ssl; # managed by Certbot
    ssl_certificate /etc/letsencrypt/live/afreshtrip.cn/fullchain.pem; # managed by Certbot
    ssl_certificate_key /etc/letsencrypt/live/afreshtrip.cn/privkey.pem; # managed by Certbot
    include /etc/letsencrypt/options-ssl-nginx.conf; # managed by Certbot
    ssl_dhparam /etc/letsencrypt/ssl-dhparams.pem; # managed by Certbot

    # 优化 HTTPS 安全性（新增）
    ssl_protocols TLSv1.2 TLSv1.3;
    add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;
 

    # 前端 Vue 路由（仅保留一个 location /）
    location / {
        try_files $uri $uri/ /index.html;
    }

    # 后端 API 代理（/admin → 9000）
    location /web/ {
        proxy_pass http://127.0.0.1:9000/web/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;

          # 核心：添加超时配置（解决短信接口超时）
        proxy_connect_timeout 30s;        # Nginx连接后端的超时时间（默认60s，缩短更合理）
        proxy_send_timeout 30s;           # Nginx向后端发送请求的超时时间
        proxy_read_timeout 120s;          # 关键：等待后端响应的超时时间（短信接口建议设120s）
        proxy_buffer_size 64k;            # 缓冲区大小，提升响应效率
        proxy_buffers 4 64k;
        proxy_busy_buffers_size 128k;
        
        # 长连接优化（减少连接建立耗时）
        proxy_http_version 1.1;
        proxy_set_header Connection "";
    }

  

    # 禁止访问 .htaccess 文件（保留）
    location ~ /\.ht {
        deny all;
    }
}

# 80 端口：HTTP 强制跳转到 HTTPS（简化配置）
server {
listen 80;
listen [::]:80;
server_name afreshtrip.cn;

    # 核心逻辑：所有 HTTP 请求跳转到 HTTPS
    #return 301 https://$host$request_uri;
}


