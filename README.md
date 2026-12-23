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
1. [EssentialsX #6528 — disabled-commands fails to unregister commands](https://github.com/EssentialsX/Essentials/issues/6528)
2. [Essentials overriding vanilla commands (r/admincraft)](https://www.reddit.com/r/admincraft/comments/fa0r7s/essentials_overriding_vanilla_commands/)
3. [How to fix EssentialsX overriding vanilla commands (r/admincraft)](https://www.reddit.com/r/admincraft/comments/1syog5t/how_to_fix_essentialsx_overriding_vanilla/)
4. [How to disable commands in EssentialsX / revert to vanilla (r/admincraft)](https://www.reddit.com/r/admincraft/comments/145sug5/how_to_disable_the_in_essentialsx_how_to_revert/)
5. [How to override some Essentials commands with vanilla (r/admincraft)](https://www.reddit.com/r/admincraft/comments/10k27tm/how_to_override_some_essentials_commands_with/)
6. [Is it possible to still have all the Essentials features without overriding vanilla (r/admincraft)](https://www.reddit.com/r/admincraft/comments/e2xayt/is_it_possible_to_still_have_all_the_essentials/)
7. [Vanilla commands don't work after getting Essentials plugin (SpigotMC)](https://www.spigotmc.org/threads/vanilla-commands-dont-work-after-getting-essentials-plugin.435463/)
8. [EssentialsX overriding default commands (SpigotMC)](https://www.spigotmc.org/threads/essentialsx-overriding-default-commands.202111/)
9. [EssentialsX overriding other plugins' commands (SpigotMC)](https://www.spigotmc.org/threads/essentialsx-overriding-other-plugins-commands.268951/)
10. [Vanilla commands in Spigot 1.14 (SpigotMC)](https://www.spigotmc.org/threads/vanilla-commands-in-spigot-1-14.370891/)

## Credits
Developed by DerexXD for derex smp.
