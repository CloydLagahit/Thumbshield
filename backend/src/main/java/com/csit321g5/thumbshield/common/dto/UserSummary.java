package com.csit321g5.thumbshield.common.dto;

import com.csit321g5.thumbshield.common.entity.Admin;
import com.csit321g5.thumbshield.common.entity.Educator;
import com.csit321g5.thumbshield.common.entity.Learner;
import com.csit321g5.thumbshield.common.entity.User;
import com.csit321g5.thumbshield.common.entity.UserRole;
import org.hibernate.Hibernate;

/** The small, safe view of a user (never contains the password hash). */
public record UserSummary(Long userId, String fname, String lname, String email, UserRole role) {

    public static UserSummary from(User user) {
        User real = (User) Hibernate.unproxy(user);
        return new UserSummary(real.getUserId(), real.getFname(), real.getLname(), real.getEmail(), roleOf(real));
    }

    /** The role comes from which subtype the user is (Learner, Educator or Admin). */
    public static UserRole roleOf(User user) {
        Object real = Hibernate.unproxy(user);
        if (real instanceof Learner) {
            return UserRole.LEARNER;
        }
        if (real instanceof Educator) {
            return UserRole.EDUCATOR;
        }
        if (real instanceof Admin) {
            return UserRole.ADMIN;
        }
        throw new IllegalStateException("Unknown user type: " + real.getClass().getName());
    }
}
