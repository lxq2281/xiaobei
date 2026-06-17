# Category Style Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Implement the confirmed A-style category picker, expanded daily categories, and the `Token购买` command-quota icon.

**Architecture:** Move category definitions into `CategoryCatalog`, then make `AddRecordFragment` and `CategoryIconResolver` read from the shared catalog. Add vector drawables for the expanded categories so all category UI uses one line-icon language.

**Tech Stack:** Android Java, XML layouts/drawables, JUnit 4, Gradle wrapper.

---

### Task 1: Category Catalog Tests

**Files:**
- Create: `app/src/test/java/com/sky/account/data/CategoryCatalogTest.java`
- Create: `app/src/test/java/com/sky/account/data/CategoryIconResolverExpandedTest.java`

- [ ] Add tests that verify `Token购买`, `报销`, legacy ids, and fallback icon behavior.
- [ ] Run `gradlew.bat testDebugUnitTest`; expected red state: `CategoryCatalog`, `ic_token_quota`, and `ic_reimbursement` are missing.

### Task 2: Shared Category Catalog

**Files:**
- Create: `app/src/main/java/com/sky/account/data/CategoryCatalog.java`
- Modify: `app/src/main/java/com/sky/account/data/CategoryIconResolver.java`
- Modify: `app/src/main/java/com/sky/account/ui/add/AddRecordFragment.java`

- [ ] Implement `CategoryCatalog.Category` plus `getCategories(int type)`, `findById(int type, int id)`, and `findByName(String name)`.
- [ ] Replace hardcoded arrays in `AddRecordFragment` with `CategoryCatalog`.
- [ ] Update `CategoryIconResolver` to use catalog lookup before stored-icon fallback.

### Task 3: Vector Icons and Category Card Styling

**Files:**
- Create vector drawables under `app/src/main/res/drawable/`.
- Modify: `app/src/main/res/layout/item_category.xml`
- Modify: `app/src/main/res/drawable/bg_category_item.xml`
- Modify: `app/src/main/res/drawable/bg_category_selected.xml`

- [ ] Add line-style vector icons for existing and new categories, including `ic_token_quota.xml`.
- [ ] Tune category cards to A style: 74dp height, 14dp radius, 24dp icon, lighter borders.
- [ ] Ensure selected state remains blue soft background with primary stroke.

### Task 4: Verification

**Files:**
- All modified files.

- [ ] Run `gradlew.bat testDebugUnitTest`.
- [ ] Run `gradlew.bat assembleDebug`.
- [ ] Report exact verification results and any remaining limitations.
