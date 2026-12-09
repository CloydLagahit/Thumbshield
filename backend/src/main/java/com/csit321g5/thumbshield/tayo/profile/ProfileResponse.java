package com.csit321g5.thumbshield.tayo.profile;

import com.csit321g5.thumbshield.common.dto.UserSummary;
import com.csit321g5.thumbshield.common.entity.Admin;
import com.csit321g5.thumbshield.common.entity.Educator;
import com.csit321g5.thumbshield.common.entity.Learner;
import com.csit321g5.thumbshield.common.entity.User;
import com.csit321g5.thumbshield.common.entity.UserRole;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.hibernate.Hibernate;
import java.time.LocalDateTime;

/** Fields that do not apply to the user's role are left out of the JSON (null is not shown). */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProfileResponse(
        Long userId, String fname, String lname, String email, UserRole role, LocalDateTime createdAt,
        Integer dailyFocusGoalMin, String preferredContentMode, String strictnessTier,
        Integer passThreshold, Integer cooldownSec,
        String teachingCourse,
        String permissionLevel) {

    public static ProfileResponse from(User user) {
        Object real = Hibernate.unproxy(user);
        Integer dailyFocusGoalMin = null;
        String preferredContentMode = null;
        String strictnessTier = null;
        Integer passThreshold = null;
        Integer cooldownSec = null;
        String teachingCourse = null;
        String permissionLevel = null;

        if (real instanceof Learner learner) {
            dailyFocusGoalMin = learner.getDailyFocusGoalMin();
            preferredContentMode = learner.getPreferredContentMode();
            strictnessTier = learner.getStrictnessTier();
            passThreshold = learner.getPassThreshold();
            cooldownSec = learner.getCooldownSec();
        } else if (real instanceof Educator educator) {
            teachingCourse = educator.getTeachingCourse();
        } else if (real instanceof Admin admin) {
            permissionLevel = admin.getPermissionLevel();
        }

        User base = (User) real;
        return new ProfileResponse(base.getUserId(), base.getFname(), base.getLname(), base.getEmail(),
                UserSummary.roleOf(base), base.getCreatedAt(),
                dailyFocusGoalMin, preferredContentMode, strictnessTier, passThreshold, cooldownSec,
                teachingCourse, permissionLevel);
    }
}
