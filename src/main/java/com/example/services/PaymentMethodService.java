package com.example.services;

import com.example.models.PaymentMethod;
import com.example.repositories.PaymentMethodRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@SuppressWarnings("null")
public class PaymentMethodService {

    private final PaymentMethodRepository paymentMethodRepository;
    private final com.example.repositories.PaymentRepository paymentRepository;

    public PaymentMethodService(PaymentMethodRepository paymentMethodRepository, com.example.repositories.PaymentRepository paymentRepository) {
        this.paymentMethodRepository = paymentMethodRepository;
        this.paymentRepository = paymentRepository;
    }

    public List<PaymentMethod> obtenerTodos() {
        return paymentMethodRepository.findAll();
    }

    public Optional<PaymentMethod> obtenerPorId(Integer id) {
        return paymentMethodRepository.findById(id);
    }

    public List<PaymentMethod> obtenerActivos() {
        return paymentMethodRepository.findByActive(true);
    }

    public PaymentMethod crearMetodoPago(PaymentMethod paymentMethod) {
        // Validar que el displayOrder no est\u00e9 en uso
        if (paymentMethodRepository.existsByDisplayOrder(paymentMethod.getDisplayOrder())) {
            throw new IllegalArgumentException(
                    "El orden de visualizaci\u00f3n " + paymentMethod.getDisplayOrder() + " ya est\u00e1 en uso");
        }
        return paymentMethodRepository.save(paymentMethod);
    }

    public PaymentMethod actualizarMetodoPago(Integer id, PaymentMethod paymentMethodActualizado) {
        Optional<PaymentMethod> paymentMethodOpt = paymentMethodRepository.findById(id);
        if (paymentMethodOpt.isPresent()) {
            // Validar que el displayOrder no est\u00e9 en uso por otro m\u00e9todo
            if (paymentMethodRepository.existsByDisplayOrderAndIdNot(paymentMethodActualizado.getDisplayOrder(), id)) {
                throw new IllegalArgumentException("El orden de visualizaci\u00f3n "
                        + paymentMethodActualizado.getDisplayOrder() + " ya est\u00e1 en uso por otro m\u00e9todo de pago");
            }

            PaymentMethod paymentMethod = paymentMethodOpt.get();
            paymentMethod.setName(paymentMethodActualizado.getName());
            paymentMethod.setDescription(paymentMethodActualizado.getDescription());
            paymentMethod.setActive(paymentMethodActualizado.isActive());
            paymentMethod.setDisplayOrder(paymentMethodActualizado.getDisplayOrder());
            return paymentMethodRepository.save(paymentMethod);
        }
        return null;
    }

    public boolean isInUse(Integer id) {
        return paymentRepository.existsByPaymentMethodId(id);
    }

    public boolean eliminarMetodoPago(Integer id) {
        Optional<PaymentMethod> paymentMethodOpt = paymentMethodRepository.findById(id);
        if (paymentMethodOpt.isPresent()) {
            if (isInUse(id)) {
                throw new IllegalArgumentException("El m\u00e9todo de pago est\u00e1 en uso y no puede ser eliminado");
            }
            paymentMethodRepository.delete(paymentMethodOpt.get());
            return true;
        }
        return false;
    }

    public boolean existsByName(String name) {
        return paymentMethodRepository.existsByName(name);
    }

    public PaymentMethod cambiarEstado(Integer id, boolean isActive) {
        Optional<PaymentMethod> paymentMethodOpt = paymentMethodRepository.findById(id);
        if (paymentMethodOpt.isPresent()) {
            PaymentMethod paymentMethod = paymentMethodOpt.get();
            paymentMethod.setActive(isActive);
            return paymentMethodRepository.save(paymentMethod);
        }
        return null;
    }
}


