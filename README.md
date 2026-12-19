<div align="center">

<h1>王国卡牌</h1>
<p>两个人用 Java Swing 做的回合制卡牌游戏。挑一位英雄，走过十二个节点，挑战深渊之主。</p>

[![版本](https://img.shields.io/github/v/release/3253801812-creator/KingdomCard?color=2ea44f&label=release)](https://github.com/3253801812-creator/KingdomCard/releases)
![下载](https://img.shields.io/github/downloads/3253801812-creator/KingdomCard/total?label=downloads&color=2ea44f)
![平台](https://img.shields.io/badge/Windows-x64-0078D6)
![Java](https://img.shields.io/badge/Java-Swing-e68a22)
[![Stars](https://img.shields.io/github/stars/3253801812-creator/KingdomCard?style=social)](https://github.com/3253801812-creator/KingdomCard/stargazers)

**[下载 Windows 便携版](https://github.com/3253801812-creator/KingdomCard/releases/download/demo-20261219/KingdomCard-Windows-x64.zip)** · [查看源码](https://github.com/3253801812-creator/KingdomCard) · [反馈问题](https://github.com/3253801812-creator/KingdomCard/issues)

</div>

## 第一层试玩版

骑士手里有两张牌，「斩」和「全力一击」。如果还剩两个攻击槽，先打「全力一击」能打出 13 点总伤害，反过来只有 10 点。可要是这多出的 3 点刚好让首领进入第二阶段，你还会先打它吗？

## 快速开始

1. 下载 **KingdomCard-Windows-x64.zip**，完整解压到可写的文件夹。GitHub 自动生成的 Source code 压缩包只供阅读代码。
2. 打开 KINDOM 文件夹，双击 **KingdomCard.exe**。压缩包自带 Java 21，请保留旁边的 KingdomCard.jar 和 runtime 文件夹。
3. 选择「开始冒险」，挑选角色与启程祝福。第一次玩可以试试骑士，留意敌人头像旁的下一招。

## 这一版能玩什么

| 内容 | 玩法 |
| --- | --- |
| 5 位角色 | 富商、乞丐、骑士、领头羊和大祭司各有技能和初始牌组。 |
| 80 张卡牌 | 攻击牌和功能牌分开计算出牌次数。装备能改变后续回合的攻防。 |
| 10 种敌人 | 第一层有 6 种普通敌人、3 种精英和 1 位首领。深渊之主生命降到 40 点或更低时，下一次行动会进入第二阶段。 |
| 12 件遗物 | 宝箱和精英战各有 6 件。先手牙坠让每场战斗的第一张攻击牌多打 2 点，商队钱囊让战后金币奖励多 5 枚。 |
| 路线选择 | 去商店买牌、补药水或移除卡牌，也可以去营火休息，或进入随机事件。 |

## 操作与存档

| 操作 | 按键 |
| --- | --- |
| 查看伤害预览、牌面详情 | 鼠标悬停、右键 |
| 选牌或出牌 | 左键或数字 1–9，按 Enter 确认选择 |
| 查看牌库、结束回合 | D、E |
| 使用药水 | Q、W、R、T，第四格需要解锁 |
| 取消选择或打开菜单 | Esc |

存档保存在游戏目录的 save.txt。开始新冒险前可以备份上一局，最近一次备份为 save.txt.previous。更新前请先将这两个文件另存到其他位置。

## 源码与开发

这是我们的 Java 课程项目。想了解战斗规则，可以先读 Battle.java 和 Actor.java，再看 Shop.java 的购买判定和 RelicLibrary.java 的遗物筛选。

- 源码/已维护的修改源码 里是手写修改与测试。playability-20261214 下的 14 个 Java 文件优先于其他目录的同名文件。
- 源码/当前版本恢复源码 是从修复前的游戏包恢复的参考代码。最终原始工程未完整保留，不能保证直接全量编译。
- 增量构建需要 JDK 21、Python 3 和本页便携版。将解压后的 KingdomCard.jar 放到仓库根目录，从该 JAR 的 cardgame/bgm 中取出 shop-item.wav、shop-furniture.wav、explore-moment.wav 和 explore-universe.wav，放进仓库的 源码/运行资源/cardgame/bgm 目录。在 playability-20261214 目录运行 PowerShell 脚本 ./rebuild.ps1，候选包输出到临时目录。

音乐和音效的作者、来源及各自许可见随包的《背景音乐与授权》《音效来源与授权》和 LICENSE-OGA-BY-3.0.txt。

## 游戏截图

以下为游戏界面预览，战斗和商店使用预设的演示进度。

### 主菜单
![月夜城堡主菜单](https://raw.githubusercontent.com/3253801812-creator/KingdomCard/main/docs/preview/home.png)

### 骑士战斗
![战斗界面](https://raw.githubusercontent.com/3253801812-creator/KingdomCard/main/docs/preview/battle.png)

### 战后选牌
![卡牌奖励](https://raw.githubusercontent.com/3253801812-creator/KingdomCard/main/docs/preview/reward.png)

### 废墟商店
![商店](https://raw.githubusercontent.com/3253801812-creator/KingdomCard/main/docs/preview/shop.png)
