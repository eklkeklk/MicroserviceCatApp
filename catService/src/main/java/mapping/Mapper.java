package mapping;

import dataAccess.dto.CatDto;
import dataAccess.models.Cat;

public class Mapper {

    public CatDto CatAsDto(Cat cat) {
        if (cat == null) {
            return null;
        }

        if (cat.getOwnerId() == null) {
            return new CatDto(cat.getId(), cat.getName(), cat.getDateOfBirth(), cat.getColour(), cat.getBreed(), null);
        }

        return new CatDto(cat.getId(), cat.getName(), cat.getDateOfBirth(), cat.getColour(), cat.getBreed(), cat.getOwnerId());
    }

    public Cat CatAsDao(CatDto catDto) {
        if (catDto == null) {
            return null;
        }

        Cat cat = new Cat();
        cat.setId(catDto.getId());
        cat.setName(catDto.getName());
        cat.setColour(catDto.getColour());
        cat.setBreed(catDto.getBreed());
        cat.setDateOfBirth(catDto.getDateOfBirth());

        return cat;
    }

}
