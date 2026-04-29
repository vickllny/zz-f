# 店铺续证提醒助手 - 证照上传与 OCR 后端接口文档

公共前缀：

```text
/app/api/v1/license
```

## 1. 设计目标

当前版本将“图片上传”“OCR 识别”“证照保存”三件事解耦：

- 图片上传先落为 `file_resource`
- OCR 是可选能力，不再是保存证照的前置条件
- 保存证照时通过 `license_file` 将证照与图片正式绑定

核心约束：

- `license` 表不直接存图片 URL、`fileKey`、`fileHash`
- `license.reminder_config` 持久化保存提醒天数配置，用于删除后恢复时重建提醒规则
- `file_resource` 是上传文件的统一入口
- `license_file` 是证照与图片的正式绑定关系
- OSS Bucket 为私有读，列表和详情统一返回临时签名 URL

---

## 2. 数据模型

### 2.1 file_resource

用于登记用户上传后的临时文件资源。

| 字段 | 说明 |
|---|---|
| id | 主键 |
| user_id | 所属用户 |
| file_key | OSS 文件 Key |
| file_hash | 文件 SHA-256 |
| file_name | 原始文件名 |
| file_size | 文件大小 |
| mime_type | 文件类型 |
| bucket | 所属 Bucket |
| status | `TEMP / USED / DELETED` |
| biz_type | `LICENSE / OCR / TEMP` |
| created_at | 创建时间 |
| updated_at | 更新时间 |

### 2.2 license_file

用于记录证照与图片的正式绑定关系。

| 字段 | 说明 |
|---|---|
| id | 主键 |
| license_id | 证照 ID |
| file_resource_id | 文件资源 ID |
| file_key | OSS 文件 Key |
| file_hash | 文件 SHA-256 |
| file_name | 原始文件名 |
| file_size | 文件大小 |
| mime_type | 文件类型 |
| is_cover | 是否封面图 |
| created_at | 创建时间 |
| deleted | 逻辑删除 |

### 2.3 ocr_task

OCR 任务表保留原有链路，新增与文件资源、证照的关联。

| 字段 | 说明 |
|---|---|
| id | 主键 |
| task_id | 业务任务 ID |
| user_id | 所属用户 |
| license_id | 关联证照 ID，可为空 |
| file_resource_id | 本次识别使用的文件资源 ID |
| file_hash | 文件 SHA-256 快照 |
| file_key | OSS 文件 Key 快照 |
| file_name | 文件名快照 |
| file_size | 文件大小快照 |
| mime_type | 文件类型快照 |
| status | OCR 任务状态码，使用二进制位递增编码 |
| from_cache | 是否命中缓存 |
| parsed_result | 结构化识别结果 |

说明：

- `ocr_task` 继续保留文件快照字段，方便 Worker 直接复用现有逻辑
- 上传文件不再依赖 `ocr_task` 创建
- `status` 当前编码：
  - `1 = CREATED`
  - `2 = UPLOADED`
  - `4 = QUEUED`
  - `8 = PROCESSING`
  - `16 = SUCCESS`
  - `32 = FAILED`
  - `64 = FAILED_UPLOAD`
  - `128 = CANCELLED`
- 状态只能从低位编码单向流转到更高位编码，不能回退

---

## 3. 两条业务流程

## 3.1 流程 A：AI 识别路径

1. App 请求上传凭证
2. App 上传文件到 OSS
3. App 登记 `file_resource`
4. App 基于 `fileResourceId` 创建 OCR 任务
5. 后端异步调用 OCR + 大模型解析
6. App 轮询 OCR 任务状态
7. App 用识别结果回填表单
8. 用户确认并提交保存
9. 后端创建 `license` 和 `license_file`

## 3.2 流程 B：手动填写路径

1. App 请求上传凭证
2. App 上传文件到 OSS
3. App 登记 `file_resource`
4. 用户不点击 AI 识别
5. 用户手动填写表单
6. 提交时携带 `fileResourceIds`
7. 后端创建 `license` 和 `license_file`

---

## 4. 创建文件上传凭证

### 接口地址

```http
POST /app/api/v1/license/files/upload-token
```

### 是否需要登录

需要。

### 接口说明

用于在上传图片前申请 OSS STS 临时上传凭证。

该接口：

- 不创建 `license`
- 不创建 `ocr_task`
- 只负责返回上传所需参数

### 请求参数

