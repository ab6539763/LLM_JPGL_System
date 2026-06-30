package com.aitrain.platform.admin.application;

import com.aitrain.platform.admin.domain.entity.SysDict;
import com.aitrain.platform.admin.domain.entity.SysDictItem;
import com.aitrain.platform.admin.infrastructure.mapper.SysDictItemMapper;
import com.aitrain.platform.admin.infrastructure.mapper.SysDictMapper;
import com.aitrain.platform.admin.interfaces.dto.*;
import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DictApplicationService {

    private final SysDictMapper dictMapper;
    private final SysDictItemMapper dictItemMapper;

    public List<DictVO> listDicts() {
        Long tenantId = TenantContext.getTenantId();
        return dictMapper.selectList(new LambdaQueryWrapper<SysDict>()
                        .and(w -> w.eq(SysDict::getTenantId, tenantId).or().eq(SysDict::getTenantId, 0L))
                        .eq(SysDict::getDeleted, 0)
                        .orderByAsc(SysDict::getDictCode))
                .stream().map(this::toDictVO).collect(Collectors.toList());
    }

    @Transactional
    public DictVO createDict(CreateDictRequest request) {
        SysDict dict = new SysDict();
        dict.setTenantId(TenantContext.getTenantId());
        dict.setDictCode(request.getDictCode());
        dict.setDictName(request.getDictName());
        dict.setRemark(request.getRemark());
        dict.setStatus(1);
        dictMapper.insert(dict);
        return toDictVO(dict);
    }

    public List<DictItemVO> listItems(Long dictId) {
        return dictItemMapper.selectList(new LambdaQueryWrapper<SysDictItem>()
                        .eq(SysDictItem::getDictId, dictId)
                        .eq(SysDictItem::getDeleted, 0)
                        .orderByAsc(SysDictItem::getSortOrder))
                .stream().map(this::toItemVO).collect(Collectors.toList());
    }

    public List<DictItemVO> listItemsByCode(String dictCode) {
        SysDict dict = dictMapper.selectOne(new LambdaQueryWrapper<SysDict>()
                .and(w -> w.eq(SysDict::getTenantId, TenantContext.getTenantId()).or().eq(SysDict::getTenantId, 0L))
                .eq(SysDict::getDictCode, dictCode)
                .eq(SysDict::getDeleted, 0)
                .last("LIMIT 1"));
        if (dict == null) {
            throw new BusinessException(ErrorCode.DICT_NOT_FOUND);
        }
        return listItems(dict.getId());
    }

    @Transactional
    public DictItemVO addItem(Long dictId, CreateDictItemRequest request) {
        SysDictItem item = new SysDictItem();
        item.setTenantId(TenantContext.getTenantId());
        item.setDictId(dictId);
        item.setItemValue(request.getItemValue());
        item.setItemLabel(request.getItemLabel());
        item.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        item.setStatus(1);
        dictItemMapper.insert(item);
        return toItemVO(item);
    }

    private DictVO toDictVO(SysDict dict) {
        DictVO vo = new DictVO();
        BeanUtils.copyProperties(dict, vo);
        return vo;
    }

    private DictItemVO toItemVO(SysDictItem item) {
        DictItemVO vo = new DictItemVO();
        BeanUtils.copyProperties(item, vo);
        return vo;
    }
}
