[![Support me on Ko-fi](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/compact/donate/kofi-singular-alt_vector.svg)](https://ko-fi.com/derexxd)

> If this project helped you, please consider leaving some stars [on the Github](https://github.com/Derec-Mods)!

Restores pure vanilla commands (`minecraft:<cmd>`) that Essentials plugin aka EssentialsX usually overrides on Minecraft servers, including inside `/execute ... run ...` and full tab-completion, without touching `commands.yml`.

## Why this exists
- Putting a command in EssentialsX's `disabled-commands:` does not exactly work, at least as of December 2026. It's a bug I've faced a lot ever since my middle school Minecraft server hosting days, and an annoying little quirk :( I'm sure there are already a lot of fixes, and I've seen github issues and code changes that say it is fixed now, but I still face this issue to this day and was at my wits end so I decided to code this. People have said a lot of fixes over the past 10 years but they have not fixed the specific use case I've been stuck with
- Using `commands.yml` aliases like `tp: ["minecraft:tp $1-"]` breaks Brigadier tab-completion.

## How it works
Two ticks after `ServerLoadEvent` (after EssentialsX finishes its delayed command swap), this plugin:
1. Replaces each configured command in `Bukkit.getCommandMap().getKnownCommands()` with `minecraft:<cmd>`.
2. Invokes `CraftServer#syncCommands()` so Brigadier's command dispatcher rebuilds cleanly.
3. Calls `player.updateCommands()` for online players (there really shouldn't be any yet)

No per-tick tasks, no event listeners during gameplay, zero runtime overhead.

## Config 
```yaml
commands:
  - tp
  - teleport
  - give
  - enchant
  - clear
  - kill
  - recipe
```

Only add commands that have a `minecraft:` vanilla counterpart.

## Is this a real bug?
Yes it is very well documented. 
https://github.com/EssentialsX/Essentials/issues/6528

## Credits
Developed by DerexXD for derex smp.
