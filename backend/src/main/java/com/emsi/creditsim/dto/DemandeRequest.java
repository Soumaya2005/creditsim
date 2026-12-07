package com.emsi.creditsim.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

/** Corps JSON d'une nouvelle demande de crédit. */
public record DemandeRequest(
        @NotNull @Positive Double montant,
        @NotNull @Positive Integer dureeMois,
        @NotNull @Positive Double revenusMensuels,
        @NotNull @PositiveOrZero Double chargesMensuelles,
        @NotNull @Positive Integer age,
        @NotBlank String situationPro) {
}
