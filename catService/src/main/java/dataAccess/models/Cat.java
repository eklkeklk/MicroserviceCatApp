package dataAccess.models;

import cats.Colour;
import jakarta.persistence.*;
import lombok.Data;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@Table(name = "cats")
public class Cat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    private String name;

    @Temporal(TemporalType.DATE)
    private Date dateOfBirth;

    @Enumerated(EnumType.STRING)
    private Colour colour;

    @Column(name = "breed")
    private String breed;

    @Column(name = "owner_id")
    private Long ownerId;

    @ManyToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinTable(
            name = "friends",
            joinColumns = {@JoinColumn(name = "cat_id", referencedColumnName = "id")},
            inverseJoinColumns = {@JoinColumn(name = "friend_id", referencedColumnName = "id")}
    )
    private List<Cat> catFriends = new ArrayList<>();

    public Cat(String name, Date dateOfBirth, Colour colour, String breed, Long owner) {
        this.name = name;
        this.dateOfBirth = dateOfBirth;
        this.breed = breed;
        this.colour = colour;
        this.ownerId = owner;
    }

    public Cat(Long id, String name, Date dateOfBirth, Colour colour, String breed, Long owner) {
        this.id = id;
        this.name = name;
        this.breed = breed;
        this.dateOfBirth = dateOfBirth;
        this.colour = colour;
        this.ownerId = owner;
    }

    public Cat() {}

    public void setCatFriend(Cat friend) {
        if (!catFriends.contains(friend)) {
            this.catFriends.add(friend);
        }
    }

    public void unfriendCats(Cat friend) {
        if (catFriends.contains(friend)) {
            this.catFriends.remove(friend);
        }
    }

}
