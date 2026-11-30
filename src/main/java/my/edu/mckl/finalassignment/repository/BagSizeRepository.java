package my.edu.mckl.finalassignment.repository;

import my.edu.mckl.finalassignment.model.BagSize;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BagSizeRepository extends JpaRepository<BagSize, Long> {

    Optional<BagSize> findByWeightGrams(Integer weightGrams);

    List<BagSize> findAllByOrderByWeightGramsAsc();
}
