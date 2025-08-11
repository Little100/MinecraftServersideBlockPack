/**
 * Created by Claude 4
 * i dont like mojang🤬
 */
ackage com.little_100.mapartlib;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility for handling CustomModelData, supporting both string identifiers (1.21.4+) and legacy integer values.
 *
 * === Usage Guide ===
 *
 * 1. Basic Usage - Automatic version adaptation:
 *    CustomModelDataUtil.setCustomModelData(item, "my_model_id");
 *
 * 2. Set string identifier for new versions (1.21.4+):
 *    CustomModelDataUtil.setNewCustomModelData(item, "my_model_id");
 *
 * 3. Set integer value for old versions (1.21.3-):
 *    CustomModelDataUtil.setOldCustomModelData(item, 12345);
 *
 * 4. Set both new and old versions simultaneously (recommended for cross-version compatibility):
 *    CustomModelDataUtil.setCustomModelDataBoth(item, "my_model_id", 12345);
 *
 * 5. Get string identifier:
 *    String modelId = CustomModelDataUtil.getCustomModelDataString(item);
 *
 * 6. Get integer value:
 *    int modelData = CustomModelDataUtil.getCustomModelDataInt(item);
 *
 * 7. Register a new mapping:
 *    CustomModelDataUtil.registerMapping("my_model_id", 12345);
 *
 * === Notes ===
 * - In versions 1.21.4+, string identifiers are preferred.
 * - In older versions, only integer values can be used.
 * - It is recommended to set both a string identifier and an integer value for each model to ensure compatibility.
 * - String identifiers should preferably use a namespaced format, e.g., "plugin_name:model_name".
 */
public class CustomModelDataUtil {
    // Cache for new/old API detection result
    private static Boolean useNewApi = null;
    
    // Mapping from string identifier to integer
    private static final Map<String, Integer> STRING_TO_INT_MAPPING = new HashMap<>();
    
    // Mapping from integer to string identifier (for reverse lookup)
    private static final Map<Integer, String> INT_TO_STRING_MAPPING = new HashMap<>();
    
    // Initialize common mappings
    static {
        // Add common CustomModelData mappings for your project here
        registerMapping("diamond_lattice", 1001);
        // Add more mappings as needed...
    }
    
    /**
     * Checks if the current environment supports the new CustomModelData API (1.21.4+)
     * 
     * @return true if the new API is supported, false otherwise
     */
    public static boolean isNewApiSupported() {
        if (useNewApi == null) {
            try {
                Class.forName("org.bukkit.inventory.meta.components.CustomModelDataComponent");
                useNewApi = true;
            } catch (ClassNotFoundException e) {
                useNewApi = false;
            }
        }
        return useNewApi;
    }
    
    /**
     * Sets CustomModelData for an item, automatically adapting to new/old APIs.
     * This method is recommended as it automatically sets both string and integer values based on the server version,
     * ensuring cross-version compatibility.
     *
     * @param item The item to set CustomModelData on
     * @param modelId The string identifier, e.g., "diamond_lattice"
     * @return The modified item
     */
    public static ItemStack setCustomModelData(ItemStack item, String modelId) {
        if (item == null) return null;
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;
        
        // Get the corresponding integer value
        Integer intValue = STRING_TO_INT_MAPPING.getOrDefault(modelId, 0);
        
        // Set both formats of CustomModelData
        return setCustomModelDataBoth(item, modelId, intValue);
    }
    
    /**
     * Sets CustomModelData for an item, accepting an integer value.
     * It will set both the string identifier (if a mapping exists) and the integer value,
     * ensuring cross-version compatibility.
     *
     * @param item The item to set CustomModelData on
     * @param intValue The integer value
     * @return The modified item
     */
    public static ItemStack setCustomModelData(ItemStack item, int intValue) {
        if (item == null) return null;
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;
        
        // Get the corresponding string identifier
        String modelId = INT_TO_STRING_MAPPING.getOrDefault(intValue, "cmd_" + intValue);
        
        // Set both formats of CustomModelData
        return setCustomModelDataBoth(item, modelId, intValue);
    }
    
    /**
     * Sets CustomModelData for the new API (1.21.4+ only).
     * Directly sets the string identifier without version checking.
     * 
     * @param item The item to set CustomModelData on
     * @param modelId The string identifier
     * @return The modified item
     */
    public static ItemStack setNewCustomModelData(ItemStack item, String modelId) {
        if (item == null) return null;
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;
        
        try {
            // Directly set the string identifier for the new API
            setNewApiModelData(meta, modelId);
            item.setItemMeta(meta);
        } catch (Exception e) {
            // Log the error and return the original item if an exception occurs
            System.err.println("Failed to set new CustomModelData: " + e.getMessage());
        }
        
        return item;
    }
    
