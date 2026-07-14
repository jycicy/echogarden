# EchoGarden 生产环境 Docker Compose 部署指南

此目录是为您编译、打包并保存完毕的 **一键部署资源包**。您只需要将此文件夹上传到服务器，即可拉起全部服务。

---

## 📦 1. 资源包文件清单
* `echogarden-backend.tar` (约 100MB)：已在本地构建完毕的 Spring Boot 后端镜像。
* `echogarden-frontend.tar` (约 45MB)：已在本地编译好的 Nuxt 3 生产 Node 镜像。
* `docker-compose.yml`：多容器服务编排配置文件（已做 2G 内存限制优化）。
* `nginx.conf`：前后台反向代理网关配置（已优化 SSE 流式打字机效果输出）。

---

## 🚚 2. 上传与部署步骤

### 第一步：将此文件夹上传至您的服务器
使用 SCP、SFTP 或 Xshell 将 `docker-dist` 文件夹上传到您服务器的某个工作目录下，例如：`/var/www/echogarden`。

### 第二步：在服务器上加载 Docker 镜像
进入上传的目录，执行以下命令将本地镜像导入到服务器的 Docker 引擎中：
```bash
cd /var/www/echogarden

# 导入后端镜像
docker load -i echogarden-backend.tar

# 导入前端镜像
docker load -i echogarden-frontend.tar
```
*验证导入*：输入 `docker images`，如能看到 `echogarden-backend` 和 `echogarden-frontend` 代表导入成功。

### 第三步：配置服务器的 Swap（虚拟内存，建议步骤）
为了保障 2C2G 服务器稳定不卡死，建议在服务器上执行以下命令开启 2GB Swap：
```bash
# 1. 创建 2GB 的 Swap 交换文件
dd if=/dev/zero of=/swapfile bs=1M count=2048

# 2. 赋予安全权限
chmod 600 /swapfile

# 3. 格式化并启用
mkswap /swapfile
swapon /swapfile

# 4. 设置开机自启
echo "/swapfile swap swap defaults 0 0" >> /etc/fstab
```

### 第四步：一键拉起服务 (docker-compose)
在当前目录下，执行以下命令后台运行所有容器：
```bash
docker-compose up -d
```
> **注意**：首次启动时，服务器的 Docker 会自动在后台拉取官方的数据库镜像 `pgvector/pgvector:16-pgdg` 和网关镜像 `nginx:alpine`，拉取完毕后所有容器自动运行。

---

## 🔍 3. 常用运维管理命令

* **查看所有容器运行状态**：
  ```bash
  docker-compose ps
  ```
* **查看后端 API 日志（诊断排错）**：
  ```bash
  docker-compose logs -f backend
  ```
* **查看 Nginx 网关日志**：
  ```bash
  docker-compose logs -f nginx
  ```
* **重启所有服务**：
  ```bash
  docker-compose restart
  ```
* **停止所有服务（不删除数据）**：
  ```bash
  docker-compose down
  ```
* **清理停用的资源释放磁盘**：
  ```bash
  docker system prune -a --volumes
  ```
