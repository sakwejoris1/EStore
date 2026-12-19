package com.estore.service;

import jakarta.servlet.http.HttpSession;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class SessionContextService {

    public static final String USER_ID_ATTR = "USER_ACCOUNT_ID";
    public static final String GUEST_KEY_ATTR = "GUEST_OWNER_KEY";
    public static final String COUPON_ATTR = "APPLIED_COUPON";

    public Long getLoggedInUserId(HttpSession session) {
        Object id = session.getAttribute(USER_ID_ATTR);
        return (id instanceof Long l) ? l : null;
    }

    public String getOwnerKey(HttpSession session) {
        Long userId = getLoggedInUserId(session);
        if (userId != null) {
            return "user:" + userId;
        }
        return getOrCreateGuestKey(session);
    }

    public String getOrCreateGuestKey(HttpSession session) {
        Object key = session.getAttribute(GUEST_KEY_ATTR);
        if (key instanceof String s && !s.isBlank()) {
            return s;
        }
        String newKey = "guest:" + UUID.randomUUID();
        session.setAttribute(GUEST_KEY_ATTR, newKey);
        return newKey;
    }

    public String getExistingGuestKey(HttpSession session) {
        Object key = session.getAttribute(GUEST_KEY_ATTR);
        return (key instanceof String s && !s.isBlank()) ? s : null;
    }

    public String getAppliedCoupon(HttpSession session) {
        Object coupon = session.getAttribute(COUPON_ATTR);
        return (coupon instanceof String s && !s.isBlank()) ? s : null;
    }

    public void setAppliedCoupon(HttpSession session, String couponCode) {
        if (couponCode == null || couponCode.isBlank()) {
            session.removeAttribute(COUPON_ATTR);
        } else {
            session.setAttribute(COUPON_ATTR, couponCode.trim().toUpperCase());
        }
    }
}
