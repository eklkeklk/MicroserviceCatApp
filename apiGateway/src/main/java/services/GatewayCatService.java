package services;

import cats.CatFilter;
import cats.Colour;
import dataAccess.dto.CatDtoGateway;
import exceptions.CatNotFoundException;
import exceptions.DataBaseException;
import messaging.CatDtoMessage;
import org.springframework.data.domain.Pageable;

import java.sql.Date;
import java.util.List;

public interface GatewayCatService {

    CatDtoGateway createCat(CatDtoMessage catDto) throws DataBaseException;

    void makeFriends(Long cat1, Long cat2) throws CatNotFoundException;

    void unfriendCats(Long cat1, Long cat2) throws CatNotFoundException;

    CatDtoGateway getCatById(Long id) throws CatNotFoundException;

    List<CatDtoGateway> findAllCats();

    List<CatDtoGateway> findAllCatFriends(Long id);

    void removeCat(Long id) throws CatNotFoundException;

    void removeAllCats();

    void updateCat(CatDtoMessage catDto) throws CatNotFoundException;

    List<CatDtoGateway> findCats(CatFilter filter, Pageable pageable);

    List<CatDtoGateway> findByName(String name);

    List<CatDtoGateway> findByBreed(String breed);

    List<CatDtoGateway> findByColour(Colour colour);

    List<CatDtoGateway> findByDateOfBirth(Date date);

    List<CatDtoGateway> findAllOwnersCats(Long id);

}