```json
{
  "fileName": "business-license.jpg",
  "fileSize": 245678,
  "mimeType": "image/jpeg",
  "fileHash": "9b1f7c8e4d5a0b1c1234567890abcdef1234567890abcdef1234567890abcdef"
}
```

### 参数说明

| 字段 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| fileName | String | 是 | 原始文件名 |
| fileSize | Long | 是 | 文件大小，单位 byte |
| mimeType | String | 是 | 文件类型 |
| fileHash | String | 是 | 文件 SHA-256 |

### 后端处理逻辑

1. 校验当前登录用户。
2. 校验 `fileName`、`fileSize`、`mimeType`、`fileHash`。
3. 校验文件大小不超过系统限制。
4. 校验文件类型必须在白名单内。
5. 校验用户临时文件数量不超过上限。
6. 生成当前用户专属目录下的 `fileKey`。
7. 返回 OSS STS 临时上传凭证。

### 返回示例

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "fileKey": "license/upload/user_1/20260428/abc123.jpg",
    "bucket": "vickllny-zz",
    "endpoint": "https://oss-cn-shanghai.aliyuncs.com",
    "accessKeyId": "STS.xxxxxx",
    "accessKeySecret": "xxxxxx",
    "securityToken": "xxxxxx",
    "expiration": "2026-04-28T12:00:00Z"
  }
}
```

---

## 5. 上传完成后登记文件资源

### 接口地址

```http
POST /app/api/v1/license/files
```

### 是否需要登录

需要。

### 接口说明

App 文件上传成功后，调用该接口登记 `file_resource`。

### 请求参数

```json
{
  "fileKey": "license/upload/user_1/20260428/abc123.jpg",
  "fileHash": "9b1f7c8e4d5a0b1c1234567890abcdef1234567890abcdef1234567890abcdef",
  "fileName": "business-license.jpg",
  "fileSize": 245678,
  "mimeType": "image/jpeg",
  "bucket": "vickllny-zz"
}
```

### 参数说明

| 字段 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| fileKey | String | 是 | OSS 文件 Key |
| fileHash | String | 是 | 文件 SHA-256 |
| fileName | String | 是 | 原始文件名 |
| fileSize | Long | 是 | 文件大小 |
| mimeType | String | 是 | 文件类型 |
| bucket | String | 是 | Bucket 名称 |

### 后端处理逻辑

1. 校验当前登录用户。
2. 校验文件参数合法性。
3. 校验 `fileKey` 必须属于当前用户目录。
4. 校验 `bucket` 与系统配置一致。
5. 调用 OSS 检查对象是否存在。
6. 先按 `(user_id, file_key)` 做幂等复用。
7. 如果同一用户同一 `fileHash` 已存在 `TEMP/USED` 资源，可直接复用。
8. 否则插入 `file_resource`，`status = TEMP`。

### 返回示例

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "fileResourceId": 3001,
    "fileKey": "license/upload/user_1/20260428/abc123.jpg",
    "fileHash": "9b1f7c8e4d5a0b1c1234567890abcdef1234567890abcdef1234567890abcdef",
    "status": "TEMP"
  }
}
```

---

## 6. 创建 OCR 识别任务

### 接口地址

```http
POST /app/api/v1/license/ocr/tasks
```

### 是否需要登录

需要。

### 接口说明

基于 `fileResourceId` 创建 OCR 任务。

该接口不再负责上传，不再返回 OSS 上传凭证。

### 请求参数

```json
{
  "fileResourceId": 3001
}
```

### 参数说明

| 字段 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| fileResourceId | Long | 是 | 已登记的文件资源 ID |

### 后端处理逻辑

1. 校验当前登录用户。
2. 校验用户今日 OCR 识别额度。
3. 校验未完成 OCR 任务数不超过上限。
4. 查询 `file_resource`：
   - 必须存在
   - 必须属于当前用户
   - `status` 必须为 `TEMP` 或 `USED`
5. 根据 `file_hash` 查询 `ocr_result_cache`。
6. 如果命中缓存：
   - 创建 `ocr_task`
   - `status = 16 (SUCCESS)`
   - `from_cache = 1`
   - 直接返回结构化结果
7. 如果未命中缓存：
   - 创建 `ocr_task`
   - 绑定 `file_resource_id`
   - `status = 4 (QUEUED)`
   - 写入 Redis Stream
   - 返回任务状态

