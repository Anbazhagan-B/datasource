package com.example.datasource.datasource.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

@Configuration
@EnableTransactionManagement
public class MySQLConfig {

    @Primary
    @Bean
    @ConfigurationProperties(prefix = "spring.datasource.mysql")
    public DataSource mysqlDataSource()
    {
        return DataSourceBuilder.create().build();
    }

    @Primary
    @Bean
    public JdbcTemplate mysqlJdbcTemplate()
    {
        return new JdbcTemplate(mysqlDataSource());
    }

    @Primary
    @Bean
    public PlatformTransactionManager mysqlTransactionManager()
    {
        return new DataSourceTransactionManager(mysqlDataSource());
    }
}
