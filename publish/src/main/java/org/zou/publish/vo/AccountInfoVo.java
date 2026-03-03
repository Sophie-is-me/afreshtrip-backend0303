package org.zou.publish.vo;

import lombok.Data;
import org.zou.publish.model.AccountDetails;

import java.math.BigDecimal;
import java.util.List;

@Data
public class AccountInfoVo {
    // 账号ID
    private String accountId;

    // 账号余额
    private BigDecimal balance=BigDecimal.ZERO;

    // 累计收入
    private BigDecimal income=BigDecimal.ZERO;

    // 累计支出
    private BigDecimal outcome=BigDecimal.ZERO;

    // 账单明细
    private List<AccountDetails> detailsList;

}
