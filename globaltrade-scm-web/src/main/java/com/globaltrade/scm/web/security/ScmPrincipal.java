package com.globaltrade.scm.web.security;

import java.io.Serializable;
import java.security.Principal;

public class ScmPrincipal implements Principal, Serializable {

    private static final long serialVersionUID = 1L;
    private final String name;

    public ScmPrincipal(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ScmPrincipal)) return false;
        ScmPrincipal that = (ScmPrincipal) o;
        return name.equals(that.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    @Override
    public String toString() {
        return "ScmPrincipal[" + name + "]";
    }
}
