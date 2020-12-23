package com.label.springconfig;

import java.sql.SQLException;

import javax.sql.DataSource;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.mapper.MapperFactoryBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jndi.JndiObjectFactoryBean;
import org.springframework.util.StringUtils;

import com.label.mapper.LabelMapper;

import oracle.jdbc.pool.OracleDataSource;

@Configuration
public class DatabaseConfig {

	private static final Log log = LogFactory.getLog(DatabaseConfig.class);
	
	@Autowired
	private YAMLConfig yamlConfig;
	
	@Bean(name = "labelDS", destroyMethod = "")
	@Primary
	public DataSource dataSourceLabel() throws SQLException {
		if (!StringUtils.isEmpty(yamlConfig.getDatasources().get("label.jndiName"))) {
			log.info("--- Label JNDI is not empty " + yamlConfig.getDatasources().get("label.jndiName"));
			try {
		        JndiObjectFactoryBean bean = new JndiObjectFactoryBean();
		        bean.setJndiName(yamlConfig.getDatasources().get("label.jndiName"));
		        bean.setProxyInterface(DataSource.class);
		        bean.setLookupOnStartup(false);
		        bean.afterPropertiesSet();
		        return (DataSource)bean.getObject();
			} catch (Exception e) {
				log.error("Problem getting label datasouce", e);
			}
		}
		OracleDataSource dataSource = new OracleDataSource();
		dataSource.setDataSourceName("");
		dataSource.setURL(yamlConfig.getDatasources().get("label.jdbcUrl"));
		dataSource.setUser(yamlConfig.getDatasources().get("label.username"));
		dataSource.setPassword(yamlConfig.getDatasources().get("label.password"));
		dataSource.setImplicitCachingEnabled(true);
		dataSource.setFastConnectionFailoverEnabled(true);
		return dataSource;
	}
/*
	@Bean(name = "gsfDS", destroyMethod = "")
	public DataSource dataSourceGSF() throws SQLException {
		OracleDataSource dataSource = new OracleDataSource();
		dataSource.setURL(yamlConfig.getDatasources().get("gsf.jdbcUrl"));
		dataSource.setUser(yamlConfig.getDatasources().get("gsf.username"));
		dataSource.setPassword(yamlConfig.getDatasources().get("gsf.password"));
		dataSource.setImplicitCachingEnabled(true);
		dataSource.setFastConnectionFailoverEnabled(true);
		return dataSource;
	}
*/
	@Bean(name = "sqlSessionFactoryLabel")
	@Primary
	public SqlSessionFactoryBean  sqlSessionFactoryLabel(@Qualifier("labelDS") DataSource dataSource) throws Exception {
		SqlSessionFactoryBean sqlSessionFactoryBean = new SqlSessionFactoryBean();
		sqlSessionFactoryBean.setDataSource(dataSource);
		SqlSessionFactory sqlSessionFactory = sqlSessionFactoryBean.getObject();
		sqlSessionFactory.getConfiguration().addMapper(LabelMapper.class);
		return sqlSessionFactoryBean;
	}
/*
	@Bean(name = "sqlSessionFactoryGSF")
	public SqlSessionFactoryBean  sqlSessionFactoryGSF(@Qualifier("gsfDS") DataSource dataSource) throws Exception {
		SqlSessionFactoryBean sqlSessionFactoryBean = new SqlSessionFactoryBean();
		sqlSessionFactoryBean.setDataSource(dataSource);
		SqlSessionFactory sqlSessionFactory = sqlSessionFactoryBean.getObject();
		sqlSessionFactory.getConfiguration().addMapper(GSFMapper.class);
		return sqlSessionFactoryBean;
	}
*/
	@Bean
	public MapperFactoryBean<LabelMapper> labelMapper(@Qualifier("sqlSessionFactoryLabel") final SqlSessionFactoryBean sqlSessionFactoryBean) throws Exception {
		MapperFactoryBean<LabelMapper> factoryBean = new MapperFactoryBean<>(LabelMapper.class);
		factoryBean.setSqlSessionFactory(sqlSessionFactoryBean.getObject());
		return factoryBean;
	}
/*
	@Bean
	public MapperFactoryBean<GSFMapper> gsfMapper(@Qualifier("sqlSessionFactoryGSF") final SqlSessionFactoryBean sqlSessionFactoryBean) throws Exception {
		MapperFactoryBean<GSFMapper> factoryBean = new MapperFactoryBean<>(GSFMapper.class);
		factoryBean.setSqlSessionFactory(sqlSessionFactoryBean.getObject());
		return factoryBean;
	}
*/
}
