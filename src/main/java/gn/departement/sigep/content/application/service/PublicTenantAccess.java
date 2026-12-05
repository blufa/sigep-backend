package gn.departement.sigep.content.application.service;

import gn.departement.sigep.common.TenantContext;
import gn.departement.sigep.platform.application.port.in.TenantSettingsUseCases;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

/** Exécute une lecture dans le contexte du tenant "public" (voir {@code
 * TenantSettingsUseCases#getPublic}) — nécessaire pour toute consultation publique (sans
 * authentification, donc sans tenant résolu depuis un JWT) d'une entité filtrée par tenant. Un seul
 * endroit pour ce patron plutôt que de le répéter dans chaque service du module content. */
@Component
class PublicTenantAccess {

    private final TenantSettingsUseCases tenantSettingsUseCases;

    PublicTenantAccess(TenantSettingsUseCases tenantSettingsUseCases) {
        this.tenantSettingsUseCases = tenantSettingsUseCases;
    }

    <T> T call(Supplier<T> block) {
        TenantContext.set(tenantSettingsUseCases.getPublic().id());
        try {
            return block.get();
        } finally {
            TenantContext.clear();
        }
    }
}
