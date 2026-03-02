# OurAuth

[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-8+-orange.svg)](https://www.oracle.com/java/)
[![Bukkit](https://img.shields.io/badge/API-Bukkit%201.19-blue.svg)](https://www.spigotmc.org/)

**[🇺🇸 English](README.md)** | **[🇨🇳 中文](README_zh.md)**

---

A Bukkit plugin that implements Q&A verification system for player authentication.

## Features

- **Q&A Verification System** - Players must answer a random question before joining
- **Two Verification Modes** - Choose between verifying every login or only once
- **In-Game Configuration** - Admins can manage questions and modes without editing config files
- **Auto Save** - Questions are automatically saved asynchronously after changes
- **Full Player Restriction** - Unverified players cannot move, chat, or interact
- **Title & ActionBar** - Beautiful visual prompts for verification
- **No Questions Mode** - If no questions are configured, players join normally

## Requirements

- Java 8 or higher
- Bukkit/Spigot 1.19 or higher

## Installation

1. Download the latest `OurAuth-<version>.jar`
2. Place it in your server's `plugins/` folder
3. Restart the server
4. Configure questions using admin commands

## Commands

### Player Commands

| Command | Aliases | Description |
|---------|---------|-------------|
| `/answer <answer>` | `/ans`, `/a` | Answer the verification question |
| `/refresh` | `/ref`, `/show` | Display the question again |

### Admin Commands

| Command | Aliases | Permission | Description |
|---------|---------|------------|-------------|
| `/question add <id> <question> <answer>` | `/q add` | `ourauth.admin` | Add a new question |
| `/question remove <id>` | `/q remove` | `ourauth.admin` | Remove a question |
| `/question list` | `/q list` | `ourauth.admin` | List all questions |
| `/question clear` | `/q clear` | `ourauth.admin` | Clear all questions |
| `/question mode <ALWAYS\|ONCE>` | `/q mode` | `ourauth.admin` | Set verification mode |
| `/question reload` | `/q reload` | `ourauth.admin` | Reload questions from config |

> **Note**: Admin commands can also be used from the server console (without `/` prefix). Console commands bypass permission checks.

## Usage Examples

### Adding Questions (In-Game)

```
/question add q1 What is 2 + 2? 4
/question add q2 What color is the sky? blue
/question add q3 How many days in a week? 7
```

### Adding Questions (Console)

```
question add q1 What is 2 + 2? 4
question add q2 What color is the sky? blue
question add q3 How many days in a week? 7
```

### Managing Questions

```
/q list           # List all questions
/q remove q1      # Remove question with ID "q1"
/q clear          # Clear all questions
/q reload         # Reload from config file
```

### Console Usage

```
question list                    # List all questions
question remove q1               # Remove question
question clear                  # Clear all questions
```

### Setting Verification Mode

```
/q mode ALWAYS    # Verify every login (default)
/q mode ONCE     # Verify only on first login
```

Mode changes take effect immediately and are saved to config.

### Player Verification

When a player joins:
1. A random question is displayed on screen
2. The player cannot move, chat, or interact
3. Answer using: `/answer <answer>`
4. Answer correctly to enter the server

## Configuration

Default `config.yml`:

```yaml
# Plugin prefix for messages
prefix: "&7[&aOurAuth&7] &f"

# Messages
messages:
  no-permission: "&cYou don't have permission to use this command!"
  player-only: "&cThis command can only be used by players!"
  console-only: "&cThis command can only be used by console!"

# Question System (Optional - can use commands instead)
questions:
  q1:
    question: "What is 2 + 2?"
    answer: "4"
  q2:
    question: "What is the color of the sky?"
    answer: "blue"

# Settings
settings:
  # Verification mode: "ALWAYS" (every login) or "ONCE" (first time only)
  verification-mode: "ALWAYS"
  debug: false
```

## Features Detail

### Player Restrictions (Before Verification)

- Cannot move
- Cannot chat
- Cannot use commands (except `/answer` and `/refresh`)
- Cannot break/place blocks
- Cannot open/click inventories
- Cannot drop/pickup items
- Immune to damage
- No hunger loss

### Visual Effects

- **Title**: Full-screen question display
- **ActionBar**: Continuous prompt at bottom of screen
- **Messages**: Color-coded feedback

### Auto Save

All question modifications (add/remove/clear) are automatically saved to config asynchronously. No manual save needed.

### Verification Modes

**ALWAYS Mode (Default)**
- Players must answer a question every time they join
- No player data is stored
- Suitable for temporary verification systems

**ONCE Mode**
- Players only answer a question on their first join
- Verified players are remembered and skip verification on future joins
- Suitable for permanent whitelist-style verification

## Building from Source

```bash
git clone https://github.com/yourusername/ourAuth.git
cd ourAuth
mvn clean package
```

The JAR file will be in `target/OurAuth-<version>.jar`

## Permissions

| Permission | Description | Default |
|------------|-------------|---------|
| `ourauth.admin` | Access to question management commands | OP |

## Troubleshooting

**Q: Players can join without answering questions?**
A: Make sure you have added questions using `/question add`

**Q: Questions not saving?**
A: Check console for errors. Questions are saved asynchronously.

**Q: How do I disable verification?**
A: Use `/question clear` to remove all questions

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Author

**lxcraftcm**

## Support

If you encounter any issues or have questions, please open an issue on GitHub.
