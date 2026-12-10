package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.dto.ClientDTO;
import tn.esprit.autoloc.dto.ClientRequestDTO;
import tn.esprit.autoloc.dto.ClientReservationsDTO;

public interface IClientService {

    ClientDTO create(ClientRequestDTO request);

    ClientDTO findById(Long id);

    List<ClientDTO> findAll();

    ClientDTO update(Long id, ClientRequestDTO request);

    void deleteById(Long id);

    // ---- Atelier 8 : requete ----

    // Top 5 des clients par nombre de reservations (JPQL)
    List<ClientReservationsDTO> findTop5ClientsParNombreReservations();
}
