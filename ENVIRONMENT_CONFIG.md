# 博客项目环境变量配置说明

## 概述

本项目已将配置文件改为使用环境变量形式，以提高安全性和部署灵活性。

## 环境配置文件

- `application.yaml` - 主配置文件，使用环境变量和默认值
- `application_dev.yaml` - 开发环境专用配置
- `application_srod.yaml` - 生产环境专用配置

## 环境变量文件

- `.env.example` - 环境变量示例文件（可提交到版本控制）
- `.env.dev` - 开发环境变量配置
- `.env.prod` - 生产环境变量配置

## 使用方法

### 1. 开发环境

1. 复制 `.env.example` 为 `.env` 或直接使用 `.env.dev`
   ```bash
   cp .env.example .env
   # 或
   cp .env.dev .env
   ```

2. 根据实际情况修改环境变量值

3. 启动应用时指定 profile：
   ```bash
   java -jar your-app.jar --spring.profiles.active=dev
   ```

### 2. 生产环境

1. 使用 `.env.prod` 作为模板创建生产环境配置
2. 修改敏感信息（数据库密码、Redis密码、JWT密钥等）
3. 启动应用：
   ```bash
   java -jar your-app.jar --spring.profiles.active=prod
   ```

### 3. 使用系统环境变量

也可以直接在系统中设置环境变量，而不使用 `.env` 文件：

**Windows (PowerShell):**
```powershell
$env:DB_PASSWORD="your_password"
$env:REDIS_PASSWORD="your_redis_password"
```

**Linux/Mac:**
```bash
export DB_PASSWORD="your_password"
export REDIS_PASSWORD="your_redis_password"
```

## 重要环境变量说明

### 数据库配置
- `DB_URL` - 数据库连接URL
- `DB_USERNAME` - 数据库用户名
- `DB_PASSWORD` - 数据库密码 ⚠️ 敏感信息

### Redis配置
- `REDIS_HOST` - Redis服务器地址
- `REDIS_PORT` - Redis端口
- `REDIS_PASSWORD` - Redis密码 ⚠️ 敏感信息

### 服务器配置
- `SERVER_PORT` - 服务器端口
- `SERVER_CONTEXT_PATH` - 应用上下文路径

### 安全配置
- `JWT_SECRET` - JWT签名密钥 ⚠️ 敏感信息
- `JWT_EXPIRATION` - JWT过期时间

## 安全注意事项

1. **永远不要**将包含敏感信息的 `.env` 文件提交到版本控制系统
2. 生产环境中的敏感信息应该：
   - 使用环境变量管理工具（如 HashiCorp Vault）
   - 使用云服务提供商的密钥管理服务
   - 使用 Kubernetes Secrets
3. 定期更换密码和密钥
4. 使用强密码和足够长的JWT密钥

## 环境切换

通过 `spring.profiles.active` 参数可以轻松切换环境：

- 开发环境：`--spring.profiles.active=dev`
- 生产环境：`--spring.profiles.active=prod`
- 默认环境：不指定或指定为 `default`

## 故障排查

1. 检查环境变量是否正确设置
2. 确认配置文件语法正确
3. 查看应用启动日志确认加载的配置
4. 使用 `/actuator/env` 端点查看当前环境变量（需启用actuator）

## 配置优先级

Spring Boot 配置加载优先级（从高到低）：
1. 命令行参数
2. 系统环境变量
3. application-{profile}.yaml
4. application.yaml
5. 默认值
