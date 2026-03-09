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
 * 审批流转记录表
 *
 * @author AIHOM
 * @date 2026-01-20
 */
@Schema(description = "审批流转记录表")
@Data
@TableName("app_record")
public class AppRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private String id;

    /** 更新人 */
    @Schema(description = "更新人")
    private String updateBy;

    /** 更新日期 */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新日期")
    private Date updateTime;

    /** 关联主表ID */
    @Schema(description = "关联主表ID")
    private String projectId;

    /** 操作人 */
    @Schema(description = "操作人")
    private String operator;

    /** 操作动作 */
    @Schema(description = "操作动作")
    private String action;

    /** 审批意见 */
    @Schema(description = "审批意见")
    private String comment;
}
