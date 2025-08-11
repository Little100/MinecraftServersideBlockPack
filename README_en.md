# MapArtLibrary

[中文版 (Chinese Version)](README.md)

## Introduction

A utility library for creating map art and managing custom model data in Spigot/Paper plugins.

### Features

- **MapArtUtil**: A tool for creating complex blocks composed of item frames with maps, giving the appearance of a single, detailed block.
- **CustomModelDataUtil**: A compatibility layer for handling `CustomModelData` across different Minecraft versions, supporting both the legacy integer-based system and the new string-based identifiers introduced in 1.21.4.

### Known Issues

 - Don't know why players can place blocks directly on entity positions and cause the entity to be stuck or be placed inside the block, which may cause some weird issues or false alarms.

### How to Use

#### MapArtUtil

1.  **Initialize `MapArtUtil` in your plugin:**

    ```java
    // In your plugin's onEnable method
    MapArtUtil mapArtUtil = new MapArtUtil(this, message -> {
        if (getConfig().getBoolean("debug")) {
            getLogger().info("[MapArtDebug] " + message);
        }
    });
    ```

2.  **Create a map art block:**

    ```java
    // Get your map items
    Map<BlockFace, ItemStack> maps = new HashMap<>();
    maps.put(BlockFace.UP, yourUpMapItem);
    maps.put(BlockFace.DOWN, yourDownMapItem);
    // ... add maps for other faces

    // Place the map art block at a specific location
    mapArtUtil.placeArtBlock(location, maps, Material.DIAMOND_BLOCK);
    ```

#### CustomModelDataUtil

`CustomModelDataUtil` is a static utility class, so you can call its methods directly.

1.  **Register model mappings (recommended in `onEnable`):**

    ```java
    CustomModelDataUtil.registerMapping("my_awesome_sword", 10001);
    ```

2.  **Set CustomModelData for an item:**

    ```java
    ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
    CustomModelDataUtil.setCustomModelData(sword, "my_awesome_sword");
    ```

3.  **Get CustomModelData from an item:**

    ```java
    int modelData = CustomModelDataUtil.getCustomModelDataInt(item);
    String modelId = CustomModelDataUtil.getCustomModelDataString(item);