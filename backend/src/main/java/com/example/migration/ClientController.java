package com.example.migration;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173") // Allow Vue dev server
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping("/legacy/clients")
    public List<Client> getLegacyClients() {
        return clientService.getLegacyClients();
    }

    @GetMapping("/new/clients")
    public List<Client> getNewClients() {
        return clientService.getNewClients();
    }

    @PostMapping("/migrate/{id}")
    public void migrateClient(@PathVariable String id) {
        clientService.migrateClient(id);
    }

    @PostMapping("/migrate/batch")
    public void migrateClients(@RequestBody List<String> ids) {
        clientService.migrateClients(ids);
    }
}
