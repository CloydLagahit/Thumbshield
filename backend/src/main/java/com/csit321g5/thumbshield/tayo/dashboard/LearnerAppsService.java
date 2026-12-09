package com.csit321g5.thumbshield.tayo.dashboard;

import com.csit321g5.thumbshield.common.entity.BlockedApp;
import com.csit321g5.thumbshield.common.entity.Learner;
import com.csit321g5.thumbshield.common.exception.ApiException;
import com.csit321g5.thumbshield.common.repository.BlockedAppRepository;
import com.csit321g5.thumbshield.common.repository.InterceptionEventRepository;
import com.csit321g5.thumbshield.common.repository.LearnerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/** TAYO - a learner's own list of distraction apps (list, add, remove). Always scoped to the logged-in learner. */
@Service
public class LearnerAppsService {

    private final BlockedAppRepository apps;
    private final LearnerRepository learners;
    private final InterceptionEventRepository events;

    public LearnerAppsService(BlockedAppRepository apps, LearnerRepository learners, InterceptionEventRepository events) {
        this.apps = apps;
        this.learners = learners;
        this.events = events;
    }

    @Transactional(readOnly = true)
    public List<BlockedAppItem> list(Long learnerId) {
        return apps.findByLearnerUserIdOrderByBlockedAppIdAsc(learnerId).stream().map(BlockedAppItem::from).toList();
    }

    @Transactional
    public BlockedAppItem add(Long learnerId, NewAppRequest request) {
        Learner learner = learners.findById(learnerId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Learner not found."));
        String label = request.appLabel().trim();
        if (apps.existsByLearnerUserIdAndAppLabelIgnoreCase(learnerId, label)) {
            throw new ApiException(HttpStatus.CONFLICT, "You already added an app with that name.");
        }
        String pkg = request.packageName() == null ? "" : request.packageName().trim();
        if (pkg.isEmpty()) {
            // No package typed: make one from the name, e.g. "Tik Tok" -> "custom.tiktok".
            String slug = label.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
            pkg = "custom." + (slug.isEmpty() ? "app" : slug);
        }
        BlockedApp app = new BlockedApp();
        app.setLearner(learner);
        app.setAppLabel(label);
        app.setPackageName(pkg);
        return BlockedAppItem.from(apps.save(app));
    }

    @Transactional
    public void remove(Long learnerId, Long appId) {
        BlockedApp app = apps.findById(appId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "App not found."));
        if (app.getLearner() == null || !app.getLearner().getUserId().equals(learnerId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only remove your own apps.");
        }
        // Past test events point at the app, so removing it would break the analytics.
        if (events.existsByBlockedAppBlockedAppId(appId)) {
            throw new ApiException(HttpStatus.CONFLICT, "This app already has saved test history, so it cannot be removed.");
        }
        apps.delete(app);
    }
}
