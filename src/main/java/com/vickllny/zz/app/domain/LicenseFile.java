package com.vickllny.zz.app.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vickllny.zz.app.domain.enums.FileType;
import com.vickllny.zz.app.domain.enums.YesNoStatus;
import com.vickllny.zz.app.domain.typehandlers.FileTypeTypeHandler;
import com.vickllny.zz.app.domain.typehandlers.YesNoStatusTypeHandler;
import com.vickllny.zz.domain.AbstractEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName(value = "license_file", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
public class LicenseFile extends AbstractEntity {

    private Long licenseId;

    private Long fileResourceId;

    @TableField(typeHandler = FileTypeTypeHandler.class)
    private FileType fileType;

    private String fileKey;

    private String fileHash;

    private String fileName;

    private String fileUrl;

    private String storagePath;

    private Long fileSize;

    private String mimeType;

    @TableField(typeHandler = YesNoStatusTypeHandler.class)
    private YesNoStatus isCover;

    private LocalDateTime createdAt;

    @TableField(typeHandler = YesNoStatusTypeHandler.class)
    private YesNoStatus deleted;
}
