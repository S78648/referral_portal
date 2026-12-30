package com.portal.referralportal.dto.response;

import java.util.Date;

public record PayoutStatResponse(Date referDate,
                                 Long overall,
                                 Long credited,
                                 Long pending,
                                 Long potential)
{ }
