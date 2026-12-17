package com.bharath.DJRoom.RepositoryPackage;

import com.bharath.DJRoom.Entities.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<Users, Integer>
{
    Optional<Users> findByusername(String username);

}
