// SPDX-License-Identifier: AGPL-3.0-only
// Copyright (C) 2026 Lewewe (HyperMusicCover-Enhanced, https://github.com/Lewewe/HyperMusicCover-Enhanced)
package com.os4.musiccover

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.os4.musiccover.ui.component.GlassPanel
import com.os4.musiccover.ui.component.GlassTextButton
import com.os4.musiccover.ui.screen.features.TransitDemo
import com.os4.musiccover.ui.theme.AppTheme
import com.os4.musiccover.ui.util.LocalPopupBackdrop
import com.os4.musiccover.ui.util.PageScaffold
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.theme.MiuixTheme

class TransitActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        val language = LocaleHelper.getSavedLanguage(newBase)
        super.attachBaseContext(LocaleHelper.wrapContext(newBase, language))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val settings = AppSettings.load(this)
        val themeMode = try {
            ColorSchemeMode.valueOf(settings.themeMode)
        } catch (_: Exception) {
            ColorSchemeMode.System
        }
        setContent {
            AppTheme(themeMode = themeMode) {
                TransitPageView(
                    blur = settings.isBlurEnabled,
                    refreshKey = resumes,
                    onBack = { finish() },
                )
            }
        }
    }

    private var resumes by mutableIntStateOf(0)
    private var resumedOnce = false

    override fun onResume() {
        super.onResume()
        if (resumedOnce) resumes++ else resumedOnce = true
    }
}

/**
 * 高德公交、地铁逐站卡片（AmapTransitIsland）与锁屏页（AmapTransitScene），
 * 以及取餐码上岛，合成一个应用内页面。
 */
@Composable
internal fun TransitPageView(blur: Boolean, refreshKey: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    var module by remember { mutableStateOf(ModuleBridge.lastAnswer() ?: ModuleBridge.State()) }
    var asked by remember { mutableStateOf(false) }
    // 取餐码云端名单那一行：正在同步，和上一次失败的原因（成功后清掉，日期会自己变）。
    var syncing by remember { mutableStateOf(false) }
    var cloudSaid by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    // 模块没接住设置时，页面变灰，直到它重新应答。
    val lost by ModuleBridge.lost.collectAsState()
    LaunchedEffect(lost) {
        if (lost > 0) {
            module = module.copy(alive = false)
            asked = false
        }
    }
    LaunchedEffect(refreshKey, lost) {
        module = ModuleBridge.queryAlive(context)
        asked = true
    }
    val enabled = module.alive

    PageScaffold(
        title = stringResource(R.string.features_transit_title),
        isBlurEnabled = blur,
        onBack = onBack,
    ) {
        item(key = "demo") {
            // 行程岛在画出来的手机上演示，放在开关之前。
            GlassPanel(Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                TransitDemo(Modifier.padding(top = 16.dp))
            }
        }
        item(key = "transit") {
            SmallTitle(text = stringResource(R.string.commute_title))
            GlassPanel(Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                SwitchPreference(
                    title = stringResource(R.string.transit_enabled),
                    summary = if (asked && !module.alive) {
                        stringResource(R.string.home_status_inactive_hint)
                    } else {
                        null
                    },
                    checked = enabled && module.transit,
                    enabled = enabled,
                    onCheckedChange = {
                        module = module.copy(transit = it)
                        ModuleBridge.setTransit(context, it)
                    },
                )
            }
        }
        item(key = "commute") {
            // 通勤属于行程岛：折叠在开关下面。
            if (enabled && module.transit) {
                CommuteSection(refreshKey)
            }
        }
        item(key = "pickup") {
            SmallTitle(text = stringResource(R.string.pickup_title))
            GlassPanel(Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                SwitchPreference(
                    title = stringResource(R.string.pickup_enabled),
                    summary = if (asked && !module.alive) {
                        stringResource(R.string.home_status_inactive_hint)
                    } else {
                        null
                    },
                    checked = enabled && module.pickup,
                    enabled = enabled,
                    onCheckedChange = {
                        module = module.copy(pickup = it)
                        ModuleBridge.setPickup(context, it)
                    },
                )
                if (enabled && module.pickup) {
                    BasicComponent(
                        title = stringResource(R.string.pickup_cloud_refresh),
                        summary = when {
                            syncing -> stringResource(R.string.pickup_cloud_syncing)
                            cloudSaid.isNotEmpty() -> cloudSaid
                            module.rulesDate.isNotEmpty() -> stringResource(
                                R.string.pickup_cloud_date, module.rulesDate, module.rulesCount,
                            )
                            else -> stringResource(R.string.pickup_cloud_never)
                        },
                        // 整行不可点：刷新这件事只有右边那个按钮能做，免得误触。
                        endActions = {
                            IconButton(
                                enabled = module.alive && !syncing,
                                onClick = {
                                    syncing = true
                                    scope.launch {
                                        val result = ModuleBridge.refreshPickupRules(context)
                                        syncing = false
                                        // 成功时模块的日期已经变了，重新问一次就显示出来；
                                        // 失败才留在副标题上。
                                        cloudSaid = if (result.ok) "" else result.said
                                        module = ModuleBridge.queryAlive(context)
                                    }
                                },
                            ) {
                                val refreshIcon = remember { MiuixIcons.Symbol.Refresh.toImageVector() }
                                Icon(
                                    imageVector = refreshIcon,
                                    contentDescription = stringResource(R.string.pickup_cloud_refresh),
                                    tint = if (module.alive && !syncing) {
                                        MiuixTheme.colorScheme.onBackground
                                    } else {
                                        MiuixTheme.colorScheme.disabledOnSecondaryVariant
                                    },
                                )
                            }
                        },
                    )
                }
            }
        }
    }
}

