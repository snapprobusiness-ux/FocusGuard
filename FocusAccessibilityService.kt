package com.personal.focusguard.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast
import com.personal.focusguard.data.PrefsManager
import com.personal.focusguard.utils.UsageStatsHelper

class FocusAccessibilityService : AccessibilityService() {

    private lateinit var prefs: PrefsManager
    private var lastActionTime = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        prefs = PrefsManager(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val pkg = event.packageName?.toString() ?: return
        val now = System.currentTimeMillis()
        if (now - lastActionTime < 1200) return

        val root = rootInActiveWindow ?: return

        // 1. Check Daily App Limits
        if (pkg == "com.instagram.android" && prefs.igLimitMinutes > 0) {
            val used = UsageStatsHelper.getAppUsageMinutesToday(this, pkg)
            if (used >= prefs.igLimitMinutes) {
                blockAndGoHome("Instagram daily limit (${prefs.igLimitMinutes}m) reached!")
                return
            }
        }
        if (pkg == "com.google.android.youtube" && prefs.ytLimitMinutes > 0) {
            val used = UsageStatsHelper.getAppUsageMinutesToday(this, pkg)
            if (used >= prefs.ytLimitMinutes) {
                blockAndGoHome("YouTube daily limit (${prefs.ytLimitMinutes}m) reached!")
                return
            }
        }

        // 2. Block YouTube Shorts
        if (pkg == "com.google.android.youtube" && prefs.blockYtShorts) {
            if (hasAnyViewId(root, listOf(
                    "com.google.android.youtube:id/reel_recycler",
                    "com.google.android.youtube:id/reel_player_page_container",
                    "com.google.android.youtube:id/shorts_video_view"
                ))) {
                blockAndGoBack("YouTube Shorts blocked by FocusGuard")
                return
            }
        }

        // 3. Block Instagram Reels
        if (pkg == "com.instagram.android" && prefs.blockIgReels) {
            if (hasAnyViewId(root, listOf(
                    "com.instagram.android:id/clips_viewer_view_pager",
                    "com.instagram.android:id/clips_video_container",
                    "com.instagram.android:id/reels_viewer_root"
                ))) {
                blockAndGoBack("Instagram Reels blocked by FocusGuard")
                return
            }
        }

        // 4. Block Facebook Reels
        if (pkg == "com.facebook.katana" && prefs.blockFbReels) {
            if (hasNodeText(root, "Reels")) {
                blockAndGoBack("Facebook Reels blocked by FocusGuard")
                return
            }
        }

        // 5. Block Snapchat Spotlight
        if (pkg == "com.snapchat.android" && prefs.blockSnapSpotlight) {
            if (hasNodeText(root, "Spotlight")) {
                blockAndGoBack("Snapchat Spotlight blocked by FocusGuard")
                return
            }
        }

        // 6. Strict Mode: Prevent disabling FocusGuard in Settings
        if (pkg == "com.android.settings" && prefs.strictModeEnabled) {
            if (hasNodeText(root, "FocusGuard") &&
                (hasNodeText(root, "Uninstall") || hasNodeText(root, "Force stop") || hasNodeText(root, "Use FocusGuard Blocker"))
            ) {
                blockAndGoHome("Strict Mode is ON! FocusGuard cannot be disabled.")
            }
        }
    }

    private fun hasAnyViewId(root: AccessibilityNodeInfo, ids: List<String>): Boolean {
        for (id in ids) {
            val nodes = root.findAccessibilityNodeInfosByViewId(id)
            if (!nodes.isNullOrEmpty()) return true
        }
        return false
    }

    private fun hasNodeText(root: AccessibilityNodeInfo, text: String): Boolean {
        val nodes = root.findAccessibilityNodeInfosByText(text)
        return !nodes.isNullOrEmpty()
    }

    private fun blockAndGoBack(message: String) {
        lastActionTime = System.currentTimeMillis()
        performGlobalAction(GLOBAL_ACTION_BACK)
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun blockAndGoHome(message: String) {
        lastActionTime = System.currentTimeMillis()
        performGlobalAction(GLOBAL_ACTION_HOME)
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onInterrupt() {}
}
