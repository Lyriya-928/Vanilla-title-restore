# Vanilla Title Restore

一个轻量级 Fabric 客户端 Mod，用于恢复主菜单的原版 Splash Text、Panorama 与背景效果，并允许按资源类别选择素材来源。

- 作者：櫻落逢尾春
- Modrinth：<https://modrinth.com/project/vtr>
- GitHub：<https://github.com/Lyriya-928/Vanilla-title-restore>
- 问题反馈：<https://github.com/Lyriya-928/Vanilla-title-restore/issues>
- Minecraft：26.1、26.2、26.3（同一个 JAR）
- Mod Loader：Fabric（0.19.5+）
- Java：25
- 环境：仅客户端
- 可选依赖：Mod Menu（不安装也完全可用）

## 功能

### 原版 Splash Text

- 默认从原版 `assets/minecraft/texts/splashes.txt` 读取文字，资源包替换该文件时不再生效。
- 颜色由配置决定，默认原版黄色 `#FFFF00`。
- 只替换交给文字渲染器的文本组件，文字内容、随机抽取、位置、倾斜、缩放和淡入动画全部沿用原版逻辑。

### 原版 Panorama

- 六面全景（`panorama_0.png` ~ `panorama_5.png`）与背景遮罩（`panorama_overlay.png`）可以分别选择来源。
- 通过在原版纹理 ID 上注册 Mod 自己的纹理对象实现：不修改 Minecraft 文件、不依赖资源包优先级、不再分发原版纹理。
- 立方体渲染、旋转速度、缩放、GUI 层级完全保持原版，只改变像素来源。

### 资源来源

以下三类资源可以各自独立选择来源：

| 类别 | 对应资源 |
| --- | --- |
| `splashText.source` | `texts/splashes.txt` |
| `panorama.textureSource` | `textures/gui/title/background/panorama_0..5.png` |
| `panorama.overlaySource` | `textures/gui/title/background/panorama_overlay.png` |

每项支持三种模式：

| 模式 | 说明 |
| --- | --- |
| `VANILLA` | 强制使用 Minecraft 原版资源，忽略所有资源包 |
| `FOLLOW` | 遵循正常资源包优先级（等价于不做恢复） |
| `SPECIFIC_PACK` | 直接读取某个已启用资源包里对应的文件，其余资源仍遵循正常优先级 |

`SPECIFIC_PACK` 是通过直接读取该资源包的文件实现的，不会调整资源包顺序，也不会影响其它资源。

指定资源包时的注意点：

- 资源包列表来自 Minecraft 资源包仓库（`PackRepository`）中**当前已启用**的资源包，与游戏原版资源包选择界面使用同一数据来源。
- Fabric 会把带资源的 Mod 注册成自动启用的资源包（显示为 `Fabric Mod "..."`），这类条目会被过滤掉，不会出现在选择列表中，也不允许把 Mod 当作资源包。
- 资源包被停用或移除后，配置仍保留该 id，读取时自动回退到正常资源包优先级，不会崩溃。

### 背景效果

- `restoreOverlay`：恢复原版背景遮罩（来源由 `overlaySource` 决定）。
- `restoreBlur`：恢复主菜单上打开的菜单（如选项界面）所使用的原版背景模糊。原版主菜单本身不做模糊，因此该选项在干净客户端上不会改变任何画面。

## 安装

1. 安装 Fabric Loader 0.19.5+ 与 Java 25。
2. 把 `vanilla-title-restore-1.3.0.jar` 放进 `.minecraft/mods/`。
3. 可选：同时安装 Mod Menu 以获得图形化配置界面。

不需要 Fabric API。

## Mod Menu 配置界面

安装 Mod Menu 后，在模组列表中打开本 Mod 的配置按钮即可。界面沿用原版设置界面的组织方式：单列居中布局，功能名称在左、控件在右对齐，功能组之间用细分隔线区分，半透明面板保证文字在全景背景上依然清晰。

功能区域（名称保持英文）：

- **Splash Text**：开关、Text Color（HEX 输入 + 颜色预览）、Resource Source。
- **Panorama**：开关、Resource Source。
- **Background Overlay**：开关、Resource Source。
- **Background Blur**：开关。

资源来源控件：

- 来源模式为 `Vanilla` / `Follow Resource Packs` / `Specific Resource Pack` 三选一。
- 只有选择 `Specific Resource Pack` 时，右侧才会出现资源包选择控件；其他模式下该控件不存在（不是灰置）。
- 资源包列表来自 Minecraft 当前已启用的资源包，显示资源包真实名称；过长的名称会按控件宽度截断，悬停可查看完整名称。
- Fabric 自动生成的 Mod 资源包（`Fabric Mod "..."`）不会出现在列表中。
- 资源包被停用后，配置仍会保留该 id，读取时回退到正常资源包优先级，不会崩溃。

底部按钮：

