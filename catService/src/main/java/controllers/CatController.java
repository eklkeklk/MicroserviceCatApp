package controllers;

import cats.CatFilter;
import cats.Colour;
import dataAccess.dto.CatDto;
import exceptions.CatNotFoundException;
import exceptions.DataBaseException;
import exceptions.OwnerNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import services.CatService;

import java.sql.Date;
import java.util.List;

@RestController
@RequestMapping("/cats")
public class CatController {

    private final CatService catService;

    @Autowired
    public CatController(CatService catService) {
        this.catService = catService;
    }

    @PostMapping
    public CatDto createCat(@Validated @RequestBody CatDto catDto) throws DataBaseException {
        return catService.createCat(catDto);
    }

    @GetMapping("/{id}")
    public CatDto findCatById(@PathVariable(name = "id") Long id) throws CatNotFoundException {
        return catService.getCatById(id);
    }

    @DeleteMapping("/{id}")
    public void deleteCat(@PathVariable Long id) {
        if (id != null) {
            catService.removeCat(id);
        }
    }

    @DeleteMapping("/all")
    public void deleteAllCats() {
        catService.removeAllCats();
    }

    @PutMapping("/{id}")
    public void updateCat(@Validated @RequestBody CatDto cat) throws CatNotFoundException, OwnerNotFoundException {
        if (cat != null) {
            catService.updateCat(cat);
        }
    }

    @GetMapping("/{id}/friends")
    public List<CatDto> findCatFriends(@PathVariable(name = "id") Long id) {
        return catService.findAllCatFriends(id);
    }

    @GetMapping
    public List<CatDto> getAllCats(
            @RequestParam(required = false) Colour colour,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String breed,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date date,
            @PageableDefault(sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {

        CatFilter filter = new CatFilter();
        filter.setColour(colour);
        filter.setName(name);
        filter.setBreed(breed);
        filter.setDateOfBirth(date);

        return catService.findCats(filter, pageable);
    }

}