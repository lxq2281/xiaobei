# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Personal bookkeeping Android app ("记账本"), package `com.sky.account`. Single-Activity + Navigation + Fragments architecture. Written in Java, no Kotlin source. All 6 phases complete (基础框架 + 首页导航 + 新增/编辑记账 + 账单列表 + 数据统计 + 收尾优化) — see `PLAN.md` (Chinese) for the full 6-phase development plan.

## Build Commands

Uses Gradle wrapper (`gradlew.bat` on Windows):

```bash
gradlew.bat assembleDebug          # Build debug APK
gradlew.bat test                   # Run unit tests
gradlew.bat connectedAndroidTest   # Run instrumented tests (requires device/emulator)
gradlew.bat lint                   # Run lint
gradlew.bat clean                  # Clean build outputs
```

## Build Configuration

- **Gradle** 9.4.1 with Kotlin DSL (`.gradle.kts`), **AGP** 9.2.1
- **Version catalog** at `gradle/libs.versions.toml` — all dependency versions managed there
- **compileSdk** 36, **minSdk** 30, **targetSdk** 36, **Java** 11
- **View Binding** enabled — use `ActivityMainBinding.inflate()`, `FragmentXxxBinding.inflate()` etc.
- Room annotation processor must be added when Room dependency is introduced (not yet added)

## Architecture

**Single Activity** (`MainActivity`) hosts a `NavHostFragment` with Jetpack Navigation Component. All screens are Fragments.

**Page structure** (bottom nav 3 tabs + 1 detail page):
- `HomeFragment` — today's income/expense, monthly summary, 4 frequent category shortcuts, FAB to add
- `BillListFragment` — daily-grouped transaction list with month filtering, click to edit, long-press to delete
- `StatsFragment` — monthly charts, category pie chart (MPAndroidChart)
- `AddRecordFragment` — expense/income form for both **new** and **edit** (receives `recordId` arg, -1 = new)

**Navigation actions:**
- `homeFragment` → `addRecordFragment` (FAB, recordId = -1)
- `billListFragment` → `addRecordFragment` (click item, recordId = existing record)

**Data layer:**
- Room database with `Record` entity (id, type, amount, categoryId, categoryName, categoryIcon, note, time)
- `RecordDao` for CRUD and aggregate queries
- `AppDatabase` singleton (version 1), `AppApplication` for DB init
- Categories are hardcoded presets (10 expense, 5 income), not stored in DB, icons from Material Icons drawables

**Package structure:**
```
com.sky.account/
  AppApplication.java
  data/db/AppDatabase.java
  data/model/Record.java
  data/dao/RecordDao.java
  ui/home/HomeFragment.java
  ui/add/AddRecordFragment.java
  ui/add/CategoryAdapter.java
  ui/bill/BillListFragment.java
  ui/bill/RecordAdapter.java
  ui/stats/StatsFragment.java
  ui/widget/MonthPickerView.java
```

## Layout & Resources

- XML layouts in `app/src/main/res/layout/`
- Navigation graph at `res/navigation/nav_graph.xml`
- Bottom nav menu at `res/menu/bottom_nav_menu.xml`
- Category icons (Material Icons) in `res/drawable/ic_*.xml`

## Key Design Decisions

- No login/auth, no settings, no data export, no multi-currency, no multi-account
- Categories are fixed presets, not user-customizable
- `type` field: 0 = expense, 1 = income
- Theme colors: primary blue (#3B82F6), income green (#10B981), expense red (#EF4444)
- MPAndroidChart for pie charts in stats page
- All pages show appropriate empty states when no data exists
