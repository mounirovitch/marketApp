package com.market.client;

import com.market.common.exception.BusinessException;
import com.market.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service de gestion des clients : CRUD complet.
 * Sert de référence "propre" (séparation controller / service / repository)
 * que les candidats peuvent prendre comme modèle pour les autres entités.
 */
@Service
@Transactional
public class ClientService {

    private final ClientRepository repository;

    public ClientService(ClientRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ClientDto> findAll() {
        return repository.findAll().stream().map(ClientDto::from).toList();
    }

    @Transactional(readOnly = true)
    public ClientDto findById(Long id) {
        return repository.findById(id)
                .map(ClientDto::from)
                .orElseThrow(() -> ResourceNotFoundException.of("Client", id));
    }

    public ClientDto create(ClientRequest request) {
        if (repository.existsByEmail(request.email())) {
            throw new BusinessException("Un client existe déjà avec l'email " + request.email());
        }
        Client client = new Client();
        client.setNom(request.nom());
        client.setPrenom(request.prenom());
        client.setEmail(request.email());
        client.setTelephone(request.telephone());
        client.setAdresse(request.adresse());
        return ClientDto.from(repository.save(client));
    }

    public ClientDto update(Long id, ClientRequest request) {
        Client client = repository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Client", id));
        client.setNom(request.nom());
        client.setPrenom(request.prenom());
        client.setEmail(request.email());
        client.setTelephone(request.telephone());
        client.setAdresse(request.adresse());
        return ClientDto.from(repository.save(client));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw ResourceNotFoundException.of("Client", id);
        }
        repository.deleteById(id);
    }
}
