package org.ani.SpringSecurityEX.repository;

import org.ani.SpringSecurityEX.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Integer>
{
	User findByUsername(String username);

}
