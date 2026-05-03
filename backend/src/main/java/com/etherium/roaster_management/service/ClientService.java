package com.etherium.roaster_management.service;

import com.etherium.roaster_management.entity.Client;
import com.etherium.roaster_management.exception.ResourceNotFoundException;
import com.etherium.roaster_management.repository.ClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClientService {

    @Autowired
    private ClientRepository clientRepository;

    // 1. Admin creates a client
    public Client createClient(Client client) {
        return clientRepository.save(client);
    }

    public void deleteClient(Long id){
        clientRepository.deleteById(id);
    }

    public Page<Client> getAllClients(Pageable pageable) {
        return clientRepository.findAll(pageable);
    }

    // ClientService
    public Client updateClient(Long id, Client client) {
        Client existingClient = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found"));
        existingClient.setName(client.getName());
        existingClient.setAddress(client.getAddress());
        // Set other properties as needed
        return clientRepository.save(existingClient);
    }

}
