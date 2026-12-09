package com.csit321g5.thumbshield.tayo.dashboard;

import com.csit321g5.thumbshield.common.entity.BlockedApp;

/** What the Focus page needs to know about one of the learner's distraction apps. */
public record BlockedAppItem(Long blockedAppId, String appLabel, String packageName, String tier) {
    public static BlockedAppItem from(BlockedApp app) {
        return new BlockedAppItem(app.getBlockedAppId(), app.getAppLabel(), app.getPackageName(), String.valueOf(app.getTier()));
    }
}