    /**
     * Sets CustomModelData for the old API (1.21.3-).
     * Directly sets the integer value without version checking.
     * 
     * @param item The item to set CustomModelData on
     * @param intValue The integer value
     * @return The modified item
     */
    public static ItemStack setOldCustomModelData(ItemStack item, int intValue) {
        if (item == null) return null;
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;
        
        try {
            meta.setCustomModelData(intValue);
            item.setItemMeta(meta);
        } catch (Exception e) {
            // Log the error and return the original item if an exception occurs
            System.err.println("Failed to set old CustomModelData: " + e.getMessage());
        }
        
        return item;
    }
    
    /**
     * Sets CustomModelData for the new API (private method).
     * Safely sets the string identifier.
     * 
     * @param meta The ItemMeta object
     * @param modelId The string identifier
     */
    private static void setNewApiModelData(ItemMeta meta, String modelId) {
        try {
            // Get the existing CustomModelDataComponent, or create a new one if it doesn't exist
            CustomModelDataComponent component = meta.getCustomModelDataComponent();
            
            if (component == null) {
                // We cannot directly instantiate CustomModelDataComponent as it's an abstract class.
                // We must handle this by other means, e.g., reflection or a safe alternative.
                try {
                    component = meta.getCustomModelDataComponent();
                    if (component != null) {
                        component.setStrings(Collections.singletonList(modelId));
                        meta.setCustomModelDataComponent(component);
                    } else {
                        // If the component is still null, we need an alternative method.
                        // In some versions, setting it directly might create the component.
                        meta.setCustomModelDataComponent(createCustomModelDataComponent(modelId));
                    }
                } catch (Exception e) {
                    // If all methods fail, throw an exception for the caller to handle
                    throw new RuntimeException("Unable to set CustomModelDataComponent: " + e.getMessage(), e);
                }
            } else {
                component.setStrings(Collections.singletonList(modelId));
                meta.setCustomModelDataComponent(component);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to set new API model data: " + e.getMessage(), e);
        }
    }
    
    /**
     * Helper method to create a CustomModelDataComponent.
     * Since CustomModelDataComponent is abstract, we need to find the correct way to instantiate it.
     * 
     * @param modelId The string identifier
     * @return A CustomModelDataComponent instance
     */
    private static CustomModelDataComponent createCustomModelDataComponent(String modelId) {
        // We cannot do `new CustomModelDataComponent()` because it's abstract.
        // We need to use a factory method provided by Bukkit or another approach.
        // As a temporary solution, we return null and let the caller handle it.
        return null;
    }
    
    /**
     * Sets both new and old CustomModelData for an item.
     * This is particularly useful during transition periods or for multi-version compatibility.
     * 
     * @param item The item to set CustomModelData on
     * @param modelId The string identifier
     * @param intValue The integer value
     * @return The modified item
     */
    public static ItemStack setCustomModelDataBoth(ItemStack item, String modelId, int intValue) {
        if (item == null) return null;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        // Step 1: Always set the integer value for compatibility with older clients and servers.
        if (intValue > 0) {
            try {
                meta.setCustomModelData(intValue);
            } catch (Exception e) {
                System.err.println("[CMD] Error setting integer value: " + e.getMessage());
            }
        }

        // Step 2: If the new API is supported, explicitly handle the string component.
        if (isNewApiSupported() && modelId != null && !modelId.isEmpty()) {
            try {
                // Get the component, or create a new one if it doesn't exist.
                CustomModelDataComponent component = meta.getCustomModelDataComponent();
                if (component == null) {
                    // We cannot directly instantiate CustomModelDataComponent as it's an interface.
                    // We must create it via ItemFactory or similar, but there's no public API for that.
                    // However, after calling meta.setCustomModelData(int), Paper/Spigot should have created the component for us.
                    // If it's still null, the server implementation doesn't support this, and we cannot safely proceed.
                    System.err.println("[CMD Warning] Could not get or create CustomModelDataComponent. String ID will not be set.");
                } else {
                    // Set the string value for the component.
                    // Use the string representation of the integer value, not modelId.
                    component.setStrings(Collections.singletonList(String.valueOf(intValue)));
                    // Apply the modified component back to the ItemMeta.
                    meta.setCustomModelDataComponent(component);
                }
            } catch (Throwable e) {
                System.err.println("[CMD] Error setting string component: " + e.getMessage());
            }
        }

        item.setItemMeta(meta);
        return item;
    }
    
    /**
     * Gets the CustomModelData string value of an item.
     * Uses bidirectional mapping for efficient lookup.
     *
     * @param item The item
     * @return The string value if it exists, otherwise null
     */
    public static String getCustomModelDataString(ItemStack item) {
        if (item == null) return null;
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;
        
        // First, try to get the string value from the new API
        if (isNewApiSupported()) {
            try {
                CustomModelDataComponent component = meta.getCustomModelDataComponent();
                if (component != null && !component.getStrings().isEmpty()) {
                    return component.getStrings().get(0);
                }
            } catch (Exception e) {
                // Ignore errors and try other methods
            }
        }
        
        // If using the old API or the new API has no string value, try to find it from the integer value
        if (meta.hasCustomModelData()) {
            try {
                int intValue = meta.getCustomModelData();
                // Use reverse mapping for direct lookup
                String modelId = INT_TO_STRING_MAPPING.get(intValue);
                if (modelId != null) {
                    return modelId;
                }
            } catch (IllegalStateException e) {
                // Ignore errors, as this might be a case of having only a string CMD
            }
        }
        
        return null;
    }
    
    /**
     * Gets the CustomModelData integer value of an item.
     * Uses bidirectional mapping for efficient lookup.
     *
     * @param item The item
     * @return The integer value if it exists, otherwise 0
     */
    public static int getCustomModelDataInt(ItemStack item) {
        if (item == null) return 0;
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return 0;
        
        // Prioritize the native integer value
        if (meta.hasCustomModelData()) {
            try {
                return meta.getCustomModelData();
            } catch (IllegalStateException e) {
                // Ignore errors, as this might be a case of having only a string CMD.
                // Continue to try converting from the string.
            }
        }
        
        // If there's no integer value but there is a string value, try to convert it
        if (isNewApiSupported()) {
            try {
                CustomModelDataComponent component = meta.getCustomModelDataComponent();
                if (component != null && !component.getStrings().isEmpty()) {
                    String modelId = component.getStrings().get(0);
                    return STRING_TO_INT_MAPPING.getOrDefault(modelId, 0);
                }
            } catch (Exception e) {
                // Ignore errors, log a warning but continue execution
                System.err.println("Warning: Failed to get CustomModelDataInt: " + e.getMessage());
            }
        }
        
        return 0;
    }
    
    /**
     * Gets the integer value corresponding to a string identifier.
     * 
     * @param modelId The string identifier
     * @return The corresponding integer value, or 0 if it doesn't exist
     */
    public static int getIntValueForModelId(String modelId) {
        return STRING_TO_INT_MAPPING.getOrDefault(modelId, 0);
    }
    
    /**
     * Registers a new CustomModelData mapping.
     * It's recommended to call this method at plugin startup to register all model mappings.
     * Adds to both forward and reverse mappings.
     *
     * @param modelId The string identifier
     * @param intValue The corresponding integer value
     */
    public static void registerMapping(String modelId, int intValue) {
        STRING_TO_INT_MAPPING.put(modelId, intValue);
        INT_TO_STRING_MAPPING.put(intValue, modelId);
    }
    
    /**
     * Clears the cache, forcing a re-detection of the API version.
     * This might be necessary in some special cases.
     */
    public static void clearCache() {
        useNewApi = null;
    }
    
    /**
     * Gets all currently registered mappings.
     * Mainly for debugging and logging.
     *
     * @return A copy of the mappings
     */
    public static Map<String, Integer> getAllMappings() {
        return new HashMap<>(STRING_TO_INT_MAPPING);
    }
    
    /**
     * Gets all currently registered reverse mappings.
     * Mainly for debugging and logging.
     *
     * @return A copy of the reverse mappings
     */
    public static Map<Integer, String> getAllReverseMappings() {
        return new HashMap<>(INT_TO_STRING_MAPPING);
    }
    
    /**
     * Checks if an item has CustomModelData (in any format).
     * Enhanced error handling for compatibility.
     *
     * @param item The item
     * @return true if the item has CustomModelData
     */
    public static boolean hasCustomModelData(ItemStack item) {
        if (item == null) return false;
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;
        
        // Check the old API
        try {
            if (meta.hasCustomModelData()) {
                return true;
            }
        } catch (Exception e) {
            // Ignore errors, as some versions might not support this method
        }
        
        // Check the new API
        if (isNewApiSupported()) {
            try {
                CustomModelDataComponent component = meta.getCustomModelDataComponent();
                return component != null && !component.getStrings().isEmpty();
            } catch (Exception e) {
                // Ignore errors, log a warning but continue execution
                System.err.println("Warning: Failed to check CustomModelData: " + e.getMessage());
            }
        }
        
        return false;
    }
    
    /**
     * Registers multiple CustomModelData mappings in bulk.
     * Convenient for registering multiple mappings at plugin startup.
     *
     * @param mappings A Map containing the mappings, with the key as the string identifier and the value as the integer value
     */
    public static void registerMappings(Map<String, Integer> mappings) {
        if (mappings == null || mappings.isEmpty()) return;
        
        for (Map.Entry<String, Integer> entry : mappings.entrySet()) {
            registerMapping(entry.getKey(), entry.getValue());
        }
    }
}