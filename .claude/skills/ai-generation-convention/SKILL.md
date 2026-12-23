---
name: ai-generation-convention
description: 涉及 CGC Mixin Tweaks 仓库的任何修改都必须先阅读的规范：AI 生成代码标记与汇报、审核反馈响应、提交署名
---

## 目的

- 区分用户逐步指导下的 AI 辅助代码与 Agent 高度自动化生成的代码
- 通过人工审查标记追踪高度自动化生成代码的审查状态
- 让长任务的更新内容、测试方式与待审查代码规模可追踪
- 用户审核与 Agent 修改的迭代协作

## 背景

- 当用户逐步指导或参与时，AI 仅充当工具，所有代码均需用户审查，不属于高度自动化生成
- 当用户明确指出长自动任务，且允许连续多个 commit 时，Agent 会高度自动化生成大量代码，未经人工逐步审查
- 缺少标记时，维护者难以区分哪些代码需要人工审查、哪些代码不能作为稳定 API 或标准示范
- 用户提出审核意见后，Agent 执行修改流程

### 设计说明

#### AI 标记与审查

- `PureAiGenerated` 标记完全由 Agent 高度自动化生成的代码，`NeedHumanReview` 标记其中待人工审查的部分
- 审查进度通过移除标记体现：移除 `NeedHumanReview` 仅表示维护者审查过代码，移除 `PureAiGenerated` 表示维护者已完全浏览并认可其设计实现
- 包含 `PureAiGenerated` 的代码默认不作为稳定 API 与标准示范，同构模仿其生成的代码仍需继续添加标记
- 审核意见可通过 `NeedHumanReview#todo`（需要执行修改的内容）、`NeedHumanReview#comments`（注释说明）与 `PureAiGenerated#comments`（注释说明）标注

## 使用规范

当用户逐步指导或参与时：
- 所有代码均需用户审查，视为辅助而不添加 AI 标记
- 辅助提交（含 merge、冲突解决等简单提交）不加 `Co-Authored-By` 尾注

当用户明确指出长自动任务，连续多个 commit 时：
- 每个 commit 的消息添加 `Co-Authored-By` 尾注，署名统一写 `Claude Code`，不使用具体 Claude 模型名（如 `Claude Sonnet`、`Claude Opus`）
- 开工前按需加载项目既有 convention skill/文档
- 完成前逐项核对 TODO/需求、占位项、资源、文档与测试，显式汇报阻塞/暂缓/未验证项
- 查阅 `dev.xcolorful.cgcmixin.tweaks.api.annotation.PureAiGenerated` 与 `dev.xcolorful.cgcmixin.tweaks.api.annotation.NeedHumanReview` 规则

长任务完成后：
- 说明更新内容
- 说明测试方式（未做运行时验证需明确说明）
- 说明本次新增 `PureAiGenerated` 与 `NeedHumanReview` 数量
- 逐项汇报 TODO/需求状态与未完成/暂缓项

用户提出审核意见后：
- 阅读用户最近的 `review:` 提交与代码中的 `NeedHumanReview#todo` / `comments` 标注
- 按 `todo` 逐项执行修改，参考 `comments` 说明
- 说明本次修改内容与测试方式
