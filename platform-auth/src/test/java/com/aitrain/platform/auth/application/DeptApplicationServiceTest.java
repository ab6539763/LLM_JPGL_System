package com.aitrain.platform.auth.application;

import com.aitrain.platform.auth.domain.entity.SysDept;
import com.aitrain.platform.auth.infrastructure.mapper.SysDeptMapper;
import com.aitrain.platform.auth.interfaces.dto.CreateDeptRequest;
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
class DeptApplicationServiceTest {

    @Mock
    private SysDeptMapper sysDeptMapper;

    @InjectMocks
    private DeptApplicationService service;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void getDeptTree_buildsHierarchy() {
        SysDept root = dept(1L, 0L, "总部");
        SysDept child = dept(2L, 1L, "销售部");
        when(sysDeptMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(root, child));

        var tree = service.getDeptTree();

        assertThat(tree).hasSize(1);
        assertThat(tree.get(0).getDeptName()).isEqualTo("总部");
        assertThat(tree.get(0).getChildren()).hasSize(1);
        assertThat(tree.get(0).getChildren().get(0).getDeptName()).isEqualTo("销售部");
    }

    @Test
    void createDept_root() {
        when(sysDeptMapper.insert(any(SysDept.class))).thenAnswer(inv -> {
            SysDept d = inv.getArgument(0);
            d.setId(10L);
            return 1;
        });

        CreateDeptRequest request = new CreateDeptRequest();
        request.setDeptName("新部门");

        var vo = service.createDept(request);

        assertThat(vo.getDeptName()).isEqualTo("新部门");
        verify(sysDeptMapper).updateById(any(SysDept.class));
    }

    @Test
    void createDept_withParent() {
        SysDept parent = dept(5L, 0L, "校区");
        parent.setDeptPath("0/5");
        when(sysDeptMapper.selectById(5L)).thenReturn(parent);
        when(sysDeptMapper.insert(any(SysDept.class))).thenAnswer(inv -> {
            SysDept d = inv.getArgument(0);
            d.setId(11L);
            return 1;
        });

        CreateDeptRequest request = new CreateDeptRequest();
        request.setParentId(5L);
        request.setDeptName("教务组");

        var vo = service.createDept(request);

        assertThat(vo.getDeptName()).isEqualTo("教务组");
    }

    @Test
    void createDept_parentNotFound() {
        when(sysDeptMapper.selectById(99L)).thenReturn(null);

        CreateDeptRequest request = new CreateDeptRequest();
        request.setParentId(99L);
        request.setDeptName("子部门");

        assertThatThrownBy(() -> service.createDept(request)).isInstanceOf(BusinessException.class);
    }

    private SysDept dept(Long id, Long parentId, String name) {
        SysDept dept = new SysDept();
        dept.setId(id);
        dept.setParentId(parentId);
        dept.setDeptName(name);
        dept.setSortOrder(0);
        dept.setStatus(1);
        return dept;
    }
}
