package com.quickbite.eureka;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

import static org.junit.jupiter.api.Assertions.*;

class EurekaServerApplicationTest {

    @Test
    void eurekaServerAnnotationIsPresent() {

        assertTrue(
                EurekaServerApplication.class
                        .isAnnotationPresent(EnableEurekaServer.class)
        );
    }

    @Test
    void applicationClassExists() {

        assertNotNull(EurekaServerApplication.class);
    }
}