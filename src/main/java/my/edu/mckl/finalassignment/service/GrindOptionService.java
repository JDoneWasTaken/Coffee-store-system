package my.edu.mckl.finalassignment.service;

import my.edu.mckl.finalassignment.model.GrindOption;

import java.util.List;

/**
 * Business operations for managing the grind styles a customer can choose from.
 */
public interface GrindOptionService {

    /** All grind options, sorted by name. */
    List<GrindOption> findAll();

    GrindOption findById(Long id);

    GrindOption create(GrindOption grindOption);

    GrindOption update(Long id, GrindOption details);

    void delete(Long id);
}
