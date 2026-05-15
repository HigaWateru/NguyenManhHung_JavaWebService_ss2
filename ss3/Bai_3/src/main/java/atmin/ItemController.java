package atmin;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/v1/items")
public class ItemController {

    private final AtomicLong nextId = new AtomicLong(1);
    private final List<Item> items = new ArrayList<>(List.of(new Item(nextId.getAndIncrement(), "Mặt hàng mẫu", 10, 50000.0)));

    // GET by ID: Trả về 200 nếu thấy, 404 nếu không thấy
    @GetMapping(value = "/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<Item> getItemById(@PathVariable Long id) {
        return items.stream()
                .filter(item -> item.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    // POST: Tạo mới, trả về 201 Created
    @PostMapping(consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<Item> createItem(@RequestBody Item item) {
        item.setId(nextId.getAndIncrement());
        items.add(item);
        return ResponseEntity.status(HttpStatus.CREATED).body(item);
    }

    // PUT: Cập nhật, trả về 200 nếu thành công, 404 nếu ID không tồn tại
    @PutMapping("/{id}")
    public ResponseEntity<Item> updateItem(@PathVariable Long id, @RequestBody Item itemUpdates) {
        Optional<Item> existingItem = items.stream()
                .filter(item -> item.getId().equals(id))
                .findFirst();

        if (existingItem.isPresent()) {
            Item item = existingItem.get();
            item.setName(itemUpdates.getName());
            item.setQuantity(itemUpdates.getQuantity());
            item.setPrice(itemUpdates.getPrice());
            return ResponseEntity.ok(item);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    // DELETE: Trả về 204 nếu thành công, 404 nếu ID không tồn tại
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        boolean removed = items.removeIf(item -> item.getId().equals(id));
        if (removed) {
            return ResponseEntity.noContent().build(); // Status 204
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
}