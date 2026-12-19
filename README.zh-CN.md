![primalstinct_title.png](3dmodels/title/primalstinct_title.png)

[English](README.md) | 简体中文

# 幻形者诅咒：原始本能

## 模组介绍

[Shape Shifter Curse](https://github.com/onixary/shape-shifter-curse-fabric) 官方附属：为Feral形态添加以**本能控制**为核心的玩法。随着**原始本能**的进展，你会被赋予更强的力量..只需要付出***一点点***微不足道的代价。你会响应原始本能的召唤么？

## 双足步行骨架

在四足形态（含野性化表现）下，将骨架放入已有的饰品槽：Trinkets 用**披风**（`chest/cape`），Accessories 用**披风**（`cape`），Curios 用**背部**（`back`）。若骨架还在旧版的身体槽中，请在更新前先取回背包，更新后再放入对应槽位。

穿戴时，兽形以胸前束带为中心等比缩至原来的 85%，悬在原尺寸的框架中，臀部绕躯干枢轴向后上方抬起 10°。四肢跟随原版双足动画，围绕缩小后的枢轴转动，不拉长去碰脚踏。两条后腿的枢轴在框架内后移 0.1 单位，脚踏位置不变。尾巴从尾根向后上方抬起 90°，仍会自然摆动。物品改由对应的手持握，不再叼在嘴里或背在身后。

穿戴时，视高等于原版对应姿势的视高乘以当前形态的体型倍率。例如，豹猫的体型倍率为 0.75，站立视高约为 1.22 格（1.62 × 0.75）。行走晃动仍使用原版效果。开启 FirstPerson 后，低头可看到兽身和骨架。摘下后恢复兽形视角。

四个防具槽可以正常穿甲；背包和副手限制不变。摘下骨架时，不再允许穿戴的护甲会掉在脚边。可从创造物品栏或用 `/give @s ssc-primalstinct:bipedal_walking_frame` 获取。

游戏内预览：[第一人称低头视角](docs/images/walking-frame-first-person.png) · [双手持物](docs/images/walking-frame-held-items.png) · [豹猫步态](docs/images/walking-frame-ocelot.png) · [穿戴铁甲](docs/images/walking-frame-iron-armor.png) · [野性化蝙蝠](docs/images/walking-frame-bat.png)

## 开发线路图

● 原始豹猫线路

○ 原始雪狐线路

○ 原始使魔红狐线路

○ 原始胡狼线路

> 当前发布形态：仅注册豹猫线路；其余形态内容仅作为占位。
