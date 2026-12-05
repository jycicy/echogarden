package com.echogarden.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("site_setting")
public class SiteSetting {

    @TableId
    private String settingKey;

    private String settingValue;

    private OffsetDateTime updatedAt;
}
