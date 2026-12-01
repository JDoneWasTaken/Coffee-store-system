package my.edu.mckl.finalassignment.service;

import my.edu.mckl.finalassignment.model.BagSize;

import java.util.List;

/**
 * Business operations for managing the bag sizes a coffee product can be sold in.
 */
public interface BagSizeService {

    /** All bag sizes, smallest first. */
    List<BagSize> findAll();

    BagSize findById(Long id);

    BagSize create(BagSize bagSize);

    BagSize update(Long id, BagSize details);

    void delete(Long id);
}
