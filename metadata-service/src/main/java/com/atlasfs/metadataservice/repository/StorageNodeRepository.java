
package com.atlasfs.metadataservice.repository;

import com.atlasfs.metadataservice.model.StorageNode;
import com.atlasfs.metadataservice.model.NodeStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StorageNodeRepository
        extends JpaRepository<StorageNode, String> {

    List<StorageNode> findByStatus(NodeStatus status);
}
