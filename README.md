高并发秒杀系统
基于 Spring Boot 实现的高并发订单秒杀系统，包含前后端完整代码、防超卖、接口限流、压力测试功能。
项目介绍
本项目是一个高并发秒杀系统，用于模拟电商场景下的商品秒杀功能。系统能够处理大量用户同时下单的请求，保证不超卖、不重复下单、系统稳定。
功能亮点
高并发秒杀下单
库存严格控制，防止超卖
接口限流保护，避免系统崩溃
前后端分离，页面直接可用
内置压力测试脚本，可测试并发性能
开箱即用，无需配置数据库
技术栈
后端：Spring Boot
数据库：H2 内存库
前端：HTML + JavaScript
压测：Python
构建工具：Maven
快速启动
下载项目
运行项目：
plaintext
mvn spring-boot:run
打开浏览器访问：
plaintext
http://localhost:8081
即可进入秒杀页面进行测试。
项目结构
plaintext
src/             # 所有Java代码 + 前端页面
pom.xml          # 项目依赖配置
loadtest.py      # 压力测试脚本
README.md        # 项目说明
压力测试
运行根目录下的压测脚本：
plaintext
python loadtest.py
可模拟大量用户同时秒杀，测试系统稳定性。
作者
zhanguowei46-source项目完整代码已开源在 GitHub。
