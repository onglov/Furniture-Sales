package com.furniture.management.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(annotations = Controller.class)
public class GlobalModelAdvice {

    @ModelAttribute("isAdmin")
    public boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null
            && authentication.isAuthenticated()
            && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }

    @ModelAttribute("currentUsername")
    public String currentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return "";
        }
        return authentication.getName();
    }

    @ModelAttribute("currentRoleText")
    public String currentRoleText() {
        return isAdmin() ? "管理员" : "普通用户";
    }

    @ModelAttribute("canManageFurniture")
    public boolean canManageFurniture() {
        return hasAuthority("ROLE_ADMIN") || hasAuthority("furniture:manage");
    }

    @ModelAttribute("canManageOrder")
    public boolean canManageOrder() {
        return hasAuthority("ROLE_ADMIN") || hasAuthority("order:manage");
    }

    @ModelAttribute("canManageAnnouncement")
    public boolean canManageAnnouncement() {
        return hasAuthority("ROLE_ADMIN") || hasAuthority("announcement:manage");
    }

    @ModelAttribute("canViewNotice")
    public boolean canViewNotice() {
        return isAuthenticatedUser() && !isAdmin();
    }

    private boolean hasAuthority(String authorityName) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return isAuthenticatedUser()
            && authentication.getAuthorities().stream()
                .anyMatch(authority -> authorityName.equals(authority.getAuthority()));
    }

    private boolean isAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null
            && authentication.isAuthenticated()
            && !"anonymousUser".equals(authentication.getName());
    }
}
