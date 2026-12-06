# Vanilla Title Restore

开发一个轻量级 Fabric 客户端 Mod，用于恢复 Minecraft 原版主菜单的黄色 Splash Text 和 Panorama 全景背景。

## 1. 开发环境与版本支持

- Minecraft：26.1、26.2、26.3
- Mod Loader：Fabric
- Java：25
- 使用 Minecraft 26.x 官方命名体系。

**多版本适配是本项目的重点：**

26.1–26.3 均为未混淆版本，优先使用统一源码、统一 Mixin 实现，争取一次构建生成一个兼容三个版本的 JAR。

尽量使用三个版本共有的类、方法和注入点，不要为每个版本复制一套代码。

如果存在无法兼容的 API 或 Mixin 注入差异，可以适当进行版本适配，但应尽量保持核心实现统一。

Minecraft 1.21.x 暂不考虑，后续如需支持，再单独处理混淆及构建配置。

## 2. 核心功能

### 2.1 恢复原版 Splash Text

恢复主菜单 Logo 下方的原版黄色随机宣传文字。

- 默认颜色为原版黄色 `#FFFF00`。
- 保留原版随机文字、位置、旋转、缩放等效果。
- 支持自定义颜色。
- 只修改 Splash Text，不影响其他字体和文字渲染。

### 2.2 恢复原版 Panorama

恢复 Minecraft 原版六面全景背景（panorama_0.png 至 panorama_5.png）。

- 不受其他资源包替换同路径纹理的影响。
- 保留原版全景图旋转与渲染逻辑。
- 不影响主菜单按钮、Logo 和其他 UI。
- 只作用于主菜单。

实现时需要确保读取的是 Minecraft 原版基础资源，而不是经过资源包合并后的纹理。

可以通过读取 Vanilla Resource Pack 的基础资源，并注册到 Mod 自身的独立纹理命名空间来实现。

不要简单地把纹理放进 `assets/minecraft` 并依赖资源包优先级，也不要重新分发 Minecraft 原版纹理文件。

### 2.3 背景效果

提供独立配置，用于控制：

- 原版背景遮罩。
- 原版背景模糊效果。

只修改主菜单相关渲染逻辑，不影响其他界面。

## 3. 配置系统

使用 JSON 配置文件：

`config/vanilla-title-restore.json`

默认配置：

```json
{
  "splashText": {
    "enabled": true,
    "color": "#FFFF00"
  },
  "panorama": {
    "enabled": true,
    "restoreTexture": true,
    "restoreOverlay": true,
    "restoreBlur": true
  }
}
```

要求：
- 首次启动自动生成配置文件。
- 各项功能独立开关。
- 支持自定义标题颜色。
- 配置损坏时使用默认值，避免游戏崩溃。
- 修改配置后支持重新加载。

可以提供 Mod Menu 配置入口，但 Mod Menu 必须是可选依赖，没有安装也能通过 JSON 正常配置。

## 4. 技术要求

- 使用 Fabric Client Mod。
- 使用 Java 和 Mixin 实现。
- 尽量减少 Mixin 数量和注入范围。
- 优先修改原版现有渲染逻辑，不重写整个 TitleScreen。
- 不修改 Minecraft 原版文件。
- 不依赖资源包。
- 不依赖 CozyUI 或其他 UI Mod。
- 不引入不必要的第三方依赖。
- 保证关闭恢复功能后，对应元素重新遵循原本的资源包渲染行为。

特别注意 Panorama 的纹理加载机制，确保即使资源包替换了原版背景，Mod 仍然可以独立读取并使用原版纹理。

## 5. 项目交付

请直接创建完整的 Fabric Mod 项目，包括：

- Java 源码。
- Mixin 配置。
- Fabric 元数据。
- Gradle 构建配置。
- JSON 配置系统。
- README 使用说明。

不需要编写测试套件或执行多版本测试流程，也不需要输出冗长的开发分析报告。

请直接完成实现，优先保持代码简洁、依赖精简和多版本共用。

**项目定位：一个小型、低侵入性的原版主菜单视觉恢复 Mod，而不是另一个 UI 框架。**