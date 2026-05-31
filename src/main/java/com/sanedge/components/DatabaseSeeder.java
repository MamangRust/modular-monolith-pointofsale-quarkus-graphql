package com.sanedge.components;

import java.util.Set;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import com.sanedge.domain.enums.ERole;
import com.sanedge.entity.Role;
import com.sanedge.entity.User;
import com.sanedge.repository.RoleRepository;
import com.sanedge.repository.UserRepository;
import com.sanedge.utils.PasswordUtil;

import io.quarkus.hibernate.reactive.panache.common.WithTransaction;
import io.quarkus.runtime.StartupEvent;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;

@ApplicationScoped
public class DatabaseSeeder {
    @ConfigProperty(name = "app.db.seeder.enabled", defaultValue = "false")
    boolean seederEnabled;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordUtil passwordUtil;

    public DatabaseSeeder(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordUtil passwordUtil) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordUtil = passwordUtil;
    }

    void onStart(@Observes StartupEvent event) {
        if (!seederEnabled) {
            return;
        }

        runSeeder().await().indefinitely();
    }

    @WithTransaction
    public Uni<Void> runSeeder() {
        return roleRepository.count()
                .chain(roleCount -> {
                    if (roleCount > 0) {
                        return Uni.createFrom().voidItem();
                    }
                    Uni<Void> seedRolesUni = Uni.createFrom().voidItem();
                    for (ERole role : ERole.values()) {
                        Role r = new Role();
                        r.setRoleName(role.name());
                        seedRolesUni = seedRolesUni.chain(v -> roleRepository.persist(r).replaceWithVoid());
                    }
                    return seedRolesUni;
                })
                .chain(v -> userRepository.count())
                .chain(userCount -> {
                    if (userCount > 0) {
                        return Uni.createFrom().voidItem();
                    }
                    return createUser("user", "user@mail.com", "User", "Default", "password", ERole.ROLE_USER)
                            .chain(v -> createUser("moderator", "moderator@mail.com", "Mod", "Erator", "password",
                                    ERole.ROLE_MODERATOR))
                            .chain(v -> createUser("admin", "admin@mail.com", "Admin", "Root", "password",
                                    ERole.ROLE_ADMIN));
                });
    }

    private Uni<Void> createUser(
            String username,
            String email,
            String firstname,
            String lastname,
            String rawPassword,
            ERole role) {
        return roleRepository.findByRoleName(role.name())
                .onItem().ifNull().failWith(() -> new IllegalStateException("Role not found: " + role.name()))
                .chain(roleEntity -> {
                    User user = new User();
                    user.setUsername(username);
                    user.setEmail(email);
                    user.setFirstname(firstname);
                    user.setLastname(lastname);
                    user.setPassword(passwordUtil.hashPassword(rawPassword));
                    user.setRoles(Set.of(roleEntity));

                    return userRepository.persist(user).replaceWithVoid();
                });
    }
}
