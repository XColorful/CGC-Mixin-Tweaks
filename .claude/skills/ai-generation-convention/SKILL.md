---
name: ai-generation-convention
description: 涉及 CGC Mixin Tweaks 仓库的任何修改都必须先阅读的规范：AI 生成代码标记与汇报、审核反馈响应、提交署名
---

## 目的

- 本模组基本全部由 AI 生成，通过标记追踪代码的审查状态
- 让任务的更新内容、测试方式与待审查代码规模可追踪
- 用户审核与 Agent 修改的迭代协作

## 背景

- README 已说明项目基本由 AI 生成，本仓库代码统一视为 AI 生成，人工预计不编写代码
- 缺少标记时，维护者难以区分哪些代码经过人工审查、哪些代码不能作为稳定 API 或标准示范
- 用户提出审核意见后，Agent 执行修改流程

## AI 标记与审查

- 保留 `PureAiGenerated` 与 `NeedHumanReview` 两个注解
- `PureAiGenerated` 标记 AI 生成的代码，`NeedHumanReview` 标记其中待人工审查的部分
- 审核意见可通过 `NeedHumanReview#todo`（需要执行修改的内容）、`NeedHumanReview#comments`（注释说明）与 `PureAiGenerated#comments`（注释说明）标注
- 审查进度通过移除标记体现：移除 `NeedHumanReview` 仅表示维护者审查过代码，移除 `PureAiGenerated` 表示维护者已完全浏览并认可其设计实现
- 包含 `PureAiGenerated` 的代码默认不作为稳定 API 与标准示范，同构模仿其生成的代码仍需继续添加标记
- 具体标记规则以 `dev.xcolorful.cgcmixin.tweaks.api.annotation.PureAiGenerated` 与 `dev.xcolorful.cgcmixin.tweaks.api.annotation.NeedHumanReview` 注解文档为准

## 工作规范

生成或修改代码时：
- 新增类型或方法添加 `PureAiGenerated`，并配套添加 `NeedHumanReview`；对已有代码的修补遵循注解内的标记规则
- 所有代码均按 AI 生成处理，统一添加 AI 标记
- 开工前按需加载项目既有 convention skill/文档

任务完成后：
- 说明更新内容
- 说明测试方式（未做运行时验证需明确说明）
- 说明本次新增 `PureAiGenerated` 与 `NeedHumanReview` 数量
- 逐项汇报 TODO/需求状态与未完成/暂缓项

用户提出审核意见后：
- 阅读用户最近的 `review:` 提交与代码中的 `NeedHumanReview#todo` / `comments` / `PureAiGenerated#comments` 标注
- 按 `todo` 逐项执行修改，参考 `comments` 说明
- 说明本次修改内容与测试方式

提交时：
- 本仓库的所有提交都添加 `Co-Authored-By` 尾注，署名统一写 `Claude Code`，不使用具体 Claude 模型名（如 `Claude Sonnet`、`Claude Opus`）
