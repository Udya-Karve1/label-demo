package com.label.springconfig;

import java.util.HashSet;
import java.util.Set;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.stereotype.Component;

import com.label.mapper.LabelDao;
import com.label.domain.CodeName;
import com.label.domain.User;
import com.label.webservice.LdapPersonVSClient;

import getLdapPerson.wsdl.Results;

@Component
public class CustomAuthenticationProvider implements AuthenticationProvider {

	private static final Log log = LogFactory.getLog(CustomAuthenticationProvider.class);
	
	@Autowired
	private LabelDao labelDao;
	
	@Autowired
	LdapPersonVSClient ldapPersonVSClient;
	
	@Override
	public Authentication authenticate(Authentication authentication) throws AuthenticationException {
		/*
		 * WebSeal is used in dev, test, and prod.  WebSeal will take care of authentication.
		 * Locally WebSeal is not used.
		 * 
		 * Either local or through WebSeal we assume the user is authenticated.
		 */
		String username = authentication.getName();
//		Results res=ldapPersonVSClient.call(username);
//		System.out.println(res.getFirstName());
		User user = labelDao.getUserByAvnetGlobalUserId(username, CodeName.LANGUAGE_ENGLISH_ID);
		
		if (user == null) {
			log.info("+++ about to insert employee ID " + username);

			User createUser = labelDao.getUserByAvnetGlobalUserId(PreAuthenticatedProcessingFilter.DEAFULT_NO_ACCESS_USER_ID, CodeName.LANGUAGE_ENGLISH_ID);
			CodeName language = labelDao.getLanguageByCode(CodeName.LANGUAGE_ENGLISH_CD);
			CodeName userRole = labelDao.getUserRoleByCode(CodeName.USER_ROLE_LABEL_PRINTER_CD, language.getId());
			
			user = new User();
			user.setActiveFl("Y");
			user.setAvnetGlobalUserId(username);
			user.setLanguage(language);
			user.setUserRole(userRole);
			user.setCreateUser(createUser);
			user.setUpdateUser(createUser);
			
			// Get user name from web service
			Results results = ldapPersonVSClient.call(username);
			if (results != null) {
				user.setFirstNm(results.getFirstName().getValue());
				user.setLastNm(results.getLastName().getValue());
			} else {
				// ME: 05/24/2021 - If null now put the username (login credentials - emp no) in as the first and last name.
				// ME: 06/08/2021 - Fixed error... was "username" is now variable username.
				user.setFirstNm(username);
				user.setLastNm(username);
			}
			
			labelDao.insertUser(user);
			user.setOperationList(labelDao.getPermissionsByUserId(user.getId(), user.getLanguage().getId()));
		}
		
		labelDao.updateUserLstLoginDate(user.getId());
		
		Set<GrantedAuthority> authorities = new HashSet<GrantedAuthority>();
		
		if (user != null) {	
			if (user.isEnabled()) {
				if (user.getOperationList() != null) {
					for (CodeName operation : user.getOperationList()) {
						authorities.add(new SimpleGrantedAuthority(operation.getCode()));
					}
				}
			}
			user.setAuthorities(authorities);
		}

		return new PreAuthenticatedAuthenticationToken(user, user.getAvnetGlobalUserId(), authorities);
	}

	@Override
	public boolean supports(Class<?> authentication) {
		return authentication.equals(PreAuthenticatedAuthenticationToken.class);
	}

}
