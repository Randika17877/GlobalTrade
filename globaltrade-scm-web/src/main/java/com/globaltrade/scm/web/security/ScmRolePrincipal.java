package com.globaltrade.scm.web.security;

import java.io.Serializable;
import java.security.Principal;

public class ScmRolePrincipal implements Principal, Serializable {

    private static final long serialVersionUID = 1L;
    private final String roleName;

    public ScmRolePrincipal(String roleName) {
        this.roleName = roleName;
    }

    @Override
    public String getName() {
        return roleName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ScmRolePrincipal)) return false;
        ScmRolePrincipal that = (ScmRolePrincipal) o;
        return roleName.equals(that.roleName);
    }

    @Override
    public int hashCode() {
        return roleName.hashCode();
    }

    @Override
    public String toString() {
        return "ScmRolePrincipal[" + roleName + "]";
    }
}
