package com.mdkj.ai.oa.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mdkj.ai.oa.common.exception.BizException;
import com.mdkj.ai.oa.user.dto.ChangePasswordRequest;
import com.mdkj.ai.oa.user.dto.CreateRoleRequest;
import com.mdkj.ai.oa.user.dto.CreateUserRequest;
import com.mdkj.ai.oa.user.dto.PermissionResponse;
import com.mdkj.ai.oa.user.dto.RoleResponse;
import com.mdkj.ai.oa.user.dto.UpdateRoleRequest;
import com.mdkj.ai.oa.user.dto.UpdateUserRequest;
import com.mdkj.ai.oa.user.dto.UserResponse;
import com.mdkj.ai.oa.user.entity.DepartmentEntity;
import com.mdkj.ai.oa.user.entity.PermissionEntity;
import com.mdkj.ai.oa.user.entity.RoleEntity;
import com.mdkj.ai.oa.user.entity.RolePermissionEntity;
import com.mdkj.ai.oa.user.entity.UserEntity;
import com.mdkj.ai.oa.user.entity.UserRoleEntity;
import com.mdkj.ai.oa.user.mapper.DepartmentMapper;
import com.mdkj.ai.oa.user.mapper.PermissionMapper;
import com.mdkj.ai.oa.user.mapper.RoleMapper;
import com.mdkj.ai.oa.user.mapper.RolePermissionMapper;
import com.mdkj.ai.oa.user.mapper.UserMapper;
import com.mdkj.ai.oa.user.mapper.UserRoleMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class RbacService {

    private static final Long DEFAULT_TENANT_ID = 1L;

    private final UserMapper userMapper;
    private final DepartmentMapper departmentMapper;
    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;
    private final UserRoleMapper userRoleMapper;
    private final RolePermissionMapper rolePermissionMapper;

    public RbacService(
            UserMapper userMapper,
            DepartmentMapper departmentMapper,
            RoleMapper roleMapper,
            PermissionMapper permissionMapper,
            UserRoleMapper userRoleMapper,
            RolePermissionMapper rolePermissionMapper
    ) {
        this.userMapper = userMapper;
        this.departmentMapper = departmentMapper;
        this.roleMapper = roleMapper;
        this.permissionMapper = permissionMapper;
        this.userRoleMapper = userRoleMapper;
        this.rolePermissionMapper = rolePermissionMapper;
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
                .map(user -> toUserResponse(user, departmentNameMap.get(user.getDepartmentId())))
                .collect(Collectors.toList());
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        UserEntity existing = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getUsername, request.getUsername())
                .last("LIMIT 1"));
        if (existing != null) {
            throw new BizException(400, "username already exists");
        }
        validateDepartment(request.getDepartmentId());
        validateRoles(request.getRoleIds());
        UserEntity user = new UserEntity();
        user.setTenantId(DEFAULT_TENANT_ID);
        user.setDepartmentId(request.getDepartmentId());
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setDisplayName(request.getDisplayName());
        user.setEnabled(1);
        user.setRole(resolvePrimaryRoleCode(request.getRoleIds()));
        userMapper.insert(user);
        replaceUserRoles(user.getId(), request.getRoleIds());
        return toUserResponse(userMapper.selectById(user.getId()), departmentName(user.getDepartmentId()));
    }

    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        UserEntity user = requireUser(id);
        validateDepartment(request.getDepartmentId());
        validateRoles(request.getRoleIds());
        user.setDisplayName(request.getDisplayName());
        user.setDepartmentId(request.getDepartmentId());
        user.setEnabled(request.getEnabled() == null ? 1 : request.getEnabled());
        user.setRole(resolvePrimaryRoleCode(request.getRoleIds()));
        userMapper.updateById(user);
        replaceUserRoles(user.getId(), request.getRoleIds());
        return toUserResponse(userMapper.selectById(user.getId()), departmentName(user.getDepartmentId()));
    }

    public void changePassword(Long id, ChangePasswordRequest request) {
        UserEntity user = requireUser(id);
        user.setPassword(request.getPassword());
        userMapper.updateById(user);
    }

    @Transactional
    public void deleteUser(Long id) {
        UserEntity user = requireUser(id);
        if ("admin".equals(user.getUsername())) {
            throw new BizException(400, "admin user cannot be deleted");
        }
        userRoleMapper.delete(new LambdaQueryWrapper<UserRoleEntity>().eq(UserRoleEntity::getUserId, id));
        userMapper.deleteById(id);
    }

    public List<RoleResponse> listRoles() {
        return roleMapper.selectList(new LambdaQueryWrapper<RoleEntity>()
                        .eq(RoleEntity::getTenantId, DEFAULT_TENANT_ID)
                        .orderByAsc(RoleEntity::getId))
                .stream()
                .map(this::toRoleResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public RoleResponse createRole(CreateRoleRequest request) {
        RoleEntity role = new RoleEntity();
        role.setTenantId(DEFAULT_TENANT_ID);
        role.setCode(request.getCode());
        role.setName(request.getName());
        role.setDescription(request.getDescription());
        roleMapper.insert(role);
        replaceRolePermissions(role.getId(), request.getPermissionIds());
        return toRoleResponse(roleMapper.selectById(role.getId()));
    }

    @Transactional
    public RoleResponse updateRole(Long id, UpdateRoleRequest request) {
        RoleEntity role = requireRole(id);
        role.setName(request.getName());
        role.setDescription(request.getDescription());
        roleMapper.updateById(role);
        replaceRolePermissions(role.getId(), request.getPermissionIds());
        return toRoleResponse(roleMapper.selectById(role.getId()));
    }

    @Transactional
    public void deleteRole(Long id) {
        RoleEntity role = requireRole(id);
        if ("ADMIN".equals(role.getCode())) {
            throw new BizException(400, "admin role cannot be deleted");
        }
        userRoleMapper.delete(new LambdaQueryWrapper<UserRoleEntity>().eq(UserRoleEntity::getRoleId, id));
        rolePermissionMapper.delete(new LambdaQueryWrapper<RolePermissionEntity>().eq(RolePermissionEntity::getRoleId, id));
        roleMapper.deleteById(id);
    }

    public List<PermissionResponse> listPermissions() {
        return permissionMapper.selectList(new LambdaQueryWrapper<PermissionEntity>()
                        .orderByAsc(PermissionEntity::getModule)
                        .orderByAsc(PermissionEntity::getId))
                .stream()
                .map(this::toPermissionResponse)
                .collect(Collectors.toList());
    }

    public UserResponse toUserResponse(UserEntity user, String departmentName) {
        List<RoleResponse> roles = rolesOfUser(user.getId());
        List<PermissionResponse> permissions = permissionsOfRoles(roles.stream()
                .map(RoleResponse::getId)
                .collect(Collectors.toList()));
        String primaryRole = resolveRoleCode(user, roles);
        return new UserResponse(user.getId(), user.getUsername(), user.getDisplayName(), departmentName, primaryRole, roles, permissions, user.getEnabled());
    }

    public List<RoleResponse> rolesOfUser(Long userId) {
        List<UserRoleEntity> userRoles = userRoleMapper.selectList(new LambdaQueryWrapper<UserRoleEntity>()
                .eq(UserRoleEntity::getUserId, userId));
        if (userRoles.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> roleIds = userRoles.stream().map(UserRoleEntity::getRoleId).collect(Collectors.toList());
        return roleMapper.selectBatchIds(roleIds).stream()
                .map(this::toRoleResponse)
                .collect(Collectors.toList());
    }

    private List<PermissionResponse> permissionsOfRoles(List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<RolePermissionEntity> links = rolePermissionMapper.selectList(new LambdaQueryWrapper<RolePermissionEntity>()
                .in(RolePermissionEntity::getRoleId, roleIds));
        if (links.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> permissionIds = links.stream()
                .map(RolePermissionEntity::getPermissionId)
                .distinct()
                .collect(Collectors.toList());
        return permissionMapper.selectBatchIds(permissionIds).stream()
                .map(this::toPermissionResponse)
                .collect(Collectors.toList());
    }

    private RoleResponse toRoleResponse(RoleEntity role) {
        List<RolePermissionEntity> links = rolePermissionMapper.selectList(new LambdaQueryWrapper<RolePermissionEntity>()
                .eq(RolePermissionEntity::getRoleId, role.getId()));
        List<PermissionResponse> permissions = Collections.emptyList();
        if (!links.isEmpty()) {
            List<Long> permissionIds = links.stream().map(RolePermissionEntity::getPermissionId).collect(Collectors.toList());
            permissions = permissionMapper.selectBatchIds(permissionIds).stream()
                    .map(this::toPermissionResponse)
                    .collect(Collectors.toList());
        }
        return new RoleResponse(role.getId(), role.getCode(), role.getName(), role.getDescription(), permissions);
    }

    private PermissionResponse toPermissionResponse(PermissionEntity permission) {
        return new PermissionResponse(permission.getId(), permission.getCode(), permission.getName(), permission.getModule(), permission.getDescription());
    }

    private void replaceUserRoles(Long userId, List<Long> roleIds) {
        userRoleMapper.delete(new LambdaQueryWrapper<UserRoleEntity>().eq(UserRoleEntity::getUserId, userId));
        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }
        for (Long roleId : roleIds) {
            UserRoleEntity link = new UserRoleEntity();
            link.setUserId(userId);
            link.setRoleId(roleId);
            userRoleMapper.insert(link);
        }
    }

    private void replaceRolePermissions(Long roleId, List<Long> permissionIds) {
        rolePermissionMapper.delete(new LambdaQueryWrapper<RolePermissionEntity>().eq(RolePermissionEntity::getRoleId, roleId));
        if (permissionIds == null || permissionIds.isEmpty()) {
            return;
        }
        for (Long permissionId : permissionIds) {
            RolePermissionEntity link = new RolePermissionEntity();
            link.setRoleId(roleId);
            link.setPermissionId(permissionId);
            rolePermissionMapper.insert(link);
        }
    }

    private String resolvePrimaryRoleCode(List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return "EMPLOYEE";
        }
        RoleEntity role = roleMapper.selectById(roleIds.get(0));
        return role == null ? "EMPLOYEE" : role.getCode();
    }

    private String resolveRoleCode(UserEntity user, List<RoleResponse> roles) {
        return roles == null || roles.isEmpty() ? user.getRole() : roles.get(0).getCode();
    }

    private String departmentName(Long departmentId) {
        DepartmentEntity department = departmentMapper.selectById(departmentId);
        return department == null ? null : department.getName();
    }

    private void validateDepartment(Long departmentId) {
        DepartmentEntity department = departmentMapper.selectById(departmentId);
        if (department == null || !DEFAULT_TENANT_ID.equals(department.getTenantId())) {
            throw new BizException("请选择有效部门");
        }
    }

    private void validateRoles(List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }
        List<RoleEntity> selectedRoles = roleMapper.selectBatchIds(roleIds);
        if (selectedRoles.size() != roleIds.size()) {
            throw new BizException("请选择有效角色");
        }
        boolean invalidTenantRole = selectedRoles.stream()
                .anyMatch(role -> !DEFAULT_TENANT_ID.equals(role.getTenantId()));
        if (invalidTenantRole) {
            throw new BizException("请选择有效角色");
        }
    }

    private UserEntity requireUser(Long id) {
        UserEntity user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException(404, "user not found");
        }
        return user;
    }

    private RoleEntity requireRole(Long id) {
        RoleEntity role = roleMapper.selectById(id);
        if (role == null) {
            throw new BizException(404, "role not found");
        }
        return role;
    }
}
