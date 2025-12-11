# SCM项目

## 开发环境准备

在开始开发前，请确保已安装Docker和Docker Compose。然后运行以下命令启动所有依赖服务：

```bash
docker-compose up -d
```

该命令将启动以下服务：
- MySQL 8.0: 端口 3306
- Redis 7: 端口 6379
- Nacos 2.0.3: 端口 8848 (standalone模式)

## 项目结构

```
scm-platform/      # 后端服务代码
scm-frontend/      # 前端代码
```

## 开发说明

1. 启动依赖服务：`docker-compose up -d`
2. 后端服务开发：进入 `scm-platform/` 目录进行开发
3. 前端服务开发：进入 `scm-frontend/` 目录进行开发

## 停止服务

当开发完成后，可以使用以下命令停止所有依赖服务：

```bash
docker-compose down
```