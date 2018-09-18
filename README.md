# 极客单车

## 游戏说明

本游戏通过各种传感器探测单车的骑行速度，以及头盔的旋转角度。这些数据会被输入到一段控制程序中，该程序将这些原始数据转换为控制数据，并以此控制游戏中的角色行动。

参赛选手需要完成该控制程序的编写，并亲自骑上单车，控制游戏中的角色完成游戏。

## 代码说明

本项目基于 Spring Boot 构建，大部分的框架代码都已经写好，参赛选手仅需要完成两个类型的实现：`CustomAccHandler` 和 `CustomYawHandler`。有关这两个类型及其方法的详细描述，请参考代码中的文档，尤其是接口 `AccHandler` 和 `YawHandler` 中的文档。

注：是否了解项目中其余代码的功能对实现本控制程序并不必要，选手可以结合自身情况决定是否浏览代码以了解更多细节。

## 开发环境

* JDK 1.8
* Maven 3.x
* IDE

## 代码构建和运行

使用以下命令构建：

```bash
$ mvn clean package
```

使用以下命令运行：

```bash
$ mvn spring-boot:run
```

## 系统部署

系统部署需要在阿里云上的 EDAS 服务中完成，具体操作方法请参考文档或详询现场支持人员。

## 调试与验证

有如下几种办法可以对完成的项目进行调试与验证。

### 直接上线

如果对自己的代码非常有信心，可以直接上线运行并查看输出日志。但是每人仅有三次上线部署的机会，请珍惜使用。

### 单元测试

`CustomAccHandler` 和 `CustomYawHandler` 这两个类型是非常容易进行单元测试的，可以通过详尽的单元测试用例验证程序的正确性。

### 本地联调

如果需要在本地联调，请按以下步骤进行。

第一步，使用 `mvn spring-boot:run` 命令启动系统，然后在浏览器（建议使用 Firefox 浏览器）中访问 `http://localhost:8080/test/index.html` 页面，并打开浏览器控制台，点击 `Connect` 按钮，观察控制台输出，确保没有异常出现。

第二步，下载、安装并配置 [https://mosquitto.org/download/](Mosquitto)，这是一个 MQTT 客户端。

第三步，使用以下命令向系统发送数据，然后观察浏览器控制台中的日志。

```bash
$ mosquitto_pub -h localhost -i test -t /mqtt/acc -m <TOTP Token>
$ mosquitto_pub -h localhost -i test -t /mqtt/yaw -m [<x value>,<y value>,<z value>]
```

注：由于加速度数据是通过 TOTP 算法生成的一个 Token 数据，不是很容易模拟，可以通过运行 `CustomAccHandler` 中的 `main` 方法临时生成，Token 有效期为 30 秒。