### 返回示例：命中缓存

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "taskId": "ocr_20260428_abc123",
    "status": 16,
    "fromCache": true,
    "needUpload": false,
    "result": {
      "licenseTypeId": 1,
      "licenseName": "营业执照",
      "licenseNo": "914403003120672200",
      "holderName": "深圳市南方源芯电气有限公司",
      "issuingAuthority": "深圳市市场监督管理局",
      "issueDate": "2017-09-16",
      "expireDate": null
    }
  }
}
```

### 返回示例：入队成功

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "taskId": "ocr_20260428_abc123",
    "status": 4,
    "fromCache": false,
    "needUpload": false
  }
}
```

---

## 7. 查询 OCR 任务状态

### 接口地址

```http
GET /app/api/v1/license/ocr/tasks/{taskId}
```

### 是否需要登录

需要。

### 接口说明

App 轮询 OCR 任务状态。

### 后端处理逻辑

1. 根据 `taskId` 和当前 `userId` 查询任务。
2. 只能查询自己的任务。
3. 根据任务状态返回对应数据：
   - `4 = QUEUED`
   - `8 = PROCESSING`
   - `16 = SUCCESS`
   - `32 = FAILED`
   - `128 = CANCELLED`

### 返回示例：处理中

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "taskId": "ocr_20260428_abc123",
    "status": 8,
    "fromCache": false,
    "needUpload": false,
    "message": "正在识别证照信息，请稍候"
  }
}
```

### 返回示例：成功

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "taskId": "ocr_20260428_abc123",
    "status": 16,
    "fromCache": false,
    "needUpload": false,
    "result": {
      "licenseTypeId": 1,
      "licenseName": "营业执照",
      "licenseNo": "914403003120672200",
      "holderName": "深圳市南方源芯电气有限公司",
      "issuingAuthority": "深圳市市场监督管理局",
      "issueDate": "2017-09-16",
      "expireDate": null
    }
  }
}
```

---

## 8. 兼容接口：通知上传完成

### 接口地址

```http
POST /app/api/v1/license/ocr/tasks/{taskId}/uploaded
```

### 说明

该接口当前仅为兼容旧客户端保留，新流程不再依赖此接口。

当前实现会直接返回任务当前状态，不再承担“上传完成后入队”职责。

---

## 9. 查询今日 OCR 额度

### 接口地址

```http
GET /app/api/v1/license/ocr/quota
```

### 是否需要登录

需要。

### 返回字段

| 字段 | 类型 | 说明 |
|---|---|---|
| planCode | String | 当前套餐编码 |
| dailyLimit | Integer | 每日额度 |
| usedToday | Long | 今日已使用 |
| remainingToday | Long | 今日剩余 |
| resetTime | String | 次日重置时间 |

---

## 10. 创建证照

### 接口地址

```http
POST /app/api/v1/license
```

### 是否需要登录

需要。

### 接口说明

支持两种模式：

- 带 `ocrTaskIds`：AI 识别后确认保存，支持绑定多个 OCR 任务
- 不带 `ocrTaskIds`：纯手动填写直接保存

### 请求参数

```json
{
  "shopId": 1001,
  "ocrTaskIds": ["ocr_20260428_abc123", "ocr_20260428_def456"],
  "licenseTypeId": 1,
  "licenseName": "营业执照",
  "licenseNo": "914403003120672200",
  "holderName": "深圳市南方源芯电气有限公司",
  "issuingAuthority": "深圳市市场监督管理局",
  "issueDate": "2017-09-16",
  "expireDate": "2027-09-16",
  "remark": "主证照",
  "fileResourceIds": [3001, 3002],
  "coverFileResourceId": 3001,
  "reminderDays": [90, 30, 7]
}
```

### 参数说明

| 字段 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| shopId | Long | 否 | 店铺 ID |
| ocrTaskIds | Array<String> | 否 | OCR 任务 ID 列表，支持多个 |
| licenseTypeId | Long | 是 | 证照类型 ID |
| licenseName | String | 是 | 证照名称 |
| licenseNo | String | 否 | 证照编号 |
| holderName | String | 否 | 持有人/公司名称 |
| issuingAuthority | String | 否 | 发证机关 |
| issueDate | String | 否 | 签发日期 |
| expireDate | String | 否 | 到期日期 |
| remark | String | 否 | 备注 |
| fileResourceIds | Array<Long> | 是 | 已上传文件资源 ID 列表 |
| coverFileResourceId | Long | 否 | 封面文件资源 ID，不传默认第一张 |
| reminderDays | Array<Integer> | 否 | 提前提醒天数 |

