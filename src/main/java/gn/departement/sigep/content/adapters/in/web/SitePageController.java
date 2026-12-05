package gn.departement.sigep.content.adapters.in.web;

import gn.departement.sigep.content.adapters.in.web.dto.SitePageRequest;
import gn.departement.sigep.content.adapters.in.web.dto.SitePageResponse;
import gn.departement.sigep.content.application.port.in.SitePageUseCases;
import gn.departement.sigep.content.domain.PageKey;
import gn.departement.sigep.content.domain.SitePage;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class SitePageController {

    private final SitePageUseCases useCases;

    public SitePageController(SitePageUseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping("/api/content/pages")
    @PreAuthorize("hasRole('ADMIN')")
    public List<SitePageResponse> list() {
        return useCases.list().stream().map(SitePageResponse::from).toList();
    }

    @PutMapping("/api/content/pages/{pageKey}")
    @PreAuthorize("hasRole('ADMIN')")
    public SitePageResponse upsert(@PathVariable PageKey pageKey, @RequestBody SitePageRequest request) {
        return SitePageResponse.from(useCases.upsert(pageKey, request.title(), request.body(), request.imageAssetId()));
    }

    @GetMapping("/api/public/content/pages/{pageKey}")
    public ResponseEntity<SitePageResponse> getPublic(@PathVariable PageKey pageKey) {
        SitePage sitePage = useCases.getPublic(pageKey);
        return sitePage != null ? ResponseEntity.ok(SitePageResponse.from(sitePage)) : ResponseEntity.notFound().build();
    }
}
