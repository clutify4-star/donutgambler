# Donut Gambler (Fabric, Minecraft 26.3, client-side)

Tracks your blackjack results from server messages and shows:

- **HUD panel** (top-left): session profit, all-time profit, wins/losses/pushes, win rate, best win and worst loss.
- **Aura**: sparkles circle you while you're up on the session, blue soul fire while you're down, plus a totem burst on every win. Only you see it.
- **Sky glow**: a coloured glow at the top of your screen plus a light wash. Cycle colours with `/gl sky`.

It is passive. It only reads messages the server already sends you and never clicks, bets, or sends anything.

## IMPORTANT: set the win/loss patterns first

The mod does not know Donut SMP's exact blackjack wording. The defaults in `config/donutgambler.json` are guesses:

```
winRegex  = (?i)you won \$?([\d.,]+[kmb]?)
lossRegex = (?i)you lost \$?([\d.,]+[kmb]?)
pushRegex = (?i)\bpush\b|\btie\b|\bdraw\b
```

1. Play a hand, then run `/gl last` to see the exact messages the mod received.
2. Edit the regexes in `.minecraft/config/donutgambler.json` so group 1 captures the amount.
3. Run `/gl reload`.

Only system messages are read (not player chat), so other players can't fake a win line. If the server shows results as an action bar message or a title, those are ignored, so tell me what you see and the parser can be extended.

## Commands

`/gl` stats, `/gl hud`, `/gl aura`, `/gl sky`, `/gl reset` (session), `/gl resetall`, `/gl last`, `/gl reload`

## Build

Needs Java 25 and Gradle 9.5.1 (Loom 1.17).

```
gradle wrapper --gradle-version 9.5.1   # once, if you have no gradlew
./gradlew build
```

The jar is in `build/libs/donutgambler-1.0.0.jar`. Drop it in `mods/` next to Fabric API 0.166.2+26.3 (Fabric Loader 0.20.1).

## Not tested

This was written against the 26.x Fabric docs but not compiled or launched here. Minecraft 26.x renames things between releases, so if the build fails on a class or method name, the error will point to the exact line.
