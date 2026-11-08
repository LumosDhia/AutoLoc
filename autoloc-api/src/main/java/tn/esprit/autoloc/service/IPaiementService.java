package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.PaiementResponse;

import java.util.List;

public interface IPaiementService {

    PaiementResponse findById(Long id);

    List<PaiementResponse> findAll();
}
