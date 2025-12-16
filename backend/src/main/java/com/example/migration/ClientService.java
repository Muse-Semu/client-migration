package com.example.migration;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClientService {
    private final List<Client> clients = new ArrayList<>();

    public ClientService() {
        // Initialize with dummy data
        clients.add(new Client("1", "Alice Smith", "alice@example.com", false));
        clients.add(new Client("2", "Bob Jones", "bob@example.com", false));
        clients.add(new Client("3", "Charlie Brown", "charlie@example.com", false));
        clients.add(new Client("4", "David Lee", "david@example.com", false));
    }

    public List<Client> getLegacyClients() {
        return clients.stream()
                .filter(c -> !c.isMigrated())
                .collect(Collectors.toList());
    }

    public List<Client> getNewClients() {
        return clients.stream()
                .filter(Client::isMigrated)
                .collect(Collectors.toList());
    }

    public void migrateClient(String id) {
        clients.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .ifPresent(c -> {
                    if (!c.isMigrated()) {
                        c.setMigrated(true);
                        System.out.println("Migrated client " + id + " successfully");
                    } else {
                        System.out.println("Client " + id + " is already migrated");
                    }
                });
    }

    public void migrateClients(List<String> ids) {
        ids.forEach(this::migrateClient);
    }
}
