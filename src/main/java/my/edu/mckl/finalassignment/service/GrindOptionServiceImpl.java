package my.edu.mckl.finalassignment.service;

import my.edu.mckl.finalassignment.exception.DuplicateResourceException;
import my.edu.mckl.finalassignment.exception.ResourceInUseException;
import my.edu.mckl.finalassignment.exception.ResourceNotFoundException;
import my.edu.mckl.finalassignment.model.GrindOption;
import my.edu.mckl.finalassignment.repository.GrindOptionRepository;
import my.edu.mckl.finalassignment.repository.OrderItemRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GrindOptionServiceImpl implements GrindOptionService {

    private final GrindOptionRepository grindOptionRepository;
    private final OrderItemRepository orderItemRepository;

    public GrindOptionServiceImpl(GrindOptionRepository grindOptionRepository, OrderItemRepository orderItemRepository) {
        this.grindOptionRepository = grindOptionRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<GrindOption> findAll() {
        return grindOptionRepository.findAll(Sort.by("grindId"));
    }

    @Override
    @Transactional(readOnly = true)
    public GrindOption findById(Long id) {
        return grindOptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grind option", id));
    }

    @Override
    public GrindOption create(GrindOption grindOption) {
        grindOption.setGrindId(null); // always insert a new row, never overwrite one
        grindOption.setName(normalizeName(grindOption.getName()));

        if (grindOptionRepository.existsByNameIgnoreCase(grindOption.getName())) {
            throw new DuplicateResourceException("A grind option named " + grindOption.getName() + " already exists.");
        }
        return grindOptionRepository.save(grindOption);
    }

    @Override
    public GrindOption update(Long id, GrindOption details) {
        GrindOption existing = findById(id);
        String name = normalizeName(details.getName());

        if (grindOptionRepository.existsByNameIgnoreCaseAndGrindIdNot(name, id)) {
            throw new DuplicateResourceException("A grind option named " + name + " already exists.");
        }

        existing.setName(name);
        return grindOptionRepository.save(existing);
    }

    @Override
    public void delete(Long id) {
        GrindOption existing = findById(id);

        if (orderItemRepository.existsByGrindOptionGrindId(id)) {
            throw new ResourceInUseException("Grind option " + existing.getName()
                    + " cannot be deleted because it is used by existing orders.");
        }
        grindOptionRepository.delete(existing);
    }

    private String normalizeName(String name) {
        return name == null ? null : name.trim();
    }
}
