# 记账 App 开发计划（个人版）

## 项目概况
- **包名**: `com.sky.account`
- **语言**: Java
- **架构**: 单 Activity + Navigation + Fragment
- **最低 SDK**: 30 | **目标 SDK**: 36

---

## 简化原则
- 单账本，无需账本管理
- 无需登录/注册
- 无需数据导出
- 无需多币种
- 分类固定预设，不支持自定义
- 无设置页面，无需"我的"页面

---

## 页面结构（3+1 页面）

| 页面 | Fragment | 说明 |
|------|----------|------|
| 首页 | HomeFragment | 今日收支、本月汇总、常用分类快捷入口、FAB 记账入口 |
| 账单 | BillListFragment | 按日分组的流水列表，支持月份筛选 |
| 统计 | StatsFragment | 月度图表、分类占比饼图、概览 |
| 新增/编辑记账 | AddRecordFragment | 支出/收入表单，从首页 FAB 或账单列表点击进入 |

底部导航 3 个 Tab：首页 / 账单 / 统计

---

## 数据模型

### Record（记账记录）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 主键，自增 |
| type | int | 0=支出, 1=收入 |
| amount | double | 金额（显示时四舍五入保留两位小数） |
| categoryId | int | 分类ID |
| categoryName | String | 分类名称 |
| categoryIcon | int | 分类图标资源 ID（Material Icons drawable） |
| note | String | 备注 |
| time | long | 记账时间戳 |

### Category（分类，本地预设，不入库）
固定列表，通过代码直接提供，图标使用 Material Icons：

**支出**（10 个）：

| 分类 | 图标 |
|------|------|
| 餐饮 | ic_dining |
| 交通 | ic_directions_car |
| 购物 | ic_shopping_bag |
| 住房 | ic_home |
| 娱乐 | ic_movie |
| 日用品 | ic_shopping_cart |
| 教育 | ic_school |
| 医疗 | ic_local_hospital |
| 通讯 | ic_phone |
| 其他 | ic_more_horiz |

**收入**（5 个）：

| 分类 | 图标 |
|------|------|
| 工资 | ic_work |
| 兼职 | ic_business_center |
| 理财 | ic_trending_up |
| 红包 | ic_redeem |
| 其他 | ic_more_horiz |

---

## 导航结构

- **nav_graph.xml**：4 个 Fragment + Actions
  - `homeFragment` → `addRecordFragment`（FAB 点击，传参 recordId=-1 表示新增）
  - `billListFragment` → `addRecordFragment`（列表项点击，传参 recordId 表示编辑）
  - `addRecordFragment` → 返回上一页（保存成功或按返回键）
- **底部导航**：homeFragment / billListFragment / statsFragment
- **月份选择器**：BillListFragment 和 StatsFragment 共用同一组件（MonthPickerView）

---

## 页面空状态

| 页面 | 空状态表现 |
|------|-----------|
| 首页 | 今日收支显示 0，分类网格正常显示 |
| 账单 | 居中文字"暂无记录"，隐藏月份选择器 |
| 统计 | 居中文字"暂无数据"，隐藏图表 |
| 新增/编辑 | 不涉及（始终有表单） |

---

## 开发阶段

### 阶段 1：基础搭建（0.5 天）
- [x] `libs.versions.toml` 添加 Room、MPAndroidChart 版本
- [x] `app/build.gradle.kts` 添加 Room、Chart 依赖
- [x] 创建包结构：`data/db/`、`data/model/`、`data/dao/`、`ui/home/`、`ui/add/`、`ui/bill/`、`ui/stats/`
- [x] `Record.java` 实体
- [x] `RecordDao.java`（增删改查、按月查询、按月聚合统计）
- [x] `AppDatabase.java`（单例，版本号 = 1）
- [x] `AppApplication.java`（初始化 DB）
- [x] `AndroidManifest.xml` 注册 Application

