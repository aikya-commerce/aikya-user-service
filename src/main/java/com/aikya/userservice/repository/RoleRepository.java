package com.aikya.userservice.repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.aikya.userservice.entity.Role;
import com.aikya.userservice.entity.RoleName;
public interface RoleRepository extends JpaRepository<Role, Long> {
 Optional<Role> findByName(RoleName name);
}
