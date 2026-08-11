# 0.9.36 Bank-free Elevation / Unified Collision / Pane Connection

本版基于 0.9.35.2 源码，保留 0.9.23 连接杖主体功能，只修本轮实测问题。

## Z/高度弧

- 取消“死平 landing + 突然起坡”的硬肩部。
- 改为整段七次 smootherstep：`35t^4 - 84t^5 + 70t^6 - 20t^7`。
- 两端 1/2/3 阶导数均为 0，采样密度提高到约 8 samples/block。
- 中间实际坡度仍由高度差 / 水平距离决定。

## 高度弧横向不再侧倾

对于 `当前面=上/下`：

```text
T = 纵向坡度切线
H = normalize(T.x, 0, T.z)
W = H × worldUp
R = W × T
```

`W.y` 永远为 0，所以同一个截面的内弧、外弧保持同一世界高度；只允许纵向产生坡度。
这套规则同时用于最终 Prism、共享 ArcStationFrames 和首尾 endpoint。

## 自动裁切与碰撞

- 最终裁切继续使用最终真实 3D Prism，而不是平面猜测。
- `ARC_TRIM` 只拥有 `普通方块 - 弧体` 后真正剩余的几何和碰撞。
- Trim 碰撞体素精度由 1/8 提高到 1/16。
- 主 ArcRibbon holder 已经拥有真实 Prism collision，因此主 holder 内不再重复追加 collision proxy。
- proxy 只负责真实视觉伸到其它世界格的部分。
- proxy outline 与 raycast shape 都为空，不能被准星当成独立方块打。
- 真正弧成员被打掉后，下一 server task 会清理整个 group 的旧 proxy；有幸存段才重新生成。
- 最后一个真实 holder 被打掉时也会清空整组 proxy，避免幽灵碰撞残留。

## 铁栏杆 / Pane 端点

- endpoint BER 的连接端盖剔除容差扩大到 0.26 / 0.30，用于更深的内缩端盖。
- 新增真正的 Pane/iron-bar 邻接桥接：普通铁栏杆放置或收到邻居更新时，如果旁边 ModelEndpoint 捕获的是同家族 Pane，则普通铁栏杆自身对应 NORTH/SOUTH/EAST/WEST 连接状态会设为 true。
- 不再只依靠隐藏薄片来伪装连接。

## 保持不变

两点、三点、自动轴对称、正反弧向、当前面、自动裁切开关、上下厚度、侧面宽度、G面板、视角定向、模型渲染杖、楼梯/半砖优先级、Fence/Pane/Wall/Conquest优先级，以及“上/下 + 两端同高拒绝生成”均保留。

## 验证

已运行：全部 0.9.23–0.9.35.2 现有回归、0.9.36专项回归、SmoothElevationHarness 实际 Java 编译运行、bundled 0.9.17 API 检查、JSON解析和 Java parser-level 扫描。

当前容器没有完整 mapped Minecraft/Fabric Loom classpath，因此最终 `gradle clean build` 仍需通过源码包内工作流：

```text
Build 0.9.36 Bankfree Elevation Unified Collision Pane Connection
```
