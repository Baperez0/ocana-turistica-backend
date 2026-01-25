package com.ocana.turistica.repository;

import com.ocana.turistica.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    Boolean existsByEmail(String email);

    Optional<User> findByPasswordResetToken(String token);

    Optional<User> findByEmailVerificationToken(String token);

    // Buscar usuarios por estado de verificación
    List<User> findByIsVerified(Boolean isVerified);

    // Buscar usuarios activos
    List<User> findByIsActive(Boolean isActive);

    // Buscar usuarios por rol
    @Query("SELECT u FROM User u WHERE u.role = :role AND u.isActive = true")
    List<User> findActiveUsersByRole(@Param("role") String role);

    // Buscar usuarios con tokens de reset expirados
    @Query("SELECT u FROM User u WHERE u.passwordResetTokenExpiry < :now AND u.passwordResetToken IS NOT NULL")
    List<User> findUsersWithExpiredResetTokens(@Param("now") LocalDateTime now);

    // Buscar usuarios con tokens de verificación expirados
    @Query("SELECT u FROM User u WHERE u.emailVerificationTokenExpiry < :now AND u.emailVerificationToken IS NOT NULL")
    List<User> findUsersWithExpiredVerificationTokens(@Param("now") LocalDateTime now);

    // Contar usuarios registrados en un período
    @Query("SELECT COUNT(u) FROM User u WHERE u.createdAt BETWEEN :startDate AND :endDate")
    Long countUsersByRegistrationPeriod(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Buscar usuarios por nombre (búsqueda parcial)
    @Query("SELECT u FROM User u WHERE LOWER(u.name) LIKE LOWER(CONCAT('%', :name, '%')) AND u.isActive = true")
    List<User> findByNameContainingIgnoreCase(@Param("name") String name);
}
