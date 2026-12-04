package es.sescam.servidor.repository;

import java.util.List;
import java.util.Optional;

import es.sescam.servidor.model.Doctor;

public interface DoctorRepository {

    List<Doctor> findAll();

    Optional<Doctor> findById(Long id);

    /**
     * Busca un doctor por su DNI.
     *
     * @param dni DNI del doctor
     * @return doctor encontrado o {@link Optional#empty()} si no existe
     */
    Optional<Doctor> findByDni(String dni);

    Doctor save(Doctor doctor);
}
