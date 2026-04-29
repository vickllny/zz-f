package com.vickllny.zz.app.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.vickllny.zz.domain.AbstractEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("file_resource")
@EqualsAndHashCode(callSuper = true)
public class FileResource extends AbstractEntity {

    private Long userId;

    private String fileKey;

    private String fileHash;

    private String fileName;

    private Long fileSize;

    private String mimeType;

    private String bucket;

    private String status;

    private String bizType;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private Long fileResourceId;
}
