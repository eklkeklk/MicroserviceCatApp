package services;

import dataAccess.models.Cat;
import cats.CatFilter;
import cats.Colour;
import dataAccess.dto.CatDto;
import dataAccess.repositories.CatRepository;
import exceptions.CatNotFoundException;
import exceptions.DataBaseException;
import exceptions.OwnerNotFoundException;
import jakarta.persistence.EntityNotFoundException;
import mapping.Mapper;
import messaging.CatDtoMessage;
import messaging.OwnerDtoMessage;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@EnableRabbit
public class CatServiceImpl implements CatService {

    private final CatRepository catRepository;
    private final RabbitTemplate rabbitTemplate;
    private final Mapper mapper = new Mapper();

    @Autowired
    public CatServiceImpl(CatRepository catRepository, RabbitTemplate rabbitTemplate) {
        this.catRepository = catRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = "catAddQueue")
    @Override
    @Transactional
    public CatDto createCat(CatDto catDto) throws DataBaseException {
        System.out.println("Received cat in service: " + catDto.getId());
        try {
            Cat cat = mapper.CatAsDao(catDto);
            Cat savedCat = catRepository.save(cat);
            return mapper.CatAsDto(savedCat);
        } catch (DataAccessException e) {
            throw new DataBaseException(e.getMessage());
        }
    }

    @RabbitListener(queues = "catAddFriendQueue")
    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or @catService.isOwner(#cat1, authentication.name)")
    public void makeFriends(Long cat1, Long cat2) throws CatNotFoundException {
        Optional<Cat> catOne = catRepository.findById(cat1);
        Optional<Cat> catTwo = catRepository.findById(cat2);

        if (catOne.isEmpty()) {
            throw new CatNotFoundException("First cat not found");
        }
        if (catTwo.isEmpty()) {
            throw new CatNotFoundException("Second cat not found");
        }

        catOne.get().setCatFriend(catTwo.orElse(null));
        catTwo.get().setCatFriend(catOne.orElse(null));
    }

    @RabbitListener(queues = "catUnfriendQueue")
    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or @catService.isOwner(#cat1, authentication.name)")
    public void unfriendCats(Long cat1, Long cat2) throws CatNotFoundException {
        Optional<Cat> catOne = catRepository.findById(cat1);
        Optional<Cat> catTwo = catRepository.findById(cat2);

        if (catOne.isEmpty()) {
            throw new CatNotFoundException("First cat not found");
        }
        if (catTwo.isEmpty()) {
            throw new CatNotFoundException("Second cat not found");
        }

        catOne.get().unfriendCats(catTwo.orElse(null));
        catTwo.get().unfriendCats(catOne.orElse(null));
    }

    @Override
    public CatDto getCatById(Long id) throws CatNotFoundException {
        return catRepository.findById(id)
                .map(mapper::CatAsDto)
                .orElseThrow(() -> new CatNotFoundException("Cat not found"));
    }

    @Override
    public List<CatDto> findAllCats() {
        return catRepository.findAll()
                .stream()
                .map(mapper::CatAsDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<CatDto> findAllCatFriends(Long id) {
        return catRepository.getAllFriendsById(id)
                .stream()
                .map(mapper::CatAsDto)
                .collect(Collectors.toList());
    }

    @RabbitListener(queues = "catDeleteQueue")
    @Override
    @PreAuthorize("hasRole('ADMIN') or @catService.isOwner(#id, authentication.name)")
    public void removeCat(Long id) {
        catRepository.deleteById(id);
    }

    @RabbitListener(queues = "deleteAllCatsQueue")
    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public void removeAllCats() {
        catRepository.deleteAll();
    }

    @RabbitListener(queues = "catUpdateQueue")
    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or @catService.isOwner(#catDto.id, authentication.name)")
    public void updateCat(CatDto catDto) throws CatNotFoundException, OwnerNotFoundException {
        Cat cat = catRepository.findById(catDto.getId())
                .orElseThrow(() -> new CatNotFoundException("Cat not found"));

        if (catDto.getOwnerId() == null && cat.getOwnerId() != null) {
            cat.setOwnerId(null);
        }

        if (catDto.getOwnerId() != null) {
            OwnerDtoMessage verifiedOwner = verifyOwnerViaRabbitMQ(catDto.getOwnerId());
            if (verifiedOwner == null) {
                throw new OwnerNotFoundException("Owner not found");
            }
            cat.setOwnerId(verifiedOwner.getId());
        }

        cat.setName(catDto.getName());
        cat.setBreed(catDto.getBreed());
        cat.setColour(catDto.getColour());
        cat.setDateOfBirth(catDto.getDateOfBirth());
    }

    @Override
    public List<CatDto> findCats(CatFilter filter, Pageable pageable) {
        Specification<Cat> spec = Specification.where(null);

        if (filter.getName() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("name"), filter.getName()));
        }

        if (filter.getBreed() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("breed"), filter.getBreed()));
        }

        if (filter.getColour() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("colour"), filter.getColour()));
        }

        if (filter.getDateOfBirth() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("dateOfBirth"), filter.getDateOfBirth()));
        }

        return catRepository.findAll(spec, pageable)
                .stream()
                .map(mapper::CatAsDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<CatDto> findByName(String name) {
        return catRepository.findByName(name)
                .stream()
                .map(mapper::CatAsDto)
                .toList();
    }

    @Override
    public List<CatDto> findByBreed(String breed) {
        return catRepository.findByBreed(breed)
                .stream()
                .map(mapper::CatAsDto)
                .toList();
    }

    @Override
    public List<CatDto> findByColour(Colour colour) {
        return catRepository.findByColour(colour)
                .stream()
                .map(mapper::CatAsDto)
                .toList();
    }

    @Override
    public List<CatDto> findByDateOfBirth(Date date) {
        return catRepository.findByDateOfBirth(date)
                .stream()
                .map(mapper::CatAsDto)
                .toList();
    }

    @Override
    public boolean isOwner(Long catId, String owner) throws OwnerNotFoundException {
        Cat cat = catRepository.findById(catId)
                .orElseThrow(() -> new EntityNotFoundException("Cat not found"));

        if (cat.getOwnerId() == null) {
            return false;
        }

        OwnerDtoMessage verifiedOwner = verifyOwnerViaRabbitMQ(cat.getOwnerId());
        if (verifiedOwner == null) {
            throw new OwnerNotFoundException("Owner not found");
        }

        return verifiedOwner.getName().equals(owner);
    }

    private OwnerDtoMessage verifyOwnerViaRabbitMQ(Long ownerId) throws OwnerNotFoundException {
        if (ownerId == null) {
            return null;
        }

        String correlationId = UUID.randomUUID().toString();
        String replyQueue = "ownerVerificationQueue";

        try {
            rabbitTemplate.convertAndSend(
                    "ownerVerificationQueue",
                    new OwnerDtoMessage(ownerId),
                    message -> {
                        message.getMessageProperties().setReplyTo(replyQueue);
                        message.getMessageProperties().setCorrelationId(correlationId);
                        return message;
                    }
            );

            OwnerDtoMessage response = (OwnerDtoMessage)
                    rabbitTemplate.receiveAndConvert(replyQueue, 5000);

            if (response == null || response.getId() == null) {
                throw new OwnerNotFoundException("Owner verification timeout or invalid response");
            }

            return response;
        } catch (Exception e) {
            throw new OwnerNotFoundException("Error during owner verification: " + e.getMessage());
        }
    }
}