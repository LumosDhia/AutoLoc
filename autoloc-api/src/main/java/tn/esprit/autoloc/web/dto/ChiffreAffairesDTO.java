package tn.esprit.autoloc.web.dto;

import java.math.BigDecimal;

public record ChiffreAffairesDTO(Long idAgence, String agence, BigDecimal chiffreAffaires) {
}