- **Save / 保存**：把当前设置写入 `config/vanilla-title-restore.json`。
- **Reload / 重新加载**：重新读取磁盘上的配置并刷新界面。
- **Done / 完成**：关闭界面。

界面文本全部来自语言文件，跟随游戏语言（内置 `en_us` 与 `zh_cn`）。中文语言文件采用中英混合风格：功能名称保持英文（Vanilla Title Restore、Splash Text、Panorama、Background Overlay、Background Blur），辅助标签与操作按钮使用中文。未安装 Mod Menu 时不会加载该界面，JSON 配置照常生效。

## 配置

配置文件：`config/vanilla-title-restore.json`，首次启动自动生成：

```json
{
  "splashText": {
    "enabled": true,
    "color": "#FFFF00",
    "source": {
      "mode": "VANILLA",
      "pack": ""
    }
  },
  "panorama": {
    "enabled": true,
    "restoreTexture": true,
    "restoreOverlay": true,
    "restoreBlur": true,
    "textureSource": {
      "mode": "VANILLA",
      "pack": ""
    },
    "overlaySource": {
      "mode": "VANILLA",
      "pack": ""
    }
  }
}
```

| 字段 | 默认值 | 说明 |
| --- | --- | --- |
| `splashText.enabled` | `true` | 是否恢复 Splash Text（文字与颜色） |
| `splashText.color` | `"#FFFF00"` | 颜色，支持 `#RRGGBB` 或 `#AARRGGBB` |
| `splashText.source` | `VANILLA` | Splash 文字来源 |
| `panorama.enabled` | `true` | Panorama 恢复总开关 |
| `panorama.restoreOverlay` | `true` | 是否恢复背景遮罩 |
| `panorama.restoreBlur` | `true` | 是否恢复背景模糊 |
| `panorama.textureSource` | `VANILLA` | 六面全景来源 |
| `panorama.overlaySource` | `VANILLA` | 背景遮罩来源 |
| `panorama.restoreTexture` | `true` | 旧版兼容字段，见下 |

资源来源的 `pack` 为资源包 id（如 `file/MyPack.zip`、`programmer_art`），可从 Mod Menu 界面直接选择。

说明：

- 旧版本配置文件可直接使用：缺少的新字段会自动补默认值；`restoreTexture: false` 会被迁移为 `textureSource.mode = FOLLOW`，保持旧行为。
- `restoreTexture` 仅为兼容旧版本保留；当 `textureSource` 存在时以 `textureSource` 为准。
- 配置文件缺失时自动生成；内容损坏时回退到默认值并写日志，不会导致游戏崩溃。
- 修改后无需重启：文件变化会被自动检测（约 1 秒内）。
  - 颜色立即生效。
  - 纹理/遮罩来源的切换在下次进入主菜单时生效。
  - Splash 文字列表的切换需要重新加载资源（`F3 + T`）或重启游戏。
- 默认配置在干净的原版客户端上与原版表现完全一致。

## 验证方法

1. 安装一个替换主菜单背景或 Splash Text 的资源包。
2. 把对应来源设为 `VANILLA`，主菜单应显示原版素材；设为 `FOLLOW` 应恢复资源包素材。
3. 设为 `SPECIFIC_PACK` 并指定另一个资源包，应只让该类资源来自该包。
4. 修改 `splashText.color`，Splash Text 颜色立即变化。

## 实现要点

- 纹理：`SourcedCubeMapTexture` / `SourcedSimpleTexture` 继承原版纹理类，重写 `loadContents`，按配置的 `ResourceSource` 选择资源管理器后注册到原版纹理 ID，渲染代码零改动。
- 资源管理器：
  - `Vanilla`：从 `Minecraft#getVanillaPackResources()` 取得仅含原版资源的 `ResourceManager`（26.3 与 26.1/26.2 形态不同，用一次反射兼容）。
  - `Follow`：直接使用游戏合并后的 `ResourceManager`。
  - `Specific Resource Pack`：通过 `PackRepository#getPack` 找到资源包，再以 `FallbackResourceManager` 直接读取该包（`Pack#open()` 在 26.3 返回 `Stream`、旧版本返回单个 `PackResources`，同样用反射兼容）。
- Mixin 仍为 7 个，未增加新注入点：`CubeMapMixin`、`TitleScreenMixin`、`SplashRendererMixin`、`SplashManagerMixin`、`ScreenMixin` 及两个 accessor。
- 不修改原版文件，不引入额外运行时依赖；Mod Menu 仅编译期使用。

## 构建

需要 JDK 25：

```bash
./gradlew build
```

产物：`build/libs/vanilla-title-restore-1.3.0.jar`

## 已知限制

- 如果其它 Mod 完全替换了主菜单界面类（而不是只替换资源），Splash Text 与模糊恢复可能不生效；Panorama 纹理仍会通过原版纹理 ID 生效。
- 资源来源针对的是单个资源包，不会跨多个资源包叠加读取。
