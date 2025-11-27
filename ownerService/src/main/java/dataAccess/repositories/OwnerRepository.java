package dataAccess.repositories;

import dataAccess.models.Owner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.List;

@Repository
public interface OwnerRepository extends JpaRepository<Owner, Long> {

    Page<Owner> findAll(Specification<Owner> spec, Pageable pageable);

    List<Owner> findByDateOfBirth(Date date);

}
