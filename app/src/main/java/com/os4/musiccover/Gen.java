// SPDX-License-Identifier: AGPL-3.0-only
// Copyright (C) 2026 zyl6932 (HyperMusicCover, https://github.com/zyl6932/HyperMusicCover)
// Modifications Copyright (C) 2026 Lewewe (HyperMusicCover-Enhanced, https://github.com/Lewewe/HyperMusicCover-Enhanced)
// Modifications Copyright (C) 2026 Leaf
package com.os4.musiccover;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.Sensor;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.hardware.display.DisplayManager;
import android.hardware.camera2.CameraManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Process;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Resource factory for the active-intelligence features. The reference build wraps every
 * handle in a hot-reload ledger; this build has no hot reload, so each handle is created and
 * left with the process.
 */
public final class Gen {

    private Gen() {
    }

    public static boolean live() {
        return true;
    }

    public static void markInstallScope() {
    }

    public static Handler handler() {
        return new Handler(Looper.getMainLooper());
    }

    public static Handler watchHandler(Handler h) {
        return h;
    }

    public static boolean post(Runnable r) {
        return handler().post(r);
    }

    public static boolean postDelayed(Runnable r, long delayMs) {
        return handler().postDelayed(r, delayMs);
    }

    public static void removeCallbacks(Runnable r) {
        handler().removeCallbacks(r);
    }

    public static HandlerThread handlerThread(String name) {
        HandlerThread t = new HandlerThread(name, Process.THREAD_PRIORITY_DEFAULT);
        t.start();
        return t;
    }

    public static ExecutorService executor(String name, int priority, boolean daemon) {
        return Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, name);
            t.setDaemon(daemon);
            t.setPriority(priority);
            return t;
        });
    }

    public static Thread thread(String name, Runnable r) {
        Thread t = new Thread(r, name);
        t.start();
        return t;
    }

    public static void receiver(Context c, BroadcastReceiver r, IntentFilter f) {
        c.registerReceiver(r, f);
    }

    public static void receiver(Context c, BroadcastReceiver r, IntentFilter f, int flags) {
        c.registerReceiver(r, f, flags);
    }

    public static void receiver(Context c, BroadcastReceiver r, IntentFilter f, String permission,
                                Handler handler, int flags) {
        c.registerReceiver(r, f, permission, handler, flags);
    }

    public static Intent stickyReceiver(Context c, IntentFilter f) {
        return c.registerReceiver(null, f);
    }

    public static void cameraCallback(CameraManager m, CameraManager.AvailabilityCallback cb,
                                      Handler h) {
        m.registerAvailabilityCallback(cb, h);
    }

    public static void uncameraCallback(CameraManager m, CameraManager.AvailabilityCallback cb) {
        m.unregisterAvailabilityCallback(cb);
    }

    public static boolean sensorListener(SensorManager sm, SensorEventListener l, Sensor s,
                                         int rate, Handler h) {
        return sm.registerListener(l, s, rate, h);
    }

    public static void unsensorListener(SensorManager sm, SensorEventListener l) {
        sm.unregisterListener(l);
    }

    public static void preDraw(View v, ViewTreeObserver.OnPreDrawListener l) {
        v.getViewTreeObserver().addOnPreDrawListener(l);
    }

    public static void preDraw(ViewTreeObserver vto, ViewTreeObserver.OnPreDrawListener l) {
        vto.addOnPreDrawListener(l);
    }

    public static void unpreDraw(View v, ViewTreeObserver.OnPreDrawListener l) {
        v.getViewTreeObserver().removeOnPreDrawListener(l);
    }

    public static void unpreDraw(ViewTreeObserver vto, ViewTreeObserver.OnPreDrawListener l) {
        vto.removeOnPreDrawListener(l);
    }

    public static void displayListener(DisplayManager dm, DisplayManager.DisplayListener l,
                                       Handler h) {
        dm.registerDisplayListener(l, h);
    }

    public static void ownView(ViewGroup parent, View child) {
        // No hot-reload ledger: the slot lives with its parent.
    }
}