### 后端处理逻辑

1. 校验当前登录用户。
2. 校验 `shopId` 属于当前用户。
3. 校验证照字段。
4. 如果传入 `ocrTaskIds`：
   - 校验所有 OCR 任务属于当前用户
   - 所有任务状态必须为 `16 (SUCCESS)`
5. 校验 `fileResourceIds`：
   - 全部存在
   - 全部属于当前用户
   - 状态必须为 `TEMP` 或 `USED`
6. 校验 `coverFileResourceId` 必须包含在 `fileResourceIds` 中。
7. 创建 `license` 主表。
8. 批量创建 `license_file`：
   - `license_id = 新证照ID`
   - `file_resource_id = fileResource.id`
   - `file_key = fileResource.file_key`
   - `file_hash = fileResource.file_hash`
   - `is_cover` 根据 `coverFileResourceId` 判断
9. 将对应 `file_resource.status` 更新为 `USED`。
10. 如果传入 `ocrTaskIds`，将对应 `ocr_task.license_id` 批量绑定到当前证照。
11. 生成提醒规则和提醒任务。

### 返回示例

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "licenseId": 2001,
    "status": "normal",
    "riskLevel": "low"
  }
}
```

---

## 11. 查询证照详情

### 接口地址

```http
GET /app/api/v1/license/{id}
```

### 是否需要登录

需要。

### 接口说明

根据证照 ID 查询证照基础信息，并返回封面图临时访问地址。

### 路径参数

| 字段 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| id | Long | 是 | 证照 ID |

### 返回字段说明

| 字段 | 类型 | 说明 |
|---|---|---|
| id | Long | 证照 ID |
| licenseTypeId | Long | 证照类型 ID |
| licenseTypeName | String | 证照类型名称 |
| licenseName | String | 证照名称 |
| licenseNo | String | 证照编号 |
| holderName | String | 持有人/公司名称 |
| issueDate | String | 签发日期 |
| expireDate | String | 到期日期 |
| status | String | 证照状态：`normal / expiring / expired` |
| expireInDays | Long | 距离到期天数，正数或 0 表示剩余天数，负数表示已逾期天数 |
| reminderDays | Array<Integer> | 提前提醒天数列表 |
| remark | String | 备注 |
| coverImageUrl | String | 封面图 3 分钟有效临时访问地址 |

### 返回示例

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "id": 2001,
    "licenseTypeId": 1,
    "licenseTypeName": "营业执照",
    "licenseName": "营业执照",
    "licenseNo": "914403003120672200",
    "holderName": "深圳市南方源芯电气有限公司",
    "issueDate": "2017-09-16",
    "expireDate": "2027-09-16",
    "status": "normal",
    "expireInDays": 506,
    "reminderDays": [90, 30, 7],
    "remark": "主证照",
    "coverImageUrl": "https://xxx.oss-cn-shanghai.aliyuncs.com/license/upload/user_1/20260428/abc123.jpg?..."
  }
}
```

---

## 12. 更新证照

### 接口地址

```http
PUT /app/api/v1/license
```

### 是否需要登录

需要。

### 接口说明

更新现有证照。入参与创建证照基本一致，但要求额外传入 `id`，并支持重新绑定多个 OCR 任务、替换封面和附件、重建提醒规则。

说明：

- `fileResourceIds` 在更新接口中可以为空或不传
- 当 `fileResourceIds` 为空时，表示本次不重新上传证照图片，后端保留原有附件和封面不变

### 请求参数

```json
{
  "id": 2001,
  "shopId": 1001,
  "ocrTaskIds": ["ocr_20260428_abc123", "ocr_20260428_def456"],
  "licenseTypeId": 1,
  "licenseName": "营业执照",
  "licenseNo": "914403003120672200",
  "holderName": "深圳市南方源芯电气有限公司",
  "issuingAuthority": "深圳市市场监督管理局",
  "issueDate": "2017-09-16",
  "expireDate": "2027-09-16",
  "remark": "主证照",
  "fileResourceIds": [3001, 3002],
  "coverFileResourceId": 3002,
  "reminderDays": [60, 30, 7]
}
```

### 参数说明

