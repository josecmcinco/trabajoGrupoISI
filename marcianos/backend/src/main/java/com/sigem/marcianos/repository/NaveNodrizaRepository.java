package com.sigem.marcianos.repository;

import com.sigem.marcianos.domain.model.NaveNodriza;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NaveNodrizaRepository extends JpaRepository<NaveNodriza, Long> {

    List<NaveNodriza> findAllByOrderByIdNaveNodrizaAsc();
}
