package org.zou.web.model;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.openxmlformats.schemas.drawingml.x2006.chart.STGrouping;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * <p>
 * 
 * </p>
 *
 * @author zou
 * @since 2026-02-24
 */
@TableName("finance.levels")
@Data
public class Levels implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    // 等级名称
    private String levelName;


    // 价格
    private BigDecimal price;

    // 货币
    private String currency;

    // 持续时间（天）
    private Integer durationDays;

    // 描述
    private String description;

    // 创建时间
    private OffsetDateTime created_at;

}
