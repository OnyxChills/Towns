# Towns
Repository for the [Towns game][]

This game was originally developed over a decade ago. For a while, it built a small but active community. Today, that community is much smaller, but the project still lives on in different ways.

Over the years, several people have reached out asking for access to the source code to understand how it works, modify it, or create their own versions. Until now, I had always chosen to keep it private.

I think it’s time to change that.

This repository is the result of that decision.


# Repository Contents

- Full source code of the game
- Basic game data (.ini files, .xml files)


# Play and Build

You need your own copy of Towns: the art and sound are not in this repository. On the first start, the launcher copies them from your Steam install into the build's game folder.

With any JDK 21 installed:

- `./gradlew run` starts the game
- `./gradlew windowsZip` (on Windows) builds `build/Towns-windows.zip`, which includes Java and runs with `Towns.bat`

Elsewhere, `windowsZip` needs an unpacked Windows JDK of the same version: `-PwindowsJdk=<folder>`.

If Steam is not in its usual place, add `-Dtowns.steamFolder=<folder>`. Add `-Dtowns.debug=true` for the developer overlay and test commands. Saves are kept in `Towns Revived` in your home folder, apart from those of the Steam version.

The interface and map grow with the screen. To pick a size yourself, use Options > Graphics > Interface size. Ctrl + mouse wheel, Page Up and Page Down zoom the map.


# Art

On the first start, the launcher also makes a version of the original art with twice the detail, for large screens. This happens on your computer, takes a few minutes and is kept in `Towns Revived/sharper-art` in your home folder, where newer versions of the game find it too. Delete that folder to have it made again. The network that does this is [Real-ESRGAN][]'s `realesr-animevideov3`, with its output halved to twice the original size (BSD 3-Clause, see `src/data/upscaler`).

To replace a picture with your own, copy it from `Towns Revived/original-art` to `Towns Revived/my-art`, edit the copy and restart the game. The names are those in `graphics.ini`.


# Code License

The source code is released under the [GNU GPL v3 license][LICENSE].

In simple terms:

- You can use, study, and modify the code
- You can redistribute it
- If you distribute a modified version, you must also release it under GPL and make the source code available

See the [LICENSE][] file for the full text.


# Original Assets License Notice

The original game assets (including graphics, audio, and other media) used by this project are not covered by the same license as the source code.

These assets remain the property of their respective authors and may be subject to separate usage and distribution restrictions. Therefore:

- They must NOT be included in public forks of this repository. That includes the sharper versions the launcher makes
- They must NOT be redistributed under the GPL or any other license without permission from their original authors

This repository only contains code and/or assets that are safe and legal to redistribute under its license.


# Contributions & Forks

You are welcome to fork the project, experiment, or create your own versions.

I don’t guarantee reviewing pull requests or maintaining the project, but I’d genuinely enjoy seeing what comes out of it.


# Community
If you build something interesting, feel free to share it on the Discord server.

It's also the place to discuss ideas, mods, and the future of Towns with other contributors.

[[Discord invite link](https://discord.gg/wAW28PkrwF)]



Thanks to everyone who has been part of this project.

[Towns game]: https://store.steampowered.com/app/221020/Towns/
[Real-ESRGAN]: https://github.com/xinntao/Real-ESRGAN
[LICENSE]: ./LICENSE
