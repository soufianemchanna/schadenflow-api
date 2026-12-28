

@org.springframework.modulith.ApplicationModule(
        allowedDependencies = {"infrastructure::storage-api", "core", "agent", "insuredclient", "insuredclient :: insured-client-dtos", "insuredclient :: insured-client-enums"}
)
package com.sosmoch.schadenflow.claim;