package com.carousis.carbuddy

import com.carousis.carbuddy.diagnostics.DeviceDiagnostics
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {
    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, "carbuddy/diagnostics")
            .setMethodCallHandler { call, result ->
                if (call.method == "show") {
                    DeviceDiagnostics.show(this, "Flutter first frame callback")
                    result.success(null)
                } else {
                    result.notImplemented()
                }
            }
    }

    override fun onFlutterUiDisplayed() {
        super.onFlutterUiDisplayed()
        DeviceDiagnostics.recordFirstFrame()
    }
}
