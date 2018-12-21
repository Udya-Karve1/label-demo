package com.label.springconfig;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.BeanIds;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.web.authentication.preauth.AbstractPreAuthenticatedProcessingFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    
    @Autowired
    private PreAuthenticatedProcessingFilter preAuthenticatedProcessingFilter;
    
    @Autowired
    private CustomAuthenticationProvider customAuthenticationProvider;

    // The following exposes the auth manager so the pre auth filter has access to it
	@Bean(name = BeanIds.AUTHENTICATION_MANAGER)
	@Override
	public AuthenticationManager authenticationManagerBean() throws Exception {
		return super.authenticationManagerBean();
	}
	
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.authenticationProvider(customAuthenticationProvider);
    }

	@Override
	protected void configure(HttpSecurity http) throws Exception {
		http.addFilterBefore(preAuthenticatedProcessingFilter, AbstractPreAuthenticatedProcessingFilter.class);
		http.csrf().disable(); // This will allow POST calls from javascript
		http.exceptionHandling().accessDeniedPage("/accessDenied");
	}
}