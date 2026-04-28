# AppUserController 接口文档

本文档对应控制器：`com.vickllny.zz.app.controller.AppUserController`

## 统一返回结构

所有接口均返回统一结构：

```json
{
  "code": "0",
  "message": "success",
  "data": {}
}
```

## 1. 获取当前用户信息

- URL：`/app/api/v1/user/me`
- 请求方式：`GET`
- 是否需要登录：是
- 接口说明：从请求头 `Authorization` 中读取 Bearer Token，解析当前登录用户并返回用户信息。

### 请求头

| 名称 | 是否必填 | 示例 | 说明 |
| --- | --- | --- | --- |
| Authorization | 是 | `Bearer eyJ...` | JWT Token，固定使用 Bearer 方案 |

### 请求参数

无请求体，无 Query 参数。

### 响应参数

响应体：

```json
{
  "code": "0",
  "message": "success",
  "data": {
    "id": 1,
    "phone": "13800000000",
    "nickname": "用户",
    "avatarUrl": "用户头像http地址"
  }
}
```

`data` 字段说明：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | Long | 用户 ID |
| phone | String | 手机号 |
| nickname | String | 用户昵称 |
| avatarUrl | String | 用户头像http地址 |

### 可能的错误响应

未登录：

```json
{
  "code": "UNAUTHORIZED",
  "message": "未登录或登录已失效",
  "data": null
}
```

Token 无效或过期：

```json
{
  "code": "UNAUTHORIZED",
  "message": "未登录或登录已失效",
  "data": null
}
```

用户不存在：

```json
{
  "code": "USER_NOT_FOUND",
  "message": "用户不存在",
  "data": null
}
```

用户被禁用：

```json
{
  "code": "USER_DISABLED",
  "message": "用户已被禁用",
  "data": null
}
```
