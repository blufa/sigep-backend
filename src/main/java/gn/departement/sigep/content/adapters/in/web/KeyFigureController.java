package gn.departement.sigep.content.adapters.in.web;

import gn.departement.sigep.content.adapters.in.web.dto.KeyFigureRequest;
import gn.departement.sigep.content.adapters.in.web.dto.KeyFigureResponse;
import gn.departement.sigep.content.application.port.in.KeyFigureUseCases;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class KeyFigureController {

    private final KeyFigureUseCases useCases;

    public KeyFigureController(KeyFigureUseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping("/api/content/key-figures")
    @PreAuthorize("hasRole('ADMIN')")
    public java.util.List<KeyFigureResponse> list() {
        return useCases.list().stream().map(KeyFigureResponse::from).toList();
    }

    @GetMapping("/api/public/content/key-figures")
    public java.util.List<KeyFigureResponse> listPublic() {
        return useCases.listPublic().stream().map(KeyFigureResponse::from).toList();
    }

    @PostMapping("/api/content/key-figures")
    @PreAuthorize("hasRole('ADMIN')")
    public KeyFigureResponse create(@Valid @RequestBody KeyFigureRequest request) {
        return KeyFigureResponse.from(useCases.create(
                new KeyFigureUseCases.CreateKeyFigureCommand(request.label(), request.value(), request.sortOrder())));
    }

    @PutMapping("/api/content/key-figures/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public KeyFigureResponse update(@PathVariable Long id, @Valid @RequestBody KeyFigureRequest request) {
        return KeyFigureResponse.from(useCases.update(id,
                new KeyFigureUseCases.CreateKeyFigureCommand(request.label(), request.value(), request.sortOrder())));
    }

    @DeleteMapping("/api/content/key-figures/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        useCases.delete(id);
    }
}
