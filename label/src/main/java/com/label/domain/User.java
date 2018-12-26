package com.label.domain;

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.util.StringUtils;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class User implements UserDetails {

	private static final long serialVersionUID = 1L;
	
	private Integer id;
	private String activeFl;
	private Date lastLoginDt;
	private String avnetGlobalUserId;
	private String firstNm;
	private String lastNm;
	private CodeName userRole;
	private CodeName language;
	private Warehouse warehouse;
	private List<CodeName> operationList;
	
	private User createUser;
	private Date createDt;
	private User updateUser;
	private Date updateDt;
	
	private Set<GrantedAuthority> authorities;

	public Locale getLocale() {
		if (language != null && !StringUtils.isEmpty(language.getCode())) {
			return Locale.forLanguageTag(language.getCode());
		}
		return Locale.ENGLISH;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return authorities;
	}

	@Override
	public String getPassword() {
		return null;
	}

	@Override
	public String getUsername() {
		return avnetGlobalUserId;
	}

	@Override
	public boolean isAccountNonExpired() {
		return false;
	}

	@Override
	public boolean isAccountNonLocked() {
		return false;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return false;
	}

	@Override
	public boolean isEnabled() {
		return "Y".equals(activeFl) ? true : false;
	}
}