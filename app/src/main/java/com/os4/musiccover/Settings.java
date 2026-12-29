// SPDX-License-Identifier: AGPL-3.0-only
// Copyright (C) 2026 zyl6932 (HyperMusicCover, https://github.com/zyl6932/HyperMusicCover)
// Modifications Copyright (C) 2026 Lewewe (HyperMusicCover-Enhanced, https://github.com/Lewewe/HyperMusicCover-Enhanced)
// Modifications Copyright (C) 2026 Leaf
package com.os4.musiccover;

import android.content.Context;

/**
 * The active-intelligence settings: 高德 transit (TRANSIT), 取餐码 (PICKUP / PICKUP_CARD)
 * and the clock spring response (SPRING). The values live in the module's probe state file;
 * the app-side copies only need the defaults and the user's last choice.
 */
public final class Settings {

    private Settings() {
    }

    public interface Bind {
        void bind(boolean on);
    }

    public static final class Bool {
        public interface Apply {
            boolean apply(Context c, boolean v);
        }

        private final SettingSpec spec;
        private final String op;
        private final String extra;
        private final boolean absentDefault;
        private Apply effect;
        private volatile boolean value;
        private String file;

        Bool(SettingSpec spec) {
            this.spec = spec;
            this.op = spec.key;
            this.extra = "on";
            this.absentDefault = spec.defBool;
            this.value = spec.defBool;
        }

        public Bool op(String op, String extra, Object absent) {
            return this;
        }

        public Bool absent(boolean v) {
            return this;
        }

        public Bool file(String name) {
            this.file = name;
            return this;
        }

        public boolean on() {
            return value;
        }

        public void set(boolean v) {
            value = v;
        }

        public Bool apply(Apply a) {
            this.effect = a;
            return this;
        }

        /** Runs the bound effect when there is one, otherwise records the new value. */
        public void apply(Context c, boolean v) {
            if (effect != null) {
                if (effect.apply(c, v)) {
                    value = v;
                }
            } else {
                value = v;
            }
        }
    }

    public static final class Real {
        private final SettingSpec spec;
        private volatile float value;

        Real(SettingSpec spec) {
            this.spec = spec;
            this.value = spec.defFloat;
        }

        public Real op(String op, String extra, Object absent) {
            return this;
        }

        public Real absent(float v) {
            return this;
        }

        public Real file(String name) {
            return this;
        }

        public float get() {
            return value;
        }

        public void set(float v) {
            value = Math.max(spec.min, Math.min(spec.max, v));
        }
    }

    public static final Bool TRANSIT =
            new Bool(SettingSpec.TRANSIT).op("transitcfg", "on", null).absent(true).file("transit");

    public static final Bool PICKUP =
            new Bool(SettingSpec.PICKUP).op("pickup", "on", null).absent(true).file("pickup");

    public static final Bool PICKUP_CARD =
            new Bool(SettingSpec.PICKUP_CARD).op("pickup", "card", null).absent(true).file("card");

    public static final Real SPRING =
            new Real(SettingSpec.SPRING).op("clockspring", "v", null);
}
