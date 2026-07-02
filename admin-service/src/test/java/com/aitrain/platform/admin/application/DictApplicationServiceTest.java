package com.aitrain.platform.admin.application;

import com.aitrain.platform.admin.domain.entity.SysDict;
import com.aitrain.platform.admin.domain.entity.SysDictItem;
import com.aitrain.platform.admin.infrastructure.mapper.SysDictItemMapper;
import com.aitrain.platform.admin.infrastructure.mapper.SysDictMapper;
import com.aitrain.platform.admin.interfaces.dto.CreateDictItemRequest;
import com.aitrain.platform.admin.interfaces.dto.CreateDictRequest;
import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DictApplicationServiceTest {

    @Mock
    private SysDictMapper dictMapper;
    @Mock
    private SysDictItemMapper dictItemMapper;

    @InjectMocks
    private DictApplicationService service;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void createDict_insertsRecord() {
        when(dictMapper.insert(any(SysDict.class))).thenAnswer(inv -> {
            SysDict d = inv.getArgument(0);
            d.setId(10L);
            return 1;
        });

        CreateDictRequest request = new CreateDictRequest();
        request.setDictCode("LEAD_STATUS");
        request.setDictName("线索状态");

        var vo = service.createDict(request);

        assertThat(vo.getDictCode()).isEqualTo("LEAD_STATUS");
        verify(dictMapper).insert(any(SysDict.class));
    }

    @Test
    void listItemsByCode_dictNotFound() {
        when(dictMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        assertThatThrownBy(() -> service.listItemsByCode("UNKNOWN"))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void addItem_insertsDictItem() {
        when(dictItemMapper.insert(any(SysDictItem.class))).thenAnswer(inv -> {
            SysDictItem item = inv.getArgument(0);
            item.setId(20L);
            return 1;
        });

        CreateDictItemRequest request = new CreateDictItemRequest();
        request.setItemLabel("新建");
        request.setItemValue("NEW");
        request.setSortOrder(1);

        var vo = service.addItem(5L, request);

        assertThat(vo.getItemValue()).isEqualTo("NEW");
        verify(dictItemMapper).insert(any(SysDictItem.class));
    }

    @Test
    void listItems_returnsItems() {
        SysDictItem item = new SysDictItem();
        item.setId(1L);
        item.setItemValue("NEW");
        when(dictItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(item));

        assertThat(service.listItems(5L)).hasSize(1);
    }
}
