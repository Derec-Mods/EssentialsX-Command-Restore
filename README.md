[![Support me on Ko-fi](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/compact/donate/kofi-singular-alt_vector.svg)](https://ko-fi.com/derexxd)

> If this project helped you, please consider leaving some stars [on the Github](https://github.com/Derec-Mods)!

Restores pure vanilla commands (`minecraft:<cmd>`) that Essentials plugin aka EssentialsX usually overrides on Minecraft servers, including inside `/execute ... run ...` and full tab-completion, without touching `commands.yml`.

Disclaimer: EssentialsX is an amazing plugin and I've seen it grow on almost every single friend group smp I've played on since my elementary school days using Aternos, it is just that this bug is so frustrating to try to pinpoint and fix!!

## Why this exists
- Putting a command in EssentialsX's `disabled-commands:` does not exactly work, at least as of December 2026. It's a bug I've faced a lot ever since my middle school Minecraft server hosting days, and an annoying little quirk :( I'm sure there are already a lot of fixes, and I've seen github issues and code changes that say it is fixed now, but I still face this issue to this day and was at my wits end so I decided to code this. People have said a lot of fixes over the past 10 years but they have not fixed the specific use case I've been stuck with
- Using `commands.yml` aliases like `tp: ["minecraft:tp $1-"]` breaks Brigadier tab-completion.

## How it works
Two ticks after `ServerLoadEvent` (after EssentialsX finishes its delayed command swap), this plugin:
1. Fetches the real vanilla node for `minecraft:<cmd>` from the server's Brigadier `RootCommandNode` (falling back to `VanillaCommandWrapper.vanillaCommand`), unwrapping Paper's `ShadowBrigNode.handle` if wrapped.
2. Bypasses `BukkitBrigForwardingMap.put()` (which wraps mismatched command names like `minecraft:tp` under `tp` in a legacy `BukkitCommandNode`) by calling `removeCommand(label)` on the Brigadier root directly and adding the unwrapped vanilla node (cloned under `label` if its name differs).
3. Invokes `CraftServer#syncCommands()` and `player.updateCommands()` so clients receive the real Brigadier tree.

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
Yes it has been documented since at least **2013** on Reddit, and since **2016** on the EssentialsX GitHub issue tracker:
1. [How to remove the Essentials help page override (r/admincraft, 2013)](https://www.reddit.com/r/admincraft/comments/1747b5/how_to_remove_the_essentials_help_page/)
2. [EssentialsX #1017 — Disabled commands are not entirely disabled (Dec 2016)](https://github.com/EssentialsX/Essentials/issues/1017)
3. [EssentialsX #2297 — Issue with Vanilla & Essentials overlapping commands and Tab Completions (Dec 2018)](https://github.com/EssentialsX/Essentials/issues/2297)
4. [EssentialsX #6528 — disabled-commands fails to unregister commands](https://github.com/EssentialsX/Essentials/issues/6528)
5. [Essentials overriding vanilla commands (r/admincraft)](https://www.reddit.com/r/admincraft/comments/fa0r7s/essentials_overriding_vanilla_commands/)
6. [How to fix EssentialsX overriding vanilla commands (r/admincraft)](https://www.reddit.com/r/admincraft/comments/1syog5t/how_to_fix_essentialsx_overriding_vanilla/)
7. [How to disable commands in EssentialsX / revert to vanilla (r/admincraft)](https://www.reddit.com/r/admincraft/comments/145sug5/how_to_disable_the_in_essentialsx_how_to_revert/)
8. [How to override some Essentials commands with vanilla (r/admincraft)](https://www.reddit.com/r/admincraft/comments/10k27tm/how_to_override_some_essentials_commands_with/)
9. [Is it possible to still have all the Essentials features without overriding vanilla (r/admincraft)](https://www.reddit.com/r/admincraft/comments/e2xayt/is_it_possible_to_still_have_all_the_essentials/)
10. [Vanilla commands don't work after getting Essentials plugin (SpigotMC)](https://www.spigotmc.org/threads/vanilla-commands-dont-work-after-getting-essentials-plugin.435463/)
11. [EssentialsX overriding default commands (SpigotMC)](https://www.spigotmc.org/threads/essentialsx-overriding-default-commands.202111/)
12. [EssentialsX overriding other plugins' commands (SpigotMC)](https://www.spigotmc.org/threads/essentialsx-overriding-other-plugins-commands.268951/)
13. [Vanilla commands in Spigot 1.14 (SpigotMC)](https://www.spigotmc.org/threads/vanilla-commands-in-spigot-1-14.370891/)

## Credits
Developed by DerexXD
