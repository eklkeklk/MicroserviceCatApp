package services;

import cats.CatFilter;
import cats.Colour;
import dataAccess.dto.CatDto;
import exceptions.CatNotFoundException;
import exceptions.DataBaseException;
import exceptions.OwnerNotFoundException;
import org.springframework.data.domain.Pageable;


import java.sql.Date;
import java.util.List;

public interface CatService {

    CatDto createCat(CatDto catDto) throws DataBaseException;

    void makeFriends(Long cat1, Long cat2) throws CatNotFoundException;

    void unfriendCats(Long cat1, Long cat2) throws CatNotFoundException;

    CatDto getCatById(Long id) throws CatNotFoundException;

    List<CatDto> findAllCats();

    List<CatDto> findAllCatFriends(Long id);

    void removeCat(Long id);

    void removeAllCats();

    void updateCat(CatDto catDto) throws CatNotFoundException, OwnerNotFoundException;

    List<CatDto> findCats(CatFilter filter, Pageable pageable);

    List<CatDto> findByName(String name);

    List<CatDto> findByBreed(String breed);

    List<CatDto> findByColour(Colour colour);

    List<CatDto> findByDateOfBirth(Date date);

    boolean isOwner(Long catId, String owner) throws OwnerNotFoundException;

}
