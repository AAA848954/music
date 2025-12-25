package com.example.musicrecommend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wsp
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-14
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RelateDTO {

    private Integer userId;

    private Integer productId;

    private Integer index;
}
