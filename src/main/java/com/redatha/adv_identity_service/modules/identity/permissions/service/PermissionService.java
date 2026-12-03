package com.redatha.adv_identity_service.modules.identity.permissions.service;

import com.redatha.adv_identity_service.modules.identity.permissions.dto.PermissionDTO;
import com.redatha.adv_identity_service.modules.identity.permissions.model.Permission;
import java.util.List;

public interface PermissionService {

    List<PermissionDTO> findAll(String groupName);

    List<String> findAllGroupNames();

    Permission findEntityById(Long id);
}
