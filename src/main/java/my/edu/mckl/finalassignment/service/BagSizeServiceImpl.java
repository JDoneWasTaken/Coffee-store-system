package my.edu.mckl.finalassignment.service;

import my.edu.mckl.finalassignment.exception.DuplicateResourceException;
import my.edu.mckl.finalassignment.exception.ResourceInUseException;
import my.edu.mckl.finalassignment.exception.ResourceNotFoundException;
import my.edu.mckl.finalassignment.model.BagSize;
import my.edu.mckl.finalassignment.repository.BagSizeRepository;
import my.edu.mckl.finalassignment.repository.OrderItemRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BagSizeServiceImpl implements BagSizeService {

    private final BagSizeRepository bagSizeRepository;
    private final OrderItemRepository orderItemRepository;

    public BagSizeServiceImpl(BagSizeRepository bagSizeRepository, OrderItemRepository orderItemRepository) {
        this.bagSizeRepository = bagSizeRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BagSize> findAll() {
        return bagSizeRepository.findAll(Sort.by("bagSizeId"));
    }

    @Override
    @Transactional(readOnly = true)
    public BagSize findById(Long id) {
        return bagSizeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bag size", id));
    }

    @Override
    public BagSize create(BagSize bagSize) {
        bagSize.setBagSizeId(null); // always insert a new row, never overwrite one

        if (bagSizeRepository.existsByWeightGrams(bagSize.getWeightGrams())) {
            throw new DuplicateResourceException("A bag size of " + bagSize.getDisplayLabel() + " already exists.");
        }
        return bagSizeRepository.save(bagSize);
    }

    @Override
    public BagSize update(Long id, BagSize details) {
        BagSize existing = findById(id);

        if (bagSizeRepository.existsByWeightGramsAndBagSizeIdNot(details.getWeightGrams(), id)) {
            throw new DuplicateResourceException("A bag size of " + details.getDisplayLabel() + " already exists.");
        }

        existing.setWeightGrams(details.getWeightGrams());
        existing.setPriceMultiplier(details.getPriceMultiplier());
        return bagSizeRepository.save(existing);
    }

    @Override
    public void delete(Long id) {
        BagSize existing = findById(id);

        if (orderItemRepository.existsByBagSizeBagSizeId(id)) {
            throw new ResourceInUseException("Bag size " + existing.getDisplayLabel()
                    + " cannot be deleted because it is used by existing orders.");
        }
        bagSizeRepository.delete(existing);
    }
}
