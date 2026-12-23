package com.titammods.misc.metalworks;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import javax.annotation.Nullable;

public class MetalworksNbt {

    private static final String PREFIX = MetalworksMigration.OLD + ":";
    private static final String LEGACY_COMPONENT = PREFIX + "fluid_stack";
    private static final String TANK_ID = "hephaestus:smeltery_tank";
    private static final int MAX_MELTING_ITEMS = 4096;
    private static final int MAX_DEPTH = 32;

    private MetalworksNbt() {}

    public static boolean isMetalworks(CompoundTag blockEntity) {
        return blockEntity.getString("id").startsWith(PREFIX);
    }

    @Nullable
    public static CompoundTag translate(CompoundTag old, boolean basin) {
        String type = old.getString("id").substring(PREFIX.length());
        return switch (type) {
            case "foundry_tank" -> tank(old);
            case "casting" -> basin ? basin(old) : table(old);
            case "foundry_controller" -> controller(old);
            case "foundry_drain" -> idOnly("hephaestus:seared_drain");
            case "foundry_tap" -> idOnly("hephaestus:faucet");
            default -> null;
        };
    }

    public static void replaceContents(CompoundTag target, CompoundTag translated) {
        for (String key : target.getAllKeys().toArray(new String[0])) {
            if (!key.equals("x") && !key.equals("y") && !key.equals("z") && !key.equals("keepPacked")) {
                target.remove(key);
            }
        }
        target.merge(translated);
    }

    public static void convertItems(Tag tag) {
        convertItems(tag, 0);
    }

    private static void convertItems(Tag tag, int depth) {
        if (depth > MAX_DEPTH) return;
        if (tag instanceof CompoundTag compound) {
            if (compound.contains("components", Tag.TAG_COMPOUND)) {
                CompoundTag components = compound.getCompound("components");
                if (components.contains(LEGACY_COMPONENT, Tag.TAG_COMPOUND)) {
                    CompoundTag fluid = components.getCompound(LEGACY_COMPONENT).getCompound("fluid");
                    components.remove(LEGACY_COMPONENT);
                    if (!fluid.isEmpty()) components.put("minecraft:block_entity_data", tankData(fluid.copy()));
                }
            }
            for (String key : compound.getAllKeys()) convertItems(compound.get(key), depth + 1);
        } else if (tag instanceof ListTag list) {
            for (Tag element : list) convertItems(element, depth + 1);
        }
    }

    public static CompoundTag tankData(CompoundTag fluid) {
        CompoundTag data = idOnly(TANK_ID);
        CompoundTag tank = new CompoundTag();
        tank.put("Fluid", fluid);
        data.put("tank", tank);
        return data;
    }

    private static CompoundTag tank(CompoundTag old) {
        CompoundTag tag = idOnly(TANK_ID);
        tag.put("tank", old.getCompound("fluid").copy());
        return tag;
    }

    private static CompoundTag table(CompoundTag old) {
        CompoundTag tag = idOnly("hephaestus:table");
        ListTag items = new ListTag();
        CompoundTag mold = firstItem(old, "cast");
        CompoundTag output = firstItem(old, "inv");
        if (!mold.isEmpty()) {
            mold.putInt("Slot", 0);
            items.add(mold);
        }
        if (!output.isEmpty()) {
            output.putInt("Slot", 1);
            items.add(output);
        }
        CompoundTag inventory = new CompoundTag();
        inventory.put("Items", items);
        inventory.putInt("Size", 2);
        tag.put("inventory", inventory);
        tag.put("tank", old.getCompound("fluid").copy());
        tag.putInt("fillTarget", old.getInt("maxAmount"));
        return tag;
    }

    private static CompoundTag basin(CompoundTag old) {
        CompoundTag tag = idOnly("hephaestus:basin");
        tag.put("slot0", firstItem(old, "inv"));
        tag.put("cast", firstItem(old, "cast"));
        tag.put("tank", old.getCompound("fluid").copy());
        tag.putInt("fillTarget", old.getInt("maxAmount"));
        return tag;
    }

    private static CompoundTag controller(CompoundTag old) {
        CompoundTag tag = idOnly("hephaestus:smeltery_controller");

        ListTag fluids = new ListTag();
        for (Tag element : old.getList("fluid", Tag.TAG_COMPOUND)) {
            CompoundTag stack = (CompoundTag) element;
            if (!stack.contains("id") || stack.getInt("amount") <= 0) continue;
            CompoundTag entry = new CompoundTag();
            entry.putString("FluidName", stack.getString("id"));
            entry.putInt("Amount", stack.getInt("amount"));
            entry.put("Stack", stack.copy());
            fluids.add(entry);
        }
        CompoundTag fluidTank = new CompoundTag();
        fluidTank.put("Fluids", fluids);
        tag.put("FluidTank", fluidTank);

        ListTag items = new ListTag();
        int slot = 0;
        for (Tag element : old.getCompound("inv").getList("Items", Tag.TAG_COMPOUND)) {
            CompoundTag stack = (CompoundTag) element;
            int count = stack.contains("count") ? stack.getInt("count") : 1;
            for (int i = 0; i < count && slot < MAX_MELTING_ITEMS; i++) {
                CompoundTag single = stack.copy();
                single.putInt("count", 1);
                single.putInt("Slot", slot++);
                items.add(single);
            }
        }
        CompoundTag inventory = new CompoundTag();
        inventory.put("Items", items);
        inventory.putInt("Size", Math.max(1, slot));
        tag.put("Inventory", inventory);
        return tag;
    }

    private static CompoundTag firstItem(CompoundTag old, String handlerKey) {
        for (Tag element : old.getCompound(handlerKey).getList("Items", Tag.TAG_COMPOUND)) {
            CompoundTag stack = ((CompoundTag) element).copy();
            if (stack.getInt("Slot") == 0) {
                stack.remove("Slot");
                return stack;
            }
        }
        return new CompoundTag();
    }

    private static CompoundTag idOnly(String id) {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", id);
        return tag;
    }
}
