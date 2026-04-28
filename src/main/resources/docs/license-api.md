# AppLicenseController 接口文档

本文档对应控制器：`com.vickllny.zz.app.controller.AppLicenseController`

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
  "code": "UNAUTHORIZED",
  "message": "未登录或登录已失效",
  "data": null
}
```

## 1. 查询证照类型列表

- URL：`/app/api/v1/license/types`
- 请求方式：`GET`
- 是否需要登录：是
- 接口说明：返回 App 端可用的证照类型列表，`key` 对应 `licenseTypeId`，`value` 为证照类型名称。

### 请求参数

无请求体，无 Query 参数。

### 请求头

| 名称 | 是否必填 | 示例 | 说明 |
| --- | --- | --- | --- |
| Authorization | 是 | `Bearer eyJ...` | JWT Token，固定使用 Bearer 方案 |

### 响应参数

响应体：

```json
{
  "code": "0",
  "message": "success",
  "data": [
    {
      "key": 1,
      "value": "营业执照"
    },
    {
      "key": 2,
      "value": "食品经营许可证"
    },
    {
      "key": 3,
      "value": "健康证"
    },
    {
      "key": 4,
      "value": "租赁合同"
    },
    {
      "key": 5,
      "value": "保险"
    },
    {
      "key": 6,
      "value": "身份证"
    },
    {
      "key": 7,
      "value": "其他"
    }
  ]
}
```

`data` 字段说明：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| data[].key | Long | 证照类型 ID，对应 `licenseTypeId` |
| data[].value | String | 证照类型名称 |

### 当前返回的证照类型

| key | value |
| --- | --- |
| 1 | 营业执照 |
| 2 | 食品经营许可证 |
| 3 | 健康证 |
| 4 | 租赁合同 |
| 5 | 保险 |
| 6 | 身份证 |
| 7 | 其他 |

### 可能的错误响应

未登录或登录失效：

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

## 2.获取提前提醒天数选项列表。

### GET /advance-reminder-days


### 请求参数

无

### 响应示例

```json
{
  "code": 200,
  "data": [
    { "k": 3,   "v": "3天" },
    { "k": 7,   "v": "7天" },
    { "k": 30,  "v": "30天" },
    { "k": 90,  "v": "90天" },
    { "k": 180, "v": "180天" }
  ]
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| code  | int  | 响应码，200 表示成功 |
| data  | array | 提醒天数列表 |
| data[].k | int | 提前天数 |
| data[].v | string | 显示文案 |