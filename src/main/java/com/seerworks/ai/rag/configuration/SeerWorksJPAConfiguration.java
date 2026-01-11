package com.seerworks.ai.rag.configuration;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Objects;

// https://www.baeldung.com/spring-boot-configure-multiple-datasources
@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
        basePackages = {"com.seerworks.ai.rag"},
        entityManagerFactoryRef = "seerWorksManagerFactory",
        transactionManagerRef = "seerWorksTransactionManager"
)
public class SeerWorksJPAConfiguration {
    @Bean
    public LocalContainerEntityManagerFactoryBean seerWorksManagerFactory(
            @Qualifier("seerWorksDataSource") DataSource dataSource,
            EntityManagerFactoryBuilder builder) {
        return builder
                .dataSource(dataSource)
                .packages("com.seerworks.ai.rag")
                .build();
    }

    @Bean
    public PlatformTransactionManager seerWorksTransactionManager(
            @Qualifier("seerWorksManagerFactory") LocalContainerEntityManagerFactoryBean seerWorksManagerFactory) {
        return new JpaTransactionManager(Objects.requireNonNull(seerWorksManagerFactory.getObject()));
    }
}
