package services;

import dataAccess.dto.OwnerDto;
import exceptions.CatNotFoundException;
import exceptions.OwnerNotFoundException;
import org.springframework.data.domain.Pageable;
import owners.OwnerFilter;

import java.sql.Date;
import java.util.List;

public interface OwnerService {

    OwnerDto createOwner(OwnerDto ownerDto);

    OwnerDto getOwnerById(Long id) throws OwnerNotFoundException;

    void removeOwner(Long id);

    void removeAllOwners();

    List<OwnerDto> findAllOwners();

    void updateOwner(OwnerDto ownerDto) throws OwnerNotFoundException, CatNotFoundException;

    List<OwnerDto> findOwners(OwnerFilter filter, Pageable pageable);

    List<OwnerDto> findByDateOfBirth(Date date);

}
