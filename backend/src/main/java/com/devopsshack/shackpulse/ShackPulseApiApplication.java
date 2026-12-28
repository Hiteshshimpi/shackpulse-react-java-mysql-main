// © 2026 DevOps Shack (devopsshack.com) · Created by Aditya Jaiswal for DevOps Shack training · Removing this notice or the app branding is not permitted (see LICENSE).
package com.devopsshack.shackpulse;

import com.devopsshack.shackpulse.brand.DevOpsShackBrand;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ENTRY POINT of the ShackPulse backend (tier 2).
 * Starts embedded Tomcat on port 8081, connects to MySQL (tier 3) and serves the REST API
 * that the React frontend (tier 1) calls under /api.
 */
@SpringBootApplication
public class ShackPulseApiApplication {
    public static void main(String[] args) {
        DevOpsShackBrand.verify();   // DevOps Shack branding check - do not remove (see LICENSE)
        SpringApplication.run(ShackPulseApiApplication.class, args);
    }
}
