1.服务器地址 ：47.94.202.5 
2.前端打包存放地址： /home/dist/ 文件夹下
3.后端打包存放地址 /root/java/ 文件夹
4.nginx配置
 1.生成证书 
    certbot certonly --webroot -w /home/dist -d afreshtrip.cn
 2.转到配置文件
  vi /etc/nginx/conf.d/default.conf
 3.修改配置文件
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

4.重启nginx
systemctl restart nginx

5.启动java程序
nohup java -jar -Xms256m -Xmx256m -XX:+UseG1GC -Dspring.profiles.active=prod -Dfile.encoding=UTF-8 publish-1.0-SNAPSHOT.jar > app.log 2>&1 &



停止服务：
sudo systemctl stop admin.service
# 停止原有服务（如果还在运行）
sudo systemctl stop admin.service

# 启动修改后的服务
sudo systemctl start admin.service

# 查看服务状态，确认是否正常运行
sudo systemctl status admin.service

# 查看日志，验证输出是否正确
cat /root/java/app.log


停止服务：
sudo systemctl stop user.service
# 停止原有服务（如果还在运行）
sudo systemctl stop user.service

# 启动修改后的服务
sudo systemctl start user.service

# 查看服务状态，确认是否正常运行
sudo systemctl status user.service

# 查看日志，验证输出是否正确
cat /root/java/app.log

# 刷新
systemctl daemon-reload