除 `id` 外其余字段与“创建证照”一致，但 `fileResourceIds` 在更新接口中不是必填。

| 字段 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| id | Long | 是 | 证照 ID |
| fileResourceIds | Array<Long> | 否 | 新上传的文件资源 ID 列表；为空表示保留原附件不变 |
| coverFileResourceId | Long | 否 | 当本次传入 `fileResourceIds` 时可指定新封面；不传默认取新列表第一张 |

### 后端处理逻辑

1. 校验当前登录用户。
2. 校验 `id` 对应证照存在且属于当前用户。
3. 校验 `shopId` 属于当前用户。
4. 校验 `ocrTaskIds` 的合法性。
5. 如果本次传入了 `fileResourceIds`：
   - 校验 `fileResourceIds`、`coverFileResourceId` 的合法性
   - 替换原有证照附件和封面
6. 如果本次未传 `fileResourceIds` 或传空：
   - 保留原有证照附件和封面不变
7. 更新 `license` 主表字段、状态和风险等级。
8. 如果替换了附件，将新附件对应的 `file_resource.status` 更新为 `USED`。
9. 将不再关联的 OCR 任务解绑，将新 OCR 任务绑定到当前证照。
10. 删除旧提醒规则和提醒任务后按当前配置重建。

### 返回示例

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "licenseId": 2001,
    "status": "normal",
    "riskLevel": "low"
  }
}
```

---

## 13. 分页查询证照

### 接口地址

```http
GET /app/api/v1/license/page
```

### 是否需要登录

需要。

### 接口说明

分页查询当前登录用户的证照列表，并返回封面图临时访问地址。

### 请求参数

| 字段 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| current | Long | 否 | 页码，默认 1 |
| size | Long | 否 | 每页条数，默认 10 |
| keyword | String | 否 | 关键字，模糊搜索 `licenseName`、`licenseNo` |
| licenseTypeId | Long | 否 | 证照类型 ID |

### 后端处理逻辑

1. 分页查询 `license`。
2. 按到期天数正序排序，等价于按 `expireDate` 从近到远排序，空日期排最后。
3. 批量查询 `license_file`。
4. 每个证照只取 `is_cover = 1` 的文件。
5. 使用 `file_key` 生成 OSS 私有 Bucket 3 分钟有效临时签名 URL。
6. 返回 `coverImageUrl` 给 App。

### 返回字段说明

| 字段 | 类型 | 说明 |
|---|---|---|
| id | Long | 证照 ID |
| licenseTypeId | Long | 证照类型 ID |
| licenseTypeName | String | 证照类型名称 |
| licenseName | String | 证照名称 |
| expireDate | String | 到期日期 |
| status | String | 证照状态：`normal / expiring / expired` |
| expireInDays | Long | 距离到期天数，正数或 0 表示剩余天数，负数表示已逾期天数 |
| holderName | String | 持有人/公司名称 |
| coverImageUrl | String | 封面图临时访问地址 |

---

## 14. 删除证照

### 接口地址

```http
DELETE /app/api/v1/license/{id}
```

### 是否需要登录

需要。

### 接口说明

根据证照 ID 删除证照。

这里的删除是：

- `license` 主表做逻辑删除
- `reminder_rule` 物理删除
- `reminder_task` 物理删除，避免已删除证照继续触发提醒

### 路径参数

| 字段 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| id | Long | 是 | 证照 ID |

### 后端处理逻辑

1. 校验当前登录用户。
2. 校验 `id` 对应证照存在且属于当前用户。
3. 将 `license.deleted` 更新为 `YES`。
4. 物理删除该证照对应的 `reminder_rule`。
5. 物理删除该证照对应的 `reminder_task`。

### 返回示例

```json
{
  "code": 0,
  "message": "success",
  "data": null
}
```

---

## 15. 恢复证照

### 接口地址

```http
POST /app/api/v1/license/{id}/restore
```

### 是否需要登录

需要。

### 接口说明

恢复一条已删除证照，并根据 `license.reminder_config` 中保存的提醒天数重新生成提醒规则和提醒任务。

### 路径参数

| 字段 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| id | Long | 是 | 证照 ID |

### 后端处理逻辑

1. 校验当前登录用户。
2. 校验 `id` 对应证照存在且属于当前用户。
3. 校验证照当前必须为已删除状态。
4. 将 `license.deleted` 恢复为 `NO`。
5. 重新计算并更新证照 `status`、`riskLevel`。
6. 从 `license.reminder_config` 读取原提醒天数配置。
7. 重新创建 `reminder_rule` 和未来待触发的 `reminder_task`。

### 返回示例

```json
{
  "code": 0,
  "message": "success",
  "data": null
}
```

---

## 16. OCR Worker 异步处理逻辑

该部分不是 App 直接调用的 HTTP 接口，但属于后端核心逻辑。

### 队列消息内容

```json
{
  "taskId": "ocr_20260428_abc123",
  "userId": 1,
  "fileHash": "9b1f7c8e4d5a0b1c...",
  "fileKey": "license/upload/user_1/20260428/abc123.jpg"
}
```

### Worker 处理流程

1. 消费 Redis Stream 消息。
2. 查询 `ocr_task`。
3. 如果任务状态不是 `4 (QUEUED)`，跳过处理。
4. 根据 `fileHash` 再查 `ocr_result_cache`。
5. 如果命中缓存：
   - 直接标记任务成功
   - 写入缓存解析结果
6. 如果未命中：
   - 更新任务为 `8 (PROCESSING)`
   - 为 `fileKey` 生成 OSS 临时访问 URL
   - 调用 OCR 服务识别文本
   - 将 OCR 文本交给大模型解析字段
   - 更新 `ocr_task`
   - 回写 `ocr_result_cache`
   - 记录 AI 调用用量
7. 失败则按最大重试次数重试，超过次数标记为 `32 (FAILED)`

---

## 17. 临时文件清理

### 清理条件

- `file_resource.status = TEMP`
- `created_at` 超过 24 小时
- 没有绑定到 `license_file`

### 清理逻辑

1. 定时扫描过期 `TEMP` 文件资源。
2. 判断是否存在 `license_file.file_resource_id` 绑定关系。
3. 如果未绑定：
   - 删除 OSS 对象
   - 更新 `file_resource.status = DELETED`

### 调度说明

- 当前实现按固定间隔定时执行
- 单次批量清理，避免长事务

---

## 18. 推荐错误码

| 错误码 | 说明 |
|---|---|
| LICENSE_OCR_QUOTA_EXCEEDED | 今日识别额度已用完 |
| LICENSE_OCR_TASK_NOT_FOUND | 识别任务不存在 |
| LICENSE_OCR_TASK_INVALID_STATUS | 当前任务状态不允许操作 |
| LICENSE_OCR_FILE_HASH_MISMATCH | 文件校验失败 |
| LICENSE_OCR_FILE_TYPE_INVALID | 文件类型不支持 |
| LICENSE_OCR_FILE_TOO_LARGE | 文件过大 |
| LICENSE_SHOP_NOT_FOUND | 店铺不存在 |
| LICENSE_PERMISSION_DENIED | 无权限操作该资源 |
| TOO_MANY_REQUESTS | 临时文件或 OCR 任务数量过多 |

---

## 19. 后端接口清单汇总

| 方法 | 地址 | 说明 |
|---|---|---|
| POST | `/app/api/v1/license/files/upload-token` | 创建文件上传凭证 |
| POST | `/app/api/v1/license/files` | 上传完成后登记文件资源 |
| POST | `/app/api/v1/license/ocr/tasks` | 基于 `fileResourceId` 创建 OCR 任务 |
| GET | `/app/api/v1/license/ocr/tasks/{taskId}` | 查询 OCR 任务状态 |
| POST | `/app/api/v1/license/ocr/tasks/{taskId}/uploaded` | 旧客户端兼容接口 |
| GET | `/app/api/v1/license/{id}` | 查询证照详情 |
| POST | `/app/api/v1/license` | 创建证照并绑定图片 |
| PUT | `/app/api/v1/license` | 更新证照并重绑 OCR/图片 |
| DELETE | `/app/api/v1/license/{id}` | 逻辑删除证照并删除提醒规则/任务 |
| POST | `/app/api/v1/license/{id}/restore` | 恢复已删除证照并重建提醒规则 |
| GET | `/app/api/v1/license/page` | 分页查询证照列表 |
| GET | `/app/api/v1/license/ocr/quota` | 查询今日 OCR 额度 |
| GET | `/app/api/v1/license/types` | 查询证照类型列表 |
| GET | `/app/api/v1/license/advance-reminder-days` | 查询可选提醒天数 |
