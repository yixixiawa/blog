4/7
result：服务器的mysql已经安装完毕，接口已经接入完毕，前端也可以正常显示，家内局域网已经可以进行ssh互相连接，接下来就是开放公网等一系列的问题需要解决。

4/8
问题出现了，因为没有外网访问权所以没法直接在国内下载docker，找国内源？ (错误)
直接按配置配就行，docker的官方网站 https://docs.docker.com/engine/install/debian/#install-using-the-repository
那么这个连接被拒绝是什么意思？
sudo curl -fsSL https://download.docker.com/linux/debian/gpg -o /etc/apt/keyrings/docker.asc

将服务器的docker安装好，启动redis调用服务，今天把jwt认证问题给解决了

4/9
docker存在无法访问外网的问题就放弃使用 ，直接使用了apt安装了redis，效果都一样？
/etc/redis/redis.conf 修改redis信息

4/10
今天刷了一天蓝桥，没怎么赶进度，今天尝试把redis的jwttoken自己写一遍，之后预计的更新就是