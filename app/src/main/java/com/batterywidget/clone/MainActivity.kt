package com.batterywidget.clone

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.batterywidget.clone.model.WidgetConfiguration
import com.batterywidget.clone.ui.screens.*
import com.batterywidget.clone.ui.theme.BatteryWidgetTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            viewModel.selectWidget(appWidgetId)
            val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            setResult(RESULT_OK, resultValue)
        }

        setContent {
            BatteryWidgetTheme {
                BatteryWidgetApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun BatteryWidgetApp(viewModel: MainViewModel) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val permLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.refreshTelemetry()
    }

    LaunchedEffect(Unit) {
        val perms = mutableListOf<String>()
        if (androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.BLUETOOTH_CONNECT
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            perms.add(android.Manifest.permission.BLUETOOTH_CONNECT)
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU &&
            androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            perms.add(android.Manifest.permission.POST_NOTIFICATIONS)
        }
        if (perms.isNotEmpty()) {
            permLauncher.launch(perms.toTypedArray())
        }
    }

    val navController = rememberNavController()
    val widgets by viewModel.widgets.collectAsState()
    val devices by viewModel.devices.collectAsState()
    val hiddenCount by viewModel.hiddenDevicesCount.collectAsState()
    var editingWidgetId by remember { mutableIntStateOf(0) }
    var editingDeviceAddress by remember { mutableStateOf("") }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "widgets"
    val showBottomBar = currentRoute in listOf("widgets", "devices", "notifications", "about")

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == "widgets",
                        onClick = { navController.navigate("widgets") { launchSingleTop = true } },
                        icon = { Icon(Icons.Rounded.Widgets, contentDescription = "Widgets") },
                        label = { Text("Widgets") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "devices",
                        onClick = { navController.navigate("devices") { launchSingleTop = true } },
                        icon = { Icon(Icons.Rounded.Devices, contentDescription = "Devices") },
                        label = { Text("Devices") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "notifications",
                        onClick = { navController.navigate("notifications") { launchSingleTop = true } },
                        icon = { Icon(Icons.Rounded.Notifications, contentDescription = "Alerts") },
                        label = { Text("Alerts") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "about",
                        onClick = { navController.navigate("about") { launchSingleTop = true } },
                        icon = { Icon(Icons.Rounded.Info, contentDescription = "About") },
                        label = { Text("About") }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "widgets",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("widgets") {
                WidgetsScreen(
                    widgets = widgets,
                    devices = devices,
                    onAddWidget = { viewModel.requestPinWidget() },
                    onEditStyle = { cfg ->
                        editingWidgetId = cfg.widgetId
                        navController.navigate("choose_style")
                    },
                    onEditColor = { cfg ->
                        editingWidgetId = cfg.widgetId
                        navController.navigate("customize_color")
                    },
                    onDeleteWidget = { cfg -> viewModel.deleteWidget(cfg.widgetId) },
                    onRefresh = { viewModel.refreshTelemetry() }
                )
            }
            composable("devices") {
                DevicesScreen(
                    devices = devices,
                    hiddenCount = hiddenCount,
                    onDeviceClick = { dev ->
                        editingDeviceAddress = dev.address
                        navController.navigate("customize_device")
                    },
                    onDeleteDevice = { dev -> viewModel.deleteDevice(dev) },
                    onRestoreHidden = { viewModel.restoreHiddenDevices() },
                    onAutoAssignIcons = { viewModel.autoAssignIcons() },
                    onRefresh = { viewModel.refreshTelemetry() }
                )
            }
            composable("notifications") {
                NotificationScreen(
                    devices = devices,
                    onStartService = { viewModel.startMonitorService() },
                    onUpdateDevice = { viewModel.updateDevice(it) }
                )
            }
            composable("about") {
                AboutScreen(onOpenPermissions = { navController.navigate("permissions") })
            }
            composable("choose_style") {
                val cfg = widgets.firstOrNull { it.widgetId == editingWidgetId }
                    ?: WidgetConfiguration(widgetId = editingWidgetId)
                ChooseWidgetStyleScreen(
                    config = cfg,
                    devices = devices,
                    onStyleSelected = { style ->
                        viewModel.updateWidgetConfig(cfg.copy(style = style))
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("customize_color") {
                val cfg = widgets.firstOrNull { it.widgetId == editingWidgetId }
                    ?: WidgetConfiguration(widgetId = editingWidgetId)
                CustomizeWidgetColorScreen(
                    config = cfg,
                    devices = devices,
                    onUpdateConfig = { viewModel.updateWidgetConfig(it) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("customize_device") {
                val dev = devices.firstOrNull { it.address == editingDeviceAddress }
                if (dev != null) {
                    CustomizeDeviceScreen(
                        device = dev,
                        onUpdateDevice = { viewModel.updateDevice(it) },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
            composable("permissions") {
                PermissionsScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
