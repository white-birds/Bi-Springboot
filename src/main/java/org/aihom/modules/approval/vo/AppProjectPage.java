package org.aihom.modules.approval.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.aihom.modules.approval.entity.AppRecord;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 审批主表 VO（用于添加/编辑时包含子表数据）
 *
 * @author AIHOM
 */
@Schema(description = "审批主表VO")
@Data
public class AppProjectPage implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    private String id;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "创建日期")
    private Date createTime;

    @Schema(description = "更新人")
    private String updateBy;

    @Schema(description = "更新日期")
    private Date updateTime;

    @Schema(description = "申请标题")
    private String title;

    @Schema(description = "申请内容")
    private String content;

    @Schema(description = "申请类型")
    private String type;

    @Schema(description = "申请人账号")
    private String applicant;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "当前审批人")
    private String currentApprover;

    @Schema(description = "审批流转记录")
    private List<AppRecord> appRecordList;
}
