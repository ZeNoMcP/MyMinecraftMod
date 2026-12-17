MIRACULOUS BREATHING - add-on for Nastia's Miracle Stones (Minecraft 1.20.1, Forge 47.x)

HOW TO GET THE .JAR (free, no installs)
1. Make a free account at github.com and click "New repository" (name it anything, set it to Private or Public).
2. On the new repo page click "uploading an existing file".
3. Unzip this folder, then drag EVERYTHING inside it into the upload box
   (src folder, build.gradle, settings.gradle, gradle.properties, README.txt ...). Click "Commit changes".
4. The hidden ".github" folder is often skipped by drag-and-drop. Check the repo: if you don't see
   .github/workflows/build.yml, click Add file > Create new file, type the name
   .github/workflows/build.yml  and paste the contents of build.yml.txt, then Commit.
5. Click the "Actions" tab. A run called "Build mod" starts by itself (takes 3-6 minutes).
6. When it has a green check, open it and download "miraculous-breath-jar" at the bottom.
   Unzip that - the .jar inside is your add-on.
7. If the run turns red, open it, copy the error text and send it to Claude.

INSTALL
Put the .jar in your Minecraft mods folder next to Nastia's Miracle Stones (1.20.1 Forge).
For multiplayer, the server and every player need the .jar.

HOW IT WORKS IN GAME
- Hold a miraculous weapon (main hand or off-hand) and press B (changeable in Controls) to toggle Breathing Mode.
- In Breathing Mode the weapon glows with a colored particle aura and its tooltip says "Breathing mode".
- Hold right click to breathe underwater. Your arm rises to your mouth while you hold it.
- While Breathing Mode is ON, right click is used only for breathing (the weapon's normal right-click
  powers are blocked). Press B again to go back to normal.

ADDING MORE WEAPONS
After the first launch a file config/miraculous_breath-common.toml appears.
Add the start of a weapon's item name to weaponPrefixes (for example "monkey_staff") and restart the game.
