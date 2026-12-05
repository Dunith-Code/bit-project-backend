package com.bit.backend.repositories;

import com.bit.backend.entities.PrivilegeGroupUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PrivilegeGroupUserRepository extends JpaRepository<PrivilegeGroupUser, Long> {

    @Query(nativeQuery = true, value = """
            SELECT * FROM auth_group_users
            WHERE auth_group_id = :authGroupId AND user_id = :userId
            """)
    Optional<PrivilegeGroupUser> findByAuthGroupIdAndUserId(
            @Param("authGroupId") int authGroupId,
            @Param("userId") int userId);

    // the group a user belongs to one role per user
    Optional<PrivilegeGroupUser> findFirstByUserId(int userId);

    // remove all group links of a user (used on role change and delete)
    @Modifying
    @Query(nativeQuery = true, value = "DELETE FROM auth_group_users WHERE user_id = :userId")
    void deleteByUserId(@Param("userId") int userId);
}
