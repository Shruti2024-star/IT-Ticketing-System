package com.backend.entity;

import java.util.Set;

public enum Role {

    EMPLOYEE(Set.of(
            Permission.TICKET_CREATE,
            Permission.TICKET_VIEWBYID,
            Permission.TICKET_VIEWALL,
            Permission.TICKET_UPDATE,
            Permission.COMMENT_CREATE,
            Permission.COMMENT_GETALL
    )),

    AGENT(Set.of(
            Permission.TICKET_VIEWALL,
            Permission.TICKET_VIEWBYID,
            Permission.TICKET_STATUS,
            Permission.COMMENT_CREATE,
            Permission.COMMENT_GETALL
    )),

    ADMIN(Set.of(
            Permission.TICKET_CREATE,
            Permission.TICKET_ASSIGN,
            Permission.TICKET_STATUS,
            Permission.TICKET_VIEWALL,
            Permission.TICKET_VIEWBYID,
            Permission.TICKET_UPDATE,
            Permission.TICKET_DELETE,
            Permission.COMMENT_CREATE,
            Permission.COMMENT_GETALL,
            Permission.COMMENT_DELETE
    ));

    private final Set<Permission> permissions;

    Role(Set<Permission> permissions) {
        this.permissions = permissions;
    }

    public Set<Permission> getPermissions() {
        return permissions;
    }
}