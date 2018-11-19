package com.label.springconfig;

import java.util.HashSet;
import java.util.List;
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

import com.label.mapper.LabelMapper;
import com.label.model.CodeName;
import com.label.model.User;
import com.label.webservice.LdapPersonVSClient;

import getLdapPersonVS.wsdl.Results;

@Component
public class CustomAuthenticationProvider implements AuthenticationProvider {

	private static final Log log = LogFactory.getLog(CustomAuthenticationProvider.class);
	
	@Autowired
	private LabelMapper labelMapper;
	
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
		User user = labelMapper.getUserByAvnetGlobalUserId(username);
		
		if (user == null) {
			log.info("+++ about to insert employee ID " + username);

			User createUser = labelMapper.getUserByAvnetGlobalUserId(PreAuthenticatedProcessingFilter.DEAFULT_NO_ACCESS_USER_ID);
			CodeName language = labelMapper.getLanguageByCode(CodeName.LANGUAGE_ENGLISH_CD);
			CodeName userRole = labelMapper.getUserRoleByCode(CodeName.USER_ROLE_LABEL_PRINTER_CD);
			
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
				user.setFirstNm("Unknown");
				user.setLastNm("Unknown");
			}
			
			int id = labelMapper.insertUser(user);
			user.setId(id);
		}
		
		Set<GrantedAuthority> authorities = new HashSet<GrantedAuthority>();
		
		if (user != null) {	
			if (user.isEnabled()) {
				List<CodeName> operations = labelMapper.getPermissionsByUserId(user.getId());
				user.setOperations(operations);
				if (operations != null) {
					for (CodeName operation : operations) {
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
