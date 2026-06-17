# Category Style Design

## Goal

Update the add-record category picker to use the selected A visual direction: modern system-style category cards with a unified line-icon language, expanded day-to-day categories, and a developer-oriented `Token购买` category using the chosen "command quota" icon.

## Confirmed Design

- Keep the existing single grid picker and selected-card behavior.
- Use a cleaner A-style item: compact white card, lighter border, smaller line icon, blue soft selected state.
- Keep existing expense category ids unchanged for historical records:
  - `0` 餐饮
  - `1` 交通
  - `2` 购物
  - `4` 日用品
  - `5` 娱乐
  - `6` 居住
  - `7` 通讯
  - `8` 医疗
  - `9` 教育
  - `10` 人情
- Add new expense categories with ids above the old range:
  - `11` 服饰
  - `12` 出行
  - `13` 水电燃气
  - `14` 物业房租
  - `15` 家政维修
  - `16` Token购买
  - `17` 软件工具
  - `18` 云服务
  - `19` 会员订阅
- Keep existing income categories and add `5` 报销.
- Centralize category definitions in a reusable catalog so add/edit, stored records, list rows, and stats resolve icons consistently.

## Implementation Notes

- `Token购买` uses a command-window icon with a small sparkle to express model/API quota purchase.
- Existing saved records may contain old drawable ids or old names. Resolution by type and id should win over stored icons for known ids.
- Unknown historical records should still fall back to stored icon, then `ic_more_horiz`.
