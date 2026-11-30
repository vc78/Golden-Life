package com.goldenlife.backend.modules.membership.lifecycle;

import com.goldenlife.backend.modules.membership.entity.CustomerMembership;
import com.goldenlife.backend.modules.membership.entity.MembershipPlan;
import com.goldenlife.backend.modules.membership.enums.MembershipStatus;
import com.goldenlife.backend.modules.membership.enums.MembershipType;
import com.goldenlife.backend.modules.membership.exception.InvalidMembershipTransitionException;
import com.goldenlife.backend.modules.membership.exception.MembershipNotEligibleException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Enforces legal MembershipStatus state transitions and renewal rules.
 */
@Component
public class MembershipLifecycleValidator {

    private static final Map<MembershipStatus, Set<MembershipStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(MembershipStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(MembershipStatus.PENDING_PAYMENT, EnumSet.of(
                MembershipStatus.PENDING_ACTIVATION, MembershipStatus.ACTIVE, MembershipStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(MembershipStatus.PENDING_ACTIVATION, EnumSet.of(
                MembershipStatus.ACTIVE, MembershipStatus.CANCELLED, MembershipStatus.REVOKED));
        ALLOWED_TRANSITIONS.put(MembershipStatus.ACTIVE, EnumSet.of(
                MembershipStatus.SUSPENDED, MembershipStatus.EXPIRED, MembershipStatus.CANCELLED, MembershipStatus.REVOKED));
        ALLOWED_TRANSITIONS.put(MembershipStatus.SUSPENDED, EnumSet.of(
                MembershipStatus.ACTIVE, MembershipStatus.CANCELLED, MembershipStatus.REVOKED));
        ALLOWED_TRANSITIONS.put(MembershipStatus.EXPIRED, EnumSet.of(
                MembershipStatus.ACTIVE, MembershipStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(MembershipStatus.CANCELLED, EnumSet.noneOf(MembershipStatus.class));
        ALLOWED_TRANSITIONS.put(MembershipStatus.REVOKED, EnumSet.noneOf(MembershipStatus.class));
    }

    public void validateTransition(MembershipStatus current, MembershipStatus target) {
        if (current == null || target == null) {
            throw new InvalidMembershipTransitionException("Membership statuses cannot be null");
        }
        if (current == target) {
            throw new InvalidMembershipTransitionException("Membership is already in status " + target);
        }
        Set<MembershipStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(current, EnumSet.noneOf(MembershipStatus.class));
        if (!allowed.contains(target)) {
            throw new InvalidMembershipTransitionException(
                    "Invalid membership status transition from " + current + " to " + target
            );
        }
    }

    public void validateRenewable(CustomerMembership membership) {
        MembershipPlan plan = membership.getMembershipPlan();
        if (plan == null || !plan.isRenewable() || plan.getMembershipType() != MembershipType.TIME_BASED) {
            throw new MembershipNotEligibleException(
                    "Renewals are only supported for renewable TIME_BASED membership plans"
            );
        }
        if (membership.getMembershipStatus() != MembershipStatus.ACTIVE
                && membership.getMembershipStatus() != MembershipStatus.EXPIRED) {
            throw new MembershipNotEligibleException(
                    "Membership in status " + membership.getMembershipStatus() + " is not eligible for renewal"
            );
        }
    }
}
