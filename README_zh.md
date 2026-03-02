# OurAuth - 问答验证插件

[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-8+-orange.svg)](https://www.oracle.com/java/)
[![Bukkit](https://img.shields.io/badge/API-Bukkit%201.19-blue.svg)](https://www.spigotmc.org/)

**[🇺🇸 English](README.md)** | **[🇨🇳 中文](README_zh.md)**

---

一个基于 Bukkit 的问答验证插件，玩家必须回答随机问题才能进入服务器。

## 功能特性

- **问答验证系统** - 玩家加入前必须随机抽取一道题目并回答正确
- **两种验证模式** - 支持每次登录验证和仅首次验证两种模式
- **游戏内配置** - 管理员可在游戏中管理问题和模式，无需编辑配置文件
- **自动保存** - 问题更新后自动异步保存到配置文件
- **完全限制** - 未验证玩家无法移动、聊天或进行任何交互
- **Title & ActionBar** - 美观的视觉提示
- **免验证模式** - 如果没有配置问题，玩家正常加入

## 环境要求

- Java 8 或更高版本
- Bukkit/Spigot 1.19 或更高版本

## 安装方法

1. 下载最新版本的 `OurAuth-<version>.jar`
2. 将文件放入服务器的 `plugins/` 文件夹
3. 重启服务器
4. 使用管理员命令配置问题

## 命令说明

### 玩家命令

| 命令 | 别名 | 说明 |
|------|------|------|
| `/answer <答案>` | `/ans`, `/a` | 回答验证问题 |
| `/refresh` | `/ref`, `/show` | 重新显示题目 |

### 管理员命令

| 命令 | 别名 | 权限 | 说明 |
|------|------|------|------|
| `/question add <id> <问题> <答案>` | `/q add` | `ourauth.admin` | 添加新问题 |
| `/question remove <id>` | `/q remove` | `ourauth.admin` | 删除问题 |
| `/question list` | `/q list` | `ourauth.admin` | 查看所有问题 |
| `/question clear` | `/q clear` | `ourauth.admin` | 清空所有问题 |
| `/question mode <ALWAYS\|ONCE>` | `/q mode` | `ourauth.admin` | 设置验证模式 |
| `/question reload` | `/q reload` | `ourauth.admin` | 从配置文件重新加载 |

> **注意**：管理员命令也可以在服务器控制台使用(不带 `/` 前缀)。控制台命令会绕过权限检查。

## 使用示例

### 游戏内添加问题

```
/question add q1 一加一等于几？ 2
/question add q2 天空是什么颜色？ 蓝色
/question add q3 一周有几天？ 7
```

### 控制台添加问题

```
question add q1 一加一等于几？ 2
question add q2 天空是什么颜色？ 蓝色
question add q3 一周有几天？ 7
```

### 管理问题

```
/q list           # 查看所有问题
/q remove q1      # 删除ID为q1的问题
/q clear          # 清空所有问题
/q reload         # 从配置文件重新加载
```

### 控制台使用

```
question list                    # 查看所有问题
question remove q1               # 删除问题
question clear                  # 清空所有问题
```

### 设置验证模式

```
/q mode ALWAYS    # 每次登录都需要验证(默认)
/q mode ONCE     # 只在首次加入时验证
```

模式切换立即生效，并会自动保存到配置文件。

### 玩家验证流程

1. 玩家加入服务器
2. 随机抽取一道题目并全屏显示
3. 玩家无法移动、聊天或进行任何交互
4. 使用 `/answer <答案>` 回答问题
5. 回答正确即可正常游戏

## 配置文件

默认 `config.yml`：

```yaml
# 插件消息前缀
prefix: "&7[&aOurAuth&7] &f"

# 消息配置
messages:
  no-permission: "&cYou don't have permission to use this command!"
  player-only: "&cThis command can only be used by players!"
  console-only: "&cThis command can only be used by console!"

# 问答系统(可选 - 可使用命令代替)
questions:
  q1:
    question: "What is 2 + 2?"
    answer: "4"
  q2:
    question: "What is the color of the sky?"
    answer: "blue"

# 设置
settings:
  # 验证模式: "ALWAYS" (每次登录) 或 "ONCE" (仅首次)
  verification-mode: "ALWAYS"
  debug: false
```

## 功能详解

### 验证前的玩家限制

- 无法移动
- 无法聊天
- 无法使用命令(除 `/answer` 和 `/refresh`)
- 无法破坏/放置方块
- 无法打开/点击物品栏
- 无法丢弃/拾取物品
- 免疫伤害
- 不消耗饥饿值

### 视觉效果

- **Title**：全屏显示题目
- **ActionBar**：屏幕底部持续提示
- **消息**：彩色反馈信息

### 自动保存

所有问题的修改(添加/删除/清空)都会自动异步保存到配置文件，无需手动操作。

### 验证模式

**ALWAYS 模式(默认)**
- 玩家每次登录都需要回答问题
- 不存储玩家数据
- 适合临时验证场景

**ONCE 模式**
- 玩家只在首次加入时回答问题
- 已验证的玩家会被记录，后续登录自动放行
- 适合永久白名单式验证

## 从源码构建

```bash
git clone https://github.com/yourusername/ourAuth.git
cd ourAuth
mvn clean package
```

编译后的 JAR 文件位于 `target/OurAuth-<version>.jar`

## 权限说明

| 权限 | 说明 | 默认 |
|------|------|------|
| `ourauth.admin` | 访问问题管理命令 | OP |

## 常见问题

**Q: 玩家不需要回答问题就能加入？**
A: 确保已使用 `/question add` 添加了问题

**Q: 问题没有保存？**
A: 检查控制台是否有错误信息。问题使用异步保存。

**Q: 如何禁用验证功能？**
A: 使用 `/question clear` 清空所有问题即可

## 贡献代码

欢迎贡献！请随时提交 Pull Request。

## 许可证

本项目采用 MIT 许可证 - 详见 [LICENSE](LICENSE) 文件

## 作者

**lxcraftcm**

## 技术支持

如果遇到任何问题或有疑问，请在 GitHub 上提交 Issue。
