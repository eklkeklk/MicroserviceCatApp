package webClient;

import cats.CatFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CatWebClient {

    CatDtoClient findCatById(Long id);

    List<CatDtoClient> findAllCats();

    List<CatDtoClient> findAllOwnersCats(Long id);

    List<CatDtoClient> findCatsFriends(Long id);

    Page<CatDtoClient> findCatsWithFilter(CatFilter filter, Pageable pageable);

}
