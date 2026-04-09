# 🎮 DUNGEON PROGRESSION SERVER - COMPLETE SETUP GUIDE

## 📋 Overview

**Dungeon Progression** is a fully custom Minecraft server plugin featuring:
- **20 Dungeon Tiers** with progressive difficulty
- **Custom Loot System** with rare, epic, and legendary drops
- **RPG Progression** - Level up, gain stats, unlock new dungeons
- **Leaderboards** - Compete for fastest completion times
- **Addictive Gameplay** - Combat + mining + generator objectives per run
- **Solo Visual Instancing** - Players cannot see each other while in dungeon
- **Animated Scoreboard + Tab** - Configurable rotating display system
- **BattlePass + Shop** - Earn shards/money, unlock tags, multipliers, and enchants
- **Vault + PlaceholderAPI Support** - Economy and placeholder integrations

## 🎯 Game Concept

Players progress through increasingly difficult dungeons:
1. **Skeleton Crypt** (Tier 1) - Beginner combat + mining mix
2. **Spider Nest** (Tier 2) - More mobs, more ore objectives
3. **Zombie Apocalypse** (Tier 3) - Swarm pressure starts
4. **Blaze Inferno** (Tier 4) - Generator loops begin
5. **Dragon's Keep** (Tier 5) - Early-game capstone
...
20. **Abyssal Crown** (Tier 20) - Endgame infinite grind

**Why it's addictive:**
- Each level unlock motivates grind
- Rare loot drops create excitement
- Leaderboards provide competitive drive
- Increasing difficulty keeps it challenging
- Combat + mining + generator objectives keep every run varied
- Auto-chain mode supports nonstop dungeon farming

## 📦 Project Structure

```
DungeonProgression/
├── src/
│   └── main/
│       ├── java/com/dungeonprogression/
│       │   ├── DungeonProgression.java      (Main plugin class)
│       │   ├── commands/                    (Command handlers)
│       │   ├── listeners/                   (Event handlers)
│       │   ├── managers/                    (Core systems)
│       │   └── model/                       (Data models)
│       └── resources/
│           ├── plugin.yml                   (Plugin metadata)
│           └── config.yml                   (Default config)
└── pom.xml                                  (Maven build)
```

## 🔧 Setup Instructions

### Step 1: Install Prerequisites
- Java 21 (JDK)
- Maven
- Paper Server 1.21.11

### Step 2: Create Maven Project

```bash
mvn archetype:generate -DgroupId=com.dungeonprogression \
  -DartifactId=DungeonProgression \
  -DarchetypeArtifactId=maven-archetype-quickstart
```

### Step 3: Setup pom.xml

Create `pom.xml` with these dependencies:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project>
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.dungeonprogression</groupId>
    <artifactId>DungeonProgression</artifactId>
    <version>1.0</version>
    
    <properties>
        <maven.compiler.release>21</maven.compiler.release>
    </properties>
    
    <repositories>
        <repository>
            <id>papermc</id>
            <url>https://repo.papermc.io/repository/maven-public/</url>
        </repository>
    </repositories>
    
    <dependencies>
        <dependency>
            <groupId>io.papermc.paper</groupId>
            <artifactId>paper-api</artifactId>
            <version>1.21.11-R0.1-SNAPSHOT</version>
            <scope>provided</scope>
        </dependency>
    </dependencies>
    
    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.8.1</version>
                <configuration>
                    <release>21</release>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

### Step 4: Add Source Files

Place the Java files in: `src/main/java/com/dungeonprogression/`
Place plugin.yml in: `src/main/resources/`

### Step 5: Compile

```bash
mvn clean package
```

Output JAR: `target/DungeonProgression-1.1.0.jar`

### Step 6: Install Plugin

1. Copy JAR to your server's `plugins/` folder
2. Start server: `java -Xmx1024M -Xms1024M -jar server.jar nogui`
3. Plugin will generate config folders automatically

## 🎮 Commands

### Player Commands

```
/dungeon              - Open dungeon menu
/dungeon list         - Show all available dungeons
/dungeon info [name]  - Get dungeon details
/dungeon start [name] - Begin a dungeon run
/dungeon tasks        - Show current objective progress
/dungeon autochain    - Toggle nonstop auto-grind mode
/dungeon shop         - Open full shop (tags, multipliers, enchants)
/dungeon battlepass   - Open battlepass menu
/dungeon leave        - Exit current dungeon

/progression          - View your stats and XP
/leaderboard [name]   - View top 10 for a dungeon
/shop                 - Open full shop GUI
/battlepass           - Open battlepass GUI
/dungeonhelp          - Show all commands
```

## ⚙️ Customization Guide

### Modify Dungeon Difficulty

In `DungeonManager.java`, adjust:
- Enemy count: `new Dungeon(..., 15, ...)`
- Enemy types: `EntityType.SKELETON, EntityType.WITHER_SKELETON`
- Health multiplier: `living.setHealth(living.getMaxHealth() * healthMultiplier)`

### Adjust XP Rewards

In `PlayerProgressionManager.java`:
```java
int baseReward = 500 + (dungeon.getTier() * 200);
```

### Add More Dungeons

In `DungeonManager.initializeDungeons()`:
```java
dungeons.put("new_dungeon", new Dungeon(
    "new_dungeon",
    "Dungeon Name",
    "Description",
    6,  // tier
    new Location(...),
    100,  // enemy count
    EntityType.PHANTOM, EntityType.ENDERMAN
));
```

### Customize Loot Rates

In `LootSystem.java`, modify:
```java
if (chance < (tier * 10)) {  // Increase for more drops
```

## 🎨 Customization Ideas

**Visual Enhancements:**
- Add particle effects during dungeon
- Boss fights with custom AI
- Custom death messages
- Achievement system

**Gameplay Features:**
- Power-ups/potions during dungeon
- Team dungeons (multiplayer)
- Special dungeon events
- Daily/weekly challenges
- Currency shop system

**Economy:**
- Sell loot for coins
- Upgrade equipment
- Buy cosmetics
- Gambling/crafting

**Social:**
- Guilds/clans
- Trading system
- PvP arena
- Player housing

## 📊 Performance Tips

1. **Reduce Enemy Count** if server lags
2. **Optimize Tick Rate:** Use Paper Server for better performance
3. **Async Data Saving:** Consider using async file I/O for player data
4. **Distance Checks:** Don't spawn enemies too far

## 🐛 Troubleshooting

**Dungeons not starting?**
- Check Java version (need 21)
- Verify Paper 1.21.11 is installed
- Check console for errors

**Loot not dropping?**
- Verify LootSystem is initialized
- Check config permissions

**Commands not working?**
- Reload plugins: `/reload`
- Verify plugin.yml syntax
- Check player permissions

## 🚀 Deployment

For a public server:

1. **Set up Spigot/Paper server** (follow their guides)
2. **Configure server.properties** for optimal performance
3. **Install essential plugins** (Essentials, LiteBans, etc)
4. **Deploy this plugin**
5. **Test thoroughly** before opening to players
6. **Monitor performance** and adjust difficulty

## 📈 Monetization Ideas

- Premium tier with exclusive dungeons
- Cosmetic skins/effects
- VIP fast travel
- Double XP passes
- Custom items/weapons

## 📜 License

Modify for your server! This is a starting template.

---

**Have fun creating! The foundation is solid - customize it to make it YOUR server!** 🎮✨
