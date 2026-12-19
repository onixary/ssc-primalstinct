# 编辑双足步行骨架

在 Blockbench 中启用 **GeckoLib Models & Animations** 插件，打开 [bipedal_walking_frame.bbmodel](bipedal_walking_frame.bbmodel)。在纹理面板选择 `bipedal_walking_frame.png`，即可编辑外骨骼及其 128 × 64 贴图。

**试穿参考：** [直立的豹猫](ocelot_3-fit.png)位于锁定的 `REF_ocelot_3_standing` 组。它按游戏中的中立站姿放置：兽身围绕胸带缩至 85%，躯干转 10°，双后腿向后平移 0.1 个框架单位，尾根抬起 90°。点击组旁的眼睛可隐藏或显示；导出时不必隐藏或删除，参考模型不会写入几何文件。

将新零件放在对应的骨骼下。保留 `bipedHead`、`bipedBody`、`bipedLeftArm`、`bipedRightArm`、`bipedLeftLeg`、`bipedRightLeg` 的名称和枢轴，游戏会让它们跟随原版玩家动画。`bipedHead` 目前为空，可用于添加头部零件。

1. 保存 `.bbmodel`，保留可编辑的源文件。
2. 选择 **文件 → 导出 → Export GeckoLib Model**，覆盖 [穿戴模型](../../src/main/resources/assets/ssc-primalstinct/geo/equipment/bipedal_walking_frame.geo.json)。
3. 如果改过贴图，从纹理面板另存 `bipedal_walking_frame.png`，覆盖 [穿戴贴图](../../src/main/resources/assets/ssc-primalstinct/textures/equipment/bipedal_walking_frame.png)。`REF_ocelot_3.png` 仅供试穿参考；背包物品图标也不需要替换。
