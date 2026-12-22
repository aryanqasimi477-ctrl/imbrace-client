# IMBRACE CLIENT

Fabric client mod for Minecraft 1.21.11 with a glass-style ClickGUI.

## Build

Requirements: **JDK 21**, internet access for Gradle/Loom to download Minecraft + mappings.

1. Open https://fabricmc.net/develop , pick **Minecraft 1.21.11**, and copy the current
   `yarn_mappings`, `loader_version` and `fabric_version` into `gradle.properties`
   (the values in the repo are best guesses and must be confirmed).
2. Create the Gradle wrapper once (any Gradle 8.14+/9.x install):  `gradle wrapper`
   (or copy `gradlew`, `gradlew.bat`, `gradle/wrapper/` from the Fabric example mod template).
3. `./gradlew build`  ->  `build/libs/imbrace-client-0.1.0.jar`
4. Dev run:  `./gradlew runClient`
5. Install: drop the jar into `.minecraft/mods` together with Fabric API and Fabric Loader 0.19.5+.

## Build without installing anything (GitHub Actions)

Push this folder to a GitHub repository. The workflow in `.github/workflows/build.yml` builds the mod and attaches
`imbrace-client-jar` to the run (Actions tab > latest run > Artifacts). Unzip it and put the jar in `mods`.
Fix the three version values in `gradle.properties` first.

## Use

* **Right Shift** opens the ClickGUI (rebind in Visuals > Interface > Open key).
* **Left click** a module: toggle. **Right click**: open its settings panel (Esc or right-click again closes it).
* Typing anywhere in the window searches modules. Mouse wheel scrolls the grid / panel.
* Settings panel controls: switch, slider (click/drag), segmented or `< >` mode picker, HSVA colour picker,
  keybind capture (click, press key; Backspace/Delete or right-click clears), text field.
* Config is saved to `.minecraft/config/imbrace.json`.

## Adding a module

```java
public final class MyModule extends Module {
    private final NumberSetting speed = add(new NumberSetting("Speed", "How fast", 1.0, 0.1, 5.0, 0.1));
    public MyModule() { super("MyModule", "Does a thing", Category.MOVEMENT); }
    @Override public void onTick(MinecraftClient mc) { /* runs every client tick while enabled */ }
}
```
Then add `register(new MyModule());` in `ModuleManager.registerAll()`. Settings UI, keybind, notifications and
config persistence come for free. New setting types: subclass `Setting<T>` and add one branch in
`SettingsPanel.control(...)`.

## Layout

```
dev.imbrace
  ImbraceClient          entrypoint, open-key polling, HUD registration
  core/                  Module, Category, ModuleManager, Config (JSON), Notifications
  setting/               Setting<T> + Boolean/Number/Mode/Color/Keybind/String
  gui/                   ClickGuiScreen, SettingsPanel, Ui (hit/anim), Widgets, Draw (rounded rects/text), Theme, Sounds
  modules/               Interface, Overlay, Sprint, Fullbright, AutoRespawn
```

## Status / known gaps

Implemented: window, sidebar, search, 2-column module grid with accent-filled enabled tiles, animated switches,
slide-in settings panel, all setting controls, open/close fade, scrolling, config save/load, HUD overlay + toasts.

Not yet implemented relative to the reference GUI: custom TTF font (uses the default Minecraft font), SDF/shader
rounded rects with rim light, aurora/goo backdrop, icon set, favorites tab, HUD editor, ripple / contour-sweep effects.
All 2D drawing is isolated in `gui/Draw.java` so these can be added without touching layout code.
