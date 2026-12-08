package com.syl.fachwerk.compat.create;

import net.neoforged.fml.ModList;

public final class CreateCompat {

    private CreateCompat() {}

    public static boolean isLoaded() {
        return ModList.get().isLoaded("create");
    }
}