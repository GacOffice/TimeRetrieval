package com.gachipack.time_retrieval.registry;

import com.gachipack.time_retrieval.TimeRetrival;
import com.gachipack.time_retrieval.menu.TimeVaultMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, TimeRetrival.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<TimeVaultMenu>> TIME_VAULT =
            MENUS.register("time_vault", () -> IMenuTypeExtension.create(TimeVaultMenu::createClient));

    private ModMenus() {
    }
}
