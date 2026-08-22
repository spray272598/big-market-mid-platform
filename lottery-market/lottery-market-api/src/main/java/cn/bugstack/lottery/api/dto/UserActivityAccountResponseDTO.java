package cn.bugstack.lottery.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserActivityAccountResponseDTO implements Serializable {

    private Integer totalCount;
    private Integer monthCount;
    private Integer dayCount;
    private Integer totalQuota;
    private Integer monthQuota;
    private Integer dayQuota;

}