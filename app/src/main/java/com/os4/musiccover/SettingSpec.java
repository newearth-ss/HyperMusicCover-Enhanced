// SPDX-License-Identifier: AGPL-3.0-only
// Copyright (C) 2026 zyl6932 (HyperMusicCover, https://github.com/zyl6932/HyperMusicCover)
// Modifications Copyright (C) 2026 Lewewe (HyperMusicCover-Enhanced, https://github.com/Lewewe/HyperMusicCover-Enhanced)
// Modifications Copyright (C) 2026 Leaf
package com.os4.musiccover;

/**
 * Settings the active-intelligence feature reads. Each entry is a simple typed value with an
 * optional broadcast op; the app and the module processes share the same in-memory defaults and
 * the module keeps them in the probe state file.
 */
public final class SettingSpec {

    public enum Kind { BOOL, FLOAT, INT, STRING }

    public final String key;
    public final Kind kind;
    public final boolean defBool;
    public final float defFloat;
    public final int defInt;
    public final String defString;
    public final float min;
    public final float max;

    private SettingSpec(String key, Kind kind, boolean defBool, float defFloat, int defInt,
                        String defString, float min, float max) {
        this.key = key;
        this.kind = kind;
        this.defBool = defBool;
        this.defFloat = defFloat;
        this.defInt = defInt;
        this.defString = defString;
        this.min = min;
        this.max = max;
    }

    public static SettingSpec bool(String key, boolean def) {
        return new SettingSpec(key, Kind.BOOL, def, 0f, 0, "", 0f, 0f);
    }

    public static SettingSpec real(String key, float def, float min, float max) {
        return new SettingSpec(key, Kind.FLOAT, false, def, 0, "", min, max);
    }

    public static SettingSpec integer(String key, int def, int min, int max) {
        return new SettingSpec(key, Kind.INT, false, 0f, def, "", min, max);
    }

    public static SettingSpec string(String key, String def) {
        return new SettingSpec(key, Kind.STRING, false, 0f, 0, def, 0f, 0f);
    }

    public static final SettingSpec SPRING = real("spring", 0.38f, 0.18f, 0.60f);
    public static final SettingSpec TRANSIT = bool("transit", true);
    public static final SettingSpec PICKUP = bool("pickup", true);
    public static final SettingSpec PICKUP_CARD = bool("pickupcard", true);
}
