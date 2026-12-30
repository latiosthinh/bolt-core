package com.bolt.core.platform

import platform.Foundation.NSDate
import platform.Foundation.timeIntervalSince1970
import platform.UIKit.UIDevice
import platform.UIKit.UIUserInterfaceIdiomPad

actual fun currentEpochMillis(): Long = (NSDate().timeIntervalSince1970 * 1000.0).toLong()

/**
 * Convenience bridge exported in BoltCore.xcframework for SwiftUI / UIKit shells on iOS & iPadOS.
 */
object IosPlatform {
    fun currentFormFactor(): FormFactor =
        if (UIDevice.currentDevice.userInterfaceIdiom == UIUserInterfaceIdiomPad) {
            FormFactor.TABLET
        } else {
            FormFactor.PHONE
        }

    fun launchUrl(entryPoint: String, apiBase: String): String =
        BoltLaunchUrl.build(entryPoint, apiBase, currentFormFactor())
}
