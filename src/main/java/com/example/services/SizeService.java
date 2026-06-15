package com.example.services;

import com.example.models.Size;
import com.example.repositories.SizeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@SuppressWarnings("null")
public class SizeService {

    private final SizeRepository sizeRepository;

    public SizeService(SizeRepository sizeRepository) {
        this.sizeRepository = sizeRepository;
    }

    public List<Size> listarSizes() {
        return sizeRepository.findAll();
    }

    public Optional<Size> obtenerPorId(Integer id) {
        return sizeRepository.findById(id);
    }

    public Size crearSize(Size size) {
        if (sizeRepository.existsByName(size.getName())) {
            throw new IllegalArgumentException("Ya existe un tama\u00f1o con ese nombre");
        }
        return sizeRepository.save(size);
    }

    public Size actualizarSize(Integer id, Size size) {
        Size existingSize = sizeRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Size no encontrado"));
            
        existingSize.setName(size.getName());
        existingSize.setExtraCost(size.getExtraCost());
        existingSize.setDescription(size.getDescription());
        existingSize.setDisplayOrder(size.getDisplayOrder());
        
        return sizeRepository.save(existingSize);
    }

    public void eliminarSize(Integer id) {
        Optional<Size> sizeOpt = sizeRepository.findById(id);
        if (sizeOpt.isEmpty()) {
            throw new IllegalArgumentException("Size no encontrado");
        }
        Size size = sizeOpt.get();
        size.setDeletedAt(java.time.LocalDateTime.now());
        sizeRepository.save(size);
    }
}



