package com.label.springconfig;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.web.authentication.preauth.AbstractPreAuthenticatedProcessingFilter;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class PreAuthenticatedProcessingFilter extends AbstractPreAuthenticatedProcessingFilter {
	
	public static final String DEAFULT_NO_ACCESS_USER_ID = "000000";
	public static final String DEAFULT_LOCAL_USER_ID = "C19843";

	@Value("${environment}")
	private String environment;
	
	@Override
	protected Object getPreAuthenticatedPrincipal(HttpServletRequest request) {
		return returnUsername(request);
	}

	@Override
	protected Object getPreAuthenticatedCredentials(HttpServletRequest request) {
		return returnUsername(request);
	}
	
    @Autowired
    @Override
    public void setAuthenticationManager(AuthenticationManager authenticationManager) {
        super.setAuthenticationManager(authenticationManager);
    }

	private Object returnUsername(HttpServletRequest request) {
		/*
		 * WebSeal is used in dev, test, and prod.  WebSeal will take care of authentication.
		 * WebSeal will pass the employee ID in the user principal in the request.
		 * 
		 * Locally there is no WebSeal.  The user principal in the request is empty.  I will supply a default employee ID.
		 */
		if (request.getUserPrincipal() == null || StringUtils.isEmpty(request.getUserPrincipal().getName())) {
			// This will happen in a developer's local environment
			if ("local".equals(environment) || "dev".equals(environment) || "stage".equals(environment) || "test".equals(environment)) {
				return DEAFULT_LOCAL_USER_ID;
			} else {
				// This should not happen in non local
				return DEAFULT_NO_ACCESS_USER_ID;
			}
		} else {
			String username = request.getUserPrincipal().getName();
			if (username != null) {
				return username.toUpperCase();
			}
		}
		return request.getUserPrincipal();
	}
}
