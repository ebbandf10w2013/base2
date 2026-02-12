package com.lealea.mdr.mdr_backend.security;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.lealea.mdr.mdr_backend.user.model.UserModel;

public class UserDetailsImpl implements UserDetails {

    private String userName; // userName=userId
    private String userRealName;
    private String password;
    private String roleId;

    private Collection<? extends GrantedAuthority> authorities;

    public UserDetailsImpl(String userName, String password, String roleId, String userRealName,
            Collection<? extends GrantedAuthority> authorities) {
        this.roleId = roleId;
        this.password = password;
        this.userName = userName;
        this.userRealName = userRealName;
    }

    public static UserDetailsImpl build(UserModel userModel) {
        /*
         * List<GrantedAuthority> authorities = userModel.getRoles().stream() .map(role
         * ->
         * new SimpleGrantedAuthority(role.getName().name()))
         * .collect(Collectors.toList());
         */
        Set<GrantedAuthority> authorities = new HashSet<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + userModel.getRoleId().toUpperCase()));
        return new UserDetailsImpl(userModel.getUserId(), userModel.getPwdHash(), userModel.getRoleId(),
                 userModel.getUserName(), authorities);

    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return userName;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    public String getRoleId() {
        return roleId;
    }

    public String getUserRealName() {
        return userRealName;
    }

}
