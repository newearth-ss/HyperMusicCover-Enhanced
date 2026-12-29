// SPDX-License-Identifier: AGPL-3.0-only
// Modifications Copyright (C) 2026 Leaf
package com.os4.musiccover;

import android.graphics.RectF;
import android.view.View;

/**
 * Clock view accessors used by the active-intelligence lock-screen pages. The reference build
 * had a dedicated clock package; here the same views are found by {@link Main}.
 */
public final class ClockViews {

    private ClockViews() {
    }

    public static View visibleDate() {
        return Main.visibleDate();
    }

    public static RectF glyphBox(boolean ink) {
        return Main.glyphBox(ink);
    }
}
