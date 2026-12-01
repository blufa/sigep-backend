package gn.departement.sigep.iam.adapters.in.web.dto;

import gn.departement.sigep.iam.domain.Role;
import jakarta.validation.constraints.NotNull;

public record UpdateRoleRequest(
        @NotNull(message = "Le rôle est requis") Role role
) {
}
