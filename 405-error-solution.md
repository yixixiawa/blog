# 405错误排查和解决方案

## 问题分析
根据错误日志，主要问题是：
1. API请求返回HTML页面而不是JSON数据
2. 这表明Nginx没有正确将API请求转发到Spring Boot后端

## 已做的修复

### 1. Nginx配置修复
- 修复了API路径匹配规则：`^/(api|content|user|tag|comment|upload|img)` (移除了末尾的`/`)
- 这样可以正确匹配 `/tag` 而不仅仅是 `/tag/`

### 2. 前端日志增强
- 在axios拦截器中添加详细的请求和响应日志
- 在Tag服务中增加HTML响应检测和处理

### 3. API测试工具
- 创建了API连通性测试工具，可以检测服务器配置问题

## 部署时检查清单

### 服务器端检查
1. **检查Spring Boot服务状态**
   ```bash
   # 检查Java进程是否运行
   ps aux | grep java
   
   # 检查端口18800是否被监听
   netstat -tlnp | grep 18800
   
   # 检查应用日志
   tail -f /path/to/your/app/logs/application.log
   ```

2. **检查Nginx配置**
   ```bash
   # 测试Nginx配置
   nginx -t
   
   # 重新加载Nginx配置
   nginx -s reload
   
   # 检查Nginx错误日志
   tail -f /var/log/nginx/error.log
   ```

3. **测试后端API直连**
   ```bash
   # 直接测试Spring Boot服务
   curl -X GET http://localhost:18800/tag
   
   # 通过Nginx测试
   curl -X GET http://yixixiawa.top/tag
   ```

### 常见问题和解决方案

1. **Spring Boot服务没有启动**
   - 解决：启动Spring Boot应用
   - 检查：`java -jar your-app.jar --server.port=18800`

2. **端口被占用**
   - 解决：更换端口或杀死占用进程
   - 检查：`lsof -i :18800`

3. **防火墙阻挡**
   - 解决：开放18800端口
   - 检查：`ufw status` 或 `iptables -L`

4. **Nginx配置路径问题**
   - 解决：确保location规则正确匹配
   - 检查：`nginx -T` 查看最终配置

5. **CORS问题**
   - 解决：检查Spring Boot和Nginx的CORS配置
   - 确保两者都正确配置了CORS头

## 生产环境特殊注意事项

1. **环境变量检查**
   - 确保`NODE_ENV=production`
   - 检查前端构建是否使用正确的API地址

2. **SSL证书问题**
   - 如果使用HTTPS，确保证书配置正确
   - 混合内容问题（HTTPS页面请求HTTP API）

3. **负载均衡配置**
   - 如果使用负载均衡，检查后端服务健康状态
   - 确保会话粘性配置正确

## 调试命令

```bash
# 查看实时访问日志
tail -f /var/log/nginx/access.log

# 查看实时错误日志
tail -f /var/log/nginx/error.log

# 检查系统资源
top
df -h

# 检查网络连接
ss -tlnp | grep -E ':80|:18800'
```

## 紧急修复方案

如果问题持续，可以临时使用以下方案：

1. **直接代理到后端**
   ```nginx
   location / {
       proxy_pass http://127.0.0.1:18800/;
   }
   ```

2. **增加调试日志**
   ```nginx
   error_log /var/log/nginx/error.log debug;
   ```

3. **简化CORS配置**
   ```nginx
   add_header Access-Control-Allow-Origin "*" always;
   add_header Access-Control-Allow-Methods "*" always;
   add_header Access-Control-Allow-Headers "*" always;
   ```

请按照以上检查清单逐步排查问题。