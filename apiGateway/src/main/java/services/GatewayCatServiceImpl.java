package services;

import cats.CatFilter;
import cats.Colour;
import org.springframework.beans.factory.annotation.Autowired;
import webClient.CatDtoClient;
import webClient.CatWebClient;
import dataAccess.dto.CatDtoGateway;
import exceptions.CatNotFoundException;
import exceptions.DataBaseException;
import messaging.CatDtoMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.util.List;

@Service
public class GatewayCatServiceImpl implements GatewayCatService {

    private final RabbitTemplate rabbitTemplate;
    private final CatWebClient catWebClient;

    @Autowired
    public GatewayCatServiceImpl(RabbitTemplate rabbitTemplate, CatWebClient catWebClient) {
        this.rabbitTemplate = rabbitTemplate;
        this.catWebClient = catWebClient;
    }

    @Override
    public CatDtoGateway createCat(CatDtoMessage catDto) throws DataBaseException {
        CatDtoGateway catDtoGateway = new CatDtoGateway();
        catDtoGateway.setId(catDto.getId());
        catDtoGateway.setName(catDto.getName());
        catDtoGateway.setColour(catDto.getColour());
        catDtoGateway.setBreed(catDto.getBreed());
        catDtoGateway.setDateOfBirth(catDto.getDateOfBirth());
        catDtoGateway.setOwnerId(catDto.getOwnerId());

        rabbitTemplate.convertAndSend(
                "catAddQueue",
                catDto
        );

        return catDtoGateway;
    }

    @Override
    public void makeFriends(Long cat1, Long cat2) throws CatNotFoundException {
        CatDtoClient catDto1 = catWebClient.findCatById(cat1);
        CatDtoClient catDto2 = catWebClient.findCatById(cat2);

        if (catDto1 == null || catDto2 == null) {
            throw new CatNotFoundException("One or both cats not found");
        }

        rabbitTemplate.convertAndSend(
                "catAddFriendQueue",
                new Long[]{cat1, cat2}
        );
    }

    @Override
    public void unfriendCats(Long cat1, Long cat2) throws CatNotFoundException {
        CatDtoClient catDto1 = catWebClient.findCatById(cat1);
        CatDtoClient catDto2 = catWebClient.findCatById(cat2);

        if (catDto1 == null || catDto2 == null) {
            throw new CatNotFoundException("One or both cats not found");
        }

        rabbitTemplate.convertAndSend(
                "catUnfriendQueue",
                new Long[]{cat1, cat2}
        );
    }

    @Override
    public CatDtoGateway getCatById(Long id) throws CatNotFoundException {
        CatDtoClient catDto = catWebClient.findCatById(id);

        CatDtoGateway catDtoGateway = new CatDtoGateway();
        catDtoGateway.setId(catDto.getId());
        catDtoGateway.setName(catDto.getName());
        catDtoGateway.setColour(catDto.getColour());
        catDtoGateway.setBreed(catDto.getBreed());
        catDtoGateway.setDateOfBirth(catDto.getDateOfBirth());
        catDtoGateway.setOwnerId(catDto.getOwnerId());

        return catDtoGateway;
    }

    @Override
    public List<CatDtoGateway> findAllCats() {
        List<CatDtoClient> catsDto = catWebClient.findAllCats();
        return convertToGatewayDtoList(catsDto);
    }

    @Override
    public List<CatDtoGateway> findAllOwnersCats(Long id) {
        List<CatDtoClient> catDtoClients = catWebClient.findAllOwnersCats(id);
        return convertToGatewayDtoList(catDtoClients);
    }

    @Override
    public List<CatDtoGateway> findAllCatFriends(Long id) {
        List<CatDtoClient> friends = catWebClient.findCatsFriends(id);
        return convertToGatewayDtoList(friends);
    }

    @Override
    public void removeCat(Long id) throws CatNotFoundException {
        if (catWebClient.findCatById(id) == null) {
            throw new CatNotFoundException("Cat with this id doesn't exist");
        }

        rabbitTemplate.convertAndSend(
                "catDeleteQueue",
                id
        );
    }

    @Override
    public void removeAllCats() {
        rabbitTemplate.convertAndSend(
                "deleteAllCatsQueue",
                ""
        );
    }

    @Override
    public void updateCat(CatDtoMessage catDto) throws CatNotFoundException {
        rabbitTemplate.convertAndSend(
                "catUpdateQueue",
                catDto
        );
    }

    @Override
    public List<CatDtoGateway> findCats(CatFilter filter, Pageable pageable) {
        List<CatDtoClient> catDtoClients = catWebClient.findCatsWithFilter(filter, pageable).stream().toList();
        return convertToGatewayDtoList(catDtoClients);
    }

    @Override
    public List<CatDtoGateway> findByName(String name) {
        return findCats(new CatFilter(name, null, null, null), null);
    }

    @Override
    public List<CatDtoGateway> findByBreed(String breed) {
        return findCats(new CatFilter(null, null, breed, null), null);
    }

    @Override
    public List<CatDtoGateway> findByColour(Colour colour) {
        return findCats(new CatFilter(null, colour, null, null), null);
    }

    @Override
    public List<CatDtoGateway> findByDateOfBirth(Date date) {
        return findCats(new CatFilter(null, null, null, date), null);
    }

    private List<CatDtoGateway> convertToGatewayDtoList(List<CatDtoClient> catDtos) {
        return catDtos.stream()
                .map(this::convertToGatewayDto)
                .toList();
    }

    private CatDtoGateway convertToGatewayDto(CatDtoClient catDto) {
        CatDtoGateway dto = new CatDtoGateway();
        dto.setId(catDto.getId());
        dto.setName(catDto.getName());
        dto.setColour(catDto.getColour());
        dto.setBreed(catDto.getBreed());
        dto.setDateOfBirth(catDto.getDateOfBirth());
        dto.setOwnerId(catDto.getOwnerId());
        return dto;
    }
}