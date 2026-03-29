# 自动外呼应用 - 需求规格说明书

## 1. 项目概述

- **项目名称**: AutoCall (自动外呼助手)
- **项目类型**: Android / 鸿蒙 双平台移动应用
- **核心功能**: 导入Excel号码清单，自动依次拨打每个号码，记录通话结果
- **目标用户**: 电销人员、客服回访、通知提醒等场景

---

## 2. 功能列表

### 2.1 号码管理
- [x] 从Excel文件导入号码清单（支持.xlsx格式）
- [x] 手动添加/删除号码
- [x] 号码去重检查
- [x] 显示号码导入进度

### 2.2 自动外呼
- [x] 自动依次拨打列表中的号码
- [x] 可设置拨打间隔时间（默认1分钟，可配置）
- [x] 默认使用SIM卡1，可选择SIM卡
- [x] 自动点击拨打按钮，无需手动确认
- [x] 暂停/继续/停止外呼任务

### 2.3 通话记录
- [x] 记录每通电话的拨打结果：
  - 已接通
  - 未接通
  - 通话中
  - 空号
  - 拒接
  - 无法拨打
- [x] 导出通话记录为Excel
- [x] 查看历史外呼任务

### 2.4 设置
- [x] 拨打间隔时间设置（30秒-10分钟）
- [x] 默认SIM卡选择
- [x] 自动重拨未接通号码（可选）
- [x] 启动时自动开始（可选）

---

## 3. 技术选型

| 平台 | 技术栈 |
|------|--------|
| Android | Kotlin + Jetpack Compose + Room + Coroutines |
| 数据存储 | Room本地数据库 |
| Excel处理 | Apache POI |
| 权限 | READ_EXTERNAL_STORAGE, CALL_PHONE, READ_PHONE_STATE |

---

## 4. 权限需求

```xml
<!-- 存储权限 - 读取Excel文件 -->
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<!-- 电话权限 - 拨打电话 -->
<uses-permission android:name="android.permission.CALL_PHONE" />
<!-- 读取手机状态 - 获取双卡信息 -->
<uses-permission android:name="android.permission.READ_PHONE_STATE" />
```

---

## 5. 页面结构

1. **首页** - 号码列表 + 开始/暂停按钮
2. **导入** - 选择Excel文件导入
3. **记录** - 通话历史记录
4. **设置** - 参数配置