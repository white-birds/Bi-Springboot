package org.aihom.modules.approval.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * 审批主表
 *
 * @author AIHOM
 * @date 2026-01-20
 */
@Schema(description = "审批主表")
@Data
@TableName("app_project")
public class AppProject implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private String id;

    /** 创建人 */
    @Schema(description = "创建人")
    private String createBy;

    /** 创建日期 */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建日期")
    private Date createTime;

    /** 更新人 */
    @Schema(description = "更新人")
    private String updateBy;

    /** 更新日期 */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新日期")
    private Date updateTime;

    /** 申请标题 */
    @Schema(description = "申请标题")
    private String title;

    /** 申请内容 */
    @Schema(description = "申请内容")
    private String content;

    /** 申请类型 */
    @Schema(description = "申请类型")
    private String type;

    /** 申请人账号 */
    @Schema(description = "申请人账号")
    private String applicant;

    /** 状态 */
    @Schema(description = "状态")
    private String status;

    /** 当前审批人 */
    @Schema(description = "当前审批人")
    private String currentApprover;
}
