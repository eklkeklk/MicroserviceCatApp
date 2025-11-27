package controllers;

import cats.CatFilter;
import cats.Colour;
import dataAccess.dto.CatDtoGateway;
import exceptions.CatNotFoundException;
import exceptions.DataBaseException;
import messaging.CatDtoMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import services.GatewayCatService;

import java.sql.Date;
import java.util.List;

@RestController
@RequestMapping("/cats")
public class GatewayCatController {

    private final GatewayCatService catService;

    @Autowired
    public GatewayCatController(GatewayCatService catService) {
        this.catService = catService;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public CatDtoGateway createCat(@Validated @RequestBody CatDtoMessage catDto) throws DataBaseException {
        return catService.createCat(catDto);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public CatDtoGateway findCatById(@PathVariable(name = "id") Long id) throws CatNotFoundException {
        return catService.getCatById(id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public void deleteCat(@PathVariable Long id) throws CatNotFoundException {
        if (id != null) {
            catService.removeCat(id);
        }
    }

    @DeleteMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteAllCats() {
        catService.removeAllCats();
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public void updateCat(@Validated @RequestBody CatDtoMessage cat) throws CatNotFoundException {
        if (cat != null) {
            catService.updateCat(cat);
        }
    }

    @GetMapping("/{id}/friends")
    @PreAuthorize("isAuthenticated()")
    public List<CatDtoGateway> findCatFriends(@PathVariable(name = "id") Long id) {
        return catService.findAllCatFriends(id);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<CatDtoGateway> getAllCats(
            @RequestParam(required = false) Colour colour,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String breed,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date date,
            @RequestParam(required = false, defaultValue = "20") Integer size,
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "name,asc") String sortType) {

        CatFilter filter = new CatFilter();
        filter.setColour(colour);
        filter.setName(name);
        filter.setBreed(breed);
        filter.setDateOfBirth(date);

        Sort.Direction direction = sortType.contains("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        String property = sortType.split(",")[0];

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, property));

        return catService.findCats(filter, pageable);
    }
}
