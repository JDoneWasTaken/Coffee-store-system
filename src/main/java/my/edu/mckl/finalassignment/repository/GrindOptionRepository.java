package my.edu.mckl.finalassignment.repository;

import my.edu.mckl.finalassignment.model.GrindOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GrindOptionRepository extends JpaRepository<GrindOption, Long> {

    Optional<GrindOption> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);
}
