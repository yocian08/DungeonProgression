# 🖥️ SERVER CONFIGURATION GUIDE

## server.properties Optimization

```properties
# ===== SERVER SETTINGS =====
server-port=25565
server-ip=0.0.0.0
motd=\u00A7b\u00A7lDUNGEON PROGRESSION \u00A7a\u00A7lLevel Up & Conquer!
max-players=50

# ===== PERFORMANCE =====
view-distance=10
simulation-distance=8
difficulty=2
pvp=false

# ===== GAMEPLAY =====
gamemode=survival
hardcore=false
spawn-monsters=true
spawn-animals=false
spawn-npcs=false
allow-flight=false
allow-nether=true
allow-the-end=true

# ===== ANTI-CHEAT =====
online-mode=true
enable-command-block=false
enable-query=false

# ===== WORLD SETUP =====
level-name=world
level-seed=
world-border=30000000
default-gamemode=survival
```

## Spigot Configuration (spigot.yml)

```yaml
settings:
  restart-on-crash: true
  restart-message: "Server restarting..."
  sample-count: 12
  player-shuffle: 0
  user-cache-size: 1000
  save-user-cache-on-stop: true
  bungeecord: false

world-settings:
  default:
    # Performance
    chunks-per-tick: 20
    max-tick-time: 50
    arrow-despawn-rate: 300
    
    # Mobs
    max-entity-collisions: 8
    entity-activation-range: 32
    
    # Misc
    enable-zombie-pigmen-portal-spawns: true
    
    # Merged spawn radius
    merge-radius:
      item: 2.5
      exp: 3.0

plugins:
  DungeonProgression:
    enabled: true
    debug: false
```

## papermc.yml Configuration

If using Paper Server (recommended):

```yaml
logging:
  deobfuscate-stacktraces: true

timings:
  enabled: true
  verbose: false
  server-name-privacy: false
  hidden-config-entries:
    - database.password

world-settings:
  default:
    # Performance
    optimize-explosions: true
    use-faster-eigencraft-redstone: true
    allow-permanent-block-break-exploits: false
    
    # Features
    non-player-arrow-despawn-rate: 300
    creative-arrow-despawn-rate: -1
    
    # Mobs
    update-pathfinding-on-block-update: true
    mob-spawner-tick-rate: 1
```

## Docker Setup (optional)

Create `Dockerfile`:

```dockerfile
FROM openjdk:21-jre-slim

RUN apt-get update && apt-get install -y \
    wget curl git \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /server

# Download Paper Server
RUN wget https://launcher.mojang.com/v1/objects/[hash]/server.jar

# Copy plugin
COPY target/DungeonProgression-1.0.jar ./plugins/

# EULA
RUN echo "eula=true" > eula.txt

EXPOSE 25565

CMD ["java", "-Xmx2G", "-Xms2G", "-XX:+UseG1GC", "-jar", "server.jar", "nogui"]
```

Build and run:
```bash
docker build -t dungeon-server .
docker run -d -p 25565:25565 --name dungeon dungeon-server
```

## Startup Script (start.sh)

```bash
#!/bin/bash

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${GREEN}========== DUNGEON PROGRESSION SERVER ==========${NC}"

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | grep 'version' | awk '{print $3}')
echo -e "${YELLOW}Java Version: $JAVA_VERSION${NC}"

# Backup world
if [ ! -d "backups" ]; then
    mkdir backups
fi

TIMESTAMP=$(date +%Y%m%d_%H%M%S)
echo -e "${YELLOW}Backing up world...${NC}"
cp -r world backups/world_$TIMESTAMP

# Start server
echo -e "${GREEN}Starting server...${NC}"
java -Xmx2G -Xms2G \
  -XX:+UseG1GC \
  -XX:+ParallelRefProcEnabled \
  -XX:MaxGCPauseMillis=200 \
  -XX:+UnlockExperimentalVMOptions \
  -XX:G1NewCollectionHeuristicPercent=30 \
  -XX:G1ReservePercent=20 \
  -XX:InitiatingHeapOccupancyPercent=35 \
  -XX:G1HeapRegionSize=16M \
  -XX:MinMetaspaceExpansion=21807104 \
  -XX:MaxMetaspaceExpansion=352321536 \
  -XX:CompileThresholdScaling=0.75 \
  -XX:+UseLargePages \
  -XX:LargePageSizeInBytes=2m \
  -jar server.jar nogui

echo -e "${RED}Server stopped!${NC}"
```

Make executable: `chmod +x start.sh`

## Essential Plugins Recommendations

For a complete server, install:

1. **Essentials** - Basic commands
   ```
   /essentials - Admin commands
   ```

2. **LiteBans** - Anti-cheat
   ```
   /ban, /kick commands
   ```

3. **WorldEdit** - World management
   ```
   For building dungeons
   ```

4. **Vault** - Economy plugin
   ```
   Integration with economy systems
   ```

## Monitoring & Performance Tuning

Monitor your server:

```bash
# Check memory usage
free -h

# Monitor Java process
top -p $(pgrep -f "java.*server.jar")

# Check disk space
df -h

# Network connections
netstat -tnp | grep java
```

## Backup Strategy

Automated backup script (backup.sh):

```bash
#!/bin/bash

BACKUP_DIR="/backups"
WORLD_DIR="/server/world"
RETENTION_DAYS=7

# Create backup
mkdir -p $BACKUP_DIR
TIMESTAMP=$(date +%Y%m%d_%H%M%S)
tar -czf $BACKUP_DIR/world_$TIMESTAMP.tar.gz $WORLD_DIR

# Remove old backups
find $BACKUP_DIR -name "world_*.tar.gz" -mtime +$RETENTION_DAYS -delete

echo "Backup completed: $TIMESTAMP"
```

Add to crontab:
```bash
0 */6 * * * /path/to/backup.sh  # Every 6 hours
```

## Security Best Practices

1. **Disable dangerous commands:**
   - Set `enable-command-block: false`
   - Restrict `/op` command

2. **Enable authentication:**
   - Set `online-mode: true` in server.properties

3. **Rate limiting:**
   - Use `max-players` appropriately
   - Configure firewall rules

4. **Regular updates:**
   - Keep Spigot/Paper updated
   - Update plugins monthly

5. **Logs monitoring:**
   ```bash
   tail -f logs/latest.log | grep "ERROR\|WARN"
   ```

## Troubleshooting Performance Issues

**High CPU usage:**
- Lower `chunks-per-tick`
- Reduce entity count
- Enable `optimize-explosions`

**High memory usage:**
- Lower `view-distance`
- Reduce `max-players`
- Increase `-Xmx` heap size

**Network lag:**
- Lower `view-distance` further
- Check `simulation-distance`
- Limit player draw distance

**Mob lag:**
- Reduce `max-entity-collisions`
- Lower spawn rates
- Increase `entity-activation-range`

---

**Your server is ready to dominate!** 🚀
