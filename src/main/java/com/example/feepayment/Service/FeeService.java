package com.example.feepayment.Service;

import com.example.feepayment.Entity.FeeStructure;
import java.util.List;

public interface FeeService {
    FeeStructure saveFeeStructure(FeeStructure feeStructure);
    FeeStructure getFeeStructureById(Long id);
    List<FeeStructure> getAllFeeStructures();
    void deleteFeeStructure(Long id);
}
