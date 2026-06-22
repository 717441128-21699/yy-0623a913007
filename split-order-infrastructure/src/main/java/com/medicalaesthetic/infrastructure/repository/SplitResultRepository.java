package com.medicalaesthetic.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medicalaesthetic.domain.dto.SplitResultQueryDTO;
import com.medicalaesthetic.domain.entity.SplitResult;
import com.medicalaesthetic.domain.entity.SplitResultDetail;
import com.medicalaesthetic.infrastructure.mapper.SplitResultDetailMapper;
import com.medicalaesthetic.infrastructure.mapper.SplitResultMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SplitResultRepository {

    private final SplitResultMapper splitResultMapper;
    private final SplitResultDetailMapper splitResultDetailMapper;

    @Transactional(rollbackFor = Exception.class)
    public void saveSplitResultWithDetails(SplitResult result, List<SplitResultDetail> details) {
        splitResultMapper.insert(result);
        if (details != null && !details.isEmpty()) {
            String splitNo = result.getSplitNo();
            details.forEach(d -> {
                d.setSplitNo(splitNo);
                d.setOrderCode(result.getOrderCode());
            });
            details.forEach(splitResultDetailMapper::insert);
        }
    }

    public Optional<SplitResult> findBySplitNo(String splitNo) {
        SplitResult result = splitResultMapper.selectOne(
                new LambdaQueryWrapper<SplitResult>().eq(SplitResult::getSplitNo, splitNo)
        );
        return Optional.ofNullable(result);
    }

    public List<SplitResultDetail> findDetailsBySplitNo(String splitNo) {
        return splitResultDetailMapper.selectList(
                new LambdaQueryWrapper<SplitResultDetail>().eq(SplitResultDetail::getSplitNo, splitNo)
                        .orderByAsc(SplitResultDetail::getSortOrder)
        );
    }

    public List<SplitResultDetail> findDetailsByOrderCode(String orderCode) {
        return splitResultDetailMapper.selectList(
                new LambdaQueryWrapper<SplitResultDetail>()
                        .eq(SplitResultDetail::getOrderCode, orderCode)
                        .orderByDesc(SplitResultDetail::getCreateTime)
        );
    }

    public List<SplitResultDetail> findDetailsByConsultantCode(String consultantCode,
                                                                String storeCode,
                                                                SplitResultQueryDTO query) {
        LambdaQueryWrapper<SplitResultDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SplitResultDetail::getConsultantCode, consultantCode);
        if (storeCode != null && !storeCode.isEmpty()) {
            wrapper.eq(SplitResultDetail::getStoreCode, storeCode);
        }
        if (query.getOwnershipType() != null) {
            wrapper.eq(SplitResultDetail::getOwnershipType, query.getOwnershipType());
        }
        if (query.getCalcStartTime() != null) {
            wrapper.ge(SplitResultDetail::getCreateTime, query.getCalcStartTime());
        }
        if (query.getCalcEndTime() != null) {
            wrapper.le(SplitResultDetail::getCreateTime, query.getCalcEndTime());
        }
        wrapper.orderByDesc(SplitResultDetail::getCreateTime);
        return splitResultDetailMapper.selectList(wrapper);
    }

    public IPage<SplitResult> pageQuery(SplitResultQueryDTO query) {
        LambdaQueryWrapper<SplitResult> wrapper = new LambdaQueryWrapper<>();
        if (query.getSplitNo() != null && !query.getSplitNo().isEmpty()) {
            wrapper.eq(SplitResult::getSplitNo, query.getSplitNo());
        }
        if (query.getOrderCode() != null && !query.getOrderCode().isEmpty()) {
            wrapper.eq(SplitResult::getOrderCode, query.getOrderCode());
        }
        if (query.getSplitBatchNo() != null && !query.getSplitBatchNo().isEmpty()) {
            wrapper.eq(SplitResult::getSplitBatchNo, query.getSplitBatchNo());
        }
        if (query.getProcessStatus() != null) {
            wrapper.eq(SplitResult::getProcessStatus, query.getProcessStatus());
        }
        if (query.getIsManualProcess() != null) {
            wrapper.eq(SplitResult::getIsManualProcess, query.getIsManualProcess());
        }
        if (query.getCalcStartTime() != null) {
            wrapper.ge(SplitResult::getCalcTime, query.getCalcStartTime());
        }
        if (query.getCalcEndTime() != null) {
            wrapper.le(SplitResult::getCalcTime, query.getCalcEndTime());
        }
        wrapper.orderByDesc(SplitResult::getCalcTime);
        Page<SplitResult> page = new Page<>(query.getPageNum(), query.getPageSize());
        return splitResultMapper.selectPage(page, wrapper);
    }

    public void updateProcessStatus(String splitNo, Integer processStatus) {
        SplitResult result = new SplitResult();
        result.setProcessStatus(processStatus);
        splitResultMapper.update(result,
                new LambdaQueryWrapper<SplitResult>().eq(SplitResult::getSplitNo, splitNo));
    }

    public void updateAuditStatus(String splitNo, Integer auditStatus, Integer processStatus) {
        SplitResult result = new SplitResult();
        result.setAuditStatus(auditStatus);
        result.setProcessStatus(processStatus);
        splitResultMapper.update(result,
                new LambdaQueryWrapper<SplitResult>().eq(SplitResult::getSplitNo, splitNo));
    }

    public List<SplitResult> findByOrderCode(String orderCode) {
        return splitResultMapper.selectList(
                new LambdaQueryWrapper<SplitResult>()
                        .eq(SplitResult::getOrderCode, orderCode)
                        .orderByDesc(SplitResult::getCalcVersion, SplitResult::getCalcTime)
        );
    }

    public List<SplitResult> findByBatchNo(String splitBatchNo) {
        return splitResultMapper.selectList(
                new LambdaQueryWrapper<SplitResult>().eq(SplitResult::getSplitBatchNo, splitBatchNo)
        );
    }

    public Optional<SplitResult> findLatestByOrderCode(String orderCode) {
        List<SplitResult> list = splitResultMapper.selectList(
                new LambdaQueryWrapper<SplitResult>()
                        .eq(SplitResult::getOrderCode, orderCode)
                        .orderByDesc(SplitResult::getCalcVersion, SplitResult::getCalcTime)
                        .last("LIMIT 1")
        );
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteDetailsBySplitNo(String splitNo) {
        splitResultDetailMapper.delete(
                new LambdaQueryWrapper<SplitResultDetail>().eq(SplitResultDetail::getSplitNo, splitNo)
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public void replaceSplitResult(SplitResult newResult, List<SplitResultDetail> newDetails) {
        Optional<SplitResult> oldOpt = findBySplitNo(newResult.getSplitNo());
        if (oldOpt.isPresent()) {
            deleteDetailsBySplitNo(newResult.getSplitNo());
            splitResultMapper.deleteById(oldOpt.get().getId());
        }
        saveSplitResultWithDetails(newResult, newDetails);
    }
}
