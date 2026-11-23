package aiproject.entity;

import java.util.List;

public record OrderView(Long id, String customerEmail, List<ItemView> items) {

}