### 阶段 2：首页 + 导航框架（1 天）
- [x] `res/menu/bottom_nav_menu.xml`（首页/账单/统计，3 个 Tab）
- [x] `activity_main.xml` 替换为 BottomNav + NavHostFragment
- [x] `nav_graph.xml` 配置 4 个 Fragment + Actions
- [x] `MainActivity.java` 精简为只管理 BottomNav
- [x] `themes.xml` 去掉 Toolbar，用 NoActionBar
- [x] `colors.xml` 定义主题蓝（#3B82F6）、收入绿（#10B981）、支出红（#EF4444）
- [x] `fragment_home.xml` + `HomeFragment.java`
  - 今日收支卡片（收入/支出/净收入）
  - 本月汇总卡片
  - 常用分类快捷入口（4 个高频支出分类，点击直接进入新增页并预选分类）
  - 无数据时今日收支显示 0
- [x] 首页 FAB → 跳转 AddRecordFragment（recordId = -1）

### 阶段 3：新增/编辑记账（1 天）
- [x] `fragment_add_record.xml` + `AddRecordFragment.java`
  - 顶部：← 返回 | 标题 | 保存按钮
  - 支出/收入切换（MaterialButtonToggleGroup）
  - 金额输入区（大字体数字 + 小键盘风格）
  - 分类选择网格（根据 type 动态切换支出/收入分类，图标高亮选中态）
  - 备注输入框（选填，200 字限制）
  - 时间选择（默认当前，点击弹出日期时间选择器）
- [x] 金额输入逻辑：支持小数点，最多两位小数
- [x] 保存到 Room，保存成功后返回上一页
- [x] 编辑模式：接收 recordId 参数，加载已有记录并回填表单

### 阶段 4：账单列表（1 天）
- [ ] `fragment_bill_list.xml` + `BillListFragment.java`
  - 顶部：月份选择器（左右箭头切换）
  - RecyclerView 列表
  - 空数据居中提示"暂无记录"
- [ ] `RecordAdapter.java`
  - DateHeader ViewType：日期 + 当日支出/收入汇总
  - RecordItem ViewType：分类图标 + 分类名 + 备注 + 时间 + 金额
- [ ] 按月份筛选数据
- [ ] 点击记录 → 跳转 AddRecordFragment 编辑（传 recordId）
- [ ] 长按记录 → 删除确认弹窗

### 阶段 5：数据统计（1 天）
- [ ] `fragment_stats.xml` + `StatsFragment.java`
  - 月度/年度切换 Tab
  - 月份选择器
  - 汇总卡片：收入 / 支出 / 净收入 / 笔数
  - 分类支出占比 PieChart（MPAndroidChart）
  - 图例列表：分类名 + 百分比 + 金额
  - 月度概览：收入/支出/净收入/日均支出
  - 无数据时居中提示"暂无数据"，隐藏图表

### 阶段 6：收尾优化（0.5 天）
- [ ] `strings.xml` 应用名改为"记账本"
- [ ] 整体样式统一（圆角卡片、间距、字体大小）
- [ ] 分类图标素材放入 `res/drawable/`
- [ ] 测试核心流程：新增 → 列表 → 编辑 → 删除 → 统计

---

## 文件清单

### 新增文件
```
app/src/main/java/com/sky/account/
├── AppApplication.java
├── data/
│   ├── db/AppDatabase.java
│   ├── model/Record.java
│   └── dao/RecordDao.java
├── ui/
│   ├── home/HomeFragment.java
│   ├── add/AddRecordFragment.java
│   ├── bill/BillListFragment.java
│   ├── bill/RecordAdapter.java
│   ├── stats/StatsFragment.java
│   └── widget/MonthPickerView.java

app/src/main/res/layout/
├── fragment_home.xml
├── fragment_add_record.xml
├── fragment_bill_list.xml
├── fragment_stats.xml
├── item_record_date_header.xml
├── item_record.xml
└── item_category_grid.xml

app/src/main/res/menu/
└── bottom_nav_menu.xml

app/src/main/res/drawable/
└── ic_*.xml（分类图标，Material Icons）
```

### 修改文件
- `app/build.gradle.kts`
- `gradle/libs.versions.toml`
- `AndroidManifest.xml`
- `nav_graph.xml`
- `activity_main.xml`
- `MainActivity.java`
- `res/values/colors.xml`
- `res/values/strings.xml`
- `res/values/themes.xml`

---

## 依赖清单

| 库 | 用途 |
|----|------|
| Room (runtime, compiler) | 本地数据库 |
| MPAndroidChart | 统计饼图 |
| Material Components | UI 组件（已引入） |
| Navigation | 页面导航（已引入） |
| RecyclerView | 列表（已随 Material 引入） |
