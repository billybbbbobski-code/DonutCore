# DonutCore

DonutSMP-style economy + markets + teleport requests + stats scoreboard for **Paper 1.21.x** (Java 21).
No other plugins needed (it has its own built-in economy).

## Build
    mvn clean package
Jar: `target/DonutCore.jar` -> drop in `plugins/`, restart.

## Commands
| Command | What it does |
|---|---|
| `/shop` | Category GUI. Left = buy 1, Right = buy 16, Shift = buy 64 |
| `/sell`, `/sell all` | Sell held item / all sellable items (price = shop price x `shop.sell-ratio`) |
| `/ah [search]` | Auction house GUI (click to buy; click your own to cancel) |
| `/ah sell <price>` | List the item in your hand (48h, 5% tax) |
| `/auction start <price> [seconds]` | Timed bidding auction (queue, anti-snipe, escrowed bids) |
| `/bid <amount>`, `/auction info`, `/auction cancel` | Bid / status / cancel |
| `/orders [search]` | Browse buy orders, click to fill from your inventory |
| `/order <item> <amount> <priceEach>` | Create a buy order (money held in escrow) |
| `/order list`, `/order cancel <id>` | Manage your orders |
| `/tpa`, `/tpahere`, `/tpaccept`, `/tpdeny`, `/tpcancel` | Teleport requests (60s expiry, 3s stand-still warmup, clickable buttons) |
| `/bal [player]`, `/pay <player> <amount>`, `/baltop` | Economy |
| `/eco give|take|set <player> <amount>` | Admin (`donutcore.admin`) |
| `/sb` | Toggle the scoreboard |

Amounts accept `1500`, `1.5k`, `2m`, `3b`, `1t`.

## Config
Everything (prices, shop categories, scoreboard lines/title, taxes, limits, TPA timings) is in `plugins/DonutCore/config.yml`.
Scoreboard placeholders: `{money} {kills} {deaths} {playtime} {online} {max} {player}`.
Data is stored in `plugins/DonutCore/data.yml` (autosaves every 5 minutes and on shutdown).

## Notes
- Orders only accept plain, unmodified items (no custom names/enchants/damaged items).
- Items from expired listings / filled orders / won auctions are delivered on login if the player is offline.
- Kills/deaths use Minecraft's built-in statistics (player kills, deaths). Playtime is tracked by the plugin.

## Purpur
Purpur is a Paper fork, so DonutCore runs on Purpur 1.21.x unchanged.

## Getting the .jar without installing anything
1. Create a free GitHub repo and upload this project's contents.
2. Open the Actions tab -> "Build jar" -> Run workflow.
3. Download the `DonutCore-jar` artifact (it contains DonutCore.jar).

Or install JDK 21 + Maven and run build.bat (Windows) / build.sh (Linux/Mac).
