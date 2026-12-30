package com.mychen.learnharness.ui.components

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.mychen.learnharness.ui.theme.LocalLearnColors
import com.mychen.learnharness.ui.theme.LearnIcons

/** 通知权限当前是否允许（Android 13+ 看 POST_NOTIFICATIONS；更低版本看系统通知总开关）。 */
internal fun notificationsPermissionGranted(context: Context): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    } else {
        NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

/** 是否可调度精确闹钟（Android 12+ 需要 SCHEDULE_EXACT_ALARM 特殊权限；更低版本恒为 true）。 */
internal fun canScheduleExactAlarms(context: Context): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        alarmManager?.canScheduleExactAlarms() ?: false
    } else {
        true
    }

internal fun openAppNotificationSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }.onFailure { openAppDetailsSettings(context) }
}

internal fun openExactAlarmSettings(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        openAppDetailsSettings(context)
        return
    }
    val intent = Intent(
        Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
        Uri.parse("package:${context.packageName}"),
    ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    runCatching { context.startActivity(intent) }.onFailure { openAppDetailsSettings(context) }
}

internal fun openAppDetailsSettings(context: Context) {
    runCatching {
        context.startActivity(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}"),
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}

/**
 * 系统通知权限 / 精确闹钟权限的状态与引导 + 测试通知（ReviewScreen 设置子页与 SettingsScreen 共用）。
 *
 * - 仅状态展示与跳转系统授权页；拒绝授权只影响系统通知，不影响应用内复习、日历、自评、导出；
 * - 从系统设置返回（ON_RESUME）或运行时授权成功时刷新状态并调用 [onReschedule] 重排提醒；
 * - 测试通知按钮：有权限时调用 [onTestNotification]；无权限时先请求/引导授权。
 */
@Composable
internal fun ReviewPermissionsSection(
    onTestNotification: (() -> Boolean)? = null,
    onReschedule: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val extended = LocalLearnColors.current
    var notificationsAllowed by remember { mutableStateOf(notificationsPermissionGranted(context)) }
    var exactAllowed by remember { mutableStateOf(canScheduleExactAlarms(context)) }
    var deniedOnce by remember { mutableStateOf(false) }
    var testResult by remember { mutableStateOf<String?>(null) }
    var testOk by remember { mutableStateOf(true) }
    var showHelp by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val nowAllowed = notificationsPermissionGranted(context)
        notificationsAllowed = nowAllowed
        exactAllowed = canScheduleExactAlarms(context)
        if (nowAllowed) {
            deniedOnce = false
            onReschedule()
        } else {
            deniedOnce = !granted || deniedOnce
        }
    }

    fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !deniedOnce) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            openAppNotificationSettings(context)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                // 从系统设置返回后刷新授权状态；新获得授权时重排提醒。
                val wasNotif = notificationsAllowed
                val wasExact = exactAllowed
                val nowNotif = notificationsPermissionGranted(context)
                val nowExact = canScheduleExactAlarms(context)
                notificationsAllowed = nowNotif
                exactAllowed = nowExact
                if (nowNotif) deniedOnce = false
                if ((!wasNotif && nowNotif) || (!wasExact && nowExact)) onReschedule()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(modifier = modifier.fillMaxWidth().testTag("review_permissions")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "系统通知与权限",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                modifier = Modifier.weight(1f),
            )
            LearnIconButton(
                icon = LearnIcons.Info,
                contentDescription = "说明",
                onClick = { showHelp = true },
                iconSize = 20.dp,
                buttonSize = 40.dp,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.testTag("review_perm_help"),
            )
        }
        Spacer(Modifier.height(10.dp))

        PermissionStatusCard(
            title = "通知权限",
            allowed = notificationsAllowed,
            allowedText = "已开启",
            deniedText = "未开启",
            actionLabel = when {
                notificationsAllowed -> "系统通知设置"
                deniedOnce -> "去系统设置"
                else -> "开启通知权限"
            },
            onAction = {
                if (notificationsAllowed) openAppNotificationSettings(context) else requestNotificationPermission()
            },
            tagPrefix = "review_perm_notifications",
        )
        if (!notificationsAllowed) {
            Spacer(Modifier.height(6.dp))
            InfoBanner(
                text = if (deniedOnce) {
                    "已拒绝通知权限：可点「去系统设置」开启；未开启时系统不会发送复习提醒，应用内复习不受影响。"
                } else {
                    "未开启通知权限：系统不会发送复习提醒（每日摘要与稍后提醒）；应用内复习功能仍可正常使用。"
                },
                icon = LearnIcons.Warning,
                containerColor = colors.tertiaryContainer,
                contentColor = colors.onTertiaryContainer,
                modifier = Modifier.testTag("review_perm_notifications_hint"),
            )
        }

        Spacer(Modifier.height(10.dp))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PermissionStatusCard(
                title = "精确闹钟",
                allowed = exactAllowed,
                allowedText = "已允许",
                deniedText = "未允许",
                actionLabel = if (exactAllowed) "查看系统设置" else "允许精确闹钟",
                onAction = { openExactAlarmSettings(context) },
                tagPrefix = "review_perm_exact",
            )
            if (!exactAllowed) {
                Spacer(Modifier.height(6.dp))
                InfoBanner(
                    text = "未允许精确闹钟时，系统提醒可能延迟（会改用非精确闹钟）；应用内复习与自评不受影响。",
                    icon = LearnIcons.Info,
                    modifier = Modifier.testTag("review_perm_exact_hint"),
                )
            }
        } else {
            Text(
                text = "精确闹钟：当前系统版本无需额外授权（Android 12 以下）。",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.testTag("review_perm_exact_noop"),
            )
        }

        if (onTestNotification != null) {
            Spacer(Modifier.height(12.dp))
            LearnOutlinedButton(
                onClick = {
                    if (!notificationsAllowed) {
                        testOk = false
                        testResult = "需要先开启通知权限，再发送测试通知。"
                        requestNotificationPermission()
                    } else {
                        val ok = runCatching { onTestNotification() }.getOrDefault(false)
                        testOk = ok
                        testResult = if (ok) {
                            "已发送测试通知（若系统未显示，请检查通知权限与免打扰设置）。"
                        } else {
                            "测试通知发送失败，请检查通知权限或系统设置。"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(46.dp).testTag("review_perm_test_notification"),
            ) {
                Text("发送测试通知")
            }
            testResult?.let { message ->
                Spacer(Modifier.height(6.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (testOk) extended.correct else colors.error,
                    modifier = Modifier.testTag("review_perm_test_result"),
                )
            }
        }
    }

    if (showHelp) {
        LearnAlertDialog(
            onDismissRequest = { showHelp = false },
            modifier = Modifier.testTag("review_perm_help_dialog"),
            title = { Text("说明", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    text = "提醒依赖系统通知；未授权时仅应用内可见，不影响复习、日历、自评与导出。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { showHelp = false },
                    modifier = Modifier.testTag("review_perm_help_close"),
                ) {
                    Text("知道了")
                }
            },
        )
    }
}

@Composable
private fun PermissionStatusCard(
    title: String,
    allowed: Boolean,
    allowedText: String,
    deniedText: String,
    actionLabel: String,
    onAction: () -> Unit,
    tagPrefix: String,
) {
    val colors = MaterialTheme.colorScheme
    val extended = LocalLearnColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (allowed) LearnIcons.CheckCircle else LearnIcons.Warning,
                contentDescription = null,
                tint = if (allowed) extended.correct else colors.error,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                )
                Text(
                    text = if (allowed) allowedText else deniedText,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (allowed) extended.correct else colors.error,
                    modifier = Modifier.testTag("${tagPrefix}_status"),
                )
            }
            TextButton(
                onClick = onAction,
                modifier = Modifier.testTag("${tagPrefix}_action"),
            ) {
                Text(actionLabel, maxLines = 1)
            }
        }
    }
}
