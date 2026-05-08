# 第5章项目：Git 协作、代码审查与团队开发规范

本项目以已经对齐第4章正文的 `smart-campus-api-ch04-aligned` 为基线，继续实现第5章“Git 协作、代码审查与团队开发规范”的最小可运行成果。项目没有引入 CI、静态检查工具或完整安全体系；重点是围绕真实业务闭环完成一次可追踪、可审查、可验证的协作变更。

## 与第5章正文的对应关系

本章工程围绕两条功能线展开：

1. **申请处理规则变更**
   - 新增 `RESUBMIT` 处理动作；
   - 支持 `SUBMITTED -> RETURNED -> RESUBMIT -> SUBMITTED`；
   - `APPROVE` 只允许从 `SUBMITTED` 执行，不允许从 `RETURNED` 直接审批；
   - 处理动作仍写入 `ProcessRecord`，状态变化与处理记录仍处在同一事务边界内；
   - 对应测试位于 `src/test/java/edu/campus/request/application/ServiceRequestServiceTest.java`。

2. **公告查询能力变更**
   - 在原有 `audience`、`keyword`、`page`、`size` 基础上新增 `publishedFrom` 与 `publishedTo`；
   - 日期格式为 `yyyy-MM-dd`；
   - `publishedTo` 按当天闭区间处理，工程内部转换为次日零点的排他上界；
   - 对应测试位于 `src/test/java/edu/campus/announcement/infrastructure/persistence/AnnouncementRepositoryTest.java`。

第4章形成的最小访问边界继续保留：

- 公告接口公开：`/api/v1/announcements/**` 不要求 token；
- 申请相关接口受控：`/api/v1/requests/**` 必须携带 `Authorization: Bearer <非空 token>`；
- 只检查是否携带 token，不校验 token 真伪、不解析身份、不做角色权限。

## 本章新增与修改的关键位置

```text
src/main/java/edu/campus
├── announcement
│   ├── application/AnnouncementService.java
│   ├── infrastructure/persistence/AnnouncementRepository.java
│   └── interfaces/rest/dto/request/AnnouncementQueryRequest.java
├── request
│   └── application/ServiceRequestService.java
└── shared/interfaces/rest/filter/BearerTokenPresenceFilter.java

docs
├── api-overview.md
├── collaboration.md
├── git-commands-ch05.md
├── merge-notes.md
├── review-checklist.md
└── step5-collaboration.md

scripts
└── ch05-git-flow-demo.sh
```

## 运行方式

```bash
mvn spring-boot:run
```

## 测试方式

```bash
mvn test
```

本章应重点观察以下测试：

```text
src/test/java/edu/campus/request/application/ServiceRequestServiceTest.java
src/test/java/edu/campus/announcement/infrastructure/persistence/AnnouncementRepositoryTest.java
src/test/java/edu/campus/shared/interfaces/rest/filter/BearerTokenPresenceFilterTest.java
```

## 接口调用示例

### 1）公告查询：公开接口，无需 token

中文查询参数建议使用 `curl -G --data-urlencode`，避免 URL 编码问题。

```bash
curl -iG "http://localhost:8080/api/v1/announcements" \
  --data-urlencode "audience=student" \
  --data-urlencode "keyword=宿舍" \
  --data-urlencode "publishedFrom=2026-10-01" \
  --data-urlencode "publishedTo=2026-10-06" \
  --data-urlencode "page=1" \
  --data-urlencode "size=10"
```

### 2）创建申请：受控接口，需要 token

```bash
curl -i -X POST "http://localhost:8080/api/v1/requests" \
  -H "Authorization: Bearer xyz" \
  -H "Content-Type: application/json" \
  -d '{
    "itemType": "DormitoryRepair",
    "content": "宿舍门锁损坏，需要安排维修。",
    "attachments": ["door-lock-photo.jpg"]
  }'
```

成功后响应中会出现新申请的 `id`，后续示例假设该 `id` 为 `2`。

### 3）退回申请：`SUBMITTED -> RETURNED`

```bash
curl -i -X POST "http://localhost:8080/api/v1/requests/2/process-records" \
  -H "Authorization: Bearer xyz" \
  -H "Content-Type: application/json" \
  -d '{
    "action": "RETURN",
    "comment": "材料照片不清晰，请补充上传。"
  }'
```

### 4）重新提交：`RETURNED -> RESUBMIT -> SUBMITTED`

```bash
curl -i -X POST "http://localhost:8080/api/v1/requests/2/process-records" \
  -H "Authorization: Bearer xyz" \
  -H "Content-Type: application/json" \
  -d '{
    "action": "RESUBMIT",
    "comment": "已补充新的材料照片。"
  }'
```

### 5）再次审批：`SUBMITTED -> APPROVED`

```bash
curl -i -X POST "http://localhost:8080/api/v1/requests/2/process-records" \
  -H "Authorization: Bearer xyz" \
  -H "Content-Type: application/json" \
  -d '{
    "action": "APPROVE",
    "comment": "补充材料符合要求，同意处理。"
  }'
```

### 6）查询申请详情与处理记录

```bash
curl -i "http://localhost:8080/api/v1/requests/2" \
  -H "Authorization: Bearer xyz"

curl -i "http://localhost:8080/api/v1/requests/2/process-records" \
  -H "Authorization: Bearer xyz"
```

预期可以看到 `SUBMIT`、`RETURN`、`RESUBMIT`、`APPROVE` 等处理记录，最终状态为 `APPROVED`。

## 第5章协作材料

本工程附带第5章所需的过程材料：

- `docs/collaboration.md`：分支规则、任务分配、合并前检查；
- `docs/review-checklist.md`：业务边界、状态事务、接口访问、测试影响、可维护性审查清单；
- `docs/merge-notes.md`：合并冲突记录示例；
- `docs/git-commands-ch05.md`：完整 Git 命令参考；
- `scripts/ch05-git-flow-demo.sh`：命令演示脚本，供在本地副本中按需执行。

## 章节边界说明

本项目只实现第5章正文中的协作变更和过程证据，不实现以下内容：

- CI 配置；
- 自动化质量门禁；
- 静态分析工具；
- AI 反思日志结构；
- 性能优化、缓存、异步并发；
- 部署运行与完整项目管理方法。
