package com.redatha.adv_identity_service.modules.identity.roles.service;

import com.redatha.adv_identity_service.modules.identity.roles.dto.RoleDTO;
import com.redatha.adv_identity_service.modules.identity.roles.dto.RoleDetailsDTO;
import com.redatha.adv_identity_service.modules.identity.roles.dto.RoleInsertDTO;
import com.redatha.adv_identity_service.modules.identity.roles.dto.RolePermissionsUpdateDTO;
import com.redatha.adv_identity_service.modules.identity.roles.model.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

public interface RoleService {

    Page<RoleDTO> findAllPaged(String authority, PageRequest pageRequest);

    RoleDetailsDTO findById(Long id);

    RoleDTO updateRolePermissions(Long roleId, RolePermissionsUpdateDTO dto);

    RoleDTO insert(RoleInsertDTO dto);

    Role findEntityById(Long id);
}
