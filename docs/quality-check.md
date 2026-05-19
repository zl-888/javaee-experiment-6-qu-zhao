# 第6章质量检查说明

## 1. 检查入口

```bash
# 本地质量检查脚本
bash ci/ci-quality.sh
```

```bash
# Maven 完整质量入口
mvn -B -ntp verify
```

## 检查内容与报告位置
|  检查项   |  	工具	   |  报告位置   |  	状态   |
|-----|-----|-----|-----|
|  单元测试   |  Surefire   |	target/surefire-reports/	|✅ 已接入|
|  覆盖率     |  JaCoCo   |	target/site/jacoco/index.html  |	✅ 已接入|
|  代码风格   |  Checkstyle   |	target/checkstyle-result.xml	|  ✅ 已接入|
|  静态缺陷   |	SpotBugs   |	target/spotbugsXml.xml	|✅ 已接入|
|  源码质量   |  PMD   |	target/pmd.xml|	✅ 已接入  |

## 运行结果
- 命令：mvn clean verify
- 结果：BUILD SUCCESS ✅
