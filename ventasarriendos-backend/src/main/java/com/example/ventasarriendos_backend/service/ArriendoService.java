package com.example.ventasarriendos_backend.service;

import com.example.ventasarriendos_backend.entity.Arriendo;
import com.example.ventasarriendos_backend.repository.ArriendoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ArriendoService {
    @Autowired
    private ArriendoRepository arriendoRepository;

    public List<Arriendo> getAllArriendos() {
        return arriendoRepository.findAll();
    }

    public List<Arriendo> getArriendosDisponibles() {
        return arriendoRepository.findByDisponibleTrue();
    }

    public Optional<Arriendo> getArriendoById(Integer id) {
        return arriendoRepository.findById(id);
    }

    public Arriendo saveArriendo(Arriendo arriendo) {
        return arriendoRepository.save(arriendo);
    }

    public void deleteArriendo(Integer id) {
        arriendoRepository.deleteById(id);
    }
}