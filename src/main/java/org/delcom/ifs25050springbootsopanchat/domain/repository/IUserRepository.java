package org.delcom.ifs25050springbootsopanchat.domain.repository;

import org.delcom.ifs25050springbootsopanchat.domain.entity.User;
import java.util.Optional;

public interface IUserRepository extends IRepository<User, Integer> {
    Optional<User> findByUsername(String username);
}