/**
 * 小爱建议学习的通勤路线（MetroCommute）：学不学、学到了什么、清除记录。
 * 数据在小爱建议进程中，直接问它。
 */
@Composable
private fun CommuteSection(refreshKey: Int) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf(ModuleBridge.Commute()) }
    var asked by remember { mutableStateOf(false) }
    // 这一行点一下就会删掉所有学到的记录，且不能撤销，所以先确认。
    var confirming by remember { mutableStateOf(false) }
    LaunchedEffect(refreshKey) {
        state = ModuleBridge.commute(context)
        asked = true
    }
    GlassPanel(Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
        SwitchPreference(
            title = stringResource(R.string.commute_learn),
            summary = if (asked && !state.reached) {
                stringResource(R.string.commute_unreached)
            } else {
                stringResource(R.string.commute_learn_summary)
            },
            checked = state.reached && state.learning,
            enabled = state.reached,
            onCheckedChange = { on ->
                state = state.copy(learning = on)
                scope.launch { state = ModuleBridge.commute(context, "learn", on) }
            },
        )
        for (r in state.routes) {
            val via = r.changes.joinToString("、")
            BasicComponent(
                title = r.start + " → " + r.end,
                summary = if (via.isEmpty()) {
                    stringResource(R.string.commute_route_direct, r.trips)
                } else {
                    stringResource(R.string.commute_route_via, via, r.trips)
                },
            )
        }
        if (state.reached && state.trips > 0) {
            BasicComponent(
                title = stringResource(R.string.commute_forget),
                summary = stringResource(R.string.commute_forget_summary, state.trips),
                onClick = { confirming = true },
            )
        }
    }
    GlassDialog(
        backdrop = LocalPopupBackdrop.current,
        show = confirming,
        title = stringResource(R.string.commute_forget_confirm),
        summary = stringResource(R.string.commute_forget_confirm_summary, state.trips),
        onDismissRequest = { confirming = false },
    ) {
        val dismiss = LocalDismissState.current
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            GlassTextButton(
                modifier = Modifier.weight(1f),
                text = stringResource(R.string.update_cancel),
                onClick = {
                    confirming = false
                    dismiss?.invoke()
                },
            )
            Spacer(Modifier.width(20.dp))
            GlassTextButton(
                modifier = Modifier.weight(1f),
                primary = true,
                text = stringResource(R.string.commute_forget_do),
                onClick = {
                    confirming = false
                    scope.launch { state = ModuleBridge.commute(context, "forget") }
                },
            )
        }
    }
}
