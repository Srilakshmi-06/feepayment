package com.example.feepayment.Service;

import com.example.feepayment.Entity.FeeStructure;
import com.example.feepayment.Repository.FeeStructureRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FeeServiceImpl implements FeeService {

    private final FeeStructureRepository feeStructureRepository;

    public FeeServiceImpl(FeeStructureRepository feeStructureRepository) {
        this.feeStructureRepository = feeStructureRepository;
    }

    @Override
    public FeeStructure saveFeeStructure(FeeStructure feeStructure) {
        return feeStructureRepository.save(feeStructure);
    }

    @Override
    public FeeStructure getFeeStructureById(Long id) {
        return feeStructureRepository.findById(id).orElse(null);
    }

    @Override
    public List<FeeStructure> getAllFeeStructures() {
        return feeStructureRepository.findAll();
    }

    @Override
    public void deleteFeeStructure(Long id) {
        feeStructureRepository.deleteById(id);
    }
}
