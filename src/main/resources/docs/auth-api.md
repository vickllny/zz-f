# AuthController 接口文档

本文档对应控制器：`com.vickllny.zz.app.controller.AuthController`

## 统一返回结构

所有接口均返回统一结构：

```json
{
  "code": "0",
  "message": "success",
  "data": {}
}
```

失败示例：

```json
{
  "code": "TOO_MANY_REQUESTS",
  "message": "请求过于频繁，请稍后再试",
  "data": null
}
```

## 1. 获取图形验证码

- URL：`/app/api/v1/auth/captcha`
- 请求方式：`GET`
- 是否需要登录：否
- 接口说明：生成 4 位图形验证码，返回验证码 ID 和 Base64 图片数据，验证码默认有效期 5 分钟。

### 请求参数

无请求体，无 Query 参数。

### 响应参数

响应体：

```json
{
  "code": "0",
  "message": "success",
  "data": {
    "captchaId": "1ab2c3d4-e5f6-7890-ab12-cd34ef56ab78",
    "imageBase64": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAA..."
  }
}
```

`data` 字段说明：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| captchaId | String | 图形验证码唯一 ID |
| imageBase64 | String | Base64 图片数据，前缀为 `data:image/png;base64,` |

## 2. 发送短信验证码

- URL：`/app/api/v1/auth/sms/send`
- 请求方式：`POST`
- 是否需要登录：否
- 接口说明：发送短信验证码前会校验图形验证码，并执行手机号、IP、设备维度的限流与黑名单检查。当前短信验证码仍为 MVP 固定值 `123456`，仅通过日志模拟发送。

### 请求参数

请求体：

```json
{
  "phone": "13800000000",
  "captchaId": "1ab2c3d4-e5f6-7890-ab12-cd34ef56ab78",
  "captchaCode": "A8D2",
  "deviceId": "device_xxx",
  "platform": "android"
}
```

字段说明：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| phone | String | 是 | 手机号，格式要求：`^1\\d{10}$` |
| captchaId | String | 是 | 图形验证码 ID |
| captchaCode | String | 是 | 图形验证码内容，校验时忽略大小写 |
| deviceId | String | 是 | 设备唯一标识 |
| platform | String | 是 | 平台标识，例如 `android`、`ios` |

### 响应参数

响应体：

```json
{
  "code": "0",
  "message": "success",
  "data": null
}
```

### 可能的错误响应

图形验证码错误或失效：

```json
{
  "code": "CAPTCHA_INVALID",
  "message": "图形验证码错误或已失效",
  "data": null
}
```

请求过于频繁：

```json
{
  "code": "TOO_MANY_REQUESTS",
  "message": "请求过于频繁，请稍后再试",
  "data": null
}
```

命中黑名单：

```json
{
  "code": "BLACKLISTED",
  "message": "请求存在风险，暂时无法处理",
  "data": null
}
```

## 3. 短信验证码登录

- URL：`/app/api/v1/auth/login/sms`
- 请求方式：`POST`
- 是否需要登录：否
- 接口说明：执行黑名单、登录锁定、IP/设备限流、短信验证码校验；登录成功返回 Access Token、Refresh Token 与用户信息。用户不存在时自动注册。

### 请求参数

请求体：

```json
{
  "phone": "13800000000",
  "code": "123456",
  "deviceId": "device_xxx",
  "platform": "android"
}
```

字段说明：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| phone | String | 是 | 手机号，格式要求：`^1\\d{10}$` |
| code | String | 是 | 6 位短信验证码 |
| deviceId | String | 是 | 设备唯一标识 |
| platform | String | 是 | 平台标识，例如 `android`、`ios` |

### 响应参数

响应体：

```json
{
  "code": "0",
  "message": "success",
  "data": {
    "token": "access_token_xxx",
    "expiresIn": 7200,
    "refreshToken": "refresh_token_xxx",
    "refreshExpiresIn": 604800,
    "user": {
      "id": 1,
      "phone": "13800000000",
      "nickname": "用户"
    }
  }
}
```

`data` 字段说明：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| token | String | JWT Access Token |
| expiresIn | Long | Access Token 有效期，单位秒 |
| refreshToken | String | Refresh Token |
| refreshExpiresIn | Long | Refresh Token 有效期，单位秒 |
| user | Object | 当前登录用户信息 |

`data.user` 字段说明：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | Long | 用户 ID |
| phone | String | 手机号 |
| nickname | String | 用户昵称，自动注册用户默认为 `用户` |

### 可能的错误响应

短信验证码错误：

```json
{
  "code": "SMS_CODE_INVALID",
  "message": "短信验证码错误或已失效",
  "data": null
}
```

短信验证码过期：

```json
{
  "code": "SMS_CODE_EXPIRED",
  "message": "短信验证码错误或已失效",
  "data": null
}
```

登录锁定：

```json
{
  "code": "LOGIN_LOCKED",
  "message": "登录失败次数过多，请稍后再试",
  "data": null
}
```

## 4. 刷新 Token

- URL：`/app/api/v1/auth/token/refresh`
- 请求方式：`POST`
- 是否需要登录：否
- 接口说明：不依赖 JWT，但会执行黑名单校验、IP/设备限流，并校验 Redis 中 Refresh Token 的服务端状态。当前默认启用 Rotation，刷新成功后旧 Refresh Token 立即失效。

### 请求参数

请求体：

```json
{
  "refreshToken": "refresh_token_xxx",
  "deviceId": "device_xxx",
  "platform": "android"
}
```

字段说明：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| refreshToken | String | 是 | Refresh Token |
| deviceId | String | 是 | 设备唯一标识 |
| platform | String | 是 | 平台标识，例如 `android`、`ios` |

### 响应参数

响应体：

```json
{
  "code": "0",
  "message": "success",
  "data": {
    "token": "new_access_token_xxx",
    "expiresIn": 7200,
    "refreshToken": "new_refresh_token_xxx",
    "refreshExpiresIn": 604800
  }
}
```

`data` 字段说明：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| token | String | 新的 Access Token |
| expiresIn | Long | Access Token 有效期，单位秒 |
| refreshToken | String | 新的 Refresh Token |
| refreshExpiresIn | Long | Refresh Token 有效期，单位秒 |

### 可能的错误响应

Refresh Token 无效、过期、已轮换或已吊销：

```json
{
  "code": "UNAUTHORIZED",
  "message": "未登录或登录已失效",
  "data": null
}
```

请求过于频繁：

```json
{
  "code": "TOO_MANY_REQUESTS",
  "message": "请求过于频繁，请稍后再试",
  "data": null
}
```
