package services;

import dataAccess.dto.OwnerDtoGateway;
import exceptions.CatNotFoundException;
import exceptions.OwnerNotFoundException;
import messaging.OwnerDtoMessage;
import org.springframework.data.domain.Pageable;
import owners.OwnerFilter;

import java.sql.Date;
import java.util.List;

public interface GatewayOwnerService {

    OwnerDtoGateway createOwner(OwnerDtoMessage ownerDto);

    OwnerDtoGateway getOwnerById(Long id) throws OwnerNotFoundException;

    void removeOwner(Long id);

    void removeAllOwners();

    List<OwnerDtoGateway> findAllOwners();

    void removeCat(Long id, Long cat) throws OwnerNotFoundException;

    void addCat(Long id, Long cat) throws OwnerNotFoundException;

    void updateOwner(OwnerDtoMessage ownerDto) throws OwnerNotFoundException, CatNotFoundException;

    List<OwnerDtoGateway> findOwners(OwnerFilter filter, Pageable pageable);

    List<OwnerDtoGateway> findByDateOfBirth(Date date);

}
