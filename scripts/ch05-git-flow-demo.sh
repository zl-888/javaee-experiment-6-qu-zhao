#!/usr/bin/env bash
set -euo pipefail

cat <<'COMMANDS'
# 第5章 Git 协作流演示命令
# 建议在项目副本中执行，避免覆盖已有仓库历史。

git init
git add .
git commit -m "ch04: align persistence transaction testing and access boundary"
git branch -M main

git checkout -b develop

git checkout -b feature/request-process-rule
# 修改申请处理规则与测试后：
git add src/main/java/edu/campus/request/application/ServiceRequestService.java \
        src/test/java/edu/campus/request/application/ServiceRequestServiceTest.java
git commit -m "feat: add request resubmit process rule"
git add docs/api-overview.md docs/review-checklist.md docs/merge-notes.md
git commit -m "docs: update request process collaboration evidence"
mvn test
git checkout develop
git merge --no-ff feature/request-process-rule -m "merge: request process rule"

git checkout -b feature/announcement-query
# 修改公告查询参数、Repository 与测试后：
git add src/main/java/edu/campus/announcement/application/AnnouncementService.java \
        src/main/java/edu/campus/announcement/infrastructure/persistence/AnnouncementRepository.java \
        src/main/java/edu/campus/announcement/interfaces/rest/dto/request/AnnouncementQueryRequest.java \
        src/main/java/edu/campus/announcement/interfaces/rest/AnnouncementController.java \
        src/test/java/edu/campus/announcement/infrastructure/persistence/AnnouncementRepositoryTest.java
git commit -m "feat: add announcement published date filter"
git add README.md docs/api-overview.md
git commit -m "docs: update announcement query examples"
mvn test
git checkout develop
git merge --no-ff feature/announcement-query -m "merge: announcement query filter"

git log --oneline --graph --decorate --all
COMMANDS
