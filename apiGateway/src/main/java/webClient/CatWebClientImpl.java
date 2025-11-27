package webClient;

import cats.CatFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class CatWebClientImpl implements CatWebClient {

    private final WebClient catClient;

    @Autowired
    public CatWebClientImpl(@Qualifier("catWebClient") WebClient catClient) {
        this.catClient = catClient;
    }

    @Override
    public CatDtoClient findCatById(Long id) {
        return catClient
                .get()
                .uri("/cats/%d".formatted(id))
                .retrieve()
                .bodyToMono(CatDtoClient.class)
                .block();
    }

    @Override
    public List<CatDtoClient> findAllCats() {
        return catClient
                .get()
                .uri("/cats")
                .retrieve()
                .bodyToFlux(CatDtoClient.class)
                .collectList()
                .block();
    }

    @Override
    public List<CatDtoClient> findAllOwnersCats(Long id) {
        return catClient
                .get()
                .uri("/owners/%d/cats".formatted(id))
                .retrieve()
                .bodyToFlux(CatDtoClient.class)
                .collectList()
                .block();
    }

    @Override
    public List<CatDtoClient> findCatsFriends(Long id) {
        return catClient
                .get()
                .uri("/cats/%d/friends".formatted(id))
                .retrieve()
                .bodyToFlux(CatDtoClient.class)
                .collectList()
                .block();
    }

    @Override
    public Page<CatDtoClient> findCatsWithFilter(CatFilter filter, Pageable pageable) {
        return catClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/cats")
                        .queryParamIfPresent("name", Optional.ofNullable(filter.getName()))
                        .queryParamIfPresent("breed", Optional.ofNullable(filter.getBreed()))
                        .queryParamIfPresent("colour", Optional.ofNullable(filter.getColour()))
                        .queryParamIfPresent("dateOfBirth", Optional.ofNullable(filter.getDateOfBirth()))
                        .queryParam("page", pageable.getPageNumber())
                        .queryParam("size", pageable.getPageSize())
                        .queryParam("sort", pageable.getSort().stream()
                                .map(order -> order.getProperty() + "," + order.getDirection())
                                .collect(Collectors.joining(";")))
                        .build())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageImpl<CatDtoClient>>() {})
                .block();
    }

}
