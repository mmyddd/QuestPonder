<div align="center">

<img src="src/main/resources/icon.png" width="256" height="256" alt="Quest Ponder 图标">

# Quest Ponder

**在 FTB Quests 的任务描述中穿插可交互的思索场景。**

[English](README.md) | 简体中文

</div>

## 快速开始

在任务描述中单独写一行 `{ponder:create:belt/directions}`。安装机械动力（Create）后，这一行会变成带有 4 个关键帧锚点的传送带演示。直接编辑章节 `.snbt` 文件时，可以这样写：

```snbt
description: [
    "传送带可以连接哪些位置的传动杆？"
    "{ponder:create:belt/directions}"
    "点击进度条上的刻度，逐段查看不同的连接方式。"
]
```

查看[完整示例章节](examples/questponder.snbt)。

## 安装

将 Quest Ponder 安装到 **Minecraft 1.20.1 Forge 客户端**，并确保客户端已加载：

- FTB Quests `>= 2001.4.18, < 2002` 及其前置模组。
- 注册目标场景的模组。例如，上面的传送带演示由机械动力提供。

Quest Ponder 已内嵌 Ponder 和 Flywheel，无需单独安装这两个模组，也不依赖 CTNH 或 GregTech。它播放已注册的思索场景，不需要录制视频，也不能仅靠一份结构文件生成演示。

## 引用场景

填写 Ponder 注册的**结构资源 ID**，不是物品 ID 或翻译键。例如，`assets/create/ponder/belt/directions.nbt` 对应 `create:belt/directions`。省去 `assets/`、`ponder/` 和 `.nbt`，用冒号分隔命名空间与路径。如果多个演示共用同一份结构，播放器会选取首个匹配的注册项。

```text
{ponder:create:belt/directions width:85% ratio:16:9 autoplay:false loop:true showText:false}
```

参数之间用空格分隔，名称区分大小写。开关只接受 `true` 或 `false`。

| 参数 | 默认值 | 含义 |
| --- | --- | --- |
| `width` | `100%` | 占描述区宽度的 10% 至 100%。空间允许时，最小宽度为 64 个 GUI 单位。 |
| `ratio` | `16:9` | 用两个整数表示画面宽高比，范围为 `1:2` 至 `3:1`。 |
| `autoplay` | `true` | 预览进入可视区域后自动播放。 |
| `loop` | `true` | 场景结束后短暂停留，再从头播放。 |
| `showText` | `true` | 显示思索文字框。已有任务正文讲解时，可设为 `false`。 |

## 播放操作

| 操作 | 效果 |
| --- | --- |
| 单击画面或左侧按钮 | 暂停或继续播放。 |
| 拖动画面 | 旋转视角。 |
| 点击或拖动进度条 | 跳到指定位置，松开后保持暂停。 |
| 悬停在锚点上 | 高亮该步骤。在附近跳转时，指针会吸附到准确的关键帧。 |
| 双击画面或点击右侧按钮 | 从当前位置打开完整的思索界面。 |

进度条的白色部分表示已播放进度，灰色部分表示剩余时间。只有场景作者设置了关键帧的位置才会出现短刻度。

## 常见问题

**任务里直接显示了 `{ponder:...}` 原文。** 先确认标记独占一行，去掉可选参数再试。然后核对结构资源 ID，并确认客户端已加载提供该场景的模组。以上面的示例为例，只安装 Ponder 还不够，传送带场景由机械动力注册。

## 开发与测试

使用 JDK 17 和项目自带的 Gradle Wrapper。Windows 下将 `./gradlew` 换成 `.\gradlew.bat`。

```sh
./gradlew build
./gradlew runClient -PquestDemo
```

构建产物位于 `build/libs/`。`-PquestDemo` 会在启动前将示例复制到 `run/config/ftbquests/quests/chapters/questponder.snbt`，覆盖同名示例文件。进入世界后，打开任务书的 **Quest Ponder** 章节即可体验。示例不会打入模组 JAR。

## 许可证

作者：**mmyddd** · [LGPL-3.0-only](LICENSE)
