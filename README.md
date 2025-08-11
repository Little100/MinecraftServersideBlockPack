# MapArtLibrary

[English Version](README_en.md)

## 简介

一个用于在 Spigot/Paper 插件中创建地图画和管理自定义模型数据的实用工具库。

### 特性

- **MapArtUtil**: 一个用于创建由带地图的物品展示框组成的复杂方块的工具，使其看起来像一个单一的、精细的方块。
- **CustomModelDataUtil**: 一个用于处理不同 Minecraft 版本中 `CustomModelData` 的兼容层，同时支持旧版的整数系统和 1.21.4 中引入的新的字符串标识符。

### 已知问题

 - 不清楚为什么玩家是可以直接在实体位置放置方块从而卡住实体或者说是把自己放到方块内部，这可能会导致一些奇怪的问题或者是反作弊的误判。

### 如何使用

#### MapArtUtil

1.  **在你的插件中初始化 `MapArtUtil`:**

    ```java
    // 在你的插件的 onEnable 方法中
    MapArtUtil mapArtUtil = new MapArtUtil(this, message -> {
        if (getConfig().getBoolean("debug")) {
            getLogger().info("[MapArtDebug] " + message);
        }
    });
    ```

2.  **创建地图画方块:**

    ```java
    // 获取你的地图物品
    Map<BlockFace, ItemStack> maps = new HashMap<>();
    maps.put(BlockFace.UP, yourUpMapItem);
    maps.put(BlockFace.DOWN, yourDownMapItem);
    // ... 为其他面添加地图

    // 在指定位置放置地图画方块
    mapArtUtil.placeArtBlock(location, maps, Material.DIAMOND_BLOCK);
    ```

#### CustomModelDataUtil

`CustomModelDataUtil` 是一个静态工具类，所以你可以直接调用它的方法。

1.  **注册模型映射 (推荐在 `onEnable` 中):**

    ```java
    CustomModelDataUtil.registerMapping("my_awesome_sword", 10001);
    ```

2.  **为物品设置 CustomModelData:**

    ```java
    ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
    CustomModelDataUtil.setCustomModelData(sword, "my_awesome_sword");
    ```

3.  **获取物品的 CustomModelData:**

    ```java
    int modelData = CustomModelDataUtil.getCustomModelDataInt(item);
    String modelId = CustomModelDataUtil.getCustomModelDataString(item);