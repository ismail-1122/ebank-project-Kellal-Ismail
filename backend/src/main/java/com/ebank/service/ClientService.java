package com.ebank.service;

import com.ebank.dto.ClientRequest;
import com.ebank.dto.ClientResponse;
import com.ebank.entity.Client;
import com.ebank.entity.User;
import com.ebank.exception.BusinessException;
import com.ebank.repository.ClientRepository;
import com.ebank.repository.UserRepository;
import com.ebank.util.RibValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ClientService {
    
    @Autowired
    private ClientRepository clientRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private EmailService emailService;
    
    /**
     * UC-2: Ajouter un nouveau client
     * RG_4: Le numéro d'identité doit être unique
     * RG_5: Le nom, le prénom, la date anniversaire, l'adresse mail et l'adresse postale sont obligatoires
     * RG_6: L'adresse mail doit être unique
     * RG_7: L'application enverra un mail au client en lui communiquant son login et son mot de passe
     */
    public ClientResponse createClient(ClientRequest request) {
        // RG_4: Vérifier l'unicité du numéro d'identité
        if (clientRepository.existsByNumeroIdentite(request.getNumeroIdentite())) {
            throw new BusinessException("Le numéro d'identité existe déjà");
        }
        
        // RG_6: Vérifier l'unicité de l'adresse mail
        if (clientRepository.existsByAdresseMail(request.getAdresseMail())) {
            throw new BusinessException("L'adresse mail existe déjà");
        }
        
        // RG_5: Les validations @NotBlank et @NotNull dans le DTO garantissent que les champs sont obligatoires
        
        // Créer le client
        Client client = new Client();
        client.setNom(request.getNom());
        client.setPrenom(request.getPrenom());
        client.setNumeroIdentite(request.getNumeroIdentite());
        client.setDateAnniversaire(request.getDateAnniversaire());
        client.setAdresseMail(request.getAdresseMail());
        client.setAdressePostale(request.getAdressePostale());
        
        client = clientRepository.save(client);
        
        // Générer le login et le mot de passe
        String login = generateLogin(client);
        String password = generatePassword();
        
        // Afficher les identifiants dans les logs pour faciliter les tests
        System.out.println("========================================");
        System.out.println("CLIENT CRÉÉ - IDENTIFIANTS DE CONNEXION");
        System.out.println("========================================");
        System.out.println("Client: " + client.getPrenom() + " " + client.getNom());
        System.out.println("Numéro d'identité: " + client.getNumeroIdentite());
        System.out.println("Login: " + login);
        System.out.println("Password: " + password);
        System.out.println("========================================");
        
        // Créer l'utilisateur avec le rôle CLIENT (RG_1: mot de passe crypté)
        User user = new User();
        user.setLogin(login);
        user.setPassword(passwordEncoder.encode(password)); // RG_1: Cryptage du mot de passe
        user.setRole(User.Role.CLIENT);
        user.setClient(client);
        userRepository.save(user);
        
        // RG_7: Envoyer un email avec le login et le mot de passe
        emailService.sendLoginCredentials(client.getAdresseMail(), login, password);
        
        return mapToResponse(client);
    }
    
    public List<ClientResponse> getAllClients() {
        return clientRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public ClientResponse getClientById(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Client non trouvé"));
        return mapToResponse(client);
    }
    
    public ClientResponse getClientByNumeroIdentite(String numeroIdentite) {
        Client client = clientRepository.findByNumeroIdentite(numeroIdentite)
                .orElseThrow(() -> new BusinessException("Client non trouvé avec le numéro d'identité: " + numeroIdentite));
        return mapToResponse(client);
    }
    
    private String generateLogin(Client client) {
        // Générer un login basé sur le nom et prénom
        String base = (client.getPrenom() + "." + client.getNom()).toLowerCase()
                .replaceAll("[^a-z0-9]", "");
        
        // Vérifier l'unicité
        String login = base;
        int counter = 1;
        while (userRepository.existsByLogin(login)) {
            login = base + counter;
            counter++;
        }
        
        return login;
    }
    
    private String generatePassword() {
        // Générer un mot de passe aléatoire de 12 caractères
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder password = new StringBuilder();
        java.util.Random random = new java.util.Random();
        for (int i = 0; i < 12; i++) {
            password.append(chars.charAt(random.nextInt(chars.length())));
        }
        return password.toString();
    }
    
    private ClientResponse mapToResponse(Client client) {
        ClientResponse response = new ClientResponse();
        response.setId(client.getId());
        response.setNom(client.getNom());
        response.setPrenom(client.getPrenom());
        response.setNumeroIdentite(client.getNumeroIdentite());
        response.setDateAnniversaire(client.getDateAnniversaire());
        response.setAdresseMail(client.getAdresseMail());
        response.setAdressePostale(client.getAdressePostale());
        response.setCreatedAt(client.getCreatedAt());
        return response;
    }
}

