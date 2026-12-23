package model;

import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Visitor {

    private String name;
    private String surname;
    private String phone;
    private boolean subscribed;
    private List<Book> favoriteBooks = new ArrayList<>();

    public int favoriteCount() {
        return favoriteBooks == null ? 0 : favoriteBooks.size();
    }

    public String fullName() {
        return name + " " + surname;
    }
}
