package com.mdkj.ai.oa.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mdkj.ai.oa.common.exception.BizException;
import com.mdkj.ai.oa.user.dto.CreateDepartmentRequest;
import com.mdkj.ai.oa.user.dto.DepartmentResponse;
import com.mdkj.ai.oa.user.dto.OrganizationResponse;
import com.mdkj.ai.oa.user.dto.UpdateDepartmentRequest;
import com.mdkj.ai.oa.user.dto.UserResponse;
import com.mdkj.ai.oa.user.entity.DepartmentEntity;
import com.mdkj.ai.oa.user.entity.TenantEntity;
import com.mdkj.ai.oa.user.entity.UserEntity;
import com.mdkj.ai.oa.user.mapper.DepartmentMapper;
import com.mdkj.ai.oa.user.mapper.TenantMapper;
import com.mdkj.ai.oa.user.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrganizationService {

    private static final Long DEFAULT_TENANT_ID = 1L;

    private final TenantMapper tenantMapper;
    private final DepartmentMapper departmentMapper;
    private final UserMapper userMapper;
    private final RbacService rbacService;

    public OrganizationService(TenantMapper tenantMapper, DepartmentMapper departmentMapper, UserMapper userMapper, RbacService rbacService) {
        this.tenantMapper = tenantMapper;
        this.departmentMapper = departmentMapper;
        this.userMapper = userMapper;
        this.rbacService = rbacService;
    }

    public OrganizationResponse getOrganization() {
        TenantEntity tenant = tenantMapper.selectById(DEFAULT_TENANT_ID);
        if (tenant == null) {
            throw new BizException(500, "tenant data not initialized");
        }
        return new OrganizationResponse(tenant.getName(), listDepartments(), listUsers());
    }

    public List<UserResponse> listUsers() {
        List<DepartmentEntity> departments = departmentMapper.selectList(new LambdaQueryWrapper<DepartmentEntity>()
                .eq(DepartmentEntity::getTenantId, DEFAULT_TENANT_ID));
        Map<Long, String> departmentNameMap = departments.stream()
                .collect(Collectors.toMap(DepartmentEntity::getId, DepartmentEntity::getName));

        return userMapper.selectList(new LambdaQueryWrapper<UserEntity>()
                        .eq(UserEntity::getTenantId, DEFAULT_TENANT_ID)
                        .orderByAsc(UserEntity::getId))
                .stream()
                .map(user -> rbacService.toUserResponse(user, departmentNameMap.get(user.getDepartmentId())))
                .collect(Collectors.toList());
    }

    public List<DepartmentResponse> listDepartments() {
        List<UserEntity> users = userMapper.selectList(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getTenantId, DEFAULT_TENANT_ID));
        Map<Long, UserEntity> userMap = users.stream()
                .collect(Collectors.toMap(UserEntity::getId, Function.identity()));

        return departmentMapper.selectList(new LambdaQueryWrapper<DepartmentEntity>()
                        .eq(DepartmentEntity::getTenantId, DEFAULT_TENANT_ID)
                        .orderByAsc(DepartmentEntity::getId))
                .stream()
                .map(department -> {
                    UserEntity manager = userMap.get(department.getManagerUserId());
                    String managerName = manager == null ? null : manager.getDisplayName();
                    return new DepartmentResponse(department.getId(), department.getName(), department.getParentId(), managerName);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public DepartmentResponse createDepartment(CreateDepartmentRequest request) {
        validateParent(request.getParentId(), null);
        validateManager(request.getManagerUserId());
        DepartmentEntity department = new DepartmentEntity();
        department.setTenantId(DEFAULT_TENANT_ID);
        department.setName(request.getName());
        department.setParentId(request.getParentId());
        department.setManagerUserId(request.getManagerUserId());
        departmentMapper.insert(department);
        return toDepartmentResponse(departmentMapper.selectById(department.getId()));
    }

    @Transactional
    public DepartmentResponse updateDepartment(Long id, UpdateDepartmentRequest request) {
        DepartmentEntity department = requireDepartment(id);
        validateParent(request.getParentId(), id);
        validateManager(request.getManagerUserId());
        department.setName(request.getName());
        department.setParentId(request.getParentId());
        department.setManagerUserId(request.getManagerUserId());
        departmentMapper.updateById(department);
        return toDepartmentResponse(departmentMapper.selectById(id));
    }

    @Transactional
    public void deleteDepartment(Long id) {
        DepartmentEntity department = requireDepartment(id);
        Long childCount = departmentMapper.selectCount(new LambdaQueryWrapper<DepartmentEntity>()
                .eq(DepartmentEntity::getParentId, id));
        if (childCount != null && childCount > 0) {
            throw new BizException("请先删除或调整该部门下的子部门");
        }
        Long userCount = userMapper.selectCount(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getDepartmentId, id));
        if (userCount != null && userCount > 0) {
            throw new BizException("该部门下还有用户，不能删除");
        }
        if (department.getParentId() == null) {
            throw new BizException("顶级部门不能删除");
        }
        departmentMapper.deleteById(id);
    }

    public Optional<UserEntity> findEntityByUsername(String username) {
        UserEntity user = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getUsername, username)
                .eq(UserEntity::getEnabled, 1)
                .last("LIMIT 1"));
        return Optional.ofNullable(user);
    }

    public Optional<UserResponse> findByUsername(String username) {
        Optional<UserEntity> user = findEntityByUsername(username);
        if (!user.isPresent()) {
            return Optional.empty();
        }
        DepartmentEntity department = departmentMapper.selectById(user.get().getDepartmentId());
        return Optional.of(rbacService.toUserResponse(user.get(), department == null ? null : department.getName()));
    }

    public Long defaultTenantId() {
        return DEFAULT_TENANT_ID;
    }

    private DepartmentResponse toDepartmentResponse(DepartmentEntity department) {
        UserEntity manager = department.getManagerUserId() == null ? null : userMapper.selectById(department.getManagerUserId());
        return new DepartmentResponse(department.getId(), department.getName(), department.getParentId(), manager == null ? null : manager.getDisplayName());
    }

    private DepartmentEntity requireDepartment(Long id) {
        DepartmentEntity department = departmentMapper.selectById(id);
        if (department == null || !DEFAULT_TENANT_ID.equals(department.getTenantId())) {
            throw new BizException(404, "department not found");
        }
        return department;
    }

    private void validateParent(Long parentId, Long currentId) {
        if (parentId == null) {
            return;
        }
        if (parentId.equals(currentId)) {
            throw new BizException("上级部门不能选择自身");
        }
        requireDepartment(parentId);
    }

    private void validateManager(Long managerUserId) {
        if (managerUserId == null) {
            return;
        }
        UserEntity manager = userMapper.selectById(managerUserId);
        if (manager == null || !DEFAULT_TENANT_ID.equals(manager.getTenantId())) {
            throw new BizException("负责人不存在");
        }
    }
}
