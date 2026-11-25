
package com.petclub.identity.repository;

import com.petclub.identity.entity.AuthIdentity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AuthIdentityRepository
        extends JpaRepository<AuthIdentity, UUID> {

    Optional<AuthIdentity> findByProviderAndProviderSubject(
            String provider,
            String providerSubject
    );

    boolean existsByProviderAndProviderSubject(
            String provider,
            String providerSubject
    );
}
