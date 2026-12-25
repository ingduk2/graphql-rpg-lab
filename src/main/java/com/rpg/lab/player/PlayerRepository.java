package com.rpg.lab.player;

import com.rpg.lab.admin.LevelCount;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PlayerRepository extends Repository<Player, Long> {
    Optional<Player> findById(Long id);
    Player save(Player player);
    List<Player> findAll();
    void deleteById(Long id);
    List<Player> findAllByOrderByLevelDescExpDesc(Limit limit);
    List<Player> findAllByOrderByKillCountDesc(Limit limit);
    boolean existsByName(String name);
    Optional<Player> findByName(String name);

    long countByRole(PlayerRole role);

    @Query("SELECT COALESCE(SUM(p.killCount), 0) FROM Player p WHERE p.role = :role")
    long sumKillCountByRole(@Param("role") PlayerRole role);

    @Query("""
        SELECT new com.rpg.lab.admin.LevelCount(p.level, COUNT(p))
        FROM Player p
        WHERE p.role = :role
        GROUP BY p.level
        ORDER BY p.level
        """)
    List<LevelCount> countByLevel(@Param("role") PlayerRole role);
}
