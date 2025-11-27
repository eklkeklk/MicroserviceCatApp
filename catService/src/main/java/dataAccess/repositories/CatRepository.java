package dataAccess.repositories;

import cats.Colour;
import dataAccess.models.Cat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.List;

@Repository
public interface CatRepository extends JpaRepository<Cat, Long> {

    Page<Cat> findAll(Specification<Cat> spec, Pageable pageable);

    @Query(value = "SELECT cat.* FROM cats cat WHERE cat.id IN ( SELECT friend_id FROM friends WHERE cat_id = :id)", nativeQuery = true)
    List<Cat> getAllFriendsById(@Param("id") Long id);

    List<Cat> findByName(String name);

    List<Cat> findByBreed(String breed);

    List<Cat> findByColour(Colour colour);

    List<Cat> findByDateOfBirth(Date date);

}
