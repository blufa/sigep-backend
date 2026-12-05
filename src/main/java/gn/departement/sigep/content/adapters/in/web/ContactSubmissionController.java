package gn.departement.sigep.content.adapters.in.web;

import gn.departement.sigep.content.adapters.in.web.dto.ContactSubmissionRequest;
import gn.departement.sigep.content.adapters.in.web.dto.ContactSubmissionResponse;
import gn.departement.sigep.content.application.port.in.ContactSubmissionUseCases;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ContactSubmissionController {

    private final ContactSubmissionUseCases useCases;

    public ContactSubmissionController(ContactSubmissionUseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping("/api/content/contact-submissions")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ContactSubmissionResponse> list() {
        return useCases.list().stream().map(ContactSubmissionResponse::from).toList();
    }

    @PostMapping("/api/public/content/contact-submissions")
    public ContactSubmissionResponse submit(@Valid @RequestBody ContactSubmissionRequest request) {
        return ContactSubmissionResponse.from(useCases.submit(new ContactSubmissionUseCases.SubmitContactSubmissionCommand(
                request.name(), request.email(), request.phone(), request.subject(), request.message())));
    }

    @DeleteMapping("/api/content/contact-submissions/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        useCases.delete(id);
    }
}
